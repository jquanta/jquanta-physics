package jquanta.physics.earth;

import jquanta.physics.earth.Thermosphere.Sun;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ThermosphereTest {

    @Test
    public void testAverageSun() {
        // The densities of the CIRA-72 model, for the same temperature of 1000 kelvin. Source: D. Vallado, Fundamentals of
        // Astrodynamics and Applications, table 8-4. Two models of the same air: they agree within a few percent to a fifth
        assertDensity(3.725e-12, 400);
        assertDensity(6.967e-13, 500);
        assertDensity(1.454e-13, 600);
        assertDensity(3.614e-14, 700);
        assertDensity(1.170e-14, 800);
        assertDensity(3.019e-15, 1000);
    }

    @Test
    public void testFitsToTheAtmosphereBelow() {
        // At 100 kilometers, the standard atmosphere has about 5.6 * 10^-7 kg/m³
        for (Sun sun : Sun.values()) {
            assertEquals(5.6e-7, Thermosphere.density(km(100), sun).si, 0.3e-7);
        }
    }

    @Test
    public void testTheSunMakesTheAirSwell() {
        for (int height = 200; height <= 2000; height += 100) {
            double average = Thermosphere.density(km(height)).si;
            assertTrue(Thermosphere.density(km(height), Sun.QUIET).si < average);
            assertTrue(Thermosphere.density(km(height), Sun.ACTIVE).si > average);
            assertTrue(Thermosphere.density(km(height + 100)).si < average);
        }
    }

    @Test
    public void testOutsideTheModel() {
        assertThrows(IllegalArgumentException.class, () -> Thermosphere.density(km(99)));
        assertThrows(IllegalArgumentException.class, () -> Thermosphere.density(km(2501)));
    }

    private static void assertDensity(double expected, double height) {
        assertEquals(1, Thermosphere.density(km(height)).si / expected, 0.2);
    }

    private static Length km(double value) {
        return new Length(value, Length.Unit.km);
    }
}
