# Why is your bike light dim?

**Your dynamo makes light from turning. But when you ride slowly, the light is weak. Why? And how fast do you have to ride?**

![The front wheel of a bike has a dynamo in its hub, with a wire to the lamp. Inside the dynamo, a ring of 28 magnets turns around a coil. At 5 km/h the voltage makes small, slow waves, at 15 km/h it makes waves that are three times as high and three times as fast](dynamo.svg)

Many bikes have a dynamo in the middle of the front wheel: a *hub dynamo*. There is no battery. You turn the wheel, and the lamp shines. Up a steep hill, at walking speed, it gets dim and starts to flicker. In this exercise, you find out where the voltage comes from, and why it needs speed.

- **Level:** 1, from about 13 years old
- **Physics:** magnets, coils, and how turning makes a voltage
- **Java:** your own methods, arrays of measurements, and a chart
- **You get:** an empty file

**Guess first:** you ride twice as fast. What happens to the voltage of your dynamo? Does it stay the same, is it twice as high, or four times as high?

## The physics: a magnet that moves

Hold a magnet near a coil of wire. Nothing happens. Now move the magnet. While it moves, there is a voltage between the two ends of the wire! This was found by Michael Faraday, almost 200 years ago.

How much magnetism goes through the coil is called the **magnetic flux**. It's the strength of the magnet times the area of the coil. The strength is in **tesla** (T), and the flux in **weber** (Wb). The voltage only comes from a *change* of the flux:

**voltage = turns × change of the flux ÷ time**

So you get more voltage with more turns of wire, a stronger magnet, or a faster change. In Java, the flux is a `MagneticFlux`, and the library knows the formula: `Magnetism.inducedVoltage(turns, change, time)`.

## The dynamo

A student of a university in Germany measured a real hub dynamo. The student took the front wheel out of the bike, still in its fork, and turned it with a drill. These are the numbers of the dynamo:

| The dynamo | |
|---|---|
| Made for | 6 volts and 3 watts |
| The wheel | 2 meters around |
| Magnets | 28 poles, so 14 north poles and 14 south poles |

Inside, the magnets sit in a ring that turns with the wheel. The coil is in the middle, on the axle, and stands still. Every time a north pole and then a south pole pass by, the flux goes one way and then the other way. That is one *wave* of the voltage. So the voltage goes up and down: that's an *alternating* voltage, just like from a socket.

What is inside exactly, we could not find. So we choose it ourselves: a coil of **1000 turns**, and magnets that send **0.5 tesla** through **2.5 square centimeters**.

Work in `exercises/src/main/java/jquanta/physics/exercises/level1/WhyIsYourBikeLightDim.java`.

## Step 1: how fast does the wheel turn?

Each time the wheel goes around once, the bike moves 2 meters. How many times a second does the wheel turn at 5 km/h, at 15 km/h and at 30 km/h? And how many times a minute is that? That's called *rpm*: revolutions per minute.

<details>
<summary>Hint</summary>

Divide the speed by the distance around the wheel. Java knows that "something per second" is a `Frequency`:

```java
Speed speed = new Speed(15, Speed.Unit.km_h);
Length wheel = new Length(2, Length.Unit.m);
Frequency turns = speed.divide(wheel);
System.out.println(turns.getInUnit(Frequency.Unit.Hz));
```

`Hz` means "times a second", and `Frequency.Unit.rpm` gives you the turns a minute. Make a method of it, because you need it again.

</details>

<details>
<summary>The answer</summary>

| Speed | Turns a second | Turns a minute |
|---|---|---|
| 5 km/h | 0.69 | 42 rpm |
| 15 km/h | 2.08 | 125 rpm |
| 30 km/h | 4.17 | 250 rpm |

That's slow! A dynamo that turns this slowly needs a lot of magnets.

</details>

How far does your own bike go in one turn of the wheel? Put a chalk mark on the tire and on the ground, and roll the bike once.

## Step 2: how fast does the voltage go up and down?

Each pair of a north pole and a south pole makes one wave. How many waves a second do you get at 5, 15 and 30 km/h? And at which speed is it 50 times a second, like a socket in Europe?

<details>
<summary>Hint</summary>

For every turn of the wheel, 14 pairs of poles pass the coil. `scaleBy(14)` multiplies a quantity by 14.

To turn it around, multiply the wheel by the turns a second: `wheel.multiply(turns)` gives you a `Speed`.

</details>

<details>
<summary>The answer</summary>

| Speed | Waves a second |
|---|---|
| 5 km/h | 9.7 Hz |
| 15 km/h | 29.2 Hz |
| 30 km/h | 58.3 Hz |

**50 Hz at 25.7 km/h.** The newest German rules ask for at least 6 Hz at 5 km/h for a hub dynamo, so this one is fine.

At 5 km/h, the light goes up and down less than 10 times a second. Your eyes can see that, and that's the flicker. Almost all hub dynamos flicker at 5 km/h.

</details>

## Step 3: how many volts?

Calculate the voltage at 15 km/h, like Faraday:

1. How much flux goes through the coil?
2. In half a wave, a north pole is replaced by a south pole. So the flux turns around: from one way to the other way. How much does it change?
3. How long does half a wave take?
4. And how many volts does that give?

<details>
<summary>Hint: the flux</summary>

```java
MagneticFluxDensity magnets = new MagneticFluxDensity(
        0.5, MagneticFluxDensity.Unit.T);
Area core = new Area(2.5, Area.Unit.cm2);
MagneticFlux flux = magnets.multiply(core);
```

Show it in `MagneticFlux.Unit.muWb`: microweber.

</details>

<details>
<summary>Hint: the time and the voltage</summary>

The time of one wave is 1 ÷ the frequency: `frequency.reciprocal()` gives you a `Duration`. Half of it is `scaleBy(0.5)`.

From one way to the other way is twice the flux:

```java
ElectricPotential voltage = Magnetism.inducedVoltage(
        1000, flux.scaleBy(2), halfWave);
```

</details>

<details>
<summary>The answer</summary>

1. 125 microweber.
2. 250 microweber.
3. 17.1 milliseconds.
4. **14.6 volts.** The real dynamo gave 15.0 volts at 15 km/h. Not bad for our guess of what is inside!

But wait: the dynamo is made for 6 volts. Why so much? Keep that question for step 5.

</details>

## Step 4: faster, more volts

Make a method that gets a speed, and gives back the voltage. What does it give at 5, 10, 15, 20 and 30 km/h? Look at the guess you made at the start.

Then show it in a [chart](../../drawing_a_chart.md), from 1 to 50 km/h. Add the measurements of the real dynamo as a second line:

```java
double[] measuredSpeed = {
        4.0, 5.9, 7.3, 9.0, 10.1, 12.7, 15.0, 18.7,
        22.3, 25.4, 28.4, 30.7, 33.4, 37.1, 39.3, 47.2};
double[] measuredVoltage = {
        4.50, 6.33, 7.71, 9.45, 10.51, 12.87, 15.00, 18.20,
        21.29, 23.75, 26.24, 28.00, 30.20, 33.08, 34.70, 40.50};
```

The speeds are in km/h, and the voltages in volts. They were measured without a lamp.

<details>
<summary>Hint</summary>

```java
SimpleChart chart = new SimpleChart("Faster, more volts");
chart.setXAxis("Speed", Speed.Unit.km_h);
chart.setYAxis("Voltage without a lamp", ElectricPotential.Unit.V);
chart.addPoint("Our dynamo", speed, voltage(speed));
```

Put the last line in a loop. For the measurements, make a second loop over the array, with the line "Measured".

</details>

<details>
<summary>The answer</summary>

| Speed | Voltage |
|---|---|
| 5 km/h | 4.9 V |
| 10 km/h | 9.7 V |
| 15 km/h | 14.6 V |
| 20 km/h | 19.4 V |
| 30 km/h | 29.2 V |

**Twice as fast gives twice the voltage.** The magnets pass twice as fast, so the flux changes twice as fast. And the waves come twice as often, too.

![Our dynamo is a straight line from 1 volt at 1 km/h to 49 volts at 50 km/h. The measured line is very close to it up to 20 km/h, and above that a bit lower: 40.5 volts at 47 km/h](dynamo_chart.png)

Up to about 20 km/h, our dynamo and the real one agree well. Faster than that, the real one stays a bit below the straight line.

</details>

## Step 5: and now with a lamp

Then the student connected a real headlamp of 6 volts and 2.4 watts, and measured the voltage and the current:

| Speed | Voltage | Current |
|---|---|---|
| 5.0 km/h | 3.33 V | 0.21 A |
| 7.5 km/h | 4.90 V | 0.28 A |
| 10.0 km/h | 6.26 V | 0.32 A |
| 12.0 km/h | 7.33 V | 0.36 A |
| 14.5 km/h | 8.72 V | 0.33 A |
| 18.0 km/h | 10.43 V | 0.43 A |

Look at 14.5 km/h: the current is lower there than at 12 km/h. That is not a typing mistake. The student also measured at 13.5 km/h, and it was lower there too. Real measurements don't always make a smooth line.

How much power does the lamp get at each speed? Which part is that of the 2.4 watts that it was made for? And from which speed does it get all of it?

<details>
<summary>Hint</summary>

Power is voltage times current. The library knows that: `Electricity.power(voltage, current)` gives you a `Power`.

`first.lt(second)` is true if the first one is *less than* the second one.

</details>

<details>
<summary>The answer</summary>

| Speed | Power | Part of 2.4 W |
|---|---|---|
| 5.0 km/h | 0.70 W | 29% |
| 7.5 km/h | 1.37 W | 57% |
| 10.0 km/h | 2.00 W | 83% |
| 12.0 km/h | 2.64 W | 110% |
| 14.5 km/h | 2.88 W | 120% |
| 18.0 km/h | 4.48 W | 187% |

**From 12 km/h.** At walking speed, the lamp gets less than a third. That's why your light is dim.

Look at the voltage: at 5 km/h, only 3.33 volts with the lamp, and about 5.5 volts without it: that is between the 4.50 volts at 4.0 km/h and the 6.33 volts at 5.9 km/h of step 4. As soon as a current flows, the coil works against it. Even when the student connected the two wires directly, the current was not much more than 0.7 amperes.

Above 12 km/h, the lamp gets more than it was made for. That's why good bike lights protect themselves: the light in the test of step 6 stopped the voltage at 6.8 volts.

A draft of the newest German rules asked a dynamo for at least 0.4 watts at 5 km/h. With this lamp, it gives 0.70 watts, so that is enough.

</details>

## Step 6: what does the light cost you?

Light is not free. Your legs have to turn the dynamo. A bike magazine measured how much power a whole bike needs on a flat road, and how much a good hub dynamo, the SON 28, costs extra with the light on:

| Speed | The whole bike | Extra with the light on | Extra with the light off |
|---|---|---|---|
| 10 km/h | 15 W | 3.3 W | 0.2 W |
| 20 km/h | 50 W | 5.3 W | 0.7 W |
| 30 km/h | 130 W | 6.7 W | 1.3 W |
| 50 km/h | 500 W | 9.0 W | 2.7 W |

1. How many percent more do you have to push with the light on?
2. The newest German rules say that at 15 km/h, a hub dynamo must turn at least half of the power from your legs into electric power, and a dynamo that rubs on the tire at least 30%. How many watts may each of them take from you at most, for 3 watts of light?

<details>
<summary>Hint</summary>

`extra.divide(whole)` gives you a number without a unit. Get it with `.si`, and multiply by 100.

If at least half of your power becomes electric power, your power is at most the light ÷ 0.5.

</details>

<details>
<summary>The answer</summary>

1. 22.0% at 10 km/h, 10.6% at 20 km/h, 5.2% at 30 km/h, and 1.8% at 50 km/h.
2. A hub dynamo at most **6 watts**, and one on the tire **10 watts**.

At 10 km/h, the light costs you more than a fifth extra. You feel that on a hill! When you ride fast, the air costs much more than the light, and you hardly notice it.

</details>

## How sure is this?

- **From real sources:** the 28 poles, the wheel of 2 meters and all measurements of the dynamo in steps 3 to 5, the 6 volts and 3 watts, the German rules, and the measurements of the bike and the SON 28 in step 6.
- **Our choice:** what is inside the dynamo: 1000 turns, 0.5 tesla and 2.5 square centimeters. We chose them so that our voltage is close to the measured one. A strong magnet has about 1.3 tesla, and the real coil and magnets are different from ours. We also chose the small wheel in the extra challenges.
- **Left out:** the real voltage is not a nice wave. We calculated the average of half a wave, and the meter of the student shows a slightly different kind of average. We left out why the real dynamo stays below the line at high speed, and why the coil works against the current. Steps 1 to 5 are about one dynamo, and step 6 is about another one. The German rules are final since October 2024. But for the power at 5 km/h, they point to an international standard that we have not read (ISO 6742-4). So our 0.4 watts comes from the draft.

## Extra challenges

- **A small wheel.** A folding bike has a wheel of 1.5 meters around. How many volts and how many waves a second does the same dynamo give at 15 km/h?
- **No magnets.** The Earth is a magnet too, with 31.2 microtesla at the equator: `Magnetism.EARTH_FIELD_AT_EQUATOR`. Suppose that the Earth was the only magnet, and that its magnetism turned around in your coil just as often as that of the real magnets. How many volts would you get at 15 km/h? And what do you get in reality, if only the wheel turns?
- **Light off.** The SON 28 also costs a bit when the light is off. How many percent is that at 20 km/h?

<details>
<summary>Some answers</summary>

- **A small wheel:** 19.4 volts and 38.9 Hz. The small wheel turns faster, so the magnets pass faster. With a bigger wheel it's the other way around. The student found that in a bigger wheel than 2 meters, this dynamo would give too little at 5 km/h for the old German rule.
- **No magnets:** 0.91 millivolts. That's why a dynamo needs strong magnets. And in reality, you get nothing at all: the coil stands still, and the magnetism of the Earth doesn't turn around. Without a change, there is no voltage.
- **Light off:** 1.4%. You don't feel that.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The measured dynamo:** Mathias Magdowski, [Modellierung eines Nabendynamos](https://hobbielektronika.hu/forum/getfile.php?id=183709), an exam paper of the University of Magdeburg, 2006, in German. A Novatec hub dynamo of 6 volts and 3 watts, with 28 poles, measured on a wheel of 2 meters around.
- **6 volts and 3 watts:** the old German rule [§ 67 StVZO](https://www.buzer.de/gesetz/10146/al0-40366.htm), until 2013, and the [rule of today](https://www.gesetze-im-internet.de/stvzo_2012/__67.html). Most hub dynamos still give 3 watts at 6 volts: [Hub dynamo](https://en.wikipedia.org/wiki/Hub_dynamo) on Wikipedia.
- **The newest German rules:** the [final text](https://static.krafthand.de/uploads/2025/01/b_3747_ta_bauartpruefung_1024.pdf) of October 2024, in German, part 24: at least 6 Hz at 5 km/h for hub dynamos, and at least 50% and 30% of your power. The 0.4 watts at 5 km/h is in the [draft](https://technical-regulation-information-system.ec.europa.eu/en/notification/26022) that Germany sent to the European Union.
- **The flicker:** a [test of the SON 28](https://swhs.mijnweb.site/fiets/tests/verlichting/dynamos/Schmidt_son28/index_en.html) by a cyclist.
- **The power of the bike and the SON 28:** Jan Heine and Andreas Oehler, [Generator Hubs](http://veloweb.ca/resources/VBQgenerator.pdf), Vintage Bicycle Quarterly, 2005.
- **Faraday:** [Faraday's law of induction](https://en.wikipedia.org/wiki/Faraday%27s_law_of_induction) on Wikipedia.
- **A strong magnet:** [Neodymium magnet](https://en.wikipedia.org/wiki/Neodymium_magnet) on Wikipedia.
- **50 Hz:** [Utility frequency](https://en.wikipedia.org/wiki/Utility_frequency) on Wikipedia.

**Next:** [How many bananas is an X-ray?](../12_how_many_bananas_is_an_x_ray/how_many_bananas_is_an_x_ray.md)
