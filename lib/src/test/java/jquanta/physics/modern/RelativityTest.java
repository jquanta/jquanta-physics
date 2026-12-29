package jquanta.physics.modern;

import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.djunits.util.Constants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RelativityTest {

    // At these speeds, the calculation has round answers: 0.6^2 + 0.8^2 = 1
    private static final Speed SIXTY_PERCENT = Constants.LIGHTSPEED.scaleBy(0.6);
    private static final Speed EIGHTY_PERCENT = Constants.LIGHTSPEED.scaleBy(0.8);

    @Test
    public void testLorentzFactor() {
        assertEquals(1, Relativity.lorentzFactor(Speed.ZERO), 1e-12);
        assertEquals(1.25, Relativity.lorentzFactor(SIXTY_PERCENT), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> Relativity.lorentzFactor(Constants.LIGHTSPEED));
    }

    @Test
    public void testTimeAndLength() {
        assertEquals(5, Relativity.timeOnEarth(new Duration(3, Duration.Unit.h), EIGHTY_PERCENT).getInUnit(Duration.Unit.h), 1e-9);
        assertEquals(60, Relativity.lengthInFlight(new Length(100, Length.Unit.m), EIGHTY_PERCENT).si, 1e-9);
    }

    @Test
    public void testClockInGravity() {
        // Far away from everything, gravity does nothing. At 4/3 of the radius of a black hole, a clock ticks at half speed
        Mass sun = SolarSystem.SUN.mass();
        assertEquals(1, Relativity.clockInGravity(sun, new Length(1e6, Length.Unit.ly)), 1e-12);
        assertEquals(0.5, Relativity.clockInGravity(sun, Relativity.blackHoleRadius(sun).scaleBy(4 / 3.0)), 1e-9);
        assertThrows(IllegalArgumentException.class,
                () -> Relativity.clockInGravity(sun, Relativity.blackHoleRadius(sun).scaleBy(0.9)));

        // In a GPS satellite, gravity is weaker, and a clock gains 45.7 microseconds a day compared with one on the ground.
        // Source: N. Ashby, https://arxiv.org/abs/gr-qc/0507121
        Mass earth = SolarSystem.EARTH.mass();
        double satellite = Relativity.clockInGravity(earth, new Length(26_562, Length.Unit.km));
        double ground = Relativity.clockInGravity(earth, SolarSystem.EARTH.radius());
        assertEquals(45.7, (satellite - ground) * 86_400e6, 0.1);
    }

    @Test
    public void testEnergy() {
        // 1 gram of matter holds 8.99 * 10^13 J. At 60% of the speed of light, the kinetic energy is 0.25 times that
        Mass gram = new Mass(1, Mass.Unit.g);
        assertEquals(8.988e13, Relativity.restEnergy(gram).si, 0.001e13);
        assertEquals(0.25 * 8.98755e13, Relativity.kineticEnergy(gram, SIXTY_PERCENT).si, 0.0001e13);

        // At the speed of a car, there is no difference with the formula from school
        Speed car = new Speed(100, Speed.Unit.km_h);
        assertEquals(Dynamics.kineticEnergy(gram, car).si, Relativity.kineticEnergy(gram, car).si, 1e-12);
    }

    @Test
    public void testSpeedFromEnergy() {
        // A proton of 50 MeV goes at 31.4% of the speed of light: (1 + 50 / 938.27)^2 = 1 / (1 - v^2 / c^2)
        Energy fiftyMeV = new Energy(50e6 * Constants.PROTONCHARGE.si, Energy.Unit.J);
        Speed speed = Relativity.speed(Constants.PROTONMASS, fiftyMeV);
        assertEquals(0.3141, speed.divide(Constants.LIGHTSPEED).si, 1e-4);
        assertEquals(fiftyMeV.si, Relativity.kineticEnergy(Constants.PROTONMASS, speed).si, 1e-20, "the other way around");

        // Slowly, it is the usual 1/2 * m * v^2: 1 kg with 50 J goes at 10 m/s
        assertEquals(10, Relativity.speed(new Mass(1, Mass.Unit.kg), new Energy(50, Energy.Unit.J)).si, 1e-6);
    }

    @Test
    public void testAddSpeeds() {
        // (0.6 + 0.8) / (1 + 0.6 * 0.8) = 1.4 / 1.48
        Speed sum = Relativity.addSpeeds(SIXTY_PERCENT, EIGHTY_PERCENT);
        assertEquals(1.4 / 1.48, sum.divide(Constants.LIGHTSPEED).si, 1e-9);

        // Light from a moving spaceship is still exactly as fast
        assertEquals(Constants.LIGHTSPEED.si, Relativity.addSpeeds(EIGHTY_PERCENT, Constants.LIGHTSPEED).si, 1e-3);
    }

    @Test
    public void testBlackHole() {
        // Well-known: the Earth would be as small as a marble of 9 mm, and the Sun would have a radius of 3 km
        assertEquals(8.87, Relativity.blackHoleRadius(SolarSystem.EARTH.mass()).getInUnit(Length.Unit.mm), 0.005);
        assertEquals(2.95, Relativity.blackHoleRadius(SolarSystem.SUN.mass()).getInUnit(Length.Unit.km), 0.005);
    }
}
