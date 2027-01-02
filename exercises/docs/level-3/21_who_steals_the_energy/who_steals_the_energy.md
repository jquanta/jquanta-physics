# Who steals the energy?

**A neutron falls apart into a proton and an electron. You add up the energy before and after, and more than half of it is gone. Is the most important law of physics wrong, or is there a thief?**

![A neutron falls apart into a proton, an electron and something with a question mark. The electron gets 39 percent of the energy on average. Where is the rest?](thief.svg)

In the 1920s, this was a crisis. Some of the greatest physicists were ready to give up the law that energy never disappears. On 4 December 1930, Wolfgang Pauli wrote a letter to colleagues at a meeting that he could not attend. He had "hit upon a desperate remedy": a particle that nobody had ever seen, and that perhaps nobody ever would see.

- **Level:** 3, from about 17 years old
- **Physics:** energy and mass, momentum, conservation laws, and radioactive decay
- **Java:** records, method references, searching, and random numbers
- **You get:** an empty file. You design the program yourself

**Guess first:** the thief is real. How much water can it fly through, on average, before it hits something: a swimming pool, a sea as deep as the Earth is wide, or more than 100 light-years?

It helps if you have done [What is a proton made of?](../../level-1/20_what_is_a_proton_made_of/what_is_a_proton_made_of.md) first, and [How old is the mummy?](../../level-2/1_how_old_is_the_mummy/how_old_is_the_mummy.md) about radioactivity.

## The physics: what must stay the same

A neutron outside an atom lives about 15 minutes on average. Then one of its down quarks becomes an up quark, and the neutron is a proton. An electron flies away.

Mass is also energy: E = mc². A neutron is a bit heavier than a proton and an electron together. That difference comes free, as energy of motion.

When a particle falls apart, nature is a strict bookkeeper. These are the same before and after:

- the **energy** and the **momentum**
- the **charge**
- the **baryon number**: 1 for a proton or a neutron
- the **lepton number**: 1 for an electron and its family, and -1 for their antiparticles

The enum [`Particle`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/particles/Particle.java) in the library knows these numbers and the mass, for nine particles.

## Step 1: the energy that comes free

Work in `exercises/src/main/java/jquanta/physics/exercises/level3/WhoStealsTheEnergy.java`.

How much energy comes free, if a neutron becomes a proton and an electron? Give it in megaelectronvolts, MeV.

<details>
<summary>Hint: the design</summary>

You will need more decays later, so make a type for them:

```java
record Decay(Particle before, List<Particle> after) {

    Energy energy() {
        // The mass before, minus the masses after
    }
}
```

`Relativity.restEnergy(mass)` is E = mc².

</details>

<details>
<summary>The answer</summary>

**0.7823 MeV.** That is a lot for an electron: its own mass is only 0.511 MeV.

</details>

## Step 2: what you should see

Suppose that there are only two pieces: the proton and the electron. The neutron stood still, so the total momentum is zero. Then both pieces must fly apart in opposite directions, with the *same* momentum p. The energy of motion of each piece is:

**energy = √(rest² + p²) − rest**

Here, *rest* is the energy of its mass, and p is in MeV too.

Search for the momentum at which both pieces together have exactly the energy of step 1. How much does the electron get?

<details>
<summary>Hint</summary>

More momentum is always more energy. So use the search from [What a fish sees](../4_what_a_fish_sees/what_a_fish_sees.md): start with 0 and 10 MeV, try the middle, and keep the half in which the answer must be.

The proton gets very little energy, and then √(rest² + p²) − rest is a small difference between two large numbers. Your computer loses digits there. This is the same formula, without that problem:

```java
return p * p / (Math.sqrt(rest * rest + p * p) + rest);
```

</details>

<details>
<summary>The answer</summary>

The electron gets **0.7816 MeV**, and the proton 0.00075 MeV. The proton is so heavy that it hardly moves.

There is only one answer. So *every* electron should have the same energy, always.

</details>

## Step 3: what they saw

They saw something else. The electrons had all kinds of energies, from almost nothing up to the maximum. Did the electrons perhaps lose energy on their way out?

In 1927, Charles Ellis and William Wooster found a way to know. They put radioactive bismuth-210 in a small, closed block of metal, and measured how warm it became. In there, no energy of an electron can hide. For each decay, 1.05 MeV should come free. They measured 0.344 MeV.

Which part of the energy was missing?

<details>
<summary>The answer</summary>

**67%**, two thirds. And it wasn't in the metal either. It had gone straight through the walls, and nobody had noticed.

</details>

## Step 4: a description of the thief

A thief leaves traces. Look at the other books: the charge, the baryon number and the lepton number.

1. Give your record a method that tells how much is missing for each of the three numbers. What is missing if a neutron becomes a proton and an electron?
2. So which particle in `Particle` can be the thief?
3. Write a method `possible`. A decay is possible if all three books balance *and* energy comes free. Which of these are possible?

| | Before | After |
|---|---|---|
| A | neutron | proton, electron |
| B | neutron | proton, electron, antineutrino |
| C | neutron | proton, electron, neutrino |
| D | proton | neutron, positron, neutrino |
| E | proton | positron, pion |
| F | electron | neutrino, photon |
| G | muon | electron, neutrino, antineutrino |
| H | pion | photon, photon |

<details>
<summary>Hint</summary>

The three books work in the same way, so write the method only once. Give it the number that it must look at:

```java
int missing(ToIntFunction<Particle> number) {
    return number.applyAsInt(before)
            - after.stream().mapToInt(number).sum();
}
```

You call it with `decay.missing(Particle::charge)`.

</details>

<details>
<summary>The answer</summary>

1. No charge and no baryon number is missing, but a lepton number of **-1** is.
2. The **antineutrino**. It has no charge, so it leaves no trace, and it has almost no mass.
3. Only B, G and H are possible.

| | Books balance? | Energy | Possible? |
|---|---|---|---|
| A | no | 0.782 MeV | no |
| B | yes | 0.782 MeV | **yes** |
| C | no | 0.782 MeV | no |
| D | yes | -1.804 MeV | no, a loose proton can't pay for it |
| E | no | 802.8 MeV | no |
| F | no | 0.511 MeV | no |
| G | yes | 105.1 MeV | **yes** |
| H | yes | 135.0 MeV | **yes** |

Luckily, E is not possible. Otherwise, all atoms would slowly disappear. And D does happen inside some atoms, because there the other protons and neutrons can pay the 1.8 MeV. Hospitals use that for a PET scan.

</details>

## Step 5: how much does it steal?

Now there are three pieces, and they can share the energy in many ways. In 1933, Enrico Fermi calculated how often each way happens. For an electron with energy T:

**chance ∝ p × E × (Q − T)²**

- Q is all the energy, from step 1.
- E = T + 0.511 MeV is the energy of the electron with its mass.
- p = √(E² − 0.511²) is its momentum, in MeV.
- Q − T is what the thief gets.

1. Draw a [chart](../../drawing_a_chart.md) of it. Which energy happens most?
2. Let 100,000 neutrons fall apart. How much does the electron get on average? And which part goes to the antineutrino?

<details>
<summary>Hint: numbers with this chance</summary>

Throw darts at your chart. Choose a random energy between 0 and Q, and a random height between 0 and the top. Is the dart below the line? Then use that energy. If not, throw again. So energies where the line is high come out more often.

`HistogramAnimation` in JQuanta Common shows how they pile up:

```java
HistogramAnimation histogram =
        new HistogramAnimation("Neutrons that fall apart");
histogram.setBins(0, 0.8, 20);
histogram.setExperiment(() -> throwEnergy(random));
histogram.show();
```

</details>

<details>
<summary>What the chart should look like</summary>

![A wide hill from 0 to 0.78 megaelectronvolts, with its top at 0.25. A single line at 0.78 shows where all electrons would be if nobody steals](energy_chart.png)

</details>

<details>
<summary>The answer</summary>

1. 0.25 MeV.
2. The electron gets 0.303 MeV on average. The antineutrino takes the rest: **61%**.

Almost no electron gets everything. That is the hill that people measured, and could not explain.

</details>

## Step 6: catch the thief

Pauli was afraid that he had invented something that nobody could ever find. Was he right to worry?

Sometimes, an antineutrino hits a proton. For that, each proton is a target of only 6.3 × 10⁻⁴⁸ square meters. How much water does an antineutrino have to go through, on average, before it hits one? Only the two protons of the hydrogen in a molecule count. A molecule of water weighs 18.015 Da.

<details>
<summary>Hint</summary>

First calculate how many of those protons are in a cubic meter of water. The unit is `Mass.Unit.Da`. The distance is 1 ÷ (protons in a cubic meter × target).

</details>

<details>
<summary>The answer</summary>

**251 light-years** of water. For an antineutrino, the Earth is as clear as glass.

</details>

And still, it was caught. In 1956, Clyde Cowan and Frederick Reines put tanks of water next to a nuclear reactor, 12 meters below the ground. So many antineutrinos came out of it that about three per hour hit something. When the reactor was off, there were fewer. The law was saved, 26 years after the letter.

## What it means for people

Neutrinos from the Sun fly through you right now, billions every second, day and night. They come straight from its center, so with a large detector you can look *inside* the Sun.

There is something else to learn. Two things were possible: a law that had always worked was wrong, or there was something that nobody could see. Both ideas sounded crazy. What helped was not to choose the nicest one, but to ask: what would we see if it's true? And then to look for it, for 26 years.

## How sure is this?

- **Measured:** the masses, the 0.344 MeV of 1927, with an error of 0.040, and the target of 6.3 × 10⁻⁴⁸ square meters. That target is an average for a reactor. For the slower antineutrinos of our neutron, it's zero: with less than 1.8 MeV, they can't do this at all.
- **Left out:** the proton pulls at the electron when it leaves. For a neutron, that changes the hill only a bit. For heavy atoms such as bismuth, it changes a lot.
- **Left out:** the mass of the neutrino. It isn't exactly zero, but it's more than 500,000 times as light as an electron.
- **Left out:** there are three kinds of neutrinos. In decay G, the neutrino belongs to the muon. Each kind has its own book, and those balance too.
- **Left out:** the energy of the neutron itself. We let it stand still.

## Extra challenges

- **Slow electrons.** Which part of the electrons gets less than 0.1 MeV?
- **Your own decay.** Can you invent a decay with the particles of `Particle` that balances, but costs energy? Then let your program search for all decays into two particles that are possible.
- **Fifteen minutes.** Use [`Decay`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/modern/Decay.java) from the library, in `jquanta.physics.modern`. A neutron has a half-life of 608 seconds. A neutron from the Sun with 1 MeV needs about three hours to get here. Which part arrives?

<details>
<summary>The answers</summary>

- **Slow electrons:** 11%.
- **Your own decay:** a photon that becomes an electron and a positron. The books balance, but it costs 1.022 MeV. A loose photon can't do that by itself. Your program finds five decays into two particles that are possible:

  | Before | After |
  |---|---|
  | muon | electron, photon |
  | pion | photon, photon |
  | pion | electron, positron |
  | pion | neutrino, antineutrino |
  | pion | muon, positron |

  A pion almost always becomes two photons, and very rarely an electron and a positron. The other three, nobody has ever seen. For the muon, scientists in Switzerland really looked: if it happens at all, it is less than once in 6 million million times. So a book is missing in our program. An electron and a muon each have their *own* lepton number.
- **Fifteen minutes:** three hours is almost 18 half-lives, so about 1 in 230,000.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The letter:** [Pauli's letter of 4 December 1930](https://www.pp.rhul.ac.uk/~ptd/TEACHING/PH2510/pauli-letter.html), in English.
- **The experiment of 1927:** Allan Franklin, [The Machine Speaks Falsely](https://www.colorado.edu/physics/sites/default/files/attached-files/themachinespeaksfalsely.pdf) (2010), page 9 to 12. The 1.05 MeV: [the introduction of a thesis](https://arxiv.org/abs/1006.0960) (2010), which tells the story of the neutrino.
- **The neutron:** [Free neutron decay](https://en.wikipedia.org/wiki/Free_neutron_decay) on Wikipedia.
- **The formula of step 5:** [Beta decay](https://en.wikipedia.org/wiki/Beta_decay) on Wikipedia, without the correction for the pull of the proton.
- **The decays of the pion:** [Pion](https://en.wikipedia.org/wiki/Pion) on Wikipedia. The muon that nobody has seen: [the MEG II experiment](https://arxiv.org/abs/2504.15711) (2025).
- **The catch, and the target:** [Cowan–Reines neutrino experiment](https://en.wikipedia.org/wiki/Cowan%E2%80%93Reines_neutrino_experiment) on Wikipedia.

**Next:** [One electron, two slits](../22_one_electron_two_slits/one_electron_two_slits.md)
