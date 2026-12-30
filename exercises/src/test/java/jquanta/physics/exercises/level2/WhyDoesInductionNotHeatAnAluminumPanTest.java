package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level2.WhyDoesInductionNotHeatAnAluminumPan.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhyDoesInductionNotHeatAnAluminumPanTest {

    @Test
    public void testFrequencyOfTheHob() {
        assertEquals(1.36, capacitance().getInUnit(ElectricalCapacitance.Unit.muF), 1e-9);
        assertEquals(25.1, kilohertz(frequency()), 0.05);
        // Close to the 24.7 kHz at which the note measured full power
        assertEquals(24.7, kilohertz(frequency()), 0.5);
    }

    @Test
    public void testWhySoFast() {
        assertKilohertz(29.3, frequencyWith(microfarad(1)));
        assertKilohertz(20.7, frequencyWith(microfarad(2)));
        assertKilohertz(16.9, frequencyWith(microfarad(3)));
        assertKilohertz(14.7, frequencyWith(microfarad(4)));

        assertFalse(canYouHear(frequencyWith(microfarad(1))));
        assertFalse(canYouHear(frequencyWith(microfarad(2))));
        assertTrue(canYouHear(frequencyWith(microfarad(3))));
        assertTrue(canYouHear(frequencyWith(microfarad(4))));
        assertFalse(canYouHear(frequency()));
    }

    @Test
    public void testSkinDepth() {
        assertMillimeters(0.108, skinDepth(STEEL, frequency()));
        assertMillimeters(0.536, skinDepth(ALUMINUM, frequency()));
        assertMillimeters(0.418, skinDepth(COPPER, frequency()));

        assertEquals(84, percentInTopLayer(STEEL, TOP_LAYER), 0.5);
        assertEquals(31, percentInTopLayer(ALUMINUM, TOP_LAYER), 0.5);
        assertEquals(38, percentInTopLayer(COPPER, TOP_LAYER), 0.5);

        // The skin of aluminum is five times as thick as that of steel
        assertEquals(5, skinDepth(ALUMINUM, frequency()).divide(skinDepth(STEEL, frequency())).si, 0.1);

        // Close to the table of Moreland at 24 kHz: 0.10, 0.56 and 0.43 mm
        Frequency moreland = new Frequency(24, Frequency.Unit.kHz);
        assertEquals(0.10, skinDepth(STEEL, moreland).getInUnit(Length.Unit.mm), 0.015);
        assertEquals(0.56, skinDepth(ALUMINUM, moreland).getInUnit(Length.Unit.mm), 0.015);
        assertEquals(0.43, skinDepth(COPPER, moreland).getInUnit(Length.Unit.mm), 0.015);
    }

    @Test
    public void testHeat() {
        assertMilliohm(2.1361, 0.00005, surfaceResistance(STEEL, frequency()));
        assertMilliohm(0.0532, 0.00005, surfaceResistance(ALUMINUM, frequency()));
        assertMilliohm(0.0414, 0.00005, surfaceResistance(COPPER, frequency()));

        assertEquals(1, timesAsMuchHeatInSteel(STEEL), 1e-9);
        assertEquals(40, timesAsMuchHeatInSteel(ALUMINUM), 0.5);
        assertEquals(52, timesAsMuchHeatInSteel(COPPER), 0.5);

        assertWatts(2450, heatWithSameCurrent(STEEL, frequency()));
        assertWatts(61, heatWithSameCurrent(ALUMINUM, frequency()));
        assertWatts(48, heatWithSameCurrent(COPPER, frequency()));

        // Steel wins twice: 8 times the resistivity, and a 5 times thinner skin
        assertEquals(8, STEEL.resistivity().si / ALUMINUM.resistivity().si, 0.1);

        assertEquals(6.3, timesTheCurrent(ALUMINUM, frequency()), 0.05);
        assertEquals(1, timesTheCurrent(STEEL, frequency()), 1e-9);
    }

    @Test
    public void testTheWholePicture() {
        // What the chart shows
        assertEquals(1500, heatWithSameCurrent(STEEL, new Frequency(10, Frequency.Unit.kHz)).getInUnit(Power.Unit.W), 50);
        assertEquals(5000, heatWithSameCurrent(STEEL, new Frequency(100, Frequency.Unit.kHz)).getInUnit(Power.Unit.W), 150);
        assertEquals(120, heatWithSameCurrent(ALUMINUM, new Frequency(100, Frequency.Unit.kHz)).getInUnit(Power.Unit.W), 5);

        Frequency sameAsSteel = frequencyForSameHeatAsSteel(ALUMINUM);
        assertEquals(40.6, sameAsSteel.getInUnit(Frequency.Unit.MHz), 0.05);
        assertWatts(2450, heatWithSameCurrent(ALUMINUM, sameAsSteel));
        // 400 times the 100 kHz of the switches
        assertEquals(400, sameAsSteel.getInUnit(Frequency.Unit.kHz) / 100, 10);
    }

    @Test
    public void testExtraChallenges() {
        // The mistake in the note
        assertEquals(795, frequencyWith(ElectricalInductance.of(29.5, "mH"), capacitance()).getInUnit(Frequency.Unit.Hz), 0.5);
        assertTrue(canYouHear(frequencyWith(ElectricalInductance.of(29.5, "mH"), capacitance())));

        // Aluminum foil
        assertMilliohm(1.78, 0.005, foilResistance());
        assertWatts(2043, heatInFoil());

        // An all-metal hob
        assertWatts(115, heatWithSameCurrent(ALUMINUM, ALL_METAL_HOB));
        assertEquals(1.9, heatWithSameCurrent(ALUMINUM, ALL_METAL_HOB).divide(heatWithSameCurrent(ALUMINUM, frequency())).si,
                0.05);
        assertEquals(4.6, timesTheCurrent(ALUMINUM, ALL_METAL_HOB), 0.05);
    }

    private static ElectricalCapacitance microfarad(double value) {
        return new ElectricalCapacitance(value, ElectricalCapacitance.Unit.muF);
    }

    private static void assertKilohertz(double expected, Frequency actual) {
        assertEquals(expected, kilohertz(actual), 0.05);
    }

    private static void assertMillimeters(double expected, Length actual) {
        assertEquals(expected, actual.getInUnit(Length.Unit.mm), 0.0005);
    }

    private static void assertMilliohm(double expected, double delta, ElectricalResistance actual) {
        assertEquals(expected, actual.getInUnit(ElectricalResistance.Unit.mohm), delta);
    }

    private static void assertWatts(double expected, Power actual) {
        assertEquals(expected, actual.getInUnit(Power.Unit.W), 0.5);
    }
}
