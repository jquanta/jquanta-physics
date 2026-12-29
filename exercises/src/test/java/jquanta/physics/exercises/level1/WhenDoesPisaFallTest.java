package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.WhenDoesPisaFall.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhenDoesPisaFall. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WhenDoesPisaFallTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testSideways() {
        // The sine of 30 degrees is one half
        check(11.3, sideways(degrees(30)), "sideways");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testFalls() {
        // A center of mass as high as the middle is far from the edge: then it falls at 45 degrees
        assertFalse(falls(meters(9.79), degrees(44)), "It should still stand at 44 degrees");
        assertTrue(falls(meters(9.79), degrees(46)), "It should fall at 46 degrees");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testFallsAt() {
        Angle angle = fallsAt(meters(9.79));
        assertNotNull(angle, "fallsAt still returns null");
        assertEquals(45, inDegrees(angle), 0.11);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testLooseAt() {
        Angle angle = looseAt();
        assertNotNull(angle, "looseAt still returns null");
        assertEquals(6.6, inDegrees(angle), 0.01);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testSink() {
        check(9.79, sink(degrees(30)), "sink");
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testGround() {
        Volume ground = ground(degrees(1));
        assertNotNull(ground, "ground still returns null");
        assertEquals(51.4, ground.si, 0.1);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testYearsBack() {
        assertEquals(2, yearsBack(new Length(3, Length.Unit.mm)), 1e-9);
    }

    private static void check(double expected, Length length, String method) {
        assertNotNull(length, method + " still returns null");
        assertEquals(expected, length.si, 1e-6);
    }
}
