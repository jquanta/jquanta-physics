# The race

**How much of a head start do you need to beat Usain Bolt over 100 meters?**

![A race track with Usain Bolt at the start and you further ahead](race.svg)

Usain Bolt ran the 100 meters in 9.58 seconds, in Berlin in 2009. Nobody has ever been faster. You would lose that race, unless you start closer to the finish. But how much closer?

You are going to write a program that calculates it.

- **Level:** 1, from about 13 years old
- **Physics:** speed
- **Java:** variables, methods and `return`
- **You get:** a program that is almost finished. Only the calculations are missing.

**Guess first:** how far ahead of Bolt must you start? 10 meters, 30 meters or 60 meters?

## The physics: speed

Speed tells you how far you get in a certain time. If you walk 10 meters in 5 seconds, you walk 2 meters every second. We write that as 2 m/s.

You can turn that around in three ways:

| You want to know | Calculate |
|---|---|
| speed | distance ÷ time |
| time | distance ÷ speed |
| distance | speed × time |

You don't have to remember all three. Try it with easy numbers, like the 10 meters and 5 seconds above, and you will see which one makes sense.

## DJUnits: numbers that know their unit

In normal Java, a number is just a number. `100` could be meters, seconds or bananas. With DJUnits, a number knows what it is:

```java
Length track = new Length(100, Length.Unit.m);
Duration boltTime = new Duration(9.58, Duration.Unit.s);
```

You can calculate with them, and DJUnits works out what the answer is:

| In Java | What you get |
|---|---|
| `length.divide(duration)` | a `Speed` |
| `length.divide(speed)` | a `Duration` |
| `speed.multiply(duration)` | a `Length` |
| `length.add(otherLength)` | a `Length` |
| `length.subtract(otherLength)` | a `Length` |

## Before you start

Is Java not on your computer yet? Then do [Getting started](https://jquanta.dev/docs/getting_started.html) first.

1. Open `exercises/src/main/java/jquanta/physics/exercises/level1/TheRace.java` in IntelliJ.
2. Click the green triangle next to `main` to run it.

You see this:

```
Usain Bolt runs at null
You run the whole track in null
When Bolt finishes, you have covered null
To finish together, you need a head start of null
```

`null` means "nothing". The methods don't calculate anything yet. That is your job.

There is also a file with tests: `exercises/src/test/java/jquanta/physics/exercises/level1/TheRaceTest.java`. A test checks whether your method gives the right answer. The tests are still switched off.

## Step 1: how fast is Usain Bolt?

1. In `TheRaceTest`, remove the line `@Disabled("Step 1: remove this line")`.
2. Run the test with the green triangle next to `testAverageSpeed`. It turns red, because the method is not finished.
3. In `TheRace`, find the method `averageSpeed`. Replace `return null; // TODO` with the right calculation.
4. Run the test again. Is it green? Then run `main` to see how fast Bolt is.

<details>
<summary>Hint</summary>

Speed is distance ÷ time. The method gets both of them: they are called `distance` and `time`. Look in the DJUnits table for how to divide.

</details>

<details>
<summary>Another hint</summary>

```java
return distance.divide(time);
```

</details>

The answer is in meters per second. Would you like to see it in kilometers per hour? Change the line in `main` to:

```java
System.out.println("Usain Bolt runs at "
        + boltSpeed.format(Speed.Unit.km_h));
```

Is that faster than you can cycle?

## Step 2: how long do you need?

Now finish `timeToFinish`. Do the same as before: switch on the test, see it turn red, and make it green.

The program thinks that you run 15 km/h. You can find out your real speed:

1. Measure 20 meters outside.
2. Run it as fast as you can, and let somebody time you.
3. Calculate your speed in m/s, and put it in `main`. For example, for 5.5 m/s:

```java
Speed yourSpeed = new Speed(5.5, Speed.Unit.m_s);
```

## Step 3: how far do you get?

Bolt crosses the finish after 9.58 seconds. Where are you at that moment? Finish `distanceCovered` to find out.

## Step 4: your head start

Now the real question. You want to cross the finish at the same moment as Bolt. Finish `headStart`.

This one takes more than one line. First think about it without Java:

1. How long does the fast runner need for the whole track?
2. How far does the slow runner get in that time?
3. How many meters does the slow runner still miss?

You already have methods for the first two!

<details>
<summary>Hint</summary>

You can save an answer in a variable, and use it in the next line:

```java
Duration raceTime = timeToFinish(track, fastRunner);
```

</details>

<details>
<summary>Another hint</summary>

Use `raceTime` to calculate how far the slow runner gets, and save that in a `Length`. Subtract it from `track`, and return the result.

</details>

With 15 km/h, you need a head start of about 60 meters. So you only have to run 40 of the 100 meters! Was your guess close?

## Step 5: see the race

In `main`, remove the `//` in front of `drawRace`. Run the program, and a chart opens.

Both lines go up, because you both get closer to the finish. Can you see which line is Bolt, without looking at the colors? And what happens at the top right?

<details>
<summary>What the chart should look like</summary>

![The chart of the race](race_chart.png)

Bolt's line is steeper, because he covers more meters every second. The lines meet at 100 meters: you finish together.

</details>

Would you like to draw a chart of your own? [Drawing a chart](../../drawing_a_chart.md) shows you how.

## Try to break it

What happens if you add meters to seconds? Type this in `main`:

```java
Length strange = track.add(boltTime);
```

IntelliJ makes it red, and the program won't start. That is the best thing about DJUnits: it finds this mistake before your program runs. With normal numbers, Java would happily calculate 100 + 9.58 = 109.58, and nobody would notice that it means nothing.

Remove the line again when you are done.

## How sure is this?

**From real sources:** the time of Bolt, and the speed of a cheetah.

**Our choice:** you run 15 km/h. With your own speed, the answer is about you.

**Left out:** nobody runs at the same speed all the time. At the start, you stand still. A study with a laser shows how much that matters for Bolt:

| Part of the race | Time |
|---|---|
| The first 10 meters | 1.46 s |
| From 60 to 70 meters | 0.81 s |

Calculate his speed from 60 to 70 meters with your own method `averageSpeed`. Then look at your chart again. What would his real line look like?

<details>
<summary>The answer</summary>

12.3 m/s, or 44 km/h. That is a lot faster than his average of 37.6 km/h. His real line is a curve: flat at the start, and then steeper and steeper.

Is your head start wrong now? No! For the finish, only his total time counts, and that is still 9.58 seconds. But look out with your *own* speed. You measured it over 20 meters, and a large part of that was your start.

</details>

## Extra challenges

- A cheetah runs about 100 km/h. How much of a head start does Usain Bolt need? You don't need a new method for this.
- You can cycle faster than you can run. How much head start do you need on a bike?
- What if the race is 200 meters, and you both keep the same speed? Guess first: is your head start the same, or twice as long?

<details>
<summary>Some answers</summary>

- Bolt needs 62 meters. So against a cheetah, he is about as slow as you are against him!
- With 20 km/h, you need 47 meters.
- Twice as long: 120 meters. In twice the time, you fall behind twice as much.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **Usain Bolt:** the [world record of 9.58 seconds](https://en.wikipedia.org/wiki/Men%27s_100_metres_world_record_progression) on Wikipedia. The times of the parts of the race come from [a study of his race with a laser](https://pmc.ncbi.nlm.nih.gov/articles/PMC10669785/) (2023). They don't count the time before he starts to move.
- **The cheetah:** [Cheetah](https://en.wikipedia.org/wiki/Cheetah) on Wikipedia: 93 to 104 km/h.

**Next:** [Sink or float?](../2_sink_or_float/sink_or_float.md)
