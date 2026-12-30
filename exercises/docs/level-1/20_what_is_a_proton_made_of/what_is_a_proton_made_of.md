# What is a proton made of?

**Everything that you can touch is made of atoms, and every atom has protons in it. But what is inside a proton? And why did nobody ever find a third of a charge?**

![A proton with three quarks: up, up and down. A neutron with three quarks: up, down and down. An up quark has a charge of two thirds, and a down quark of minus one third](quarks.svg)

At the end of the 1960s, scientists in California shot very fast electrons at protons. If a proton were a soft, even ball, most electrons would fly almost straight on. But many of them bounced away to the side, as if they had hit something small and hard. There were things inside the proton: **quarks**.

- **Level:** 1, from about 13 years old
- **Physics:** quarks, charge, and where mass comes from
- **Java:** exact fractions, lists and loops
- **You get:** the quarks, with their charge and their mass

**Guess first:** you weigh a proton, and then you weigh its three quarks. How much of the proton do you have? Everything, half of it, or 1%?

## The science: two kinds are enough

There are six kinds of quarks, but everything around you is made of only two: **up** and **down**. We count charge so that a proton has 1, and an electron has -1. Then a quark has a strange charge:

| Quark | Charge |
|---|---|
| up | 2/3 |
| down | -1/3 |

A computer can't write 2/3 as a decimal number, because it never ends: 0.6666... So we use `Fraction`, which is always exact.

## Step 1: three quarks

Open `exercises/src/main/java/jquanta/physics/exercises/level1/WhatIsAProtonMadeOf.java`.

1. Fill the lists `PROTON` and `NEUTRON` with the quarks from the drawing.
2. Finish the method `charge(List<Quark> quarks)`. It adds up the charges.
3. What is the charge of a proton, and of a neutron? And of three up quarks, or three down quarks?

<details>
<summary>Hint</summary>

Every quark knows its own charge: `quark.charge()`. A `Fraction` never changes. `plus` gives you a new one:

```java
Fraction total = Fraction.ZERO;
for (Quark quark : quarks) {
    total = total.plus(quark.charge());
}
return total;
```

You write a list as `List.of(Quark.UP, Quark.DOWN)`.

</details>

<details>
<summary>The answer</summary>

| Quarks | Charge | |
|---|---|---|
| up, up, up | 2 | |
| up, up, down | **1** | the proton |
| up, down, down | **0** | the neutron |
| down, down, down | -1 | |

So a neutron is not empty. It has just as many quarks as a proton, but their charges add up to nothing.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level1/WhatIsAProtonMadeOfTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: why three?

People have searched for a loose quark for more than fifty years. Nobody found one. Everything that we can catch has a **whole** charge, such as -1, 0, 1 or 2. Let's see what that tells us.

1. Finish the method `charge(int up, int down)`, for so many up quarks and down quarks.
2. Finish the method `alwaysWhole`. If you take this number of quarks, do you *always* get a whole charge, whichever kinds you choose?
3. Try 1 to 7 quarks. For which numbers does it work?

<details>
<summary>Hint</summary>

You can multiply a fraction by a whole number, if you write it as a fraction too: `Quark.UP.charge().times(new Fraction(up, 1))`.

A fraction is a whole number if its `denominator()`, the number below the line, is 1. For 4 quarks, try 0 up and 4 down, then 1 and 3, and so on, until 4 and 0. Is one of them not whole? Then return `false` at once.

</details>

<details>
<summary>The answer</summary>

| Quarks | The charges that you can make | Always whole? |
|---|---|---|
| 1 | 2/3, -1/3 | no |
| 2 | 4/3, 1/3, -2/3 | no |
| 3 | 2, 1, 0, -1 | **yes** |
| 4 | 8/3, 5/3, 2/3, -1/3, -4/3 | no |
| 5 | 10/3, 7/3, 4/3, 1/3, -2/3, -5/3 | no |
| 6 | 4, 3, 2, 1, 0, -1, -2 | **yes** |
| 7 | 14/3, 11/3, 8/3, 5/3, 2/3, -1/3, -4/3, -7/3 | no |

Only 3 and 6 work, and after that 9, 12 and so on.

</details>

So quarks come in groups of three. And you can't take one out. If you pull at it, you need more and more energy, until that energy becomes new quarks. Then you have two groups, and still no loose quark.

There is one other way to get a whole charge: a quark together with an *anti*quark. You meet those in [The missing particle](../../level-2/22_the_missing_particle/the_missing_particle.md).

## Step 3: count the quarks of an atom

An atom of carbon has 6 protons and 6 neutrons. An atom of gold has 79 protons and 118 neutrons. A molecule of water has 10 protons and 8 neutrons.

Finish the method `quarks`. How many up quarks and down quarks does each of them have?

<details>
<summary>The answer</summary>

| | Up | Down |
|---|---|---|
| Carbon | 18 | 18 |
| Gold | 276 | 315 |
| Water | 28 | 26 |

Gold and water are made of the same two things, only in other numbers. An atom also has electrons, and those have no quarks at all.

</details>

## Step 4: put the quarks on the scale

Particles are too light for kilograms. Physicists use the megaelectronvolt, MeV. `mass.getInUnit(Mass.Unit.MeV)` gives you that number.

1. Finish the method `mass`. How heavy are the three quarks of a proton together?
2. DJUnits knows how heavy a whole proton is: `Constants.PROTONMASS`. How many percent of it are the quarks? And for a neutron, `Constants.NEUTRONMASS`?
3. Now you. A person of 50 kilograms is mostly water. Finish the method `quarksIn`: how much do the quarks weigh in 50 kilograms of water?

<details>
<summary>Hint</summary>

A mass divided by a mass is just a number: `mass(PROTON).divide(Constants.PROTONMASS).si`.

For water, first calculate the mass of one molecule: 10 protons and 8 neutrons. Then calculate the mass of the quarks in it. `scaleBy` multiplies a mass by a number.

</details>

<details>
<summary>The answer</summary>

1. 9.02 MeV.
2. A proton is 938.27 MeV, so its quarks are only **0.96%** of it. For a neutron, it's 1.23%.
3. **540 grams.**

</details>

So where are the other 49.5 kilograms? They are not a thing. They are **energy**. The quarks race around at almost the speed of light, and something very strong holds them together. Einstein found that energy has mass: E = mc². Almost all of your weight is the energy inside your protons and neutrons.

## What it means for people

You can't use a quark for anything: there is no machine or medicine that needs one. But people wanted to know what everything is made of, and built an electron gun of three kilometers long to find out. In 1990, the three leaders of that work got the Nobel Prize.

What they learned about shooting particles is used every day. In some hospitals, fast protons hit a tumor deep in the body, and stop there.

## How sure is this?

- **Measured:** the charges, and the mass of the proton and the neutron. We know the last ones very precisely.
- **Hard to measure:** the mass of a quark, because it's never alone. For up and down, it can be a few percent more or less.
- **Left out:** inside a proton, new quarks and antiquarks appear and disappear all the time. The three quarks here are what is left if you count them all, and take away the pairs.
- **Left out:** the electrons of the water. They are only 0.03% of its mass.
- **You are not only water.** But for other atoms, the answer is almost the same.

## Extra challenges

- **How many?** How many quarks are there in 50 kilograms of water?
- **Why not a double?** Let Java print `0.1 + 0.1 + 0.1`. What do you see?
- **A neutron becomes a proton.** Which quark must change, and into what? What is the charge of the thing that must fly away?

<details>
<summary>Some answers</summary>

- **How many?** 9.0 × 10²⁸. That is a 9 with 28 zeros.
- **Why not a double?** 0.30000000000000004. A `double` is only almost right. That's fine for a length, but not if you want to know whether something is *exactly* a whole number.
- **A neutron becomes a proton:** a down quark becomes an up quark. The charge goes from 0 to 1, so something with a charge of -1 must fly away: an electron. But there is a thief too. See [Who steals the energy?](../../level-3/21_who_steals_the_energy/who_steals_the_energy.md)

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The electrons that bounced:** [Discovery of particles inside the proton](https://physics.aps.org/articles/v7/81), from the American Physical Society, and the [Nobel Prize of 1990](https://www.nobelprize.org/prizes/physics/1990/press-release/ii/).
- **The charges, and that nobody found a loose quark:** [Quark](https://en.wikipedia.org/wiki/Quark) on Wikipedia.
- **The masses of the quarks:** the [Particle Data Group](https://ccwww.kek.jp/pdg/2024/tables/rpp2024-sum-quarks.pdf), 2024.

**Next:** [What is the Sun made of?](../21_what_is_the_sun_made_of/what_is_the_sun_made_of.md)
