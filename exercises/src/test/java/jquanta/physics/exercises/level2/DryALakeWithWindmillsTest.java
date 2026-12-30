package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level2.DryALakeWithWindmills.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class DryALakeWithWindmillsTest {

    private static final Duration YEAR = new Duration(365, Duration.Unit.day);

    @Test
    public void testPower() {
        assertEquals(12, usefulPower().getInUnit(Power.Unit.kW), 0.5);
        Power wind = powerOfWind(new Speed(8, Speed.Unit.m_s), meters(27));
        assertEquals(180, wind.getInUnit(Power.Unit.kW), 1);
        assertEquals(8, powerOfWind(new Speed(16, Speed.Unit.m_s), meters(27)).divide(wind).si, 1e-9);
    }

    @Test
    public void testMillsInARow() {
        assertEquals(1, millsInARow(DEPTH));
        assertEquals(1, millsInARow(meters(3)));
        assertEquals(2, millsInARow(meters(2.9)));
        assertEquals(3, millsInARow(Length.ZERO));
    }

    @Test
    public void testTimeToDry() {
        assertYears(5.7, timeToDry(16, Length.ZERO, null));
        assertYears(2.1, timeToDry(43, Length.ZERO, null));
        assertYears(13.5, timeToDry(16, RAIN, null));
        assertYears(2.6, timeToDry(43, RAIN, null));
        // Another source says 42 windmills: that hardly matters
        assertYears(2.6, timeToDry(42, RAIN, null));
        assertEquals(43 / 3, 42 / 3);
    }

    @Test
    public void testMillsNeeded() {
        assertEquals(27, millsNeeded(YEAR.scaleBy(5)));
        assertEquals(96, millsNeeded(YEAR));
        assertTrue(flow(9, 3).lt(rainOnLake(RAIN)));
        assertTrue(flow(12, 3).gt(rainOnLake(RAIN)));
    }

    private static void assertYears(double expected, Duration time) {
        assertEquals(expected, time.divide(YEAR).si, 0.05);
    }
}
