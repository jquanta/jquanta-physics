# How do you find an invisible planet?

**This planet is too small, too dark and too far away to see. Still, you can find it, and even measure it. You only need the light of its star.**

![A planet moves in front of a star, and the light of the star gets a little weaker](planet.svg)

The star HD 209458 is about 157 light-years away. Through a telescope, it is one dot of light. A planet next to it would disappear in that light, like a fly next to a car headlight.

But sometimes, the fly passes *in front of* the headlight. Then you get a tiny bit less light. In 1999, astronomers saw that happen with this star, for the first time ever. Today, we know thousands of planets that were found in this way.

In this exercise, you find the planet yourself, in the real measurements of a space telescope.

- **Level:** 1, from about 13 years old
- **Physics:** light and shadow, orbits, and finding something small in many measurements
- **Java:** your own methods, a `record`, a list, reading a file, and a chart
- **You get:** an empty file, and [3,758 real measurements](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/resources/exoplanet/hd-209458.csv) of the space telescope TESS

**Guess first:** if Jupiter moves in front of the Sun, how much of the sunlight disappears? A tenth, a hundredth or a thousandth?

## Step 1: how much light does a planet take?

From far away, a star is a bright round disc. A planet in front of it is a small dark disc. So the part of the light that disappears is:

**area of the planet's disc ÷ area of the star's disc**

The area of a disc is π × radius × radius.

Which part of the sunlight does Jupiter take away? And the Earth?

Work in `exercises/src/main/java/jquanta/physics/exercises/level1/HowDoYouFindAnInvisiblePlanet.java`. Make a method that gets the radius of a planet and the radius of a star, and gives back that part.

<details>
<summary>Hint</summary>

[`SolarSystem`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/SolarSystem.java) knows the radius of the planets and of the Sun:

```java
Length jupiter = SolarSystem.JUPITER.radius();
Length sun = SolarSystem.SUN.radius();
```

A length times a length is an `Area`. Java knows that:

```java
Area square = jupiter.multiply(jupiter);
```

If you divide an area by an area, you get a number without a unit. With `.si`, you can print it.

</details>

<details>
<summary>The answer</summary>

- Jupiter takes away **1.01%**, a hundredth.
- The Earth takes away **0.0084%**, less than a ten-thousandth.

The Sun is about 10 times as wide as Jupiter. So its disc is about 10 × 10 = 100 times as large.

</details>

## Step 2: look at the star

TESS is a space telescope of NASA that looks at the same stars for weeks. In September 2022, it looked at HD 209458. The file `hd-209458.csv`, in the folder `exercises/src/main/resources/exoplanet`, has what it saw:

```text
0.2668,1.000002
0.2737,1.000192
```

The first number is the time in days. The second number is the brightness: 1 is normal, and 0.99 is 1% less. Lines that start with `#` are explanation.

Read the file, and draw a [chart](../../drawing_a_chart.md) of the time and the brightness. What do you see?

<details>
<summary>Hint: a record</summary>

```java
record Measurement(Duration time, double brightness) {
}
```

</details>

<details>
<summary>Hint: reading the file</summary>

Reading a file is new, so here it is. It gives you a list of measurements:

```java
static List<Measurement> read() throws IOException {
    List<Measurement> measurements = new ArrayList<>();
    try (InputStream file = HowDoYouFindAnInvisiblePlanet.class
            .getResourceAsStream("/exoplanet/hd-209458.csv")) {
        String text = new String(file.readAllBytes());
        for (String line : text.lines().toList()) {
            if (!line.startsWith("#")) {
                String[] parts = line.split(",");
                double days = Double.parseDouble(parts[0]);
                double brightness = Double.parseDouble(parts[1]);
                measurements.add(new Measurement(
                        new Duration(days, Duration.Unit.day),
                        brightness));
            }
        }
    }
    return measurements;
}
```

Your `main` needs `throws IOException` as well.

</details>

<details>
<summary>Hint: you see only a flat line?</summary>

The chart begins at 0, so 1 and 0.984 look almost the same. Don't draw the brightness, but the difference with normal, in percent: `100 * (brightness - 1)`.

</details>

<details>
<summary>What the chart should look like</summary>

![The line stays at 0% for days, and falls to -1.6% eight times, always after the same time](brightness_chart.png)

Eight times, the star gets 1.6% weaker. And it happens like clockwork. A spot on the star wouldn't do that. Something goes around it.

</details>

## Step 3: how long is a year there?

Every time the planet has gone around its star once, there is a dip. So the time between two dips is a year on that planet.

Let your program find the middle of every dip. How long is a year?

<details>
<summary>Hint: when is it a dip?</summary>

Say that it is dark when the brightness is below 0.993. Go through the list, and remember the first and the last dark moment. When the next dark moment is more than a day later, a new dip has begun.

The middle is halfway between the first and the last dark moment of a dip.

</details>

<details>
<summary>Hint: more precise</summary>

Don't use two dips next to each other. Use the first one and the last one. With eight dips, how many years are between them? Not eight!

</details>

<details>
<summary>The answer</summary>

The dips are after 1.78, 5.30, 8.83, 12.36, 15.88, 19.41, 22.93 and 26.46 days.

Between the first and the last one, there are seven years. So a year takes **3.525 days**. If you lived there, it would be your birthday twice a week.

Astronomers have measured it for more than 20 years. They say 3.52475 days.

</details>

## Step 4: how large is the planet?

In step 1, you went from the size to the dip. Now go back, from the dip to the size:

**radius of the planet = radius of the star × √(depth of the dip)**

1. How deep are the dips? Take the average of all measurements from half an hour before the middle of a dip until half an hour after it.
2. The radius of this star is 1.16 times that of the Sun. How large is the planet? Compare it with Jupiter.

<details>
<summary>Hint</summary>

`Math.sqrt` calculates a square root. `length.scaleBy(number)` makes a length that many times as large.

</details>

<details>
<summary>The answer</summary>

1. 1.59%.
2. About 101,600 km, or **1.45 times Jupiter**. You just measured a planet that nobody can see.

Astronomers say 1.36 to 1.39 times Jupiter, a few percent less. The disc of a star is brighter in the middle than at its edge. So a planet in front of the middle takes away a little more light than our formula thinks.

</details>

## Step 5: how hot is it there?

A planet close to its star goes around quickly, and a planet far away slowly. So the length of the year tells you how far away it is. That is Kepler's third law, and `Gravitation.orbitRadius(mass, period)` knows it.

The star is 1.07 times as heavy as the Sun. How far away is the planet? Compare it with Mercury, the planet closest to the Sun.

<details>
<summary>The answer</summary>

**6.94 million km.** That is 8 times as close as Mercury is to the Sun.

So it must be terribly hot. Astronomers measured more than 1,200 °C on the side of the star. A planet as large as Jupiter, and hot enough to melt copper: they call it a *hot Jupiter*. Before 1995, hardly anybody expected such planets.

</details>

## Step 6: could you find the Earth?

Now imagine an astronomer on another star, who looks at our Sun with TESS.

1. The dip of the Earth is 0.0084%. How far off is one measurement of TESS, on average, when there is no planet in front of the star?
2. The Earth must pass exactly in front of the Sun. For most stars, it passes a bit above or below it. The chance is *radius of the star ÷ distance of the planet*. How large is it for the Earth? And for your planet?

<details>
<summary>The answer</summary>

1. 0.018%. That is twice as much as the whole dip of the Earth. In one measurement of 10 minutes, you wouldn't notice it. You need many measurements, and a very quiet star.
2. For the Earth, 1 in 215. For your planet, 1 in 9.

And the Earth makes only one dip a year. So for 1 Earth, astronomers must watch hundreds of stars, for years, without looking away. The space telescope Kepler did that: it watched more than 100,000 stars at the same time.

</details>

## How sure is this?

- **Real numbers:** all measurements. We only took the average of every 10 minutes, and left out moments that TESS itself marked as bad.
- **From others:** the size and the mass of the star. If the star is 5% larger, your planet is 5% larger as well.
- **Left out:** the darker edge of the star. That is why your planet is a few percent too large.
- **Not proven yet:** a dip alone doesn't prove that it is a planet. A small, dim star can make the same dip. So astronomers also measure how much the star wobbles. This one was checked in that way: it is a planet.

## Extra challenges

- **All dips on top of each other.** Draw the eight dips in one chart, from 4 hours before the middle until 4 hours after. How long does it take the planet to pass?
- **A small star helps.** Proxima Centauri has only 0.154 times the radius of the Sun. How deep would the dip of the Earth be there?
- **Find your own planet.** On [Planet Hunters TESS](https://www.zooniverse.org/projects/nora-dot-eisner/planet-hunters-tess), everybody can look for dips in new measurements. Volunteers have really found planets there.

<details>
<summary>Some answers</summary>

- **All dips on top of each other:** about 3 hours. All eight look the same. Do you see that the bottom is round, and not flat? That is because the disc of the star is brighter in the middle.

  ![Eight dips on top of each other look like one: three hours wide, with a round bottom at -1.6%](dips_chart.png)

- **A small star helps:** 0.35%, 42 times as deep as in front of the Sun. That is why astronomers like small stars.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The measurements:** the space telescope [TESS](https://archive.stsci.edu/missions-and-data/tess) of NASA, sector 56, from the Mikulski Archive for Space Telescopes (MAST). The star is TIC 420814525 there.
- **The star, and the year of 3.52475 days:** the [NASA Exoplanet Archive](https://exoplanetarchive.ipac.caltech.edu/overview/HD%20209458).
- **The first planet that was seen in this way, its distance and its temperature:** [HD 209458 b](https://en.wikipedia.org/wiki/HD_209458_b) on Wikipedia.
- **The chance to see a planet, and Kepler:** [Methods of detecting exoplanets](https://en.wikipedia.org/wiki/Methods_of_detecting_exoplanets) on Wikipedia.
- **Proxima Centauri:** [Proxima Centauri](https://en.wikipedia.org/wiki/Proxima_Centauri) on Wikipedia.

**Next:** [How warm should the Earth be?](../17_how_warm_should_the_earth_be/how_warm_should_the_earth_be.md)
