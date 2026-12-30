# When does the Tower of Pisa fall?

**The most famous mistake in the world has leaned for 800 years. In 1990, it was suddenly closed: too dangerous. But how far can a tower lean before it falls? And was it really that close?**

![The Tower of Pisa leans to the right. A dashed line goes straight down from its center of mass, and reaches the ground 2.17 meters from the middle of the base. The edge of the base is 9.79 meters from the middle](tower.svg)

People began to build the tower in 1173, on soft clay. It started to lean before it was finished. The builders stopped twice, for almost a hundred years each time. That was lucky, because meanwhile the clay became firmer. But the tower kept on leaning, a little more every year.

- **Level:** 1, from about 13 years old
- **Physics:** the center of mass, and the ground below a tower
- **Java:** your own methods that use each other, and a `while` loop
- **You get:** the size and the weight of the tower

**Guess first:** in 1990, it leaned 5.5 degrees. How far could it lean before it falls over? 6 degrees, 12 or 23?

## The science: one point that counts

Balance a ruler on your finger. There is one point where it works. For balance, you can pretend that all the weight of the ruler is in that point. It's called the **center of mass**.

A tower has one too. The center of mass of this tower is **22.6 meters** above the bottom of its base. When the tower leans, that point moves sideways. As long as it stays above the base, the weight pulls the tower back onto its base. If it comes past the edge, the weight pulls the tower over.

The base is a circle of **19.58 meters** wide.

## Step 1: how far sideways?

Open `exercises/src/main/java/jquanta/physics/exercises/level1/WhenDoesPisaFall.java`, and finish the method `sideways`. If the tower leans, the center of mass moves sideways by

**height of the center of mass × sine of the angle**

1. How far is it at 1 degree?
2. And at the 5.5 degrees of 1990?

<details>
<summary>Hint</summary>

`lean.si` is the angle in radians, and that is what `Math.sin` wants:

```java
return PISA.centerOfMass().scaleBy(Math.sin(lean.si));
```

</details>

<details>
<summary>The answer</summary>

1. 0.39 meters.
2. **2.17 meters.** From the middle to the edge of the base, it's 9.79 meters. So there is a lot of room left!

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level1/WhenDoesPisaFallTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: when does it fall over?

First, we put the tower on hard rock. When the tower leans, the edge of the base also comes a little closer: from the middle, it is half of the width × the **cosine** of the angle.

1. Finish the method `falls`: is the center of mass past the edge?
2. Finish the method `fallsAt`. Start at zero, and lean 0.1 degree more every time, until it falls.
3. At which angle does the Tower of Pisa fall?

<details>
<summary>Hint</summary>

```java
Angle lean = Angle.ZERO;
while (!falls(centerOfMass, lean)) {
    // Lean 0.1 degree more
}
return lean;
```

</details>

<details>
<summary>The answer</summary>

At **23.5 degrees**. That's more than four times as far as in 1990.

</details>

So why did they close it? On hard rock, there was no danger at all. But the tower doesn't stand on rock.

## Step 3: ask the ground

The tower weighs 14,500 tons, like 2,900 elephants. The ground must carry that. `PISA.pressure()` tells you how hard the tower pushes when it stands straight.

When it leans, the low side pushes harder on the ground, and the high side less. `PISA.lowSide(sideways)` and `PISA.highSide(sideways)` tell you how much.

1. How hard does the tower push when it's straight? And both sides in 1990? A pressure in kilopascal is `pressure.si / 1000`.
2. At some moment, the high side doesn't push at all anymore. It comes loose from the ground. That happens when the center of mass has moved `PISA.loose()`. Finish the method `looseAt`. At which angle is that?

<details>
<summary>Hint</summary>

It's the same loop as in step 2. Go on while `sideways(lean).lt(PISA.loose())`: less than.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of the pressure on the ground. Both sides start at 499 kilopascal. When the tower leans more, the low side goes up to almost 1,000, and the high side goes down to zero at 6.5 degrees](pressure_chart.png)

`pressureChart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

1. Straight: 499 kPa everywhere. In 1990: **918 kPa** at the low side, and only **79 kPa** at the high side. One kPa is like 100 kilograms on every square meter, so at the low side, it's about 94 tons on every square meter.
2. At **6.6 degrees**. Only one degree more than in 1990!

</details>

That's the real danger. The low side pushes harder, so the clay sinks there. Then the tower leans more, so the low side pushes even harder. At some moment, nothing stops it anymore. Engineers calculated that the tower was very close to that point.

In 1989, a tower in Pavia, also in Italy, fell down in the middle of the city. Four people died. After that, nobody wanted to wait in Pisa.

## Step 4: make it a little straighter

What would you do? Push it back? Pour concrete below it? People tried that in 1934, and the tower only leaned more.

The engineers did something clever. They dug away ground, but at the **high** side. Then the tower sank a little there, and it turned back by itself. They wanted half a degree, and it became 0.51 degrees: `STRAIGHTER`.

1. Finish the method `sink`. How far must the high side sink? Use the width of the whole base and a sine.
2. Finish the method `ground`. How much ground do you have to dig away? At the high side it is `sink`, and at the low side nothing. So on average, it's half of `sink`, below the whole circle.
3. In reality, they took away 38 cubic meters. Is your answer close?

<details>
<summary>Hint</summary>

An area times a length is a volume. In Java too: `circle.multiply(length)`.

</details>

<details>
<summary>The answer</summary>

1. Only **17.4 centimeters**.
2. **26 cubic meters**: about two trucks.
3. It's the right size, but too low. The holes were next to the tower and below its edge, so they also took away ground that wasn't below the tower. And the clay around a hole moves in all directions.

</details>

They did it very slowly: first 20 liters a day, and later 120. All the time, they measured what the tower did. It took more than two years.

## Step 5: back in time

After the work, the top had moved back 440 millimeters. In the years before, it leaned about 1.5 millimeters more every year.

Finish the method `yearsBack`. How many years of leaning did the engineers undo?

<details>
<summary>The answer</summary>

**293 years.** And after 2001, the tower almost stopped moving.

</details>

Then why didn't they make it completely straight? They could have dug on. But nobody would travel to Pisa for a straight tower.

## What it means for people

The tower was closed for almost 12 years. In that time, engineers from several countries argued about the best plan, and tested it first with a round block of concrete of 7 meters wide. The safest plan was also the slowest one.

Many old buildings stand on soft ground. In the west of the Netherlands, houses stand on long poles, because the clay and peat below them are too weak. The question is always the same: not only "is it strong?", but also "what does it stand on?"

## How sure is this?

- **From real sources:** the weight, the sizes, the 5.5 degrees, the half degree and the 38 cubic meters.
- **The tower is a bit bent**, like a banana. The builders made one side of the upper floors higher, to straighten it. So the center of mass was really 2.3 meters from the middle, not 2.17.
- **Other numbers on the internet:** you often read that the tower now leans 3.97 degrees. That's for the whole tower, after the work. Our 5.5 degrees is for its base, before the work. And even now, the two are not the same, because the tower is bent.
- **Our rule for the pressure** says that the ground is like a mattress with equal springs. Real clay is more difficult: it moves slowly, for hundreds of years.
- **Left out:** wind, earthquakes, and how strong the stones are. The engineers were afraid of that last one too.

## Extra challenges

- **A higher tower.** Suppose that the center of mass is twice as high. When does it fall, on hard rock?
- **The banana.** How hard do both sides push when the center of mass is 2.3 meters from the middle?
- **How safe is it now?** How much does the base lean after the work, and how hard does the high side push?

<details>
<summary>Some answers</summary>

- **A higher tower:** at 12.3 degrees.
- **The banana:** 944 kPa at the low side and 54 kPa at the high side.
- **How safe is it now?** 4.99 degrees and 118 kPa. That is half as much again as in 1990.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The history, the weight, the 5.5 degrees, the work and the 440 millimeters:** [The stabilisation of the Leaning Tower of Pisa](https://ingenia.org.uk/articles/the-stabilisation-of-the-leaning-tower-of-pisa/), in Ingenia, 2001, by one of the engineers.
- **The base, the center of mass, the 2.3 meters, and how close it was:** [an article about the tower and its ground](https://core.ac.uk/download/229071386.pdf).
- **The 38 cubic meters, the 3.97 degrees, and the dates when it was closed:** [Leaning Tower of Pisa](https://en.wikipedia.org/wiki/Leaning_Tower_of_Pisa) on Wikipedia.
- **The tower in Pavia:** [Civic Tower](https://en.wikipedia.org/wiki/Civic_Tower_(Pavia)) on Wikipedia.

**More structures:** [How much snow can a roof carry?](../../level-2/20_how_much_snow_can_a_roof_carry/how_much_snow_can_a_roof_carry.md), about a winter that was too heavy.

**Next:** [What is a proton made of?](../20_what_is_a_proton_made_of/what_is_a_proton_made_of.md)
