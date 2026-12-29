package jquanta.physics.exercises.level3;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level3.WhenIsSteelTired.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhenIsSteelTired.
 */
public class WhenIsSteelTiredTest {

    @Test
    public void testWavesInAYear() {
        assertEquals(5_259_600, wavesInAYear(), 1);
    }

    @Test
    public void testTimes() {
        assertEquals(1_458_814, times(megapascals(100)), 10);
        assertEquals(1.26e9, times(megapascals(20)), 0.01e9);
    }

    @Test
    public void testStress() {
        assertNotNull(stress(meters(1), OURS), "stress still returns null");
        assertEquals(14.4, stress(meters(1), OURS).si / 1e6, 0.1);
        // A very stiff turbine doesn't swing
        assertEquals(4.8 * 1.3, stress(meters(1), hertz(100)).si / 1e6, 0.01);
    }

    @Test
    public void testWaves() {
        assertEquals(wavesInAYear(), waves(meters(0), meters(100)), 1);
        assertEquals(1_075_000, waves(meters(1), meters(2)), 1000);
    }

    @Test
    public void testDamage() {
        assertEquals(0.0064, damage(meters(3), meters(4), OURS), 0.0001);
    }

    @Test
    public void testLife() {
        assertEquals(48, life(OURS), 1);
    }

    @Test
    public void testLifeWithAWeakPlace() {
        assertEquals(life(OURS), life(OURS, 1), 1e-6);
        assertEquals(4.1, life(OURS, 2), 0.1);
    }
}
