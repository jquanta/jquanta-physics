package jquanta.physics.exercises.level1;

import jquanta.common.Rounded;
import jquanta.common.maps.GeoCorridor;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import org.djunits.quantity.Length;

/**
 * Exercise: how far away can you still see a wind turbine at sea, and how much of it hides behind the round Earth?
 *
 * The assignment is in exercises/docs/level-1/14_how_far_can_you_see_a_wind_turbine.
 */
public class HowFarCanYouSeeAWindTurbine {

    /** The beach next to the pier of Scheveningen. */
    static final GeoPlace PIER = new GeoPlace(52.11722, 4.28000);
    /** The turbine of Hollandse Kust Zuid that is nearest to the pier. */
    static final GeoPlace NEAREST_TURBINE = new GeoPlace(52.24586, 4.10473);
    /** The turbine that is farthest away from the pier. */
    static final GeoPlace FARTHEST_TURBINE = new GeoPlace(52.38500, 3.94783);

    public static void main(String[] args) {
        // Your program starts here

        // Step 6: remove the // in front of the next line
        // showMap(tipDistance, hubDistance);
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
        map.addInfo("Your eyes", "1.70 m above the sea");
        map.addInfo("You see the tip up to", Rounded.text(tipDistance, Length.Unit.km));
        map.addInfo("You see the hub up to", Rounded.text(hubDistance, Length.Unit.km));
        map.addInfo("Good to know", "On land, dunes and houses are in the way. The circles are for a clear day.");
        map.show();
    }
}
