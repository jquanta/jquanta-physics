package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;

/**
 * Exercise: does a basketball float? And a bowling ball?
 *
 * The assignment is in exercises/docs/level-1/2_sink_or_float.
 */
public class SinkOrFloat {

    private static final Density WATER = new Density(1000, Density.Unit.kg_m3);

    public static void main(String[] args) {
        // Your program starts here
    }

    public static Density density(Mass mass, Volume volume) {
        return null; // TODO
    }

    public static boolean floatsIn(Density liquid, Density thing) {
        return false; // TODO
    }
}
