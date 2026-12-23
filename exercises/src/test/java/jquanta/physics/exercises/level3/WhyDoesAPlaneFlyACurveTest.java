package jquanta.physics.exercises.level3;

import jquanta.common.maps.GeoCorridor;
import jquanta.physics.earth.Navigation;
import jquanta.physics.earth.Navigation.Place;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.physics.exercises.level3.WhyDoesAPlaneFlyACurve.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhyDoesAPlaneFlyACurveTest {

    private static final Length SHORTEST = greatCircleDistance(AMSTERDAM, VANCOUVER);
    private static final List<Place> GREAT_CIRCLE = greatCircle(AMSTERDAM, VANCOUVER, PIECES);
    private static final List<Place> RHUMB_LINE = rhumbLine(AMSTERDAM, VANCOUVER, PIECES);
    private static final Length STRAIGHT = length(RHUMB_LINE);

    @Test
    public void testGreatCircle() {
        assertKm(7708, SHORTEST);
        assertDegrees(69.3, angleBetween(AMSTERDAM, VANCOUVER));
        assertEquals(onMap(AMSTERDAM).distanceTo(onMap(VANCOUVER)).si, SHORTEST.si, 1);
        assertEquals(Navigation.greatCircleDistance(AMSTERDAM, VANCOUVER).si, SHORTEST.si, 1e-3);
    }

    @Test
    public void testRhumbLine() {
        assertDegrees(267.8, rhumbLineCourse(AMSTERDAM, VANCOUVER));
        assertDegrees(Navigation.rhumbLineCourse(AMSTERDAM, VANCOUVER).getInUnit(Angle.Unit.deg), rhumbLineCourse(AMSTERDAM,
                VANCOUVER));
        assertKm(9004, STRAIGHT);
        assertEquals(Navigation.rhumbLineDistance(AMSTERDAM, VANCOUVER).si, STRAIGHT.si, 100);
        assertKm(1296, STRAIGHT.subtract(SHORTEST));
        assertEquals(16.8, 100 * STRAIGHT.divide(SHORTEST).si - 100, 0.05);
        // The trap: a corridor of two places is a straight line on the map, but its length is the great circle
        assertKm(7708, GeoCorridor.of(onMap(AMSTERDAM), onMap(VANCOUVER)).length());
        assertKm(9004, corridor(RHUMB_LINE).length());
    }

    @Test
    public void testRhumbLineIsStraightOnTheMap() {
        // Every piece has the same course
        for (int i = 1; i < RHUMB_LINE.size(); i += 50) {
            assertEquals(267.8, rhumbLineCourse(RHUMB_LINE.get(i - 1), RHUMB_LINE.get(i)).getInUnit(Angle.Unit.deg), 0.05);
        }
        assertEquals(VANCOUVER.latitude().si, RHUMB_LINE.getLast().latitude().si, 1e-12);
        assertEquals(VANCOUVER.longitude().si, RHUMB_LINE.getLast().longitude().si, 1e-12);
    }

    @Test
    public void testPointsOnTheGreatCircle() {
        int top = highestPoint(GREAT_CIRCLE);
        assertDegrees(70.3, GREAT_CIRCLE.get(top).latitude());
        assertDegrees(-57.8, GREAT_CIRCLE.get(top).longitude());
        assertKm(3654, SHORTEST.scaleBy(top / (double) PIECES));
        assertKm(7708, corridor(GREAT_CIRCLE).length());
        assertEquals(VANCOUVER.latitude().si, GREAT_CIRCLE.getLast().latitude().si, 1e-9);
        assertEquals(VANCOUVER.longitude().si, GREAT_CIRCLE.getLast().longitude().si, 1e-9);
        // The library knows the same points
        Place halfway = Navigation.pointOnGreatCircle(AMSTERDAM, VANCOUVER, 0.5);
        assertEquals(halfway.latitude().si, GREAT_CIRCLE.get(PIECES / 2).latitude().si, 1e-9);
        assertEquals(halfway.longitude().si, GREAT_CIRCLE.get(PIECES / 2).longitude().si, 1e-9);
    }

    @Test
    public void testTableOfLatitudes() {
        double[][] table = {{52.3, 52.3}, {65.1, 51.5}, {70.2, 50.8}, {62.8, 50.0}, {49.2, 49.2}};
        for (int part = 0; part <= 4; part++) {
            assertDegrees(table[part][0], GREAT_CIRCLE.get(part * PIECES / 4).latitude());
            assertDegrees(table[part][1], RHUMB_LINE.get(part * PIECES / 4).latitude());
        }
    }

    @Test
    public void testCourses() {
        assertDegrees(326.6, startCourse(AMSTERDAM, VANCOUVER));
        assertDegrees(211.0, endCourse(AMSTERDAM, VANCOUVER));
        assertDegrees(Navigation.greatCircleStartCourse(AMSTERDAM, VANCOUVER).getInUnit(Angle.Unit.deg),
                startCourse(AMSTERDAM, VANCOUVER));
        assertDegrees(Navigation.greatCircleEndCourse(AMSTERDAM, VANCOUVER).getInUnit(Angle.Unit.deg),
                endCourse(AMSTERDAM, VANCOUVER));
        assertEquals(116, startCourse(AMSTERDAM, VANCOUVER).subtract(endCourse(AMSTERDAM, VANCOUVER)).getInUnit(Angle.Unit.deg), 0.5);
        double[] onTheWay = {326.6, 306.8, 264.9, 227.5, 211.0};
        Angle total = angleBetween(AMSTERDAM, VANCOUVER);
        for (int part = 0; part <= 4; part++) {
            assertDegrees(onTheWay[part], courseOnTheWay(AMSTERDAM, VANCOUVER, total.scaleBy(part / 4.0)));
        }
    }

    @Test
    public void testTimeAndFuel() {
        assertMinutes(8 * 60 + 51, flightTime(SHORTEST));
        assertMinutes(10 * 60 + 20, flightTime(STRAIGHT));
        assertMinutes(60 + 29, flightTime(STRAIGHT.subtract(SHORTEST)));
        assertTonnes(52.5, fuel(SHORTEST));
        assertTonnes(61.3, fuel(STRAIGHT));
        assertTonnes(8.8, fuel(STRAIGHT.subtract(SHORTEST)));
        assertTonnes(27.9, co2(fuel(STRAIGHT.subtract(SHORTEST))));
    }

    @Test
    public void testMap() {
        // Making the map does not need internet, only showing it
        assertNotNull(makeMap(GREAT_CIRCLE, RHUMB_LINE));
        assertNotNull(makeChart(GREAT_CIRCLE, SHORTEST, RHUMB_LINE, STRAIGHT));
    }

    @Test
    public void testExtraChallenges() {
        // The way back
        assertDegrees(31.0, startCourse(VANCOUVER, AMSTERDAM));
        assertDegrees(146.6, endCourse(VANCOUVER, AMSTERDAM));
        assertKm(7708, greatCircleDistance(VANCOUVER, AMSTERDAM));

        // Across the date line, to Tokyo
        assertKm(7559, greatCircleDistance(VANCOUVER, TOKYO));
        assertKm(8065, length(rhumbLine(VANCOUVER, TOKYO, PIECES)));
        assertDegrees(299.4, startCourse(VANCOUVER, TOKYO));
        List<Place> pacific = greatCircle(VANCOUVER, TOKYO, PIECES);
        assertDegrees(55.3, pacific.get(highestPoint(pacific)).latitude());
        assertEquals(263.0, TOKYO.longitude().subtract(VANCOUVER.longitude()).getInUnit(Angle.Unit.deg), 0.05);
        assertTrue(Math.abs(eastShortWay(VANCOUVER, TOKYO).getInUnit(Angle.Unit.deg)) < 180);
        assertEquals(-97.0, eastShortWay(VANCOUVER, TOKYO).getInUnit(Angle.Unit.deg), 0.05);

        // Straight south, along a meridian: both ways are the same
        Place equator = Place.of(0, 4.7650);
        assertKm(5816, greatCircleDistance(AMSTERDAM, equator));
        assertKm(5816, length(rhumbLine(AMSTERDAM, equator, PIECES)));

        // Greenland on the map
        double stretch = stretchOnTheMap(GREAT_CIRCLE.get(highestPoint(GREAT_CIRCLE)));
        assertEquals(2.97, stretch, 0.005);
        assertEquals(8.8, stretch * stretch, 0.05);
        assertEquals(1.56, stretchOnTheMap(Place.of(50, 0)), 0.005);
    }

    private static void assertKm(double km, Length length) {
        assertEquals(km, length.getInUnit(Length.Unit.km), 0.5);
    }

    private static void assertDegrees(double degrees, Angle angle) {
        assertEquals(degrees, angle.getInUnit(Angle.Unit.deg), 0.05);
    }

    private static void assertMinutes(double minutes, Duration duration) {
        assertEquals(minutes, duration.getInUnit(Duration.Unit.min), 0.5);
    }

    private static void assertTonnes(double tonnes, Mass mass) {
        assertEquals(tonnes, mass.getInUnit(Mass.Unit.t), 0.05);
    }
}
