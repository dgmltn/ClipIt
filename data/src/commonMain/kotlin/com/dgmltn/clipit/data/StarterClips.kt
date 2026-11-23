package com.dgmltn.clipit.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import co.touchlab.kermit.Logger
import com.dgmltn.clipit.data.db.ClipDao
import com.dgmltn.clipit.domain.Clip
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.TrimRange
import com.dgmltn.clipit.domain.WaveformBuckets
import com.dgmltn.clipit.domain.computePeaks
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.first
import okio.Source
import okio.buffer
import okio.use

/** A sound that ships with the app: a 16-bit PCM WAV the platform can open by [fileName]. */
data class StarterSound(
    val name: String,
    val colorIndex: Int,
    val fileName: String,
)

/**
 * Puts the bundled sounds on the board the first time the app runs. After that they are ordinary
 * pads: a deleted one never comes back.
 */
class StarterClips(
    private val sounds: List<StarterSound>,
    private val open: (fileName: String) -> Source,
    private val clips: ClipDao,
    private val files: AudioFiles,
    private val store: DataStore<Preferences>,
    private val clock: Clock,
) {
    private val logger = Logger.withTag("StarterClips")

    suspend fun addOnFirstLaunch() {
        if (store.data.first()[Added] == true) return
        // Marked first: a sound that fails to load must not be retried on every launch.
        store.edit { it[Added] = true }
        sounds.forEach { sound ->
            runCatching { add(sound) }
                .onFailure { logger.e(it) { "Could not add the starter sound ${sound.name}" } }
        }
    }

    private suspend fun add(sound: StarterSound) {
        val id = ClipId(Uuid.random().toString())
        val path = files.clip("${id.value}.wav")
        open(sound.fileName).use { source ->
            files.fileSystem.sink(path).buffer().use { it.writeAll(source) }
        }
        val audio = readWav(files.fileSystem, path)
        val clip =
            Clip(
                id = id,
                name = sound.name,
                colorIndex = sound.colorIndex,
                audioPath = path.toString(),
                format = audio.format,
                duration = audio.duration,
                // Already cut to length, so nothing is trimmed: a fading tail is part of the sound.
                trim = TrimRange.full(audio.duration),
                peaks = computePeaks(audio.samples, WaveformBuckets).toList().toImmutableList(),
                sortIndex = clips.all().size,
                createdAt = clock.nowStorable(),
            )
        clips.upsert(clip.toEntity())
    }

    private companion object {
        val Added = booleanPreferencesKey("starter_clips_added")
    }
}
