package jquanta.physics.earth;

import jquanta.physics.internal.AbsoluteZero;
import org.djunits.quantity.Density;
import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;
import org.djunits.quantity.Temperature;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AtmosphereTest {

    // The numbers come from the tables of the U.S. Standard Atmosphere, 1976 (NOAA, NASA and the US Air Force), page 50 and
    // further. The heights are geometric heights above the sea.
    private static final double[][] TABLE = {
            // height m, temperature K, pressure Pa, density kg/m³
            {0, 288.150, 101325, 1.2250},
            {1000, 281.651, 89876, 1.1117},
            {5000, 255.676, 54048, 0.73643},
            {10000, 223.252, 26500, 0.41351},
            {11000, 216.774, 22700, 0.36480},
            {20000, 216.650, 5529.3, 0.088910},
            {30000, 226.509, 1197.0, 0.018410},
            {50000, 270.650, 79.779, 0.0010269},
            {70000, 219.585, 5.2209, 8.2829e-5},
            {86000, 186.946, 0.37338, 6.958e-6}};

    @Test
    public void testTheTable() {
        for (double[] row : TABLE) {
            Length height = meters(row[0]);
            assertEquals(row[1], kelvin(Atmosphere.temperature(height)), 0.01, "temperature at " + row[0]);
            assertEquals(row[2], Atmosphere.pressure(height).si, 0.001 * row[2], "pressure at " + row[0]);
            assertEquals(row[3], Atmosphere.density(height).si, 0.001 * row[3], "density at " + row[0]);
        }
    }

    @Test
    public void testTheSea() {
        assertEquals(Atmosphere.SEA_LEVEL_PRESSURE.si, Atmosphere.pressure(Length.ZERO).si, 1e-6);
        assertEquals(Atmosphere.SEA_LEVEL_DENSITY.si, Atmosphere.density(Length.ZERO).si, 1e-4);
        assertEquals(15, Atmosphere.temperature(Length.ZERO).getInUnit(Temperature.Unit.degC), 1e-9);
        // The Dead Sea, 430 m below the sea: warmer and heavier air
        assertTrue(Atmosphere.density(meters(-430)).gt(Atmosphere.SEA_LEVEL_DENSITY));
    }

    @Test
    public void testSpeedOfSound() {
        // 340.29 m/s at the sea, 295.07 m/s from 11 to 20 km, in the table as well
        assertEquals(340.29, Atmosphere.speedOfSound(Length.ZERO).si, 0.01);
        assertEquals(295.07, Atmosphere.speedOfSound(meters(15000)).si, 0.01);
        // A booster at 1000 m/s at 30 km goes more than three times as fast as sound
        assertEquals(3.31, Atmosphere.machNumber(new Speed(1000, Speed.Unit.m_s), meters(30000)), 0.01);
        assertEquals(1, Atmosphere.machNumber(new Speed(-340.29, Speed.Unit.m_s), Length.ZERO), 1e-4);
    }

    @Test
    public void testHalfThePressure() {
        // The pressure halves at about 5.5 km
        assertEquals(0.5, Atmosphere.pressure(meters(5500)).si / Atmosphere.SEA_LEVEL_PRESSURE.si, 0.01);
    }

    @Test
    public void testHigherUp() {
        // Above the standard, the air keeps getting thinner, smoothly, and the temperature of 86 km stays
        double previous = Double.MAX_VALUE;
        for (int km = 0; km <= 150; km++) {
            double density = Atmosphere.density(meters(1000 * km)).si;
            assertTrue(density < previous, "the air gets thinner at " + km + " km");
            assertTrue(density > 0);
            previous = density;
        }
        assertEquals(kelvin(Atmosphere.temperature(Atmosphere.TOP)), kelvin(Atmosphere.temperature(meters(120000))), 1e-9);
        // At 100 km, less than a millionth of the sea; the real value is 5.6e-7 kg/m³
        Density hundred = Atmosphere.density(meters(100000));
        assertTrue(hundred.si < 1e-6 * Atmosphere.SEA_LEVEL_DENSITY.si);
        assertEquals(5.6e-7, hundred.si, 0.15 * 5.6e-7);
    }

    @Test
    public void testWrongValues() {
        assertThrows(IllegalArgumentException.class, () -> Atmosphere.density(meters(-5001)));
        assertThrows(IllegalArgumentException.class, () -> Atmosphere.pressure(Length.NaN));
        assertThrows(IllegalArgumentException.class, () -> Atmosphere.temperature(meters(Double.NEGATIVE_INFINITY)));
        assertThrows(IllegalArgumentException.class, () -> Atmosphere.speedOfSound(meters(-6000)));
    }

    private static double kelvin(Temperature temperature) {
        return AbsoluteZero.distanceTo(temperature).si;
    }

    private static Length meters(double meters) {
        return new Length(meters, Length.Unit.m);
    }
}
