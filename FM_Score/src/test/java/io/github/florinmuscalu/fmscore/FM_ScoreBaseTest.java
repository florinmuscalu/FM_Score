package io.github.florinmuscalu.fmscore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

/**
 * Score loading, run on the local JVM. A {@link FM_ScoreBase} without a view builds the whole model;
 * only measuring and drawing need Android.
 *
 * <p>A key is: note/octave, duration, stem, tie, beam, tuplet, stave, voice, chord number.
 */
public class FM_ScoreBaseTest {

    private static String key(String note, String duration, String tie, String beam, String tuple, int chord) {
        return "[\"" + note + "\",\"" + duration + "\",\"up\",\"" + tie + "\",\"" + beam + "\",\"" + tuple + "\",\"0\",\"0\"," + chord + "]";
    }

    private static String note(String note, String duration, int chord) {
        return key(note, duration, "", "", "", chord);
    }

    private static JSONObject score(String... keys) throws JSONException {
        return new JSONObject("{\"clef\":[\"treble\"],\"timesignature\":\"3/8\",\"keysignature\":\"SOL\",\"keys\":["
                + String.join(",", keys) + "]}");
    }

    private static FM_ScoreBase load(String... keys) throws JSONException {
        FM_ScoreBase s = new FM_ScoreBase(null);
        assertEquals(0, s.LoadFromJson(score(keys)));
        return s;
    }

    private static int pitch(FM_ScoreBase s, int index) {
        return ((FM_Note) ((FM_Chord) s.getNote(index)).Notes.get(0)).getNote();
    }

    @Test
    public void signaturesAreRead() throws JSONException {
        FM_ScoreBase s = load(note("do/4", "q", 1));
        assertEquals(3, s.getTimeSignature_n());
        assertEquals(8, s.getTimeSignature_d());
        assertEquals(FM_KeySignatureValue.SOL, (int) s.getKeySignature());
    }

    @Test
    public void chordsFollowTheirNumbersNotTheirPosition() throws JSONException {
        FM_ScoreBase s = load(note("mi/4", "q", 3), note("do/4", "q", 1), note("re/4", "q", 2));
        assertEquals(FM_NoteValue.DO, pitch(s, 0));
        assertEquals(FM_NoteValue.RE, pitch(s, 1));
        assertEquals(FM_NoteValue.MI, pitch(s, 2));
    }

    @Test
    public void notesWithTheSameNumberFormOneChord() throws JSONException {
        FM_ScoreBase s = load(note("do/4", "q", 1), note("mi/4", "q", 1));
        assertEquals(1, s.getNoteCount());
        assertEquals(2, ((FM_Chord) s.getNote(0)).Notes.size());
    }

    @Test
    public void twoNotesOfTheSamePitchAreTied() throws JSONException {
        FM_ScoreBase s = load(key("do/4", "q", "1", "", "", 1), key("do/4", "q", "1", "", "", 2));
        assertEquals(1, s.Ties.size());
        assertTrue(s.Ties.get(0).s.isTieStart);
        assertTrue(s.Ties.get(0).e.isTieEnd);
    }

    @Test
    public void anUnfinishedTieDoesNotReachTheNextScore() throws JSONException {
        FM_ScoreBase s = load(key("do/4", "q", "1", "", "", 1));
        assertEquals(0, s.LoadFromJson(score(key("do/4", "q", "1", "", "", 1))));
        assertEquals(0, s.Ties.size());
    }

    @Test
    public void shortNotesAreBeamed() throws JSONException {
        FM_ScoreBase s = load(key("do/4", "8", "", "1", "", 1), key("re/4", "8", "", "1", "", 2));
        assertEquals(1, s.Beams.size());
    }

    @Test
    public void aBeamWithAQuarterNoteIsIgnored() throws JSONException {
        FM_ScoreBase s = load(key("do/4", "8", "", "1", "", 1), key("re/4", "q", "", "1", "", 2));
        assertEquals(0, s.Beams.size());
    }

    @Test
    public void tupletSizeIsCountedWhenNotGiven() throws JSONException {
        FM_ScoreBase s = load(key("do/4", "8", "", "", "a", 1), key("re/4", "8", "", "", "a", 2), key("mi/4", "8", "", "", "a", 3));
        assertEquals(1, s.Tuplets.size());
        assertEquals(3, s.Tuplets.get(0).size);
    }

    @Test
    public void aTupletOfOneNoteIsIgnored() throws JSONException {
        FM_ScoreBase s = load(key("do/4", "8", "", "", "a3", 1), note("re/4", "8", 2));
        assertEquals(0, s.Tuplets.size());
    }

    @Test
    public void jsonWithoutKeysIsRejected() throws JSONException {
        assertEquals(-1, new FM_ScoreBase(null).LoadFromJson(new JSONObject("{\"clef\":[\"treble\"]}")));
    }
}
