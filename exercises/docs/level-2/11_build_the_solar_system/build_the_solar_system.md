# Build the solar system

**Where are the planets today, and where were they on the day you were born? Build a model that knows it for every date.**

![The Sun with its planets. Which one is where?](solar_system.svg)

A model of the solar system that moves is called an *orrery*. They used to be made of wheels. Christiaan Huygens designed one in 1680, and a wool carder in Franeker, Eise Eisinga, built one on the ceiling of his living room. That one has been running since 1781.

Yours needs no wheels, and it fits in one file.

- **Level:** 2, from about 15 years old
- **Physics:** orbits, and looking from another place
- **Java:** dates, your own `enum`, and calculating with places
- **You get:** an empty file

**Guess first:** Mars comes close to us, and goes away again. How much further is it when it is far away? A bit further, twice as far, or about five times as far?

## Step 1: where is the Earth?

We look at the Sun from far above the north pole. Then all planets go around it counterclockwise. We pretend that their orbits are circles, with the Sun in the middle.

So one number tells you where a planet is: its angle. These were the angles on 1 January 2000, at 12 o'clock:

| Planet | Angle | Planet | Angle |
|---|---|---|---|
| Mercury | 252.3° | Jupiter | 34.4° |
| Venus | 182.0° | Saturn | 50.0° |
| Earth | 100.5° | Uranus | 313.2° |
| Mars | 355.4° | Neptune | 304.9° |

How many degrees does the Earth move in one day? And where is it on 1 July 2028, at 12 o'clock?

Work in `exercises/src/main/java/jquanta/physics/exercises/level2/BuildTheSolarSystem.java`. `SolarSystem.EARTH.orbitalPeriod()` tells you how long one round takes.

<details>
<summary>Hint: how many days is that?</summary>

Java knows the calendar, with all its leap years:

```java
LocalDate start = LocalDate.of(2000, 1, 1);
long days = ChronoUnit.DAYS.between(start, date);
```

Java also has a `Duration`, but we use the one of DJUnits. So import `java.time.LocalDate`, and not `java.time.*`.

</details>

<details>
<summary>Hint: how fast does an angle change?</summary>

That is a quantity as well: an `AngularVelocity`.

```java
AngularVelocity turning = Angle.TWO_PI.divide(period);
Angle turned = turning.multiply(time).as(Angle.Unit.rad);
```

After some years, your angle is thousands of degrees. `Angle.normalize` takes off all whole rounds.

</details>

<details>
<summary>The answer</summary>

The Earth moves 0.986 degrees per day. That is almost 1, because a year has almost 360 days. On 1 July 2028, it is at 280 degrees.

</details>

## Step 2: let them move

Make an `enum` for the planets, so every planet knows its own angle at the start. Then let Mercury, Venus, the Earth and Mars move for two years, starting today.

[Making a planetary animation](../../making_a_planetary_animation.md) shows how to do that. With `animation.setStartDate(LocalDate.now())`, you see the date instead of a clock.

<details>
<summary>Hint: from an angle to a place</summary>

```java
Length x = planet.orbitRadius().scaleBy(Math.cos(angle.si));
Length y = planet.orbitRadius().scaleBy(Math.sin(angle.si));
```

`angle.si` is the angle in radians, and that is what `Math.cos` needs.

</details>

Which planet is the fastest?

<details>
<summary>The answer</summary>

Mercury, with 4.1 degrees per day. It is the closest to the Sun, so the Sun pulls the hardest there. And its orbit is the shortest as well.

</details>

## Step 3: all eight

Now add Jupiter, Saturn, Uranus and Neptune. What goes wrong?

<details>
<summary>The answer</summary>

Neptune is 30 times as far from the Sun as the Earth. If you want to see Neptune, all planets up to Mars end up on one spot.

</details>

That is not a mistake in your program. Space is just very empty. Imagine a model in which the Earth is 10 centimeters from the Sun. How far away is Neptune? And how large is the Earth?

<details>
<summary>The answer</summary>

Neptune is 3 meters away. The Sun is as small as a grain of sand, less than 1 millimeter. And the Earth is 0.0085 millimeters: you can't see it at all.

</details>

So no model can show the real distances *and* the real sizes. Every orrery has to cheat. Yours can cheat too:

```java
animation.squeezeDistances();
```

Now something that is 4 times as far away, only looks 2 times as far. Can you also show the whole orbit of each planet from the start?

<details>
<summary>Hint: a tail of exactly one round</summary>

```java
animation.setTail("Mars", SolarSystem.MARS.orbitalPeriod());
```

The animation starts at time 0. But you can also add points *before* that, with a negative time. Begin one round earlier, and the tail is there from the start.

</details>

<details>
<summary>What it should look like</summary>

![All eight planets around the Sun, each with its own orbit. At the bottom it says that the distances are not real](planets_animation.png)

</details>

Now use your birthday as the date. Is there a planet that has not finished a single round since you were born?

## Step 4: is it right?

Don't trust a model because it looks good. NASA calculates very precisely where the planets are. Compare it with yours, for 1 July 2028:

| Planet | NASA | Planet | NASA |
|---|---|---|---|
| Mercury | 346° | Jupiter | 181° |
| Venus | 299° | Saturn | 33° |
| Earth | 280° | Uranus | 70° |
| Mars | 61° | Neptune | 7° |

Which planets are right, and which are the worst? What could be the reason?

<details>
<summary>The answer</summary>

| Planet | Yours | NASA | Difference |
|---|---|---|---|
| Mercury | 9° | 346° | 23° |
| Venus | 298° | 299° | 1° |
| Earth | 280° | 280° | 0° |
| Mars | 50° | 61° | 11° |
| Jupiter | 179° | 181° | 2° |
| Saturn | 36° | 33° | 3° |
| Uranus | 75° | 70° | 5° |
| Neptune | 7° | 7° | 0° |

Your program has no bug. The *circles* are wrong! Real orbits are ellipses, and a planet goes faster when it is closer to the Sun. The orbit of Mercury is the least round of all, and after that the one of Mars. The orbit of Venus is almost a circle.

For Mercury, the mistake hardly grows. Also after 40 years, it's never more than 24 degrees off. In one half of its orbit it's ahead of yours, and in the other half it's behind.

It was Mars that gave it away. Johannes Kepler failed about 40 times to describe its orbit. Then, in 1604, he tried an ellipse.

</details>

## Step 5: when is Mars close to us?

A rocket to Mars has to leave at the right time. So calculate the distance between the Earth and Mars, for every day.

You can do it with Pythagoras. But a place is not two loose numbers: x and y belong together. DJUnits has a type for that, a *vector*:

```java
Vector2.Col<Length> place = Vector2.Col.of(x, y);
```

You can add and subtract vectors, and ask how long they are. How do you get the distance between two planets?

<details>
<summary>Hint</summary>

Subtract the places. Then you have an arrow from one planet to the other. `normL2()` tells you how long it is:

```java
Length distance = mars.subtract(earth).normL2();
```

You need `import org.djunits.vecmat.d2.Vector2;`.

</details>

How far away is Mars at its closest, and how far at its furthest? What was your guess?

<details>
<summary>The answer</summary>

At its closest, 78 million kilometers. At its furthest, when it is behind the Sun, 378 million kilometers. That is almost 5 times as far. With the real orbits, the difference is even bigger: from 54 to 401 million kilometers.

</details>

On which days is Mars closer than on the day before and the day after? And how many days are there between those?

<details>
<summary>The answer</summary>

The first one after 2026 is on 18 February 2027. After that, it takes **780 days** until the next one. The Earth is faster, and then it has caught up with Mars again.

You can also find that without trying all days. The Earth turns 0.986 degrees per day and Mars 0.524, so the Earth gains 0.462 degrees. How long does it take to gain a whole round?

```java
Duration between = Angle.TWO_PI.divide(
        earthTurning.subtract(marsTurning));
```

</details>

Your model says that it is 78.4 million kilometers, every time. The real distance was 55.8 million kilometers on 27 August 2003, and it will be 101.4 million kilometers on 20 February 2027. Why?

<details>
<summary>The answer</summary>

It's the ellipse again. Mars is sometimes closer to the Sun, and sometimes further away. So one visit is almost twice as far as the other!

The date is better than the distance. For 2003, your model says 25 August. In other years it can be up to three weeks off.

</details>

## Step 6: put the Earth in the middle

You have always looked at the planets from far away. But nobody has ever stood there. We stand on the Earth!

So subtract the place of the Earth from *everything*: from the Sun, from Mars, and from the Earth itself. Show four years of it. What do you think you will see?

<details>
<summary>The answer</summary>

![The Earth is in the middle, and the Sun goes around it. Mars makes a large curve with small loops](mars_animation.png)

The Sun goes around the Earth, just as it looks from your window. And Mars makes **loops**!

People saw this in the sky long ago. Mars moves slowly along the stars, stops, goes *back* for some weeks, and then goes on. They thought that the Earth stands still, so they needed circles on top of circles to explain it.

Copernicus showed that it's much simpler if the Earth moves as well. Mars never really turns around: we pass it on the inside. You changed nothing about the planets, only the place from where you look.

</details>

When does Mars go back for the next time? Let your program find the first and the last day.

<details>
<summary>Hint: in which direction do you see it?</summary>

`Math.atan2(y, x)` gives the angle of the arrow from the Earth to Mars. Most of the time it grows. Mars goes back on the days when it gets smaller.

Take care: `atan2` gives an angle between −180 and 180 degrees. So from 179 to −179 is 2 degrees forward, and not 358 back.

</details>

<details>
<summary>The answer</summary>

From 13 January to 27 March 2027. NASA says: from 10 January to 1 April. That's not bad for a few circles!

So go outside in February 2027, and look for a bright, orange star that doesn't twinkle. If you look again some weeks later, it has moved to the other side than you would expect.

</details>

## How sure is this?

**From real sources:** the angles at the start, the size of the orbits, and the time of one round.

**Our choice:** every orbit is a circle, and all planets stay in one flat plane. You compared that with NASA:

| What you ask your model | How far off it can be |
|---|---|
| Where is Venus, the Earth or Neptune? | 1 or 2 degrees |
| Where is Mercury? | 24 degrees |
| When is Mars close to us? | three weeks |
| How far away is Mars then? | 23 million kilometers |

**Left out:** the planets also pull at each other, and that changes their orbits very slowly. For your lifetime, it doesn't matter here. The circles are a much bigger mistake.

So your model is good enough to know in which month you must look for Mars. It is not good enough to send a rocket there.

## Extra challenges

- **Your age on Mars:** how old are you in years of Mars? And when is your next birthday there?
- **Two planets as one:** on 21 December 2020, Jupiter and Saturn were so close together in the sky, that they looked like one star. On which day does your model say that?
- **The Moon:** let it turn around the Earth. Adding is enough: the place of the Earth plus the place of the Moon. Why can't you see it in your animation?
- **Better than a circle:** in [Throw a ball around the Earth](../../level-3/6_throw_a_ball_around_the_earth/throw_a_ball_around_the_earth.md), gravity decides where everything goes. Then the ellipses come by themselves.

<details>
<summary>Some answers</summary>

- **Your age on Mars:** a year there takes 687 days, so divide your age by 1.88.
- **Two planets as one:** on 24 November 2020, four weeks too early.
- **The Moon:** it is 390 times as close to us as the Sun. It is there, but behind the dot of the Earth.

</details>

**What if you have to build it with real wheels?** That is another puzzle: a wheel can't have half a tooth. Try it in [How many teeth?](https://jquanta.dev/maths/exercises/docs/level-2/6_how_many_teeth/how_many_teeth.html) of JQuanta Maths.

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The angles at the start:** [Approximate positions of the planets](https://ssd.jpl.nasa.gov/planets/approx_pos.html) of JPL, a part of NASA, rounded. They are made for circles, so they are not exactly where the planets really were.
- **The real places:** the [Horizons system](https://ssd.jpl.nasa.gov/horizons/), also of JPL.
- **The orbits:** the [fact sheets](https://nssdc.gsfc.nasa.gov/planetary/factsheet/) of NASA. They are in [`SolarSystem`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/SolarSystem.java).
- **The models with wheels:** [Orrery](https://en.wikipedia.org/wiki/Orrery), [Eise Eisinga Planetarium](https://en.wikipedia.org/wiki/Eise_Eisinga_Planetarium) and [Christiaan Huygens](https://en.wikipedia.org/wiki/Christiaan_Huygens) on Wikipedia. You can visit [the one in Franeker](https://eisinga-planetarium.nl/en/).
- **How far away Mars is:** [Mars](https://en.wikipedia.org/wiki/Mars) on Wikipedia.
- **The ellipse:** [Johannes Kepler](https://en.wikipedia.org/wiki/Johannes_Kepler) on Wikipedia.
- **The loops:** [Apparent retrograde motion](https://en.wikipedia.org/wiki/Apparent_retrograde_motion) on Wikipedia.

**Next:** [Make your own sundial](../13_make_your_own_sundial/make_your_own_sundial.md).
