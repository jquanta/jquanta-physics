# Why do they dig a tunnel too large?

**The longest railway tunnel in the world goes straight through the Alps. In one place, the workers dig it 70 centimeters too large on every side, on purpose. They know that the mountain will push it to the right size. Why don't they just push back?**

![The tunnel in cross-section. The hole is 13 meters wide. Around it, the rock is broken up to 24 meters from the middle. Arrows show that the rock comes in 70 centimeters on every side](tunnel.svg)

The Gotthard Base Tunnel is 57 kilometers long, and there are up to 2,300 meters of mountain above it. The rock there is 45 degrees Celsius. It took 17 years to build, and nine workers died.

Most of the rock is hard granite. But at Sedrun, 800 meters deep, the mountain was crushed long ago, when the Alps were made. There, you could pull pieces out of the wall with your hands.

- **Level:** 3, from about 17 years old
- **Physics:** pressure in the ground, and forces in balance around a hole
- **Java:** a calculation that walks into the mountain in small steps, and a search
- **You get:** the numbers of the rock

**Guess first:** at 500 meters deep, the wall of a tunnel in this rock comes in 25 centimeters. How far does it come in twice as deep, if you push back just as hard: about 35 centimeters, 50 centimeters, or more than a meter?

## Step 1: the weight of a mountain

At a depth of 800 meters, the rock carries everything above it:

**pressure = density × gravity × depth**

Open `exercises/src/main/java/jquanta/physics/exercises/level3/ATunnelThatShrinks.java`, and finish the method `pressure`. How large is it at 800 meters, and at 2,300 meters?

<details>
<summary>The answer</summary>

20.8 and 60 megapascals. Ordinary concrete is crushed at about 40.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level3/ATunnelThatShrinksTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: now make a hole

The rock pushes from all sides. If you take a piece away, the rock around the hole must carry what that piece carried. The force flows around the hole, like water around the pillar of a bridge.

There is a beautiful rule for a round hole. Two pressures work on a stone next to it: one toward the hole (*inward*), and one along the edge of the hole (*around*).

**inward + around = 2 × pressure of the mountain**

At the wall of an empty tunnel, nothing pushes inward. So `around` is two times the pressure of the mountain!

How much can the crushed rock of Sedrun take? If nothing holds it from the side, only 0.96 megapascals: `ALONE`. But if something does hold it, it gets stronger very quickly. For every megapascal from the side, it can take 2.56 more: `HELP`. You know this from a pack of coffee: with the air sucked out, it's as hard as a brick.

Finish the method `strength`. Compare it with what the rock at the wall must carry.

<details>
<summary>The answer</summary>

It must carry 42 megapascals, and it can take 0.96. Even if you help it with 1 megapascal, it can only take 3.5. So the rock breaks.

</details>

## Step 3: how far does it break?

The picture at the top says 24 meters. Now you find out where that number comes from.

Rock that is broken isn't gone. It still pushes as hard as it can, and it holds the rock behind it. So every layer is a bit stronger than the one before. Somewhere in the mountain, it's strong enough.

Walk from the wall into the mountain, in steps of 1 millimeter. Broken rock pushes `around` with exactly its strength. And a ring stays in balance if

**inward grows by (around − inward) ÷ radius × step**

Stop when the rule of step 2 is true. There, the rock isn't broken anymore. Finish the method `edge`. How large is the broken ring if you push back with 0, 1 and 5 megapascals?

<details>
<summary>Hint</summary>

Use plain numbers in the loop. At the wall, `inward` is what the tunnel pushes back.

```java
while (inward + around < twoTimes) {
    inward += (around - inward) / radius * STEP;
    radius += STEP;
    around = // the strength, with this inward
}
```

</details>

<details>
<summary>The answer</summary>

| Push back | Broken up to |
|---|---|
| 0 MPa | 44 m |
| 1 MPa | **24 m** |
| 5 MPa | 11 m |

This is from the middle of the tunnel, and the hole itself is 6.5 meters. So with 1 megapascal, more than 17 meters of rock are broken on every side.

</details>

The mountain mostly carries itself! The tunnel only pushes back with 1 megapascal, and the mountain pushes with 21. The broken ring does the rest.

## Step 4: how far does it come in?

The rock at the edge moves inward, because the pressure there got lower:

**1.3 × (pressure − inward) ÷ stiffness × radius of the edge**

All the broken rock behind the wall wants to go through a smaller and smaller ring. So the wall moves more than the edge. And broken rock needs more room than whole rock. For both together, multiply by

**(radius of the edge ÷ radius of the hole) to the power of 1.3**

That power is `LOOSER`. (The other 1.3 is another number that is just the same by chance. It tells you how rock gets thicker when you squeeze it.)

Finish the method `comesIn`. How far does the wall come in, 800 meters deep? Try 0, 0.5, 1, 2 and 5 megapascals.

<details>
<summary>What the chart should look like</summary>

![A chart of how far the rock comes in against how hard the tunnel pushes back. The line falls steeply from 1.5 meters at 0.4 megapascals to 0.4 at 2, and then slowly. It passes the extra room of 0.7 meters at 1.1 megapascals](rock_chart.png)

`chart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

| Push back | Comes in |
|---|---|
| 0 MPa | 3.2 m |
| 0.5 MPa | 1.3 m |
| 1 MPa | **0.76 m** |
| 2 MPa | 0.38 m |
| 5 MPa | 0.12 m |

</details>

## Step 5: push back, or give way?

Look at the chart. If you only allow a few centimeters, you must push back incredibly hard. But the more the rock may come in, the less it pushes. It gets tired of pushing.

1. Finish the method `support`: how hard must you push back, if there is so much room? Search in steps of 0.05 megapascals.
2. Finish the method `thickness`: how thick is a ring of concrete that can push so hard? It's the radius × the pressure ÷ the strength of the concrete.
3. Compare 10, 30 and 70 centimeters of room, with concrete of 40 megapascals.

<details>
<summary>The answer</summary>

| Room | Push back | Concrete |
|---|---|---|
| 10 cm | 5.8 MPa | 95 cm |
| 30 cm | 2.4 MPa | 40 cm |
| 70 cm | **1.1 MPa** | 20 cm |

</details>

And that ring of thick concrete must be ready *right away*, while the rock is already moving. That's impossible. So the engineers did something else. They put steel arches in the tunnel, made of pieces that can *slide* into each other. When the mountain pushes too hard, the arches get smaller, and they keep pushing back with about 1 megapascal.

The rock came in, slower and slower, until it stopped. Only then, they made the real wall of concrete. And because they had dug 70 centimeters too much, there was still enough room for the trains.

## Step 6: are we right?

Kalman Kovári, a professor from Zurich who worked on this tunnel, published some results for the same rock. Compare them with yours.

| Depth | Push back | Kovári |
|---|---|---|
| 500 m | 1 MPa | 0.25 m |
| 500 m | 2 MPa | 0.15 m |
| 1,000 m | 1 MPa | 1.2 m |
| 1,000 m | 2 MPa | 0.6 m |

<details>
<summary>The answer</summary>

0.25, 0.12, 1.3 and 0.64 meters. That's close! And the most important thing is the same, and it answers the question at the start: twice as deep is not twice as bad, but five times.

</details>

## What it means for people

The idea of giving way is old. Miners knew it: they put wooden poles in their tunnels that were crushed slowly. An engineer wrote it down in 1914: with every millimeter that the mountain moves, it pushes less.

Through the Gotthard, there are now about 130 to 160 trains on a working day, and most of them carry goods. Without the tunnel, many of those goods would go through the mountains in trucks. And from Zurich to Milan, you're an hour faster.

## How sure is this?

- **From real sources:** the strength and the stiffness of the rock, the depth, the hole of 13 meters, the 70 centimeters, and the 1 megapascal of the arches.
- **Our choice:** `LOOSER` is 1.3, because the answers then fit those of Kovári. He used another number and a better calculation. So step 6 isn't a completely honest test: only the depth and the push are.
- **Our choice too:** 2,650 kilograms for each cubic meter of rock.
- **Too simple:** a round tunnel in rock that is the same everywhere. Real rock has layers, and sometimes one side came in much more.
- **Left out:** water in the rock, and time. The real rock kept moving for a long time.

## Extra challenges

- **Too deep.** What happens in this rock at 2,300 meters, with 1 megapascal? What does your answer mean?
- **Not deep at all.** At which depth does nothing break, even with an empty hole?
- **Extra work.** How many cubic meters of rock did they dig too much, for every meter of tunnel? Without the extra room, the hole has a radius of 5.8 meters.

<details>
<summary>The answers</summary>

- **Too deep:** about 10 meters, and that's more than the radius of the hole. So the tunnel closes completely. Luckily, the rock at that depth was hard.
- **Not deep at all:** 18 meters.
- **Extra work:** 27 cubic meters, two trucks full for every meter.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The rock, the 70 centimeters, the results of step 6, and the engineer of 1914:** K. Kovári, [about tunnels that give way](https://www.solexperts.com/files/downloads/kov_dmwys_09-1654.pdf), 2009.
- **The arches of 1 megapascal:** [Solexperts](https://www.solexperts.com/files/downloads/P160_Tunnelling_Squeezing_Rock-Yielding-6366.pdf).
- **Digging at Sedrun:** [Tunnels and Tunnelling](https://www.tunnelsandtunnelling.com/analysis/deep-down-and-squeezed-tight-at-sedrun/).
- **The length, the depth, the workers and the trains:** [Gotthard Base Tunnel](https://en.wikipedia.org/wiki/Gotthard_Base_Tunnel) on Wikipedia.

**More structures:** in [How do you build a dome with nothing below it?](../../level-2/24_how_do_you_build_a_dome_with_nothing_below_it/how_do_you_build_a_dome_with_nothing_below_it.md), a ring of bricks holds itself up as well.

**Next:** [When does a wind turbine get tired?](../25_when_does_a_wind_turbine_get_tired/when_does_a_wind_turbine_get_tired.md)
