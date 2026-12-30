# Why does a thick string sound low?

**The six strings of a guitar are just as long, and pulled about as hard. So why does the thick one sound so low? And how hard must you pull a string to tune it?**

![The six strings of a guitar run from the nut to the bridge. They are just as long, but the thin string at the top plays E4 at 330 Hz and the thick string at the bottom plays E2 at 82 Hz. A wave runs along the thick string to the bridge and back](guitar.svg)

Pluck the thick string of a guitar, and then the thin one. The thick string hums low, the thin one sings high: two octaves higher. Yet both strings run from the same nut to the same bridge. And when you turn the tuning pegs, you pull them about as hard.

The difference is in the mass. Pluck a string, and a wave runs along it to the end, bounces back, and comes back again. A heavy string is slow, so that trip takes longer, and the note is lower. In this exercise you find out how much heavier the thick string is, how fast the waves run, and how hard you must pull a string to play exactly the right note. You use the real numbers of a real set of strings.

- **Level:** 1, from about 13 years old
- **Physics:** waves on a string, tension, mass per meter, and the frequency of a note
- **Java:** your own methods, a `record`, a list, a `for` loop and a chart
- **You get:** an empty file

**Guess first:** one meter of the thin string has a mass of less than half a gram. How much heavier is one meter of the thick string? 2 times? 4 times? 16 times?

## The physics: a wave that goes there and back

When you pluck a string, you make a little bump in it. The bump runs along the string as a **wave**. How fast it runs depends on two things:

- the **tension** *T*: how hard the string is pulled, in newtons. A tighter string pulls the bump back faster.
- the **mass per meter** *μ* (the Greek letter "mu"): how many kilograms one meter of string has. A heavier string is slower to get moving.

The speed of the wave is:

**v = √(T ÷ μ)**

The wave runs to the bridge, bounces back, and returns to the nut. Then the string is back where it started, and it begins again. That's one vibration. The wave travels twice the length *L* of the string in that time, so the number of vibrations per second, the **frequency** of the note, is:

**f = v ÷ (2 × L)**

A frequency is in hertz (Hz): 1 Hz is one vibration per second. In Java a mass per meter is a `LinearDensity`, with the unit `LinearDensity.Unit.kg_m`. The tension is a `Force`, and the note a `Frequency`.

## Step 1: from pounds and inches to grams and newtons

We use the strings of a **D'Addario EXL110** set, a common set for an electric guitar. D'Addario gives its numbers in pounds and inches. The mass per length is the mass of one inch of string, in pounds. The tension is in pounds as well: a pound of tension pulls as hard as gravity pulls on a mass of one pound. That's a *pound-force*, `Force.Unit.lbf` in Java.

| String | Note | Name at D'Addario | Mass per length (lb/in) | Tension (lbs) |
|---|---|---|---|---|
| 6, the thick one | E2 | NW046 | 0.0003696856 | 16.9 |
| 5 | A2 | NW036 | 0.0002335926 | 19.0 |
| 4 | D3 | NW026 | 0.0001265761 | 18.4 |
| 3 | G3 | PL017 | 0.0000640538 | 16.6 |
| 2 | B3 | PL013 | 0.0000374571 | 15.4 |
| 1, the thin one | E4 | PL010 | 0.0000221639 | 16.2 |

The three thin strings (PL) are plain steel wire. The three thick ones (NW) have a nickel-plated steel wire wound around a steel core, to make them heavier.

1. Turn the mass per length of the thin E4 string and the thick E2 string into kilograms per meter. What is the mass of one meter of each string, in grams?
2. Turn their tensions into newtons.
3. How many times as heavy is the thick string? And how many times as hard is it pulled?
4. How hard do all six strings pull together, in pounds and in newtons? What mass would gravity pull down just as hard?

Work in `exercises/src/main/java/jquanta/physics/exercises/level1/WhyDoesAThickStringSoundLow.java`. Make a `record` for a string, with its note, its frequency, its mass per meter and its tension, and put the six strings in a list. You need the frequencies of the notes in step 3.

<details>
<summary>Hint: from pounds per inch to kilograms per meter</summary>

Make a mass of the pounds, and divide it by one inch. Then ask DJUnits to give the answer as a mass per meter:

```java
Mass oneInch = new Mass(0.0000221639, Mass.Unit.lb);
LinearDensity thin = oneInch
        .divide(new Length(1, Length.Unit.in))
        .as(LinearDensity.Unit.kg_m);
```

By hand: a pound is 0.45359237 kilograms and an inch is 0.0254 meters. So multiply by 0.45359237 and divide by 0.0254. That's 17.858 times the number of pounds per inch. Check that your program agrees.

For the mass of one meter, multiply the mass per meter by a `Length` of one meter. That gives a `Mass`, and `Mass.Unit.g` is grams.

</details>

<details>
<summary>Hint: the tension, and the mass that pulls as hard</summary>

```java
Force tension = new Force(16.2, Force.Unit.lbf);
```

`tension.si` gives you the newtons. Add the six tensions with `add`, starting at `Force.ZERO`. For the mass, divide the force by gravity: `total.divide(PhysicalConstants.EARTH_GRAVITY)` gives a `Mass`.

</details>

<details>
<summary>The answer</summary>

1. The thin string: 0.000396 kilograms per meter, so one meter has **0.396 grams**. The thick string: 0.006602 kilograms per meter, so one meter has **6.602 grams**.
2. The thin string is pulled with 72.1 N, the thick string with 75.2 N.
3. The thick string is **16.68 times as heavy**, but it is pulled only 1.043 times as hard. Did you guess that much?
4. 102.5 pounds, or 456 N. That's as hard as a mass of **46.5 kilograms** hanging from the neck of the guitar, all the time.

</details>

## Step 2: how fast is the wave?

Use `VibratingString.waveSpeed(tension, massPerMeter)` from the library to work out v = √(T ÷ μ). How fast does the wave run along the thin string, and along the thick string? Compare it with the speed of sound in the air: `Waves.speedOfSound(temperature)`, in a room of 20 °C.

<details>
<summary>Hint</summary>

```java
Speed speed = VibratingString.waveSpeed(tension, thin);
Speed sound = Waves.speedOfSound(
        new Temperature(20, Temperature.Unit.degC));
```

`speed.getInUnit(Speed.Unit.m_s)` gives the meters per second.

</details>

<details>
<summary>The answer</summary>

- The thin string: **427 m/s**. That's faster than sound in the air, which is 343 m/s!
- The thick string: **107 m/s**.

The wave on the thin string is 4.0 times as fast. Look: the thick string is 16.68 times as heavy, and pulled 1.043 times as hard. 16.68 ÷ 1.043 is 16, and the square root of 16 is 4.

</details>

## Step 3: the note

A Fender Stratocaster has a **scale length** of 25.5 inches: that's the length of the strings, from the nut to the bridge.

1. How many centimeters is that?
2. Work out f = v ÷ (2 × L) for all six strings, with their own tension. Compare your notes with the real notes of a guitar in tune:

| Note | E2 | A2 | D3 | G3 | B3 | E4 |
|---|---|---|---|---|---|---|
| Frequency (Hz) | 82.40689 | 110.0000 | 146.8324 | 195.9977 | 246.9417 | 329.6276 |

<details>
<summary>Hint</summary>

```java
Length scaleLength = new Length(25.5, Length.Unit.in);
Frequency note = speed.divide(scaleLength.scaleBy(2));
```

The library knows this as well: `VibratingString.frequency(length, tension, massPerMeter)`. Use a `for` loop over your list of strings.

</details>

<details>
<summary>The answer</summary>

1. 25.5 inches is 64.77 centimeters.
2. The notes of your program:

| Note | Your program (Hz) | The real note (Hz) |
|---|---|---|
| E2 | 82.4 | 82.4 |
| A2 | 109.9 | 110.0 |
| D3 | 146.9 | 146.8 |
| G3 | 196.1 | 196.0 |
| B3 | 247.0 | 246.9 |
| E4 | 329.4 | 329.6 |

Almost exactly right! The small differences are because D'Addario rounds the tensions to a tenth of a pound. A guitar with these strings, pulled this hard, is in tune.

</details>

## Step 4: tune it

Now turn it around. When you tune a guitar, you turn the peg until the string plays the right note. How hard must you pull then? Turn f = √(T ÷ μ) ÷ (2 × L) around, and you get:

**T = μ × (2 × L × f)²**

1. How hard must you pull each string, to play the real note exactly? Give it in newtons and in pounds. Compare it with the tension of D'Addario in step 1.
2. Some songs use **drop D** tuning: the thick string plays a D2 of 73.41619 Hz instead of the E2. How hard is that string pulled then?

<details>
<summary>Hint</summary>

Use `VibratingString.tension(frequency, length, massPerMeter)` from the library. `tension.getInUnit(Force.Unit.lbf)` gives the pounds.

Or work it out yourself: `frequency.multiply(length.scaleBy(2))` is the speed of the wave. Then T = μ × v × v.

</details>

<details>
<summary>The answer</summary>

1. The tension for each note:

| Note | Newtons | Pounds | D'Addario |
|---|---|---|---|
| E2 | 75.2 | 16.91 | 16.9 |
| A2 | 84.7 | 19.04 | 19.0 |
| D3 | 81.8 | 18.38 | 18.4 |
| G3 | 73.7 | 16.58 | 16.6 |
| B3 | 68.4 | 15.39 | 15.4 |
| E4 | 72.2 | 16.22 | 16.2 |

That's how D'Addario works out its tensions: from the mass per length, the scale length and the note.

2. **59.7 N, or 13.42 pounds.** That's 15.5 N less. A small turn of the peg, and the whole string sounds a step lower.

</details>

## Step 5: press a fret

When you press a string down behind a fret, only the part from that fret to the bridge vibrates. A shorter string plays a higher note. The frets are placed so that each one makes the string 2^(1/12) = 1.0595 times shorter. After 12 frets, it is 2^(12/12) = 2 times shorter.

Press the thick E2 string at the frets 0 to 12, with the tension of step 4. For each fret: how long is the part that vibrates, and what is the note? Which fret plays the note of the next string, the open A2? And what does the 12th fret do?

<details>
<summary>Hint</summary>

At fret `n`, the length is the scale length divided by 2^(n/12):

```java
Length length = scaleLength.scaleBy(1 / Math.pow(2, fret / 12.0));
```

Write `12.0`, not `12`. In Java, `5 / 12` is 0, because both are whole numbers.

</details>

<details>
<summary>The answer</summary>

| Fret | Length (cm) | Note (Hz) |
|---|---|---|
| 0 | 64.77 | 82.4 |
| 1 | 61.13 | 87.3 |
| 2 | 57.70 | 92.5 |
| 3 | 54.46 | 98.0 |
| 4 | 51.41 | 103.8 |
| 5 | 48.52 | **110.0** |
| 6 | 45.80 | 116.5 |
| 7 | 43.23 | 123.5 |
| 8 | 40.80 | 130.8 |
| 9 | 38.51 | 138.6 |
| 10 | 36.35 | 146.8 |
| 11 | 34.31 | 155.6 |
| 12 | 32.39 | **164.8** |

The **5th fret** plays 110.0 Hz: the open A2 string. So you can tune the A string by ear: press the thick string at the 5th fret, and turn the peg of the A string until both sound the same.

The **12th fret** is exactly in the middle of the string. Half the length gives twice the frequency: 164.8 Hz is E3, one octave higher than the open string.

</details>

## Step 6: a chart

Draw a [chart](../../drawing_a_chart.md) of the note against the mass of one meter of string, from 0.2 to 7 grams. Use the scale length of 25.5 inches and a tension of 75 N for all of them. Put the six real strings in it as well, each as a dot at its own tension.

1. What happens to the note when a string is four times as heavy?
2. Two octaves higher is four times the frequency. How many times as heavy must a string be to play two octaves lower, at the same tension? Why is the real thick string a bit heavier than that?

<details>
<summary>Hint</summary>

```java
chart.setXAxis("Mass of one meter of string", Mass.Unit.g);
chart.setYAxis("Note", Frequency.Unit.Hz);
```

Count in small steps of 0.05 grams, with a `for` loop over whole numbers. A line with only one point is drawn as a dot. So give every string its own name.

</details>

<details>
<summary>What the chart should look like</summary>

![A line that goes down from about 470 Hz at 0.2 grams per meter to 80 Hz at 7 grams per meter, steeply at first and then slowly. The dots of the six strings lie close to the line, A2 a bit above it and B3 a bit below it](guitar_chart.png)

</details>

<details>
<summary>The answer</summary>

1. A string of 1 gram per meter plays 211 Hz, and a string of 4 grams per meter 106 Hz. **Four times as heavy gives half the note.** That's the square root in v = √(T ÷ μ).
2. **16 times as heavy:** 4 × 4. The real thick string is pulled 1.043 times as hard as the thin one, and a tighter string plays higher. To make up for that, it must be 16 × 1.043 = 16.69 times as heavy. That's the 16.68 of step 1.

The dot of A2 is above the line, because that string is pulled harder than 75 N: 84.7 N. The dot of B3 is below it, with 68.4 N.

</details>

## How sure is this?

- **From real sources:** the mass per length and the tension of every string of the D'Addario EXL110 set, the scale length of 25.5 inches of Fender and of 24.75 inches of Gibson, the frequencies of the notes, the rule of 2^(1/12) for the frets, the formulas for a vibrating string, and the speed of sound.
- **Our choice:** the EXL110 set. D'Addario calls its XL Nickel Wound strings its most popular guitar strings, but there are many other sets. Also our choice: the 75 N in the chart, and the 20 °C of the room in step 2.
- **Left out:**
  - A string doesn't only play its note. It also vibrates in 2, 3 or more pieces at the same time, a bit softer. These *overtones* give a guitar its own sound. We only worked out the lowest note.
  - When you press a string down to a fret, it pulls a little harder, so it plays a tiny bit higher. That's why the bridge is moved a little, so that the 12th fret plays exactly in tune.
  - A wound string is also a bit stiff, and a real string stretches when you tune it. Our formulas are for a perfectly flexible string.
  - D'Addario rounds its tensions to a tenth of a pound, so step 3 is a little off. Its online calculator gives more digits.

## Extra challenges

- **The odd one:** on which fret of the G3 string do you play the open B3? Let your program try one fret at a time, until the note is high enough. On the other strings, it's the 5th fret. Why is this one different?
- **Swap the strings:** put the thin E4 string where the thick one goes, and tune it to E2. How hard is it pulled now? And the thick string, tuned to E4?
- **A Gibson:** a Gibson Les Paul has a scale length of 24.75 inches. With the same thick string, tuned to E2, how hard is it pulled? How many times as hard as on the Fender?

<details>
<summary>Some answers</summary>

- **The odd one:** the **4th fret**. B3 ÷ G3 is 246.9417 ÷ 195.9977 = 1.2599, and that's 2^(4/12). From E to A, from A to D, from D to G and from B to E it's five frets, but from G to B only four.
- **Swap the strings:** the thin string at E2 is pulled with only 4.5 N, or 1.01 pounds. It would be very slack. The thick string at E4 needs 1204 N, or 271 pounds: as hard as gravity pulls on 123 kilograms. That's 16 times the normal tension. Don't try it!
- **A Gibson:** 70.9 N, or 15.93 pounds. That's 0.942 times as hard: 24.75 ÷ 25.5, squared. With the same strings and notes, the strings of a shorter guitar are pulled less hard.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The tensions of the EXL110 set:** the String Tension Chart on [EXL110 XL Nickel Wound Electric Guitar Strings, Regular Light, 10-46](https://www.daddario.com/products/exl110-xl-nickel-wound-electric-guitar-strings-regular-light-10-46) of D'Addario, for a scale length of 25.5 inches. That page also says that the XL Nickel Wound strings are D'Addario's most popular guitar strings, made of nickel-plated steel wound onto a steel core.
- **The mass per length of each string:** the [String Tension Pro](https://www.daddario.com/pages/string-tension-pro-string-tension-calculator) calculator of D'Addario, which uses the mass per length of each string, in pounds per inch. It gives the same tensions with more digits: 16.913 pounds for the NW046 string at E2, and 16.224 pounds for the PL010 string at E4. Your program in step 4 agrees.
- **The scale lengths:** [Scale length (string instruments)](https://en.wikipedia.org/wiki/Scale_length_(string_instruments)) on Wikipedia: 25.5 inches for the Fender Stratocaster and Telecaster, and 24 3/4 inches for most Gibson electric guitars, such as the Les Paul.
- **The notes:** [Piano key frequencies](https://en.wikipedia.org/wiki/Piano_key_frequencies) on Wikipedia, for E2, A2, D3, G3, B3, E4, and for D2 and E3. Standard tuning E A D G B E: [Guitar tunings](https://en.wikipedia.org/wiki/Guitar_tunings) on Wikipedia. Drop D: [Drop D tuning](https://en.wikipedia.org/wiki/Drop_D_tuning) on Wikipedia.
- **The frets:** [Fret](https://en.wikipedia.org/wiki/Fret) on Wikipedia: each fret is 2^(1/12) times closer to the bridge, the 12th fret is in the middle, pressing a string to a fret makes it pull harder, and the bridge is moved a little so that the 12th fret plays in tune.
- **The formulas:** [String vibration](https://en.wikipedia.org/wiki/String_vibration) on Wikipedia: v = √(T ÷ μ) and f = v ÷ (2 × L).
- **The pound and the inch:** a pound is exactly 0.45359237 kilograms, and an inch exactly 0.0254 meters, on [Pound (mass)](https://en.wikipedia.org/wiki/Pound_(mass)) and [Inch](https://en.wikipedia.org/wiki/Inch) on Wikipedia. DJUnits uses the same numbers.
- **The speed of sound:** 331 m/s at 0 °C and 343 m/s at 20 °C, from OpenStax, [University Physics, volume 1, section 17.2](https://openstax.org/books/university-physics-volume-1/pages/17-2-speed-of-sound).

**Next:** [How do you find an invisible planet?](../16_how_do_you_find_an_invisible_planet/how_do_you_find_an_invisible_planet.md)
