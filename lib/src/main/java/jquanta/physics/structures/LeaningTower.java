package jquanta.physics.structures;

import org.djunits.quantity.Area;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;
import org.djunits.quantity.Pressure;

/// A round tower on a round base, with a round hole in the middle of the base.
///
/// @param mass         of the whole tower
/// @param centerOfMass how high the center of mass is above the bottom of the base
/// @param base         how wide the base is
/// @param hole         how wide the hole in the middle of the base is. It can be zero
public record LeaningTower(Mass mass, Length centerOfMass, Length base, Length hole) {

    /// The Leaning Tower of Pisa. The mass is from
    /// [Ingenia](https://ingenia.org.uk/articles/the-stabilisation-of-the-leaning-tower-of-pisa/), and the sizes are from
    /// [an article about the tower and its ground](https://core.ac.uk/download/229071386.pdf).
    public static final LeaningTower PISA = new LeaningTower(new Mass(14_500, Mass.Unit.t), new Length(22.6, Length.Unit.m),
            new Length(19.58, Length.Unit.m), new Length(4.5, Length.Unit.m));

    private static final double GRAVITY = 9.81;

    /// The part of the ground that carries the tower.
    public Area area() {
        return new Area(Math.PI / 4 * (square(base) - square(hole)), Area.Unit.m2);
    }

    /// How hard the tower pushes on the ground when it stands straight.
    public Pressure pressure() {
        return new Pressure(mass.si() * GRAVITY / area().si(), Pressure.Unit.Pa);
    }

    /// How hard it pushes on the ground at the low side, where it leans to.
    ///
    /// @param sideways how far the center of mass has moved sideways
    /// @throws IllegalArgumentException if the high side is loose from the ground: then this rule isn't true anymore
    public Pressure lowSide(Length sideways) {
        return pressure().scaleBy(1 + part(sideways));
    }

    /// How hard it pushes on the ground at the high side.
    ///
    /// @param sideways how far the center of mass has moved sideways
    /// @throws IllegalArgumentException if the high side is loose from the ground: then this rule isn't true anymore
    public Pressure highSide(Length sideways) {
        return pressure().scaleBy(1 - part(sideways));
    }

    /// How far the center of mass can move sideways, until the high side doesn't push on the ground anymore. After that, it
    /// comes loose.
    public Length loose() {
        return new Length((square(base) + square(hole)) / (8 * base.si()), Length.Unit.m);
    }

    private double part(Length sideways) {
        double part = sideways.si() / loose().si();
        // A tiny bit more is only the rounding of the computer
        if (Math.abs(part) > 1 + 1e-9) {
            throw new IllegalArgumentException("The high side is loose from the ground");
        }
        return part;
    }

    private static double square(Length length) {
        return length.si() * length.si();
    }
}
