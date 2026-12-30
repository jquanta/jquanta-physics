# Is your desk bright enough?

**The box of your lamp says "800 lumen". Is that enough to do your homework? And how far away can the lamp be?**

![A lamp shines on three walls. Twice as far, the same light covers four times as much wall. Three times as far, nine times as much](light.svg)

- **Level:** 1, from about 13 years old
- **Physics:** light, and why it gets darker so quickly
- **Java:** your own methods, a loop and a chart
- **You get:** an empty file

**Guess first:** you hold a lamp twice as far from your book. How much darker does it get?

## The physics: lumen and lux are not the same

**Lumen** tells how much light comes out of a lamp, in all directions together. **Lux** tells how much of it lands on one square meter. And that is what you need to read.

**lux = lumen ÷ area**

In Java, the first is a `LuminousFlux`, and the second an `Illuminance`. This is how bright some places are:

| Place | Lux |
|---|---|
| Outside, with a full Moon | 0.05–0.3 |
| A living room | 50 |
| An office | 320–500 |
| Outside, on a gray day | 1000 |
| In the sun | 32,000–100,000 |

For homework, we choose the best office: **500 lux**.

## Step 1: one meter away

Your lamp is a bare bulb of 800 lumen. It shines in all directions, equally strong. Imagine a big ball around it, with your lamp in the middle. All light lands on the inside of that ball.

How many lux is that, if the ball has a radius of 1 meter?

Work in `exercises/src/main/java/jquanta/physics/exercises/level1/IsYourDeskBrightEnough.java`.

<details>
<summary>Hint: the area of a ball</summary>

area = 4 × π × radius × radius

```java
Area area = radius.multiply(radius).scaleBy(4 * Math.PI);
```

</details>

<details>
<summary>Hint: from lumen to lux</summary>

```java
LuminousFlux lamp = new LuminousFlux(800, LuminousFlux.Unit.lm);
Illuminance brightness = lamp.divide(area);
```

Try what happens if you multiply by mistake. Java doesn't accept it!

</details>

<details>
<summary>The answer</summary>

**64 lux.** That's a nice living room, but it's not enough for homework.

</details>

## Step 2: closer and further away

Make a method that gets a distance, and gives back the brightness. How bright is it at 25 centimeters, 50 centimeters, 1 meter and 2 meters?

<details>
<summary>The answer</summary>

| Distance | Brightness |
|---|---|
| 25 cm | 1019 lux |
| 50 cm | 255 lux |
| 1 m | 64 lux |
| 2 m | 16 lux |

Twice as far is not twice as dark, but **four** times! The ball is twice as wide and twice as high, so the same light has to cover four times as much.

</details>

Show it in a [chart](../../drawing_a_chart.md), from 30 centimeters to 2 meters.

## Step 3: where do you put the lamp?

How far away can the lamp be, if you want at least 500 lux? Let your program try it, one centimeter at a time.

<details>
<summary>Hint</summary>

Start at 1 centimeter. Is it still bright enough 1 centimeter further away? Then go there, and ask again. That's a `while`.

`first.ge(second)` is true if the first one is *greater or equal*.

</details>

<details>
<summary>The answer</summary>

At most **35 centimeters**. You would bump your head!

</details>

And if you only have lamps on the ceiling, 2 meters above your desk? How many do you need?

<details>
<summary>The answer</summary>

**32 lamps.** In a real room you need fewer, because the walls and the ceiling send light back to your desk. That's why a room with white walls is so much brighter than one with black walls.

</details>

## Step 4: a lampshade

Most of the light of a bare bulb goes to the ceiling and the walls. Put a shade around it, white on the inside. Now all light goes into only a quarter of all directions.

How far away can the lamp be now? Guess first!

<details>
<summary>Hint</summary>

The light now covers only a quarter of the ball. Give your method one more parameter: which part of the ball gets light.

</details>

<details>
<summary>The answer</summary>

**71 centimeters.** You get four times as much light on your desk, but the lamp can only be twice as far away.

![The lamp with a shade is above the line of 500 lux up to 71 centimeters, the bare lamp only up to 35 centimeters](light_chart.png)

You made no extra light. You only stopped wasting it.

</details>

## Step 5: a box without lumen

You buy a spotlight for the ceiling, 2 meters above your desk. Its box says **345 candela**. What is that?

Candela tells how strongly a lamp shines in *one direction*. For you, that's all that counts: you don't see the light that goes somewhere else. A candle has about 1 candela, and that's where the name comes from.

Physicists measure "how many directions" in *steradians*, and all directions together are 4 × π of them. So **candela = lumen ÷ steradian**. In Java, these are a `LuminousIntensity` and a `SolidAngle`.

1. How many candela is your lamp, with and without the shade?
2. How many lux does the spotlight give on your desk?

<details>
<summary>Hint: all directions</summary>

```java
SolidAngle all = new SolidAngle(4 * Math.PI, SolidAngle.Unit.sr);
LuminousIntensity bare = lamp.divide(all);
```

The shade sends the light into a quarter of that.

</details>

<details>
<summary>Hint: pretend</summary>

On your desk, you can't see what the spotlight does in other directions. So pretend that it shines with 345 candela in *all* directions. How many lumen would that be? Then you can use your method of step 2.

</details>

<details>
<summary>The answer</summary>

1. 64 candela without the shade, and 255 with it. Those are the same numbers as the lux at 1 meter, and that's no coincidence!
2. 86 lux. So it's nice on a painting, but you can't do your homework with it.

</details>

Lumen, lux and candela: they are easy to mix up, also for grown-ups in a shop. Java keeps them apart for you.

## Step 6: a candle, the Moon and the Sun

1. A full Moon gives at most 0.3 lux. How far away is a candle that is just as bright?
2. The Sun gives up to 100,000 lux. How close to your lamp do you get the same?
3. So how many lumen does the Sun give? `SolarSystem.EARTH.orbitRadius()` tells you how far away it is.

<details>
<summary>The answer</summary>

1. 1.8 meters.
2. 2.5 centimeters.
3. 2.8 × 10²⁸ lumen. That's a 28 with 27 zeros, and we are 150 million kilometers away!

The Sun is more than 300,000 times as bright as the full Moon, and you can see with both. Your eyes are amazing. But that's also why you don't notice that your desk is too dark.

</details>

## Step 7: measure it

Many phones have a light sensor, and a free app such as [phyphox](https://phyphox.org/) shows you the lux. Does your phone have one?

Make the room dark, and turn on one lamp. Measure at 25 centimeters, 50 centimeters, 1 meter and 2 meters. Put your own points in the chart of step 2. Is it four times as dark, each time?

<details>
<summary>What you will probably see</summary>

Far away, it's brighter than you calculated. That's the light that comes back from the walls. So try it again in the middle of a large room, or outside at night.

</details>

And how many lux do you have on your own desk?

## How sure is this?

**From real sources:** how bright places are, the 800 lumen, and the candle.

**Our choice:** 500 lux for homework, the shade that uses a quarter of all directions, and the spotlight.

**Left out:**

- **The walls and the ceiling.** They send light back, so your desk is brighter than we say. In a small white room, that can be a lot.
- **The lamp.** A real one doesn't shine equally in all directions: there is no light at the side of the screw. And a real shade keeps a bit of the light for itself.
- **The angle.** Light that comes from the side covers more desk, so it is weaker. We always put the lamp right above your book.

You can check it yourself: step 7 is a real measurement. If your number is *higher* than ours, you probably found your walls.

## Extra challenges

- **Candles:** how many candles do you need at 35 centimeters, to get 500 lux? That's how people had to read at night.
- **Old and new:** an old bulb needed 60 watts for 800 lumen, and an LED lamp about 10. You do your homework for 2 hours a day, 200 days a year. How much energy does the LED lamp save?
- **The wrong division:** what happens if you divide candela by square meters, and want lux? Try `.as(Illuminance.Unit.lx)`.

<details>
<summary>The answers</summary>

- 62 candles.
- 20 kWh: 24 for the old one, and 4 for the new one.
- Your program stops. Candela per square meter is something else: it tells how bright a *screen* looks.

</details>

## Where the numbers come from

- **How bright places are:** [Lux](https://en.wikipedia.org/wiki/Lux) on Wikipedia.
- **The lamps:** [Lumen](https://en.wikipedia.org/wiki/Lumen_(unit)) on Wikipedia. An LED lamp of 800 lumen needs 8 to 12 watts.
- **The candle:** [Candela](https://en.wikipedia.org/wiki/Candela) on Wikipedia.
- **Our choice:** 500 lux, the lampshade that uses a quarter of all directions, and the spotlight of 345 candela.

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

**Next:** [Why is your bike light dim?](../11_why_is_your_bike_light_dim/why_is_your_bike_light_dim.md)
