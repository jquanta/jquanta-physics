package jquanta.physics.waves;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WavesTest {

    private static final Speed SOUND = new Speed(340, Speed.Unit.m_s);

    @Test
    public void testWave() {
        Frequency frequency = new Frequency(170, Frequency.Unit.Hz);
        Length wavelength = new Length(2, Length.Unit.m);

        assertEquals(2, Waves.wavelength(SOUND, frequency).si, 1e-9);
        assertEquals(170, Waves.frequency(SOUND, wavelength).si, 1e-9);
        assertEquals(340, Waves.speed(frequency, wavelength).si, 1e-9);
    }

    @Test
    public void testSpeedOfSound() {
        // OpenStax, University Physics volume 1: 331 m/s at 0 degrees Celsius, and 343 m/s at 20 degrees
        assertEquals(331, Waves.speedOfSound(new Temperature(0, Temperature.Unit.degC)).si, 1e-9);
        assertEquals(343, Waves.speedOfSound(new Temperature(20, Temperature.Unit.degC)).si, 0.5);
        assertEquals(343, Waves.speedOfSound(Temperature.of(68, "degF")).si, 0.5);
    }

    @Test
    public void testEcho() {
        assertEquals(340, Waves.echoDistance(SOUND, new Duration(2, Duration.Unit.s)).si, 1e-9);
    }

    @Test
    public void testDoppler() {
        // At a tenth of the speed of sound: 900 / 0.9 when it approaches, and 900 / 1.1 when it drives away
        Frequency siren = new Frequency(900, Frequency.Unit.Hz);
        Speed ambulance = new Speed(34, Speed.Unit.m_s);

        assertEquals(1000, Waves.dopplerFrequency(siren, ambulance, SOUND).si, 1e-9);
        assertEquals(818.18, Waves.dopplerFrequency(siren, ambulance.scaleBy(-1), SOUND).si, 0.005);
        assertThrows(IllegalArgumentException.class, () -> Waves.dopplerFrequency(siren, SOUND, SOUND));
    }
}
