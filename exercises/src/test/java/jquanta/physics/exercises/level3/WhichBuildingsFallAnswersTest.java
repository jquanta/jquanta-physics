package jquanta.physics.exercises.level3;

import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static jquanta.physics.exercises.level3.WhichBuildingsFall.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WhichBuildingsFallAnswersTest {

    private static double percent(Building building, Quake quake) {
        return 100 * felt(building, quake).si / 9.80665;
    }

    @Test
    public void testSteps2And3() {
        int[] floors = {3, 10, 15, 20, 25, 44};
        double[] leans = {0.2, 3.5, 14, 99, 37, 15};
        double[] feels = {10, 14, 25, 99, 24, 3};
        for (int i = 0; i < floors.length; i++) {
            assertEquals(leans[i], 100 * furthest(building(floors[i]), LAKE, NEVER_CRACKS).si, 0.5);
            assertEquals(feels[i], percent(building(floors[i]), LAKE), 0.5);
        }
        int worst = IntStream.rangeClosed(1, 45).boxed().max((a, b) -> Double.compare(percent(building(a), LAKE), percent(building(b), LAKE))).orElseThrow();
        assertEquals(20, worst);
        assertNotNull(feltChart());
    }

    @Test
    public void testStep4() {
        int[] floors = {3, 8, 9, 12, 16, 20, 25, 44};
        double[] weak = {0.8, 1.0, 16, 10, 5.5, 3.1, 1.6, 0.3};
        for (int i = 0; i < floors.length; i++) {
            assertEquals(weak[i], damage(building(floors[i]), LAKE, STRENGTH), i == 2 || i == 3 ? 0.5 : 0.051);
        }
        for (int i = 1; i <= 45; i++) {
            assertEquals(i >= 9 && i <= 16, damage(building(i), LAKE, STRENGTH) > 5, "With floors: " + i);
            assertEquals(i >= 13 && i <= 15, damage(building(i), LAKE, STRONGER) > 4.9, "With floors: " + i);
        }
        assertNotNull(damageChart());
    }

    @Test
    public void testStep5() {
        assertEquals(115, percent(HOSPITAL, HARD_GROUND), 0.5);
        assertEquals(15, percent(ON_RUBBER, HARD_GROUND), 0.5);
        assertEquals(12, percent(HOSPITAL, LAKE), 0.5);
        assertEquals(17, percent(ON_RUBBER, LAKE), 0.5);
        assertTrue(percent(HOSPITAL, LAKE) < 12.2);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(50, percent(new Building(seconds(2), 0.10), LAKE), 0.5);
        Quake shorter = new Quake(g(0.10), seconds(2), seconds(10), seconds(5), seconds(15));
        assertEquals(72, percent(building(20), shorter), 0.5);
        assertEquals(4, percent(new Building(seconds(4), 0.12), LAKE), 0.5);
    }
}
