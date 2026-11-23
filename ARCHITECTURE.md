# Architecture

ClipIt is an Android-only soundboard built as a Kotlin Multiplatform project. Modules are split by feature. The spec and the Phase 0 capture report are in `resources/docs`, the design mockups in `resources/design`.

| Module | Purpose |
|---|---|
| `:domain` | Models, repository and platform contracts, pure audio logic |
| `:data` | Room database, WAV files, settings, and the Android sound player |
| `:design` | Theme, fonts, icons and shared components |
| `:board` | Board and Edit board screens |
| `:recorder` | Capture service, recorder engine, New clip and Recording screens, floating control, notification |
| `:editor` | Edit clip screen |
| `:app` | Navigation, DI assembly, root composable |
| `:app-android` | Application and activity |

```mermaid
graph TD
    app-android --> app
    app --> board
    app --> editor
    app --> recorder
    app --> data
    app --> design
    board --> design
    editor --> design
    recorder --> design
    board --> domain
    editor --> domain
    recorder --> domain
    design --> domain
    data --> domain
```

## Deviations from the usual module shape

- `:app` and the recorder's screens are in `androidMain`, not `commonMain`. Android is the only target and the capture consent flow cannot be written in common code.
- `:board`, `:editor`, `:design` and `:app` have no `jvm()` target. `:domain`, `:data` and `:recorder` do, for fast tests.

## How a clip is made

1. New clip asks Android for microphone permission and, for device audio, screen capture consent, then starts `CaptureService`.
2. The service opens a session on `RecorderEngine` and starts the first take. PCM is streamed to a WAV file in the drafts folder.
3. When the take stops (stop button, floating pill, or the 60 second limit) it becomes a `Draft`.
4. If the app is showing, Edit clip opens on the draft. Otherwise a "Clip recorded" notification is posted, and any drafts still waiting open one after another the next time the board is on screen.
5. Saving moves the WAV to the clips folder and adds a pad. Trim is stored as two times and never changes the file.

The floating control has no switch. It shows whenever a capture session is open and the app is not in front, provided the user has allowed drawing over other apps. A take stopped from it leaves the session open, so the bubble can start another one. A take stopped inside the app ends the session, and so does returning to the app with no take running.
