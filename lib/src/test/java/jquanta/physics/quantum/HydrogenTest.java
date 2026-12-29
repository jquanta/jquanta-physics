package jquanta.physics.quantum;

import org.djunits.quantity.Energy;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HydrogenTest {

    @Test
    public void testRungs() {
        assertEquals(-13.598, Hydrogen.energy(1).getInUnit(Energy.Unit.eV), 0.001);
        // A quarter of it
        assertEquals(-3.3996, Hydrogen.energy(2).getInUnit(Energy.Unit.eV), 0.0001);
        assertThrows(IllegalArgumentException.class, () -> Hydrogen.energy(0));
    }

    @Test
    public void testLines() {
        // Measured in empty space, from the NIST Atomic Spectra Database: H-alpha 656.47 nm, Lyman-alpha 121.57 nm
        assertEquals(656.47, nanometers(3, 2), 0.02);
        assertEquals(486.27, nanometers(4, 2), 0.02);
        assertEquals(121.57, nanometers(2, 1), 0.01);
        assertThrows(IllegalArgumentException.class, () -> Hydrogen.photon(2, 3));
        assertThrows(IllegalArgumentException.class, () -> Hydrogen.photon(2, 2));
    }

    private static double nanometers(int high, int low) {
        return Hydrogen.wavelength(high, low).getInUnit(Length.Unit.nm);
    }
}
