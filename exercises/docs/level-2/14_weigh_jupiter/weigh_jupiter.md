# Weigh Jupiter

**You can't put a planet on a scale. But if it has a moon, the moon tells you how heavy it is.**

![Jupiter with its four large moons Io, Europa, Ganymede and Callisto on their orbits. How heavy is Jupiter?](weigh_jupiter.svg)

On 7 January 1610, Galileo Galilei pointed his new telescope at Jupiter. Next to it, he saw three "stars". The next night, they had moved. On 13 January, he saw four. They were not stars: they were moons, going around Jupiter. Today we call them Io, Europa, Ganymede and Callisto. You can see them yourself, with ordinary binoculars.

Those four dots are enough to weigh Jupiter. You only need to know how far away each moon is, and how long it takes for one round.

- **Level:** 2, from about 15 years old
- **Physics:** gravity, orbits, Kepler's third law, and how a small mistake grows
- **Java:** your own `record` with a method, a list, and a chart with dots and a line
- **You get:** an empty file

**Guess first:** Callisto is about 4.5 times as far from Jupiter as Io. How many times as long does it take for one round? Also about 4.5 times, about 9 times, or about 20 times?

## The physics: a moon on a string of gravity

Swing a ball on a string around your head. The faster it goes, the harder you have to pull. For a moon, gravity is the string. A heavy planet pulls hard, so its moon has to go fast to stay in its orbit. If it went slower, it would fall inwards. Faster, and it would swing outwards.

So the time of one round tells you how hard the planet pulls, and that tells you how heavy it is.

In 1619, Johannes Kepler found that for everything that goes around the same center, *time² ÷ distance³* is the same number. That is his third law. Isaac Newton found out where that number comes from:

**T² = 4π² × r³ ÷ (G × M)**

T is the time of one round, r the distance from the center of the planet to the center of the moon, and M the mass of the planet. G is the gravitational constant, 6.674 × 10⁻¹¹ N·m²/kg². The mass of the moon is not in it: that works as long as the moon is much lighter than the planet.

In [Build the solar system](../11_build_the_solar_system/build_the_solar_system.md), `SolarSystem.EARTH.orbitalPeriod()` used this formula: from the mass of the Sun to the time of one round. Now you go the other way around.

## The moons

NASA knows the orbits of the four moons very well:

| Moon | Distance to the center of Jupiter | One round | Mass |
|---|---|---|---|
| Io | 421,800 km | 1.769138 days | 893.2 × 10²⁰ kg |
| Europa | 671,100 km | 3.551181 days | 480.0 × 10²⁰ kg |
| Ganymede | 1,070,400 km | 7.154553 days | 1481.9 × 10²⁰ kg |
| Callisto | 1,882,700 km | 16.689017 days | 1075.9 × 10²⁰ kg |

You need the masses only in step 5.

## Step 1: weigh Jupiter with Io

Turn the formula around, so that M is on the left. Then calculate the mass of Jupiter from the orbit of Io. NASA says that Jupiter is 1898.13 × 10²⁴ kg, and that is in `SolarSystem.JUPITER.mass()`. How close are you? And how many Earths is Jupiter?

Work in `exercises/src/main/java/jquanta/physics/exercises/level2/WeighJupiter.java`.

<details>
<summary>Hint: the formula</summary>

**M = 4π² × r³ ÷ (G × T²)**

You don't have to type it: `Gravitation.centralMass(orbitRadius, period)` knows it. It is the opposite of `Gravitation.orbitRadius(mass, period)`.

</details>

<details>
<summary>Hint: a very large number</summary>

Java prints the mass like `1.9E+27 kg`. The `E+27` means "times 10²⁷": a 1 with 27 zeros. NASA writes 1898.13 × 10²⁴ kg, and that is the same as 1.89813 × 10²⁷ kg.

To compare two masses, divide them: `mine.divide(nasa).si` is a plain number. 1.01 would mean 1% too heavy.

</details>

<details>
<summary>The answer</summary>

Your program prints 1.899865395E+27 kg. That is 1899.9 × 10²⁴ kg, only **0.09%** more than NASA says. From one moon, a distance and a time!

That is 318 times as heavy as the Earth. Jupiter is more than twice as heavy as all the other planets together.

</details>

## Step 2: four moons, one Jupiter

Make a `record` for a moon, with its name, its distance and its time for one round. Give it a method that calculates the mass of Jupiter. Put the four moons in a list, and calculate the mass of Jupiter with each of them. Do they agree?

<details>
<summary>Hint</summary>

A record can have its own methods:

```java
record Moon(String name, Length orbitRadius, Duration period) {

    Mass jupiter() {
        return Gravitation.centralMass(orbitRadius, period);
    }
}
```

</details>

<details>
<summary>The answer</summary>

| Moon | Mass of Jupiter | More than NASA |
|---|---|---|
| Io | 1899.9 × 10²⁴ kg | 0.09% |
| Europa | 1899.1 × 10²⁴ kg | 0.05% |
| Ganymede | 1898.5 × 10²⁴ kg | 0.02% |
| Callisto | 1898.5 × 10²⁴ kg | 0.02% |

Four very different orbits, and four times the same Jupiter, to less than 0.1%. Callisto is 4.5 times as far away as Io, and still it weighs the same planet.

</details>

## Step 3: the whole picture

Draw a chart with [`SimpleChart`](../../drawing_a_chart.md): the distance to Jupiter against the time for one round. First draw a line: the time of a round for every distance from 100,000 to 2,000,000 km, with the mass that you got from Io. Then add each moon as a dot. Are the dots on the line?

And what about the guess at the start?

<details>
<summary>Hint: dots and a line</summary>

`Gravitation.orbitalPeriod(mass, distance)` gives the time of one round, for a moon at any distance. Use it for the line, every 20,000 km.

Points with the same name are connected to a line. A name with only one point becomes a dot. So give every moon its own name.

The x-axis is a `Length`, in `Length.Unit.km`, and the y-axis is a `Duration`, in `Duration.Unit.day`.

</details>

<details>
<summary>What the chart should look like</summary>

![A line that curves upwards, from almost 0 days at 100,000 km to more than 18 days at 2,000,000 km. Io, Europa, Ganymede and Callisto are four dots, all exactly on the line](jupiter_chart.png)

</details>

<details>
<summary>The answer</summary>

All four dots are on the line. You made the line with Io alone, and the other three moons follow it.

The line is not straight: it bends upwards. Callisto is 4.46 times as far away as Io, but it takes **9.43 times** as long. A moon further away has a longer way to go, *and* it goes slower, because Jupiter pulls less hard there.

</details>

## Step 4: measure it yourself

NASA's times are very precise. Galileo didn't have such numbers. Astronomers timed Io by watching it disappear into the shadow of Jupiter. In 1676, Ole Rømer did that so well that he found out that light needs time to travel.

Imagine that you watch Io yourself. Your clock and your eyes are good to about half an hour. You see one round, and you measure **42 hours**. What mass of Jupiter do you get?

Then you are patient, and you wait for ten rounds: **424.5 hours**. Now?

And if you had measured the distance of Io 5% too large, but the time just right?

<details>
<summary>Hint</summary>

One round of the ten takes a tenth of the time: `tenRounds.scaleBy(0.1)`. And a distance that is 5% too large is `distance.scaleBy(1.05)`.

</details>

<details>
<summary>The answer</summary>

| What you measured | Mass of Jupiter | More than NASA |
|---|---|---|
| One round: 42 hours | 1941.6 × 10²⁴ kg | 2.3% |
| Ten rounds: 424.5 hours | 1900.7 × 10²⁴ kg | 0.14% |
| The distance 5% too large | 2199.3 × 10²⁴ kg | 15.9% |

The real round of Io is 42.46 hours. So your 42 hours are 1.1% too short, and that becomes 2.3% in the mass: the time is in the formula *squared*. With ten rounds, the same mistake is spread over ten rounds, so it's ten times smaller.

The distance is worse: it's in the formula to the third power. 5% too far makes almost 16% too heavy. So if you measure, measure the distance very carefully, and time many rounds.

</details>

## Step 5: is a moon light enough?

The formula only works if the moon is much lighter than the planet. Ganymede is the largest moon in the solar system: it's wider than the planet Mercury. Is it still light enough? Calculate for each moon what part of Jupiter it is, in percent.

Then look back at step 2. Io said 0.09% too much. Can the mass of Io be the reason?

<details>
<summary>The answer</summary>

| Moon | Part of Jupiter |
|---|---|
| Io | 0.0047% |
| Europa | 0.0025% |
| Ganymede | 0.0078% |
| Callisto | 0.0057% |

Ganymede is not even a hundredth of a percent of Jupiter. So yes, all four are light enough.

Io is only 0.0047% of Jupiter, and that is much less than 0.09%. So where does the rest come from?

- **Jupiter has a waist.** It turns around in less than 10 hours, and that makes it wider in the middle. A moon close by feels the extra pull of that waist. For Io, that makes Jupiter look **0.063%** heavier. For Callisto, far away, it is only 0.003%.
- **Rounding.** NASA gives the distances in thousands of kilometers, with one decimal. So 421.8 could be 50 km more or less, and that is up to 0.04% in the mass.

And Callisto? It goes around Jupiter *and* the three other moons. Together, those three are 0.015% of Jupiter, and Callisto weighs them too. That is most of its 0.02%.

Ganymede is wider than Mercury, but less than half as heavy. It's made of rock and ice, about half and half.

</details>

## How sure is this?

- **From real sources:** the distances, times and masses of the four moons, the masses of Jupiter, the Sun, the Earth, the Moon and Mars, the orbits in the extra challenges, the constant G, and the history of Galileo, Kepler and Rømer.
- **Our choice:** what you "measured" in step 4: 42 hours for one round, 424.5 hours for ten, and a distance 5% too large.
- **Left out:** the mass of the moon itself (that is step 5). Your formula also forgets the waist of Jupiter. We calculated its pull with 1.5 × J₂ × (R ÷ r)². R is the radius of Jupiter at its equator, 71,492 km, and J₂ = 0.014736 tells how flattened it is. The moons pull at each other as well, and that changes the orbits a little. The orbits are not exactly circles either. That doesn't matter much: Kepler's law also works for an ellipse, if you take the average of its shortest and longest distance.

One more thing. The fact sheet of NASA also gives *G × M* for Jupiter: 126.687 × 10⁶ km³/s². Astronomers measure that from the orbits of moons and spacecraft, very precisely. The mass in kg is that number divided by G, and nobody knows G better than to 0.002%. So the mass of Jupiter is never better known than G itself.

## Extra challenges

- **Weigh the Sun.** The Earth goes around the Sun once in 365.256 days. Its distance is in `SolarSystem.EARTH.orbitRadius()`. How heavy is the Sun? Compare it with `SolarSystem.SUN.mass()`.
- **Weigh the Earth.** The Moon goes around the Earth in 27.3217 days, at `SolarSystem.MOON.orbitRadius()`. How heavy is the Earth? Why is the answer worse than for Jupiter?
- **Weigh Mars.** Mars has two tiny moons. Phobos goes around it in 0.31891 days, at 9378 km from the center of Mars. How heavy is Mars?
- **A straight line.** Draw a new chart: the distance of each moon to the third power against its time squared. Use plain numbers: the distance in millions of kilometers, and the time in days. What do you see? In [Throw a ball around the Earth](../../level-3/6_throw_a_ball_around_the_earth/throw_a_ball_around_the_earth.md), you will find the same law in a simulation of your own.

<details>
<summary>Some answers</summary>

- **Weigh the Sun:** 1.98842 × 10³⁰ kg. NASA says 1.9884 × 10³⁰ kg, so it's almost exactly the same. The Sun is 333,000 times as heavy as the Earth.
- **Weigh the Earth:** 6.029 × 10²⁴ kg, 1.0% more than the real Earth. The Moon is not light enough! It is 1.2% of the Earth, and the formula weighs the Earth and the Moon together. It isn't exactly 1.2%, because the Sun pulls at the Moon too, and that changes its orbit a bit.
- **Weigh Mars:** 0.6426 × 10²⁴ kg. That is only 0.1% more than NASA says.
- **A straight line:** the four dots are on a straight line through 0. For every moon, *time² ÷ distance³* is 41.7 days² per (million km)³. That is Kepler's third law. A heavier planet would give a flatter line.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The four moons:** the [Jovian Satellite Fact Sheet](https://nssdc.gsfc.nasa.gov/planetary/factsheet/joviansatfact.html) of NASA.
- **Jupiter, the Sun, the Earth, the Moon, Mars and Phobos:** the fact sheets of NASA for [Jupiter](https://nssdc.gsfc.nasa.gov/planetary/factsheet/jupiterfact.html), [the Sun](https://nssdc.gsfc.nasa.gov/planetary/factsheet/sunfact.html), [the Earth](https://nssdc.gsfc.nasa.gov/planetary/factsheet/earthfact.html), [the Moon](https://nssdc.gsfc.nasa.gov/planetary/factsheet/moonfact.html), [Mars](https://nssdc.gsfc.nasa.gov/planetary/factsheet/marsfact.html) and [Mercury](https://nssdc.gsfc.nasa.gov/planetary/factsheet/mercuryfact.html). Most of them are in [`SolarSystem`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/SolarSystem.java).
- **The waist of Jupiter:** its J₂, its radius and its day of 9.9 hours are in the same fact sheet of Jupiter. The formula comes from the [geopotential model](https://en.wikipedia.org/wiki/Geopotential_model) on Wikipedia.
- **The constant G:** [Newtonian constant of gravitation](https://physics.nist.gov/cgi-bin/cuu/Value?bg) of NIST.
- **Galileo and the moons:** [Galilean moons](https://en.wikipedia.org/wiki/Galilean_moons) and [Ganymede](https://en.wikipedia.org/wiki/Ganymede_(moon)) on Wikipedia.
- **Kepler and Newton:** [Kepler's laws of planetary motion](https://en.wikipedia.org/wiki/Kepler%27s_laws_of_planetary_motion) on Wikipedia.
- **Rømer and the shadow of Jupiter:** [Rømer's determination of the speed of light](https://en.wikipedia.org/wiki/R%C3%B8mer%27s_determination_of_the_speed_of_light) on Wikipedia.

**Next:** [Where was the earthquake?](../15_where_was_the_earthquake/where_was_the_earthquake.md)
