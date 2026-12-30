package jquanta.physics.exercises.level2;

import jquanta.physics.space.Gravitation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level2.WeighJupiter.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WeighJupiterTest {

    @Test
    public void testIo() {
        assertEquals(1.899865395e27, IO.jupiter().si, 1e18);
        assertEquals(0.09, percentOff(IO.jupiter()), 0.005);
        assertEquals(318, earths(IO.jupiter()), 0.5);

        // More than twice as heavy as all the other planets together
        double others = 0;
        for (SolarSystem planet : SolarSystem.values()) {
            if (planet != SolarSystem.SUN && planet != SolarSystem.MOON && planet != SolarSystem.JUPITER) {
                others += planet.mass().si;
            }
        }
        assertTrue(JUPITER.si > 2 * others);
    }

    @Test
    public void testFourMoons() {
        assertTimes1e24(1899.9, IO.jupiter());
        assertTimes1e24(1899.1, EUROPA.jupiter());
        assertTimes1e24(1898.5, GANYMEDE.jupiter());
        assertTimes1e24(1898.5, CALLISTO.jupiter());

        assertEquals(0.09, percentOff(IO.jupiter()), 0.005);
        assertEquals(0.05, percentOff(EUROPA.jupiter()), 0.005);
        assertEquals(0.02, percentOff(GANYMEDE.jupiter()), 0.005);
        assertEquals(0.02, percentOff(CALLISTO.jupiter()), 0.005);
        for (Moon moon : MOONS) {
            assertTrue(Math.abs(percentOff(moon.jupiter())) < 0.1, moon.name());
        }
    }

    @Test
    public void testChart() {
        assertEquals(4.46, CALLISTO.orbitRadius().divide(IO.orbitRadius()).si, 0.005);
        assertEquals(9.43, CALLISTO.period().divide(IO.period()).si, 0.005);

        // The line made with Io goes through the other moons
        for (Moon moon : MOONS) {
            Duration line = Gravitation.orbitalPeriod(IO.jupiter(), moon.orbitRadius());
            assertEquals(moon.period().si, line.si, 0.001 * moon.period().si, moon.name());
        }
        // At 2,000,000 km, more than 18 days
        assertTrue(Gravitation.orbitalPeriod(IO.jupiter(), km(2_000_000)).getInUnit(Duration.Unit.day) > 18);
        assertNotNull(chart());
    }

    @Test
    public void testMeasureItYourself() {
        assertEquals(42.46, IO.period().getInUnit(Duration.Unit.h), 0.005);

        Mass once = Gravitation.centralMass(IO.orbitRadius(), ONE_ROUND_MEASURED);
        assertTimes1e24(1941.6, once);
        assertEquals(2.3, percentOff(once), 0.05);

        Mass tenRounds = Gravitation.centralMass(IO.orbitRadius(), TEN_ROUNDS_MEASURED.scaleBy(0.1));
        assertTimes1e24(1900.7, tenRounds);
        assertEquals(0.14, percentOff(tenRounds), 0.005);

        Mass tooFar = Gravitation.centralMass(IO.orbitRadius().scaleBy(DISTANCE_TOO_LARGE), IO.period());
        assertTimes1e24(2199.3, tooFar);
        assertEquals(15.9, percentOff(tooFar), 0.05);

        // 42 hours is 1.1% too short
        assertEquals(1.1, 100 * (1 - ONE_ROUND_MEASURED.divide(IO.period()).si), 0.05);
    }

    @Test
    public void testLightEnough() {
        assertEquals(0.0047, percentOfJupiter(IO), 0.00005);
        assertEquals(0.0025, percentOfJupiter(EUROPA), 0.00005);
        assertEquals(0.0078, percentOfJupiter(GANYMEDE), 0.00005);
        assertEquals(0.0057, percentOfJupiter(CALLISTO), 0.00005);

        // 50 km more or less for Io is already 0.04% in the mass
        assertEquals(0.04, percentFromRounding(IO), 0.005);

        // Ganymede is wider than Mercury, but less than half as heavy
        assertTrue(new Length(2631.2, Length.Unit.km).gt(SolarSystem.MERCURY.radius()));
        assertTrue(GANYMEDE.mass().si < 0.5 * SolarSystem.MERCURY.mass().si);
    }

    @Test
    public void testWhereTheDifferencesComeFrom() {
        assertEquals(0.063, percentFromWaist(IO), 0.0005);
        assertEquals(0.003, percentFromWaist(CALLISTO), 0.0005);
        assertEquals(0, percentOfMoonsInside(IO), 1e-12);
        assertEquals(0.015, percentOfMoonsInside(CALLISTO), 0.0005);
        assertTrue(percentOfMoonsInside(CALLISTO) > 0.5 * percentOff(CALLISTO.jupiter()));

        // The waist, the moon itself and the moons closer by explain all four differences, up to the rounding
        for (Moon moon : MOONS) {
            double explained = percentFromWaist(moon) + percentOfJupiter(moon) + percentOfMoonsInside(moon);
            assertEquals(explained, percentOff(moon.jupiter()), percentFromRounding(moon), moon.name());
        }
    }

    @Test
    public void testExtraChallenges() {
        Mass sun = Gravitation.centralMass(SolarSystem.EARTH.orbitRadius(), EARTH_YEAR);
        assertEquals(1.98842e30, sun.si, 0.000005e30);
        assertEquals(333_000, sun.divide(EARTH).si, 500);

        Mass earth = Gravitation.centralMass(SolarSystem.MOON.orbitRadius(), MOON_ROUND);
        assertEquals(6.029e24, earth.si, 0.0005e24);
        assertEquals(1.0, percentMore(earth, EARTH), 0.05);
        assertEquals(1.2, 100 * SolarSystem.MOON.mass().divide(EARTH).si, 0.05);

        Mass mars = Gravitation.centralMass(PHOBOS_ORBIT, PHOBOS_ROUND);
        assertEquals(0.6426e24, mars.si, 0.00005e24);
        assertEquals(0.1, percentMore(mars, SolarSystem.MARS.mass()), 0.05);

        for (Moon moon : MOONS) {
            assertEquals(41.7, squared(moon) / cubed(moon), 0.05, moon.name());
        }
    }

    @Test
    public void testGravitationalConstant() {
        // NASA's G × M for Jupiter, 126.687 × 10^6 km³/s², divided by G is the mass on the fact sheet
        assertEquals(JUPITER.si, 126.687e15 / org.djunits.util.Constants.G.si, 0.0001 * JUPITER.si);
    }

    private static void assertTimes1e24(double expected, Mass mass) {
        assertEquals(expected, mass.si / 1e24, 0.05);
    }
}
