package jquanta.physics.mechanics;

import jquanta.physics.internal.Root;
import org.djunits.quantity.Acceleration;
import org.djunits.quantity.Angle;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Force;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Momentum;
import org.djunits.quantity.Power;
import org.djunits.quantity.Speed;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/// Why things move: mass, force and energy. How they move is in [Kinematics].
///
/// If you give no gravity, the methods use the gravity on Earth.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | F | force | N |
/// | m | mass | kg |
/// | g | gravity, 9.81 on Earth | m/s² |
/// | p | momentum | kg·m/s |
/// | v | speed | m/s |
/// | E | energy | J |
/// | h | height | m |
/// | W | work: energy from pushing | J |
/// | d | distance | m |
/// | P | power | W |
/// | t | time | s |
public final class Dynamics {

    private Dynamics() {
    }

    /// How hard gravity pulls on an object on Earth.
    public static Force weight(Mass mass) {
        return weight(mass, EARTH_GRAVITY);
    }

    /// How hard gravity pulls on an object: F = m · g.
    public static Force weight(Mass mass, Acceleration gravity) {
        return mass.multiply(gravity);
    }

    /// How hard it is to slide an object over a flat surface on Earth.
    public static Force friction(Mass mass, double friction) {
        return friction(mass, friction, EARTH_GRAVITY);
    }

    /// How hard it is to slide an object over a flat surface: F = friction · m · g.
    ///
    /// @param friction a number without a unit that tells how much grip there is. For a tire it is about 0.7 on a dry road, 0.4
    ///                 on a wet road and 0.1 on ice
    public static Force friction(Mass mass, double friction, Acceleration gravity) {
        return weight(mass, gravity).scaleBy(friction);
    }

    /// How hard gravity pulls an object down a slope on Earth.
    public static Force slopeForce(Mass mass, Angle slope) {
        return slopeForce(mass, slope, EARTH_GRAVITY);
    }

    /// How hard gravity pulls an object down a slope: F = m · g · sin(slope).
    public static Force slopeForce(Mass mass, Angle slope, Acceleration gravity) {
        return weight(mass, gravity).scaleBy(Math.sin(slope.si));
    }

    /// How hard it is to stop a moving object: p = m · v.
    public static Momentum momentum(Mass mass, Speed speed) {
        return mass.multiply(speed);
    }

    /// The energy of a moving object: E = ½ · m · v².
    public static Energy kineticEnergy(Mass mass, Speed speed) {
        return momentum(mass, speed).multiply(speed).scaleBy(0.5);
    }

    /// The speed that an object gets from this energy: v = √(2 · E / m).
    public static Speed speedFromEnergy(Energy energy, Mass mass) {
        return Root.square(energy.divide(mass).scaleBy(2), Speed.Unit.m_s);
    }

    /// The energy that an object on Earth has because it is high up.
    public static Energy potentialEnergy(Mass mass, Length height) {
        return potentialEnergy(mass, height, EARTH_GRAVITY);
    }

    /// The energy that an object has because it is high up: E = m · g · h.
    public static Energy potentialEnergy(Mass mass, Length height, Acceleration gravity) {
        return weight(mass, gravity).multiply(height);
    }

    /// How high this energy can lift an object on Earth.
    public static Length heightFromEnergy(Energy energy, Mass mass) {
        return heightFromEnergy(energy, mass, EARTH_GRAVITY);
    }

    /// How high this energy can lift an object: h = E / (m · g).
    public static Length heightFromEnergy(Energy energy, Mass mass, Acceleration gravity) {
        return energy.divide(weight(mass, gravity));
    }

    /// The energy it takes to push with this force over this distance: W = F · d.
    public static Energy work(Force force, Length distance) {
        return force.multiply(distance);
    }

    /// How quickly energy is used: P = E / t.
    public static Power power(Energy energy, Duration time) {
        return energy.divide(time);
    }

    /// How long it takes to use this energy: t = E / P.
    public static Duration timeNeeded(Energy energy, Power power) {
        return energy.divide(power);
    }
}
