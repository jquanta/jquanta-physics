package jquanta.physics.earth;

import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.Length;

/// The horizon: how far you can see over a round Earth, and how much of a far tower or wind turbine is hidden behind it.
///
/// Your line of sight just touches the sea at the horizon. There, it is at a right angle to the radius of the Earth. So the
/// radius, the distance to the horizon and the radius plus your height make a right triangle, and Pythagoras gives
/// (R + h)² = R² + d², so d = √(2Rh + h²).
///
/// Something far away, such as the tip of a wind turbine, has a horizon of its own. You can see it as long as the two
/// horizons together reach it.
///
/// Light bends a little in the air, so in real life you usually see a bit further. Here, the light goes straight. With
/// [#distance(Length, Length)] you can choose a larger radius to take the bending into account: about 7/6 of the real
/// radius, says [Horizon](https://en.wikipedia.org/wiki/Horizon) on Wikipedia.
///
/// Without a radius, the formulas use the average radius of the Earth, [SolarSystem#EARTH]: 6371 km.
///
/// The letters in the formulas:
///
/// | Letter | What it is | Unit |
/// |---|---|---|
/// | R | the radius of the Earth | meters |
/// | h | a height above the sea: of your eyes, or of a tower | meters |
/// | d | the distance to the horizon | meters |
/// | D | the distance from you to something far away | meters |
public final class Horizon {

    private Horizon() {
    }

    /// How far away the horizon is, seen from this height above the sea: d = √(2Rh + h²). From 1.70 meters, that is 4.7
    /// kilometers.
    ///
    /// @param height how high your eyes are above the sea, zero or more
    /// @return the distance in a straight line to the place where your line of sight touches the sea
    /// @throws IllegalArgumentException if the height is negative
    public static Length distance(Length height) {
        return distance(height, SolarSystem.EARTH.radius());
    }

    /// How far away the horizon is on a ball with this radius: d = √(2Rh + h²).
    ///
    /// @param height how high your eyes are above the surface, zero or more
    /// @param radius the radius of the ball, more than zero. Take 7/6 of the radius of the Earth for the bending of light
    /// @return the distance in a straight line to the place where your line of sight touches the surface
    /// @throws IllegalArgumentException if the height is negative, or the radius is not more than zero
    public static Length distance(Length height, Length radius) {
        check(height, radius);
        return new Length(Math.sqrt(2 * radius.si * height.si + height.si * height.si), Length.Unit.m);
    }

    /// How far away the top of something can be, and you still see it: the distance to your horizon plus the distance to its
    /// horizon. From 1.70 meters, you see the top of a tower of 100 meters up to 40.35 kilometers away.
    ///
    /// @param eyeHeight how high your eyes are above the sea
    /// @param topHeight how high the top of the tower, the ship or the wind turbine is above the sea
    /// @return the largest distance at which the top is just above the horizon
    /// @throws IllegalArgumentException if a height is negative
    public static Length farthestVisible(Length eyeHeight, Length topHeight) {
        return farthestVisible(eyeHeight, topHeight, SolarSystem.EARTH.radius());
    }

    /// The same as [#farthestVisible(Length, Length)], on a ball with this radius.
    ///
    /// @param eyeHeight how high your eyes are above the surface
    /// @param topHeight how high the top is above the surface
    /// @param radius    the radius of the ball, more than zero
    /// @return the largest distance at which the top is just above the horizon
    /// @throws IllegalArgumentException if a height is negative, or the radius is not more than zero
    public static Length farthestVisible(Length eyeHeight, Length topHeight, Length radius) {
        return distance(eyeHeight, radius).add(distance(topHeight, radius));
    }

    /// How much of something far away is hidden behind the horizon: everything lower than this height above the sea.
    ///
    /// Behind your horizon, your line of sight goes up from the sea again. At a distance x behind your horizon, it is as high
    /// as the height whose own horizon is x: (R + h)² = R² + x², so h = √(R² + x²) − R. For an eye 10 meters above the sea,
    /// a ship 20 kilometers away is hidden up to almost 6 meters.
    ///
    /// @param eyeHeight how high your eyes are above the sea
    /// @param distance  how far away the tower, the ship or the wind turbine is
    /// @return the height that is hidden, or zero if it is closer than your horizon
    /// @throws IllegalArgumentException if the height or the distance is negative
    public static Length hiddenHeight(Length eyeHeight, Length distance) {
        return hiddenHeight(eyeHeight, distance, SolarSystem.EARTH.radius());
    }

    /// The same as [#hiddenHeight(Length, Length)], on a ball with this radius.
    ///
    /// @param eyeHeight how high your eyes are above the surface
    /// @param distance  how far away the tower is
    /// @param radius    the radius of the ball, more than zero
    /// @return the height that is hidden, or zero if it is closer than your horizon
    /// @throws IllegalArgumentException if the height or the distance is negative, or the radius is not more than zero
    public static Length hiddenHeight(Length eyeHeight, Length distance, Length radius) {
        if (!(distance.si >= 0)) {
            throw new IllegalArgumentException("The distance has to be zero or more, not " + distance);
        }
        double behindTheHorizon = distance.si - distance(eyeHeight, radius).si;
        if (behindTheHorizon <= 0) {
            return Length.ZERO;
        }
        return new Length(Math.hypot(radius.si, behindTheHorizon) - radius.si, Length.Unit.m);
    }

    private static void check(Length height, Length radius) {
        if (!(height.si >= 0)) {
            throw new IllegalArgumentException("The height has to be zero or more, not " + height);
        }
        if (!(radius.si > 0)) {
            throw new IllegalArgumentException("The radius has to be more than zero, not " + radius);
        }
    }
}
