package jquanta.physics.exercises.level2;

import jquanta.physics.exercises.level2.BuildTheSolarSystem.Planet;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level2.BuildTheSolarSystem.*;

public class BuildTheSolarSystemTest {

    private static final LocalDate DATE = LocalDate.of(2028, 7, 1);

    /** The real angles at 12:00, from the Horizons system of JPL. */
    private static final Map<Planet, Double> NASA = Map.of(Planet.MERCURY, 346.0, Planet.VENUS, 299.0, Planet.EARTH, 280.0,
            Planet.MARS, 61.0, Planet.JUPITER, 181.0, Planet.SATURN, 33.0, Planet.URANUS, 70.0, Planet.NEPTUNE, 7.0);

    @Test
    public void testCloseToTheRealPlaces() {
        for (Planet planet : Planet.values()) {
            double difference = (degrees(planet.angle(time(DATE))) - NASA.get(planet) + 540) % 360 - 180;
            double possible = planet == Planet.MERCURY ? 24 : planet == Planet.MARS ? 12 : 6;
            assertEquals(0, difference, possible, planet.toString());
        }
        assertEquals(280, degrees(Planet.EARTH.angle(time(DATE))), 0.5);
        assertEquals(9, degrees(Planet.MERCURY.angle(time(DATE))), 0.5);
    }

    @Test
    public void testOneRound() {
        for (Planet planet : Planet.values()) {
            Duration round = org.djunits.quantity.Angle.TWO_PI.divide(planet.turning());
            assertTrue(planet.place(Duration.ZERO).subtract(planet.place(round)).normL2().lt(new Length(1, Length.Unit.km)));
        }
    }

    @Test
    public void testVisitsOfMars() {
        List<LocalDate> visits = visitsOfMars(LocalDate.of(2027, 1, 1), LocalDate.of(2030, 1, 1));
        assertEquals(List.of(LocalDate.of(2027, 2, 18), LocalDate.of(2029, 4, 8)), visits);
        assertEquals(780, timeBetweenVisits().getInUnit(Duration.Unit.day), 0.5);
        assertEquals(78.4, distance(Planet.EARTH, Planet.MARS, time(visits.getFirst())).getInUnit(Length.Unit.km) / 1e6, 0.05);
        // The real one was on 27 August
        assertEquals(List.of(LocalDate.of(2003, 8, 25)), visitsOfMars(LocalDate.of(2003, 1, 1), LocalDate.of(2004, 1, 1)));
    }

    @Test
    public void testFurthestFromMars() {
        LocalDate start = LocalDate.of(2027, 1, 1);
        double furthest = 0;
        for (int day = 0; day < 800; day++) {
            Length away = distance(Planet.EARTH, Planet.MARS, time(start.plusDays(day)));
            furthest = Math.max(furthest, away.getInUnit(Length.Unit.km) / 1e6);
        }
        assertEquals(378, furthest, 0.5);
    }

    @Test
    public void testMarsGoesBack() {
        assertFalse(goesBack(Planet.MARS, LocalDate.of(2027, 1, 12)));
        assertTrue(goesBack(Planet.MARS, LocalDate.of(2027, 1, 13)));
        assertTrue(goesBack(Planet.MARS, LocalDate.of(2027, 3, 26)));
        assertFalse(goesBack(Planet.MARS, LocalDate.of(2027, 3, 27)));
    }

    @Test
    public void testJupiterAndSaturnTogether() {
        LocalDate closest = LocalDate.of(2020, 9, 1).datesUntil(LocalDate.of(2021, 3, 1))
                .min(java.util.Comparator.comparingDouble(date -> Math.abs(Math.sin(directionFromTheEarth(Planet.JUPITER, time(date))
                        .subtract(directionFromTheEarth(Planet.SATURN, time(date))).si)))).orElseThrow();
        assertEquals(LocalDate.of(2020, 11, 24), closest);
    }

    @Test
    public void testAnimationsCanBeMade() {
        assertDoesNotThrow(() -> planets(DATE));
        assertDoesNotThrow(() -> seenFromTheEarth(DATE, 4));
    }
}
