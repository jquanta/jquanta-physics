package jquanta.physics.earth;

import org.djunits.quantity.Density;
import org.djunits.quantity.Length;

/// The last bit of air, where satellites fly: from 100 to 2,500 kilometers high. There is almost nothing left, but satellites
/// go through it at 8 kilometers per second, for years. So it slows them down, and in the end they fall.
///
/// For the air below 86 kilometers, use [Atmosphere].
///
/// How much air there is depends on the Sun. When the Sun is active, about every 11 years, it warms up this thin air. Then the
/// air swells up, and there is much more of it at the height of a satellite.
///
/// The density is a sum of eight parts, that each become thinner at their own pace: ρ = Σ ρᵢ · e^(−h/Hᵢ).
///
/// Source: S. Frey, C. Colombo and S. Lemmens, [Extension of the King-Hele orbit contraction method for accurate,
/// semi-analytical propagation of non-circular orbits](https://arxiv.org/abs/1905.07972) (2019), table 3. They fitted it to the
/// Jacchia-77 model of the atmosphere. It is an average over day and night, and over the whole Earth.
///
/// The letters in the formula:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | h | height above the sea | km |
/// | ρ | density | kg/m³ |
/// | H | how many kilometers higher the air of one part is 2.7 times as thin | km |
public final class Thermosphere {

    /// How active the Sun is. The thin air at the top gets as warm as the temperature of each: 750, 1000 or 1250 kelvin.
    public enum Sun {
        /// Hardly any sunspots: the thin air is cool, and satellites stay up for longer.
        QUIET(new double[] {4.9948, 10.471, 21.613, 37.805, 49.967, 174.23, 315.15, 1318.1},
                new double[] {2.4955e2, 8.4647e-4, 9.1882e-7, 1.2530e-8, 1.3746e-9, 1.5930e-13, 1.1290e-14, 3.8065e-16}),
        /// The average.
        AVERAGE(new double[] {4.9363, 11.046, 24.850, 46.462, 64.435, 147.46, 314.53, 1214.6},
                new double[] {3.1632e2, 5.2697e-4, 3.7354e-7, 1.0839e-8, 1.0880e-9, 3.8122e-13, 4.8431e-14, 4.2334e-16}),
        /// Many sunspots: the thin air is hot and swells up, and satellites fall sooner.
        ACTIVE(new double[] {4.9027, 11.437, 25.567, 44.916, 76.080, 111.09, 354.23, 892.19},
                new double[] {3.6396e2, 3.8184e-4, 2.8928e-7, 1.2459e-8, 9.2530e-10, 1.6667e-11, 5.9225e-14, 1.7378e-15});

        private final double[] scaleHeights;
        private final double[] densities;

        Sun(double[] scaleHeights, double[] densities) {
            this.scaleHeights = scaleHeights;
            this.densities = densities;
        }
    }

    private static final double LOWEST = 100;
    private static final double HIGHEST = 2500;

    private Thermosphere() {
    }

    /// The density of the thin air at this height.
    ///
    /// @param height the height above the sea, from 100 to 2,500 kilometers
    /// @param sun    how active the Sun is
    /// @throws IllegalArgumentException if the height is outside of the model
    public static Density density(Length height, Sun sun) {
        double kilometers = height.getInUnit(Length.Unit.km);
        if (!(kilometers >= LOWEST && kilometers <= HIGHEST)) {
            throw new IllegalArgumentException("The model goes from 100 to 2,500 km high, not to " + height);
        }
        double density = 0;
        for (int i = 0; i < sun.scaleHeights.length; i++) {
            density += sun.densities[i] * Math.exp(-kilometers / sun.scaleHeights[i]);
        }
        return new Density(density, Density.Unit.kg_m3);
    }

    /// The density of the thin air at this height, with an average Sun.
    ///
    /// @param height the height above the sea, from 100 to 2,500 kilometers
    public static Density density(Length height) {
        return density(height, Sun.AVERAGE);
    }
}
