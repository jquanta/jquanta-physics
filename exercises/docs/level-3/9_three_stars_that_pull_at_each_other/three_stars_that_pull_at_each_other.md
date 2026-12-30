# Three stars that pull at each other

**Two stars go around each other forever, always in the same oval. What happens when there are three?**

![On the left, three stars chase each other along one figure eight. On the right, three stars of 3, 4 and 5 Suns make a tangle of loops, until one of them is thrown out](three_stars.svg)

The stars closest to us are three: Alpha Centauri A, Alpha Centauri B and the small red Proxima Centauri. They are a bit more than 4 light-years away. A and B go around each other once every 80 years. In the novel *The Three-Body Problem* by Liu Cixin, aliens from Alpha Centauri come to the Earth.

The book is named after a real problem. For two stars, Newton found the answer: they go around each other in an oval, forever. For three stars, nobody found a formula, and in the end mathematicians proved that there is no general one. So you can only do what a computer does: follow the stars in small steps. That sounds easy. It isn't.

- **Level:** 3, from about 17 years old
- **Physics:** gravity between several stars, energy that must stay the same, and chaos
- **Java:** your own simulation with vectors, two kinds of steps, steps that change their size, and a test that tells you if your program is wrong
- **You get:** an empty file. You design the program yourself

It helps if you have done [Throw a ball around the Earth](../6_throw_a_ball_around_the_earth/throw_a_ball_around_the_earth.md) and [A proton that cannot escape](../8_a_proton_that_cannot_escape/a_proton_that_cannot_escape.md) first. There you also followed something in small steps, and counted with vectors.

**Guess first:** three stars of 3, 4 and 5 Suns stand still, at the corners of a triangle. They start to fall toward each other. After a while, one of them flies away and never comes back. Which one: the lightest, the heaviest, or can you not say?

## The physics: everybody pulls at everybody

Every star pulls at every other star. The pull points straight at the other star, and twice as far away it is four times as weak. For one star, you add up the arrows of all the others. In the library, a star is a [`Body`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/Body.java): a mass, a position and a velocity. `body.pullFrom(stars)` adds up the arrows for you, and gives you an acceleration. You may put the body itself in the list: it doesn't pull at itself.

To follow the stars, you take small steps. In every step, the pull changes the velocities, and the velocities change the positions. Your stars are a record, so a step makes new ones. There are two ways to do a step:

- **Simple steps:** move every star with its old velocity, and change every velocity with the old pull.
- **Leapfrog:** first give every star half a step of pull. Then move every star a whole step, with that new velocity. Then give every star the other half of the pull, at its new place.

In [Throw a ball around the Earth](../6_throw_a_ball_around_the_earth/throw_a_ball_around_the_earth.md), you already saw that the new velocity is better than the old one. Here you see how much better.

How do you know if your simulation is right, when there is no formula? Use the energy. Each star has kinetic energy, ½ × mass × speed². And every pair of stars has a negative energy, -G × mass₁ × mass₂ ÷ distance: you need energy to pull them apart. Nothing from outside pushes or pulls, so the total must stay the same forever. If it changes, your steps make mistakes. `Body.totalEnergy(stars)` adds it all up.

## Step 1: two stars

Work in `exercises/src/main/java/jquanta/physics/exercises/level3/ThreeStarsThatPullAtEachOther.java`.

Start with A and B alone. A has 1.0788 times the mass of the Sun, and B 0.9092 times. The average of their largest and smallest distance (the *semi-major axis*) is 23.299 AU, and the eccentricity of their oval is 0.51947. AU is the distance from the Earth to the Sun.

Put them at their **largest** distance, semi-major axis × (1 + eccentricity), on the x-axis. At that moment, they go past each other at right angles to that line, with this speed:

**speed = √(G × (mass A + mass B) × (2 ÷ distance - 1 ÷ semi-major axis))**

Keep their center of mass at (0, 0), and standing still. So A gets a part mass B ÷ (mass A + mass B) of the distance and of the speed, and B gets the rest, on the other side and in the other direction.

1. How far apart are they? How fast does B go past A? How fast does each of them go?
2. How hard do they pull at each other? Use `pullFrom`.
3. How long does one round take, by Kepler's law? `Gravitation.orbitalPeriod` works for two stars too, if you give it both masses together.

<details>
<summary>Hint</summary>

DJUnits knows the AU: `new Length(23.299, Length.Unit.AU)`. It has no mass of the Sun as a unit, but `SolarSystem.SUN.mass().scaleBy(1.0788)` works. A vector in the flat plane is `Vector3.Col.of(x, y, Length.ZERO)`. The speed formula is the escape speed at that distance, made a bit slower: `Gravitation.escapeSpeed(mass, distance)` × √(1 - distance ÷ (2 × semi-major axis)).

</details>

<details>
<summary>The answer</summary>

1. 35.402 AU. B goes past A at 4.893 km/s. A goes 2.238 km/s, and B 2.655 km/s.
2. A gets 4.302 × 10⁻⁶ m/s², and B 5.104 × 10⁻⁶ m/s². B gets the larger pull, from the heavier A. But mass × acceleration is the same for both: they pull equally hard at each other.
3. 79.76 years. Astronomers measured 79.762 years.

</details>

## Step 2: simple steps, or leapfrog?

Follow A and B for 800 years, in steps of a week. Do it once with simple steps, and once with leapfrog.

1. When do they finish their first round?
2. What is their largest distance? And their distance after 800 years?
3. How much did the energy change, as a part of the energy at the start?

Make a [chart](../../drawing_a_chart.md) of that change in energy, for both kinds of steps.

<details>
<summary>Hint: the design</summary>

```java
record Sky(Duration time, List<Body> stars) {

    Sky simpleStep(Duration step) {
        // Return a new Sky, one step later
    }

    Sky leapfrog(Duration step) {
        // The same, in three parts
    }
}
```

`pull.multiplyEntries(step).as(Speed.Unit.m_s)` turns a pull into a change of velocity, and `velocity.multiplyEntries(step).as(Length.Unit.m)` into a change of place. DJUnits has no year: take 365.25 days.

B finished a round when its y goes from below zero to zero or more.

The energy is negative. Divide the change by the *size* of the energy at the start, `Math.abs`, so that more energy gives a positive number.

</details>

<details>
<summary>What the chart should look like</summary>

![The energy of the simple steps jumps up by 3 to 4 percent every round, to almost 30 percent after 800 years. The energy of leapfrog stays on zero](stars_chart.png)

| | First round | Largest distance | After 800 years | Energy |
|---|---|---|---|---|
| Simple steps | 82.68 years | 50.73 AU | 34.40 AU | 29.64% more |
| Leapfrog | 79.76 years | 35.40 AU | 35.31 AU | at most 0.0007% off |

With simple steps, the stars get more energy out of nowhere. Their oval gets bigger and bigger, and a round takes longer and longer. Look at the chart: the energy jumps up every time the stars are closest. There they go fast, and their direction changes a lot in one week.

Leapfrog gives 79.76 years, just like Kepler and the astronomers. After 800 years, the distance isn't 35.40 AU but 35.31 AU, because ten rounds take 797.6 years. The stars are just past their farthest point.

So from now on, use leapfrog. And keep watching the energy.

</details>

## Step 3: a figure eight

In 1993, Cris Moore found a way for three equal stars to dance forever: they all follow the same figure eight. In 2000, Alain Chenciner and Richard Montgomery proved that it exists. Their paper gives the start, with the numbers of Carles Simó:

- Star 1 at (0.97000436, -0.24308753), star 2 at (-0.97000436, 0.24308753), and star 3 in the middle, at (0, 0).
- Star 3 has the velocity (-0.93240737, -0.86473146). Stars 1 and 2 each have minus half of that.
- One round takes 6.32591398.

These numbers have no units. They work when G = 1, and all masses are 1. So choose: every star has the mass of the Sun, and 1 is 1 AU. Then 1 for the time is √(AU³ ÷ (G × mass of the Sun)).

1. How many days is 1 for the time? How fast is 1 for the speed, in km/s? How many days does a round take, and how fast does star 3 go?
2. Follow the stars in steps of an hour, for 1 round and for 10 rounds, with leapfrog and with simple steps. How far is star 1 from where it started? And the energy?

Make a [planetary animation](../../making_a_planetary_animation.md) of the first round.

<details>
<summary>Hint</summary>

The time that belongs to 1 is the time of a round of the Earth, divided by 2π: `Gravitation.orbitalPeriod(SolarSystem.SUN.mass(), oneAU)`. And 1 for the speed is then 1 AU in that time.

</details>

<details>
<summary>The answer</summary>

1. 1 for the time is 58.133 days, and 1 for the speed is 29.785 km/s: just the speed of the Earth around the Sun. A round takes 367.74 days. Star 3 goes 37.876 km/s, and the other two half of that.
2. See the table.

| Steps of an hour | After 1 round | After 10 rounds |
|---|---|---|
| Leapfrog | 0.00009 AU from the start | 0.00044 AU |
| Energy | -2.8 × 10⁻¹³ | -6.5 × 10⁻¹³ |
| Simple steps | 0.042 AU from the start | 1.982 AU |
| Energy | 2.19% more | 15.79% more |

With leapfrog, the stars come back to the start, round after round. The energy doesn't change in the first twelve digits. With simple steps, the eight falls apart.

![Three stars on one figure eight. Star 3 is in the middle, stars 1 and 2 at both ends](eight_animation.png)

</details>

## Step 4: three, four and five

Now the messy one. It is called the Pythagorean problem, after the triangle with sides of 3, 4 and 5. Carl Burrau worked on it in 1913, long before there were computers.

Three stars of 3, 4 and 5 Suns stand still at the corners of that triangle, with sides of 3, 4 and 5 AU. Each star stands opposite the side with its own number. Take 3 Suns at (1 AU, 3 AU), 4 Suns at (-2 AU, -1 AU), and 5 Suns at (1 AU, -1 AU). The right angle is at 5 Suns.

Steps of a week won't work here: sometimes two stars come very close, and then they go very fast. So let the steps change. Take 1/20,000 of the time that the two closest stars would need to go around each other.

Stop when a star has been thrown out. That is when it is more than 20 AU away from the center of mass of the other two, and goes away faster than the escape speed of those two together. It never comes back.

1. Which star is thrown out, after how long, and how fast does it go?
2. In which direction does it go? Give the angle with the x-axis.
3. How close did two stars ever come to each other?
4. How much did the energy change?

Make a planetary animation of it.

<details>
<summary>Hint</summary>

`Gravitation.orbitalPeriod(mass1 + mass2, distance)` gives the time for a round of two stars. Take the shortest of the three pairs.

The center of mass of two stars is (mass1 × place1 + mass2 × place2) ÷ (mass1 + mass2). Its velocity works the same way. The escape speed is `Gravitation.escapeSpeed(mass1 + mass2, distance)`.

You take more than a million tiny steps. Looking for a star that is thrown out takes time, so do it once a day. And keep one sky a day for the animation, not all of them.

</details>

<details>
<summary>The answer</summary>

1. The lightest one, 3 Suns, is thrown out after 11.69 years, at 89.10 km/s.
2. To 33 degrees: up and to the right. The other two fly the other way, together, as a tight pair.
3. 61,907 km. That is less than the radius of the Sun.
4. 5.0 × 10⁻⁷ of the energy at the start. Your steps were good.

That took 1,177,564 steps. At the closest pass, one step was only 0.0044 seconds.

![Three stars make a tangle of loops. In the end, the star of 3 Suns flies off to the top right, and the other two go to the bottom left as a pair](pythagoras_animation.png)

In 1967, Szebehely and Peters followed it with a computer, and found the same: in the end, the lightest star escapes.

</details>

## Step 5: a tiny change

Move the star of 3 Suns **1 meter** to the right. That is less than a hundred-billionth of an AU. Run step 4 again. Then try 1 kilometer, and 100 kilometers. And finally, don't move anything, but take steps that are twice as long: 1/10,000 of a round.

<details>
<summary>Hint</summary>

Give your method for the start of step 4 a length, and add it to the x of the star of 3 Suns.

</details>

<details>
<summary>The answer</summary>

| What changed | Thrown out | After | Speed | Direction |
|---|---|---|---|---|
| nothing | 3 Suns | 11.69 years | 89.10 km/s | 33° |
| 1 meter | 3 Suns | 11.74 years | 85.23 km/s | -48° |
| 1 kilometer | 5 Suns | 21.32 years | 93.70 km/s | 175° |
| 100 kilometers | 4 Suns | 14.38 years | 44.45 km/s | -75° |
| steps twice as long | 5 Suns | 28.19 years | 37.07 km/s | -165° |

One meter, and the star flies off in another direction. One kilometer, and another star leaves, ten years later. That is **chaos**: every time two stars come close, a small difference becomes much larger. After a few close passes, nothing is left of the start.

Even steps twice as long give another ending. So this is not a bug in your program. Your own numbers may differ from ours too, if you add the pulls in another order, or check for a thrown out star at other moments. What you should find: the closest pass of 61,907 km, a tiny change of the energy, and an ending that is completely different with every small change.

So, the guess at the start? In the exact problem, the lightest star leaves. But one meter is enough to change who leaves. No telescope can measure a star that precisely, so for real stars, you can't say.

</details>

## Step 6: why our neighbors stay calm

Alpha Centauri has three stars too. Proxima has 0.1221 times the mass of the Sun, and is now 12,947 AU away from A and B. It moves at 273 m/s, compared to A and B. Is that a mess as well?

1. How hard does Proxima pull at A and B, compared to the pull between A and B in step 1?
2. What is the escape speed at Proxima's distance, with the mass of all three stars? Can Proxima get away?
3. The semi-major axis of Proxima's orbit is 8,700 AU. How long does a round take, by Kepler's law?
4. Add Proxima to step 2, at (0, 12,947 AU), going 273 m/s in the direction of x. Follow all three with leapfrog, for 800 years. How much does Proxima change the distance between A and B after those 800 years?

<details>
<summary>Hint</summary>

For a pull at a distance, `Gravitation.surfaceGravity(mass, distance)` works: there doesn't need to be a surface.

</details>

<details>
<summary>The answer</summary>

1. 4.320 × 10⁻¹² m/s². That is almost a million times as weak (995,917 times).
2. 538 m/s. Proxima goes 273 m/s, so it can't get away. It is really part of Alpha Centauri.
3. 558,646 years. The astronomers found 547,000 years, give or take 40,000 to 66,000 years. They used other masses for A and B.
4. 148 meters, on 35 AU.

Alpha Centauri is calm, because it is built like a family: a tight pair, and a third star very far away. For A and B, Proxima is almost nothing. For Proxima, A and B are almost one star. The Pythagorean stars were all close together, and pulled equally hard at each other. That is where chaos starts.

</details>

## How sure is this?

- **Measured:** the masses of A and B, their oval and their round of 79.762 years. The mass of Proxima, its distance, its speed and its orbit.
- **Calculated:** the start of the figure eight is not measured, but computed very precisely by Carles Simó. Nobody has seen a real figure eight of stars. Its stable region is small, so it would be very rare.
- **Our choice:** A and B at their farthest point, and everything in a flat plane. One Sun and one AU for the figure eight, and Suns and AU for the triangle of 3, 4 and 5. Steps of a week, of an hour, and of 1/20,000 of a round. Thrown out means more than 20 AU, and we check once a day. A year of 365.25 days. Proxima going sideways.
- **Not certain:** our endings in steps 4 and 5. Because of the chaos, they depend on the tiniest detail after the first close passes. Only the start, the closest pass, and the lightest star leaving agree with Szebehely and Peters.
- **Left out:** stars are not points. The closest pass of 61,907 km is less than the radius of the Sun, 695,700 km. Real stars of 4 and 5 Suns are even larger, so they would crash into each other.
- **Left out:** Proxima's orbit is tilted about 30 degrees to that of A and B. And the rest of the Milky Way also pulls at a star that is so far away.

## Extra challenges

- **Steps of a day.** Do step 2 again, with steps of a day: 7 times smaller. How much better are simple steps, and how much better is leapfrog?
- **A bigger eight.** Make the figure eight 10 times as large, with the same masses. How long does a round take? You don't need a simulation.

<details>
<summary>The answers</summary>

- Simple steps: the first round takes 80.17 years, and the energy grows by 6.36%. Only 4.7 times better. Leapfrog: the energy changes at most 1.5 × 10⁻⁷, which is 49 times better. That is 7 × 7: the mistake of leapfrog goes with the square of the step.
- 31.84 years. Kepler's law works for any shape: 10 times as large means √(10 × 10 × 10) = 31.6 times as long.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **Alpha Centauri A and B:** Akeson and others (2021), [Precision millimeter astrometry of the α Centauri AB system](https://doi.org/10.3847/1538-3881/abfaff), The Astronomical Journal 162, 14 ([free on arXiv](https://arxiv.org/abs/2104.10086)). The masses, the period, the eccentricity, and the semi-major axis of 17.4930 arcseconds at a parallax of 750.81 milliarcseconds: 23.299 AU, at 4.344 light-years.
- **Proxima Centauri:** Kervella, Thévenin and Lovis (2017), [Proxima's orbit around α Centauri](https://doi.org/10.1051/0004-6361/201629930), Astronomy & Astrophysics 598, L7 ([free on arXiv](https://arxiv.org/abs/1611.03495)). The mass, the distance of 12,947 AU, the speed of 273 ± 49 m/s, the escape speed of 545 m/s with their masses, the orbit and the tilt.
- **The novel:** [Alpha Centauri](https://en.wikipedia.org/wiki/Alpha_Centauri) on Wikipedia.
- **The figure eight:** Moore (1993), [Braids in classical dynamics](https://doi.org/10.1103/PhysRevLett.70.3675), and Chenciner and Montgomery (2000), [A remarkable periodic solution of the three-body problem in the case of equal masses](https://arxiv.org/abs/math/0011268), Annals of Mathematics 152, 881. The start is in their Figure 1.
- **The Pythagorean problem:** Szebehely and Peters (1967), [Complete solution of a general problem of three bodies](https://doi.org/10.1086/110355), The Astronomical Journal 72, 876. And [Three-body problem](https://en.wikipedia.org/wiki/Three-body_problem) on Wikipedia, also for "no general formula" and the small stable region of the figure eight.
- **The Sun:** the [NASA Sun fact sheet](https://nssdc.gsfc.nasa.gov/planetary/factsheet/sunfact.html), as in [`SolarSystem`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/SolarSystem.java).

**Next:** [Why does a plane fly a curve?](../10_why_does_a_plane_fly_a_curve/why_does_a_plane_fly_a_curve.md)
