package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.mechanics.AngularMotion;
import jquanta.physics.mechanics.Rotation;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-2/16_why_does_a_fidget_spinner_stop.
 */
public class WhyDoesAFidgetSpinnerStop {

    /** The spinner of Rhett Allain: rounds per second at the start, and how much it slowed down every second. */
    static final Frequency START = new Frequency(20.14, Frequency.Unit.Hz);
    static final AngularAcceleration SLOWING_DOWN = new AngularAcceleration(-1.346, AngularAcceleration.Unit.rad_s2);

    /** Our spinner: in each of its three arms, a steel ball bearing of 10.9 grams, 2.6 cm from the middle. */
    static final Mass WEIGHT = new Mass(10.9, Mass.Unit.g);
    static final int WEIGHTS = 3;
    static final Length ARM = new Length(2.6, Length.Unit.cm);

    /** Our model: the ball bearing slows it down evenly, and the air slows it down more when it goes faster. */
    static final AngularAcceleration FRICTION = new AngularAcceleration(0.7, AngularAcceleration.Unit.rad_s2);
    static final AngularAcceleration DRAG_AT_100 = new AngularAcceleration(3.0, AngularAcceleration.Unit.rad_s2);
    static final AngularVelocity HUNDRED = radiansPerSecond(100);

    /** A phone that films slow motion at 240 frames per second. */
    static final Frequency SLOW_MOTION = new Frequency(240, Frequency.Unit.Hz);

    private static final Duration STEP = new Duration(0.01, Duration.Unit.s);

    /** One point of the measurement, or one moment of the model: the time, the angular velocity, and the angle so far. */
    record Moment(Duration time, AngularVelocity speed, Angle angle) {
    }

    /** The spinner in Szeged, read from the graph of the measurement: every 10 seconds, and when it stopped. */
    static final List<Moment> MEASURED = measured(
            new double[] {0, 10, 20, 30, 40, 50, 60, 70, 79},
            new double[] {110, 77, 55, 41, 31, 24, 17, 10, 2});

    public static void main(String[] args) {
        // Step 1
        AngularVelocity start = AngularMotion.angularVelocity(START);
        System.out.println("At the start: " + start.format(AngularVelocity.Unit.rad_s) + ", that is "
                + START.format(Frequency.Unit.rpm));
        System.out.println("The weights move at " + weightSpeed().format(Speed.Unit.m_s) + ", that is "
                + weightSpeed().format(Speed.Unit.km_h));

        // Step 2 and 3
        Duration spinTime = AngularMotion.timeToStop(start, SLOWING_DOWN);
        System.out.println("It stops after " + spinTime.format(Duration.Unit.s));
        Angle angle = AngularMotion.angleTurned(start, AngularVelocity.ZERO, spinTime);
        System.out.printf("It turns %s, that is %.1f rounds%n", angle.format(Angle.Unit.rad), AngularMotion.rounds(angle));

        // Step 4
        System.out.printf("Moment of inertia: %.7f kg m2%n", momentOfInertia().si);
        Torque friction = AngularMotion.torque(momentOfInertia(), SLOWING_DOWN);
        System.out.println("Torque of the friction: " + friction.format(Torque.Unit.Nm) + ", like a force of "
                + Rotation.forceForTorque(friction.abs(), ARM).format(Force.Unit.N) + " at the weights");
        System.out.println("Energy at the start: " + AngularMotion.rotationalEnergy(momentOfInertia(), start)
                .format(Energy.Unit.mJ) + ", taken away by the friction: "
                + AngularMotion.work(friction, angle).abs().format(Energy.Unit.mJ));

        // Step 5
        System.out.println("Slowing down in the first 10 s: " + slowingDown(0, 1).format(AngularAcceleration.Unit.rad_s2));
        System.out.println("Slowing down in the last 10 s: " + slowingDown(6, 7).format(AngularAcceleration.Unit.rad_s2));
        System.out.println("Slowing down on average: " + averageSlowingDown().format(AngularAcceleration.Unit.rad_s2));

        // Step 6
        List<Moment> constant = spinConstant(MEASURED.getFirst().speed(), averageSlowingDown());
        List<Moment> withDrag = spin(MEASURED.getFirst().speed(), true);
        System.out.printf("Measured: %.0f rounds. Constant: %.0f rounds in %s. Friction and air drag: %.0f rounds in %s%n",
                rounds(MEASURED), rounds(constant), constant.getLast().time().format(Duration.Unit.s), rounds(withDrag),
                withDrag.getLast().time().format(Duration.Unit.s));
        chart(constant, withDrag).show();

        // Extra challenges
        AngularVelocity twice = start.scaleBy(2);
        Duration twiceTime = AngularMotion.timeToStop(twice, SLOWING_DOWN);
        System.out.printf("Twice as fast: %s, %.0f rounds, %s%n", twiceTime.format(Duration.Unit.s),
                AngularMotion.rounds(AngularMotion.angleTurned(twice, AngularVelocity.ZERO, twiceTime)),
                AngularMotion.rotationalEnergy(momentOfInertia(), twice).format(Energy.Unit.mJ));
        System.out.println("Weights twice as far out: " + timeWithWeightsAt(ARM.scaleBy(2)).format(Duration.Unit.s));
        List<Moment> withoutAir = spin(MEASURED.getFirst().speed(), false);
        System.out.println("Without air: " + withoutAir.getLast().time().format(Duration.Unit.s));
        System.out.printf("Frames per round: %.0f at the start, %.0f at 2 rounds per second%n", framesPerRound(START),
                framesPerRound(new Frequency(2, Frequency.Unit.Hz)));
    }

    static AngularVelocity radiansPerSecond(double radiansPerSecond) {
        return new AngularVelocity(radiansPerSecond, AngularVelocity.Unit.rad_s);
    }

    /** The speed of the weights at the start: one round of 2 · π · r in 1/20.14 of a second. */
    static Speed weightSpeed() {
        return Rotation.speed(ARM, Duration.ofSi(1 / START.si));
    }

    /** The three weights together. The plastic, and the ball bearing in the middle, are left out. */
    static SIQuantity momentOfInertia() {
        return AngularMotion.momentOfInertia(WEIGHT, ARM).scaleBy(WEIGHTS);
    }

    /** The slowing down between two points of the measurement. */
    static AngularAcceleration slowingDown(int from, int to) {
        Moment start = MEASURED.get(from);
        Moment end = MEASURED.get(to);
        return AngularMotion.angularAcceleration(start.speed(), end.speed(), end.time().subtract(start.time()));
    }

    /** From the first to the last point of the measurement. */
    static AngularAcceleration averageSlowingDown() {
        return slowingDown(0, MEASURED.size() - 1);
    }

    /** How much the ball bearing slows it down, and the air too if there is air: more when it goes faster. */
    static AngularAcceleration slowingDown(AngularVelocity speed, boolean air) {
        double timesHundred = speed.divide(HUNDRED).si;
        AngularAcceleration drag = air ? DRAG_AT_100.scaleBy(timesHundred * timesHundred) : AngularAcceleration.ZERO;
        return FRICTION.add(drag).negate();
    }

    /** Our model: every 0.01 second, the angular velocity changes a little, until the spinner stops. */
    static List<Moment> spin(AngularVelocity start, boolean air) {
        List<Moment> spin = new ArrayList<>();
        Moment now = new Moment(Duration.ZERO, start, Angle.ZERO);
        while (now.speed().gt0()) {
            spin.add(now);
            AngularAcceleration slowingDown = slowingDown(now.speed(), air);
            AngularVelocity next = now.speed().add(slowingDown.multiply(STEP));
            Duration step = STEP;
            if (next.le0()) {
                // It stops within this step
                step = AngularMotion.timeToStop(now.speed(), slowingDown);
                next = AngularVelocity.ZERO;
            }
            now = new Moment(now.time().add(step), next,
                    now.angle().add(AngularMotion.angleTurned(now.speed(), next, step)));
        }
        spin.add(now);
        return spin;
    }

    /** If it slows down evenly, it is a straight line: the start, and the moment it stops. */
    static List<Moment> spinConstant(AngularVelocity start, AngularAcceleration slowingDown) {
        Duration time = AngularMotion.timeToStop(start, slowingDown);
        Angle angle = AngularMotion.angleTurned(start, AngularVelocity.ZERO, time);
        return List.of(new Moment(Duration.ZERO, start, Angle.ZERO), new Moment(time, AngularVelocity.ZERO, angle));
    }

    static double rounds(List<Moment> spin) {
        return AngularMotion.rounds(spin.getLast().angle());
    }

    static SimpleChart chart(List<Moment> constant, List<Moment> withDrag) {
        SimpleChart chart = new SimpleChart("Why does a fidget spinner stop?");
        chart.setXAxis("Time", Duration.Unit.s);
        chart.setYAxis("Angular velocity", AngularVelocity.Unit.rad_s);
        for (Moment moment : MEASURED) {
            chart.addPoint("Measured in Szeged", moment.time(), moment.speed());
        }
        for (Moment moment : constant) {
            chart.addPoint("Slowing down evenly", moment.time(), moment.speed());
        }
        for (int i = 0; i < withDrag.size(); i += 50) {
            chart.addPoint("Friction and air drag", withDrag.get(i).time(), withDrag.get(i).speed());
        }
        chart.addPoint("Friction and air drag", withDrag.getLast().time(), withDrag.getLast().speed());
        return chart;
    }

    /** With the weights further out, the same torque of friction slows it down less. */
    static Duration timeWithWeightsAt(Length arm) {
        Torque friction = AngularMotion.torque(momentOfInertia(), SLOWING_DOWN);
        SIQuantity further = AngularMotion.momentOfInertia(WEIGHT, arm).scaleBy(WEIGHTS);
        return AngularMotion.timeToStop(AngularMotion.angularVelocity(START),
                AngularMotion.angularAcceleration(friction, further));
    }

    static double framesPerRound(Frequency roundsPerSecond) {
        return SLOW_MOTION.divide(roundsPerSecond).si;
    }

    /** Makes the points of a measurement, with the angle so far: the average angular velocity times the time, each time. */
    private static List<Moment> measured(double[] seconds, double[] radiansPerSecond) {
        List<Moment> measured = new ArrayList<>();
        Angle angle = Angle.ZERO;
        for (int i = 0; i < seconds.length; i++) {
            Duration time = new Duration(seconds[i], Duration.Unit.s);
            AngularVelocity speed = radiansPerSecond(radiansPerSecond[i]);
            if (i > 0) {
                Moment before = measured.get(i - 1);
                angle = angle.add(AngularMotion.angleTurned(before.speed(), speed, time.subtract(before.time())));
            }
            measured.add(new Moment(time, speed, angle));
        }
        return measured;
    }
}
