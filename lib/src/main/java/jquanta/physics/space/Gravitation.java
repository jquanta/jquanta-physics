package jquanta.physics.space;

import jquanta.physics.internal.Root;
import org.djunits.quantity.Acceleration;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Force;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.SIQuantity;
import org.djunits.quantity.Speed;

import static org.djunits.util.Constants.G;

/// Gravity between planets, moons and satellites. All distances are measured from center to center, so for a satellite you have
/// to add the radius of the Earth to its height.
///
/// For an orbit, we assume that it is a circle, and that what goes around is much lighter than what is in the middle.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | F | force | N |
/// | G | the gravitational constant, 6.674 · 10⁻¹¹ | N·m²/kg² |
/// | m | mass | kg |
/// | r | distance from center to center | m |
/// | g | gravity | m/s² |
/// | v | speed | m/s |
/// | T | time for one round | s |
public final class Gravitation {

    private Gravitation() {
    }

    /// How hard two objects attract each other: F = G · m₁ · m₂ / r². This is Newton's law of gravitation.
    public static Force attraction(Mass first, Mass second, Length distance) {
        return G.multiply(first).multiply(second).divide(distance).divide(distance).as(Force.Unit.N);
    }

    /// The gravity on the surface of a planet: g = G · m / r².
    public static Acceleration surfaceGravity(Mass planet, Length radius) {
        return G.multiply(planet).divide(radius).divide(radius).as(Acceleration.Unit.m_s2);
    }

    /// How fast you must leave to never fall back: v = √(2 · G · m / r).
    public static Speed escapeSpeed(Mass planet, Length radius) {
        return Root.square(pull(planet, radius).scaleBy(2), Speed.Unit.m_s);
    }

    /// How fast a satellite must go to stay in its orbit: v = √(G · m / r).
    public static Speed orbitalSpeed(Mass center, Length orbitRadius) {
        return Root.square(pull(center, orbitRadius), Speed.Unit.m_s);
    }

    /// How long one round takes.
    public static Duration orbitalPeriod(Mass center, Length orbitRadius) {
        Length circumference = orbitRadius.scaleBy(2 * Math.PI);
        return circumference.divide(orbitalSpeed(center, orbitRadius));
    }

    /// How far away an orbit is in which one round takes this long: r³ = G · m · T² / (2 · π)². This is Kepler's third law.
    public static Length orbitRadius(Mass center, Duration period) {
        Duration scaledPeriod = period.scaleBy(1 / (2 * Math.PI));
        return Root.cube(G.multiply(center).multiply(scaledPeriod).multiply(scaledPeriod), Length.Unit.m);
    }

    /// How heavy the center must be for an orbit of this size, in which one round takes this long:
    /// m = (2 · π)² · r³ / (G · T²). This is Kepler's third law in the form of Newton, turned around. It is how astronomers
    /// weigh a planet or a star: from the orbit of something that goes around it.
    ///
    /// Strictly, the answer is the mass of the center and of what goes around it together. For a small moon or a satellite,
    /// that is almost the same. See
    /// [Kepler's laws of planetary motion](https://en.wikipedia.org/wiki/Kepler%27s_laws_of_planetary_motion) on Wikipedia.
    ///
    /// @param orbitRadius the distance from center to center
    /// @param period      how long one round takes
    /// @return the mass of the center
    public static Mass centralMass(Length orbitRadius, Duration period) {
        Duration scaledPeriod = period.scaleBy(1 / (2 * Math.PI));
        return orbitRadius.multiply(orbitRadius).multiply(orbitRadius).divide(G).divide(scaledPeriod).divide(scaledPeriod)
                .as(Mass.Unit.kg);
    }

    private static SIQuantity pull(Mass mass, Length distance) {
        return G.multiply(mass).divide(distance);
    }
}
