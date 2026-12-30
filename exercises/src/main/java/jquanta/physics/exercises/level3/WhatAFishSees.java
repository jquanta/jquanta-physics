package jquanta.physics.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.waves.Light;
import org.djunits.quantity.*;
import org.djunits.util.Constants;

/**
 * Solution of the exercise in exercises/docs/level-3/4_what_a_fish_sees.
 */
public class WhatAFishSees {

    static final double AIR = 1;
    static final double WATER = 1.33;
    static final double SEA_WATER = 1.34;
    static final double RED = 1.331;
    static final double VIOLET = 1.339;
    private static final double GLASS = 1.52;

    static final Length YOUR_EYES = meters(1.6);
    static final Length DEPTH = meters(1);
    static final Length DISTANCE = meters(4);

    public static void main(String[] args) {
        // Step 1
        System.out.println("The window is " + windowAngle(WATER) + " wide, and " + windowWidth(DEPTH) + " at the surface");
        System.out.println("In the sea, it is " + windowAngle(SEA_WATER) + " wide");

        // Step 2 and 3
        Length bySnell = entryBySnell(YOUR_EYES, DEPTH, DISTANCE);
        Length byTime = entryByTime(YOUR_EYES, DEPTH, DISTANCE);
        System.out.println("The light enters the water at " + bySnell + ", and the fastest way is at " + byTime);
        System.out.println("The fish sees your eyes " + angleInWater(bySnell) + " from straight up. Without refraction: "
                + angle(DISTANCE, YOUR_EYES.add(DEPTH)));
        System.out.println("The straight line takes " + extraTime(straightEntry(), bySnell) + " ns longer");

        // Step 4
        System.out.println("The fish seems to be at a depth of " + apparentDepth());

        // Step 5
        SimpleChart chart = new SimpleChart("What a fish sees");
        chart.setXAxis("Height above the horizon", Angle.Unit.deg);
        chart.setYAxis("Where the fish sees it, from straight up", Angle.Unit.deg);
        for (int height = 0; height <= 90; height++) {
            Angle fromAbove = degrees(90 - height);
            chart.addPoint("With water", degrees(height), Light.refractionAngle(fromAbove, AIR, WATER));
            chart.addPoint("Without water", degrees(height), fromAbove);
        }
        chart.show();

        // Extra challenges
        System.out.println("Through the glass: " + throughGlass(degrees(30)) + ", and without glass: "
                + Light.refractionAngle(degrees(30), WATER, AIR));
        System.out.println("The window for red: " + Light.criticalAngle(RED, AIR) + ", and for violet: "
                + Light.criticalAngle(VIOLET, AIR));
    }

    static Length meters(double value) {
        return new Length(value, Length.Unit.m);
    }

    static Angle degrees(double value) {
        return new Angle(value, Angle.Unit.deg);
    }

    /** The angle with the line that stands straight on the surface. */
    static Angle angle(Length sideways, Length height) {
        return degrees(Math.toDegrees(Math.atan2(sideways.si, height.si)));
    }

    static Angle windowAngle(double water) {
        return Light.criticalAngle(water, AIR).scaleBy(2);
    }

    static Length windowWidth(Length depth) {
        return depth.scaleBy(2 * Math.tan(Light.criticalAngle(WATER, AIR).si));
    }

    /** Where the light must enter the water to obey Snell's law. Measured from your feet. */
    static Length entryBySnell(Length eyes, Length depth, Length distance) {
        Length tooClose = Length.ZERO;
        Length tooFar = distance;
        while (tooFar.subtract(tooClose).gt(new Length(0.001, Length.Unit.mm))) {
            Length middle = tooClose.add(tooFar).scaleBy(0.5);
            Angle bent = Light.refractionAngle(angle(middle, eyes), AIR, WATER);

            // Follow the light to the depth of the fish. Does it pass in front of the fish, or behind it?
            Length arrives = middle.add(depth.scaleBy(Math.tan(bent.si)));
            if (arrives.lt(distance)) {
                tooClose = middle;
            } else {
                tooFar = middle;
            }
        }
        return tooClose;
    }

    /** Where the light must enter the water to arrive as early as possible. This method knows nothing about angles. */
    static Length entryByTime(Length eyes, Length depth, Length distance) {
        Length from = Length.ZERO;
        Length to = distance;
        while (to.subtract(from).gt(new Length(0.01, Length.Unit.mm))) {
            Length third = to.subtract(from).scaleBy(1.0 / 3);
            Length left = from.add(third);
            Length right = to.subtract(third);
            if (travelTime(eyes, depth, distance, left).lt(travelTime(eyes, depth, distance, right))) {
                to = right;
            } else {
                from = left;
            }
        }
        return from;
    }

    static Duration travelTime(Length eyes, Length depth, Length distance, Length entry) {
        Length inAir = meters(Math.hypot(entry.si, eyes.si));
        Length inWater = meters(Math.hypot(distance.subtract(entry).si, depth.si));
        return inAir.scaleBy(AIR).add(inWater.scaleBy(WATER)).divide(Constants.LIGHTSPEED);
    }

    /** The light goes from the water into the glass of an aquarium, and then into the air. */
    static Angle throughGlass(Angle inWater) {
        return Light.refractionAngle(Light.refractionAngle(inWater, WATER, GLASS), GLASS, AIR);
    }

    static Angle angleInWater(Length entry) {
        return angle(DISTANCE.subtract(entry), DEPTH);
    }

    /** Where a straight line from your eyes to the fish goes through the surface. */
    static Length straightEntry() {
        return DISTANCE.scaleBy(YOUR_EYES.divide(YOUR_EYES.add(DEPTH)).si);
    }

    static double extraTime(Length entry, Length best) {
        return travelTime(YOUR_EYES, DEPTH, DISTANCE, entry).subtract(travelTime(YOUR_EYES, DEPTH, DISTANCE, best))
                .getInUnit(Duration.Unit.ns);
    }

    /** You think that light goes straight, so you look for the fish on the line from your eyes through the surface. */
    static Length apparentDepth() {
        Length entry = entryBySnell(YOUR_EYES, DEPTH, DISTANCE);
        return DISTANCE.subtract(entry).scaleBy(YOUR_EYES.divide(entry).si);
    }
}
