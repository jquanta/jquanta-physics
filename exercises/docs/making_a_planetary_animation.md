# Making a planetary animation

With `PlanetaryAnimation`, you see planets, moons and satellites move. It works just like [`SimpleAnimation`](making_an_animation.md), but there is no ground and no up or down. You look at space from far away.

1. **Create** the animation and give it a title.
2. **Add** points to it.
3. **Show** it.

## Try it

The Earth needs a year to go around the Sun. Mars needs almost two. When are they close to each other?

Make a new class `PlanetsExample` in `exercises/src/main/java/jquanta/physics/exercises`, copy this into it, and run it:

```java
package jquanta.physics.exercises;

import jquanta.common.charts.PlanetaryAnimation;
import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;

public class PlanetsExample {

    public static void main(String[] args) {
        // 1. Create the animation
        PlanetaryAnimation animation =
                new PlanetaryAnimation("Planets");

        // 2. Add points: when is it where?
        for (int day = 0; day <= 780; day++) {
            Duration time = new Duration(day, Duration.Unit.day);
            addPlanet(animation, "Earth", SolarSystem.EARTH, time);
            addPlanet(animation, "Mars", SolarSystem.MARS, time);
        }
        animation.addPoint("Sun", Duration.ZERO,
                Length.ZERO, Length.ZERO);

        // 3. Show the animation
        animation.show();
    }

    private static void addPlanet(PlanetaryAnimation animation,
            String name, SolarSystem planet, Duration time) {
        double rounds = time.divide(planet.orbitalPeriod()).si;
        double angle = 2 * Math.PI * rounds;
        Length x = planet.orbitRadius().scaleBy(Math.cos(angle));
        Length y = planet.orbitRadius().scaleBy(Math.sin(angle));
        animation.addPoint(name, time, x, y);
    }
}
```

![The Sun with two planets around it. The Earth is on the other side of the Sun than Mars](planets_example.png)

They start next to each other. It takes about 780 days until the Earth has caught up with Mars again. That is why we only send rockets to Mars once every two years or so.

With the button **Again**, you play it once more. The program stops when you close the window.

## Adding points

You write `addPoint(name, time, x, y)`. The first time you use a name, a new body appears.

- `x` goes to the right, and `y` goes up. Where (0, 0) is, you choose yourself. The center of the Earth or the Sun is a good place.
- A name with **only one point** stands still, like the Sun above.
- The animation starts at **time 0**. Points with a negative time only give a body a tail from the start.
- Between two points, a body goes **in a straight line**. So add enough points, or your circle gets corners.

## What you can change

| You write | What happens |
|---|---|
| `setPlayingTime(new Duration(60, Duration.Unit.s))` | The whole animation takes a minute. Normally, it takes 20 seconds |
| `setRadius("Earth", SolarSystem.EARTH.radius())` | The Earth gets its real size. Normally, everything is a dot |
| `setColor("Mars", Color.RED)` | You choose the color, with `java.awt.Color` |
| `setTail(new Duration(100, Duration.Unit.day))` | You only see where it was in the last 100 days. Normally, you see the whole way |
| `setTail("Mars", SolarSystem.MARS.orbitalPeriod())` | The same for only one body. This is exactly one round, so you see its orbit |
| `setStartDate(LocalDate.now())` | You see a date instead of a clock. The animation starts on this day |
| `squeezeDistances()` | What is far away, comes closer to (0, 0). So you can see Mercury and Neptune at once, but the distances are not real anymore |
| `repeat()` | At the end, it jumps back to the start, until you close the window |
| `showAxes()` | You see lines with numbers. Normally, there is only a small scale in the corner |
| `followBodies()` | The camera zooms in and out, to where the bodies are now. Normally, you see everything from the start |

## Good to know

**The clock and the scale choose their own units.** For a satellite you see minutes and kilometers, and for planets you see days and the distance from the Earth to the Sun.

**A dot is not the real size.** If a body would be too small to see, it is a dot. The Earth is almost always too small: next to its orbit, it is thinner than a hair.

**Planets don't really go in a circle.** In this example they do, because that is easy. In [Throw a ball around the Earth](level-3/6_throw_a_ball_around_the_earth/throw_a_ball_around_the_earth.md), you let gravity decide.

## It doesn't work!

<details>
<summary>I see one dot, and nothing moves</summary>

Are all your points at the same place? Print the first few. Or did you give them all the same time?

</details>

<details>
<summary>My planet is a tiny dot in the middle</summary>

Something else goes very far away, and the window shows everywhere it will go. Stop your simulation earlier, or use `followBodies()` or `squeezeDistances()`.

</details>

<details>
<summary>It says that the time goes back</summary>

The program adds the points of one body in order, so the time can only go up. Maybe you used the same name twice.

</details>
