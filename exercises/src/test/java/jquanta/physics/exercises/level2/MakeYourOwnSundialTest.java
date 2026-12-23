package jquanta.physics.exercises.level2;

import jquanta.physics.space.Sundial;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level2.MakeYourOwnSundial.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class MakeYourOwnSundialTest {

    @Test
    public void testStick() {
        assertEquals(0, compass(stickDirection()));
        assertEquals(15.8, tipHeight().getInUnit(Length.Unit.cm), 0.05);
        assertEquals(12.3, tipDistance().getInUnit(Length.Unit.cm), 0.05);
    }

    @Test
    public void testSunTurning() {
        assertEquals(15, degreesPerHour(), 1e-9);
        assertDegrees(-45, hourAngle(hours(9)));
        assertDegrees(0, hourAngle(hours(12)));
        assertDegrees(52.5, hourAngle(hours(15.5)));
    }

    @Test
    public void testHourLines() {
        double[] afternoon = {0, 11.9, 24.5, 38.3, 53.8, 71.2, 90};
        for (int i = 0; i < afternoon.length; i++) {
            assertEquals(afternoon[i], line(12 + i), 0.05, "at " + (12 + i));
            assertEquals(-afternoon[i], line(12 - i), 0.05, "at " + (12 - i));
        }
        assertEquals(38, compass(shadowDirection(hours(15))));
        assertEquals(322, compass(shadowDirection(hours(9))));
        assertEquals(270, compass(shadowDirection(hours(6))));
        assertEquals(90, compass(shadowDirection(hours(18))));
    }

    @Test
    public void testChart() {
        assertEquals(11.9, space(12).getInUnit(Angle.Unit.deg), 0.05);
        assertEquals(18.8, space(17).getInUnit(Angle.Unit.deg), 0.05);
        // On the North Pole, the hour lines are 15 degrees apart, like the Sun
        assertDegrees(45, hourLine(degrees(90), hours(15)));
    }

    @Test
    public void testClock() {
        assertEquals(39.5, lateBy(LONGITUDE, TIME_ZONE).getInUnit(Duration.Unit.min), 0.05);
        assertEquals("12:40", clock(clockTime(NOON, false)));
        assertEquals("13:40", clock(clockTime(NOON, true)));
        // The guess at the start
        assertEquals("10:20", clock(sundialTime(NOON, true)));
        assertEquals("15:00", clock(sundialTime(clockTime(hours(15), true), true)));
    }

    @Test
    public void testExtraChallenges() {
        // Groningen
        assertEquals(38.7, hourLine(GRONINGEN_LATITUDE, hours(15)).getInUnit(Angle.Unit.deg), 0.05);
        assertEquals("12:34", clock(NOON.add(lateBy(GRONINGEN_LONGITUDE, TIME_ZONE))));

        // Before 6 in the morning. The Sun rises at 05:18 on 21 June 2027, says timeanddate.com
        assertEquals("03:38", clock(sundialTime(new Duration(5 * 60 + 18, Duration.Unit.min), true)));
        assertEquals(-108.8, line(5), 0.05);
        assertEquals(-126.2, line(4), 0.05);

        // The equation of time. timeanddate.com says 12:53, 13:41 and 12:23
        assertEquals(-14.4, Sundial.equationOfTime(LocalDate.of(2027, 2, 11)).getInUnit(Duration.Unit.min), 0.05);
        assertEquals(16.5, Sundial.equationOfTime(LocalDate.of(2027, 11, 3)).getInUnit(Duration.Unit.min), 0.05);
        assertEquals("12:54", clock(noonByTheClock(LocalDate.of(2027, 2, 11))));
        assertEquals("13:41", clock(noonByTheClock(LocalDate.of(2027, 6, 21))));
        assertEquals("12:23", clock(noonByTheClock(LocalDate.of(2027, 11, 3))));

        // Before 1940: half a minute before 12
        assertEquals(-0.5, lateBy(LONGITUDE, OLD_DUTCH_TIME_ZONE).getInUnit(Duration.Unit.min), 0.05);
    }

    private static double line(double hour) {
        return hourLine(LATITUDE, hours(hour)).getInUnit(Angle.Unit.deg);
    }

    private static void assertDegrees(double expected, Angle angle) {
        assertEquals(expected, angle.getInUnit(Angle.Unit.deg), 1e-9);
    }
}
