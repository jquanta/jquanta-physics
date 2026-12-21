package jquanta.physics.internal;

import org.djunits.quantity.Temperature;
import org.djunits.quantity.TemperatureDifference;

/**
 * Many formulas need to know how far a temperature is above the absolute zero of -273.15 degrees Celsius. 20 degrees Celsius
 * is not twice as warm as 10 degrees Celsius, but 200 kelvin is twice as warm as 100 kelvin.
 *
 * This class is public because all packages need it, but it is not meant for your own program.
 */
public final class AbsoluteZero {

    private AbsoluteZero() {
    }

    /** How far this temperature is above absolute zero. */
    public static TemperatureDifference distanceTo(Temperature temperature) {
        return temperature.relativeTo(Temperature.Reference.KELVIN).getQuantity();
    }

    /** The temperature, in degrees Celsius, that is this far above absolute zero. */
    public static Temperature plus(TemperatureDifference difference) {
        return new Temperature(difference.as(Temperature.Unit.degC), Temperature.Reference.KELVIN)
                .relativeTo(Temperature.Reference.CELSIUS);
    }
}
