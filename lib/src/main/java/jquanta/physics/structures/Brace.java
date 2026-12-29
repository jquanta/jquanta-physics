package jquanta.physics.structures;

import org.djunits.quantity.Angle;

import java.util.List;
import java.util.stream.Stream;

/// One of the eight braces in a tier of a [BracedTower]: two in each wall. Look at a wall from the outside: one brace goes from the
/// left corner down to the column in the middle, and the other one from the right corner. Together, they look like a V.
///
/// @param wall the wall that it is in
/// @param left true if it comes from the left corner
public record Brace(Wall wall, boolean left) {

    /// The four walls of the tower.
    public enum Wall {
        /// The wall that looks north.
        NORTH(0),
        /// The wall that looks east.
        EAST(90),
        /// The wall that looks south.
        SOUTH(180),
        /// The wall that looks west.
        WEST(270);

        private final double looksTo;

        Wall(double looksTo) {
            this.looksTo = looksTo;
        }
    }

    /// All eight braces.
    public static final List<Brace> ALL = Stream.of(Wall.values())
            .flatMap(wall -> Stream.of(new Brace(wall, true), new Brace(wall, false))).toList();

    /// How much of the wind blows straight against this wall: 1 is all of it, 0 is nothing, and -1 is all of it, but against the
    /// other side of the tower.
    ///
    /// @param from where the wind comes from: 0 is north, 90 degrees is east
    public double against(Angle from) {
        return Math.cos(turn(from));
    }

    /// How much of the wind blows along this wall, in the direction that pulls at this brace: 1 is all of it, and -1 is all of it in
    /// the other direction, so that it pushes the brace together.
    ///
    /// @param from where the wind comes from: 0 is north, 90 degrees is east
    public double along(Angle from) {
        // Seen from the outside, the left corner of the north wall is in the east. Wind from the east moves the top of that brace
        // to the middle, so it gets shorter
        return (left ? -1 : 1) * Math.sin(turn(from));
    }

    private double turn(Angle from) {
        return from.si() - Math.toRadians(wall.looksTo);
    }

    /// Such as "north, left".
    @Override
    public String toString() {
        return wall.name().toLowerCase() + (left ? ", left" : ", right");
    }
}
