# data

Implements the `:domain` contracts.

- Room 3 database (`clips`, `drafts`) behind `RoomClipRepository` and `RoomDraftRepository`.
- WAV reading and writing with Okio. Drafts live in `files/audio/drafts`, saved clips in `files/audio/clips`. Trimming never rewrites a file.
- `DataStoreRecorderSettings`: last source, floating control switch and position.
- Android only: `AudioTrackSoundPlayer`, which plays each pad from memory so pads overlap.

Depends on `:domain`. Tests: `./gradlew :data:jvmTest` (in-memory Room, fake file system).
