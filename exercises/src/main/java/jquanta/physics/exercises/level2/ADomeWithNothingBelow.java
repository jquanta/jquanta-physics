package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.structures.PointedDome;
import org.djunits.quantity.*;

/**
 * Exercise: how do you build a dome with nothing below it?
 *
 * The assignment is in exercises/docs/level-2/24_how_do_you_build_a_dome_with_nothing_below_it. Every method below
 * that says TODO is yours to finish.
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
        // Your program starts here
    }

    /** Step 1: the slope at which a brick starts to slide. */
    static Angle slides() {
        return null; // TODO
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
        return 0; // TODO
    }

    /** Step 2: how hard the bricks of a closed ring push against each other. */
    static Force squeeze(Angle slope) {
        return null; // TODO
    }

    /** Step 2: the pressure on the bricks. */
    static Pressure pressure(Angle slope) {
        return null; // TODO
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
        return null; // TODO
    }

    /** Step 4: how hard one side pushes out at the bottom. */
    static Force thrust(Mass dome) {
        return thrust(new PointedDome(DOME.span(), DOME.radius(), DOME.eye(), dome));
    }

    /** Step 4: the same for any dome. */
    static Force thrust(PointedDome dome) {
        return null; // TODO
    }

    /** Step 5: how hard a ring around the bottom is pulled apart. */
    static Force tension(Mass dome) {
        return null; // TODO
    }

    /** Step 5: how thick a square bar of iron must be to hold this force. */
    static Length bar(Force force) {
        return null; // TODO
    }

    /** Step 6: the bricks that would fill the space between the shells. */
    static Mass filling() {
        return null; // TODO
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
