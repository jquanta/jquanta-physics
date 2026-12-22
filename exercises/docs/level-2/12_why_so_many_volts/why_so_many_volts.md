# Why so many volts?

**A socket at home gives you 230 volts. Why does a big power line need 380,000?**

![A wind farm sends 600 megawatts through a power line of 100 kilometers to a city. On the way, the wires get warm, and part of the power is lost](power_on_the_way.svg)

A wind farm makes 600 megawatts of power, enough for a city. But the city is 100 kilometers away. On the way, the wires get warm, and that heat is lost. How much? That depends on the voltage, much more than you would think.

- **Level:** 2, from about 15 years old
- **Physics:** current, resistance, and power lost as heat
- **Java:** a loop over an array, small methods, a chart, and searching
- **You get:** an empty file

Guess first: if you double the voltage, how much less heat do you lose?

## The physics: power, current and heat

The power that a line carries is the voltage times the current. A big power line has three parts, each with its own current, so there is a √3 in the formula:

**current = power ÷ (√3 × voltage)**

So for the same power, more voltage means less current.

A current in a wire makes it warm. The heat that you lose in one part of the line is **current × current × resistance**. In all three parts together, it's three times that. The current is in there *twice*. That is the whole secret of this exercise.

`PowerLine.threePhaseCurrent` and `PowerLine.heatLost` in the library know these formulas.

## The wires

Each of the three parts of the line is a *bundle* of 4 wires, side by side. In Germany, power lines of 380,000 volts usually have bundles of 3 or 4 wires. We chose the wire type Al/St 265/35: 265 mm² of aluminum around a core of 35 mm² of steel. The steel makes it strong, and the aluminum carries the current.

| One wire Al/St 265/35 | |
|---|---|
| Resistance | 0.1095 Ω per kilometer |
| The most current it can carry | 680 A |

We keep the same wires for every voltage. Only the voltage changes.

## Step 1: how much current?

Big power lines often have 110, 150, 220 or 380 kilovolts. Put these numbers in an array. For each of them, how much current flows through each part of the line, for 600 MW?

<details>
<summary>Hint</summary>

Megawatt is `Power.Unit.MW`, and kilovolt is `ElectricPotential.Unit.kV`. With `format(ElectricCurrent.Unit.A)`, you see the current in amperes.

</details>

<details>
<summary>The answer</summary>

| Voltage | Current |
|---|---|
| 110 kV | 3149 A |
| 150 kV | 2309 A |
| 220 kV | 1575 A |
| 380 kV | 912 A |

</details>

## Step 2: the resistance of a bundle

How large is the resistance of one bundle of 4 wires, 100 kilometers long?

<details>
<summary>Hint</summary>

First calculate the resistance of one wire of 100 km. The 4 wires carry the current together, side by side: that is *in parallel*. Look in `Electricity`.

</details>

<details>
<summary>The answer</summary>

2.74 Ω. One wire of 100 km has 10.95 Ω, and 4 of them side by side have a quarter of that.

</details>

## Step 3: how much heat?

Now calculate, for each voltage, how much power is lost as heat. Which part of the 600 MW is that?

<details>
<summary>The answer</summary>

| Voltage | Lost as heat | Part of the 600 MW |
|---|---|---|
| 110 kV | 81 MW | 13.6% |
| 150 kV | 44 MW | 7.3% |
| 220 kV | 20 MW | 3.4% |
| 380 kV | 6.8 MW | 1.1% |

Look at 150 and 380 kV. The voltage is about 2.5 times as high, but you lose more than 6 times less heat.

</details>

## Step 4: too hot?

One wire can carry at most 680 A. Above that, it gets so hot that it stretches and hangs too low, closer to trees, roads and people. For which voltages is the current too large for the bundle?

<details>
<summary>The answer</summary>

The bundle can carry 2720 A. So at 110 kV, with 3149 A, the wires get too hot. You can't send 600 MW that way, whatever it costs. At 150 kV and more, it works.

</details>

## Step 5: the whole picture

Draw a chart with [`SimpleChart`](../../drawing_a_chart.md): the voltage from 100 to 800 kV, against the heat that you lose. Then search: from which voltage do you lose less than 1%? Try 1 kV more each time.

<details>
<summary>What the chart should look like</summary>

![The heat lost falls quickly: almost 100 MW at 100 kV, about 7 MW at 380 kV, and less than 2 MW at 800 kV](volts_chart.png)

</details>

<details>
<summary>The answer</summary>

From 406 kV. So even at 380 kV, you lose a bit more than 1%.

And the guess at the start? If you double the voltage, you need half the current. The current is in the formula twice, so you lose **4 times** less heat.

</details>

## Why not even higher?

If more voltage is so much better, why not a million volts? Because the voltage wants to jump through the air.

- **Sparks.** Air stops a spark only up to about 3 million volts per meter. Around a thin wire, the field is strongest. At a high voltage, the air around the wire starts to glow and crackle. This *corona* costs energy, and you can hear it as a buzz. A bundle of wires helps: together they act like one thick wire, with a weaker field at the surface.
- **Size.** A higher voltage needs more air around the wires: longer insulators, wires further apart, and higher pylons. That is more steel, more land, and more people who don't want it in their backyard.
- **Cost.** At both ends, a transformer changes the voltage. For a higher voltage, it's bigger and more expensive.

The highest voltage ever used in a power line was 1150 kV, in Kazakhstan, from 1985. Today, that line works at 500 kV.

## How sure is this?

- **From real sources:** the resistance and the largest current of the wire Al/St 265/35, and bundles of 3 or 4 wires for 380 kV.
- **Our choice:** 600 MW, 100 km, this type of wire, and the same bundle for every voltage. In real life, a line of 110 kV has thinner bundles, and usually carries much less power.
- **Left out:** a warm wire has a bit more resistance, so in real life you lose a bit more. We also left out the transformers, the corona, and the fact that the power changes during the day.

## Extra challenges

- **From a socket.** How much current would you need for 600 MW at 230 volts?
- **A whole year.** How much energy do you save in a year with 380 kV instead of 150 kV, if the line carries 600 MW all the time? For how many days could the line bring that energy to the city?
- **Under the line.** At 380 kV, the current makes a magnetic field. How far does it reach? That is the next question, in [Under a power line](../../level-3/7_under_a_power_line/under_a_power_line.md).

<details>
<summary>Some answers</summary>

- **From a socket:** 1.5 million amperes! No wire in the world could carry that.
- **A whole year:** 324 gigawatt hours. That is as much as the line brings to the city in 22.5 days.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The wire Al/St 265/35:** a [data sheet](https://www.hsp-online.de/Product/aluminium-conductor-steel-reinforced-acsr-265-35-264-al1-34-st1a-297-7-mm%C2%B2-o-22-4-mm-31/) of a supplier.
- **Bundles of wires, and why they help:** [Bündelleiter](https://de.wikipedia.org/wiki/B%C3%BCndelleiter) on the German Wikipedia, and [Overhead power line](https://en.wikipedia.org/wiki/Overhead_power_line) on Wikipedia.
- **Sparks in the air:** [Dielectric strength](https://en.wikipedia.org/wiki/Dielectric_strength) and [Corona discharge](https://en.wikipedia.org/wiki/Corona_discharge) on Wikipedia.
- **The highest voltage:** [Ekibastuz–Kokshetau high-voltage line](https://en.wikipedia.org/wiki/Ekibastuz%E2%80%93Kokshetau_high-voltage_line) on Wikipedia.

**Next:** [Land on the Moon](../../level-3/1_land_on_the_moon/land_on_the_moon.md), the first exercise of level 3.
