# How do you aim at Mars?

**You launch a rocket to Mars. When it arrives, months later, Mars is somewhere else. So where do you aim, and when do you leave?**

![A rocket leaves the Earth along half an ellipse. Mars is 44 degrees ahead at the start, and arrives at the same moment](mars.svg)

If you throw a ball to a friend who is running, you don't aim at your friend. You aim at the place where your friend will be. With Mars it is the same, only your ball needs more than eight months. And you are running too, because the Earth goes around the Sun with 30 km/s.

That is why rockets to Mars always leave in small groups, with two years of nothing in between. In this exercise, you find out when they go. Your calendar will be surprisingly close to the real one.

- **Level:** 2, from about 15 years old
- **Physics:** orbits, ellipses, Kepler's laws, and the speed that a rocket needs
- **Java:** angles, dates, small methods, and an animation
- **You get:** an empty file

Do [Build the solar system](../11_build_the_solar_system/build_the_solar_system.md) first. You need its angles again.

**Guess first:** how many days does the flight take: about 30, about 260 or about 1000? And how often can you leave: every month, every year, or every two years?

## The physics: half an ellipse

A rocket has fuel for only a few minutes. After that, it falls around the Sun, just like a planet. So you can't fly straight to Mars. You choose an orbit that starts at the Earth, and touches the orbit of Mars on the other side of the Sun. That is half an ellipse. In 1925, the engineer Walter Hohmann wrote that this is the way that needs the least fuel.

We pretend that the orbits of the Earth and Mars are circles. The library has an [`Orbit`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/Orbit.java) for the ellipse:

```java
Orbit toMars = new Orbit(SolarSystem.SUN.mass(),
        SolarSystem.EARTH.orbitRadius(),
        SolarSystem.MARS.orbitRadius());
```

`toMars.period()` is the time for one whole round.

## Step 1: how long is the flight?

How many days does the flight take? And how far does Mars go in the meantime, in degrees and in kilometers?

Work in `exercises/src/main/java/jquanta/physics/exercises/level2/HowDoYouAimAtMars.java`.

<details>
<summary>Hint</summary>

The flight is half a round of the ellipse. For Mars, use the same trick as in Build the solar system: in one `orbitalPeriod()`, it turns 360 degrees. So which part of 360 degrees does it turn during your flight?

</details>

<details>
<summary>The answer</summary>

**259 days**, about eight and a half months. In that time, Mars turns 135.6 degrees, and goes 540 million km.

</details>

## Step 2: where do you aim?

Your rocket turns exactly half a circle around the Sun: 180 degrees. It must arrive at the same place as Mars, at the same moment.

How many degrees must Mars be ahead of the Earth when you leave?

<details>
<summary>The answer</summary>

180 − 135.6 = **44.4 degrees**.

</details>

Now watch it, with [`PlanetaryAnimation`](../../making_a_planetary_animation.md): the Sun, the Earth, Mars and your rocket. After that, make the beginner's mistake: leave when Mars is right next to the Earth, at 0 degrees. What happens?

<details>
<summary>Hint: where is the rocket?</summary>

```java
Length distance = toMars.distanceAt(time);
Angle angle = toMars.angleAt(time);
```

The angle starts at 0, where you leave the Earth. You know from Build the solar system how to go from a distance and an angle to x and y.

</details>

<details>
<summary>What the animations should look like</summary>

![The rocket and Mars arrive at the same place after 259 days](mars_animation.png)

![Mars started at 0 degrees. After 259 days, the rocket arrives, but Mars is 44 degrees behind](miss_animation.png)

In the second one, the rocket is too early. It arrives at an empty place, more than 170 million km from Mars.

</details>

## Step 3: when is the next chance?

The Earth goes faster than Mars. So every day, the Earth catches up a bit. If you miss your chance, you have to wait until the Earth has caught up a whole circle.

How many days is that? And how many months?

<details>
<summary>Hint</summary>

How many degrees does the Earth turn in one day? And Mars? The difference is what it catches up in a day. How many days do you need for 360 degrees?

</details>

<details>
<summary>The answer</summary>

**780 days**, or 25.6 months. More than two years!

</details>

## Step 4: make the calendar

On 1 January 2000, the Earth was at 100.5 degrees, and Mars at 355.4 degrees. So Mars was 254.9 degrees ahead. That is too much. The Earth had to catch up first, until 44.4 degrees were left.

1. What was the first good day to leave after 1 January 2000?
2. Print all good days until 2030.
3. Compare them with the real launches of the last 25 years. Look them up yourself, or use the answer.

<details>
<summary>Hint</summary>

In 780 days, the Earth catches up 360 degrees. How many days for 254.9 − 44.4 degrees? `LocalDate.of(2000, 1, 1).plusDays(..)` gives you the date.

</details>

<details>
<summary>The answer</summary>

| Your good day | Who really left |
|---|---|
| 1 April 2001 | Mars Odyssey, on 7 April 2001 |
| 21 May 2003 | Mars Express on 2 June, Spirit on 10 June and Opportunity on 8 July 2003 |
| 9 July 2005 | Mars Reconnaissance Orbiter, on 12 August 2005 |
| 28 August 2007 | Phoenix, on 4 August 2007 |
| 16 October 2009 | Nobody |
| 4 December 2011 | Curiosity, on 26 November 2011 |
| 22 January 2014 | Mangalyaan on 5 November and MAVEN on 18 November 2013 |
| 12 March 2016 | ExoMars, on 14 March 2016 |
| 1 May 2018 | InSight, on 5 May 2018 |
| 19 June 2020 | Hope on 19 July, Tianwen-1 on 23 July and Perseverance on 30 July 2020 |
| 8 August 2022 | Nobody |
| 26 September 2024 | Nobody that wanted to stay at Mars |
| 14 November 2026 | MMX, from Japan, on 19 October 2026. ESCAPADE left the Earth on 7 and 9 November 2026 |
| 2 January 2029 | You? |

With two circles and one ellipse, you predict 25 years of space travel. In 2016 and 2018, you are only a few days off.

MMX is on its way to Phobos, a moon of Mars. It wants to bring a bit of that moon back to the Earth.

The two spacecraft of ESCAPADE were launched a year too early, in November 2025. They waited at a parking place in space until your good day came. In level 3, you find that place: [Where do you park a space telescope?](../../level-3/18_where_do_you_park_a_space_telescope/where_do_you_park_a_space_telescope.md)

</details>

Sometimes you are up to two months off. The real orbit of Mars isn't a circle: it is 43 million km closer to the Sun on one side than on the other. And you don't have to take exactly half an ellipse. Perseverance left 41 days after your good day, when Mars was only 26 degrees ahead. It took a shorter and faster way, and landed after 203 days. That takes more fuel.

## Step 5: how much speed do you need?

When you leave, the Earth already goes around the Sun, and you go along with it for free. You only need the difference.

1. How much faster than the Earth must you go to get into the ellipse?
2. When you arrive, are you faster or slower than Mars? How much?

<details>
<summary>Hint</summary>

`toMars.speedAt(distance)` gives your speed at this distance from the Sun. `SolarSystem.EARTH.orbitalSpeed()` gives that of the Earth.

</details>

<details>
<summary>The answer</summary>

1. **2.95 km/s** faster. The Earth gives you the other 29.8 km/s.
2. You are 2.65 km/s *slower* than Mars, although you are inside its orbit most of the time. You climbed away from the Sun, and that costs speed. So Mars catches you from behind.

</details>

This is why rockets leave in the direction in which the Earth goes. And it is why nobody flies straight to the Sun: then you would have to lose all of those 29.8 km/s.

## Step 6: the way back

People want to come home again. The way back is the other half of the same ellipse, so it also takes 259 days. But then the *Earth* must be at the right place.

How long do you have to wait on Mars? And how long are you away from home?

<details>
<summary>Hint</summary>

1. When you land, the Earth has turned more than your 180 degrees. How many degrees is it ahead of Mars?
2. When you leave Mars, the Earth must turn during your flight, and then be where you arrive, 180 degrees further. How many degrees must it be ahead of Mars at that moment? The answer is negative: it must be behind.
3. How long does it take before the Earth has gone from the first place to the second one? It gets farther ahead every day, so it has to go almost all the way around.

</details>

<details>
<summary>The answer</summary>

1. The Earth is 75 degrees ahead when you land.
2. It must be 75 degrees *behind* when you leave.
3. So it must catch up 360 − 150 = 210 degrees. That takes **454 days**.

You are away for **972 days**: more than two and a half years. For most of that time, nobody can help you. So food, air and doctors must come along.

</details>

## How sure is this?

- **Real numbers:** the sizes of the orbits, the angles in 2000, and all launch dates.
- **Left out:** the orbit of Mars is not a circle, and it is tilted a bit. NASA's own numbers say that Mars was 26.3 degrees ahead when Perseverance left. Your circles say 25.3 degrees.
- **Also left out:** the gravity of the Earth and Mars themselves. To get away from the Earth, a rocket needs much more than 2.95 km/s.

## Extra challenges

- **To Venus.** Venus is closer to the Sun. How long is the flight? Where must Venus be when you leave?
- **Your birthday.** How many degrees was Mars ahead on the day that you were born? How long did you have to wait for a rocket?
- **To Jupiter.** How long does it take along half an ellipse? Voyager 1 did it in a year and a half. What does that tell you about its orbit?

<details>
<summary>Some answers</summary>

- **To Venus:** 146 days, shorter than to Mars. Venus is faster than the Earth, so when you leave, it must be 54 degrees *behind*. It overtakes the Earth, and you, on the way.
- **To Jupiter:** 2.7 years. Voyager 1 went much faster than it had to. That costs more fuel.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The launch dates:** [List of missions to Mars](https://en.wikipedia.org/wiki/List_of_missions_to_Mars) , [ESCAPADE](https://en.wikipedia.org/wiki/ESCAPADE) and [MMX](https://en.wikipedia.org/wiki/Martian_Moons_eXploration) on Wikipedia.
- **Perseverance:** [Mars 2020](https://en.wikipedia.org/wiki/Mars_2020) on Wikipedia.
- **26.3 degrees:** the [Horizons system](https://ssd.jpl.nasa.gov/horizons/) of NASA's Jet Propulsion Laboratory, for 30 July 2020.
- **The orbits:** the [fact sheets](https://nssdc.gsfc.nasa.gov/planetary/factsheet/) of NASA.
- **Half an ellipse:** [Hohmann transfer orbit](https://en.wikipedia.org/wiki/Hohmann_transfer_orbit) on Wikipedia.

**Next:** [How much snow can a roof carry?](../20_how_much_snow_can_a_roof_carry/how_much_snow_can_a_roof_carry.md)
