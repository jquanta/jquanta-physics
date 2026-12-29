package jquanta.physics.exercises.level3;

import jquanta.physics.structures.Brace;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.physics.exercises.level3.QuestionTheEngineer.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class QuestionTheEngineerAnswersTest {

    private static final Force PUSH = push(STORM);

    @Test
    public void testStep1() {
        assertEquals(137, STORM.getInUnit(Speed.Unit.km_h), 0.5);
        assertEquals(903, pressure(STORM).si, 0.6);
        assertEquals(8.41, mega(PUSH), 0.005);
        assertEquals(858, PUSH.si / 9.81 / 1000, 0.5);
    }

    @Test
    public void testStep2() {
        assertEquals(23.9, TOWER.braceSideways().si, 1e-9);
        assertEquals(39.9, TOWER.braceLength().si, 0.05);
        assertEquals(3.51, mega(perBrace(PUSH)), 0.005);
    }

    @Test
    public void testStep3() {
        for (Brace brace : Brace.ALL) {
            assertEquals(3.51, Math.abs(mega(force(brace, FACE, PUSH))), 0.005);
        }
        assertEquals(4, Brace.ALL.stream().filter(brace -> force(brace, FACE, PUSH).gt0()).count());
        List<Double> corner = Brace.ALL.stream().map(brace -> Math.abs(mega(force(brace, CORNER, PUSH)))).toList();
        assertEquals(4, corner.stream().filter(force -> force < 1e-6).count());
        assertEquals(4, corner.stream().filter(force -> Math.abs(force - 4.97) < 0.005).count());
        assertEquals(45, worst().getInUnit(Angle.Unit.deg), 1e-9);
        assertEquals(Math.sqrt(2), strongest(CORNER, PUSH).divide(strongest(FACE, PUSH)).si, 1e-9);
        assertNotNull(directionChart());
    }

    @Test
    public void testStep4() {
        Force face = joint(strongest(FACE, PUSH));
        Force corner = joint(strongest(CORNER, PUSH));
        assertEquals(0.91, mega(face), 0.005);
        assertEquals(2.37, mega(corner), 0.005);
        assertEquals(1.59, corner.divide(face).si - 1, 0.005);
    }

    @Test
    public void testStep5() {
        assertEquals(143, breaksAt(FACE).getInUnit(Speed.Unit.km_h), 0.5);
        assertEquals(120, breaksAt(CORNER).getInUnit(Speed.Unit.km_h), 0.5);
    }

    @Test
    public void testStep6() {
        row(16, "6.3%", "47.6%", "96.0%");
        row(55, "1.8%", "16.8%", "60.0%");
        row(700, "0.1%", "1.4%", "6.9%");
    }

    private static void row(double onceInYears, String one, String ten, String fifty) {
        assertEquals(one, chance(onceInYears, 1).toString());
        assertEquals(ten, chance(onceInYears, 10).toString());
        assertEquals(fifty, chance(onceInYears, 50).toString());
    }

    @Test
    public void testStep7() {
        double left = 4.35 / 6.58;
        assertEquals(0.66, left, 0.005);
        Force brace = strongest(CORNER, PUSH.scaleBy(left));
        assertEquals(0.93, brace.divide(strongest(FACE, PUSH)).si, 0.0051);
        assertEquals(0.75, joint(brace).divide(joint(strongest(FACE, PUSH))).si, 0.005);
    }

    @Test
    public void testExtraChallenges() {
        double face = mega(strongest(FACE, PUSH)) - 2;
        double corner = mega(strongest(CORNER, PUSH)) - 2;
        assertEquals(2.97, corner, 0.005);
        assertEquals(0.96, corner / face - 1, 0.005);
        for (int from = 0; from < 360; from += 15) {
            assertEquals(0, outOfBalance(degrees(from)), 1e-6);
            double along = strongestAlong(degrees(from));
            assertTrue(along <= strongestAlong(FACE) + 1e-9);
        }
    }

    private static double strongestAlong(Angle from) {
        return Brace.ALL.stream().mapToDouble(brace -> brace.along(from)).max().orElseThrow();
    }
}
