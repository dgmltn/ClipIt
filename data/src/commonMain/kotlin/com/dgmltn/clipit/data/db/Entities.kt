package com.dgmltn.clipit.data.db

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "clips")
data class ClipEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorIndex: Int,
    /** File name under the clips directory. Clips made with "Save as new clip" share one. */
    val audioFile: String,
    val sampleRate: Int,
    val channels: Int,
    val durationMs: Long,
    val inMs: Long,
    val outMs: Long,
    /** Comma-separated 0..1 values, one per waveform bar. */
    val peaks: String,
    val sortIndex: Int,
    val createdAt: Long,
)

@Entity(tableName = "drafts")
data class DraftEntity(
    @PrimaryKey val id: String,
    /** File name under the drafts directory. */
    val audioFile: String,
    val sampleRate: Int,
    val channels: Int,
    val durationMs: Long,
    val source: String,
    val createdAt: Long,
)
