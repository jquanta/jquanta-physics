package jquanta.physics.exercises.level2;

import jquanta.physics.space.Orbit;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static jquanta.physics.exercises.level2.HowDoYouAimAtMars.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class HowDoYouAimAtMarsTest {

    @Test
    public void testFlight() {
        assertEquals(259, days(flight()), 0.5);
        assertEquals(135.6, deg(turned(MARS, flight())), 0.05);
        assertEquals(540e6, MARS.orbitalSpeed().multiply(flight()).getInUnit(Length.Unit.km), 0.5e6);
        assertEquals(44.4, deg(ahead()), 0.05);
    }

    @Test
    public void testTheRocketMeetsMars() {
        assertEquals(deg(ahead().add(turned(MARS, flight()))), deg(TO_MARS.angleAt(flight())), 1e-6);
        assertEquals(MARS.orbitRadius().si, TO_MARS.distanceAt(flight()).si, 1);
    }

    @Test
    public void testCalendar() {
        assertEquals(780, days(betweenChances()), 0.5);
        assertEquals(25.6, days(betweenChances()) / 365.25 * 12, 0.05);

        // All good days on the page
        String[] expected = {"2001-04-01", "2003-05-21", "2005-07-09", "2007-08-28", "2009-10-16", "2011-12-04", "2014-01-22",
                "2016-03-12", "2018-05-01", "2020-06-19", "2022-08-08", "2024-09-26", "2026-11-14", "2029-01-02"};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(LocalDate.parse(expected[i]), goodDay(i));
            // The Earth catches up almost half a degree a day, and we round to whole days
            assertEquals(deg(ahead()), deg(aheadOn(goodDay(i))), 0.25);
        }
    }

    @Test
    public void testPerseverance() {
        // NASA's Horizons says 26.3 degrees, because the real orbits are not circles
        assertEquals(25.3, deg(aheadOn(LocalDate.of(2020, 7, 30))), 0.05);
    }

    @Test
    public void testSpeeds() {
        assertEquals(2.95, kmPerSecond(extraSpeedAtStart()), 0.005);
        assertEquals(2.65, kmPerSecond(extraSpeedAtMars()), 0.005);
        assertEquals(29.8, kmPerSecond(EARTH.orbitalSpeed()), 0.05);
    }

    @Test
    public void testWayBack() {
        assertEquals(454, days(waitOnMars()), 0.5);
        assertEquals(972, days(flight().scaleBy(2).add(waitOnMars())), 0.5);
        // Back on Earth: it went around twice and more, and is exactly where you land
        Duration all = flight().scaleBy(2).add(waitOnMars());
        double you = 180 + deg(turned(MARS, waitOnMars())) + 180;
        assertEquals(0, Math.IEEEremainder(deg(turned(EARTH, all)) - you, 360), 1e-6);
    }

    @Test
    public void testVenus() {
        Orbit toVenus = new Orbit(SolarSystem.SUN.mass(), SolarSystem.VENUS.orbitRadius(), EARTH.orbitRadius());
        Duration time = toVenus.period().scaleBy(0.5);
        assertEquals(146, days(time), 0.5);
        assertEquals(54, deg(turned(SolarSystem.VENUS, time)) - 180, 0.05);
    }
}
