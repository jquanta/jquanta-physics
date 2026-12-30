package jquanta.physics.exercises.level3;

import org.djunits.quantity.Angle;
import org.djunits.quantity.AngularVelocity;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Frequency;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.physics.exercises.level3.WhatBrokeTheTacomaNarrowsBridge.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhatBrokeTheTacomaNarrowsBridgeTest {

    @Test
    public void testRhythms() {
        assertEquals(5, period(TWISTS).si, 1e-9);
        assertEquals(1.67, period(WAVES).si, 0.005);
        assertEquals(8.5, heightDifference(degrees(45)).si, 0.05);
        assertEquals(21, kmPerHour(edgeSpeed(degrees(45))), 0.5);
    }

    @Test
    public void testDiesOutWithoutWind() {
        List<Deck> path = follow(new Deck(Duration.ZERO, degrees(10), AngularVelocity.ZERO), noWind(DAMPING), seconds(200));
        assertEquals(110, timeBelow(path, 5).si, 1);
    }

    @Test
    public void testPushes() {
        double[] rhythms = {0.1, 0.15, 0.19, 0.2, 0.21, 0.25, 0.4};
        assertPushes(rhythms, 0.005, 1.3, 2.3, 10.2, 100, 9.7, 1.8, 0.3);
        assertPushes(rhythms, 0.02, 1.3, 2.3, 9.5, 25, 9.0, 1.8, 0.3);
        assertPushes(rhythms, 0.1, 1.3, 2.2, 4.7, 5, 4.3, 1.6, 0.3);
    }

    private static void assertPushes(double[] rhythms, double damping, double... expected) {
        for (int i = 0; i < rhythms.length; i++) {
            assertEquals(expected[i], pushed(new Frequency(rhythms[i], Frequency.Unit.Hz), damping), 0.06);
        }
    }

    @Test
    public void testVorticesHaveTheWrongRhythm() {
        assertEquals(0.87, vortices(WIND).si, 0.005);
        assertEquals(0.06, pushed(vortices(WIND), DAMPING), 0.005);
        assertEquals(16, kmPerHour(windFor(TWISTS)), 0.5);
        assertEquals(47, kmPerHour(windFor(WAVES)), 0.5);
    }

    @Test
    public void testWindThatFeedsTheTwisting() {
        assertEquals(35, kmPerHour(CRITICAL_WIND), 0.5);
        assertWind(20, 0.0021, null, null, 0);
        assertWind(30, 0.0007, null, null, 0.1);
        assertWind(40, -0.0008, 41.4, null, 17);
        assertWind(50, -0.0022, 14.0, null, 29);
        assertWind(68, -0.0048, 6.4, 10.9, 36);
        assertWind(80, -0.0066, 4.7, 7.7, 39);
    }

    private static void assertWind(double wind, double damping, Double ten, Double thirty, double afterAnHour) {
        assertEquals(damping, dampingInWind(kmPerHour(wind), Angle.ZERO), 0.00006);
        List<Deck> path = follow(smallTwist(), inWind(kmPerHour(wind)), seconds(3600));
        assertMinutes(ten, timeAbove(path, 10));
        assertMinutes(thirty, timeAbove(path, 30));
        assertEquals(afterAnHour, path.getLast().swing(), 0.5);
    }

    private static void assertMinutes(Double expected, Duration time) {
        if (expected == null) {
            assertNull(time);
        } else {
            assertEquals(expected, time.getInUnit(Duration.Unit.min), 0.06);
        }
    }

    @Test
    public void testTwistingThatNeverStopsGrowing() {
        List<Deck> path = follow(smallTwist(), inWindThatNeverLetsGo(WIND), seconds(600));
        assertEquals(6, path.get(path.size() / 2).swing(), 0.5);
        assertEquals(38, path.getLast().swing(), 0.5);
    }

    @Test
    public void testStifferBridge() {
        assertEquals(0.93, frequencyFor(kmPerHour(160)).si, 0.005);
        assertEquals(21, Math.pow(frequencyFor(kmPerHour(160)).divide(TWISTS).si, 2), 0.5);
    }

    @Test
    public void testWiderBridge() {
        assertEquals(56, widthFor(kmPerHour(160)).si, 0.5);
        assertEquals(4.6, widthFor(kmPerHour(160)).divide(WIDTH).si, 0.05);
    }

    @Test
    public void testDamper() {
        assertEquals(138, kmPerHour(criticalWind(0.02)), 0.5);
        assertEquals(CRITICAL_WIND.si, criticalWind(DAMPING).si, 1e-9);
    }
}
