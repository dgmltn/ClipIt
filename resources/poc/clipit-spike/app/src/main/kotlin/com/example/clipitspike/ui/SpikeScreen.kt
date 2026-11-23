package com.example.clipitspike.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.clipitspike.ui.theme.SpikePreview
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun SpikeScreen(
  log: ImmutableList<String>,
  recording: Boolean,
  onStart: () -> Unit,
  onStop: () -> Unit,
  onPlay: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier.safeDrawingPadding().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = onStart, enabled = !recording) { Text("Start") }
        Button(onClick = onStop, enabled = recording) { Text("Stop") }
        Button(onClick = onPlay, enabled = !recording) { Text("Play") }
      }
      val listState = rememberLazyListState()
      LaunchedEffect(log.size) {
        if (log.isNotEmpty()) listState.scrollToItem(log.lastIndex)
      }
      LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
        items(log) { line ->
          Text(text = line, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
        }
      }
    }
  }
}

@Preview
@Composable
private fun Preview_SpikeScreen_Idle() {
  SpikePreview(padding = 0.dp) {
    SpikeScreen(log = persistentListOf(), recording = false, onStart = {}, onStop = {}, onPlay = {})
  }
}

@Preview
@Composable
private fun Preview_SpikeScreen_Recording() {
  SpikePreview(padding = 0.dp) {
    SpikeScreen(
      log =
        persistentListOf(
          "Recording started: 44100 Hz, 2 ch, buffer 14144 frames",
          "audio 1s (wall 1.02s) peak 12034 (-8.7 dBFS)",
          "audio 2s (wall 2.02s) peak 0 (silent)",
        ),
      recording = true,
      onStart = {},
      onStop = {},
      onPlay = {},
    )
  }
}
