package jquanta.physics.exercises.level1;

import jquanta.common.Rounded;
import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoCorridor;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import jquanta.physics.earth.Horizon;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.Area;
import org.djunits.quantity.Length;

/**
 * Solution of the exercise in exercises/docs/level-1/14_how_far_can_you_see_a_wind_turbine.
 */
public class HowFarCanYouSeeAWindTurbine {

    /** The average radius of the Earth, from NASA. */
    static final Length EARTH = SolarSystem.EARTH.radius();

    /** Our choice: your eyes, 1.70 meters above the sea. */
    static final Length EYES = meters(1.7);

    /** A wind turbine of Hollandse Kust Zuid, from Vattenfall: the tip of a blade that points straight up. */
    static final Length TIP = meters(225.8);
    static final Length ROTOR = meters(200);

    /** The beach next to the pier of Scheveningen, from Wikipedia. */
    static final GeoPlace PIER = new GeoPlace(52.11722, 4.28000);
    /** The turbine of Hollandse Kust Zuid that is nearest to the pier, from OpenStreetMap. */
    static final GeoPlace NEAREST_TURBINE = new GeoPlace(52.24586, 4.10473);
    /** The turbine that is farthest away from the pier, from OpenStreetMap. */
    static final GeoPlace FARTHEST_TURBINE = new GeoPlace(52.38500, 3.94783);

    /** Step 4: how precisely you try the heights. */
    static final Length ONE_CENTIMETER = new Length(1, Length.Unit.cm);

    // Extra challenges
    /** The top of the Ferris wheel on the pier, SkyView de Pier: 50 meters above the sea. */
    static final Length FERRIS_WHEEL = meters(50);
    /** The turbine of Hollandse Kust Noord that is nearest to the pier, from OpenStreetMap. */
    static final GeoPlace NEAREST_IN_THE_NORTH = new GeoPlace(52.64380, 4.17371);
    /** The tip of a turbine of Hollandse Kust Noord, from CrossWind. */
    static final Length TIP_IN_THE_NORTH = meters(225.5);
    /** Light bends a little in the air. It is as if the Earth were 7/6 as large. */
    static final Length BENT_EARTH = EARTH.scaleBy(7.0 / 6);

    public static void main(String[] args) {
        // Step 1
        System.out.println("Your horizon: " + Rounded.text(horizon(EYES), Length.Unit.km));
        Area large = EARTH.multiply(EYES).scaleBy(2);
        Area small = EYES.multiply(EYES);
        System.out.printf("2Rh = %.0f m², h² = %.2f m², %.0f times as small%n", large.si, small.si, large.si / small.si);
        Length difference = horizon(EYES).subtract(horizonWithoutTheSmallPart(EYES));
        System.out.println("Without h², the horizon is " + Rounded.text(difference, Length.Unit.mm) + " closer");

        // Step 2
        System.out.println("The hub: " + Rounded.text(hub(), Length.Unit.m));
        System.out.println("Horizon of the tip: " + Rounded.text(horizon(TIP), Length.Unit.km)
                + ", of the hub: " + Rounded.text(horizon(hub()), Length.Unit.km));
        System.out.println("You see the tip up to " + Rounded.text(farthestVisible(EYES, TIP), Length.Unit.km)
                + ", and the hub up to " + Rounded.text(farthestVisible(EYES, hub()), Length.Unit.km));
        System.out.println("The library says " + Rounded.text(Horizon.farthestVisible(EYES, TIP), Length.Unit.km));

        // Step 3
        Length nearest = PIER.distanceTo(NEAREST_TURBINE);
        Length farthest = PIER.distanceTo(FARTHEST_TURBINE);
        System.out.println("The nearest turbine: " + Rounded.text(nearest, Length.Unit.km)
                + ", the farthest: " + Rounded.text(farthest, Length.Unit.km));
        System.out.println("You see the tip of the farthest one: " + farthest.lt(farthestVisible(EYES, TIP))
                + ", and its hub: " + farthest.lt(farthestVisible(EYES, hub())));

        // Step 4
        for (Length distance : new Length[] {nearest, farthest}) {
            Length hidden = hiddenHeight(EYES, distance);
            System.out.println("At " + Rounded.text(distance, Length.Unit.km) + ", hidden: "
                    + Rounded.text(hidden, Length.Unit.m) + ", the library says "
                    + Rounded.text(Horizon.hiddenHeight(EYES, distance), Length.Unit.m) + ". You see "
                    + Rounded.text(TIP.subtract(hidden), Length.Unit.m) + " of the turbine, and "
                    + Math.round(100 * hidden.divide(hub()).si) + "% of the tower is hidden");
        }

        // Step 5
        chart().show();

        // Step 6
        showMap(farthestVisible(EYES, TIP), farthestVisible(EYES, hub()));

        // Extra challenges
        System.out.println("From the Ferris wheel: your horizon is " + Rounded.text(horizon(FERRIS_WHEEL), Length.Unit.km)
                + ", hidden of the farthest turbine: " + Rounded.text(hiddenHeight(FERRIS_WHEEL, farthest), Length.Unit.m));
        Length north = PIER.distanceTo(NEAREST_IN_THE_NORTH);
        System.out.println("Hollandse Kust Noord: " + Rounded.text(north, Length.Unit.km)
                + ". From the beach, you see the tip up to " + Rounded.text(farthestVisible(EYES, TIP_IN_THE_NORTH), Length.Unit.km)
                + ", hidden " + Rounded.text(hiddenHeight(EYES, north), Length.Unit.m)
                + ". From the Ferris wheel: up to " + Rounded.text(farthestVisible(FERRIS_WHEEL, TIP_IN_THE_NORTH), Length.Unit.km)
                + ", hidden " + Rounded.text(hiddenHeight(FERRIS_WHEEL, north), Length.Unit.m));
        System.out.println("With bending light, you see the tip up to "
                + Rounded.text(Horizon.farthestVisible(EYES, TIP, BENT_EARTH), Length.Unit.km) + ", and in the north up to "
                + Rounded.text(Horizon.farthestVisible(EYES, TIP_IN_THE_NORTH, BENT_EARTH), Length.Unit.km)
                + ". Hidden of the farthest turbine: "
                + Rounded.text(Horizon.hiddenHeight(EYES, farthest, BENT_EARTH), Length.Unit.m));
    }

    static Length meters(double meters) {
        return new Length(meters, Length.Unit.m);
    }

    /**
     * How far away the horizon is, from this height above the sea. Your line of sight touches the sea at a right angle to the
     * radius, so Pythagoras says (R + h)² = R² + d², and d = √(2Rh + h²).
     */
    static Length horizon(Length height) {
        Area squared = EARTH.multiply(height).scaleBy(2).add(height.multiply(height));
        return new Length(Math.sqrt(squared.si), Length.Unit.m);
    }

    /** The same, but without the tiny h²: d = √(2Rh). */
    static Length horizonWithoutTheSmallPart(Length height) {
        Area squared = EARTH.multiply(height).scaleBy(2);
        return new Length(Math.sqrt(squared.si), Length.Unit.m);
    }

    /** The middle of the rotor: half a rotor below the tip of a blade that points straight up. */
    static Length hub() {
        return TIP.subtract(ROTOR.scaleBy(0.5));
    }

    /** You see the top of something as long as your horizon and its horizon together reach it. */
    static Length farthestVisible(Length eyes, Length top) {
        return horizon(eyes).add(horizon(top));
    }

    /**
     * How much of a turbine at this distance is hidden behind the horizon. Behind your horizon, your line of sight goes up
     * again. At the turbine, it is as high as the height whose own horizon is the rest of the way. Tries one centimeter at a
     * time.
     */
    static Length hiddenHeight(Length eyes, Length distance) {
        Length restOfTheWay = distance.subtract(horizon(eyes));
        Length height = Length.ZERO;
        while (horizon(height).lt(restOfTheWay)) {
            height = height.add(ONE_CENTIMETER);
        }
        return height;
    }

    /** The hidden part of a turbine from 0 to 65 km away, with the hub, the tip and the two turbines of step 3. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How far can you see a wind turbine?");
        chart.setXAxis("Distance", Length.Unit.km);
        chart.setYAxis("Height above the sea", Length.Unit.m);
        for (int halfKilometers = 0; halfKilometers <= 130; halfKilometers++) {
            Length distance = new Length(halfKilometers * 0.5, Length.Unit.km);
            chart.addPoint("Hidden behind the horizon", distance, Horizon.hiddenHeight(EYES, distance));
        }
        for (Length distance : new Length[] {Length.ZERO, new Length(65, Length.Unit.km)}) {
            chart.addPoint("Tip", distance, TIP);
            chart.addPoint("Hub", distance, hub());
        }
        chart.addPoint("Nearest turbine", PIER.distanceTo(NEAREST_TURBINE),
                Horizon.hiddenHeight(EYES, PIER.distanceTo(NEAREST_TURBINE)));
        chart.addPoint("Farthest turbine", PIER.distanceTo(FARTHEST_TURBINE),
                Horizon.hiddenHeight(EYES, PIER.distanceTo(FARTHEST_TURBINE)));
        return chart;
    }

    /** Draws the wind farm, you on the beach, and two circles around the nearest turbine. You need internet for it. */
    static void showMap(Length tipDistance, Length hubDistance) {
        GeoCorridor windFarm = GeoCorridor.fromResource("/corridors/hollandse-kust-zuid.csv");
        // A route from the turbine to the same turbine: its zone is a circle
        GeoCorridor aroundTheTurbine = GeoCorridor.of(NEAREST_TURBINE, NEAREST_TURBINE);

        SimpleMap map = new SimpleMap("How far can you see a wind turbine?");
        map.addBuffer("You see the tip", aroundTheTurbine, tipDistance);
        map.addBuffer("You also see the hub", aroundTheTurbine, hubDistance);
        map.addCorridor("Hollandse Kust Zuid", windFarm);
        map.addPlace("The nearest turbine", NEAREST_TURBINE);
        map.addPlace("You, on the beach", PIER);
        map.addInfo("Your eyes", Rounded.text(EYES, Length.Unit.m) + " above the sea");
        map.addInfo("You see the tip up to", Rounded.text(tipDistance, Length.Unit.km));
        map.addInfo("You see the hub up to", Rounded.text(hubDistance, Length.Unit.km));
        map.addInfo("Good to know", "On land, dunes and houses are in the way. The circles are for a clear day.");
        map.show();
    }
}
