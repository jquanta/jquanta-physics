package jquanta.physics.exercises.level1;

import jquanta.physics.matter.Material;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Checks your methods in MysteryMetal. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class MysteryMetalTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testDensity() {
        // 1 kg that pushes the water up by half a liter: twice as heavy as water
        Density density = MysteryMetal.density(new Mass(1, Mass.Unit.kg),
                new Volume(2, Volume.Unit.L), new Volume(2.5, Volume.Unit.L));

        Assertions.assertNotNull(density, "density still returns null");
        Assertions.assertEquals(2000, density.si, 0.001);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testClosestMetal() {
        Assertions.assertEquals(Material.ALUMINIUM, MysteryMetal.closestMetal(new Density(2650, Density.Unit.kg_m3)));
        Assertions.assertEquals(Material.LEAD, MysteryMetal.closestMetal(new Density(11_000, Density.Unit.kg_m3)));

        // Lighter than all of them, and heavier than all of them
        Assertions.assertEquals(Material.ALUMINIUM, MysteryMetal.closestMetal(new Density(1, Density.Unit.kg_m3)));
        Assertions.assertEquals(Material.GOLD, MysteryMetal.closestMetal(new Density(30_000, Density.Unit.kg_m3)));
    }
}
