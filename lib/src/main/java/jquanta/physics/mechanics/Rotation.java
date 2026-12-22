package jquanta.physics.mechanics;

import jquanta.physics.internal.Root;
import org.djunits.quantity.Acceleration;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Force;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Speed;
import org.djunits.quantity.Torque;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/// Things that go around: curves, merry-go-rounds, levers and seesaws.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | v | speed | m/s |
/// | r | radius of the circle | m |
/// | t | time for one round | s |
/// | a | how quickly the direction changes | m/s² |
/// | F | force | N |
/// | m | mass | kg |
/// | g | gravity, 9.81 on Earth | m/s² |
public final class Rotation {

    private Rotation() {
    }

    /// The speed of something that goes around in a circle: v = 2 · π · r / t.
    public static Speed speed(Length radius, Duration oneRound) {
        return radius.scaleBy(2 * Math.PI).divide(oneRound);
    }

    /// How quickly the direction changes in a curve: a = v² / r.
    public static Acceleration centripetalAcceleration(Speed speed, Length radius) {
        return speed.multiply(speed.divide(radius));
    }

    /// The force it takes to stay in a curve: F = m · v² / r.
    public static Force centripetalForce(Mass mass, Speed speed, Length radius) {
        return mass.multiply(centripetalAcceleration(speed, radius));
    }

    /// How fast you can drive through a flat curve on Earth without sliding away: v = √(friction · g · r).
    ///
    /// @param friction how much grip there is, see [Dynamics#friction]
    public static Speed maximumSpeedInCurve(Length radius, double friction) {
        return Root.square(EARTH_GRAVITY.scaleBy(friction).multiply(radius), Speed.Unit.m_s);
    }

    /// How hard a force turns something: torque = F · r. A wrench that is twice as long, turns twice as hard.
    public static Torque torque(Force force, Length arm) {
        // A torque has the same unit as energy, but it is something else. DJUnits keeps them apart
        return force.multiply(arm).as(Torque.Unit.Nm);
    }

    /// The force you need at this distance to reach this torque. This is why a door handle is far from the hinge.
    public static Force forceForTorque(Torque torque, Length arm) {
        return torque.divide(arm);
    }

    /// Where this mass has to sit on a seesaw on Earth to balance this torque.
    public static Length balancingArm(Torque torque, Mass mass) {
        return torque.divide(Dynamics.weight(mass));
    }
}
