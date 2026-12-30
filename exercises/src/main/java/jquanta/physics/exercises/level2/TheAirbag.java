package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.PhysicalConstants;
import jquanta.physics.mechanics.Collisions;
import jquanta.physics.mechanics.Dynamics;
import jquanta.physics.mechanics.Kinematics;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-2/6_the_airbag.
 */
public class TheAirbag {

    static final Speed CITY = new Speed(50, Speed.Unit.km_h);
    static final Mass HEAD = new Mass(5, Mass.Unit.kg);
    static final Length DASHBOARD = new Length(2, Length.Unit.cm);
    static final Length AIRBAG = new Length(30, Length.Unit.cm);

    static final Length CRUMPLE_ZONE = new Length(70, Length.Unit.cm);
    private static final Length ROOM_IN_FRONT = new Length(30, Length.Unit.cm);
    private static final Duration AIRBAG_FULL = new Duration(40, Duration.Unit.ms);

    public static void main(String[] args) {
        // Step 1
        System.out.println("50 km/h is like falling from " + sameAsFallingFrom(CITY));

        // Step 2
        for (Length distance : new Length[]{DASHBOARD, AIRBAG}) {
            System.out.println("Stopping in " + distance + ": " + stoppingTime(CITY, distance).format(Duration.Unit.ms)
                    + ", " + forceOnHead(CITY, distance).format(Force.Unit.N) + ", " + timesGravity(CITY, distance) + " g");
        }
        System.out.println("80 g needs " + distanceFor(CITY, 80).format(Length.Unit.cm));

        // Step 3
        System.out.println("You reach the airbag after " + timeToReachAirbag(CITY).format(Duration.Unit.ms));
        System.out.println("You are too early from " + tooFastForAirbag());

        System.out.println("With a belt, you stop together with the car: " + timesGravity(CITY, CRUMPLE_ZONE) + " g");

        // Step 4
        Mass small = new Mass(1000, Mass.Unit.kg);
        Mass big = new Mass(2000, Mass.Unit.kg);
        System.out.println("Two small cars: " + speedChange(small, small).format(Speed.Unit.km_h));
        System.out.println("Small against big: " + speedChange(small, big).format(Speed.Unit.km_h)
                + " for the small one, and " + speedChange(big, small).format(Speed.Unit.km_h) + " for the big one");

        // Step 5
        SimpleChart chart = new SimpleChart("From 50 km/h to 0");
        chart.setXAxis("Distance to stop", Length.Unit.cm);
        chart.setYAxis("How many times gravity");
        for (int mm = 20; mm <= 1000; mm += 5) {
            Length distance = new Length(mm, Length.Unit.mm);
            chart.addPoint("Your head", distance, Dimensionless.ofSi(timesGravity(CITY, distance)));
        }
        chart.addPoint("Dashboard", DASHBOARD, Dimensionless.ofSi(timesGravity(CITY, DASHBOARD)));
        chart.addPoint("Airbag", AIRBAG, Dimensionless.ofSi(timesGravity(CITY, AIRBAG)));
        chart.show();

        // Extra challenges
        System.out.println("100 km/h is like falling from " + sameAsFallingFrom(CITY.scaleBy(2)));
        System.out.println("A car that bounces changes " + speedChangeWhenBouncing().format(Speed.Unit.km_h));
        Mass train = new Mass(400_000, Mass.Unit.kg);
        Speed together = Collisions.speedWhenStuck(train, CITY.scaleBy(2), small, Speed.ZERO);
        System.out.println("After the train: " + together.format(Speed.Unit.km_h));
    }

    static Length sameAsFallingFrom(Speed speed) {
        // The mass makes no difference, so any mass will do
        return Dynamics.heightFromEnergy(Dynamics.kineticEnergy(HEAD, speed), HEAD);
    }

    /** While you slow down evenly, your average speed is half of the speed at the start: t = 2 * d / v. */
    static Duration stoppingTime(Speed speed, Length distance) {
        return distance.scaleBy(2).divide(speed);
    }

    static Force forceOnHead(Speed speed, Length distance) {
        return Collisions.averageForce(HEAD, speed, stoppingTime(speed, distance));
    }

    static double timesGravity(Speed speed, Length distance) {
        return speed.divide(stoppingTime(speed, distance)).divide(PhysicalConstants.EARTH_GRAVITY).si;
    }

    /** The distance in which you must stop, to feel this many times gravity. */
    static Length distanceFor(Speed speed, double timesGravity) {
        return Kinematics.brakingDistance(speed, PhysicalConstants.EARTH_GRAVITY.scaleBy(timesGravity));
    }

    /** The car slows down, and without a seat belt, you don't. Simulates how long it takes until you reach the airbag. */
    static Duration timeToReachAirbag(Speed speed) {
        Acceleration braking = speed.divide(stoppingTime(speed, CRUMPLE_ZONE));
        Duration step = new Duration(0.01, Duration.Unit.ms);
        Duration time = Duration.ZERO;
        Speed faster = Speed.ZERO;
        Length forward = Length.ZERO;
        while (forward.lt(ROOM_IN_FRONT)) {
            faster = faster.add(braking.multiply(step));
            forward = forward.add(faster.multiply(step));
            time = time.add(step);
        }
        return time;
    }

    static Speed tooFastForAirbag() {
        int speed = 50;
        while (timeToReachAirbag(new Speed(speed, Speed.Unit.km_h)).gt(AIRBAG_FULL)) {
            speed++;
        }
        return new Speed(speed, Speed.Unit.km_h);
    }

    /** How much the speed of your car changes, if both cars drive 50 km/h and hit each other head-on. */
    static Speed speedChange(Mass yours, Mass other) {
        Speed after = Collisions.speedWhenStuck(yours, CITY, other, CITY.negate());
        return CITY.subtract(after);
    }

    /** A wall is an object that is so heavy that it doesn't move. */
    static Speed speedChangeWhenBouncing() {
        Mass wall = new Mass(1e12, Mass.Unit.kg);
        return CITY.subtract(Collisions.speedAfterBounce(new Mass(1000, Mass.Unit.kg), CITY, wall, Speed.ZERO));
    }
}
