# Where do you park a space telescope?

**The James Webb Space Telescope hangs 1.5 million kilometers away from us, around a point where there is nothing at all. Why there? And why does it stay?**

![The Sun, the Earth, and a space telescope 1.5 million kilometers behind the Earth](webb.svg)

Webb looks for the light of the first stars. When it gets here, it is infrared: you can't see it, but it is the kind of light that you feel as heat. Everything warm gives infrared light, also a telescope. So Webb itself must be ice-cold, colder than −223 °C. But the Sun, the Earth and the Moon are all warm. Close to the Earth, Webb would need a parasol on every side.

There is one place where the Sun, the Earth and the Moon are always on the same side. Then one parasol is enough. In this exercise you find that place, you find out what is wrong with it, and in the end you fly an orbit that looks a lot like the real one.

- **Level:** 3, from about 17 years old. Steps 1 and 2 also work from about 15
- **Physics:** gravity, turning around the Sun, balance that is not stable
- **Java:** searching, a simulation with vectors, reading a file, functions as parameters, and an animation
- **You get:** an empty file, and [the real distance of Webb during 2026](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/resources/webb/distances.csv)

**Guess first:** something pushes the telescope 1,000 km away from its place. Does it swing back, stay where it is now, or drift farther and farther away?

Do [Three stars that pull at each other](../9_three_stars_that_pull_at_each_other/three_stars_that_pull_at_each_other.md) first. You need its [`Body`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/Body.java) and its leapfrog steps again.

## The physics: two that pull together

A planet that is farther from the Sun goes slower, and has a longer way to go. So behind the Earth, a year normally takes longer than a year. A telescope there would fall behind.

But behind the Earth, the Earth pulls as well, in the same direction as the Sun. With that extra pull, the telescope can go around faster. At exactly one distance, it needs exactly one year. Then it stays behind the Earth, all the time. The mathematician Joseph-Louis Lagrange described such points in 1772. This one is called **L2**.

We pretend that the orbit of the Earth is a circle.

## Step 1: find the point

To go around once in a year, at a distance r from the Sun, you need this much pull:

**needed = (2π ÷ year)² × r**

Close to the Earth, the Sun and the Earth together pull too hard. Far away, they don't pull enough. How many kilometers behind the Earth is it just right?

Work in `exercises/src/main/java/jquanta/physics/exercises/level3/WhereDoYouParkASpaceTelescope.java`.

<details>
<summary>Hint</summary>

`Gravitation.surfaceGravity(mass, distance)` gives the pull at any distance. It doesn't mind if there is no surface there. For the year, use `Gravitation.orbitalPeriod(..)` with the Sun and the orbit of the Earth.

Search between 100,000 km and 10 million km, and halve the piece again and again.

</details>

<details>
<summary>The answer</summary>

**1,501,500 km**, almost four times as far as the Moon. That is where the "1.5 million kilometers" in the news comes from.

</details>

## Step 2: is it dark there?

It sounds perfect: hide in the shadow of the Earth, and you don't even need a parasol. How many degrees wide is the Sun, seen from there? And the Earth? Which part of the Sun does the Earth cover?

<details>
<summary>Hint</summary>

A ball looks *2 × arcsin(radius ÷ distance)* wide. Compare the areas of the two discs, so the squares.

</details>

<details>
<summary>The answer</summary>

The Sun is 0.528 degrees wide, and the Earth 0.486. So the Earth covers **85%** of the Sun, and a bright ring is left.

That is the worst of both. It is not dark, so you need the parasol anyway. And Webb gets its electricity from the Sun, so 15% isn't enough. Webb must stay *near* the point, but never *in* it. Keep that in mind for step 6.

</details>

## Step 3: park it there

Put a telescope of 6,200 kg at the point, with exactly the speed that belongs to one round per year. Follow it with leapfrog steps of three hours. How far is it from the Earth after 150 days?

Then do it again, but park it 100 km too far, 1,000 km too far, 100 km too close and 1,000 km too close.

<details>
<summary>Hint: the Sun and the Earth</summary>

You don't have to simulate them: you know where they are. Leave the Sun at (0, 0), and put the Earth on a circle. Make a method that gives a list with both, as a `Body`, for every moment. Then `telescope.pullFrom(list)` gives the pull.

</details>

<details>
<summary>Hint: look from the Earth</summary>

Everything turns around the Sun, so x and y tell you little. Turn your view along with the Earth. With *a* the angle of the Earth:

```java
double away = x * Math.cos(a) + y * Math.sin(a) - orbit;
double along = y * Math.cos(a) - x * Math.sin(a);
```

Now the Earth is always at (0, 0), and the Sun is always on the left.

</details>

<details>
<summary>The answer</summary>

![Four lines start together at 1.5 million km. After 100 days they bend away: too far goes farther, and too close comes closer](drift_chart.png)

| You park it | After 150 days |
|---|---|
| 1,000 km too close | 1.08 million km |
| 100 km too close | 1.47 million km |
| **At the point** | **1.51 million km** |
| 100 km too far | 1.54 million km |
| 1,000 km too far | 1.86 million km |

At the point, it seems to work. But 1,000 km too far becomes 10,000 km after 62 days, and 100,000 km after 116 days. Every 16 days, the mistake gets twice as large. If you parked too close, you fall toward the Earth.

Compare it with a ball. The ball isn't in a bowl, but on top of a hill. You can put it there, but it won't stay by itself.

</details>

## Step 4: push it back

So a telescope at L2 needs an engine. Yours starts 1,000 km too far. With one push in the direction of the Sun, you can make it roll back up the hill, so that it stays for as long as possible.

How many meters per second do you need, if you push immediately? And if you first wait 3, 6, 9 or 12 weeks?

<details>
<summary>Hint: search again</summary>

If you push too softly, it still flies away from the Earth in the end. If you push too hard, it falls toward the Earth. In between is exactly the right push. So simulate until the telescope is clearly on one side, and use that to halve the piece in which you search.

Write the search so that you can use it again in step 6. You can give it a function that makes a flight from a speed: `Function<Speed, Flight>`.

</details>

<details>
<summary>The answer</summary>

| You wait | The push |
|---|---|
| 0 weeks | 0.72 m/s |
| 3 weeks | 1.76 m/s |
| 6 weeks | 4.32 m/s |
| 9 weeks | 10.57 m/s |
| 12 weeks | 25.73 m/s |

Every three weeks, it gets almost 2.5 times as expensive. That is why NASA checks the orbit of Webb **every three weeks**, and gives it a tiny push if needed. With that, 2.5 m/s is enough for a whole year. In space, there is no gas station: when the fuel is gone, the telescope is lost.

</details>

## Step 5: where is Webb really?

The file `distances.csv`, in the folder `exercises/src/main/resources/webb`, tells you how far Webb was from the Earth during 2026, every 15 days. The numbers are from NASA, in astronomical units (`Length.Unit.AU`).

Draw a chart. Is Webb at 1.5 million km?

<details>
<summary>The answer</summary>

Not at all! It goes from **1.20 to 1.75 million km** and back, twice a year. Webb makes large rounds *around* L2, and one round takes about half a year. So it never comes into the shadow of the Earth.

You go around a planet because it pulls. But there is nothing in L2 that pulls. So how can Webb go around it?

</details>

## Step 6: fly around nothing

Try it. Start on the line between the Earth and L2, at 1.2 million km from the Earth. Give the telescope a push to the side, in the direction in which the Earth goes. Too soft, and it falls toward the Earth. Too hard, and it flies away. Search for the push in between.

1. How large is the push?
2. How long does one round take?
3. How far from the Earth does it get?

Draw your distance and the real one in one chart. Webb was the closest on 17 March 2026. Then watch your orbit with [`PlanetaryAnimation`](../../making_a_planetary_animation.md), seen from the Earth.

<details>
<summary>The answer</summary>

1. 349 m/s to the side, seen from the Earth.
2. **182 days**.
3. 1.71 million km.

![The real Webb and the simulation go up and down together, between 1.2 and 1.7 million km](webb_chart.png)

![The telescope makes a long, narrow loop around the balance point](webb_animation.png)

You used only the Sun, the Earth and one real number, 1.2 million km. The rest is gravity, and it follows the real Webb for most of a year.

How does it go around nothing? Seen from the Sun, it doesn't. It just goes around the Sun, sometimes a little faster than the Earth and sometimes a little slower. Only seen from the Earth, that looks like a loop.

</details>

## How sure is this?

- **Real numbers:** the distances of Webb, the sizes and masses, and the 2.5 m/s a year.
- **Left out:** the Moon, and the ellipse of the orbit of the Earth. Both move L2 a bit. The light of the Sun also pushes against the large parasol.
- **Flat:** your orbit stays in the plane of the Earth's orbit. The real one also goes up and down, by hundreds of thousands of kilometers.
- **Our choice:** a mistake of 1,000 km in step 4. The real mistakes are much smaller.

## Extra challenges

- **With the Moon.** Add the mass of the Moon to that of the Earth, as if they were one ball. Where is L2 now?
- **The other side.** There is also a point between the Earth and the Sun, called L1. Telescopes that look at the Sun are parked there. How far is it from the Earth?
- **A bowl instead of a hill.** Park the telescope on the orbit of the Earth, but 60 degrees ahead of it. That is L4. Make a mistake of 1,000 km again. What happens in 300 days?

<details>
<summary>The answers</summary>

- **With the Moon:** 1,507,700 km, about 6,000 km farther.
- **The other side:** 1,491,600 km from the Earth, almost as far as L2. There, the Earth pulls *against* the Sun, so the telescope goes around slower than a planet would.
- **A bowl instead of a hill:** it never gets more than 22,000 km away. At L2, it would have been gone long before. Around L4 of Jupiter, thousands of asteroids have been parked for billions of years. For a telescope it is less handy: L4 of the Earth is 150 million km away, so a radio signal takes more than 8 minutes.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The distances of Webb in 2026:** the [Horizons system](https://ssd.jpl.nasa.gov/horizons/) of NASA's Jet Propulsion Laboratory, on 29 December 2026.
- **Every three weeks, and 2.5 m/s a year:** [Flight Dynamics Planning and Operations Support for the JWST Mission](https://ntrs.nasa.gov/citations/20220010259), NASA.
- **Why L2, and out of the shadow:** [The James Webb Space Telescope at L2](https://science.nasa.gov/svs/the-james-webb-space-telescope-at-l2/), NASA.
- **How cold and how heavy Webb is:** [James Webb Space Telescope](https://en.wikipedia.org/wiki/James_Webb_Space_Telescope) on Wikipedia.
- **The five points, and the asteroids of Jupiter:** [Lagrange point](https://en.wikipedia.org/wiki/Lagrange_point) on Wikipedia.

**Next:** [When does space junk start a chain reaction?](../19_when_does_space_junk_start_a_chain_reaction/when_does_space_junk_start_a_chain_reaction.md)
