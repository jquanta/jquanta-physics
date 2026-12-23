package jquanta.physics.earth;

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

    /// The mean radius of the Earth, 6371.0088 km, as published by the IUGG. The maps of JQuanta Common use the same one.
    /// Source: [Earth radius](https://en.wikipedia.org/wiki/Earth_radius) on Wikipedia.
    public static final Length EARTH_RADIUS = new Length(6371.0088, Length.Unit.km);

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
    }

    /// The length of the great circle from one place to another: the shortest way over the Earth. This is the haversine formula,
    /// hav(d / R) = hav(Δφ) + cos φ₁ · cos φ₂ · hav(Δλ), with hav(x) = sin²(x / 2).
    public static Length greatCircleDistance(Place from, Place to) {
        double north = Math.sin((to.latitude().si - from.latitude().si) / 2);
        double east = Math.sin((to.longitude().si - from.longitude().si) / 2);
        double h = north * north + Math.cos(from.latitude().si) * Math.cos(to.latitude().si) * east * east;
        return EARTH_RADIUS.scaleBy(2 * Math.asin(Math.min(1, Math.sqrt(h))));
    }

    /// The compass course at the start of the great circle, from 0 to 360 degrees. On the way, the course changes:
    /// tan course = sin Δλ · cos φ₂ / (cos φ₁ · sin φ₂ − sin φ₁ · cos φ₂ · cos Δλ).
    public static Angle greatCircleStartCourse(Place from, Place to) {
        double east = to.longitude().si - from.longitude().si;
        double y = Math.sin(east) * Math.cos(to.latitude().si);
        double x = Math.cos(from.latitude().si) * Math.sin(to.latitude().si)
                - Math.sin(from.latitude().si) * Math.cos(to.latitude().si) * Math.cos(east);
        return compass(Math.atan2(y, x));
    }

    /// The compass course at the end of the great circle, when you arrive, from 0 to 360 degrees. It is the start course of the
    /// way back, turned around.
    public static Angle greatCircleEndCourse(Place from, Place to) {
        return compass(greatCircleStartCourse(to, from).si + Math.PI);
    }

    /// The place at this part of the way along the great circle: 0 is the start, 0.5 halfway and 1 the end.
    ///
    /// @throws IllegalArgumentException if the places are the same, or exactly on opposite sides of the Earth: then there is
    ///                                  no single great circle
    public static Place pointOnGreatCircle(Place from, Place to, double part) {
        double[] a = unitVector(from);
        double[] b = unitVector(to);
        double angle = greatCircleDistance(from, to).si / EARTH_RADIUS.si;
        if (Math.sin(angle) < 1e-12) {
            throw new IllegalArgumentException("Between " + from + " and " + to + " there is no single great circle.");
        }
        // Spherical interpolation: the vector turns at an even speed from a to b
        double wa = Math.sin((1 - part) * angle) / Math.sin(angle);
        double wb = Math.sin(part * angle) / Math.sin(angle);
        double x = wa * a[0] + wb * b[0];
        double y = wa * a[1] + wb * b[1];
        double z = wa * a[2] + wb * b[2];
        return new Place(new Angle(Math.atan2(z, Math.hypot(x, y)), Angle.Unit.rad), new Angle(Math.atan2(y, x), Angle.Unit.rad));
    }

    /// The length of the rhumb line from one place to another: the way with one compass course. It is d = R · √(Δφ² + q² · Δλ²),
    /// with q = Δφ / Δψ, and q = cos φ when you go exactly east or west. It takes the short way around the Earth, also across
    /// the line of 180 degrees.
    ///
    /// @throws IllegalArgumentException if one of the places is a pole: a rhumb line turns around a pole forever
    public static Length rhumbLineDistance(Place from, Place to) {
        double north = to.latitude().si - from.latitude().si;
        double stretched = mercatorLatitude(to) - mercatorLatitude(from);
        double q = Math.abs(stretched) > 1e-12 ? north / stretched : Math.cos(from.latitude().si);
        return EARTH_RADIUS.scaleBy(Math.hypot(north, q * eastShortWay(from, to)));
    }

    /// The compass course of the rhumb line, from 0 to 360 degrees. It is the same all the way: on a Mercator map, the line is
    /// straight. tan course = Δλ / Δψ.
    ///
    /// @throws IllegalArgumentException if one of the places is a pole
    public static Angle rhumbLineCourse(Place from, Place to) {
        return compass(Math.atan2(eastShortWay(from, to), mercatorLatitude(to) - mercatorLatitude(from)));
    }

    /// ψ = ln tan(45° + φ/2): how far from the equator the place is on a Mercator map, in radians.
    private static double mercatorLatitude(Place place) {
        double latitude = place.latitude().si;
        if (Math.abs(Math.abs(latitude) - Math.PI / 2) < 1e-12) {
            throw new IllegalArgumentException("A rhumb line never reaches a pole: it turns around it forever.");
        }
        return Math.log(Math.tan(Math.PI / 4 + latitude / 2));
    }

    /// Δλ in radians, from -π to π: the short way around the Earth.
    private static double eastShortWay(Place from, Place to) {
        return Math.IEEEremainder(to.longitude().si - from.longitude().si, 2 * Math.PI);
    }

    /// The place as an arrow of length 1 from the center of the Earth: x to Greenwich on the equator, z to the North Pole.
    private static double[] unitVector(Place place) {
        double latitude = place.latitude().si;
        double longitude = place.longitude().si;
        return new double[] {Math.cos(latitude) * Math.cos(longitude), Math.cos(latitude) * Math.sin(longitude), Math.sin(latitude)};
    }

    /// An angle in radians as a compass course from 0 to 360 degrees.
    private static Angle compass(double radians) {
        double degrees = Math.toDegrees(radians) % 360;
        return new Angle(degrees < 0 ? degrees + 360 : degrees, Angle.Unit.deg);
    }
}
