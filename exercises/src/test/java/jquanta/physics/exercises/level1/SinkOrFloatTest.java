package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Checks your methods in SinkOrFloat. On this branch, the tests are all switched on.
 */
public class SinkOrFloatTest {

    private static final Density WATER = new Density(1000, Density.Unit.kg_m3);

    @Test
    public void testDensity() {
        // 2 liters of something that weighs 1 kg: half as heavy as water
        Density density = SinkOrFloat.density(new Mass(1, Mass.Unit.kg), new Volume(2, Volume.Unit.L));

        Assertions.assertNotNull(density, "density still returns null");
        Assertions.assertEquals(500, density.si, 0.001);
    }

    @Test
    public void testFloatsIn() {
        Density ice = new Density(917, Density.Unit.kg_m3);
        Density iron = new Density(7870, Density.Unit.kg_m3);

        Assertions.assertTrue(SinkOrFloat.floatsIn(WATER, ice), "ice floats in water");
        Assertions.assertFalse(SinkOrFloat.floatsIn(WATER, iron), "iron sinks in water");
    }
}
