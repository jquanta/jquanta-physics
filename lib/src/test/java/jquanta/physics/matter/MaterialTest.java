package jquanta.physics.matter;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MaterialTest {

    @Test
    public void testUnits() {
        // These throw an exception if the unit is wrong
        assertEquals(1000, Material.WATER.density().si, 1e-9);
        assertEquals(4186, Material.WATER.specificHeat().as(SIQuantity.of(1, "m2/s2K").getDisplayUnit()).si, 1e-9);
    }

    @Test
    public void testUnknownProperty() {
        // Better no answer than a wrong one
        assertThrows(IllegalStateException.class, Material.WATER::expansion);
        assertThrows(IllegalStateException.class, () -> Heat.energyToMelt(new Mass(1, Mass.Unit.kg), Material.OAK));
    }
}
