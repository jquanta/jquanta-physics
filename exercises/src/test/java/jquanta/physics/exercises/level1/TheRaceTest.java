package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Checks your methods in TheRace. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class TheRaceTest {

    private static final Length TRACK = new Length(100, Length.Unit.m);
    private static final Speed SLOW = new Speed(5, Speed.Unit.m_s);
    private static final Speed FAST = new Speed(10, Speed.Unit.m_s);

    @Disabled("Step 1: remove this line")
    @Test
    public void testAverageSpeed() {
        Speed speed = TheRace.averageSpeed(TRACK, new Duration(20, Duration.Unit.s));

        Assertions.assertNotNull(speed, "averageSpeed still returns null");
        Assertions.assertEquals(5, speed.si, 0.001);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testTimeToFinish() {
        Duration time = TheRace.timeToFinish(TRACK, SLOW);

        Assertions.assertNotNull(time, "timeToFinish still returns null");
        Assertions.assertEquals(20, time.si, 0.001);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testDistanceCovered() {
        Length distance = TheRace.distanceCovered(SLOW, new Duration(3, Duration.Unit.s));

        Assertions.assertNotNull(distance, "distanceCovered still returns null");
        Assertions.assertEquals(15, distance.si, 0.001);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testHeadStart() {
        // The fast runner needs 10 seconds. The slow runner covers 50 meters in that time, so misses the other 50 meters.
        Length headStart = TheRace.headStart(SLOW, FAST, TRACK);

        Assertions.assertNotNull(headStart, "headStart still returns null");
        Assertions.assertEquals(50, headStart.si, 0.001);
    }
}
