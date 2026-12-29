package jquanta.physics.mechanics;

import jquanta.physics.internal.Root;
import org.djunits.quantity.Acceleration;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Force;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.SIQuantity;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/// Things that swing and bounce: pendulums and springs.
///
/// DJUnits has no name for the stiffness of a spring, in N/m. It is a SIQuantity here, so its unit is checked when the program
/// runs. The easiest way to get one is [#stiffness].
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | T | time to swing or bounce back and forth once | s |
/// | l | length of the pendulum | m |
/// | g | gravity, 9.81 on Earth | m/s² |
/// | k | stiffness of the spring | N/m |
/// | F | force | N |
/// | x | how much longer the spring got | m |
/// | E | energy | J |
/// | m | mass | kg |
/// | r | the rhythm of the pushes, divided by the own rhythm | |
/// | ζ | damping: 0 swings forever, and 1 stops without swinging once | |
public final class Oscillations {

    private Oscillations() {
    }

    /// How long a pendulum on Earth takes to swing back and forth.
    public static Duration pendulumPeriod(Length length) {
        return pendulumPeriod(length, EARTH_GRAVITY);
    }

    /// How long a pendulum takes to swing back and forth: T = 2 · π · √(l / g). The mass makes no difference.
    /// This only works for small swings, up to about 20 degrees.
    public static Duration pendulumPeriod(Length length, Acceleration gravity) {
        return Root.square(length.divide(gravity), Duration.Unit.s).scaleBy(2 * Math.PI);
    }

    /// The stiffness of a spring that gets this much longer from this force: k = F / x.
    public static SIQuantity stiffness(Force force, Length stretch) {
        return force.divide(stretch);
    }

    /// How hard a spring pulls back: F = k · x. This is Hooke's law. It works until you bend the spring.
    public static Force springForce(SIQuantity stiffness, Length stretch) {
        return stiffness.multiply(stretch).as(Force.Unit.N);
    }

    /// The energy in a stretched spring: E = ½ · k · x².
    public static Energy springEnergy(SIQuantity stiffness, Length stretch) {
        return springForce(stiffness, stretch).multiply(stretch).scaleBy(0.5);
    }

    /// How long a mass on a spring takes to bounce up and down: T = 2 · π · √(m / k).
    public static Duration springPeriod(Mass mass, SIQuantity stiffness) {
        return Root.square(mass.divide(stiffness), Duration.Unit.s).scaleBy(2 * Math.PI);
    }

    /// How large the swings become, if something keeps pushing with a rhythm: A = x / √((1 - r²)² + (2 · ζ · r)²).
    /// When r is 1, a small push becomes a large swing. This is resonance.
    ///
    /// @param still   how far the same push moves it, if it pushes without a rhythm (x)
    /// @param rhythm  the rhythm of the pushes, divided by the rhythm in which it swings by itself (r)
    /// @param damping how quickly it calms down (ζ). It is more than zero
    public static Length drivenSwing(Length still, double rhythm, double damping) {
        if (!(damping > 0)) {
            throw new IllegalArgumentException("The damping must be more than zero: " + damping);
        }
        return still.scaleBy(1 / Math.hypot(1 - rhythm * rhythm, 2 * damping * rhythm));
    }
}
