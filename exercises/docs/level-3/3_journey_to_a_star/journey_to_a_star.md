# Journey to a star

**You and your twin are 15 years old. You fly to the nearest star and come back. Who is older?**

![A spaceship leaves the Earth for Proxima Centauri, 4.25 light-years away](star.svg)

The nearest star after the Sun is Proxima Centauri. Its light takes 4.25 years to reach us, so we say that it is 4.25 *light-years* away. The space probe Voyager 1 flies at 17 km/s. At that speed, the journey would take 75,000 years. You need to go a bit faster.

- **Level:** 3, from about 17 years old
- **Physics:** Einstein's theory of relativity
- **Java:** a simulation with two clocks, and the limits of a `double`
- **You get:** an empty file. You design the program yourself

**Guess first:** when you come home, is your twin just as old as you, about 5 years older, or about 50 years older?

It helps if you have done [Land on the Moon](../1_land_on_the_moon/land_on_the_moon.md) first.

## The physics: time is not the same for everybody

Nothing can go faster than light. Einstein found out that this has a strange consequence: a clock that moves fast goes slower.

It is not a trick, and the clock is not broken. *Everything* on board goes slower: your heart, your computer and your thoughts. You don't notice it yourself. Only when you come home, you see that more time has passed on Earth. This has been measured, with very precise clocks in airplanes.

How much slower? `Relativity.lorentzFactor(speed)` tells you. At 87% of the speed of light, the factor is 2. While you get one year older, two years pass on Earth.

## Step 1: a first estimate

You fly to Proxima Centauri and back at one speed. How many years pass on Earth, and how many on board? Try 10%, 50%, 80% and 99% of the speed of light.

<details>
<summary>Hint</summary>

`Constants.LIGHTSPEED` from `org.djunits.util` is the speed of light, and `Length.Unit.ly` is a light-year. DJUnits has no years. A year is 365.25 days.

</details>

<details>
<summary>The answer</summary>

| Speed | On Earth | On board |
|---|---|---|
| 10% | 85.0 years | 84.6 years |
| 50% | 17.0 years | 14.7 years |
| 80% | 10.6 years | 6.4 years |
| 99% | 8.6 years | 1.2 years |

On Earth, it always takes more than 8.5 years, because that is what light needs. But on board there is no limit: the closer you get to the speed of light, the less time passes.

</details>

## Step 2: you can't just go

In step 1, you went from zero to almost the speed of light in no time. You would be as flat as a pancake. What can you take?

A very comfortable way is to speed up by 9.8 m/s every second. Then the floor of your ship pushes against your feet exactly as hard as the Earth does now. You can walk around as if you are at home.

How long would it take to reach the speed of light, according to your physics book: *time = speed ÷ acceleration*?

<details>
<summary>The answer</summary>

354 days, so almost a year. But of course, you never get there. That is what the next step is about.

</details>

## Step 3: a year in the engine room

Simulate a ship that speeds up with the gravity of the Earth, as its crew feels it. Take steps of one day *on board*.

Halfway, you have to turn the ship around and brake, also with the gravity of the Earth. Otherwise you fly past the star. The journey is over when you stand still.

In every step:

1. **The speed** gets 9.8 m/s² × one day higher. But you can't simply add up speeds that are close to the speed of light. `Relativity.addSpeeds` knows how.
2. **The clock on Earth** goes on by more than one day. `Relativity.timeOnEarth` knows how much.
3. **The distance**, as seen from Earth, is the speed times the time *on Earth*.

How long does it take to get there, for you and for the Earth? And what is your highest speed?

<details>
<summary>Try addSpeeds first</summary>

You fly at 80% of the speed of light, and launch a rocket forward at 80% of the speed of light. The rocket doesn't go at 160%, but at 97.6%.

</details>

<details>
<summary>Hint</summary>

```java
record Ship(Duration onBoard, Duration onEarth, Length distance,
        Speed speed) {

    Ship next(Acceleration acceleration, Duration step) {
        // One step later
    }
}
```

During a step, the speed changes. The average of the old and the new speed is more precise than only one of them.

</details>

<details>
<summary>The answer</summary>

You get there in about 3.5 years. On Earth, 5.9 years have passed. Halfway, you fly at 95% of the speed of light.

For this journey, there is also a formula, so you can test your program. The time on board is 3.54 years. With steps of a day, you are a little bit off, because you turn around a bit too late.

</details>

## Step 4: the twins

You were both 15 when you left. You fly to Proxima Centauri, turn around at once, and fly back in the same way. How old are you both when you meet again? Draw it as well, with [`SimpleChart`](../../drawing_a_chart.md): both ages during the years on Earth. The chart has no years either, so divide by a year, and [write next to it](../../drawing_a_chart.md#choosing-names-and-units) what the numbers are.

<details>
<summary>The answer</summary>

You are 22, and your twin is almost 27.

![Two lines. The age of your twin goes up steadily, and yours goes up more slowly](star_chart.png)

Do you see where your line is the flattest? That is halfway, when you fly the fastest. Around the star you fly slowly, and for a moment you both get older equally fast.

</details>

## Step 5: further away

Now that you have this ship, why stop at the nearest star? Fly to the center of our Milky Way, 26,000 light-years away. How old are you when you arrive?

<details>
<summary>The answer</summary>

Almost 35! It takes less than 20 years on board. You can cross a large part of the galaxy in one lifetime.

But on Earth, 26,000 years have passed. Nobody that you know is still there to hear about it.

</details>

## Step 6: why are we not doing this?

Say that your ship has a mass of 100 tonnes. That is not much, for a home for 7 years. How much energy does it have at its highest speed, on the way to Proxima Centauri? `Relativity.kineticEnergy` knows the right formula.

Compare it with all the energy that the whole world uses in one year: about 600 × 10¹⁸ joule.

<details>
<summary>The answer</summary>

About 2 × 10²² joule. That is as much as the whole world uses in 33 years.

And that is only to speed up once. You also have to brake, and fly back. The fuel is not included either, and the fuel has to come along too. That is why nobody has gone yet.

</details>

## How sure is this?

**From real sources:** the distance to Proxima Centauri, the speed of Voyager 1, and the energy that the world uses. That clocks go slower when they move is not only an idea. In 1971, two scientists flew around the world with atomic clocks, and measured it.

**Our choice:** a ship of 100 tonnes, and an acceleration of 9.8 m/s² all the way. A star that doesn't move is our choice too. In reality, it does.

**Left out:**

- **The fuel,** in the steps. In the extra challenges, you find out how bad that is.
- **Dust and gas** between the stars. At this speed, every grain is dangerous.
- **Small steps.** With steps of a day, your ship stops 0.02 light-years past the star.

So the ages are right to about a month. That such a ship can be built, nobody can promise.

## Extra challenges

- **The limits of a double:** fly to the Andromeda galaxy, 2.5 million light-years away. According to the formula, it takes 28.6 years on board. Now make your steps 10 times as small. That should be more precise. Is it?
- **A letter home:** halfway to Proxima Centauri, you send a message to your twin. It goes at the speed of light. How old is your twin when it arrives?
- **The perfect fuel:** think of an engine that turns *all* of its fuel into light, and sends it out at the back. Nothing can push harder with the same fuel. Then the mass at the start is e^(g × time on board ÷ c) times the mass at the end. How much fuel does your ship of 100 tonnes need to get to Proxima Centauri? And if you also take the fuel to come back? `Math.exp` does the e^ part.
- **A grain of dust:** at your highest speed, you hit a grain of 1 milligram. How much energy does it have, seen from your ship? A tonne of the explosive TNT gives 4.184 × 10⁹ joule.
- **Less comfortable:** what if you speed up twice as fast, so that you feel twice as heavy all the time? How much time does it save, for you and for your twin?

<details>
<summary>The answer about Andromeda</summary>

No, it gets worse! With steps of a tenth of a day, our program stops more than 100,000 light-years too early.

Your program isn't wrong. At its highest speed, the ship flies at 0.9999999999997 times the speed of light. A `double` remembers only about 16 digits. Almost all of them are nines, so there are only a few left for the part that matters: the difference with the speed of light. Every step makes a small rounding error, and with more steps you get more of them.

Computers calculate very precisely, but not perfectly. Scientists solve this by choosing another number to calculate with. Here, you could remember the difference with the speed of light, instead of the speed itself.

</details>

<details>
<summary>The other answers</summary>

- Your twin is 20. Halfway, almost 3 years have passed on Earth, and the message takes more than 2 years to get back.
- About 3,800 tonnes: 38 times the ship itself. To come back as well, it is not twice as much, but about 150,000 tonnes! The fuel for the way back has to come along on the way there, and that needs fuel too. And nobody knows how to build this engine.
- 2 × 10¹¹ joule, as much as 47 tonnes of TNT. So a grain that you can hardly see is a bomb. And space is not completely empty.
- You save more than a year: it takes 2.3 years on board, instead of 3.5. Your twin waits 5.1 years, instead of 5.9. You can't save much on Earth, because light also needs 4.25 years.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The distance:** [Proxima Centauri](https://en.wikipedia.org/wiki/Proxima_Centauri) on Wikipedia.
- **The speed of 17 km/s:** [Voyager 1](https://en.wikipedia.org/wiki/Voyager_1) on Wikipedia.
- **Clocks in airplanes:** the [Hafele–Keating experiment](https://en.wikipedia.org/wiki/Hafele%E2%80%93Keating_experiment) on Wikipedia.
- **The formula to test your program:** [Space travel under constant acceleration](https://en.wikipedia.org/wiki/Space_travel_under_constant_acceleration) on Wikipedia.
- **The energy that the world uses in a year:** [Our World in Data](https://ourworldindata.org/grapher/primary-energy-cons), for 2025.
- **The perfect fuel:** [Relativistic rocket](https://en.wikipedia.org/wiki/Relativistic_rocket) on Wikipedia, and **the energy of TNT:** [TNT equivalent](https://en.wikipedia.org/wiki/TNT_equivalent).

**Next:** [What a fish sees](../4_what_a_fish_sees/what_a_fish_sees.md).
