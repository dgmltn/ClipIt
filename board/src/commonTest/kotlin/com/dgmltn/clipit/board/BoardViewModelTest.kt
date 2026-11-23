package com.dgmltn.clipit.board

import com.dgmltn.clipit.domain.AudioFormat
import com.dgmltn.clipit.domain.Clip
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.ClipRepository
import com.dgmltn.clipit.domain.Draft
import com.dgmltn.clipit.domain.Playback
import com.dgmltn.clipit.domain.SoundPlayer
import com.dgmltn.clipit.domain.TrimRange
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class BoardViewModelTest {
    private val airhorn = clip("airhorn")
    private val ding = clip("ding")
    private val player = RecordingPlayer()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun clip(name: String) =
        Clip(
            id = ClipId(name),
            name = name,
            colorIndex = 0,
            audioPath = "/clips/$name.wav",
            format = AudioFormat(sampleRate = 44_100, channels = 2),
            duration = 3.seconds,
            trim = TrimRange.full(3.seconds),
            peaks = persistentListOf(),
            sortIndex = 0,
            createdAt = Instant.DISTANT_PAST,
        )

    /** A board that is on screen, so its state is being collected. */
    private fun TestScope.board(editing: Boolean = false): BoardViewModel {
        val viewModel = BoardViewModel(editing, Board(airhorn, ding), player)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }
        return viewModel
    }

    private fun playing(): Set<String> = player.playing.value.keys.map { it.value }.toSet()

    @Test
    fun tappingAPadPlaysIt() = runTest {
        board().onPadClick(airhorn.id)

        assertEquals(setOf("airhorn"), playing())
    }

    @Test
    fun tappingAnotherPadStopsTheOneThatWasPlaying() = runTest {
        val board = board()
        board.onPadClick(airhorn.id)

        board.onPadClick(ding.id)

        assertEquals(setOf("ding"), playing())
    }

    @Test
    fun tappingThePlayingPadStopsIt() = runTest {
        val board = board()
        board.onPadClick(airhorn.id)

        board.onPadClick(airhorn.id)

        assertEquals(emptySet(), playing())
    }

    @Test
    fun holdingAPadLoopsItAndLettingGoStopsItAtOnce() = runTest {
        val board = board()

        board.onPadHold(airhorn.id)
        assertTrue(player.playing.value.getValue(airhorn.id).looping)

        board.onPadRelease(airhorn.id)
        assertEquals(emptySet(), playing())
    }

    @Test
    fun liftingTheFingerAfterATapLetsThePadPlayOn() = runTest {
        val board = board()
        board.onPadClick(airhorn.id)

        board.onPadRelease(airhorn.id)

        assertEquals(setOf("airhorn"), playing())
    }

    @Test
    fun holdingAPadAlsoStopsWhateverWasPlaying() = runTest {
        val board = board()
        board.onPadClick(ding.id)

        board.onPadHold(airhorn.id)

        assertEquals(setOf("airhorn"), playing())
    }

    @Test
    fun inEditModeAPadOpensItsActionsAndStaysSilent() = runTest {
        val board = board(editing = true)

        board.onPadClick(airhorn.id)
        board.onPadHold(airhorn.id)

        assertEquals(emptySet(), playing())
        assertEquals(airhorn.id, board.state.value.selected?.id)
    }
}

private class Board(vararg clips: Clip) : ClipRepository {
    private val clips = MutableStateFlow(clips.toList())

    override fun observeClips(): Flow<List<Clip>> = clips

    override suspend fun clip(id: ClipId): Clip? = clips.value.firstOrNull { it.id == id }

    override suspend fun saveDraft(
        draft: Draft,
        name: String,
        colorIndex: Int,
        trim: TrimRange,
    ): Clip = error("unused")

    override suspend fun update(clip: Clip) = Unit

    override suspend fun saveAsNew(clip: Clip): Clip = clip

    override suspend fun duplicate(id: ClipId): Clip? = null

    override suspend fun delete(id: ClipId) = Unit

    override suspend fun move(
        id: ClipId,
        toIndex: Int,
    ) = Unit

    override suspend fun nextName(): String = "Clip 1"
}

private class RecordingPlayer : SoundPlayer {
    private val mutablePlaying = MutableStateFlow(persistentMapOf<ClipId, Playback>())

    override val playing: StateFlow<ImmutableMap<ClipId, Playback>> = mutablePlaying

    override fun play(
        id: ClipId,
        audioPath: String,
        trim: TrimRange,
        loop: Boolean,
    ) {
        mutablePlaying.update {
            it.put(id, Playback(TimeSource.Monotonic.markNow(), trim.length, looping = loop))
        }
    }

    override fun stop(id: ClipId) {
        mutablePlaying.update { it.remove(id) }
    }

    override fun stopAll() {
        mutablePlaying.update { it.clear() }
    }
}
