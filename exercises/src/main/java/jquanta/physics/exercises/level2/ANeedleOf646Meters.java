package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Exercise: what holds up a needle of 646 meters?
 *
 * The assignment is in exercises/docs/level-2/26_what_holds_up_a_needle_of_646_meters. Every method below
 * that says TODO is yours to finish.
 */
public class ANeedleOf646Meters {

    static final Length HEIGHT = meters(646.4);
    static final Mass MASS = new Mass(420, Mass.Unit.t);
    /** The mast stood on three steel tubes. They got thinner toward the top. */
    static final int TUBES = 3;
    static final Length TUBE = new Length(245, Length.Unit.mm);
    static final Length WALL_AT_THE_FOOT = new Length(34, Length.Unit.mm);
    static final Length WALL_ON_AVERAGE = new Length(21, Length.Unit.mm);
    /** How far the tubes were from each other. */
    static final Length WIDTH = meters(4.8);
    /** How hard it is to stretch steel. */
    static final Pressure STIFFNESS = megapascals(210_000);
    /** Ordinary steel stays bent when you push harder than this. */
    static final Pressure STEEL = megapascals(235);
    /** At these heights, cables held the mast, three at every height. */
    static final List<Length> CABLES = List.of(meters(121.78), meters(256.78), meters(369.28), meters(481.78), meters(594.28));
    /** How hard each cable pulls sideways. */
    static final Force PULL = new Force(300_000, Force.Unit.N);

    /** A piece of the mast between two rows of cables. */
    record Piece(Length from, Length to) {
        Length length() {
            return to.subtract(from);
        }
    }

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how hard the Earth pulls at the whole mast. */
    static Force weight() {
        return null; // TODO
    }

    /** Steps 1 and 2: the area of the steel of all three tubes, if you cut through them. */
    static Area steel(Length wall) {
        return null; // TODO
    }

    /** Step 2: how well the steel is spread for bending: area × distance², in m4. */
    static double spread() {
        return 0; // TODO
    }

    /** Step 2: the same, for one solid round bar with as much steel. */
    static double oneBar() {
        return 0; // TODO
    }

    /** Step 3: how tall a mast can be, if nothing holds it but its foot. */
    static Length tallest(double spread) {
        return null; // TODO
    }

    /** Step 4: how hard you can push at the ends of a piece, until it bends away. */
    static Force limit(Length length) {
        return null; // TODO
    }

    /** Step 4: the weight of everything above this height. */
    static Force above(Length height) {
        return null; // TODO
    }

    /** Step 4: the mast, cut at every row of cables. The part above the last row isn't in the list. */
    static List<Piece> pieces(List<Length> cables) {
        return null; // TODO
    }

    /** Step 4: how many times more a piece can carry than it does. Below 1, it bends away. */
    static double safety(Piece piece) {
        return 0; // TODO
    }

    /** Step 5: how hard cables in these directions pull the mast sideways together, in newtons. */
    static double sideways(double... degrees) {
        return 0; // TODO
    }

    static Length meters(double number) {
        return new Length(number, Length.Unit.m);
    }

    static Pressure megapascals(double number) {
        return new Pressure(number * 1_000_000, Pressure.Unit.Pa);
    }

    /** Step 4: how much a piece can carry, if it's longer and longer. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How much can a piece of the mast carry?");
        chart.setXAxis("Length of the piece, without cables (m)");
        chart.setYAxis("Force (MN)");
        for (int length = 100; length <= 400; length += 5) {
            chart.addPoint("Before it bends away", length, limit(meters(length)).si / 1e6);
            chart.addPoint("The weight of the whole mast", length, weight().si / 1e6);
        }
        return chart;
    }
}
