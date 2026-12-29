package jquanta.physics.exercises.level1;

import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.physics.exercises.level1.HowDoYouFindAnInvisiblePlanet.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class HowDoYouFindAnInvisiblePlanetTest {

    private static final List<Measurement> MEASUREMENTS = read();
    private static final List<Duration> MIDDLES = middles(MEASUREMENTS);

    @Test
    public void testShadow() {
        assertEquals(0.0101, dip(SolarSystem.JUPITER.radius(), SolarSystem.SUN.radius()), 0.00005);
        assertEquals(0.000084, dip(SolarSystem.EARTH.radius(), SolarSystem.SUN.radius()), 0.0000005);
        assertEquals(0.0035, dip(SolarSystem.EARTH.radius(), SolarSystem.SUN.radius().scaleBy(0.154)), 0.00005);
    }

    @Test
    public void testDips() {
        assertEquals(3758, MEASUREMENTS.size());
        double[] expected = {1.78, 5.30, 8.83, 12.36, 15.88, 19.41, 22.93, 26.46};
        assertEquals(expected.length, MIDDLES.size());
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], days(MIDDLES.get(i)), 0.006);
        }
        // Astronomers say 3.52475 days
        assertEquals(3.525, days(year(MIDDLES)), 0.0005);
    }

    @Test
    public void testPlanet() {
        double depth = depth(MEASUREMENTS, MIDDLES);
        assertEquals(0.0159, depth, 0.00005);
        Length radius = planetRadius(depth, STAR_RADIUS);
        assertEquals(101_600, radius.getInUnit(Length.Unit.km), 100);
        assertEquals(1.45, radius.divide(SolarSystem.JUPITER.radius()).si, 0.005);
        // The other way around
        assertEquals(depth, dip(radius, STAR_RADIUS), 1e-12);
    }

    @Test
    public void testDistance() {
        Length distance = Gravitation.orbitRadius(STAR_MASS, year(MIDDLES));
        assertEquals(6.94e6, distance.getInUnit(Length.Unit.km), 0.005e6);
        assertEquals(8, SolarSystem.MERCURY.orbitRadius().divide(distance).si, 0.5);
        assertEquals(9, oneIn(STAR_RADIUS, distance), 0.5);
    }

    @Test
    public void testTheEarth() {
        assertEquals(215, oneIn(SolarSystem.SUN.radius(), SolarSystem.EARTH.orbitRadius()), 0.5);
        assertEquals(0.00018, noise(MEASUREMENTS), 0.000005);
    }
}
