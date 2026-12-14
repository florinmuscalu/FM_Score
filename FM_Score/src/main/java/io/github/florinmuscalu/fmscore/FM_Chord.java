package io.github.florinmuscalu.fmscore;

import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;

import java.util.ArrayList;
import java.util.List;

public class FM_Chord extends FM_BaseNote {
    public List<FM_BaseNote> Notes;

    FM_Chord(FM_ScoreBase Score) {
        super(FM_NoteType.CHORD, Score);
        this.Notes = new ArrayList<>();
        duration = FM_DurationValue.NOTE_WHOLE;
    }

    void addNote(FM_BaseNote note){
        Notes.add(note);
        if (FM_Const.getDurationMs(note.duration) > FM_Const.getDurationMs(duration))
            duration = note.duration;
    }

    void Compute() {
        FM_BaseNote tmp;

        // Compute() runs again after every zoom change, so it starts from unpadded notes.
        for (FM_BaseNote n : Notes) {
            n.setPaddingLeft(score.score == null ? 0 : FM_Const.dpTOpx(score.score.getContext(), 4));
            n.setPaddingNote(0);
            n.setPaddingDot(0);
            if (n instanceof FM_Note) {
                ((FM_Note) n).stemShiftUp = 0;
                ((FM_Note) n).stemShiftDown = 0;
            }
        }
        boolean[] shifted = new boolean[Notes.size()];   // heads moved to the right column

        /*
        Fist step is to sort the notes in the chord by staff.
        If they belong to the same staff, sort them by Displacement (by note, basically).
         */
        for (int i = 0; i < Notes.size() - 1; i++)
            for (int j = i + 1; j < Notes.size(); j++) {
                if ((Notes.get(i).stave > Notes.get(j).stave) || (Notes.get(i).stave == Notes.get(j).stave && Notes.get(i).getDisplacement() <= Notes.get(j).getDisplacement())) {
                    tmp = Notes.get(i);
                    Notes.set(i, Notes.get(j));
                    Notes.set(j, tmp);
                }
            }

        /*
        if the distance between any two notes is 0, remove accidental and/or dot from the second note.
         */
        for (int i = 0; i < Notes.size(); i++)
            for (int j = i + 1; j < Notes.size(); j++) {
                int distance = Math.abs(FM_Const.distanceBetweenNotes(Notes.get(i), Notes.get(j)));
                if (distance == 0) {
                    Notes.get(j).RemoveAccidental();      //remove accidental
                    if (Notes.get(i).duration == Notes.get(j).duration && Notes.get(i).duration > 50) {
                        Notes.get(i).displacedot = 1;
                        Notes.get(j).displacedot = -1;
                        Notes.get(j).duration = Notes.get(j).duration;// - 50;
                    }
                }
            }

        /*
        Get the maximum width without the DOT
         */
        float maxW = 0;
        float w;
        for (int i = 0; i < Notes.size(); i++) {
            w = Notes.get(i).WidthNoDotNoStem() - Notes.get(i).WidthNoteNoStem() / 2f;
            if (w > maxW) maxW = w;
        }

        //Step 4
        //Pad the notes to have the same width, without the DOT (aligning them)
        for (int i = 0; i < Notes.size(); i++) {
            w = Notes.get(i).WidthNoDotNoStem() - Notes.get(i).WidthNoteNoStem() / 2f;
            Notes.get(i).setPaddingLeft(maxW - w);
        }

        for (int i = 0; i < Notes.size(); i++)
            for (int j = i + 1; j < Notes.size(); j++) {
                int distance = Math.abs(FM_Const.distanceBetweenNotes(Notes.get(i), Notes.get(j)));

                //Step 5
                //if the distance between the notes is 0, line them up
                if (distance == 0) {
                    int ni = 0;
                    int nj = 0;
                    if (Notes.get(i).duration == FM_DurationValue.NOTE_WHOLE || Notes.get(i).duration == FM_DurationValue.NOTE_WHOLE_D) ni = 1;
                    if (Notes.get(i).duration == FM_DurationValue.NOTE_HALF || Notes.get(i).duration == FM_DurationValue.NOTE_HALF_D) ni = 2;
                    if (Notes.get(i).duration == FM_DurationValue.NOTE_QUARTER || Notes.get(i).duration == FM_DurationValue.NOTE_EIGHTH || Notes.get(i).duration == FM_DurationValue.NOTE_SIXTEENTH || Notes.get(i).duration == FM_DurationValue.NOTE_THIRTY_SECOND) ni = 3;
                    if (Notes.get(i).duration == FM_DurationValue.NOTE_QUARTER_D || Notes.get(i).duration == FM_DurationValue.NOTE_EIGHTH_D || Notes.get(i).duration == FM_DurationValue.NOTE_SIXTEENTH_D || Notes.get(i).duration == FM_DurationValue.NOTE_THIRTY_SECOND_D) ni = 4;

                    if (Notes.get(j).duration == FM_DurationValue.NOTE_WHOLE || Notes.get(j).duration == FM_DurationValue.NOTE_WHOLE_D) nj = 1;
                    if (Notes.get(j).duration == FM_DurationValue.NOTE_HALF || Notes.get(j).duration == FM_DurationValue.NOTE_HALF_D) nj = 2;
                    if (Notes.get(j).duration == FM_DurationValue.NOTE_QUARTER || Notes.get(j).duration == FM_DurationValue.NOTE_EIGHTH || Notes.get(j).duration == FM_DurationValue.NOTE_SIXTEENTH || Notes.get(j).duration == FM_DurationValue.NOTE_THIRTY_SECOND) nj = 3;
                    if (Notes.get(j).duration == FM_DurationValue.NOTE_QUARTER_D || Notes.get(j).duration == FM_DurationValue.NOTE_EIGHTH_D || Notes.get(j).duration == FM_DurationValue.NOTE_SIXTEENTH_D || Notes.get(j).duration == FM_DurationValue.NOTE_THIRTY_SECOND_D) nj = 4;

                    if (ni == 1 || ni != nj) {
                        //float all_width = (Notes.get(i).Width() - Notes.get(i).WidthAccidental() + Notes.get(j).Width()) / 2f;
                        float all_width = (Notes.get(i).WidthNote() + Notes.get(j).WidthNote()) / 2f;
                        if (Notes.get(i).duration < Notes.get(j).duration) {        //the note with the higher duration (or with a dot) should be to the right
                            all_width = all_width * 0.5f;
                        } else {
                            all_width = -all_width * 0.5f;
                        }
                        Notes.get(i).setPaddingLeft(Notes.get(i).getPaddingLeft() - all_width);      //pad the dot on first note
                        Notes.get(j).setPaddingLeft(Notes.get(j).getPaddingLeft() + all_width);    //pad the note on the second note
                        if (Notes.get(i).stem_up == Notes.get(j).stem_up) Notes.get(j).stem_up = !Notes.get(j).stem_up;
                    }
                }

                //Step 6
                //if the distance between the notes is 1, move the higher one to the other side of the stem
                if (distance == 1 && !shifted[i]) {
                    FM_BaseNote low = Notes.get(i);
                    FM_BaseNote high = Notes.get(j);
                    float offset = high.WidthNote() * 0.8f;
                    if (hasStem(low) && hasStem(high) && low.stave == high.stave && low.stem_up == high.stem_up && low.duration == high.duration) {
                        // one stem for both: the heads touch it from either side
                        offset = score.score == null ? 0 : glyphStem(true).left;
                        ((FM_Note) high).stemShiftUp = -offset;
                        // a stem going down stands at the right column, for every head on the left one
                        for (int k = 0; k < Notes.size(); k++)
                            if (!shifted[k] && k != j && Notes.get(k).stave == high.stave && Notes.get(k) instanceof FM_Note)
                                ((FM_Note) Notes.get(k)).stemShiftDown = offset;
                    } else if (low.stem_up == high.stem_up) high.stem_up = !high.stem_up;
                    low.setPaddingDot(low.paddingDot + offset);      //pad the dot on first note
                    high.setPaddingNote(high.paddingNote + offset);  //pad the note on the second note
                    shifted[j] = true;
                }

                //Step 7
                //pad the accidentals when the distance between notes is les or equal to 3
                if (Notes.get(i).accidental != 0 && Notes.get(j).accidental != 0 && distance <= 3 && distance != 0) {

                //if (distance <= 3 && distance!= 0 && Notes.get(i).paddingNote == 0) {
                    Notes.get(j).setPaddingLeft(Notes.get(j).paddingLeft - Notes.get(i).paddingNote - Notes.get(i).WidthAccidental());
                    Notes.get(j).setPaddingNote(Notes.get(j).paddingNote + Notes.get(i).paddingNote + Notes.get(i).WidthAccidental());
                }
            }

        //Step 8
        //if any of the notes has a negative padding, move all of them right
        float minP = 0;
        float p;
        for (int i = 0; i < Notes.size(); i++) {
            p = Notes.get(i).paddingLeft;
            if (p < 0 && p < minP) minP = p;
        }
        if (minP < 0)
            for (int i = 0; i < Notes.size(); i++) {
                Notes.get(i).setPaddingLeft(Notes.get(i).paddingLeft - minP);
            }
    }

    String asString() {
        return "";
    }

    @Override
    float Width() {
        int i = 0;
        float w;
        float maxW = 0;
        while (i < Notes.size()) {
            w = Notes.get(i).Width();
            if (w > maxW) maxW = w;
            i++;
        }
        return maxW;
    }
    protected float WidthAccidental() {
        return 0f;
    }

    protected float WidthNote() {
        return 0f;
    }

    protected float WidthAllNoDot() {
        return 0f;
    }
    protected float WidthNoteNoStem(){
        return 0;
    }
    protected float WidthDot(){
        return 0;
    }

    @Override
    protected void SetDrawParameters(float x, float ys1, float ys2) {
        StartX = x;
        StartY1 = ys1;
        StartY2 = ys2;
        for (int i = 0; i< Notes.size(); i++) {
            if (Notes.get(i).stave == 0) Notes.get(i).SetDrawParameters(StartX, ys1, ys2);
            if (Notes.get(i).stave == 1) Notes.get(i).SetDrawParameters(StartX, ys2, ys2);
        }
    }

    /**
     * Notes of a chord that sit on the same stave, with the same duration and stem direction, share
     * one stem and one flag. They are drawn as bare heads and the chord draws the stem itself.
     */
    private void DrawSharedStems(Canvas canvas) {
        for (FM_BaseNote base : Notes) if (base instanceof FM_Note) ((FM_Note) base).headOnly = false;
        for (FM_BaseNote base : Notes) {
            if (!drawsStem(base) || ((FM_Note) base).headOnly) continue;
            List<FM_Note> group = new ArrayList<>();
            for (FM_BaseNote other : Notes)
                if (drawsStem(other) && other.stave == base.stave && other.stem_up == base.stem_up && other.duration == base.duration)
                    group.add((FM_Note) other);
            if (group.size() < 2) continue;   // a lone note is drawn whole, by its own glyph
            for (FM_Note n : group) n.headOnly = true;
            DrawStem(canvas, group);
        }
    }

    /** A beamed note gets its stem from FM_Beam. */
    private boolean drawsStem(FM_BaseNote n) {
        return hasStem(n) && !((FM_Note) n).beam;
    }

    private boolean hasStem(FM_BaseNote n) {
        return n instanceof FM_Note && n.stem
                && n.duration != FM_DurationValue.NOTE_WHOLE && n.duration != FM_DurationValue.NOTE_WHOLE_D;
    }

    private float headX(FM_Note n) {
        return n.StartX + n.paddingLeft + n.WidthAccidental() + n.paddingNote;
    }

    private void DrawStem(Canvas canvas, List<FM_Note> group) {
        if (score.score == null) return;
        FM_Note first = group.get(0);
        boolean up = first.stem_up;
        float space = score.score.getDistanceBetweenStaveLines();

        // With neighbouring notes the heads are in two columns and the stem stands between them:
        // a stem going up belongs to the left column, one going down to the right column.
        float x = headX(first);
        float top = Float.MAX_VALUE;
        float bottom = -Float.MAX_VALUE;
        for (FM_Note n : group) {
            x = up ? Math.min(x, headX(n)) : Math.max(x, headX(n));
            float y = n.StartY1 + n.getDisplacement() * space;
            top = Math.min(top, y);
            bottom = Math.max(bottom, y);
        }
        RectF stem = glyphStem(up);
        x += stem.left;
        float length = stemLength(up);
        float end = up ? top - length : bottom + length;

        score.score.Font.setColor(first.color);
        score.score.Font.setMaskFilter(first.isBlurred() ? new BlurMaskFilter(30, BlurMaskFilter.Blur.NORMAL) : null);
        canvas.drawRect(x, up ? end : top, x + stem.width(), up ? bottom : end, score.score.Font);
        FM_Const.AdjustFont(score.score, FM_Const.EmptyNote, 1);
        canvas.drawText(flag(first.duration, up), x, end, score.score.Font);
        score.score.Font.setMaskFilter(null);
    }

    private String flag(int duration, boolean up) {
        if (duration == FM_DurationValue.NOTE_EIGHTH || duration == FM_DurationValue.NOTE_EIGHTH_D)
            return up ? FM_Const.Flag8_up : FM_Const.Flag8_down;
        if (duration == FM_DurationValue.NOTE_SIXTEENTH || duration == FM_DurationValue.NOTE_SIXTEENTH_D)
            return up ? FM_Const.Flag16_up : FM_Const.Flag16_down;
        if (duration == FM_DurationValue.NOTE_THIRTY_SECOND || duration == FM_DurationValue.NOTE_THIRTY_SECOND_D)
            return up ? FM_Const.Flag32_up : FM_Const.Flag32_down;
        return "";
    }

    /** The font's quarter note, at the size DrawNote() draws notes, with its origin at 0,0. */
    private Path quarterGlyph(boolean up) {
        String quarter = up ? FM_Const._4Note_up : FM_Const._4Note_down;
        FM_Const.AdjustFont(score.score, FM_Const.EmptyNote, 1);
        Path glyph = new Path();
        score.score.Font.getTextPath(quarter, 0, quarter.length(), 0, 0, glyph);
        return glyph;
    }

    /** Where the font draws the stem, relative to the note's origin. */
    private RectF glyphStem(boolean up) {
        float space = score.score.getDistanceBetweenStaveLines();
        // A thin slice well clear of the notehead holds nothing but the stem.
        Path slice = new Path();
        float y = up ? -2 * space : 2 * space;
        slice.addRect(-10 * space, y - space / 4, 10 * space, y + space / 4, Path.Direction.CW);
        Path glyph = quarterGlyph(up);
        glyph.op(slice, Path.Op.INTERSECT);
        RectF stem = new RectF();
        glyph.computeBounds(stem, true);
        if (stem.isEmpty()) throw new IllegalStateException("No stem found in the quarter note glyph");
        return stem;
    }

    /** From the middle of a notehead to the free end of its stem. */
    private float stemLength(boolean up) {
        RectF bounds = new RectF();
        quarterGlyph(up).computeBounds(bounds, true);
        return up ? -bounds.top : bounds.bottom;
    }

    void DrawNote(Canvas canvas) {
        if (!isBlurred() && !isVisible()) return;
        DrawSharedStems(canvas);
        for (int i = 0; i< Notes.size(); i++) {
            if (Notes.get(i).stave == 0) Notes.get(i).DrawNote(canvas);
            if (Notes.get(i).stave == 1) Notes.get(i).DrawNote(canvas);
        }
        super.DrawNote(canvas);
    }

    @Override
    float getDisplacement() {
        return 0;
    }
    float Left(){
        float left = Notes.get(0).Left();
        for (int i = 0; i< Notes.size(); i++) if (Notes.get(i).Left() < left) left = Notes.get(i).Left();
        return left;
    }
    float Bottom() {
        float bottom = Notes.get(0).Bottom();
        for (int i = 0; i< Notes.size(); i++) if (Notes.get(i).Bottom() < bottom) bottom = Notes.get(i).Bottom();
        for (int i = 0; i< Notes.size(); i++) if (Notes.get(i).Top() < bottom) bottom = Notes.get(i).Top();
        return bottom;
    }
    float Right() {
        float right = Notes.get(0).Right();
        for (int i = 0; i< Notes.size(); i++) if (Notes.get(i).Right() > right) right = Notes.get(i).Right();
        return right;
    }
    float Top(){
        float top = Notes.get(0).Top();
        for (int i = 0; i< Notes.size(); i++) if (Notes.get(i).Top() > top) top = Notes.get(i).Top();
        for (int i = 0; i< Notes.size(); i++) if (Notes.get(i).Bottom() > top) top = Notes.get(i).Bottom();
        return top;
    }

    public void setColor(int color) {
        this.color = color;
        for (int i = 0; i< Notes.size(); i++) Notes.get(i).setColor(color);
    }

    public void setBlurred(boolean blur) {
        this.blurred = blur;
        for (int i = 0; i < Notes.size(); i++) Notes.get(i).setBlurred(blur);
    }
    public void setVisible(boolean visible) {
        //if (!visible) line = -1;
        //else line = 1;
        this.visible = visible;
        for (int i = 0; i< Notes.size(); i++) Notes.get(i).setVisible(visible);
    }
}
