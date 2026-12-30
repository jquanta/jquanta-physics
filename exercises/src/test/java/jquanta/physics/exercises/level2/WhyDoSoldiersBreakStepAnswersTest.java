package jquanta.physics.exercises.level2;

import jquanta.physics.mechanics.Oscillations;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level2.WhyDoSoldiersBreakStep.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WhyDoSoldiersBreakStepAnswersTest {

    private static double millimeters(Bridge bridge, Weight weight, int people, double rhythm, double time) {
        return 1000 * largest(bridge, weight, push(people, hertz(rhythm)), seconds(time)).si;
    }

    @Test
    public void testStep1() {
        assertEquals(294, push(1, hertz(2)).at(seconds(0.125)).si, 0.5);
        assertEquals(2.4, millimeters(OURS, Weight.NONE, 1, 2, 5), 0.05);
        assertEquals(4.3, millimeters(OURS, Weight.NONE, 1, 2, 10), 0.05);
        assertEquals(7.9, millimeters(OURS, Weight.NONE, 1, 2, 30), 0.05);
        assertEquals(9.1, millimeters(OURS, Weight.NONE, 1, 2, 60), 0.05);
        assertEquals(0.09, 294 / OURS.stiffness() * 1000, 0.005);
    }

    /** After a long time, the simulation gives the same as the formula in the library. */
    @Test
    public void testTheFormula() {
        Length still = new Length(294.2 / OURS.stiffness(), Length.Unit.m);
        assertEquals(1000 * Oscillations.drivenSwing(still, 1, 0.005).si, millimeters(OURS, Weight.NONE, 1, 2, 200), 0.1);
    }

    @Test
    public void testStep2() {
        double[][] answers = {{1.6, 0.4}, {1.8, 0.9}, {1.9, 1.6}, {2.1, 1.6}, {2.2, 0.9}, {2.4, 0.4}};
        for (double[] answer : answers) {
            assertEquals(answer[1], millimeters(OURS, Weight.NONE, 1, answer[0], 60), 0.05);
        }
        assertEquals(5.7, 9.1 / millimeters(OURS, Weight.NONE, 1, 1.9, 60), 0.2);
    }

    @Test
    public void testStep3() {
        assertEquals(580, millimeters(OURS, Weight.NONE, SOLDIERS, 2, 30), 5);
        assertEquals(670, millimeters(OURS, Weight.NONE, SOLDIERS, 2, 60), 5);
    }

    @Test
    public void testStep4() {
        double broken = 100 * brokenStep(SOLDIERS, 100).si;
        assertEquals(3.6, broken, 0.05);
        assertEquals(19, 67.3 / broken, 0.6);
        assertEquals(7, 100 * brokenStep(4 * SOLDIERS, 100).si, 0.5);
    }

    @Test
    public void testStep5() {
        double help = millimeters(OURS, HELP, SOLDIERS, 2, 60);
        assertEquals(60, help, 2);
        assertEquals(11, 673 / help, 0.5);
        for (double rhythm = 1.5; rhythm < 2.5; rhythm += 0.05) {
            assertTrue(millimeters(OURS, HELP, SOLDIERS, rhythm, 60) < 70, "Dangerous: " + rhythm);
        }
    }

    @Test
    public void testStep6() {
        assertEquals(0.1, 1000 * sway(150, seconds(180)).si, 0.05);
        assertEquals(1.0, 1000 * sway(165, seconds(180)).si, 0.05);
        assertEquals(8.4, 1000 * sway(180, seconds(180)).si, 0.05);
        assertEquals(34, 1000 * sway(190, seconds(180)).si, 0.5);
        assertEquals(141, 1000 * sway(200, seconds(180)).si, 0.5);
        assertEquals(6600, 40 * LIMIT);
    }

    @Test
    public void testExtraChallenges() {
        double time = 0;
        while (millimeters(OURS, Weight.NONE, SOLDIERS, 2, time) < 100) {
            time += 0.1;
        }
        assertEquals(2.8, time, 0.01);
        Weight lazy = new Weight(HELP.mass(), hertz(1.5), HELP.damping());
        assertEquals(230, millimeters(OURS, lazy, SOLDIERS, 2, 60), 5);
        Bridge concrete = OURS.withDrag(OURS.drag() * 1.3 / 0.5);
        assertEquals(26, millimeters(concrete, Weight.NONE, SOLDIERS, 2, 60) / 10, 0.5);
    }
}
