package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleAnimation;
import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in exercises/docs/level-1/3_the_big_drop.
 */
public class TheBigDrop {

    private static final Length TOWER = new Length(34.8, Length.Unit.m);
    private static final Acceleration EARTH = new Acceleration(9.8, Acceleration.Unit.m_s2);
    private static final Acceleration MOON = new Acceleration(1.6, Acceleration.Unit.m_s2);
    private static final Duration STEP = new Duration(0.01, Duration.Unit.s);

    public static void main(String[] args) {
        SimpleChart chart = new SimpleChart("The big drop");
        SimpleAnimation animation = new SimpleAnimation("The big drop");
        drop("Earth", EARTH, chart, animation);
        drop("Moon", MOON, chart, animation);
        chart.show();
        animation.show();
    }

    private static void drop(String name, Acceleration gravity, SimpleChart chart, SimpleAnimation animation) {
        Duration time = fallTime(TOWER, gravity);
        Speed landingSpeed = gravity.multiply(time);
        System.out.println(name + ": lands after " + time + " at " + landingSpeed.format(Speed.Unit.km_h));

        // The same loop as in fallTime, but now we draw every step
        Duration now = Duration.ZERO;
        Speed speed = Speed.ZERO;
        Length height = TOWER;

        while (height.gt0()) {
            chart.addPoint(name, now, height);
            animation.addPoint(name, now, height);
            now = now.add(STEP);
            speed = speed.add(gravity.multiply(STEP));
            height = height.subtract(speed.multiply(STEP));
        }
    }

    /**
     * Drops a ball from this height, and follows it in small steps until it hits the ground.
     */
    public static Duration fallTime(Length startHeight, Acceleration gravity) {
        return fallTime(startHeight, gravity, STEP);
    }

    static Duration fallTime(Length startHeight, Acceleration gravity, Duration step) {
        Duration time = Duration.ZERO;
        Speed speed = Speed.ZERO;
        Length height = startHeight;

        while (height.gt0()) {
            time = time.add(step);
            speed = speed.add(gravity.multiply(step));
            height = height.subtract(speed.multiply(step));
        }

        return time;
    }
}
