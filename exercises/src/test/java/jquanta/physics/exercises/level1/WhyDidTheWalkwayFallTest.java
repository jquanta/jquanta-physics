package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.WhyDidTheWalkwayFall.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhyDidTheWalkwayFall.
 */
public class WhyDidTheWalkwayFallTest {

    @Test
    public void testWeight() {
        check(981, weight(new Mass(100, Mass.Unit.kg)), "weight");
    }

    @Test
    public void testPerNut() {
        check(35_500, perNut(), "perNut");
    }

    @Test
    public void testUpperNut() {
        check(35_500, upperNut(Design.ONE_LONG_ROD, 0), "upperNut");
        check(71_100, upperNut(Design.TWO_SHORT_RODS, 0), "upperNut");
    }

    @Test
    public void testNeeded() {
        check(151_000, needed(Design.ONE_LONG_ROD), "needed");
        check(302_000, needed(Design.TWO_SHORT_RODS), "needed");
    }

    @Test
    public void testPartOfTheRule() {
        assertEquals(2 * partOfTheRule(Design.TWO_SHORT_RODS), partOfTheRule(Design.ONE_LONG_ROD), 1e-9);
        assertEquals(0.6, partOfTheRule(Design.ONE_LONG_ROD), 0.005);
    }

    @Test
    public void testPeopleOnTheNut() {
        // Two people on every piece: one of them for each nut
        check(perNut().si + 736, upperNut(Design.ONE_LONG_ROD, 2), "upperNut");
        check(2 * (perNut().si + 736), upperNut(Design.TWO_SHORT_RODS, 2), "upperNut");
    }

    @Test
    public void testPeople() {
        for (Design design : Design.values()) {
            int people = people(design);
            assertTrue(upperNut(design, people).le(STRENGTH), "It is already too weak with " + people);
            assertTrue(upperNut(design, people + 1).gt(STRENGTH), "One more is still possible");
        }
    }

    @Test
    public void testStress() {
        Pressure stress = stress(kilonewtons(80.4));
        assertNotNull(stress, "stress still returns null");
        assertEquals(100, stress.si / 1e6, 0.1);
    }

    private static void check(double expected, Force force, String method) {
        assertNotNull(force, method + " still returns null");
        assertEquals(expected, force.si, 0.005 * expected);
    }
}
