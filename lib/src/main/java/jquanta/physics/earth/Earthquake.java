package jquanta.physics.earth;

import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;

/// The distance to an earthquake, from its two kinds of waves. An earthquake sends a fast P wave and a slower S wave through
/// the ground. They leave at the same moment, so the further away you are, the longer you wait for the S wave after the P
/// wave. A seismometer measures that time: the *S-minus-P time*.
///
/// With one seismometer, you know how far away the earthquake is, but not in which direction: it is somewhere on a circle.
/// Three seismometers give three circles, and the earthquake is where they meet.
///
/// Source: [The Science of Earthquakes](https://www.usgs.gov/natural-hazards/earthquake-hazards/science/science-earthquakes)
/// of the USGS, and [Seismic wave](https://en.wikipedia.org/wiki/Seismic_wave) on Wikipedia.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | d | the distance that the waves travel | meters |
/// | Δt | the S-minus-P time: how long after the P wave the S wave arrives | seconds |
/// | vP | the speed of the P wave | m/s |
/// | vS | the speed of the S wave, which is slower | m/s |
public final class Earthquake {

    private Earthquake() {
    }

    /// How far the waves travelled, if the S wave arrived this long after the P wave: d = Δt / (1/vS − 1/vP). That is the
    /// same as d = Δt · vP · vS / (vP − vS).
    ///
    /// The speeds are the average speeds on the way. With 5.8 and 3.36 km/s, the speeds in the upper crust of the Earth
    /// model IASP91, every second of S-minus-P time is about 8 kilometers.
    ///
    /// @param sMinusP how long after the P wave the S wave arrived, not less than zero
    /// @param pWave   the speed of the P wave
    /// @param sWave   the speed of the S wave, more than zero and less than the speed of the P wave
    /// @return the distance from the earthquake to the seismometer
    /// @throws IllegalArgumentException if the time is less than zero, or the S wave is not slower than the P wave
    public static Length distance(Duration sMinusP, Speed pWave, Speed sWave) {
        if (!(sMinusP.si >= 0)) {
            throw new IllegalArgumentException("The S wave can't arrive before the P wave: " + sMinusP);
        }
        return sMinusP.multiply(gapSpeed(pWave, sWave));
    }

    /// How long after the P wave the S wave arrives, at this distance: Δt = d / vS − d / vP. This is the opposite of
    /// [#distance(Duration, Speed, Speed)].
    ///
    /// @param distance how far the waves travel, not less than zero
    /// @param pWave    the speed of the P wave
    /// @param sWave    the speed of the S wave, more than zero and less than the speed of the P wave
    /// @return the S-minus-P time
    /// @throws IllegalArgumentException if the distance is less than zero, or the S wave is not slower than the P wave
    public static Duration sMinusP(Length distance, Speed pWave, Speed sWave) {
        if (!(distance.si >= 0)) {
            throw new IllegalArgumentException("A distance can't be less than zero: " + distance);
        }
        return new Duration(distance.si / gapSpeed(pWave, sWave).si, Duration.Unit.s);
    }

    /// How many meters each second of S-minus-P time is: vP · vS / (vP − vS).
    private static Speed gapSpeed(Speed pWave, Speed sWave) {
        if (!(sWave.si > 0 && sWave.si < pWave.si)) {
            throw new IllegalArgumentException("The S wave has to be slower than the P wave, and faster than 0, not "
                    + sWave + " with a P wave of " + pWave);
        }
        return new Speed(pWave.si * sWave.si / (pWave.si - sWave.si), Speed.Unit.m_s);
    }
}
