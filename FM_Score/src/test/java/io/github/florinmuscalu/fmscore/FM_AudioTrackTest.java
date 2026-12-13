package io.github.florinmuscalu.fmscore;

import static org.junit.Assert.assertArrayEquals;

import org.junit.Test;

public class FM_AudioTrackTest {

    @Test
    public void quietMixIsNotScaled() {
        short[] out = new short[3];
        FM_AudioTrack.normalize(new double[]{100, -200, 32767}, out);
        assertArrayEquals(new short[]{100, -200, 32767}, out);
    }

    @Test
    public void negativePeakIsScaledInsteadOfWrappingAround() {
        short[] out = new short[2];
        FM_AudioTrack.normalize(new double[]{1000, -65534}, out);
        assertArrayEquals(new short[]{500, -32767}, out);
    }
}
