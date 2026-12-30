# Make your own sundial

**A stick, a piece of cardboard and the Sun: that is a clock. But why is it 40 minutes behind your phone?**

![A garden sundial in Utrecht. A triangle on a round dial points to the north, 52 degrees steep. The Sun shines from the south-east, and the shadow falls on the line of 10 o'clock](sundial.svg)

People told the time with the Sun for thousands of years. A sundial needs no battery, and it never has to be wound up. You are going to design one for a garden in Utrecht, next to the Dom tower. You calculate where the stick must point, and where each hour line goes. Then you find out why your sundial and your clock almost never agree.

In the Netherlands, you can read a sundial only about 16% of the time: at night it doesn't work, and often there are clouds. So make it a good one.

- **Level:** 2, from about 15 years old
- **Physics:** the turning Earth, angles, and time zones
- **Java:** angles and directions, times of the day, and a chart
- **You get:** an empty file

**Guess first:** in summer, when your clock says 12:00, what does a sundial in Utrecht say? About 10:20, 11:20, 12:00 or 13:40?

## The physics: a stick parallel to the Earth's axis

The Earth turns around its axis once a day. To us, it looks the other way around: the Sun goes around the axis of the Earth, once in 24 hours.

Now put a stick in the garden, exactly parallel to the axis of the Earth. Then the Sun goes around the stick at the same speed all day, and the shadow of the stick turns with it. That is the whole trick of a sundial.

Which way is parallel to the axis? The axis points to the North Star. Seen from your garden, the North Star is in the north, and just as high above the horizon as your latitude. So:

**The stick points to the north, and it is as steep as the latitude.**

At 12 o'clock by the Sun, the Sun is exactly in the south, and the shadow points to the north. Every hour, the Sun turns 15 degrees further. That angle since noon is called the *hour angle*: negative in the morning, positive in the afternoon.

On a flat dial in the garden, the hour lines are *not* 15 degrees apart. The angle θ between the line of 12 o'clock and the line of another hour is:

**tan θ = sin(latitude) × tan(hour angle)**

`Sundial.hourLineAngle` in the library knows this formula.

Your garden is next to the Dom tower in Utrecht: **52.09 degrees north and 5.12 degrees east.**

## Step 1: the stick

Which way does the stick point on the compass, and how steep is it?

You make the stick from a triangle of cardboard, standing on its edge. The slanted side makes the shadow, and it is 20 cm long. How high is its tip above the dial? And how far from the foot of the stick is that, measured over the dial?

Work in `exercises/src/main/java/jquanta/physics/exercises/level2/MakeYourOwnSundial.java`.

<details>
<summary>Hint: a direction</summary>

An angle and a direction are not the same in DJUnits. You can add two angles, but north-west plus south means nothing. A `Direction` is an angle from a starting line:

```java
Direction north = new Direction(Angle.ZERO, Direction.Reference.NORTH);
```

</details>

<details>
<summary>Hint: the tip</summary>

The slanted side, the height and the distance make a triangle with a right angle. The height is 20 cm × sin(latitude), and the distance is 20 cm × cos(latitude). `Math.sin` wants radians, and `latitude.si` is the angle in radians:

```java
Length height = stick.scaleBy(Math.sin(latitude.si));
```

</details>

<details>
<summary>The answer</summary>

The stick points to the north: 0 degrees on the compass. It is 52.1 degrees steep.

Its tip is 15.8 cm above the dial, at 12.3 cm from the foot. So cut a triangle with a right angle, and sides of 12.3 and 15.8 cm next to it.

</details>

## Step 2: the Sun turns

How many degrees does the Sun turn in one hour? And how far has it turned since noon at 9:00, at 12:00 and at 15:30, by the Sun?

<details>
<summary>Hint</summary>

How fast an angle changes is a quantity as well: an `AngularVelocity`.

```java
AngularVelocity turning = Angle.TWO_PI.divide(
        new Duration(24, Duration.Unit.h));
Angle turned = time.multiply(turning);
```

For the angle since noon, take 12 hours off the time first.

</details>

<details>
<summary>The answer</summary>

15 degrees per hour: 360 degrees in 24 hours.

| Time by the Sun | Hour angle |
|---|---|
| 9:00 | -45° |
| 12:00 | 0° |
| 15:30 | 52.5° |

</details>

## Step 3: the hour lines

Calculate the angle of each hour line, from 6 to 18 o'clock. Which way does the shadow point on the compass at 15:00, and at 9:00?

<details>
<summary>Hint: the angle</summary>

`Sundial.hourLineAngle(latitude, hourAngle)` gives the angle of the line, compared to the line of 12 o'clock. It is negative in the morning, and positive in the afternoon.

</details>

<details>
<summary>Hint: the compass</summary>

In the afternoon, the Sun is in the west, so the shadow points to the east of north. A compass counts clockwise. DJUnits counts the other way around, like in mathematics. That is why you need a minus sign:

```java
Direction shadow = new Direction(
        line.negate(), Direction.Reference.NORTH);
double compass = -shadow
        .relativeTo(Direction.Reference.NORTH)
        .getQuantity()
        .getInUnit(Angle.Unit.deg);
```

A negative compass direction, such as -38 degrees, is the same as 360 - 38 = 322 degrees. `Math.floorMod(Math.round(compass), 360)` does that for you.

</details>

<details>
<summary>The answer</summary>

| Hour | Line | Hour | Line |
|---|---|---|---|
| 6 | -90.0° | 12 | 0.0° |
| 7 | -71.2° | 13 | 11.9° |
| 8 | -53.8° | 14 | 24.5° |
| 9 | -38.3° | 15 | 38.3° |
| 10 | -24.5° | 16 | 53.8° |
| 11 | -11.9° | 17 | 71.2° |
| | | 18 | 90.0° |

At 15:00, the shadow points to 38 degrees on the compass: a bit east of north. At 9:00, it points to 322 degrees: a bit west of north. At 6:00, it points exactly to the west, and at 18:00 exactly to the east.

The morning and the afternoon are each other's mirror image. Want to build it? Draw the lines with a protractor on a piece of paper: the morning lines on the west side of the 12 o'clock line.

</details>

## Step 4: close together or far apart?

Draw a chart with [`SimpleChart`](../../drawing_a_chart.md): the time by the Sun from 6 to 18 hours, every 10 minutes, against the angle of the hour line. Add a second line for a sundial on the North Pole, at 90 degrees north.

Where on the dial in Utrecht are the hour lines close together, and where are they far apart?

<details>
<summary>Hint</summary>

The x-axis shows a `Duration`, in `Duration.Unit.h`. The y-axis shows an `Angle`, in `Angle.Unit.deg`.

</details>

<details>
<summary>What the chart should look like</summary>

![Two lines from -90 degrees at 6 o'clock to 90 degrees at 18 o'clock. The North Pole is a straight line. Utrecht is flatter around noon, and steeper in the morning and the evening](sundial_chart.png)

</details>

<details>
<summary>The answer</summary>

On the North Pole, the line is straight: the hour lines are exactly 15 degrees apart, like a clock with 24 hours. There the stick stands straight up, and the Sun goes around it at the same height all day.

In Utrecht, the lines are close together around noon: 11.9 degrees from 12 to 13 o'clock. In the evening, they are far apart: 18.8 degrees from 17 to 18 o'clock. The Sun still turns 15 degrees per hour around the stick, but the dial is tilted compared to its path.

</details>

## Step 5: the sundial and your clock

The shadow is on 12 when the Sun is exactly in the south. But your clock doesn't follow the Sun in Utrecht. The Netherlands uses *Central European Time*, and that is the time of the Sun at 15 degrees east. That is near Görlitz, on the border of Germany and Poland.

The Sun goes from east to west, 15 degrees per hour. How many minutes after it passes 15 degrees east is it in the south of Utrecht? At what time on the clock is the shadow on 12, in winter, and with summer time? And what about the guess at the start?

<details>
<summary>Hint: from an angle to a time</summary>

An `Angle` divided by an `AngularVelocity` is a `Duration`.

</details>

<details>
<summary>Hint: printing a time of the day</summary>

A `Duration` of 12.66 hours is not easy to read. Java's `LocalTime` makes 12:40 of it:

```java
long minutes = Math.round(time.getInUnit(Duration.Unit.min));
System.out.println(LocalTime.MIDNIGHT.plusMinutes(minutes));
```

</details>

<details>
<summary>The answer</summary>

Utrecht is 9.88 degrees west of 15 degrees east. That takes the Sun 39.5 minutes: 4 minutes per degree. So the shadow is on 12 at 12:40 by the clock in winter, and at 13:40 with summer time.

And the guess? In summer, your clock is 1 hour and 40 minutes ahead of your sundial. When the clock says 12:00, the sundial says **10:20**.

</details>

## How sure is this?

- **From real sources:** the places of the Dom tower and the Martini tower, the North Star as high as the latitude, the formula for the hour lines, Central European Time at 15 degrees east, the dates of summer time, the equation of time, and the times of sunrise and noon from timeanddate.com.
- **Our choice:** a garden next to the Dom tower, a stick of 20 cm, and the dates in the extra challenges.
- **Left out:** a real stick has a thickness, so its shadow has two edges: in the morning you read one, in the afternoon the other. The Sun is not a point, so the edge of the shadow is a bit fuzzy. A real day by the Sun is not always exactly 24 hours: that is the equation of time, in the extra challenges. And the air bends the light of the Sun a little, low above the horizon.

## Extra challenges

- **Groningen.** Your cousin builds the same sundial next to the Martini tower in Groningen, at 53.22 degrees north and 6.57 degrees east. How steep is the stick there, and how much does the line of 15:00 change? When is the shadow on 12, by the clock in winter?
- **Before 6 o'clock.** On 21 June 2027, the Sun rises in Utrecht at 05:18 with summer time. What time is that by the Sun? Where are the lines of 5 and 4 o'clock? `Sundial.hourLineAngle` still works then: it uses `Math.atan2` instead of `Math.atan`.
- **The equation of time.** The orbit of the Earth is not a circle, and it is tilted compared to the equator. That is why the Sun is not always exactly on time: in February, a sundial is up to 14 minutes behind, and in November up to 16 minutes ahead. `Sundial.equationOfTime(date)` gives how far the sundial is ahead. When is the shadow on 12 by the clock on 11 February, 21 June and 3 November 2027? Java knows when the Dutch clocks have summer time: `ZoneId.of("Europe/Amsterdam").getRules().isDaylightSavings(instant)`.
- **Before 1940.** Until 1940, the Dutch clocks were not one hour, but 20 minutes ahead of London. That is the time of the Sun at 5 degrees east. When was the shadow on 12 then, by the clock?

<details>
<summary>Some answers</summary>

- **Groningen:** the stick is 53.2 degrees steep, and the line of 15:00 is at 38.7 instead of 38.3 degrees. You would hardly see the difference. But the shadow is on 12 at 12:34 by the clock, 6 minutes before Utrecht: the Sun gets there first.
- **Before 6 o'clock:** 05:18 with summer time is about 3:38 by the Sun. So a sundial for the summer needs lines from 4 o'clock. The line of 5 o'clock is at -108.8 degrees, and the line of 4 o'clock at -126.2 degrees: past the line of 6, on the south side of the stick. It works the same in the evening.
- **The equation of time:**

  | Date | Sundial ahead | Shadow on 12 | timeanddate.com says |
  |---|---|---|---|
  | 11 February 2027 | -14.4 min | 12:54 | 12:53 |
  | 21 June 2027 | -1.4 min | 13:41 (summer time) | 13:41 |
  | 3 November 2027 | 16.5 min | 12:23 | 12:23 |

  The simple formula is off by less than a minute.
- **Before 1940:** half a minute before 12. Utrecht is almost exactly at 5 degrees east, so then the clock and the sundial almost agreed.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The places:** [Dom Tower of Utrecht](https://en.wikipedia.org/wiki/Dom_Tower_of_Utrecht) and [Martinitoren](https://en.wikipedia.org/wiki/Martinitoren) on Wikipedia.
- **The stick and the hour lines:** [Sundial](https://en.wikipedia.org/wiki/Sundial) on Wikipedia, the part about horizontal sundials. The North Star as high as your latitude: [Polaris](https://en.wikipedia.org/wiki/Polaris) on Wikipedia.
- **The time zone, summer time, and the Dutch clocks before 1940:** [Central European Time](https://en.wikipedia.org/wiki/Central_European_Time) and [Görlitz](https://en.wikipedia.org/wiki/G%C3%B6rlitz) on Wikipedia.
- **The equation of time and its formula:** [Equation of time](https://en.wikipedia.org/wiki/Equation_of_time) on Wikipedia.
- **Noon in Utrecht, 16% of the time, and why a sundial is behind:** [Wat zijn de nadelen van een zonnewijzer?](https://hemel.waarnemen.com/FAQ/Zon/012.html) on Hemel.waarnemen.com (in Dutch). It says that the Sun is in the south of Utrecht at about 12:39 in winter.
- **Sunrise and noon in Utrecht in 2027:** [timeanddate.com](https://www.timeanddate.com/sun/netherlands/utrecht?month=6&year=2027), for [February](https://www.timeanddate.com/sun/netherlands/utrecht?month=2&year=2027), [June](https://www.timeanddate.com/sun/netherlands/utrecht?month=6&year=2027) and [November](https://www.timeanddate.com/sun/netherlands/utrecht?month=11&year=2027).

**Next:** [Weigh Jupiter](../14_weigh_jupiter/weigh_jupiter.md)
