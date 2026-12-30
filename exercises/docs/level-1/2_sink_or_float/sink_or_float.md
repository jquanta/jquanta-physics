# Sink or float?

**Does a basketball float? Of course. But what about a bowling ball?**

![A basketball, a bowling ball and a golf ball above a tank of water](float.svg)

You might think that heavy things sink and light things float. But a golf ball weighs only 46 grams and it sinks, while a tree trunk of 500 kilos floats. So it is not just about weight.

You are going to write a program that predicts what sinks and what floats.

- **Level:** 1, from about 13 years old
- **Physics:** density
- **Java:** `if` and `else`, records, lists and loops
- **You get:** a program with two empty methods. The rest is yours.

It helps if you have done [The race](../1_the_race/the_race.md) first.

**Guess first:** you have two bowling balls of exactly the same size. One weighs 4 kg and the other 7 kg. Which of them float?

## The physics: density

Density tells you how heavy something is *for its size*. Take 1 liter of different things and weigh it:

| 1 liter of | weighs |
|---|---|
| cork | about 0.2 kg |
| ice | 0.92 kg |
| water | 1 kg |
| iron | 7.9 kg |

Something floats if it is lighter than the same amount of water. Ice is a bit lighter than water, so ice cubes float. Iron is much heavier, so it sinks.

To calculate density, divide the mass by the volume:

**density = mass ÷ volume**

*Mass* is how many kilos something is. *Volume* is how much space it takes up.

Scientists usually write density in kilos per cubic meter. A cubic meter is 1000 liters, so water has a density of 1000 kg/m³.

## DJUnits for this exercise

| In Java | What you get |
|---|---|
| `new Mass(0.62, Mass.Unit.kg)` | a mass of 0.62 kg. For grams: `Mass.Unit.g` |
| `new Volume(2, Volume.Unit.L)` | a volume of 2 liters |
| `mass.divide(volume)` | a `Density` |
| `a.lt(b)` | `true` if `a` is less than `b`. This works for all quantities |

## Step 1: calculate the density

Open `SinkOrFloat.java`, in the same folder as `TheRace.java`. It is much emptier than last time.

Finish the method `density`. There is a test for it in `SinkOrFloatTest`. You know how to switch it on.

## Step 2: does it float?

Finish `floatsIn`. It gets the density of a liquid and the density of a thing. It should return `true` if the thing floats in the liquid.

<details>
<summary>Hint</summary>

When does something float: if its density is less than that of the liquid, or more? `lt` gives you `true` or `false`, and you can return that directly.

</details>

## Step 3: how big is a ball?

To calculate the density of a ball, you need its volume. There is a formula for that. The *radius* is the distance from the middle of the ball to the outside:

**volume = 4/3 × π × radius × radius × radius**

This time there is no empty method waiting for you. Write it yourself, below `floatsIn`. It starts like this:

```java
public static Volume sphereVolume(Length radius) {
```

You need this:

| In Java | What you get |
|---|---|
| `length.multiply(length)` | an `Area` |
| `area.multiply(length)` | a `Volume` |
| `volume.scaleBy(number)` | the volume, multiplied by a normal number |
| `Math.PI` | π |

Test it in `main`. A basketball has a radius of 12 cm:

```java
Volume basketball = sphereVolume(new Length(12, Length.Unit.cm));
System.out.println(basketball.format(Volume.Unit.L));
```

You should get about 7.24 liters.

<details>
<summary>Did you get 5.43 liters?</summary>

Then you found a famous trap! Java thinks that `4 / 3` is 1. If you divide two whole numbers, Java throws away everything after the decimal point.

Write `4.0 / 3` instead. Now one of them is not a whole number, and Java calculates 1.333.

</details>

<details>
<summary>Hint</summary>

You can put the steps behind each other:

```java
return radius.multiply(radius).multiply(radius)
        .scaleBy(4.0 / 3 * Math.PI);
```

</details>

## Step 4: the basketball

A basketball weighs 0.62 kg. Write the code in `main` that calculates its density and prints one of these:

```
Basketball floats
Basketball sinks
```

For that you need `if` and `else`:

```java
if (floatsIn(WATER, basketballDensity)) {
    // this happens if it floats
} else {
    // and this happens if it doesn't
}
```

## Step 5: more things

You could copy your code for a bowling ball, and again for a golf ball. But programmers are lazy, and that is a good thing. They put everything in a list and let Java do the work.

First, tell Java what a "thing" is. Put this at the top of the class, below `WATER`:

```java
private record Thing(String name, Mass mass, Volume volume) {
}
```

A `record` keeps things together that belong together. You can make one with `new Thing(...)` and ask for its parts with `thing.name()`, `thing.mass()` and `thing.volume()`.

Now you can make a list in `main`. Put `import java.util.List;` at the top of the file, below the other import.

```java
List<Thing> things = List.of(
        new Thing("Basketball", new Mass(0.62, Mass.Unit.kg),
                sphereVolume(new Length(12, Length.Unit.cm))),
        new Thing("Golf ball", new Mass(46, Mass.Unit.g),
                sphereVolume(new Length(2.13, Length.Unit.cm))));

for (Thing thing : things) {
    System.out.println(thing.name());
}
```

The `for` loop does the same for every thing in the list. At first it only prints the names. Change it, so that it prints whether each thing sinks or floats.

Then add two bowling balls to the list. They are the same size, with a radius of 10.8 cm, but one weighs 4 kg and the other 7 kg. What was your guess? Run it to see if you were right.

<details>
<summary>The answer</summary>

The bowling ball of 4 kg floats, and the one of 7 kg sinks! They are the same size, so the heavy one has a higher density.

</details>

## Step 6: test it for real

Find some things in the kitchen that are allowed to get wet: an apple, a potato, an egg, an orange.

1. **Mass:** weigh it on the kitchen scales.
2. **Volume:** fill a measuring jug halfway with water and read how much is in it. Push the thing completely under water and read it again. The difference is the volume.
3. Add it to your list and let your program predict: sink or float?
4. Let go of it. Was your program right?

Try the orange twice: first with its peel, then without. Guess first!

<details>
<summary>What happens with the orange?</summary>

With its peel, it floats. Without its peel, it sinks! The peel is full of tiny holes with air in them, so it is very light for its size. The orange got *lighter* when you peeled it, and now it sinks. So it is really not about weight.

</details>

## How sure is this?

**From real sources:** the sizes and weights of the balls, and the density of the Dead Sea.

**Our choice:** both bowling balls are exactly the same size, and they have no holes for your fingers. Real ones have holes. Water runs into them, and then the ball sinks a bit more easily.

**Left out:**

- Salt water is heavier than fresh water, and warm water is a bit lighter than cold water. That only matters for a ball that weighs almost as much as the water.
- Your kitchen scale and your measuring jug are never perfect. If your answer is very close to 1000 kg/m³, your program can be wrong. An egg is a good example.
- A ship is made of iron, and still it floats. It is full of air, so you have to divide its mass by the volume of the *whole* ship.

## Extra challenges

- **The Dead Sea** has so much salt in it that its density is about 1240 kg/m³. Which of your things float there, but not in normal water?
- **The heaviest bowling ball that floats:** a ball floats if it is lighter than the water that fits in it. How many kilos is that? `density.multiply(volume)` gives you a `Mass`.
- **Make a chart**, with the volume on one side and the mass on the other. You can use `SimpleChart`. [Drawing a chart](../../drawing_a_chart.md) explains how it works:

```java
SimpleChart chart = new SimpleChart("Sink or float?");
chart.addPoint("Golf ball", volume, mass);
chart.show();
```

Use a loop to add all your things. A name with one point becomes a dot. Two points with the same name become a line, so you can also draw a line for water: from 0 liters and 0 kg to 8 liters and 8 kg. The chart shows the volume in cubic meters (m³), so 8 liters becomes 0.008. What do you notice about the things above the line?

<details>
<summary>What the chart could look like</summary>

![The chart with a line for water and dots for the balls](float_chart.png)

Everything above the line is heavier than the same amount of water, so it sinks. Everything below the line floats.

</details>

<details>
<summary>Some answers</summary>

- **The Dead Sea:** nothing changes for these balls. The golf ball has a density of about 1140 kg/m³, so it floats there, and in normal water it doesn't. The bowling ball of 7 kg has 1330 kg/m³, and it sinks even there.
- **The heaviest bowling ball that floats:** 5.28 kg. Bowling balls go up to 7.3 kg. So in a bowling alley, some float and some sink.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The balls:** [Basketball](https://en.wikipedia.org/wiki/Basketball_(ball)), [Golf ball](https://en.wikipedia.org/wiki/Golf_ball) and [Bowling ball](https://en.wikipedia.org/wiki/Bowling_ball) on Wikipedia, rounded.
- **The Dead Sea:** 1.24 kg per liter, from [Dead Sea](https://en.wikipedia.org/wiki/Dead_Sea) on Wikipedia.
- **Cork, ice and iron:** [Density](https://en.wikipedia.org/wiki/Density) on Wikipedia.
- **The orange:** [Orange life jacket](https://blog.doublehelix.csiro.au/orange-life-jacket), by the Australian science organization CSIRO.

**Next:** [The big drop](../3_the_big_drop/the_big_drop.md)
