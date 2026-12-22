package jquanta.physics;

import org.djunits.quantity.Acceleration;
import org.djunits.quantity.SIQuantity;
import org.djunits.util.Constants;

/// Constants that our formulas need and that DJUnits does not have.
///
/// Look in [Constants] first: the speed of light, Planck's constant and many others are there. Be careful with its
/// constant G: that one is about the attraction between planets, and is not the 9.81 m/s² from below.
///
/// What belongs to a material, such as its density, is in [Material][jquanta.physics.matter.Material]. What belongs to
/// a planet is in [SolarSystem][jquanta.physics.space.SolarSystem].
public final class PhysicalConstants {

    /// How quickly a falling object speeds up on Earth: 9.80665 m/s². This is the official average, the real value depends on
    /// where you are: near the North Pole it is about 9.83 m/s², at the equator 9.78 m/s².
    public static final Acceleration EARTH_GRAVITY = new Acceleration(1, Acceleration.Unit.g);

    /// The gas constant, in J/(mol·K). It follows exactly from two constants of DJUnits.
    public static final SIQuantity GAS_CONSTANT = Constants.AVOGADRO.multiply(Constants.BOLTZMANN);

    /// The Stefan-Boltzmann constant, in W/(m²·K⁴): how much heat something radiates. Source: NIST, CODATA 2022.
    public static final SIQuantity STEFAN_BOLTZMANN = SIQuantity.of(5.670374419e-8, "kg/s3K4");

    /// Wien's constant, in m·K: which color something glows. Source: NIST, CODATA 2022.
    public static final SIQuantity WIEN = SIQuantity.of(2.897771955e-3, "mK");

    private PhysicalConstants() {
    }
}
