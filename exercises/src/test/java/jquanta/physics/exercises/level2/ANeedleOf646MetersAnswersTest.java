package jquanta.physics.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static jquanta.physics.exercises.level2.ANeedleOf646Meters.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class ANeedleOf646MetersAnswersTest {

    @Test
    public void testStep1() {
        // The Eiffel Tower is 330 meters high
        assertEquals(1.96, HEIGHT.si / 330, 0.005, "Almost twice as high");
        assertEquals(4.12, weight().si / 1e6, 0.005);
        double foot = weight().si / steel(WALL_AT_THE_FOOT).si / 1e6;
        assertEquals(61, foot, 0.5);
        assertEquals(3.9, 235 / foot, 0.05);
    }

    @Test
    public void testStep2() {
        assertEquals(443, steel(WALL_ON_AVERAGE).si * 1e4, 0.5);
        assertEquals(0.170, spread(), 0.0005);
        assertEquals(1090, spread() / oneBar(), 5);
        assertEquals(24, 200 * Math.sqrt(steel(WALL_ON_AVERAGE).si / Math.PI), 0.5);
    }

    @Test
    public void testStep3() {
        assertEquals(353, tallest(spread()).si, 0.5);
        assertEquals(34, tallest(oneBar()).si, 0.5);
    }

    @Test
    public void testStep4() {
        double[] limits = {23.8, 19.4, 27.9, 27.9, 27.9};
        double[] weights = {4.1, 3.3, 2.5, 1.8, 1.0};
        double[] times = {5.8, 5.8, 11.2, 15.8, 26.6};
        List<Piece> pieces = pieces(CABLES);
        for (int i = 0; i < 5; i++) {
            assertEquals(limits[i], limit(pieces.get(i).length()).si / 1e6, 0.06);
            assertEquals(weights[i], above(pieces.get(i).from()).si / 1e6, 0.06);
            assertEquals(times[i], safety(pieces.get(i)), 0.06);
        }
        assertNotNull(chart());
        // On the chart, a piece of 293 meters can carry exactly the whole mast
        assertEquals(weight().si, limit(meters(293)).si, 0.01e6);
    }

    @Test
    public void testStep5() {
        assertEquals(0, sideways(0, 120, 240), 1);
        assertEquals(300_000, sideways(0, 120), 1);
        List<Length> oneLess = new ArrayList<>(CABLES);
        oneLess.remove(1);
        assertEquals(1.7, safety(pieces(oneLess).get(1)), 0.05);
        assertEquals(247, pieces(oneLess).get(1).length().si, 1);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(222, tallest(spread() / 4).si, 0.5);
        assertEquals(0.8, safety(pieces(List.of(meters(323))).getFirst()), 0.05);
    }
}
