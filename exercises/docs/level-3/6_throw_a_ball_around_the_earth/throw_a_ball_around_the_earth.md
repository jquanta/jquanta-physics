# Throw a ball around the Earth

**You throw a ball, and it falls. You throw harder, and it falls further away. How hard must you throw, so that it never comes down?**

![A mountain on top of the Earth. Two balls land, one further than the other. The third ball flies on, and we don't know where](earth.svg)

This is how Isaac Newton explained that gravity keeps the Moon and the planets in their orbits. Imagine a very high mountain, and forget the air. Throw a stone from the top, harder and harder. In the end, the stone comes back to the mountain from the other side.

Newton could only imagine it. You can do it.

- **Level:** 3, from about 17 years old
- **Physics:** gravity, orbits and Kepler's laws
- **Java:** a simulation in two directions, a bug that you can't see in the code, and searching
- **You get:** an empty file. You design the program yourself

It helps if you have done [Land on the Moon](../1_land_on_the_moon/land_on_the_moon.md) first. There you also made a simulation in small steps.

**Guess first**, and write it down: how fast must the ball go: about 1, 8 or 30 kilometers per second? And how long does it take to go around the Earth: an hour and a half, 12 hours, or a whole day?

## The physics: down is not always the same direction

In [Basketball](../../level-1/4_basketball/basketball.md), gravity always pointed down, and it was always equally strong. That is fine for a hoop. But the Earth is a ball:

- Gravity points to the **center** of the Earth. On the other side of the world, that is the other way.
- It gets **weaker** if you go up.

So we put the center of the Earth at (0, 0), and measure all places from there. The top of the mountain is at (0, radius of the Earth + height of the mountain).

Our mountain is 400 kilometers high. No real mountain comes close, but it is about where the International Space Station flies.

## Step 1: drop the ball

Don't throw yet. Let go of the ball at the top of the mountain. How long does it fall, and how fast does it hit the ground?

Work in `exercises/src/main/java/jquanta/physics/exercises/level3/ThrowABallAroundTheEarth.java`. Take steps of one second. In every step:

1. How far is the ball from the center? That is Pythagoras.
2. How strong is gravity there? `Gravitation.surfaceGravity` tells you. It doesn't mind if there is no surface at that distance.
3. Which part of it goes in the direction of x, and which part in the direction of y?
4. What are the new speeds, and where is the ball now?

The mass and the radius of the Earth are in [`SolarSystem.EARTH`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/SolarSystem.java#L23).

<details>
<summary>Hint: the design</summary>

```java
record Snapshot(Duration time, Length x, Length y,
                Speed speedX, Speed speedY) {

    Length distance() {
        return new Length(Math.hypot(x.si, y.si), Length.Unit.m);
    }

    Snapshot next() {
        // Return a new Snapshot, one second later
    }
}
```

</details>

<details>
<summary>Hint: gravity in two directions</summary>

If the ball is at (3, 4), the center is 5 away. So 3/5 of gravity goes in the direction of x, and 4/5 in the direction of y. And it always pulls *back* to the center:

```java
double partX = x.divide(distance()).si;
Speed newX = speedX.subtract(gravity.scaleBy(partX).multiply(STEP));
```

</details>

<details>
<summary>A test for your fall</summary>

If gravity were as strong at the top as on the ground, the ball would hit the ground at √(2 × 9.82 × 400,000) = 2803 m/s. Yours must be a bit slower.

</details>

<details>
<summary>The answer</summary>

It falls for 5.0 minutes, and hits the ground at about 2.7 km/s.

At the top, gravity is 8.69 m/s². That is still 89% of what you feel on the ground! So why do astronauts float in the space station? Keep that question for step 3.

</details>

## Step 2: throw it

Now throw the ball to the side, at 1, 3, 5 and 7 km/s. When does it land? And how far is that from the mountain, if you walk over the ground?

Look at it with [`PlanetaryAnimation`](../../making_a_planetary_animation.md):

```java
PlanetaryAnimation animation = new PlanetaryAnimation("Throw!");
animation.addPoint("Earth", Duration.ZERO, Length.ZERO, Length.ZERO);
animation.setRadius("Earth", SolarSystem.EARTH.radius());
```

Then add a point for the ball in every step, and show the animation.

<details>
<summary>Hint: over the ground</summary>

Seen from the center, `Math.atan2(x.si, y.si)` is the angle between the mountain and the ball, in radians. Multiply it by the radius of the Earth. If the angle is negative, the ball is more than halfway: add 2π.

</details>

<details>
<summary>The answer</summary>

| Speed | Lands after | Distance over the ground |
|---|---|---|
| 1 km/s | 5.1 minutes | 300 km |
| 3 km/s | 5.5 minutes | 960 km |
| 5 km/s | 6.6 minutes | 1950 km |
| 7 km/s | 12.5 minutes | 5160 km |

On a flat Earth, all four would land at the same moment. But the Earth is round, so the ground bends away below the ball. The faster the ball, the longer it has to fall.

</details>

## Step 3: never come down

At one speed, the ground bends away exactly as fast as the ball falls. Then the ball stays equally high, all the way around.

Which speed is that? Try it, and then ask `Gravitation.orbitalSpeed`. How long does one round take?

<details>
<summary>The answer</summary>

At **7.67 km/s**, one round takes 92.4 minutes. The real space station flies a bit higher, and needs 92.9 minutes.

So the ball doesn't float: it falls all the time, and it keeps missing the Earth. That is also why astronauts float. There is enough gravity in the space station. But the station and everybody in it fall together.

</details>

## Step 4: is your ball back?

Throw the ball at exactly the speed of `Gravitation.orbitalSpeed`. Stop after one round, when it passes the mountain. How high is it now?

It started at 400 kilometers, and nothing pushed it. So it must be at 400 kilometers again. Is it?

<details>
<summary>If your ball is too high</summary>

Then you probably wrote something like this:

```java
x.add(speedX.multiply(STEP))     // the speed at the start of the step
```

After one round, your ball is at **496 kilometers**. It went up by itself! If you use the average of the old and the new speed, you get 448 kilometers.

Smaller steps help: with 0.1 seconds, you are only 10 kilometers too high. But then your program is ten times as slow, and after ten rounds the mistake is back.

There is a better way. Calculate the new speed first, and then move with that **new** speed:

```java
x.add(newX.multiply(STEP))       // the speed at the end of the step
```

</details>

<details>
<summary>The answer</summary>

With the new speed, it is back at **400.0 kilometers**. On the way, its height goes between 396 and 404, so it is not perfect. But the mistake doesn't grow.

With the old speed, every step begins in the direction in which the ball *was* going. So it goes a little bit too far out, every single time. With the new speed, the mistakes of the first half of the round are repaired in the second half.

This is how programs can follow planets for a very long time. Nothing in your code looked wrong, and no test of one step would have found it. You only see it if you ask: *what should stay the same?*

</details>

## Step 5: slower and faster

1. What is the slowest throw that doesn't hit the ground? Let your program search for it.
2. Throw at 8, 9 and 10 km/s. How high does the ball get, and how long does it take to come back?
3. At which speed does it never come back?

<details>
<summary>Hint</summary>

For the first one, use a binary search. At 7 km/s the ball lands, and at 8 km/s it doesn't. Try the middle, and keep the half with the answer in it.

For the last one, don't simulate forever. `Gravitation.escapeSpeed` gives the answer.

</details>

<details>
<summary>The answer</summary>

1. About 7.555 km/s. It just misses the ground, exactly on the other side of the Earth, and then climbs back to the mountain. One round takes 88 minutes.
2. The faster you throw, the longer the ellipse:

   | Speed | Highest point | One round |
   |---|---|---|
   | 8 km/s | 1690 km | 1.8 hours |
   | 9 km/s | 8560 km | 3.1 hours |
   | 10 km/s | 31,800 km | 9.3 hours |

3. At 10.85 km/s. Then the ball always gets slower, but never stops.

</details>

Show the throws of 5, 7, 7.67 and 9 km/s in one animation.

<details>
<summary>What the animation should look like</summary>

![After 1.4 hours, two balls have landed. One is almost around the Earth, and the fastest is far below it](throw_animation.png)

</details>

## Step 6: what Kepler saw

Johannes Kepler had no computer, and nobody knew yet how gravity works. But he had the measurements of Tycho Brahe, who had followed the planets for years. Between 1609 and 1621, he published three laws. Find them in your own throws:

1. **The shape.** Look at your throw of 9 km/s. What shape is it, and where is the Earth?
2. **The speed.** How fast is the ball at its highest point? Multiply the speed by the distance to the center, and divide by 2. Do the same at the mountain.
3. **The time.** Take the average of the shortest and the longest distance to the center. For your throws of 8, 9 and 10 km/s, calculate *time² ÷ distance³*.

<details>
<summary>The answer</summary>

1. An ellipse. The Earth is not in the middle, but closer to one end.
2. At 9 km/s at the mountain, the ball only goes 4.08 km/s at the top. But both times, you get 30,470 km² per second. Draw a line from the Earth to the ball: in every second, this line covers the same area.
3. All three give 9.905 × 10⁻¹⁴ s²/m³. It is the same number for every satellite around the Earth.

Kepler found these laws by looking. You only told your program how gravity works, and they came out. That's what made Newton's idea so strong.

</details>

## Step 7: compare it with Sputnik

On 4 October 1957, the Soviet Union launched Sputnik 1, a ball of 58 centimeters. It was the first thing that people ever threw around the Earth.

- Its lowest point was at 215 kilometers.
- Its highest point was at 939 kilometers.

Start at the lowest point. Which speed brings your ball exactly to the highest one? And how long does one round take?

<details>
<summary>The answer</summary>

At 7.98 km/s, one round takes **96.1 minutes**. The real Sputnik needed 96.2 minutes.

</details>

## How sure is this?

- **Measured:** the mass and the radius of the Earth, and the orbit of Sputnik.
- **Our choice:** steps of one second. That moves the height by a few kilometers.
- **Left out:** the Earth is a bit flat at the poles, and the Moon and the Sun also pull. And there is still a little bit of air. At 400 kilometers, it is enough to slow a satellite down. Sputnik burned up after three months.

With air as thick as on the ground, all of this would be impossible. A basketball of 7.67 km/s would lose almost all of its speed within a kilometer.

## Extra challenges

- **Throw the Moon.** At its lowest point, the Moon is 363,300 km from the center of the Earth, and at its highest point 405,507 km. How long does it take to go around? You can take steps of a minute.
- **A throw that you can really do.** Deimos is a tiny moon of Mars, with a mass of 1.44 × 10¹⁵ kg and a radius of about 6.27 km. You stand on it, and throw a ball from 1.5 meters high. How fast must it go to hit you in the back?
- **Catch the space station.** You fly in the same orbit as the station, but behind it. You want to catch up, so you speed up by 10 m/s. Where are you after one round?

<details>
<summary>The answers</summary>

- 27.45 days. In reality, it is 27.32. Your program thinks that the Earth stands still, but the Moon pulls at the Earth as well.
- At 3.9 m/s. That is a gentle throw! The ball comes back after 2.8 hours. But don't throw too hard: above 5.5 m/s, you never see your ball again. And the real Deimos is not round, so you would need some luck.
- You are 170 km *further* behind! Going faster brings you higher, and a higher orbit takes longer. You get back 22 seconds too late. To catch up, you must slow down.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The mountain:** [Newton's cannonball](https://en.wikipedia.org/wiki/Newton%27s_cannonball) on Wikipedia.
- **The Earth:** the [fact sheet](https://nssdc.gsfc.nasa.gov/planetary/factsheet/earthfact.html) of NASA.
- **The space station:** [International Space Station](https://en.wikipedia.org/wiki/International_Space_Station) on Wikipedia.
- **Kepler:** [Kepler's laws of planetary motion](https://en.wikipedia.org/wiki/Kepler%27s_laws_of_planetary_motion) on Wikipedia.
- **Sputnik:** [Sputnik 1](https://en.wikipedia.org/wiki/Sputnik_1) on Wikipedia.
- **The moons:** [Orbit of the Moon](https://en.wikipedia.org/wiki/Orbit_of_the_Moon) and [Deimos](https://en.wikipedia.org/wiki/Deimos_(moon)) on Wikipedia.

**Next:** [Under a power line](../7_under_a_power_line/under_a_power_line.md).
