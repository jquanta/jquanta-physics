package jquanta.physics.exercises.level3;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level3.ATunnelThatShrinks.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class ATunnelThatShrinksAnswersTest {

    @Test
    public void testStep1() {
        assertEquals(20.8, pressure(meters(800)).si / 1e6, 0.05);
        assertEquals(60, pressure(meters(2300)).si / 1e6, 0.5);
    }

    @Test
    public void testStep2() {
        assertEquals(42, 2 * pressure(meters(800)).si / 1e6, 0.5);
        assertEquals(3.5, strength(ARCHES).si / 1e6, 0.05);
        // The cohesion of 0.3 MPa and the friction angle of 26 degrees of the article
        double n = (1 + Math.sin(Math.toRadians(26))) / (1 - Math.sin(Math.toRadians(26)));
        assertEquals(HELP, n, 0.005);
        assertEquals(ALONE.si / 1e6, 2 * 0.3 * Math.sqrt(n), 0.005);
    }

    @Test
    public void testSteps3And4() {
        double[] support = {0, 0.5, 1, 2, 3, 5};
        double[] broken = {44, 30, 24, 17, 14, 11};
        double[] in = {3.2, 1.3, 0.76, 0.38, 0.23, 0.12};
        for (int i = 0; i < support.length; i++) {
            assertEquals(broken[i], edge(meters(800), megapascals(support[i])).radius().si, 0.51);
            assertEquals(in[i], comesIn(meters(800), megapascals(support[i])).si, i < 2 ? 0.05 : 0.006);
        }
        assertNotNull(chart());
    }

    @Test
    public void testStep5() {
        double[] room = {0.1, 0.3, 0.7};
        double[] support = {5.8, 2.4, 1.1};
        double[] concrete = {0.95, 0.4, 0.2};
        for (int i = 0; i < room.length; i++) {
            Pressure needed = support(meters(800), meters(room[i]));
            assertEquals(support[i], needed.si / 1e6, 0.051);
            assertEquals(concrete[i], thickness(needed, megapascals(40)).si, 0.03);
        }
        assertEquals(27, Math.PI * (6.5 * 6.5 - 5.8 * 5.8), 0.5);
    }

    /** The article gives 0.25, 0.15, 1.2 and 0.6 meters. */
    @Test
    public void testStep6() {
        assertEquals(0.25, comesIn(meters(500), megapascals(1)).si, 0.005);
        assertEquals(0.12, comesIn(meters(500), megapascals(2)).si, 0.005);
        assertEquals(1.3, comesIn(meters(1000), megapascals(1)).si, 0.05);
        assertEquals(0.64, comesIn(meters(1000), megapascals(2)).si, 0.005);
    }

    @Test
    public void testExtraChallenges() {
        assertTrue(comesIn(meters(2300), ARCHES).gt(HOLE));
        assertEquals(18, ALONE.si / 2 / pressure(meters(1)).si, 0.5);
        assertEquals(6.5, edge(meters(18), Pressure.ZERO).radius().si, 1e-6);
    }
}
