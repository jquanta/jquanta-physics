# A proton that cannot escape

**A proton flies at a third of the speed of light, and nothing holds it. Why can't it get away from the Earth?**

![The Earth with the lines of its magnetic field. A proton spirals along one line, from south to north, and turns back near both ends](proton.svg)

On 1 February 1958, the first satellite of the United States went into space: Explorer 1. It carried a counter for cosmic rays, built by the team of James Van Allen. High above South America, the counter suddenly showed nothing at all. Was space empty there? No. So much radiation hit the counter that it couldn't keep up.

The Earth is surrounded by a belt of fast particles: the Van Allen belt. Many of them are protons. How do they get there? Cosmic rays hit the top of the air, and knock neutrons out of it. A free neutron lives about 15 minutes on average. Then it falls apart, into a proton, an electron and an antineutrino. Some neutrons do that high above the Earth. The proton that comes out is very fast, and then it is caught.

- **Level:** 3, from about 17 years old
- **Physics:** the force of a magnetic field on a charge that moves, and a magnetic mirror
- **Java:** a simulation in three directions, a law of nature that your program breaks, and searching
- **You get:** an empty file. You design the program yourself

**Guess first:** the proton also moves slowly around the whole Earth. How long does one lap take: about half a minute, half an hour, or half a day?

It helps if you have done [Throw a ball around the Earth](../6_throw_a_ball_around_the_earth/throw_a_ball_around_the_earth.md) first. There you also followed something around the Earth in small steps.

## The physics: a push to the side

A proton has a positive charge. If it moves through a magnetic field, the field pushes it, with this force:

**force = charge × (velocity × field)**

The × between the two arrows is the *cross product*. The force is at right angles to the velocity and to the field. So the field never pushes the proton forward or back. It only pushes it to the side. And if the proton moves along the field, it feels nothing at all. `Magnetism.forceOnCharge` does the work for you.

The Earth is a big magnet. `Magnetism.earthField` gives you its field at any place, with the middle of the Earth at (0, 0, 0) and the North Pole on the z-axis. Outside the Earth, the field goes from the south to the north. It is strongest near the poles.

Our proton starts above the equator and above Greenwich, at (2 × radius of the Earth, 0, 0). That is 6371 kilometers above the ground. It has an energy of 50 megaelectronvolts.

## Step 1: how fast, and which field?

Work in `exercises/src/main/java/jquanta/physics/exercises/level3/AProtonThatCannotEscape.java`.

1. How fast does the proton go? Give it in km/s, and as a part of the speed of light.
2. How strong is the field at the start, and which way does it point?

<details>
<summary>Hint</summary>

The mass and the charge of a proton are `Constants.PROTONMASS` and `Constants.PROTONCHARGE`. DJUnits knows the unit: `new Energy(50, Energy.Unit.MeV)`. At this speed, you need the formula of Einstein: `Relativity.speed(mass, energy)` uses it. The radius of the Earth is in [`SolarSystem.EARTH`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/SolarSystem.java#L23).

A place is a vector, with three lengths. [Making a 3D animation](../../making_a_3d_animation.md#counting-with-vectors) shows you how to count with vectors.

</details>

<details>
<summary>The answer</summary>

1. 94,150 km/s. That is 0.314 times the speed of light: a third, as promised.
2. 3.90 µT, and it points straight north, along the z-axis. At the ground, the field is 8 times as strong. Every time you go twice as far away, it becomes 8 times as weak.

</details>

## Step 2: forget gravity?

Let the proton fly to the east, straight across the field. How hard does the field push it? And how hard does the Earth pull it?

<details>
<summary>Hint</summary>

The velocity is `Vector3.Col.of(0, speed, 0, Speed.Unit.m_s)`. The length of a vector is `normL2()`. Gravity between two masses is `Gravitation.attraction`.

</details>

<details>
<summary>The answer</summary>

The field pushes with 5.883 × 10⁻¹⁷ newton, and gravity pulls with 4.106 × 10⁻²⁷ newton. The field is 14 billion times as strong. From now on, you can forget gravity.

</details>

## Step 3: in circles

A push that is always to the side makes a circle. How large is that circle, and how long does one circle take? How many circles does the proton make in a second?

<details>
<summary>Hint</summary>

`Magnetism.circleRadius` and `Magnetism.timeForCircle`. They need the strength of the field, not the arrow.

</details>

<details>
<summary>The answer</summary>

A circle with a radius of 252 kilometers, in 16.8 milliseconds. That is 59 circles per second. And the time doesn't depend on the speed: a faster proton makes a larger circle, just as quickly.

</details>

## Step 4: a simulation that breaks a law

Now simulate it, as you did before. Start straight across the field again. Take steps of 0.1 milliseconds. In every step, add force ÷ mass × step to the velocity, and move the proton with the new velocity.

What happens to the speed? Make a [chart](../../drawing_a_chart.md) of it. Then try steps of 1 millisecond, and of 0.01 milliseconds.

<details>
<summary>Hint: the design</summary>

```java
record Proton(Duration time, Vector3.Col<Length> place,
              Vector3.Col<Speed> velocity) {

    Proton simpleStep(Duration step) {
        // Return a new Proton, one step later
    }
}
```

`force.multiplyEntries(step.divide(mass)).as(Speed.Unit.m_s)` turns a force into a change of velocity.

</details>

<details>
<summary>What the chart should look like</summary>

![The speed of the simple steps goes up, until it reaches the speed of light after 190 milliseconds. The exact speed stays the same](proton_chart.png)

| Steps of | After one circle | Faster than light after |
|---|---|---|
| 1 ms | 160.7% faster | 0.020 s |
| 0.1 ms | 10.9% faster | 0.190 s |
| 0.01 ms | 1.0% faster | 1.900 s |

Your proton goes faster and faster, and after 0.19 seconds it is faster than light. That is impossible. A push to the side can't make anything faster. So where does the extra speed come from?

Every step adds a small arrow at right angles to the velocity. The new velocity is the long side of a triangle with a right angle, so it is always a bit longer than the old one. Smaller steps help, but they don't make the error go away. They only make it slower.

</details>

## Step 5: turn, don't push

Here is a better way. In every step, don't add anything to the velocity. Turn it, around the direction of the field:

```java
Vector3.Col<Speed> newVelocity = Magnetism.turnInField(
        velocity, field, charge, mass, step);
```

The speed stays exactly the same. Add a second method `exactStep` to your record, and check that the speed doesn't change anymore.

Now the real question. Start the proton at an angle of 30 degrees to the field: the velocity is (0, speed × sin 30°, speed × cos 30°). Follow it for 40 seconds, in steps of 0.1 milliseconds.

1. How far north does it get?
2. How close does it come to the ground?
3. How long does it take to go north, south, and back over the equator?
4. How long does it take to go around the Earth? Does it go to the east, or to the west?

Below 100 kilometers, the air stops the proton. Then your simulation is over.

<details>
<summary>Hint: where is the proton?</summary>

Give your record a few methods:

```java
// In degrees, north is positive
double latitude() {
    return Math.toDegrees(Math.asin(
            place.z().divide(distance()).si));
}

// In degrees, east is positive
double longitude() {
    return Math.toDegrees(Math.atan2(
            place.y().si, place.x().si));
}
```

</details>

<details>
<summary>Hint: around the Earth</summary>

Add up how much the longitude changes in every step. Watch out at 180 degrees: there it jumps from +180 to -180. A change of more than 180 degrees is really one of 360 degrees less.

The proton went around the Earth once, when the total is 360 degrees, or -360.

</details>

<details>
<summary>Hint: back over the equator</summary>

The proton is over the equator when z changes from negative to positive. In one step, z of the old proton is below zero, and z of the new one isn't.

</details>

<details>
<summary>The answer</summary>

1. It turns back at 31.3 degrees north. Then it goes to 31.3 degrees south, and back again.
2. 3039 kilometers.
3. 0.53 seconds.
4. 32.8 seconds, to the **west**.

At the end, the speed is still exactly 94,150 km/s.

So the proton goes three ways at once. It makes small circles around a field line. With those circles, it goes up and down along the line, from north to south. And slowly, it goes around the whole Earth. It can't get away: the field holds it.

Why does it turn back? Further north, the field lines come closer together, and the field gets stronger. There, the force on the circling proton points a little bit back, to the equator. That is called a *magnetic mirror*.

Put it in a [3D animation](../../making_a_3d_animation.md), with the map of the Earth and a few field lines. `Magnetism.earthFieldLine` gives you the points of one line. One point in every millisecond is enough.

![The Earth with its field lines. An orange line spirals north and south along the field, and moves around the Earth](proton_animation.png)

</details>

## Step 6: a smaller angle

Now start at 10, 15, 20, 45 and 60 degrees to the field. Where does the proton turn back, and how close does it come to the ground?

Then search for the smallest angle at which the proton stays. Follow every try for 2 seconds.

<details>
<summary>Hint</summary>

Remember the search in [What a fish sees](../4_what_a_fish_sees/what_a_fish_sees.md)? Start with 5 degrees, which hits the air, and 45 degrees, which stays. Try the middle, and keep the half in which the answer must be. Stop when they are less than 0.05 degrees apart.

</details>

<details>
<summary>The answer</summary>

| Angle | Turns back at | Lowest | Up and down | Around the Earth |
|---|---|---|---|---|
| 10° | hits the air at 44.5° north, after 0.13 s | | | |
| 15° | 43.2° north | 465 km | 0.60 s | 35.7 s |
| 20° | 38.8° north | 1455 km | 0.58 s | 34.7 s |
| 30° | 31.3° north | 3039 km | 0.53 s | 32.8 s |
| 45° | 22.1° north | 4680 km | 0.48 s | 30.7 s |
| 60° | 14.2° north | 5678 km | 0.44 s | 29.2 s |

The smallest angle that stays is **13.3 degrees**. A proton that flies more along the field goes further north, and comes closer to the ground. Below 13.3 degrees, the mirror is in the air, and the proton is lost.

So the belt loses its protons slowly, and new ones come from the neutrons. That is how it stays full.

</details>

## How sure is this?

- **Measured:** the mass and the charge of the proton, and the strength of the field of the Earth.
- **Our choice:** steps of 0.1 milliseconds. At 15 degrees, steps of 1 millisecond put the lowest point at 417 kilometers instead of 465. Smaller steps than 0.1 milliseconds give the same answers.
- **Left out:** Einstein. At this speed, the Lorentz factor is 1.0533. In reality, the circles are 5% larger and take 5% longer.
- **Left out:** the real magnet in the Earth is tilted about 9 degrees, and its middle is about 600 kilometers away from the middle of the Earth. Above the South Atlantic Ocean, that brings the belt down to about 200 kilometers. The space station needs extra shielding there, and the Hubble telescope stops some of its measurements.
- **Left out:** far away, the wind of the Sun pushes the field of the Earth out of shape.

## Extra challenges

- **An electron.** Give an electron the same speed. How large is its circle, and how long does it take? Which way does it turn?
- **Further away.** Start the proton straight across the field, at 3, 4, 5 and 6 times the radius of the Earth. Does it stay?

<details>
<summary>The answers</summary>

- A circle of 137 meters, in 9.16 microseconds. The electron is 1836 times as light, so it turns much faster. It has a negative charge, so it turns the other way.
- At 3, 4 and 5 times the radius, it stays. It goes around the Earth in 18.1, 12.9 and 9.7 seconds. At 6 times the radius, it gets away after 2.1 seconds. There, the field is weak and the circles are huge. The field changes so much within one circle, that the mirror doesn't work anymore.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **Explorer 1:** [Explorer 1](https://en.wikipedia.org/wiki/Explorer_1) on Wikipedia.
- **The belt, and the 50 megaelectronvolts:** [Van Allen radiation belt](https://en.wikipedia.org/wiki/Van_Allen_radiation_belt) on Wikipedia. Protons of more than 50 megaelectronvolts come from neutrons that fall apart.
- **The neutron:** [Free neutron decay](https://en.wikipedia.org/wiki/Free_neutron_decay) on Wikipedia. On average, a neutron lives 878.4 seconds.
- **The mirror:** [Magnetic mirror](https://en.wikipedia.org/wiki/Magnetic_mirror) on Wikipedia.
- **The tilt:** [Wandering of the geomagnetic poles](https://www.ncei.noaa.gov/products/wandering-geomagnetic-poles), by NOAA.
- **The middle of the magnet:** we calculated the 600 kilometers from the first eight numbers of [IGRF-14](https://www.ngdc.noaa.gov/IAGA/vmod/coeffs/igrf14coeffs.txt), the model of the field of the Earth, for the year 2025.
- **The belt above the South Atlantic:** [South Atlantic Anomaly](https://en.wikipedia.org/wiki/South_Atlantic_Anomaly) on Wikipedia.
- **The field of the Earth:** the [dipole model](https://en.wikipedia.org/wiki/Dipole_model_of_Earth%27s_magnetic_field) on Wikipedia.
- **The map of the Earth:** the [Blue Marble](https://commons.wikimedia.org/wiki/File:Whole_world_-_land_and_oceans.jpg) of NASA Earth Observatory, in the public domain. We made it smaller.

**Next:** [Three stars that pull at each other](../9_three_stars_that_pull_at_each_other/three_stars_that_pull_at_each_other.md)
