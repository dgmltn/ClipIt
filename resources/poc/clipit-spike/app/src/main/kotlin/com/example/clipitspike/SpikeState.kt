package com.example.clipitspike

import co.touchlab.kermit.Logger
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Process-wide state shared by the capture service and the screen. */
object SpikeState {
  private val logger = Logger.withTag("ClipItSpike")

  private val mutableLog = MutableStateFlow<ImmutableList<String>>(persistentListOf())
  val log: StateFlow<ImmutableList<String>> = mutableLog.asStateFlow()

  private val mutableRecording = MutableStateFlow(false)
  val recording: StateFlow<Boolean> = mutableRecording.asStateFlow()

  fun log(line: String) {
    logger.i { line }
    mutableLog.update { (it + line).toImmutableList() }
  }

  fun setRecording(recording: Boolean) {
    mutableRecording.value = recording
  }
}
