package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/** Solution of the exercise in exercises/docs/level-1/23_can_a_ship_knock_down_a_bridge/can_a_ship_knock_down_a_bridge.md. */
public class CanAShipKnockDownABridge {

    /** The ship with everything on board: its containers, its fuel, and the steel of the ship itself. */
    static final Mass DALI = new Mass(112_383, Mass.Unit.t);
    /** Only what the ship carries. Engineers use this number in their rule. */
    static final Mass CARGO = new Mass(66_229, Mass.Unit.t);
    /** How fast the ship was when it hit the bridge: 6.4 knots. */
    static final Speed SPEED = new Speed(6.4, Speed.Unit.kt);
    static final Mass CAR = new Mass(1500, Mass.Unit.kg);
    static final Speed HIGHWAY = new Speed(100, Speed.Unit.km_h);
    /** How hard you can push against the pillar before it breaks. */
    static final Force PILLAR = meganewtons(24.5);

    /** How large the chance is, every year, that a ship destroys the bridge. */
    static final double KEY_BRIDGE = 0.003;
    static final double RULE = 0.0001;

    public static void main(String[] args) {
        // Step 1
        System.out.printf("The ship: %.0f MJ, a car: %.2f MJ%n", energy(DALI, SPEED).si / 1e6, energy(CAR, HIGHWAY).si / 1e6);
        System.out.printf("As much as %.0f cars%n", energy(DALI, SPEED).si / energy(CAR, HIGHWAY).si);

        // Step 2
        System.out.printf("Force: %.0f MN, and that's %.1f times too much%n", push(CARGO, SPEED).si / 1e6,
                push(CARGO, SPEED).divide(PILLAR).si);
        System.out.printf("The front of the ship is pushed in %.1f m%n", room(energy(DALI, SPEED), push(CARGO, SPEED)).si);

        // Step 3
        System.out.printf("A safe speed: %.1f knots%n", safeSpeed(CARGO).si / knots(1).si);
        chart().show();

        // Step 4
        System.out.printf("Room to stop: %.1f m%n", room(energy(DALI, SPEED), PILLAR).si);
        System.out.printf("At 8.9 knots: %.1f m%n", room(energy(DALI, knots(8.9)), PILLAR).si);

        // Step 5
        for (int years : new int[] {1, 47, 100}) {
            System.out.printf("%d years: %.1f%%, and by the rule %.1f%%%n", years, 100 * chance(KEY_BRIDGE, years), 100 * chance(RULE, years));
        }

        // Extra challenges
        System.out.printf("A ship of a tenth: %.0f MN%n", push(CARGO.scaleBy(0.1), SPEED).si / 1e6);
        System.out.printf("68 bridges, 10 years: %.0f%%%n", 100 * (1 - Math.pow(1 - chance(RULE, 10), 68)));
    }

    /** Step 1: the energy of something that moves. */
    static Energy energy(Mass mass, Speed speed) {
        return mass.multiply(speed).multiply(speed).scaleBy(0.5).as(Energy.Unit.J);
    }

    /** Step 2: how hard a ship pushes when it hits something hard, by the rule of the engineers. */
    static Force push(Mass cargo, Speed speed) {
        double tons = cargo.si / 1000;
        return meganewtons(0.12 * speed.si * Math.sqrt(tons));
    }

    /** Steps 2 and 4: how much room you need, to stop this energy with this force. */
    static Length room(Energy energy, Force force) {
        return energy.divide(force).as(Length.Unit.m);
    }

    /** Step 3: how fast a ship can be, without breaking the pillar. */
    static Speed safeSpeed(Mass cargo) {
        double knots = 0;
        while (push(cargo, knots(knots + 0.1)).le(PILLAR)) {
            knots = knots + 0.1;
        }
        return knots(knots);
    }

    /** Step 5: the chance that it goes wrong at least once in so many years. */
    static double chance(double everyYear, int years) {
        double nothingHappens = 1;
        for (int year = 1; year <= years; year++) {
            nothingHappens = nothingHappens * (1 - everyYear);
        }
        return 1 - nothingHappens;
    }

    static Speed knots(double number) {
        return new Speed(number, Speed.Unit.kt);
    }

    static Force meganewtons(double number) {
        return new Force(number * 1_000_000, Force.Unit.N);
    }

    /** Step 3: how hard the ship pushes, at every speed. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How hard does the ship push?");
        chart.setXAxis("Speed (knots)");
        chart.setYAxis("Force (MN)");
        for (int i = 0; i <= 20; i++) {
            double knots = i / 2.0;
            chart.addPoint("The Dali", knots, push(CARGO, knots(knots)).si / 1e6);
            chart.addPoint("A ship with a tenth of the cargo", knots, push(CARGO.scaleBy(0.1), knots(knots)).si / 1e6);
            chart.addPoint("What the pillar could take", knots, PILLAR.si / 1e6);
        }
        return chart;
    }
}
