# Why does induction not heat an aluminum pan?

**Put a steel pan on an induction hob, and it is hot in a minute. Put an aluminum pan there, and almost nothing happens. But both are metal!**

![Two pans on an induction hob. Under the glass, a coil makes a magnetic field that goes back and forth 25,000 times per second. The steel pan gets hot in a thin layer at its bottom. The aluminum pan hardly gets warm](induction.svg)

An induction hob (in America: an induction cooktop) has no flame and no glowing plate. Under the glass is a flat coil of copper wire. A current goes back and forth through it, about 25,000 times per second. That makes a magnetic field that goes back and forth too. The field makes a current in the bottom of the pan, and that current heats the pan. Only the pan gets hot. The glass only gets warm from the pan.

Aluminum carries a current very well: power lines are made of it. So why does an aluminum pan hardly get warm? You find out with the numbers of a real hob, from a document of the chip maker onsemi, and with a table from 1973 of one of the first induction hobs.

- **Level:** 2, from about 15 years old
- **Physics:** a coil and a capacitor that swing together, the skin effect, resistance and heat
- **Java:** the DJUnits quantities `ElectricalInductance`, `ElectricalCapacitance` and `Frequency`, a `record`, loops, and a chart
- **You get:** an empty file

**Guess first:** on the same hob, with the same current in the coil, a steel pan gets 2450 watts. How much does an aluminum pan get? About half of that, about a tenth, or even less?

## The physics: a coil, a capacitor, and a thin skin

**The coil and the capacitor.** The coil is an *inductor*. It doesn't like it when its current changes, so it keeps a current going for a while. How strongly it does that is its *inductance* L, in henry (H). Next to the coil, the hob has a *capacitor*, which stores charge. Its *capacitance* C is in farad (F).

Together, they swing like a child on a swing. The capacitor pushes a current through the coil. The coil keeps that current going, and fills the capacitor the other way around. Then it all goes back, again and again. That happens at the *resonant frequency*:

**f = 1 ÷ (2π × √(L × C))**

The electronics of the hob give the swing a push at the right moments, so it keeps going.

**The current in the pan.** The magnetic field of the coil goes back and forth through the bottom of the pan. That makes a current there, which goes round and round. The bottom of the pan is like one thick ring of wire. And just like in a wire, the heat is **current × current × resistance**.

**The skin effect.** A current that goes back and forth this fast doesn't use the whole bottom of the pan. It stays close to the surface, in a thin "skin". The deeper you go, the smaller the current. How thick that skin is, is the *skin depth* δ (the Greek letter delta):

**δ = √(ρ ÷ (π × f × µ₀ × µᵣ))**

- ρ (rho) is the *resistivity* of the metal: how hard it is for a current to get through it, in ohm meters (Ω·m).
- µ₀ is the magnetic constant: 1.257 × 10⁻⁶ henry per meter.
- µᵣ is the *relative permeability*: how many times stronger a magnetic field gets inside the metal. For aluminum and copper, it is 1. For steel, which a magnet sticks to, it is in the hundreds.

At one skin depth, the current is only 37% of the current at the surface. The heat goes with the current *squared*, so it drops even faster. Of all the heat, the part **1 − e^(−2 × d ÷ δ)** is made in the top layer of thickness d.

**The resistance of the skin.** Take a square piece of that skin. Its resistance is:

**R = ρ ÷ δ**

That is true for a square of 1 cm, and for a square of 1 m. A larger square is a wider road for the current, but also a longer one, so the size makes no difference. The same current makes more heat where R is higher. That is the secret of this exercise.

You don't have to type these formulas. They are in [`AlternatingCurrent`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/electricity/AlternatingCurrent.java), in the `jquanta.physics.electricity` package: `resonantFrequency`, `skinDepth` and `surfaceResistance`. DJUnits has no quantity for a resistivity, so you make it yourself, as a resistance times a length: Ω times m.

## The numbers

| What | Value | Where from |
|---|---|---|
| The coil | 29.5 µH (microhenry) | a hob in the document of onsemi |
| The capacitors | two of 680 nF (nanofarad) | the same hob |
| Full power | 2450 W, at 24.7 kHz | measured on the same hob |
| Carbon steel | ρ = 0.23 µΩ·m, µᵣ = 200 | the table of Moreland, 1973 |
| Aluminum | ρ = 0.0285 µΩ·m, µᵣ = 1 | the same table |
| Copper | ρ = 0.0173 µΩ·m, µᵣ = 1 | the same table (see "How sure is this?") |
| The highest sound that you hear | 20 kHz | young people, see "Where the numbers come from" |

A pan of carbon steel is the kind of pan that a magnet sticks to. The MINERAL B pans of de Buyer, for example, are made of carbon steel of 3 mm thick.

## Step 1: the frequency of the hob

In this hob, the coil sees the two capacitors side by side. Then their capacitances add up. How large is C together? And at which frequency do the coil and the capacitors swing?

<details>
<summary>Hint</summary>

DJUnits has only one unit for inductance as a name: `ElectricalInductance.Unit.H`. For microhenry, use a text: `ElectricalInductance.of(29.5, "muH")`. A capacitor is `new ElectricalCapacitance(680, ElectricalCapacitance.Unit.nF)`, and `add` adds two of them. Then `AlternatingCurrent.resonantFrequency(coil, capacitance)` gives a `Frequency`. With `getInUnit(Frequency.Unit.kHz)`, you get it in kilohertz.

</details>

<details>
<summary>The answer</summary>

Together, the capacitors have **1.36 µF**. The coil and the capacitors swing at **25.1 kHz**: 25,100 times per second.

The note measured the most power, 2450 W, at 24.7 kHz. That is very close. A swing goes highest if you push it at its own rhythm, and so does the current in the coil. To give less power, the hob pushes at a higher frequency: the note measured 1200 W at 45 kHz.

</details>

## Step 2: why so fast?

A coil with a current that goes back and forth can buzz, just like a loudspeaker. The chip maker Infineon writes that the frequency of a hob should not be lower than 20 kHz, "upper limit of human audible range".

Keep the same coil, and try other capacitors: 1, 2, 3 and 4 µF. Which frequency do you get with each? Which ones could you hear?

<details>
<summary>Hint</summary>

A `for` loop from 1 to 4 does it. With `frequency.le(highest)`, you check if a `Frequency` is lower than or equal to another one.

</details>

<details>
<summary>The answer</summary>

| Capacitor | Frequency | Could you hear it? |
|---|---|---|
| 1 µF | 29.3 kHz | no |
| 2 µF | 20.7 kHz | no, but only just |
| 3 µF | 16.9 kHz | yes |
| 4 µF | 14.7 kHz | yes |

A larger capacitor makes a slower swing. With 3 or 4 µF, the hob could whistle in your kitchen. So the hob stays above 20 kHz. Older people hear less of the high sounds, but young people hear up to 20 kHz.

</details>

## Step 3: how deep does the current go?

Make a `record` for a metal, with its name, its resistivity and its relative permeability. Make one for carbon steel, aluminum and copper. For each of them, how deep does the current go, at the frequency of the hob? And which part of the heat is made in the top 0.1 mm of the bottom?

<details>
<summary>Hint</summary>

A resistivity of 0.23 µΩ·m is a resistance times a length:

```java
SIQuantity steel = new ElectricalResistance(
        0.23, ElectricalResistance.Unit.muohm)
        .multiply(new Length(1, Length.Unit.m));
```

`AlternatingCurrent.skinDepth(resistivity, relativePermeability, frequency)` gives the skin depth. For the heat, `layer.divide(depth).si` gives d ÷ δ as a plain number, and `Math.exp` does the e^ part.

</details>

<details>
<summary>The answer</summary>

| Metal | Skin depth | Heat in the top 0.1 mm |
|---|---|---|
| Carbon steel | 0.108 mm | 84% |
| Aluminum | 0.536 mm | 31% |
| Copper | 0.418 mm | 38% |

In the steel pan, almost all the heat is made in a layer of about a tenth of a millimeter, much thinner than its bottom of 3 mm. The rest of the steel only gets warm because the heat flows up from there. The magnetic steel pulls the field in, and that squeezes the current into a very thin skin.

In aluminum and copper, the skin is five times as thick. Copper carries a current even better than aluminum, and that makes its skin a bit thinner.

The table of Moreland, for 24 kHz, says 0.10, 0.56 and 0.43 mm. That is almost the same: his frequency is a bit lower, and he rounded.

</details>

## Step 4: how much heat?

For each metal, how large is the resistance of a square of its skin? How many times as much heat does the steel pan get, with the same current? Say that the current gives the steel pan 2450 W. How much does an aluminum pan get, and a copper pan?

<details>
<summary>Hint</summary>

`AlternatingCurrent.surfaceResistance(resistivity, relativePermeability, frequency)` gives an `ElectricalResistance`. It is very small, so print it in `ElectricalResistance.Unit.mohm`, milliohm. With the same current, the heat goes with R: if R is 10 times as small, so is the heat.

</details>

<details>
<summary>The answer</summary>

| Metal | Resistance of a square | Steel gets ... times as much | Heat with the same current |
|---|---|---|---|
| Carbon steel | 2.1361 mΩ | 1 | 2450 W |
| Aluminum | 0.0532 mΩ | 40 | 61 W |
| Copper | 0.0414 mΩ | 52 | 48 W |

Steel wins twice. Its resistivity is 8 times as high as that of aluminum, *and* its skin is 5 times as thin. So the aluminum pan gets only 61 W, 40 times less. And the guess at the start? Much less than a tenth!

Why doesn't the hob just send more current? For 2450 W in the aluminum pan, it would need √40, so **6.3 times** the current. But the coil is made of copper wire, and a 6.3 times larger current makes 40 times as much heat in the coil too. Then the coil gets about as hot as the pan. So a normal hob sees that something is wrong with the pan, and doesn't heat it.

</details>

## Step 5: the whole picture

Draw a chart with [`SimpleChart`](../../drawing_a_chart.md): the frequency from 10 to 100 kHz, against the heat in the pan, with the same current as in step 4. Draw a line for each metal.

Then: at which frequency would an aluminum pan get as much heat as the steel pan at 25.1 kHz?

<details>
<summary>Hint</summary>

Loop over the metals, and inside that loop, over the frequencies, 1 kHz at a time. The name of the metal is the name of its line.

For the question: if you put the formula for δ in R = ρ ÷ δ, you get R = √(π × f × µ₀ × µᵣ × ρ). So R is the same if **f × µᵣ × ρ** is the same.

</details>

<details>
<summary>What the chart should look like</summary>

![The steel pan gets about 1500 W at 10 kHz, 2450 W at 25 kHz and almost 5000 W at 100 kHz. The lines of aluminum and copper stay close to zero: at 100 kHz, aluminum gets only about 120 W](induction_chart.png)

</details>

<details>
<summary>The answer</summary>

At **40.6 MHz**: 40.6 million times per second. A higher frequency helps aluminum a bit, but very slowly, with the square root. The switches in a hob are made for up to about 100 kHz, and this is 400 times as fast. That is why a normal induction hob just doesn't work with aluminum.

</details>

## How sure is this?

- **From real sources:** the coil, the capacitors, and the 2450 W at 24.7 kHz of the hob of onsemi. The resistivity and permeability of the three metals from the table of Moreland (1973). The 20 kHz of hearing, the 3 mm of the steel pan, the 0.016 mm of aluminum foil, the 90 kHz of Panasonic, and the 100 kHz of the switches.
- **Our choice:** the same current in the coil for every pan, and full power at 25.1 kHz instead of at 24.7 kHz. A real hob changes its frequency, and so its current, to give the power that you want. That is why the steel line in the chart keeps going up: at 100 kHz, a real hob would give less current.
- **Left out:** the permeability of steel is not a fixed number. It depends on how strong the field is: another table gives 100 for carbon steel, for a weak field. Hot metal has a higher resistivity. The pan also changes the coil: onsemi writes that L and the resistance of the load change with the pan, its temperature, and how close it is. Steel also makes some heat by turning its magnetism around all the time (hysteresis), but that is less than a tenth of the heat.
- **A mistake in a source:** in the table of Moreland on Wikipedia, copper has 0.00173 µΩ·m. But its skin depth and resistance only fit 0.0173, and other tables give about 0.017 for copper too. So we use 0.0173.

## Extra challenges

- **A mistake in the note.** The note of onsemi actually writes "a resonant coil of 29.5 mH": millihenry, a thousand times more. Which frequency would that give, with the same capacitors? How do you know that the note means 29.5 µH?
- **Aluminum foil.** Household foil is only 0.016 mm thick, much thinner than the skin depth. Then the current fills the whole foil, and the resistance of a square is ρ ÷ d, with d the thickness. `AlternatingCurrent.surfaceResistance` has a version with a thickness. How much heat would a piece of foil get, with the same current as in step 4?
- **An all-metal hob.** Panasonic makes a hob for restaurants that works with aluminum pans too. It uses frequencies up to 90 kHz. With the same current as in step 4, how much heat does an aluminum pan get at 90 kHz? How many times the current does it need for 2450 W?

<details>
<summary>Some answers</summary>

- **A mistake in the note:** **795 Hz**. That is a loud whistle, right in the middle of what you hear. And the note itself measured the most power at 24.7 kHz. So the coil must be 29.5 µH.
- **Aluminum foil:** a square has 1.78 mΩ, so the foil gets **2043 W**, almost as much as the steel pan! But a thin foil can't hold that much heat. It melts. That is why makers of hobs say: never put aluminum foil on an induction hob.
- **An all-metal hob:** **115 W**, almost twice as much as at 25.1 kHz. For 2450 W, it still needs **4.6 times** the current. So such a hob needs a stronger circuit too, not only a higher frequency.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The hob, its coil and its capacitors:** onsemi, [Induction Cooking: Everything You Need to Know](https://www.onsemi.com/pub/Collateral/AND9166-D.PDF), application note AND9166/D, 2014. It gives the coil and the capacitors, the power at 24.7 and 45 kHz, and the switches that approach 100 kHz.
- **Not below 20 kHz:** Infineon, [Reverse-conducting IGBTs for induction cooking and resonant applications](https://www.infineon.com/dgdl/Infineon-AN2014_01_Reverse_Conducting_IGBT-ApplicationNotes-v03_01-EN.pdf), application note AN2014-01, 2021.
- **The metals at 24 kHz:** the table "Skin depth at 24 kHz" in [Induction cooking](https://en.wikipedia.org/wiki/Induction_cooking) on Wikipedia. It comes from W. C. Moreland, [The Induction Range: Its Performance and Its Development Problems](https://doi.org/10.1109/TIA.1973.349892), IEEE Transactions on Industry Applications, 1973. The same article tells about the coil getting as hot as the pan, the hysteresis, and aluminum foil.
- **The all-metal hob:** [the press release of Panasonic](https://www.prnewswire.com/news-releases/panasonic-introduces-groundbreaking-new-induction-cooktop-providing-extraordinary-commercial-cooking-performance-with-all-kinds-of-metal-cookware-300404902.html), 2017.
- **The highest sound that you hear:** [Hearing range](https://en.wikipedia.org/wiki/Hearing_range) on Wikipedia.
- **The steel pan:** [Steel frying pan MINERAL B Ø26cm](https://www.debuyer.com/en/steel-frying-pan-mineral-b-o26cm-1457.html) of de Buyer.
- **Aluminum foil:** [Aluminium foil](https://en.wikipedia.org/wiki/Aluminium_foil) on Wikipedia.
- **Other tables:** [Electrical resistivity and conductivity](https://en.wikipedia.org/wiki/Electrical_resistivity_and_conductivity) and [Permeability (electromagnetism)](https://en.wikipedia.org/wiki/Permeability_(electromagnetism)) on Wikipedia.
- **The physics:** [LC circuit](https://en.wikipedia.org/wiki/LC_circuit) and [Skin effect](https://en.wikipedia.org/wiki/Skin_effect) on Wikipedia.

**Next:** [Does your phone need Einstein?](../18_does_your_phone_need_einstein/does_your_phone_need_einstein.md)
