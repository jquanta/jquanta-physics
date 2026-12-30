package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/**
 * Solution of the exercise in
 * exercises/docs/level-2/25_what_was_rusting_inside_the_bridge/what_was_rusting_inside_the_bridge.md.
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
        // Step 1
        Length none = Length.ZERO;
        System.out.printf("A new stay: %.1f MN, %.1f times enough%n", strength(none, NEW_STEEL).si / 1e6, safety(none, NEW_STEEL));

        // Step 2
        for (double depth : new double[] {0.1, 0.3, 0.5, 0.8}) {
            System.out.printf("%.1f mm of rust: %.0f%% of a wire is gone, and %.1f%% of one thick bar%n", depth,
                    100 * gone(WIRE, millimeters(depth)), 100 * gone(oneBar(), millimeters(depth)));
        }
        System.out.printf("One bar: %.0f mm%n", oneBar().si * 1000);

        // Step 3
        for (double part : new double[] {0.10, 0.20, 0.61}) {
            System.out.printf("%.0f%% gone: %.2f mm, %.2f times enough, and with rusty steel %.2f%n", 100 * part, 1000 * depth(part).si,
                    safety(depth(part), NEW_STEEL), safety(depth(part), RUSTY_STEEL));
        }

        // Step 4
        Rust rust = rust();
        System.out.printf("Rust since %.0f, %.4f mm each year%n", rust.start(), 1000 * rust.perYear().si);

        // Step 5
        System.out.printf("Breaks in %d with rusty steel, and in %d with new steel%n", breaks(RUSTY_STEEL), breaks(NEW_STEEL));
        chart().show();

        // Step 6
        for (int year : new int[] {1992, 2005, 2017}) {
            System.out.printf("%d: %d new strands%n", year, newStrands(year));
        }

        // Extra challenges
        System.out.printf("Wires of 8.2 mm: %.0f%% gone in 2018%n", 100 * gone(WIRE.scaleBy(2), depthIn(2018)));
        System.out.printf("Half as fast: breaks in %d%n", breaks(RUSTY_STEEL, 0.5));
    }

    /** Step 1: the area of a round piece of steel, when you cut it. */
    static Area area(Length thickness) {
        double radius = thickness.si / 2;
        return new Area(Math.PI * radius * radius, Area.Unit.m2);
    }

    /** Steps 1 and 2: how thick a piece is, when rust has eaten this deep from every side. */
    static Length left(Length thickness, Length depth) {
        return new Length(Math.max(0, thickness.si - 2 * depth.si), Length.Unit.m);
    }

    /** Step 1: how hard you can pull at all wires together. */
    static Force strength(Length depth, Pressure steel) {
        return steel.multiply(area(left(WIRE, depth))).scaleBy(WIRES).as(Force.Unit.N);
    }

    /** Step 1: how many times stronger the stay is than it must be. Below 1, it breaks. */
    static double safety(Length depth, Pressure steel) {
        return strength(depth, steel).divide(LOAD).si;
    }

    /** Step 2: the part of the steel that is gone. */
    static double gone(Length thickness, Length depth) {
        return 1 - area(left(thickness, depth)).divide(area(thickness)).si;
    }

    /** Step 2: how thick one round bar would be, with as much steel as all wires together. */
    static Length oneBar() {
        return WIRE.scaleBy(Math.sqrt(WIRES));
    }

    /** Step 3: how deep the rust is in a wire, when this part of the steel is gone. */
    static Length depth(double gone) {
        return WIRE.scaleBy((1 - Math.sqrt(1 - gone)) / 2);
    }

    /** Step 4: when the rust began, and how fast it goes, from the two times that people looked. */
    static Rust rust() {
        Length first = depth(GONE_AT_FIRST_LOOK);
        Length last = depth(GONE_AT_LAST_LOOK);
        Length perYear = last.subtract(first).scaleBy(1.0 / (LAST_LOOK - FIRST_LOOK));
        return new Rust(FIRST_LOOK - first.si / perYear.si, perYear);
    }

    /** Step 5: how deep the rust is in this year. */
    static Length depthIn(double year) {
        Rust rust = rust();
        return rust.perYear().scaleBy(Math.max(0, year - rust.start()));
    }

    /** Step 5: the first year in which the stay is too weak. */
    static int breaks(Pressure steel) {
        int year = 1967;
        while (safety(depthIn(year), steel) >= 1) {
            year++;
        }
        return year;
    }

    /** Step 6: how many new strands make the stay 2.8 times as strong as it must be again. */
    static int newStrands(int year) {
        double strand = NEW_STEEL.si * area(WIRE).si * 7;
        double missing = 2.8 * LOAD.si - strength(depthIn(year), RUSTY_STEEL).si;
        return (int) Math.ceil(missing / strand);
    }

    /** Extra challenge: the first year in which the stay is too weak, when the rust is slower or faster than it really was. */
    static int breaks(Pressure steel, double speed) {
        int year = 1967;
        while (safety(depthIn(year).scaleBy(speed), steel) >= 1) {
            year++;
        }
        return year;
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
