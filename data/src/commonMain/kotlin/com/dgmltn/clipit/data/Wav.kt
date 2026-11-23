package com.dgmltn.clipit.data

import com.dgmltn.clipit.domain.AudioFormat
import com.dgmltn.clipit.domain.PcmAudio
import com.dgmltn.clipit.domain.TakeSink
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import okio.Buffer
import okio.FileSystem
import okio.Path
import okio.buffer
import okio.use

private const val HeaderSize = 44L
private const val BytesPerSample = 2

/** Streams 16-bit PCM into a WAV file, filling in the header's sizes when closed. */
class WavWriter(
    fileSystem: FileSystem,
    path: Path,
    private val format: AudioFormat,
) : TakeSink {
    private val handle = fileSystem.openReadWrite(path)
    private val sink = handle.sink(HeaderSize).buffer()
    private var sampleCount = 0L

    init {
        handle.resize(0)
        writeHeader()
    }

    val duration: Duration
        get() = (sampleCount.toDouble() / format.channels / format.sampleRate).seconds

    override fun write(
        samples: ShortArray,
        count: Int,
    ) {
        for (i in 0 until count) sink.writeShortLe(samples[i].toInt())
        sampleCount += count
    }

    override fun close() {
        sink.close()
        writeHeader()
        handle.close()
    }

    private fun writeHeader() {
        val dataSize = sampleCount * BytesPerSample
        val blockAlign = format.channels * BytesPerSample
        val header =
            Buffer()
                .writeUtf8("RIFF")
                .writeIntLe((HeaderSize - 8 + dataSize).toInt())
                .writeUtf8("WAVE")
                .writeUtf8("fmt ")
                .writeIntLe(16)
                .writeShortLe(1)
                .writeShortLe(format.channels)
                .writeIntLe(format.sampleRate)
                .writeIntLe(format.sampleRate * blockAlign)
                .writeShortLe(blockAlign)
                .writeShortLe(BytesPerSample * 8)
                .writeUtf8("data")
                .writeIntLe(dataSize.toInt())
        handle.write(0, header, HeaderSize)
    }
}

/** Reads a 16-bit PCM WAV file whole. */
fun readWav(
    fileSystem: FileSystem,
    path: Path,
): PcmAudio =
    fileSystem.source(path).buffer().use { source ->
        require(source.readUtf8(4) == "RIFF") { "$path is not a RIFF file" }
        source.skip(4)
        require(source.readUtf8(4) == "WAVE") { "$path is not a WAVE file" }
        var format: AudioFormat? = null
        while (true) {
            val chunk = source.readUtf8(4)
            val size = source.readIntLe().toLong() and 0xFFFFFFFFL
            when (chunk) {
                "fmt " -> {
                    source.skip(2)
                    val channels = source.readShortLe().toInt()
                    val sampleRate = source.readIntLe()
                    source.skip(6)
                    val bits = source.readShortLe().toInt()
                    require(bits == BytesPerSample * 8) { "$path is not 16-bit PCM" }
                    source.skip(size - 16)
                    format = AudioFormat(sampleRate = sampleRate, channels = channels)
                }
                "data" -> {
                    val samples =
                        ShortArray((size / BytesPerSample).toInt()) { source.readShortLe() }
                    return@use PcmAudio(checkNotNull(format) { "$path has no fmt chunk" }, samples)
                }
                else -> source.skip(size + (size and 1))
            }
        }
        @Suppress("UNREACHABLE_CODE") error("unreachable")
    }
