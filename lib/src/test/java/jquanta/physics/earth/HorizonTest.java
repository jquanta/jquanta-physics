package jquanta.physics.earth;

import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HorizonTest {

    // The examples come from Horizon on Wikipedia, https://en.wikipedia.org/wiki/Horizon. It uses R = 6371 km as well.

    @Test
    public void testDistance() {
        // Eyes at 1.70 m: the horizon is 4.65 km away. A tower of 100 m: 35.7 km
        assertEquals(4.65, Horizon.distance(meters(1.70)).getInUnit(Length.Unit.km), 0.005);
        assertEquals(35.7, Horizon.distance(meters(100)).getInUnit(Length.Unit.km), 0.05);
        // Without h², d is about 3.57 km times the square root of the height in meters
        assertEquals(3.57, Horizon.distance(meters(1)).getInUnit(Length.Unit.km), 0.005);
        assertEquals(0, Horizon.distance(Length.ZERO).si, 0);
    }

    @Test
    public void testPythagoras() {
        // (R + h)² = R² + d², also for a height that is not small at all
        Length radius = SolarSystem.EARTH.radius();
        Length height = new Length(1000, Length.Unit.km);
        double d = Horizon.distance(height).si;
        assertEquals(Math.pow(radius.si + height.si, 2), radius.si * radius.si + d * d, 1e-9 * d * d);
        // On a small ball with a radius of 3, from a height of 2, the horizon is 4 away: 3, 4, 5
        assertEquals(4, Horizon.distance(meters(2), meters(3)).si, 1e-12);
    }

    @Test
    public void testFarthestVisible() {
        // An observer on a beach, 1.70 m, sees the top of a tower of 100 m up to 40.35 km away
        assertEquals(40.35, Horizon.farthestVisible(meters(1.70), meters(100)).getInUnit(Length.Unit.km), 0.005);
        // With the bending of light, the factor 3.57 becomes about 3.86: Young's method with 7/6 of the radius
        Length bent = SolarSystem.EARTH.radius().scaleBy(7.0 / 6);
        assertEquals(3.86, Horizon.distance(meters(1), bent).getInUnit(Length.Unit.km), 0.005);
        assertEquals(Horizon.distance(meters(1), bent).si, Horizon.farthestVisible(meters(1), Length.ZERO, bent).si, 1e-9);
    }

    @Test
    public void testHiddenHeight() {
        // Eyes 10 m above the sea: the horizon is 11.3 km away, and a ship 20 km away is hidden up to almost 6 m
        assertEquals(11.3, Horizon.distance(meters(10)).getInUnit(Length.Unit.km), 0.05);
        assertEquals(5.9, Horizon.hiddenHeight(meters(10), new Length(20, Length.Unit.km)).si, 0.1);
        // Eyes at 2 m, a building 35 km away: 70 m of it is hidden
        assertEquals(70, Horizon.hiddenHeight(meters(2), new Length(35, Length.Unit.km)).si, 0.5);
        // Closer than the horizon, nothing is hidden
        assertEquals(0, Horizon.hiddenHeight(meters(1.70), new Length(4, Length.Unit.km)).si, 0);
        // At the farthest distance where you see the top, exactly the whole tower is hidden
        Length farthest = Horizon.farthestVisible(meters(1.70), meters(100));
        assertEquals(100, Horizon.hiddenHeight(meters(1.70), farthest).si, 1e-6);
    }

    @Test
    public void testWrongValues() {
        assertThrows(IllegalArgumentException.class, () -> Horizon.distance(meters(-1)));
        assertThrows(IllegalArgumentException.class, () -> Horizon.distance(meters(1), Length.ZERO));
        assertThrows(IllegalArgumentException.class, () -> Horizon.farthestVisible(meters(1), meters(-1)));
        assertThrows(IllegalArgumentException.class, () -> Horizon.hiddenHeight(meters(1), meters(-1)));
        assertThrows(IllegalArgumentException.class, () -> Horizon.hiddenHeight(meters(1), Length.NaN));
    }

    private static Length meters(double meters) {
        return new Length(meters, Length.Unit.m);
    }
}
