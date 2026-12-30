# One electron, two slits

**You shoot one electron at a wall with two slits. A second later the next one, and so on. Each one makes a single dot. But together, the dots make stripes that are only possible if every electron went through both slits. How?**

![One electron flies as a wave to a wall with two slits. Behind the wall, two waves cross each other. On the screen, the dots of many electrons make bright and dark lines](slits.svg)

Richard Feynman said that this experiment "has in it the heart of quantum mechanics". For him, it was only a thought. In 2013, a team in Nebraska really did it, just as he had described it: with two slits that they could open and close, and with electrons that came one by one.

- **Level:** 3, from about 17 years old
- **Physics:** the wavelength of a particle, interference, and chance in quantum physics
- **Java:** adding waves, random numbers, and a simulation on a grid
- **You get:** an empty file. You design the program yourself

**Guess first:** where on the screen do most electrons land: right behind the left slit, right behind the right slit, or in the middle, behind the wall between them?

It helps if you have done [Why does bright red light do nothing?](../../level-2/21_why_does_bright_red_light_do_nothing/why_does_bright_red_light_do_nothing.md) first.

## The physics: a wave of chances

In 1924, Louis de Broglie had a bold idea. Light is a wave that sometimes acts like a particle. Then perhaps a particle also acts like a wave, with this wavelength:

**wavelength = Planck's constant ÷ momentum**

What is it a wave of? The strength of the wave at a place is the **chance** to find the electron there.

These are the numbers of the experiment in Nebraska:

| | |
|---|---|
| Energy of the electrons | 600 eV |
| Width of each slit | 62 nm |
| From the middle of one slit to the middle of the other | 272 nm |

They used lenses to make the picture larger. We leave those out, and put our screen at 1 meter behind the slits.

## Step 1: how long is the wave?

Work in `exercises/src/main/java/jquanta/physics/exercises/level3/OneElectronTwoSlits.java`.

1. How fast do the electrons fly, and what is their wavelength?
2. You also have a wavelength. What is it, if you weigh 50 kilograms and walk through a door at 1 meter per second?

<details>
<summary>Hint</summary>

`Relativity.speed(mass, energy)` and `MatterWave.wavelength(mass, energy)`. The mass is `Constants.ELECTRONMASS`.

</details>

<details>
<summary>The answer</summary>

1. 14,515 km/s, and **50.1 picometers**. That is smaller than an atom, and 1,200 times as small as the slit.
2. 1.3 × 10⁻³⁵ meters. That is so small that nothing in the world can show it. So don't worry about doors.

</details>

## Step 2: one slit

A wave goes up and down, so one number is not enough to describe it. Use two: how high it is now, and how high it is a quarter of a wave later. For a wave that has traveled a distance d:

**now = cos(2π · d ÷ wavelength), later = sin(2π · d ÷ wavelength)**

If waves meet, you add them: *now* to *now*, and *later* to *later*. The strength of the sum is now² + later².

1. Divide one slit into 50 small parts. From each part, a small wave goes to a place on the screen. Add them all up.
2. Do this for places from -800 to 800 micrometers on the screen, and make a [chart](../../drawing_a_chart.md) of the strength. Divide each small wave by 50. Then the strength in the middle is 1.

<details>
<summary>Hint: the design</summary>

```java
record Wave(double now, double later) {

    Wave plus(Wave other) {
        // Return the sum
    }

    double strength() {
        return now * now + later * later;
    }
}
```

For the distance, use Pythagoras: `Math.hypot(screen, place - part)`. One meter is 20 billion waves, and whole waves don't matter. So first take away the whole ones with `Math.floor`.

</details>

<details>
<summary>The answer</summary>

A smooth, wide hill of more than a millimeter. The slit is only 62 nanometers wide, so the wave spreads out a lot: it's the blue line in the chart below.

</details>

## Step 3: two slits

Now open both slits.

1. What do you expect if electrons are small balls? Add the *strengths* of the two slits.
2. What do you get for waves? First add the *waves* of the two slits, and take the strength after that.
3. Where are the first three dark places on one side of the middle? How strong is the wave there with one slit open, and with two?

<details>
<summary>What the chart should look like</summary>

![With one slit, a wide hill with a height of 1. Two of those added up give a hill of 2. With both slits open, there are narrow peaks up to 4, with places in between where the strength is zero](pattern_chart.png)

</details>

<details>
<summary>The answer</summary>

3. At 92, 276 and 460 micrometers. At 92 micrometers, the strength is 0.958 with one slit open, and **zero** with both.

The bright lines are 184 micrometers apart. That is the wavelength × 1 meter ÷ the distance between the slits.

And your guess? The brightest place is in the middle, behind the wall between the slits. The strength is 4 there, and small balls would only give 2.

</details>

Think about that dark place. With one slit open, many electrons land there. You open a second door, and *nobody* arrives there anymore. With balls, that's impossible.

## Step 4: one by one

Perhaps the electrons push each other away? In Nebraska, about one electron arrived per second.

1. How long does one electron need for the meter from the slits to the screen? So how many are on their way at the same time?
2. Let electrons land one by one, with the chance of step 3. Look at the screen after 7, 209, 1004 and 6235 electrons. When do you see the stripes?

<details>
<summary>Hint</summary>

Throw darts: choose a random place and a random height. If the dart is below the line of step 3, the electron lands there. If not, throw again.

`HistogramAnimation` in JQuanta Common shows it live.

</details>

<details>
<summary>What the charts should look like</summary>

![Four charts. After 7 electrons, you see loose bars. After 209, the stripes begin to show. After 1004 and 6235 electrons, they are clear](electrons_chart.png)

</details>

<details>
<summary>The answer</summary>

1. 69 nanoseconds. So there is almost never more than one. The electrons can't work together.
2. After 7, you see nothing. After some 200, the stripes begin to show, and after 1000 they are clear. In Nebraska, it was the same, and it took them two hours to get 6235.

</details>

So each electron does it alone. It goes as a wave through both slits, and it arrives as one dot. Nobody can predict where the next dot comes. You only know the chances.

## Step 5: look which way it goes

What if you put a detector at the slits, to see through which one each electron goes? Then there are no stripes. You already have the chart for that: it's the sum of the *strengths* from step 3.

It isn't that the detector is too rough. If it is possible to know the way, the two waves don't add up anymore. That's how nature works, and nobody has ever found a way around it.

## Step 6: make the film

In 1926, Erwin Schrödinger found the rule for how such a wave moves. On a grid with small cells, it's surprisingly short. The *curve* at a cell is the sum of its four neighbors, minus 4 times itself. In every small step:

- **now** gets less by step × curve of *later* ÷ 2
- **later** gets more by step × curve of *now* ÷ 2, with the new *now*

This is in cells and steps, not in meters and seconds. Use a grid of 201 rows and 300 columns, and steps of 0.2.

- **The start:** a *wave packet*, around column 55 in the middle row. With x and y the distance to that place in cells, its size is e to the power −x²/900 − y²/2500. Multiply it by cos(2π · x ÷ 10) for *now*, and by sin(2π · x ÷ 10) for *later*. So one wave is 10 cells long, and it flies to the right.
- **The wall:** columns 110 to 113. The wave is always zero in it. Leave two slits of 9 cells wide, with 40 cells between their middles.

1. Make 1680 steps, and show the strength with `GridAnimation`. Add a frame after every 14 steps. If you show the square root of the strength, you also see the weak parts.
2. Add up the strength of all cells, at the start and at the end. What should it be?
3. Which part gets through the slits?

<details>
<summary>Hint</summary>

Two arrays, `double[][] now` and `double[][] later`. First change all cells of *now*, and then all cells of *later*. If you change them at the same time, the wave explodes.

`animation.addFrame(values)` adds a picture, `animation.setRange(0, 0.6)` chooses the colors, and `animation.setStepsPerSecond(15)` the speed.

</details>

<details>
<summary>What it should look like</summary>

![A wall with two openings, seen from above. Left of the wall is the part of the wave that bounced back. On the right, the wave spreads out like a fan, with dark lines in between](film.png)

</details>

<details>
<summary>The answer</summary>

2. The same: at the end, it's 0.999 of the start. The electron must be *somewhere*, so the chances together never change.
3. **21%.** The rest bounces back. But a real electron doesn't split. It gets through completely, with a chance of 21%, or not at all.

</details>

## What it means for people

An electron microscope uses exactly this. With normal light, you can't see things that are much smaller than its wavelength, some 500 nanometers. The wave of a fast electron is more than 100,000 times as short. So we can see viruses, and even atoms.

Is there a limit to how large a thing can be, and still go two ways at once? Nobody has found one. In Vienna, scientists do it with ever larger clumps of atoms, already more than 170,000 times as heavy as a hydrogen atom.

## How sure is this?

- **From the real experiment:** the energy, the slits, the numbers of electrons, and the two hours. Our wavelength is the same as theirs: 50 picometers.
- **Our choice:** the screen at 1 meter, without lenses. So our stripes don't have the same size as theirs.
- **Left out:** the slits also have a height, and the wall has a thickness. And in reality, the dark places are not completely dark, because not all electrons fly in exactly the same direction.
- **The film** is not to scale. In the real experiment, the slit is 1,200 waves wide. In the film, it's less than one. Otherwise, the grid would be far too large. At the edges of the grid, the wave bounces back, so stop before that.
- **What it means** that an electron goes through both slits, is something physicists still disagree about. About the numbers, they all agree.

## Extra challenges

- **A football of atoms.** A buckyball has 60 atoms of carbon, and weighs 720 Da. In 1999, scientists in Vienna let it interfere, at about 220 m/s. What is its wavelength?
- **Close one slit** in your film. Do the dark lines disappear?
- **Do it at home, with light.** You have a red laser pointer of 650 nanometers, and a wall at 3 meters. You want stripes that are 1 centimeter apart. How far apart must your slits be?

<details>
<summary>The answers</summary>

- **A football of atoms:** 2.5 picometers. That's shorter than the wave of our electrons, although it's much slower.
- **Close one slit:** yes, only one smooth fan is left.
- **At home:** 0.2 millimeters. A hair is thinner than that, and it works too: hold one in the beam. Never look into a laser, and never point it at anybody.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The experiment:** R. Bach and others, [Controlled double-slit electron diffraction](https://iopscience.iop.org/article/10.1088/1367-2630/15/3/033018/meta), New Journal of Physics (2013), and the [news release](https://www.eurekalert.org/news-releases/831858).
- **The words of Feynman:** [The Feynman Lectures on Physics](https://www.feynmanlectures.caltech.edu/III_01.html), part 3, chapter 1.
- **The wavelength of a particle:** [Matter wave](https://en.wikipedia.org/wiki/Matter_wave) on Wikipedia.
- **The heavy clumps:** the [group in Vienna](https://arndt.univie.ac.at/research/quantum-foundations/matter-wave-mass-record/) of Markus Arndt, and [their news of 2026](https://www.univie.ac.at/en/news/detail/metal-clumps-in-quantum-state-vienna-research-team-breaks-records).
- **The two steps of the film:** P. B. Visscher, "A fast explicit algorithm for the time-dependent Schrödinger equation", Computers in Physics (1991).

**Next:** [Which buildings does an earthquake choose?](../23_which_buildings_does_an_earthquake_choose/which_buildings_does_an_earthquake_choose.md)
