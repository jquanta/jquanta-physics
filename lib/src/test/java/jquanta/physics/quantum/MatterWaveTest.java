package jquanta.physics.quantum;

import org.djunits.quantity.Energy;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Speed;
import org.junit.jupiter.api.Test;

import static org.djunits.util.Constants.ELECTRONMASS;
import static org.junit.jupiter.api.Assertions.*;

public class MatterWaveTest {

    @Test
    public void testElectron() {
        // Bach and others (2013): 600 eV is a wavelength of 50 pm
        assertEquals(50, picometers(600), 0.1);
        // An electron microscope of 200 keV: 2.51 pm. Without Einstein, it would be 2.74 pm
        assertEquals(2.51, picometers(200_000), 0.005);
    }

    @Test
    public void testSlowThing() {
        // h / (1 kg x 1 m/s)
        assertEquals(6.626e-34, MatterWave.wavelength(new Mass(1, Mass.Unit.kg), new Speed(1, Speed.Unit.m_s)).si, 1e-37);
        assertThrows(IllegalArgumentException.class, () -> MatterWave.wavelength(ELECTRONMASS, Speed.ZERO));
    }

    private static double picometers(double electronvolts) {
        return MatterWave.wavelength(ELECTRONMASS, new Energy(electronvolts, Energy.Unit.eV)).getInUnit(Length.Unit.pm);
    }
}
