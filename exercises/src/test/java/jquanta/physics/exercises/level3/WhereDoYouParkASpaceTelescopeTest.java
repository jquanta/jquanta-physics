package jquanta.physics.exercises.level3;

import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.physics.exercises.level3.WhereDoYouParkASpaceTelescope.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhereDoYouParkASpaceTelescopeTest {

    private static final Length PARKING = parkingPlace();

    @Test
    public void testBalance() {
        assertEquals(1_501_500, km(PARKING), 100);
        assertEquals(1_507_700, km(parkingPlace(EARTH.add(SolarSystem.MOON.mass()))), 100);
        assertEquals(1_491_600, km(parkingPlaceBeforeTheEarth()), 100);
    }

    @Test
    public void testShade() {
        assertEquals(0.528, wide(SolarSystem.SUN.radius(), ORBIT.add(PARKING)), 0.0005);
        assertEquals(0.486, wide(SolarSystem.EARTH.radius(), PARKING), 0.0005);
        assertEquals(0.85, covered(PARKING), 0.005);
    }

    @Test
    public void testDrift() {
        List<Flight> tooFar = follow(park(PARKING.add(km(1000))), days(130));
        assertEquals(62, days(whenOff(tooFar, PARKING, km(10_000))), 0.5);
        assertEquals(116, days(whenOff(tooFar, PARKING, km(100_000))), 0.5);
        assertTrue(tooFar.getLast().x().gt(PARKING));

        List<Flight> tooClose = follow(park(PARKING.subtract(km(1000))), days(130));
        assertEquals(115, days(whenOff(tooClose, PARKING, km(100_000))), 0.5);
        assertTrue(tooClose.getLast().x().lt(PARKING));
    }

    @Test
    public void testAfter150Days() {
        double[] off = {-1000, -100, 0, 100, 1000};
        double[] expected = {1.08, 1.47, 1.51, 1.54, 1.86};
        for (int i = 0; i < off.length; i++) {
            assertEquals(expected[i], km(follow(park(PARKING.add(km(off[i]))), days(150)).getLast().distance()) / 1e6, 0.005);
        }
        assertEquals(3.9, PARKING.divide(SolarSystem.MOON.orbitRadius()).si, 0.05);
    }

    @Test
    public void testRescue() {
        Flight late = park(PARKING.add(km(1000)));
        for (double expected : new double[] {0.72, 1.76, 4.32, 10.57, 25.73}) {
            assertEquals(-expected, rescue(late, PARKING).si, 0.005);
            late = follow(late, days(21)).getLast();
        }
    }

    @Test
    public void testAroundThePoint() {
        Flight start = aroundThePoint(CLOSEST_TO_EARTH, PARKING);
        List<Flight> around = follow(start, days(365));
        assertEquals(349, sidewaysSpeed(start).si, 0.5);
        assertEquals(182, days(oneRound(around)), 0.5);
        assertEquals(1.71e6, km(farthest(around)), 0.005e6);
        List<Length> real = read();
        assertEquals(25, real.size());
        assertEquals(1.20e6, real.stream().mapToDouble(WhereDoYouParkASpaceTelescope::km).min().orElseThrow(), 0.005e6);
        assertEquals(1.75e6, real.stream().mapToDouble(WhereDoYouParkASpaceTelescope::km).max().orElseThrow(), 0.005e6);
    }

    @Test
    public void testAheadOfTheEarth() {
        assertEquals(22_000, km(mostOff(follow(parkAhead(km(1000)), days(300)))), 500);
    }
}
