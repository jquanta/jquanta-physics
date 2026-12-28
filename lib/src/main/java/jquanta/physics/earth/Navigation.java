package jquanta.physics.earth;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GreatCircle;
import jquanta.common.maps.RhumbLine;
import org.djunits.quantity.Angle;
import org.djunits.quantity.Length;

/// Two ways to travel over the round Earth. A *great circle* is the shortest way: the line that a tight string makes on a globe.
/// A *rhumb line* keeps the same compass course all the way. On a Mercator map, such as the maps on the web, a rhumb line is a
/// straight line. But it is longer, unless you go straight north or south, or along the equator.
///
/// The Earth is a ball here, with the mean radius. The real Earth is a bit flat at the poles, so a distance can be up to half
/// a percent off.
///
/// A course is a compass course: 0 degrees is north, 90 is east, 180 is south and 270 is west. That is clockwise, the other way
/// around than a [org.djunits.quantity.Direction], which counts like in maths.
///
/// JQuanta Common does the calculations, with [GreatCircle] and [RhumbLine], so the maps and the formulas always agree.
///
/// Sources: [Great-circle navigation](https://en.wikipedia.org/wiki/Great-circle_navigation),
/// [Haversine formula](https://en.wikipedia.org/wiki/Haversine_formula) and [Rhumb line](https://en.wikipedia.org/wiki/Rhumb_line)
/// on Wikipedia.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | φ | the latitude: how far north of the equator. South is negative | degrees |
/// | λ | the longitude: how far east of Greenwich. West is negative | degrees |
/// | ψ | the latitude on a Mercator map: ψ = ln tan(45° + φ/2) | radians |
/// | R | the radius of the Earth | m |
public final class Navigation {

    /// The mean radius of the Earth, 6371.0088 km, as published by the IUGG. It is the one of the maps of JQuanta Common.
    /// Source: [Earth radius](https://en.wikipedia.org/wiki/Earth_radius) on Wikipedia.
    public static final Length EARTH_RADIUS = GeoPlace.EARTH_RADIUS;

    private Navigation() {
    }

    /// A place on the Earth.
    ///
    /// @param latitude  how far north of the equator, from -90 to 90 degrees. South is negative
    /// @param longitude how far east of Greenwich, from -180 to 180 degrees. West is negative
    public record Place(Angle latitude, Angle longitude) {

        /// Makes the place.
        ///
        /// @throws IllegalArgumentException if the latitude is not between -90 and 90 degrees, or the longitude not between
        ///                                  -180 and 180 degrees
        public Place {
            double north = latitude.getInUnit(Angle.Unit.deg);
            double east = longitude.getInUnit(Angle.Unit.deg);
            if (!(north >= -90 && north <= 90)) {
                throw new IllegalArgumentException("A latitude is between -90 and 90 degrees, not " + latitude + ".");
            }
            if (!(east >= -180 && east <= 180)) {
                throw new IllegalArgumentException("A longitude is between -180 and 180 degrees, not " + longitude + ".");
            }
        }

        /// A place from its latitude and longitude in degrees, such as `Place.of(52.09, 5.12)` for Utrecht.
        public static Place of(double latitudeInDegrees, double longitudeInDegrees) {
            return new Place(new Angle(latitudeInDegrees, Angle.Unit.deg), new Angle(longitudeInDegrees, Angle.Unit.deg));
        }

        private static Place of(GeoPlace place) {
            return of(place.latitude(), place.longitude());
        }

        /// The same place, for JQuanta Common, which counts in degrees.
        private GeoPlace onTheMap() {
            return new GeoPlace(latitude.getInUnit(Angle.Unit.deg), longitude.getInUnit(Angle.Unit.deg));
        }
    }

    /// The length of the great circle from one place to another: the shortest way over the Earth. This is the haversine formula,
    /// hav(d / R) = hav(Δφ) + cos φ₁ · cos φ₂ · hav(Δλ), with hav(x) = sin²(x / 2).
    public static Length greatCircleDistance(Place from, Place to) {
        return from.onTheMap().distanceTo(to.onTheMap());
    }

    /// The compass course at the start of the great circle, from 0 to 360 degrees. On the way, the course changes:
    /// tan course = sin Δλ · cos φ₂ / (cos φ₁ · sin φ₂ − sin φ₁ · cos φ₂ · cos Δλ).
    ///
    /// @throws IllegalArgumentException if the places are the same, or exactly on opposite sides of the Earth: then there is
    ///                                  no single great circle
    public static Angle greatCircleStartCourse(Place from, Place to) {
        return greatCircle(from, to).startCourse();
    }

    /// The compass course at the end of the great circle, when you arrive, from 0 to 360 degrees. It is the start course of the
    /// way back, turned around.
    ///
    /// @throws IllegalArgumentException if the places are the same, or exactly on opposite sides of the Earth: then there is
    ///                                  no single great circle
    public static Angle greatCircleEndCourse(Place from, Place to) {
        return greatCircle(from, to).endCourse();
    }

    /// The place at this part of the way along the great circle: 0 is the start, 0.5 halfway and 1 the end.
    ///
    /// @throws IllegalArgumentException if the part is not between 0 and 1, or if the places are the same, or exactly on
    ///                                  opposite sides of the Earth: then there is no single great circle
    public static Place pointOnGreatCircle(Place from, Place to, double part) {
        return Place.of(greatCircle(from, to).pointAt(part));
    }

    /// The length of the rhumb line from one place to another: the way with one compass course. It is d = R · √(Δφ² + q² · Δλ²),
    /// with q = Δφ / Δψ, and q = cos φ when you go exactly east or west. It takes the short way around the Earth, also across
    /// the line of 180 degrees.
    ///
    /// @throws IllegalArgumentException if the places are the same, or if one of them is a pole: a rhumb line turns around a
    ///                                  pole forever
    public static Length rhumbLineDistance(Place from, Place to) {
        return rhumbLine(from, to).length();
    }

    /// The compass course of the rhumb line, from 0 to 360 degrees. It is the same all the way: on a Mercator map, the line is
    /// straight. tan course = Δλ / Δψ.
    ///
    /// @throws IllegalArgumentException if the places are the same, or if one of them is a pole
    public static Angle rhumbLineCourse(Place from, Place to) {
        return rhumbLine(from, to).course();
    }

    private static GreatCircle greatCircle(Place from, Place to) {
        return new GreatCircle(from.onTheMap(), to.onTheMap());
    }

    private static RhumbLine rhumbLine(Place from, Place to) {
        return new RhumbLine(from.onTheMap(), to.onTheMap());
    }
}
