package jquanta.physics.quantum;

import jquanta.physics.waves.Light;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Length;

/// The atom of hydrogen: one electron around one proton. The electron can't have just any energy. It stands on a ladder, and can
/// only be on a rung, never in between. Niels Bohr found this rule in 1913.
///
/// Rung 1 is the lowest one. The energy is zero at the top of the ladder, where the electron is free, so all rungs are below zero.
public final class Hydrogen {

    /// How much energy it takes to free the electron from the lowest rung. Source: the NIST Atomic Spectra Database.
    public static final Energy IONIZATION = new Energy(13.598434, Energy.Unit.eV);

    private Hydrogen() {
    }

    /// The energy of the electron on this rung: −13.6 eV / n².
    ///
    /// @throws IllegalArgumentException if the rung is below 1
    public static Energy energy(int rung) {
        if (rung < 1) {
            throw new IllegalArgumentException("The lowest rung is 1, not " + rung);
        }
        return IONIZATION.scaleBy(-1.0 / ((double) rung * rung));
    }

    /// The energy that the electron loses if it falls from a high rung to a low one. It leaves as one photon. An atom that catches
    /// such a photon does the opposite: its electron jumps up.
    ///
    /// @throws IllegalArgumentException if the first rung is not the higher one
    public static Energy photon(int high, int low) {
        if (high <= low) {
            throw new IllegalArgumentException("Rung " + high + " is not above rung " + low);
        }
        return energy(high).subtract(energy(low));
    }

    /// The wavelength of the light of that photon, in empty space.
    public static Length wavelength(int high, int low) {
        return Light.wavelength(photon(high, low));
    }
}
