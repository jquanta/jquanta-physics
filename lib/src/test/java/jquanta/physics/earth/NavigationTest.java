package jquanta.physics.earth;

import jquanta.physics.earth.Navigation.Place;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NavigationTest {

    // The worked example of https://en.wikipedia.org/wiki/Great-circle_navigation, on a ball with R = 6371 km
    private static final Place VALPARAISO = Place.of(-33, -71.6);
    private static final Place SHANGHAI = Place.of(31.4, 121.8);

    @Test
    public void testGreatCircleOfTheWikipediaExample() {
        assertEquals(18743, Navigation.greatCircleDistance(VALPARAISO, SHANGHAI).getInUnit(Length.Unit.km), 0.5);
        // Wikipedia gives -94.41 and -78.42 degrees: that is 265.59 and 281.58 on a compass
        assertEquals(360 - 94.41, degrees(Navigation.greatCircleStartCourse(VALPARAISO, SHANGHAI)), 0.005);
        assertEquals(360 - 78.42, degrees(Navigation.greatCircleEndCourse(VALPARAISO, SHANGHAI)), 0.005);
        // And the point halfway, at -6.81 and -159.18 degrees
        Place halfway = Navigation.pointOnGreatCircle(VALPARAISO, SHANGHAI, 0.5);
        assertEquals(-6.81, degrees(halfway.latitude()), 0.005);
        assertEquals(-159.18, degrees(halfway.longitude()), 0.005);
    }

    @Test
    public void testCoursesOfTheMovableTypeExample() {
        // https://www.movable-type.co.uk/scripts/latlong.html: from 35N,45E (about Baghdad) to 35N,135E (about Osaka), you start
        // at 60 degrees and end at 120 degrees, and halfway you are at about 45N,90E
        Place baghdad = Place.of(35, 45);
        Place osaka = Place.of(35, 135);
        assertEquals(60, degrees(Navigation.greatCircleStartCourse(baghdad, osaka)), 0.5);
        assertEquals(120, degrees(Navigation.greatCircleEndCourse(baghdad, osaka)), 0.5);
        Place halfway = Navigation.pointOnGreatCircle(baghdad, osaka, 0.5);
        assertEquals(45, degrees(halfway.latitude()), 0.5);
        assertEquals(90, degrees(halfway.longitude()), 1e-9);
    }

    @Test
    public void testRhumbLinesOfTheMovableTypeExample() {
        // The same page: from London to New York, the rhumb line is about 4% longer, and from New York to Beijing about 30%
        Place london = Place.of(51.5, -0.13);
        Place newYork = Place.of(40.71, -74.01);
        Place beijing = Place.of(39.9, 116.4);
        assertEquals(1.04, longer(london, newYork), 0.005);
        assertEquals(1.30, longer(newYork, beijing), 0.01);
    }

    @Test
    public void testRhumbLineAlongTheEquatorAndAMeridian() {
        // There, the rhumb line is a great circle as well
        Place a = Place.of(0, 10);
        Place b = Place.of(0, 40);
        assertEquals(Navigation.greatCircleDistance(a, b).si, Navigation.rhumbLineDistance(a, b).si, 1e-6);
        assertEquals(90, degrees(Navigation.rhumbLineCourse(a, b)), 1e-9);
        Place c = Place.of(-20, 5);
        Place d = Place.of(60, 5);
        assertEquals(Navigation.greatCircleDistance(c, d).si, Navigation.rhumbLineDistance(c, d).si, 1e-6);
        assertEquals(0, degrees(Navigation.rhumbLineCourse(c, d)), 1e-9);
        assertEquals(180, degrees(Navigation.rhumbLineCourse(d, c)), 1e-9);
        // 80 degrees of latitude is 80/360 of the way around the Earth
        assertEquals(2 * Math.PI * 6371.0088 * 80 / 360, Navigation.rhumbLineDistance(c, d).getInUnit(Length.Unit.km), 1e-6);
    }

    @Test
    public void testRhumbLineAlongAParallel() {
        // Straight west on 60 degrees north: the circle of that latitude is half as long as the equator
        Place a = Place.of(60, 20);
        Place b = Place.of(60, -40);
        double sixtyDegreesOfEquator = 2 * Math.PI * Navigation.EARTH_RADIUS.si / 6;
        assertEquals(sixtyDegreesOfEquator / 2, Navigation.rhumbLineDistance(a, b).si, 1e-3);
        assertEquals(270, degrees(Navigation.rhumbLineCourse(a, b)), 1e-9);
        // The great circle is shorter, and starts more to the north
        assertTrue(Navigation.greatCircleDistance(a, b).lt(Navigation.rhumbLineDistance(a, b)));
        assertTrue(degrees(Navigation.greatCircleStartCourse(a, b)) > 270);
    }

    @Test
    public void testShortWayAcrossTheDateLine() {
        Place west = Place.of(10, 170);
        Place east = Place.of(10, -170);
        assertEquals(Navigation.rhumbLineDistance(east, west).si, Navigation.rhumbLineDistance(west, east).si, 1e-6);
        assertEquals(90, degrees(Navigation.rhumbLineCourse(west, east)), 1e-9);
        assertTrue(Navigation.rhumbLineDistance(west, east).lt(new Length(2500, Length.Unit.km)));
        assertEquals(180, Math.abs(degrees(Navigation.pointOnGreatCircle(west, east, 0.5).longitude())), 1e-9);
    }

    @Test
    public void testEndsOfTheGreatCircle() {
        Place start = Navigation.pointOnGreatCircle(VALPARAISO, SHANGHAI, 0);
        Place end = Navigation.pointOnGreatCircle(VALPARAISO, SHANGHAI, 1);
        assertEquals(-33, degrees(start.latitude()), 1e-9);
        assertEquals(-71.6, degrees(start.longitude()), 1e-9);
        assertEquals(31.4, degrees(end.latitude()), 1e-9);
        assertEquals(121.8, degrees(end.longitude()), 1e-9);
    }

    @Test
    public void testWrongPlaces() {
        assertThrows(IllegalArgumentException.class, () -> Place.of(91, 0));
        assertThrows(IllegalArgumentException.class, () -> Place.of(0, -181));
        assertThrows(IllegalArgumentException.class, () -> Navigation.rhumbLineDistance(Place.of(90, 0), Place.of(50, 0)));
        assertThrows(IllegalArgumentException.class, () -> Navigation.rhumbLineCourse(Place.of(10, 0), Place.of(-90, 0)));
        assertThrows(IllegalArgumentException.class, () -> Navigation.pointOnGreatCircle(Place.of(0, 0), Place.of(0, 180), 0.5));
        assertThrows(IllegalArgumentException.class, () -> Navigation.pointOnGreatCircle(Place.of(1, 1), Place.of(1, 1), 0.5));
    }

    @Test
    public void testSamePlaceHasNoCourse() {
        Place utrecht = Place.of(52.09, 5.12);
        assertEquals(0, Navigation.greatCircleDistance(utrecht, utrecht).si, 1e-9);
        assertThrows(IllegalArgumentException.class, () -> Navigation.greatCircleStartCourse(utrecht, utrecht));
        assertThrows(IllegalArgumentException.class, () -> Navigation.greatCircleEndCourse(utrecht, utrecht));
        assertThrows(IllegalArgumentException.class, () -> Navigation.rhumbLineDistance(utrecht, utrecht));
        assertThrows(IllegalArgumentException.class, () -> Navigation.rhumbLineCourse(utrecht, utrecht));
    }

    private static double longer(Place from, Place to) {
        return Navigation.rhumbLineDistance(from, to).divide(Navigation.greatCircleDistance(from, to)).si;
    }

    private static double degrees(Angle angle) {
        return angle.getInUnit(Angle.Unit.deg);
    }
}
