# Drawing a chart

A chart often shows you more than a list of numbers. With `SimpleChart` you can draw one in three steps:

1. **Create** the chart and give it a title.
2. **Add** points to it.
3. **Show** it.

## Try it

You walk at 5 km/h and cycle at 15 km/h. How far do you get in 10 minutes?

Make a new class `ChartExample` in `exercises/src/main/java/jquanta/physics/exercises`, copy this into it, and run it:

```java
package jquanta.physics.exercises;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

public class ChartExample {

    public static void main(String[] args) {
        Speed walking = new Speed(5, Speed.Unit.km_h);
        Speed cycling = new Speed(15, Speed.Unit.km_h);

        // 1. Create the chart
        SimpleChart chart = new SimpleChart("Walking or cycling?");

        // 2. Add points: one for every minute
        for (int i = 0; i <= 10; i++) {
            Duration time = new Duration(i, Duration.Unit.min);
            chart.addPoint("Walking", time, walking.multiply(time));
            chart.addPoint("Cycling", time, cycling.multiply(time));
        }

        // One extra point, with its own name
        Duration tireTime = new Duration(6, Duration.Unit.min);
        Length tirePlace = new Length(1.5, Length.Unit.km);
        chart.addPoint("Flat tire!", tireTime, tirePlace);

        // 3. Show the chart
        chart.show();
    }
}
```

This window opens:

![A chart with a line for walking, a steeper line for cycling, and a dot for the flat tire](chart_example.png)

The program stops when you close the window.

Do you want a chart in another program? Then that program also needs the line `import jquanta.common.charts.SimpleChart;` at the top. IntelliJ can add it for you.

## Adding points

```java
chart.addPoint("Walking", time, distance);
```

Every point needs three things:

| | In the example | What it does |
|---|---|---|
| The name | `"Walking"` | Tells which line the point belongs to |
| The first quantity | `time` | How far to the right the point is |
| The second quantity | `distance` | How high the point is |

- Points with the **same name** are connected, and become a line. They are connected in the order in which you add them.
- A name with **only one point** becomes a dot.
- You don't have to tell the chart which names there are. If it sees a new name, it starts a new line.

## Good to know

**The chart uses standard units.** You can add minutes and kilometers, but the chart shows seconds and meters. That is why the flat tire, after 6 minutes and 1.5 km, is at 360 and 1500. Would you rather see minutes and kilometers? Then [choose your own units](#choosing-names-and-units).

**You can't mix quantities.** If the first point has a distance for its height, all the others need one too. If you add a speed there, the program stops and tells you why:

```
The y-axis of this chart shows Length (m), so you cannot add Speed (m/s) to it.
```

Would you like to draw the speed as well? Make a second chart for it.

## Choosing names and units

You don't have to, but you can choose what it says along the sides of your chart, and in which unit:

```java
chart.setXAxis("Time", Duration.Unit.min);
chart.setYAxis("Distance", Length.Unit.km);
```

The *x-axis* goes from left to right, and the *y-axis* goes up. The chart converts all your points by itself. It doesn't matter if you do this before or after adding them, as long as you do it before `chart.show()`.

Does your chart show plain numbers, such as a number of ice cubes? Those have no unit, so you only give a name:

```java
chart.setXAxis("Ice cubes");
```

If both are plain numbers, you can add them just like that: `chart.addPoint("Lemons", 6, 81000)`. If only one of them is, write it as `Dimensionless.ofSi(6)`.

If the unit doesn't fit, the program stops and tells you why. You can't show a distance in km/h, for example.

**Do you want to see it move?** Then [make an animation](making_an_animation.md). It works almost the same.

## It doesn't work!

<details>
<summary>No window opens</summary>

Did you call `chart.show()` at the end?

</details>

<details>
<summary>I get lots of windows</summary>

Then `chart.show()` is inside your loop. Put it below the loop.

</details>

<details>
<summary>I see only one dot instead of a line</summary>

There are two possible reasons:

- You create the chart inside the loop, so you get a new, empty chart every time. Put `new SimpleChart(...)` above the loop.
- Your `addPoint` is below the loop, so it only happens once. Put it inside.

</details>

## Use it in the exercises

- [The race](level-1/1_the_race/the_race.md)
- [Sink or float?](level-1/2_sink_or_float/sink_or_float.md)
- [The big drop](level-1/3_the_big_drop/the_big_drop.md)
- [Basketball](level-1/4_basketball/basketball.md)
- [The impossible throw](level-1/5_the_impossible_throw/the_impossible_throw.md)
- [Charge a phone with lemons](level-1/8_charge_a_phone_with_lemons/charge_a_phone_with_lemons.md)
- [How old is the mummy?](level-2/1_how_old_is_the_mummy/how_old_is_the_mummy.md)
- [Ice in your lemonade](level-2/2_ice_in_your_lemonade/ice_in_your_lemonade.md)
- [Jump with a parachute](level-2/3_jump_with_a_parachute/jump_with_a_parachute.md)
- [Lift a car by yourself](level-2/4_lift_a_car_by_yourself/lift_a_car_by_yourself.md)
- [Measure gravity with a string](level-2/5_measure_gravity_with_a_string/measure_gravity_with_a_string.md)
- [The airbag](level-2/6_the_airbag/the_airbag.md)
- [The ambulance](level-2/7_the_ambulance/the_ambulance.md)
- [A balloon under the sea](level-2/8_a_balloon_under_the_sea/a_balloon_under_the_sea.md)
- [Land on the Moon](level-3/1_land_on_the_moon/land_on_the_moon.md)
- [The perfect golf shot](level-3/2_the_perfect_golf_shot/the_perfect_golf_shot.md)
- [Journey to a star](level-3/3_journey_to_a_star/journey_to_a_star.md)
- [What a fish sees](level-3/4_what_a_fish_sees/what_a_fish_sees.md)
