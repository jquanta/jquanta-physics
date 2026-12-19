package stevin.physics.simulation;

import org.djunits.quantity.Acceleration;
import org.djunits.quantity.Angle;
import org.djunits.quantity.Density;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;
import org.djunits.quantity.def.Quantity;
import stevin.physics.PhysicalConstants;
import stevin.physics.internal.Root;
import stevin.physics.matter.Fluids;
import stevin.physics.matter.Material;
import stevin.physics.mechanics.Kinematics;

import java.util.ArrayList;
import java.util.List;

/**
 * Follows a ball through the air in small steps, until it hits the ground.
 *
 * The formulas in {@link Kinematics} give the answer at once, but they forget the air. With air there is no simple formula: the drag
 * depends on the speed, and the speed changes all the time. So we do it like a computer game. We pretend that nothing
 * changes during a very short time, calculate where the ball is after that, and start again.
 */
public final class Flight {

    private static final Duration LONGEST_STEP = new Duration(5, Duration.Unit.ms);

    /** Where the ball is at one moment, and how fast it goes. A negative speedUp means that it falls. */
    public record Moment(Duration time, Length distance, Length height, Speed speedForward, Speed speedUp) {

        /** The speed in the direction in which the ball flies. */
        public Speed speed() {
            return Root.square(speedForward.multiply(speedForward).add(speedUp.multiply(speedUp)), Speed.Unit.m_s);
        }
    }

    private Flight() {
    }

    /** Throws a ball on Earth. The last moment in the list is the landing. */
    public static List<Moment> simulate(Ball ball, Speed speed, Angle angle, Length startHeight) {
        return simulate(ball, speed, angle, startHeight, Material.AIR.density(), PhysicalConstants.EARTH_GRAVITY);
    }

    /**
     * Throws a ball anywhere. The last moment in the list is the landing.
     *
     * @param air the density of the air. On the Moon it is Density.ZERO
     */
    public static List<Moment> simulate(Ball ball, Speed speed, Angle angle, Length startHeight, Density air,
                                        Acceleration gravity) {
        if (!gravity.gt0()) {
            throw new IllegalArgumentException("Without gravity, the ball never lands");
        }
        if (startHeight.lt0()) {
            throw new IllegalArgumentException("The ball cannot start below the ground: " + startHeight);
        }

        List<Moment> flight = new ArrayList<>();
        Moment now = new Moment(Duration.ZERO, Length.ZERO, startHeight,
                Kinematics.horizontalSpeed(speed, angle), Kinematics.verticalSpeed(speed, angle));
        flight.add(now);

        while (true) {
            Moment next = next(now, ball, air, gravity);
            if (next.height().lt0()) {
                flight.add(landing(now, next));
                return flight;
            }
            flight.add(next);
            now = next;
        }
    }

    /**
     * Calculates the next moment. We first look where the ball is halfway, and use the drag and speed from there for the whole step.
     * They are closer to the average than those at the start.
     */
    private static Moment next(Moment now, Ball ball, Density air, Acceleration gravity) {
        Duration step = step(now, ball, air);
        Moment halfway = move(now, now, step.scaleBy(0.5), ball, air, gravity);
        return move(now, halfway, step, ball, air, gravity);
    }

    /** The air stops a light ball, like a balloon, very quickly. Then we take smaller steps, or the answer would be nonsense. */
    private static Duration step(Moment now, Ball ball, Density air) {
        Acceleration brake = brake(now, now.speed(), ball, air);
        if (brake.eq0()) {
            return LONGEST_STEP;
        }
        Duration timeToStop = now.speed().divide(brake);
        return Quantity.min(LONGEST_STEP, timeToStop.scaleBy(0.1));
    }

    private static Moment move(Moment from, Moment average, Duration step, Ball ball, Density air, Acceleration gravity) {
        Acceleration brakeForward = brake(average, average.speedForward(), ball, air);
        Acceleration brakeUp = brake(average, average.speedUp(), ball, air).add(gravity);

        return new Moment(from.time().add(step),
                from.distance().add(average.speedForward().multiply(step)),
                from.height().add(average.speedUp().multiply(step)),
                from.speedForward().subtract(brakeForward.multiply(step)),
                from.speedUp().subtract(brakeUp.multiply(step)));
    }

    /** How much the air slows the ball down in one direction. */
    private static Acceleration brake(Moment moment, Speed direction, Ball ball, Density air) {
        Speed speed = moment.speed();
        if (speed.eq0()) {
            return Acceleration.ZERO;
        }
        Acceleration whole = Fluids.drag(air, speed, ball.frontalArea(), ball.dragCoefficient()).divide(ball.mass());
        return whole.scaleBy(direction.divide(speed).si);
    }

    /** The last step ends below the ground, so we calculate where in between the ball hits it. */
    private static Moment landing(Moment above, Moment below) {
        double part = above.height().divide(above.height().subtract(below.height())).si;

        return new Moment(
                above.time().add(below.time().subtract(above.time()).scaleBy(part)),
                above.distance().add(below.distance().subtract(above.distance()).scaleBy(part)),
                Length.ZERO,
                above.speedForward().add(below.speedForward().subtract(above.speedForward()).scaleBy(part)),
                above.speedUp().add(below.speedUp().subtract(above.speedUp()).scaleBy(part)));
    }
}
