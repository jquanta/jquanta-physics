package jquanta.physics.exercises.level3;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level3.WhichBuildingsFall.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhichBuildingsFall. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WhichBuildingsFallTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testBuilding() {
        assertNotNull(building(10), "building still returns null");
        assertEquals(1, building(10).period().si, 1e-9);
        assertEquals(0.05, building(10).damping(), 1e-9);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testFurthest() {
        Length furthest = furthest(building(20), LAKE, NEVER_CRACKS);
        assertNotNull(furthest, "furthest still returns null");
        assertEquals(0.99, furthest.si, 0.02);
        assertEquals(0.033, furthest(building(10), LAKE, NEVER_CRACKS).si, 0.002);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testFelt() {
        assertNotNull(felt(building(1), LAKE), "felt still returns null");
        // A very stiff building does exactly what the ground does
        assertEquals(0.10, felt(building(1), LAKE).si / 9.81, 0.003);
        assertEquals(0.99, felt(building(20), LAKE).si / 9.81, 0.02);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testDamage() {
        assertEquals(14.4, damage(building(10), LAKE, STRENGTH), 0.5);
        assertTrue(damage(building(3), LAKE, STRENGTH) < 1, "A small building doesn't crack");
        assertTrue(damage(building(44), LAKE, STRENGTH) < 1, "A tall building doesn't crack");
    }
}
