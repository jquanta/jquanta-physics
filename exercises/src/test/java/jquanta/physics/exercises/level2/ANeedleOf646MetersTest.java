package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.physics.exercises.level2.ANeedleOf646Meters.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in ANeedleOf646Meters. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class ANeedleOf646MetersTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testWeight() {
        assertNotNull(weight(), "weight still returns null");
        assertEquals(4.12, weight().si / 1e6, 0.01);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testSteel() {
        assertNotNull(steel(WALL_AT_THE_FOOT), "steel still returns null");
        assertEquals(676, steel(WALL_AT_THE_FOOT).si * 1e4, 1);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testSpread() {
        assertEquals(0.170, spread(), 0.001);
        assertEquals(0.000156, oneBar(), 0.000001);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testTallest() {
        assertNotNull(tallest(1), "tallest still returns null");
        assertEquals(2, tallest(8).si / tallest(1).si, 1e-9);
        assertEquals(353, tallest(spread()).si, 1);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testLimit() {
        assertNotNull(limit(meters(100)), "limit still returns null");
        assertEquals(4, limit(meters(100)).si / limit(meters(200)).si, 1e-9);
        assertEquals(35.3, limit(meters(100)).si / 1e6, 0.1);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testAbove() {
        assertNotNull(above(HEIGHT), "above still returns null");
        assertEquals(0, above(HEIGHT).si, 1e-3);
        assertEquals(weight().si / 2, above(HEIGHT.scaleBy(0.5)).si, 1);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testPieces() {
        List<Piece> pieces = pieces(List.of(meters(10), meters(30)));
        assertNotNull(pieces, "pieces still returns null");
        assertEquals(List.of(new Piece(Length.ZERO, meters(10)), new Piece(meters(10), meters(30))), pieces);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testSideways() {
        assertEquals(300_000, sideways(0), 1);
        assertEquals(600_000, sideways(90, 90), 1);
        assertEquals(0, sideways(0, 180), 1);
    }
}
