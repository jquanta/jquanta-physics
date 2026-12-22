package jquanta.physics.mechanics;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The expected answers are calculated by hand. Where possible with a gravity of 10 m/s2, so that you can check them yourself.
 */
public class KinematicsTest {

    private static final Acceleration TEN = new Acceleration(10, Acceleration.Unit.m_s2);
    private static final Speed SPEED = new Speed(20, Speed.Unit.m_s);

    @Test
    public void testConstantSpeed() {
        Length distance = new Length(15, Length.Unit.km);
        Duration time = new Duration(30, Duration.Unit.min);

        assertEquals(30, Kinematics.averageSpeed(distance, time).getInUnit(Speed.Unit.km_h), 1e-9);
        assertEquals(15, Kinematics.distance(new Speed(30, Speed.Unit.km_h), time).getInUnit(Length.Unit.km), 1e-9);
    }

    @Test
    public void testBraking() {
        // Braking with 5 m/s2 takes 4 seconds, with an average speed of 10 m/s
        Acceleration brakes = new Acceleration(5, Acceleration.Unit.m_s2);

        assertEquals(40, Kinematics.brakingDistance(SPEED, brakes).si, 1e-9);
        assertEquals(60, Kinematics.stoppingDistance(SPEED, new Duration(1, Duration.Unit.s), brakes).si, 1e-9);
    }

    @Test
    public void testFalling() {
        // After 2 seconds the speed is 20 m/s. The average was 10 m/s, so that is 20 meters
        Length height = new Length(20, Length.Unit.m);
        assertEquals(2, Kinematics.fallTime(height, TEN).si, 1e-9);
        assertEquals(20, Kinematics.impactSpeed(height, TEN).si, 1e-9);

        // On Earth, half of 9.80665 meters in the first second
        Length firstSecond = new Length(4.903325, Length.Unit.m);
        assertEquals(1, Kinematics.fallTime(firstSecond).si, 1e-9);
        assertEquals(9.80665, Kinematics.impactSpeed(firstSecond).si, 1e-9);
    }

    @Test
    public void testThrowStraightUp() {
        // The opposite of falling 20 meters: up in 2 seconds, and down in 2 seconds
        Angle up = new Angle(90, Angle.Unit.deg);

        assertEquals(20, Kinematics.highestPoint(SPEED, up, TEN).si, 1e-9);
        assertEquals(15, Kinematics.heightOfThrow(SPEED, up, new Duration(1, Duration.Unit.s), TEN).si, 1e-9);
        assertEquals(20, Kinematics.heightOfThrow(SPEED, up, new Duration(2, Duration.Unit.s), TEN).si, 1e-9);
        assertEquals(0, Kinematics.heightOfThrow(SPEED, up, new Duration(4, Duration.Unit.s), TEN).si, 1e-9);
        assertEquals(0, Kinematics.lengthOfThrow(SPEED, up, TEN).si, 1e-9);
    }

    @Test
    public void testThrowForward() {
        // Under 30 degrees, exactly half of the speed goes up: 10 m/s, so 1 second up and 1 second down
        Angle angle = new Angle(30, Angle.Unit.deg);

        assertEquals(10, Kinematics.verticalSpeed(SPEED, angle).si, 1e-9);
        assertEquals(17.3205, Kinematics.horizontalSpeed(SPEED, angle).si, 1e-4);
        assertEquals(5, Kinematics.highestPoint(SPEED, angle, TEN).si, 1e-9);
        assertEquals(34.641, Kinematics.lengthOfThrow(SPEED, angle, TEN).si, 1e-3);

        // A ball gets furthest under 45 degrees: 20 * 20 / 10 = 40 meters
        assertEquals(40, Kinematics.lengthOfThrow(SPEED, new Angle(45, Angle.Unit.deg), TEN).si, 1e-9);
    }

    @Test
    public void testThrowOnEarth() {
        // Up with 9.80665 m/s: after 1 second the speed is gone, and the ball is half of 9.80665 meters high
        Speed speed = new Speed(9.80665, Speed.Unit.m_s);
        Duration second = new Duration(1, Duration.Unit.s);
        assertEquals(4.903325, Kinematics.heightOfThrow(speed, new Angle(90, Angle.Unit.deg), second).si, 1e-9);

        // Under 45 degrees, a throw gets v * v / g far: 9.80665 * 9.80665 / 9.80665 = 9.80665 meters
        assertEquals(9.80665, Kinematics.lengthOfThrow(speed, new Angle(45, Angle.Unit.deg)).si, 1e-9);
    }

    /**
     * Energy and motion are two ways to look at the same throw, so they must agree.
     */
    @Test
    public void testAgreesWithEnergy() {
        Mass mass = new Mass(3, Mass.Unit.kg);
        Length fromEnergy = Dynamics.heightFromEnergy(Dynamics.kineticEnergy(mass, SPEED), mass);

        assertEquals(fromEnergy.si, Kinematics.highestPoint(SPEED, new Angle(90, Angle.Unit.deg)).si, 1e-9);
    }
}
