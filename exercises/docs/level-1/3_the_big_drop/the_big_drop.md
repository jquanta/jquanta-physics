# The big drop

**You drop a ball from the top of the Rundetaarn in Copenhagen. How long does it fall, and how fast does it hit the ground? And what if the tower stood on the Moon?**

![A ball falls from a tower of 34.8 meters, faster and faster](drop.svg)

You are going to write a *simulation*: a program that follows the ball on its way down, step by step. Computer games work like this, and so do weather forecasts.

- **Level:** 1, from about 13 years old
- **Physics:** gravity
- **Java:** `while` loops, your own methods and your own test
- **You get:** an empty file!

It helps if you have done [The race](../1_the_race/the_race.md) and [Sink or float?](../2_sink_or_float/sink_or_float.md) first.

**Guess first:** on the Moon, gravity is 6 times as weak as on Earth. Does the ball also fall 6 times as long?

## The physics: gravity

When you let go of a ball, it doesn't fall at the same speed all the time. Gravity keeps pulling, so it goes faster and faster. On Earth, its speed goes up by 9.8 m/s *every second*:

| Time | Speed |
|---|---|
| 0 seconds | 0 m/s |
| 1 second | 9.8 m/s |
| 2 seconds | 19.6 m/s |
| 3 seconds | 29.4 m/s |

Speeding up like this is called *acceleration*. You write it as 9.8 m/s²: "9.8 meters per second, every second".

Does a heavy ball fall faster than a light one? For almost 2000 years, most people thought so. But around 1586, Simon Stevin and his friend Jan Cornets de Groot dropped two balls of lead from a church tower in Delft. One was ten times as heavy as the other, and they landed at the same time.

In 1971, the astronaut David Scott did it again on the Moon, with a hammer and a feather. They landed at the same time as well. On Earth, the air slows the feather down. We leave out the air in this exercise. At the end, you see how much that matters.

## First on paper

Follow the ball yourself, in steps of 1 second. Let's say that its speed goes up by 10 m/s every second, because that is easier. In every step:

1. The speed goes up by 10 m/s.
2. The ball falls for 1 second with that speed, so the height goes down.

| Time | Speed | Height |
|---|---|---|
| 0 s | 0 m/s | 34.8 m |
| 1 s | 10 m/s | 24.8 m |
| 2 s | 20 m/s | ? |
| 3 s | 30 m/s | ? |

Fill in the question marks. When does the ball hit the ground?

<details>
<summary>The answer</summary>

After 2 seconds, the height is 4.8 m. After 3 seconds, it is -25.2 m. That is deep under the ground, so the ball landed somewhere between 2 and 3 seconds.

</details>

That isn't very precise yet. But a computer can take much smaller steps, and it never gets bored.

## DJUnits for this exercise

| In Java | What you get |
|---|---|
| `new Acceleration(9.8, Acceleration.Unit.m_s2)` | the gravity on Earth |
| `Duration.ZERO`, `Speed.ZERO` | 0 seconds, 0 m/s |
| `acceleration.multiply(duration)` | a `Speed`: how much the speed goes up |
| `speed.multiply(duration)` | a `Length`: how far the ball falls |
| `a.add(b)`, `a.subtract(b)` | plus and minus, if both are the same kind |
| `height.gt0()` | `true` if the height is greater than 0 |

## Step 1: an empty file

Open `TheBigDrop.java`, next to your other exercises. There is only one line in it. Write the rest of the class yourself, with a `main` method. Look at `TheRace.java` if you forgot how to start.

In `main`, make variables for the height of the tower, the gravity on Earth, and a step of 1 second. Print the height, to check that your program works.

<details>
<summary>Hint</summary>

```java
package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;

public class TheBigDrop {

    public static void main(String[] args) {
        Length height = new Length(34.8, Length.Unit.m);
        Acceleration gravity =
                new Acceleration(9.8, Acceleration.Unit.m_s2);
        Duration step = new Duration(1, Duration.Unit.s);

        System.out.println("The ball starts at " + height);
    }
}
```

</details>

## Step 2: let it fall

Let Java do what you did on paper. You also need a variable for the `time` and one for the `speed`. Both start at zero.

A `while` loop repeats something as long as a condition is true. Here: as long as the ball is above the ground.

```java
while (height.gt0()) {
    // one step: change the time, the speed and the height
}
```

Print the time, the speed and the height in every step. Compare them with your table. They are a bit different, because now you use 9.8 instead of 10.

<details>
<summary>Does your program never stop?</summary>

Stop it with the red square. Then check if you *save* the new values. This calculates the new time, but then throws it away:

```java
time.add(step);
```

This saves it:

```java
time = time.add(step);
```

</details>

<details>
<summary>Hint</summary>

```java
time = time.add(step);
speed = speed.add(gravity.multiply(step));
height = height.subtract(speed.multiply(step));
```

</details>

## Step 3: smaller steps

Your ball lands after 3 seconds. The real answer is 2.66 seconds. Make the step smaller: 0.1 seconds, and then 0.01 seconds. How close do you get?

Tip: print only the last time, after the loop. Otherwise you get hundreds of lines.

## Step 4: make a method

You will need this loop again for the Moon. Don't copy it. Move it to a method, so you can use it as often as you like:

```java
public static Duration fallTime(Length startHeight,
        Acceleration gravity) {
```

It gets the height and the gravity, and returns how long the ball falls. Use steps of 0.01 seconds. In `main`, you can now call `fallTime` and print the result.

## Step 5: write your own test

How do you know that your method is right? In the other exercises you got a test. Now you write one.

For a good test, you need an answer that you know for sure. Here is one: on Earth, a ball falls 4.9 meters in exactly 1 second.

Make a new class `TheBigDropTest` in `exercises/src/test/java/jquanta/physics/exercises/level1`. Look at `TheRaceTest` for an example. You need these three parts:

1. Call `fallTime` with 4.9 meters and the gravity on Earth.
2. Compare the answer with 1 second, using `Assertions.assertEquals(expected, actual, allowedDifference)`.
3. Put `@Test` above your method.

Your simulation takes steps, so it can be a tiny bit off. Allow a difference of 0.02.

<details>
<summary>Hint</summary>

```java
package jquanta.physics.exercises.level1;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TheBigDropTest {

    @Test
    public void testFallTime() {
        Length height = new Length(4.9, Length.Unit.m);
        Acceleration earth =
                new Acceleration(9.8, Acceleration.Unit.m_s2);

        Duration time = TheBigDrop.fallTime(height, earth);

        Assertions.assertEquals(1, time.si, 0.02);
    }
}
```

`time.si` gives you the normal number, in seconds.

</details>

Does it turn green? Then change something in `fallTime` on purpose, to see if your test turns red. A test that is always green is worth nothing.

## Step 6: how fast does it land?

The speed goes up by 9.8 m/s every second, and you know how many seconds the ball falls. So you can calculate the speed at the end. Print it in km/h, like you did for Usain Bolt.

Is that faster than a car in the city?

## Step 7: to the Moon

On the Moon, gravity is much weaker: 1.6 m/s². How long does the ball fall from the same tower? Use your method to find out, and look at your guess again.

<details>
<summary>The answers</summary>

| | Falls for | Lands with |
|---|---|---|
| Earth | 2.66 seconds | about 94 km/h |
| Moon | 6.6 seconds | about 38 km/h |

Gravity is 6 times as weak, but the ball falls only 2.5 times as long. How is that possible? A ball that falls longer also gets more time to speed up. So it catches up a bit.

</details>

## Step 8: draw it

Draw the height of the ball during the fall, for the Earth and the Moon in one chart. Inside the loop, add a point in every step:

```java
chart.addPoint("Earth", time, height);
```

You have to find out yourself where to create the chart, and where to show it. [Drawing a chart](../../drawing_a_chart.md) explains how it works.

<details>
<summary>What the chart should look like</summary>

![The chart of the ball falling on the Earth and on the Moon](drop_chart.png)

The lines are not straight but curved, because the ball falls faster and faster.

</details>

## Step 9: see it fall

A chart shows the whole fall at once. With `SimpleAnimation`, you see it happen. It works just like the chart: create it, add a point in every step, and show it.

```java
animation.addPoint("Earth", time, height);
```

A second in your program takes a second on the screen. So now you see how long 6.6 seconds on the Moon really are. [Making an animation](../../making_an_animation.md) explains how it works.

Every ball leaves a mark each half second. Why are the marks not equally far apart?

<details>
<summary>What the animation should look like</summary>

![After 2.5 seconds, the ball on Earth has almost landed. The ball on the Moon has fallen only 5 meters](drop_animation.png)

In every half second, the ball falls further than in the one before. That is what *faster and faster* looks like. On the Moon it happens too, but much more slowly.

</details>

## How sure is this?

**From real sources:** the height of the tower, and the gravity on the Earth and the Moon.

**Left out:** the air. Is that allowed? It depends on your ball! The library can follow a ball through the air. This is what it says for the same tower:

| Ball | Falls for | Lands with |
|---|---|---|
| Your program, no air | 2.66 s | 94 km/h |
| Lead, 8 cm wide | 2.67 s | 93 km/h |
| Basketball | 3.0 s | 67 km/h |
| Table tennis ball | 4.8 s | 30 km/h |

So for a heavy ball of lead your answer is almost perfect, but for a basketball it is not. With air, a heavy ball really does land first. Stevin and De Groot were clever: they used lead, and their tower was only about 9 meters high. Then you can't see the difference.

On the Moon there is no air. There, your program is right for every ball, and even for a feather.

**Never try this from a real tower.** Even a small ball can hurt somebody badly.

## Extra challenges

- Gravity is 3.7 m/s² on Mars and 24.8 m/s² on Jupiter. Add them to your chart.
- How high must a tower be, if the ball should fall for exactly 5 seconds on Earth? Try different heights, or let a loop search for you.
- What if you don't drop the ball, but throw it *up* at 10 m/s first? You only have to change one line in your loop method. What speed does the ball start with?

<details>
<summary>Some answers</summary>

- On Mars it falls for 4.3 seconds, and on Jupiter for 1.7 seconds. On Jupiter it lands with 150 km/h. (There is no ground on Jupiter, so imagine one.)
- About 122.5 meters.
- The speed starts at -10 m/s, because in this program *down* is plus. The ball first goes up to almost 40 meters. It lands after 3.9 seconds with 100 km/h.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The tower:** 34.8 meters, from [Rundetaarn](https://en.wikipedia.org/wiki/Rundetaarn) on Wikipedia.
- **Stevin and De Groot:** [Delft tower experiment](https://en.wikipedia.org/wiki/Delft_tower_experiment) on Wikipedia. The balls fell 30 feet, which is about 9 meters.
- **The hammer and the feather:** [Apollo 15](https://en.wikipedia.org/wiki/Apollo_15) on Wikipedia.
- **The gravity:** the [planetary fact sheets](https://nssdc.gsfc.nasa.gov/planetary/factsheet/) of NASA, rounded.
- **The falls through air:** calculated with [`Flight`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/simulation/Flight.java) from the library. You use it yourself in [The impossible throw](../5_the_impossible_throw/the_impossible_throw.md).

**Next:** [Basketball](../4_basketball/basketball.md). You now know everything you need for this big one. It is also a ball that falls, but this time it flies forward as well.
