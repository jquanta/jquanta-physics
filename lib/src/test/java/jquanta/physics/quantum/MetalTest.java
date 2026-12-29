package jquanta.physics.quantum;

import org.djunits.quantity.Energy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MetalTest {

    @Test
    public void testFromEasyToHard() {
        Metal[] metals = Metal.values();
        assertEquals(1.95, metals[0].workFunction().getInUnit(Energy.Unit.eV), 1e-9);
        for (int i = 1; i < metals.length; i++) {
            assertTrue(metals[i].workFunction().gt(metals[i - 1].workFunction()), metals[i].name());
        }
    }
}
