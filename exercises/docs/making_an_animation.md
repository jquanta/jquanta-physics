# Making an animation

With `SimpleAnimation`, you see things move. It works just like [`SimpleChart`](drawing_a_chart.md), in three steps:

1. **Create** the animation and give it a title.
2. **Add** points to it.
3. **Show** it.

## Try it

You want to go up to 12 meters high. You can take the stairs right away, or wait 15 seconds for the elevator, which is three times as fast. What do you do?

Make a new class `AnimationExample` in `exercises/src/main/java/jquanta/physics/exercises`, copy this into it, and run it:

```java
package jquanta.physics.exercises;

import jquanta.common.charts.SimpleAnimation;
import org.djunits.quantity.*;

public class AnimationExample {

    public static void main(String[] args) {
        Length top = new Length(12, Length.Unit.m);
        Duration stairs = top.divide(new Speed(0.5, Speed.Unit.m_s));
        Duration elevator = top.divide(new Speed(1.5, Speed.Unit.m_s));
        Duration waiting = new Duration(15, Duration.Unit.s);

        // 1. Create the animation
        SimpleAnimation animation =
                new SimpleAnimation("Stairs or elevator?");

        // 2. Add points: when is it where?
        animation.addPoint("Stairs", Duration.ZERO, Length.ZERO);
        animation.addPoint("Stairs", stairs, top);

        animation.addPoint("Elevator", Duration.ZERO, Length.ZERO);
        animation.addPoint("Elevator", waiting, Length.ZERO);
        animation.addPoint("Elevator", waiting.add(elevator), top);

        // 3. Show the animation, 4 times as fast
        animation.setPace(4);
        animation.show();
    }
}
```

This window opens, and the balls begin to move:

![Two balls go up. The elevator waits first, and then overtakes the stairs just before the top](animation_example.gif)

The elevator wins, by one second! With the button **Again**, you play it once more. The program stops when you close the window.

## Adding points

There are two ways to do it. Choose one of them for the whole animation:

| It goes | You write | What you see |
|---|---|---|
| Only up or down | `addPoint("Earth", time, height)` | Every ball has its own column, so you can compare them |
| Sideways too | `addPoint("Ball", time, distance, height)` | The real path through the air |

- The first time you use a **name**, a new ball appears.
- Between two points, a ball goes **in a straight line** from one to the other. The stairs need only two points. For a ball that you throw, you add a point in every step of your simulation.
- A name with **only one point** stands still. That is useful for a hoop, or for a tree.

## Good to know

**A second is a second.** If your ball falls for 2.66 seconds, you see it fall for 2.66 seconds.

**The marks show the speed.** Every ball draws a thin line, so you can see where it has been. On that line, it leaves a mark at equal moments. At the top of the window, you see how often. Are the marks far apart? Then the ball goes fast. Do they get closer together? Then it slows down.

**The shape is real.** A meter to the side is as long as a meter up. So you see a throw as if you stand next to it.

## Faster or slower

A jump with a parachute takes two minutes, and a basketball flies past in a second. You can choose how fast the animation plays:

```java
animation.setPace(10);  // 10 times as fast
animation.setPace(0.5); // slow motion, at half the speed
```

This only changes how you see it. The clock at the top still shows the time of your own program.

## It doesn't work!

<details>
<summary>No window opens</summary>

Did you call `animation.show()` at the end? Do you show a chart as well? Then the windows are right on top of each other. Drag the first one away.

</details>

<details>
<summary>My ball doesn't move</summary>

Probably, your `addPoint` is below the loop, so it only happens once. Put it inside.

</details>

<details>
<summary>It says that the time goes back</summary>

The program adds the points of one ball in order, so the time can only go up. Maybe you used the same name for two balls. Or the time of your second ball starts at zero again, but you forgot to change its name.

</details>

<details>
<summary>It says that I must give all points a distance, or none of them</summary>

You used both ways of `addPoint` in one animation. Choose one of them.

</details>

## Do you need planets or satellites?

Then [make a planetary animation](making_a_planetary_animation.md). It has no ground, and it shows days and millions of kilometers. And if something moves in three directions, [make a 3D animation](making_a_3d_animation.md).

## Use it in the exercises

- [The big drop](level-1/3_the_big_drop/the_big_drop.md)
- [Basketball](level-1/4_basketball/basketball.md)
- [Jump with a parachute](level-2/3_jump_with_a_parachute/jump_with_a_parachute.md)
- [Land on the Moon](level-3/1_land_on_the_moon/land_on_the_moon.md)
- [The perfect golf shot](level-3/2_the_perfect_golf_shot/the_perfect_golf_shot.md)
