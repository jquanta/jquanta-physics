package jquanta.physics.exercises.level1;

import jquanta.physics.quantum.Hydrogen;
import jquanta.physics.waves.Light;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.WhatIsTheSunMadeOf.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the answers on the page of the exercise.
 */
public class WhatIsTheSunMadeOfAnswersTest {

    @Test
    public void testStep1() {
        double[] rungs = {-13.60, -3.40, -1.51, -0.85, -0.54, -0.38};
        for (int i = 0; i < rungs.length; i++) {
            assertEquals(rungs[i], Hydrogen.energy(i + 1).getInUnit(Energy.Unit.eV), 0.005);
        }
        assertEquals(1.89, jump(3, 2).getInUnit(Energy.Unit.eV), 0.005);
    }

    @Test
    public void testSteps2And3() {
        assertLine(3, 656.5, "C");
        assertLine(4, 486.3, "F");
        assertLine(5, 434.2, "G'");
        assertLine(6, 410.3, "h");
        // The trap in the extra challenge: line H is made by calcium
        assertLine(7, 397.1, "H");
    }

    private static void assertLine(int high, double nanometers, String name) {
        assertEquals(nanometers, inNanometers(color(high, 2)), 0.05);
        assertEquals(name, find(color(high, 2)));
    }

    @Test
    public void testStep4() {
        assertEquals(121.6, inNanometers(color(2, 1)), 0.05);
        assertEquals(1876, inNanometers(color(4, 3)), 0.5);
        for (int high = 2; high <= 30; high++) {
            assertFalse(visible(color(high, 1)));
            assertFalse(high > 3 && visible(color(high, 3)));
        }
        assertTrue(visible(color(3, 2)));
    }

    @Test
    public void testStep5() {
        for (int i = 0; i < 3; i++) {
            assertEquals("nothing", find(STRANGE_STAR.get(i)));
            assertEquals(1.158, stretch(STRANGE_STAR.get(i), color(4 + i, 2)), 0.0015);
        }
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(760, inNanometers(color(3, 2).scaleBy(1.158)), 0.5);
        assertEquals(91.2, inNanometers(Light.wavelength(Hydrogen.IONIZATION)), 0.05);
    }
}
