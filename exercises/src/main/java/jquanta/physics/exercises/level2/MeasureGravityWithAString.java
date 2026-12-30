package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.PhysicalConstants;
import jquanta.physics.mechanics.Oscillations;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-2/5_measure_gravity_with_a_string.
 */
public class MeasureGravityWithAString {

    static final int SWINGS = 10;
    static final Length ONE_METER = new Length(1, Length.Unit.m);
    private static final Duration FINGER = new Duration(0.2, Duration.Unit.s);
    private static final Duration DAY = new Duration(1, Duration.Unit.day);

    record Measurement(Length length, Duration tenSwings) {

        Duration oneSwing() {
            return tenSwings.scaleBy(1.0 / SWINGS);
        }

        Acceleration gravity() {
            return MeasureGravityWithAString.gravity(length, oneSwing());
        }
    }

    static final List<Measurement> MEASUREMENTS = List.of(
            measurement(25, 10.2),
            measurement(50, 14.0),
            measurement(75, 17.5),
            measurement(100, 20.1),
            measurement(150, 24.4));

    public static void main(String[] args) {
        // Step 1
        Duration predicted = Oscillations.pendulumPeriod(ONE_METER);
        System.out.println("A string of 1 meter takes " + predicted);

        // Step 3
        for (Measurement measurement : MEASUREMENTS) {
            System.out.println(measurement.length().format(Length.Unit.cm) + ": " + measurement.gravity());
        }
        System.out.println("On average: " + average(MEASUREMENTS));

        // Step 4
        for (int swings : new int[]{1, SWINGS}) {
            System.out.println(swings + " swings: between " + gravityWithMistake(swings, FINGER)
                    + " and " + gravityWithMistake(swings, FINGER.negate()));
        }

        // Step 5
        SimpleChart chart = new SimpleChart("How long does a swing take?");
        chart.setXAxis("Length of the string", Length.Unit.m);
        chart.setYAxis("Time of one swing", Duration.Unit.s);
        for (int cm = 0; cm <= 200; cm++) {
            Length length = new Length(cm, Length.Unit.cm);
            chart.addPoint("Library", length, Oscillations.pendulumPeriod(length));
        }
        for (Measurement measurement : MEASUREMENTS) {
            chart.addPoint("Measured: " + Math.round(measurement.length().getInUnit(Length.Unit.cm)) + " cm",
                    measurement.length(), measurement.oneSwing());
        }
        chart.show();

        // How sure is this? Measure the string 1 cm too long
        for (int cm : new int[]{25, 150}) {
            System.out.println("A string of " + cm + " cm, measured 1 cm wrong: " + gravityOffByLength(new Length(cm, Length.Unit.cm)));
        }

        // Extra challenges
        System.out.println("The pendulum of a clock: " + lengthFor(new Duration(2, Duration.Unit.s)).format(Length.Unit.cm));
        Duration tooSlow = new Duration(2 * 60 + 28, Duration.Unit.s);
        System.out.println("Gravity in Cayenne: " + gravityOfSlowClock(new Acceleration(9.81, Acceleration.Unit.m_s2), tooSlow));
        System.out.println("A swing of 60 degrees takes " + bigSwing(ONE_METER, new Angle(60, Angle.Unit.deg)));
    }

    private static Measurement measurement(double cm, double seconds) {
        return new Measurement(new Length(cm, Length.Unit.cm), new Duration(seconds, Duration.Unit.s));
    }

    /** T = 2 * pi * square root of (l / g), turned around: g = 4 * pi^2 * l / T^2. */
    static Acceleration gravity(Length length, Duration oneSwing) {
        return length.divide(oneSwing).divide(oneSwing).as(Acceleration.Unit.m_s2).scaleBy(4 * Math.PI * Math.PI);
    }

    static Acceleration average(List<Measurement> measurements) {
        Acceleration total = Acceleration.ZERO;
        for (Measurement measurement : measurements) {
            total = total.add(measurement.gravity());
        }
        return total.scaleBy(1.0 / measurements.size());
    }

    /** What you find with a string of 1 meter, if your finger makes this mistake during all the swings together. */
    static Acceleration gravityWithMistake(int swings, Duration mistake) {
        Duration measured = Oscillations.pendulumPeriod(ONE_METER).scaleBy(swings).add(mistake);
        return gravity(ONE_METER, measured.scaleBy(1.0 / swings));
    }

    /** How much your gravity is off, if you measure the string 1 centimeter too long. */
    static Acceleration gravityOffByLength(Length length) {
        Duration swing = Oscillations.pendulumPeriod(length);
        return gravity(length.add(new Length(1, Length.Unit.cm)), swing).subtract(gravity(length, swing));
    }

    /** Turned around once more: l = g * T^2 / (4 * pi^2). */
    static Length lengthFor(Duration oneSwing) {
        return PhysicalConstants.EARTH_GRAVITY.multiply(oneSwing).multiply(oneSwing).as(Length.Unit.m)
                .scaleBy(1 / (4 * Math.PI * Math.PI));
    }

    /** The clock makes fewer swings in a day. Gravity goes with the square of the number of swings. */
    static Acceleration gravityOfSlowClock(Acceleration gravityAtHome, Duration tooSlowPerDay) {
        double swings = DAY.subtract(tooSlowPerDay).divide(DAY).si;
        return gravityAtHome.scaleBy(swings * swings);
    }

    /** Simulates the swing until the string hangs straight down. That is a quarter of the whole swing. */
    static Duration bigSwing(Length length, Angle start) {
        Duration step = new Duration(0.1, Duration.Unit.ms);
        Duration time = Duration.ZERO;
        Speed speed = Speed.ZERO;
        double angle = start.si;
        while (angle > 0) {
            speed = speed.add(PhysicalConstants.EARTH_GRAVITY.scaleBy(Math.sin(angle)).multiply(step));
            angle -= speed.multiply(step).divide(length).si;
            time = time.add(step);
        }
        return time.scaleBy(4);
    }
}
