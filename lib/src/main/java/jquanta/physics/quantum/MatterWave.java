package jquanta.physics.quantum;

import jquanta.physics.modern.Relativity;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Momentum;
import org.djunits.quantity.Speed;

import static org.djunits.util.Constants.PLANCK;

/// Everything that moves is also a wave. Louis de Broglie thought of this in 1924, and three years later, electrons showed that he
/// was right.
public final class MatterWave {

    private MatterWave() {
    }

    /// The momentum of something that moves: m · v, times the Lorentz factor. At everyday speeds, that factor is 1.
    public static Momentum momentum(Mass mass, Speed speed) {
        return mass.multiply(speed).scaleBy(Relativity.lorentzFactor(speed)).as(Momentum.Unit.kgm_s);
    }

    /// The wavelength of something that moves: h / momentum. The heavier and faster it is, the shorter its wave.
    ///
    /// @throws IllegalArgumentException if it stands still, because then there is no wavelength
    public static Length wavelength(Mass mass, Speed speed) {
        if (speed.si == 0) {
            throw new IllegalArgumentException("Something that stands still has no wavelength");
        }
        return PLANCK.divide(momentum(mass, speed)).as(Length.Unit.m);
    }

    /// The wavelength of something with this energy of motion, such as an electron from an electron gun.
    public static Length wavelength(Mass mass, Energy kineticEnergy) {
        return wavelength(mass, Relativity.speed(mass, kineticEnergy));
    }
}
