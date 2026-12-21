package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleAnimation;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.PhysicalConstants;
import jquanta.physics.matter.Fluids;
import jquanta.physics.matter.Material;
import jquanta.physics.mechanics.Dynamics;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-2/3_jump_with_a_parachute.
 */
public class JumpWithAParachute {

    private static final Mass MASS = new Mass(80, Mass.Unit.kg);
    private static final Area BODY = new Area(0.5, Area.Unit.m2);
    private static final double BODY_DRAG = 1;
    private static final double PARACHUTE_DRAG = 1.4;
    private static final Speed SAFE_SPEED = new Speed(5, Speed.Unit.m_s);
    private static final Length START = new Length(1000, Length.Unit.m);
    private static final Length DIAMETER = new Length(7, Length.Unit.m);
    private static final Duration AT_ONCE = Duration.ZERO;
    private static final Duration SLOWLY = new Duration(3, Duration.Unit.s);

    /** The jumper at one moment. The speed is downward. The load is how many times your own weight you feel. */
    record Jumper(Duration time, Length height, Speed speed, double load) {
    }

    public static void main(String[] args) {
        // Step 1 and 2
        System.out.println("Without a parachute: " + Fluids.terminalSpeed(MASS, Material.AIR.density(), BODY, BODY_DRAG)
                .format(Speed.Unit.km_h));
        System.out.println("You need a diameter of " + diameterFor(SAFE_SPEED));

        // Step 3, 4 and 5
        Length middle = new Length(500, Length.Unit.m);
        print("Never open", jump(Length.ZERO, AT_ONCE));
        print("At once, at 500 m", jump(middle, AT_ONCE));
        print("Slowly, at 500 m", jump(middle, SLOWLY));
        Length lowest = lowestOpening(SLOWLY);
        System.out.println("Open at " + lowest + " or higher");
        print("10 meters lower", jump(lowest.subtract(new Length(10, Length.Unit.m)), SLOWLY));

        // Step 6
        SimpleChart chart = new SimpleChart("A jump from 1000 meters");
        chart.setXAxis("Height", Length.Unit.m);
        chart.setYAxis("Speed", Speed.Unit.km_h);
        for (Jumper jumper : jump(Length.ZERO, AT_ONCE)) {
            chart.addPoint("Without parachute", jumper.height(), jumper.speed());
        }
        for (Jumper jumper : jump(middle, SLOWLY)) {
            chart.addPoint("Open at 500 m", jumper.height(), jumper.speed());
        }
        for (Jumper jumper : jump(lowest, SLOWLY)) {
            chart.addPoint("Open as late as possible", jumper.height(), jumper.speed());
        }
        chart.show();

        // Step 7
        SimpleAnimation animation = new SimpleAnimation("A jump from 1000 meters");
        jump(Length.ZERO, AT_ONCE)
                .forEach(jumper -> animation.addPoint("Without parachute", jumper.time(), jumper.height()));
        jump(middle, SLOWLY).forEach(jumper -> animation.addPoint("Open at 500 m", jumper.time(), jumper.height()));
        jump(lowest, SLOWLY).forEach(jumper -> animation.addPoint("As late as possible", jumper.time(), jumper.height()));
        animation.setPace(10);
        animation.show();
    }

    /** Tries parachutes that are 10 cm larger each time, until the landing is safe. */
    static Length diameterFor(Speed safeSpeed) {
        Length step = new Length(10, Length.Unit.cm);
        Length diameter = step;
        while (Fluids.terminalSpeed(MASS, Material.AIR.density(), circle(diameter), PARACHUTE_DRAG).gt(safeSpeed)) {
            diameter = diameter.add(step);
        }
        return diameter;
    }

    /** Jumps, opens the parachute at this height, and returns every moment until the landing. */
    static List<Jumper> jump(Length openAt, Duration openingTime) {
        return jump(openAt, openingTime, new Duration(0.01, Duration.Unit.s));
    }

    static List<Jumper> jump(Length openAt, Duration openingTime, Duration step) {
        List<Jumper> jump = new ArrayList<>();
        Jumper now = new Jumper(Duration.ZERO, START, Speed.ZERO, 0);
        Duration opened = null;

        while (now.height().gt0()) {
            jump.add(now);
            if (opened == null && now.height().le(openAt)) {
                opened = now.time();
            }
            double open = opened == null ? 0 : partOpen(now.time().subtract(opened), openingTime);

            Force drag = drag(now.speed(), open);
            Acceleration acceleration = PhysicalConstants.EARTH_GRAVITY.subtract(drag.divide(MASS));
            now = new Jumper(now.time().add(step),
                    now.height().subtract(now.speed().multiply(step)),
                    now.speed().add(acceleration.multiply(step)),
                    drag.divide(Dynamics.weight(MASS)).si);
        }
        jump.add(now);
        return jump;
    }

    /** 0 is closed, and 1 is completely open. */
    private static double partOpen(Duration sinceOpening, Duration openingTime) {
        return openingTime.eq0() ? 1 : Math.min(1, sinceOpening.divide(openingTime).si);
    }

    private static Force drag(Speed speed, double open) {
        Force body = Fluids.drag(Material.AIR.density(), speed, BODY, BODY_DRAG);
        return body.add(Fluids.drag(Material.AIR.density(), speed, circle(DIAMETER).scaleBy(open), PARACHUTE_DRAG));
    }

    /** Opens the parachute one meter higher each time, until the landing is safe. */
    static Length lowestOpening(Duration openingTime) {
        Length meter = new Length(1, Length.Unit.m);
        Length height = meter;
        while (jump(height, openingTime).getLast().speed().gt(SAFE_SPEED)) {
            height = height.add(meter);
        }
        return height;
    }

    static double highestLoad(List<Jumper> jump) {
        return jump.stream().mapToDouble(Jumper::load).max().orElse(0);
    }

    private static Area circle(Length diameter) {
        return diameter.multiply(diameter).scaleBy(Math.PI / 4);
    }

    private static void print(String name, List<Jumper> jump) {
        Jumper end = jump.getLast();
        System.out.printf("%s: lands after %.1f s at %.1f m/s, and feels %.1f times its weight%n",
                name, end.time().si, end.speed().si, highestLoad(jump));
    }
}
