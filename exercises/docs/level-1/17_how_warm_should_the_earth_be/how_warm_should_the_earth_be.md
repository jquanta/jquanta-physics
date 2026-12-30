# How warm should the Earth be?

**The Sun warms the Earth, all day long. So why doesn't it get hotter and hotter? And how warm should it be?**

![The Sun sends 240 watts to every square meter of the Earth. Red arrows show that the Earth sends heat back into space](in_and_out.svg)

Put a pan of water on a very small flame. The water gets warmer, but after a while it stops: then as much heat leaves the pan as the flame puts in. The Earth is like that pan, and the Sun is the flame.

In this exercise, you find out where the Earth stops getting warmer. Your program will give you an answer that can't be right. And that is the best part, because then you find out what you forgot.

- **Level:** 1, from about 13 years old
- **Physics:** heat that everything radiates, and a balance
- **Java:** your own method, a `for` loop, a `while` loop, and a chart
- **You get:** an empty file

**Guess first:** if the Sun was the only thing that counts, how warm would the Earth be on average? 30 degrees, 0 degrees, or 30 degrees below zero?

## The physics: everything glows

Sit close to a wall that has been in the sun all day. You feel its heat, without touching it. Everything radiates heat: a wall, the ground, and you too. You can't see that light, but a heat camera can.

The warmer something is, the more it radiates. The library knows how much: `Heat.radiatedPower`.

## Step 1: you and the wall

How much heat does 1 square meter of warm skin, of 34 °C, radiate? And 1 square meter of a wall of 20 °C?

Work in `exercises/src/main/java/jquanta/physics/exercises/level1/HowWarmShouldTheEarthBe.java`. Write a method `radiated`, that gets a temperature in degrees and gives back a `Power`.

<details>
<summary>Hint</summary>

```java
static Power radiated(double degrees) {
    Area area = new Area(1, Area.Unit.m2);
    Temperature temperature = new Temperature(
            degrees, Temperature.Unit.degC);
    return Heat.radiatedPower(area, temperature, 1);
}
```

The `1` means that it radiates as well as possible. Skin, walls and ground come close to that.

</details>

<details>
<summary>The answer</summary>

The skin **505 watts**, and the wall **419 watts**. So the cold wall doesn't do nothing: it gives you most of your heat back. Outside on a clear night, the sky gives you much less back, and you feel it.

</details>

## Step 2: in and out

The Earth gets heat from the Sun. On average, over day and night and over the whole Earth, that is **240 watts** for every square meter. The rest of the light is reflected, mostly by clouds and ice.

And the Earth radiates heat into space. What happens at different temperatures?

- **More in than out:** the Earth gets warmer.
- **More out than in:** the Earth gets colder.

Go from -50 to 50 °C, in steps of 10. For each temperature, print how much 1 square meter radiates, and if the Earth gets warmer or colder.

<details>
<summary>Hint</summary>

```java
for (int degrees = -50; degrees <= 50; degrees += 10) {
    // Is radiated(degrees).si less than 240, or more?
}
```

</details>

<details>
<summary>The answer</summary>

| Temperature | Goes out | So the Earth gets |
|---|---|---|
| -50 °C | 141 W | warmer |
| -30 °C | 198 W | warmer |
| -20 °C | 233 W | warmer |
| -10 °C | 272 W | colder |
| 0 °C | 316 W | colder |
| 20 °C | 419 W | colder |
| 50 °C | 618 W | colder |

A cold Earth warms up, and a hot Earth cools down. So the temperature always goes to the same place, somewhere between -20 and -10. That is why the Earth doesn't get hotter and hotter.

</details>

Draw it in a [chart](../../drawing_a_chart.md): one line for what the ground radiates, and one for the 240 watts of the Sun. Where do they cross?

<details>
<summary>What the chart should look like</summary>

![One line climbs from 141 watts at 50 degrees below zero to 618 watts at 50 degrees. It crosses the flat line of 240 watts a bit below zero](balance_chart.png)

</details>

## Step 3: find the degree

Let your program find the balance. Start at -200 °C, and go one degree up as long as less goes out than comes in.

<details>
<summary>Hint</summary>

```java
int degrees = -200;
while (radiated(degrees).si < 240) {
    degrees++;
}
```

</details>

<details>
<summary>The answer</summary>

**18 degrees below zero.** All seas would be ice!

</details>

Look outside. The real Earth is **15 °C** on average. So your program is 33 degrees wrong, and there is no bug in it. How much does the ground radiate at 15 °C, and how much of that reaches space?

<details>
<summary>What did we forget?</summary>

At 15 °C, the ground radiates **391 watts**. But only 240 can leave, or the Earth would cool down. Something holds back the other 151 watts.

It's the **air**. Water vapor, carbon dioxide and some other gases let the light of the Sun in, but they catch a large part of the heat on its way out. Like a blanket, they keep us warm. This is the *greenhouse effect*, and without it, there would be nobody here to ask questions.

</details>

## How sure is this?

- **Measured:** the 240 watts, and the 15 °C. Satellites and thermometers tell us.
- **Our choice:** one temperature for the whole Earth. The real one has hot deserts and cold poles, day and night.
- **Left out:** the air, and that was the lesson. Also, a frozen Earth would be white, and reflect much more light. Then it would be even colder.

## Extra challenges

- **A stronger Sun.** Suppose that the Earth gets 10% more. How much warmer does it get?
- **Mars** gets 110 watts for every square meter. How cold does your program say it is? NASA measured -59 °C. What does that tell you about the air of Mars?

<details>
<summary>Some answers</summary>

- **A stronger Sun:** -11 °C, if you go up in whole degrees. More precisely, the Earth goes from -18.1 to -11.9 °C. So 10% more gives only about 6 degrees more.
- **Mars:** -63 °C, nearly right! Mars has hardly any air, so there is hardly any blanket to forget.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The 240 watts and the 15 °C:** [Climate and Earth's Energy Budget](https://science.nasa.gov/earth/earth-observatory/climate-and-earths-energy-budget/) of NASA. It rounds the cold Earth to -20 °C.
- **Mars:** the [fact sheet](https://nssdc.gsfc.nasa.gov/planetary/factsheet/marsfact.html) of NASA. It gets 586 watts, spread over a ball, and reflects a quarter of that.
- **The skin:** 33.5 to 36.9 °C on your chest and back, from [Skin temperature](https://en.wikipedia.org/wiki/Skin_temperature) on Wikipedia.

## Go on in JQuanta Climate

You know now that the air is a blanket. How thick is it? And what if it changes? In [JQuanta Climate](https://jquanta.dev/climate/), the same balance answers bigger questions:

- [An Earth without air](https://jquanta.dev/climate/exercises/docs/level-3/2_an_earth_without_air/an_earth_without_air.html): build the blanket yourself, and find out if the whole Earth can freeze.
- [The year without a summer](https://jquanta.dev/climate/exercises/docs/level-3/3_the_year_without_a_summer/the_year_without_a_summer.html): a volcano takes away 5 of the 240 watts. The first steps also work from about 13 years old.
- [Why does the Earth get warmer?](https://jquanta.dev/climate/exercises/docs/level-3/1_why_does_the_earth_get_warmer/why_does_the_earth_get_warmer.html): the Sun, volcanoes, smoke or people? Find out who did it.

**Next:** [Why does a cable reel get hot?](../18_why_does_a_cable_reel_get_hot/why_does_a_cable_reel_get_hot.md)
