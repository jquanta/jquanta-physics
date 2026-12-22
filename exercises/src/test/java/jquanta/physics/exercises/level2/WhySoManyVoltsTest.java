package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level2.WhySoManyVolts.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhySoManyVoltsTest {

    @Test
    public void testCurrent() {
        assertAmperes(3149, current(kilovolts(110)));
        assertAmperes(2309, current(kilovolts(150)));
        assertAmperes(1575, current(kilovolts(220)));
        assertAmperes(912, current(kilovolts(380)));
    }

    @Test
    public void testResistance() {
        assertEquals(2.74, bundleResistance().getInUnit(ElectricalResistance.Unit.ohm), 0.005);
    }

    @Test
    public void testHeatLost() {
        assertMegawatts(81, heatLost(kilovolts(110)));
        assertMegawatts(44, heatLost(kilovolts(150)));
        assertMegawatts(20, heatLost(kilovolts(220)));
        assertEquals(6.8, heatLost(kilovolts(380)).getInUnit(Power.Unit.MW), 0.05);

        assertEquals(13.6, percentLost(kilovolts(110)), 0.05);
        assertEquals(7.3, percentLost(kilovolts(150)), 0.05);
        assertEquals(3.4, percentLost(kilovolts(220)), 0.05);
        assertEquals(1.1, percentLost(kilovolts(380)), 0.05);

        // Twice the voltage, a quarter of the heat
        assertEquals(0.25, heatLost(kilovolts(300)).divide(heatLost(kilovolts(150))).si, 1e-9);
    }

    @Test
    public void testTooMuchForTheWires() {
        assertAmperes(2720, bundleMaximum());
        assertTrue(tooMuchForTheWires(kilovolts(110)));
        assertFalse(tooMuchForTheWires(kilovolts(150)));
        assertFalse(tooMuchForTheWires(kilovolts(380)));
    }

    @Test
    public void testLessThanOnePercent() {
        assertEquals(406, voltageForLessThan(1).getInUnit(ElectricPotential.Unit.kV), 1e-9);
        assertTrue(percentLost(kilovolts(405)) >= 1);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(1.5, current(SOCKET).getInUnit(ElectricCurrent.Unit.kA) / 1000, 0.05);
        Energy saved = jquanta.physics.electricity.Electricity.energyUsed(
                heatLost(kilovolts(150)).subtract(heatLost(kilovolts(380))), new Duration(365, Duration.Unit.day));
        assertEquals(324, saved.getInUnit(Energy.Unit.GWh), 0.5);
        assertEquals(22.5, daysOfFullPower(saved), 0.05);
    }

    private static void assertAmperes(double expected, ElectricCurrent current) {
        assertEquals(expected, current.getInUnit(ElectricCurrent.Unit.A), 0.5);
    }

    private static void assertMegawatts(double expected, Power power) {
        assertEquals(expected, power.getInUnit(Power.Unit.MW), 0.5);
    }
}
