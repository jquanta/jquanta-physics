package jquanta.physics.exercises.level3;

import jquanta.physics.earth.Atmosphere;
import jquanta.physics.matter.Heat;
import jquanta.physics.matter.Material;
import org.djunits.quantity.Area;
import org.djunits.quantity.Length;
import org.djunits.quantity.Temperature;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level3.ThePlaneThatGrows.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class ThePlaneThatGrowsTest {

    @Test
    public void testGrowth() {
        assertEquals(89, mm(growth(BLACKBIRD, Material.TITANIUM, HANGAR, HOT)), 0.5);
        assertEquals(229, mm(growth(BLACKBIRD, Material.ALUMINUM, HANGAR, HOT)), 0.5);
        assertEquals(0.0082, extraVolume(Material.TITANIUM, HANGAR, HOT), 0.00005);
    }

    @Test
    public void testNose() {
        assertEquals(-53, celsius(Atmosphere.temperature(HIGH)), 0.5);
        assertDegrees(-24, nose(HIGH, 0.8));
        assertDegrees(-8, nose(HIGH, 1));
        assertDegrees(124, nose(HIGH, 2));
        assertDegrees(344, nose(HIGH, 3));
        assertDegrees(399, nose(HIGH, CRUISE));
        assertDegrees(605, nose(Length.ZERO, CRUISE));
        assertEquals(1050, celsius(nose(HIGH, 5)), 5);
    }

    @Test
    public void testFastest() {
        assertDegrees(120, nose(CONCORDE_HEIGHT, CONCORDE_SPEED));
        assertEquals(2.06, fastest(CONCORDE_HEIGHT, ALUMINUM_LIMIT), 0.005);
        assertEquals(3.31, fastest(HIGH, TITANIUM_LIMIT), 0.005);
    }

    @Test
    public void testSkin() {
        assertDegrees(349, airAtSkin(HIGH, CRUISE));
        assertDegrees(250, skin(BLACK_PAINT, HEAT_PER_DEGREE));
        assertDegrees(317, skin(BARE_TITANIUM, HEAT_PER_DEGREE));
        assertDegrees(234, skin(BLACK_PAINT, 30));
        assertDegrees(263, skin(BLACK_PAINT, 50));
        Area meter = new Area(1, Area.Unit.m2);
        assertEquals(4000, Heat.radiatedPower(meter, skin(BLACK_PAINT, HEAT_PER_DEGREE), BLACK_PAINT).si, 60);
    }

    @Test
    public void testGap() {
        assertEquals(1.9, mm(gap(HOT, FRAME)), 0.05);
        assertEquals(0, mm(gap(HOT, HOT)), 1e-9);
        for (double[] expected : new double[][] {{20, 1.9}, {100, 1.4}, {200, 0.7}, {300, 0}}) {
            assertEquals(expected[1], mm(gapLeft(expected[0])), 0.06);
        }
    }

    private static void assertDegrees(double expected, Temperature temperature) {
        assertEquals(expected, celsius(temperature), 0.6);
    }
}
