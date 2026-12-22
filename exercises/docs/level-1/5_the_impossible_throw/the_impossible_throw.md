# The impossible throw

**You throw a ball straight up at 50 km/h. A program says that it gets 96 meters high. Can that be right?**

![Somebody throws a ball higher than a tower of 35 meters](throw.svg)

This time you don't write a program from scratch. You get one that works, but gives a wrong answer. This mistake was really made, in an early version of the physics library of this project. Can you find it?

- **Level:** 1, from about 13 years old
- **Physics:** energy and gravity
- **Java:** finding a bug, types, and using a library
- **You get:** a program with a mistake in it

It helps if you have done [The big drop](../3_the_big_drop/the_big_drop.md) first.

## Step 1: do you believe it?

Open `TheImpossibleThrow.java` and run it. The ball reaches 96.45 meters.

The Rundetaarn in Copenhagen is 34.8 meters high. In [The big drop](../3_the_big_drop/the_big_drop.md), a ball that fell from it landed with about 94 km/h. Throwing a ball up is the same as dropping it, but backwards. So how fast must you throw, to reach the top of the tower?

<details>
<summary>The answer</summary>

About 94 km/h. We throw with only 50 km/h, so the ball can't even reach the top of the tower. 96 meters is impossible.

</details>

Always ask yourself this question: *can it be right?* A computer never does.

## The physics: energy

A moving ball has energy. On its way up, it trades its speed for height. At the highest point it stands still, and all energy has been used to climb.

- The energy of a moving ball: **energy = ½ × mass × speed × speed**
- The energy it takes to climb: **energy = weight × height**

The *weight* is how hard gravity pulls: **weight = mass × gravity**. That is not the same as the mass. On the Moon, your mass is the same, but your weight is much less.

## Step 2: look for the mistake

Look at the method `maximumHeight`. It is very short. Don't repair it yet, even if you already see what is wrong.

The program only uses `double`, so Java sees numbers. Java doesn't know that one of them is an energy and the other one a mass. It can't help you.

## Step 3: let Java find it

Now tell Java what the numbers are. Change both methods, so that they use quantities. Start with the first lines:

```java
public static Energy kineticEnergy(Mass mass, Speed speed) {
```

```java
public static Length maximumHeight(Energy energy, Mass mass) {
```

Quantities don't work with `*` and `/`. Use these instead:

| In Java | What you get |
|---|---|
| `mass.multiply(speed).multiply(speed)` | an `Energy` |
| `energy.scaleBy(0.5)` | half of that energy |
| `energy.divide(mass)` | hmm... |

Don't forget `import org.djunits.quantity.*;` at the top. In `main`, the mass becomes a `Mass` and the speed a `Speed`. You no longer need to divide by 3.6: use `Speed.Unit.km_h`.

What does Java say about `maximumHeight`?

<details>
<summary>The answer</summary>

```text
incompatible types: SIQuantity cannot be converted to Length
```

`SIQuantity` means: this is something, but I don't have a name for it. You promised a `Length`, and energy divided by mass is not a length. The old program gave 96.45, but those were never meters!

</details>

## Step 4: repair it

What did the method forget? Read the physics again. You need one more ingredient, and you find it in the library:

```java
import jquanta.physics.PhysicalConstants;
```

`PhysicalConstants.EARTH_GRAVITY` is an `Acceleration`. And `mass.multiply(acceleration)` gives you a `Force`.

<details>
<summary>Hint</summary>

Energy = weight × height, so height = energy ÷ weight.

```java
Force weight = mass.multiply(PhysicalConstants.EARTH_GRAVITY);
return energy.divide(weight);
```

</details>

Java is happy now. Run it. Do you believe this answer?

The library can also calculate this, in a completely different way. It doesn't look at energy, but at how long gravity needs to stop the ball:

```java
Length check =
        Kinematics.highestPoint(speed, new Angle(90, Angle.Unit.deg));
```

If two different ways give the same answer, it is probably right.

<details>
<summary>The answer</summary>

Both give 9.84 meters. That is about as high as a house of three floors.

</details>

## Step 5: a heavy ball

The basketball is 0.62 kg. What happens if you throw a bowling ball of 7 kg just as fast? Guess first. Then try it.

<details>
<summary>The answer</summary>

It gets just as high. The bowling ball has more energy, but it is also harder to lift. (Throwing it at 50 km/h is the difficult part.)

</details>

## Step 6: and the air?

Your formula forgets something: the air slows the ball down. There is no simple formula for that, so the library follows the ball in small steps. You did the same in The big drop.

```java
Ball basketball = new Ball(mass, new Length(12, Length.Unit.cm), 0.5);
List<Flight.Snapshot> flight = Flight.simulate(basketball, speed,
        new Angle(90, Angle.Unit.deg), Length.ZERO);
```

0.5 tells how streamlined a ball is. You get a list of snapshots. Every snapshot knows its `time()` and its `height()`. Find the highest one, with a loop and an `if`. Your IDE can add the imports for you.

Then draw the height in a chart, with `SimpleChart`.

<details>
<summary>Hint</summary>

```java
Length highest = Length.ZERO;

for (Flight.Snapshot snapshot : flight) {
    if (snapshot.height().gt(highest)) {
        highest = snapshot.height();
    }
}
```

</details>

<details>
<summary>The answer</summary>

With air, the ball reaches 8.15 meters.

![The height of the ball with and without air](throw_chart.png)

The red line stops when the ball with air lands. At that moment, the ball without air is still 3 meters high.

</details>

## Extra challenges

- How high does the ball get on the Moon? `SolarSystem.MOON.gravity()` gives you the gravity there. Use `Density.ZERO` if you want to simulate it: the Moon has no air.
- Take out the ½ in `kineticEnergy`. Does Java complain? Why not? How could you still find such a mistake?
- Write a test for `maximumHeight`, like you did for The big drop. Use numbers that you can calculate by hand.

<details>
<summary>The answers</summary>

- About 59 meters.
- No. Twice an energy is still an energy, and Java only checks what *kind* of thing it is, not how much. A test finds it.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

**Next:** [Mystery metal](../6_mystery_metal/mystery_metal.md), about a king who doesn't trust his crown.
