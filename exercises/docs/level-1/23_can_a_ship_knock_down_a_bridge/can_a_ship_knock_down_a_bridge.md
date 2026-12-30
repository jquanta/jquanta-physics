# Can a ship knock down a bridge?

**In 2024, a ship without power drifts toward a bridge in Baltimore, no faster than somebody on a bike. A few seconds after it touches one pillar, the whole middle of the bridge is in the water. How can something so slow be so strong?**

![From above, a ship sails toward the pillar of a bridge. Below it are two bars: the ship pushes with 102 meganewtons, and the pillar could take 24.5](ship.svg)

The Dali was 300 meters long, and full of containers. It left the port of Baltimore in the night of 26 March 2024. Four minutes before the bridge, all the lights went out, and nobody could steer anymore. One small wire had come loose.

The people on the ship did what they could. They called on the radio, and the police closed the road on both sides, less than a minute before the ship hit the pillar. That saved many lives. But there were eight people at work on the bridge, to repair holes in the road. Six of them died.

- **Level:** 1, from about 13 years old
- **Physics:** energy, force, and the room that you need to stop
- **Java:** your own methods, a `while` loop, and a `for` loop
- **You get:** the ship, the pillar, and a rule that engineers use

**Guess first:** how many cars at 100 kilometers per hour have as much energy as this slow ship? 10, 100 or 1,000?

## Step 1: slow, but heavy

Something that moves has energy:

**energy = ½ × mass × speed × speed**

The ship and its containers had a mass of 112,383 tons: [`DALI`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/CanAShipKnockDownABridge.java#L15). Its speed was 6.4 knots: [`SPEED`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/CanAShipKnockDownABridge.java#L19). That's 12 kilometers per hour.

Open `exercises/src/main/java/jquanta/physics/exercises/level1/CanAShipKnockDownABridge.java`.

1. Finish the method `energy`. How much energy did the ship have, in megajoules? That's `energy.si / 1000000`.
2. How much has a [`CAR`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/CanAShipKnockDownABridge.java#L20) on the [`HIGHWAY`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/CanAShipKnockDownABridge.java#L21)?
3. How many cars is one ship?

<details>
<summary>Hint</summary>

Multiply one by one. At the end, tell Java that it's an energy, in joules:

```java
return mass.multiply(speed).multiply(speed)
        .scaleBy(0.5).as(Energy.Unit.J);
```

</details>

<details>
<summary>The answer</summary>

1. 609 megajoules.
2. 0.58 megajoules.
3. About **1,050 cars** on the highway, all at the same moment.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level1/CanAShipKnockDownABridgeTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: how hard does it push?

When a ship hits something hard, its front is crushed. Scientists did tests with that, and engineers made a rule from it:

**force in meganewtons = 0.12 × speed × √(cargo in tons)**

The speed is in meters per second. The cargo is everything that the ship carries, without the ship itself: 66,229 tons, [`CARGO`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/CanAShipKnockDownABridge.java#L17).

1. Finish the method `push`. How hard did the ship push?
2. The pillar could take 24.5 meganewtons: [`PILLAR`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/CanAShipKnockDownABridge.java#L23). How many times too much was it?
3. Finish the method `room`: the energy divided by the force. That's how far the ship still goes while it stops. How far is the front pushed in?

<details>
<summary>Hint</summary>

`cargo.si` is in kilograms, `speed.si` is in meters per second, and `Math.sqrt` gives you the square root. The method `meganewtons` makes a force of a number.

</details>

<details>
<summary>The answer</summary>

1. **102 meganewtons.** That's the weight of 10,000 tons, sideways.
2. 4.2 times too much.
3. 6 meters.

</details>

The bridge didn't have a chance. And it was a bridge in which every part needs the other parts. If one pillar goes, everything goes.

## Step 3: a safe speed

How slow must this ship be, so that the pillar is still standing afterwards? Finish the method `safeSpeed`. Start at 0, and go 0.1 knots faster every time, until the pillar would break.

<details>
<summary>Hint</summary>

```java
double knots = 0;
while (push(cargo, knots(knots + 0.1)).le(PILLAR)) {
    // A bit faster
}
return knots(knots);
```

`le` means "less than or equal to".

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of the force at every speed. The line of the Dali is above the strength of the pillar from 1.5 knots. A ship with a tenth of the cargo gets there at almost 5 knots](push_chart.png)

`chart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

**1.5 knots.** That's less than 3 kilometers per hour, slower than you walk.

</details>

No large ship can sail so slowly, because then it can't steer. So the bridge needs help.

## Step 4: give it room

An airbag doesn't take away your energy. It gives you more room to stop, so the force is smaller. A bridge can have an airbag too: an island of rocks around the pillar, or a wall that gives way.

1. The force may not be more than the pillar can take. How much room does the ship need to stop? You already have the method for it.
2. When the lights went out, the ship still had a speed of 8.9 knots. How much room does it need then?

<details>
<summary>The answer</summary>

1. **25 meters.**
2. 48 meters. The ship isn't even 1.5 times as fast, but it needs twice as much room.

</details>

This bridge had some protection: a wooden and concrete edge, and four round concrete islands. But they were small, and they stood 150 meters away. The ship passed between them, and didn't touch one.

## Step 5: was it bad luck?

A ship that loses its power right there, right then: isn't that just bad luck?

Engineers can calculate the chance. They look at how many ships pass, how large they are, and how often something goes wrong. Important bridges in the United States must follow this rule: the chance that a ship destroys the bridge may not be more than 1 in 10,000 every year. That's [`RULE`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/CanAShipKnockDownABridge.java#L27).

After the accident, they did it for this bridge. The chance was almost 30 times as large: 0.3% each year, [`KEY_BRIDGE`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/CanAShipKnockDownABridge.java#L26). That still sounds small.

The bridge stood there for 47 years. Finish the method `chance`: how large is the chance that it goes wrong *at least once* in all those years? And in 100 years?

<details>
<summary>Hint</summary>

First calculate the chance that nothing happens. Every year, you multiply it by the chance that it goes well:

```java
double nothingHappens = 1;
for (int year = 1; year <= years; year++) {
    // One more year goes well
}
return 1 - nothingHappens;
```

</details>

<details>
<summary>The answer</summary>

| Years | This bridge | By the rule |
|---|---|---|
| 47 | **13%** | 0.5% |
| 100 | 26% | 1% |

</details>

So it wasn't only bad luck. It was almost like throwing one die, and hoping that it isn't a six.

## What it means for people

Did nobody know? In 1980, another container ship had hit the *same pillar*. It was ten times lighter, and the bridge stayed up. But the ships became larger and larger. And in the same year, a ship knocked down a bridge in Florida, and 35 people died.

After that, the rule was made. New bridges must follow it. Old bridges didn't have to be calculated again, and nobody told the government that it hadn't been done here. The investigators then wrote to the owners of 68 other bridges: please calculate yours.

The bridge in Florida was built again, with islands of rocks and 36 round towers of concrete around it. Baltimore gets a new bridge too, with better protection. It will be ready at the end of 2030, or later.

## Do it for real

Let a toy car roll down a plank against an egg. Then put a sponge in front of the egg. How thick must the sponge be? And what do you need if the car is twice as fast?

## How sure is this?

- **From real sources:** the mass, the cargo and the speed of the ship, the strength of the pillar, and the chance.
- **The same answer:** the investigators found a force of more than four times what the pillar could take. They used the same rule.
- **Only a rule:** the real force goes up and down while the ship is crushed. Nobody measured it.
- **Too simple:** in step 4, we act as if the island pushes back equally hard all the time.
- **Left out:** the ships of today are larger than those of 1977. So the chance wasn't the same in all those 47 years.

## Extra challenges

- **A smaller ship.** How hard does a ship with a tenth of the cargo push, at the same speed? Is that a tenth of the force?
- **Twice as fast.** How much more room does the Dali need at 12.8 knots?
- **68 bridges.** Suppose that they all follow the rule. How large is the chance that at least one of them is destroyed in the next 10 years? Your method `chance` can do this too, if you use it twice.

<details>
<summary>Some answers</summary>

- **A smaller ship:** 32 meganewtons, almost a third. That's still too much for the pillar. The ship of 1980 destroyed the edge around the pillar, but only scratched the pillar itself. So the edge took a part of the blow, and the ship was probably slower.
- **Twice as fast:** four times as much room.
- **68 bridges:** 7%. A small chance, many times, isn't small.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The ship, its speed, the force, the pillar and the wire:** [the report](https://www-s.ntsb.gov/investigations/AccidentReports/Reports/MIR2540.pdf) of the National Transportation Safety Board, 2025.
- **The chance, the round islands, the ship of 1980 and the 68 bridges:** [their earlier report](https://safety4sea.com/wp-content/uploads/2025/03/NTSB-Bridges-Vessel-Strikes-2025_03.pdf), 2025.
- **The radio call and the police:** the same report, and [Francis Scott Key Bridge collapse](https://en.wikipedia.org/wiki/Francis_Scott_Key_Bridge_collapse) on Wikipedia.
- **The new bridge:** [WBAL-TV](https://www.wbaltv.com/article/key-bridge-rebuild-contract-2027-timeline-baltimore/71630294), 2026.
- **The bridge in Florida:** [Sunshine Skyway Bridge](https://en.wikipedia.org/wiki/Sunshine_Skyway_Bridge) on Wikipedia, and [WUSF](https://www.wusf.org/transportation/2024-03-29/sunshine-skyway-structural-protections-not-present-baltimore) about the protection.

**The same idea, in a car:** [The airbag](../../level-2/6_the_airbag/the_airbag.md).

**Next:** [How old is the mummy?](../../level-2/1_how_old_is_the_mummy/how_old_is_the_mummy.md), the first exercise of level 2.
