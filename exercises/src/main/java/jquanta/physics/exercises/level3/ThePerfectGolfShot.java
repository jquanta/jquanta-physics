package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleAnimation;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.PhysicalConstants;
import jquanta.physics.matter.Fluids;
import jquanta.physics.matter.Material;
import jquanta.physics.mechanics.Kinematics;
import jquanta.physics.simulation.Ball;
import jquanta.physics.simulation.Flight;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * Solution of the exercise in exercises/docs/level-3/2_the_perfect_golf_shot.
 */
public class ThePerfectGolfShot {

    static final Ball SMOOTH = golfBall(0.5);
    static final Ball DIMPLED = golfBall(0.25);
    static final Speed HARD = metersPerSecond(70);
    static final double SPIN = 0.15;
    static final Speed NO_WIND = Speed.ZERO;
    static final Speed REAL_SPEED = metersPerSecond(62.6);
    static final double REAL_ANGLE = 13.2;
    static final double REAL_DISTANCE = 199;
    private static final Duration STEP = new Duration(0.01, Duration.Unit.s);

    /** Where the ball is at one moment, and how fast it goes. */
    record Snapshot(Duration time, Length distance, Length height, Speed forward, Speed up) {
    }

    public static void main(String[] args) {
        // Step 1 and 2: the library can do this
        print("Without air", angle -> Kinematics.lengthOfThrow(HARD, degrees(angle)).si);
        print("Smooth ball", angle -> Flight.simulate(SMOOTH, HARD, degrees(angle), Length.ZERO).getLast().distance().si);
        print("Dimples", angle -> Flight.simulate(DIMPLED, HARD, degrees(angle), Length.ZERO).getLast().distance().si);

        // Step 3 and 4: our own simulation, with spin
        print("Our own, without spin", angle -> distance(HARD, angle, 0, NO_WIND));
        print("Dimples and spin", angle -> distance(HARD, angle, SPIN, NO_WIND));

        // Step 5
        print("Wind against", angle -> distance(HARD, angle, SPIN, metersPerSecond(-10)));
        print("Wind from behind", angle -> distance(HARD, angle, SPIN, metersPerSecond(10)));

        // Step 6
        double hole = 150;
        double gentlest = best(angle -> -speedToReach(hole, angle), 5, 60);
        System.out.printf("The hole: %.1f degrees and %.2f m/s%n", gentlest, speedToReach(hole, gentlest));

        // Step 7: the average shot of a professional player in the LPGA
        double realLift = liftToReach(REAL_DISTANCE, REAL_SPEED, REAL_ANGLE);
        System.out.printf("With our lift, the shot of a professional gets to %.0f m. For %.0f m, the lift must be %.2f%n",
                distance(REAL_SPEED, REAL_ANGLE, SPIN, NO_WIND), REAL_DISTANCE, realLift);
        print("Best shot with that lift", angle -> distance(HARD, angle, realLift, NO_WIND));

        // Step 8
        SimpleChart chart = new SimpleChart("The best angle for every ball");
        Flight.simulate(SMOOTH, HARD, degrees(36), Length.ZERO)
                .forEach(snapshot -> chart.addPoint("Smooth, 36 degrees", snapshot.distance(), snapshot.height()));
        Flight.simulate(DIMPLED, HARD, degrees(38), Length.ZERO)
                .forEach(snapshot -> chart.addPoint("Dimples, 38 degrees", snapshot.distance(), snapshot.height()));
        fly(HARD, 24, SPIN, NO_WIND)
                .forEach(snapshot -> chart.addPoint("Dimples and spin, 24 degrees", snapshot.distance(), snapshot.height()));
        chart.show();

        // Step 9
        SimpleAnimation animation = new SimpleAnimation("The best angle for every ball");
        Flight.simulate(SMOOTH, HARD, degrees(36), Length.ZERO)
                .forEach(snapshot -> animation.addPoint("Smooth", snapshot.time(), snapshot.distance(), snapshot.height()));
        Flight.simulate(DIMPLED, HARD, degrees(38), Length.ZERO)
                .forEach(snapshot -> animation.addPoint("Dimples", snapshot.time(), snapshot.distance(), snapshot.height()));
        fly(HARD, 24, SPIN, NO_WIND)
                .forEach(snapshot -> animation.addPoint("Dimples, spin", snapshot.time(), snapshot.distance(), snapshot.height()));
        animation.show();
    }

    /** Follows the ball until it lands. The spin pushes it up, at a right angle to the direction in which it flies. */
    static List<Snapshot> fly(Speed speed, double angle, double lift, Speed wind) {
        List<Snapshot> flight = new ArrayList<>();
        Snapshot now = new Snapshot(Duration.ZERO, Length.ZERO, Length.ZERO,
                Kinematics.horizontalSpeed(speed, degrees(angle)), Kinematics.verticalSpeed(speed, degrees(angle)));
        flight.add(now);

        do {
            now = next(now, lift, wind);
            flight.add(now);
        } while (now.height().gt0());
        return flight;
    }

    private static Snapshot next(Snapshot now, double lift, Speed wind) {
        // What counts is the speed through the air
        Speed forward = now.forward().subtract(wind);
        Speed total = metersPerSecond(Math.hypot(forward.si, now.up().si));
        double cos = forward.divide(total).si;
        double sin = now.up().divide(total).si;

        Acceleration brake = airForce(total, DIMPLED.dragCoefficient()).divide(DIMPLED.mass());
        Acceleration push = airForce(total, lift).divide(DIMPLED.mass());

        Acceleration faster = brake.scaleBy(-cos).subtract(push.scaleBy(sin));
        Acceleration higher = brake.scaleBy(-sin).add(push.scaleBy(cos)).subtract(PhysicalConstants.EARTH_GRAVITY);

        Speed newForward = now.forward().add(faster.multiply(STEP));
        Speed newUp = now.up().add(higher.multiply(STEP));

        // The average of the old and the new speed is more precise than only one of them
        return new Snapshot(
                now.time().add(STEP),
                now.distance().add(now.forward().add(newForward).scaleBy(0.5).multiply(STEP)),
                now.height().add(now.up().add(newUp).scaleBy(0.5).multiply(STEP)),
                newForward, newUp);
    }

    /** Drag and lift have the same formula, only with another coefficient. */
    private static Force airForce(Speed speed, double coefficient) {
        return Fluids.drag(Material.AIR.density(), speed, DIMPLED.frontalArea(), coefficient);
    }

    /** How many meters the ball flies. The last step ends below the ground, so we look where in between it landed. */
    static double distance(Speed speed, double angle, double lift, Speed wind) {
        List<Snapshot> flight = fly(speed, angle, lift, wind);
        Snapshot below = flight.getLast();
        Snapshot above = flight.get(flight.size() - 2);
        double part = above.height().divide(above.height().subtract(below.height())).si;
        return above.distance().add(below.distance().subtract(above.distance()).scaleBy(part)).si;
    }

    /**
     * Finds where a hill has its top. It compares two points. The top cannot be on the outer side of the lowest one, so that part
     * can go, and it starts again with the rest.
     */
    static double best(DoubleUnaryOperator hill, double from, double to) {
        while (to - from > 0.01) {
            double left = from + (to - from) / 3;
            double right = to - (to - from) / 3;
            if (hill.applyAsDouble(left) < hill.applyAsDouble(right)) {
                from = left;
            } else {
                to = right;
            }
        }
        return (from + to) / 2;
    }

    /** The speed in m/s that brings the ball exactly this far. */
    static double speedToReach(double meters, double angle) {
        return search(speed -> distance(metersPerSecond(speed), angle, SPIN, NO_WIND), meters, 0, 200);
    }

    /** The lift coefficient that brings the ball exactly this far. */
    static double liftToReach(double meters, Speed speed, double angle) {
        return search(lift -> distance(speed, angle, lift, NO_WIND), meters, 0, 0.4);
    }

    /** Finds where a line that goes up reaches this value. Each time, it halves the range in which the answer must be. */
    static double search(DoubleUnaryOperator line, double value, double tooLow, double tooHigh) {
        while (tooHigh - tooLow > 0.0001) {
            double middle = (tooLow + tooHigh) / 2;
            if (line.applyAsDouble(middle) < value) {
                tooLow = middle;
            } else {
                tooHigh = middle;
            }
        }
        return tooHigh;
    }

    private static void print(String name, DoubleUnaryOperator distance) {
        double angle = best(distance, 1, 89);
        System.out.printf("%s: %.1f degrees, %.1f m (45 degrees: %.1f m)%n",
                name, angle, distance.applyAsDouble(angle), distance.applyAsDouble(45));
    }

    private static Ball golfBall(double dragCoefficient) {
        return new Ball(new Mass(45.9, Mass.Unit.g), new Length(21.3, Length.Unit.mm), dragCoefficient);
    }

    private static Angle degrees(double degrees) {
        return new Angle(degrees, Angle.Unit.deg);
    }

    private static Speed metersPerSecond(double speed) {
        return new Speed(speed, Speed.Unit.m_s);
    }
}
