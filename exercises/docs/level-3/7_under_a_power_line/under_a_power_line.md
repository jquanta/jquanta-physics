# Under a power line

**How far must you walk from a power line, until its magnetic field is weaker than 0.4 microtesla? And why do the wires come in threes?**

![Somebody walks away from a pylon with three wires, with a meter in the hand](power_line.svg)

- **Level:** 3, from about 17 years old
- **Physics:** the magnetic field of a current, and three currents that take turns
- **Java:** arrows that you add up, a function as a parameter, and a real map
- **You get:** an empty file, and the route of a real power line. You design the program yourself

**Guess first:** after how many meters is the field weaker than 0.4 microtesla: about 7, 70 or 700?

It helps if you have done [What a fish sees](../4_what_a_fish_sees/what_a_fish_sees.md) first, because you search in the same way.

From Geertruidenberg to Eindhoven, in the Netherlands, a power line of 380,000 volts crosses fields, forests and a motorway. It is 63.5 kilometers long. At the end of this exercise, you see how wide its magnetic field is, on the map.

## The physics: a current makes a magnetic field

Every current has a magnetic field around it. For a long, straight wire, the field goes in circles around the wire:

**field = µ₀ × current ÷ (2π × distance to the wire)**

µ₀ is a constant of nature. The method `Magnetism.fieldOfWire` in the library knows this formula. The answer is in *microtesla*, or µT.

The current in a power line goes back and forth, 50 times per second. So its field does the same. In this exercise, every current and every field is an *effective value*: a kind of average. You know one already. The 230 volts from the socket is an effective value too. At its highest, it is √2 times as much.

## Why 0.4 microtesla?

Different numbers answer different questions:

| Field | What it is |
|---|---|
| 25 to 65 µT | The field of the Earth. It stands still, so you can't just compare it with the others |
| 200 µT | The limit for everybody, from ICNIRP, an international group of scientists. It is for fields that go back and forth 50 times per second |
| 100 µT | The same limit, in the older advice of the European Union |
| 0.4 µT | The number in the Dutch advice for new power lines, and for new homes and schools near them |

Why is the last number so much lower? Researchers compared many children. *Leukemia* is a rare disease of the blood. Where the field at home was more than 0.3 to 0.4 µT on average, it happened about twice as often. But is the field the cause? Nobody has found a way in which it could be. The World Health Organization says that the evidence is not strong enough for that.

So 0.4 µT is not a border between safe and dangerous. The Dutch government chose to be careful, while nobody is sure.

**This exercise is about physics. It can't tell you anything about a real house.** You find out why in [How sure is this?](#how-sure-is-this)

## Step 1: how much current?

The line carries a power of 600 megawatts. We made up that number. But the current that you get is close to the one in the official calculation for this line. The voltage is 380 kilovolts. How large is the current in each of the three wires?

With three wires, the formula has a √3 in it:

**current = power ÷ (√3 × voltage)**

<details>
<summary>Hint</summary>

`PowerLine.threePhaseCurrent` does it for you. Megawatt is `Power.Unit.MW`, and kilovolt is `ElectricPotential.Unit.kV`.

</details>

<details>
<summary>The answer</summary>

912 amperes. In many homes, a fuse stops the current at 16 amperes.

</details>

## Step 2: one wire

Start with a power line that doesn't exist: one single wire, with the current from step 1. It hangs 14 meters above the ground. You hold your meter at a height of 1 meter.

1. How strong is the field straight below the wire?
2. How far must you walk, until it is weaker than 0.4 µT? Measure over the ground.

Make a method that gives you the field at any distance, and a method that searches for the right distance. You need them again in step 3. Can you write the search so that it works for *every* field?

<details>
<summary>Hint: the distance to the wire</summary>

The wire is 13 meters higher than your meter. Pythagoras does the rest.

</details>

<details>
<summary>Hint: one search for every field</summary>

A method can be a parameter as well. This one takes a method that turns a distance into a field:

```java
static Length searchDistance(
        Function<Length, MagneticFluxDensity> field) {
```

You call it with `searchDistance(MyClass::fieldOfOneWire)`, and inside, `field.apply(distance)` gives you the field. The library has microtesla as `MagneticFluxDensity.Unit.muT`.

</details>

<details>
<summary>The answer</summary>

1. 14.0 µT.
2. 456 meters. With one wire, the zone would be almost a kilometer wide, on both sides together!

</details>

## Step 3: three wires

Now the real thing. Three wires hang next to each other, 7 meters apart, all at a height of 14 meters. Each of them has the current from step 1. But they take turns: in each wire, the current is a third of a turn later than in the one before.

First calculate the three currents at a few moments, and add them up. What do you notice?

Then find out again how far you must walk. What do you expect: further than with one wire, or less far?

<details>
<summary>Hint: the current at one moment</summary>

Cut one turn into 360 moments. At moment `m`, the current in wire 0, 1 or 2 is:

```java
Math.sqrt(2) * effectiveCurrent
        * Math.sin(Math.toRadians(m - 120 * wire))
```

</details>

<details>
<summary>Hint: fields are arrows</summary>

You can't just add up how strong the fields are, because they point in different directions. So split every arrow into a level part and an upright part.

The field goes in a circle around the wire. So the arrow is at right angles to the line from the wire to you. If you are `sideways` meters next to the wire and `below` meters under it, and `away` is the distance from Pythagoras, then:

```java
level   =  field * below / away;
upright = -field * sideways / away;
```

If the current is negative, both parts change direction by themselves. Add up the level parts of the three wires, and also the upright parts.

</details>

<details>
<summary>Hint: from 360 moments to one number</summary>

Take the effective value. Square the strength at every moment, take the average of all the squares, and then the square root. The square of the strength is `level * level + upright * upright`.

</details>

<details>
<summary>How do you know that it is right?</summary>

The library can do the same, in a different way:

```java
PowerLine line = PowerLine.threeWires(
        current, betweenWires, height);
line.magneticField(distance);
line.distanceForMagneticField(limit);
```

Did you get almost 1.4 kilometers? Then you added up how strong the fields are, without the arrows and the moments.

</details>

<details>
<summary>The answer</summary>

The three currents together are zero, at *every* moment. What goes away through one wire comes back through the other two.

You only have to walk **74 meters**, instead of 456. Three wires with the same current reach much *less* far than one!

If all three wires were in the same place, there would be no field at all. But they are 7 meters apart, so you are always a bit closer to one of them. That difference is all that is left. Straight below the line, it is still 10.6 µT.

</details>

## Step 4: how quickly does it get weaker?

Draw both fields in a [chart](../../drawing_a_chart.md), from 0 to 200 meters. Then look at 25, 50, 100 and 200 meters. What happens to each field, every time you double the distance?

<details>
<summary>What the chart should look like</summary>

![Two lines that go down. The line for three wires is under 0.4 microtesla after 74 meters. The line for one wire is still above it at 200 meters](power_chart.png)

| Distance | One wire | Three wires |
|---|---|---|
| 25 m | 6.47 µT | 2.91 µT |
| 50 m | 3.53 µT | 0.84 µT |
| 100 m | 1.81 µT | 0.22 µT |
| 200 m | 0.91 µT | 0.06 µT |

Far away, the field of one wire becomes **2 times** as weak when you double the distance. With three wires, it becomes **4 times** as weak. The wires are 7 meters apart. Close by, that is a lot. But from far away, they seem to hang in almost the same place, and their fields cancel each other out better and better.

</details>

## Step 5: put it on the map

The route is ready for you, in a small file with the place of every pylon. `SimpleMap` draws it, with a zone on both sides:

```java
GeoCorridor route = GeoCorridor.fromResource(
        "/corridors/geertruidenberg-eindhoven.csv");

SimpleMap map = new SimpleMap("My power line");
map.addBuffer("With three wires", route, distance);
map.addCorridor("Power line", route);
map.addInfo("Current", "912 A");
map.show();
```

You need internet for the map. Add the zone for one wire as well, and add it first. Then zoom in, because from far away, both zones look very thin.

<details>
<summary>What the map should look like</summary>

![A map of a swamp and a motorway. The power line has a narrow zone for three wires, inside a wide zone for one wire](power_map.png)

This is the Moergestels Broek, a swamp near Tilburg.

</details>

## How sure is this?

**From real sources:** the route, the limits, and the nine wires of the extra challenge. With those nine wires, your formula gives the same answer as the official calculation. So the physics is right.

**Our choice:**

- **The power.** The real current changes all day, and the Dutch advice is about the average of a whole year. With half the power, you have to walk 51 meters. With twice the power, 105.
- **The wires.** The real line has nine of them, in three groups. Ours has three.

**Left out:**

- **Wires that hang down.** They are higher at a pylon, and lower in the middle. We used the lowest point everywhere. It matters less than you think: with the wires at 20 meters instead of 14, it is 72 meters instead of 74.
- **Everything around it:** hills, bends in the line, and other power lines close by.

So the current is what matters most, and that is exactly the number that we made up. Don't use your map to say something about a real house. For that, experts calculate with the real wires and currents. The company that owns the power line can tell you more. In the Netherlands, [the RIVM](https://www.rivm.nl/hoogspanningslijnen) explains the rules.

## Extra challenges

- **Move the wires.** What happens if they are 3.5 meters apart, or 14? Why don't we hang them as close together as we can?
- **Less voltage.** Send the same 600 megawatts through the same wires at 150 kilovolts. How wide is the zone now? And how many times as much heat do you lose in the wires? The heat grows with the current squared.
- **The real line.** These are the nine wires between pylons 17 and 18, at their lowest point. For each wire, you see how far it is from the middle, how high it hangs, and an hour on the clock. That hour tells you whose turn it is: 12, 4 and 8 are a third of a turn apart. In the official calculation, each wire has 848 amperes. Use `PowerLine.of`, with a list of `PowerLine.Wire`. For the phase, one hour on the clock is 30 degrees.

  | Row | Left group | Middle group | Right group |
  |---|---|---|---|
  | Top | -14.4 m, 31.5 m high, 8 | 0 m, 32.0 m high, 12 | 14.7 m, 31.5 m high, 4 |
  | Middle | -18.2 m, 19.6 m high, 12 | 0 m, 19.9 m high, 4 | 18.2 m, 19.6 m high, 8 |
  | Bottom | -14.7 m, 8.6 m high, 4 | 0 m, 8.8 m high, 8 | 14.7 m, 8.6 m high, 12 |

- **Change the order.** Give all three groups the same order, from top to bottom: 12, 4, 8. What does that do?
- **Another country.** There are two more routes: `kassoe-german-border.csv` in Denmark, with 400 kilovolts, and `roosendaal-woensdrecht.csv` in the Netherlands, with 150 kilovolts. Put one of them on the map.

<details>
<summary>The answers</summary>

- 51 meters and 105 meters. Closer together is better for the field. But air can only stop so much voltage. If the wires come too close, a huge spark jumps from one to the other.
- 118 meters, because the current is now 2309 amperes. And you lose 6.4 times as much heat. That is why power lines have such a high voltage.
- 80 meters. That is also the answer of the official calculation, which is rounded to 5 meters. Your physics works for a real power line!
- 159 meters, twice as far. Only the order changed, and it costs nothing. The builders of the real line chose a good one, so that the fields of the three groups cancel each other out as well.
- With the same power and the same three wires, the zone in Denmark is 72 meters on each side. The real wires hang in a different way.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The routes and the map:** © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), downloaded on 21 December 2026.
- **The nine wires and the 80 meters:** the [official calculation](https://rvo.nl/sites/default/files/2022-08/Magneetvelden-Zuid-West-380-kV-Oost-fase-1.pdf) for this power line, by DNV, from 2022. It is in Dutch. The three wires of step 3 are our own, with sizes like those in the report.
- **How to calculate it:** the [guide of the RIVM](https://www.rivm.nl/sites/default/files/2023-04/Handreiking%20voor%20het%20berekenen%20van%20de%20magneetveldzone%20bij%20bovengrondse%20hoogspanningslijnen%2C%20versie%205.0%2C%2021%20april%202023.pdf), the Dutch institute for health and the environment. It is in Dutch as well.
- **0.4 microtesla:** the [Dutch policy](https://www.rivm.nl/hoogspanningslijnen/herijkt-voorzorgbeleid), explained by the RIVM, and the [fact sheet](https://web.archive.org/web/2020/https://www.who.int/peh-emf/publications/facts/fs322/en/) of the World Health Organization.
- **200 microtesla:** the [guidelines of ICNIRP](https://www.icnirp.org/cms/upload/publications/ICNIRPLFgdl.pdf) from 2010, table 4. **100 microtesla:** the [advice of the European Union](https://eur-lex.europa.eu/eli/reco/1999/519/oj) from 1999.
- **The field of the Earth:** [Earth's magnetic field](https://en.wikipedia.org/wiki/Earth%27s_magnetic_field) on Wikipedia.

**Next:** [A proton that cannot escape](../8_a_proton_that_cannot_escape/a_proton_that_cannot_escape.md).
