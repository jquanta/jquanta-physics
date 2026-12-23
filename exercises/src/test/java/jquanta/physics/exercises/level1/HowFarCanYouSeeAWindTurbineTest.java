package jquanta.physics.exercises.level1;

import jquanta.common.maps.GeoCorridor;
import jquanta.common.maps.GeoPlace;
import jquanta.physics.earth.Horizon;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.physics.exercises.level1.HowFarCanYouSeeAWindTurbine.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class HowFarCanYouSeeAWindTurbineTest {

    @Test
    public void testYourHorizon() {
        assertKilometers(4.65, horizon(EYES), 0.005);
        assertEquals(21_661_400, EARTH.multiply(EYES).scaleBy(2).si, 0.5);
        assertEquals(2.89, EYES.multiply(EYES).si, 1e-9);
        assertEquals(0.31, horizon(EYES).subtract(horizonWithoutTheSmallPart(EYES)).getInUnit(Length.Unit.mm), 0.005);
        assertEquals(1, Horizon.distance(EYES).divide(horizon(EYES)).si, 1e-12);
    }

    @Test
    public void testTheTipAndTheHub() {
        assertEquals(125.8, hub().si, 1e-9);
        assertKilometers(53.6, horizon(TIP), 0.05);
        assertKilometers(40.0, horizon(hub()), 0.05);
        assertKilometers(58.3, farthestVisible(EYES, TIP), 0.05);
        assertKilometers(44.7, farthestVisible(EYES, hub()), 0.05);
        assertEquals(1, Horizon.farthestVisible(EYES, TIP).divide(farthestVisible(EYES, TIP)).si, 1e-12);
    }

    @Test
    public void testTheTurbines() {
        Length nearest = PIER.distanceTo(NEAREST_TURBINE);
        Length farthest = PIER.distanceTo(FARTHEST_TURBINE);
        assertKilometers(18.6, nearest, 0.05);
        assertKilometers(37.4, farthest, 0.05);
        // Vattenfall: 18 to 36 kilometers from the coast; the pier sticks out a bit, and the farthest turbine is to the north
        assertTrue(farthest.lt(farthestVisible(EYES, TIP)));
        assertTrue(farthest.lt(farthestVisible(EYES, hub())));
    }

    @Test
    public void testTheHiddenPart() {
        Length nearest = PIER.distanceTo(NEAREST_TURBINE);
        Length farthest = PIER.distanceTo(FARTHEST_TURBINE);
        assertEquals(15.3, hiddenHeight(EYES, nearest).si, 0.05);
        assertEquals(84.1, hiddenHeight(EYES, farthest).si, 0.05);
        // The loop tries 1 centimeter at a time, so it is at most 1 centimeter above the library
        for (Length distance : new Length[] {nearest, farthest}) {
            double difference = hiddenHeight(EYES, distance).subtract(Horizon.hiddenHeight(EYES, distance)).si;
            assertTrue(difference >= 0 && difference <= 0.01, "difference " + difference);
        }
        assertEquals(210, TIP.subtract(hiddenHeight(EYES, nearest)).si, 0.5);
        assertEquals(142, TIP.subtract(hiddenHeight(EYES, farthest)).si, 0.5);
        assertEquals(0.12, hiddenHeight(EYES, nearest).divide(hub()).si, 0.005);
        assertEquals(0.67, hiddenHeight(EYES, farthest).divide(hub()).si, 0.005);
        // Inside your horizon, nothing is hidden
        assertEquals(0, hiddenHeight(EYES, new Length(3, Length.Unit.km)).si, 0);
    }

    @Test
    public void testTheChart() {
        assertNotNull(chart());
        // The line of the hidden part crosses the hub and the tip where step 2 says
        assertEquals(hub().si, Horizon.hiddenHeight(EYES, farthestVisible(EYES, hub())).si, 1e-6);
        assertEquals(TIP.si, Horizon.hiddenHeight(EYES, farthestVisible(EYES, TIP)).si, 1e-6);
        // At 65 kilometers, the whole turbine is hidden
        assertTrue(Horizon.hiddenHeight(EYES, new Length(65, Length.Unit.km)).gt(TIP));
    }

    @Test
    public void testTheMap() {
        GeoCorridor windFarm = GeoCorridor.fromResource("/corridors/hollandse-kust-zuid.csv");
        assertEquals(25, windFarm.places().size());
        assertEquals(windFarm.places().getFirst(), windFarm.places().getLast());
        // The two turbines of step 3 are corners of the outline
        assertTrue(windFarm.distanceFrom(NEAREST_TURBINE).si < 1);
        assertTrue(windFarm.distanceFrom(FARTHEST_TURBINE).si < 1);
        assertKilometers(18.6, windFarm.distanceFrom(PIER), 0.05);

        // Places along the coast, from OpenStreetMap, and how far they are from the nearest turbine
        Length tip = farthestVisible(EYES, TIP);
        Length hub = farthestVisible(EYES, hub());
        GeoPlace hoekVanHolland = new GeoPlace(51.97716, 4.13145);
        GeoPlace zandvoort = new GeoPlace(52.37198, 4.53022);
        GeoPlace ijmuiden = new GeoPlace(52.45741, 4.61162);
        GeoPlace wijkAanZee = new GeoPlace(52.49393, 4.59376);
        GeoPlace egmondAanZee = new GeoPlace(52.61831, 4.62563);
        GeoPlace bergenAanZee = new GeoPlace(52.66077, 4.63166);
        assertKilometers(29.9, NEAREST_TURBINE.distanceTo(hoekVanHolland), 0.05);
        assertKilometers(32.1, NEAREST_TURBINE.distanceTo(zandvoort), 0.05);
        assertKilometers(41.7, NEAREST_TURBINE.distanceTo(ijmuiden), 0.05);
        assertKilometers(43.2, NEAREST_TURBINE.distanceTo(wijkAanZee), 0.05);
        assertKilometers(54.4, NEAREST_TURBINE.distanceTo(egmondAanZee), 0.05);
        assertKilometers(58.3, NEAREST_TURBINE.distanceTo(bergenAanZee), 0.05);
        assertTrue(NEAREST_TURBINE.distanceTo(wijkAanZee).lt(hub));
        assertTrue(NEAREST_TURBINE.distanceTo(egmondAanZee).gt(hub));
        assertTrue(NEAREST_TURBINE.distanceTo(egmondAanZee).lt(tip));
    }

    @Test
    public void testTheFerrisWheel() {
        assertKilometers(25.2, horizon(FERRIS_WHEEL), 0.05);
        assertEquals(11.6, hiddenHeight(FERRIS_WHEEL, PIER.distanceTo(FARTHEST_TURBINE)).si, 0.05);
    }

    @Test
    public void testHollandseKustNoord() {
        Length north = PIER.distanceTo(NEAREST_IN_THE_NORTH);
        assertKilometers(59.0, north, 0.05);
        assertKilometers(58.3, farthestVisible(EYES, TIP_IN_THE_NORTH), 0.05);
        assertTrue(north.gt(farthestVisible(EYES, TIP_IN_THE_NORTH)));
        assertEquals(232, hiddenHeight(EYES, north).si, 0.5);
        assertKilometers(78.8, farthestVisible(FERRIS_WHEEL, TIP_IN_THE_NORTH), 0.05);
        assertEquals(89.4, hiddenHeight(FERRIS_WHEEL, north).si, 0.05);
    }

    @Test
    public void testBendingLight() {
        assertKilometers(63.0, Horizon.farthestVisible(EYES, TIP, BENT_EARTH), 0.05);
        assertKilometers(62.9, Horizon.farthestVisible(EYES, TIP_IN_THE_NORTH, BENT_EARTH), 0.05);
        assertTrue(PIER.distanceTo(NEAREST_IN_THE_NORTH).lt(Horizon.farthestVisible(EYES, TIP_IN_THE_NORTH, BENT_EARTH)));
        assertEquals(70.4, Horizon.hiddenHeight(EYES, PIER.distanceTo(FARTHEST_TURBINE), BENT_EARTH).si, 0.05);
        // With bending light, every horizon is 8% farther: the factor 3.57 becomes 3.86, as Wikipedia says
        assertEquals(1.08, Horizon.distance(EYES, BENT_EARTH).divide(horizon(EYES)).si, 0.005);
        assertEquals(3.86, Horizon.distance(new Length(1, Length.Unit.m), BENT_EARTH).getInUnit(Length.Unit.km), 0.005);
    }

    private static void assertKilometers(double expected, Length actual, double delta) {
        assertEquals(expected, actual.getInUnit(Length.Unit.km), delta);
    }
}
