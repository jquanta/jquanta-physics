package jquanta.physics.structures;

import org.djunits.quantity.Angle;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PointedDomeTest {

    private static final PointedDome FLORENCE = PointedDome.FLORENCE;

    @Test
    public void testBottom() {
        assertEquals(FLORENCE.span().si() / 2, FLORENCE.fromTheMiddle(Angle.ZERO).si(), 1e-9);
        assertEquals(0, FLORENCE.height(Angle.ZERO).si(), 1e-9);
    }

    /** Articles about this dome say that the bricks at the top slope about 60 degrees. */
    @Test
    public void testTop() {
        Angle top = FLORENCE.steepest();
        assertEquals(60, Math.toDegrees(top.si()), 4);
        assertEquals(2.9, FLORENCE.fromTheMiddle(top).si(), 1e-9);
    }

    /** A radius of half the span is a half ball. */
    @Test
    public void testHalfBall() {
        Length ten = new Length(10, Length.Unit.m);
        PointedDome ball = new PointedDome(ten, ten.scaleBy(0.5), Length.ZERO, new Mass(1, Mass.Unit.t));
        assertEquals(90, Math.toDegrees(ball.steepest().si()), 1e-9);
        assertEquals(5, ball.height(ball.steepest()).si(), 1e-9);
        assertThrows(IllegalArgumentException.class,
                () -> new PointedDome(ten, ten.scaleBy(0.4), Length.ZERO, new Mass(1, Mass.Unit.t)));
    }
}
