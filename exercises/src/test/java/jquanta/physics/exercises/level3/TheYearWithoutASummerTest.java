package jquanta.physics.exercises.level3;

import org.djunits.quantity.Duration;
import org.djunits.quantity.Power;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.physics.exercises.level3.TheYearWithoutASummer.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class TheYearWithoutASummerTest {

    @Test
    public void testHazeOnTheWholeEarth() {
        Power normal = SUNLIGHT.scaleBy(1 - REFLECTS);
        assertEquals(240, normal.si, 0.5);
        assertEquals(0.021, HAZE.divide(normal).si, 0.0005);
        assertEquals(0.309, REFLECTS + HAZE.divide(SUNLIGHT).si, 0.0005);
        assertEquals(15.5, celsius(balance(normal)), 0.05);
        assertEquals(14.0, celsius(balance(normal.subtract(HAZE))), 0.05);
        assertEquals(4.4, HAZE.si / LESS_HEAT_PER_DEGREE, 0.05);
    }

    @Test
    public void testHazeFades() {
        assertEquals(91, thickest().getInUnit(Duration.Unit.day), 0.5);
        assertEquals(5, haze(thickest()).si, 1e-9);
        assertEquals(2.6, haze(years(1)).si, 0.05);
        assertEquals(1.0, haze(years(2)).si, 0.05);
        assertEquals(0.4, haze(years(3)).si, 0.05);
        assertEquals(0.1, haze(years(4)).si, 0.05);
    }

    @Test
    public void testColdest() {
        assertColdest(-3.37, 0.6, ONLY_AIR);
        assertColdest(-0.62, 2.3, WITH_SEA);
        assertColdest(-0.55, 1.9, WITH_DEEP_SEA);
    }

    private static void assertColdest(double degrees, double afterYears, Planet planet) {
        Climate coldest = coldest(simulate(planet));
        assertEquals(degrees, coldest.surface().si, 0.006);
        assertEquals(afterYears, coldest.time().divide(years(1)).si, 0.05);
    }

    @Test
    public void testSummers() {
        List<Climate> path = simulate(WITH_DEEP_SEA);
        double[] expected = {-0.14, -0.51, -0.54, -0.48, -0.39, -0.31};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], summer(path, 1815 + i).si, 0.006);
        }
        assertEquals(-0.10, path.getLast().surface().si, 0.006);
        assertEquals(-0.02, path.getLast().deep().si, 0.001);
    }
}
