package jquanta.physics.exercises.level1;

import jquanta.common.Fraction;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.WhatIsAProtonMadeOf.*;
import static org.djunits.util.Constants.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the answers on the page of the exercise.
 */
public class WhatIsAProtonMadeOfAnswersTest {

    @Test
    public void testStep1() {
        assertEquals(Fraction.ONE, charge(PROTON));
        assertEquals(Fraction.ZERO, charge(NEUTRON));
        assertEquals(new Fraction(2, 1), charge(3, 0));
        assertEquals(new Fraction(-1, 1), charge(0, 3));
    }

    @Test
    public void testStep2() {
        for (int quarks = 1; quarks <= 30; quarks++) {
            assertEquals(quarks % 3 == 0, alwaysWhole(quarks), quarks + " quarks");
        }
        assertEquals(new Fraction(1, 3), charge(1, 1));
        assertEquals(new Fraction(-4, 3), charge(0, 4));
    }

    @Test
    public void testStep3() {
        assertEquals(new Count(18, 18), quarks(6, 6));
        assertEquals(new Count(276, 315), quarks(79, 118));
        assertEquals(new Count(28, 26), quarks(10, 8));
    }

    @Test
    public void testStep4() {
        assertEquals(9.02, mass(PROTON).getInUnit(Mass.Unit.MeV), 0.001);
        assertEquals(938.27, PROTONMASS.getInUnit(Mass.Unit.MeV), 0.005);
        assertEquals(0.0096, mass(PROTON).divide(PROTONMASS).si, 0.00005);
        assertEquals(0.0123, mass(NEUTRON).divide(NEUTRONMASS).si, 0.00005);
        assertEquals(540, quarksIn(new Mass(50, Mass.Unit.kg)).getInUnit(Mass.Unit.g), 0.5);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(9.0e28, numberIn(new Mass(50, Mass.Unit.kg)), 0.05e28);
        assertNotEquals(0.3, 0.1 + 0.1 + 0.1);
    }
}
