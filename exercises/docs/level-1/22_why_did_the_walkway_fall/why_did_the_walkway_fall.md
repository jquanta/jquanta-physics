# Why did the walkway fall?

**In 1981, two walkways in a new hotel fall down on a dance floor full of people. Nobody had made a mistake with the steel or the concrete. Somebody had only changed how a rod was attached. Can one nut in the wrong place do that?**

![On the left, one long rod carries two walkways, and each walkway rests on its own nut. On the right, the upper walkway hangs on a short rod, and the lower walkway hangs on a second rod from the beam of the upper one. The upper nut now carries both](walkways.svg)

The Hyatt Regency in Kansas City, in the United States, had a hall that was several floors high. Walkways hung in the air above it, on steel rods. The walkway of the fourth floor hung right above the one of the second floor.

On 17 July 1981, about 1,600 people came to a dance party. Some of them watched from the walkways. At five past seven, the upper walkway came loose, and both fell. 114 people died, and more than 200 were injured.

- **Level:** 1, from about 13 years old
- **Physics:** weight, and forces that are in balance
- **Java:** your own methods, an `enum` with a `switch`, and a `while` loop
- **You get:** the mass of a walkway, and how strong the beams were

Guess first: the change looked very small. How much more did the upper nut have to carry: a tenth more, half more, or twice as much?

## The science: follow the force

Something that hangs still is in balance. All its weight must go up to the ceiling, through beams, nuts and rods. So if you want to know what a nut carries, ask: **what hangs on it?**

Think of two people who hang on a rope.

- If both hold the rope, each pair of hands carries one person.
- If the lower one holds the legs of the upper one, the upper hands carry two people. The rope doesn't notice any difference. The hands do!

## Step 1: one nut, one walkway

A walkway weighs 29,000 kilograms. It has 4 pieces, and every piece hangs on 2 nuts. So 8 nuts share the weight. (Halfway, there are three beams on rods. The two ends of the walkway rest on the building, and we count them as nuts too.)

Open `exercises/src/main/java/jquanta/physics/exercises/level1/WhyDidTheWalkwayFall.java`.

1. Finish the method `weight`: mass × gravity. How heavy is the walkway, in kilonewtons? That's `force.si / 1000`.
2. Finish the method `perNut`. What does one nut carry, when nobody is on the walkway?

<details>
<summary>Hint</summary>

`EARTH_GRAVITY` is ready for you, and in Java too, a mass times an acceleration is a force:

```java
return mass.multiply(EARTH_GRAVITY);
```

</details>

<details>
<summary>The answer</summary>

1. 284 kN.
2. **35.5 kN.** That's the weight of about 3,600 kilograms: three small cars on one nut.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level1/WhyDidTheWalkwayFallTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: two designs

Look at the picture again.

- **One long rod.** This was the plan. The rod goes from the ceiling, through the upper walkway, down to the lower one. Each walkway rests on its own nut.
- **Two short rods.** This was built. The company that made the steel found one long rod difficult: you would need screw thread halfway, and that is easily damaged. So the lower walkway got its own rods, and they hung on the beams of the upper walkway.

Finish the method `upperNut` for both designs. For now, `people` is 0. What does the nut below the upper walkway carry?

<details>
<summary>Hint</summary>

```java
Force oneWalkway = perNut();
return switch (design) {
    case ONE_LONG_ROD -> /* what hangs on this nut? */
    case TWO_SHORT_RODS -> /* and now? */
};
```

</details>

<details>
<summary>The answer</summary>

With one long rod, 35.5 kN. With two short rods, **71.1 kN**: twice as much.

The rod at the ceiling carries 71.1 kN in both designs. That's why the change looks so innocent.

</details>

## Step 3: what do the rules say?

A nut is pulled up against the beam of the walkway. If the force is too large, the beam bends open, and the nut goes right through it. These beams could carry about 91 kN: `STRENGTH`.

The rules of the city asked for more. For one walkway, the beam above each nut must be able to carry 151 kN: `RULE`. That is much more than the walkway weighs, because it can be full of people, and because a good engineer wants to be sure.

1. Finish the method `needed`. What must the beam be able to carry in both designs?
2. Finish the method `partOfTheRule`: the strength, divided by what is needed.

<details>
<summary>Hint</summary>

A force divided by a force is just a number: `a.divide(b).si`.

</details>

<details>
<summary>The answer</summary>

| Design | Must carry | Could carry | Part |
|---|---|---|---|
| One long rod | 151 kN | 91 kN | **60%** |
| Two short rods | 302 kN | 91 kN | **30%** |

So the first plan was already too weak! The change made a bad plan twice as bad.

</details>

## Step 4: let the people in

Now people come. One person is 75 kilograms. If people stand on a piece of the walkway, the two nuts of that piece share their weight.

1. Add the people to `upperNut`. There are just as many on the upper walkway as on the lower one.
2. Finish the method `people`. Let one more person in on every piece of both walkways, until the beam is too weak. How many people can there be, in both designs?

<details>
<summary>Hint</summary>

```java
int people = 0;
while (upperNut(design, people + 1).le(STRENGTH)) {
    // One more
}
return people;
```

`le` means "less than or equal to".

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of what the upper nut carries. With one long rod, the line starts at 36 kilonewtons and reaches the strength of the beam at 150 people. With two short rods, it starts at 71 and reaches it at 27 people](walkway_chart.png)

`chart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

With one long rod, **150 people** on every piece. That's fuller than you ever see it. With two short rods, only **27**.

</details>

In the first design, it would probably never have gone wrong, although it was against the rules. In the second one, a party was enough.

## Step 5: was the rod too thin?

The rods were only 32 millimeters thick. That doesn't look like much for two walkways. Finish the method `stress`: the force divided by the area of the end of the rod. How hard is the steel pulled? A megapascal is `pressure.si / 1000000`.

<details>
<summary>The answer</summary>

**88 MPa.** Ordinary steel for buildings can take 250 MPa before it stretches. So the thin rod was fine, and it was still hanging from the ceiling afterwards. The weak point was the beam around the nut.

</details>

A chain is as strong as its weakest link, and that is often the place where two things are joined.

## What it means for people

How could this happen? The company asked if it could change the rods. An engineer said yes, by phone. He didn't do the calculation that you did in step 2. The company thought that the engineers would check it, and the engineers thought that the company had done that.

There had also been a warning. While they were building the hotel, workers saw that the beams were bending. They didn't report it. They just took another way with their wheelbarrows.

The engineers lost their licenses. Students of engineering all over the world still learn about this nut.

## Do it for real

Take a string, and hang two bags of 1 kilogram on it. First tie each bag to the string, with its own knot. Then tie the second bag to the *handle* of the first one. Hold the handle of the upper bag with one finger. Do you feel the difference?

## How sure is this?

- **From real sources:** the mass of a walkway, the thickness of the rods, the 151 kN and the 91 kN.
- **The same answer:** scientists of the American government investigated it. They found about 60% for the plan, and 31% for what was built.
- **How many people were there really?** About 63 on both walkways together, and most of them on the lower one. That's fewer than in our step 4, if they spread out well. But they stood together in some places, and each beam was a little different. The real walkway was also about 8% heavier than on the drawings.
- **Left out:** people who move. When you dance or walk, you push harder than when you stand still.

## Extra challenges

- **Three walkways.** Suppose that there was a third walkway below, and that every walkway hung on the one above it. What would the upper nut carry, without people?
- **A better plan.** How would you hang two walkways, without screw thread halfway down a long rod? There is more than one good answer.
- **Make it safe.** How strong must the beams be, to follow the rules with two short rods?

<details>
<summary>Some answers</summary>

- **Three walkways:** 107 kN. It would fall before anybody walked on it.
- **A better plan:** for example, hang both walkways on their own rods from the ceiling, next to each other.
- **Make it safe:** 302 kN, more than three times as strong.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The party, the people, the mass, the rods, the phone call and the wheelbarrows:** [Hyatt Regency walkway collapse](https://en.wikipedia.org/wiki/Hyatt_Regency_walkway_collapse) on Wikipedia.
- **The 151 kN and the 91 kN:** a [case study](https://web.archive.org/web/20260607115234/https://www.engr.psu.edu/ae/thesis/failures/MKP/failures/failures.wikispaces.com/Kansas_City_Hyatt_Regency_Walkways.html) of Penn State University.
- **The 60%, the 31%, the 63 people and the 8%:** [the investigation](https://nvlpubs.nist.gov/nistpubs/Legacy/BSS/nbsbuildingscience143.pdf) of the National Bureau of Standards, 1982.
- **The steel:** [A36 steel](https://en.wikipedia.org/wiki/A36_steel) on Wikipedia.

**More structures:** [The student who asked](../../level-3/20_the_student_who_asked/the_student_who_asked.md), about another small change in a drawing.

**Next:** [Can a ship knock down a bridge?](../23_can_a_ship_knock_down_a_bridge/can_a_ship_knock_down_a_bridge.md)
