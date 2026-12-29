package jquanta.physics.space;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OrbitTest {

    private static final Mass SUN = SolarSystem.SUN.mass();
    private static final Orbit TO_MARS = new Orbit(SUN, SolarSystem.EARTH.orbitRadius(), SolarSystem.MARS.orbitRadius());
    /** Halley's comet comes to 0.586 AU from the Sun, and goes to 35.1 AU. */
    private static final Orbit HALLEY = new Orbit(SUN, au(0.586), au(35.1));

    @Test
    public void testCircle() {
        Length radius = au(1);
        Orbit circle = new Orbit(SUN, radius, radius);
        assertEquals(0, circle.eccentricity(), 1e-15);
        assertEquals(Gravitation.orbitalPeriod(SUN, radius).si, circle.period().si, 1e-3);
        assertEquals(Gravitation.orbitalSpeed(SUN, radius).si, circle.speedAt(radius).si, 1e-6);
        assertEquals(90, circle.angleAt(circle.period().scaleBy(0.25)).getInUnit(Angle.Unit.deg), 1e-9);
    }

    @Test
    public void testHalley() {
        // Halley's comet has an eccentricity of 0.967, needs 75 years, and goes 54.5 km/s when it is closest.
        // Source: https://en.wikipedia.org/wiki/Halley%27s_Comet
        assertEquals(0.967, HALLEY.eccentricity(), 0.0005);
        assertEquals(75, HALLEY.period().getInUnit(Duration.Unit.day) / 365.25, 0.8);
        assertEquals(54.5, HALLEY.speedAt(HALLEY.closest()).getInUnit(Speed.Unit.km_s), 0.2);
    }

    @Test
    public void testToMars() {
        // A flight to Mars along half an ellipse takes about 259 days, and starts 2.9 km/s faster than the Earth.
        // Source: https://en.wikipedia.org/wiki/Hohmann_transfer_orbit
        assertEquals(259, TO_MARS.period().getInUnit(Duration.Unit.day) / 2, 0.5);
        assertEquals(2.9, TO_MARS.speedAt(TO_MARS.closest()).subtract(SolarSystem.EARTH.orbitalSpeed()).getInUnit(Speed.Unit.km_s), 0.05);
    }

    @Test
    public void testPlaces() {
        for (Orbit orbit : new Orbit[] {TO_MARS, HALLEY}) {
            Duration half = orbit.period().scaleBy(0.5);
            assertEquals(orbit.closest().si, orbit.distanceAt(Duration.ZERO).si, 1);
            assertEquals(orbit.farthest().si, orbit.distanceAt(half).si, 1);
            assertEquals(180, orbit.angleAt(half).getInUnit(Angle.Unit.deg), 1e-6);
            assertEquals(540, orbit.angleAt(half.scaleBy(3)).getInUnit(Angle.Unit.deg), 1e-6);
            assertEquals(-360, orbit.angleAt(half.scaleBy(-2)).getInUnit(Angle.Unit.deg), 1e-6);
        }
    }

    @Test
    public void testSameAreaInTheSameTime() {
        // Kepler's second law: distance² × turning is the same everywhere in the orbit
        Duration step = HALLEY.period().scaleBy(1e-6);
        double first = 0;
        for (double part : new double[] {0.001, 0.1, 0.3, 0.6}) {
            Duration time = HALLEY.period().scaleBy(part);
            double turned = HALLEY.angleAt(time.add(step)).si - HALLEY.angleAt(time.subtract(step)).si;
            double distance = HALLEY.distanceAt(time).si;
            double area = distance * distance * turned;
            first = first == 0 ? area : first;
            assertEquals(1, area / first, 1e-4);
        }
    }

    @Test
    public void testImpossibleOrbits() {
        assertThrows(IllegalArgumentException.class, () -> new Orbit(SUN, au(2), au(1)));
        assertThrows(IllegalArgumentException.class, () -> new Orbit(SUN, Length.ZERO, au(1)));
        assertThrows(IllegalArgumentException.class, () -> new Orbit(Mass.ZERO, au(1), au(1)));
        assertThrows(IllegalArgumentException.class, () -> TO_MARS.speedAt(au(2)));
    }

    private static Length au(double value) {
        return new Length(value, Length.Unit.AU);
    }
}
