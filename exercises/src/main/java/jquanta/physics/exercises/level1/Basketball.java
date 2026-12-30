package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleAnimation;
import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-1/4_basketball. BasketballFlightSimulation is a bigger one, for the last
 * extra challenge.
 */
public class Basketball {

    private static final Length HOOP_DISTANCE = new Length(8, Length.Unit.m);
    private static final Length HOOP_HEIGHT = new Length(3.05, Length.Unit.m);
    private static final Length HOOP_WIDTH = new Length(45, Length.Unit.cm);
    private static final Length START_HEIGHT = new Length(1.6, Length.Unit.m);
    private static final Acceleration GRAVITY = new Acceleration(9.8, Acceleration.Unit.m_s2);
    private static final Duration STEP = new Duration(0.001, Duration.Unit.s);

    public static void main(String[] args) {
        for (int degrees = 25; degrees <= 75; degrees += 5) {
            Speed speed = scoringSpeed(new Angle(degrees, Angle.Unit.deg));
            Length opening = opening(speed, new Angle(degrees, Angle.Unit.deg));
            System.out.println(degrees + " degrees: " + speed + ", and the ball sees " + opening.format(Length.Unit.cm));
        }

        drawDifferentSpeeds(new Angle(50, Angle.Unit.deg));
        drawDifferentAngles();
        animateDifferentAngles();
    }

    private static void drawDifferentSpeeds(Angle angle) {
        SimpleChart chart = new SimpleChart("One angle, different speeds");
        for (double metersPerSecond : new double[] {8.7, 9.7, 10.7}) {
            draw(metersPerSecond + " m/s", new Speed(metersPerSecond, Speed.Unit.m_s), angle, chart);
        }
        chart.addPoint("Hoop", HOOP_DISTANCE, HOOP_HEIGHT);
        chart.show();
    }

    private static void drawDifferentAngles() {
        SimpleChart chart = new SimpleChart("Different angles, each with its own speed");
        for (int degrees = 35; degrees <= 65; degrees += 15) {
            Angle angle = new Angle(degrees, Angle.Unit.deg);
            draw(degrees + " degrees", scoringSpeed(angle), angle, chart);
        }
        chart.addPoint("Hoop", HOOP_DISTANCE, HOOP_HEIGHT);
        chart.show();
    }

    private static void animateDifferentAngles() {
        SimpleAnimation animation = new SimpleAnimation("Which ball is the first?");
        for (int degrees = 35; degrees <= 65; degrees += 15) {
            Angle angle = new Angle(degrees, Angle.Unit.deg);
            animate(degrees + " degrees", scoringSpeed(angle), angle, animation);
        }
        animation.addPoint("Hoop", Duration.ZERO, HOOP_DISTANCE, HOOP_HEIGHT);
        animation.setPace(0.5);
        animation.show();
    }

    /**
     * Follows the ball until it has flown 8 meters forward, and returns how high it is there.
     */
    public static Length heightAtHoop(Speed speed, Angle angle) {
        Speed forward = speed.scaleBy(Math.cos(angle.si));
        Speed up = speed.scaleBy(Math.sin(angle.si));
        Length distance = Length.ZERO;
        Length height = START_HEIGHT;

        while (distance.lt(HOOP_DISTANCE)) {
            distance = distance.add(forward.multiply(STEP));
            up = up.subtract(GRAVITY.multiply(STEP));
            height = height.add(up.multiply(STEP));
        }
        return height;
    }

    /**
     * Searches for the speed that you need to score, if you throw at this angle.
     */
    public static Speed scoringSpeed(Angle angle) {
        Speed speed = new Speed(5, Speed.Unit.m_s);

        while (heightAtHoop(speed, angle).lt(HOOP_HEIGHT)) {
            speed = speed.add(new Speed(0.1, Speed.Unit.m_s));
        }
        return speed;
    }

    /**
     * How wide the hoop is for a ball that comes in like this. Straight down, it is the whole hoop. Flat, it is only a slit.
     */
    public static Length opening(Speed speed, Angle angle) {
        Speed forward = speed.scaleBy(Math.cos(angle.si));
        Speed up = speed.scaleBy(Math.sin(angle.si));
        Length distance = Length.ZERO;

        while (distance.lt(HOOP_DISTANCE)) {
            distance = distance.add(forward.multiply(STEP));
            up = up.subtract(GRAVITY.multiply(STEP));
        }
        double total = Math.hypot(forward.si, up.si);
        return HOOP_WIDTH.scaleBy(-up.si / total);
    }

    /**
     * The same loop as in heightAtHoop, but now we draw every step, until the ball hits the ground.
     */
    public static void draw(String name, Speed speed, Angle angle, SimpleChart chart) {
        Speed forward = speed.scaleBy(Math.cos(angle.si));
        Speed up = speed.scaleBy(Math.sin(angle.si));
        Length distance = Length.ZERO;
        Length height = START_HEIGHT;

        while (height.gt0()) {
            chart.addPoint(name, distance, height);
            distance = distance.add(forward.multiply(STEP));
            up = up.subtract(GRAVITY.multiply(STEP));
            height = height.add(up.multiply(STEP));
        }
    }

    /**
     * The same loop as in draw, but an animation also needs to know the time.
     */
    public static void animate(String name, Speed speed, Angle angle, SimpleAnimation animation) {
        Speed forward = speed.scaleBy(Math.cos(angle.si));
        Speed up = speed.scaleBy(Math.sin(angle.si));
        Duration time = Duration.ZERO;
        Length distance = Length.ZERO;
        Length height = START_HEIGHT;

        while (height.gt0()) {
            animation.addPoint(name, time, distance, height);
            time = time.add(STEP);
            distance = distance.add(forward.multiply(STEP));
            up = up.subtract(GRAVITY.multiply(STEP));
            height = height.add(up.multiply(STEP));
        }
    }
}
