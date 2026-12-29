package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static jquanta.physics.exercises.level2.WhyDoSoldiersBreakStep.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhyDoSoldiersBreakStep. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WhyDoSoldiersBreakStepTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testPush() {
        Push push = push(10, hertz(1));
        assertNotNull(push, "push still returns null");
        // After a quarter of a second, the sine is 1
        assertEquals(2942, push.at(seconds(0.25)).si, 1);
        assertEquals(0, push.at(seconds(0.5)).si, 1e-6);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testNext() {
        Moment next = next(Moment.STILL, OURS, Weight.NONE, new Force(20_000, Force.Unit.N));
        assertNotNull(next, "next still returns null");
        // 20,000 newtons give 20 tons a speed of 1 m/s in a second
        assertEquals(STEP.si, next.speed().si, 1e-9);
        assertEquals(STEP.si * STEP.si, next.height().si, 1e-9);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testLargest() {
        // A steady push with the stiffness times 1 mm swings to almost 2 mm at first
        Force steady = new Force(OURS.stiffness() * 0.001, Force.Unit.N);
        Length largest = largest(OURS, Weight.NONE, time -> steady, seconds(2));
        assertNotNull(largest, "largest still returns null");
        assertEquals(1.98, 1000 * largest.si, 0.01);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testCrowd() {
        Push crowd = crowd(50, new Random(7));
        assertNotNull(crowd, "crowd still returns null");
        Force most = Force.ZERO;
        for (double time = 0; time < 20; time += 0.01) {
            Force now = crowd.at(seconds(time));
            most = now.gt(most) ? now : most;
        }
        assertTrue(most.si > 294, "A crowd pushes harder than one person");
        assertTrue(most.si < 0.8 * 50 * 294, "They never push all at the same moment");
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testNextWithTheWeight() {
        Moment low = new Moment(new Length(1, Length.Unit.cm), Speed.ZERO, Length.ZERO, Speed.ZERO);
        Moment next = next(low, OURS, HELP, Force.ZERO);
        assertNotNull(next, "next still returns null");
        assertTrue(next.weightSpeed().si > 0, "The weight is lower than the bridge, so its spring pulls it up");
        assertTrue(next.speed().si < next(low, OURS, Weight.NONE, Force.ZERO).speed().si, "The weight pulls the bridge down");
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testSway() {
        Length sway = sway(LIMIT, seconds(30));
        assertNotNull(sway, "sway still returns null");
        assertEquals(1, 1000 * sway.si, 0.02);
        assertTrue(sway(100, seconds(30)).si < sway.si);
        assertTrue(sway(200, seconds(30)).si > sway.si);
    }
}
