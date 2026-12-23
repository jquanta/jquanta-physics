package jquanta.physics.modern;

import org.djunits.quantity.AbsorbedDose;
import org.djunits.quantity.EquivalentDose;

/// What radiation does to your body. The **absorbed dose** is how much energy the radiation leaves in each kilogram: 1 gray
/// is 1 joule per kilogram. But with the same energy, not every kind of radiation does the same damage. The **equivalent
/// dose** takes that into account, with a *radiation weighting factor*.
///
/// Both are in joule per kilogram, so a computer can't tell them apart by their unit. That's why the weighting factor matters.
///
/// The formula and the factors come from the recommendations of the ICRP, Publication 103 (2007):
/// https://www.icrp.org/publication.asp?id=ICRP+Publication+103.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | H | equivalent dose | Sv |
/// | D | absorbed dose | Gy |
/// | w | radiation weighting factor | no unit |
public final class Radiation {

    /// The radiation weighting factor of photons, so of X-rays and gamma rays: 1.
    public static final double PHOTONS = 1;

    /// The radiation weighting factor of electrons, so of beta radiation: 1.
    public static final double ELECTRONS = 1;

    /// The radiation weighting factor of alpha particles: 20. With the same energy, they do 20 times as much damage as X-rays.
    public static final double ALPHA_PARTICLES = 20;

    private Radiation() {
    }

    /// The equivalent dose in a part of the body: H = w · D.
    ///
    /// @param absorbed        the energy per kilogram that the radiation leaves there
    /// @param weightingFactor how much damage this kind of radiation does, for example [#PHOTONS] or [#ALPHA_PARTICLES]
    /// @throws IllegalArgumentException if the weighting factor is less than 1; no kind of radiation has a smaller one
    public static EquivalentDose equivalentDose(AbsorbedDose absorbed, double weightingFactor) {
        if (weightingFactor < 1) {
            throw new IllegalArgumentException("A radiation weighting factor is at least 1, not " + weightingFactor);
        }
        return EquivalentDose.ofSi(absorbed.si * weightingFactor);
    }
}
