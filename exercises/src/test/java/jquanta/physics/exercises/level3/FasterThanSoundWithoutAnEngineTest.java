package jquanta.physics.exercises.level3;

import jquanta.physics.earth.Atmosphere;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.physics.exercises.level3.FasterThanSoundWithoutAnEngine.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class FasterThanSoundWithoutAnEngineTest {

    @Test
    public void testWithoutAir() {
        List<Jumper> vacuum = jump(NO_AIR, NO_AIR);
        assertEquals(9.70, gravity(START).si, 0.005);
        assertEquals(38.9, firstAtSpeed(vacuum, REAL_TOP_SPEED).time().si, 0.05);
        assertEquals(1749, kmPerHour(at(vacuum, seconds(50)).speed()), 1);
        assertEquals(3034, kmPerHour(vacuum.getLast().speed()), 1);
        assertEquals(87, vacuum.getLast().time().si, 0.5);
    }

    @Test
    public void testSpeedOfSound() {
        assertSound(1136, 39);
        assertSound(1086, 30);
        assertSound(1062, 20);
        assertSound(1063, 11);
        assertSound(1225, 0);
    }

    private static void assertSound(double expected, double km) {
        assertEquals(expected, kmPerHour(Atmosphere.speedOfSound(new Length(km, Length.Unit.km))), 0.6);
    }

    @Test
    public void testDragArea() {
        assertJump(0.4, 33.0, 1474, 53.9, 75.3);
        assertJump(0.5, 33.4, 1409, 52.3, 72.3);
        assertJump(0.6, 33.8, 1357, 51.0, 69.6);
        assertJump(0.7, 34.2, 1312, 49.9, 67.1);
        assertJump(0.8, 34.7, 1274, 48.9, 64.7);
    }

    private static void assertJump(double area, double machOne, double topSpeed, double topTime, double below) {
        List<Jumper> jump = jump(squareMeters(area), squareMeters(area));
        assertEquals(machOne, supersonic(jump).getFirst().time().si, 0.06);
        assertEquals(topSpeed, kmPerHour(fastest(jump).speed()), 0.6);
        assertEquals(topTime, fastest(jump).time().si, 0.06);
        assertEquals(below, supersonic(jump).getLast().time().si, 0.06);
    }

    @Test
    public void testSupersonicWindow() {
        List<Jumper> jump = jump(HEAD_DOWN, ON_HIS_BELLY);
        assertEquals(33.6, km(supersonic(jump).getFirst()), 0.05);
        assertEquals(27.5, km(fastest(jump)), 0.05);
        assertEquals(1.26, fastest(jump).mach(), 0.005);
        assertEquals(21.1, km(supersonic(jump).getLast()), 0.05);
    }

    @Test
    public void testBraking() {
        List<Jumper> jump = jump(HEAD_DOWN, ON_HIS_BELLY);
        Jumper hardest = hardestBraking(jump);
        assertEquals(1.69, inG(hardest.braking(HEAD_DOWN)), 0.005);
        assertEquals(70, hardest.time().si, 0.5);
        assertEquals(20.9, km(hardest), 0.05);
        assertEquals(0.012, inG(at(jump, seconds(10)).braking(HEAD_DOWN)), 0.0005);
        assertEquals(0.06, inG(at(jump, seconds(20)).braking(HEAD_DOWN)), 0.005);
    }

    @Test
    public void testWholeFall() {
        Jumper end = jump(HEAD_DOWN, ON_HIS_BELLY).getLast();
        assertEquals(262, end.time().si, 0.5);
        assertEquals(195, kmPerHour(end.speed()), 1);
    }

    @Test
    public void testLowestSupersonicStart() {
        assertEquals(32.5, lowestSupersonicStart().getInUnit(Length.Unit.km), 0.05);
    }

    @Test
    public void testJumpOnMars() {
        // The air on the ground of Mars is as thin as that on Earth at 31 km
        assertEquals(MARS_AIR.si, Atmosphere.density(new Length(31, Length.Unit.km)).si, 0.0005);
        List<Jumper> mars = jumpOnMars();
        assertEquals(830, kmPerHour(SOUND_ON_MARS), 1);
        Jumper sound = firstAtSpeed(mars, SOUND_ON_MARS);
        assertEquals(64, sound.time().si, 0.5);
        assertEquals(31.6, km(sound), 0.05);
        assertEquals(1400, kmPerHour(mars.getLast().speed()), 50);
    }

    @Test
    public void testOtherSteps() {
        assertEquals(1357, kmPerHour(topSpeed(STEP)), 0.6);
        assertEquals(1360, kmPerHour(topSpeed(seconds(1))), 0.6);
    }

    private static double km(Jumper jumper) {
        return jumper.height().getInUnit(Length.Unit.km);
    }
}
