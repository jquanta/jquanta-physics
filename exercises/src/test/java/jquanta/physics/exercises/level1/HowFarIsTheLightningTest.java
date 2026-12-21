package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level1.HowFarIsTheLightning.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class HowFarIsTheLightningTest {

    @Test
    public void testDistance() {
        Length distance = distance(seconds(6), SUMMER_EVENING);
        assertEquals(2.06, distance.getInUnit(Length.Unit.km), 0.005);
        assertEquals(7, distance.divide(LIGHT).getInUnit(Duration.Unit.mus), 0.5);
    }

    @Test
    public void testRuleOfThree() {
        double[][] secondsPerKilometer = {{-5, 3.05}, {5, 2.99}, {20, 2.92}, {35, 2.84}};
        for (double[] row : secondsPerKilometer) {
            assertEquals(row[1], timeForOneKilometer(celsius(row[0])).si, 0.005);
        }
    }

    @Test
    public void testStorm() {
        assertEquals(37, stormSpeed(STORM).getInUnit(Speed.Unit.km_h), 0.5);
        assertEquals(10, timeUntilHere(STORM).getInUnit(Duration.Unit.min), 0.01);
    }

    @Test
    public void testRumble() {
        assertEquals(12, rumble(kilometers(1), kilometers(5)).si, 0.5);
        assertEquals(6, rumble(kilometers(5), kilometers(5)).si, 0.5);
        assertEquals(3.4, rumble(kilometers(10), kilometers(5)).si, 0.05);
    }
}
