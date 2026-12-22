package jquanta.physics.mechanics;

import jquanta.physics.internal.Root;
import org.djunits.quantity.Acceleration;
import org.djunits.quantity.Angle;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/// How things move: driving, braking, falling and throwing. Why they move, with mass, force and energy, is in [Dynamics].
///
/// If you give no gravity, the methods use the gravity on Earth.
///
/// None of these formulas knows about air drag. That is fine for a ball, but not for a feather. See
/// [Fluids.drag][jquanta.physics.matter.Fluids#drag].
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | v | speed | m/s |
/// | d | distance | m |
/// | t | time | s |
/// | a | how quickly you slow down | m/s² |
/// | h | height | m |
/// | g | gravity, 9.81 on Earth | m/s² |
public final class Kinematics {

    private Kinematics() {
    }

    /// The average speed of somebody who covers this distance in this time: v = d / t.
    public static Speed averageSpeed(Length distance, Duration time) {
        return distance.divide(time);
    }

    /// How far you get with a constant speed: d = v · t.
    public static Length distance(Speed speed, Duration time) {
        return speed.multiply(time);
    }

    /// The distance it takes to brake until you stand still: d = v² / (2 · a).
    public static Length brakingDistance(Speed speed, Acceleration deceleration) {
        Duration brakingTime = speed.divide(deceleration);

        // While braking, the average speed is half of the speed that you started with
        return speed.scaleBy(0.5).multiply(brakingTime);
    }

    /// The whole distance it takes to stop: first you need time to react, and then you brake.
    public static Length stoppingDistance(Speed speed, Duration reactionTime, Acceleration deceleration) {
        return distance(speed, reactionTime).add(brakingDistance(speed, deceleration));
    }

    /// How long it takes to fall from this height on Earth.
    public static Duration fallTime(Length height) {
        return fallTime(height, EARTH_GRAVITY);
    }

    /// How long it takes to fall from this height: t = √(2 · h / g).
    public static Duration fallTime(Length height, Acceleration gravity) {
        return Root.square(height.divide(gravity).scaleBy(2), Duration.Unit.s);
    }

    /// How fast something lands that falls from this height on Earth.
    public static Speed impactSpeed(Length height) {
        return impactSpeed(height, EARTH_GRAVITY);
    }

    /// How fast something lands that falls from this height: v = g · t.
    public static Speed impactSpeed(Length height, Acceleration gravity) {
        return gravity.multiply(fallTime(height, gravity));
    }

    /// The part of the speed that goes forward, when you throw under this angle.
    public static Speed horizontalSpeed(Speed speed, Angle angle) {
        return speed.scaleBy(Math.cos(angle.si));
    }

    /// The part of the speed that goes up, when you throw under this angle.
    public static Speed verticalSpeed(Speed speed, Angle angle) {
        return speed.scaleBy(Math.sin(angle.si));
    }

    /// How high a ball on Earth is above the place where it was thrown, after this time.
    public static Length heightOfThrow(Speed speed, Angle angle, Duration time) {
        return heightOfThrow(speed, angle, time, EARTH_GRAVITY);
    }

    /// How high a ball is above the place where it was thrown, after this time: h = v · t − ½ · g · t².
    public static Length heightOfThrow(Speed speed, Angle angle, Duration time, Acceleration gravity) {
        Length withoutGravity = verticalSpeed(speed, angle).multiply(time);
        Length fallen = gravity.multiply(time).multiply(time).scaleBy(0.5);
        return withoutGravity.subtract(fallen);
    }

    /// The highest point of a throw on Earth.
    public static Length highestPoint(Speed speed, Angle angle) {
        return highestPoint(speed, angle, EARTH_GRAVITY);
    }

    /// The highest point of a throw, above the place where it was thrown. Gravity is the brake of the ball on its way up.
    public static Length highestPoint(Speed speed, Angle angle, Acceleration gravity) {
        return brakingDistance(verticalSpeed(speed, angle), gravity);
    }

    /// How far a throw on Earth gets.
    public static Length lengthOfThrow(Speed speed, Angle angle) {
        return lengthOfThrow(speed, angle, EARTH_GRAVITY);
    }

    /// How far a throw gets, if it lands at the same height as where it was thrown.
    public static Length lengthOfThrow(Speed speed, Angle angle, Acceleration gravity) {
        // Going up takes as long as coming down
        Duration flightTime = verticalSpeed(speed, angle).divide(gravity).scaleBy(2);
        return horizontalSpeed(speed, angle).multiply(flightTime);
    }
}
