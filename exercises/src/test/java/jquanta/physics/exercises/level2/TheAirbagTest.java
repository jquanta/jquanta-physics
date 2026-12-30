package jquanta.physics.exercises.level2;

import jquanta.physics.mechanics.Collisions;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level2.TheAirbag.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class TheAirbagTest {

    private static final Mass SMALL = new Mass(1000, Mass.Unit.kg);
    private static final Mass BIG = new Mass(2000, Mass.Unit.kg);

    @Test
    public void testSeatBelt() {
        Assertions.assertEquals(14, TheAirbag.timesGravity(TheAirbag.CITY, TheAirbag.CRUMPLE_ZONE), 0.5);
    }

    @Test
    public void testFalling() {
        Assertions.assertEquals(9.8, sameAsFallingFrom(CITY).si, 0.05);
        Assertions.assertEquals(39.3, sameAsFallingFrom(CITY.scaleBy(2)).si, 0.05);
    }

    @Test
    public void testDashboardAndAirbag() {
        Assertions.assertEquals(2.9, stoppingTime(CITY, DASHBOARD).getInUnit(Duration.Unit.ms), 0.05);
        Assertions.assertEquals(43, stoppingTime(CITY, AIRBAG).getInUnit(Duration.Unit.ms), 0.5);
        Assertions.assertEquals(24_100, forceOnHead(CITY, DASHBOARD).si, 50);
        Assertions.assertEquals(1600, forceOnHead(CITY, AIRBAG).si, 50);
        Assertions.assertEquals(490, timesGravity(CITY, DASHBOARD), 5);
        Assertions.assertEquals(33, timesGravity(CITY, AIRBAG), 0.5);
    }

    @Test
    public void testDistanceForTheLimit() {
        Length distance = distanceFor(CITY, 80);
        Assertions.assertEquals(12.3, distance.getInUnit(Length.Unit.cm), 0.05);
        Assertions.assertEquals(80, timesGravity(CITY, distance), 1e-9);
    }

    @Test
    public void testRaceAgainstTheAirbag() {
        // The formula is 2 * square root of (0.3 m * 0.7 m) / speed
        Assertions.assertEquals(2 * Math.sqrt(0.3 * 0.7) / CITY.si, timeToReachAirbag(CITY).si, 0.0001);
        Assertions.assertEquals(66, timeToReachAirbag(CITY).getInUnit(Duration.Unit.ms), 0.5);
        Assertions.assertEquals(83, tooFastForAirbag().getInUnit(Speed.Unit.km_h), 0.001);
    }

    @Test
    public void testTwoCars() {
        Assertions.assertEquals(50, speedChange(SMALL, SMALL).getInUnit(Speed.Unit.km_h), 1e-9);
        Assertions.assertEquals(66.7, speedChange(SMALL, BIG).getInUnit(Speed.Unit.km_h), 0.05);
        Assertions.assertEquals(33.3, speedChange(BIG, SMALL).getInUnit(Speed.Unit.km_h), 0.05);
    }

    @Test
    public void testExtraChallenges() {
        Assertions.assertEquals(100, speedChangeWhenBouncing().getInUnit(Speed.Unit.km_h), 0.001);

        Speed together = Collisions.speedWhenStuck(new Mass(400_000, Mass.Unit.kg), CITY.scaleBy(2), SMALL, Speed.ZERO);
        Assertions.assertEquals(99.75, together.getInUnit(Speed.Unit.km_h), 0.005);
    }
}
