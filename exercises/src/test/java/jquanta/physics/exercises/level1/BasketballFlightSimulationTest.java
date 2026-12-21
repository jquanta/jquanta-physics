package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class BasketballFlightSimulationTest {

    /**
     * Throws the ball with the calculated speed and checks that it really drops through the hoop: at 8 meters distance it
     * should be 3.05 meters high, and on its way down.
     */
    @Test
    public void testScoringSpeedGoesThroughHoop() {
        for (int degrees = 25; degrees <= 75; degrees += 5) {
            Angle angle = new Angle(degrees, Angle.Unit.deg);
            Length startHeight = new Length(1.6, Length.Unit.m);
            Speed speed = BasketballFlightSimulation.calculateScoringSpeed(angle, startHeight);
            double[][] data = BasketballFlightSimulation.createModelAndOutput(angle, speed, startHeight);

            // Find the first point beyond the hoop
            int next = 0;
            while (data[0][next] < 8) next++;
            int previous = next - 1;

            // The hoop is between two points, so we calculate the height on the straight line that connects them
            double part = (8 - data[0][previous]) / (data[0][next] - data[0][previous]);
            double height = data[1][previous] + part * (data[1][next] - data[1][previous]);

            Assertions.assertEquals(3.05, height, 0.01, degrees + " deg: height at the hoop");
            Assertions.assertTrue(data[1][next] < data[1][previous], degrees + " deg: ball should be falling");
        }
    }

    /**
     * Throws the ball under 50 degrees, where it needs 9.7 m/s to score. A bit slower falls short, a bit faster flies over.
     */
    @Test
    public void testGoesThroughHoop() {
        Assertions.assertFalse(goesThroughHoopAt(5), "too slow to even reach the height of the hoop");
        Assertions.assertFalse(goesThroughHoopAt(9.2), "too short");
        Assertions.assertTrue(goesThroughHoopAt(9.7), "should score");
        Assertions.assertFalse(goesThroughHoopAt(10.2), "too far");
    }

    private static boolean goesThroughHoopAt(double metersPerSecond) {
        Angle angle = new Angle(50, Angle.Unit.deg);
        Speed speed = new Speed(metersPerSecond, Speed.Unit.m_s);
        Length startHeight = new Length(1.6, Length.Unit.m);

        return BasketballFlightSimulation.goesThroughHoop(
                BasketballFlightSimulation.createModelAndOutput(angle, speed, startHeight));
    }
}
