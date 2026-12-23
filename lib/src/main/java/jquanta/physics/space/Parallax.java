package jquanta.physics.space;

import org.djunits.quantity.Angle;
import org.djunits.quantity.Length;

/// Parallax: how far away something is, from how much it seems to jump against a far background when you look at it from two
/// places. Close one eye and then the other, and your thumb jumps. Look at a star in January and in July, from the other side
/// of the orbit of the Earth, and the star jumps a tiny bit.
///
/// Astronomers call half of that yearly jump the *parallax* of the star: the angle at which you would see the distance between
/// the Sun and the Earth, one astronomical unit, from the star. A star with a parallax of one arcsecond is one *parsec* away.
///
/// Source: [Stellar parallax](https://en.wikipedia.org/wiki/Stellar_parallax) and
/// [Parsec](https://en.wikipedia.org/wiki/Parsec) on Wikipedia. The astronomical unit is `Length.Unit.AU` of DJUnits: exactly
/// 149,597,870,700 meters, as the IAU decided in 2012.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | d | the distance to the thing that jumps, from the middle between the two places | meters |
/// | b | the baseline: the distance between the two places you look from | meters |
/// | θ | the jump: the angle between the two directions in which you see it | radians |
/// | p | the parallax of a star: half of its jump in half a year | radians |
public final class Parallax {

    private Parallax() {
    }

    /// The distance to something that seems to jump by this angle when you look at it from two places, as seen against a
    /// background that is much further away: d = (b / 2) / tan(θ / 2). The thing is straight ahead, in the middle between
    /// the two places.
    ///
    /// For a small angle, this is almost the same as b / θ, with θ in radians.
    ///
    /// @param jump     the angle between the two directions in which you see it, for example between your left and your right
    ///                 eye. It has to be more than zero and less than 180 degrees
    /// @param baseline the distance between the two places you look from, for example between your eyes
    /// @return the distance from the middle between the two places
    /// @throws IllegalArgumentException if the jump is not between zero and 180 degrees
    public static Length distance(Angle jump, Length baseline) {
        if (!(jump.si > 0 && jump.si < Math.PI)) {
            throw new IllegalArgumentException("The jump has to be between 0 and 180 degrees, not " + jump);
        }
        return baseline.scaleBy(0.5 / Math.tan(jump.si / 2));
    }

    /// The distance to a star, from its parallax: d = 1 au / tan p. With p in arcseconds, this is 1 / p parsecs.
    ///
    /// @param parallax the parallax of the star: half of the angle that it jumps in half a year. Catalogues of stars, such as
    ///                 Gaia, give it in milliarcseconds: thousandths of an arcsecond
    /// @return the distance to the star
    /// @throws IllegalArgumentException if the parallax is not between zero and 90 degrees
    public static Length starDistance(Angle parallax) {
        if (!(parallax.si > 0 && parallax.si < Math.PI / 2)) {
            throw new IllegalArgumentException("The parallax has to be between 0 and 90 degrees, not " + parallax);
        }
        return new Length(1 / Math.tan(parallax.si), Length.Unit.AU);
    }

    /// The parallax that a star at this distance has: tan p = 1 au / d. This is the opposite of [#starDistance(Angle)].
    ///
    /// @param distance the distance to the star, more than zero
    /// @return the parallax: half of the angle that the star jumps in half a year
    /// @throws IllegalArgumentException if the distance is not more than zero
    public static Angle starParallax(Length distance) {
        if (!(distance.si > 0)) {
            throw new IllegalArgumentException("The distance has to be more than zero, not " + distance);
        }
        return new Angle(Math.atan(new Length(1, Length.Unit.AU).divide(distance).si), Angle.Unit.rad);
    }
}
