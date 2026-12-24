package jquanta.physics.electricity;

import jquanta.physics.internal.Root;
import org.djunits.quantity.Duration;
import org.djunits.quantity.ElectricalCapacitance;
import org.djunits.quantity.ElectricalInductance;
import org.djunits.quantity.ElectricalResistance;
import org.djunits.quantity.Frequency;
import org.djunits.quantity.Length;
import org.djunits.quantity.SIQuantity;

import static org.djunits.util.Constants.VACUUMPERMEABILITY;

/// A current that goes back and forth, many times per second: a coil and a capacitor that swing together, and the skin
/// effect, which pushes a fast current to the outside of a metal.
///
/// DJUnits has no name for the resistivity of a material, in Ω·m. It is a SIQuantity here, so its unit is checked when the
/// program runs. The easiest way to get one is a resistance times a length, for example
/// `new ElectricalResistance(0.0285, ElectricalResistance.Unit.muohm).multiply(new Length(1, Length.Unit.m))` for aluminum.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | f | frequency: how many times per second the current goes back and forth | Hz |
/// | L | inductance of a coil | H |
/// | C | capacitance of a capacitor | F |
/// | ρ | resistivity of the metal | Ω·m |
/// | µ₀ | the magnetic constant, 1.257 · 10⁻⁶ | N/A² |
/// | µᵣ | relative permeability: how much stronger a magnetic field gets in the metal. 1 for aluminum and copper | |
/// | δ | skin depth | m |
/// | R | resistance of one square of the metal, whatever its size | Ω |
/// | d | thickness of a thin sheet of metal | m |
public final class AlternatingCurrent {

    private AlternatingCurrent() {
    }

    /// The frequency at which a coil and a capacitor swing together: f = 1 / (2 · π · √(L · C)). The capacitor pushes the
    /// current through the coil, the coil keeps it going and fills the capacitor the other way, and so on. A larger coil or a
    /// larger capacitor makes it slower. See [LC circuit](https://en.wikipedia.org/wiki/LC_circuit).
    public static Frequency resonantFrequency(ElectricalInductance inductance, ElectricalCapacitance capacitance) {
        return Root.square(inductance.multiply(capacitance), Duration.Unit.s).reciprocal().scaleBy(1 / (2 * Math.PI));
    }

    /// How deep a current that goes back and forth gets into a thick piece of metal: δ = √(ρ / (π · f · µ₀ · µᵣ)). Deeper
    /// down, the current gets smaller and smaller: at one skin depth, it is only 37% of the current at the surface. A higher
    /// frequency, or a magnetic metal like iron, pushes the current closer to the surface. See
    /// [Skin effect](https://en.wikipedia.org/wiki/Skin_effect).
    ///
    /// @param resistivity          the resistivity of the metal, in Ω·m
    /// @param relativePermeability 1 for a metal that is not magnetic, such as aluminum and copper; 100 or more for steel
    /// @param frequency            how many times per second the current goes back and forth
    public static Length skinDepth(SIQuantity resistivity, double relativePermeability, Frequency frequency) {
        SIQuantity divisor = VACUUMPERMEABILITY.multiply(frequency).scaleBy(Math.PI * relativePermeability);
        return Root.square(resistivity.divide(divisor), Length.Unit.m);
    }

    /// The resistance of one square of a thick piece of metal, for a current that goes back and forth: R = ρ / δ. The current
    /// only uses a layer of one skin depth. A square of that layer has this resistance, whether it is 1 mm or 1 m wide. The
    /// same current makes more heat where this is higher: I² · R. This is the "surface resistance" in
    /// [Induction cooking](https://en.wikipedia.org/wiki/Induction_cooking).
    public static ElectricalResistance surfaceResistance(SIQuantity resistivity, double relativePermeability, Frequency frequency) {
        return resistivity.divide(skinDepth(resistivity, relativePermeability, frequency)).as(ElectricalResistance.Unit.ohm);
    }

    /// The same as [#surfaceResistance(SIQuantity, double, Frequency)], for a sheet of metal of this thickness. If the sheet is
    /// thinner than the skin depth, the current fills the whole sheet, so then R = ρ / d.
    public static ElectricalResistance surfaceResistance(SIQuantity resistivity, double relativePermeability, Frequency frequency,
            Length thickness) {
        Length depth = skinDepth(resistivity, relativePermeability, frequency);
        Length used = thickness.lt(depth) ? thickness : depth;
        return resistivity.divide(used).as(ElectricalResistance.Unit.ohm);
    }
}
