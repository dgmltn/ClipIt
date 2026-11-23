package com.dgmltn.clipit.data

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.dgmltn.clipit.data.db.ClipItDb
import com.dgmltn.clipit.domain.AudioFormat
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.Clip
import com.dgmltn.clipit.domain.Draft
import com.dgmltn.clipit.domain.TrimRange
import com.dgmltn.clipit.domain.WaveformBuckets
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem

class RepositoriesTest {
    private val fileSystem = FakeFileSystem()
    private val files = AudioFiles(fileSystem, "/audio".toPath())
    private val db =
        Room.inMemoryDatabaseBuilder<ClipItDb>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    private val audio = OkioAudioLibrary(files, Dispatchers.IO)
    private val drafts = RoomDraftRepository(db.draftDao(), files, Clock.System)
    private val clips = RoomClipRepository(db.clipDao(), db.draftDao(), files, audio, Clock.System)
    private val stereo = AudioFormat(sampleRate = 44_100, channels = 2)

    @AfterTest
    fun tearDown() {
        db.close()
    }

    private suspend fun recordDraft(length: Duration = 1.seconds): Draft {
        val target = drafts.newTake()
        val samples = ShortArray((length.inWholeMilliseconds * 44_100 / 1000 * 2).toInt()) { 16384 }
        drafts.openTake(target, stereo).use { it.write(samples, samples.size) }
        return assertNotNull(drafts.finishTake(target, stereo, length, CaptureSource.Device))
    }

    private suspend fun saveClip(name: String): Clip {
        val draft = recordDraft()
        return clips.saveDraft(draft, name, colorIndex = 0, trim = TrimRange.full(draft.duration))
    }

    private suspend fun boardNames(): List<String> = clips.observeClips().first().map { it.name }

    @Test
    fun aFinishedTakeIsKeptAsADraft() = runTest {
        val draft = recordDraft(2.seconds)

        assertEquals(listOf(draft), drafts.observeDrafts().first())
        assertEquals(2.seconds, draft.duration)
        assertTrue(fileSystem.exists(draft.audioPath.toPath()))
    }

    @Test
    fun anEmptyTakeLeavesNothingBehind() = runTest {
        val target = drafts.newTake()
        drafts.openTake(target, stereo).close()

        val draft = drafts.finishTake(target, stereo, Duration.ZERO, CaptureSource.Mic)

        assertNull(draft)
        assertFalse(fileSystem.exists(target.audioPath.toPath()))
        assertEquals(emptyList(), drafts.observeDrafts().first())
    }

    @Test
    fun discardingADraftDeletesItsRecording() = runTest {
        val draft = recordDraft()

        drafts.discard(draft.id)

        assertNull(drafts.draft(draft.id))
        assertFalse(fileSystem.exists(draft.audioPath.toPath()))
    }

    @Test
    fun savingADraftPutsItOnTheBoardWithItsWaveform() = runTest {
        val draft = recordDraft()
        val trim = TrimRange(start = 100.milliseconds, end = 600.milliseconds)

        val clip = clips.saveDraft(draft, "Airhorn", colorIndex = 3, trim = trim)

        assertEquals(listOf(clip), clips.observeClips().first())
        assertEquals("Airhorn", clip.name)
        assertEquals(trim, clip.trim)
        assertEquals(WaveformBuckets, clip.peaks.size)
        assertEquals(0.5f, clip.peaks.first())
        assertTrue(fileSystem.exists(clip.audioPath.toPath()))
        assertFalse(fileSystem.exists(draft.audioPath.toPath()))
        assertNull(drafts.draft(draft.id))
    }

    @Test
    fun newClipsGoToTheEndOfTheBoard() = runTest {
        saveClip("A")
        saveClip("B")
        saveClip("C")

        assertEquals(listOf("A", "B", "C"), boardNames())
    }

    @Test
    fun updatingAClipKeepsItsPlace() = runTest {
        saveClip("A")
        val b = saveClip("B")

        clips.update(
            b.copy(name = "B2", colorIndex = 5, trim = TrimRange(Duration.ZERO, 200.milliseconds))
        )

        assertEquals(listOf("A", "B2"), boardNames())
        assertEquals(200.milliseconds, clips.clip(b.id)?.trim?.end)
    }

    @Test
    fun aDuplicateSitsRightAfterItsOriginal() = runTest {
        val a = saveClip("A")
        saveClip("B")

        val copy = assertNotNull(clips.duplicate(a.id))

        assertEquals(listOf("A", "A", "B"), boardNames())
        assertNotEquals(a.id, copy.id)
        assertEquals(a.audioPath, copy.audioPath)
    }

    @Test
    fun aSharedRecordingSurvivesUntilItsLastClipIsDeleted() = runTest {
        val a = saveClip("A")
        val copy = clips.saveAsNew(a.copy(name = "A short"))

        clips.delete(a.id)
        assertTrue(fileSystem.exists(copy.audioPath.toPath()))

        clips.delete(copy.id)
        assertFalse(fileSystem.exists(copy.audioPath.toPath()))
        assertEquals(emptyList(), boardNames())
    }

    @Test
    fun deletingAClipClosesTheGapInTheOrder() = runTest {
        saveClip("A")
        val b = saveClip("B")
        saveClip("C")

        clips.delete(b.id)

        assertEquals(listOf(0, 1), clips.observeClips().first().map { it.sortIndex })
    }

    @Test
    fun aPadCanBeMovedToAnyPlace() = runTest {
        saveClip("A")
        saveClip("B")
        val c = saveClip("C")

        clips.move(c.id, toIndex = 0)
        assertEquals(listOf("C", "A", "B"), boardNames())

        clips.move(c.id, toIndex = 99)
        assertEquals(listOf("A", "B", "C"), boardNames())
    }

    @Test
    fun theNextNameCountsOnFromTheBoard() = runTest {
        assertEquals("Clip 1", clips.nextName())
        saveClip("Clip 4")

        assertEquals("Clip 5", clips.nextName())
    }
}
