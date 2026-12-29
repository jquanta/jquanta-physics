package jquanta.physics.particles;

import org.djunits.quantity.Mass;

import static org.djunits.util.Constants.ELECTRONMASS;
import static org.djunits.util.Constants.NEUTRONMASS;
import static org.djunits.util.Constants.PROTONMASS;

/// Particles, and the three numbers that nature keeps the same whenever a particle falls apart: the charge, the baryon number and
/// the lepton number.
///
/// Sources: the constants of DJUnits for the first three, and the
/// [Particle Data Group](https://pdg.lbl.gov/2025/tables/contents_tables.html).
public enum Particle {
    /// In the nucleus of every atom.
    PROTON(1, 1, 0, PROTONMASS),
    /// In the nucleus of every atom, except the simplest hydrogen.
    NEUTRON(0, 1, 0, NEUTRONMASS),
    /// Around the nucleus of every atom.
    ELECTRON(-1, 0, 1, ELECTRONMASS),
    /// The antiparticle of the electron. Hospitals use it in a PET scan.
    POSITRON(1, 0, -1, ELECTRONMASS),
    /// Almost nothing: no charge, and nearly no mass.
    NEUTRINO(0, 0, 1, Mass.ZERO),
    /// The antiparticle of the neutrino.
    ANTINEUTRINO(0, 0, -1, Mass.ZERO),
    /// A heavy brother of the electron. They rain down on us from the top of the air.
    MUON(-1, 0, 1, new Mass(105.658, Mass.Unit.MeV)),
    /// The lightest particle of a quark and an antiquark.
    PION(0, 0, 0, new Mass(134.977, Mass.Unit.MeV)),
    /// A packet of light.
    PHOTON(0, 0, 0, Mass.ZERO);

    private final int charge;
    private final int baryonNumber;
    private final int leptonNumber;
    private final Mass mass;

    Particle(int charge, int baryonNumber, int leptonNumber, Mass mass) {
        this.charge = charge;
        this.baryonNumber = baryonNumber;
        this.leptonNumber = leptonNumber;
        this.mass = mass;
    }

    /// The charge, if that of a proton is 1.
    public int charge() {
        return charge;
    }

    /// 1 for a proton or a neutron, and 0 for everything without three quarks.
    public int baryonNumber() {
        return baryonNumber;
    }

    /// 1 for an electron and its family, -1 for their antiparticles, and 0 for the rest.
    public int leptonNumber() {
        return leptonNumber;
    }

    /// The mass. For the neutrino, it is zero here. In reality, it is not exactly zero, but nobody could measure it yet.
    public Mass mass() {
        return mass;
    }
}
