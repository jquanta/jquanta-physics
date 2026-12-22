package jquanta.physics.matter;

import jquanta.physics.internal.AbsoluteZero;
import org.djunits.quantity.AmountOfSubstance;
import org.djunits.quantity.Pressure;
import org.djunits.quantity.SIQuantity;
import org.djunits.quantity.Temperature;
import org.djunits.quantity.Volume;

import static jquanta.physics.PhysicalConstants.GAS_CONSTANT;

/// Balloons, tires and diving bottles. All formulas come from the ideal gas law: p · V = n · R · T. It works well for air, but not
/// for a gas that is about to become a liquid.
///
/// The pressure is always the whole pressure. A pressure gauge for tires shows how much it is above that of the air around it,
/// so there you have to add 1 atm.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | p | pressure | Pa |
/// | V | volume | m³ |
/// | n | amount of gas | mol |
/// | R | the gas constant, 8.314 | J/(mol·K) |
/// | T | temperature above absolute zero | K |
/// | ₁ and ₂ | before and after |  |
public final class Gases {

    private Gases() {
    }

    /// The pressure of a gas: p = n · R · T / V.
    public static Pressure pressure(AmountOfSubstance amount, Volume volume, Temperature temperature) {
        return thermalEnergy(amount, temperature).divide(volume).as(Pressure.Unit.Pa);
    }

    /// How much space a gas needs: V = n · R · T / p.
    public static Volume volume(AmountOfSubstance amount, Pressure pressure, Temperature temperature) {
        return thermalEnergy(amount, temperature).divide(pressure).as(Volume.Unit.m3);
    }

    /// How much gas there is: n = p · V / (R · T).
    public static AmountOfSubstance amount(Pressure pressure, Volume volume, Temperature temperature) {
        SIQuantity energyPerMole = GAS_CONSTANT.multiply(AbsoluteZero.distanceTo(temperature));
        return pressure.multiply(volume).divide(energyPerMole).as(AmountOfSubstance.Unit.mol);
    }

    /// The pressure after a gas got warmer or colder, while its volume stayed the same: p₂ = p₁ · T₂ / T₁.
    public static Pressure pressureAfterWarming(Pressure pressure, Temperature before, Temperature after) {
        return pressure.scaleBy(AbsoluteZero.distanceTo(after).divide(AbsoluteZero.distanceTo(before)).si);
    }

    /// The volume after the pressure changed, while the temperature stayed the same: V₂ = V₁ · p₁ / p₂. This is Boyle's law.
    public static Volume volumeAfterSqueezing(Volume volume, Pressure before, Pressure after) {
        return volume.scaleBy(before.divide(after).si);
    }

    private static SIQuantity thermalEnergy(AmountOfSubstance amount, Temperature temperature) {
        return amount.multiply(GAS_CONSTANT).multiply(AbsoluteZero.distanceTo(temperature));
    }
}
