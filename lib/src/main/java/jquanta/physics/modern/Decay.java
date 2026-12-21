package jquanta.physics.modern;

import org.djunits.quantity.Duration;
import org.djunits.quantity.RadioActivity;

/**
 * Radioactive decay. After every half-life, half of the atoms is left.
 */
public final class Decay {

    private Decay() {
    }

    /** Which part is left after this time: (1/2)^(t / half-life). 1 is everything, and 0 is nothing. */
    public static double partLeft(Duration halfLife, Duration time) {
        return Math.pow(0.5, time.divide(halfLife).si);
    }

    /** How radioactive something still is after this time. */
    public static RadioActivity activityLeft(RadioActivity start, Duration halfLife, Duration time) {
        return start.scaleBy(partLeft(halfLife, time));
    }

    /** How old something is, if this part is left. This is how we know the age of mummies, with carbon-14. */
    public static Duration age(double partLeft, Duration halfLife) {
        if (partLeft <= 0 || partLeft > 1) {
            throw new IllegalArgumentException("The part that is left must be more than 0 and at most 1, not " + partLeft);
        }
        return halfLife.scaleBy(Math.log(partLeft) / Math.log(0.5));
    }
}
