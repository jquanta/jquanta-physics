# Rescue at sea

**A yacht is in trouble in a storm. Where is it, how do you get there, and do you have enough fuel to come back?**

At sea and in the air, everybody uses other units: knots, nautical miles, feet, gallons, pounds and kilograms. A mistake can cost lives. This story shows how DJUnits keeps them apart. We made up the rescue and its numbers, but further down you find a plane that really ran out of fuel.

![A map. Two radio stations at the coast each draw a line to the yacht. While the helicopter flies there, the yacht drifts further than the crew of the helicopter can see](sea_rescue.svg)

It is our most difficult example, so you don't have to understand every line. The complete program is [`SeaRescue`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/examples/SeaRescue.java).

## 14:05, the radio call

"Mayday, mayday!" The wind is 35 knots, and the yacht has lost its rudder. The current takes it along at 2.5 knots. Through the rain, you can see only 5 cables far.

A **knot** is one nautical mile per hour, and a **nautical mile** is 1852 meters. Sailors call a tenth of a nautical mile a **cable**. DJUnits doesn't know cables, so we teach it that unit:

```java
static final Length.Unit CABLE =
        Length.Unit.NM.deriveUnit(
                "cables", "cable length", 0.1, UnitSystem.OTHER);
```

From now on, DJUnits even understands it in a text:

```java
Length visibility = Length.valueOf("5 cables");
```

<details>
<summary>Watch out: 2.5 or 2,5?</summary>

In English, you write 2.5 with a point. In Danish, Dutch and German, the point separates thousands. DJUnits follows the language of your computer, so on a Danish computer `Speed.valueOf("2.5 kt")` is 25 knots! It doesn't warn you. That is why our program first says that the message is in English:

```java
Locale.setDefault(Locale.ENGLISH);
```

</details>

## Where is the yacht?

Two radio stations hear the call. They can't hear how far away the yacht is, only from which direction the signal comes. The southern station says 50 degrees on the compass, and the northern station says 110 degrees.

One direction is not enough: the yacht can be anywhere on that line. But two lines cross in only one place.

```java
Vector2.Col<Length> yacht = locate(SOUTH_STATION, compass(50),
        NORTH_STATION, compass(110));
```

```text
The yacht is at 21.7 NM from the southern station
```

<details>
<summary>How do you calculate where two lines cross?</summary>

There are two unknowns: how far the yacht is from the first station, and how far from the second. There are also two equations: one for the east, and one for the north. A **matrix** is a block of numbers that holds both equations, and its inverse solves them at once. You can do that with a pencil too, but it takes longer.

If the lines are parallel, they never cross. Then the matrix has no inverse, and the program tells you so.

</details>

## 14:17, take-off

The helicopter flies at 140 knots. Can it just fly to the place where the yacht was? No, for two reasons:

- The yacht drifts. When the helicopter arrives, it is somewhere else.
- The wind pushes the helicopter to the side. The pilot has to point the nose a bit into the wind.

The wind, the current and the flight all have a size *and* a direction. That is a **vector**: an arrow. You can add arrows by putting one behind the other, and DJUnits can do that too.

```java
Meeting rescue =
        meet(SOUTH_STATION, atTakeOff, current, wind, airspeed);
```

```text
The pilot steers 46 degrees on the compass
The yacht has drifted 8.26 cables, and you can see only 5 cables far
```

So a pilot who flies to the old place sees only waves. You have to fly to where the yacht *will be*.

<details>
<summary>How do you know where it will be?</summary>

How far the yacht drifts depends on how long you fly. How long you fly depends on how far it drifts. You seem to need the answer before you can begin!

The trick: guess. Say the flight takes no time, and calculate how long it really takes. Use that answer as your next guess, and repeat. Every round is more precise.

</details>

<details>
<summary>The wind is 250 degrees, but it blows to 70 degrees?</summary>

Yes. A wind has the name of the direction where it comes *from*: a west wind comes from the west. A current has the name of the direction it goes *to*. If you forget this, you steer to the wrong side.

</details>

## 14:25, "Look at 9 o'clock!"

The crew of the yacht wants to know where the helicopter comes from. Pilots use a clock for this: 12 o'clock is straight ahead, 3 o'clock is on your right, and 6 o'clock is behind you. The yacht points to the north-west, so the crew must look to the left.

```text
Crew, look at 9 o'clock!
```

An angle and a direction are not the same. You can add two angles, but what is north-west plus south? DJUnits has an `Angle` and a `Direction`. You can subtract two directions, and the answer is an angle.

The same is true for time. 14:25 in London is 15:25 in Copenhagen, so a time only means something if you know whose clock it is:

```java
static final Time.Reference COPENHAGEN =
        new Time.Reference("COPENHAGEN", "midnight in Copenhagen",
                new Duration(-1, Duration.Unit.h), LONDON);
```

## Up into the helicopter

The helicopter hangs 80 feet above the sea. The top of the waves is 1.5 meters above the average sea, and the deck of the yacht is 1 meter above that. How far must the winch pull?

```java
Position helicopter =
        new Position(new Length(80, Length.Unit.ft), SEA_LEVEL);
Position deck = new Position(new Length(1, Length.Unit.m), WAVE_TOP);
Length height = helicopter.subtract(deck);
```

```text
The winch pulls them up 21.9 m. That takes 34.3 kJ, and a motor of 1.57 kW
```

Feet and meters, the sea and the waves: DJUnits sorts it out. The two people together weigh 160 kg, and our own library calculates how much work it is to lift them.

## Is there enough fuel?

Out on the sea, there is no fuel station. So the pilot calculates this before take-off. The engine uses 135 gallons an hour, the tank holds 700 liters, and the fuel weighs 1.77 pounds per liter.

| Part of the flight | Time | Fuel |
|---|---|---|
| To the yacht, with the wind | 7.8 minutes | 54 kg |
| Hovering above the yacht | 15 minutes | 103 kg |
| Home, against the wind | 12.7 minutes | 87 kg |
| Reserve | 30 minutes | 205 kg |
| **Together** | **65.5 minutes** | **448 kg** |

The four parts are rounded. That is why they seem to be 449 kg together.

The tank holds 562 kg, so it's a go! DJUnits calculates the whole row at once: every time is multiplied by the fuel per hour and by the density.

```java
return parts.multiplyEntries(engine)
        .multiplyEntries(JET_FUEL)
        .as(Mass.Unit.kg);
```

### The plane that became a glider

On 23 July 1983, a big passenger plane of Air Canada flew at 41,000 feet, more than 12 kilometers high. Then one engine stopped, and soon after that the other one. There was no fuel left.

The plane was new, and it counted its fuel in **kilograms**. All other planes of Air Canada still used **pounds**. The fuel was measured in liters, and for the weight, the crew used the number that they always got: 1.77. But that was in pounds per liter. In kilograms, it is only 0.80. So they had less than half of the fuel that they needed.

The pilots glided for 17 minutes without engines, and landed on an old air base that had become a racetrack. Nobody was seriously injured. The plane is still known as the [Gimli Glider](https://en.wikipedia.org/wiki/Gimli_Glider).

With plain numbers, 1.77 is just 1.77. With DJUnits, the unit belongs to the number:

```java
static final Density JET_FUEL =
        new Mass(1.77, Mass.Unit.lb)
                .divide(new Volume(1, Volume.Unit.L));
```

Our helicopter would have made the same mistake with plain numbers: 700 × 1.77 = 1239, and that looks like a lot of kilograms. There are only 562.

## And if the storm gets worse?

The way home is against the wind. How many minutes does it take? The program fills a whole table with answers:

| Wind | At 120 knots | At 140 knots | At 160 knots |
|---|---|---|---|
| 20 knots | 13.4 | 11.2 | 9.6 |
| 35 knots | 15.6 | 12.7 | 10.7 |
| 50 knots | 18.8 | 14.7 | 12.1 |

## Try it yourself

Open `SeaRescue` and change the numbers at the top of `main`. Don't have Java yet? [Getting started](https://jquanta.dev/docs/getting_started.html) helps you.

1. Make it calm: a wind of 0 knots. Does the helicopter need more fuel, or less?
2. How hard can the wind blow, before the helicopter has to stay at home?

<details>
<summary>The answer to question 1</summary>

Less: 440 kg instead of 448 kg. That is strange, because the wind helps you on the way out. But against the wind, you fly slower, so you also lose time for longer. You never win it all back. That is true for cycling too!

</details>

<details>
<summary>The answer to question 2</summary>

At 98 knots, you need 558 kg, and the tank holds 562 kg. At 99 knots, it is not enough anymore. But 98 knots is 181 km/h, and a hurricane begins at 64 knots. A real pilot would say no much earlier!

</details>

**More examples:** you find them in the [README](https://github.com/jquanta/jquanta-physics#examples) on GitHub.
