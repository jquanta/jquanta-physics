# How far is the lightning?

**You see a flash, and six seconds later you hear the thunder. How far away was it? And is the storm coming towards you?**

![A flash of lightning in the distance. You see it at once, and hear it 6 seconds later](lightning.svg)

- **Level:** 1, from about 13 years old
- **Physics:** the speed of sound and of light
- **Java:** methods, a list, and your own `record`
- **You get:** an empty file

**Guess first:** how far away is a flash, if you can count to six before the thunder comes?

## The physics: a race between light and sound

Lightning makes light and sound at the same moment. Both travel to you, but light is *much* faster. So the light arrives first, and then you wait for the sound.

Sound needs air to travel through. In warm air it goes a bit faster than in cold air. The class [`Waves`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/waves/Waves.java) in the library knows how fast.

## Step 1: six seconds

It's a summer evening of 20 °C. You count 6 seconds between the flash and the thunder. How far away was the lightning?

Work in `exercises/src/main/java/jquanta/physics/exercises/level1/HowFarIsTheLightning.java`. Write a method `distance`, that gets the time and the temperature of the air.

<details>
<summary>Hint</summary>

```java
Temperature air = new Temperature(20, Temperature.Unit.degC);
Speed sound = Waves.speedOfSound(air);
```

You know the speed and the time. Which calculation gives a distance?

</details>

<details>
<summary>The answer</summary>

2.06 kilometers.

</details>

## Step 2: did we forget something?

You started to count when you *saw* the flash. But the light had to travel as well! So you started too late. How much too late? Light goes 299,792 kilometers per second (`Speed.Unit.km_s`).

<details>
<summary>The answer</summary>

About 7 microseconds: 7 millionths of a second (`Duration.Unit.mus`). Nobody can count that fast, so you can forget it.

That's an important trick in physics. First calculate how big something is. Then decide if you may forget it.

</details>

## Step 3: is the old rule right?

Many people know this rule: *count the seconds, and divide by 3. That's the distance in kilometers.*

How long does sound really take for 1 kilometer? Calculate it for −5, 5, 20 and 35 °C.

<details>
<summary>The answer</summary>

| Air | Time for 1 km |
|---|---|
| −5 °C | 3.05 s |
| 5 °C | 2.99 s |
| 20 °C | 2.92 s |
| 35 °C | 2.84 s |

It's a very good rule! It's almost perfect on a cool day, and only 5% off on a very hot one.

</details>

## Step 4: is it coming closer?

You write down four flashes:

| Time | Seconds until the thunder |
|---|---|
| 0 min | 45 |
| 5 min | 36 |
| 10 min | 27 |
| 15 min | 18 |

1. How far away was each flash? Draw it with [`SimpleChart`](../../drawing_a_chart.md).
2. How fast does the storm come closer, in kilometers per hour?
3. How long after the last flash is it right above you?

<details>
<summary>Hint: two times that belong together</summary>

Every flash has two times, and you don't want to mix them up. Make your own type for it:

```java
record Flash(Duration time, Duration silence) {
}
```

Then put the four flashes in a `List<Flash>`.

</details>

<details>
<summary>The answer</summary>

1. 15.4, 12.3, 9.3 and 6.2 kilometers.
2. 37 km/h, about as fast as a moped.
3. 10 minutes.

![A straight line that goes down from 15 to 6 kilometers in 15 minutes](lightning_chart.png)

</details>

**When should you go inside?** Not after 25 minutes! The next flash can come down kilometers away from the last one. If you can hear the thunder, the lightning can reach you. So go inside, or into a car, when you hear the *first* thunder. Stay there until you have heard nothing for 30 minutes.

## Step 5: why does thunder rumble?

A flash takes less than a second. But thunder can go on for a long time. Why?

Lightning is kilometers long. Suppose a flash begins 5 kilometers high in a cloud, and comes straight down. It hits the ground 1 kilometer away from you. How much later do you hear the top than the bottom?

<details>
<summary>Hint: how far away is the top?</summary>

You, the bottom and the top are the corners of a triangle with a right angle. That's what Pythagoras is for. Java can do it for you:

```java
Length toTop =
        new Length(Math.hypot(toFoot.si, height.si), Length.Unit.m);
```

</details>

<details>
<summary>The answer</summary>

12 seconds later. So one short flash gives you 12 seconds of thunder. You hear it from the bottom to the top!

</details>

Now calculate it for a flash that is 5 or 10 kilometers away. What do you notice?

<details>
<summary>The answer</summary>

6 seconds, and 3.4 seconds. The further away, the shorter it lasts. From far away, the top and the bottom are almost equally far from you.

Real thunder can still rumble on, because lightning has branches and turns, and because you hear echoes as well.

</details>

## How sure is this?

**Our choice:** we made up the four flashes. In your storm, every flash is in another place, so the points are not on such a nice straight line.

**Left out:**

- **You are not a stopwatch.** If you count half a second wrong, you are 170 meters wrong. That is much more than the mistake of the rule of 3.
- **The wind.** Sound goes a bit faster with the wind than against it.
- **The temperature.** High in the air it is colder than where you stand, so there the sound is a bit slower.

For the question "is the storm coming closer?", all of this doesn't matter. You only need to hear that the time gets shorter.

## Extra challenges

- **Slow fingers:** you press your stopwatch 0.2 seconds too late. How many meters are you wrong?
- **Fireworks:** you see a rocket explode, and hear the bang 1.5 seconds later. How far away is it?
- **A clap against a wall:** clap your hands in front of a big wall, 50 meters away. How long does the echo take? `Waves.echoDistance` can help, but you have to use it the other way around.

<details>
<summary>The answers</summary>

- 69 meters.
- 514 meters, if it's 20 °C. On a cold New Year's Eve of 0 °C, it's 497 meters.
- 0.29 seconds. The sound has to go there *and* back, so 100 meters.

</details>

## Where the numbers come from

- **The speed of light and sound, and the rule of 3:** [Lightning](https://en.wikipedia.org/wiki/Lightning) and [Thunder](https://en.wikipedia.org/wiki/Thunder) on Wikipedia, and the [KNMI](https://www.knmi.nl/kennis-en-datacentrum/uitleg/bliksem) (in Dutch).
- **When to go inside:** [Lightning safety](https://www.weather.gov/safety/lightning-tips) of the American weather service.
- **Our choice:** the four flashes of the storm, and a flash that begins 5 kilometers high. An average thundercloud is about [12 kilometers](https://en.wikipedia.org/wiki/Cumulonimbus_cloud) high.

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

**Next:** [Is your desk bright enough?](../10_is_your_desk_bright_enough/is_your_desk_bright_enough.md)
