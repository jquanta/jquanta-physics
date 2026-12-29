package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.structures.PointedDome;
import org.djunits.quantity.*;

import java.util.stream.Stream;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/**
 * Solution of the exercise in exercises/docs/level-2/24_how_do_you_build_a_dome_with_nothing_below_it/
 * how_do_you_build_a_dome_with_nothing_below_it.md.
 */
public class ADomeWithNothingBelow {

    static final PointedDome DOME = PointedDome.FLORENCE;
    /** The friction between a brick and the wet mortar below it. */
    static final double FRICTION = 0.4;
    static final Density BRICKWORK = new Density(1850, Density.Unit.kg_m3);

    /** One layer of bricks: 5 centimeters high, on a shell of 2.2 meters thick. */
    static final Length LAYER = meters(0.05);
    static final Length SHELL = meters(2.2);
    static final Length BRICK = meters(0.34);
    /** The upright bricks of the herringbone: ten in each of the eight sides. */
    static final int UPRIGHT = 10 * 8;

    /** Step 5: what we ask of every square millimeter of old iron: 100 newtons. */
    static final Pressure IRON = new Pressure(100e6, Pressure.Unit.Pa);
    /** Step 6: the empty space between the two shells. */
    static final Length GAP = meters(1.2);

    public static void main(String[] args) {
        // Step 1
        for (double slope : new double[] {0, 10, 20, 30, 40, 50, inDegrees(DOME.steepest())}) {
            System.out.printf("%.1f degrees: %.1f m high, %.1f m from the middle%n", slope, DOME.height(degrees(slope)).si,
                    DOME.fromTheMiddle(degrees(slope)).si);
        }
        System.out.printf("A brick slides from %.1f degrees, %.1f m high%n", inDegrees(slides()), DOME.height(slides()).si);
        slopeChart().show();

        // Step 2
        System.out.printf("A ring there is %.0f m long: %.0f bricks%n", ring(slides()).si, bricks(slides()));
        for (double slope : new double[] {30, 45, 60}) {
            System.out.printf("%.0f degrees: every meter needs %.0f N, the ring is squeezed with %.1f kN, that's %.0f kPa%n", slope,
                    hold(degrees(slope)), squeeze(degrees(slope)).si / 1000, pressure(degrees(slope)).si / 1000);
        }

        // Step 3
        System.out.printf("Bricks between two upright ones: %.1f%n", bricks(slides()) / UPRIGHT);

        // Step 4
        System.out.printf("One side: %.0f t, %.1f m from the middle%n", side().si / 1000, centerOfMass().si);
        System.out.printf("It pushes out with %.0f t, or %.2f MN%n", thrust(DOME.mass()).si / EARTH_GRAVITY.si / 1000,
                thrust(DOME.mass()).si / 1e6);

        // Step 5
        System.out.printf("The ring pulls with %.2f MN, or %.0f t%n", tension(DOME.mass()).si / 1e6,
                tension(DOME.mass()).si / EARTH_GRAVITY.si / 1000);
        System.out.printf("A square bar of iron: %.1f cm%n", 100 * bar(tension(DOME.mass())).si);

        // Step 6
        Mass solid = DOME.mass().add(filling());
        System.out.printf("The filling: %.0f t, %.0f%% more%n", filling().si / 1000, 100 * filling().si / DOME.mass().si);
        System.out.printf("Then the ring pulls with %.2f MN%n", tension(solid).si / 1e6);

        // Extra challenge
        PointedDome ball = new PointedDome(DOME.span(), DOME.span().scaleBy(0.5), DOME.eye(), DOME.mass());
        System.out.printf("A half ball: slides at %.1f m, of %.1f m%n", ball.height(slides()).si, ball.height(ball.steepest()).si);
        System.out.printf("A half ball: pushes out with %.2f MN%n", thrust(ball).si / 1e6);
    }

    /** Step 1: the slope at which a brick starts to slide. */
    static Angle slides() {
        return new Angle(Math.atan(FRICTION), Angle.Unit.rad);
    }

    /** Step 2: how long one ring of bricks is. */
    static Length ring(Angle slope) {
        return DOME.fromTheMiddle(slope).scaleBy(2 * Math.PI);
    }

    /** Step 2: how many bricks lie next to each other in that ring. */
    static double bricks(Angle slope) {
        return ring(slope).divide(BRICK).si;
    }

    /** Step 2: how hard you must push against one meter of the layer to hold it, in newtons. */
    static double hold(Angle slope) {
        double weight = BRICKWORK.si * LAYER.si * SHELL.si * EARTH_GRAVITY.si;
        return Math.max(0, weight * Math.tan(slope.si - slides().si));
    }

    /** Step 2: how hard the bricks of a closed ring push against each other. */
    static Force squeeze(Angle slope) {
        return new Force(hold(slope) * DOME.fromTheMiddle(slope).si, Force.Unit.N);
    }

    /** Step 2: the pressure on the bricks. */
    static Pressure pressure(Angle slope) {
        return squeeze(slope).divide(LAYER.multiply(SHELL));
    }

    /** Step 4: one of the eight sides. */
    static Mass side() {
        return DOME.mass().scaleBy(1.0 / 8);
    }

    /** Step 4: how far the center of mass of one side is from the middle. */
    static Length centerOfMass() {
        return centerOfMass(DOME);
    }

    /** Step 4: the same for any dome. */
    static Length centerOfMass(PointedDome dome) {
        double mass = 0;
        double turning = 0;
        // Small steps from the bottom to the top. A layer far from the middle is longer, so it's heavier
        for (Angle slope = degrees(0.05); slope.lt(dome.steepest()); slope = slope.add(degrees(0.1))) {
            double distance = dome.fromTheMiddle(slope).si;
            mass += distance;
            turning += distance * distance;
        }
        return meters(turning / mass);
    }

    /** Step 4: how hard one side pushes out at the bottom. */
    static Force thrust(Mass dome) {
        return thrust(new PointedDome(DOME.span(), DOME.radius(), DOME.eye(), dome));
    }

    /** Step 4: the same for any dome. */
    static Force thrust(PointedDome dome) {
        double lever = dome.span().si / 2 - centerOfMass(dome).si;
        double height = dome.height(dome.steepest()).si;
        return dome.mass().scaleBy(1.0 / 8).multiply(EARTH_GRAVITY).scaleBy(lever / height);
    }

    /** Step 5: how hard a ring around the bottom is pulled apart. */
    static Force tension(Mass dome) {
        return thrust(dome).scaleBy(8 / (2 * Math.PI));
    }

    /** Step 5: how thick a square bar of iron must be to hold this force. */
    static Length bar(Force force) {
        return meters(Math.sqrt(force.si / IRON.si));
    }

    /** Step 6: the bricks that would fill the space between the shells. */
    static Mass filling() {
        Angle step = degrees(0.1);
        Volume volume = Stream.iterate(degrees(0.05), slope -> slope.lt(DOME.steepest()), slope -> slope.add(step))
                .map(slope -> ring(slope).multiply(DOME.radius().scaleBy(step.si)).multiply(GAP))
                .reduce(Volume.ZERO, Volume::add);
        return volume.multiply(BRICKWORK);
    }

    static Angle degrees(double number) {
        return new Angle(number, Angle.Unit.deg);
    }

    static double inDegrees(Angle angle) {
        return angle.getInUnit(Angle.Unit.deg);
    }

    static Length meters(double number) {
        return new Length(number, Length.Unit.m);
    }

    /** Step 1: how steep the bricks lie, on the way up. */
    static SimpleChart slopeChart() {
        SimpleChart chart = new SimpleChart("How steep do the bricks lie?");
        chart.setXAxis("Height above the bottom of the dome", Length.Unit.m);
        chart.setYAxis("Slope", Angle.Unit.deg);
        for (Angle slope = Angle.ZERO; slope.le(DOME.steepest()); slope = slope.add(degrees(1))) {
            chart.addPoint("The bricks", DOME.height(slope), slope);
            chart.addPoint("From here, a brick slides", DOME.height(slope), slides());
        }
        return chart;
    }
}
