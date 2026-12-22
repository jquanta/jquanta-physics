package jquanta.physics.waves;

import jquanta.physics.internal.AbsoluteZero;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Frequency;
import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;
import org.djunits.quantity.Temperature;

/// Sound and other waves. For light, see [Light].
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | v | speed of the wave | m/s |
/// | f | frequency: waves per second | Hz |
/// | T | temperature above absolute zero | K |
public final class Waves {

    // Source: OpenStax, University Physics, volume 1, section 17.2
    private static final Speed SOUND_AT_FREEZING_POINT = new Speed(331, Speed.Unit.m_s);
    private static final Temperature FREEZING_POINT = new Temperature(0, Temperature.Unit.degC);

    private Waves() {
    }

    /// The speed of a wave: v = f · wavelength.
    public static Speed speed(Frequency frequency, Length wavelength) {
        return frequency.multiply(wavelength);
    }

    /// The length of one wave: wavelength = v / f.
    public static Length wavelength(Speed speed, Frequency frequency) {
        return speed.divide(frequency);
    }

    /// How many waves pass by every second: f = v / wavelength.
    public static Frequency frequency(Speed speed, Length wavelength) {
        return speed.divide(wavelength);
    }

    /// The speed of sound in air: v = 331 m/s · √(T / 273 K). Sound is faster when it is warm.
    public static Speed speedOfSound(Temperature air) {
        double ratio = AbsoluteZero.distanceTo(air).divide(AbsoluteZero.distanceTo(FREEZING_POINT)).si;
        return SOUND_AT_FREEZING_POINT.scaleBy(Math.sqrt(ratio));
    }

    /// How far away a wall is, if you hear your echo after this time. The sound has to go there and back.
    public static Length echoDistance(Speed speed, Duration time) {
        return speed.multiply(time).scaleBy(0.5);
    }

    /// The frequency you hear when something that makes a sound comes towards you: f · v / (v − speed of the source). This is the
    /// Doppler effect: an ambulance sounds higher when it approaches. When it drives away, its speed is negative.
    ///
    /// @throws IllegalArgumentException if the source is as fast as its own waves. Then you hear a sonic boom
    public static Frequency dopplerFrequency(Frequency frequency, Speed approaching, Speed waveSpeed) {
        if (approaching.ge(waveSpeed)) {
            throw new IllegalArgumentException("Something at " + approaching + " is not slower than its waves of " + waveSpeed);
        }
        return frequency.scaleBy(waveSpeed.divide(waveSpeed.subtract(approaching)).si);
    }
}
