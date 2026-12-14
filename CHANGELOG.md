# Changelog

All notable changes to this project are documented here.
The format is based on Keep a Changelog, and this project uses Semantic Versioning (major.minor.patch).

## [1.4.3] - 2026-12-14

### Fixed
- The library builds on JitPack again; v1.4.2 has no JitPack download.

## [1.4.2] - 2026-12-14

### Fixed
- A chord now has one stem and one flag, instead of one per note stacked on top of each other.
- Chords with neighbouring notes (such as C and D) share one stem, with a head on each side, also when beamed.
- Chord spacing follows the zoom level.
- Demo: the single notes above the middle line in the code-built score have their stems down.

## [1.4.1] - 2026-12-13

### Changed
- Zoom buttons are sized in dp (48 dp) and sit in a strip below the score instead of on top of it.
- Builds with Gradle 9.9.4.

### Fixed
- A tuplet with a single note no longer crashes while drawing.
- Two scores loaded at the same moment no longer build over each other.

## [1.4.0] - 2026-12-13

### Changed
- **Breaking:** the Java package moved from `tech.zekon.FM_Score` to `io.github.florinmuscalu.fmscore`. Update your imports, layout tags and keep rules.
- `StopPlaying` now stops every sounding piano key, including keys held on a live keyboard. A song that ends by itself ends only its own notes.

### Fixed
- Stop now silences single piano notes that are still sounding.
- Chords and ties longer than about 7.75 s are played instead of staying silent.
- Loud chords no longer click.
- A score that fails to load no longer leaves playback stuck as "playing".
- Stopping or pressing keys while samples are still loading no longer crashes.
- Stopping and starting again at once no longer leaves two songs playing.
- An unfinished tie no longer affects the next score.
- `LoadFromJson` keeps chords in the order of their numbers, and resets the cursor and pan.
- The playback cursor is moved on the UI thread only.
- The player no longer keeps an Activity alive.

## [1.3.2] - 2026-12-13

### Added
- `FM_BarNote(FM_Score)` constructor, so apps can add bar lines when building a score from code.

### Changed
- Rewrote the demo app: score picker, instrument picker, tempo, Play/Stop, zoom controls, and a score built from code.

### Fixed
- A score loaded with `FM_Score.LoadFromJson` after the view was laid out is now drawn.
- Fixed a startup race where the first score load failed with a `NullPointerException` on fast devices, so Play did nothing until another score was loaded.

## [1.3.1] - 2026-12-12

### Added
- JitPack publishing for the library (`maven-publish` setup and `jitpack.yml`); the 1.3.0 tag could not be built there, so install from 1.3.1.
- GitHub Actions CI that builds the library and demo app and runs the unit tests.
- `THIRD_PARTY_NOTICES.md` with the licenses of Bravura, TinySoundFont, stb_vorbis and the FluidR3Mono SoundFont.

### Changed
- Rewrote the README: features, requirements, install, quick start, build steps.

## [1.3.0] - 2026-12-06

### Added
- SoundFont instruments: play scores and the live keyboard with any of the 128 General MIDI instruments through a bundled SoundFont and native synth (needs NDK 30.0.16248370 and CMake 4.1.2 to build).
- Chords and tied notes now play on the selected instrument too, not only single notes.
- Offline rendering of a performance with an instrument to audio (for export).
- Unit tests for note parsing.

### Changed
- **Breaking:** the Java package moved from `ro.florinm.FM_Score` to `tech.zekon.FM_Score`. Update your imports.
- Updated to Android Gradle Plugin 9.5.3, Gradle 9.9.3 and Android SDK 37.2.
- Playback timing no longer busy-waits, which saves battery and CPU.

### Fixed
- Stopping playback also silences the instrument, and pending note releases can no longer cut a later playback.
