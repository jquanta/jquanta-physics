package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level2.WhatWasRustingInside.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhatWasRustingInside. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WhatWasRustingInsideTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testArea() {
        assertNotNull(area(millimeters(20)), "area still returns null");
        assertEquals(314, area(millimeters(20)).si * 1e6, 0.5);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testLeft() {
        assertNotNull(left(millimeters(4), millimeters(1)), "left still returns null");
        assertEquals(2, left(millimeters(4), millimeters(1)).si * 1000, 1e-9);
        assertEquals(0, left(millimeters(4), millimeters(3)).si, 1e-9, "A wire can't be thinner than nothing");
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testStrengthAndSafety() {
        assertNotNull(strength(Length.ZERO, NEW_STEEL), "strength still returns null");
        assertEquals(75.4, strength(Length.ZERO, NEW_STEEL).si / 1e6, 0.1);
        assertEquals(2.8, safety(Length.ZERO, NEW_STEEL), 0.05);
        assertEquals(0, safety(millimeters(3), NEW_STEEL), 1e-9);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testGone() {
        assertEquals(0.75, gone(millimeters(4), millimeters(1)), 1e-9);
        assertEquals(0, gone(WIRE, Length.ZERO), 1e-9);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testDepth() {
        assertNotNull(depth(0.3), "depth still returns null");
        for (double part : new double[] {0, 0.3, 0.61, 1}) {
            assertEquals(part, gone(WIRE, depth(part)), 1e-9);
        }
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testRust() {
        Rust rust = rust();
        assertNotNull(rust, "rust still returns null");
        assertEquals(1972, rust.start(), 0.5);
        assertEquals(0.0168, rust.perYear().si * 1000, 0.0001);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testDepthIn() {
        assertNotNull(depthIn(1992), "depthIn still returns null");
        assertEquals(0, depthIn(1967).si, 1e-12, "There is no rust yet");
        assertEquals(0.30, gone(WIRE, depthIn(1992)), 1e-9);
        assertEquals(0.61, gone(WIRE, depthIn(2018)), 1e-9);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testBreaks() {
        for (Pressure steel : new Pressure[] {NEW_STEEL, RUSTY_STEEL}) {
            int year = breaks(steel);
            assertTrue(safety(depthIn(year), steel) < 1, "It is still strong enough in " + year);
            assertTrue(safety(depthIn(year - 1), steel) >= 1, "It was already too weak in " + (year - 1));
        }
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testNewStrands() {
        assertEquals(210, newStrands(1992));
    }
}
