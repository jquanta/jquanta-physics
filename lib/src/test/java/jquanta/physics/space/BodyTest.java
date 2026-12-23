package jquanta.physics.space;

import org.djunits.quantity.*;
import org.djunits.vecmat.d3.Vector3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BodyTest {

    private static final Mass SUN_MASS = SolarSystem.SUN.mass();
    private static final Mass EARTH_MASS = SolarSystem.EARTH.mass();
    /** The mean distance from the Earth to the Sun, and the mean speed of the Earth, from the NASA Earth fact sheet. */
    private static final Length EARTH_DISTANCE = new Length(149.598e6, Length.Unit.km);
    private static final Speed EARTH_SPEED = new Speed(29.78, Speed.Unit.km_s);

    private static final Body SUN = new Body(SUN_MASS, place(0, 0), velocity(0, 0));
    private static final Body EARTH = new Body(EARTH_MASS, place(EARTH_DISTANCE.si, 0), velocity(0, EARTH_SPEED.si));

    @Test
    public void testPullOfTheSunOnTheEarth() {
        // The Sun keeps the Earth in its circle: the pull is v² / r = 29.78² / 149.598e6 km = 5.93 mm/s², toward the Sun
        Vector3.Col<Acceleration> pull = EARTH.pullFrom(List.of(SUN, EARTH));
        double circle = EARTH_SPEED.si * EARTH_SPEED.si / EARTH_DISTANCE.si;
        assertEquals(circle, pull.normL2().si, 0.002 * circle);
        assertEquals(-pull.normL2().si, pull.xSi(), 1e-15);
        assertEquals(0, pull.ySi(), 1e-15);
        assertEquals(0, pull.zSi(), 1e-15);
        // The same as the surface gravity of a planet as big as the orbit of the Earth
        assertEquals(Gravitation.surfaceGravity(SUN_MASS, EARTH_DISTANCE).si, pull.normL2().si, 1e-12);
    }

    @Test
    public void testPullBothWays() {
        // The Earth pulls at the Sun just as hard, so the Sun gets a 333,000 times smaller acceleration
        Acceleration onTheSun = SUN.pullFrom(List.of(SUN, EARTH)).normL2();
        Acceleration onTheEarth = EARTH.pullFrom(List.of(SUN, EARTH)).normL2();
        assertEquals(onTheEarth.si * EARTH_MASS.si, onTheSun.si * SUN_MASS.si, 1e-9 * onTheEarth.si * EARTH_MASS.si);
        assertEquals(333_000, onTheEarth.divide(onTheSun).si, 500);
    }

    @Test
    public void testPullOfSeveralBodies() {
        // Two Suns at the same distance on either side pull equally hard, so nothing happens
        Body left = new Body(SUN_MASS, place(-EARTH_DISTANCE.si, 0), velocity(0, 0));
        Body right = new Body(SUN_MASS, place(EARTH_DISTANCE.si, 0), velocity(0, 0));
        assertEquals(0, SUN.pullFrom(List.of(left, SUN, right)).normL2().si, 1e-15);
        // Without itself in the list, it is the same
        assertEquals(0, SUN.pullFrom(List.of(left, right)).normL2().si, 1e-15);
        // Without anything, there is no pull
        assertEquals(0, SUN.pullFrom(List.of()).normL2().si);
    }

    @Test
    public void testKineticEnergy() {
        // ½ · 5.9722e24 kg · (29,780 m/s)² = 2.648e33 J
        assertEquals(2.648e33, EARTH.kineticEnergy().si, 0.001e33);
        assertEquals(0, SUN.kineticEnergy().si);
    }

    @Test
    public void testTotalEnergy() {
        // In a circle, the kinetic energy is half the energy that holds the two together: E = -G · m₁ · m₂ / (2 · r)
        Speed circle = Gravitation.orbitalSpeed(SUN_MASS, EARTH_DISTANCE);
        Body earth = new Body(EARTH_MASS, EARTH.position(), velocity(0, circle.si));
        double bound = Gravitation.attraction(SUN_MASS, EARTH_MASS, EARTH_DISTANCE).si * EARTH_DISTANCE.si;
        assertEquals(-bound / 2, Body.totalEnergy(List.of(SUN, earth)).si, 1e-9 * bound);
        // A single body only has its kinetic energy
        assertEquals(earth.kineticEnergy().si, Body.totalEnergy(List.of(earth)).si, 1e-9 * bound);
        // With escape speed, it is exactly enough to get away: zero
        Body escaping = new Body(EARTH_MASS, EARTH.position(),
                velocity(0, Gravitation.escapeSpeed(SUN_MASS, EARTH_DISTANCE).si));
        assertEquals(0, Body.totalEnergy(List.of(SUN, escaping)).si, 1e-9 * bound);
    }

    @Test
    public void testMistakes() {
        assertThrows(IllegalArgumentException.class, () -> new Body(Mass.ZERO, place(0, 0), velocity(0, 0)));
        assertThrows(IllegalArgumentException.class, () -> new Body(new Mass(-1, Mass.Unit.kg), place(0, 0), velocity(0, 0)));
        Body twin = new Body(SUN_MASS, place(0, 0), velocity(0, 0));
        assertThrows(IllegalArgumentException.class, () -> SUN.pullFrom(List.of(twin)));
    }

    private static Vector3.Col<Length> place(double x, double y) {
        return Vector3.Col.of(x, y, 0, Length.Unit.m);
    }

    private static Vector3.Col<Speed> velocity(double x, double y) {
        return Vector3.Col.of(x, y, 0, Speed.Unit.m_s);
    }
}
