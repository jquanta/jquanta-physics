package jquanta.physics.exercises.level1;

import jquanta.common.Fraction;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.physics.exercises.level1.WhatIsAProtonMadeOf.*;
import static jquanta.physics.particles.Quark.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhatIsAProtonMadeOf. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WhatIsAProtonMadeOfTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testCharge() {
        // An up quark and a strange quark: 2/3 - 1/3
        assertEquals(new Fraction(1, 3), charge(List.of(UP, STRANGE)), "charge of a list");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testChargeOfANumber() {
        // 4 x 2/3 - 5 x 1/3 = 3/3
        assertEquals(Fraction.ONE, charge(4, 5), "charge of 4 up quarks and 5 down quarks");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testAlwaysWhole() {
        assertFalse(alwaysWhole(8), "8 quarks are not always whole");
        assertTrue(alwaysWhole(9), "9 quarks are always whole");
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testQuarks() {
        // Helium
        assertEquals(new Count(6, 6), quarks(2, 2));
        // The heaviest hydrogen has 2 neutrons
        assertEquals(new Count(4, 5), quarks(1, 2));
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testMass() {
        Mass mass = mass(List.of(UP, STRANGE));
        assertNotNull(mass, "mass still returns null");
        assertEquals(95.66, mass.getInUnit(Mass.Unit.MeV), 1e-6);
    }
}
