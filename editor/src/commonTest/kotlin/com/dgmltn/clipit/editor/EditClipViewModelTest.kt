package com.dgmltn.clipit.editor

import com.dgmltn.clipit.domain.AudioFormat
import com.dgmltn.clipit.domain.AudioLibrary
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.Clip
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.ClipRepository
import com.dgmltn.clipit.domain.Draft
import com.dgmltn.clipit.domain.DraftRepository
import com.dgmltn.clipit.domain.PcmAudio
import com.dgmltn.clipit.domain.Playback
import com.dgmltn.clipit.domain.SoundPlayer
import com.dgmltn.clipit.domain.TakeSink
import com.dgmltn.clipit.domain.TakeTarget
import com.dgmltn.clipit.domain.TrimRange
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.TimeSource
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class EditClipViewModelTest {
    private val format = AudioFormat(sampleRate = 44_100, channels = 2)
    private val draft =
        Draft(
            ClipId("d1"),
            "/drafts/d1.wav",
            format,
            6.seconds,
            CaptureSource.Device,
            Instant.DISTANT_PAST,
        )
    private val airhorn =
        Clip(
            id = ClipId("c1"),
            name = "Airhorn",
            colorIndex = 3,
            audioPath = "/clips/c1.wav",
            format = format,
            duration = 6.seconds,
            trim = TrimRange(1.seconds, 4.seconds),
            peaks = persistentListOf(0.5f),
            sortIndex = 0,
            createdAt = Instant.DISTANT_PAST,
        )
    private val clips = FakeClips(airhorn)
    private val drafts = FakeDrafts(draft)
    private val player = FakePlayer()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun editing(target: EditTarget) =
        EditClipViewModel(target, clips, drafts, FakeAudio, player)

    private fun newRecording() = editing(EditTarget.NewRecording(draft.id))

    private fun existing() = editing(EditTarget.Existing(airhorn.id))

    @Test
    fun aNewRecordingStartsWithItsSilenceTrimmedAndTheNextNameAndColor() = runTest {
        val state = newRecording().state.value

        assertTrue(state.isNew)
        assertEquals("Clip 1", state.name)
        assertEquals(1, state.colorIndex)
        assertEquals(TrimRange(1.seconds, 5.seconds), state.trim)
    }

    @Test
    fun anExistingClipOpensAsItWasSaved() = runTest {
        val state = existing().state.value

        assertEquals("Airhorn", state.name)
        assertEquals(3, state.colorIndex)
        assertEquals(TrimRange(1.seconds, 4.seconds), state.trim)
    }

    @Test
    fun theHandlesCannotCrossOrLeaveTheRecording() = runTest {
        val viewModel = existing()

        viewModel.onTrimStartChange(5.seconds)
        assertEquals(4.seconds - MinTrimLength, viewModel.state.value.trim.start)

        viewModel.onTrimStartChange((-1).seconds)
        assertEquals(Duration.ZERO, viewModel.state.value.trim.start)

        viewModel.onTrimEndChange(9.seconds)
        assertEquals(6.seconds, viewModel.state.value.trim.end)

        viewModel.onTrimEndChange(Duration.ZERO)
        assertEquals(MinTrimLength, viewModel.state.value.trim.end)
    }

    @Test
    fun resetTrimBringsBackTheSilenceThatWasTrimmedAutomatically() = runTest {
        val viewModel = newRecording()

        viewModel.onResetTrim()

        assertEquals(TrimRange.full(6.seconds), viewModel.state.value.trim)
    }

    @Test
    fun resetTrimRestoresTheWholeRecording() = runTest {
        val viewModel = existing()

        viewModel.onResetTrim()

        assertEquals(TrimRange.full(6.seconds), viewModel.state.value.trim)
    }

    @Test
    fun previewPlaysTheTrimmedPartAndStopsWhenTheTrimMoves() = runTest {
        val viewModel = existing()

        viewModel.onTogglePreview()
        assertEquals(TrimRange(1.seconds, 4.seconds), player.lastTrim)
        assertTrue(viewModel.state.value.playback != null)

        viewModel.onTrimEndChange(3.seconds)
        assertNull(viewModel.state.value.playback)
    }

    @Test
    fun savingANewRecordingPutsItOnTheBoardAndLeaves() = runTest {
        val viewModel = newRecording()
        viewModel.onNameChange("  Rimshot ")
        viewModel.onColorChange(4)
        viewModel.onTrimEndChange(2.seconds)
        viewModel.onTrimStartChange(Duration.ZERO)

        viewModel.onSave()
        viewModel.finished.first()

        val saved = clips.board.value.last()
        assertEquals("Rimshot", saved.name)
        assertEquals(4, saved.colorIndex)
        assertEquals(TrimRange(Duration.ZERO, 2.seconds), saved.trim)
    }

    @Test
    fun savingChangesKeepsTheSameClip() = runTest {
        val viewModel = existing()
        viewModel.onNameChange("Foghorn")

        viewModel.onSave()
        viewModel.finished.first()

        assertEquals(listOf("Foghorn"), clips.board.value.map { it.name })
    }

    @Test
    fun saveAsNewLeavesTheOriginalAlone() = runTest {
        val viewModel = existing()
        viewModel.onNameChange("Short horn")
        viewModel.onTrimEndChange(1_500.milliseconds)

        viewModel.onSaveAsNew()
        viewModel.finished.first()

        assertEquals(listOf("Airhorn", "Short horn"), clips.board.value.map { it.name })
        assertEquals(4.seconds, clips.board.value.first().trim.end)
    }

    @Test
    fun discardingDeletesTheDraft() = runTest {
        val viewModel = newRecording()

        viewModel.onDiscard()
        viewModel.finished.first()

        assertEquals(listOf(draft.id), drafts.discarded)
    }

    @Test
    fun aDraftThatIsGoneClosesTheScreen() = runTest {
        val viewModel = editing(EditTarget.NewRecording(ClipId("missing")))

        viewModel.finished.first()
    }
}

private class FakeClips(vararg clips: Clip) : ClipRepository {
    val board = MutableStateFlow(clips.toList())

    override fun observeClips(): Flow<List<Clip>> = board

    override suspend fun clip(id: ClipId): Clip? = board.value.firstOrNull { it.id == id }

    override suspend fun saveDraft(
        draft: Draft,
        name: String,
        colorIndex: Int,
        trim: TrimRange,
    ): Clip {
        val clip =
            Clip(
                id = draft.id,
                name = name,
                colorIndex = colorIndex,
                audioPath = draft.audioPath,
                format = draft.format,
                duration = draft.duration,
                trim = trim,
                peaks = persistentListOf(),
                sortIndex = board.value.size,
                createdAt = draft.createdAt,
            )
        board.update { it + clip }
        return clip
    }

    override suspend fun update(clip: Clip) {
        board.update { all -> all.map { if (it.id == clip.id) clip else it } }
    }

    override suspend fun saveAsNew(clip: Clip): Clip {
        val copy = clip.copy(id = ClipId("copy-${board.value.size}"))
        board.update { it + copy }
        return copy
    }

    override suspend fun duplicate(id: ClipId): Clip? = clip(id)?.let { saveAsNew(it) }

    override suspend fun delete(id: ClipId) {
        board.update { all -> all.filterNot { it.id == id } }
    }

    override suspend fun move(
        id: ClipId,
        toIndex: Int,
    ) = Unit

    override suspend fun nextName(): String = "Clip 1"
}

private class FakeDrafts(private val draft: Draft) : DraftRepository {
    val discarded = mutableListOf<ClipId>()

    override fun observeDrafts(): Flow<List<Draft>> = MutableStateFlow(listOf(draft))

    override suspend fun draft(id: ClipId): Draft? = draft.takeIf { it.id == id }

    override fun newTake(): TakeTarget = error("not recording")

    override fun openTake(
        target: TakeTarget,
        format: AudioFormat,
    ): TakeSink = error("not recording")

    override suspend fun finishTake(
        target: TakeTarget,
        format: AudioFormat,
        duration: Duration,
        source: CaptureSource,
    ): Draft? = error("not recording")

    override suspend fun discard(id: ClipId) {
        discarded += id
    }
}

private object FakeAudio : AudioLibrary {
    override suspend fun audio(audioPath: String): PcmAudio =
        PcmAudio(AudioFormat(sampleRate = 44_100, channels = 2), ShortArray(0))

    override suspend fun peaks(audioPath: String): List<Float> = listOf(0.25f, 0.5f)

    override suspend fun audibleRange(audioPath: String): TrimRange =
        TrimRange(1.seconds, 5.seconds)
}

private class FakePlayer : SoundPlayer {
    private val mutablePlaying = MutableStateFlow(persistentMapOf<ClipId, Playback>())
    var lastTrim: TrimRange? = null

    override val playing: MutableStateFlow<out ImmutableMap<ClipId, Playback>> = mutablePlaying

    override fun play(
        id: ClipId,
        audioPath: String,
        trim: TrimRange,
        loop: Boolean,
    ) {
        lastTrim = trim
        mutablePlaying.update { it.put(id, Playback(TimeSource.Monotonic.markNow(), trim.length)) }
    }

    override fun endLoop(id: ClipId) = Unit

    override fun stop(id: ClipId) {
        mutablePlaying.update { it.remove(id) }
    }

    override fun stopAll() {
        mutablePlaying.update { it.clear() }
    }
}
