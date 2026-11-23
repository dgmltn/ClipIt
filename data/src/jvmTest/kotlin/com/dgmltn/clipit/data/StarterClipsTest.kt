package com.dgmltn.clipit.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.dgmltn.clipit.data.db.ClipItDb
import com.dgmltn.clipit.domain.AudioFormat
import com.dgmltn.clipit.domain.TrimRange
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.Buffer
import okio.Path.Companion.toOkioPath
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem

class StarterClipsTest {
    private val fileSystem = FakeFileSystem()
    private val files = AudioFiles(fileSystem, "/audio".toPath())
    private val db =
        Room.inMemoryDatabaseBuilder<ClipItDb>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    private val store = PreferenceDataStoreFactory.createWithPath {
        createTempDirectory("clipit").toOkioPath() / "settings.preferences_pb"
    }
    private val audio = OkioAudioLibrary(files, Dispatchers.IO)
    private val board = RoomClipRepository(db.clipDao(), db.draftDao(), files, audio, Clock.System)
    private val mono = AudioFormat(sampleRate = 1000, channels = 1)

    /** One second of sound followed by one of silence. */
    private fun bundledWav(): Buffer {
        val bundle = FakeFileSystem()
        val path = "/sound.wav".toPath()
        WavWriter(bundle, path, mono).use {
            it.write(ShortArray(2000) { i -> if (i < 1000) 9000 else 0 }, 2000)
        }
        return Buffer().apply { bundle.read(path) { readAll(this@apply) } }
    }

    private fun starter(vararg sounds: StarterSound) =
        StarterClips(
            sounds = sounds.toList(),
            open = { fileName ->
                if (fileName == "broken.wav") Buffer().writeUtf8("nope") else bundledWav()
            },
            clips = db.clipDao(),
            files = files,
            store = store,
            clock = Clock.System,
        )

    @AfterTest
    fun tearDown() {
        db.close()
    }

    @Test
    fun theFirstLaunchFillsTheBoardInOrder() = runTest {
        starter(StarterSound("Airhorn", 0, "airhorn.wav"), StarterSound("Ding", 5, "ding.wav"))
            .addOnFirstLaunch()

        val pads = board.observeClips().first()
        assertEquals(listOf("Airhorn" to 0, "Ding" to 5), pads.map { it.name to it.colorIndex })
        assertEquals(2.seconds, pads.first().duration)
        assertTrue(fileSystem.exists(pads.first().audioPath.toPath()))
    }

    @Test
    fun aStarterSoundPlaysInFullEvenWhereItFadesToSilence() = runTest {
        starter(StarterSound("Airhorn", 0, "airhorn.wav")).addOnFirstLaunch()

        val pad = board.observeClips().first().single()
        assertEquals(TrimRange.full(2.seconds), pad.trim)
    }

    @Test
    fun deletedStarterSoundsDoNotComeBack() = runTest {
        val starter = starter(StarterSound("Airhorn", 0, "airhorn.wav"))
        starter.addOnFirstLaunch()
        board.delete(board.observeClips().first().single().id)

        starter.addOnFirstLaunch()

        assertEquals(emptyList(), board.observeClips().first())
    }

    @Test
    fun aSoundThatCannotBeReadIsSkipped() = runTest {
        starter(StarterSound("Broken", 0, "broken.wav"), StarterSound("Ding", 1, "ding.wav"))
            .addOnFirstLaunch()

        assertEquals(listOf("Ding"), board.observeClips().first().map { it.name })
    }
}
