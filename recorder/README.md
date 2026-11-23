# recorder

Everything about making a take.

- `commonMain`: the loop that copies PCM into a take and reports level (`recordTake`).
- `androidMain`: `CaptureService` (the foreground service that holds a capture session), `RecorderEngine` (the `Recorder` implementation), the device audio and microphone inputs, the New clip and Recording screens, the floating control drawn over other apps, and the "Clip recorded" notification.

The screens live in `androidMain` because asking for capture consent is Android's own flow.

Depends on `:domain` and `:design`. Tests: `./gradlew :recorder:jvmTest`.
