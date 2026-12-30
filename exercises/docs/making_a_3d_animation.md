# Making a 3D animation

With `Animation3D`, you see things move in three directions. It works just like [`PlanetaryAnimation`](making_a_planetary_animation.md), but every place is a *vector*: three lengths together, x, y and z.

![A satellite flies over the poles of the Earth, and its orbit goes behind the Earth](3d_animation.png)

This is the whole program:

```java
import jquanta.common.charts.Animation3D;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.vecmat.d3.Vector3;

public class MyFirst3DAnimation {

    public static void main(String[] args) {
        Animation3D animation = new Animation3D("Over the poles");
        animation.addPoint("Earth", Duration.ZERO,
                Vector3.Col.of(0, 0, 0, Length.Unit.km));
        animation.setRadius("Earth", SolarSystem.EARTH.radius());

        for (int minute = 0; minute <= 300; minute++) {
            // One round takes about 100 minutes
            double angle = 2 * Math.PI * minute / 100;
            double x = 7200 * Math.cos(angle);
            double z = 7200 * Math.sin(angle);
            animation.addPoint("Satellite",
                    new Duration(minute, Duration.Unit.min),
                    Vector3.Col.of(x, 0, z, Length.Unit.km));
        }
        animation.show();
    }
}
```

The x-axis and the y-axis lie flat, and the z-axis points up. Here, the z-axis goes through the North Pole.

## Look around

Far away looks smaller, and things can hide behind each other. Still, a picture on a screen is flat. You only see what is in front when something moves. That's why the camera slowly goes around.

Do you want to look from another side? Drag the picture with your mouse. With the scroll wheel, you zoom in and out. To move the picture, drag it with the right mouse button, or hold Shift while you drag. You can also choose where the camera starts in your program:

```java
animation.lookFrom(new Angle(30, Angle.Unit.deg),
        new Angle(60, Angle.Unit.deg));
animation.turnCamera(new Angle(360, Angle.Unit.deg));
```

The first angle goes around the z-axis, and the second tells how high the camera is. With 90 degrees, you look straight down. `turnCamera` tells how far the camera goes around during the animation. With 0 degrees, it stands still.

Do you want to try it right away? Run [`SatellitesIn3D`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/examples/SatellitesIn3D.java): three satellites, each with another tilt.

## Make it nicer

| You want to | Use |
|---|---|
| Draw a body in its real size | `setRadius("Earth", radius)` |
| Choose a color | `setColor("Satellite", Color.ORANGE)` |
| See only the last part of the way | `setTail(new Duration(90, Duration.Unit.min))` |
| Let it take longer | `setPlayingTime(new Duration(1, Duration.Unit.min))` |
| Draw a line that stands still | `addLine(points)`, with a list of vectors |
| Give that line its own color | `addLine(points, Color.ORANGE)` |
| Put the map of the Earth on a body | `setMap("Earth", Animation3D.earthMap())` |
| Let a body turn around, once a day | `setDayLength("Earth", new Duration(1, Duration.Unit.day))` |

The map of the Earth is made from photos by satellites: the [Blue Marble](https://commons.wikimedia.org/wiki/File:Whole_world_-_land_and_oceans.jpg) of NASA Earth Observatory, in the public domain. The North Pole is on the z-axis, and the x-axis goes through Greenwich, at 0 degrees. Without `setDayLength`, the Earth stands still.

## Counting with vectors

DJUnits knows how to count with vectors, and it still checks your units. If you multiply every part of a speed by a time, you get a distance:

```java
Vector3.Col<Speed> speed = Vector3.Col.of(3, 0, 4, Speed.Unit.m_s);
Duration time = new Duration(10, Duration.Unit.s);

Vector3.Col<Length> moved = speed.multiplyEntries(time)
        .as(Length.Unit.m);
Length distance = moved.norm();
```

`norm()` is the length of the arrow: 50 meters.
