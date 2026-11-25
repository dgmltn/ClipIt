# ClipIt

A soundboard for Android that records its own sounds. Capture what another app is playing, or the
microphone, trim it down to the good part, and it becomes a pad you can tap.

<p>
  <img src="resources/screenshots/board.png" width="240" alt="The board: a grid of colored pads, each with a name and a length">
  <img src="resources/screenshots/new-clip.png" width="240" alt="New clip: a choice between recording device audio and the microphone">
  <img src="resources/screenshots/edit-clip.png" width="240" alt="Edit clip: a waveform with trim handles, a name field and six pad colors">
</p>

- **Record from other apps.** Device audio captures whatever is playing, so a line from a video
  or a few seconds of a song can go straight onto the board. Some apps block capture, and those
  record as silence.
- **Record without leaving the app you're in.** While a capture is running and ClipIt is in the
  background, a small floating control starts and stops takes on top of whatever is in front,
  once you've allowed ClipIt to display over other apps. Each take waits as a draft and opens for editing when you come back.
- **Trim by dragging.** A new recording has the silence at each end trimmed off already. Trimming
  never changes the recording, so Reset trim always brings all of it back.
- **Play.** Tap a pad to play it, tap another to cut over to that one, or hold a pad to loop it
  until you let go.

A take can be up to 60 seconds long. A new install starts with seven pads so the board isn't
empty. Everything stays on the phone: ClipIt has no account and no network permission.

## Install

Download the APK from the [latest release](https://github.com/dgmltn/ClipIt/releases/latest) and
open it on a phone running Android 10 or newer. Android will ask you to allow installs from your
browser or file manager the first time.

## Building

Requirements: JDK 17 and the Android SDK.

```sh
./gradlew :app-android:assembleDebug     # or :app-android:installDebug with a device attached
```

Tests and checks:

```sh
./gradlew allTests
./gradlew ktfmtCheck detekt
```

Dependency versions live in `gradle/libs.versions.toml`; `scripts/latest-versions.sh` prints the
latest stable version of each.

See [ARCHITECTURE.md](ARCHITECTURE.md) for the module layout and how a clip is made, and
[RELEASES.md](RELEASES.md) for making a release.

## Credits

The seven starter sounds are CC0 recordings. Their sources are listed in
[data/STARTER_SOUNDS.md](data/STARTER_SOUNDS.md).

## License

ClipIt is open source under the [Apache License 2.0](LICENSE).
