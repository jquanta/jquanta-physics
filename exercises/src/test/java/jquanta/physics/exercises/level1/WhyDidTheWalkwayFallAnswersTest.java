package jquanta.physics.exercises.level1;

import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.WhyDidTheWalkwayFall.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WhyDidTheWalkwayFallAnswersTest {

    @Test
    public void testStep1() {
        assertEquals(284, weight(WALKWAY).si / 1000, 0.5);
        assertEquals(35.5, perNut().si / 1000, 0.05);
        assertEquals(3600, perNut().si / 9.81, 50);
    }

    @Test
    public void testStep2() {
        assertEquals(35.5, upperNut(Design.ONE_LONG_ROD, 0).si / 1000, 0.05);
        assertEquals(71.1, upperNut(Design.TWO_SHORT_RODS, 0).si / 1000, 0.05);
    }

    /** The government found about 60% and 31%. */
    @Test
    public void testStep3() {
        assertEquals(302, needed(Design.TWO_SHORT_RODS).si / 1000, 1e-9);
        assertEquals(0.60, partOfTheRule(Design.ONE_LONG_ROD), 0.005);
        assertEquals(0.30, partOfTheRule(Design.TWO_SHORT_RODS), 0.005);
    }

    @Test
    public void testStep4() {
        assertEquals(150, people(Design.ONE_LONG_ROD));
        assertEquals(27, people(Design.TWO_SHORT_RODS));
        assertNotNull(chart());
    }

    @Test
    public void testStep5() {
        assertEquals(88, stress(upperNut(Design.TWO_SHORT_RODS, 0)).si / 1e6, 0.5);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(107, 3 * perNut().si / 1000, 0.5);
        assertTrue(107 > STRENGTH.si / 1000);
        assertTrue(needed(Design.TWO_SHORT_RODS).si > 3 * STRENGTH.si);
    }
}
