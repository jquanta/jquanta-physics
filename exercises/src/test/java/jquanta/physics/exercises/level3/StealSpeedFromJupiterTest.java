package jquanta.physics.exercises.level3;

import jquanta.physics.space.Body;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Speed;
import org.djunits.vecmat.d3.Vector3;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static jquanta.physics.exercises.level3.StealSpeedFromJupiter.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class StealSpeedFromJupiterTest {

    private static final List<Sky> PATH = follow(withJupiter(), days(730));

    @Test
    public void testTennisBall() {
        assertEquals(70, bounce(new Mass(58, Mass.Unit.g), new Speed(10, Speed.Unit.m_s), new Mass(400_000, Mass.Unit.kg),
                new Speed(30, Speed.Unit.m_s)).si, 0.01);
    }

    @Test
    public void testJupiter() {
        assertSpeed(11.15, speedSeenFrom(JUPITER_BEFORE, VOYAGER_BEFORE_JUPITER));
        assertSpeed(11.15, speedSeenFrom(JUPITER_AFTER, VOYAGER_AFTER_JUPITER));
        assertSpeed(13.23, speedSeenFrom(sun(), VOYAGER_BEFORE_JUPITER));
        assertSpeed(23.60, speedSeenFrom(sun(), VOYAGER_AFTER_JUPITER));
        assertSpeed(18.67, escapeSpeed(VOYAGER_BEFORE_JUPITER));
        assertSpeed(18.15, escapeSpeed(VOYAGER_AFTER_JUPITER));
        assertEquals(98.5, turned(VOYAGER_BEFORE_JUPITER, JUPITER_BEFORE, VOYAGER_AFTER_JUPITER, JUPITER_AFTER), 0.05);
    }

    @Test
    public void testSaturn() {
        assertSpeed(15.23, speedSeenFrom(SATURN_BEFORE, VOYAGER_BEFORE_SATURN));
        assertSpeed(15.17, speedSeenFrom(SATURN_AFTER, VOYAGER_AFTER_SATURN));
        assertSpeed(20.21, speedSeenFrom(sun(), VOYAGER_BEFORE_SATURN));
        assertSpeed(21.52, speedSeenFrom(sun(), VOYAGER_AFTER_SATURN));
        assertSpeed(13.86, escapeSpeed(VOYAGER_BEFORE_SATURN));
        assertSpeed(13.56, escapeSpeed(VOYAGER_AFTER_SATURN));
        assertEquals(57, turned(VOYAGER_BEFORE_SATURN, SATURN_BEFORE, VOYAGER_AFTER_SATURN, SATURN_AFTER), 0.05);
    }

    @Test
    public void testStolenEnergy() {
        assertEquals(138e9, stolenFromJupiter().si, 0.5e9);
        assertEquals(5.6e-21, slowedDown(stolenFromJupiter()).si, 0.05e-21);
    }

    @Test
    public void testBend() {
        Speed farAway = speedFarAway(VOYAGER_BEFORE_JUPITER, JUPITER_BEFORE);
        assertSpeed(10.78, farAway);
        assertEquals(98.5, bend(farAway, REAL_CLOSEST), 0.05);
        assertEquals(125, bend(farAway, SolarSystem.JUPITER.radius().scaleBy(2)), 0.5);
        assertEquals(75, bend(farAway, SolarSystem.JUPITER.radius().scaleBy(10)), 0.5);
        assertEquals(52, bend(farAway, SolarSystem.JUPITER.radius().scaleBy(20)), 0.5);
    }

    @Test
    public void testSimulation() {
        Sky atJupiter = closest(PATH, 1);
        assertEquals(346_300, km(atJupiter.distance(1)), 100);
        assertEquals(63.51, days(atJupiter.time()), 0.005);
        assertSpeed(36.2, atJupiter.speed(), 0.05);
        assertEquals(2.04e6, km(closest(PATH, 2).distance(2)), 0.01e6);
        assertEquals(685.6, days(closest(PATH, 2).time()), 0.05);
    }

    @Test
    public void testWithoutJupiter() {
        Sky farthest = farthest(follow(withoutJupiter(), days(365.25 * 12)));
        assertEquals(9.1, au(farthest.distance(0)), 0.05);
        assertEquals(4.4, days(farthest.time()) / 365.25, 0.05);
    }

    @Test
    public void testWhereItIsNow() {
        long days = ChronoUnit.DAYS.between(AFTER_SATURN, LocalDate.of(2026, 12, 28));
        Sky now = follow(leavingSaturn(), days(days)).getLast();
        assertEquals(25.89e9, km(now.distance(0)), 0.01e9);
        assertEquals(173, au(now.distance(0)), 0.5);
        assertSpeed(16.94, now.speed());
    }

    /** In the simulation, Voyager 1 passes Saturn at the wrong place, and gets slower. */
    @Test
    public void testSaturnBrakes() {
        Duration atSaturn = closest(PATH, 2).time();
        assertSpeed(20.1, at(PATH, atSaturn.subtract(days(30))).speed(), 0.05);
        assertSpeed(18.7, at(PATH, atSaturn.add(days(30))).speed(), 0.05);
        assertTrue(speedSeenFrom(sun(), VOYAGER_AFTER_SATURN).gt(speedSeenFrom(sun(), VOYAGER_BEFORE_SATURN)));
    }

    @Test
    public void testBrakeInstead() {
        List<Sky> path = follow(startMoved(km(-3e6)), days(1100));
        Sky atJupiter = closest(path, 1);
        assertEquals(1.26e6, km(atJupiter.distance(1)), 0.005e6);
        assertTrue(ahead(atJupiter) > 0);
        assertTrue(ahead(closest(PATH, 1)) < 0);
        Sky braked = at(path, days(100));
        assertEquals(LocalDate.of(1979, 4, 11), START.plusDays(100));
        assertSpeed(2.1, braked.speed(), 0.05);
        assertTrue(braked.speed().lt(escapeSpeed(braked.voyager())));
        double closestToSun = path.stream().mapToDouble(sky -> au(sky.distance(0))).min().orElseThrow();
        assertEquals(5, au(SolarSystem.MERCURY.orbitRadius()) / closestToSun, 0.5);
    }

    /** More than zero if Voyager 1 is in front of Jupiter, and less than zero if it is behind it. */
    private static double ahead(Sky sky) {
        Body jupiter = sky.bodies().get(1);
        Vector3.Col<Length> place = sky.voyager().position().subtract(jupiter.position());
        Vector3.Col<Speed> velocity = jupiter.velocity();
        return place.xSi() * velocity.xSi() + place.ySi() * velocity.ySi() + place.zSi() * velocity.zSi();
    }

    @Test
    public void testReachSaturn() {
        assertSpeed(14, VOYAGER_AT_START.velocity().normL2(), 0.5);
        Sky near = closest(follow(startFaster(new Speed(-0.765, Speed.Unit.m_s)), days(700)), 2);
        assertEquals(183_000, km(near.distance(2)), 1000);

        List<Sky> otherSide = follow(startFaster(new Speed(-0.59, Speed.Unit.m_s)), days(720));
        Sky nearToo = closest(otherSide, 2);
        assertEquals(190_000, km(nearToo.distance(2)), 5000);
        assertSpeed(12, at(otherSide, nearToo.time().add(days(30))).speed(), 0.5);
    }

    @Test
    public void testBirthday() {
        assertEquals(16.80e9, km(on(LocalDate.of(2010, 1, 1)).distance(0)), 0.005e9);
        assertEquals(17.87e9, km(on(LocalDate.of(2012, 1, 1)).distance(0)), 0.005e9);
        assertEquals(18.95e9, km(on(LocalDate.of(2014, 1, 1)).distance(0)), 0.005e9);
    }

    private static Sky at(List<Sky> path, Duration time) {
        return path.stream().filter(sky -> !sky.time().lt(time)).findFirst().orElseThrow();
    }

    private static void assertSpeed(double expected, Speed speed) {
        assertSpeed(expected, speed, 0.006);
    }

    private static void assertSpeed(double expected, Speed speed, double margin) {
        assertEquals(expected, kmPerSecond(speed), margin);
    }
}
