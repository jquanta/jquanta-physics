package jquanta.physics.matter;

import jquanta.physics.PhysicalConstants;
import jquanta.physics.internal.AbsoluteZero;
import org.djunits.quantity.Area;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Power;
import org.djunits.quantity.SIQuantity;
import org.djunits.quantity.Temperature;
import org.djunits.quantity.TemperatureDifference;

/// Warming up, melting, boiling and insulating.
///
/// Watch the difference between a temperature (it is 20 degrees) and a temperature difference (it got 20 degrees warmer). They
/// are two different types, so you cannot mix them up.
///
/// In DJUnits 6.1.0, `new Temperature(...)` is only right for Celsius and kelvin. For Fahrenheit, use `Temperature.of(68, "degF")`.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | E | energy | J |
/// | m | mass | kg |
/// | c | specific heat | J/(kg·K) |
/// | ΔT | how much warmer | K |
/// | L | length | m |
/// | ΔL | how much longer | m |
/// | P | power: heat per second | W |
/// | A | area | m² |
/// | d | thickness | m |
/// | T | temperature above absolute zero | K |
public final class Heat {

    private Heat() {
    }

    /// The energy it takes to make something warmer: E = m · c · ΔT. It must not melt or boil on the way.
    public static Energy energyToWarm(Mass mass, Material material, TemperatureDifference warmer) {
        return heatCapacity(mass, material).multiply(warmer).as(Energy.Unit.J);
    }

    /// How much warmer something gets from this energy: ΔT = E / (m · c).
    public static TemperatureDifference warming(Energy energy, Mass mass, Material material) {
        return energy.divide(heatCapacity(mass, material)).as(Temperature.Unit.degC);
    }

    /// The temperature that two things get when they touch, and no heat escapes. Nothing must melt or boil.
    public static Temperature mixedTemperature(Mass firstMass, Material firstMaterial, Temperature first,
                                               Mass secondMass, Material secondMaterial, Temperature second) {
        SIQuantity firstCapacity = heatCapacity(firstMass, firstMaterial);
        SIQuantity secondCapacity = heatCapacity(secondMass, secondMaterial);

        SIQuantity heat = firstCapacity.multiply(AbsoluteZero.distanceTo(first))
                .add(secondCapacity.multiply(AbsoluteZero.distanceTo(second)));
        return AbsoluteZero.plus(heat.divide(firstCapacity.add(secondCapacity)).as(Temperature.Unit.K));
    }

    /// The energy it takes to melt something that is already at its melting point.
    public static Energy energyToMelt(Mass mass, Material material) {
        return mass.multiply(material.meltingHeat()).as(Energy.Unit.J);
    }

    /// The energy it takes to boil something away that is already at its boiling point.
    public static Energy energyToBoilAway(Mass mass, Material material) {
        return mass.multiply(material.boilingHeat()).as(Energy.Unit.J);
    }

    /// How much longer something gets when it warms up: ΔL = expansion · L · ΔT. This is why bridges have gaps.
    public static Length expansion(Length length, Material material, TemperatureDifference warmer) {
        return length.multiply(material.expansion()).multiply(warmer).as(Length.Unit.m);
    }

    /// How much heat goes through a wall: P = conductivity · A · ΔT / d.
    public static Power heatThroughWall(Material material, Area area, Length thickness, TemperatureDifference difference) {
        return material.conductivity().multiply(area).multiply(difference).divide(thickness).as(Power.Unit.W);
    }

    /// How much heat something radiates: P = emissivity · constant · A · T⁴. This is the Stefan-Boltzmann law.
    ///
    /// @param emissivity a number between 0 and 1 without a unit: 1 for something that is perfectly black, 0.97 for skin and about
    ///                   0.05 for shiny metal
    public static Power radiatedPower(Area area, Temperature temperature, double emissivity) {
        TemperatureDifference t = AbsoluteZero.distanceTo(temperature);
        return PhysicalConstants.STEFAN_BOLTZMANN.multiply(area).multiply(t).multiply(t).multiply(t).multiply(t)
                .scaleBy(emissivity).as(Power.Unit.W);
    }

    /// The energy it takes to make the whole thing one degree warmer.
    private static SIQuantity heatCapacity(Mass mass, Material material) {
        return mass.multiply(material.specificHeat());
    }
}
