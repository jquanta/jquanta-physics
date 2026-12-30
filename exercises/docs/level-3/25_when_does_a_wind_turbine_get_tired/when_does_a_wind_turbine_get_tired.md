# When does a wind turbine get tired?

**Bend a paper clip once, and nothing happens. Bend it back and forth ten times, and it breaks. A wind turbine at sea is bent by every wave, 130 million times in its life. How do you build something that can take that?**

![A wind turbine in the sea. Waves of six seconds push at its foot. A scale below shows the rhythms: the slow turning of the rotor, the waves, the turbine itself at 0.22 swings a second, and the blades that pass](turbine.svg)

A wind turbine at sea often stands on one steel pipe in the ground: a *monopile*. It can be more than 9 meters wide, with steel that is 9 centimeters thick. It's made of rings that are welded together. No wave can break it. But many waves can.

This is *fatigue*. At a weld, there is always a tiny crack. Each time that the steel is bent, the crack grows a little bit. For years, you see nothing.

- **Level:** 3, from about 17 years old
- **Physics:** fatigue, resonance, and adding up small damage
- **Java:** a method with two rules, powers, sums over many waves, and a search
- **You get:** a rule for tired steel, and `Oscillations.drivenSwing` from the library

**Guess first:** which waves wear out the turbine the most: the small ones that come all day, those of 3 to 4 meters, or the few giants of 10 meters?

## Step 1: count the waves

In the North Sea, a wave comes about every 6 seconds: `WAVE`.

Open `exercises/src/main/java/jquanta/physics/exercises/level3/WhenIsSteelTired.java`, and finish the method `wavesInAYear`. How many are there in 25 years? That's how long a wind turbine must live.

<details>
<summary>The answer</summary>

5.3 million in a year, and **131 million** in 25 years.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level3/WhenIsSteelTiredTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: how often can you bend steel?

Engineers put welded steel in a machine that bends it back and forth, until it breaks. They did that thousands of times. This rule came out, with the stress in megapascals:

- **times = 10^12.164 ÷ stress³**
- If that is more than 10 million times: **times = 10^15.606 ÷ stress⁵**

Finish the method `times`. How often can you bend the steel with 200, 100, 50 and 20 megapascals?

<details>
<summary>What the chart should look like</summary>

![A chart of how often you can bend steel, in zeros. The line falls from more than ten zeros at 10 megapascals to five at 300. It passes the number of waves in 25 years at about 31 megapascals](times_chart.png)

`timesChart().show()` draws it. The numbers are so large that the chart counts zeros: 6 is a million, and 7 is ten million.

</details>

<details>
<summary>The answer</summary>

| Stress | Times |
|---|---|
| 200 MPa | 180,000 |
| 100 MPa | 1.5 million |
| 50 MPa | 13 million |
| 20 MPa | 1,300 million |

</details>

Look at the power of 5. If you bend steel **twice** as far, it lives **32 times** shorter. Remember that number!

## Step 3: what does a wave do?

A wave of 1 meter pushes at the pipe, and at the bottom of the sea, the steel feels 4.8 megapascals: `ONE_METER`. A wave of 2 meters does twice as much.

But two things make it worse:

- At a thick weld, the steel feels 1.3 times as much: `WELD`.
- The turbine swings by itself, 0.22 times each second: `OURS`. The waves come 1 ÷ 6 = 0.17 times each second. That's close! So the waves make it swing.

Finish the method `stress`. The library tells you how large the swing gets: `Oscillations.drivenSwing`. What does the steel feel in waves of 1, 2, 5 and 10 meters?

<details>
<summary>Hint</summary>

`drivenSwing` wants to know how far the wave would move it without swinging, and the rhythm of the waves divided by the turbine's own rhythm. Here, you can just give it the height of the wave:

```java
double rhythm = 1 / (WAVE.si * own.si);
double swing = Oscillations.drivenSwing(height, rhythm, DAMPING).si;
```

</details>

<details>
<summary>The answer</summary>

14, 29, 72 and 144 megapascals. The swinging makes every wave 2.3 times as bad.

</details>

New steel can take 235 megapascals without any problem. So even a giant wave of 10 meters does nothing that you can see.

## Step 4: add up all the small damage

If you can bend steel a million times, then each time takes a millionth of its life. So you can just add up all those little parts. When you get to 1, it's over. This simple idea is called Miner's rule, and engineers use it all over the world.

Waves aren't all equally high. Small ones come often, and large ones almost never:

**part of the waves higher than h = e^(−h ÷ average)**, with an `AVERAGE` of 0.8 meters

1. Finish the method `waves`: how many waves in a year are between two heights?
2. Finish the method `damage`, the one with `more`. (Multiply the stress by it. For now, it is 1.) Go through the heights in steps of 10 centimeters, and take the middle of every step. Add up the number of waves ÷ `times`.
3. Finish the method `life`, also the one with `more`: 1 ÷ the damage of a year, for waves up to 20 meters.
4. Which waves do the most damage?

<details>
<summary>Hint</summary>

```java
for (double height = from.si; height < to.si - step / 2;
        height += step) {
    // The stress of a wave of height + step / 2,
    // and the waves from height to height + step
}
```

</details>

<details>
<summary>The answer</summary>

1. See the table.
2. See the table.
3. It lives **48 years**. That's enough for 25 years, and a bit to be sure.
4. The waves of 3 to 4 meters:

| Height | Waves in a year | Part of its life |
|---|---|---|
| 0–1 m | 3,750,000 | 0.006% |
| 1–2 m | 1,080,000 | 0.13% |
| 3–4 m | 88,000 | **0.64%** |
| 5–6 m | 7,200 | 0.24% |
| 8–9 m | 170 | 0.02% |

</details>

The small waves come all the time, but they do almost nothing. The giants do a lot, but they almost never come. It's the ordinary bad weather that wears it out.

## Step 5: find the right rhythm

Now you design the turbine. With a wider pipe or thicker steel, it swings faster. With less steel, it's cheaper, but it swings slower.

1. Draw `lifeChart`. What happens to the life of the turbine if it swings 0.20 times each second, and not 0.22? And 0.24?
2. From which rhythm does it live for 25 years?

<details>
<summary>What the chart should look like</summary>

![A chart of the years that the turbine lives against its own rhythm. Around the waves, at 0.17 swings a second, it lives less than half a year. From 0.21, it lives longer than 25 years](life_chart.png)

</details>

<details>
<summary>The answer</summary>

1. With 0.20, it lives only **15 years**. With 0.24, it's **103 years**.
2. From about 0.21.

</details>

So why don't they make it swing really fast? Because there is something else that pushes: the blades. For a large turbine, one of the three blades passes the tower 0.30 to 0.48 times each second, and each time it gives a small tug. The rotor itself turns 0.10 to 0.16 times each second, and it's never perfectly balanced.

| What | Times each second |
|---|---|
| The rotor turns | 0.10–0.16 |
| The waves | about 0.17 |
| **Here is room** | **0.21–0.29** |
| A blade passes | 0.30–0.48 |

A wind turbine must fit exactly in that gap. Many hundreds of tons of steel, only to find a quiet rhythm.

## Step 6: one small weld

On 27 March 1980, about 200 people were on the Alexander Kielland, a platform in the North Sea. It was a floating hotel for oil workers. In the evening, in a storm, one of its five legs broke off. The platform turned over. 123 people died.

The investigators found the reason. Somebody had welded a small plate to one of the thick pipes, to hold an instrument. It wasn't important, so it was only a small weld of 6 millimeters, and not a good one. A crack began there. The platform was four years old.

What happens to our turbine, if the steel at one small place feels twice as much? Use the methods `damage` and `life` with one more number: `more`.

<details>
<summary>The answer</summary>

It lives **4 years**, and not 48.

</details>

It's a coincidence that this is exactly the age of the platform, because that was a different thing in different waves. But it shows how it works. One bad weld of a few centimeters decides how long a giant lives.

## What it means for people

The first wind farm at sea was Vindeby, in Denmark. It started in 1991, and it was taken down in 2017. Now, more and more turbines get old. Can they stay for ten more years? Engineers calculate it just like you: they measure how much the steel has been bent, and how much of its life is left.

You find the same calculation in airplanes, trains, bridges and your bicycle. That's why airplanes are checked for tiny cracks all the time, although they look like new.

## Do it for real

Take ten paper clips of the same kind, and unfold them. Bend some of them back and forth by 90 degrees until they break, and count. Do the others by 45 degrees. How many times longer do they last? Is it twice as long, or much more?

## How sure is this?

- **From real sources:** the rule for welded steel, the size of the pipe, the rhythms of the rotor and the blades, and the story of the platform.
- **Calculated by us:** the 4.8 megapascals, for a pipe of 9.3 meters in water of 30 meters deep, with a normal formula for waves.
- **Our choice:** 0.22 swings a second. The study of such a turbine found 0.20 and 0.25, with two methods. Also the waves of 6 seconds, the 0.8 meters, and the damping of 5%.
- **Too simple:** real waves come in all rhythms, and high waves are slower. In salt water, steel also gets tired sooner.
- **Left out:** the wind! It bends the tower as well, with every gust. For real turbines, that matters a lot. So our 48 years are only for the waves.

## Extra challenges

- **More steel.** Suppose that there is 10% more steel, and everything feels 10% less. How much longer does the turbine live? (Divide by 1.1, and don't change the rhythm.)
- **A stiff turbine.** How long does it live with 0.26 swings a second?
- **Another sea.** In the Mediterranean, the waves are lower, but they come faster. Make your own sea. When is it worse than the North Sea?

<details>
<summary>The answers</summary>

- **More steel:** 70 years. With 10% more steel, you get almost 50% more life.
- **A stiff turbine:** 178 years.
- **Another sea:** if the waves come every 4.5 seconds, that's 0.22 times each second: exactly the rhythm of the turbine. Then even low waves are bad.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The rule for welded steel:** A. Mehmanparast and I. Lotsberg, [Advances in fatigue design of circumferential welds in offshore wind](https://strathprints.strath.ac.uk/92837/1/Mehmanparast-Lotsberg-ES-2025-Advances-in-fatigue-design-of-circumferential-welds-in-offshore-wind.pdf), 2025.
- **The pipe and the rhythms:** TNO, [a design for a turbine of 10 megawatts](https://publications.tno.nl/publication/34629416/3z2C6I/e16069.pdf), 2016.
- **The platform:** [Alexander L. Kielland](https://en.wikipedia.org/wiki/Alexander_L._Kielland_(platform)) on Wikipedia.
- **The first wind farm at sea:** [Vindeby Offshore Wind Farm](https://en.wikipedia.org/wiki/Vindeby_Offshore_Wind_Farm) on Wikipedia.

**The same idea, on a bridge:** [Why do soldiers break step on a bridge?](../../level-2/23_why_do_soldiers_break_step/why_do_soldiers_break_step.md)

**This was the last exercise.** Now it is your turn: what do *you* want to know? Look through [the library](https://github.com/jquanta/jquanta-physics#what-is-in-the-library), and make up your own question.
