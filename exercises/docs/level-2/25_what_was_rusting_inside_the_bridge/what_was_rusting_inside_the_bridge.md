# What was rusting inside the bridge?

**In 2018, a bridge in the middle of Genoa falls down, on an ordinary Tuesday. It carried cars for 51 years, and from the outside, you could hardly see that something was wrong. Could somebody have calculated it before?**

![On the left, a tower of the bridge with two stays that hold up the road. On the right, one wire of the stay, seen from its end: in 1967 it is 4.1 millimeters thick, and in 2018 only 2.6 is left, in a ring of rust](wire.svg)

The Morandi Bridge, in Italy, was famous. Its road hung from three towers, on only four *stays* each: long arms that hold up the road. In each stay were steel cables. The engineer, Riccardo Morandi, put concrete around them, to protect the steel against rain.

On 14 August 2018, one of the stays broke in heavy rain. The tower fell, and took the road with it. 43 people died.

- **Level:** 2, from about 15 years old
- **Physics:** stress, strength, and how rust eats steel
- **Java:** small methods that use each other, a `record`, and a `while` loop
- **You get:** the numbers of the stay, and what people found when they opened it

**Guess first:** the bridge opened in 1967 and fell in 2018. When did the rust begin to eat its steel? In the first ten years, after about 25 years, or only in the last ten years?

## Step 1: a new stay

A cable is made of *strands*, and a strand is a rope of 7 steel wires. One stay had 464 strands, so 3,248 wires. Each wire was 4.11 millimeters thick. Good steel breaks when you pull at it with 1,750 megapascals: `NEW_STEEL`.

On the last day, the bridge pulled at the stay with 26.8 meganewtons: `LOAD`.

Open `exercises/src/main/java/jquanta/physics/exercises/level2/WhatWasRustingInside.java`. The methods below get the `depth` of the rust. For a new stay, that's 0.

1. Finish the method `area`, of a circle.
2. Finish the method `left`. If rust comes from all sides, how thick is what is left of a wire? It can never be less than 0.
3. Finish the methods `strength` and `safety`. How hard could you pull at the new stay? How many times enough was that?

<details>
<summary>Hint</summary>

A pressure times an area is a force. And don't forget how many wires there are:

```java
return steel.multiply(area(left(WIRE, depth)))
        .scaleBy(WIRES).as(Force.Unit.N);
```

</details>

<details>
<summary>The answer</summary>

75 meganewtons, and that's **2.8 times** enough.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level2/WhatWasRustingInsideTest.java`. Remove the line with `@Disabled` above a test to switch it on.

So this was a strong design. Even if half of the steel was gone, it would still stand.

## Step 2: many thin wires, or one thick bar?

Rust starts at the outside. The method `oneBar` tells you how thick one round bar would be, with just as much steel as all those wires together.

1. Finish the method `gone`: which part of the steel is gone?
2. Compare a wire with the bar, when the rust is 0.1, 0.3, 0.5 and 0.8 millimeters deep.

<details>
<summary>The answer</summary>

The bar is 234 millimeters thick.

| Depth of the rust | Gone from a wire | Gone from the bar |
|---|---|---|
| 0.1 mm | 9% | 0.2% |
| 0.3 mm | 27% | 0.5% |
| 0.5 mm | 43% | 0.9% |
| 0.8 mm | **63%** | **1.4%** |

</details>

Thin wires are stronger than thick bars, and you can bend them. That's why every large bridge has them. But thin wires have much more *outside*. So they must be dry, always.

## Step 3: what they thought, and what was true

Half a year before the bridge fell, there was a meeting about this stay. In the report, you can read that 10 to 20% of the steel was gone. They had measured it from the outside. Nobody had opened the stay at its top.

After the bridge fell, experts studied the broken stay. At the top, **61%** was gone.

And there is something else. They pulled at wires from the bridge that had rusted. Those broke earlier, at 1,361 megapascals: `RUSTY_STEEL`. Small holes in the steel make it weaker.

1. Finish the method `depth`. It goes the other way around: if this part is gone, how deep is the rust?
2. Make a table for 10%, 20% and 61%: how many times enough is the strength, with both kinds of steel?

<details>
<summary>Hint</summary>

If a part `gone` is gone, then the area that is left is `1 - gone` of what it was. The thickness goes with the square root of the area. And the rust comes from two sides.

</details>

<details>
<summary>The answer</summary>

| Gone | Depth | Steel as good as new | Steel that rusted |
|---|---|---|---|
| 10% | 0.11 mm | 2.5 | 2.0 |
| 20% | 0.22 mm | 2.3 | 1.8 |
| 61% | 0.77 mm | **1.1** | **0.85** |

</details>

With 20%, you would say: we have time. They planned a repair, but it hadn't started yet.

The real stay was somewhere between the last two columns, because not every wire was equally bad. So it could break any day.

## Step 4: when did it begin?

There had been a warning. Around 1992, they opened a stay of *another* tower of the same bridge. There, 30% of the steel was gone. They gave that tower new steel cables, on the outside. The tower that fell didn't get them.

Suppose that both stays rusted in the same way: from some year on, always equally deep each year. With two points, you can draw the line.

Finish the method `rust`. How much does the rust take each year? In which year did it begin?

<details>
<summary>Hint</summary>

Use the *depth*, and not the part that is gone. From 1992 to 2018, the depth grew from `depth(0.30)` to `depth(0.61)`. Then go back from 1992 until the depth is 0.

</details>

<details>
<summary>The answer</summary>

0.017 millimeters each year. That's much thinner than a sheet of paper: 1 millimeter in 60 years.

It began in **1972**. The bridge was only five years old! Was that your guess?

</details>

That's not so strange. The air there comes from the sea, with salt in it, and from a steel factory. Morandi wrote in 1979 that the concrete of his own bridge suffered from that air much more than he had expected. Maybe in a few years, he said, the rust would have to be removed, and everything would need a new layer of protection.

## Step 5: the year in which it breaks

Finish the methods `depthIn` and `breaks`. Go through the years from 1967, until the stay isn't strong enough anymore. Do it for both kinds of steel.

<details>
<summary>Hint</summary>

```java
int year = 1967;
while (safety(depthIn(year), steel) >= 1) {
    year++;
}
return year;
```

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of how many times enough the strength is. It stays level for five years, and then both lines go down. The line for steel that rusted passes 1 after 45 years, and the line for good steel after 55 years](safety_chart.png)

`chart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

**Between 2012 and 2022.** It fell in 2018.

</details>

Look at the chart once more. In every year, the bridge looks just as good as in the year before. Nothing bends, and nothing cracks, until the line gets to 1. A bridge doesn't tell you how close it is.

## Step 6: repair it in time

Now you're the boss of the bridge. You put new strands next to the old ones, until the stay is 2.8 times strong enough again. The old wires count as steel that rusted.

Finish the method `newStrands`. How many do you need in 1992? And in 2017?

<details>
<summary>The answer</summary>

**210** in 1992, and 318 in 2017.

</details>

If you wait 25 years, you need half as many strands again. That isn't even so much. But in 1992, you still have time.

## What it means for people

In July 2026, a court in Italy found 32 people guilty. The former boss of the highway company got 12 years in prison. They hadn't wanted this, the judges said, but they could have known it. They can still ask a higher court to look at it again.

At many places in the world, bridges and buildings from the 1960s and 1970s are getting old. You can't see from the outside how they are. Somebody has to look inside, somebody has to do the calculation, and then somebody has to pay.

But rust is not always the reason. In 2021, a building in Surfside, in Florida, fell down in the night, and 98 people died. There was rust there too. But the investigators found that it had been designed too weak: in some places, it had less than half of the strength that the rules asked for. It stood for 40 years with that mistake.

## How sure is this?

- **From real sources:** the strands, the steel, the load on the last day, the 30%, the 10 to 20%, and the 61%. Experts used two methods: one gave 59%, and the other 63%.
- **Not certain:** the 30% comes from another tower, and the 61% from the worst place of this one. With only two points, you can always draw a line.
- **Too simple:** real rust doesn't go equally fast each year, and some wires had almost nothing left while others looked new.
- **Left out:** the concrete around the cables, and trucks that make the steel tired.
- **Still discussed:** some scientists think that these trucks were important too. A company that worked on the bridge said that a heavy roll of steel fell from a truck first. The experts found no good evidence for that.

## Extra challenges

- **Thicker wires.** Suppose that the wires were twice as thick. How much would be gone in 2018?
- **Slower rust.** Suppose that good protection makes the rust half as fast. When does the stay break, with steel that rusted?
- **Look inside.** You may open a stay only once. In which year do you do it, and why?

<details>
<summary>Some answers</summary>

- **Thicker wires:** 34%.
- **Slower rust:** in 2052, and not in 2012.
- **Look inside:** there is no right answer. Too early, and you see nothing. Too late, and it's too late. That's why bridges are checked again and again.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The strands and the steel:** G. Calvi and others, [Once upon a Time in Italy: The Tale of the Morandi Bridge](https://www.academia.edu/77069108/Once_upon_a_Time_in_Italy_The_Tale_of_the_Morandi_Bridge), 2019.
- **The load, the 59% and 63%, and the wires that broke earlier:** [an article about the stay that broke](https://www.sciencedirect.com/science/article/pii/S2352012423007178), 2023.
- **The 30%, the meeting, and what Morandi wrote:** [Ponte Morandi](https://en.wikipedia.org/wiki/Ponte_Morandi) on Wikipedia, and [ITV News](https://www.itv.com/news/2018-08-19/italy-bridge-designer-warned-in-1979-of-corrosion-risk).
- **The judges and the experts:** [Engineering News-Record](https://www.enr.com/articles/63330-italian-court-convicts-32-in-morandi-bridge-collapse-case) and [Al Jazeera](https://www.aljazeera.com/news/2026/7/16/ex-ceo-of-italian-motorway-sentenced-to-12-years-for-genoa-bridge-collapse), 2026.
- **The trucks:** [a study](https://staff.polito.it/alberto.carpinteri/papers/938_CARPINTERI_MOD.pdf) of the Polytechnic of Turin.
- **Surfside:** [the findings of the government](https://www.nist.gov/disaster-and-failure-studies/video-transcript-nists-technical-findings-ncst-investigation-june-24), 2026.

**More structures:** [How much snow can a roof carry?](../20_how_much_snow_can_a_roof_carry/how_much_snow_can_a_roof_carry.md), about another structure without a warning.

**Next:** [What holds up a needle of 646 meters?](../26_what_holds_up_a_needle_of_646_meters/what_holds_up_a_needle_of_646_meters.md)
