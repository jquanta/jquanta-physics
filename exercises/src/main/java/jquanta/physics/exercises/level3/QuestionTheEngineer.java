package jquanta.physics.exercises.level3;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.physics.structures.Brace;
import jquanta.physics.structures.BracedTower;
import org.djunits.quantity.*;

/**
 * Exercise: does a tower stand when the wind comes from the corner?
 *
 * The assignment is in exercises/docs/level-3/20_the_student_who_asked. Every method below
 * that says TODO is yours to finish.
 */
public class QuestionTheEngineer {

    static final BracedTower TOWER = BracedTower.CITICORP;
    static final Density AIR = new Density(1.25, Density.Unit.kg_m3);
    /** The wind pushes at the front and pulls at the back. For a square tower, that is together about 1.3 times the pressure. */
    static final double SHAPE = 1.3;
    /** 137 km/h, or 85 miles per hour. */
    static final Speed STORM = new Speed(38, Speed.Unit.m_s);
    /** The weight of the building pushes every brace together. Our choice. */
    static final Force WEIGHT = meganewton(2.6);
    /** The bolts of one joint break if you pull harder than this. Our choice. */
    static final Force BOLTS = meganewton(1.2);

    static final Angle FACE = Angle.ZERO;
    static final Angle CORNER = degrees(45);

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how hard the wind presses against a wall. */
    static Pressure pressure(Speed wind) {
        return null; // TODO
    }

    /** Step 1: how hard the wind pushes against the part of the tower above the joint. */
    static Force push(Speed wind) {
        return null; // TODO
    }

    /** Step 2: the force along one brace, if the wind blows straight against a wall. */
    static Force perBrace(Force push) {
        return null; // TODO
    }

    /** Step 3: the force in this brace, if the wind comes from this direction. More than zero pulls, less than zero pushes together. */
    static Force force(Brace brace, Angle from, Force push) {
        return null; // TODO
    }

    /** Step 3: the brace that is pulled the hardest. */
    static Force strongest(Angle from, Force push) {
        return null; // TODO
    }

    /** Step 3: the worst direction between 0 and 90 degrees, in steps of 1 degree. */
    static Angle worst() {
        return null; // TODO
    }

    /** Step 4: how hard the bolts are pulled. The weight of the building helps them. */
    static Force joint(Force brace) {
        return null; // TODO
    }

    /** Step 5: the first wind that breaks the bolts, in steps of 0.1 m/s. */
    static Speed breaksAt(Angle from) {
        return null; // TODO
    }

    /** Step 6: the chance that a storm of once in so many years comes at least once in these years. */
    static Probability chance(double onceInYears, int years) {
        return null; // TODO
    }

    /** Extra challenge: all forces in the braces together. Nothing should be left. */
    static double outOfBalance(Angle from) {
        return 0; // TODO
    }

    static Force max(Force one, Force other) {
        return one.gt(other) ? one : other;
    }

    /** A meganewton is a million newtons: the weight of about 100 tons. */
    static Force meganewton(double number) {
        return new Force(number * 1e6, Force.Unit.N);
    }

    static double mega(Force force) {
        return force.si / 1e6;
    }

    static Angle degrees(double number) {
        return new Angle(number, Angle.Unit.deg);
    }

    /** Step 3: the two braces in the wall that looks north, and the strongest one of all eight, for every direction of the wind. */
    static SimpleChart directionChart() {
        SimpleChart chart = new SimpleChart("The wind turns around the tower");
        chart.setXAxis("Degrees that the wind comes from: 0 is north, 90 is east");
        chart.setYAxis("Force in the brace, in meganewtons");
        for (int from = 0; from <= 360; from++) {
            for (Brace brace : Brace.ALL.subList(0, 2)) {
                chart.addPoint(brace.toString(), from, mega(force(brace, degrees(from), push(STORM))));
            }
            chart.addPoint("The strongest of all eight", from, mega(strongest(degrees(from), push(STORM))));
        }
        return chart;
    }
}
