package jquanta.physics.exercises.level2;

import jquanta.physics.mechanics.Oscillations;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level2.MeasureGravityWithAString.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class MeasureGravityWithAStringTest {

    @Test
    public void testStringMeasuredOneCentimeterWrong() {
        Assertions.assertEquals(0.39, gravityOffByLength(new Length(25, Length.Unit.cm)).si, 0.005);
        Assertions.assertEquals(0.07, gravityOffByLength(new Length(150, Length.Unit.cm)).si, 0.005);
    }

    @Test
    public void testPrediction() {
        Assertions.assertEquals(2.01, Oscillations.pendulumPeriod(ONE_METER).si, 0.005);
    }

    @Test
    public void testGravityOfTheMoon() {
        Acceleration moon = SolarSystem.MOON.gravity();

        Assertions.assertEquals(moon.si, gravity(ONE_METER, Oscillations.pendulumPeriod(ONE_METER, moon)).si, 1e-9);
    }

    @Test
    public void testMeasurements() {
        double[] expected = {9.49, 10.07, 9.67, 9.77, 9.95};
        for (int i = 0; i < expected.length; i++) {
            Assertions.assertEquals(expected[i], MEASUREMENTS.get(i).gravity().si, 0.005);
        }
        Assertions.assertEquals(9.79, average(MEASUREMENTS).si, 0.005);
    }

    @Test
    public void testCountingWrong() {
        Duration swing = Oscillations.pendulumPeriod(ONE_METER);

        Assertions.assertEquals(12, gravity(ONE_METER, swing.scaleBy(0.9)).si, 0.5);
        Assertions.assertEquals(39, gravity(ONE_METER, swing.scaleBy(0.5)).si, 0.5);
    }

    @Test
    public void testMistakeOfYourFinger() {
        assertMistake(1, 8.1, 12.1);
        assertMistake(10, 9.6, 10.0);
    }

    @Test
    public void testExtraChallenges() {
        Assertions.assertEquals(99.4, lengthFor(new Duration(2, Duration.Unit.s)).getInUnit(Length.Unit.cm), 0.05);
        Assertions.assertEquals(9.78, gravityOfSlowClock(new Acceleration(9.81, Acceleration.Unit.m_s2),
                new Duration(148, Duration.Unit.s)).si, 0.005);
        Assertions.assertEquals(2.15, bigSwing(ONE_METER, new Angle(60, Angle.Unit.deg)).si, 0.005);
    }

    @Test
    public void testSmallSwingAgreesWithTheFormula() {
        Assertions.assertEquals(Oscillations.pendulumPeriod(ONE_METER).si,
                bigSwing(ONE_METER, new Angle(5, Angle.Unit.deg)).si, 0.005);
    }

    private static void assertMistake(int swings, double lowest, double highest) {
        Duration finger = new Duration(0.2, Duration.Unit.s);
        Assertions.assertEquals(lowest, gravityWithMistake(swings, finger).si, 0.05);
        Assertions.assertEquals(highest, gravityWithMistake(swings, finger.negate()).si, 0.05);
    }
}
