# A finger in the dike

**In a famous story, a boy sees a hole in a dike. He puts his finger in it, and saves the country. Can you really stop the sea with one finger?**

![A dike with the sea on one side. 2 meters below the water, a finger closes a small hole](dike.svg)

- **Level:** 2, from about 15 years old
- **Physics:** pressure and force in water
- **Java:** adding up many thin layers
- **You get:** an empty file

**Guess first:** how hard must the boy push? As hard as for a cup of tea, a bucket of water, or a car?

## The physics: the deeper, the harder

All water above you presses on you. So the deeper you go, the higher the pressure. And pressure is a force on an area:

**force = pressure × area**

## Step 1: the finger

The hole is round and 1.5 centimeters wide. It's 2 meters below the surface of the sea. How hard does the water push against the finger?

Look in [`Fluids`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/matter/Fluids.java) for the pressure, and in [`Material`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/matter/Material.java) for the density of seawater.

<details>
<summary>The answer</summary>

3.6 N. That's less than the weight of 400 grams, so a cup of tea was a good guess. He can easily do it!

</details>

Suppose you can push with both hands with 300 N. How wide can the hole be?

<details>
<summary>The answer</summary>

About 14 centimeters. If the hole is twice as wide, the water pushes 4 times as hard.

</details>

## Step 2: the whole ocean

That's strange. There is a whole ocean behind that finger! Suppose the dike is not at the sea, but at a ditch of 3 meters wide, with the same salt water and just as deep. How hard must the boy push then?

Look at your own method. Which numbers does it need?

<details>
<summary>The answer</summary>

Just as hard. Your method asks how *deep* the hole is. It never asks how *big* the sea is.

**Simon Stevin** discovered this, and wrote about it in 1586. It's so surprising that people still call it the *hydrostatic paradox*. The water far away presses as well, but against the water in between, and that pushes back.

</details>

Try it yourself: make holes in a plastic bottle, at different heights, and fill it with water. Which hole has the strongest jet? Does it matter if the bottle is thin or fat?

## Step 3: the whole dike

Now the whole dike. How hard does the sea push against 1 meter of dike, if the water is 4 meters high?

There is a problem: which depth do you use? At the top there is almost no pressure, and at the bottom a lot. So cut the water into thin layers of 1 centimeter. In such a thin layer, the pressure is almost the same everywhere. Calculate the force on every layer, and add them up.

<details>
<summary>Hint: what is the depth of a layer?</summary>

Use the middle of the layer. The first layer is from 0 to 1 cm, so its middle is at 0.5 cm.

```java
Length middle = layer.scaleBy(i + 0.5);
```

</details>

<details>
<summary>The answer</summary>

About 81 kN, as much as the weight of 8 tonnes. And that's for every single meter of the dike.

</details>

Can you find it without cutting? What is the pressure, *on average*?

<details>
<summary>The answer</summary>

The pressure goes up evenly, from 0 at the surface to the highest at the bottom. So the average is the pressure halfway, at 2 meters. Average pressure × area gives exactly the same answer.

</details>

## Step 4: twice as high

Calculate the force for water of 1, 2 and 4 meters high. Draw it, with [`SimpleChart`](../../drawing_a_chart.md). What do you notice?

<details>
<summary>What the chart should look like</summary>

![A line that gets steeper and steeper, from 0 to more than 180,000 newton at 6 meters](dike_chart.png)

5, 20 and 81 kN. Twice as high is **4 times** as hard. There is twice as much wall to push against, and the pressure is twice as high.

</details>

## Step 5: the flood of 1953

In the night of 1 February 1953, a storm pushed the North Sea up to 4.55 meters above its normal level in Vlissingen. At more than 150 places, the dikes broke. More than 1800 people died in the Netherlands.

Was the sea too strong? Calculate it.

1. How hard does the sea push against 1 meter of dike, with 4.55 meters of water?
2. How heavy is 1 meter of dike? Take a dike of sand, 6 meters high and 3 meters wide at the top. Both sides go 3 meters to the side for each meter up. Sand has a density of 1800 kg/m³.

<details>
<summary>The answer</summary>

1. 105 kN.
2. 2200 kN, more than **20 times** as much.

</details>

So the sea can't push such a dike away. Why did the dikes break then?

<details>
<summary>The answer</summary>

Many dikes were too low and too weak. If the water comes over the top, it runs down on the other side, and takes sand with it. The dike gets thinner and thinner, until it breaks. Water can also find a way *through* or *under* a dike, and wash the sand away from the inside.

So the boy with his finger was right to worry. A small hole doesn't stay small.

Your calculation was correct, but it answered the wrong question. That happens to engineers as well! After 1953, the Dutch built the Delta Works, to keep the sea out.

</details>

## How sure is this?

**From real sources:** the height of the water in 1953, and how dikes break.

**Our choice:** the size of the hole, its depth, and the shape and the sand of the dike.

**Left out:**

- **The waves.** They hit the dike again and again, and throw water over the top.
- **The water inside the dike.** Wet sand is weaker than dry sand, because the water carries a part of the weight.
- **The ground below.** If the dike stands on something slippery, it can slide long before the sea is as strong as its weight.

Can a dike really slide away? Yes. In August 2003, a small dike in the Dutch village of Wilnis moved, and the water ran into the streets. There was no storm at all. It had been a very dry summer. This dike was made of peat, and dry peat is very light. So the dike had lost weight, and the water in the canal pushed it aside. By the usual calculations, it had been safe.

So your force is right to within a few percent. But a dike that is heavy enough is not always a safe dike.

## Extra challenges

- **The jet:** the boy pulls his finger out. The water comes out just as fast as a stone that fell 2 meters. (Look in [`Kinematics`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/mechanics/Kinematics.java).) How much water comes through in a night of 10 hours?
- **Fresh water:** a lake on one side, the sea on the other, both 4 meters high. Who pushes harder, and how much?
- **A wall instead of a dike:** a wall of concrete, 4 meters high. How wide must it be, to weigh 3 times as much as the push of the sea?

<details>
<summary>The answers</summary>

- 40 m³, as long as the hole stays the same.
- The sea, 2.4 kN more for each meter.
- 2.6 meters.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The story:** [Hans Brinker, or The Silver Skates](https://en.wikipedia.org/wiki/Hans_Brinker,_or_The_Silver_Skates), an American book from 1865. The writer had never been in the Netherlands when she wrote it.
- **The paradox:** [Simon Stevin](https://en.wikipedia.org/wiki/Simon_Stevin) on Wikipedia.
- **The flood:** [Rijkswaterstaat](https://www.rijkswaterstaat.nl/water/waterbeheer/bescherming-tegen-het-water/watersnoodramp-1953) (in Dutch), and [North Sea flood of 1953](https://en.wikipedia.org/wiki/North_Sea_flood_of_1953) on Wikipedia.
- **How dikes break:** [Levee breach](https://en.wikipedia.org/wiki/Levee_breach) on Wikipedia.
- **The dike of Wilnis:** a [letter of the Dutch government](https://zoek.officielebekendmakingen.nl/kst-27625-38.html) (in Dutch).

**Next:** [Build the solar system](../11_build_the_solar_system/build_the_solar_system.md).
