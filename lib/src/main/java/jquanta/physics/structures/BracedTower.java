package jquanta.physics.structures;

import org.djunits.quantity.Area;
import org.djunits.quantity.Length;

/// A square tower that is held up by a column in the middle of each wall. The tower is a stack of tiers. In
/// each tier, two braces in every wall lead the forces from the corners to that column, like a V.
///
/// @param width      how wide each wall is
/// @param tierHeight how high the V of two braces is
/// @param above      the height of the part of the tower above the joint that you look at
public record BracedTower(Length width, Length tierHeight, Length above) {

    /// The Citicorp Center in New York, at its weakest joint, on floor 30. The width is from
    /// [NIST](https://pmc.ncbi.nlm.nih.gov/articles/PMC7909585). A tier is eight floors, and about 4 meters for each floor is our
    /// estimate. So are the 150 meters above the joint: the top of the tower is a slope.
    public static final BracedTower CITICORP = new BracedTower(new Length(47.8, Length.Unit.m), new Length(32, Length.Unit.m),
            new Length(150, Length.Unit.m));

    /// The part of one wall that is above the joint. The wind blows against it.
    public Area wall() {
        return width.multiply(above);
    }

    /// How far a brace goes sideways: from the corner to the middle of the wall.
    public Length braceSideways() {
        return width.scaleBy(0.5);
    }

    /// How long a brace is.
    public Length braceLength() {
        return new Length(Math.hypot(braceSideways().si(), tierHeight.si()), Length.Unit.m);
    }
}
