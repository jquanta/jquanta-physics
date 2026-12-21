package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Checks your methods in SinkOrFloat. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class SinkOrFloatTest {

    private static final Density WATER = new Density(1000, Density.Unit.kg_m3);

    @Disabled("Step 1: remove this line")
    @Test
    public void testDensity() {
        // 2 liters of something that weighs 1 kg: half as heavy as water
        Density density = SinkOrFloat.density(new Mass(1, Mass.Unit.kg), new Volume(2, Volume.Unit.L));

        Assertions.assertNotNull(density, "density still returns null");
        Assertions.assertEquals(500, density.si, 0.001);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testFloatsIn() {
        Density ice = new Density(917, Density.Unit.kg_m3);
        Density iron = new Density(7870, Density.Unit.kg_m3);

        Assertions.assertTrue(SinkOrFloat.floatsIn(WATER, ice), "ice floats in water");
        Assertions.assertFalse(SinkOrFloat.floatsIn(WATER, iron), "iron sinks in water");
    }
}
