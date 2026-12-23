package jquanta.physics.space;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class SundialTest {

    @Test
    public void testHourLines() {
        // At 52 degrees north, 3 o'clock is 45 degrees after noon: atan(sin 52 * tan 45) = 38.2 degrees
        assertEquals(38.2, line(52, 45), 0.05);
        assertEquals(-38.2, line(52, -45), 0.05);
        assertEquals(0, line(52, 0), 1e-12);
        // At 6 o'clock, the line points to the east or the west, at every latitude
        assertEquals(90, line(52, 90), 1e-9);
        assertEquals(-90, line(30, -90), 1e-9);
    }

    @Test
    public void testPoleAndEquator() {
        // On the North Pole, the dial is like a clock with 24 hours: the line turns just as far as the Sun
        assertEquals(30, line(90, 30), 1e-9);
        assertEquals(-105, line(90, -105), 1e-9);
        // On the equator, the stick lies flat, and all hour lines are the same line
        assertEquals(0, line(0, 60), 1e-9);
    }

    @Test
    public void testBeforeSixInTheMorning() {
        // At 5 o'clock, the Sun is 105 degrees before noon. The line is past the east-west line, on the side of the south
        assertTrue(line(52, -105) < -90);
        assertEquals(-180 - line(52, -75), line(52, -105), 1e-9);
        assertEquals(180 - line(52, 75), line(52, 105), 1e-9);
    }

    @Test
    public void testEquationOfTime() {
        // The table on Wikipedia for the year 2000. The simple formula is good to within a minute
        assertMinutes(-(14 + 15 / 60.0), LocalDate.of(2000, 2, 11));
        assertMinutes(3 + 41 / 60.0, LocalDate.of(2000, 5, 14));
        assertMinutes(-(6 + 30 / 60.0), LocalDate.of(2000, 7, 26));
        assertMinutes(16 + 25 / 60.0, LocalDate.of(2000, 11, 3));
        // And about zero around 15 April, 13 June, 1 September and 25 December
        for (LocalDate zero : new LocalDate[] {LocalDate.of(2027, 4, 15), LocalDate.of(2027, 6, 13), LocalDate.of(2027, 9, 1),
                LocalDate.of(2027, 12, 25)}) {
            assertEquals(0, Sundial.equationOfTime(zero).getInUnit(Duration.Unit.min), 1.5, zero.toString());
        }
    }

    private static double line(double latitude, double hourAngle) {
        return Sundial.hourLineAngle(new Angle(latitude, Angle.Unit.deg), new Angle(hourAngle, Angle.Unit.deg))
                .getInUnit(Angle.Unit.deg);
    }

    private static void assertMinutes(double expected, LocalDate date) {
        assertEquals(expected, Sundial.equationOfTime(date).getInUnit(Duration.Unit.min), 1, date.toString());
    }
}
