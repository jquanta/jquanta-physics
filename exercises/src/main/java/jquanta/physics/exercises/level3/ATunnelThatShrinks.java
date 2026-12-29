package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/**
 * Exercise: why do they dig a tunnel too large?
 *
 * The assignment is in exercises/docs/level-3/24_why_do_they_dig_a_tunnel_too_large. Every method below
 * that says TODO is yours to finish.
 */
public class ATunnelThatShrinks {

    static final Density ROCK = new Density(2650, Density.Unit.kg_m3);
    /** Half of the width of the hole. */
    static final Length HOLE = new Length(6.5, Length.Unit.m);
    /** How strong the broken rock at Sedrun is, if nothing holds it. */
    static final Pressure ALONE = megapascals(0.96);
    /** How much stronger it gets, for every MPa that holds it from the side. */
    static final double HELP = 2.56;
    /** How hard it is to squeeze the rock. */
    static final Pressure STIFFNESS = megapascals(2000);
    /** Broken rock needs more room than whole rock. */
    static final double LOOSER = 1.3;
    /** How much too large they dug the tunnel, on every side. */
    static final Length EXTRA = new Length(0.7, Length.Unit.m);
    /** Steel arches that slide push back this hard. */
    static final Pressure ARCHES = megapascals(1);

    static final double STEP = 0.001;

    /** Where the broken rock ends, and how hard the rock pushes toward the hole there. */
    record Edge(Length radius, Pressure inward) {
    }

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how hard the rock above pushes, at this depth. */
    static Pressure pressure(Length depth) {
        return null; // TODO
    }

    /** Step 2: how hard you can squeeze broken rock, if this pressure holds it from the side. */
    static Pressure strength(Pressure side) {
        return null; // TODO
    }

    /** Step 3: go from the wall into the mountain in small steps, until the rock isn't broken anymore. */
    static Edge edge(Length depth, Pressure support) {
        return null; // TODO
    }

    /** Step 4: how far the wall of the tunnel comes in. */
    static Length comesIn(Length depth, Pressure support) {
        return null; // TODO
    }

    /** Step 5: how hard you must push back, so that the wall doesn't come in further than this. */
    static Pressure support(Length depth, Length room) {
        return null; // TODO
    }

    /** Step 5: how thick a ring of concrete must be to push back this hard. */
    static Length thickness(Pressure support, Pressure concrete) {
        return null; // TODO
    }

    static Length meters(double number) {
        return new Length(number, Length.Unit.m);
    }

    static Pressure megapascals(double number) {
        return new Pressure(number * 1_000_000, Pressure.Unit.Pa);
    }

    /** Step 4: how far the wall comes in, if you push back harder and harder. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("800 meters deep: how far does the rock come in?");
        chart.setXAxis("How hard the tunnel pushes back (MPa)");
        chart.setYAxis("Rock that comes in (m)");
        for (int i = 4; i <= 60; i++) {
            chart.addPoint("The rock", i / 10.0, comesIn(meters(800), megapascals(i / 10.0)).si);
            chart.addPoint("The extra room", i / 10.0, EXTRA.si);
        }
        return chart;
    }
}
