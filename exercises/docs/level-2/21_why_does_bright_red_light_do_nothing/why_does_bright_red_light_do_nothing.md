# Why does bright red light do nothing?

**Light can knock electrons out of a metal. A weak ultraviolet lamp does it at once. A red lamp that is a thousand times as strong never does it, not even in a year. How can that be?**

![On the left, six waves of red light hit a metal, and all electrons stay inside. On the right, one wave of ultraviolet light hits the same metal, and an electron flies out](lamps.svg)

Around 1900, everybody knew that light is a wave. And a stronger wave must hit harder, like a storm at the beach. But the electrons didn't care how strong the light was. They only cared about its color. In 1905, Albert Einstein, 26 years old and working at a patent office, wrote down why. Robert Millikan, one of the best experimenters in the world, didn't believe it, and set out to test it.

- **Level:** 2, from about 15 years old
- **Physics:** photons, the photoelectric effect, and Planck's constant
- **Java:** `Optional`, an animation, and finding the best line through measurements
- **You get:** six metals, and the measurements of Millikan

**Guess first:** you make a red lamp ten times as bright. What happens to its photons? Do they get ten times as much energy, do you get ten times as many of them, or a bit of both?

## The science: light in packets

Einstein said: light comes in packets, **photons**. The energy of one photon depends only on the color:

**energy = Planck's constant × frequency**

An electron catches one photon, or none. To get out of the metal, it must pay an entrance fee, but then for leaving. That is the **work function** of the metal. What is left is the energy with which the electron flies away:

**energy of the electron = energy of the photon − work function**

## Step 1: one photon

Open `exercises/src/main/java/jquanta/physics/exercises/level2/WhyDoesBrightRedLightDoNothing.java`, and finish the method `photon`. What is the energy of one photon of `RED`, `GREEN`, `VIOLET` and `ULTRAVIOLET`? Print it in electronvolts, with `inEv`.

<details>
<summary>Hint</summary>

`Light.frequency` and `Light.photonEnergy` do the work.

</details>

<details>
<summary>The answer</summary>

| Light | Wavelength | One photon |
|---|---|---|
| Red | 650 nm | 1.91 eV |
| Green | 532 nm | 2.33 eV |
| Violet | 405 nm | 3.06 eV |
| Ultraviolet | 254 nm | 4.88 eV |

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level2/WhyDoesBrightRedLightDoNothingTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: who gets out?

[`Metal`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/quantum/Metal.java) has six metals. `metal.workFunction()` is what an electron must pay.

1. Finish the method `electron`. Sometimes there is no electron, so it gives you an `Optional`.
2. Make a table of all metals and all four colors.
3. Finish the method `longest`: the longest wavelength that still works for a metal.

<details>
<summary>Hint</summary>

`Optional.of(energy)` if the photon has more than the work function, and `Optional.empty()` if it hasn't. Compare two energies with `gt`: greater than.

</details>

<details>
<summary>The answer</summary>

| Metal | Works up to | Red | Green | Violet | Ultraviolet |
|---|---|---|---|---|---|
| Cesium | 636 nm | – | 0.38 eV | 1.11 eV | 2.93 eV |
| Potassium | 541 nm | – | 0.04 eV | 0.77 eV | 2.59 eV |
| Sodium | 451 nm | – | – | 0.31 eV | 2.13 eV |
| Calcium | 432 nm | – | – | 0.19 eV | 2.01 eV |
| Magnesium | 339 nm | – | – | – | 1.22 eV |
| Gold | 243 nm | – | – | – | – |

Red light does nothing with any of them.

</details>

## Step 3: turn up the lamp

Finish the method `photons`: how many photons does a lamp give in a second?

1. A red lamp gives 1 watt of light. How many photons is that?
2. An ultraviolet lamp gives only 1 milliwatt. How many photons?
3. How many electrons can each of them free from magnesium?

<details>
<summary>Hint</summary>

The energy in one second is `light.multiply(new Duration(1, Duration.Unit.s))`. Divide it by the energy of one photon.

</details>

<details>
<summary>The answer</summary>

1. 3.27 × 10¹⁸ photons.
2. 1.28 × 10¹⁵ photons: about 2,500 times fewer.
3. The red lamp: **none at all**. The ultraviolet lamp: at most one for every photon.

</details>

A brighter lamp doesn't give stronger photons. It gives *more* of them. It's like trying to buy a ticket of 3.66 euros from a machine that takes only one coin. With a coin of 2 euros it doesn't work, however many you have in your pocket.

## Step 4: a race with a brake

Now measure how much energy an electron has. Put a second plate opposite the metal, and connect a battery so that it pushes the electrons back. Turn up the voltage until no electron arrives anymore. That is the **stopping voltage**.

1. Finish the method `speed`. It's the well-known energy = ½ · m · v², turned around. An electron has the mass `ELECTRONMASS`.
2. Finish the method `stops`. The voltage is the energy, divided by the charge. An electron has the same charge as a proton, `PROTONCHARGE`, but negative.
3. How fast are the electrons of cesium, and which voltage stops them?
4. `race(volts(1)).show()` shows the electrons with a brake of 1 volt. Which ones arrive? First predict it, then look. Try other voltages too.

<details>
<summary>Hint</summary>

`energy.divide(ELECTRONMASS)` is ½ · v², in m²/s². `Math.sqrt` works on a plain number, so use `.si`:

```java
double squared = 2 * energy.divide(ELECTRONMASS).si;
return new Speed(Math.sqrt(squared), Speed.Unit.m_s);
```

For the voltage, end with `.as(ElectricPotential.Unit.V)`.

</details>

<details>
<summary>The answer</summary>

| Light | Speed | Stops at |
|---|---|---|
| Green | 366 km/s | 0.38 V |
| Violet | 625 km/s | 1.11 V |
| Ultraviolet | 1015 km/s | 2.93 V |

With a brake of 1 volt, the green electron turns around. The violet one just makes it. And for red light, nothing ever starts.

![Four dots. The red one stays at 0. The one of 532 nanometers turned around before 0.004 meters. Those of 405 and 254 nanometers arrive at 0.01 meters](race.png)

Do you see it? The voltage in volts is the same number as the energy in electronvolts. That is exactly why physicists invented the electronvolt.

</details>

## Step 5: prove Einstein wrong

If Einstein is right, then a chart of the stopping voltage against the frequency is a straight line, for every metal. And its slope is always the same: Planck's constant, divided by the charge of an electron.

Millikan needed years. The metal had to be perfectly clean, so he built what he called a machine shop inside a glass tube without air, with a small knife to shave the metal. [`MILLIKAN`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level2/WhyDoesBrightRedLightDoNothing.java#L32-L34) has his six measurements for sodium.

There is one catch. The two metals in his tube worked like a small battery of 2.51 volts. So add `BATTERY` to each of his voltages. The methods `hertz` and `voltage` already give you both numbers of a measurement.

1. Finish the method `fit`: the line that fits the measurements best.
2. Finish the method `planck`. Compare your answer with the real one, `PLANCK`.
3. Finish the method `threshold`: the frequency where the line crosses zero. Which wavelength is that?

<details>
<summary>Hint: the best line</summary>

First take the average of all frequencies, and of all voltages. Then, for each measurement, look how far it is from the average: `x` for the frequency, and `y` for the voltage.

**slope = sum of (x · y) ÷ sum of (x · x)**

**start = average voltage − slope × average frequency**

</details>

<details>
<summary>What the chart should look like</summary>

![Six measurements between 549 and 1183 terahertz lie almost exactly on a straight line, which crosses zero at 438 terahertz](millikan_chart.png)

`millikanChart(line).show()` draws it.

</details>

<details>
<summary>The answer</summary>

1. The slope is 4.08 × 10⁻¹⁵ volts per hertz.
2. **6.53 × 10⁻³⁴** J·s. The real one is 6.626 × 10⁻³⁴. That's only 1.4% too low, with a glass tube from 1916!
3. At 438 terahertz. That is 684 nanometers, dark red.

</details>

Millikan published it: Einstein's formula was right in every test. But he still wrote that the idea behind it, light in packets, was "reckless". Later he said that the result was "contrary to my own expectation". That is what makes him a great scientist: he published what he measured, and not what he hoped. Einstein got the Nobel Prize for this formula, and Millikan got one two years later.

## What it means for people

Every time a photon frees an electron, you can count light. That's how the camera in your phone works, and a solar panel. In those, the electron doesn't fly out, but it's freed inside the material. That costs less energy, so red light works there too.

And it's why the ultraviolet light of the Sun can burn your skin, while a red lamp only makes you warm. One photon of ultraviolet has enough energy to break something in a cell. For red photons, it doesn't help that there are so many.

## How sure is this?

- **From real sources:** the six measurements. They were read from the graph in Millikan's article, so the last digit is not certain. We compared one of them, and the 2.51 volts, with the text of the article.
- **Our answer is not his answer.** Millikan used all his measurements in his own way, and found 6.57 × 10⁻³⁴.
- **His sodium wasn't like ours.** From his line, you find a work function of 1.81 eV, but the table of `Metal` says 2.75. The work function depends on the surface, and on how you measure it. But the *slope* is the same for every metal, and that was the question.
- **Left out:** most electrons sit deeper in the metal and lose energy on their way out. Our energies are those of the fastest ones.
- **Left out:** most photons don't free any electron. They only make the metal a bit warmer.

## Extra challenges

- **A solar panel.** In silicon, 1.12 eV is enough to free an electron. Up to which wavelength does a solar panel work?
- **Leave one out.** The last measurement, at 253.5 nanometers, is far away from the others, so it pulls hard at the line. What do you find without it?
- **Two at a time.** With a very strong laser, an electron can catch two photons at once. Which metals can you then use with red light?

<details>
<summary>Some answers</summary>

- **A solar panel:** up to 1107 nm. That's infrared: light that you can't even see.
- **Leave one out:** 6.58 × 10⁻³⁴, even closer.
- **Two at a time:** 3.81 eV, so all of them except gold.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The measurements:** R. A. Millikan, [A direct photoelectric determination of Planck's "h"](https://resolver.caltech.edu/CaltechAUTHORS:20131203-155712735), Physical Review (1916), figure 6, as read by [Annus Mirabilis](https://annus-mirabilis.com/lab/lq-08/).
- **What Millikan thought:** [an article](https://physics.aps.org/articles/pdf/10.1103/Physics.18.12) from the American Physical Society. His two quotes are in [an article](https://www.europhysicsnews.org/articles/epn/pdf/2000/03/epn00303.pdf) by the historian Gerald Holton, in Europhysics News (2000).
- **The metals:** [Work function](https://en.wikipedia.org/wiki/Work_function) on Wikipedia.
- **The history:** [Photoelectric effect](https://en.wikipedia.org/wiki/Photoelectric_effect) on Wikipedia.

**More quantum:** [One electron, two slits](../../level-3/22_one_electron_two_slits/one_electron_two_slits.md). Light is a wave that acts like a particle, and an electron is a particle that acts like a wave.

**Next:** [The missing particle](../22_the_missing_particle/the_missing_particle.md)
