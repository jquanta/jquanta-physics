# What is the Sun made of?

**Nobody ever went to the Sun and came back with a bucket of it. In 1835, a famous thinker said that we would never know what stars are made of. How can you find out from your own street?**

![On the left, a ladder with rungs that come closer together. An electron falls from rung 3 to rung 2, and red light comes out. On the right, the colors of sunlight with dark lines. Four of the lines are marked](ladder.svg)

That thinker was Auguste Comte. The answer was already there, but nobody could read it. Some twenty years earlier, Joseph von Fraunhofer, a maker of glass, had sent sunlight through a very good prism. He saw all the colors of the rainbow, with hundreds of thin dark lines in between. He gave the strongest ones a letter.

- **Level:** 1, from about 13 years old
- **Physics:** the energy of an electron in an atom, and the color of light
- **Java:** your own methods, a list of records, and a loop that searches
- **You get:** 15 dark lines of the Sun, and a class that knows the energies in an atom

**Guess first:** which element is there most in the Sun? Iron, oxygen, hydrogen, or gold?

## The science: a ladder in every atom

Hydrogen is the simplest atom: one electron around one proton. The electron can't have just any energy. It's like standing on a **ladder**: you can stand on rung 1 or on rung 2, but never in between.

If the electron falls to a lower rung, it loses energy. That energy leaves as one packet of light, a **photon**. A big fall gives a lot of energy, and that is violet light. A small fall gives red light.

It also works the other way around. A photon with exactly the right energy can lift the electron. Then the photon is gone, and that color is missing. In the light of the Sun, a missing color is a dark line.

Every element has its own ladder. So its lines are like a fingerprint.

## Step 1: climb the ladder

Open `exercises/src/main/java/jquanta/physics/exercises/level1/WhatIsTheSunMadeOf.java`. The class `Hydrogen`, from JQuanta Common, knows the ladder: `Hydrogen.energy(3)` is the energy on rung 3. Such a small energy is measured in electronvolts, eV.

1. Print the energy of rungs 1 to 6: `energy.getInUnit(Energy.Unit.eV)`. What do you see?
2. Finish the method `jump`: how much energy does the electron lose, if it falls from a high rung to a low one? How much is it from rung 3 to rung 2?

<details>
<summary>Hint</summary>

It's the energy of the high rung minus the energy of the low rung. In Java, that is `subtract`.

</details>

<details>
<summary>The answer</summary>

1. The rungs come closer and closer together:

| Rung | Energy |
|---|---|
| 1 | -13.60 eV |
| 2 | -3.40 eV |
| 3 | -1.51 eV |
| 4 | -0.85 eV |
| 5 | -0.54 eV |
| 6 | -0.38 eV |

They are below zero, because the electron is stuck in the atom. At zero, it's free.

2. **1.89 eV.**

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level1/WhatIsTheSunMadeOfTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: which color is that?

The color of light depends on its wavelength, and we measure that in nanometers. Violet is about 400 nanometers, and red is about 700. `Light.wavelength(energy)` gives you the wavelength of a photon with that energy.

Finish the method `color`. Which wavelengths do you get, if the electron falls to rung 2 from rungs 3, 4, 5 and 6?

<details>
<summary>The answer</summary>

| From | To | Wavelength | Color |
|---|---|---|---|
| 3 | 2 | 656.5 nm | red |
| 4 | 2 | 486.3 nm | blue-green |
| 5 | 2 | 434.2 nm | blue-violet |
| 6 | 2 | 410.3 nm | violet |

</details>

## Step 3: search in the Sun

[`SUN`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/WhatIsTheSunMadeOf.java#L21-L25) is a list with 15 dark lines, measured in real sunlight. Each one has a name and a wavelength.

1. Finish the method `find`. It searches for a dark line that is less than 0.3 nanometers away from your wavelength.
2. Which lines of the Sun fit your four colors?
3. `spectrum().show()` draws them all.

<details>
<summary>Hint</summary>

Go through the list with a `for` loop. The difference between two lengths can be below zero, so take `abs()`:

```java
Length away = line.wavelength().subtract(wavelength).abs();
if (away.lt(nanometers(0.3))) {
```

`lt` means less than. If the loop ends and you found no line, return `"nothing"`.

</details>

<details>
<summary>What the chart should look like</summary>

![Below, 15 dark lines of the Sun between 393 and 656 nanometers. Above them, the four lines of hydrogen. Each of the four stands exactly above a line of the Sun](spectrum_chart.png)

</details>

<details>
<summary>The answer</summary>

| Hydrogen | The Sun |
|---|---|
| 656.5 nm | line C |
| 486.3 nm | line F |
| 434.2 nm | line G' |
| 410.3 nm | line h |

**All four of them.** There is hydrogen in the Sun!

</details>

The other lines belong to other elements. D1 and D2 are made by sodium, the same element that makes some old street lamps yellow. E is iron, and b1 and b2 are magnesium.

## Step 4: lines that you can't see

1. Which wavelength do you get from rung 2 to rung 1? And from rung 4 to rung 3?
2. Finish the method `visible`. Your eyes see light from about 380 to 750 nanometers.
3. Try all falls to rung 1, 2 and 3, from the rungs above it up to rung 8. Which ones can you see?

<details>
<summary>The answer</summary>

1. 121.6 nm, which is ultraviolet, and 1876 nm, which is infrared.
2. It gives `true` for the red line of 656.5 nm, and `false` for the two lines of question 1.
3. Only the falls to **rung 2**. A fall to rung 1 is always too big, and a fall to rung 3 is always too small.

So Fraunhofer was lucky: a few lines of hydrogen are exactly where people can see.

</details>

## Step 5: the star that wasn't a star

In 1963, the astronomer Maarten Schmidt, who was born in Groningen, looked at the light of 3C 273. It looked like a normal, weak star. But its lines fitted no element at all. You find three of them in `STRANGE_STAR`: 563.2, 503.2 and 475.3 nanometers.

1. What does your method `find` say?
2. Schmidt saw that the lines have the same *pattern* as those of hydrogen. Finish the method `stretch`. How many times as long are they as the lines from 4, 5 and 6 to 2?

<details>
<summary>The answer</summary>

1. Three times "nothing".
2. 1.158, 1.159 and 1.158 times. So **every wavelength is about 16% longer**.

</details>

It *was* hydrogen, but its light had been stretched on the way. That happens because space itself gets larger while the light travels. For 16%, the light must travel for some 2 billion years. A star so far away would be much too weak to see. So 3C 273 is no star: it shines like more than a trillion Suns. It was the first **quasar** that people understood: hot gas around a giant black hole.

## What it means for people

Cecilia Payne was the first person who understood *how much* hydrogen there is. In 1925, she calculated that stars are almost completely made of hydrogen and helium. A famous astronomer told her that this was impossible, so she wrote in her thesis that it was "almost certainly not real". Four years later, he found the same answer himself. She was right: the outside of the Sun is 73% hydrogen and 25% helium.

Helium was even found in the Sun first. In 1868, people saw a yellow line that fitted no element. They named it after *helios*, the Greek word for the Sun. Only later, people found it on the Earth.

Today, we read lines to find out what is in the air of planets at other stars, or in a glass of water.

## How sure is this?

- **Measured:** the wavelengths of the lines, in the Sun and in 3C 273.
- **Why not exactly the same?** You calculated 656.5 nanometers, and the list says 656.281. The list was measured in air, where light is a little slower, so the waves are a bit shorter. Your answer is for empty space. That's why we allow 0.3 nanometers.
- **Could it be luck?** One line can fit by accident, but four lines at the right places can't. Look at the first extra challenge to see how careful you must be.
- **Left out:** a dark line doesn't tell you at once *how much* there is. That also depends on the temperature, and that was the hard part of the work of Cecilia Payne.
- **The ladder** works perfectly for hydrogen, with its one electron. Other atoms also have a ladder, but nobody can calculate it with such a simple rule.

## Extra challenges

- **A trap.** Calculate the fall from rung 7 to rung 2, and search for it in the Sun. What do you find? The line that you see there is made by calcium!
- **Too red to see?** Where is the red line of hydrogen, from 3 to 2, in the light of 3C 273? Can you see it?
- **Break the atom.** Which light has just enough energy to free an electron from rung 1?

<details>
<summary>Some answers</summary>

- **A trap:** 397.1 nm, and that is close to line H, at 396.8. Hydrogen does have a line there, but the strong line H is from calcium. They are next to each other by accident. So one line proves nothing.
- **Too red to see?** At 760 nm. That's just outside what your eyes can see.
- **Break the atom:** below 91.2 nm. That's far in the ultraviolet.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The dark lines:** [Fraunhofer lines](https://en.wikipedia.org/wiki/Fraunhofer_lines) on Wikipedia.
- **The ladder of hydrogen:** the energies are from the [Atomic Spectra Database](https://physics.nist.gov/asd) of NIST, an American institute that measures very precisely.
- **Auguste Comte:** [Scenes from the making of astrophysics](https://www.aip.org/history/scenes-making-astrophysics-1), from the American Institute of Physics.
- **The strange star:** the [article by Maarten Schmidt](https://www.phas.ubc.ca/~heyl/ASTR304_2003W/papers/schmidt.pdf) in Nature (1963), and [3C 273](https://en.wikipedia.org/wiki/3C_273) on Wikipedia.
- **Cecilia Payne:** [The woman who found hydrogen in the stars](https://physicsworld.com/a/cecilia-payne-gaposchkin-the-woman-who-found-hydrogen-in-the-stars/), in Physics World.
- **The Sun and helium:** [Sun](https://en.wikipedia.org/wiki/Sun) and [Helium](https://en.wikipedia.org/wiki/Helium) on Wikipedia.

**More quantum:** [Why does bright red light do nothing?](../../level-2/21_why_does_bright_red_light_do_nothing/why_does_bright_red_light_do_nothing.md), about packets of light that free an electron.

**Next:** [Why did the walkway fall?](../22_why_did_the_walkway_fall/why_did_the_walkway_fall.md)
