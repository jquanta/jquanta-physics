package jquanta.physics.space;

import jquanta.physics.internal.Root;
import org.djunits.quantity.Angle;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Speed;

import static org.djunits.util.Constants.G;

/// An orbit that may be a circle or an ellipse: how close it comes, how far away it gets, and where you are at each moment.
/// A rocket to Mars needs this, because it leaves at the orbit of the Earth and arrives at the orbit of Mars. For circles,
/// [Gravitation] is enough.
///
/// The orbit is around something much heavier than what flies in it, and nothing else pulls. All distances are measured from
/// the center of the heavy one, not from its surface.
///
/// Sources: [Elliptic orbit](https://en.wikipedia.org/wiki/Elliptic_orbit),
/// [Vis-viva equation](https://en.wikipedia.org/wiki/Vis-viva_equation) and
/// [Kepler's equation](https://en.wikipedia.org/wiki/Kepler%27s_equation) on Wikipedia.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | G | the gravitational constant, 6.674 · 10⁻¹¹ | N·m²/kg² |
/// | m | mass of what is in the middle | kg |
/// | r | distance to the middle | m |
/// | a | the average of the closest and the farthest distance | m |
/// | e | eccentricity: 0 for a circle, almost 1 for a very long ellipse | |
/// | v | speed | m/s |
/// | T | time for one round | s |
/// | M, E | two helping angles, to go from a time to a place | rad |
///
/// @param center   the mass of what is in the middle
/// @param closest  the closest distance to the middle
/// @param farthest the farthest distance to the middle. For a circle, it is the same as the closest one
public record Orbit(Mass center, Length closest, Length farthest) {

    /// Refuses an orbit that can't exist.
    public Orbit {
        if (!center.gt0()) {
            throw new IllegalArgumentException("Something in the middle has to pull, so it needs a mass, not " + center);
        }
        if (!closest.gt0() || farthest.lt(closest)) {
            throw new IllegalArgumentException("The closest distance has to be more than zero, and not more than the farthest one: "
                    + closest + " and " + farthest);
        }
    }

    /// The average of the closest and the farthest distance: a = (closest + farthest) / 2. It is half the length of the ellipse.
    public Length averageDistance() {
        return closest.add(farthest).scaleBy(0.5);
    }

    /// How far the ellipse is from a circle: e = (farthest − closest) / (farthest + closest). A circle has 0.
    public double eccentricity() {
        return farthest.subtract(closest).divide(farthest.add(closest)).si();
    }

    /// How long one round takes. Only the average distance counts, not the shape. This is Kepler's third law.
    public Duration period() {
        return Gravitation.orbitalPeriod(center, averageDistance());
    }

    /// How fast you go at this distance from the middle: v = √(G · m · (2 / r − 1 / a)). Close to the middle, you go faster.
    ///
    /// @throws IllegalArgumentException if the orbit never comes at this distance
    public Speed speedAt(Length distance) {
        // A tiny bit of room, for the rounding of a double
        if (distance.lt(closest.scaleBy(1 - 1e-9)) || distance.gt(farthest.scaleBy(1 + 1e-9))) {
            throw new IllegalArgumentException("This orbit goes from " + closest + " to " + farthest + ", never to " + distance);
        }
        double part = 2 - distance.divide(averageDistance()).si();
        return Root.square(G.multiply(center).divide(distance).scaleBy(part), Speed.Unit.m_s);
    }

    /// How far from the middle you are, this long after the closest point: r = a · (1 − e · cos E). A negative time is before it.
    public Length distanceAt(Duration sinceClosest) {
        return averageDistance().scaleBy(1 - eccentricity() * Math.cos(helpingAngle(sinceClosest)));
    }

    /// How far you have turned around the middle, this long after the closest point. After half a round, it is 180 degrees.
    /// After a whole round, it goes on: 360 degrees and more.
    public Angle angleAt(Duration sinceClosest) {
        double e = eccentricity();
        double helping = helpingAngle(sinceClosest);
        // Written in this way, there is no jump halfway
        double extra = 2 * Math.atan2(e * Math.sin(helping), 1 + Math.sqrt(1 - e * e) - e * Math.cos(helping));
        return new Angle(helping + extra, Angle.Unit.rad);
    }

    /// The angle E in Kepler's equation, M = E − e · sin E. There is no formula for E, so we search: between M − e and M + e,
    /// we halve the piece in which it must be, until it is as small as a double can tell.
    private double helpingAngle(Duration sinceClosest) {
        double e = eccentricity();
        double target = 2 * Math.PI * sinceClosest.divide(period()).si();
        double low = target - e;
        double high = target + e;
        for (int i = 0; i < 60; i++) {
            double middle = (low + high) / 2;
            if (middle - e * Math.sin(middle) < target) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return (low + high) / 2;
    }
}
