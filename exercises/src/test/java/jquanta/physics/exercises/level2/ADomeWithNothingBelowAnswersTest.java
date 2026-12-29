package jquanta.physics.exercises.level2;

import jquanta.physics.structures.PointedDome;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level2.ADomeWithNothingBelow.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class ADomeWithNothingBelowAnswersTest {

    @Test
    public void testStep1() {
        assertEquals(18.0, DOME.height(degrees(30)).si, 0.05);
        assertEquals(17.7, DOME.fromTheMiddle(degrees(30)).si, 0.05);
        assertEquals(63, inDegrees(DOME.steepest()), 0.5);
        assertEquals(32.0, DOME.height(DOME.steepest()).si, 0.05);
        assertEquals(21.8, inDegrees(slides()), 0.05);
        assertEquals(13.4, DOME.height(slides()).si, 0.05);
        assertNotNull(slopeChart());
    }

    @Test
    public void testStep2() {
        double[][] answers = {{30, 288, 5.1, 46}, {45, 855, 10.2, 93}, {60, 1570, 7.1, 64}};
        for (double[] answer : answers) {
            Angle slope = degrees(answer[0]);
            assertEquals(answer[1], hold(slope), 1);
            assertEquals(answer[2], squeeze(slope).si / 1000, 0.05);
            assertEquals(answer[3], pressure(slope).si / 1000, 0.5);
        }
        assertEquals(125, ring(slides()).si, 0.5);
        assertEquals(368, bricks(slides()), 0.5);
        // A wall of 5 meters high
        assertEquals(93, BRICKWORK.si * 9.81 * 5 / 1000, 3);
    }

    @Test
    public void testStep3() {
        double between = bricks(slides()) / UPRIGHT;
        assertTrue(between > 4 && between < 5);
    }

    @Test
    public void testStep4() {
        assertEquals(17.9, centerOfMass().si, 0.05);
        assertEquals(5.0, thrust(DOME.mass()).si / 1e6, 0.05);
        assertEquals(509, thrust(DOME.mass()).si / 9.81 / 1000, 1);
    }

    @Test
    public void testStep5() {
        assertEquals(6.4, tension(DOME.mass()).si / 1e6, 0.05);
        assertEquals(649, tension(DOME.mass()).si / 9.81 / 1000, 1);
        assertEquals(0.25, bar(tension(DOME.mass())).si, 0.005);
    }

    @Test
    public void testStep6() {
        assertEquals(8600, filling().si / 1000, 50);
        assertEquals(0.30, filling().si / DOME.mass().si, 0.005);
        assertEquals(8.3, tension(DOME.mass().add(filling())).si / 1e6, 0.05);
    }

    @Test
    public void testHowSure() {
        assertEquals(18.5, DOME.height(new Angle(Math.atan(0.6), Angle.Unit.rad)).si, 0.05);
    }

    @Test
    public void testExtraChallenges() {
        PointedDome ball = new PointedDome(DOME.span(), DOME.span().scaleBy(0.5), DOME.eye(), DOME.mass());
        assertEquals(8.4, ball.height(slides()).si, 0.05);
        assertEquals(7.4, thrust(ball).si / 1e6, 0.05);
        assertEquals(1.95, Math.tan(DOME.steepest().si), 0.01);
    }
}
