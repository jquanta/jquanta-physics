package jquanta.physics.mechanics;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RotationTest {

    private static final Mass MASS = new Mass(1000, Mass.Unit.kg);
    private static final Length RADIUS = new Length(50, Length.Unit.m);
    private static final Speed SPEED = new Speed(72, Speed.Unit.km_h); // = 20 m/s

    @Test
    public void testCurve() {
        // 20 * 20 / 50 = 8 m/s2
        assertEquals(8, Rotation.centripetalAcceleration(SPEED, RADIUS).si, 1e-9);
        assertEquals(8000, Rotation.centripetalForce(MASS, SPEED, RADIUS).si, 1e-9);
    }

    @Test
    public void testMaximumSpeedInCurve() {
        // At the maximum speed, the friction is just enough to stay in the curve
        Speed maximum = Rotation.maximumSpeedInCurve(RADIUS, 0.7);
        assertEquals(66.7, maximum.getInUnit(Speed.Unit.km_h), 0.05);
        assertEquals(Dynamics.friction(MASS, 0.7).si, Rotation.centripetalForce(MASS, maximum, RADIUS).si, 1e-6);
    }

    @Test
    public void testEarthTurns() {
        // At the equator, you move at about 1670 km/h without noticing
        Speed speed = Rotation.speed(new Length(6378, Length.Unit.km), new Duration(1, Duration.Unit.day));
        assertEquals(1670, speed.getInUnit(Speed.Unit.km_h), 1);
    }

    @Test
    public void testLever() {
        Torque torque = Rotation.torque(new Force(60, Force.Unit.N), new Length(50, Length.Unit.cm));

        assertEquals(30, torque.si, 1e-9);
        assertEquals(300, Rotation.forceForTorque(torque, new Length(10, Length.Unit.cm)).si, 1e-9);
    }

    @Test
    public void testSeesaw() {
        // Twice as heavy, so half as far from the middle
        Torque child = Rotation.torque(Dynamics.weight(new Mass(40, Mass.Unit.kg)), new Length(2, Length.Unit.m));
        assertEquals(1, Rotation.balancingArm(child, new Mass(80, Mass.Unit.kg)).si, 1e-9);
    }
}
