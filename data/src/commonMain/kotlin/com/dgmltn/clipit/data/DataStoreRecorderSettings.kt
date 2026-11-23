package com.dgmltn.clipit.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.OverlayPosition
import com.dgmltn.clipit.domain.RecorderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class DataStoreRecorderSettings(private val store: DataStore<Preferences>) : RecorderSettings {
    override val lastSource: Flow<CaptureSource> =
        store.data
            .map {
                if (it[Source] == CaptureSource.Mic.storedName()) CaptureSource.Mic
                else CaptureSource.Device
            }
            .distinctUntilChanged()

    override val floatingControlOffered: Flow<Boolean> =
        store.data.map { it[FloatingControlOffered] ?: false }.distinctUntilChanged()

    override val floatingControlPosition: Flow<OverlayPosition?> =
        store.data
            .map { prefs ->
                val x = prefs[OverlayX]
                val y = prefs[OverlayY]
                if (x != null && y != null) OverlayPosition(x, y) else null
            }
            .distinctUntilChanged()

    override suspend fun setLastSource(source: CaptureSource) {
        store.edit { it[Source] = source.storedName() }
    }

    override suspend fun setFloatingControlOffered() {
        store.edit { it[FloatingControlOffered] = true }
    }

    override suspend fun setFloatingControlPosition(position: OverlayPosition) {
        store.edit {
            it[OverlayX] = position.x
            it[OverlayY] = position.y
        }
    }

    private companion object {
        val Source = stringPreferencesKey("last_source")
        val FloatingControlOffered = booleanPreferencesKey("floating_control_offered")
        val OverlayX = intPreferencesKey("overlay_x")
        val OverlayY = intPreferencesKey("overlay_y")
    }
}
