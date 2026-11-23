# Starter sounds

The seven sounds a new install starts with. The files are in `app-android/src/main/assets/starter`,
because only the application module's assets are packed into the APK. Every one is a
recording its source page offers under CC0 (public domain), so no attribution is required. The
sources are recorded here anyway, checked on 2026-11-22.

Each file was cut to length, faded at the ends, normalized to -1 dBFS and saved as 16-bit
44.1 kHz WAV, which is the only format the app reads.

| File | Source | Author | Cut from |
|---|---|---|---|
| `airhorn.wav` | https://bigsoundbank.com/pneumatic-horn-double-3-s1832.html | Joseph Sardin | 0.0 to 0.9 s |
| `rimshot.wav` | https://bigsoundbank.com/battery-joke-s0433.html | SimonLacelle | 0.0 to 3.0 s |
| `applause.wav` | https://bigsoundbank.com/applause-about-25-50-people-1-s0812.html | Joseph Sardin | 0.5 to 5.5 s |
| `door_knock.wav` | https://freesound.org/people/bakejt/sounds/725660/ | bakejt | whole clip, from the MP3 preview |
| `whoosh.wav` | https://bigsoundbank.com/whoosh-3-s1795.html | Joseph Sardin | whole clip |
| `ding.wav` | https://bigsoundbank.com/counter-bell-s0479.html | Joseph Sardin | 0.0 to 2.8 s |
| `crickets.wav` | https://bigsoundbank.com/field-cricket-s1020.html | Joseph Sardin | 2.0 to 7.0 s |

To add or replace one, put the WAV in that assets folder and list it in `StarterSounds` in
`AndroidDataPlatform.kt`. Existing installs are not changed: starter sounds are only added on an
install's first launch.
