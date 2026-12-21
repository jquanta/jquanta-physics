package jquanta.physics.matter;

import org.djunits.quantity.Density;
import org.djunits.quantity.SIQuantity;

import java.util.Locale;

import static java.lang.Double.NaN;

/**
 * Materials, with what you need to know to calculate with them. The values are averages: a piece of oak can be lighter or
 * heavier than another one.
 *
 * Source: OpenStax, University Physics, tables 14.1 and 14.2 of volume 1, and tables 1.2 to 1.5 of volume 2. The density of
 * air comes from the International Standard Atmosphere: at sea level and 15 degrees Celsius.
 */
public enum Material {

    // density in kg/m3, specific heat in J/(kg K), expansion in 1/K, heat conduction in W/(m K),
    // melting heat in J/kg, boiling heat in J/kg. NaN means that it is not in our sources
    ALUMINIUM(2700, 900, 25e-6, 220, 380e3, 11_400e3),
    COPPER(8920, 387, 17e-6, 390, 134e3, 5069e3),
    GOLD(19_300, 129, 14e-6, 318, 64.5e3, 1578e3),
    IRON(7860, 452, 12e-6, 80, NaN, NaN),
    LEAD(11_300, 128, 29e-6, NaN, 24.5e3, 871e3),
    GLASS(2600, 840, 9e-6, 0.84, NaN, NaN),
    CONCRETE(2400, 840, 12e-6, 0.84, NaN, NaN),
    OAK(710, 1700, NaN, NaN, NaN, NaN),
    PINE(373, 1700, NaN, NaN, NaN, NaN),
    CORK(240, NaN, NaN, 0.042, NaN, NaN),
    POLYSTYRENE_FOAM(NaN, NaN, NaN, 0.035, NaN, NaN),
    ICE(917, 2090, NaN, 2.2, 334e3, NaN),

    WATER(1000, 4186, NaN, 0.6, NaN, 2256e3),
    SEA_WATER(1030, NaN, NaN, NaN, NaN, NaN),
    ETHANOL(806, 2450, NaN, NaN, 104e3, 854e3),
    GASOLINE(680, NaN, NaN, NaN, NaN, NaN),
    OLIVE_OIL(920, NaN, NaN, NaN, NaN, NaN),
    MERCURY(13_600, 139, NaN, NaN, 11.8e3, 272e3),

    AIR(1.225, 1015, NaN, 0.023, NaN, NaN),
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

    /** How heavy one cubic meter is. */
    public Density density() {
        return new Density(known(density, "density"), Density.Unit.kg_m3);
    }

    /** How much energy it takes to make one kilogram one degree warmer, in J/(kg K). */
    public SIQuantity specificHeat() {
        return SIQuantity.of(known(specificHeat, "specific heat"), "m2/s2K");
    }

    /** Which part of its length is added when it gets one degree warmer, in 1/K. */
    public SIQuantity expansion() {
        return SIQuantity.of(known(expansion, "expansion"), "1/K");
    }

    /** How well it conducts heat, in W/(m K). */
    public SIQuantity conductivity() {
        return SIQuantity.of(known(conductivity, "heat conduction"), "kgm/s3K");
    }

    /** How much energy it takes to melt one kilogram that is already at its melting point, in J/kg. */
    public SIQuantity meltingHeat() {
        return SIQuantity.of(known(meltingHeat, "melting heat"), "m2/s2");
    }

    /** How much energy it takes to boil away one kilogram that is already at its boiling point, in J/kg. */
    public SIQuantity boilingHeat() {
        return SIQuantity.of(known(boilingHeat, "boiling heat"), "m2/s2");
    }

    private double known(double value, String property) {
        if (Double.isNaN(value)) {
            throw new IllegalStateException("We don't have the " + property + " of " + this);
        }
        return value;
    }

    /** The name in normal letters, such as "olive oil". */
    @Override
    public String toString() {
        return name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
