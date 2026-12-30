# When does space junk start a chain reaction?

**Two satellites crash into each other. The pieces hit other satellites, and those make new pieces. Can that go on until nobody can use space anymore?**

![Two satellites have hit each other. The pieces fly toward the next satellites](junk.svg)

On 10 February 2009, a dead Russian satellite hit an American one, 789 km above Siberia. They came at each other with 11.7 km/s. Two satellites became about 2,300 pieces that are large enough to follow with radar. Half of them were still up there 15 years later.

In 1978, Donald Kessler of NASA had already warned that this could become a chain reaction. Today, about 15,700 working satellites fly around the Earth, for internet, weather and navigation. In this exercise, you find out when Kessler is right. The answer depends on one thing more than on anything else: how high you are.

- **Level:** 3, from about 17 years old. Step 1 also works from about 13, and steps 2 and 3 from about 15
- **Physics:** kinetic energy, air drag in space, chance, and tipping points
- **Java:** records with methods, a simulation of a hundred years, random numbers, and charts
- **You get:** an empty file. You design the program yourself

**Guess first:** a satellite breaks at 550 km high, and another one at 1000 km. How much longer do the pieces of the highest one stay up there: twice as long, 20 times as long, or more than 200 times as long?

## Step 1: how dangerous is a marble?

In space, two things hit each other with 10 km/s on average. A ball of aluminum of 1 cm wide comes toward you. Aluminum is 2,700 kg/m³.

1. How much does it weigh, and how much kinetic energy does it have?
2. How fast must a small car of 1,000 kg go for the same energy?
3. According to NASA, a satellite breaks completely if it gets more than 40 joules for every gram that it weighs. Take a plate of aluminum of 40 by 40 cm, 2 mm thick. How heavy can a satellite be that it still breaks?

<details>
<summary>The answer</summary>

1. 1.41 grams, and 71 kJ.
2. **43 km/h.** All of that on one square centimeter.
3. The plate weighs 864 grams and has 43 MJ. That breaks a satellite of up to **1,080 kg**.

</details>

## Step 2: how long does junk stay in space?

Even at 800 km high, there is a tiny bit of air. A satellite goes through it for years, and every bit of air takes away some energy. So its orbit gets lower and lower, until it burns up. The orbit sinks with this speed:

**sinking speed = drag × area × density of the air × √(G × mass of the Earth × distance) ÷ mass**

The *distance* is from the center of the Earth. For the drag, take 2.2. `Thermosphere.density(height)` knows the density of this thin air.

How many years does it take to fall from 400, 480, 550, 600, 800 and 1000 km

1. for a dead satellite of 500 kg, with an area of 10 m²?
2. for the plate of step 1? It tumbles, so on average the air sees half of one side: 0.08 m².

<details>
<summary>Hint</summary>

Go down in layers of 1 km. For every layer, calculate the sinking speed in the middle, and with it how long that kilometer takes. Add up all times, until 150 km. After that, it is a matter of hours.

`Gravitation.orbitalSpeed` gives √(G × mass ÷ distance). Multiply that by the distance, and you have the root of the formula.

</details>

<details>
<summary>The answer</summary>

| From | The plate | The dead satellite |
|---|---|---|
| 400 km | 2 weeks | 2 months |
| 480 km | 2 months | 9 months |
| 550 km | 7 months | 2.6 years |
| 600 km | 1.3 years | 6 years |
| 800 km | 23 years | 108 years |
| 1000 km | 146 years | 678 years |

NASA says the same in words: several years below 600 km, often centuries from 800 km, and a thousand years or more above 1000 km.

From 550 to 1000 km is not even twice as high. But the junk stays 260 times as long.

</details>

## Step 3: how often does something hit?

When something breaks, NASA uses this rule for the number of pieces of 10 cm or more:

**pieces = 0.1 × (mass in kg)^0.75 × (0.1)^−1.71**

1. The two satellites of 2009 weighed 950 and 560 kg. How many pieces does the rule give? How many were there really?
2. Take a layer around the Earth of 50 km thick, at 800 km high. How many km³ is that?
3. A piece flies through it with 10 km/s, seen from the satellites. A satellite is a target of 10 m². What is the chance that one piece hits one satellite in a year?
4. In that layer are 2,296 pieces and 500 satellites. How many collisions are there in a year?

<details>
<summary>Hint</summary>

In a year, the piece sweeps through a long tube: area × speed × time. Which part of the layer is that? That is the chance.

</details>

<details>
<summary>The answer</summary>

1. The rule gives 1,242 pieces. In reality, 2,296 were found: almost twice as many. So the rule is not very precise.
2. 32 billion km³.
3. 1 in 10.2 million.
4. **0.11**, so one collision in about 9 years. One chance in ten million sounds like nothing, until you have a million pairs.

</details>

## Step 4: the tipping point

Now put it all together. One piece flies around in a layer. Before it falls out of the layer, it can hit a satellite. That satellite makes hundreds of new pieces.

**new pieces per piece = pieces of one satellite × number of satellites × chance per year × years in the layer**

If this number is less than 1, the junk dies out. If it is more than 1, it is a chain reaction. Doctors use the same kind of number for a disease: how many others does one patient make ill?

Take satellites of 500 kg, and layers of 50 km thick. Calculate this number for 1,000 satellites at 480, 550, 700, 800, 900 and 1000 km. And how many satellites can each layer have before it tips over?

<details>
<summary>The answer</summary>

One satellite makes 542 pieces.

| Height | A piece stays in the layer | New pieces per piece | Tipping point |
|---|---|---|---|
| 480 km | 2 months | 0.009 | 114,000 satellites |
| 550 km | 6 months | 0.03 | 36,000 satellites |
| 700 km | 4.5 years | 0.25 | 4,000 satellites |
| 800 km | 14 years | 0.74 | 1,350 satellites |
| 900 km | 30 years | **1.55** | 640 satellites |
| 1000 km | 51 years | **2.5** | 390 satellites |

At 550 km, the air cleans up. At 1000 km, there is no cleaner, and a few hundred satellites are already too many.

</details>

## Step 5: a hundred years

Simulate it. In a layer with 1,000 satellites, two have just hit each other. They weighed 1,000 kg together, so with the rule of step 3, that makes 912 pieces. For every broken satellite, a new one is launched. How many pieces are there after 10, 50 and 100 years, at 550, 800 and 1000 km?

<details>
<summary>Hint</summary>

Take steps of a month. In every step:

1. How many collisions are there this month? That may be 0.01: we calculate with averages.
2. How many pieces are added?
3. How many pieces fall out of the layer? If a piece stays 14 years, that is 1 in 168 every month.

</details>

<details>
<summary>The answer</summary>

| | Start | 10 years | 50 years | 100 years |
|---|---|---|---|---|
| 550 km | 912 | 0 | 0 | 0 |
| 800 km | 912 | 757 | 358 | 141 |
| 1000 km | 912 | 1,235 | 4,157 | **18,951** |

![At 1000 km, the line bends up to 19,000 pieces in 100 years. At 800 and 550 km, it goes down](chain_chart.png)

In films, a chain reaction in space takes an hour and a half. Here it takes a century. That makes it dangerous in another way: when you notice it, it's hard to stop.

</details>

## Step 6: throw the dice

There is no such thing as 0.01 collisions. It happens, or it doesn't. So throw dice: every month, `Random` decides how many collisions there are.

1. Draw five futures of 50 years at 1000 km. They all start the same.
2. Calculate 1,000 futures of 100 years at 800 km. How many more collisions are there in each one?

<details>
<summary>Hint</summary>

If there are 0.01 collisions on average, there is one collision if `random.nextDouble() < 0.01`. That is good enough as long as the average is much less than 1. If you want it exactly right, also when it gets larger, look up the *Poisson distribution*.

With `new Random(1)`, you get the same dice every time. That's handy for finding bugs.

</details>

<details>
<summary>The answer</summary>

![Five lines start together at 912 pieces. One gets to more than 5,000, and another one only goes down](futures_chart.png)

Your numbers will be different, because your dice are. Ours were:

1. After 50 years, one future has more than 4,000 pieces, and another one fewer than 500, without a single new collision.
2. At 800 km, the number of extra collisions goes from **0 to 38**. In 302 of the 1,000 futures, nothing happens at all. In half of them, it is 2 or fewer.

So one future proves nothing. If nothing goes wrong for 20 years, you may just be lucky.

</details>

## Step 7: why did SpaceX move 4,400 satellites?

In January 2026, SpaceX announced that it would move about 4,400 of its Starlink satellites from 550 km to 480 km. When the Sun is quiet, a broken satellite should then fall more than 80% sooner, they said.

Check it with your own satellite of step 2. `Thermosphere.density(height, Sun.QUIET)` gives the air when the Sun is quiet. There are also `Sun.AVERAGE` and `Sun.ACTIVE`.

<details>
<summary>The answer</summary>

| The Sun | From 550 km | From 480 km | |
|---|---|---|---|
| Quiet | 18.7 years | 4.4 years | **76% less** |
| Average | 2.6 years | 0.75 years | 71% less |
| Active | 1.1 years | 0.4 years | 64% less |

You get 76%, and they say more than 80%. That is close, for a satellite that we made up.

An active Sun warms the thin air. Then the air swells up, and there is more of it at 550 km. So the Sun decides how fast space gets clean. It never stays quiet for 18 years: about every 11 years, it is active.

</details>

## How sure is this?

This is a model to understand the idea, not to predict the future.

- **Real numbers:** the collision of 2009, the speed of 10 km/s, the 40 joules per gram, the rule for the pieces, and the thin air.
- **Our choice:** a satellite of 500 kg and 10 m², and 1,000 of them in each layer. All pieces are the same plate. In reality, some are heavy and stay longer, and others are too light to break a satellite.
- **Left out:** most working satellites can move out of the way. That helps a lot, but a dead one can't. Pieces also fly up and down through many layers, and when they fall, they pass the satellites below.
- **What stays true:** the higher, the longer, and that makes the difference between dying out and a chain reaction. The tipping points themselves could easily be three times higher or lower.

## Extra challenges

- **Stop launching.** Don't replace broken satellites. What happens at 1000 km in 200 years? ESA says that the junk would even grow if nobody launched anything anymore.
- **Clean up.** Which helps more at 900 km: half as many satellites, or satellites that are half as heavy?
- **The rule of five years.** Satellites should come down within 5 years after their work is done. How high may a dead satellite of 500 kg be, with an average Sun?
- **A sail.** Give the dead satellite a sail of 50 m² at 800 km. How fast does it fall now?

<details>
<summary>The answers</summary>

- **Stop launching:** it doesn't help enough. After 200 years, there are 121,000 pieces.
- **Clean up:** half as many satellites. Then every number in the formula is half as large. With half the mass, each satellite still makes 59% of the pieces.
- **The rule of five years:** about 590 km.
- **A sail:** in 18 years instead of 108. The total area is 60 m², six times as much, so it falls six times as fast.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The collision of 2009:** [2009 satellite collision](https://en.wikipedia.org/wiki/2009_satellite_collision) on Wikipedia.
- **How many satellites there are:** [Space Environment Statistics](https://sdup.esoc.esa.int/discosweb/statistics/) of ESA, 17 November 2026.
- **The junk grows, even without launches:** [Space Environment Report 2026](https://www.esa.int/Space_Safety/Space_Debris/ESA_Space_Environment_Report_2026), ESA.
- **10 km/s, and how long junk stays:** [Orbital debris FAQ](https://www.nasa.gov/odpo/faqs/), NASA.
- **40 joules per gram, and the number of pieces:** the NASA Standard Breakup Model, as in [Investigating the risks of debris-generating ASAT tests](https://arxiv.org/abs/2111.12196).
- **The thin air:** S. Frey, C. Colombo and S. Lemmens, [Extension of the King-Hele orbit contraction method](https://arxiv.org/abs/1905.07972), table 3.
- **Starlink:** [Data Center Dynamics](https://www.datacenterdynamics.com/en/news/starlink-announces-lowering-of-9300-satellite-constellation-in-bid-for-space-safety-after-another-near-miss/), January 2026.
- **Kessler:** [Kessler syndrome](https://en.wikipedia.org/wiki/Kessler_syndrome) on Wikipedia.

**Next:** [The student who asked](../20_the_student_who_asked/the_student_who_asked.md)
