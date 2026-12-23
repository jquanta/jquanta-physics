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

    @Test
    public void testCentralMass() {
        // Io goes around Jupiter at 421,800 km in 1.769138 days. Jupiter is 1898.13 * 10^24 kg. Source: the fact sheets of
        // NASA, https://nssdc.gsfc.nasa.gov/planetary/factsheet/joviansatfact.html and jupiterfact.html
        Length io = new Length(421_800, Length.Unit.km);
        Duration round = new Duration(1.769138, Duration.Unit.day);
        assertEquals(1898.13e24, Gravitation.centralMass(io, round).si, 0.002 * 1898.13e24);

        // The Earth goes around the Sun at 149.598 * 10^6 km in 365.256 days. The Sun is 1,988,400 * 10^24 kg. Source: the
        // fact sheets of NASA, earthfact.html and sunfact.html
        Length earth = new Length(149.598e6, Length.Unit.km);
        Duration year = new Duration(365.256, Duration.Unit.day);
        assertEquals(1.9884e30, Gravitation.centralMass(earth, year).si, 0.001 * 1.9884e30);

        // It is the inverse of orbitRadius
        Duration day = new Duration(1, Duration.Unit.day);
        assertEquals(EARTH.si, Gravitation.centralMass(Gravitation.orbitRadius(EARTH, day), day).si, 1e-9 * EARTH.si);
    }
}
