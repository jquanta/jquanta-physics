package jquanta.physics.mechanics;

import org.djunits.quantity.Duration;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Force;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Momentum;
import org.djunits.quantity.Speed;

/**
 * Two objects that collide on a straight line. A negative speed means that an object moves the other way.
 */
public final class Collisions {

    private Collisions() {
    }

    /** The speed after a collision in which both objects stick together: v = (m1 * v1 + m2 * v2) / (m1 + m2). */
    public static Speed speedWhenStuck(Mass first, Speed firstSpeed, Mass second, Speed secondSpeed) {
        Momentum total = first.multiply(firstSpeed).add(second.multiply(secondSpeed));
        return total.divide(first.add(second));
    }

    /**
     * The new speed of the first object, after both objects bounce off each other without losing energy, like billiard balls.
     * For the speed of the second object, swap them.
     */
    public static Speed speedAfterBounce(Mass first, Speed firstSpeed, Mass second, Speed secondSpeed) {
        // Seen from the point that moves along with both objects, each of them just turns around
        Speed together = speedWhenStuck(first, firstSpeed, second, secondSpeed);
        return together.scaleBy(2).subtract(firstSpeed);
    }

    /** The energy that goes into dents, heat and noise when both objects stick together. */
    public static Energy energyLostWhenStuck(Mass first, Speed firstSpeed, Mass second, Speed secondSpeed) {
        Energy before = Dynamics.kineticEnergy(first, firstSpeed).add(Dynamics.kineticEnergy(second, secondSpeed));
        Speed together = speedWhenStuck(first, firstSpeed, second, secondSpeed);
        return before.subtract(Dynamics.kineticEnergy(first.add(second), together));
    }

    /** The average force it takes to change the speed in this time: F = m * v / t. An airbag makes the time longer. */
    public static Force averageForce(Mass mass, Speed speedChange, Duration time) {
        return mass.multiply(speedChange.divide(time));
    }
}
