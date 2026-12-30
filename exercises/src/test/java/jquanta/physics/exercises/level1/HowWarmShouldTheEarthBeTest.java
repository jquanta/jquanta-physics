package jquanta.physics.exercises.level1;

import org.junit.jupiter.api.Test;

import static jquanta.physics.exercises.level1.HowWarmShouldTheEarthBe.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class HowWarmShouldTheEarthBeTest {

    @Test
    public void testSkinAndWall() {
        assertEquals(505, radiated(34).si, 0.5);
        assertEquals(419, radiated(20).si, 0.5);
    }

    @Test
    public void testTheTable() {
        assertEquals(141, radiated(-50).si, 0.5);
        assertEquals(198, radiated(-30).si, 0.5);
        assertEquals(233, radiated(-20).si, 0.5);
        assertEquals(272, radiated(-10).si, 0.5);
        assertEquals(316, radiated(0).si, 0.5);
        assertEquals(419, radiated(20).si, 0.5);
        assertEquals(618, radiated(50).si, 0.5);
    }

    @Test
    public void testTheBalance() {
        assertEquals(-18, balance(FROM_THE_SUN));
        assertEquals(391, radiated(15).si, 0.5);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(-11, balance(FROM_THE_SUN.scaleBy(1.1)));
        assertEquals(-18.1, exactBalance(FROM_THE_SUN), 0.05);
        assertEquals(-11.9, exactBalance(FROM_THE_SUN.scaleBy(1.1)), 0.05);
        assertEquals(6, exactBalance(FROM_THE_SUN.scaleBy(1.1)) - exactBalance(FROM_THE_SUN), 0.5);
        assertEquals(-63, balance(MARS));
    }
}
