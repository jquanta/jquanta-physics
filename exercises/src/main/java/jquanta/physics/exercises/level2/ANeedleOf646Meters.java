package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/**
 * Solution of the exercise in
 * exercises/docs/level-2/26_what_holds_up_a_needle_of_646_meters/what_holds_up_a_needle_of_646_meters.md.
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
        // Step 1
        Pressure foot = weight().divide(steel(WALL_AT_THE_FOOT));
        System.out.printf("Weight %.2f MN on %.0f cm2: %.0f MPa, %.1f times enough%n", weight().si / 1e6,
                steel(WALL_AT_THE_FOOT).si * 1e4, foot.si / 1e6, STEEL.si / foot.si);

        // Step 2
        System.out.printf("Three tubes far apart: %.3f m4, one solid bar: %.6f m4, %.0f times less%n", spread(), oneBar(), spread() / oneBar());

        // Step 3
        System.out.printf("The mast can stand alone up to %.0f m, the bar up to %.0f m%n", tallest(spread()).si, tallest(oneBar()).si);

        // Step 4
        for (Piece piece : pieces(CABLES)) {
            System.out.printf("%.0f to %.0f m: can carry %.1f MN, carries %.1f MN, %.1f times enough%n", piece.from().si, piece.to().si,
                    limit(piece.length()).si / 1e6, above(piece.from()).si / 1e6, safety(piece));
        }
        chart().show();

        // Step 5
        System.out.printf("Three cables: %.0f kN, two cables: %.0f kN%n", sideways(0, 120, 240) / 1000, sideways(0, 120) / 1000);
        List<Length> oneLess = new ArrayList<>(CABLES);
        oneLess.remove(1);
        System.out.printf("Without the second row: %.1f times enough%n", safety(pieces(oneLess).get(1)));

        // Extra challenges
        System.out.printf("Tubes 2.4 m apart: up to %.0f m%n", tallest(spread() / 4).si);
        System.out.printf("One row: %.2f%n", safety(pieces(List.of(meters(323))).get(0)));
    }

    /** Step 1: how hard the Earth pulls at the whole mast. */
    static Force weight() {
        return MASS.multiply(EARTH_GRAVITY);
    }

    /** Steps 1 and 2: the area of the steel of all three tubes, if you cut through them. */
    static Area steel(Length wall) {
        double outside = TUBE.si / 2;
        double inside = outside - wall.si;
        return new Area(TUBES * Math.PI * (outside * outside - inside * inside), Area.Unit.m2);
    }

    /** Step 2: how well the steel is spread for bending: area × distance², in m4. */
    static double spread() {
        double distance = WIDTH.si / Math.sqrt(3);
        return steel(WALL_ON_AVERAGE).si * distance * distance / 2;
    }

    /** Step 2: the same, for one solid round bar with as much steel. */
    static double oneBar() {
        double area = steel(WALL_ON_AVERAGE).si;
        return area * area / (4 * Math.PI);
    }

    /** Step 3: how tall a mast can be, if nothing holds it but its foot. */
    static Length tallest(double spread) {
        double weightOfOneMeter = weight().si / HEIGHT.si;
        return meters(Math.cbrt(7.84 * STIFFNESS.si * spread / weightOfOneMeter));
    }

    /** Step 4: how hard you can push at the ends of a piece, until it bends away. */
    static Force limit(Length length) {
        return new Force(Math.PI * Math.PI * STIFFNESS.si * spread() / (length.si * length.si), Force.Unit.N);
    }

    /** Step 4: the weight of everything above this height. */
    static Force above(Length height) {
        return weight().scaleBy(1 - height.si / HEIGHT.si);
    }

    /** Step 4: the mast, cut at every row of cables. The part above the last row isn't in the list. */
    static List<Piece> pieces(List<Length> cables) {
        List<Piece> pieces = new ArrayList<>();
        Length from = Length.ZERO;
        for (Length to : cables) {
            pieces.add(new Piece(from, to));
            from = to;
        }
        return pieces;
    }

    /** Step 4: how many times more a piece can carry than it does. Below 1, it bends away. */
    static double safety(Piece piece) {
        return limit(piece.length()).divide(above(piece.from())).si;
    }

    /** Step 5: how hard cables in these directions pull the mast sideways together, in newtons. */
    static double sideways(double... degrees) {
        double x = 0;
        double y = 0;
        for (double direction : degrees) {
            x += PULL.si * Math.cos(Math.toRadians(direction));
            y += PULL.si * Math.sin(Math.toRadians(direction));
        }
        return Math.hypot(x, y);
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
