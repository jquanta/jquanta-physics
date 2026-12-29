package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/** Solution of the exercise in exercises/docs/level-1/22_why_did_the_walkway_fall/why_did_the_walkway_fall.md. */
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
        // Step 1
        System.out.printf("One walkway: %.0f kN, and one nut: %.1f kN%n", weight(WALKWAY).si / 1000, perNut().si / 1000);

        for (Design design : Design.values()) {
            // Step 2
            System.out.printf("%s: the upper nut carries %.1f kN%n", design, upperNut(design, 0).si / 1000);
            // Step 3
            System.out.printf("  must carry %.0f kN, and that's %.0f%%%n", needed(design).si / 1000, 100 * partOfTheRule(design));
            // Step 4
            System.out.printf("  %d people on every piece%n", people(design));
        }
        chart().show();

        // Step 5
        System.out.printf("The rod: %.0f MPa%n", stress(upperNut(Design.TWO_SHORT_RODS, 0)).si / 1e6);

        // Extra challenges
        System.out.printf("Three walkways: %.0f kN%n", perNut().si * 3 / 1000);
    }

    /** Step 1: how hard the Earth pulls at this mass. */
    static Force weight(Mass mass) {
        return mass.multiply(EARTH_GRAVITY);
    }

    /** Step 1: what one nut carries, if it carries one empty walkway. */
    static Force perNut() {
        return weight(WALKWAY).scaleBy(1.0 / NUTS);
    }

    /** Steps 2 and 4: what a nut below the upper walkway carries, with so many people on every piece of both walkways. */
    static Force upperNut(Design design, int people) {
        Force oneWalkway = perNut().add(weight(PERSON).scaleBy(people / 2.0));
        return switch (design) {
            case ONE_LONG_ROD -> oneWalkway;
            case TWO_SHORT_RODS -> oneWalkway.scaleBy(2);
        };
    }

    /** Step 3: what the beam above that nut must be able to carry, by the rules. */
    static Force needed(Design design) {
        return switch (design) {
            case ONE_LONG_ROD -> RULE;
            case TWO_SHORT_RODS -> RULE.scaleBy(2);
        };
    }

    /** Step 3: the strength of the beam, as a part of what the rules ask. */
    static double partOfTheRule(Design design) {
        return STRENGTH.divide(needed(design)).si;
    }

    /** Step 4: how many people can stand on every piece of both walkways, until the beam is too weak. */
    static int people(Design design) {
        int people = 0;
        while (upperNut(design, people + 1).le(STRENGTH)) {
            people = people + 1;
        }
        return people;
    }

    /** Step 5: how hard this force pulls at the steel of the rod. */
    static Pressure stress(Force force) {
        double radius = ROD.si / 2;
        return force.divide(new Area(Math.PI * radius * radius, Area.Unit.m2));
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
