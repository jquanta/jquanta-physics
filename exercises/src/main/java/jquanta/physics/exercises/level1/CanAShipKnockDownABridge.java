package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/**
 * Exercise: can a slow ship knock down a bridge?
 *
 * The assignment is in exercises/docs/level-1/23_can_a_ship_knock_down_a_bridge. Every method below
 * that says TODO is yours to finish.
 */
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
        // Your program starts here
    }

    /** Step 1: the energy of something that moves. */
    static Energy energy(Mass mass, Speed speed) {
        return null; // TODO
    }

    /** Step 2: how hard a ship pushes when it hits something hard, by the rule of the engineers. */
    static Force push(Mass cargo, Speed speed) {
        return null; // TODO
    }

    /** Steps 2 and 4: how much room you need, to stop this energy with this force. */
    static Length room(Energy energy, Force force) {
        return null; // TODO
    }

    /** Step 3: how fast a ship can be, without breaking the pillar. */
    static Speed safeSpeed(Mass cargo) {
        return null; // TODO
    }

    /** Step 5: the chance that it goes wrong at least once in so many years. */
    static double chance(double everyYear, int years) {
        return 0; // TODO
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
