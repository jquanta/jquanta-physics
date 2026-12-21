package jquanta.physics.exercises.level1;

import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level1.IsYourDeskBrightEnough.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class IsYourDeskBrightEnoughTest {

    @Test
    public void testBrightness() {
        double[][] luxAtCentimeters = {{25, 1019}, {50, 255}, {100, 64}, {200, 16}};
        for (double[] row : luxAtCentimeters) {
            assertEquals(row[1], brightness(LAMP, centimeters(row[0])).si, 0.5);
        }
    }

    @Test
    public void testWhereToPutTheLamp() {
        assertEquals(35, furthest(ALL_DIRECTIONS).getInUnit(Length.Unit.cm), 1e-9);
        assertEquals(71, furthest(LAMPSHADE).getInUnit(Length.Unit.cm), 1e-9);
        assertEquals(32, lampsNeeded(centimeters(200)));
    }

    @Test
    public void testCandela() {
        assertEquals(64, LAMP.divide(ALL_DIRECTIONS).si, 0.5);
        assertEquals(255, LAMP.divide(LAMPSHADE).si, 0.5);
        // The same numbers as the lux at 1 meter
        assertEquals(brightness(LAMP, LAMPSHADE, centimeters(100)).si, LAMP.divide(LAMPSHADE).si, 1e-9);
        assertEquals(86, brightness(SPOT, centimeters(200)).si, 0.5);
    }

    @Test
    public void testCandleMoonAndSun() {
        assertEquals(1.8, sameBrightness(CANDLE, FULL_MOON).si, 0.05);
        assertEquals(2.5, sameBrightness(LAMP.divide(ALL_DIRECTIONS), SUNLIGHT).getInUnit(Length.Unit.cm), 0.05);
        assertEquals(2.8e28, SUNLIGHT.multiply(sphere(SolarSystem.EARTH.orbitRadius())).si, 0.05e28);
        assertTrue(SUNLIGHT.divide(FULL_MOON).si > 300_000);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(62, Math.ceil(OFFICE.divide(brightness(CANDLE, centimeters(35))).si));

        Duration homework = new Duration(2 * 200, Duration.Unit.h);
        Energy saved = new Power(60 - 10, Power.Unit.W).multiply(homework);
        assertEquals(20, saved.getInUnit(Energy.Unit.kWh), 1e-9);

        assertThrows(IllegalArgumentException.class,
                () -> CANDLE.divide(new Area(1, Area.Unit.m2)).as(Illuminance.Unit.lx));
    }
}
