# Dry a lake with windmills

**Around 1608, builders promised to dry a whole lake with 16 windmills. Could that work?**

![Three windmills in a row. Each one lifts the water 1.5 meters higher, from the lake to the canal](windmills.svg)

The lake was the Beemster, north of Amsterdam. Today it's land, with farms, roads and villages, and it's on the World Heritage List.

- **Level:** 2, from about 15 years old
- **Physics:** energy, power, and the wind
- **Java:** small methods, a simulation day by day, and searching
- **You get:** an empty file

**Guess first:** how many windmills did they need in the end? Were 16 enough, or did they need about 25, or more than 40?

## The lake

| | |
|---|---|
| Area | 72 km² |
| Depth of the water | 3.5 m |
| The canal around the lake | 1 m higher than the water |
| What one windmill can lift | 50 m³ per minute, at most 1.5 m high |
| The wind is right | 25% of the time |

If there is too little wind, a windmill stands still. If there is too much, it would break, so the miller stops it.

## Step 1: how strong is a windmill?

1. How much power does a windmill need to lift 50 m³ of water per minute, 1.5 meters high?
2. The sails make a circle of 27 meters wide. How much power does the wind bring through that circle, at 8 m/s?
3. Which part of the wind does the windmill use?

Look in [`Dynamics`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/mechanics/Dynamics.java) and [`Material`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/matter/Material.java). For the second question, think of all the air that flies through the circle in one second. How much mass is that? And how much energy does it have?

<details>
<summary>Hint: how much air?</summary>

In one second, the air moves 8 meters. So a cylinder of air goes through the circle: 27 meters wide and 8 meters long.

</details>

<details>
<summary>The answer</summary>

1. 12 kW.
2. 180 kW.
3. About 7%. A modern wind turbine does a lot better. But it can never use everything: then the air would stand still behind it, and there would be no room for new wind. The limit is 59%.

</details>

What happens if the wind blows twice as hard?

<details>
<summary>The answer</summary>

The wind then brings **8 times** as much power. There is twice as much air, and every kilogram has 4 times as much energy.

</details>

## Step 2: windmills in a row

At the end, the water must go up 4.5 meters: 3.5 meters of lake, and 1 meter more to the canal. But one windmill can lift it only 1.5 meters.

The solution is to put them in a row. The first windmill lifts the water to a small basin. The second one lifts it from there, and so on. The man who thought of this was the engineer **Simon Stevin**.

So three windmills in a row move just as much water as one. They only lift it higher.

Suppose that all windmills stand in rows of three. How many years does it take to empty the lake with 16 windmills? And with 43? Forget the rain for now.

<details>
<summary>Hint: whole rows</summary>

With 16 windmills, you have 5 rows of three, and one windmill that can't do anything. Java does that for you: `16 / 3` is 5, if both are an `int`.

</details>

<details>
<summary>The answer</summary>

- **16 windmills:** 7.7 years.
- **43 windmills:** 2.7 years.

</details>

## Step 3: day by day

You can do better. In the beginning, the water is high, and one windmill is enough to lift it. Only when the lake gets emptier, you need rows of two, and later of three.

Simulate the lake, day by day. Each day, calculate how high the water must go, how long the rows must be, and how much water leaves the lake.

<details>
<summary>The answer</summary>

- **16 windmills:** 5.7 years.
- **43 windmills:** 2.1 years.

</details>

## Step 4: it rains

In the Netherlands, more water falls from the sky than evaporates. Suppose that it's 30 centimeters more each year, also on your lake. Add that to your simulation, and draw how much water is left, with [`SimpleChart`](../../drawing_a_chart.md).

So, could the builders do it with 16 windmills?

<details>
<summary>What the chart should look like</summary>

![With 43 windmills, the lake is empty after less than 1000 days. With 16, the line gets flatter and flatter, and it takes almost 5000 days](windmills_chart.png)

</details>

<details>
<summary>The answer</summary>

- **16 windmills:** 13.5 years!
- **43 windmills:** 2.6 years.

With few windmills, most of what they pump out is rain that fell in the meantime. Look at the line for 16: it gets flatter each time the rows get longer.

In real life, the builders soon found out that 16 was not enough. First the plan grew to 25, and in the end there were **43 windmills**.

And how long did it take? In January 1610, when part of the bottom was already dry, a storm broke the dike, and the lake filled up again. They started over, and about two years later, the lake was empty. Your program is close!

</details>

## Step 5: how many do you need?

Write a method that finds how many windmills you need to dry the lake within a certain time. Try 5 years, 3 years and 1 year.

And how many do you need to *keep* it dry, when the lake is empty?

<details>
<summary>The answer</summary>

- **5 years:** 27 windmills.
- **3 years:** 39.
- **1 year:** 96.
- **To keep it dry:** 12, four rows of three.

In real life, a map from 1640 shows **51 windmills** around the Beemster, and by then the lake had been dry for 28 years. Why so many more than 12? Because rain doesn't fall equally over the year. In a wet winter week without wind, the water still has to go somewhere. Water also comes up through the ground.

</details>

## How sure is this?

- **From history:** the 16, 25, 43 and 51 windmills, the area, 1.5 meters for each windmill, windmills in a row, and the wind that is right for a quarter of the time.
- **Not sure:** the 43. Old maps and papers don't agree, and another source says 42. For your program, that hardly matters: both make 14 rows of three.
- **Our choice:** all rows are three windmills long, and the sails are 27 meters wide. The sources say "over 25 meters" for the windmills of the Beemster. Also our choice: the depth of 3.5 meters, the canal that is 1 meter higher, and 30 centimeters of rain. The 50 m³ per minute is rounded: a windmill of this size can lift 60 to 70 m³ a bit more than 1 meter, which takes about the same power.
- **Left out:** the storm, the seasons, the water that comes up through the ground, and windmills that break.

## Extra challenges

- **A broken dike:** you have 43 windmills. Let the lake fill up again after one year. When is it dry now?
- **Seasons:** let all the rain fall in the winter half of the year. How many windmills keep the land dry then?
- **An electric pump** of 100 kW works day and night. Suppose that it uses 70% of its power to lift water. How long does it need for the whole lake?

<details>
<summary>Some answers</summary>

- **A broken dike:** 3.6 years after the start: the first year was for nothing.
- **An electric pump:** it needs about 3 years, if you forget the rain. So 43 windmills together are stronger than that pump, even if they stand still most of the time!

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The 16, 25 and 43 windmills, and the area:** [The Beemster Polder](https://www.flevolandsgeheugen.nl/page/12584/the-beemster-polder---unesco-world-heritage-site), and the [Canon of the Netherlands](https://www.canonvannederland.nl/en/beemster).
- **Stevin, 1.5 meters, and the right wind:** [Discharge from polders by windmills](https://www.flevolandsgeheugen.nl/page/12815/discharge-from-polders-by-windmills).
- **The 42 windmills, and the 51 on the map of 1640:** the [nomination of the Beemster](https://whc.unesco.org/uploads/nominations/899.pdf) for the World Heritage List, page 22.
- **How much a windmill lifts:** [Poldermolen](https://nl.wikipedia.org/wiki/Poldermolen) on the Dutch Wikipedia.
- **The years, and the storm:** [Beemster](https://en.wikipedia.org/wiki/Beemster) on Wikipedia, and the [water board](https://en.hhnk.nl/de-beemster).
- **The limit of 59%:** [Wind power](https://en.wikipedia.org/wiki/Wind_power) on Wikipedia.

**Next:** [A finger in the dike](../10_a_finger_in_the_dike/a_finger_in_the_dike.md).
