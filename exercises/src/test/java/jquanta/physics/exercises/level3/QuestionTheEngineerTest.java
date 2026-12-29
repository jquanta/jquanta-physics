package jquanta.physics.exercises.level3;

import jquanta.common.Probability;
import jquanta.physics.structures.Brace;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level3.QuestionTheEngineer.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in QuestionTheEngineer. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class QuestionTheEngineerTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testPressure() {
        Pressure pressure = pressure(new Speed(20, Speed.Unit.m_s));
        assertNotNull(pressure, "pressure still returns null");
        assertEquals(250, pressure.si, 1e-6);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testPush() {
        // 250 pascal x 1.3 x 47.8 meters x 150 meters
        check(2.33, push(new Speed(20, Speed.Unit.m_s)), "push");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testPerBrace() {
        check(4.18, perBrace(meganewton(10)), "perBrace");
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testForce() {
        Brace front = new Brace(Brace.Wall.NORTH, false);
        Brace side = new Brace(Brace.Wall.EAST, false);
        check(4.18, force(front, FACE, meganewton(10)), "force");
        check(-4.18, force(side, FACE, meganewton(10)), "force");
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testStrongest() {
        check(4.18, strongest(FACE, meganewton(10)), "strongest");
        check(4.18, strongest(degrees(90), meganewton(10)), "strongest");
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testJoint() {
        check(1, joint(meganewton(3.6)), "joint");
        check(0, joint(meganewton(2)), "joint");
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testBreaksAt() {
        Speed wind = breaksAt(FACE);
        assertNotNull(wind, "breaksAt still returns null");
        assertEquals(39.6, wind.si, 0.01);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testChance() {
        Probability chance = chance(2, 3);
        assertNotNull(chance, "chance still returns null");
        // Three times nothing: 1/2 x 1/2 x 1/2 = 1/8
        assertEquals(0.875, chance.value(), 1e-9);
    }

    private static void check(double expected, Force force, String method) {
        assertNotNull(force, method + " still returns null");
        assertEquals(expected, mega(force), 0.005);
    }
}
