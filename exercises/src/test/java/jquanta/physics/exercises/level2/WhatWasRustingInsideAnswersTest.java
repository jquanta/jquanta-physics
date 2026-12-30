package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level2.WhatWasRustingInside.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WhatWasRustingInsideAnswersTest {

    @Test
    public void testStep1() {
        assertEquals(3248, WIRES);
        assertEquals(75, strength(Length.ZERO, NEW_STEEL).si / 1e6, 0.5);
        assertEquals(2.8, safety(Length.ZERO, NEW_STEEL), 0.05);
        // The area of one strand in the article: 92.9 mm2
        assertEquals(92.9, 7 * area(WIRE).si * 1e6, 0.1);
    }

    @Test
    public void testStep2() {
        assertEquals(234, oneBar().si * 1000, 0.5);
        double[] depths = {0.1, 0.3, 0.5, 0.8};
        double[] wire = {9, 27, 43, 63};
        double[] bar = {0.2, 0.5, 0.9, 1.4};
        for (int i = 0; i < depths.length; i++) {
            assertEquals(wire[i], 100 * gone(WIRE, millimeters(depths[i])), 0.5);
            assertEquals(bar[i], 100 * gone(oneBar(), millimeters(depths[i])), 0.05);
        }
    }

    @Test
    public void testStep3() {
        double[][] table = {{0.10, 0.11, 2.5, 2.0}, {0.20, 0.22, 2.3, 1.8}, {0.61, 0.77, 1.1, 0.85}};
        for (double[] row : table) {
            assertEquals(row[1], depth(row[0]).si * 1000, 0.005);
            assertEquals(row[2], safety(depth(row[0]), NEW_STEEL), 0.051);
            assertEquals(row[3], safety(depth(row[0]), RUSTY_STEEL), 0.051);
        }
    }

    @Test
    public void testStep4() {
        assertEquals(1972, rust().start(), 0.5);
        assertEquals(0.017, rust().perYear().si * 1000, 0.0005);
        assertEquals(60, 1 / (rust().perYear().si * 1000), 0.5);
    }

    @Test
    public void testStep5() {
        assertEquals(2012, breaks(RUSTY_STEEL));
        assertEquals(2022, breaks(NEW_STEEL));
        assertNotNull(chart());
    }

    @Test
    public void testStep6() {
        assertEquals(210, newStrands(1992));
        assertEquals(318, newStrands(2017));
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(34, 100 * gone(WIRE.scaleBy(2), depthIn(2018)), 0.5);
        assertEquals(breaks(RUSTY_STEEL), breaks(RUSTY_STEEL, 1));
        assertEquals(2052, breaks(RUSTY_STEEL, 0.5));
    }
}
