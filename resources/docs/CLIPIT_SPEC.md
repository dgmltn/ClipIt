# ClipIt: Build Spec

An Android-only soundboard app. You record audio (what is playing on the device, or the microphone), trim it into short clips, and play them back from a board of pads. Recording can be controlled from a floating button so you can start and stop while another app (YouTube, YouTube Music) is in the foreground.

Design reference (Claude Design canvas, source of truth for visuals and copy):
https://claude.ai/artifact/8sQC1gM2GyT41TnF334fmC

## Developer preferences

- Kotlin, Android, Jetpack Compose, clean architecture.
- Prefer Kotlin Multiplatform libraries and dependencies where they exist (kotlinx-coroutines, kotlinx-serialization, Okio, Room KMP or SQLDelight, Koin, Compose Multiplatform navigation). The app is Android-only, but keep domain and data logic in `commonMain` where practical and put anything touching `AudioRecord`, `MediaProjection`, `WindowManager`, services and notifications in `androidMain` behind interfaces.
- The goal is beautiful, beautifully simple UX. Do not add features or screens that are not in this spec without asking.
- Min SDK 29 (required by AudioPlaybackCapture). Target the current SDK.
- Never use em dashes in any text written for the developer (docs, comments, commit messages, UI copy).

---

## Phase 0: Capture spike (do this first, gate everything else on it)

Goal: prove we can record audio from YouTube and YouTube Music while the user is in those apps. The risk is that a source app can opt out of capture, so this must be tested empirically before any other work.

Build this as a throwaway standalone project (`clipit-spike`), not inside the real app.

### Spike scope

- One Compose screen: Start, Stop, Play buttons, and a scrolling text log.
- Request `RECORD_AUDIO` at runtime.
- Launch `MediaProjectionManager.createScreenCaptureIntent()` and handle the result.
- Foreground service with `foregroundServiceType="mediaProjection"`. Call `startForeground()` first, then `getMediaProjection()` inside the service.
- Register a `MediaProjection.Callback` before creating the `AudioRecord` (required on Android 14+).
- `AudioRecord` built with `AudioPlaybackCaptureConfiguration`:

```kotlin
val config = AudioPlaybackCaptureConfiguration.Builder(mediaProjection)
    .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
    .addMatchingUsage(AudioAttributes.USAGE_GAME)
    .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
    .build()

val format = AudioFormat.Builder()
    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
    .setSampleRate(44_100)
    .setChannelMask(AudioFormat.CHANNEL_IN_STEREO)
    .build()

val record = AudioRecord.Builder()
    .setAudioFormat(format)
    .setAudioPlaybackCaptureConfig(config)
    .build()
```

- Read PCM on a background coroutine, write straight to a WAV file on disk (do not hold the whole recording in memory).
- Log the peak amplitude once per second. A silent source must be obvious as zeros in the log.
- Play the WAV back inside the app.

### Manifest

```
RECORD_AUDIO
FOREGROUND_SERVICE
FOREGROUND_SERVICE_MEDIA_PROJECTION
POST_NOTIFICATIONS
```

Service declared with `android:foregroundServiceType="mediaProjection"`.

### Test matrix

Record about 10 seconds from each, with the app switched away from the recorder while recording:

- YouTube
- YouTube Music
- A browser video and a podcast app, for comparison
- Phone speaker, wired or Bluetooth output, and low or zero volume (do not assume how volume affects the captured level; measure it)
- Screen off or app backgrounded
- At least two devices or vendors if available (for example Pixel and Samsung)

### Pass criteria

About 10 seconds of audible, clean audio from each target app, no gaps, recording continuing while another app is in the foreground.

### Deliverable

A short written report: per app and per device, pass or fail, peak levels, and any errors. If an app is silent, say so plainly. That app is then served by the microphone fallback.

Do not start Phase 1 until the report exists.

---

## Phases after the spike

1. **Core:** domain models, storage, recorder service (device audio and mic), peaks computation.
2. **Board:** pad grid and playback.
3. **Edit clip:** waveform, trim, name, color, save.
4. **Floating control and notification.**
5. **Edit mode, duplicate, delete, polish.**

---

## Product behavior

### Navigation

Board is the home screen. There is no bottom tab bar.

```
Board
  pencil button (top bar) -> Board edit mode
  tap pad -> plays the clip (never navigates)

Board edit mode
  "Done" -> Board
  "New clip" tile (only exists here) -> New clip (source picker)
  tap pad -> bottom sheet for that clip
      Edit clip -> Edit clip (existing)
      Duplicate
      Delete (confirm)

New clip (source picker)
  back arrow -> Board
  "Start capture" -> Recording

Recording
  stop button -> Edit clip (new recording)
  discard (x) button -> Board
  back arrow -> Board

Edit clip (new recording)
  X icon (not a back arrow) -> Discard prompt
  "Save to board" -> Board

Edit clip (existing)
  back arrow -> Board edit mode
  "Save changes" or "Save as new clip" -> Board

Discard prompt
  "Keep editing" -> Edit clip
  "Discard" -> Board
```

### Screens

**Board.** Title "ClipIt". Two-column grid of pastel pads. Each pad: play icon (pause icon while playing), name, duration. Playing state: pause icon, a progress bar along the bottom edge, inner ring. Tapping a playing pad stops it. Pads can overlap and retrigger. Pencil icon button in the top bar enters edit mode. No "New clip" tile on this screen.

**Board edit mode.** Title "Edit board", "Done" button. Every pad shows a pencil badge. "New clip" dashed tile appears at the end of the grid. Tapping a pad opens a bottom sheet over a scrim, with the selected pad kept above the scrim. Sheet: swatch, name, duration, then Edit clip, Duplicate, Delete (Delete in the destructive color).

**New clip (source picker).** Title "New clip", back arrow. Section label "Record from". Two radio cards:
- "Device audio": "Whatever is playing in other apps" (default)
- "Microphone": "Your voice or the room"
Helper text under the cards: "Android will ask permission to capture audio from other apps. Some apps block it." Then the "Floating control" switch row ("Start and stop from any app") and a coral "Start capture" button. The last chosen source is remembered.

**Recording.** Title "Recording", back arrow. Status line "Capturing device audio" (or "Recording microphone") with a coral dot. Large timer in `m:ss.t` format. Live level waveform of the last 48 values. Floating control switch row. Controls: discard (x) on the left, large coral stop button in the center.

**Edit clip.** Title "Edit clip".
- New recording: X icon (opens the discard prompt), name field defaults to "Clip 1", primary button "Save to board".
- Existing clip: back arrow, name field holds the clip name, primary button "Save changes" plus secondary "Save as new clip".
- Waveform card (56 bars) with two draggable trim handles. Selected region bright, the rest dimmed. Playhead line. Below: "In 0:01.2", a duration chip ("3.6 s"), "Out 0:04.8".
- Preview play button and "Reset trim".
- Name text field (labelled "Name").
- Six color swatches (pad color).

**Discard prompt.** Alert dialog: "Discard this clip?" / "The recording will be deleted and can't be recovered." Actions: "Keep editing", "Discard".

**Floating control.** Two states drawn over another app:
- Idle bubble: 56dp dark circle with a coral dot. Tap starts a clip.
- Recording pill: coral dot, timer, 44dp coral stop button.

**Clip recorded notification.** Heads-up notification: "ClipIt", "now", title "Clip recorded", text "0:07 captured. Tap to trim and save." Actions: "Trim", "Discard". Tapping the notification or "Trim" opens Edit clip (new recording) for the draft.

---

## Recording model

- A **capture session** starts from the app (needs an Activity for the system consent dialog). A foreground service owns it.
- Within one session the user can record several clips. For device audio, keep the `MediaProjection` alive for the whole session and create a new `AudioRecord` per clip. Android 14+ projection tokens are single use, so a new session needs consent again.
- Microphone source: plain `AudioRecord` with `MediaRecorder.AudioSource.MIC` (consider `UNPROCESSED` to avoid auto gain). Foreground service type `microphone` (`FOREGROUND_SERVICE_MICROPHONE`). On Android 14+ the mic foreground service must be started while the app is visible, so the session still begins in the app.
- The service exposes a `StateFlow<RecorderState>` (idle, recording with elapsed time and recent levels). Both the app UI and the floating control observe it.
- When a clip is stopped from the floating pill, the app is not in the foreground. Save the take as an unsaved **draft** and post the "Clip recorded" notification. The draft persists until the user saves or discards it. Draft location: app-private storage, separate from saved clips.
- Source is a sealed type in the domain layer:

```kotlin
sealed interface CaptureSource { data object Device : CaptureSource; data object Mic : CaptureSource }
```

## Floating control (overlay)

- Requires `SYSTEM_ALERT_WINDOW` ("Display over other apps"). Guide the user to grant it when they turn the Floating control switch on.
- Hosted by the foreground service using `WindowManager` with `TYPE_APPLICATION_OVERLAY`.
- Compose inside a service needs a manually supplied `LifecycleOwner`, `ViewModelStoreOwner` and `SavedStateRegistryOwner` on the `ComposeView`. Budget time for this.
- Keep it small: idle bubble and recording pill only. No editing from the overlay.

## Waveform and peaks

- Live meter: for each PCM chunk read (about every 50 ms) compute peak or RMS normalized to 0..1. Keep the last 48 values in a `StateFlow<List<Float>>`.
- Edit waveform: split the samples into N buckets and take the max absolute value per bucket, divided by 32768. Pure Kotlin, put it in `commonMain` and unit test it:

```kotlin
fun computePeaks(samples: ShortArray, buckets: Int): FloatArray {
    val size = samples.size / buckets
    return FloatArray(buckets) { i ->
        var peak = 0
        for (j in i * size until (i + 1) * size) peak = maxOf(peak, abs(samples[j].toInt()))
        peak / 32768f
    }
}
```

- Apply a square root or log curve before drawing so quiet clips are not flat.
- Compute peaks once at save time and store them with the clip metadata. Keeping the original as WAV or raw PCM means they can always be regenerated without decoding.
- Draw with a Compose `Canvas`. Trim handle x-position maps to a sample index (`x / width * sampleCount`) and is stored as milliseconds.

## Data model (sketch)

```kotlin
data class Clip(
    val id: String,
    val name: String,
    val colorIndex: Int,          // index into the six pad colors
    val audioPath: String,        // original WAV, never modified by trimming
    val sampleRate: Int,
    val channels: Int,
    val durationMs: Long,         // original length
    val inMs: Long,               // trim start
    val outMs: Long,              // trim end
    val peaks: FloatArray,
    val sortIndex: Int,
    val createdAt: Long,
)
```

- Trimming is non-destructive: only `inMs` and `outMs` change. "Reset trim" works even after saving.
- "Save as new clip" copies the metadata (and may share the original audio file) with a new id.
- Drafts are Clips not yet inserted into the board table, or a separate `Draft` record with the same fields.

## Playback

- Pads must support overlapping playback and retrigger.
- `SoundPool` has the lowest latency but a small per-sound size limit. If clips exceed it, use `AudioTrack` (static mode) or media3. Decide after measuring typical clip sizes.
- Play only the `inMs..outMs` slice.

## Architecture

Clean architecture, feature-oriented modules (suggested):

- `domain`: `Clip`, `CaptureSource`, repositories, use cases (`SaveClip`, `TrimClip`, `DeleteClip`, `DuplicateClip`, `ComputePeaks`), interfaces `AudioCapture`, `SoundPlayer`.
- `data`: Room KMP or SQLDelight for metadata, Okio for files.
- `androidMain`: `PlaybackCaptureRecorder`, `MicRecorder`, `CaptureService`, `OverlayController`, notification helper, `SoundPool`/`AudioTrack` player.
- `ui`: Compose screens, state-holder ViewModels, one per screen.

---

## Design tokens

Dark theme only for v1.

| Token | Value |
|---|---|
| Background | `#121110` |
| Surface | `#1C1A18` |
| Surface raised / sheet | `#262320` |
| Selected / pill indicator | `#3D352D` |
| Text | `#F2EEE8` |
| Muted text | `#A39C92` |
| Record accent (coral) | `#FF6B4A` |
| Destructive text | `#FF8A70` |
| Dark text on pads | `#1A1714` |

Pad colors (index 0..5, also used in the color picker): peach `#F2B8A0`, sand `#E8D08A`, sage `#A9D6A0`, teal `#8FCFD0`, periwinkle `#A9B8EE`, orchid `#D9A9E0`. The Board mock also uses lime `#C9D98F` for a seventh pad; either add it as a seventh swatch or reuse colors.

Type: Inter for text, Space Grotesk for titles and the timer (tabular numerals). Titles 32sp, semibold. Pad name 17sp semibold.

Shape: pads radius 28dp, cards 24dp, sheets 28dp top corners, pill buttons fully rounded. Minimum touch target 44dp (48dp for toolbar buttons). Coral is reserved for recording actions only.

Do not draw a fake status bar or gesture pill. Respect system insets.

## Decisions (settled 2026-11-22)

- Floating control: draggable, and it remembers its position.
- Maximum take length: 60 seconds. Recording stops itself there.
- Default names: "Clip 1", "Clip 2", counting on from the highest number on the board.
- Pad reorder: long-press and drag in edit mode.
- Floating control switch (changed 2026-11-22): removed. The control appears on its own whenever a capture is running and ClipIt is not in front, for device audio and microphone alike. The screens above still describe the old switch row.
- Out of scope for v1: rolling "save the last 30 seconds" buffer, mixing device audio and mic, iOS.
