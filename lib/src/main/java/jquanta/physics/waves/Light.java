package jquanta.physics.waves;

import jquanta.physics.PhysicalConstants;
import jquanta.physics.internal.AbsoluteZero;
import org.djunits.quantity.Angle;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Frequency;
import org.djunits.quantity.Length;
import org.djunits.quantity.Temperature;

import static org.djunits.util.Constants.LIGHTSPEED;
import static org.djunits.util.Constants.PLANCK;

/// Light: colors, lenses and refraction.
///
/// The refractive index is a number without a unit that tells how much slower light is in a material. It is 1 for air, 1.33 for
/// water, 1.52 for window glass and 2.42 for diamond.
public final class Light {

    private Light() {
    }

    /// The frequency of light with this wavelength: f = c / wavelength.
    public static Frequency frequency(Length wavelength) {
        return Waves.frequency(LIGHTSPEED, wavelength);
    }

    /// The energy of the smallest amount of light, a photon: E = h · f.
    public static Energy photonEnergy(Frequency frequency) {
        return PLANCK.multiply(frequency).as(Energy.Unit.J);
    }

    /// The wavelength of light with photons of this energy: h · c / E, the other way around from [#photonEnergy].
    public static Length wavelength(Energy photon) {
        return PLANCK.multiply(LIGHTSPEED).divide(photon).as(Length.Unit.m);
    }

    /// The wavelength at which something hot glows the brightest: constant / T. This is Wien's law.
    public static Length brightestWavelength(Temperature temperature) {
        return PhysicalConstants.WIEN.divide(AbsoluteZero.distanceTo(temperature)).as(Length.Unit.m);
    }

    /// The direction of light after it enters another material: n₁ · sin(angle₁) = n₂ · sin(angle₂). This is Snell's law. The
    /// angles are measured from the line that stands straight on the surface.
    ///
    /// @throws IllegalArgumentException if the light does not get out, see [#criticalAngle]
    public static Angle refractionAngle(Angle incoming, double fromIndex, double toIndex) {
        double sine = Math.sin(incoming.si) * fromIndex / toIndex;
        if (Math.abs(sine) > 1) {
            throw new IllegalArgumentException("All light is reflected at " + incoming);
        }
        return degrees(Math.asin(sine));
    }

    /// From this angle on, light cannot get out of a material, and the surface becomes a mirror. Glass fibers work like this.
    ///
    /// @throws IllegalArgumentException if light can always get out, because it enters a material with a higher refractive index
    public static Angle criticalAngle(double fromIndex, double toIndex) {
        if (fromIndex < toIndex) {
            throw new IllegalArgumentException("Light can always go from refractive index " + fromIndex + " to " + toIndex);
        }
        return degrees(Math.asin(toIndex / fromIndex));
    }

    /// Where a lens makes a sharp image: 1 / image = 1 / focal length − 1 / object. If the answer is negative, there is no image on the
    /// other side. You then look through the lens as through a magnifying glass.
    public static Length imageDistance(Length focalLength, Length objectDistance) {
        return focalLength.reciprocal().subtract(objectDistance.reciprocal()).reciprocal();
    }

    /// How large the image is. If the answer is negative, the image is upside down.
    public static Length imageHeight(Length objectHeight, Length objectDistance, Length imageDistance) {
        return objectHeight.scaleBy(imageDistance.divide(objectDistance).si).scaleBy(-1);
    }

    private static Angle degrees(double radians) {
        return new Angle(Math.toDegrees(radians), Angle.Unit.deg);
    }
}
