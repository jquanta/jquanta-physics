package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/**
 * Solution of the exercise in
 * exercises/docs/level-3/23_which_buildings_does_an_earthquake_choose/which_buildings_does_an_earthquake_choose.md.
 */
public class WhichBuildingsFall {

    /** A building that swings by itself, in its own rhythm. The damping is 0 if it never calms down. */
    record Building(Duration period, double damping) {

        /** How hard every kilogram is pulled back, for each meter that the building leans. */
        double stiffness() {
            double omega = 2 * Math.PI / period.si;
            return omega * omega;
        }
    }

    /** Ground that shakes in one rhythm. It gets stronger, stays strong for a while, and calms down. */
    record Quake(Acceleration strength, Duration period, Duration strong, Duration calming, Duration end) {

        /** How hard the ground accelerates, so many seconds after the start. */
        double at(double seconds) {
            double part = Math.min(1, seconds / 5);
            if (seconds > strong.si) {
                part = Math.max(0, (end.si - seconds) / calming.si);
            }
            return strength.si * part * Math.sin(2 * Math.PI * seconds / period.si);
        }
    }

    /** The old lake below Mexico City, on 19 September 1985. */
    static final Quake LAKE = new Quake(g(0.10), seconds(2), seconds(35), seconds(15), seconds(50));
    /** Hard ground, like that below a hospital in Los Angeles, on 17 January 1994. */
    static final Quake HARD_GROUND = new Quake(g(0.35), seconds(0.7), seconds(10), seconds(5), seconds(15));

    /** The hospital, if it stood on the ground, and on its blocks of rubber and lead. */
    static final Building HOSPITAL = new Building(seconds(0.8), 0.057);
    static final Building ON_RUBBER = new Building(seconds(1.3), 0.12);

    /** The buildings that were badly damaged could take a push of 12% of their own weight, on average. */
    static final Acceleration STRENGTH = g(0.122);
    static final Acceleration STRONGER = g(0.166);
    static final Acceleration NEVER_CRACKS = g(1000);

    static final double STEP = 0.005;

    public static void main(String[] args) {
        // Step 1
        for (int floors : new int[] {3, 10, 20, 44}) {
            System.out.printf("%d floors: %.1f s%n", floors, building(floors).period().si);
        }

        // Steps 2 and 3
        for (int floors : new int[] {3, 10, 15, 20, 25, 44}) {
            System.out.printf("%d floors: leans %.0f cm, and feels %.0f%% of its weight%n", floors,
                    100 * furthest(building(floors), LAKE, NEVER_CRACKS).si, 100 * felt(building(floors), LAKE).si / EARTH_GRAVITY.si);
        }
        feltChart().show();

        // Step 4
        for (int floors : new int[] {3, 8, 9, 10, 12, 15, 16, 17, 20, 25, 30, 44}) {
            System.out.printf("%d floors: %.1f times as far as the first crack, and if it's stronger %.1f%n", floors,
                    damage(building(floors), LAKE, STRENGTH), damage(building(floors), LAKE, STRONGER));
        }
        damageChart().show();

        // Step 5
        System.out.printf("Hospital on the ground: %.0f%%, and on rubber: %.0f%%%n",
                100 * felt(HOSPITAL, HARD_GROUND).si / EARTH_GRAVITY.si, 100 * felt(ON_RUBBER, HARD_GROUND).si / EARTH_GRAVITY.si);
        System.out.printf("On the lake: %.0f%%, and on rubber: %.0f%%%n",
                100 * felt(HOSPITAL, LAKE).si / EARTH_GRAVITY.si, 100 * felt(ON_RUBBER, LAKE).si / EARTH_GRAVITY.si);

        // Extra challenges
        Building calm = new Building(seconds(2), 0.10);
        System.out.printf("20 floors, twice the damping: %.0f%%%n", 100 * felt(calm, LAKE).si / EARTH_GRAVITY.si);
        Quake shorter = new Quake(g(0.10), seconds(2), seconds(10), seconds(5), seconds(15));
        System.out.printf("20 floors, a short quake: %.0f%%%n", 100 * felt(building(20), shorter).si / EARTH_GRAVITY.si);
        System.out.printf("10 floors, a short quake: %.1f times%n", damage(building(10), shorter, STRENGTH));
        System.out.printf("Rubber for 4 seconds: %.0f%%%n", 100 * felt(new Building(seconds(4), 0.12), LAKE).si / EARTH_GRAVITY.si);
    }

    /** Step 1: an ordinary building. It needs a tenth of a second for each floor, to swing back and forth once. */
    static Building building(int floors) {
        return new Building(seconds(floors / 10.0), 0.05);
    }

    /**
     * Steps 2 and 4: how far the building leans at most. After the first crack, it's softer, and it stays softer.
     *
     * @param strength how hard every kilogram can be pushed, until the first crack
     */
    static Length furthest(Building building, Quake quake, Acceleration strength) {
        double leans = 0;
        double speed = 0;
        double furthest = 0;
        double stiffness = building.stiffness();
        for (double time = 0; time < quake.end().si; time += STEP) {
            double omega = Math.sqrt(stiffness);
            double acceleration = -quake.at(time) - stiffness * leans - 2 * building.damping() * omega * speed;
            speed += acceleration * STEP;
            leans += speed * STEP;
            if (Math.abs(leans) > furthest) {
                furthest = Math.abs(leans);
                stiffness = Math.min(stiffness, strength.si / furthest);
            }
        }
        return new Length(furthest, Length.Unit.m);
    }

    /** Step 3: how hard every kilogram of the building is pushed, if it never cracks. */
    static Acceleration felt(Building building, Quake quake) {
        return new Acceleration(building.stiffness() * furthest(building, quake, NEVER_CRACKS).si, Acceleration.Unit.m_s2);
    }

    /** Step 4: how many times further the building leans than at its first crack. Below 1, nothing is broken. */
    static double damage(Building building, Quake quake, Acceleration strength) {
        double firstCrack = strength.si / building.stiffness();
        return furthest(building, quake, strength).si / firstCrack;
    }

    static Duration seconds(double number) {
        return new Duration(number, Duration.Unit.s);
    }

    /** An acceleration, as a part of the gravity of the Earth. */
    static Acceleration g(double part) {
        return EARTH_GRAVITY.scaleBy(part);
    }

    /** Step 3: how hard buildings are pushed, from 1 to 45 floors. */
    static SimpleChart feltChart() {
        SimpleChart chart = new SimpleChart("Mexico City, 1985: buildings that never crack");
        chart.setXAxis("Floors");
        chart.setYAxis("Push (% of its own weight)");
        for (int floors = 1; floors <= 45; floors++) {
            chart.addPoint("What a building feels", floors, 100 * felt(building(floors), LAKE).si / EARTH_GRAVITY.si);
            chart.addPoint("What a weak building can take", floors, 100 * STRENGTH.si / EARTH_GRAVITY.si);
        }
        return chart;
    }

    /** Step 4: how far buildings lean after they crack. */
    static SimpleChart damageChart() {
        SimpleChart chart = new SimpleChart("Mexico City, 1985: buildings that crack");
        chart.setXAxis("Floors");
        chart.setYAxis("Times further than the first crack");
        for (int floors = 1; floors <= 45; floors++) {
            chart.addPoint("Weak buildings", floors, damage(building(floors), LAKE, STRENGTH));
            chart.addPoint("Stronger buildings", floors, damage(building(floors), LAKE, STRONGER));
        }
        return chart;
    }
}
