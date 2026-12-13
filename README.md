# FM Score

[![CI](https://github.com/florinmuscalu/FM_Score/actions/workflows/ci.yml/badge.svg)](https://github.com/florinmuscalu/FM_Score/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-API%2028%2B-3DDC84.svg)](#requirements)

An Android library that draws music notation and plays it back. One view renders the score, and one player sounds it
with piano samples or any of the 128 General MIDI instruments.

FM Score is the engine behind the *Real Ear Training*, *Real Music Dictation* and *Real Piano Keyboard* apps.

<p>
  <img src="docs/images/fur-elise.png" alt="Grand staff score of Für Elise with the playback cursor" width="300">
  <img src="docs/images/built-from-code.png" alt="Chords, beams, a triplet and a tie, built from code" width="300">
</p>

## Features

- **Notation rendering** with the SMuFL [Bravura](https://github.com/steinbergmedia/bravura) font: treble and bass
  clefs, grand staff with brace, key and time signatures, accidentals, chords, rests, ties, tuplets and beams.
- **Playback** of the score you are showing, with a progress cursor and optional measure ranges.
- **Instruments**: bundled piano samples, plus a SoundFont synth with the 128 General MIDI instruments (native
  code, C).
- **Live keys**: play and stop single notes, with sustain.
- **Offline rendering** of a performance to PCM audio, for export.
- **Touch**: pinch to zoom and pan on long scores.
- **JSON scores**: load a score from a JSON document (see [furelise.json](app/src/main/assets/furelise.json)).
- Java API, no Kotlin runtime needed.

## Requirements

- Android 9 (API 28) or newer.
- The AAR is about 34 MB because it carries the SoundFont and the piano samples.
- You do **not** need the NDK to use the library. Building it from source does (see [Build](#build-from-source)).

## Install

The library is served by [JitPack](https://jitpack.io/#florinmuscalu/FM_Score).

```gradle
// settings.gradle (or the top-level build.gradle)
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}

// app/build.gradle
dependencies {
    implementation 'com.github.florinmuscalu:FM_Score:VERSION'
}
```

Replace `VERSION` with the [latest release](https://github.com/florinmuscalu/FM_Score/releases/latest) tag.
The package is `io.github.florinmuscalu.fmscore` since 1.4.0. Earlier versions used `tech.zekon.FM_Score` (1.3.x) and `ro.florinm.FM_Score`
(before 1.3.0), so update your imports and layout tags when you upgrade.

## Quick start

Add the view to a layout:

```xml
<io.github.florinmuscalu.fmscore.FM_Score
    android:id="@+id/stave"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />
```

Configure it, add notes and play:

```java
FM_Score score = findViewById(R.id.stave);
score.setFirstStaveClef(FM_ClefValue.TREBLE);
score.setSecondStaveClef(FM_ClefValue.BASS);
score.setTimeSignature(FM_TimeSignatureValue._4, FM_TimeSignatureValue._4);
score.setKeySignature(FM_KeySignatureValue.DO);
score.setMultiRow(true);
score.setShowBrace(true);

// C5 half note, treble clef, voice 0
score.addStaveNote(new FM_Note(score, FM_NoteValue.DO, 5, FM_ClefValue.TREBLE,
        FM_Accidental.None, FM_DurationValue.NOTE_HALF, 0));

FM_ScorePlayer player = FM_ScorePlayer.getInstance(getApplicationContext());
player.LoadFromScore(score, 80);   // tempo in quarter notes per minute
player.setShowProgress(true);
player.Play();
```

Note names are fixed-do solfège: `DO RE MI FA SOL LA SI`.

To load a whole score from JSON, call `score.LoadFromJson(jsonObject)` and then `player.LoadFromScore(score, tempo)`.
The demo app in [`app/`](app/src/main/java/io/github/florinmuscalu/fmscoredemo) is a complete, runnable example: it loads a JSON
score, builds one from code ([ScaleExample.java](app/src/main/java/io/github/florinmuscalu/fmscoredemo/ScaleExample.java)), and
plays both with a tempo slider and an instrument picker.

### Instruments

```java
player.setInstrument(40);   // General MIDI program 0..127 (40 = violin)
player.playKey(FM_ScorePlayer.midiToKey(60));   // live note: middle C (keys are 1..88)
player.setSustain(true);
```

The SoundFont loads in the background. Check `player.isSoundFontReady()` before relying on it, or call
`player.preloadSoundFont()` early.

## Build from source

You need JDK 21, the Android SDK with `platforms;android-37.2`, and the **NDK 30.0.16248370** and **CMake 4.1.2**
packages (the SoundFont synth is native). [AGENTS.md](AGENTS.md) has the full, tested setup.

```bash
./gradlew :FM_Score:assembleRelease     # the library (.aar)
./gradlew :app:assembleDebug            # the demo app
./gradlew :FM_Score:testDebugUnitTest   # unit tests
```

## Repository layout

| Path | What it is |
|------|------------|
| `FM_Score/` | The library: notation model and renderer, audio player, native SoundFont synth. |
| `app/` | A demo app: JSON and code-built scores, playback, tempo and instruments. |

## Documentation

See the [Wiki](https://github.com/florinmuscalu/FM_Score/wiki) and the [CHANGELOG](CHANGELOG.md).

## Contributing

Bug reports and pull requests are welcome. Please open an [issue](https://github.com/florinmuscalu/FM_Score/issues)
first for larger changes. CI must pass (build and unit tests).

## License

[MIT](LICENSE). Bundled third-party components (Bravura, TinySoundFont, stb_vorbis, FluidR3Mono SoundFont) keep their
own licenses; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Support

If this library saves you time, you can support its development.

<a href="https://www.buymeacoffee.com/zekon" target="_blank"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-blue.png" alt="Buy Me A Coffee" style="height: 60px !important;width: 217px !important;" ></a>
