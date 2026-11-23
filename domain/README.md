# domain

The app's vocabulary and contracts, in pure Kotlin.

- Models: `Clip`, `Draft`, `TrimRange`, `CaptureSource`, `RecorderState`, `Playback`.
- Contracts: `ClipRepository`, `DraftRepository`, `AudioLibrary`, `RecorderSettings`, `Recorder`, `SoundPlayer`.
- Logic: waveform peaks, the live level window, default clip names, time formatting.

Depends on nothing in the project. Tests: `./gradlew :domain:jvmTest`.
