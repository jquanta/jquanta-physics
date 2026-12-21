package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Checks your methods in Basketball. On this branch, the tests are all switched on.
 */
public class BasketballTest {

    private static final Speed TEN_METERS_PER_SECOND = new Speed(10, Speed.Unit.m_s);

    @Test
    public void testHeightAtHoop() {
        Length height = Basketball.heightAtHoop(TEN_METERS_PER_SECOND, new Angle(45, Angle.Unit.deg));

        Assertions.assertNotNull(height, "heightAtHoop still returns null");
        Assertions.assertEquals(3.33, height.si, 0.03);
    }

    @Test
    public void testHeightAtHoopWithASteepThrow() {
        Length height = Basketball.heightAtHoop(TEN_METERS_PER_SECOND, new Angle(60, Angle.Unit.deg));

        Assertions.assertNotNull(height, "heightAtHoop still returns null");
        Assertions.assertEquals(2.91, height.si, 0.03, "are the sine and the cosine in the right place?");
    }

    @Test
    public void testScoringSpeed() {
        Speed speed = Basketball.scoringSpeed(new Angle(60, Angle.Unit.deg));

        Assertions.assertNotNull(speed, "scoringSpeed still returns null");
        Assertions.assertEquals(10.1, speed.si, 0.1);
    }
}
