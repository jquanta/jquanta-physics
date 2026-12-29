package jquanta.physics.structures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RoofTest {

    @Test
    public void testKatowice() {
        assertEquals(10_016, Roof.KATOWICE.area().si(), 1);
        assertTrue(Roof.KATOWICE.strength().lt(Roof.KATOWICE.rule()));
    }
}
