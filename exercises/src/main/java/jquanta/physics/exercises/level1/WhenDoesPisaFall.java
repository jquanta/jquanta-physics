package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.structures.LeaningTower;
import org.djunits.quantity.*;

/**
 * Exercise: when does the Tower of Pisa fall over?
 *
 * The assignment is in exercises/docs/level-1/19_when_does_the_tower_of_pisa_fall. Every method below
 * that says TODO is yours to finish.
 */
public class WhenDoesPisaFall {

    static final LeaningTower PISA = LeaningTower.PISA;
    /** How far the tower leaned in 1990, when it was closed. */
    static final Angle IN_1990 = degrees(5.5);
    /** How much straighter it was in 2001: 1830 arc seconds. There are 3600 in a degree. */
    static final Angle STRAIGHTER = degrees(1830.0 / 3600);

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how far the center of mass has moved sideways, if the tower leans this much. */
    static Length sideways(Angle lean) {
        return null; // TODO
    }

    /** Step 2: does a tower with its center of mass this high fall over on hard rock? */
    static boolean falls(Length centerOfMass, Angle lean) {
        return false; // TODO
    }

    /** Step 2: the first angle at which it falls, in steps of 0.1 degree. */
    static Angle fallsAt(Length centerOfMass) {
        return null; // TODO
    }

    /** Step 3: the first angle at which the high side comes loose from the ground, in steps of 0.1 degree. */
    static Angle looseAt() {
        return null; // TODO
    }

    /** Step 4: how far the high side must sink to turn the tower back this much. */
    static Length sink(Angle back) {
        return null; // TODO
    }

    /** Step 4: how much ground you must dig away for that. */
    static Volume ground(Angle back) {
        return null; // TODO
    }

    /** Step 5: how many years the top needed to move this far, at 1.5 millimeters a year. */
    static double yearsBack(Length moved) {
        return 0; // TODO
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

    /** Step 3: how hard both sides push on the ground, until the high side comes loose. */
    static SimpleChart pressureChart() {
        SimpleChart chart = new SimpleChart("How hard does the tower push on the ground?");
        chart.setXAxis("How far it leans", Angle.Unit.deg);
        chart.setYAxis("Pressure on the ground", Pressure.Unit.kPa);
        for (Angle lean = Angle.ZERO; sideways(lean).lt(PISA.loose()); lean = lean.add(degrees(0.1))) {
            chart.addPoint("The low side", lean, PISA.lowSide(sideways(lean)));
            chart.addPoint("The high side", lean, PISA.highSide(sideways(lean)));
        }
        return chart;
    }
}
