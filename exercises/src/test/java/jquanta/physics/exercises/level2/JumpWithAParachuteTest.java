package jquanta.physics.exercises.level2;

import jquanta.physics.exercises.level2.JumpWithAParachute.Jumper;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class JumpWithAParachuteTest {

    private static final Length MIDDLE = new Length(500, Length.Unit.m);
    private static final Duration SLOWLY = new Duration(3, Duration.Unit.s);

    @Test
    public void testDiameter() {
        Assertions.assertEquals(6.9, JumpWithAParachute.diameterFor(new Speed(5, Speed.Unit.m_s)).si, 0.001);
    }

    @Test
    public void testWithoutParachute() {
        Jumper end = JumpWithAParachute.jump(Length.ZERO, SLOWLY).getLast();
        Assertions.assertEquals(50.6, end.speed().si, 0.05);
        Assertions.assertEquals(23, end.time().si, 0.5);
    }

    @Test
    public void testOpenAtOnce() {
        List<Jumper> jump = JumpWithAParachute.jump(MIDDLE, Duration.ZERO);
        Assertions.assertEquals(4.9, jump.getLast().speed().si, 0.05);
        Assertions.assertEquals(116, jump.getLast().time().si, 0.5);
        Assertions.assertEquals(106, JumpWithAParachute.highestLoad(jump), 1);
    }

    @Test
    public void testOpenSlowly() {
        Assertions.assertEquals(7, JumpWithAParachute.highestLoad(JumpWithAParachute.jump(MIDDLE, SLOWLY)), 0.2);
    }

    @Test
    public void testSmallerStepsGiveTheSameAnswers() {
        Duration small = new Duration(0.001, Duration.Unit.s);
        for (Duration openingTime : List.of(Duration.ZERO, SLOWLY)) {
            List<Jumper> normal = JumpWithAParachute.jump(MIDDLE, openingTime);
            List<Jumper> precise = JumpWithAParachute.jump(MIDDLE, openingTime, small);
            Assertions.assertEquals(precise.getLast().speed().si, normal.getLast().speed().si, 0.01);
            Assertions.assertEquals(JumpWithAParachute.highestLoad(precise), JumpWithAParachute.highestLoad(normal), 0.1);
        }
    }

    @Test
    public void testLowestOpening() {
        Length lowest = JumpWithAParachute.lowestOpening(SLOWLY);
        Length tooLow = lowest.subtract(new Length(10, Length.Unit.m));

        Assertions.assertEquals(47, lowest.si, 1);
        Assertions.assertEquals(8, JumpWithAParachute.jump(tooLow, SLOWLY).getLast().speed().si, 0.1);
    }
}
