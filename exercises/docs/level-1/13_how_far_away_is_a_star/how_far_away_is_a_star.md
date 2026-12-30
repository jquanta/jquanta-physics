# How far away is a star?

**Nobody has ever been to a star. So how do we know how far away it is? With the same trick as your thumb.**

![On the left, your thumb seems to jump against the wall when you look with one eye and then with the other. On the right, a star seems to jump against stars that are much further away, when you look from the Earth in January and in July](parallax.svg)

Hold up your thumb, with your arm stretched. Close your left eye, and then your right eye. Your thumb jumps! It doesn't move, of course. Your eyes see it from two places, 6 centimeters apart, and so in front of a different part of the wall.

The closer your thumb is, the bigger the jump. So if you measure the jump, you know how far away your thumb is. In 1838, the astronomer Friedrich Bessel was one of the first to measure the distance to a star in this way. His "eyes" were the Earth in two seasons. In this exercise you do the same, with the real measurements of a space telescope.

- **Level:** 1, from about 13 years old
- **Physics:** parallax, and how astronomers measure the distance to a star
- **Java:** your own methods, a `record`, a list, a `while` loop and a chart
- **You get:** an empty file

**Guess first:** the Sun is 150 million kilometers away. How much further away is the nearest star? 10 times? 1000 times? 100,000 times?

## The physics: a jump is a piece of a circle

Your thumb jumps by an *angle*: the angle between the two lines from your eyes to your thumb. That angle is called the **parallax**.

Now imagine a giant circle, with your thumb in the middle and your eyes on the edge. Your eyes are only a small piece of that circle. And the jump is the same small piece of the whole circle of 360 degrees:

**jump ÷ 360° = eye distance ÷ (2 × π × distance)**

The edge of a circle is 2 × π × its radius, and here the radius is the distance to your thumb. So if you know the jump and your eye distance, you can work out the distance.

The piece between your eyes is a straight line, not a curved piece of the circle. But for a small angle, that makes almost no difference.

Astronomers measure very small angles. They cut a degree into 60 *arcminutes*, and an arcminute into 60 *arcseconds*. So an arcsecond is a 3600th of a degree. In Java, an angle is an `Angle`, and `Angle.Unit.deg` and `Angle.Unit.arcsec` are degrees and arcseconds.

## Step 1: your thumb

Stand 5 meters away from a wall, and hold up your thumb. Close your right eye, and ask a friend to put a sticky note on the wall, just behind your thumb. Then close your left eye, and put a second note there. The notes are **44 centimeters** apart.

1. Seen from your eyes, at which angle is a piece of 44 centimeters, 5 meters away?
2. Your eyes are **6 centimeters** apart. How far away is your thumb?

Work in `exercises/src/main/java/jquanta/physics/exercises/level1/HowFarAwayIsAStar.java`. Make two methods: one that gives the angle of a piece, and one that gives the distance from a jump and the distance between your eyes.

<details>
<summary>Hint: from a piece to an angle</summary>

The wall is a small piece of a circle around you, with a radius of 5 meters.

```java
Angle fullCircle = new Angle(360, Angle.Unit.deg);
Length wall = new Length(500, Length.Unit.cm);
Length circle = wall.scaleBy(2 * Math.PI);
```

Which part of the circle are the 44 centimeters? Divide one length by the other, and `.si` gives you the number. The angle is the same part of `fullCircle`.

</details>

<details>
<summary>Hint: from a jump to a distance</summary>

Do it the other way around. Which part of the full circle is the jump? The eye distance is the same part of a big circle. How big is that whole circle, and what is its radius?

</details>

<details>
<summary>The answer</summary>

1. 5.04 degrees.
2. 68 centimeters.

Now measure from your eyes to your thumb, with a tape measure. It's 60 centimeters. So your program is 8 centimeters off! Step 2 is about why.

</details>

**Do it yourself.** Measure your own eye distance with a ruler, in front of a mirror: from the middle of one eye to the middle of the other. Then do the sticky notes, and put your own numbers in your program. Does it give the length of your arm?

## Step 2: the wall is too close

Look at the drawing again. The two lines from your eyes cross at your thumb. At your eyes, they are 6 centimeters apart. On the wall, they are 44 centimeters apart, the other way around. So from your eyes to the wall, the lines turn by **44 + 6 = 50 centimeters** on 5 meters, not 44.

1. Use 50 centimeters in your method of step 1. How far away is your thumb now?
2. The library knows a more precise formula: `Parallax.distance(jump, eyes)`. What does it give?
3. Put the wall at 2 meters, and at 10 meters. Your thumb stays at 60 centimeters. How far away does step 1 put your thumb now, if you forget the 6 centimeters again?
4. How far away does the wall have to be, so that step 1 is less than 1 centimeter off? Let your program try it, one meter at a time.

<details>
<summary>Hint: the jump on another wall</summary>

Behind your thumb, the two lines spread apart just as fast as they came together in front of it: 6 centimeters in every 60 centimeters. So on a wall at 5 meters, 4.4 meters behind your thumb, they are 44 centimeters apart. Check it!

Make a method that gets the distance to the wall, and gives back how far your thumb jumps on it. Then use your methods of step 1.

</details>

<details>
<summary>Hint: one meter at a time</summary>

Start with a wall at 1 meter. Is step 1 still 1 centimeter off, or more? Then move the wall 1 meter further away, and ask again. That's a `while`.

`first.subtract(second)` gives the difference, and `first.lt(second)` is true if the first one is *less than* the second.

</details>

<details>
<summary>The answer</summary>

1. **60.0 centimeters.** That's your arm!
2. 59.95 centimeters. Your circle trick is only half a millimeter off.
3. With the wall at 2 meters, your thumb would be 86 centimeters away, and with the wall at 10 meters, 64 centimeters.
4. **37 meters.** The further away the background is, the less it matters.

</details>

That's why astronomers measure the jump of a star against other stars that are much, much further away. Then the background is so far away that the mistake of step 1 is too small to see.

## Step 3: the Earth as your eyes

Your eyes are 6 centimeters apart. That's far too little for a star. But in half a year, the Earth goes from one side of the Sun to the other side. In January and in July, it is 2 *astronomical units* apart: twice the distance between the Earth and the Sun. That's 300 million kilometers!

The European space telescope **Gaia** measured the nearest star, **Proxima Centauri**. In half a year, it jumps **1.536 arcseconds**.

How far away is Proxima Centauri? Give it in astronomical units, in kilometers and in light-years. A light-year is the distance that light travels in a year.

<details>
<summary>Hint</summary>

Your method of step 1 works for a star as well. Only the numbers are different:

```java
Length acrossTheOrbit = new Length(2, Length.Unit.AU);
Angle jump = new Angle(1.536133, Angle.Unit.arcsec);
```

`Length.Unit.km` and `Length.Unit.ly` are kilometers and light-years. For example, `distance.format(Length.Unit.ly)` gives the distance in light-years.

</details>

<details>
<summary>The answer</summary>

- 268,551 astronomical units. So Proxima Centauri is almost **270,000 times as far away as the Sun**. Did you guess that much?
- 40 trillion kilometers: a 4 with 13 zeros.
- **4.25 light-years.** The light of Proxima Centauri takes 4.25 years to get here. You see the star as it was more than 4 years ago.

That is 2 astronomical units, seen from 268,551 astronomical units away: like a coin of 2 centimeters, 2.7 kilometers away. And still, Gaia could see it.

</details>

Later, in level 3, you fly to Proxima Centauri yourself: [Journey to a star](../../level-3/3_journey_to_a_star/journey_to_a_star.md).

## Step 4: the parsec, and more stars

Astronomers don't use the whole jump. They use half of it: the jump that you would see between the Earth and the Sun. So the **parallax** of Proxima Centauri is 0.768 arcseconds. Half the jump, half the baseline: the distance is the same.

A star with a parallax of 1 arcsecond is 1 **parsec** away. The name says it: *par*allax of one arc*sec*ond. And this gives an easy rule: a star with a parallax of a half arcsecond is 2 parsecs away, and with a tenth, 10 parsecs. Twice as small is twice as far.

`Parallax.starDistance(parallax)` from the library gives the distance to a star from its parallax. Use it for these stars. How far away are they, in parsecs and in light-years? Make a `record` with the name of a star and its parallax, and put them in a list.

| Star | Parallax | Measured by |
|---|---|---|
| Proxima Centauri, the nearest star | 768.0665 milliarcseconds | Gaia |
| Barnard's Star, the nearest star in the northern half of the sky. You need a telescope to see it | 546.9759 milliarcseconds | Gaia |
| Sirius, the brightest star at night | 379.21 milliarcseconds | Hipparcos |
| Vega, the brightest star of the Summer Triangle | 130.23 milliarcseconds | Hipparcos |

A milliarcsecond is a thousandth of an arcsecond. That's how the catalogues of the stars give the parallax. Hipparcos was the space telescope before Gaia.

<details>
<summary>Hint</summary>

```java
record Star(String name, Angle parallax) {
}

Star proxima = new Star("Proxima Centauri",
        new Angle(768.0665 / 1000, Angle.Unit.arcsec));
Length distance = Parallax.starDistance(proxima.parallax());
```

`Length.Unit.pc` is a parsec. `distance.getInUnit(Length.Unit.pc)` gives you the number of parsecs as a `double`.

</details>

<details>
<summary>The answer</summary>

| Star | Parsecs | Light-years |
|---|---|---|
| Proxima Centauri | 1.302 | 4.25 |
| Barnard's Star | 1.828 | 5.96 |
| Sirius | 2.637 | 8.60 |
| Vega | 7.679 | 25.04 |

One parsec is 3.26 light-years, or 206,265 astronomical units. Check it: 1 ÷ 0.768 is 1.302 parsecs. The easy rule works.

</details>

## Step 5: a chart

Draw a [chart](../../drawing_a_chart.md) of the distance to a star against its parallax, from 0.05 to 1 arcsecond. Put the four stars of step 4 in it as well, each as a dot.

What happens to the distance when the parallax gets very small? And how far away is a star with a parallax of 0.01 arcseconds?

<details>
<summary>Hint</summary>

```java
chart.setXAxis("Parallax", Angle.Unit.arcsec);
chart.setYAxis("Distance", Length.Unit.ly);
```

A line with only one point is drawn as a dot. So give every star its own name.

</details>

<details>
<summary>What the chart should look like</summary>

![A line that goes down steeply from 65 light-years at 0.05 arcseconds to 3.26 light-years at 1 arcsecond. The dots of Vega, Sirius, Barnard's Star and Proxima Centauri are on the line](stars_chart.png)

The sign " on the axis means arcseconds.

</details>

<details>
<summary>The answer</summary>

On the right, the line is almost flat. On the left, it shoots up: a small mistake in the parallax is a big mistake in the distance.

A parallax of 0.01 arcseconds is 326 light-years. That's still a star in our neighborhood. Most stars of the Milky Way are much further away, and their jump is tiny. Still, Gaia measured almost 1.5 billion parallaxes.

</details>

## How sure is this?

- **From real sources:** the parallaxes of all stars, the astronomical unit, the light-year and the parsec, the eye distance of grown-ups, and the distance to the center of the Milky Way.
- **Our choice:** the 6 centimeters between your eyes (grown-ups have a bit more), your arm of 60 centimeters, the wall at 5 meters, and the 1 centimeter of step 2. We worked out the 44 centimeters on the wall from those numbers. The small rounding of the jump of Proxima Centauri to 1.536 arcseconds in the text is ours too; the program uses all digits.
- **Left out:**
  - Every measurement has a margin. For Proxima Centauri, Gaia is sure to 0.05 milliarcseconds, so the distance is very precise. In December 2026, Gaia gave a new number for this star, and it is about five times as sure. The distance stays 4.25 light-years. For Sirius, Hipparcos is sure to 1.6 milliarcseconds: about 0.04 light-years.
  - The stars also move. Barnard's Star moves more than 10 arcseconds a year across the sky: much more than its parallax. Astronomers measure a star many times, for years, and then take the two movements apart.
  - The jump of a star is really a small circle or oval in the sky, during the whole year. We only used January and July.

## Extra challenges

- **The North Star:** for Polaris, astronomers don't agree. Hipparcos measured a parallax of 7.54 milliarcseconds. In 2013, a group of astronomers led by David Turner said it should be 10.10 milliarcseconds. How far away is Polaris, according to both?
- **Gaia or Hipparcos:** Hipparcos also measured Proxima Centauri: 771.64 milliarcseconds. How many light-years is that? And how big is the difference with Gaia, in astronomical units?
- **The center of the Milky Way** is 26,000 light-years away. What parallax would it have? `Parallax.starParallax(distance)` knows.

<details>
<summary>Some answers</summary>

- **The North Star:** 433 light-years with Hipparcos, and 323 light-years according to Turner. That's a difference of more than 100 light-years! The third catalogue of Gaia has no parallax for Polaris itself. But it does have one for Polaris B, a small star that turns around Polaris: 7.287 milliarcseconds. That's 448 light-years, so Hipparcos was close.
- **Gaia or Hipparcos:** 4.23 light-years, so only 0.02 light-years less. But that's still 1244 astronomical units: more than 1000 times the distance to the Sun. It's only half a percent.
- **The center of the Milky Way:** 0.000125 arcseconds, or 0.125 milliarcseconds. That's 6000 times as small as the parallax of Proxima Centauri.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **Proxima Centauri and Barnard's Star:** Gaia Data Release 3 of the European Space Agency, from the [Gaia archive](https://gea.esac.esa.int/archive/). About the catalogue: [Gaia DR3](https://www.cosmos.esa.int/web/gaia/dr3), and the paper [Gaia Data Release 3: Summary of the content and survey properties](https://ui.adsabs.harvard.edu/abs/2023A%26A...674A...1G/abstract) by the Gaia Collaboration (2023). Wikipedia gives the same distances: [Proxima Centauri](https://en.wikipedia.org/wiki/Proxima_Centauri), 4.2465 light-years, and [Barnard's Star](https://en.wikipedia.org/wiki/Barnard%27s_Star), 5.9629 light-years.
- **The new number for Proxima Centauri:** 768.024 milliarcseconds, sure to 0.010, from Gaia Data Release 4 of December 2026, in the same [Gaia archive](https://gea.esac.esa.int/archive/). The program still uses Data Release 3.
- **Sirius, Vega, Polaris, Proxima Centauri by Hipparcos, and how fast Barnard's Star moves:** the new reduction of the Hipparcos data, [Validation of the new Hipparcos reduction](https://ui.adsabs.harvard.edu/abs/2007A%26A...474..653V/abstract) by Floor van Leeuwen (2007), also in the [Gaia archive](https://gea.esac.esa.int/archive/) and on [Hipparcos](https://www.cosmos.esa.int/web/hipparcos) of the ESA. [Vega](https://en.wikipedia.org/wiki/Vega) on Wikipedia gives 25.04 light-years as well. For [Sirius](https://en.wikipedia.org/wiki/Sirius), Wikipedia uses another measurement, 378.9 milliarcseconds: 8.61 light-years.
- **Polaris, and Turner's 10.10 milliarcseconds:** [Polaris](https://en.wikipedia.org/wiki/Polaris) on Wikipedia. Polaris B is in Gaia DR3, in the [Gaia archive](https://gea.esac.esa.int/archive/). Wikipedia gives 446.5 light-years for it, because it uses a small correction to the Gaia numbers.
- **The astronomical unit, the light-year and the parsec:** [Astronomical unit](https://en.wikipedia.org/wiki/Astronomical_unit) (exactly 149,597,870,700 meters, since 2012), [Light-year](https://en.wikipedia.org/wiki/Light-year) and [Parsec](https://en.wikipedia.org/wiki/Parsec) on Wikipedia, with the decisions of the International Astronomical Union. DJUnits uses the same numbers.
- **Bessel in 1838, and how Hipparcos and Gaia measure:** [Stellar parallax](https://en.wikipedia.org/wiki/Stellar_parallax) on Wikipedia. Almost 1.5 billion parallaxes: [Gaia DR3](https://www.cosmos.esa.int/web/gaia/dr3). Vega and the Summer Triangle: [Vega](https://en.wikipedia.org/wiki/Vega). Barnard's Star in the northern half of the sky: [Barnard's Star](https://en.wikipedia.org/wiki/Barnard%27s_Star).
- **The eye distance of grown-ups:** 61.7 millimeters for women and 64.0 for men on average, from a large measurement of American soldiers in 2012, on [Pupillary distance](https://en.wikipedia.org/wiki/Pupillary_distance) on Wikipedia.
- **The center of the Milky Way:** about 26,000 light-years, on [Galactic Center](https://en.wikipedia.org/wiki/Galactic_Center) on Wikipedia.

**Next:** [How far can you see a wind turbine at sea?](../14_how_far_can_you_see_a_wind_turbine/how_far_can_you_see_a_wind_turbine.md)
