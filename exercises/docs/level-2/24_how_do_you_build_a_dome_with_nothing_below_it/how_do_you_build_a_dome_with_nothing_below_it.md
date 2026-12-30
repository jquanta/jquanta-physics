# How do you build a dome with nothing below it?

**In 1418, the cathedral of Florence has a hole in its roof of 45 meters wide. Everybody knows how to build a dome: first you fill the space with wood, and then you lay the bricks on it. But so much wood doesn't exist. Then a goldsmith says: I don't need any wood. How can wet bricks hang above a hole?**

![A dome with a point, cut through the middle. At the bottom, the bricks lie flat. Higher up, they slope more and more, to 63 degrees at the top. From 13 meters high, a loose brick slides off](dome.svg)

The goldsmith was Filippo Brunelleschi. People thought that he was crazy, and he didn't want to tell his secret. But he got the work. In 1436, after 16 years, his dome was ready. More than 4 million bricks are in it, and it's still the largest dome of brick or stone in the world.

- **Level:** 2, from about 15 years old
- **Physics:** friction, forces in balance, and a ring that is pulled apart
- **Java:** a sum in small steps, and types that keep your units right
- **You get:** the shape and the mass of the dome

**Guess first:** at the bottom, the dome pushes its walls outward. An iron ring could hold it together. How thick must that ring be? As thick as a finger, an arm, or a tree?

## The science: a slope, and a ring

Two things matter here.

- **A brick on a slope slides** when the slope is too steep for the friction. That happens when the tangent of the slope is larger than the friction.
- **A ring that is squeezed can't fall in.** Stand in a circle with your friends, shoulder to shoulder, and lean inward together. Nobody falls, because everybody holds everybody. But if one person is missing, it goes wrong.

## Step 1: when does a brick slide?

The dome is a *pointed fifth*. Each half is a part of a circle, with a radius of 4/5 of the width. The bricks always point to the middle of that circle, so they slope more and more on the way up. `DOME.height(slope)` and `DOME.fromTheMiddle(slope)` tell you where the bricks have a certain slope.

Open `exercises/src/main/java/jquanta/physics/exercises/level2/ADomeWithNothingBelow.java`.

1. How high are the bricks that slope 30 degrees? How far are they from the middle? And at the top, at `DOME.steepest()`?
2. Finish the method `slides`. On wet mortar, we use a friction of 0.4: `FRICTION`. At which slope does a brick start to slide? How high is that?

<details>
<summary>Hint</summary>

The tangent of the slope is 0.4. `Math.atan` goes the other way around, and gives you an angle in radians.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of the slope of the bricks. It goes from 0 degrees at the bottom to 63 degrees at 32 meters. A flat line at 22 degrees shows where a brick starts to slide, and the lines cross at 13 meters](slope_chart.png)

`slopeChart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

1. At 30 degrees: 18.0 meters high, and 17.7 meters from the middle. At the top, the slope is 63 degrees, and it's 32.0 meters high.
2. At **21.8 degrees**, and that is **13.4 meters** high.

</details>

So for the first 13 meters, nobody needs a secret. You just lay the bricks. After that, there are still almost 19 meters to go.

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level2/ADomeWithNothingBelowTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: close the ring

We lay one layer of bricks, all around. The bricks want to slide in. But when the ring is closed, they push against each other, just like your friends in the circle.

How hard? One meter of the layer has a weight. To hold it on its slope, something must push against it with

**weight × tan(slope − the slope at which it slides)**

In a closed ring, the other bricks do that. The ring is then squeezed with *that force on every meter × the distance to the middle*.

1. Finish the method `hold`, for one meter of the layer. The layer is `LAYER` high and `SHELL` wide.
2. Finish the methods `squeeze` and `pressure`. How hard are the bricks squeezed at 30, 45 and 60 degrees?
3. How long is the ring at the place where the bricks begin to slide? How many bricks is that?

<details>
<summary>The answer</summary>

1. This is the second column of the table.
2. The hardest at 45 degrees:

| Slope | One meter needs | The ring is squeezed with | Pressure |
|---|---|---|---|
| 30° | 288 N | 5.1 kN | 46 kPa |
| 45° | 855 N | 10.2 kN | 93 kPa |
| 60° | 1,570 N | 7.1 kN | 64 kPa |

3. **125 meters**, and that's 368 bricks next to each other.

</details>

93 kPa is nothing for a brick: about as much as a wall of 5 meters high does to its lowest bricks. So a closed ring is very safe, and you can stand on it to lay the next one.

The problem is the ring that is *not* closed yet. Until the last brick is in, hundreds of bricks want to slide down.

## Step 3: the secret

Here is what Brunelleschi did. Now and then, he put a brick upright, so that it stuck out above the layer. The next layer had an upright brick right beside it, and so on. Together, they make a line that climbs around the dome: a **herringbone**.

The upright bricks are stuck in the finished layers below. The flat bricks between two of them can't slide away, because they are locked in, like books between two bookends.

In the dome, there are ten of those lines in each of the eight sides. At the height where the bricks begin to slide, how many bricks lie between two upright ones?

<details>
<summary>The answer</summary>

Between **4 and 5**. So a bricklayer only has to take care of a few bricks, instead of 368. Then that little piece is safe.

</details>

Brunelleschi was not the first. In Iran, builders had used this trick more than three hundred years earlier.

## Step 4: the dome pushes back

Now the dome is ready, and there is another problem. If you put two playing cards against each other, their feet slide apart. A dome does that too.

Take one of the eight sides. Its weight pulls it down and *in*, because its center of mass is closer to the middle than its foot. At the top, the other sides hold it. At the bottom, the wall must hold it. The balance is like that of a ladder against a wall:

**push × height of the dome = weight × (distance of the foot − distance of the center of mass)**

1. Finish the method `centerOfMass(PointedDome dome)`. How far is it from the middle? Go up in small steps of 0.1 degree. A layer far from the middle is longer, so it's also heavier: count each distance as many times as the layer is long.
2. Finish the method `thrust(PointedDome dome)`. How hard does one side push outward? In tons, that is the force divided by 9.81, and by 1,000.

<details>
<summary>Hint</summary>

```java
double mass = 0;
double turning = 0;
for (/* every slope, from the bottom to the top */) {
    double distance = dome.fromTheMiddle(slope).si;
    mass += distance;
    turning += distance * distance;
}
return meters(turning / mass);
```

</details>

<details>
<summary>The answer</summary>

1. 17.9 meters. The foot is at 22.5 meters.
2. **5.0 meganewtons**, or 509 tons. That's like 340 cars that push against each side of the wall.

</details>

Engineers who studied the dome found between 425 and 509 tons. So our simple balance is close.

## Step 5: a ring of iron

You could put a ring of iron around the bottom, like around a barrel. The eight sides push outward, all around. The ring is then pulled apart with

**push of one side × 8 ÷ (2π)**

1. Finish the method `tension`.
2. We ask 100 newtons of every square millimeter of old iron. Finish the method `bar`. How thick is a square bar that can hold it?

<details>
<summary>The answer</summary>

1. 6.4 meganewtons, or 649 tons.
2. **25 by 25 centimeters.** That's a tree, not a finger! In 1420, a ring like that was almost impossible to make.

</details>

He did put rings in the dome: four of large sandstone beams, held together with iron, and one of wood. You can calculate that they were not enough. And it's true: the dome has cracks. In 1984, people counted 493 of them. Most of the push goes into the walls below, which are more than 4 meters thick. They were there before he started.

In Rome, the dome of St. Peter's got cracks as well. In the 18th century, people put extra iron rings around it.

## Step 6: two domes are lighter than one

If you look at it from the outside, you see only half of the secret. There are two domes, one inside the other. Between them is a space of about 1.2 meters, with stairs. You can climb up there.

1. Suppose that he had filled that space with bricks. Finish the method `filling`. How many tons is that?
2. How hard would the ring of step 5 be pulled then?

<details>
<summary>The answer</summary>

1. **8,600 tons**: 30% more. And somebody had to lift all of that, with a machine that was turned by oxen.
2. 8.3 meganewtons, instead of 6.4.

</details>

## What it means for people

For more than a hundred years, the people of Florence had built a cathedral with a hole in it, and nobody knew how to close it. They just trusted that somebody would find a way. The competition for the best idea was open to everybody. The winner wasn't an architect, and he had never built anything so large.

Brunelleschi wrote down almost nothing. So scientists still argue about some of his tricks.

## How sure is this?

- **From real sources:** the shape, the width, the number of herringbones, the space between the domes, and the cracks.
- **Nobody could weigh it:** the numbers go from 25,000 to 37,000 tons. We use 28,600.
- **Our choice:** a friction of 0.4 for wet mortar. Scientists use that number in a model of this dome, but nobody measured it in 1420. With 0.6, bricks begin to slide at 18.5 meters. The 100 newtons for iron is also our choice.
- **Too simple:** our dome is round, and just as thick everywhere. The real one has eight sides with heavy ribs in the corners. The lowest part is of heavier stone.
- **Left out:** the lantern, the small tower on top. It weighs hundreds of tons, and it holds the top together.

## Extra challenges

- **A half ball.** A round dome, like that of the Pantheon in Rome, is half a ball. Make one that is just as wide and just as heavy. From what height do the bricks slide? And how hard does one side push outward?
- **Better mortar.** With which friction could you build the whole dome without any trick?

<details>
<summary>Some answers</summary>

- **A half ball:** already from 8.4 meters, and it pushes outward with 7.4 meganewtons instead of 5.0. So the point is not only there because it's beautiful.
- **Better mortar:** 1.95. That is more like glue.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The shape, the mass, the density, and the push of 425 to 471 tons:** [an article about the cracks and the strength of the dome](https://www.mdpi.com/2076-3417/11/9/4268/htm), Applied Sciences, 2021. The 5.0 meganewtons (509 tons): [a study at MIT](https://dspace.mit.edu/entities/publication/cc216ba1-adba-4556-8406-d9d776f4babe), 2023.
- **The herringbones, the size of the bricks, the 2.2 meters and the friction of 0.4:** [a computer model of the dome](https://core.ac.uk/download/196578981.pdf).
- **How the herringbone works, and the one in Iran:** [Princeton University](https://engineering.princeton.edu/news/2020/05/18/double-helix-masonry-researchers-uncover-secret-italian-renaissance-domes).
- **The space between the domes:** [an article](https://flore.unifi.it/bitstream/2158/1039032/1/The%20Structural%20analysis%20of%20polygonal%20masonry%20domes.%20The%20case%20of%20Brunelleschi%e2%80%99s%20dome%20in%20Florence.pdf) of the University of Florence.
- **The competition, the rings, the 493 cracks and the 25,000 tons:** [Florence Cathedral](https://en.wikipedia.org/wiki/Florence_Cathedral) on Wikipedia, and [National Geographic](https://www.nationalgeographic.com/magazine/article/Il-Duomo).
- **St. Peter's:** [St. Peter's Basilica](https://en.wikipedia.org/wiki/St._Peter%27s_Basilica) on Wikipedia.

**More structures:** [When does the Tower of Pisa fall?](../../level-1/19_when_does_the_tower_of_pisa_fall/when_does_the_tower_of_pisa_fall.md), about a tower that isn't as strong as its ground.

**Next:** [What was rusting inside the bridge?](../25_what_was_rusting_inside_the_bridge/what_was_rusting_inside_the_bridge.md)
