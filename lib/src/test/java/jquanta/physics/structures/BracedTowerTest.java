package jquanta.physics.structures;

import jquanta.physics.structures.Brace.Wall;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BracedTowerTest {

    private static final BracedTower TOWER = BracedTower.CITICORP;
    private static final Angle NORTH = Angle.ZERO;
    private static final Angle EAST = new Angle(90, Angle.Unit.deg);

    @Test
    public void testAgainst() {
        assertEquals(1, new Brace(Wall.NORTH, true).against(NORTH), 1e-9);
        assertEquals(-1, new Brace(Wall.SOUTH, true).against(NORTH), 1e-9);
        assertEquals(0, new Brace(Wall.EAST, false).against(NORTH), 1e-9);
    }

    /** From the outside, the left corner of the north wall is the one in the east. Wind from the east pushes that brace together. */
    @Test
    public void testAlong() {
        assertEquals(-1, new Brace(Wall.NORTH, true).along(EAST), 1e-9);
        assertEquals(1, new Brace(Wall.NORTH, false).along(EAST), 1e-9);
        assertEquals(0, new Brace(Wall.NORTH, true).along(NORTH), 1e-9);
    }

    @Test
    public void testAll() {
        assertEquals(8, Brace.ALL.stream().distinct().count());
        assertEquals("north, left", Brace.ALL.getFirst().toString());
    }

    @Test
    public void testSizes() {
        assertEquals(47.8 * 150, TOWER.wall().si(), 1e-6);
        assertEquals(39.94, TOWER.braceLength().si(), 0.005);
    }

    /**
     * Why every brace gets the same force from the wind against its own wall and from the wind along it. The wall in front and the
     * one at the back stop the tower from turning over: in one tier, the wind adds push x tier height to that.
     */
    @Test
    public void testBothWindsPullEquallyHard() {
        double push = 1000;
        double length = TOWER.braceLength().si();
        double along = push / 4 * length / TOWER.braceSideways().si();
        double inOneColumn = push * TOWER.tierHeight().si() / TOWER.width().si();
        double against = inOneColumn / 2 * length / TOWER.tierHeight().si();
        assertEquals(along, against, 1e-9);
    }

    /** The corners have no column below them. So the two braces that meet at the top of a corner must hold each other up. */
    @Test
    public void testNothingIsLeftAtACorner() {
        Wall[] walls = Wall.values();
        for (int i = 0; i < walls.length; i++) {
            // The right corner of the north wall is the left corner of the west wall
            Brace one = new Brace(walls[i], false);
            Brace other = new Brace(walls[(i + 3) % 4], true);
            for (int from = 0; from < 360; from += 10) {
                Angle angle = new Angle(from, Angle.Unit.deg);
                assertEquals(0, one.against(angle) + one.along(angle) + other.against(angle) + other.along(angle), 1e-9);
            }
        }
    }
}
