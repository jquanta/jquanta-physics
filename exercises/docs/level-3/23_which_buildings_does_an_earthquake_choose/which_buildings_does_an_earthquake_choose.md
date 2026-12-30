# Which buildings does an earthquake choose?

**In 1985, an earthquake shakes Mexico City. Most small houses stay up. The tallest tower hardly has a scratch. But hundreds of buildings in between fall down, and many of them are quite new. What did the earthquake have against buildings of ten floors?**

![Three buildings on the same ground. The house of 3 floors stands straight, the building of 10 floors is broken, and the tower of 44 floors stands straight](buildings.svg)

On 19 September 1985, at 7:17 in the morning, the ground broke below the coast of Mexico. Mexico City is 400 kilometers away from there. So far away, an earthquake is normally weak.

But an old lake lies below the center of the city. The Spanish let the water run away, and built on the mud. That mud began to swing like a pudding, back and forth in 2 seconds, again and again. About 10,000 people died. Nobody knows the exact number.

After that, engineers looked at the damaged buildings. How many were almost gone, or completely?

| Floors | Lost |
|---|---|
| 1–2 | 0.9% |
| 3–5 | 1.3% |
| 6–8 | 8.4% |
| 9–12 | **13.6%** |
| More than 12 | 10.5% |

- **Level:** 3, from about 17 years old
- **Physics:** vibrations, resonance, and what changes when something cracks
- **Java:** a simulation in small steps, records, and one method for many questions
- **You get:** the ground of Mexico City, and a building that swings

**Guess first:** the ground swings back and forth in 2 seconds. Which building feels that the most: one of 5, 10 or 20 floors?

## Step 1: a building has a rhythm

Push a tall building, and it swings back and forth in its own rhythm. Engineers have a simple rule for ordinary buildings: a tenth of a second for each floor.

Open `exercises/src/main/java/jquanta/physics/exercises/level3/WhichBuildingsFall.java`, and finish the method `building`. The damping is 5%, for every building. How long does a swing take with 3, 10, 20 and 44 floors?

<details>
<summary>The answer</summary>

0.3, 1.0, 2.0 and 4.4 seconds.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level3/WhichBuildingsFallTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: shake it

We act as if a building is one mass on a spring. If you stand on the ground that shakes, you see three things that work on every kilogram:

- the ground takes off, and the building stays behind: `-quake.at(time)`
- the building pulls itself back: `-stiffness × leans`
- it calms down: `-2 × damping × ω × speed`, with ω = √stiffness

Finish the method `furthest`. Go through the whole earthquake [`LAKE`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level3/WhichBuildingsFall.java#L40) in small steps, and remember how far the building leans at most. For now, `strength` isn't used. How far do buildings of 3, 10, 20 and 44 floors lean?

<details>
<summary>Hint</summary>

In every step, first the acceleration, then the new speed, and then how far it leans, with that new speed. The types of DJUnits are slow in a loop like this. So use plain numbers inside, with `.si`:

```java
double omega = Math.sqrt(stiffness);
double acceleration = -quake.at(time)
        - stiffness * leans
        - 2 * building.damping() * omega * speed;
speed += acceleration * STEP;
leans += speed * STEP;
```

</details>

<details>
<summary>The answer</summary>

| Floors | Leans |
|---|---|
| 3 | 0.2 cm |
| 10 | 3 cm |
| 20 | **99 cm** |
| 44 | 15 cm |

</details>

## Step 3: what a building feels

To pull a building back, its walls and columns must push. Finish the method `felt`: the stiffness times the furthest that it leans. That's an acceleration, so you can compare it with gravity.

Draw `feltChart`. Which building feels the most?

<details>
<summary>What the chart should look like</summary>

![A chart of the push against the number of floors. It starts at 10 percent, has a very sharp peak of 99 percent at 20 floors, and goes down to 3 percent. A line at 12 percent shows what a weak building can take](felt_chart.png)

</details>

<details>
<summary>The answer</summary>

The one of **20 floors**. It swings in 2 seconds, exactly like the ground. The mud moves with 10% of gravity, but this building feels 99%: as if it lies on its side!

A small house does what the ground does: 10%. The tower of 44 floors hardly notices: 3%. It's too slow to join in.

</details>

This is resonance, and it's a nice result. But look at the table again. The most damage was at 9 to 12 floors, and *not* at 20. Scientists had the same problem in 1985. So what's wrong with our building?

## Step 4: let it crack

Our building is made of rubber: it never breaks. A real one cracks. And a building with cracks is *softer*, so it swings more slowly. People measured that afterwards: a damaged building was more than 30% slower than it should be.

The buildings that were badly damaged could take a push of about 12% of their weight, on average: `STRENGTH`.

Now use `strength` in `furthest`. When the building leans further than ever before, its stiffness can't be more than the strength divided by how far it leans. It never gets stiffer again.

1. Finish `furthest` and `damage`. That's how many times further it leans than at its first crack. Below 1, nothing is broken.
2. Say that a building is lost when it leans more than 5 times as far as at its first crack. Which buildings are lost?
3. What happens to the building of 20 floors? And why?

<details>
<summary>Hint</summary>

```java
if (Math.abs(leans) > furthest) {
    furthest = Math.abs(leans);
    stiffness = Math.min(stiffness, strength.si / furthest);
}
```

`damage` divides `furthest` by the lean at the first crack: the strength, divided by the stiffness of the new building.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of the damage against the number of floors. For weak buildings, it jumps from 1 to 16 at 9 floors, and then goes down slowly to below 1 at 29 floors. For stronger buildings, it jumps to more than 6 at 13 floors](damage_chart.png)

`damageChart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

1. The chart above shows it.
2. The buildings of **9 to 16 floors**. That's very close to what really happened!
3. It leans 3 times as far as at its first crack. That's bad, but it still stands. Its cracks save it: it becomes slower than the ground, and gets out of the rhythm.

</details>

A building of 10 floors goes the other way. It swings in 1 second, so at first it's too fast for the ground. Then it cracks, and gets slower: 1.2 seconds, 1.5 seconds, 2 seconds. Every crack brings it *closer* to the rhythm of the mud. It walks into the trap by itself.

## Step 5: a hospital on rubber

In 1985, thirteen large hospitals in Mexico City fell down or were badly damaged, just when they were needed the most. How do you build one that always keeps working?

In Los Angeles, there is a hospital of seven floors that stands on 149 blocks of rubber, many of them with lead inside. The rubber makes it slow: it swings in 1.3 seconds, and not in 0.8. The lead calms it down. In 1994, a strong earthquake came. The hospital stood on hard ground, which shakes much faster than mud: [`HARD_GROUND`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level3/WhichBuildingsFall.java#L42).

1. What does the [`HOSPITAL`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level3/WhichBuildingsFall.java#L45) feel there? And what [`ON_RUBBER`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level3/WhichBuildingsFall.java#L46)?
2. Now put the same hospital in Mexico City, on `LAKE`. Is rubber a good idea there?

<details>
<summary>The answer</summary>

| | Hard ground | Mud of Mexico City |
|---|---|---|
| Without rubber | 115% | 12% |
| On rubber | **15%** | **17%** |

On hard ground, the rubber is wonderful: almost eight times less. On the mud, it makes things worse. There, slower means closer to the rhythm of the ground.

</details>

The real hospital felt about 21% at its roof. Nothing broke, and the doctors just went on with their work.

So there is no building that is safe everywhere. First you have to ask the ground.

## What it means for people

After 1985, Mexico got much stricter rules for buildings on the mud. There, a building must now be able to take a lot more than one on hard ground.

And they built something clever. The mud is far from the coast, and the waves of an earthquake need about a minute to get there. A radio signal is faster. So now there are sensors along the coast, and when they feel something, loudspeakers sound in the whole city. People then have up to a minute to go outside.

The tower of 44 floors, the Torre Latinoamericana, had been through a strong earthquake before, in 1957. Its engineers had done exactly what you did: they measured the ground first. It still stands.

## How sure is this?

- **From real sources:** the table, the 2 seconds, the strength of the buildings, the tenth of a second for each floor, and the rhythm of the hospital.
- **Our choice:** a ground that swings very regularly, with 10% of gravity. The real ground reached 17% for a moment, but most of its swings were smaller. With our 10%, a building of 20 floors feels as much as in calculations with the real measurement: about 100%.
- **Our choice too:** the 5 times. If you take 4 or 6, the numbers move a bit, but the middle stays the worst.
- **Also our choice:** the shaking of the hard ground. The highest value measured at the hospital was 49% of gravity.
- **Too simple:** a real building has many floors that all swing in their own way, and it doesn't soften so neatly.
- **Left out:** buildings that hit each other, weak corners, and floors with only shops and windows. All of them were important in 1985.

## Extra challenges

- **Stronger buildings.** The buildings with only little damage could take almost 17%: `STRONGER`. Which floors are lost now?
- **More damping.** Give the building of 20 floors a damping of 10%. How much does it feel, if it never cracks?
- **A short earthquake.** Let the shaking of the `LAKE` calm down after 10 seconds, and stop after 15. How much does the building of 20 floors feel now?
- **Softer rubber.** Can you make a hospital that is safe on the mud, with rubber? How slowly must it swing?

<details>
<summary>The answers</summary>

- **Stronger buildings:** only 13 to 15 floors.
- **More damping:** 50% instead of 99%. That's why towers in earthquake countries have dampers.
- **A short earthquake:** 72%. A swing needs time to grow. The long shaking made it so bad in Mexico City.
- **Softer rubber:** if it swings in 4 seconds, it feels only 4%. But then it also moves far. There must be room around it.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The table, the strength, and the slower building:** L. Esteva, [Earthquake engineering research and practice in Mexico after the 1985 earthquakes](https://bulletin.nzsee.org.nz/index.php/bnzsee/article/download/373/358), 1987. It also says that a building of 2 seconds feels about 100%.
- **The 2 seconds, the 17%, and the tenth of a second:** J. Beck and J. Hall, [Engineering features of the recent Mexican earthquake](https://calteches.library.caltech.edu/3478/1/Beck.pdf), 1986.
- **The people, the hospitals, the tower and the alarm:** [1985 Mexico City earthquake](https://en.wikipedia.org/wiki/1985_Mexico_City_earthquake) and [Torre Latinoamericana](https://en.wikipedia.org/wiki/Torre_Latinoamericana) on Wikipedia.
- **The hospital on rubber:** [a study](https://conservation.ca.gov/cgs/documents/program-smi/seminar/SMIP25-P5-Paper-by-Nagarajaiah-a11y.pdf) of its measurements, and [the American geological survey](https://pubs.usgs.gov/publication/70018989).

**The same idea, with people instead of the ground:** [Why do soldiers break step on a bridge?](../../level-2/23_why_do_soldiers_break_step/why_do_soldiers_break_step.md)

**Next:** [Why do they dig a tunnel too large?](../24_why_do_they_dig_a_tunnel_too_large/why_do_they_dig_a_tunnel_too_large.md)
