package jquanta.physics.space;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * We calculate these answers from the mass, the size and the distance. NASA publishes them as well, in the same fact sheets. The
 * escape speed differs a bit more, because NASA calculates it with the radius at the equator, and the planets are not quite round.
 */
public class SolarSystemTest {

    @Test
    public void testPlanets() {
        // gravity in m/s2, escape speed in km/s, time of one orbit in days
        check(SolarSystem.MERCURY, 3.70, 4.3, 87.969);
        check(SolarSystem.VENUS, 8.87, 10.36, 224.701);
        check(SolarSystem.EARTH, 9.82, 11.19, 365.256);
        check(SolarSystem.MARS, 3.73, 5.03, 686.980);
        check(SolarSystem.JUPITER, 25.92, 59.5, 4332.589);
        check(SolarSystem.SATURN, 11.19, 35.5, 10755.699);
        check(SolarSystem.URANUS, 9.01, 21.3, 30685.400);
        check(SolarSystem.NEPTUNE, 11.27, 23.5, 60189.018);
    }

    private static void check(SolarSystem planet, double gravity, double escapeSpeed, double days) {
        assertEquals(gravity, planet.gravity().si, gravity * 0.005);
        assertEquals(escapeSpeed, planet.escapeSpeed().getInUnit(Speed.Unit.km_s), escapeSpeed * 0.02);
        // Saturn is 0.6% off, the others much less: we pretend that the planets don't pull on each other, and that orbits are circles
        assertEquals(days, planet.orbitalPeriod().getInUnit(Duration.Unit.day), days * 0.01);
    }

    @Test
    public void testMoon() {
        assertEquals(1.62, SolarSystem.MOON.gravity().si, 0.005);
        assertEquals(27.3, SolarSystem.MOON.orbitalPeriod().getInUnit(Duration.Unit.day), 0.3);
        assertEquals(SolarSystem.EARTH, SolarSystem.MOON.center());
    }

    @Test
    public void testOrbitOfTheEarth() {
        // NASA: 149.598 million km from the Sun, at 29.78 km/s on average
        assertEquals(149.598e9, SolarSystem.EARTH.orbitRadius().si, 1);
        assertEquals(29.78, SolarSystem.EARTH.orbitalSpeed().getInUnit(Speed.Unit.km_s), 0.01);
        assertEquals(1.022, SolarSystem.MOON.orbitalSpeed().getInUnit(Speed.Unit.km_s), 0.01);
        assertThrows(IllegalStateException.class, SolarSystem.SUN::orbitalSpeed);
    }

    @Test
    public void testSunOrbitsNothing() {
        assertEquals(274, SolarSystem.SUN.gravity().si, 0.5);
        assertThrows(IllegalStateException.class, SolarSystem.SUN::center);
        assertThrows(IllegalStateException.class, SolarSystem.SUN::orbitRadius);
        assertThrows(IllegalStateException.class, SolarSystem.SUN::orbitalPeriod);
    }
}
