package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/**
 * Solution of the exercise in
 * exercises/docs/level-3/24_why_do_they_dig_a_tunnel_too_large/why_do_they_dig_a_tunnel_too_large.md.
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
        // Step 1
        for (int depth : new int[] {10, 800, 2300}) {
            System.out.printf("%d m deep: %.1f MPa%n", depth, pressure(meters(depth)).si / 1e6);
        }

        // Step 2
        System.out.printf("Around the hole: %.0f MPa, and the rock can take %.2f%n", 2 * pressure(meters(800)).si / 1e6, strength(Pressure.ZERO).si / 1e6);
        System.out.printf("Rock with 1 MPa of help: %.1f MPa%n", strength(ARCHES).si / 1e6);

        // Steps 3 and 4
        for (double support : new double[] {0, 0.5, 1, 2, 3, 5}) {
            Edge edge = edge(meters(800), megapascals(support));
            System.out.printf("%.1f MPa: broken up to %.0f m, comes in %.2f m%n", support, edge.radius().si,
                    comesIn(meters(800), megapascals(support)).si);
        }
        chart().show();

        // Step 5
        System.out.printf("To stop it with 0.7 m: %.2f MPa%n", support(meters(800), EXTRA).si / 1e6);
        System.out.printf("To stop it with 0.1 m: %.1f MPa%n", support(meters(800), meters(0.1)).si / 1e6);
        for (double extra : new double[] {0.1, 0.3, 0.7}) {
            Pressure support = support(meters(800), meters(extra));
            System.out.printf("Extra %.1f m: %.1f MPa, concrete of %.1f m%n", extra, support.si / 1e6, thickness(support, megapascals(40)).si);
        }

        // Step 6
        for (int depth : new int[] {500, 1000}) {
            for (int support : new int[] {1, 2}) {
                System.out.printf("%d m deep, %d MPa: %.2f m%n", depth, support, comesIn(meters(depth), megapascals(support)).si);
            }
        }

        // Extra challenges
        System.out.printf("2,300 m deep in this rock: %.0f m%n", comesIn(meters(2300), ARCHES).si);
        System.out.printf("Depth at which nothing breaks: %.0f m%n", ALONE.si / 2 / (ROCK.si * EARTH_GRAVITY.si));
        System.out.printf("Too large: %.0f m3 for every meter%n", Math.PI * (6.5 * 6.5 - 5.8 * 5.8));
    }

    /** Step 1: how hard the rock above pushes, at this depth. */
    static Pressure pressure(Length depth) {
        return ROCK.multiply(EARTH_GRAVITY).multiply(depth).as(Pressure.Unit.Pa);
    }

    /** Step 2: how hard you can squeeze broken rock, if this pressure holds it from the side. */
    static Pressure strength(Pressure side) {
        return ALONE.add(side.scaleBy(HELP));
    }

    /** Step 3: go from the wall into the mountain in small steps, until the rock isn't broken anymore. */
    static Edge edge(Length depth, Pressure support) {
        double twoTimes = 2 * pressure(depth).si;
        double radius = HOLE.si;
        double inward = support.si;
        double around = ALONE.si + HELP * inward;
        while (inward + around < twoTimes) {
            inward += (around - inward) / radius * STEP;
            radius += STEP;
            around = ALONE.si + HELP * inward;
        }
        return new Edge(meters(radius), new Pressure(inward, Pressure.Unit.Pa));
    }

    /** Step 4: how far the wall of the tunnel comes in. */
    static Length comesIn(Length depth, Pressure support) {
        Edge edge = edge(depth, support);
        double less = pressure(depth).subtract(edge.inward()).divide(STIFFNESS).si;
        double atTheEdge = 1.3 * less * edge.radius().si;
        return meters(atTheEdge * Math.pow(edge.radius().si / HOLE.si, LOOSER));
    }

    /** Step 5: how hard you must push back, so that the wall doesn't come in further than this. */
    static Pressure support(Length depth, Length room) {
        double megapascals = 0;
        while (comesIn(depth, megapascals(megapascals)).gt(room)) {
            megapascals += 0.05;
        }
        return megapascals(megapascals);
    }

    /** Step 5: how thick a ring of concrete must be to push back this hard. */
    static Length thickness(Pressure support, Pressure concrete) {
        return HOLE.scaleBy(support.divide(concrete).si);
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
