package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/**
 * Exercise: one small change, and two walkways fall down. What did the nut have to carry?
 *
 * The assignment is in exercises/docs/level-1/22_why_did_the_walkway_fall. Every method below
 * that says TODO is yours to finish.
 */
public class WhyDidTheWalkwayFall {

    /** How the two walkways hang: both on one long rod, or the lower one on the beams of the upper one. */
    enum Design {
        ONE_LONG_ROD, TWO_SHORT_RODS
    }

    /** The mass of one walkway. */
    static final Mass WALKWAY = new Mass(29_000, Mass.Unit.kg);
    /** Every walkway has 4 pieces, and every piece hangs on 2 nuts. */
    static final int NUTS = 4 * 2;
    static final Mass PERSON = new Mass(75, Mass.Unit.kg);
    /** What the beam above one nut could carry. After that, the nut is pulled through the beam. */
    static final Force STRENGTH = kilonewtons(91);
    /** What the beam above one nut must be able to carry for one walkway, by the rules of the city. */
    static final Force RULE = kilonewtons(151);
    /** How thick the steel rods were. */
    static final Length ROD = new Length(32, Length.Unit.mm);

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how hard the Earth pulls at this mass. */
    static Force weight(Mass mass) {
        return null; // TODO
    }

    /** Step 1: what one nut carries, if it carries one empty walkway. */
    static Force perNut() {
        return null; // TODO
    }

    /** Steps 2 and 4: what a nut below the upper walkway carries, with so many people on every piece of both walkways. */
    static Force upperNut(Design design, int people) {
        return null; // TODO
    }

    /** Step 3: what the beam above that nut must be able to carry, by the rules. */
    static Force needed(Design design) {
        return null; // TODO
    }

    /** Step 3: the strength of the beam, as a part of what the rules ask. */
    static double partOfTheRule(Design design) {
        return 0; // TODO
    }

    /** Step 4: how many people can stand on every piece of both walkways, until the beam is too weak. */
    static int people(Design design) {
        return 0; // TODO
    }

    /** Step 5: how hard this force pulls at the steel of the rod. */
    static Pressure stress(Force force) {
        return null; // TODO
    }

    static Force kilonewtons(double number) {
        return new Force(number * 1000, Force.Unit.N);
    }

    /** Step 4: what the upper nut carries, with more and more people. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("What does the upper nut carry?");
        chart.setXAxis("People on every piece of both walkways");
        chart.setYAxis("Force (kN)");
        for (int people = 0; people <= 160; people += 5) {
            chart.addPoint("One long rod", people, upperNut(Design.ONE_LONG_ROD, people).si / 1000);
            chart.addPoint("Two short rods", people, upperNut(Design.TWO_SHORT_RODS, people).si / 1000);
            chart.addPoint("What the beam could carry", people, STRENGTH.si / 1000);
        }
        return chart;
    }
}
