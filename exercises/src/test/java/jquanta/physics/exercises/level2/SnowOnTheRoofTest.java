package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static jquanta.physics.exercises.level2.SnowOnTheRoof.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in SnowOnTheRoof.
 */
public class SnowOnTheRoofTest {

    private static final LocalDate DAY = LocalDate.of(2006, 1, 3);

    @Test
    public void testLoad() {
        // One meter of water: 1000 kilograms
        check(1000, load(new Length(1, Length.Unit.m), WATER), "load");
    }

    @Test
    public void testDeepest() {
        Length deepest = deepest(kilos(50), FRESH);
        assertNotNull(deepest, "deepest still returns null");
        assertEquals(0.5, deepest.si, 1e-9);
    }

    @Test
    public void testOnWholeRoof() {
        Mass mass = onWholeRoof(kilos(1));
        assertNotNull(mass, "onWholeRoof still returns null");
        assertEquals(10_016, mass.si, 1);
    }

    @Test
    public void testLoadOfADay() {
        // 29.2 cm of 173 kilograms for every cubic meter
        check(50.5, load(day(DAY)), "load");
    }

    @Test
    public void testFirstDay() {
        assertEquals(Optional.of(LocalDate.of(2006, 2, 8)), firstDay(kilos(75)));
        assertEquals(Optional.empty(), firstDay(kilos(1000)));
    }

    @Test
    public void testNothingLeaves() {
        // On 2 and 3 January, 4.8 and 8.5 millimeters fell
        check(13.3, nothingLeaves(DAY.minusDays(1), DAY), "nothingLeaves");
    }

    @Test
    public void testClear() {
        List<RoofDay> roof = clear(DAY.minusDays(1), DAY.plusDays(1), kilos(13));
        assertNotNull(roof, "clear still returns null");
        assertEquals(3, roof.size());
        check(4.8, roof.get(0).load(), "clear");
        // 13.3 is too heavy, so 10 stays behind
        check(3.3, roof.get(1).cleared(), "clear");
        check(10, roof.get(1).load(), "clear");
    }

    private static void check(double kilos, Pressure load, String method) {
        assertNotNull(load, method + " still returns null");
        assertEquals(kilos, kilos(load), 0.05);
    }
}
