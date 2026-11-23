# Phase 0 capture spike: report

Date: 2026-11-22. Spike project: `resources/poc/clipit-spike`.

## Verdict

**Pass on the one device tested.** YouTube, YouTube Music and Firefox are all capturable with
`AudioPlaybackCapture` on a Pixel 10 Pro running Android 17, while the source app is in the
foreground and the recorder is in the background. No app was silent, so none of the three needs
the microphone fallback on this device.

The matrix is not complete. See "Not tested" below before treating the risk as closed.

## Device

| Device | Android | Build | Result |
|---|---|---|---|
| Pixel 10 Pro | 17 (API 37) | CP4A.261105.040.A1 | Tested, results below |
| Pixel 9 | 17 (API 37) | not recorded | Spike installs and records clean silence with nothing playing. No source app tested: the phone locked before the first take |

## Results, Pixel 10 Pro

All takes: phone speaker, media volume 12 of 25, screen on, source app in the foreground, take
stopped over adb without bringing the recorder forward. Format 44.1 kHz, 16 bit, stereo.

| Source app | Version | Result | Audible span | Peak | Clipped frames | Errors |
|---|---|---|---|---|---|---|
| YouTube | 21.46.522 | Pass | 12.10 s | 19674 (-4.4 dBFS) | 0 | none |
| YouTube Music | 9.46.55 | Pass | 13.70 s | 32768 (0.0 dBFS) | 5 | none |
| Firefox (MP3 URL) | 160.0.1 | Pass | 14.58 s | 29812 (-0.8 dBFS) | 0 | none |
| YouTube, second take | 21.46.522 | Pass | 11.15 s | 22166 (-3.4 dBFS) | 0 | none |

Doug also ran all three apps by hand on the same phone and confirmed by ear that each take
played back correctly. The one hand-run take still on the device measured 14.92 s, peak 32497
(-0.1 dBFS).

"Audible span" is from the first non-zero sample to the end of the take. Each take starts with
several seconds of zeros while the source app launches and buffers.

### Gaps

No sign of dropped audio. In every take the audio length matched wall-clock time to within
0.10 to 0.20 s, and that difference did not grow with take length (it is start-up latency):

| Take | Audio | Wall |
|---|---|---|
| YouTube | 27.19 s | 27.30 s |
| YouTube Music | 22.20 s | 22.36 s |
| Firefox | 23.78 s | 23.98 s |
| YouTube, second take | 21.44 s | 21.60 s |

Short runs of exact zeros do appear inside the audible span of some takes (up to 448 ms in the
second YouTube take, which was an ad). The frame counts say the recorder did not lose data, so
these are most likely silence in the source, but the source content was not known in advance and
this was not proven.

### Levels

Captured peaks sit close to full scale at media volume 12 of 25, and YouTube Music touched full
scale on 5 frames. That suggests the capture is taken before the device volume is applied, but
the zero-volume take that would confirm it did not happen (see below).

## Not tested

| Matrix row | Status |
|---|---|
| Low or zero volume | Not tested. Two attempts ran, but the media volume would not change over adb and stayed at 12, so both were ordinary takes |
| Wired or Bluetooth output | Not tested. Needs someone to connect a device |
| Screen off or locked | Not tested. Locking the phone over adb would have ended the session with no way to unlock it |
| Podcast app | Not tested. None installed on either phone |
| Chrome | Not tested. Not installed on the Pixel 10 Pro |
| Second vendor (for example Samsung) | Not tested. Both available phones are Pixels on Android 17 |
| Pixel 9 source apps | Not tested, phone was locked |

The screen-off row matters most for the product: recent Android versions end a screen
projection when the device locks, and the spike logs `MediaProjection.onStop` if that happens.
It is worth one manual take before Phase 4.

## Notes for Phase 1

- The consent dialog on Android 17 offers "Share one app" and "Share entire screen". The spike
  requests the default display so only the full-screen option applies.
- The order in the spec works as written on API 37: `startForeground`, then
  `getMediaProjection`, then register the callback, then build the `AudioRecord`.
- The spike used an `AudioRecord` buffer of four times the minimum size (2784 frames in total)
  and read in 50 ms chunks. No read errors were logged.
