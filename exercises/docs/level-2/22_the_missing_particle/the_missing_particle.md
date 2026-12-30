# The missing particle

**In 1962, physicists know nine particles that fit a beautiful pattern. But the pattern has ten places. Can you predict a particle that nobody has ever seen: its charge, and even its mass?**

![Ten places in a triangle, with four, three, two and one particle in a row. Every particle has three quarks: up, down or strange. The last place has a question mark](pattern.svg)

In the 1950s, people found one new particle after another. They got Greek letters, and soon there were too many to remember. It was a zoo. Then Murray Gell-Mann from the United States and Yuval Ne'eman from Israel, each on their own, saw a pattern in it. In July 1962, Gell-Mann stood up at a meeting and said which particle was still missing. In New York, a team started to search for it.

- **Level:** 2, from about 15 years old
- **Physics:** quarks, antiquarks, charge and strangeness
- **Java:** records with methods, loops in loops, streams, and types that stop a mistake
- **You get:** the nine particles, and the quarks

**Guess first:** you are going to predict the mass of the missing particle, with only adding and subtracting. How close do you get to the real mass: within 10%, within 1%, or within 0.01%?

It helps if you have done [What is a proton made of?](../../level-1/20_what_is_a_proton_made_of/what_is_a_proton_made_of.md) first.

## The science: a third quark

You know the up quark, with a charge of 2/3, and the down quark, with -1/3. There is also a **strange** quark. It has a charge of -1/3 too, but it's heavier. The first particles with a strange quark in them lived much longer than expected, and that was strange. So physicists count it: the *strangeness* is -1 for every strange quark. That it's minus one, and not one, is just an old habit.

A particle of three quarks is called a **baryon**. The proton is one of them.

## Step 1: every group of three

Open `exercises/src/main/java/jquanta/physics/exercises/level2/TheMissingParticle.java`.

1. Finish `charge` and `strangeness` in the record `Baryon`.
2. Finish the method `baryons`: all groups of three quarks that you can make with up, down and strange. The order doesn't count: up-down-strange is the same as strange-down-up.
3. How many are there?

<details>
<summary>Hint</summary>

Use three loops in each other. To get each group only once, never go back: the second loop starts where the first one is, and the third one starts where the second one is.

```java
List<Quark> kinds = List.of(Quark.UP, Quark.DOWN, Quark.STRANGE);
for (int i = 0; i < 3; i++) {
    for (int j = i; j < 3; j++) {
        for (int k = j; k < 3; k++) {
```

</details>

<details>
<summary>The answer</summary>

**10**: uuu, uud, uus, udd, uds, uss, ddd, dds, dss and sss.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level2/TheMissingParticleTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: which one is missing?

[`FOUND`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level2/TheMissingParticle.java#L23-L27) has the nine particles, each with its charge and its strangeness.

1. Finish the method `find`. It searches for a particle with the same charge and the same strangeness as your baryon.
2. Which baryon was not found yet? What must its charge and its strangeness be?

<details>
<summary>Hint</summary>

Use `FOUND.stream()` with `filter` and `findFirst`. The charge of `Found` is an `int`, and yours is a `Fraction`. Compare it with `new Fraction(found.charge(), 1)`, and use `equals`.

</details>

<details>
<summary>The answer</summary>

| Quarks | Charge | Strangeness | Found as |
|---|---|---|---|
| uuu | 2 | 0 | Delta++ |
| uud | 1 | 0 | Delta+ |
| udd | 0 | 0 | Delta0 |
| ddd | -1 | 0 | Delta- |
| uus | 1 | -1 | Sigma*+ |
| uds | 0 | -1 | Sigma*0 |
| dds | -1 | -1 | Sigma*- |
| uss | 0 | -2 | Xi*0 |
| dss | -1 | -2 | Xi*- |
| **sss** | **-1** | **-3** | **nobody** |

Three strange quarks. Nobody had ever seen a particle with a strangeness of -3.

</details>

## Step 3: how heavy must it be?

1. Finish the method `averageMass`: the average mass of the particles with this strangeness.
2. Print it for a strangeness of 0, -1 and -2. What do you notice?
3. Finish the method `predictedMass`. How heavy is the missing particle?

<details>
<summary>Hint</summary>

Look at the steps. How much heavier does it get with each strange quark? Take the average of the two steps, and make one more step.

A stream can calculate an average of plain numbers: `mapToDouble(found -> inMev(found.mass())).average()`.

</details>

<details>
<summary>What the chart should look like</summary>

![The mass goes up in a straight line: 0, 153 and 301 megaelectronvolts more for 0, 1 and 2 strange quarks. The prediction for 3 is 452, and the particle that was found has 440](mass_chart.png)

`massChart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

| Strange quarks | Average mass | Step |
|---|---|---|
| 0 | 1232.0 MeV | |
| 1 | 1384.6 MeV | 152.6 |
| 2 | 1533.4 MeV | 148.8 |
| 3 | **1684 MeV** | your prediction |

Each strange quark adds about 150 MeV. Gell-Mann got about 1680 MeV, with the measurements of his time.

</details>

## Step 4: 100,000 photographs

In New York, at Brookhaven, the team shot particles into a tank with liquid hydrogen. A fast particle with a charge leaves a line of tiny bubbles there. They took about 100,000 photographs, and people looked at them one by one.

In early 1964, there it was. One short track, from a particle with a charge of -1. They measured 1686 MeV, and they could be wrong by 12. Now we know it better: 1672.45 MeV.

1. How many percent was your prediction off?
2. The new particle lives only 0.0821 nanoseconds on average. How far does light go in that time? Could you see such a track on a photograph?

<details>
<summary>The answer</summary>

1. **0.7%.** For something that nobody had ever seen!
2. 2.5 centimeters. The particle was a bit slower than light, but its clock was slow too: see [Journey to a star](../../level-3/3_journey_to_a_star/journey_to_a_star.md). So its track is some centimeters long, and you can see that.

</details>

It got the name **omega-minus**: Ω, the last letter of the Greek alphabet. In the same year, Gell-Mann and George Zweig, each on their own, explained the pattern. It works because everything is made of three smaller things. Gell-Mann named them quarks, after a word in a strange book by James Joyce. In 1962, he didn't have them yet. You had it easier than he did!

## Step 5: a quark and its opposite

Every quark has an opposite: an **antiquark**, with the opposite charge. A quark and an antiquark can also make a particle together: a **meson**.

Groups like the proton have a *baryon number* of 1, so every quark has 1/3. An antiquark has -1/3.

In the program, `Antiquark` is a type of its own. So `new Meson(Quark.UP, Quark.DOWN)` gives you an error before the program even starts. Java knows that two quarks don't make a meson.

1. Finish `charge` and `baryonNumber`, in `Antiquark` and in `Meson`.
2. Finish the method `mesons`: every quark with every antiquark.
3. How many mesons can you make with up, down and strange? And if charm and bottom join in?
4. Which charges do they have, and which baryon numbers?

<details>
<summary>Hint</summary>

The opposite of a fraction is `fraction.times(new Fraction(-1, 1))`.

Here, the order does count: an up quark with an anti-down quark is not the same as a down quark with an anti-up quark. So use two normal loops.

</details>

<details>
<summary>The answer</summary>

3. 9 mesons, and with five kinds of quarks 25.
4. The charge is always -1, 0 or 1, and never a fraction. The baryon number is always **0**.

So a meson counts for nothing, and it's allowed to disappear. That is what they all do, in less than a millionth of a second.

</details>

There is a sixth quark, top. It's so heavy that it falls apart almost at once, before it can make a normal meson.

## Step 6: read the label

These three mesons were found in experiments. Which quark and which antiquark are in them? Finish the method `search`, and let your program find it.

| Meson | Charge | Made with |
|---|---|---|
| K+ | 1 | up and strange |
| D+ | 1 | charm and down |
| B- | -1 | bottom and up |

<details>
<summary>The answer</summary>

- **K+:** an up quark and an anti-strange quark.
- **D+:** a charm quark and an anti-down quark.
- **B-:** a bottom quark and an anti-up quark.

</details>

## What it means for people

Dmitri Mendeleev did the same thing in 1869. He put the elements in a table, left some places empty, and predicted what belonged there. They were found, and they fitted. That is how you can tell a good theory from a nice story: it tells you something that you don't know yet, and that can turn out to be wrong.

## How sure is this?

- **Measured:** all masses. We use those of today. In 1962, they were a bit less precise.
- **Our choice:** one average for each row. The steps are almost equal, but not exactly. That's why you are 12 MeV off.
- **Left out:** the same three quarks can also spin in another way, and then you get another particle. Up, up and down is a Delta+ here, but also the proton, which is much lighter.
- **Left out:** some mesons without charge are a mix. A pion without charge is half up and anti-up, and half down and anti-down.
- **Left out:** three identical quarks in one particle should be forbidden by quantum physics. The answer to that is a new kind of charge, which physicists call "color". It has nothing to do with real colors, and it's for later.

## Extra challenges

- **More kinds.** How many baryons can you make with five kinds of quarks?
- **Four at a time.** A meson never has a charge of 2. But what if you put two mesons together? Use up, down, strange and charm, all different. Which group of two quarks and two antiquarks has a charge of 2?

<details>
<summary>Some answers</summary>

- **More kinds:** 35. Many of those with two or three heavy quarks have not been found yet.
- **Four at a time:** up, charm, anti-down and anti-strange. There is only one. In 2022, scientists at CERN found exactly this one. It weighs about 2.9 GeV, three times as much as a proton.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The nine particles:** [List of baryons](https://en.wikipedia.org/wiki/List_of_baryons) on Wikipedia, with the numbers of the Particle Data Group.
- **The omega-minus now:** the [Particle Data Group](https://pdg.lbl.gov/2025/tables/rpp2025-tab-baryons-Omega.pdf), 2025.
- **The search:** the [article of 1964](https://uebungen.physik.uni-heidelberg.de/c/image/exp/f/vorlesung/20202/1189/PhysRevLett.12.204.pdf) in Physical Review Letters, and [Physics Today](https://physicstoday.aip.org/news/omega-minus-theory-and-fact).
- **The prediction in 1962:** [Eightfold way](https://en.wikipedia.org/wiki/Eightfold_way_(physics)) and [Yuval Ne'eman](https://en.wikipedia.org/wiki/Yuval_Ne%27eman) on Wikipedia.
- **The name, and the top quark:** [Quark](https://en.wikipedia.org/wiki/Quark) on Wikipedia.
- **The four quarks with a charge of 2:** the [article of the LHCb team](https://arxiv.org/abs/2212.02716).

**More quarks:** [Who steals the energy?](../../level-3/21_who_steals_the_energy/who_steals_the_energy.md), about another particle that was predicted first.

**Next:** [Why do soldiers break step on a bridge?](../23_why_do_soldiers_break_step/why_do_soldiers_break_step.md)
