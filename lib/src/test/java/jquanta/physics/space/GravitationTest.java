package jquanta.physics.space;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GravitationTest {

    private static final Mass EARTH = SolarSystem.EARTH.mass();

    @Test
    public void testAttraction() {
        // On the surface, the attraction is simply your weight
        Mass you = new Mass(50, Mass.Unit.kg);
        assertEquals(491, Gravitation.attraction(EARTH, you, SolarSystem.EARTH.radius()).si, 1);

        // Two tonnes at a distance of 1 meter: 6.6743 * 10^-11 * 10^3 * 10^3
        Mass tonne = new Mass(1, Mass.Unit.t);
        assertEquals(6.6743e-5, Gravitation.attraction(tonne, tonne, new Length(1, Length.Unit.m)).si, 1e-12);
    }

    @Test
    public void testSpaceStation() {
        // The International Space Station flies at about 420 km. It takes about 93 minutes for one round, at 7.66 km/s
        Length orbit = SolarSystem.EARTH.radius().add(new Length(420, Length.Unit.km));

        assertEquals(7.66, Gravitation.orbitalSpeed(EARTH, orbit).getInUnit(Speed.Unit.km_s), 0.01);
        assertEquals(93, Gravitation.orbitalPeriod(EARTH, orbit).getInUnit(Duration.Unit.min), 0.5);
    }

    @Test
    public void testTelevisionSatellite() {
        // A satellite that always hangs above the same place turns with the Earth: once in 23 hours, 56 minutes and 4 seconds
        Duration period = new Duration(23 * 3600 + 56 * 60 + 4, Duration.Unit.s);
        assertEquals(42_164, Gravitation.orbitRadius(EARTH, period).getInUnit(Length.Unit.km), 5);
    }
}
