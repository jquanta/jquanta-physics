package jquanta.physics.exercises;

import jquanta.common.maps.GeoCorridor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks the routes of the power lines, which the exercises show on a map.
 */
public class RoutesTest {

    @Test
    public void testRoutes() {
        assertRoute("geertruidenberg-eindhoven", 183, 63.5);
        assertRoute("roosendaal-woensdrecht", 67, 19.0);
        assertRoute("kassoe-german-border", 90, 29.5);
    }

    private static void assertRoute(String name, int pylons, double kilometers) {
        GeoCorridor route = GeoCorridor.fromResource("/corridors/" + name + ".csv");
        assertEquals(pylons, route.places().size(), name);
        assertEquals(kilometers, route.length().si / 1000, 0.05, name);
    }
}
