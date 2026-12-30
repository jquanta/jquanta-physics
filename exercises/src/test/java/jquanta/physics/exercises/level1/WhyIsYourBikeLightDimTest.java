package jquanta.physics.exercises.level1;

import jquanta.physics.electricity.Magnetism;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level1.WhyIsYourBikeLightDim.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhyIsYourBikeLightDimTest {

    @Test
    public void testTurnsPerSecond() {
        assertEquals(0.69, turnsPerSecond(kmh(5), WHEEL).getInUnit(Frequency.Unit.Hz), 0.005);
        assertEquals(2.08, turnsPerSecond(kmh(15), WHEEL).getInUnit(Frequency.Unit.Hz), 0.005);
        assertEquals(4.17, turnsPerSecond(kmh(30), WHEEL).getInUnit(Frequency.Unit.Hz), 0.005);
        assertEquals(42, turnsPerSecond(kmh(5), WHEEL).getInUnit(Frequency.Unit.rpm), 0.5);
        assertEquals(125, turnsPerSecond(kmh(15), WHEEL).getInUnit(Frequency.Unit.rpm), 0.5);
        assertEquals(250, turnsPerSecond(kmh(30), WHEEL).getInUnit(Frequency.Unit.rpm), 0.5);
    }

    @Test
    public void testFrequency() {
        assertHertz(9.7, frequency(kmh(5), WHEEL));
        assertHertz(29.2, frequency(kmh(15), WHEEL));
        assertHertz(58.3, frequency(kmh(30), WHEEL));
        assertEquals(25.7, speedFor(SOCKET).getInUnit(Speed.Unit.km_h), 0.05);
        assertEquals(50, frequency(speedFor(SOCKET), WHEEL).getInUnit(Frequency.Unit.Hz), 1e-9);

        // The newest rules: at least 6 Hz at 5 km/h
        assertTrue(frequency(kmh(5), WHEEL).getInUnit(Frequency.Unit.Hz) >= 6);
    }

    @Test
    public void testFaraday() {
        assertEquals(125, flux(MAGNETS).getInUnit(MagneticFlux.Unit.muWb), 1e-9);
        assertEquals(250, flux(MAGNETS).scaleBy(2).getInUnit(MagneticFlux.Unit.muWb), 1e-9);
        assertEquals(17.1, halfWave(kmh(15), WHEEL).getInUnit(Duration.Unit.ms), 0.05);
        assertVolts(14.6, voltage(kmh(15)));
        // The real dynamo gave 15.0 V at 15 km/h
        assertEquals(15.0, MEASURED_SPEED[6], 1e-9);
        assertEquals(15.0, MEASURED_VOLTAGE[6], 1e-9);
    }

    @Test
    public void testVoltage() {
        assertVolts(4.9, voltage(kmh(5)));
        assertVolts(9.7, voltage(kmh(10)));
        assertVolts(14.6, voltage(kmh(15)));
        assertVolts(19.4, voltage(kmh(20)));
        assertVolts(29.2, voltage(kmh(30)));

        // Twice as fast: twice the voltage and twice the frequency
        assertEquals(2, voltage(kmh(30)).divide(voltage(kmh(15))).si, 1e-9);
        assertEquals(2, frequency(kmh(30), WHEEL).divide(frequency(kmh(15), WHEEL)).si, 1e-9);

        // The chart in the assignment: about 1 V at 1 km/h and 49 V at 50 km/h
        assertEquals(1.0, voltage(kmh(1)).getInUnit(ElectricPotential.Unit.V), 0.05);
        assertEquals(48.6, voltage(kmh(50)).getInUnit(ElectricPotential.Unit.V), 0.05);
        assertNotNull(chart());

        // Up to 20 km/h, our dynamo is less than 0.75 V from the measured one; faster, the real one stays below it
        for (int i = 0; i < MEASURED_SPEED.length; i++) {
            double ours = voltage(kmh(MEASURED_SPEED[i])).getInUnit(ElectricPotential.Unit.V);
            if (MEASURED_SPEED[i] <= 20) {
                assertEquals(MEASURED_VOLTAGE[i], ours, 0.75);
            } else {
                assertTrue(MEASURED_VOLTAGE[i] < ours);
            }
        }
    }

    @Test
    public void testLamp() {
        double[] watts = {0.70, 1.37, 2.00, 2.64, 2.88, 4.48};
        double[] percents = {29, 57, 83, 110, 120, 187};
        for (int i = 0; i < watts.length; i++) {
            assertEquals(watts[i], lampPower(i).getInUnit(Power.Unit.W), 0.005);
            assertEquals(percents[i], percent(lampPower(i), LAMP), 0.5);
        }
        assertEquals(12, firstFullLight().getInUnit(Speed.Unit.km_h), 1e-9);

        // The draft of the newest rules: at least 0.4 W at 5 km/h
        assertTrue(lampPower(0).getInUnit(Power.Unit.W) >= 0.4);

        // Without the lamp, the real dynamo gives about 5.5 volts at 5 km/h
        assertVolts(5.5, measuredWithoutLamp(5));
        assertVolts(15.0, measuredWithoutLamp(15));
        // The current is lower at 14.5 km/h than at 12 km/h
        assertTrue(LAMP_CURRENT[4] < LAMP_CURRENT[3]);
    }

    @Test
    public void testWhatTheLightCosts() {
        double[] on = {22.0, 10.6, 5.2, 1.8};
        for (int i = 0; i < on.length; i++) {
            assertEquals(on[i], percent(watts(LIGHT_ON[i]), watts(BIKE_POWER[i])), 0.05);
        }
        assertEquals(6, fromYourLegs(FULL_LIGHT, HUB_DYNAMO).getInUnit(Power.Unit.W), 1e-9);
        assertEquals(10, fromYourLegs(FULL_LIGHT, BOTTLE_DYNAMO).getInUnit(Power.Unit.W), 1e-9);
    }

    @Test
    public void testExtraChallenges() {
        assertVolts(19.4, voltage(kmh(15), SMALL_WHEEL, MAGNETS));
        assertHertz(38.9, frequency(kmh(15), SMALL_WHEEL));
        assertEquals(0.91, voltage(kmh(15), WHEEL, Magnetism.EARTH_FIELD_AT_EQUATOR)
                .getInUnit(ElectricPotential.Unit.mV), 0.005);
        assertEquals(1.4, percent(watts(LIGHT_OFF[1]), watts(BIKE_POWER[1])), 0.05);
    }

    private static void assertVolts(double expected, ElectricPotential voltage) {
        assertEquals(expected, voltage.getInUnit(ElectricPotential.Unit.V), 0.05);
    }

    private static void assertHertz(double expected, Frequency frequency) {
        assertEquals(expected, frequency.getInUnit(Frequency.Unit.Hz), 0.05);
    }
}
