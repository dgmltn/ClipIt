package com.dgmltn.clipit.domain

private val NumberedName = Regex("""Clip (\d+)""")

/** "Clip N", one past the highest number already on the board. */
fun nextClipName(existing: Collection<String>): String {
    val highest =
        existing
            .mapNotNull { NumberedName.matchEntire(it)?.groupValues?.get(1)?.toIntOrNull() }
            .maxOrNull()
    return "Clip ${(highest ?: 0) + 1}"
}
