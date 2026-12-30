package jquanta.physics.exercises.level1;

import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.WhyDoesACableReelGetHot.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhyDoesACableReelGetHotTest {

    @Test
    public void testCurrentAndResistance() {
        assertEquals(8.7, current(HEATER).si, 0.05);
        assertEquals(1.06, resistance(CABLE).si, 0.005);
    }

    @Test
    public void testHeat() {
        assertEquals(5, heat(watts(500), CABLE).si, 0.5);
        assertEquals(20, heat(watts(1000), CABLE).si, 0.5);
        assertEquals(80, heat(HEATER, CABLE).si, 0.5);
        assertEquals(181, heat(watts(3000), CABLE).si, 0.5);
        assertEquals(2, heat(HEATER, CABLE).si / CABLE, 0.05);
        assertEquals(9, lostVoltage(HEATER, CABLE).si, 0.5);
        assertEquals(0.04, lostVoltage(HEATER, CABLE).divide(SOCKET).si, 0.0005);
        // Twice the power is twice the current, and four times the heat
        assertEquals(4, heat(HEATER, CABLE).si / heat(watts(1000), CABLE).si, 1e-9);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(48, heat(HEATER, CABLE).si * 1.5 / 2.5, 0.5);
        assertEquals(20, heat(HEATER, 10).si, 0.5);
        assertEquals(0.008, heat(watts(20), CABLE).si, 0.0005);
    }
}
