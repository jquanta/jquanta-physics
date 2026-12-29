package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.WhatIsTheSunMadeOf.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhatIsTheSunMadeOf.
 */
public class WhatIsTheSunMadeOfTest {

    @Test
    public void testJump() {
        // From rung 2 to rung 1: three quarters of 13.6 eV
        Energy energy = jump(2, 1);
        assertNotNull(energy, "jump still returns null");
        assertEquals(10.2, energy.getInUnit(Energy.Unit.eV), 0.01);
    }

    @Test
    public void testColor() {
        Length wavelength = color(5, 3);
        assertNotNull(wavelength, "color still returns null");
        assertEquals(1282, inNanometers(wavelength), 0.5);
    }

    @Test
    public void testFind() {
        assertEquals("E", find(nanometers(527.2)));
        assertEquals("nothing", find(nanometers(600)));
    }

    @Test
    public void testVisible() {
        assertTrue(visible(nanometers(550)), "Green light is visible");
        assertFalse(visible(nanometers(300)), "300 nm is ultraviolet");
        assertFalse(visible(nanometers(1000)), "1000 nm is infrared");
    }

    @Test
    public void testStretch() {
        assertEquals(1.5, stretch(nanometers(600), nanometers(400)), 1e-9);
    }
}
