package jquanta.physics.exercises.level3;

import jquanta.physics.space.Gravitation;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level3.ThrowABallAroundTheEarth.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class ThrowABallAroundTheEarthTest {

    private static final Length START = EARTH.radius().add(MOUNTAIN);
    private static final Speed ROUND = Gravitation.orbitalSpeed(EARTH.mass(), START);

    @Test
    public void testDrop() {
        Orbit drop = throwBall(Speed.ZERO);

        assertTrue(drop.landed());
        assertEquals(5.0, minutes(drop.time()), 0.05);
        assertEquals(2.7, drop.snapshots().getLast().speed().getInUnit(Speed.Unit.km_s), 0.05);
        assertEquals(8.69, Gravitation.surfaceGravity(EARTH.mass(), START).si, 0.005);
    }

    @Test
    public void testThrowsThatLand() {
        assertLanding(1, 5.1, 300);
        assertLanding(3, 5.5, 960);
        assertLanding(5, 6.6, 1950);
        assertLanding(7, 12.5, 5160);
    }

    @Test
    public void testRound() {
        Orbit orbit = throwBall(ROUND);

        assertEquals(7.67, ROUND.getInUnit(Speed.Unit.km_s), 0.005);
        assertFalse(orbit.landed());
        assertEquals(minutes(Gravitation.orbitalPeriod(EARTH.mass(), START)), minutes(orbit.time()), 0.02);
        assertEquals(396, km(orbit.lowest()), 0.5);
        assertEquals(404, km(orbit.highest()), 0.5);
    }

    @Test
    public void testOnlyTheNewSpeedBringsItBack() {
        assertEquals(400, km(throwBall(ROUND).snapshots().getLast().height(EARTH)), 0.05);
        assertEquals(496, km(throwWithOldSpeed(ROUND, STEP, 1, 1).height(EARTH)), 0.5);
        assertEquals(448, km(throwWithOldSpeed(ROUND, STEP, 0.5, 1).height(EARTH)), 0.5);

        Duration small = STEP.scaleBy(0.1);
        assertEquals(410, km(throwWithOldSpeed(ROUND, small, 1, 1).height(EARTH)), 0.5);
        assertEquals(496, km(throwWithOldSpeed(ROUND, small, 1, 10).height(EARTH)), 5);
    }

    @Test
    public void testSlowestRound() {
        Speed slowest = slowestRound();
        Orbit orbit = throwBall(slowest);

        assertEquals(7.555, slowest.getInUnit(Speed.Unit.km_s), 0.001);
        assertEquals(0, km(orbit.lowest()), 0.1);
        assertEquals(88, minutes(orbit.time()), 0.5);
        assertTrue(throwBall(slowest.subtract(new Speed(1, Speed.Unit.m_s))).landed());
    }

    @Test
    public void testFasterThrows() {
        assertOrbit(8, 1690, 1.8);
        assertOrbit(9, 8560, 3.1);
        assertOrbit(10, 31_800, 9.3);
        assertEquals(10.85, Gravitation.escapeSpeed(EARTH.mass(), START).getInUnit(Speed.Unit.km_s), 0.005);
    }

    @Test
    public void testKepler() {
        Orbit orbit = throwBall(kmPerSecond(9));
        assertEquals(4.08, farthest(orbit).speed().getInUnit(Speed.Unit.km_s), 0.005);
        assertEquals(30_470, area(orbit.snapshots().getFirst()), 1);
        assertEquals(30_470, area(farthest(orbit)), 1);

        for (double speed : new double[] {8, 9, 10}) {
            assertEquals(9.905e-14, kepler(throwBall(kmPerSecond(speed))), 0.001e-14);
        }
    }

    @Test
    public void testSputnik() {
        Speed speed = speedToReach(kilometers(215), kilometers(939));

        assertEquals(7.98, speed.getInUnit(Speed.Unit.km_s), 0.005);
        assertEquals(96.1, minutes(throwBall(EARTH, kilometers(215), speed, STEP).time()), 0.05);
    }

    @Test
    public void testMoon() {
        Duration minute = new Duration(1, Duration.Unit.min);
        Length nearest = kilometers(363_300).subtract(EARTH.radius());
        Speed speed = speedToReach(nearest, kilometers(405_507).subtract(EARTH.radius()), minute);

        assertEquals(27.45, throwBall(EARTH, nearest, speed, minute).time().getInUnit(Duration.Unit.day), 0.01);
    }

    @Test
    public void testDeimos() {
        Length hand = new Length(1.5, Length.Unit.m);
        Speed speed = Gravitation.orbitalSpeed(DEIMOS.mass(), DEIMOS.radius().add(hand));

        assertEquals(3.9, speed.si, 0.05);
        assertEquals(2.8, throwBall(DEIMOS, hand, speed.scaleBy(1.001), STEP).time().getInUnit(Duration.Unit.h), 0.05);
        assertEquals(5.5, Gravitation.escapeSpeed(DEIMOS.mass(), DEIMOS.radius()).si, 0.05);
    }

    @Test
    public void testFasterIsLater() {
        Duration faster = throwBall(ROUND.add(new Speed(10, Speed.Unit.m_s))).time();
        Duration late = faster.subtract(throwBall(ROUND).time());

        assertEquals(22, late.si, 1);
        assertEquals(170, km(ROUND.multiply(late)), 8);
    }

    @Test
    public void testFasterThanEscapeNeverComesBack() {
        // 12 km/s is more than the escape speed of 10.85 km/s. Steps of a minute, so that 60 days take only 86,400 steps
        Speed fast = kmPerSecond(12);
        assertTrue(fast.gt(Gravitation.escapeSpeed(EARTH.mass(), START)));
        assertThrows(IllegalStateException.class, () -> throwBall(EARTH, MOUNTAIN, fast, new Duration(1, Duration.Unit.min)));
    }

    private static void assertLanding(double speed, double minutes, double kilometers) {
        Orbit orbit = throwBall(kmPerSecond(speed));
        assertTrue(orbit.landed());
        assertEquals(minutes, minutes(orbit.time()), 0.05);
        assertEquals(kilometers, km(orbit.walk()), 6);
    }

    private static void assertOrbit(double speed, double highest, double hours) {
        Orbit orbit = throwBall(kmPerSecond(speed));
        assertFalse(orbit.landed());
        assertEquals(highest, km(orbit.highest()), 5);
        assertEquals(400, km(orbit.snapshots().getLast().height(EARTH)), 0.2);
        assertEquals(hours, orbit.time().getInUnit(Duration.Unit.h), 0.05);
    }

    private static double minutes(Duration duration) {
        return duration.getInUnit(Duration.Unit.min);
    }

    private static double km(Length length) {
        return length.getInUnit(Length.Unit.km);
    }
}
