package jquanta.physics.structures;

import org.djunits.quantity.Angle;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;

/// A dome with a point, such as the one in Florence. From the side, each half is a part of a circle, and the middle of that
/// circle is on the other side of the dome. The bricks lie flat at the bottom, and slope more and more on the way up.
///
/// @param span   how wide the dome is at the bottom
/// @param radius of the circle of each half. It is at least half of the span
/// @param eye    how wide the opening at the top is
/// @param mass   of the whole dome
public record PointedDome(Length span, Length radius, Length eye, Mass mass) {

    /// Brunelleschi's dome in Florence: a "pointed fifth", so its radius is 4/5 of the span. The sizes and the mass, with a part
    /// of the lantern, are from [an article about its cracks and its strength](https://www.mdpi.com/2076-3417/11/9/4268/htm).
    public static final PointedDome FLORENCE = new PointedDome(meters(44.97), meters(0.8 * 44.97), meters(5.8),
            new Mass(8 * 3575, Mass.Unit.t));

    /// Checks that both halves reach the middle.
    ///
    /// @throws IllegalArgumentException if the radius is too small to reach the other side
    public PointedDome {
        if (radius.si() < span.si() / 2) {
            throw new IllegalArgumentException("The radius must be at least half of the span");
        }
    }

    /// How far the inside of the dome is from the middle, at the place where the bricks have this slope.
    public Length fromTheMiddle(Angle slope) {
        return meters(radius.si() * Math.cos(slope.si()) - (radius.si() - span.si() / 2));
    }

    /// How high that place is, above the bottom of the dome.
    public Length height(Angle slope) {
        return meters(radius.si() * Math.sin(slope.si()));
    }

    /// The slope of the last bricks, at the edge of the opening.
    public Angle steepest() {
        double shift = radius.si() - span.si() / 2;
        return new Angle(Math.acos((shift + eye.si() / 2) / radius.si()), Angle.Unit.rad);
    }

    private static Length meters(double number) {
        return new Length(number, Length.Unit.m);
    }
}
