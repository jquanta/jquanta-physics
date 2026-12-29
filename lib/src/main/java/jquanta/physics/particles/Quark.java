package jquanta.physics.particles;

import jquanta.common.Fraction;
import org.djunits.quantity.Mass;

/// The six kinds of quarks. Protons and neutrons are made of them. Nobody ever saw a quark alone.
///
/// Every quark also has an antiquark: just as heavy, with the opposite charge.
///
/// Source of the masses: the [Particle Data Group](https://pdg.lbl.gov/2025/tables/contents_tables.html).
public enum Quark {
    /// The lightest quark.
    UP(2, 2.16),
    /// The other quark in everyday things.
    DOWN(-1, 4.70),
    /// Heavier than the down quark, and it lives only a very short time.
    STRANGE(-1, 93.5),
    /// Found in 1974, by two teams at the same time.
    CHARM(2, 1_273),
    /// Found in 1977.
    BOTTOM(-1, 4_183),
    /// The heaviest particle that we know, almost as heavy as an atom of gold. It is gone before it can join other quarks.
    TOP(2, 172_570);

    /// A quark counts for one third in the baryon number, so three quarks together count for one.
    public static final Fraction BARYON_NUMBER = new Fraction(1, 3);

    private final Fraction charge;
    private final Mass mass;

    Quark(int thirds, double megaElectronvolts) {
        charge = new Fraction(thirds, 3);
        mass = new Mass(megaElectronvolts, Mass.Unit.MeV);
    }

    /// The charge, if that of a proton is 1: 2/3 or -1/3.
    public Fraction charge() {
        return charge;
    }

    /// The mass of the quark itself.
    public Mass mass() {
        return mass;
    }

    /// The first letter, as physicists write it: u, d, s, c, b or t.
    public String symbol() {
        return name().substring(0, 1).toLowerCase();
    }
}
