package jquanta.physics.exercises.level2;

import jquanta.physics.waves.Waves;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level2.TheAmbulance.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class TheAmbulanceTest {

    private static final Frequency BEFORE = Waves.dopplerFrequency(SIREN, AMBULANCE, SOUND);
    private static final Frequency AFTER = Waves.dopplerFrequency(SIREN, AMBULANCE.negate(), SOUND);

    /** The wind carries the sound: it comes faster from one side, and slower from the other. */
    @Test
    public void testStrongWindHardlyMatters() {
        Speed wind = new Speed(36, Speed.Unit.km_h);
        Frequency withTheWind = Waves.dopplerFrequency(SIREN, AMBULANCE, SOUND.add(wind));
        Frequency againstTheWind = Waves.dopplerFrequency(SIREN, AMBULANCE.negate(), SOUND.subtract(wind));

        Assertions.assertEquals(90, speedFrom(withTheWind, againstTheWind).getInUnit(Speed.Unit.km_h), 0.2);
    }

    @Test
    public void testTenDegreesColder() {
        Speed cold = Waves.speedOfSound(new Temperature(5, Temperature.Unit.degC));
        double difference = speedFrom(hertz(818), hertz(716)).subtract(speedFrom(hertz(818), hertz(716), cold))
                .getInUnit(Speed.Unit.km_h);
        Assertions.assertEquals(1.4, difference, 0.1);
    }

    @Test
    public void testPrediction() {
        Assertions.assertEquals(340, SOUND.si, 0.5);
        Assertions.assertEquals(756, BEFORE.si, 0.5);
        Assertions.assertEquals(652, AFTER.si, 0.5);
    }

    @Test
    public void testHalftones() {
        Assertions.assertEquals(12, halftones(hertz(880), hertz(440)), 1e-9);
        Assertions.assertEquals(2.6, halftones(BEFORE, AFTER), 0.05);
    }

    @Test
    public void testSpeedFromTheSound() {
        assertSpeed(90, speedFrom(BEFORE, AFTER));
        assertSpeed(81, speedFrom(hertz(818), hertz(716)));
        assertSpeed(77, speedFrom(hertz(815), hertz(719)));
        assertSpeed(86, speedFrom(hertz(821), hertz(713)));
    }

    @Test
    public void testBuysBallot() {
        Speed train = speedForHigher(1);
        assertSpeed(69, train);
        Assertions.assertEquals(1, halftones(Waves.dopplerFrequency(SIREN, train, SOUND), SIREN), 1e-9);
    }

    @Test
    public void testDrivingPast() {
        Length aside = new Length(10, Length.Unit.m);

        // Right next to you, the ambulance doesn't come closer or go away. The sound needs time to reach you
        Heard beside = heard(Duration.ZERO, aside);
        Assertions.assertEquals(SIREN.si, beside.frequency().si, 1e-9);
        Assertions.assertEquals(29, beside.time().getInUnit(Duration.Unit.ms), 0.5);

        // Far away, it is as if it drives straight at you
        Duration minute = new Duration(1, Duration.Unit.min);
        Assertions.assertEquals(BEFORE.si, heard(minute.negate(), aside).frequency().si, 0.01);
        Assertions.assertEquals(AFTER.si, heard(minute, aside).frequency().si, 0.01);
    }

    @Test
    public void testExtraChallenges() {
        assertSpeed(408, speedFrom(hertz(2), hertz(1)));
        Speed freezing = Waves.speedOfSound(new Temperature(-10, Temperature.Unit.degC));
        assertSpeed(78, speedFrom(hertz(818), hertz(716), freezing));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> Waves.dopplerFrequency(SIREN, new Speed(400, Speed.Unit.m_s), SOUND));
    }

    private static void assertSpeed(double kilometersPerHour, Speed speed) {
        Assertions.assertEquals(kilometersPerHour, speed.getInUnit(Speed.Unit.km_h), 0.5);
    }
}
