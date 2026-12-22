package jquanta.physics.internal;

import org.djunits.quantity.def.Quantity;
import org.djunits.unit.UnitInterface;
import org.djunits.unit.si.SIUnit;

/// The square root and the cube root of a quantity, for example from m²/s² to m/s. DJUnits does not have these.
///
/// Java cannot check the units here while you type, so this class checks them when the program runs.
///
/// This class is public because all packages need it, but it is not meant for your own program.
public final class Root {

    private Root() {
    }

    /// The square root of a quantity, such as a speed from m²/s².
    ///
    /// @param squared the quantity to take the square root of
    /// @param unit    the unit that the result must have
    /// @throws IllegalArgumentException if the square root of this quantity does not have this unit, or does not exist
    public static <Q extends Quantity<Q>> Q square(Quantity<?> squared, UnitInterface<Q> unit) {
        checkUnit(squared, SIUnit.add(unit.siUnit(), unit.siUnit()), unit);

        if (squared.lt0()) {
            throw new IllegalArgumentException("A negative quantity has no square root: " + squared);
        }

        return unit.ofSi(Math.sqrt(squared.si()), unit);
    }

    /// The cube root of a quantity, such as a length from m³.
    ///
    /// @param cubed the quantity to take the cube root of
    /// @param unit  the unit that the result must have
    /// @throws IllegalArgumentException if the cube root of this quantity does not have this unit
    public static <Q extends Quantity<Q>> Q cube(Quantity<?> cubed, UnitInterface<Q> unit) {
        checkUnit(cubed, SIUnit.add(SIUnit.add(unit.siUnit(), unit.siUnit()), unit.siUnit()), unit);

        return unit.ofSi(Math.cbrt(cubed.si()), unit);
    }

    private static void checkUnit(Quantity<?> quantity, SIUnit expected, UnitInterface<?> unit) {
        if (!quantity.siUnit().equals(expected)) {
            throw new IllegalArgumentException("The root of " + quantity + " is not in " + unit.getTextualAbbreviation());
        }
    }
}
