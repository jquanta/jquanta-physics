package jquanta.physics.exercises.level3;

import jquanta.physics.earth.Thermosphere.Sun;
import jquanta.physics.mechanics.Dynamics;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static jquanta.physics.exercises.level3.WhenDoesSpaceJunkStartAChainReaction.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class WhenDoesSpaceJunkStartAChainReactionTest {

    @Test
    public void testEnergy() {
        assertEquals(1.41, marble().getInUnit(Mass.Unit.g), 0.005);
        Energy energy = Dynamics.kineticEnergy(marble(), COLLISION);
        assertEquals(71e3, energy.si, 0.5e3);
        assertEquals(43, carSpeed(energy).getInUnit(Speed.Unit.km_h), 0.5);
        assertEquals(0.864, PIECE.mass().si, 1e-9);
        assertEquals(1080, heaviestBroken(PIECE.mass()).si, 1);
    }

    @Test
    public void testFalling() {
        double[][] expected = {{400, 0.04, 0.17}, {480, 0.16, 0.75}, {550, 0.56, 2.6}, {600, 1.3, 6.0}, {800, 23, 108}, {1000, 146, 678}};
        for (double[] line : expected) {
            assertEquals(line[1], years(timeToFall(km(line[0]), PIECE, Sun.AVERAGE)), 0.025 * line[1] + 0.005);
            assertEquals(line[2], years(timeToFall(km(line[0]), DEAD_SATELLITE, Sun.AVERAGE)), 0.01 * line[2] + 0.005);
        }
    }

    @Test
    public void testCollisions() {
        assertEquals(1242, pieces(kg(950 + 560)), 1);
        assertEquals(542, pieces(SATELLITE), 0.5);
        assertEquals(0.92, SATELLITE.si / pieces(SATELLITE), 0.005);
        Layer layer = new Layer(km(800), 500);
        assertEquals(10.2e6, 1 / layer.chancePerYear(), 0.05e6);
        assertEquals(0.11, 2296 * 500 * layer.chancePerYear(), 0.005);
    }

    @Test
    public void testTippingPoint() {
        double[][] expected = {{480, 0.15, 0.009, 113_900}, {550, 0.49, 0.028, 35_850}, {700, 4.5, 0.25, 4040}, {800, 14, 0.74, 1350},
                {900, 30, 1.55, 640}, {1000, 51, 2.54, 390}};
        for (double[] line : expected) {
            Layer layer = new Layer(km(line[0]), 1000);
            assertEquals(line[1], layer.yearsInLayer(), 0.015 * line[1]);
            assertEquals(line[2], layer.newPiecesPerPiece(), 0.05 * line[2]);
            assertEquals(line[3], layer.tippingPoint(), 0.02 * line[3]);
        }
    }

    @Test
    public void testChainReaction() {
        assertPieces(550, 912, 0, 0, 0);
        assertPieces(800, 912, 757, 358, 141);
        assertPieces(1000, 912, 1235, 4157, 18_951);
        // At the tipping point, nothing changes
        Layer layer = new Layer(km(900), (int) Math.round(new Layer(km(900), 1000).tippingPoint()));
        double[] pieces = simulate(layer, 100, true);
        assertEquals(1, pieces[100] / pieces[0], 0.01);
    }

    private static void assertPieces(double height, double... expected) {
        double[] pieces = simulate(new Layer(km(height), 1000), 100, true);
        int[] years = {0, 10, 50, 100};
        for (int i = 0; i < years.length; i++) {
            assertEquals(expected[i], pieces[years[i]], 1);
        }
    }

    @Test
    public void testDice() {
        int[] collisions = futures(new Layer(km(800), 1000), 1000);
        assertEquals(0, collisions[0]);
        assertEquals(2, collisions[500]);
        assertEquals(38, collisions[999]);
        assertEquals(302, Arrays.stream(collisions).filter(count -> count == 0).count());
    }

    @Test
    public void testLowerOrbit() {
        assertLess(76, Sun.QUIET);
        assertLess(71, Sun.AVERAGE);
        assertLess(64, Sun.ACTIVE);
        assertEquals(18.7, years(timeToFall(km(550), DEAD_SATELLITE, Sun.QUIET)), 0.05);
        assertEquals(4.4, years(timeToFall(km(480), DEAD_SATELLITE, Sun.QUIET)), 0.05);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(121_000, simulate(new Layer(km(1000), 1000), 200, false)[200], 500);
        assertEquals(5, years(timeToFall(km(590), DEAD_SATELLITE, Sun.AVERAGE)), 0.1);
        Junk withSail = new Junk(new Area(60, Area.Unit.m2), SATELLITE);
        assertEquals(18, years(timeToFall(km(800), withSail, Sun.AVERAGE)), 0.1);
        assertEquals(0.59, pieces(SATELLITE.scaleBy(0.5)) / pieces(SATELLITE), 0.005);
    }

    private static void assertLess(double percent, Sun sun) {
        double high = years(timeToFall(km(550), DEAD_SATELLITE, sun));
        double low = years(timeToFall(km(480), DEAD_SATELLITE, sun));
        assertEquals(percent, 100 * (1 - low / high), 0.5);
    }
}
