package jquanta.physics.waves;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LightTest {

    @Test
    public void testGreenLight() {
        // 300,000 km/s divided by 600 nm is about 500 THz. A photon of green light of 532 nm has 2.33 eV
        assertEquals(500, Light.frequency(new Length(600, Length.Unit.nm)).getInUnit(Frequency.Unit.THz), 0.5);

        Frequency green = Light.frequency(new Length(532, Length.Unit.nm));
        assertEquals(2.33, Light.photonEnergy(green).getInUnit(Energy.Unit.eV), 0.005);

        // And back again
        assertEquals(532, Light.wavelength(Light.photonEnergy(green)).getInUnit(Length.Unit.nm), 1e-9);
    }

    @Test
    public void testBrightestWavelength() {
        // The sun is the brightest around 502 nm. Your body glows as well, but at 9.3 micrometer you cannot see it
        assertEquals(502, Light.brightestWavelength(new Temperature(5772, Temperature.Unit.K)).getInUnit(Length.Unit.nm), 0.5);
        assertEquals(9.34, Light.brightestWavelength(new Temperature(37, Temperature.Unit.degC)).getInUnit(Length.Unit.mum), 0.01);
    }

    @Test
    public void testRefraction() {
        // sin(30) / 1.5 = 1/3
        assertEquals(19.47, degrees(Light.refractionAngle(angle(30), 1, 1.5)), 0.005);
        assertEquals(30, degrees(Light.refractionAngle(angle(30), 1.5, 1.5)), 1e-9);

        // The way back is the same
        assertEquals(30, degrees(Light.refractionAngle(Light.refractionAngle(angle(30), 1, 1.5), 1.5, 1)), 1e-9);
    }

    @Test
    public void testTotalReflection() {
        // 1 / 2 is the sine of 30 degrees
        assertEquals(30, degrees(Light.criticalAngle(2, 1)), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> Light.refractionAngle(angle(31), 2, 1));
        assertThrows(IllegalArgumentException.class, () -> Light.criticalAngle(1, 2));
    }

    @Test
    public void testLens() {
        // 1/10 - 1/30 = 1/15. The image is half as far away, so half as large, and upside down
        Length focalLength = new Length(10, Length.Unit.cm);
        Length object = new Length(30, Length.Unit.cm);
        Length image = Light.imageDistance(focalLength, object);

        assertEquals(15, image.getInUnit(Length.Unit.cm), 1e-9);
        assertEquals(-2, Light.imageHeight(new Length(4, Length.Unit.cm), object, image).getInUnit(Length.Unit.cm), 1e-9);

        // A magnifying glass at 5 cm: 1/10 - 1/5 = -1/10, so twice as large, and not upside down
        Length close = new Length(5, Length.Unit.cm);
        Length virtual = Light.imageDistance(focalLength, close);
        assertEquals(-10, virtual.getInUnit(Length.Unit.cm), 1e-9);
        assertEquals(8, Light.imageHeight(new Length(4, Length.Unit.cm), close, virtual).getInUnit(Length.Unit.cm), 1e-9);
    }

    private static Angle angle(double degrees) {
        return new Angle(degrees, Angle.Unit.deg);
    }

    private static double degrees(Angle angle) {
        return angle.getInUnit(Angle.Unit.deg);
    }
}
