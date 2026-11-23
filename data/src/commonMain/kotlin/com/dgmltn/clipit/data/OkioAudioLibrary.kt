package com.dgmltn.clipit.data

import com.dgmltn.clipit.domain.AudioLibrary
import com.dgmltn.clipit.domain.PcmAudio
import com.dgmltn.clipit.domain.TrimRange
import com.dgmltn.clipit.domain.WaveformBuckets
import com.dgmltn.clipit.domain.audibleRange
import com.dgmltn.clipit.domain.computePeaks
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okio.Path.Companion.toPath

class OkioAudioLibrary(
    private val files: AudioFiles,
    private val io: CoroutineDispatcher,
) : AudioLibrary {
    override suspend fun audio(audioPath: String): PcmAudio =
        withContext(io) { readWav(files.fileSystem, audioPath.toPath()) }

    override suspend fun peaks(audioPath: String): List<Float> =
        computePeaks(audio(audioPath).samples, WaveformBuckets).toList()

    override suspend fun audibleRange(audioPath: String): TrimRange =
        withContext(io) { readWav(files.fileSystem, audioPath.toPath()).audibleRange() }
}
