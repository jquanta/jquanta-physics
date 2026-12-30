# The student who asked

**In 1978, a student looks at a new skyscraper in New York, and asks what happens if the wind comes from the corner. A few weeks later, people are welding in that building every night, in secret. What did the question change?**

![On the left, a tower that stands on columns in the middle of its walls, with braces like a V in every wall. On the right, seen from above, the wind blows straight against a wall, and then against a corner. At the corner, four braces get 41 percent more and four get nothing](tower.svg)

The Citicorp Center is 279 meters high, and it stands on four enormous legs. They aren't at the corners, but in the middle of the walls, because there was a church on one of the corners. So the engineer, William LeMessurier, designed something special: large steel braces in every wall, like a V. They lead everything to the legs.

Diane Hartley studied engineering at Princeton, and wrote her thesis about the building. She calculated the wind from the corner, and found larger forces than the numbers that the engineers had given her. She asked about it, and they told her that the building was strong enough.

LeMessurier heard a question from a student too, and calculated it again. Then he found out something that he didn't know: the joints of the braces weren't welded, as he had designed, but bolted. That was cheaper.

How dangerous was the tower really? Engineers still disagree about that. The last step comes back to it.

- **Level:** 3, from about 17 years old
- **Physics:** wind, forces in braces, and joints that are pulled apart
- **Java:** vectors with sine and cosine, a search for the worst case, and chance
- **You get:** the size of the tower, and its eight braces in one tier

**Guess first:** LeMessurier found that the wind from the corner pulls 40% harder at some of the braces. How much harder does it pull at the bolts: 20%, 40% or 160%?

## Step 1: the wind

We look at the weakest joint, at floor 30. All the wind against the part above it must go through the braces there.

**pressure = ½ × density of the air × speed²**

A square tower is pushed at the front and pulled at the back. Together, that's about 1.3 times this pressure, on the area of one wall: `SHAPE` and `TOWER.wall()`.

Open `exercises/src/main/java/jquanta/physics/exercises/level3/QuestionTheEngineer.java`, and finish the methods `pressure` and `push`. How hard does a `STORM` of 38 m/s push? That's 137 km/h.

<details>
<summary>The answer</summary>

The pressure is 903 Pa, and the push is **8.41 meganewtons**. That's the weight of 858 tons, sideways.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level3/QuestionTheEngineerTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: the braces

First, the wind comes from the north, straight against a wall. The east wall and the west wall are along the wind. Each of them has two braces, so four braces together stop the push.

But a brace isn't horizontal. It goes from a corner down to the middle of the wall: 23.9 meters sideways and 32 meters down. Only its sideways part helps against the wind.

Finish the method `perBrace`. How long is a brace, and how large is the force along it?

<details>
<summary>Hint</summary>

If the whole force is F, its sideways part is F × `braceSideways` ÷ `braceLength`. Four of those parts make the push.

</details>

<details>
<summary>The answer</summary>

A brace is 39.9 meters long, and the force along it is **3.51 meganewtons**.

</details>

And the braces in the north and the south wall? They stop the tower from turning over, and they get *exactly the same* force. You can see it at a corner. There, two braces of two walls meet, and there is no column below them. So if one of them pulls the corner down, the other one must push it up just as hard.

That's the special thing about this tower. In a normal building, half of the walls rest in this wind. Here, all eight braces work.

## Step 3: turn the wind

Now the wind comes from somewhere else. You can split it in two: a part against a wall, and a part along it. Each [`Brace`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/structures/Brace.java) knows both parts:

- `brace.against(from)` is how much of the wind blows straight against its wall. The wall in front is pulled up, so its braces are pulled. The wall at the back is pushed down.
- `brace.along(from)` is how much blows along its wall, in the direction that pulls at this brace.

Both can be less than zero. Then they push the brace together.

1. Finish the method `force`. Pulling is more than zero.
2. Make a list of all eight braces, `Brace.ALL`, for the wind from the north (`FACE`) and from the northeast (`CORNER`). What do you see?
3. Finish `strongest`, the brace that is pulled the hardest, and `worst`. Which direction is the worst? How much more is it?

<details>
<summary>Hint</summary>

Both parts can do the same to a brace, as you saw in step 2. So you may add them up:

```java
perBrace(push)
        .scaleBy(brace.against(from) + brace.along(from))
```

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of the force in the braces, for wind from every direction. The two braces of the north wall go up and down like waves. The line of the strongest brace has four tops of 4.97 meganewton, at 45, 135, 225 and 315 degrees](direction_chart.png)

`directionChart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

2. From the north, all eight have 3.51 MN: four are pulled, and four are pushed together. From the corner, **four braces have nothing to do, and the other four have 4.97 MN**.
3. 45 degrees is the worst, with **41% more**. That is √2: each part of the wind is 0.71 of the whole, and two times 0.71 is 1.41.

</details>

41% more is a lot, but not a disaster. Steel is made with room to spare. So LeMessurier wasn't really worried, until he heard about the bolts.

## Step 4: the bolts

Every brace is made of pieces. If you weld them, the joint is as strong as the brace. If you use bolts, the joint is only as strong as the bolts.

Something helps the bolts: the weight of the building. It always pushes the braces together, with about 2.6 MN here: `WEIGHT`. The wind must first beat that weight. Only what is left pulls at the bolts.

1. Finish the method `joint`. If the weight wins, nothing pulls: zero.
2. How hard does the storm pull at the bolts, from the north and from the corner?
3. How much more is that?

<details>
<summary>The answer</summary>

2. From the north 0.91 MN, and from the corner 2.37 MN.
3. **159% more.** LeMessurier said 160%.

</details>

Look what happened: the wind got 41% stronger, but the weight stayed the same. If you subtract a fixed number, a small change becomes a large one.

## Step 5: which wind is too much?

Suppose that the bolts break above 1.2 MN: `BOLTS`. Finish the method `breaksAt`, that makes the wind stronger in steps of 0.1 m/s. Which wind breaks the joint, from the north and from the corner?

<details>
<summary>The answer</summary>

From the north, 143 km/h. From the corner, already **120 km/h**.

</details>

If one joint breaks, the braces above it have nothing to stand on. Then the tower falls, in the middle of New York.

## Step 6: how often does that wind come?

LeMessurier asked an expert for the weather of New York. This is what he found:

| | A wind that is strong enough |
|---|---|
| If the power goes out | once in 16 years |
| With the damper | once in 55 years |
| After the repair | once in 700 years |

The damper is a block of concrete at the top, that slows down the swinging of the tower. With its machines, it weighs about 360 tons. But it needs electricity. And when does the power go out? In a storm.

Finish the method `chance`. What is the chance that the wind comes at least once: in 1 year, in 10 years, and in the 50 years that a building should at least stand?

<details>
<summary>The answer</summary>

| | 1 year | 10 years | 50 years |
|---|---|---|---|
| Once in 16 years | 6.3% | 47.6% | **96.0%** |
| Once in 55 years | 1.8% | 16.8% | 60.0% |
| Once in 700 years | 0.1% | 1.4% | 6.9% |

</details>

LeMessurier could keep silent. He thought about it. Then he told the owner that he had made a mistake. From August 1978, welders put thick plates of steel over more than 200 joints, mostly at night. At the beginning of September, hurricane Ella came toward New York before they were finished. It turned away to the sea.

## Step 7: ask again

The story doesn't end there. In 2019, engineers of the American institute NIST put a model of the tower in new calculations, with measurements from a wind tunnel. They had no measurements of this tower, so they used those of a tower with a similar shape.

You used the *same* push for every direction. But wind against a flat wall also makes whirls, that swing the tower from side to side. From a corner, that is much weaker. In their numbers, the wind tries to turn the tower over with 6.58 giganewton meters if it comes against a wall, and with only 4.35 if it comes against a corner.

1. How much of the push is left at a corner?
2. How hard is the strongest brace pulled then, compared with wind against a wall? And the bolts?
3. Was the student wrong?

<details>
<summary>The answer</summary>

1. 66%.
2. The brace gets **93%**, and the bolts 75%. So now the wind against the wall is the worst!
3. The question was right. Early on, LeMessurier had looked at wind from other directions, but he thought that the wind straight against a wall was the worst. So he mostly calculated with that one. After the question, he calculated the corner again, now with the bolts. The answer of 1978 was the best that they had. With better measurements, the wind from the corner isn't worse, and maybe the building was never in so much danger.

</details>

But be careful. The bolts were still weaker than the welds of the design, and nobody had checked what that meant. And NIST left things out too, such as the other skyscrapers around the tower.

## What it means for people

The rules in New York asked only for the wind straight against a wall. The engineers followed the rules. But a building like this didn't exist when people made those rules.

Nobody told the people in the neighborhood. There was a secret plan to evacuate them. The company wrote that there was no danger, the newspapers went on strike, and the public read the whole story only in 1995. Was that right? It prevented panic. But people couldn't choose for themselves.

**And if nobody checks?** In Las Vegas, workers put steel bars in the wrong place in a new hotel, the Harmon, on 15 floors. An inspector should have seen it. But according to an official investigation, 62 daily reports of the inspectors were false. The hotel never opened, and between 2014 and 2015 it was taken down, floor by floor. A calculation doesn't help if the building isn't what you calculated. So somebody has to look, and somebody has to dare to ask.

## How sure is this?

- **From real sources:** the width, the V of the braces, 40% and 160%, the 16, 55 and 700 years, and the numbers of NIST.
- **Our choice:** the weight of 2.6 MN. We chose it so that the bolts get about 160% more, like LeMessurier said. Also the 1.2 MN of the bolts, the 4 meters for a floor, and the 150 meters above the joint. So don't use the km/h of step 5 for the real tower.
- **Too simple:** we use the same wind at every height, and we forget that a tower swings. The strongest wind also doesn't come from every direction equally often.
- **Who was the student?** Diane Hartley never spoke with LeMessurier himself. He remembered a young man. In 2022, Lee DeCarolis said that he was the one who called, when he studied architecture in New Jersey. Maybe there were two students with the same good question.

## Extra challenges

- **A lighter building.** Suppose that the weight pushes with only 2 MN. How much more does the wind from the corner pull at the bolts, in percent? Is a light building better for the bolts?
- **Columns at the corners.** In a normal tower, only the walls along the wind get a force in their braces. Leave out `against`. Which direction is the worst now?
- **Nothing may be left.** Add up the forces of all eight braces, for wind from any direction. What do you find, and why must it be so?

<details>
<summary>The answers</summary>

- **A lighter building:** 96% more. The percentage is lower, but the bolts are pulled harder: 2.97 MN and not 2.37. So no.
- **Columns at the corners:** 0 or 90 degrees, straight against a wall. That's why nobody worried about corners.
- **Nothing may be left:** zero. The wind pushes sideways, so the braces together may not lift the tower.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The story, the weight that helps the bolts, the 40% and the 160%:** Joe Morgenstern, [The Fifty-Nine-Story Crisis](https://people.duke.edu/~hpgavin/cee421/citicorp1.htm), The New Yorker, 1995.
- **The students, the 16, 55 and 700 years, and the rules of New York:** [Citicorp Center engineering crisis](https://en.wikipedia.org/wiki/Citicorp_Center_engineering_crisis) on Wikipedia. The damper and the repair: [Citigroup Center](https://en.wikipedia.org/wiki/Citigroup_Center), also on Wikipedia.
- **The width, and the new calculation:** S. Park and others of NIST, [the article](https://pmc.ncbi.nlm.nih.gov/articles/PMC7909585), and [their own story about it](https://www.nist.gov/blogs/taking-measure/blown-away-revisiting-famous-engineering-case).
- **The hotel in Las Vegas:** [The Harmon](https://en.wikipedia.org/wiki/The_Harmon) on Wikipedia.

**More structures:** in [What broke the Tacoma Narrows Bridge?](../../level-3/14_what_broke_the_tacoma_narrows_bridge/what_broke_the_tacoma_narrows_bridge.md), the wind breaks a bridge without being strong.

**Next:** [Who steals the energy?](../21_who_steals_the_energy/who_steals_the_energy.md)
