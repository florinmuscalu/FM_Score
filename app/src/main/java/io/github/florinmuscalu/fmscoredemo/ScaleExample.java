package io.github.florinmuscalu.fmscoredemo;

import java.util.Arrays;

import io.github.florinmuscalu.fmscore.FM_Accidental;
import io.github.florinmuscalu.fmscore.FM_BarNote;
import io.github.florinmuscalu.fmscore.FM_ClefValue;
import io.github.florinmuscalu.fmscore.FM_DurationValue;
import io.github.florinmuscalu.fmscore.FM_KeySignatureValue;
import io.github.florinmuscalu.fmscore.FM_Note;
import io.github.florinmuscalu.fmscore.FM_NoteValue;
import io.github.florinmuscalu.fmscore.FM_Score;
import io.github.florinmuscalu.fmscore.FM_TimeSignatureValue;

/** Builds a three-bar score from code: chords, beams, a triplet and a tie. */
final class ScaleExample {
    private static final int STAVE = 0;

    private ScaleExample() {
    }

    static void build(FM_Score score) {
        score.clearStaveNotes();
        score.setFirstStaveClef(FM_ClefValue.TREBLE);
        score.setTimeSignature(FM_TimeSignatureValue._4, FM_TimeSignatureValue._4);
        score.setKeySignature(FM_KeySignatureValue.DO);

        // Bar 1: a chord, two beamed eighths, a triplet, a quarter.
        chord(score,
                note(score, FM_NoteValue.DO, 4, FM_DurationValue.NOTE_QUARTER),
                note(score, FM_NoteValue.MI, 4, FM_DurationValue.NOTE_QUARTER));

        score.BeginBeam();
        beamed(score, FM_NoteValue.FA, 4);
        beamed(score, FM_NoteValue.SOL, 4);
        score.EndBeam();

        score.BeginTuplet("a3");
        score.BeginBeam();
        score.AddToTuplet(beamed(score, FM_NoteValue.LA, 4));
        score.AddToTuplet(beamed(score, FM_NoteValue.SI, 4));
        score.AddToTuplet(beamed(score, FM_NoteValue.DO, 5));
        score.EndBeam();
        score.EndTuplet();

        score.addStaveNote(stemDownNote(score, FM_NoteValue.RE, 5, FM_DurationValue.NOTE_QUARTER), STAVE);
        score.addStaveNote(new FM_BarNote(score));

        // Bar 2: a chord, then a half note tied into the next bar.
        chord(score,
                note(score, FM_NoteValue.SOL, 4, FM_DurationValue.NOTE_HALF),
                note(score, FM_NoteValue.SI, 4, FM_DurationValue.NOTE_HALF));
        tied(score, FM_NoteValue.MI, 5);
        score.addStaveNote(new FM_BarNote(score));

        // Bar 3: the end of the tie and a closing chord.
        tied(score, FM_NoteValue.MI, 5);
        chord(score,
                note(score, FM_NoteValue.DO, 4, FM_DurationValue.NOTE_HALF),
                note(score, FM_NoteValue.MI, 4, FM_DurationValue.NOTE_HALF),
                note(score, FM_NoteValue.DO, 5, FM_DurationValue.NOTE_HALF));
    }

    private static FM_Note note(FM_Score score, int note, int octave, int duration) {
        return new FM_Note(score, note, octave, FM_ClefValue.TREBLE, FM_Accidental.None, duration, 0);
    }

    /** For a single note above the middle line. */
    private static FM_Note stemDownNote(FM_Score score, int note, int octave, int duration) {
        return new FM_Note(score, note, octave, FM_ClefValue.TREBLE, FM_Accidental.None, duration, 0, false);
    }

    private static FM_Note beamed(FM_Score score, int note, int octave) {
        FM_Note n = note(score, note, octave, FM_DurationValue.NOTE_EIGHTH);
        score.AddToBeam(n);
        score.addStaveNote(n, STAVE);
        return n;
    }

    /** A half note that starts tie "1", or ends it on the second call. */
    private static void tied(FM_Score score, int note, int octave) {
        FM_Note n = stemDownNote(score, note, octave, FM_DurationValue.NOTE_HALF);
        score.AddToTie("1", n);
        score.addStaveNote(n, STAVE);
    }

    private static void chord(FM_Score score, FM_Note... notes) {
        Integer[] staves = new Integer[notes.length];
        Arrays.fill(staves, STAVE);
        score.addChord(Arrays.asList(notes), Arrays.asList(staves));
    }
}
