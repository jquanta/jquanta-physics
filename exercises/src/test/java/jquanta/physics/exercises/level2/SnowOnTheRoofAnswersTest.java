package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static jquanta.physics.exercises.level2.SnowOnTheRoof.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class SnowOnTheRoofAnswersTest {

    private static final LocalDate FROZEN = LocalDate.of(2005, 12, 17);

    @Test
    public void testStep1() {
        assertEquals(57, kilos(ROOF.rule()), 0.5);
        row(FRESH, 30, 57);
        row(OLD, 75, 23);
        row(ICE, 270, 6);
    }

    private static void row(Density density, double kilos, double centimeters) {
        assertEquals(kilos, kilos(load(new Length(30, Length.Unit.cm), density)), 0.5);
        assertEquals(centimeters, deepest(ROOF.rule(), density).si * 100, 0.5);
    }

    @Test
    public void testStep2() {
        assertEquals(1302, onWholeRoof(kilos(130)).getInUnit(Mass.Unit.t), 0.5);
    }

    @Test
    public void testStep3() {
        assertEquals(LocalDate.of(2006, 1, 4), firstDay(ROOF.rule()).orElseThrow());
        assertEquals(24, DISASTER.toEpochDay() - LocalDate.of(2006, 1, 4).toEpochDay());
        assertEquals(LocalDate.of(2005, 12, 30), firstDay(ROOF.strength()).orElseThrow());
        assertEquals(31, kilos(ROOF.strength()), 0.5);
    }

    @Test
    public void testStep4() {
        day(LocalDate.of(2005, 12, 31), 36, 154, 55);
        day(LocalDate.of(2006, 1, 4), 38.5, 174, 67);
        day(DISASTER, 32, 198, 63);
        day(LocalDate.of(2006, 2, 16), 43, 228, 98);
        assertEquals(LocalDate.of(2006, 1, 4), deepestDay().date());
        assertEquals(LocalDate.of(2006, 2, 16), heaviestDay().date());
    }

    private static void day(LocalDate date, double centimeters, double density, double kilos) {
        assertEquals(centimeters, SnowOnTheRoof.day(date).depth().si * 100, 0.5);
        assertEquals(density, SnowOnTheRoof.day(date).density().si, 0.5);
        assertEquals(kilos, kilos(load(SnowOnTheRoof.day(date))), 0.5);
    }

    @Test
    public void testStep5() {
        assertEquals(122, kilos(nothingLeaves(FROZEN, DISASTER)), 0.5);
        assertEquals(77, kilos(nothingLeaves(LocalDate.of(2005, 12, 27), DISASTER)), 0.5);
        assertNotNull(winterChart());
    }

    @Test
    public void testStep6() {
        plan(57, 2, 65);
        plan(50, 2, 53);
        assertTrue(kilos(heaviest(clear(FROZEN, DISASTER, kilos(50)))) < kilos(ROOF.rule()), "Always below the rule");
        plan(30, 4, 41);
        plan(20, 8, 31);
        // In one day, 12.6 kilograms can come
        assertEquals(12.6, between(FROZEN, DISASTER).stream().mapToDouble(day -> day.fell().si * 1000).max().orElseThrow(), 0.05);
    }

    private static void plan(double limit, int times, double heaviest) {
        List<RoofDay> roof = clear(FROZEN, DISASTER, kilos(limit));
        assertEquals(43, roof.size());
        assertEquals(times, times(roof));
        assertEquals(heaviest, kilos(heaviest(roof)), 0.5);
        // What fell is either gone, or still there. The layer that stays behind is counted only once
        assertEquals(kilos(nothingLeaves(FROZEN, DISASTER)), kilos(cleared(roof)) + kilos(roof.getLast().load()), 1e-6);
    }

    @Test
    public void testStep7() {
        assertEquals(0.47, 3.16 / 6.70, 0.005);
        assertEquals(0.52, 3.50 / 6.70, 0.005);
        assertEquals(0.54, ROOF.strength().divide(ROOF.rule()).si, 0.005);
    }

    /** On the day after the disaster, people measured 77 kilograms on the ground. */
    @Test
    public void testHowSure() {
        assertEquals(62, kilos(load(SnowOnTheRoof.day(DISASTER.plusDays(1)))), 0.5);
    }

    @Test
    public void testExtraChallenges() {
        Pressure snow = load(new Length(30, Length.Unit.cm), OLD);
        assertEquals(95, kilos(snow.add(load(new Length(20, Length.Unit.mm), WATER))), 1e-6);
        assertEquals(170, kilos(nothingLeaves(FROZEN, LocalDate.of(2006, 2, 28))), 0.5);
    }
}
