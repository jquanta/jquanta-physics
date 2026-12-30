package jquanta.physics.exercises.level1;

import jquanta.units.Pace;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.HowFastIsAMarathon.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in HowFastIsAMarathon. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class HowFastIsAMarathonTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testSpeed() {
        Speed speed = speed(kilometers(10), new Duration(50, Duration.Unit.min));
        assertNotNull(speed, "speed still returns null");
        assertEquals("5:00 min/km", Pace.text(speed));
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testTime() {
        Duration time = time(kilometers(18), new Speed(12, Speed.Unit.km_h));
        assertNotNull(time, "time still returns null");
        assertEquals("1 h 30 min 0 s", text(time));
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testSecondHalf() {
        Speed even = speed(MARATHON, GOAL);
        Speed second = secondHalf(even, GOAL);
        assertNotNull(second, "secondHalf still returns null");
        assertEquals(even.si, second.si, 1e-9, "If the first half was exactly right, nothing changes");
        assertTrue(secondHalf(even.scaleBy(1.1), GOAL).lt(even), "A fast start, so you can go slower now");
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testPiece() {
        assertNotNull(piece(1), "piece still returns null");
        assertEquals(5000.0 / (14 * 60 + 14), piece(1).si, 1e-9);
        assertEquals(5000.0 / (13 * 60 + 42), piece(8).si, 1e-9);
    }
}
