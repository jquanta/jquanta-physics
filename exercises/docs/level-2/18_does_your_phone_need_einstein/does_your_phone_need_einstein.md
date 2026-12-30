# Does your phone need Einstein?

**Your phone knows where you are, thanks to clocks in space. Many websites say that without Einstein, your phone would be 11 kilometers wrong after one day. Is that true?**

![A phone on the Earth and four GPS satellites. Their clocks gain 38.5 microseconds a day](gps.svg)

Your phone finds out where it is by listening to satellites. Every satellite sends out what time it is. The signal travels at the speed of light, so if it arrives 0.07 seconds late, the satellite is 21,000 km away.

That only works with very good clocks. In a millionth of a second, light goes 300 meters. And Einstein found out that clocks in space don't tick like clocks on the ground. In this exercise you calculate how much, and then you check the famous 11 kilometers.

- **Level:** 2, from about 15 years old
- **Physics:** Einstein's theory of relativity, orbits, and how GPS works
- **Java:** very small numbers, small methods, searching, a chart, and adding up small steps
- **You get:** an empty file

**Guess first:** how wrong would your place on the map be after one day without Einstein? About 11 kilometers, about 1 kilometer, or only some meters?

## Step 1: the satellite

A GPS satellite is 26,562 km from the *center* of the Earth. How fast does it go? And how long does one round take?

Work in `exercises/src/main/java/jquanta/physics/exercises/level2/DoesYourPhoneNeedEinstein.java`. [`Gravitation`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/Gravitation.java) has the formulas.

<details>
<summary>The answer</summary>

3.87 km/s, and 11.97 hours. So it goes around the Earth twice a day.

</details>

## Step 2: speed makes a clock slow

A clock that moves goes slower than a clock that stands still. `Relativity.lorentzFactor(speed)` tells you how much: with a factor of 2, it ticks at half speed.

How many microseconds does the satellite clock lose every day? A microsecond is a millionth of a second.

<details>
<summary>Hint</summary>

The clock ticks at `1 / factor` of the normal speed. So in one day, it gains `day.scaleBy(1 / factor - 1)`. That is a negative number: it loses time.

`Duration.Unit.mus` is a microsecond.

</details>

<details>
<summary>The answer</summary>

It loses **7.2 microseconds** a day.

</details>

## Step 3: gravity makes a clock slow too

Einstein found a second effect. A clock close to something heavy also goes slower. And your clock is closer to the Earth than the satellite. So this time, *yours* is the slow one.

`Relativity.clockInGravity(mass, distance)` tells you how fast a clock ticks, compared with one in empty space, far away. How many microseconds does the satellite clock gain on yours in a day, because of gravity?

<details>
<summary>Hint</summary>

Calculate it for both clocks, and divide one by the other. You are at `SolarSystem.EARTH.radius()` from the center of the Earth.

</details>

<details>
<summary>The answer</summary>

It gains **45.7 microseconds** a day, more than six times as much as it loses by its speed.

</details>

## Step 4: together

1. How much does the satellite clock gain in a day, with both effects?
2. How far does light go in that time?
3. The engineers made the clocks slower on purpose. On the ground, a GPS clock should tick 10.23 million times per second (10.23 MHz). At how many MHz must they set it before the launch, to be right in space?

<details>
<summary>The answer</summary>

1. **38.5 microseconds** a day.
2. **11.5 kilometers**. There they are, the famous kilometers.
3. 10.22999999544 MHz. The real clocks tick at 10.22999999543 MHz.

When the first test satellite was launched in 1977, not everybody was sure about Einstein. So the engineers built in a switch, and began with a normal clock. They measured that it gained time, almost exactly as he had predicted. Then they turned on the switch.

</details>

## Step 5: every height has its own time

Draw a [chart](../../drawing_a_chart.md) with the height above the ground on the x-axis, from 200 to 40,000 km. Draw three lines: the effect of the speed, the effect of gravity, and both together.

1. The International Space Station flies at 420 km. Do its astronauts get older faster or slower than you?
2. At which height does a satellite clock tick exactly like yours? Let your program search.

<details>
<summary>Hint: searching</summary>

At ground level, the clock is too slow, and at GPS it is too fast. Try the middle. Is it too slow there? Then the answer is higher, otherwise lower. Halve the piece 50 times. That is a *binary search*.

</details>

<details>
<summary>The answer</summary>

![Gravity goes up from 0 to 50 microseconds, speed goes from -29 to -4, and together they cross zero at about 3,000 km](clock_chart.png)

1. Slower: they lose 24.5 microseconds a day. The station is fast, but it is hardly farther from the Earth than you.
2. At **3,185 km**. That is exactly half the radius of the Earth.

</details>

## Step 6: would your phone be 11 kilometers wrong?

Now the big question. We make GPS simple, with one long road of 1000 km. At the beginning is transmitter A, and at the end transmitter B. You stand at 300 km from A.

Both transmitters have a clock that is 38.5 microseconds ahead. Your phone measures how long each signal travels, and turns that into a distance.

1. Which distance to A does your phone measure? And to B?
2. Where are you, according to A alone? And according to B alone?
3. What if your phone uses both, and only looks at the *difference* between the two distances?

<details>
<summary>Hint: the distance</summary>

The clock is ahead, so the signal says that it left 38.5 microseconds later than it really did. Your phone thinks that it traveled for less time:

```java
Duration traveled = distance.divide(LIGHTSPEED).subtract(ahead);
```

`LIGHTSPEED` is in `org.djunits.util.Constants`.

</details>

<details>
<summary>Hint: with both</summary>

Your place, measured from A, is *(length of the road + distance to A − distance to B) ÷ 2*. Check it on paper with 300 and 700.

</details>

<details>
<summary>The answer</summary>

1. 288.5 km to A, and 688.5 km to B. Both are 11.5 km too short.
2. According to A, you are at 288.5 km. According to B, at 311.5 km.
3. At **300 km**, exactly right!

Both distances have the same mistake, so it disappears from the difference.

</details>

A real phone does the same. It has no perfect clock itself, so it always listens to at least four satellites: three for the place, and one more for the time. If *all* satellite clocks are ahead by the same amount, your phone only thinks that it is later than it is. Your place stays almost right.

So each *distance* would be 11.5 km wrong after one day, but your *place* wouldn't. Many websites, and even some books, forget the second part.

## Step 7: so do we need Einstein?

Yes! The trick of step 6 only works if all clocks have the same mistake. But no orbit is a perfect circle. When a satellite is a little closer to the Earth, it goes faster, and gravity is stronger. So its clock ticks a little slower, and half a round later a little faster. And every satellite is at another point of its orbit.

Take an orbit that goes from 1% closer than normal to 1% farther than normal. [`Orbit`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/Orbit.java) knows where the satellite is, and how fast it goes:

```java
Orbit orbit = new Orbit(earth, closest, farthest);
Length distance = orbit.distanceAt(time);
Speed speed = orbit.speedAt(distance);
```

Follow the clock for one round, in 1000 small steps. Compare it with a clock that always ticks at the average speed of this one. How many nanoseconds is it off, at most? And how many meters is that?

A nanosecond is a thousandth of a microsecond.

<details>
<summary>Hint</summary>

1. Write a method that gives how fast the clock ticks at a moment: `clockInGravity(..) / lorentzFactor(..)`.
2. Calculate the average of 1000 moments, spread over one round.
3. Start at the closest point with a difference of 0. In every step, add *step × (how fast it ticks now − the average)*.
4. Remember the largest difference.

</details>

<details>
<summary>The answer</summary>

At most **22.9 nanoseconds**, and that is **6.9 meters**.

![A wave: the clock is 23 nanoseconds behind after 3 hours, and 23 ahead after 9 hours](ellipse_chart.png)

So what about your guess? Without Einstein, your place would be wrong by **some meters**, not by 11 kilometers. But some meters are enough to put you on the wrong side of the street. So your phone corrects this for every satellite, with Einstein's formulas. It really does need him.

</details>

And there is more. Power grids, phone networks and banks use GPS as a *clock*. There, the mistake doesn't disappear: after one day, they would be 38.5 microseconds off, and after a month more than a millisecond.

## How sure is this?

- **Real numbers:** the orbit, and the 10.23 MHz. Other scientists get 45.7 and 38.6 microseconds as well.
- **Our choice:** the road with two transmitters, and an orbit that is 1% off. Real GPS orbits are up to 2% off.
- **Left out:** the Earth is not a perfect ball, and you turn around with it. That changes only the last digit.
- **Without any correction,** the satellites would also use the wrong time to say where they are. They go 3.87 km/s, so in 38.5 microseconds that is only 15 centimeters. But it grows every day. In practice, stations on the ground also check the clocks and send corrections.

## Extra challenges

- **Galileo**, the European GPS, flies higher: 29,600 km from the center of the Earth. How much do its clocks gain?
- **What time is it on the Moon?** Space agencies want a clock for the Moon. How much does it gain on yours every day? Don't forget that the Moon also pulls at the clock.
- **One wrong clock.** On the road of step 6, only the clock of A is 38.5 microseconds ahead. The one of B is right. Where are you now, if you use both?

<details>
<summary>Some answers</summary>

- **Galileo:** 40.7 microseconds a day.
- **The Moon:** 55.9 microseconds a day. After 49 years, that is one second.
- **One wrong clock:** at 294.2 km, almost 6 km wrong. The trick only works if both clocks have the same mistake.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The orbit, the test of 1977 and the 23 nanoseconds:** N. Ashby, [Relativity in the Global Positioning System](https://pmc.ncbi.nlm.nih.gov/articles/PMC5253894), Living Reviews in Relativity (2003).
- **45.7 and 38.6 microseconds, and 10.22999999543 MHz:** [Introducing Relativity in Global Navigation Satellite Systems](https://arxiv.org/abs/gr-qc/0507121). It also gives the 11 km as a mistake in your place. In step 6, you see when that is not so.
- **The formulas:** [Time dilation](https://en.wikipedia.org/wiki/Time_dilation) and [Gravitational time dilation](https://en.wikipedia.org/wiki/Gravitational_time_dilation) on Wikipedia.

**Next:** [How do you aim at Mars?](../19_how_do_you_aim_at_mars/how_do_you_aim_at_mars.md)
