package jquanta.physics.simulation;

import org.djunits.quantity.Area;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;

/**
 * A ball that you can throw with {@link Flight}.
 *
 * @param dragCoefficient how streamlined it is, see {@link jquanta.physics.matter.Fluids Fluids}. About 0.5 for a ball
 */
public record Ball(Mass mass, Length radius, double dragCoefficient) {

    /** Refuses a ball without a mass: the air would stop it at once, and it would never land. */
    public Ball {
        if (!mass.gt0()) {
            throw new IllegalArgumentException("A ball must have a mass, not " + mass);
        }
    }

    /** The area that the air sees: a circle. */
    public Area frontalArea() {
        return radius.multiply(radius).scaleBy(Math.PI);
    }
}
