package jquanta.physics.exercises.level3;

import jquanta.physics.waves.Light;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level3.WhatAFishSees.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhatAFishSeesTest {

    private static final Length ENTRY = entryBySnell(YOUR_EYES, DEPTH, DISTANCE);

    @Test
    public void testWindow() {
        assertDegrees(97.5, windowAngle(WATER));
        assertDegrees(96.5, windowAngle(SEA_WATER));
        Assertions.assertEquals(2.28, windowWidth(DEPTH).si, 0.005);
        Assertions.assertEquals(6.8, windowWidth(meters(3)).si, 0.05);
    }

    @Test
    public void testEntry() {
        Assertions.assertEquals(3.10, ENTRY.si, 0.005);
        assertDegrees(41.9, angleInWater(ENTRY));
        assertDegrees(57.0, angle(DISTANCE, YOUR_EYES.add(DEPTH)));
    }

    @Test
    public void testTheLightObeysSnell() {
        Assertions.assertEquals(AIR * Math.sin(angle(ENTRY, YOUR_EYES).si), WATER * Math.sin(angleInWater(ENTRY).si), 1e-5);
    }

    @Test
    public void testTheFastestWayIsTheWayOfSnell() {
        for (double distance : new double[]{0.5, 2, 4, 10}) {
            Assertions.assertEquals(entryBySnell(YOUR_EYES, DEPTH, meters(distance)).si,
                    entryByTime(YOUR_EYES, DEPTH, meters(distance)).si, 0.0001);
        }
        Assertions.assertEquals(0.33, extraTime(straightEntry(), ENTRY), 0.005);
    }

    @Test
    public void testWhereTheFishSeemsToBe() {
        Assertions.assertEquals(46, apparentDepth().getInUnit(Length.Unit.cm), 0.5);
    }

    @Test
    public void testTheLowestAndTheHighestTenDegrees() {
        double lowest = Light.refractionAngle(degrees(90), AIR, WATER).getInUnit(Angle.Unit.deg)
                - Light.refractionAngle(degrees(80), AIR, WATER).getInUnit(Angle.Unit.deg);
        Assertions.assertEquals(1.0, lowest, 0.05);
        assertDegrees(7.5, Light.refractionAngle(degrees(10), AIR, WATER));
    }

    @Test
    public void testExtraChallenges() {
        assertDegrees(41.7, throughGlass(degrees(30)));
        Assertions.assertEquals(Light.refractionAngle(degrees(30), WATER, AIR).si, throughGlass(degrees(30)).si, 1e-9);
        assertDegrees(48.7, Light.criticalAngle(RED, AIR));
        assertDegrees(48.3, Light.criticalAngle(VIOLET, AIR));
        Assertions.assertThrows(IllegalArgumentException.class, () -> Light.refractionAngle(degrees(50), WATER, AIR));
    }

    private static void assertDegrees(double expected, Angle angle) {
        Assertions.assertEquals(expected, angle.getInUnit(Angle.Unit.deg), 0.05);
    }
}
