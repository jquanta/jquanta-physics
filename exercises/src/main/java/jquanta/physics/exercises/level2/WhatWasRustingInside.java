package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/**
 * Exercise: what was rusting inside the bridge of Genoa?
 *
 * The assignment is in exercises/docs/level-2/25_what_was_rusting_inside_the_bridge. Every method below
 * that says TODO is yours to finish.
 */
public class WhatWasRustingInside {

    /** Every strand is a rope of 7 steel wires. */
    static final int WIRES = 464 * 7;
    /** How thick a new wire is. */
    static final Length WIRE = new Length(4.11, Length.Unit.mm);
    /** How hard you can pull at new steel, before it breaks. */
    static final Pressure NEW_STEEL = megapascals(1750);
    /** The same, for wires from the bridge that had rusted for a long time. */
    static final Pressure RUSTY_STEEL = megapascals(1361);
    /** How hard the bridge pulled at the stay on its last day. */
    static final Force LOAD = new Force(26.8e6, Force.Unit.N);

    /** Around 1992, they opened a stay of another tower. 30% of the steel was gone. */
    static final int FIRST_LOOK = 1992;
    static final double GONE_AT_FIRST_LOOK = 0.30;
    /** After it fell, experts studied the stay that broke. 61% of the steel was gone. */
    static final int LAST_LOOK = 2018;
    static final double GONE_AT_LAST_LOOK = 0.61;

    /** When rust begins to eat the steel, and how much it takes from the outside of every wire each year. */
    record Rust(double start, Length perYear) {
    }

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: the area of a round piece of steel, when you cut it. */
    static Area area(Length thickness) {
        return null; // TODO
    }

    /** Steps 1 and 2: how thick a piece is, when rust has eaten this deep from every side. */
    static Length left(Length thickness, Length depth) {
        return null; // TODO
    }

    /** Step 1: how hard you can pull at all wires together. */
    static Force strength(Length depth, Pressure steel) {
        return null; // TODO
    }

    /** Step 1: how many times stronger the stay is than it must be. Below 1, it breaks. */
    static double safety(Length depth, Pressure steel) {
        return 0; // TODO
    }

    /** Step 2: the part of the steel that is gone. */
    static double gone(Length thickness, Length depth) {
        return 0; // TODO
    }

    /** Step 2: how thick one round bar would be, with as much steel as all wires together. */
    static Length oneBar() {
        return WIRE.scaleBy(Math.sqrt(WIRES));
    }

    /** Step 3: how deep the rust is in a wire, when this part of the steel is gone. */
    static Length depth(double gone) {
        return null; // TODO
    }

    /** Step 4: when the rust began, and how fast it goes, from the two times that people looked. */
    static Rust rust() {
        return null; // TODO
    }

    /** Step 5: how deep the rust is in this year. */
    static Length depthIn(double year) {
        return null; // TODO
    }

    /** Step 5: the first year in which the stay is too weak. */
    static int breaks(Pressure steel) {
        return 0; // TODO
    }

    /** Step 6: how many new strands make the stay 2.8 times as strong as it must be again. */
    static int newStrands(int year) {
        return 0; // TODO
    }

    static Pressure megapascals(double number) {
        return new Pressure(number * 1_000_000, Pressure.Unit.Pa);
    }

    static Length millimeters(double number) {
        return new Length(number, Length.Unit.mm);
    }

    /** Step 5: how many times stronger the stay is than it must be, in every year. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How strong is the stay?");
        chart.setXAxis("Years after the opening in 1967");
        chart.setYAxis("Times enough");
        for (int age = 0; age <= 60; age++) {
            chart.addPoint("If the steel stays as good as new", age, safety(depthIn(1967 + age), NEW_STEEL));
            chart.addPoint("With steel that rusted", age, safety(depthIn(1967 + age), RUSTY_STEEL));
            chart.addPoint("Too weak below this line", age, 1);
        }
        return chart;
    }
}
