# What holds up a needle of 646 meters?

**For 17 years, the tallest thing on Earth stands in a field in Poland: a radio mast, almost twice as high as the Eiffel Tower and less than 5 meters wide. In 1991, some workers replace one cable. A little later, all 646 meters lie on the ground. How can a mast be so strong and so weak?**

![On the left, the mast with five rows of cables. On the right, a piece of the mast between two rows can carry 19 meganewtons, and without one row the piece is twice as long and can carry only 6](mast.svg)

The Warsaw Radio Mast was built in 1974. People could hear its radio station in all of Europe, and sometimes even in Canada and Antarctica. It was a cage of thin steel tubes, held up by 15 cables: five rows above each other, with three cables in each row.

On 8 August 1991, workers had to replace an old cable. For that, they needed temporary cables. One came loose, and another one couldn't carry the load. The mast bent, and broke in the middle. Luckily, nobody died.

- **Level:** 2, from about 15 years old
- **Physics:** pressure, bending away (buckling), and forces in balance
- **Java:** a `record`, lists, loops, and sine and cosine
- **You get:** the size of the mast, and the heights of the cables

**Guess first:** how tall can this mast be without any cables, before it bends away under its own weight? 50, 350 or 1,000 meters?

## Step 1: is it too heavy?

The mast had a mass of 420 tons: `MASS`. It stood on three steel tubes. Each was 245 millimeters thick on the outside, and at the foot, the steel of the tube itself was 34 millimeters thick: `WALL_AT_THE_FOOT`.

Open `exercises/src/main/java/jquanta/physics/exercises/level2/ANeedleOf646Meters.java`.

1. Finish the method `weight`.
2. Finish the method `steel`: if you saw through the three tubes, how large is the area of the steel?
3. How hard is the steel at the foot pushed? `STEEL` can take 235 megapascals. How many times enough is that?

<details>
<summary>Hint</summary>

The area of a ring is the area of the large circle, minus the area of the hole. A pressure is a force divided by an area: `weight().divide(steel(...))`.

</details>

<details>
<summary>The answer</summary>

The mast weighs 4.12 meganewtons, and it stands on only 676 square centimeters. That gives 61 megapascals. The steel is **3.9 times** strong enough.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level2/ANeedleOf646MetersTest.java`. Remove the line with `@Disabled` above a test to switch it on.

So the weight isn't the problem. You could make it almost four times as tall! Or could you?

## Step 2: far apart is strong

Take a long, dry piece of spaghetti, put it upright on the table, and push on it from above. It doesn't get crushed. It suddenly bends away to the side. This is called *buckling*, and it's the enemy of everything that is long and thin.

What helps against bending? Not more steel, but steel that is *far from the middle*. Engineers calculate it like this, for three tubes at the corners of a triangle:

**spread = area × distance² ÷ 2**

The distance is from the middle of the triangle to a tube: `WIDTH` ÷ √3. The tubes got thinner toward the top, so use `WALL_ON_AVERAGE`.

For one solid, round bar, it's **area² ÷ (4π)**.

1. Finish the methods `spread` and `oneBar`, with just as much steel.
2. How many times better is the cage?

<details>
<summary>The answer</summary>

0.170 m⁴ for the cage, and 0.000156 m⁴ for the bar. The cage is about **1,090 times** better, with the same steel!

</details>

That's why masts, cranes and the arms of large bridges are open cages. Your bones do it too: they are hollow.

## Step 3: without cables

How tall can something be that only stands on its foot, before it bends away by its own weight?

**height³ = 7.84 × stiffness × spread ÷ weight of 1 meter**

The `STIFFNESS` of steel is 210,000 megapascals. Finish the method `tallest`. How tall can the cage be? And the bar?

<details>
<summary>Hint</summary>

`Math.cbrt` gives you the cube root. The weight of 1 meter is the weight of the mast, divided by its height.

</details>

<details>
<summary>The answer</summary>

The cage can be **353 meters**, and the bar only 34 meters. The bar would be 24 centimeters thick, and it can't even be as high as a church tower.

</details>

The real mast was almost twice as tall as 353 meters. So without its cables, it can't stand. Not even without any wind.

## Step 4: cut it into pieces

The cables don't carry the mast. They only stop it from going sideways, at five heights. So between two rows, there is a piece that can bend. A piece bends away when you push at its ends with more than

**limit = π² × stiffness × spread ÷ length²**

Look at the end: length *squared*. A piece that is half as long can carry four times as much.

1. Finish the method `limit`.
2. Finish the method `above`: the weight of everything above a height. Act as if every meter is equally heavy.
3. Finish the method `pieces`. It cuts the mast at every row of [`CABLES`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level2/ANeedleOf646Meters.java#L30). How many times enough can every piece carry?

<details>
<summary>Hint</summary>

Remember where the last piece ended:

```java
Length from = Length.ZERO;
for (Length to : cables) {
    pieces.add(new Piece(from, to));
    from = to;
}
```

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of what a piece can carry against its length. It falls from 35 meganewtons at 100 meters to 6 at 247 meters. At 293 meters, it passes the weight of the whole mast](limit_chart.png)

`chart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

| Piece | Can carry | Carries | Times enough |
|---|---|---|---|
| 0–122 m | 23.8 MN | 4.1 MN | 5.8 |
| 122–257 m | 19.4 MN | 3.3 MN | **5.8** |
| 257–369 m | 27.9 MN | 2.5 MN | 11.2 |
| 369–482 m | 27.9 MN | 1.8 MN | 15.8 |
| 482–594 m | 27.9 MN | 1.0 MN | 26.6 |

</details>

Fifteen thin cables turn a mast that can't stand into one that is almost six times strong enough. They need that, because wind, ice and the cables themselves push too.

## Step 5: one cable less

Now the workers come. Three cables in a row pull at the mast, in three directions: 0, 120 and 240 degrees. Suppose that each one pulls sideways with 300 kilonewtons: `PULL`.

1. Finish the method `sideways`. How hard do the three pull together? And if one of them is loose?
2. Suppose that the whole second row doesn't help anymore. How long is the longest piece now? How many times enough can it carry?

<details>
<summary>Hint</summary>

Add up all parts to the east (cosine) and all parts to the north (sine). `Math.toRadians` turns degrees into what Java wants. At the end, use Pythagoras: `Math.hypot(x, y)`.

For the second question, make a new list of the cables, and remove one: `list.remove(1)`.

</details>

<details>
<summary>The answer</summary>

1. Three cables: **0**. They pull hard, but against each other. With one loose: **300 kilonewtons**, the weight of 30 tons, sideways in the middle of a thin needle.
2. The piece is 247 meters long, and it is only **1.7 times** strong enough. For a perfectly straight mast, that would still work. But this one is being pulled aside.

</details>

That's what happened. The mast itself wasn't too weak. But the cables only work *together*. If you take one away, the others don't just help less. They pull the mast down.

So this is how you replace a cable: first put a new one next to it, and tighten it. And only then loosen the old one.

## What it means for people

The mast was never built again. The people who lived near it didn't want it anymore. The man who led the work was sent to prison for two and a half years. Until 2008, nothing taller was built. Then the Burj Khalifa in Dubai passed it, while it was still being built.

Buckling has killed many people. In 1907, workers were building a bridge near Quebec, in Canada. It would be the longest of its kind in the world. An engineer saw that large steel beams at the bottom were slowly bending, more every day. His warning came too late by a few hours. The beams gave way, and 75 of the 86 workers died.

A cable that is pulled warns you: it gets longer. Something that is pushed gives you almost no warning. It's straight, and it's straight, and then it's gone.

## Do it for real

Put a plastic ruler upright on a kitchen scale, and push down on it, until it bends away. How many kilograms was that? Now ask somebody to hold it in the middle with two fingers, so that it can't go sideways. How much can you push now? It should be almost four times as much.

## How sure is this?

- **From real sources:** the height, the mass, the width, the tubes, the heights of the cables, and what happened.
- **Not certain:** some sources say 420 tons, and it isn't clear if that is with the cables.
- **Our choice:** a thickness of 21 millimeters on average, because we only know that it went from 34 to 8. And the 300 kilonewtons of a cable.
- **Too simple:** the thin bars between the tubes make the real mast a bit softer, and its top was lighter than its foot. That more or less balances out.
- **Left out:** the cables also pull *down*. A real mast carries much more than its own weight, so the real numbers of step 4 were lower.

## Extra challenges

- **A narrow mast.** What if the tubes were 2.4 meters apart, and not 4.8? How tall can the mast be without cables?
- **One row.** Can you hold up the whole mast with only one row of cables, halfway?
- **Five better rows.** Where would *you* put the five rows, so that the weakest piece is as strong as possible? Let your program search.

<details>
<summary>Some answers</summary>

- **A narrow mast:** 222 meters. It's half as wide, so four times easier to bend, but it isn't four times as short.
- **One row:** no. The lower piece is only 0.8 times strong enough.
- **Five better rows:** close together at the foot, and further apart toward the top, because there is less and less to carry.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The mast, the tubes and the cables:** [Warsaw radio mast](https://en.wikipedia.org/wiki/Warsaw_radio_mast) on Wikipedia.
- **How it fell, and the record:** [Polish Radio](https://polskieradio.pl/395/7791/Artykul/3720442,anniversary-worlds-tallest-radio-mast-collapsed-in-poland-35-years-ago), 2026.
- **The two formulas:** [Euler's critical load](https://en.wikipedia.org/wiki/Euler%27s_critical_load) and [Self-buckling](https://en.wikipedia.org/wiki/Self-buckling) on Wikipedia.
- **The bridge in Canada:** [Quebec Bridge](https://en.wikipedia.org/wiki/Quebec_Bridge) on Wikipedia.

**More structures:** [Why did the walkway fall?](../../level-1/22_why_did_the_walkway_fall/why_did_the_walkway_fall.md), about another small change with large results.

**Next:** [Land on the Moon](../../level-3/1_land_on_the_moon/land_on_the_moon.md), the first exercise of level 3.
