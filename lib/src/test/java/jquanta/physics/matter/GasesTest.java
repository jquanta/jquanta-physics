package jquanta.physics.matter;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GasesTest {

    private static final Pressure ATMOSPHERE = new Pressure(1, Pressure.Unit.atm);
    private static final Temperature FREEZING = new Temperature(0, Temperature.Unit.degC);
    private static final AmountOfSubstance ONE_MOLE = new AmountOfSubstance(1, AmountOfSubstance.Unit.mol);

    @Test
    public void testOneMole() {
        // A well-known fact: one mole of any gas fills 22.414 liters, at 0 degrees Celsius and 1 atmosphere
        Volume volume = Gases.volume(ONE_MOLE, ATMOSPHERE, FREEZING);

        assertEquals(22.414, volume.getInUnit(Volume.Unit.L), 0.001);
        assertEquals(1, Gases.pressure(ONE_MOLE, volume, FREEZING).getInUnit(Pressure.Unit.atm), 1e-9);
        assertEquals(1, Gases.amount(ATMOSPHERE, volume, FREEZING).si, 1e-9);
    }

    @Test
    public void testPressureAfterWarming() {
        // 273.15 degrees warmer is twice as far from absolute zero, so twice the pressure
        Temperature hot = new Temperature(273.15, Temperature.Unit.degC);
        assertEquals(2, Gases.pressureAfterWarming(ATMOSPHERE, FREEZING, hot).getInUnit(Pressure.Unit.atm), 1e-9);
    }

    @Test
    public void testVolumeAfterSqueezing() {
        // Twice the pressure, half the volume
        Volume lungs = new Volume(6, Volume.Unit.L);
        assertEquals(3, Gases.volumeAfterSqueezing(lungs, ATMOSPHERE, ATMOSPHERE.scaleBy(2)).getInUnit(Volume.Unit.L), 1e-9);
    }
}
