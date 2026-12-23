package jquanta.physics.exercises.level1;

import jquanta.physics.waves.VibratingString;
import jquanta.physics.waves.Waves;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level1.WhyDoesAThickStringSoundLow.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhyDoesAThickStringSoundLowTest {

    @Test
    public void testFromPoundsAndInches() {
        // One pound is 0.45359237 kg and one inch is 0.0254 m
        assertEquals(0.0000221639 * 0.45359237 / 0.0254, HIGH_E.massPerMeter().si, 1e-15);
        assertEquals(64.77, SCALE_LENGTH.getInUnit(Length.Unit.cm), 1e-9);

        assertEquals(0.396, gramsPerMeter(HIGH_E).getInUnit(Mass.Unit.g), 0.0005);
        assertEquals(6.602, gramsPerMeter(LOW_E).getInUnit(Mass.Unit.g), 0.0005);
        assertEquals(72.1, HIGH_E.tension().si, 0.05);
        assertEquals(75.2, LOW_E.tension().si, 0.05);

        assertEquals(16.68, LOW_E.massPerMeter().divide(HIGH_E.massPerMeter()).si, 0.005);
        assertEquals(1.043, LOW_E.tension().divide(HIGH_E.tension()).si, 0.0005);

        assertEquals(102.5, totalTension().getInUnit(Force.Unit.lbf), 1e-9);
        assertEquals(456, totalTension().si, 0.5);
        assertEquals(46.5, massThatPullsAsHard(totalTension()).getInUnit(Mass.Unit.kg), 0.05);
    }

    @Test
    public void testWaveSpeed() {
        assertEquals(427, VibratingString.waveSpeed(HIGH_E.tension(), HIGH_E.massPerMeter()).si, 0.5);
        assertEquals(107, VibratingString.waveSpeed(LOW_E.tension(), LOW_E.massPerMeter()).si, 0.5);
        assertEquals(343, Waves.speedOfSound(ROOM).si, 0.5);
        // 16.68 times as heavy and 1.043 times as hard: √(16.68 / 1.043) = 4.0 times as slow
        assertEquals(4.0, VibratingString.waveSpeed(HIGH_E.tension(), HIGH_E.massPerMeter())
                .divide(VibratingString.waveSpeed(LOW_E.tension(), LOW_E.massPerMeter())).si, 0.05);
    }

    @Test
    public void testNotes() {
        double[] expected = {82.4, 109.9, 146.9, 196.1, 247.0, 329.4};
        for (int i = 0; i < STRINGS.size(); i++) {
            GuitarString string = STRINGS.get(i);
            Frequency note = note(string, SCALE_LENGTH);
            assertEquals(expected[i], note.si, 0.05, string.note());
            // D'Addario rounds the tension to 0.1 pounds, so the notes are at most 0.2% off
            assertEquals(1, note.divide(string.frequency()).si, 0.002, string.note());
        }
    }

    @Test
    public void testTuning() {
        double[] newtons = {75.2, 84.7, 81.8, 73.7, 68.4, 72.2};
        double[] pounds = {16.91, 19.04, 18.38, 16.58, 15.39, 16.22};
        for (int i = 0; i < STRINGS.size(); i++) {
            GuitarString string = STRINGS.get(i);
            Force tension = tensionForTheNote(string, SCALE_LENGTH);
            assertEquals(newtons[i], tension.si, 0.05, string.note());
            assertEquals(pounds[i], tension.getInUnit(Force.Unit.lbf), 0.005, string.note());
            // Close to the tension on the page of D'Addario
            assertEquals(string.tension().si, tension.si, 0.25, string.note());
            // And back again
            assertEquals(string.frequency().si, VibratingString.frequency(SCALE_LENGTH, tension, string.massPerMeter()).si, 1e-9);
        }

        Force dropD = VibratingString.tension(D2, SCALE_LENGTH, LOW_E.massPerMeter());
        assertEquals(59.7, dropD.si, 0.05);
        assertEquals(13.42, dropD.getInUnit(Force.Unit.lbf), 0.005);
    }

    @Test
    public void testFrets() {
        Force tension = tensionForTheNote(LOW_E, SCALE_LENGTH);
        double[] centimeters = {64.77, 61.13, 57.70, 54.46, 51.41, 48.52, 45.80, 43.23, 40.80, 38.51, 36.35, 34.31, 32.39};
        double[] hertz = {82.4, 87.3, 92.5, 98.0, 103.8, 110.0, 116.5, 123.5, 130.8, 138.6, 146.8, 155.6, 164.8};
        for (int fret = 0; fret <= 12; fret++) {
            Length length = vibratingLength(SCALE_LENGTH, fret);
            assertEquals(centimeters[fret], length.getInUnit(Length.Unit.cm), 0.005);
            assertEquals(hertz[fret], VibratingString.frequency(length, tension, LOW_E.massPerMeter()).si, 0.05);
        }

        // The 12th fret is in the middle, and plays an octave higher. The 5th fret plays the open A string
        assertEquals(0.5, vibratingLength(SCALE_LENGTH, 12).divide(SCALE_LENGTH).si, 1e-12);
        Frequency fifthFret = VibratingString.frequency(vibratingLength(SCALE_LENGTH, 5), tension, LOW_E.massPerMeter());
        assertEquals(A.frequency().si, fifthFret.si, 0.01);
    }

    @Test
    public void testChart() {
        assertNotNull(chart());

        // 75 N on 25.5 inches: four times as heavy gives half the note
        LinearDensity one = new LinearDensity(0.001, LinearDensity.Unit.kg_m);
        LinearDensity four = new LinearDensity(0.004, LinearDensity.Unit.kg_m);
        assertEquals(211, VibratingString.frequency(SCALE_LENGTH, CHART_TENSION, one).si, 0.5);
        assertEquals(106, VibratingString.frequency(SCALE_LENGTH, CHART_TENSION, four).si, 0.5);
        assertEquals(2, VibratingString.frequency(SCALE_LENGTH, CHART_TENSION, one)
                .divide(VibratingString.frequency(SCALE_LENGTH, CHART_TENSION, four)).si, 1e-12);

        // Two octaves lower at the same tension needs 16 times the mass. The thick string is pulled 1.043 times as hard
        assertEquals(16.69, 16 * LOW_E.tension().divide(HIGH_E.tension()).si, 0.005);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(4, fretFor(G, B.frequency()));
        assertEquals(1.2599, B.frequency().divide(G.frequency()).si, 0.00005);

        Force thinAsE2 = VibratingString.tension(LOW_E.frequency(), SCALE_LENGTH, HIGH_E.massPerMeter());
        assertEquals(4.5, thinAsE2.si, 0.05);
        assertEquals(1.01, thinAsE2.getInUnit(Force.Unit.lbf), 0.005);

        Force thickAsE4 = VibratingString.tension(HIGH_E.frequency(), SCALE_LENGTH, LOW_E.massPerMeter());
        assertEquals(1204, thickAsE4.si, 0.5);
        assertEquals(271, thickAsE4.getInUnit(Force.Unit.lbf), 0.5);
        assertEquals(123, massThatPullsAsHard(thickAsE4).si, 0.5);

        Force gibson = tensionForTheNote(LOW_E, GIBSON_SCALE_LENGTH);
        assertEquals(70.9, gibson.si, 0.05);
        assertEquals(15.93, gibson.getInUnit(Force.Unit.lbf), 0.005);
        assertEquals(0.942, gibson.divide(tensionForTheNote(LOW_E, SCALE_LENGTH)).si, 0.0005);
    }
}
