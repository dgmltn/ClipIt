package com.dgmltn.clipit.recorder

/** Blocks until PCM is available and returns how many samples it put in the buffer. */
fun interface PcmReader {
    /** Zero or less means the input has ended. */
    fun read(buffer: ShortArray): Int
}
