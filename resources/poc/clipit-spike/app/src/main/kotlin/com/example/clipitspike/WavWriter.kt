package com.example.clipitspike

import java.io.Closeable
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val HEADER_SIZE = 44
private const val BYTES_PER_SAMPLE = 2

/** Streams 16-bit PCM to [file], filling in the WAV header sizes on [close]. */
class WavWriter(
  file: File,
  private val sampleRate: Int,
  private val channels: Int,
) : Closeable {
  private val output = RandomAccessFile(file, "rw")
  private var bytes = ByteBuffer.allocate(0).order(ByteOrder.LITTLE_ENDIAN)
  private var dataSize = 0L

  init {
    output.setLength(0)
    output.write(header())
  }

  fun write(
    samples: ShortArray,
    count: Int,
  ) {
    val size = count * BYTES_PER_SAMPLE
    if (bytes.capacity() < size) bytes = ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN)
    bytes.clear()
    bytes.asShortBuffer().put(samples, 0, count)
    output.write(bytes.array(), 0, size)
    dataSize += size
  }

  override fun close() {
    output.seek(0)
    output.write(header())
    output.close()
  }

  private fun header(): ByteArray {
    val blockAlign = channels * BYTES_PER_SAMPLE
    return ByteBuffer.allocate(HEADER_SIZE)
      .order(ByteOrder.LITTLE_ENDIAN)
      .put("RIFF".toByteArray())
      .putInt((HEADER_SIZE - 8 + dataSize).toInt())
      .put("WAVE".toByteArray())
      .put("fmt ".toByteArray())
      .putInt(16)
      .putShort(1)
      .putShort(channels.toShort())
      .putInt(sampleRate)
      .putInt(sampleRate * blockAlign)
      .putShort(blockAlign.toShort())
      .putShort((BYTES_PER_SAMPLE * 8).toShort())
      .put("data".toByteArray())
      .putInt(dataSize.toInt())
      .array()
  }
}
