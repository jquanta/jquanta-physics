package jquanta.physics.mechanics;

import org.djunits.quantity.Angle;
import org.djunits.quantity.AngularAcceleration;
import org.djunits.quantity.AngularVelocity;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Frequency;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.SIQuantity;
import org.djunits.quantity.Torque;

/// Things that spin faster or slower: a wheel, a top, a fidget spinner. See
/// [Rotational motion](https://en.wikipedia.org/wiki/Rotation_around_a_fixed_axis) on Wikipedia.
///
/// DJUnits has no name for the moment of inertia, in kg·m². It is a SIQuantity here, so its unit is checked when the
/// program runs. The easiest way to get one is [#momentOfInertia]. DJUnits also counts the radian as a unit, but a
/// torque and an energy have no radians in their unit. The formulas here take care of that.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | f | rounds per second | Hz |
/// | ω | angular velocity: how fast the angle changes | rad/s |
/// | α | angular acceleration: how fast ω changes. Negative when it slows down | rad/s² |
/// | θ | the angle that it turns | rad |
/// | t | time | s |
/// | I | moment of inertia: how hard it is to make it spin faster or slower | kg·m² |
/// | m | mass | kg |
/// | r | distance to the axis | m |
/// | τ | torque | N·m |
/// | E | energy | J |
public final class AngularMotion {

    private AngularMotion() {
    }

    /// The angular velocity of something that makes this many rounds per second: ω = 2 · π · f.
    public static AngularVelocity angularVelocity(Frequency roundsPerSecond) {
        return Angle.TWO_PI.multiply(roundsPerSecond);
    }

    /// How many rounds per second something makes at this angular velocity: f = ω / (2 · π).
    public static Frequency roundsPerSecond(AngularVelocity angularVelocity) {
        return angularVelocity.divide(Angle.TWO_PI).as(Frequency.Unit.Hz);
    }

    /// How fast the angular velocity changes: α = (ω at the end − ω at the start) / t. It is negative when something
    /// slows down.
    public static AngularAcceleration angularAcceleration(AngularVelocity start, AngularVelocity end, Duration time) {
        return end.subtract(start).divide(time).as(AngularAcceleration.Unit.rad_s2);
    }

    /// How long it takes to stop, if it keeps slowing down this much: t = ω / α. Only the size of the slowing down
    /// counts, so you may give it with or without a minus sign.
    public static Duration timeToStop(AngularVelocity angularVelocity, AngularAcceleration slowingDown) {
        return angularVelocity.divide(slowingDown.abs()).as(Duration.Unit.s);
    }

    /// The angle that it turns while its angular velocity changes evenly from start to end: θ = (start + end) / 2 · t.
    /// This is the average angular velocity times the time.
    public static Angle angleTurned(AngularVelocity start, AngularVelocity end, Duration time) {
        return start.add(end).scaleBy(0.5).multiply(time).as(Angle.Unit.rad);
    }

    /// How many rounds this angle is: θ / (2 · π).
    public static double rounds(Angle angle) {
        return angle.divide(Angle.TWO_PI).si;
    }

    /// The moment of inertia of a small weight at this distance from the axis: I = m · r². For more weights, add up their
    /// moments of inertia. Weights further out count much more: twice as far is four times as much.
    public static SIQuantity momentOfInertia(Mass mass, Length distanceToTheAxis) {
        return mass.multiply(distanceToTheAxis).multiply(distanceToTheAxis);
    }

    /// The torque it takes to change the angular velocity this fast: τ = I · α. It is Newton's second law, for spinning.
    /// When something slows down, the torque is negative: it works against the spin.
    public static Torque torque(SIQuantity momentOfInertia, AngularAcceleration angularAcceleration) {
        // Divided by one radian, because a torque has no radians in its unit
        return momentOfInertia.multiply(angularAcceleration).divide(Angle.ONE).as(Torque.Unit.Nm);
    }

    /// How fast a torque changes the angular velocity: α = τ / I. With twice the moment of inertia, the same torque
    /// slows it down only half as fast.
    public static AngularAcceleration angularAcceleration(Torque torque, SIQuantity momentOfInertia) {
        // Times one radian, because an angular acceleration has radians in its unit
        return torque.divide(momentOfInertia).multiply(Angle.ONE).as(AngularAcceleration.Unit.rad_s2);
    }

    /// The energy in something that spins: E = ½ · I · ω². It is the kinetic energy of all its parts together.
    public static Energy rotationalEnergy(SIQuantity momentOfInertia, AngularVelocity angularVelocity) {
        // Divided by one radian twice, because an energy has no radians in its unit
        return momentOfInertia.multiply(angularVelocity).multiply(angularVelocity).divide(Angle.ONE).divide(Angle.ONE)
                .scaleBy(0.5).as(Energy.Unit.J);
    }

    /// The work that a torque does while it turns something over this angle: E = τ · θ. A torque that works against
    /// the spin takes this much energy away.
    public static Energy work(Torque torque, Angle angle) {
        // Divided by one radian, because an energy has no radians in its unit
        return torque.multiply(angle).divide(Angle.ONE).as(Energy.Unit.J);
    }
}
