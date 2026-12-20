# An Earth without air

**How cold would the Earth be without air? And can the whole Earth freeze, while the Sun shines as always?**

![Two Earths next to the same Sun. One is blue, with 15 degrees. The other is white, with 23 degrees below zero](earth.svg)

- **Level:** 3, from about 17 years old
- **Physics:** radiation, balance, and the greenhouse effect
- **Java:** binary search, simulation, and a system with a memory
- **You get:** an empty file. You design the program yourself

Guess first: what is the temperature of an Earth without air, on average?

## The physics: in and out

The Earth gets energy in only one way: light from the Sun. It loses energy in only one way: it radiates heat into space. You can't see that heat, but a heat camera can.

Everything that is warm radiates, and something warmer radiates *much* more. That is the Stefan-Boltzmann law, and `Heat.radiatedPower` knows it.

If more comes in than goes out, the Earth gets warmer, and then it radiates more. That goes on until both are equal. So:

**The temperature of a planet is the temperature at which it loses as much as it gets.**

## Step 1: the light of the Sun

The surface of the Sun is 5772 K. All its light spreads out, over a ball that gets bigger and bigger. When it reaches the Earth, that ball is as big as the whole orbit of the Earth.

How much power falls on 1 square meter in space, at the Earth? The sizes are in `SolarSystem`.

<details>
<summary>The answer</summary>

1361 W. Satellites measure the same. And you only used the size, the distance and the temperature of the Sun!

</details>

## Step 2: no air

Not every square meter gets that much. The Earth catches light like a flat disc, but it's a ball, with 4 times the area. So on average, over day and night, each square meter gets a quarter.

And 29.4% of the light is reflected right away, mostly by clouds and ice.

At which temperature does the Earth radiate as much as it gets? You could turn the formula around, but let your program search.

<details>
<summary>Hint: a fast way to search</summary>

Take a temperature that is certainly too cold, and one that is certainly too hot. Try the middle, and throw away the wrong half. You did this in [A balloon under the sea](../../level-2/8_a_balloon_under_the_sea/a_balloon_under_the_sea.md).

</details>

<details>
<summary>Is your answer 255 degrees?</summary>

Then it's 255 *kelvin*. DJUnits remembers if you made a temperature in kelvin or in Celsius, but `getInUnit` and `format` don't convert from one to the other. So make all your temperatures in degrees Celsius, with `new Temperature(value, Temperature.Unit.degC)`. The library converts them where a formula needs kelvin.

</details>

<details>
<summary>The answer</summary>

**−18 °C.** All water would be frozen. But the real Earth is 15 °C on average. So our program forgets something that makes 33 degrees of difference.

</details>

## Step 3: the neighbors

Calculate the same for Venus and Mars, and compare it with what NASA measured.

| | Reflects | Measured |
|---|---|---|
| Venus | 77% | 464 °C |
| Mars | 25% | −59 °C |

<details>
<summary>The answer</summary>

| | Your program | Measured |
|---|---|---|
| Venus | −47 °C | 464 °C |
| Earth | −18 °C | 15 °C |
| Mars | −63 °C | −59 °C |

For Mars it's nearly right. For Venus it's more than 500 degrees wrong! What is the difference between these planets? Their air. Mars has hardly any. Venus has 90 times as much as the Earth, and it's almost all carbon dioxide.

</details>

## Step 4: a blanket of air

The light of the Sun goes through the air easily. But the heat that the ground radiates doesn't: water vapor, carbon dioxide and other gases in the air catch a part of it. That air gets warm, and radiates heat itself: half of it up, and half of it back down.

So if the air catches a part *b* of the heat, the Earth loses only:

**heat lost = radiated heat × (1 − b ÷ 2)**

How warm does the Earth get with *b* = 0.78? And with a perfect blanket, *b* = 1?

<details>
<summary>The answer</summary>

**15.5 °C**, and 30 °C. This is the *greenhouse effect*. Without it, there would be no life as we know it.

Be honest, though: we chose 0.78 because it gives the right answer. So it's no proof. It shows that the idea *can* explain the difference.

And with this one blanket, Venus never gets hotter than a few degrees below zero. Its air is so thick that it's like many blankets on top of each other.

</details>

## Step 5: the white Earth

Until now, the Earth always reflected 29.4%. But ice is white. A colder Earth has more ice, so it reflects more light, so it gets even colder...

Use this simple rule for how much the Earth reflects:

- **10 °C or warmer:** 29.4%, as today.
- **−15 °C or colder:** everything is ice, and it reflects 60%.
- **In between:** a straight line from one to the other.

Now simulate. Below each square meter of ground there are 50 meters of water, so 50,000 kg, that must warm up or cool down. Take steps of 10 days, for 60 years.

Start with an Earth of 50, 10, 0, −10 and −50 °C. Draw all five in one chart. Where do they end?

<details>
<summary>What the chart should look like</summary>

![Five lines. The ones that start at 50, 10 and 0 degrees all go to 15 degrees. The ones that start at 10 and 50 degrees below zero go to 23 degrees below zero](earth_chart.png)

</details>

<details>
<summary>The answer</summary>

There are **two** Earths, with the same Sun and the same air! If you start at 0 °C or warmer, you end at 15.5 °C. If you start at −10 °C or colder, you end at −23 °C, completely frozen. The Earth *remembers* where it came from.

</details>

## Step 6: freeze and melt

1. Start with the Earth of today, and make the Sun weaker, in steps of 2%. When does the Earth freeze?
2. Start with the frozen Earth, and make the Sun stronger. When does the ice melt?
3. Or leave the Sun as it is, and give the frozen Earth a thicker blanket. What happens?

<details>
<summary>The answer</summary>

1. With a Sun that is about 8% weaker, it suddenly freezes. Just before that, it was still 11 °C!
2. Only with a Sun that is about 14% stronger. So it's not enough to undo what you did. And then it doesn't stop at 15 °C, but jumps to 25.
3. With *b* = 0.95, the ice melts as well, and then it gets more than 25 °C.

A point where a small change has a huge effect is called a *tipping point*.

</details>

Did this ever happen?

<details>
<summary>What scientists think</summary>

Probably yes. There are traces of glaciers of more than 600 million years old, in places that were close to the equator back then. This is called *Snowball Earth*. Scientists still discuss if really everything was frozen.

And how did it melt? Volcanoes kept blowing carbon dioxide into the air. On a frozen Earth, almost nothing takes it out again. So the blanket became thicker and thicker, for millions of years, until the ice melted.

</details>

## How sure is this?

- **Measured:** the size, distance and temperature of the Sun, how much the planets reflect, and their temperatures.
- **Our choice:** the blanket of 0.78 as one thin layer, the rule for ice, 60% for a white Earth, and 50 meters of water. Change them, and the tipping points move. But two Earths remain for many choices. Try it!
- **Left out:** winds, oceans that move, clouds that change, and the difference between the poles and the equator.

So this program is good to understand *how* a climate can work. It can't tell you how warm it will be when you are old. Scientists use far bigger programs for that, but these also start with in and out.

## Extra challenges

- **Many blankets:** put several perfect blankets on top of each other. How many does Venus need?
- **The young Sun** was about 30% weaker than today, but there was already liquid water on Earth. How thick must the blanket have been? Is one enough?
- **The Moon** has no air, and its day lasts four weeks. Simulate one spot on its equator. How hot and how cold does it get?

<details>
<summary>Some answers</summary>

- More than 100. That's not what the air of Venus really looks like, but it shows how thick it is.
- If the Earth reflected as much as today, one perfect blanket would be just enough: it gives 4 °C.
- NASA measured from −178 to 117 °C at the equator of the Moon. It depends a lot on how deep the heat goes into the ground.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/markhm/stevin-physics#for-parents-and-teachers).

## Where the numbers come from

- **The Sun and the planets:** the fact sheets of NASA about the [Sun](https://nssdc.gsfc.nasa.gov/planetary/factsheet/sunfact.html), [Venus](https://nssdc.gsfc.nasa.gov/planetary/factsheet/venusfact.html), [Earth](https://nssdc.gsfc.nasa.gov/planetary/factsheet/earthfact.html) and [Mars](https://nssdc.gsfc.nasa.gov/planetary/factsheet/marsfact.html).
- **The blanket of 0.78:** [Idealized greenhouse model](https://en.wikipedia.org/wiki/Idealized_greenhouse_model) on Wikipedia.
- **The Moon:** the [fact sheet](https://nssdc.gsfc.nasa.gov/planetary/factsheet/moonfact.html) of NASA.
- **The frozen Earth:** [Snowball Earth](https://en.wikipedia.org/wiki/Snowball_Earth) on Wikipedia.

**This was the last exercise.** Now it is your turn: what do *you* want to know? Look through [the library](https://github.com/markhm/stevin-physics#what-is-in-the-library), and make up your own question.
