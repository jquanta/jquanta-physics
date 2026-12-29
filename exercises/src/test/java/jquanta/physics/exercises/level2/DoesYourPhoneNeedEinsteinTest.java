package jquanta.physics.exercises.level2;

import jquanta.physics.space.Gravitation;
import jquanta.physics.space.Orbit;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level2.DoesYourPhoneNeedEinstein.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class DoesYourPhoneNeedEinsteinTest {

    @Test
    public void testOrbit() {
        assertEquals(3.87, Gravitation.orbitalSpeed(EARTH, GPS).getInUnit(Speed.Unit.km_s), 0.005);
        assertEquals(11.97, Gravitation.orbitalPeriod(EARTH, GPS).getInUnit(Duration.Unit.h), 0.005);
    }

    @Test
    public void testClocks() {
        assertEquals(-7.2, microseconds(gainedBySpeed(GPS)), 0.05);
        assertEquals(45.7, microseconds(gainedByGravity(GPS)), 0.05);
        assertEquals(38.5, microseconds(gained(GPS)), 0.05);
        assertEquals(11.5, lightWay(gained(GPS)).getInUnit(Length.Unit.km), 0.05);
        // The real clocks tick at 10.22999999543 MHz
        assertEquals(10.22999999544, slowedDown(10.23), 0.000000000006);
    }

    @Test
    public void testOtherHeights() {
        assertEquals(-24.5, microseconds(gained(GROUND.add(km(420)))), 0.05);
        assertEquals(46.5, microseconds(gained(GROUND.add(km(35_793)))), 0.05);
        assertEquals(3_185, heightWithoutDifference().getInUnit(Length.Unit.km), 1);
        // Exactly half the radius of the Earth
        assertEquals(0.5, heightWithoutDifference().divide(GROUND).si, 0.0001);
        assertEquals(40.7, microseconds(gained(km(29_600))), 0.05);
        assertEquals(55.9, microseconds(gainedOnTheMoon()), 0.05);
    }

    @Test
    public void testYourPlace() {
        Length toA = measured(YOU, gained(GPS));
        Length toB = measured(ROAD.subtract(YOU), gained(GPS));
        assertEquals(288.5, toA.getInUnit(Length.Unit.km), 0.05);
        assertEquals(688.5, toB.getInUnit(Length.Unit.km), 0.05);
        assertEquals(300, placeWithBoth(toA, toB).getInUnit(Length.Unit.km), 1e-9);
        // Extra challenge: only the clock of A is ahead
        assertEquals(294.2, placeWithBoth(toA, ROAD.subtract(YOU)).getInUnit(Length.Unit.km), 0.05);
    }

    @Test
    public void testEllipse() {
        Orbit ellipse = new Orbit(EARTH, GPS.scaleBy(0.99), GPS.scaleBy(1.01));
        assertEquals(0.01, ellipse.eccentricity(), 1e-12);
        // N. Ashby gives 23 nanoseconds
        assertEquals(22.9, mostOff(ellipse).getInUnit(Duration.Unit.ns), 0.05);
        assertEquals(6.9, lightWay(mostOff(ellipse)).si, 0.05);
        // In a circle, nothing changes
        assertEquals(0, mostOff(new Orbit(EARTH, GPS, GPS)).getInUnit(Duration.Unit.ns), 0.2);
    }
}
