package jquanta.physics.exercises.level3;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level3.ATunnelThatShrinks.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in ATunnelThatShrinks. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class ATunnelThatShrinksTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testPressure() {
        assertNotNull(pressure(meters(100)), "pressure still returns null");
        assertEquals(2.6, pressure(meters(100)).si / 1e6, 0.01);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testStrength() {
        assertNotNull(strength(ARCHES), "strength still returns null");
        assertEquals(0.96, strength(Pressure.ZERO).si / 1e6, 1e-9);
        assertEquals(6.08, strength(megapascals(2)).si / 1e6, 1e-9);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testEdge() {
        Edge edge = edge(meters(800), ARCHES);
        assertNotNull(edge, "edge still returns null");
        assertEquals(24, edge.radius().si, 0.5);
        assertEquals(11.4, edge.inward().si / 1e6, 0.1);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testNothingBreaks() {
        Edge edge = edge(meters(800), megapascals(12));
        assertEquals(6.5, edge.radius().si, 1e-9, "If you push back this hard, nothing breaks");
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testComesIn() {
        assertNotNull(comesIn(meters(800), ARCHES), "comesIn still returns null");
        assertEquals(0.76, comesIn(meters(800), ARCHES).si, 0.02);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testSupport() {
        assertNotNull(support(meters(800), EXTRA), "support still returns null");
        assertEquals(1.1, support(meters(800), EXTRA).si / 1e6, 0.06);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testThickness() {
        assertNotNull(thickness(megapascals(4), megapascals(40)), "thickness still returns null");
        assertEquals(0.65, thickness(megapascals(4), megapascals(40)).si, 1e-9);
    }
}
