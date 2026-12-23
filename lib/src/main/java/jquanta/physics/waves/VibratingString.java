package jquanta.physics.waves;

import jquanta.physics.internal.Root;
import org.djunits.quantity.Force;
import org.djunits.quantity.Frequency;
import org.djunits.quantity.Length;
import org.djunits.quantity.LinearDensity;
import org.djunits.quantity.Speed;

/// A string that is pulled tight and vibrates, like the string of a guitar, a violin or a piano. A wave runs along the string,
/// bounces back at both ends, and comes back. The string plays its lowest note when the length of the string is half a wave.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | v | speed of the wave along the string | m/s |
/// | T | tension: how hard the string is pulled | N |
/// | μ | mass per meter of the string | kg/m |
/// | L | length of the part of the string that vibrates | m |
/// | f | frequency of the lowest note | Hz |
///
/// Source: [String vibration](https://en.wikipedia.org/wiki/String_vibration), Wikipedia.
public final class VibratingString {

    private VibratingString() {
    }

    /// The speed of a wave along a string: v = √(T / μ). A tighter string is faster, a heavier string is slower.
    public static Speed waveSpeed(Force tension, LinearDensity massPerMeter) {
        return Root.square(tension.divide(massPerMeter), Speed.Unit.m_s);
    }

    /// The lowest note of a string: f = v / (2 L) = √(T / μ) / (2 L). The wave goes to the end of the string and back.
    public static Frequency frequency(Length length, Force tension, LinearDensity massPerMeter) {
        return waveSpeed(tension, massPerMeter).divide(length.scaleBy(2));
    }

    /// How hard you must pull a string to make it play this note: T = μ · (2 L f)².
    public static Force tension(Frequency frequency, Length length, LinearDensity massPerMeter) {
        Speed speed = frequency.multiply(length.scaleBy(2));
        return massPerMeter.multiply(speed).multiply(speed).as(Force.Unit.N);
    }
}
