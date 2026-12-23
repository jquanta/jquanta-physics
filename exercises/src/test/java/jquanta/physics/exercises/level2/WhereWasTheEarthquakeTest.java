package jquanta.physics.exercises.level2;

import jquanta.common.maps.GeoPlace;
import jquanta.physics.earth.Earthquake;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level2.WhereWasTheEarthquake.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhereWasTheEarthquakeTest {

    private static final List<Circle> CIRCLES = circles(STATIONS, P_WAVE, S_WAVE);
    private static final GeoPlace BEST = bestPlace(CIRCLES);

    @Test
    public void testBensberg() {
        assertEquals(10.60, BENSBERG.sMinusP().getInUnit(Duration.Unit.s), 1e-9);
        assertKm(89.3, distance(BENSBERG));
        assertKm(8.4, Earthquake.distance(seconds(1), P_WAVE, S_WAVE));
    }

    @Test
    public void testThreeDistances() {
        assertEquals(18.97, LESSINES.sMinusP().getInUnit(Duration.Unit.s), 1e-9);
        assertEquals(12.82, WIBRIN.sMinusP().getInUnit(Duration.Unit.s), 1e-9);
        assertKm(159.7, distance(LESSINES));
        assertKm(108.0, distance(WIBRIN));
        assertEquals(3, CIRCLES.size());
        assertKm(89.3, CIRCLES.get(0).radius());
    }

    @Test
    public void testBestPlace() {
        assertPlace(51.14, 5.97, BEST);
        assertKm(-2.7, miss(BEST, CIRCLES.get(0)));
        assertKm(-3.2, miss(BEST, CIRCLES.get(1)));
        assertKm(2.1, miss(BEST, CIRCLES.get(2)));
        assertKm(2.5, BEST.distanceTo(EPICENTER));
        // The grid has 101 x 201 places
        assertEquals(20_301, (Math.round((NORTH - SOUTH) / STEP) + 1) * (Math.round((EAST - WEST) / STEP) + 1));
    }

    @Test
    public void testMisses() {
        // On the edge of a circle, the miss is 0
        Circle circle = new Circle("Test", EPICENTER, BENSBERG.place().distanceTo(EPICENTER));
        assertEquals(0, miss(BENSBERG.place(), circle).si, 1e-6);
        // Inside counts as much as outside
        Length tenKm = new Length(10, Length.Unit.km);
        Length away = BENSBERG.place().distanceTo(EPICENTER);
        Circle smaller = new Circle("Smaller", EPICENTER, away.subtract(tenKm));
        Circle larger = new Circle("Larger", EPICENTER, away.add(tenKm));
        assertEquals(100, misses(BENSBERG.place(), List.of(smaller)).getInUnit(Area.Unit.km2), 1e-6);
        assertEquals(100, misses(BENSBERG.place(), List.of(larger)).getInUnit(Area.Unit.km2), 1e-6);
    }

    @Test
    public void testChart() {
        assertKm(89.0, BENSBERG.place().distanceTo(EPICENTER));
        assertKm(154.6, LESSINES.place().distanceTo(EPICENTER));
        assertKm(110.6, WIBRIN.place().distanceTo(EPICENTER));
    }

    @Test
    public void testHalfASecond() {
        assertKm(4.2, Earthquake.distance(READING_ERROR, P_WAVE, S_WAVE));
        assertMoved(51.15, 5.94, 2.4, BENSBERG);
        assertMoved(51.14, 6.00, 2.1, LESSINES);
        assertMoved(51.17, 5.97, 3.3, WIBRIN);
    }

    @Test
    public void testDepth() {
        List<Circle> overTheGround = overTheGround(CIRCLES);
        assertKm(87.2, overTheGround.get(0).radius());
        assertKm(158.6, overTheGround.get(1).radius());
        assertKm(106.3, overTheGround.get(2).radius());
        GeoPlace deep = bestPlace(overTheGround);
        assertPlace(51.11, 5.98, deep);
        assertKm(5.2, deep.distanceTo(EPICENTER));
    }

    @Test
    public void testIasp91() {
        assertKm(8.0, Earthquake.distance(seconds(1), IASP91_P_WAVE, IASP91_S_WAVE));
        // The circles get 5% smaller
        double smaller = 1 - Earthquake.distance(seconds(1), IASP91_P_WAVE, IASP91_S_WAVE)
                .divide(Earthquake.distance(seconds(1), P_WAVE, S_WAVE)).si;
        assertEquals(0.05, smaller, 0.005);
        GeoPlace iasp91 = bestPlace(circles(STATIONS, IASP91_P_WAVE, IASP91_S_WAVE));
        assertPlace(51.07, 5.95, iasp91);
        assertKm(8.7, iasp91.distanceTo(EPICENTER));
    }

    @Test
    public void testBochum() {
        assertEquals(12.81, BOCHUM.sMinusP().getInUnit(Duration.Unit.s), 1e-9);
        assertKm(107.9, distance(BOCHUM));
        assertEquals(98, BOCHUM.place().distanceTo(EPICENTER).getInUnit(Length.Unit.km), 0.5);
        List<Station> four = new ArrayList<>(STATIONS);
        four.add(BOCHUM);
        GeoPlace withBochum = bestPlace(circles(four, P_WAVE, S_WAVE));
        assertPlace(51.12, 5.92, withBochum);
        assertKm(3.3, withBochum.distanceTo(EPICENTER));
    }

    private static void assertMoved(double latitude, double longitude, double km, Station late) {
        GeoPlace moved = bestPlace(circles(withLaterSWave(late), P_WAVE, S_WAVE));
        assertPlace(latitude, longitude, moved);
        assertKm(km, moved.distanceTo(BEST));
    }

    private static void assertPlace(double latitude, double longitude, GeoPlace place) {
        assertEquals(latitude, place.latitude(), 0.005);
        assertEquals(longitude, place.longitude(), 0.005);
    }

    private static void assertKm(double expected, Length length) {
        assertEquals(expected, length.getInUnit(Length.Unit.km), 0.05);
    }
}
