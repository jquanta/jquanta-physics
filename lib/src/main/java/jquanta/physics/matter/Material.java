package jquanta.physics.matter;

import org.djunits.quantity.Density;
import org.djunits.quantity.SIQuantity;

import java.util.Locale;

import static java.lang.Double.NaN;

/// Materials, with what you need to know to calculate with them. The values are averages: a piece of oak can be lighter or
/// heavier than another one.
///
/// Source: OpenStax, University Physics, tables 14.1 and 14.2 of volume 1, and tables 1.2 to 1.5 of volume 2. The density of
/// air comes from the International Standard Atmosphere: at sea level and 15 degrees Celsius.
public enum Material {

    // density in kg/m3, specific heat in J/(kg K), expansion in 1/K, heat conduction in W/(m K),
    // melting heat in J/kg, boiling heat in J/kg. NaN means that it is not in our sources
    /// Aluminum, the light metal of cans and bicycle frames. 2700 kg/m³.
    ALUMINUM(2700, 900, 25e-6, 220, 380e3, 11_400e3),
    /// Copper, the metal inside electric wires. 8920 kg/m³.
    COPPER(8920, 387, 17e-6, 390, 134e3, 5069e3),
    /// Gold. 19300 kg/m³, much heavier than lead.
    GOLD(19_300, 129, 14e-6, 318, 64.5e3, 1578e3),
    /// Iron. Steel is almost the same. 7860 kg/m³.
    IRON(7860, 452, 12e-6, 80, NaN, NaN),
    /// Lead. 11300 kg/m³.
    LEAD(11_300, 128, 29e-6, NaN, 24.5e3, 871e3),
    /// Titanium, a light and strong metal that can take a lot of heat. 4500 kg/m³.
    TITANIUM(4500, 524, 9.7e-6, 21.9, NaN, NaN),
    /// Glass. 2600 kg/m³.
    GLASS(2600, 840, 9e-6, 0.84, NaN, NaN),
    /// Concrete. 2400 kg/m³.
    CONCRETE(2400, 840, 12e-6, 0.84, NaN, NaN),
    /// Oak, a hard wood. 710 kg/m³, so it floats on water.
    OAK(710, 1700, NaN, NaN, NaN, NaN),
    /// Pine, a soft wood. 373 kg/m³.
    PINE(373, 1700, NaN, NaN, NaN, NaN),
    /// Cork, from the bark of a tree. 240 kg/m³.
    CORK(240, NaN, NaN, 0.042, NaN, NaN),
    /// Polystyrene foam, the white foam in packages. Only its heat conduction is known here.
    POLYSTYRENE_FOAM(NaN, NaN, NaN, 0.035, NaN, NaN),
    /// Ice. 917 kg/m³: a bit lighter than water, so it floats.
    ICE(917, 2090, NaN, 2.2, 334e3, NaN),

    /// Fresh water. 1000 kg/m³.
    WATER(1000, 4186, NaN, 0.6, NaN, 2256e3),
    /// Sea water. 1030 kg/m³: the salt makes it a bit heavier than fresh water.
    SEA_WATER(1030, NaN, NaN, NaN, NaN, NaN),
    /// Ethanol, the alcohol in drinks. 806 kg/m³.
    ETHANOL(806, 2450, NaN, NaN, 104e3, 854e3),
    /// Gasoline. 680 kg/m³.
    GASOLINE(680, NaN, NaN, NaN, NaN, NaN),
    /// Olive oil. 920 kg/m³.
    OLIVE_OIL(920, NaN, NaN, NaN, NaN, NaN),
    /// Mercury, the metal that is liquid at room temperature. 13600 kg/m³.
    MERCURY(13_600, 139, NaN, NaN, 11.8e3, 272e3),

    /// Air at sea level and 15 degrees Celsius. 1.225 kg/m³.
    AIR(1.225, 1015, NaN, 0.023, NaN, NaN),
    /// Helium, the gas in party balloons. 0.18 kg/m³.
    HELIUM(0.18, NaN, NaN, NaN, NaN, NaN);

    private final double density;
    private final double specificHeat;
    private final double expansion;
    private final double conductivity;
    private final double meltingHeat;
    private final double boilingHeat;

    Material(double density, double specificHeat, double expansion, double conductivity, double meltingHeat, double boilingHeat) {
        this.density = density;
        this.specificHeat = specificHeat;
        this.expansion = expansion;
        this.conductivity = conductivity;
        this.meltingHeat = meltingHeat;
        this.boilingHeat = boilingHeat;
    }

    /// How heavy one cubic meter is.
    public Density density() {
        return new Density(known(density, "density"), Density.Unit.kg_m3);
    }

    /// How much energy it takes to make one kilogram one degree warmer, in J/(kg·K).
    public SIQuantity specificHeat() {
        return SIQuantity.of(known(specificHeat, "specific heat"), "m2/s2K");
    }

    /// Which part of its length is added when it gets one degree warmer, in 1/K.
    public SIQuantity expansion() {
        return SIQuantity.of(known(expansion, "expansion"), "1/K");
    }

    /// How well it conducts heat, in W/(m·K).
    public SIQuantity conductivity() {
        return SIQuantity.of(known(conductivity, "heat conduction"), "kgm/s3K");
    }

    /// How much energy it takes to melt one kilogram that is already at its melting point, in J/kg.
    public SIQuantity meltingHeat() {
        return SIQuantity.of(known(meltingHeat, "melting heat"), "m2/s2");
    }

    /// How much energy it takes to boil away one kilogram that is already at its boiling point, in J/kg.
    public SIQuantity boilingHeat() {
        return SIQuantity.of(known(boilingHeat, "boiling heat"), "m2/s2");
    }

    private double known(double value, String property) {
        if (Double.isNaN(value)) {
            throw new IllegalStateException("We don't have the " + property + " of " + this);
        }
        return value;
    }

    /// The name in normal letters, such as "olive oil".
    @Override
    public String toString() {
        return name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
