package jquanta.physics.earth;

import jquanta.physics.internal.AbsoluteZero;
import org.djunits.quantity.Density;
import org.djunits.quantity.Length;
import org.djunits.quantity.Pressure;
import org.djunits.quantity.Speed;
import org.djunits.quantity.Temperature;
import org.djunits.quantity.TemperatureDifference;

/// The air around the Earth: how cold, how thin and how heavy it is at each height. A falling rocket, a skydiver from the
/// edge of space and a plane all need this.
///
/// The numbers come from the US Standard Atmosphere of 1976, an average year in the middle latitudes. Up to 11 kilometers,
/// the air gets 6.5 degrees colder with every kilometer. Higher up, it stays the same for a while and then gets warmer
/// again, because the ozone takes in sunlight. Every 5.5 kilometers or so, the pressure halves.
///
/// The pressure at a height is the weight of all the air above it. That gives dp/dh = −ρ · g, and the ideal gas law
/// gives ρ = p · M / (R · T). Where the temperature stays the same, p falls by the same factor with every kilometer:
/// p = p₀ · e^(−h/H), with the scale height H = R · T / (M · g), about 6 to 8 kilometers.
///
/// The standard goes up to 86 kilometers. Higher up, these methods keep the temperature of 86 kilometers, so the density is
/// a good guess, but not exact. At 100 kilometers, it is less than a millionth of the density at the sea.
///
/// The heights are above the sea, from −5 kilometers (deeper than the Dead Sea) up.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | h | height above the sea | m |
/// | p | pressure | Pa |
/// | ρ | density | kg/m³ |
/// | T | temperature above absolute zero | K |
/// | M | the mass of a mole of air, 0.0289644 | kg/mol |
/// | R | the gas constant, 8.31432 in this standard | J/(mol·K) |
/// | g | gravity, 9.80665 | m/s² |
/// | γ | how much air warms up when you squeeze it quickly, 1.4 | |
public final class Atmosphere {

    /// The pressure at the sea in the standard: 101325 Pa, or 1 atm.
    public static final Pressure SEA_LEVEL_PRESSURE = new Pressure(101325, Pressure.Unit.Pa);

    /// The density of the air at the sea in the standard: 1.225 kg/m³.
    public static final Density SEA_LEVEL_DENSITY = new Density(1.225, Density.Unit.kg_m3);

    /// The highest height of the standard: 86 kilometers. Above it, the numbers are a good guess.
    public static final Length TOP = new Length(86, Length.Unit.km);

    private static final double G0 = 9.80665;
    private static final double MOLAR_MASS = 0.0289644;
    private static final double GAS_CONSTANT = 8.31432;
    private static final double GAMMA = 1.4;
    /// The radius that the standard uses to change a height into a "geopotential" height, see [#geopotential(double)].
    private static final double RADIUS = 6356766;
    private static final double LOWEST = -5000;

    /// Where each layer starts, in geopotential meters, and how much warmer it gets per meter up there.
    private static final double[] BASE = {0, 11000, 20000, 32000, 47000, 51000, 71000, 84852};
    private static final double[] LAPSE = {-0.0065, 0, 0.001, 0.0028, 0, -0.0028, -0.002, 0};
    private static final double[] BASE_TEMPERATURE = new double[BASE.length];
    private static final double[] BASE_PRESSURE = new double[BASE.length];

    static {
        BASE_TEMPERATURE[0] = 288.15;
        BASE_PRESSURE[0] = SEA_LEVEL_PRESSURE.si;
        for (int i = 1; i < BASE.length; i++) {
            BASE_TEMPERATURE[i] = BASE_TEMPERATURE[i - 1] + LAPSE[i - 1] * (BASE[i] - BASE[i - 1]);
            BASE_PRESSURE[i] = pressureInLayer(i - 1, BASE[i]);
        }
    }

    private Atmosphere() {
    }

    /// How warm the air is at this height. At the sea it is 15 °C, at 11 kilometers −56.5 °C.
    ///
    /// @param height the height above the sea, −5 kilometers or more
    /// @return the temperature of the air
    /// @throws IllegalArgumentException if the height is lower than −5 kilometers, or not a number
    public static Temperature temperature(Length height) {
        double h = geopotential(check(height));
        return AbsoluteZero.plus(new TemperatureDifference(kelvin(h), Temperature.Unit.K));
    }

    /// The pressure of the air at this height: the weight of all the air above every square meter. At 5.5 kilometers it is
    /// about half of that at the sea.
    ///
    /// @param height the height above the sea, −5 kilometers or more
    /// @return the pressure of the air
    /// @throws IllegalArgumentException if the height is lower than −5 kilometers, or not a number
    public static Pressure pressure(Length height) {
        double h = geopotential(check(height));
        return new Pressure(pressure(h), Pressure.Unit.Pa);
    }

    /// How many kilograms of air there are in a cubic meter at this height: ρ = p · M / (R · T). This is what you need for
    /// the drag. At the sea it is 1.225 kg/m³, at 10 kilometers 0.41 kg/m³.
    ///
    /// @param height the height above the sea, −5 kilometers or more
    /// @return the density of the air
    /// @throws IllegalArgumentException if the height is lower than −5 kilometers, or not a number
    public static Density density(Length height) {
        double h = geopotential(check(height));
        return new Density(pressure(h) * MOLAR_MASS / (GAS_CONSTANT * kelvin(h)), Density.Unit.kg_m3);
    }

    /// How fast sound goes at this height: c = √(γ · R · T / M). It depends only on the temperature: 340 m/s at the sea,
    /// and 295 m/s in the cold air at 11 kilometers.
    ///
    /// @param height the height above the sea, −5 kilometers or more
    /// @return the speed of sound
    /// @throws IllegalArgumentException if the height is lower than −5 kilometers, or not a number
    public static Speed speedOfSound(Length height) {
        double h = geopotential(check(height));
        return new Speed(Math.sqrt(GAMMA * GAS_CONSTANT * kelvin(h) / MOLAR_MASS), Speed.Unit.m_s);
    }

    /// How many times faster than sound something goes at this height: its Mach number. Above 1, it goes faster than sound,
    /// and you hear a sonic boom on the ground.
    ///
    /// @param speed  how fast it goes through the air
    /// @param height the height above the sea, −5 kilometers or more
    /// @return the speed divided by the speed of sound there
    /// @throws IllegalArgumentException if the height is lower than −5 kilometers, or not a number
    public static double machNumber(Speed speed, Length height) {
        return Math.abs(speed.si) / speedOfSound(height).si;
    }

    /// The standard counts heights a little differently: gravity gets weaker higher up, so a meter high up takes less work
    /// to climb. This "geopotential" height is h = r · z / (r + z), which is only 0.1 % less than z at 10 kilometers.
    private static double geopotential(double meters) {
        return RADIUS * meters / (RADIUS + meters);
    }

    private static int layer(double h) {
        int i = BASE.length - 1;
        while (i > 0 && h < BASE[i]) {
            i--;
        }
        return i;
    }

    private static double kelvin(double h) {
        int i = layer(h);
        return BASE_TEMPERATURE[i] + LAPSE[i] * (h - BASE[i]);
    }

    private static double pressure(double h) {
        return pressureInLayer(layer(h), h);
    }

    /// In a layer where it gets warmer or colder, p = p₀ · (T₀ / T)^(g · M / (R · L)). Where the temperature stays the same,
    /// p = p₀ · e^(−g · M · (h − h₀) / (R · T)).
    private static double pressureInLayer(int i, double h) {
        double t0 = BASE_TEMPERATURE[i];
        double exponent = G0 * MOLAR_MASS / GAS_CONSTANT;
        if (LAPSE[i] == 0) {
            return BASE_PRESSURE[i] * Math.exp(-exponent * (h - BASE[i]) / t0);
        }
        double t = t0 + LAPSE[i] * (h - BASE[i]);
        return BASE_PRESSURE[i] * Math.pow(t0 / t, exponent / LAPSE[i]);
    }

    private static double check(Length height) {
        if (!(height.si >= LOWEST)) {
            throw new IllegalArgumentException("The height has to be −5 km or more, not " + height);
        }
        return height.si;
    }
}
