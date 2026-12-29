package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.structures.LeaningTower;
import org.djunits.quantity.*;

/** Solution of the exercise in exercises/docs/level-1/19_when_does_the_tower_of_pisa_fall/when_does_the_tower_of_pisa_fall.md. */
public class WhenDoesPisaFall {

    static final LeaningTower PISA = LeaningTower.PISA;
    /** How far the tower leaned in 1990, when it was closed. */
    static final Angle IN_1990 = degrees(5.5);
    /** How much straighter it was in 2001: 1830 arc seconds. There are 3600 in a degree. */
    static final Angle STRAIGHTER = degrees(1830.0 / 3600);

    public static void main(String[] args) {
        // Step 1
        for (double lean : new double[] {1, 2, 5.5, 10}) {
            System.out.printf("%.1f degrees: %.2f m sideways%n", lean, sideways(degrees(lean)).si);
        }

        // Step 2
        System.out.printf("It falls at %.1f degrees%n", inDegrees(fallsAt(PISA.centerOfMass())));

        // Step 3
        System.out.printf("Straight: %.0f kPa%n", PISA.pressure().si / 1000);
        for (double lean : new double[] {0, 2, 4, 5.5, 6.5}) {
            Length sideways = sideways(degrees(lean));
            System.out.printf("%.1f degrees: low side %.0f kPa, high side %.0f kPa%n", lean, PISA.lowSide(sideways).si / 1000,
                    PISA.highSide(sideways).si / 1000);
        }
        System.out.printf("The high side is loose at %.1f degrees%n", inDegrees(looseAt()));
        pressureChart().show();

        // Step 4
        System.out.printf("The high side must sink %.1f cm, and that is %.0f m3 of ground%n", sink(STRAIGHTER).si * 100,
                ground(STRAIGHTER).si);
        System.out.printf("Now it leans %.2f degrees, and the high side pushes with %.0f kPa%n",
                inDegrees(IN_1990.subtract(STRAIGHTER)), PISA.highSide(sideways(IN_1990.subtract(STRAIGHTER))).si / 1000);

        // Step 5
        System.out.printf("Back in time: %.0f years%n", yearsBack(new Length(440, Length.Unit.mm)));

        // Extra challenges
        System.out.printf("Twice as high: %.1f degrees%n", inDegrees(fallsAt(PISA.centerOfMass().scaleBy(2))));
        System.out.printf("Really 2.3 m sideways: low %.0f kPa, high %.0f kPa%n", PISA.lowSide(meters(2.3)).si / 1000,
                PISA.highSide(meters(2.3)).si / 1000);
    }

    /** Step 1: how far the center of mass has moved sideways, if the tower leans this much. */
    static Length sideways(Angle lean) {
        return PISA.centerOfMass().scaleBy(Math.sin(lean.si));
    }

    /** Step 2: does a tower with its center of mass this high fall over on hard rock? */
    static boolean falls(Length centerOfMass, Angle lean) {
        double middle = centerOfMass.si * Math.sin(lean.si);
        double edge = PISA.base().si / 2 * Math.cos(lean.si);
        return middle > edge;
    }

    /** Step 2: the first angle at which it falls, in steps of 0.1 degree. */
    static Angle fallsAt(Length centerOfMass) {
        Angle lean = Angle.ZERO;
        while (!falls(centerOfMass, lean)) {
            lean = lean.add(degrees(0.1));
        }
        return lean;
    }

    /** Step 3: the first angle at which the high side comes loose from the ground, in steps of 0.1 degree. */
    static Angle looseAt() {
        Angle lean = Angle.ZERO;
        while (sideways(lean).lt(PISA.loose())) {
            lean = lean.add(degrees(0.1));
        }
        return lean;
    }

    /** Step 4: how far the high side must sink to turn the tower back this much. */
    static Length sink(Angle back) {
        return PISA.base().scaleBy(Math.sin(back.si));
    }

    /** Step 4: how much ground you must dig away for that. */
    static Volume ground(Angle back) {
        double radius = PISA.base().si / 2;
        Area circle = new Area(Math.PI * radius * radius, Area.Unit.m2);
        return circle.multiply(sink(back).scaleBy(0.5));
    }

    /** Step 5: how many years the top needed to move this far, at 1.5 millimeters a year. */
    static double yearsBack(Length moved) {
        return moved.divide(new Length(1.5, Length.Unit.mm)).si;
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
