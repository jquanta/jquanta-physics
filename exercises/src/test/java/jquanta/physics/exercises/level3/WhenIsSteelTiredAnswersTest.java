package jquanta.physics.exercises.level3;

import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level3.WhenIsSteelTired.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WhenIsSteelTiredAnswersTest {

    @Test
    public void testStep1() {
        assertEquals(5.3, wavesInAYear() / 1e6, 0.05);
        assertEquals(131, 25 * wavesInAYear() / 1e6, 0.6);
    }

    @Test
    public void testStep2() {
        assertEquals(180_000, times(megapascals(200)), 5000);
        assertEquals(1.5, times(megapascals(100)) / 1e6, 0.05);
        assertEquals(13, times(megapascals(50)) / 1e6, 0.5);
        assertEquals(1300, times(megapascals(20)) / 1e6, 50);
        assertEquals(32, times(megapascals(20)) / times(megapascals(40)), 1e-6);
        assertNotNull(timesChart());
    }

    @Test
    public void testStep3() {
        int[] heights = {1, 2, 5, 10};
        int[] stresses = {14, 29, 72, 144};
        for (int i = 0; i < heights.length; i++) {
            assertEquals(stresses[i], stress(meters(heights[i]), OURS).si / 1e6, 0.5);
        }
        assertEquals(2.3, stress(meters(1), OURS).si / 1e6 / 4.8 / 1.3, 0.05);
    }

    @Test
    public void testStep4() {
        int[] from = {0, 1, 3, 5, 8};
        double[] waves = {3_750_000, 1_080_000, 88_000, 7200, 170};
        double[] part = {0.006, 0.13, 0.64, 0.24, 0.02};
        for (int i = 0; i < from.length; i++) {
            assertEquals(waves[i], waves(meters(from[i]), meters(from[i] + 1)), 0.01 * waves[i]);
            assertEquals(part[i], 100 * damage(meters(from[i]), meters(from[i] + 1), OURS), i == 0 ? 0.0005 : 0.005);
        }
        assertEquals(48, life(OURS), 0.5);
    }

    @Test
    public void testStep5() {
        assertEquals(15, life(hertz(0.20)), 0.5);
        assertEquals(103, life(hertz(0.24)), 0.5);
        assertTrue(life(hertz(0.17)) < 0.5);
        assertTrue(life(hertz(0.20)) < 25 && life(hertz(0.21)) > 25);
        assertNotNull(lifeChart());
    }

    @Test
    public void testStep6() {
        assertEquals(4, life(OURS, 2), 0.2);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(70, life(OURS, 1 / 1.1), 0.5);
        assertEquals(178, life(hertz(0.26)), 0.5);
    }
}
