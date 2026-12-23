package jquanta.physics.space;

import org.djunits.quantity.Angle;
import org.djunits.quantity.Duration;

import java.time.LocalDate;

/// A garden sundial: a flat dial on the ground, with a stick that points to the north, as steep as the latitude. Then the stick is
/// parallel to the axis of the Earth, and the Sun seems to turn around it at the same speed all day: 15 degrees per hour.
///
/// Source: [Sundial](https://en.wikipedia.org/wiki/Sundial) and [Equation of time](https://en.wikipedia.org/wiki/Equation_of_time)
/// on Wikipedia.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | θ | the angle between an hour line and the line of 12 o'clock | degrees |
/// | φ | the latitude: how far north of the equator the sundial is | degrees |
/// | h | the hour angle: how far the Sun has turned since noon | degrees |
/// | D | where the Earth is in its orbit, for the equation of time | radians |
public final class Sundial {

    private Sundial() {
    }

    /// The angle on a horizontal dial between the line of 12 o'clock, which points to the north, and the line of another hour:
    /// tan θ = sin φ · tan h.
    ///
    /// This works for the whole day, also before 6 and after 18 o'clock, when θ is more than 90 degrees. On the northern half
    /// of the Earth, the lines of the afternoon are on the east side of the line of 12 o'clock.
    ///
    /// @param latitude  how far north of the equator the sundial is. On the southern half of the Earth, this is negative
    /// @param hourAngle how far the Sun has turned since noon: 15 degrees per hour, and negative in the morning
    /// @return the angle of the hour line, with the same sign as the hour angle
    public static Angle hourLineAngle(Angle latitude, Angle hourAngle) {
        // atan2 instead of atan, so that it also works before 6 and after 18 o'clock
        double line = Math.atan2(Math.sin(latitude.si) * Math.sin(hourAngle.si), Math.cos(hourAngle.si));
        return new Angle(Math.toDegrees(line), Angle.Unit.deg);
    }

    /// The equation of time: how far a sundial is ahead of a clock on this day, apart from the time zone. It is positive in
    /// November, when a sundial is up to 16 minutes ahead, and negative in February, when it is up to 14 minutes behind. The
    /// cause is the orbit of the Earth: it is not a circle, and it is tilted compared to the equator.
    ///
    /// We use the simple formula from Wikipedia, which is good to within a minute from 1960 to 2040: E = −7.659 · sin D +
    /// 9.863 · sin(2 · D + 3.5932) minutes, with D = 6.24004077 + 0.01720197 · (365.25 · (year − 2000) + days since 1
    /// January).
    public static Duration equationOfTime(LocalDate date) {
        double days = date.getDayOfYear() - 1;
        double d = 6.24004077 + 0.01720197 * (365.25 * (date.getYear() - 2000) + days);
        double minutes = -7.659 * Math.sin(d) + 9.863 * Math.sin(2 * d + 3.5932);
        return new Duration(minutes, Duration.Unit.min);
    }
}
