# How far can you see a wind turbine at sea?

**On a clear day, you see wind turbines far out at sea from a Dutch beach. Of some of them, you only see the top. Where is the rest?**

![You stand on the beach on the left. The sea bends away from you. Your line of sight just touches the sea at your horizon and then goes over the bend. A wind turbine far out at sea on the right: you see the blades and the top of the tower, but the bottom of the tower is hidden behind the bend](horizon.svg)

Stand on the beach of Scheveningen, next to the pier, and look out over the sea. Far away, you see white wind turbines. That's **Hollandse Kust Zuid**: 139 turbines, between 18 and 36 kilometers from the coast. The tip of a blade goes up to 225.8 meters above the sea.

Look closely. Of the nearest turbines, you see almost the whole tower. Of the farthest ones, the bottom is gone. It isn't fog. The sea itself is in the way, because the Earth is round. In this exercise, you find out how much of a turbine hides behind the sea, and how far away you can still see its tip. At the end, you put it on a real map.

- **Level:** 1, from about 13 years old
- **Physics:** the horizon, how far you can see on a round Earth, and Pythagoras
- **Java:** your own methods, a `while` loop, a chart and a real map
- **You get:** a file with the places of the pier and two turbines, and the code for the map

**Guess first:** the farthest turbine is 37 kilometers away. Up to the middle of its blades, it is 126 meters high. How much of those 126 meters is hidden behind the sea? 1 meter? 10 meters? 80 meters?

## The physics: Pythagoras on the Earth

Look along the sea. Your line of sight goes straight, but the sea bends down, away from it. At one point, your line of sight just touches the sea. That point is your **horizon**. Behind it, the sea is lower than your line of sight, and so anything low out there is hidden.

Now draw a triangle, in your head or on paper:

- from the center of the Earth to your horizon: that's the radius of the Earth, **R**
- from your horizon to your eyes: that's the distance to your horizon, **d**
- from your eyes back to the center of the Earth: that's **R + h**, where **h** is the height of your eyes above the sea

Your line of sight touches the round Earth, so it makes a right angle with the radius. And for a triangle with a right angle, Pythagoras says:

**(R + h)² = R² + d²**

If you work out (R + h)², you get R² + 2Rh + h². Take R² away on both sides, and you have d² = 2Rh + h². So:

**d = √(2 × R × h + h²)**

The same works for the tip of a turbine, which also has a horizon. You see the tip as long as your horizon and the horizon of the tip together reach it. Then your line of sight goes just over the sea in between.

The Earth isn't flat, but it is very big: on average, its radius is **6371 kilometers**. In the library, that's `SolarSystem.EARTH.radius()`.

## Step 1: your horizon

Your eyes are **1.70 meters** above the sea.

1. How far away is your horizon?
2. Look at the two parts under the square root: 2 × R × h and h². How big is each of them, in square meters? How much closer is your horizon if you leave out h²?

Work in `exercises/src/main/java/jquanta/physics/exercises/level1/HowFarCanYouSeeAWindTurbine.java`. Make a method that gets a height, and gives back the distance to the horizon.

<details>
<summary>Hint: a length times a length</summary>

A length times a length is an area. So `multiply` gives you an `Area`:

```java
Length earth = SolarSystem.EARTH.radius();
Length eyes = new Length(1.7, Length.Unit.m);
Area large = earth.multiply(eyes).scaleBy(2);
Area small = eyes.multiply(eyes);
```

Add them with `add`. DJUnits has no square root, but Java has: `Math.sqrt(squared.si)` gives you the number of meters. Make a new `Length` of it.

</details>

<details>
<summary>Hint: is h² small?</summary>

`large.si` and `small.si` give the two parts in square meters. Then make a second method without h², and take the difference of the two horizons. `Length.Unit.mm` shows it in millimeters.

</details>

<details>
<summary>The answer</summary>

1. **4.65 kilometers.** That's all! A boat on the sea 5 kilometers away is already sinking behind your horizon.
2. 2 × R × h is 21,661,400 square meters, and h² is only 2.89 square meters: 7.5 million times as small. Without h², your horizon is 0.31 millimeters closer. So you can leave it out, but you don't have to.

</details>

**Do it yourself.** Next time you are at the sea, or a big lake, look at a boat that goes away from you. Does the bottom of the boat disappear first?

## Step 2: the tip and the hub

The tip of a blade that points straight up is **225.8 meters** above the sea. The blades turn in a circle of **200 meters** across. In the middle of that circle is the *hub*, at the top of the tower.

1. How high is the hub?
2. How far away is the horizon of the tip, and of the hub?
3. Up to which distance can you see the tip from the beach? And the hub?
4. The library has the same as your methods: `Horizon.distance(height)` and `Horizon.farthestVisible(eyes, top)`. Check your answer with them.

<details>
<summary>Hint</summary>

The hub is half a circle below the tip: `tip.subtract(rotor.scaleBy(0.5))`.

For question 3, look at the drawing again. Your horizon goes from you to the point where your line of sight touches the sea. The horizon of the tip goes from there to the turbine. Add them up.

</details>

<details>
<summary>The answer</summary>

1. 125.8 meters.
2. The horizon of the tip is 53.6 kilometers away, and of the hub 40.0 kilometers.
3. You see the tip up to **58.3 kilometers** away, and the hub up to **44.7 kilometers**. Your own horizon is only a small part of that. The height of the turbine does most of the work.
4. The library gives the same: 58.3 kilometers.

</details>

## Step 3: how far away are the turbines?

In your file, there are three places on the Earth: `PIER` is where you stand, `NEAREST_TURBINE` is the turbine that is nearest to you, and `FARTHEST_TURBINE` is the farthest one. Each place has a latitude and a longitude, like on a map.

1. How far away is the nearest turbine, and the farthest one?
2. Can you see the tip of the farthest turbine? And its hub?

<details>
<summary>Hint</summary>

`PIER.distanceTo(NEAREST_TURBINE)` gives you the distance over the round Earth, as a `Length`. `first.lt(second)` is true if the first one is *less than* the second.

</details>

<details>
<summary>The answer</summary>

1. The nearest turbine is **18.6 kilometers** away, and the farthest one **37.4 kilometers**. Vattenfall, the company of the wind farm, says 18 to 36 kilometers from the coast. That's close.
2. Yes, both. 37.4 kilometers is less than 58.3, and less than 44.7. So you see the hub, but not the whole tower. That's step 4.

</details>

## Step 4: how much is hidden?

Behind your horizon, your line of sight goes on, straight. The sea bends down, so your line of sight gets higher and higher above the sea. At the turbine, everything below your line of sight is hidden.

How high is it there? The rest of the way, from your horizon to the turbine, is the distance to the turbine minus your horizon. Now turn it around: your line of sight at the turbine is just as high as a height that has exactly that rest of the way as its horizon. From up there, the horizon would be the same point on the sea as yours.

1. How many meters of the nearest turbine are hidden? And of the farthest one? Let your program try every height, 1 centimeter at a time.
2. How much of each turbine do you still see?
3. How much of the 125.8 meters up to the hub is hidden, in percent?
4. Check your answer with `Horizon.hiddenHeight(eyes, distance)` from the library.

<details>
<summary>Hint: 1 centimeter at a time</summary>

Start with a height of `Length.ZERO`. Is its horizon still less than the rest of the way? Then add 1 centimeter, and ask again. That's a `while`:

```java
Length restOfTheWay = distance.subtract(horizon(eyes));
Length height = Length.ZERO;
while (horizon(height).lt(restOfTheWay)) {
    height = height.add(new Length(1, Length.Unit.cm));
}
```

If the turbine is closer than your horizon, the rest of the way is less than zero, and nothing is hidden. Does your loop give 0 then?

</details>

<details>
<summary>The answer</summary>

1. Of the nearest turbine, **15.3 meters** is hidden. Of the farthest one, **84.1 meters**. Did you guess that much?
2. Of the nearest one, you see 210 meters, and of the farthest one 142 meters.
3. 12% of the tower of the nearest turbine is hidden, and **67%** of the farthest one: two thirds!
4. The library gives the same, to 1 centimeter.

</details>

## Step 5: a chart

Draw a [chart](../../drawing_a_chart.md) of the hidden height against the distance, from 0 to 65 kilometers, every half kilometer. Put two flat lines in it, at the height of the tip and the hub. And put the two turbines of step 3 in it as dots.

Where does the line of the hidden height cross the hub and the tip? Do you know those numbers?

<details>
<summary>Hint</summary>

```java
chart.setXAxis("Distance", Length.Unit.km);
chart.setYAxis("Height above the sea", Length.Unit.m);
```

A flat line needs only two points: one at 0 and one at 65 kilometers. A line with only one point is drawn as a dot. So give every turbine its own name. `Horizon.hiddenHeight` is quicker than your loop, for 131 points.

</details>

<details>
<summary>What the chart should look like</summary>

![A red line that starts flat at 0 and then bends up, steeper and steeper, to 286 meters at 65 kilometers. It crosses the green line of the hub at about 45 kilometers, and the blue line of the tip at about 58 kilometers. The dot of the nearest turbine is on the red line at 18.6 kilometers and 15 meters, and the dot of the farthest turbine at 37.4 kilometers and 84 meters](turbine_chart.png)

</details>

<details>
<summary>The answer</summary>

Up to 4.65 kilometers, your horizon, nothing is hidden. Then the hidden part grows, faster and faster. It crosses the hub at **44.7 kilometers** and the tip at **58.3 kilometers**: the two distances of step 2! Behind 58.3 kilometers, the whole turbine is hidden.

</details>

## Step 6: put it on the map

From how far away can people on the coast see the nearest turbine? Your file has a method `showMap` for that, ready for you. It draws [the wind farm](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/resources/corridors/hollandse-kust-zuid.csv), and two circles around the nearest turbine: one for the tip and one for the hub. The radius of each circle is your answer of step 2.

At the end of `main`, there is a line `// showMap(tipDistance, hubDistance);`. Remove the `//`, and give it your two distances of step 2. Then run your program.

You need internet for the map. It works without a Mapbox token, with the free map of OpenStreetMap. If you'd like the map of Mapbox, [this is where you find how to get a token](https://jquanta.dev/docs/jquanta_common.html#mapbox).

Zoom in on the coast. On which beaches do you still see the tip of the nearest turbine? And where do you also see the hub?

<details>
<summary>What the map should look like</summary>

![A map of the west of the Netherlands. The wind farm is drawn as a green outline in the sea, west of The Hague. Around the nearest turbine, there is a large pink circle for the tip, and a smaller blue circle for the hub. You stand on the beach of Scheveningen, inside both circles](turbine_map.png)

</details>

<details>
<summary>The answer</summary>

The pink circle of the tip goes along the coast from past Hoek van Holland in the south all the way up to Egmond aan Zee. Bergen aan Zee is just on the edge: 58.3 kilometers. So on the beaches of Hoek van Holland, Scheveningen, Katwijk, Noordwijk, Zandvoort, IJmuiden, Wijk aan Zee and Egmond aan Zee, you see the tip.

The blue circle of the hub goes up to IJmuiden and Wijk aan Zee, 43 kilometers away. In Egmond aan Zee, 54 kilometers away, you only see the top of the blades.

The circles also go far over the land, up to Amsterdam and Rotterdam. But there, dunes, trees and houses are in the way, and your eyes are not 1.70 meters above the sea. The circles are only right on the beach.

</details>

## How sure is this?

- **From real sources:** the height of the tip, the size of the blades, the number of turbines and how far they are from the coast; the radius of the Earth; the formula for the horizon and how light bends; the place of the pier and the turbines; the height of the Ferris wheel; and the turbines of Hollandse Kust Noord.
- **Our choice:** your eyes at 1.70 meters above the sea, the nearest turbine as the middle of the circles, and the steps of 1 centimeter and half a kilometer. We worked out the height of the hub ourselves, from the tip minus half the circle of the blades, because Vattenfall gives only the tip.
- **Left out:**
  - **Light bends a little in the air.** It follows the round Earth a bit, so you see a bit farther than our formula says. A usual way to take it into account is to make the Earth 7/6 as large: then every horizon is 8% farther. How much it bends changes with the weather. See the extra challenges.
  - **The weather.** On a hazy day you see much less, even with a round Earth. The people of Hollandse Kust Noord say it themselves: whether you see the wind farm from the coast "depends on the circumstances".
  - **Waves and the tide.** The sea goes up and down, and that changes how high your eyes and the turbine are above the water, a little.
  - **The Earth is not a perfect ball.** Around the equator, its radius is 6378 kilometers, and to the poles 6357. We used the average.
  - **Your eyes.** Far away, a blade is very thin. Whether you can really see it is about your eyes, not about the horizon.

## Extra challenges

- **The Ferris wheel.** On the pier, there is a Ferris wheel, SkyView de Pier. At the top, you are **50 meters** above the sea. How far away is your horizon there? How much of the farthest turbine is hidden now?
- **Another wind farm.** North of Hollandse Kust Zuid is the wind farm **Hollandse Kust Noord**, off Egmond aan Zee. Its tips are **225.5 meters** above the sea. The turbine that is nearest to the pier is at latitude 52.64380 and longitude 4.17371. Can you see it from the beach of Scheveningen? And from the top of the Ferris wheel?
- **Bending light.** Use a bigger Earth, 7/6 as large, to take the bending light into account. `Horizon.distance(height, radius)`, `Horizon.farthestVisible(eyes, top, radius)` and `Horizon.hiddenHeight(eyes, distance, radius)` can take another radius. How far away do you see the tip of Hollandse Kust Zuid now? Can you see Hollandse Kust Noord from the beach now? And how much of the farthest turbine is hidden?

<details>
<summary>Some answers</summary>

- **The Ferris wheel:** your horizon is 25.2 kilometers away, more than 5 times as far as on the beach. Of the farthest turbine, only 11.6 meters is hidden now.
- **Another wind farm:** it is 59.0 kilometers away. From the beach, you see the tips up to 58.3 kilometers: just not! 232 meters is hidden, more than the whole turbine. From the top of the Ferris wheel, you see the tips up to 78.8 kilometers. Then 89.4 meters is hidden, and you see the blades and the top of the tower.
- **Bending light:** you see the tip up to 63.0 kilometers, and of Hollandse Kust Noord up to 62.9 kilometers. So with bending light, you can just see Hollandse Kust Noord from the beach, on a very clear day. Of the farthest turbine of Hollandse Kust Zuid, 70.4 meters is hidden instead of 84.1. Bending light makes a big difference far away.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **Hollandse Kust Zuid:** 139 turbines, a tip at 225.8 meters, a rotor of 200 meters, and 18 to 36 kilometers from the coast between Scheveningen and Zandvoort, from Vattenfall: [Windpark Hollandse Kust Zuid](https://www.vattenfall.nl/over-vattenfall/onze-energiebronnen/windenergie/windpark-hollandse-kust-zuid/) (in Dutch). More about the wind farm, ready in 2023: [Hollandse Kust Zuid](https://en.wikipedia.org/wiki/Hollandse_Kust_Zuid_Offshore_Wind_Farm) on Wikipedia.
- **Hollandse Kust Noord:** a tip at 225.5 meters, off Egmond aan Zee, and "Visibility of the wind farm from the coast depends on the circumstances", from the [questions and answers of CrossWind](https://www.crosswindhkn.nl/innovations/faq/), the company of the wind farm.
- **The radius of the Earth:** 6371 kilometers on average, 6378 at the equator and 6357 to the poles, from the [Earth Fact Sheet](https://nssdc.gsfc.nasa.gov/planetary/factsheet/earthfact.html) of NASA. The library uses the same number.
- **The formula, h², and bending light:** [Horizon](https://en.wikipedia.org/wiki/Horizon) on Wikipedia. It gives d = √(2Rh + h²), says that h² can be left out, and explains the bigger Earth of 7/6 for bending light: then the 3.57 of the short formula d = 3.57 × √h (with h in meters and d in kilometers) becomes 3.86.
- **The pier of Scheveningen:** its place, at 52°07′02″ north and 4°16′48″ east, from [Scheveningen Pier](https://en.wikipedia.org/wiki/Scheveningen_Pier) on Wikipedia.
- **The Ferris wheel:** 50 meters above the sea, from [SkyView de Pier](https://skyviewdepier.nl/).
- **The places of the turbines and the towns, the outline of the wind farm, and the map:** © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), downloaded on 23 December 2026.

**Next:** [Why does a thick string sound low?](../15_why_does_a_thick_string_sound_low/why_does_a_thick_string_sound_low.md)
