package jquanta.physics.space;

import jquanta.physics.mechanics.Dynamics;
import org.djunits.quantity.Acceleration;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Speed;
import org.djunits.vecmat.d3.Vector3;

import java.util.List;

import static org.djunits.util.Constants.G;

/// A star, a planet or a moon that flies freely through space: its mass, where it is, and how fast it goes in which direction.
/// Several bodies pull at each other with gravity. For two bodies there is a formula, see [Gravitation]. For three or more,
/// there is none: you follow them in small steps yourself. A body does not move by itself, so a step makes a new body.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | a | acceleration, an arrow | m/s² |
/// | G | the gravitational constant, 6.674 · 10⁻¹¹ | N·m²/kg² |
/// | m | mass | kg |
/// | r | the arrow from this body to another one | m |
/// | v | speed | m/s |
/// | E | energy | J |
///
/// @param mass     how heavy it is
/// @param position where it is, measured from a point that you choose yourself
/// @param velocity how fast it goes, and in which direction
public record Body(Mass mass, Vector3.Col<Length> position, Vector3.Col<Speed> velocity) {

    /// Refuses a body without a mass: it would not pull at anything.
    public Body {
        if (!mass.gt0()) {
            throw new IllegalArgumentException("A body must have a mass, not " + mass);
        }
    }

    /// How hard the others pull at this body, and in which direction: a = Σ G · m · r / |r|³ for every other body. Each one
    /// pulls in its own direction, and twice as far away a quarter as hard. You may give the whole list, with this body in it:
    /// it does not pull at itself.
    ///
    /// @param bodies the others, and maybe this body itself
    /// @throws IllegalArgumentException if another body is at exactly the same place
    public Vector3.Col<Acceleration> pullFrom(List<Body> bodies) {
        double x = 0;
        double y = 0;
        double z = 0;
        for (Body other : bodies) {
            if (other == this) {
                continue;
            }
            Vector3.Col<Length> toOther = other.position.subtract(position);
            double distance = toOther.normL2().si;
            if (distance == 0) {
                throw new IllegalArgumentException("Two bodies are at the same place, " + position + ", so the pull is endless");
            }
            double part = G.si() * other.mass.si() / (distance * distance * distance);
            x += part * toOther.xSi();
            y += part * toOther.ySi();
            z += part * toOther.zSi();
        }
        return Vector3.Col.ofSi(x, y, z, Acceleration.Unit.m_s2);
    }

    /// The energy of its movement: E = ½ · m · v².
    public Energy kineticEnergy() {
        return Dynamics.kineticEnergy(mass, velocity.normL2());
    }

    /// All the energy of a group of bodies: the kinetic energy of each, plus E = -G · m₁ · m₂ / r for every pair. The second
    /// part is negative: you need energy to pull two bodies apart. If nothing from outside pushes or pulls, this total stays
    /// the same forever. So it is a good test for a simulation: if it changes, your steps make mistakes.
    public static Energy totalEnergy(List<Body> bodies) {
        double joules = 0;
        for (int i = 0; i < bodies.size(); i++) {
            Body first = bodies.get(i);
            joules += first.kineticEnergy().si();
            for (int j = i + 1; j < bodies.size(); j++) {
                Body second = bodies.get(j);
                double distance = second.position.subtract(first.position).normL2().si;
                joules -= G.si() * first.mass.si() * second.mass.si() / distance;
            }
        }
        return new Energy(joules, Energy.Unit.J);
    }
}
