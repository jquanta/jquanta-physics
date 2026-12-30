package jquanta.physics.exercises.level1;

import jquanta.units.MixedUnits;
import jquanta.units.Pace;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static jquanta.physics.exercises.level1.HowFastIsAMarathon.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class HowFastIsAMarathonAnswersTest {

    private static final Speed EVEN = speed(MARATHON, GOAL);

    @Test
    public void testStep1() {
        assertEquals(10.5, EVEN.getInUnit(Speed.Unit.km_h), 0.05);
        assertEquals("5:41 min/km", Pace.text(EVEN));
    }

    @Test
    public void testStep2() {
        List<String> clock = IntStream.rangeClosed(1, 8).mapToObj(i -> text(time(kilometers(5 * i), EVEN))).toList();
        assertEquals(List.of("28 min 26 s", "56 min 53 s", "1 h 25 min 19 s", "1 h 53 min 45 s", "2 h 22 min 12 s",
                "2 h 50 min 38 s", "3 h 19 min 5 s", "3 h 47 min 31 s"), clock);
        assertEquals(21, EVEN.multiply(RECORD).getInUnit(Length.Unit.km), 0.05);
    }

    @Test
    public void testStep3() {
        assertEquals("3 h 59 min 48 s", text(time(MARATHON, Pace.read("5:41 min/km"))));
        assertEquals("4 h 0 min 31 s", text(time(MARATHON, Pace.read("5:42 min/km"))));
        // The guess at the start: about 40 seconds
        assertEquals(40, MARATHON.getInUnit(Length.Unit.km), 5);
        Duration wrong = new Duration(5.41, Duration.Unit.min);
        assertEquals("5 min 25 s", text(wrong));
        assertEquals("3 h 48 min", MixedUnits.text(wrong.scaleBy(42.195), Duration.Unit.h, Duration.Unit.min));
    }

    @Test
    public void testStep4() {
        Speed first = new Speed(12, Speed.Unit.km_h);
        Speed second = secondHalf(first, GOAL);
        assertEquals("5:00 min/km", Pace.text(first));
        assertEquals("6:23 min/km", Pace.text(second));
        assertEquals(9.4, second.getInUnit(Speed.Unit.km_h), 0.05);

        Length half = MARATHON.scaleBy(0.5);
        Speed byTheAverage = EVEN.scaleBy(2).subtract(first);
        assertEquals(9.1, byTheAverage.getInUnit(Speed.Unit.km_h), 0.05);
        assertEquals("4 h 4 min 38 s", text(time(half, first).add(time(half, byTheAverage))));
    }

    @Test
    public void testStep5() {
        List<String> paces = IntStream.rangeClosed(1, 8).mapToObj(i -> Pace.text(piece(i))).toList();
        assertEquals(List.of("2:51 min/km", "2:52 min/km", "2:55 min/km", "2:50 min/km", "2:52 min/km", "2:52 min/km",
                "2:47 min/km", "2:44 min/km"), paces);
        Duration last = RECORD.subtract(MixedUnits.read(CLOCK.getLast(), Duration.class));
        assertEquals("5 min 51 s", text(last));
        assertEquals("2:40 min/km", Pace.text(speed(MARATHON.subtract(kilometers(40)), last)));
        assertEquals(17, time(new Length(100, Length.Unit.m), speed(MARATHON, RECORD)).si, 0.05);
        assertNotNull(chart());
    }

    @Test
    public void testExtraChallenges() {
        assertEquals("9:09 min/mi", Pace.text(EVEN, Length.Unit.mi));
        assertEquals("1:36 min/km", Pace.text(speed(new Length(100, Length.Unit.m), new Duration(9.58, Duration.Unit.s))));
        Duration afterTheWall = time(MARATHON.subtract(kilometers(30)), EVEN).scaleBy(1.4);
        assertEquals("4 h 27 min 45 s", text(time(kilometers(30), EVEN).add(afterTheWall)));
    }
}
