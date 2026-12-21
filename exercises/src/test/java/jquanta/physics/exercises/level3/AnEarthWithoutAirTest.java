package jquanta.physics.exercises.level3;

import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level3.AnEarthWithoutAir.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class AnEarthWithoutAirTest {

    @Test
    public void testSunlight() {
        assertEquals(1361, sunlight(SolarSystem.EARTH).si, 1);
    }

    @Test
    public void testPlanetsWithoutAir() {
        assertDegrees(-18, balance(EARTH, 0));
        assertDegrees(-47, balance(VENUS, 0));
        assertDegrees(-63, balance(MARS, 0));
    }

    @Test
    public void testBlanket() {
        assertDegrees(15.5, balance(EARTH, BLANKET));
        assertDegrees(30, balance(EARTH, 1));
    }

    @Test
    public void testTwoEarths() {
        assertDegrees(15.5, simulate(degrees(50), 1, BLANKET, null, null));
        assertDegrees(15.5, simulate(degrees(0), 1, BLANKET, null, null));
        assertDegrees(-22.7, simulate(degrees(-10), 1, BLANKET, null, null));
    }

    @Test
    public void testFreezingIsEasierThanMelting() {
        assertTrue(isFrozen(simulate(degrees(15), 0.92, BLANKET, null, null)));
        assertFalse(isFrozen(simulate(degrees(15), 0.94, BLANKET, null, null)));
        assertTrue(isFrozen(simulate(degrees(-50), 1.1, BLANKET, null, null)));
        assertFalse(isFrozen(simulate(degrees(-50), 1.15, BLANKET, null, null)));
    }

    private static boolean isFrozen(Temperature temperature) {
        return temperature.lt(degrees(-10));
    }

    private static void assertDegrees(double expected, Temperature temperature) {
        assertEquals(expected, temperature.getInUnit(Temperature.Unit.degC), 0.5);
    }
}
