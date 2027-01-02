# Measure gravity with a string

**How strongly does the Earth pull at you? You can measure it yourself, with a string, a stone and the stopwatch on your phone.**

![A stone swings on a string of 1 meter. Ten swings take 20.1 seconds](string.svg)

- **Level:** 2, from about 15 years old
- **Physics:** pendulums, and how sure you can be of a measurement
- **Java:** your own `record`, a list of measurements, and turning a formula around
- **You get:** an empty file. You make your own measurements

**Guess first:** you change the small stone for one that is twice as heavy. Does it swing faster, slower, or just the same?

## The physics: a clock on a string

Something that swings on a string is called a *pendulum*. In 1656, Christiaan Huygens built the first good clock with one, because a pendulum has a wonderful property: every swing takes the same time, even when the swings get smaller.

That time depends on only two things: the length of the string, and gravity. So if you measure the length and the time, you can calculate gravity.

## Step 1: predict

How long does a string of 1 meter take to swing once, back and forth? Look in the class [`Oscillations`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/mechanics/Oscillations.java) of the library.

And what happens if you take a heavier stone? Look at what the method wants to know from you.

<details>
<summary>The answer</summary>

2.01 seconds. The method doesn't ask for the mass, so a heavier stone swings just the same. Gravity pulls harder at it, but it is also harder to get moving.

</details>

## Step 2: measure

1. Tie something small and heavy to a string, and hang it up so that it can swing freely.
2. Measure the length, from the point where it hangs to the *middle* of the stone.
3. Pull it aside a little, not more than a hand's width, and let go.
4. Measure how long **10 swings** take. One swing is back *and* forth. Say "zero" when you start the stopwatch, not "one".
5. Do the same with a few other lengths.

Why 10 swings and not one? You will calculate that in step 4.

<details>
<summary>Do you have no string?</summary>

Then use these. We made them up, with small mistakes in them, like you would make too.

| Length | 10 swings |
|---|---|
| 25 cm | 10.2 s |
| 50 cm | 14.0 s |
| 75 cm | 17.5 s |
| 100 cm | 20.1 s |
| 150 cm | 24.4 s |

</details>

## Step 3: calculate gravity

The library uses this formula, in which *T* is the time of one swing, *l* the length and *g* gravity:

**T = 2 × π × √(l ÷ g)**

You know *T* and *l*, and you want to know *g*. Turn the formula around, and write a method `gravity` for it. How do you test it? Let the library calculate how long a swing takes on the Moon. Your method must then give you the gravity of the Moon.

Put your measurements in a list, and calculate gravity for each of them. What is the average?

<details>
<summary>Hint: the formula</summary>

Square both sides to get rid of the root: T² = 4 × π² × l ÷ g. Now swap *g* and *T²*:

**g = 4 × π² × l ÷ T²**

</details>

<details>
<summary>Hint: the units</summary>

A length divided by a time, and then again by a time, has the unit m/s². You have to tell DJUnits that this is an acceleration:

```java
length.divide(time).divide(time).as(Acceleration.Unit.m_s2)
```

</details>

<details>
<summary>The answer for our measurements</summary>

| Length | Gravity |
|---|---|
| 25 cm | 9.49 m/s² |
| 50 cm | 10.07 m/s² |
| 75 cm | 9.67 m/s² |
| 100 cm | 9.77 m/s² |
| 150 cm | 9.95 m/s² |
| **Average** | **9.79 m/s²** |

The real value is about 9.81 m/s². Not bad, for a stone on a string!

</details>

<details>
<summary>Is your answer about 12, or about 39?</summary>

- **About 12:** you probably started counting at one. Then you measured only 9 swings.
- **About 39:** you probably counted there and back as two swings.

</details>

## Step 4: how sure are you?

Your finger is easily 0.2 seconds too early or too late. How much does that matter? Take a string of 1 meter, and the time that you predicted in step 1. Which gravity do you get if you measure 0.2 seconds too little, and which if you measure 0.2 seconds too much?

1. Do it for a measurement of 1 swing.
2. Do it for a measurement of 10 swings.

<details>
<summary>The answer</summary>

| You measure | Gravity is between |
|---|---|
| 1 swing | 8.1 and 12.1 m/s² |
| 10 swings | 9.6 and 10.0 m/s² |

The mistake of your finger stays 0.2 seconds, but now you divide it by 10. This costs nothing but a bit of patience, and it makes your measurement 10 times as good.

</details>

## Step 5: draw it

Draw how long a swing takes for strings from 0 to 2 meters, with [`SimpleChart`](../../drawing_a_chart.md). Let the library calculate that line. Then add your own measurements as dots. Are they on the line?

<details>
<summary>What the chart should look like</summary>

![A line that goes up, but less and less steeply. The five measurements are very close to it](string_chart.png)

The line bends: to make a swing take twice as long, you need a string that is four times as long.

</details>

## How sure is this?

**From real sources:** the formula, and the real gravity of 9.81 m/s².

**Our choice:** the measurements in the table are made up. We put in small mistakes on purpose. Your own measurements are better, because they are real!

**Left out:** the air slows the stone down a little, and the string has some weight too. For a heavy stone on a thin string, you don't notice that.

There is one mistake left that you can calculate: the length. Suppose you measure the string 1 centimeter too long. How far is your gravity off, for a string of 25 centimeters? And for one of 150 centimeters?

<details>
<summary>The answer</summary>

| String | Gravity is off by |
|---|---|
| 25 cm | 0.39 m/s² |
| 150 cm | 0.07 m/s² |

One centimeter is 4% of a short string, but less than 1% of a long one. So a long string is better. It also swings slower, so your finger matters less.

Look at your own measurements again. Is the shortest string the worst one? In our table it is: 9.49 is the furthest from 9.81.

</details>

## Extra challenges

- **A clock** with a pendulum that takes exactly 1 second to go there, and 1 second to come back: how long must it be?
- **The clock that was too slow:** in 1672, Jean Richer took a pendulum clock from Paris to Cayenne, close to the equator. There, it suddenly ran 2 minutes and 28 seconds a day too slow. In Paris, gravity is 9.81 m/s². What is it in Cayenne?
- **Big swings:** the formula only works for small ones. Simulate a string of 1 meter that you pull aside by 60 degrees. How long does it take? Gravity makes it go faster along its circle by *g* × sin(angle).

<details>
<summary>The answers</summary>

- 99.4 centimeters. That is so close to a meter that people once proposed to make it the official meter.
- 9.78 m/s². Isaac Newton concluded from this that the Earth is not exactly round: at the equator, you are a bit further from its center. The Earth also spins the fastest there, and that takes off a bit as well.
- 2.15 seconds, instead of 2.01. So a swing doesn't *exactly* always take the same time. That is why the pendulum of a good clock swings only a little.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The clock of 1656:** [Pendulum clock](https://en.wikipedia.org/wiki/Pendulum_clock) on Wikipedia.
- **The clock that was too slow:** [Jean Richer](https://en.wikipedia.org/wiki/Jean_Richer) on Wikipedia.
- **A pendulum as the official meter:** [Seconds pendulum](https://en.wikipedia.org/wiki/Seconds_pendulum) on Wikipedia.
- **The real gravity:** [Gravity of Earth](https://en.wikipedia.org/wiki/Gravity_of_Earth) on Wikipedia. It is a bit different in every place.

**Next:** [The airbag](../6_the_airbag/the_airbag.md).
