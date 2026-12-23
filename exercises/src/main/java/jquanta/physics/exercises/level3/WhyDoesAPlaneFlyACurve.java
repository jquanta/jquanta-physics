package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoCorridor;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import jquanta.physics.earth.Navigation;
import jquanta.physics.earth.Navigation.Place;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-3/10_why_does_a_plane_fly_a_curve.
 */
public class WhyDoesAPlaneFlyACurve {

    /** Amsterdam Airport Schiphol, from Wikipedia. */
    static final Place AMSTERDAM = Place.of(52.3000, 4.7650);
    /** Vancouver International Airport, from Wikipedia. */
    static final Place VANCOUVER = Place.of(49.19472, -123.18250);
    /** Tokyo Haneda Airport, from Wikipedia, for the extra challenge. */
    static final Place TOKYO = Place.of(35.55333, 139.78111);

    /** The mean radius of the Earth. The maps use the same one. */
    static final Length EARTH_RADIUS = Navigation.EARTH_RADIUS;
    /** The cruising speed of an Airbus A330: Mach 0.82. */
    static final Speed CRUISING_SPEED = new Speed(871, Speed.Unit.km_h);
    /** The fuel that an Airbus A330-300 uses on a long flight. */
    static final LinearDensity FUEL_PER_KM = new Mass(6.81, Mass.Unit.kg).divide(kilometers(1)).as(LinearDensity.Unit.kg_m);
    /** Burning 1 kg of jet fuel gives 3.157 kg of CO2, says ICAO. */
    static final double CO2_PER_FUEL = 3.157;

    /** In how many pieces we cut a route, for the map, the chart and the length of the rhumb line. */
    static final int PIECES = 1000;

    public static void main(String[] args) {
        // Step 1
        Length shortest = greatCircleDistance(AMSTERDAM, VANCOUVER);
        System.out.println("Step 1: the great circle is " + km(shortest) + ", the angle at the center of the Earth "
                + degrees(angleBetween(AMSTERDAM, VANCOUVER)) + ". GeoPlace says "
                + km(onMap(AMSTERDAM).distanceTo(onMap(VANCOUVER))));

        // Step 2
        List<Place> rhumbLine = rhumbLine(AMSTERDAM, VANCOUVER, PIECES);
        Length straight = length(rhumbLine);
        System.out.println("Step 2: the rhumb line has a course of " + degrees(rhumbLineCourse(AMSTERDAM, VANCOUVER))
                + " and is " + km(straight) + " long. The library says " + km(Navigation.rhumbLineDistance(AMSTERDAM, VANCOUVER))
                + ". As a GeoCorridor of two places: " + km(GeoCorridor.of(onMap(AMSTERDAM), onMap(VANCOUVER)).length())
                + ", of " + PIECES + " pieces: " + km(corridor(rhumbLine).length()));
        System.out.printf("        It is %s longer, %.1f%%%n", km(straight.subtract(shortest)),
                100 * straight.divide(shortest).si - 100);

        // Step 3
        List<Place> greatCircle = greatCircle(AMSTERDAM, VANCOUVER, PIECES);
        int top = highestPoint(greatCircle);
        System.out.println("Step 3: the highest point is " + degrees(greatCircle.get(top).latitude()) + " north, at "
                + degrees(greatCircle.get(top).longitude()) + " east, after " + km(shortest.scaleBy(top / (double) PIECES))
                + ". As a GeoCorridor: " + km(corridor(greatCircle).length()));
        for (int part = 0; part <= 4; part++) {
            int i = part * PIECES / 4;
            System.out.println("        " + part * 25 + "% of the way: great circle " + degrees(greatCircle.get(i).latitude())
                    + ", rhumb line " + degrees(rhumbLine.get(i).latitude()));
        }
        showChart(greatCircle, shortest, rhumbLine, straight);

        // Step 4
        System.out.println("Step 4: the great circle starts at " + degrees(startCourse(AMSTERDAM, VANCOUVER))
                + " and arrives at " + degrees(endCourse(AMSTERDAM, VANCOUVER)) + ". The library says "
                + degrees(Navigation.greatCircleStartCourse(AMSTERDAM, VANCOUVER)) + " and "
                + degrees(Navigation.greatCircleEndCourse(AMSTERDAM, VANCOUVER)));
        for (int part = 0; part <= 4; part++) {
            System.out.println("        " + part * 25 + "% of the way: course " + degrees(courseOnTheWay(AMSTERDAM, VANCOUVER,
                    angleBetween(AMSTERDAM, VANCOUVER).scaleBy(part / 4.0))));
        }

        // Step 5
        Length extra = straight.subtract(shortest);
        System.out.println("Step 5: the great circle takes " + hours(flightTime(shortest)) + " and " + tonnes(fuel(shortest))
                + " of fuel. The rhumb line takes " + hours(flightTime(straight)) + " and " + tonnes(fuel(straight)));
        System.out.println("        Extra: " + hours(flightTime(extra)) + ", " + tonnes(fuel(extra)) + " of fuel, "
                + tonnes(co2(fuel(extra))) + " of CO2");

        // Step 6
        makeMap(greatCircle, rhumbLine).show();

        // Extra challenges
        System.out.println("Back: start " + degrees(startCourse(VANCOUVER, AMSTERDAM)) + ", arrive "
                + degrees(endCourse(VANCOUVER, AMSTERDAM)) + ", " + km(greatCircleDistance(VANCOUVER, AMSTERDAM)));
        System.out.println("Tokyo: great circle " + km(greatCircleDistance(VANCOUVER, TOKYO)) + ", rhumb line "
                + km(length(rhumbLine(VANCOUVER, TOKYO, PIECES))) + ", start " + degrees(startCourse(VANCOUVER, TOKYO))
                + ", highest " + degrees(greatCircle(VANCOUVER, TOKYO, PIECES).get(highestPoint(greatCircle(VANCOUVER,
                TOKYO, PIECES))).latitude()));
        Place southOfAmsterdam = Place.of(0, 4.7650);
        System.out.println("South to the equator: " + km(greatCircleDistance(AMSTERDAM, southOfAmsterdam)) + " and "
                + km(length(rhumbLine(AMSTERDAM, southOfAmsterdam, PIECES))));
        System.out.printf("Stretched on the map at the highest point: %.2f times%n", stretchOnTheMap(greatCircle.get(top)));
    }

    /** The length of the great circle: the angle between the two arrows from the center of the Earth, times the radius. */
    static Length greatCircleDistance(Place from, Place to) {
        return EARTH_RADIUS.scaleBy(angleBetween(from, to).si);
    }

    /** The angle at the center of the Earth between two places. */
    static Angle angleBetween(Place from, Place to) {
        Arrow a = Arrow.of(from);
        Arrow b = Arrow.of(to);
        // atan2 is more precise than acos when the angle is small
        return new Angle(Math.atan2(a.cross(b).length(), a.dot(b)), Angle.Unit.rad);
    }

    /** The places along the great circle: the arrow of the start turns toward the end, in the plane of both. */
    static List<Place> greatCircle(Place from, Place to, int pieces) {
        Angle total = angleBetween(from, to);
        List<Place> route = new ArrayList<>();
        for (int i = 0; i <= pieces; i++) {
            route.add(pointOnGreatCircle(from, to, total.scaleBy(i / (double) pieces)));
        }
        return route;
    }

    /** The place after turning this angle along the great circle: p = a · cos t + (n × a) · sin t. */
    static Place pointOnGreatCircle(Place from, Place to, Angle turned) {
        Arrow a = Arrow.of(from);
        Arrow forward = axis(from, to).cross(a);
        return a.times(Math.cos(turned.si)).plus(forward.times(Math.sin(turned.si))).place();
    }

    /** The axis of the great circle: at right angles to both arrows, with length 1. */
    static Arrow axis(Place from, Place to) {
        Arrow n = Arrow.of(from).cross(Arrow.of(to));
        return n.times(1 / n.length());
    }

    /** The compass course at the start of the great circle. */
    static Angle startCourse(Place from, Place to) {
        return courseOnTheWay(from, to, Angle.ZERO);
    }

    /** The compass course when you arrive. */
    static Angle endCourse(Place from, Place to) {
        return courseOnTheWay(from, to, angleBetween(from, to));
    }

    /** The compass course after turning this angle along the great circle: compare the way forward with north and east. */
    static Angle courseOnTheWay(Place from, Place to, Angle turned) {
        Place here = pointOnGreatCircle(from, to, turned);
        Arrow forward = axis(from, to).cross(Arrow.of(here));
        return compassCourse(Math.atan2(forward.dot(Arrow.east(here)), forward.dot(Arrow.north(here))));
    }

    /** ψ = ln tan(45° + φ/2): how far from the equator a latitude is on a Mercator map. */
    static double mercatorLatitude(Angle latitude) {
        return Math.log(Math.tan(Math.PI / 4 + latitude.si / 2));
    }

    /** The other way around: the latitude that belongs to a ψ on a Mercator map. */
    static Angle latitudeOnMercator(double psi) {
        return new Angle(2 * Math.atan(Math.exp(psi)) - Math.PI / 2, Angle.Unit.rad);
    }

    /** How many degrees to the east, the short way around the Earth: from -180 to 180. */
    static Angle eastShortWay(Place from, Place to) {
        return new Angle(Math.IEEEremainder(to.longitude().si - from.longitude().si, 2 * Math.PI), Angle.Unit.rad);
    }

    /** The course of a straight line on a Mercator map: east on the map against north on the map. */
    static Angle rhumbLineCourse(Place from, Place to) {
        double north = mercatorLatitude(to.latitude()) - mercatorLatitude(from.latitude());
        return compassCourse(Math.atan2(eastShortWay(from, to).si, north));
    }

    /** The places along a straight line on a Mercator map: equal steps east, and equal steps north on the map. */
    static List<Place> rhumbLine(Place from, Place to, int pieces) {
        double psiFrom = mercatorLatitude(from.latitude());
        double psiTo = mercatorLatitude(to.latitude());
        Angle east = eastShortWay(from, to);
        List<Place> route = new ArrayList<>();
        for (int i = 0; i <= pieces; i++) {
            double part = i / (double) pieces;
            Angle longitude = new Angle(Math.IEEEremainder(from.longitude().add(east.scaleBy(part)).si, 2 * Math.PI), Angle.Unit.rad);
            route.add(new Place(latitudeOnMercator(psiFrom + part * (psiTo - psiFrom)), longitude));
        }
        return route;
    }

    /** The length of a route of many small pieces. Each piece is so short that it is almost straight. */
    static Length length(List<Place> route) {
        Length total = Length.ZERO;
        for (int i = 1; i < route.size(); i++) {
            total = total.add(greatCircleDistance(route.get(i - 1), route.get(i)));
        }
        return total;
    }

    /** The place on the route that is furthest north. */
    static int highestPoint(List<Place> route) {
        int top = 0;
        for (int i = 1; i < route.size(); i++) {
            if (route.get(i).latitude().gt(route.get(top).latitude())) {
                top = i;
            }
        }
        return top;
    }

    /** How long the flight takes, at cruising speed all the way. */
    static Duration flightTime(Length distance) {
        return distance.divide(CRUISING_SPEED);
    }

    /** How much fuel the plane uses for this distance. */
    static Mass fuel(Length distance) {
        return FUEL_PER_KM.multiply(distance);
    }

    /** How much CO2 comes out when this fuel burns. */
    static Mass co2(Mass fuel) {
        return fuel.scaleBy(CO2_PER_FUEL);
    }

    /** How many times larger everything is on a Mercator map at this place, compared to the equator. */
    static double stretchOnTheMap(Place place) {
        return 1 / Math.cos(place.latitude().si);
    }

    private static void showChart(List<Place> greatCircle, Length shortest, List<Place> rhumbLine, Length straight) {
        makeChart(greatCircle, shortest, rhumbLine, straight).show();
    }

    /** The chart of the latitude along both routes, against the distance flown. */
    static SimpleChart makeChart(List<Place> greatCircle, Length shortest, List<Place> rhumbLine, Length straight) {
        SimpleChart chart = new SimpleChart("From Amsterdam to Vancouver");
        chart.setXAxis("Distance flown", Length.Unit.km);
        chart.setYAxis("Latitude", Angle.Unit.deg);
        for (int i = 0; i <= PIECES; i += 10) {
            double part = i / (double) PIECES;
            chart.addPoint("Great circle", shortest.scaleBy(part), greatCircle.get(i).latitude());
            chart.addPoint("Straight line on the map", straight.scaleBy(part), rhumbLine.get(i).latitude());
        }
        return chart;
    }

    /** The map with both routes, the airports, the highest point and the numbers. */
    static SimpleMap makeMap(List<Place> greatCircle, List<Place> rhumbLine) {
        Length shortest = length(greatCircle);
        Length straight = length(rhumbLine);
        Place top = greatCircle.get(highestPoint(greatCircle));
        SimpleMap map = new SimpleMap("From Amsterdam to Vancouver");
        map.addCorridor("Great circle", corridor(greatCircle));
        map.addCorridor("Straight line on the map", corridor(rhumbLine));
        map.addPlace("Amsterdam", onMap(AMSTERDAM));
        map.addPlace("Vancouver", onMap(VANCOUVER));
        map.addPlace(String.format("%.1f° north", top.latitude().getInUnit(Angle.Unit.deg)), onMap(top));
        map.addInfo("Great circle", km(shortest) + ", start course " + degrees(startCourse(AMSTERDAM, VANCOUVER)));
        map.addInfo("Straight line on the map", km(straight) + ", course " + degrees(rhumbLineCourse(AMSTERDAM, VANCOUVER)));
        map.addInfo("The straight line is longer by", km(straight.subtract(shortest)));
        map.addInfo("Extra for an Airbus A330-300", hours(flightTime(straight.subtract(shortest))) + " and "
                + tonnes(fuel(straight.subtract(shortest))) + " of fuel");
        map.addInfo("Good to know", "On this map, Greenland looks much larger than it is. So the curve looks much longer, too.");
        return map;
    }

    /** A route for the map. */
    static GeoCorridor corridor(List<Place> route) {
        return new GeoCorridor(route.stream().map(WhyDoesAPlaneFlyACurve::onMap).toList());
    }

    /** A place for the map. */
    static GeoPlace onMap(Place place) {
        return new GeoPlace(place.latitude().getInUnit(Angle.Unit.deg), place.longitude().getInUnit(Angle.Unit.deg));
    }

    /** An angle from atan2 as a compass course: from 0 to 360 degrees, clockwise from north. */
    static Angle compassCourse(double radians) {
        double degrees = Math.toDegrees(radians);
        return new Angle(degrees < 0 ? degrees + 360 : degrees, Angle.Unit.deg);
    }

    static Length kilometers(double value) {
        return new Length(value, Length.Unit.km);
    }

    static String km(Length length) {
        return String.format("%,.0f km", length.getInUnit(Length.Unit.km));
    }

    static String degrees(Angle angle) {
        return String.format("%.1f°", angle.getInUnit(Angle.Unit.deg));
    }

    static String hours(Duration duration) {
        long minutes = Math.round(duration.getInUnit(Duration.Unit.min));
        return String.format("%d h %02d min", minutes / 60, minutes % 60);
    }

    static String tonnes(Mass mass) {
        return String.format("%.1f tonnes", mass.getInUnit(Mass.Unit.t));
    }

    /**
     * An arrow from the center of the Earth, in units of the radius of the Earth: x points to Greenwich on the equator, y to 90
     * degrees east on the equator, and z to the North Pole. The numbers have no unit, so this is the only place with plain
     * doubles.
     */
    record Arrow(double x, double y, double z) {

        /** The arrow to a place, with length 1. */
        static Arrow of(Place place) {
            double latitude = place.latitude().si;
            double longitude = place.longitude().si;
            return new Arrow(Math.cos(latitude) * Math.cos(longitude), Math.cos(latitude) * Math.sin(longitude),
                    Math.sin(latitude));
        }

        /** The direction north, along the ground at this place. */
        static Arrow north(Place place) {
            double latitude = place.latitude().si;
            double longitude = place.longitude().si;
            return new Arrow(-Math.sin(latitude) * Math.cos(longitude), -Math.sin(latitude) * Math.sin(longitude),
                    Math.cos(latitude));
        }

        /** The direction east, along the ground at this place. */
        static Arrow east(Place place) {
            double longitude = place.longitude().si;
            return new Arrow(-Math.sin(longitude), Math.cos(longitude), 0);
        }

        double dot(Arrow other) {
            return x * other.x + y * other.y + z * other.z;
        }

        Arrow cross(Arrow other) {
            return new Arrow(y * other.z - z * other.y, z * other.x - x * other.z, x * other.y - y * other.x);
        }

        Arrow plus(Arrow other) {
            return new Arrow(x + other.x, y + other.y, z + other.z);
        }

        Arrow times(double factor) {
            return new Arrow(x * factor, y * factor, z * factor);
        }

        double length() {
            return Math.sqrt(dot(this));
        }

        /** The place where this arrow points to. */
        Place place() {
            return new Place(new Angle(Math.atan2(z, Math.hypot(x, y)), Angle.Unit.rad), new Angle(Math.atan2(y, x), Angle.Unit.rad));
        }
    }
}
