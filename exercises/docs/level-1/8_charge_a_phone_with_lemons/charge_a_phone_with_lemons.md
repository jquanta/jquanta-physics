# Charge a phone with lemons

**Put a zinc nail and a copper coin in a lemon, and you have a battery. How many lemons do you need to charge your phone?**

![A phone that is connected to a row of six lemons. Each lemon gives 0.9 volt, and the phone needs 5 volt](lemons.svg)

- **Level:** 1, from about 13 years old
- **Physics:** voltage, current, resistance, and Ohm's law
- **Java:** methods, a loop in a loop, and searching for the best answer
- **You get:** an empty file

**Guess first**, and write it down: do you need 5 lemons, 50 or 500?

## The physics: pushing and flowing

Think of water in a hose:

- The **voltage** is how hard the water is pushed. You measure it in volt (V).
- The **current** is how much water flows. You measure it in ampere (A).
- The **resistance** is how narrow the hose is. You measure it in ohm (Ω).

Push harder, and more flows. Make the hose narrower, and less flows. That is *Ohm's law*:

**current = voltage ÷ resistance**

The class [`Electricity`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/electricity/Electricity.java) in the library knows this law. DJUnits has long names for these three: `ElectricPotential`, `ElectricCurrent` and `ElectricalResistance`.

## Step 1: what is inside?

You measure two things at one lemon:

- It gives 0.9 V.
- If you let the current flow as freely as it can, you get only 1 mA. That is a thousandth of an ampere.

Why so little? Because the lemon itself is in the way. Its juice is like a very narrow hose. How much resistance is inside a lemon?

Your phone wants 5 V and 1 A. Which resistance does the phone have?

<details>
<summary>Hint</summary>

```java
ElectricPotential lemon =
        new ElectricPotential(0.9, ElectricPotential.Unit.V);
ElectricCurrent most = new ElectricCurrent(1, ElectricCurrent.Unit.mA);
```

Which method of `Electricity` makes a resistance from these two?

</details>

<details>
<summary>The answer</summary>

900 Ω inside the lemon, and 5 Ω inside the phone. Your phone is a wide hose, and a lemon is a very narrow one.

</details>

## Step 2: six lemons

Connect lemons behind each other, in a row, and their voltages add up. Six lemons give 6 × 0.9 = 5.4 V. That is more than the 5 V of the phone. Done?

Not yet. The current has to go through all the lemons *and* through the phone. So their resistances add up as well. Calculate the current, and then the voltage that is left for the phone.

<details>
<summary>Hint</summary>

`Electricity.inSeries` adds resistances that are behind each other. With Ohm's law you get the current. Then use the law once more, with only the resistance of the phone, to find the voltage for the phone.

</details>

<details>
<summary>The answer</summary>

The phone gets 0.005 V. That is a thousand times too little! Almost all of the voltage is lost inside the lemons. Your phone doesn't even notice that you connected something.

</details>

## Step 3: rows of lemons

One hose is too narrow. So take a lot of them, next to each other. If you put 10 rows of lemons next to each other, the current can choose from 10 ways. All rows together then have only a tenth of the resistance of one row.

Write a method `phoneVoltage` that gets two numbers: how many lemons are in a row, and how many rows there are. It returns the voltage that the phone gets.

Then write a method `rowsNeeded`. It begins with one row, and adds rows until the phone gets 5 V.

How many rows of 6 do you need? And how many lemons is that?

<details>
<summary>Hint: less resistance</summary>

DJUnits can't divide by a plain number, but it can multiply:

```java
ElectricalResistance allRows = oneRow.scaleBy(1.0 / rows);
```

Be careful: `1 / rows` without the `.0` is 0 in Java, because both are whole numbers.

</details>

<details>
<summary>Hint: my program never stops</summary>

Do you have 5 lemons or fewer in a row? Together they never give more than 4.5 V, however many rows you add. A good method doesn't search forever, but tells you that it's impossible.

</details>

<details>
<summary>The answer</summary>

About 13,500 rows of 6. Together that is **81,000 lemons**.

</details>

## Step 4: can you do better?

Six in a row is only just enough. What if you make the rows longer? Then you need fewer rows, but there are more lemons in each row.

Let your program try every length from 6 to 30. What is the smallest number of lemons?

<details>
<summary>The answer</summary>

| In a row | Lemons together |
|---|---|
| 6 | 81,000 |
| 8 | 26,184 |
| **11** | **22,231** |
| 15 | 23,835 |
| 20 | 27,700 |

The best is 2021 rows of 11. One lemon weighs about 100 grams, so you need more than 2 tonnes of lemons. Did you guess that?

</details>

**Why 11?** Eleven lemons in a row promise 9.9 V. The phone gets 5 V of that. How much is lost inside the lemons? Look at that number, and at the 5 V. What do you notice?

<details>
<summary>The answer</summary>

4.9 V is lost inside the lemons. That is almost exactly **half**!

That is no coincidence. If you ask very little of a lemon, it loses almost nothing, but it also does almost nothing. If you ask too much, it loses almost everything inside. A battery gives the most power exactly in the middle, when half of its voltage is lost. This is true for *every* battery.

</details>

## Step 5: draw it

Draw how many lemons you need for every length of the rows, with [`SimpleChart`](../../drawing_a_chart.md). Both are plain numbers without a unit, so you can add them just like that: `chart.addPoint("Lemons", perRow, lemons)`.

<details>
<summary>What the chart should look like</summary>

![A line that falls steeply from 81,000 at 6 lemons in a row, is lowest at 11, and then slowly goes up again](lemons_chart.png)

</details>

## Where does the energy come from?

From the lemon? No. It comes from the **zinc**, which slowly dissolves in the sour juice. Making zinc in a factory costs a lot of energy, and here you get a bit of it back. The lemon is only the place where it happens. A potato works too.

You can build one yourself: a zinc-coated nail, a copper coin, a lemon and a voltmeter. Don't eat the lemon afterwards, because there is metal in it. And don't connect it to your phone: you know now that it doesn't help.

## How sure is this?

**From real sources:** the 0.9 V and the 1 mA of one lemon.

**Our choice:** a phone that wants 5 V and 1 A, and a lemon of 100 grams.

**Left out:**

- **Every lemon is different.** Other people measured only 0.5 mA. Then the resistance inside is twice as large, and you need twice as many: 44,451 lemons. It also depends on the size of the metal, and how deep it is in the lemon.
- **The lemons get weaker** while you use them. In this program, they stay perfect forever.
- Connecting 22,231 lemons takes a lot of wire, and wires have resistance as well.

So don't remember the exact number. Remember this: it is not 500, but *tens of thousands*.

## Extra challenges

- **A better lemon:** with large metal plates instead of nails, the resistance inside can be 10 times as small. How many lemons do you need then?
- **Normal batteries:** one AA battery gives 1.5 V, and has only about 0.3 Ω inside. How many do you need, in one row?
- **A small lamp:** a red LED gives a bit of light with 2 V and 0.3 mA. How many lemons does that take?

<details>
<summary>The answers</summary>

- 2233, in 203 rows of 11.
- 5. Four give 6 V, but 1.2 V of that is lost inside the batteries.
- 4. Every lemon loses 0.27 V inside, so 0.63 V is left. That is why you often see a lamp on lemons, and never a phone.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The lemon:** [Lemon battery](https://en.wikipedia.org/wiki/Lemon_battery) on Wikipedia: 0.9 V, and up to about 1 mA. The 0.5 mA comes from [Oberlin College](https://www2.oberlin.edu/physics/catalog/demonstrations/em/lemon.html).
- **Half of the voltage:** [Maximum power transfer theorem](https://en.wikipedia.org/wiki/Maximum_power_transfer_theorem) on Wikipedia.
- **Our choice:** the phone, the red LED and the AA battery have rounded numbers.

**Next:** [How far is the lightning?](../9_how_far_is_the_lightning/how_far_is_the_lightning.md), about a storm that comes closer.
