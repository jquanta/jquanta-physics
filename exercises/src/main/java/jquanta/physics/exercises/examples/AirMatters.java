package jquanta.physics.exercises.examples;

import jquanta.common.Rounded;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.PhysicalConstants;
import jquanta.physics.mechanics.Kinematics;
import jquanta.physics.simulation.Ball;
import jquanta.physics.simulation.Flight;
import org.djunits.quantity.*;

import java.util.Map;
import java.util.TreeMap;

/**
 * Example: the formula for a throw forgets the air. How much does that matter?
 *
 * Guess first: which of these balls gets the furthest, if you shoot them all away at 100 km/h?
 */
public class AirMatters {

    private static final Speed SPEED = new Speed(100, Speed.Unit.km_h);
    private static final Angle ANGLE = new Angle(45, Angle.Unit.deg);

    public static void main(String[] args) {
        Map<String, Ball> balls = new TreeMap<>(Map.of(
                "Basketball", ball(620, 12),
                "Football", ball(430, 11),
                "Table tennis ball", ball(2.7, 2)));

        System.out.println("The formula, without air: " + Rounded.text(Kinematics.lengthOfThrow(SPEED, ANGLE), Length.Unit.m));

        SimpleChart chart = new SimpleChart("The same throw, with air");
        balls.forEach((name, ball) -> {
            var flight = Flight.simulate(ball, SPEED, ANGLE, Length.ZERO);
            flight.forEach(snapshot -> chart.addPoint(name, snapshot.distance(), snapshot.height()));
            System.out.println(name + ": " + Rounded.text(flight.getLast().distance(), Length.Unit.m));
        });

        // Without air, the ball does not care what it is made of
        Flight.simulate(balls.get("Football"), SPEED, ANGLE, Length.ZERO, Density.ZERO,
                        PhysicalConstants.EARTH_GRAVITY)
                .forEach(snapshot -> chart.addPoint("Without air", snapshot.distance(), snapshot.height()));

        chart.show();
    }

    private static Ball ball(double grams, double radiusInCm) {
        return new Ball(new Mass(grams, Mass.Unit.g), new Length(radiusInCm, Length.Unit.cm), 0.5);
    }
}
