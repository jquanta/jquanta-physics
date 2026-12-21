package jquanta.physics.matter;

import jquanta.physics.internal.Root;
import jquanta.physics.mechanics.Dynamics;
import org.djunits.quantity.Acceleration;
import org.djunits.quantity.Area;
import org.djunits.quantity.Density;
import org.djunits.quantity.FlowMass;
import org.djunits.quantity.Force;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Pressure;
import org.djunits.quantity.Speed;
import org.djunits.quantity.Volume;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/**
 * Liquids and gases: floating, diving and air drag. Without a gravity, the methods calculate what happens on Earth.
 *
 * The drag coefficient is a number without a unit that tells how streamlined a shape is. It is about 0.5 for a ball, 1 for
 * a skydiver, and 0.3 for a modern car.
 */
public final class Fluids {

    private Fluids() {
    }

    /** Whether something floats: it does if it is lighter than the same volume of the fluid. */
    public static boolean floats(Density thing, Density fluid) {
        return thing.lt(fluid);
    }

    /** How hard a fluid on Earth pushes an object up. */
    public static Force buoyancy(Density fluid, Volume underWater) {
        return buoyancy(fluid, underWater, EARTH_GRAVITY);
    }

    /** How hard a fluid pushes an object up: as much as the weight of the fluid it pushes away. This is Archimedes' law. */
    public static Force buoyancy(Density fluid, Volume underWater, Acceleration gravity) {
        Mass pushedAway = fluid.multiply(underWater);
        return Dynamics.weight(pushedAway, gravity);
    }

    /** The extra pressure at this depth on Earth. */
    public static Pressure pressureAtDepth(Density fluid, Length depth) {
        return pressureAtDepth(fluid, depth, EARTH_GRAVITY);
    }

    /** The extra pressure at this depth, on top of the pressure of the air above it: p = density * g * h. */
    public static Pressure pressureAtDepth(Density fluid, Length depth, Acceleration gravity) {
        // DJUnits does not know the steps in between, so as(..) checks the unit when the program runs
        return fluid.multiply(gravity).multiply(depth).as(Pressure.Unit.Pa);
    }

    /** How hard a fluid like air slows you down: F = 1/2 * density * v^2 * area * drag coefficient. */
    public static Force drag(Density fluid, Speed speed, Area frontalArea, double dragCoefficient) {
        // The amount of air that you run into every second
        FlowMass airPerSecond = speed.multiply(frontalArea).multiply(fluid);
        return airPerSecond.multiply(speed).scaleBy(0.5 * dragCoefficient);
    }

    /** The highest speed that something reaches when it falls on Earth. */
    public static Speed terminalSpeed(Mass mass, Density fluid, Area frontalArea, double dragCoefficient) {
        return terminalSpeed(mass, fluid, frontalArea, dragCoefficient, EARTH_GRAVITY);
    }

    /** The highest speed that something reaches when it falls: at this speed, the drag is as strong as the weight. */
    public static Speed terminalSpeed(Mass mass, Density fluid, Area frontalArea, double dragCoefficient, Acceleration gravity) {
        Force weight = Dynamics.weight(mass, gravity);
        return Root.square(weight.divide(fluid.multiply(frontalArea)).scaleBy(2 / dragCoefficient), Speed.Unit.m_s);
    }
}
