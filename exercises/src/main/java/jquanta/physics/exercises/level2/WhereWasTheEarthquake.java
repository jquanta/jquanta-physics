package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoCorridor;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import jquanta.physics.earth.Earthquake;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-2/15_where_was_the_earthquake.
 */
public class WhereWasTheEarthquake {

    /**
     * A seismometer: where it stands, and when the P wave and the S wave arrived. The times are in seconds after
     * 01:20:00 UTC, on 13 April 1992.
     */
    record Station(String name, GeoPlace place, Duration pWave, Duration sWave) {

        /** How long after the P wave the S wave arrived. */
        Duration sMinusP() {
            return sWave.subtract(pWave);
        }

        /** The same station, but you read the S wave this much later. */
        Station sWaveLater(Duration extra) {
            return new Station(name, place, pWave, sWave.add(extra));
        }
    }

    /** All places at this distance from the middle: on the map, it is a circle around a station. */
    record Circle(String name, GeoPlace middle, Length radius) {
    }

    /** The average speeds that fit the measurements of this earthquake best, says the Royal Observatory of Belgium. */
    static final Speed P_WAVE = new Speed(6.6, Speed.Unit.km_s);
    static final Speed S_WAVE = new Speed(3.7, Speed.Unit.km_s);

    /** The speeds in the upper crust of the model IASP91, from 0 to 20 km deep. */
    static final Speed IASP91_P_WAVE = new Speed(5.80, Speed.Unit.km_s);
    static final Speed IASP91_S_WAVE = new Speed(3.36, Speed.Unit.km_s);

    static final Station BENSBERG = new Station("Bensberg", new GeoPlace(50.964, 7.176), seconds(18.21), seconds(28.81));
    static final Station LESSINES = new Station("Lessines", new GeoPlace(50.711, 3.843), seconds(26.72), seconds(45.69));
    static final Station WIBRIN = new Station("Wibrin", new GeoPlace(50.163, 5.724), seconds(21.63), seconds(34.45));
    static final List<Station> STATIONS = List.of(BENSBERG, LESSINES, WIBRIN);

    /** A fourth station, for the extra challenge. */
    static final Station BOCHUM = new Station("Bochum", new GeoPlace(51.4455, 7.2643), seconds(19.02), seconds(31.83));

    /** Where the Royal Observatory of Belgium found the epicenter, with 44 stations, and how deep the focus was. */
    static final GeoPlace EPICENTER = new GeoPlace(51.148, 5.937);
    static final Length DEPTH = new Length(19.0, Length.Unit.km);

    /** The places that the search tries: from the map, the earthquake is somewhere in here. */
    static final double SOUTH = 50.5;
    static final double NORTH = 51.5;
    static final double WEST = 5.0;
    static final double EAST = 7.0;
    static final double STEP = 0.01;

    static final Duration READING_ERROR = seconds(0.5);

    public static void main(String[] args) {
        // Step 1
        System.out.printf("Bensberg: %.2f s between the waves, so %s away%n",
                BENSBERG.sMinusP().getInUnit(Duration.Unit.s), km(distance(BENSBERG)));
        System.out.println("Every second between the waves is " + km(Earthquake.distance(seconds(1), P_WAVE, S_WAVE)));

        // Step 2
        List<Circle> circles = circles(STATIONS, P_WAVE, S_WAVE);
        for (Station station : STATIONS) {
            System.out.printf("%s: %.2f s, %s%n", station.name(), station.sMinusP().getInUnit(Duration.Unit.s),
                    km(distance(station)));
        }

        // Step 3 and 4
        GeoPlace best = bestPlace(circles);
        System.out.println("The best place: " + place(best));
        for (Circle circle : circles) {
            Length miss = miss(best, circle);
            System.out.println("  " + km(miss.abs()) + (miss.lt0() ? " inside" : " outside") + " the circle of "
                    + circle.name());
        }
        System.out.println("From the epicenter of the observatory: " + km(best.distanceTo(EPICENTER)));
        showMap(circles, best);

        // Step 5
        showChart();
        for (Station station : STATIONS) {
            System.out.println(station.name() + ": " + km(station.place().distanceTo(EPICENTER))
                    + " from the epicenter of the observatory, and " + km(distance(station)) + " from our formula");
        }

        // Step 6
        System.out.println("Half a second more is " + km(Earthquake.distance(READING_ERROR, P_WAVE, S_WAVE)) + " more");
        for (Station station : STATIONS) {
            GeoPlace moved = bestPlace(circles(withLaterSWave(station), P_WAVE, S_WAVE));
            System.out.println("Read " + station.name() + " half a second later: " + place(moved) + ", "
                    + km(moved.distanceTo(best)) + " from the best place");
        }

        // Extra challenges
        GeoPlace deep = bestPlace(overTheGround(circles));
        System.out.println("Over the ground: " + place(deep) + ", " + km(deep.distanceTo(EPICENTER))
                + " from the epicenter");
        for (Circle circle : overTheGround(circles)) {
            System.out.println("  " + circle.name() + ": " + km(circle.radius()));
        }
        System.out.println("IASP91: every second is " + km(Earthquake.distance(seconds(1), IASP91_P_WAVE, IASP91_S_WAVE)));
        GeoPlace iasp91 = bestPlace(circles(STATIONS, IASP91_P_WAVE, IASP91_S_WAVE));
        System.out.println("With IASP91: " + place(iasp91) + ", " + km(iasp91.distanceTo(EPICENTER)) + " from the epicenter");
        List<Station> four = new ArrayList<>(STATIONS);
        four.add(BOCHUM);
        GeoPlace withBochum = bestPlace(circles(four, P_WAVE, S_WAVE));
        System.out.println("Bochum: " + km(distance(BOCHUM)) + ". With four stations: " + place(withBochum) + ", "
                + km(withBochum.distanceTo(EPICENTER)) + " from the epicenter");
    }

    static Duration seconds(double seconds) {
        return new Duration(seconds, Duration.Unit.s);
    }

    /** How far the earthquake was from this station, from the time between its two waves. */
    static Length distance(Station station) {
        return Earthquake.distance(station.sMinusP(), P_WAVE, S_WAVE);
    }

    /** A circle around every station, as large as its distance to the earthquake with these speeds. */
    static List<Circle> circles(List<Station> stations, Speed pWave, Speed sWave) {
        List<Circle> circles = new ArrayList<>();
        for (Station station : stations) {
            circles.add(new Circle(station.name(), station.place(),
                    Earthquake.distance(station.sMinusP(), pWave, sWave)));
        }
        return circles;
    }

    /** How far this place is from the edge of the circle: more than 0 outside the circle, and less than 0 inside it. */
    static Length miss(GeoPlace place, Circle circle) {
        return place.distanceTo(circle.middle()).subtract(circle.radius());
    }

    /**
     * How badly this place fits: the miss of each circle squared, all added up. Where the circles meet, that is 0. With the
     * squares, one large miss counts more than a few small ones.
     */
    static Area misses(GeoPlace place, List<Circle> circles) {
        Area misses = Area.ZERO;
        for (Circle circle : circles) {
            misses = misses.add(miss(place, circle).multiply(miss(place, circle)));
        }
        return misses;
    }

    /** Tries every place of the grid, and keeps the one that fits best: with the least misses. */
    static GeoPlace bestPlace(List<Circle> circles) {
        GeoPlace best = null;
        Area leastMisses = null;
        int rows = (int) Math.round((NORTH - SOUTH) / STEP);
        int columns = (int) Math.round((EAST - WEST) / STEP);
        for (int row = 0; row <= rows; row++) {
            for (int column = 0; column <= columns; column++) {
                GeoPlace place = new GeoPlace(SOUTH + row * STEP, WEST + column * STEP);
                Area misses = misses(place, circles);
                if (leastMisses == null || misses.lt(leastMisses)) {
                    best = place;
                    leastMisses = misses;
                }
            }
        }
        return best;
    }

    /** The three stations, but at this one you read the S wave half a second too late. */
    static List<Station> withLaterSWave(Station late) {
        List<Station> stations = new ArrayList<>();
        for (Station station : STATIONS) {
            stations.add(station == late ? station.sWaveLater(READING_ERROR) : station);
        }
        return stations;
    }

    /**
     * The waves came from the focus, deep under the ground. Pythagoras gives the distance over the ground, from the
     * epicenter right above the focus to the station.
     */
    static List<Circle> overTheGround(List<Circle> circles) {
        List<Circle> overTheGround = new ArrayList<>();
        for (Circle circle : circles) {
            // Pythagoras: over the ground² = distance² - depth²
            Area square = circle.radius().multiply(circle.radius()).subtract(DEPTH.multiply(DEPTH));
            overTheGround.add(new Circle(circle.name(), circle.middle(), Length.ofSi(Math.sqrt(square.si))));
        }
        return overTheGround;
    }

    /** The line of the formula, and a dot for every station at its real distance from the epicenter. */
    private static void showChart() {
        SimpleChart chart = new SimpleChart("Where was the earthquake?");
        chart.setXAxis("S-minus-P time", Duration.Unit.s);
        chart.setYAxis("Distance", Length.Unit.km);
        for (int tenth = 0; tenth <= 200; tenth++) {
            Duration time = seconds(tenth / 10.0);
            chart.addPoint("Our formula", time, Earthquake.distance(time, P_WAVE, S_WAVE));
        }
        for (Station station : STATIONS) {
            chart.addPoint(station.name(), station.sMinusP(), station.place().distanceTo(EPICENTER));
        }
        chart.show();
    }

    /** A zone around every station, as large as its circle, and the place that fits best. */
    private static void showMap(List<Circle> circles, GeoPlace best) {
        SimpleMap map = new SimpleMap("Where was the earthquake?");
        for (Circle circle : circles) {
            // A route of one place, twice: the zone around it is a circle
            map.addBuffer(circle.name() + ", " + km(circle.radius()), GeoCorridor.of(circle.middle(), circle.middle()),
                    circle.radius());
        }
        for (Circle circle : circles) {
            map.addPlace(circle.name(), circle.middle());
        }
        map.addPlace("Best place", best);
        for (Circle circle : circles) {
            map.addInfo(circle.name(), String.format("%.0f km", circle.radius().getInUnit(Length.Unit.km)));
        }
        map.addInfo("Best place", place(best));
        map.addInfo("Speeds", "P wave 6.6 km/s, S wave 3.7 km/s");
        map.show();
    }

    static String km(Length length) {
        return String.format("%.1f km", length.getInUnit(Length.Unit.km));
    }

    static String place(GeoPlace place) {
        return String.format("%.2f° N, %.2f° E", place.latitude(), place.longitude());
    }
}
