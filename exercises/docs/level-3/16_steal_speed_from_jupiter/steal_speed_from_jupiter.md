# Steal speed from Jupiter

**Voyager 1 is leaving the solar system forever. But when it left the Earth, it was far too slow for that. Who helped?**

![Voyager 1 comes toward Jupiter with 13.2 km/s, bends around it, and leaves with 23.6 km/s](voyager.svg)

In 1977, a rocket launched Voyager 1, a spacecraft as heavy as a small car. When it came near Jupiter, in 1979, it had been slowing down for a year and a half, because the Sun kept pulling it back. Two months later, it went almost twice as fast. And that was not because of its engines.

Today it is farther away than anything else that people ever made. In this exercise, you find out how that works. And at the end, you calculate where it is right now.

- **Level:** 3, from about 17 years old. Step 1 also works from about 13, and steps 2 to 4 from about 15
- **Physics:** bouncing, speed seen from something that moves, escape speed, energy, gravity
- **Java:** vectors, reading a file with real measurements, a simulation with steps that change their size, and an animation
- **You get:** an empty file, and the real positions of Voyager 1, Jupiter and Saturn. You design the program yourself

**Guess first:** a train comes toward you with 30 m/s, and you throw a tennis ball at it with 10 m/s. How fast does the ball come back: with 10, 40 or 70 m/s? (Only do this in your head. Never throw anything at a real train.)

Do [Three stars that pull at each other](../9_three_stars_that_pull_at_each_other/three_stars_that_pull_at_each_other.md) first. You need its `Body` and its leapfrog steps again.

## Step 1: a tennis ball and a train

Check your guess. The train of 30 m/s weighs 400 tons, and the tennis ball of 10 m/s weighs 58 grams. How fast does the ball come back? Use `Collisions.speedAfterBounce`. We say that no energy is lost.

<details>
<summary>The answer</summary>

**70 m/s**, seven times as fast as you threw it.

Look at it from the train. The ball comes at 10 + 30 = 40 m/s, and bounces back with 40 m/s. For the train, nothing special happens. But the train itself moves with 30 m/s, so you see 40 + 30 = 70.

So: **new speed = old speed + 2 × speed of the train**. The ball stole speed from the train, and the train doesn't notice.

</details>

## Step 2: Jupiter is the train

Voyager didn't bounce off Jupiter. It flew past, and the gravity of Jupiter bent its path. But for the speeds, that works in the same way.

The file `positions.csv`, in the folder `exercises/src/main/resources/voyager`, tells you where Voyager 1, Jupiter and Saturn were on a few days, and how fast they went. The numbers are from NASA, and measured from the Sun. Every velocity has three parts: x, y and z.

Take 3 February and 4 April 1979: 30 days before and after Jupiter. How fast did Voyager go

1. seen from Jupiter?
2. seen from the Sun?

And how many degrees did its path turn, seen from Jupiter? Do the same for Saturn, with 13 October and 12 December 1980.

<details>
<summary>Hint</summary>

Make a `Body` of every line. The velocity seen from Jupiter is the velocity of Voyager *minus* that of Jupiter:

```java
voyager.velocity().subtract(jupiter.velocity()).normL2()
```

For the angle between two arrows, divide their dot product by both lengths. That is the cosine.

</details>

<details>
<summary>The answer</summary>

| | Before | After | Turned |
|---|---|---|---|
| Seen from Jupiter | 11.15 km/s | 11.15 km/s | 98.5° |
| **Seen from the Sun** | **13.23 km/s** | **23.60 km/s** | |
| Seen from Saturn | 15.23 km/s | 15.17 km/s | 57.0° |
| Seen from the Sun | 20.21 km/s | 21.52 km/s | |

For Jupiter, nothing special happened: Voyager left as fast as it came, only in another direction. But Jupiter itself goes around the Sun with 13 km/s. Voyager left more in the direction in which Jupiter goes, so for the Sun, a large part of both speeds adds up.

</details>

## Step 3: can it leave?

To leave the Sun forever, you need the *escape speed*. Far from the Sun, it is lower. `Gravitation.escapeSpeed` can calculate it, with the mass of the Sun and the distance to it.

Was Voyager 1 fast enough before Jupiter? And after?

<details>
<summary>The answer</summary>

| | Speed | Needed there |
|---|---|---|
| Before Jupiter | 13.23 km/s | 18.67 km/s |
| **After Jupiter** | **23.60 km/s** | **18.15 km/s** |
| After Saturn | 21.52 km/s | 13.56 km/s |

Before Jupiter, it would have fallen back toward the Sun one day. After Jupiter, it was free.

</details>

## Step 4: who pays?

Energy never comes from nothing. Voyager 1 weighs 721.9 kg.

1. How much kinetic energy did it win at Jupiter, seen from the Sun?
2. Jupiter lost that energy. How much slower does it go now? For a very small change, you can use: energy = mass × speed × change of the speed.

<details>
<summary>The answer</summary>

1. 138 GJ, about as much as in 4,000 liters of gasoline.
2. 5.6 × 10⁻²¹ m/s. With that speed, you need more than five billion years for one millimeter.

So we really did slow Jupiter down. It just hasn't noticed.

</details>

## Step 5: how close must you fly?

The closer you fly past a planet, the more your path bends. There is a formula for it:

**sin(half the angle) = 1 ÷ (1 + 2 × (speed ÷ escape speed)²)**

- *speed* is how fast Voyager goes when Jupiter is so far away that it doesn't pull anymore. That is a bit less than the 11.15 km/s of step 2: √(11.15² − escape speed²), with the escape speed from Jupiter at the distance of that day.
- *escape speed* is that of Jupiter, at the point where Voyager came the closest.

Voyager came to 348,436 km from the middle of Jupiter. How many degrees does the formula give? And if it had come to 2, 10 or 20 times the radius of Jupiter?

<details>
<summary>The answer</summary>

The speed far away is 10.78 km/s, and the angle **98.5°**. That is what you measured in step 2.

| Closest | The path bends |
|---|---|
| 2 times the radius | 125° |
| 5 times (the real one) | 98.5° |
| 10 times | 75° |
| 20 times | 52° |

So by choosing how close Voyager came, the people of NASA chose where it would go next.

</details>

## Step 6: fly it yourself

Now the real thing. Start on 1 January 1979, with the Sun, Jupiter, Saturn and Voyager 1. All of them pull at each other. Follow them for two years, with the leapfrog steps of [Three stars that pull at each other](../9_three_stars_that_pull_at_each_other/three_stars_that_pull_at_each_other.md).

When does Voyager come the closest to Jupiter, and how close? And to Saturn? The real answers are 348,436 km on 5 March 1979, around 12:05, and 184,000 km on 12 November 1980, around 23:45.

<details>
<summary>Hint for the steps</summary>

Six hours is fine in empty space, but near Jupiter it is much too long. Use the shortest of these two:

- 6 hours
- the distance to the nearest body ÷ 20 km/s ÷ 60

The Sun is a `Body` as well. Put it at (0, 0, 0), standing still.

</details>

<details>
<summary>The answer</summary>

- **Jupiter:** after 63.51 days, so on 5 March at 12:15, and 346,300 km from its middle. That is 10 minutes late and 0.6% too close, after a flight of two months.
- **Saturn:** after 685.6 days, on 16 November. That is almost four days late, and 2 million km away, eleven times too far.

What went wrong? Your program is fine. But a mistake of 2,000 km at Jupiter becomes much larger after a year and a half, because Jupiter bends the path differently. We left out the moons of Jupiter, for example, and they pull too. And the real Voyager 1 corrected its path with small thrusters on the way.

It also matters where you pass. Saturn made the real Voyager 1 a bit faster. In your program, it passes at the wrong place, and Saturn makes it slower: from 20.1 to 18.7 km/s.

![Voyager goes from 14 to 37 km/s at Jupiter, and leaves with 24 km/s, above the line that it needs to leave the Sun. Without Jupiter, it stays below that line, and is down to 4 km/s at 9 AU](voyager_chart.png)

In this chart, 1 AU is the distance from the Earth to the Sun.

</details>

Then watch it, with [`PlanetaryAnimation`](../../making_a_planetary_animation.md): once the whole journey, and once only the four days around Jupiter, with Jupiter in the middle.

<details>
<summary>What the animations should look like</summary>

![Voyager 1 comes from below, bends around Jupiter, and leaves to the left](flyby_animation.png)

![From Jupiter, Voyager 1 goes in a long curve to Saturn. Jupiter went on in its own orbit](journey_animation.png)

</details>

## Step 7: without Jupiter

Take Jupiter and Saturn away, and start again on 1 January 1979. How far does Voyager 1 get?

<details>
<summary>The answer</summary>

To 9.1 AU, not even as far as Saturn. After 4.4 years, it turns around and falls back toward the Sun. It would still go around the Sun in long ellipses today.

</details>

## Step 8: where is it now?

Start on 12 December 1980, a month after Saturn. The file has the positions of that day. You only need the Sun, Saturn and Voyager 1. How far is it from the Sun today? And how long does a radio signal need to get there?

<details>
<summary>The answer</summary>

For 28 December 2026, your program says **25.89 billion km**, or 173 AU, with 16.94 km/s. NASA says 25.85 billion km, with 16.92 km/s.

After 46 years, you are 0.2% off. And a radio signal, at the speed of light, needs 24 hours. If you ask Voyager a question today, you get the answer the day after tomorrow.

</details>

## How sure is this?

- **Real numbers:** the positions and velocities. NASA knows them from the radio signals of Voyager 1.
- **Left out:** the moons, the other planets, and the thrusters of Voyager 1. Titan, the largest moon of Saturn, bent its path a bit as well. That is why step 8 begins after Saturn.
- **Not the same as other websites:** NASA also writes that Voyager came to 280,000 km from Jupiter. That fits with the distance to its clouds. We measure from its middle.

## Extra challenges

- **Brake instead.** A spacecraft that wants to go to Mercury must lose speed. Let Voyager 1 fly past the other side of Jupiter, by moving its start a few million kilometers. Can you make it slower?
- **Reach Saturn.** Change the speed of Voyager 1 on 1 January 1979 a tiny bit. Can you bring it to 184,000 km from Saturn?
- **Your birthday.** How far was Voyager 1 when you were born?

<details>
<summary>The answers</summary>

- **Brake instead:** yes. We took 3 million kilometers off the x of its start. Then it passes in front of Jupiter, and not behind it, at 1.26 million km. On 11 April 1979, it goes only 2.1 km/s. After that, it falls toward the Sun, until it is five times closer to the Sun than Mercury.
- **Reach Saturn:** it goes 14 km/s, and with only 0.765 m/s less, it comes to 183,000 km. When you walk, you go faster than that! With 0.59 m/s less, it comes almost as close, but on the other side. There, Saturn brakes it to 12 km/s.
- **Your birthday:** on 1 January 2010, it was 16.80 billion km from the Sun. On 1 January 2012, it was 17.87 billion km, and on 1 January 2014 18.95 billion km. So for every year, add 0.54 billion km.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **All positions, velocities, distances and times:** the [Horizons system](https://ssd.jpl.nasa.gov/horizons/) of NASA's Jet Propulsion Laboratory, on 28 December 2026.
- **The mass of Voyager 1 and the 280,000 km:** [Voyager 1](https://science.nasa.gov/mission/voyager1), NASA.
- **The Sun and the planets:** the [fact sheets](https://nssdc.gsfc.nasa.gov/planetary/factsheet/) of NASA.
- **The formula for the angle:** [Hyperbolic trajectory](https://en.wikipedia.org/wiki/Hyperbolic_trajectory) on Wikipedia. We wrote it with the escape speed.

**Next:** [Where do you park a space telescope?](../18_where_do_you_park_a_space_telescope/where_do_you_park_a_space_telescope.md)
