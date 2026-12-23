# Why does a plane fly a curve?

**On a map, the flight from Amsterdam to Vancouver makes a big curve to the north. Isn't a straight line shorter?**

![On the left, a globe: the shortest way from Amsterdam to Vancouver goes high over Greenland, and the way with one compass course is longer. On the right, the same two ways on a flat map: now the long way looks straight, and the short way looks like a big curve](flight_routes.svg)

- **Level:** 3, from about 17 years old
- **Physics:** the shortest way over a round Earth, compass courses, and why a flat map can't tell the truth
- **Java:** arrows in 3D that you turn, two routes of a thousand pieces, a chart and a real map
- **You get:** an empty file, and the places of two real airports. You design the program yourself

It helps if you have done [Throw a ball around the Earth](../6_throw_a_ball_around_the_earth/throw_a_ball_around_the_earth.md) first, for the arrows, and [Under a power line](../7_under_a_power_line/under_a_power_line.md), for the map.

Amsterdam and Vancouver are almost equally far north. Vancouver is just a bit further south. So on the map, Vancouver is almost straight to the west. But on the screen in the plane, the little plane doesn't go west. It goes up to the north, toward Greenland, and only comes down again over Canada. Is the pilot wasting fuel?

Airlines have flown this way for a long time. In 1955, Canadian Pacific started to fly from Vancouver to Amsterdam over the Arctic, with propeller planes. People called it the *polar route*. In this exercise, you find out why.

Guess first: which way is shorter, the curve or the straight line on the map? And by how much: 10 kilometers, 100, or 1,000?

## The physics: the Earth is not flat

On a globe, take a piece of string and pull it tight between Amsterdam and Vancouver. That is the shortest way. It is part of a *great circle*: a circle around the Earth, with its center at the center of the Earth. The equator is a great circle, and so is every line from pole to pole.

Most maps on the web use the *Mercator projection*, and so does the map in this exercise. It keeps the shape of small things correct, but it stretches everything that is far from the equator. At 60 degrees north, every length looks twice as long as on the equator. On this map, every straight line has one compass course all the way. Such a line is called a *rhumb line*. It is easy to follow, because you never have to turn. But it is not the shortest way.

So the map shows the short way as a curve, and the long way as a straight line. You calculate both, and you see who is right.

You need two kinds of numbers for a place: the *latitude* φ, how far north of the equator it is, and the *longitude* λ, how far east of Greenwich. South and west are negative. These are the airports:

| Airport | Latitude | Longitude |
|---|---|---|
| Amsterdam Schiphol | 52.3000° | 4.7650° |
| Vancouver International | 49.19472° | -123.18250° |

The Earth is a ball with a radius R of 6,371.0088 km.

## Step 1: the shortest way

Work in `exercises/src/main/java/jquanta/physics/exercises/level3/WhyDoesAPlaneFlyACurve.java`.

Make an arrow from the center of the Earth to each airport. Give it a length of 1:

**arrow = (cos φ × cos λ, cos φ × sin λ, sin φ)**

The x-axis points to the equator at Greenwich, the y-axis to the equator at 90° east, and the z-axis to the North Pole.

1. What is the angle at the center of the Earth between the two arrows?
2. How long is the great circle?
3. Check your answer: `GeoPlace` from the map package can measure it as well.

<details>
<summary>Hint: the angle</summary>

For two arrows a and b of length 1, the *dot product* a · b is the cosine of the angle, and the length of the *cross product* a × b is the sine. So:

**angle = atan2(|a × b|, a · b)**

This works better than `Math.acos` when the angle is very small. The length of the great circle is R × angle, with the angle in radians.

</details>

<details>
<summary>Hint: the Java</summary>

The library has a record for a place: `Navigation.Place.of(52.3000, 4.7650)`, with its latitude and longitude as an `Angle`. `angle.si` is the angle in radians.

The arrows have no unit: they are just directions. So a small record of three doubles is fine for them, with the methods `dot`, `cross`, `plus`, `times` and `length`. Keep the doubles inside that record. Everything else is an `Angle` or a `Length`.

For the check: `new GeoPlace(52.3000, 4.7650).distanceTo(new GeoPlace(49.19472, -123.18250))` gives a `Length`. `Length.Unit.km` is a kilometer.

</details>

<details>
<summary>The answer</summary>

1. 69.3°.
2. 7,708 km.
3. `GeoPlace` says 7,708 km as well. It uses the *haversine formula*, a different way to get the same angle. `Navigation.greatCircleDistance` in the library does that too.

</details>

## Step 2: the straight line on the map

On a Mercator map, the distance from the equator is not φ, but:

**ψ = ln tan(45° + φ ÷ 2)**

And the other way around: **φ = 2 × atan(e^ψ) - 90°**. The longitude stays λ. On the map, the straight line goes in equal steps of λ and of ψ.

1. What is the compass course of the straight line? A compass course counts from north, clockwise: north is 0°, east 90°, south 180°, west 270°.
2. Cut the line into 1000 pieces. Each piece is so short that it is almost a great circle. How long is the line?
3. How much longer is it than the great circle, in km and in percent?

<details>
<summary>Hint: the course</summary>

On the map, you go Δλ to the east and Δψ to the north, with both in radians. So **course = atan2(Δλ, Δψ)**. Watch out: atan2 gives -180° to 180°. Add 360° when it is negative.

Take Δλ the short way around the Earth: `Math.IEEEremainder(Δλ, 2 * Math.PI)` gives a number from -π to π. Here it makes no difference, but in the extra challenges, it does.

DJUnits also has `Direction`. But it counts the way mathematicians do: 0 is east, and it turns counterclockwise. A compass does it the other way around. So keep a course as an `Angle`, from 0 to 360°.

</details>

<details>
<summary>Hint: the length</summary>

Make a list of 1001 places: place `i` has ψ = ψ₁ + (i ÷ 1000) × Δψ and λ = λ₁ + (i ÷ 1000) × Δλ. Turn each ψ back into a φ. Then add up the great circles of the 1000 pieces, with your method from step 1.

</details>

<details>
<summary>How do you know that it is right?</summary>

`Navigation.rhumbLineDistance` and `Navigation.rhumbLineCourse` do it with a formula, instead of with pieces.

You can also put your list in a `GeoCorridor`, and ask its `length()`. And here is a trap: try `GeoCorridor.of(amsterdam, vancouver).length()`, with only the two airports. That gives 7,708 km! Between two of its places, a corridor measures the great circle. But on the map, it draws a straight line. So a corridor of two places draws the rhumb line, and tells you the length of the great circle. With 1000 pieces, it is right.

</details>

<details>
<summary>The answer</summary>

1. 267.8°: almost straight to the west.
2. 9,004 km. The library and a `GeoCorridor` of 1000 pieces say the same.
3. 1,296 km longer, or 16.8%. The straight line on the map is the long way!

</details>

## Step 3: the curve, point by point

Now make the great circle as a list of 1001 places, so that you can draw it. Start with the arrow a of Amsterdam, and turn it toward Vancouver.

First you need the *axis* n of the great circle: the arrow at right angles to both airports, n = (a × b) ÷ |a × b|. Then n × a is the direction in which you leave Amsterdam. After you turn an angle t:

**point = a × cos t + (n × a) × sin t**

1. Where is the highest point of the great circle, and after how many kilometers?
2. How far north is each route after 0%, 25%, 50%, 75% and 100% of the way?
3. Draw both routes in a [chart](../../drawing_a_chart.md): the latitude against the distance flown.

<details>
<summary>Hint</summary>

Let t go from 0 to the angle of step 1, in 1000 steps. To turn an arrow back into a place: φ = atan2(z, √(x² + y²)) and λ = atan2(y, x).

In the chart, `Length.Unit.km` on the x-axis and `Angle.Unit.deg` on the y-axis work fine. For the rhumb line, the distance after `i` pieces is (i ÷ 1000) × 9,004 km.

`Navigation.pointOnGreatCircle` gives you a place on the great circle as a check.

</details>

<details>
<summary>The answer</summary>

1. 70.3° north, at 57.8° west, near the west coast of Greenland. You get there after 3,654 km, a bit before halfway.
2. In degrees north:

   | Part of the way | Great circle | Rhumb line |
   |---|---|---|
   | 0% | 52.3 | 52.3 |
   | 25% | 65.1 | 51.5 |
   | 50% | 70.2 | 50.8 |
   | 75% | 62.8 | 50.0 |
   | 100% | 49.2 | 49.2 |

3. This is what the chart should look like:

   ![The great circle goes from 52.3 degrees up to 70.3 degrees and back down to 49.2, and ends after 7,708 km. The rhumb line stays almost flat, from 52.3 to 49.2 degrees, and ends after 9,004 km](flight_chart.png)

The rhumb line slowly goes down, from 52.3° to 49.2°. The great circle climbs 18 degrees first. Still, it gets there 1,296 km earlier.

</details>

## Step 4: a course that keeps turning

On the rhumb line, the course is 267.8° all the way. What about the great circle?

1. What is the compass course when you leave Amsterdam, and when you arrive in Vancouver?
2. What is the course after 25%, 50% and 75% of the way?

<details>
<summary>Hint</summary>

At a point p of the great circle, the plane flies in the direction n × p. On the ground at that point, north and east are these arrows:

**north = (-sin φ × cos λ, -sin φ × sin λ, cos φ)**

**east = (-sin λ, cos λ, 0)**

The course is atan2(direction · east, direction · north).

</details>

<details>
<summary>How do you know that it is right?</summary>

`Navigation.greatCircleStartCourse` and `Navigation.greatCircleEndCourse` use a formula with sines and cosines, and no arrows.

</details>

<details>
<summary>The answer</summary>

1. The plane leaves at 326.6°, to the north-west, and arrives at 211.0°, to the south-south-west.
2. In degrees:

   | Part of the way | Course |
   |---|---|
   | 0% | 326.6 |
   | 25% | 306.8 |
   | 50% | 264.9 |
   | 75% | 227.5 |
   | 100% | 211.0 |

On the great circle, the course changes all the time, by about 116° in total. That is why the line looks curved on the map: on the map, only a line with one course is straight.

</details>

## Step 5: what the long way costs

Take an Airbus A330-300. It flies at Mach 0.82, which is 871 km/h. On a long flight, it uses 6.81 kg of fuel per kilometer. And burning 1 tonne of fuel makes 3.157 tonnes of CO₂.

1. How long does each route take, and how much fuel does it need?
2. What does the straight line on the map cost extra: in time, in fuel and in CO₂?

<details>
<summary>Hint</summary>

`Speed.Unit.km_h` is a kilometer per hour. Fuel per kilometer is a `LinearDensity`: a mass per length. DJUnits only knows it in kg per meter, so make it like this:

```java
LinearDensity fuelPerKm = new Mass(6.81, Mass.Unit.kg)
        .divide(new Length(1, Length.Unit.km))
        .as(LinearDensity.Unit.kg_m);
```

Then `fuelPerKm.multiply(distance)` gives a `Mass`, and `distance.divide(speed)` a `Duration`. `Mass.Unit.t` is a tonne, and `Duration.Unit.min` a minute.

</details>

<details>
<summary>The answer</summary>

1. The great circle takes 8 h 51 min and 52.5 tonnes of fuel. The straight line on the map takes 10 h 20 min and 61.3 tonnes.
2. 1 h 29 min, 8.8 tonnes of fuel and 27.9 tonnes of CO₂. For one flight, in one direction.

</details>

## Step 6: put it on the map

Now draw both routes on a real map, with `SimpleMap`:

```java
SimpleMap map = new SimpleMap("From Amsterdam to Vancouver");
map.addCorridor("Great circle", greatCircle);
map.addCorridor("Straight line on the map", rhumbLine);
map.addPlace("Amsterdam", new GeoPlace(52.3000, 4.7650));
map.addInfo("Great circle", "7,708 km");
map.show();
```

Here, `greatCircle` and `rhumbLine` are a `GeoCorridor` of your 1001 places. Add Vancouver and the highest point as places, and put the numbers of steps 2, 4 and 5 in the info panel.

You need internet for the map. It works without a token: then you get the maps of OpenStreetMap. If you want other maps, you find out how to get a token [here](https://github.com/jquanta/jquanta-common#maps).

Now look at the map. Which route looks longer? And why does the map lie?

<details>
<summary>What the map should look like</summary>

![A map of the North Atlantic. The great circle goes from Amsterdam up over Greenland, and comes down over Canada to Vancouver. The straight line on the map goes almost straight west, far south of Greenland, and through the south of Canada](flight_map.png)

On the map, the curve looks much longer than the straight line. That is because the map stretches everything in the north. At the highest point, 70.3° north, every kilometer looks 2.97 times as long as on the equator. At 50° north, near the straight line, it is 1.56 times. The curve spends most of its time in the north, where the map makes everything look bigger.

</details>

## How sure is this?

- **From real sources:** the places of the airports, the radius of the Earth, the speed of the Airbus A330, its fuel per kilometer, and the CO₂ from one tonne of fuel.
- **Our choice:** an Airbus A330-300. In December 2026, KLM flies this route with the A330-200 and the A330-300. The fuel of 6.81 kg per km is for a flight of 10,275 km, with 274 seats. That is a longer flight than ours. We use it for both routes.
- **Our choice:** cruising speed all the way, from start to landing, and 1000 pieces for each route.
- **Left out:** the wind. High up, the *jet stream* blows from west to east. Airlines try to fly with the jet stream, because that saves time and fuel. So a real flight is often not exactly a great circle, and the way back can take a different time.
- **Left out:** climbing, landing, waiting in the air, and the routes and countries that a plane may not fly over. ICAO, the organization of the United Nations for flying, adds 125 km to the great circle for flights longer than 5,500 km, for things like that.
- **Left out:** the Earth is not a perfect ball. It is a bit flat at the poles. A distance on a ball can be up to 0.5% off.

## Extra challenges

- **The way back.** Calculate the great circle from Vancouver to Amsterdam. Are the courses just the courses of step 4, turned around?
- **Across the date line.** Calculate both routes from Vancouver to Tokyo Haneda (35.55333° north, 139.78111° east). How far north does the great circle go now? Put both routes on the map. They cross the line of 180°, where the longitude jumps from 180° to -180°. What happens to your Δλ, and to the map?
- **Straight south.** Calculate both routes from Amsterdam to the equator, straight south (0°, 4.7650°). Explain the answer.
- **Greenland.** On the map, Greenland looks as large as Africa. Use the stretch of the map at 70.3° north to explain why. How many times larger does an area look there, than on the equator?

<details>
<summary>Some answers</summary>

- Also 7,708 km. You leave Vancouver at 31.0° and arrive in Amsterdam at 146.6°. That is the course of step 4 *at the other end*, turned around: 211.0° - 180° = 31.0°, and 326.6° - 180° = 146.6°.
- The great circle is 7,559 km, and the rhumb line 8,065 km. The great circle leaves Vancouver at 299.4°, and goes up to 55.3° north, near Alaska. Without the short way, Δλ would be 263.0° to the east. With `Math.IEEEremainder`, it is -97.0°: 97 degrees to the west, across the date line. The map draws both corridors fine across that line. But in this version of `SimpleMap`, the map starts at the wrong place, zoomed out, if you also add the airports as places. Then drag the map, or leave the places out.
- Both are 5,816 km. A line from pole to pole is a great circle, and it also has one course: 180°. So here, both routes are the same.
- The map stretches every length 2.97 times, in every direction. So an area looks 2.97 × 2.97 = 8.8 times larger than on the equator. Africa is about 14 times larger than Greenland, but most of it is close to the equator, and Greenland is far in the north.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The airports:** [Amsterdam Airport Schiphol](https://en.wikipedia.org/wiki/Amsterdam_Airport_Schiphol) (52°18′00″N, 4°45′54″E), [Vancouver International Airport](https://en.wikipedia.org/wiki/Vancouver_International_Airport) (49°11′41″N, 123°10′57″W, with KLM to Amsterdam) and [Haneda Airport](https://en.wikipedia.org/wiki/Haneda_Airport) (35°33′12″N, 139°46′52″E) on Wikipedia.
- **The polar route of 1955:** [Polar route](https://en.wikipedia.org/wiki/Polar_route) on Wikipedia.
- **The radius of the Earth:** the mean radius of 6,371.0088 km of the IUGG, from [Earth radius](https://en.wikipedia.org/wiki/Earth_radius) on Wikipedia. The maps use the same one.
- **The formulas:** [Great-circle navigation](https://en.wikipedia.org/wiki/Great-circle_navigation), [Haversine formula](https://en.wikipedia.org/wiki/Haversine_formula) (also for the 0.5%) and [Rhumb line](https://en.wikipedia.org/wiki/Rhumb_line) on Wikipedia, and [Calculate distance, bearing and more between latitude/longitude points](https://www.movable-type.co.uk/scripts/latlong.html) by Chris Veness, Movable Type Scripts.
- **The Mercator map:** [Mercator projection](https://en.wikipedia.org/wiki/Mercator_projection) on Wikipedia, for the stretch, the straight rhumb lines, and Greenland and Africa, and [Web Mercator projection](https://en.wikipedia.org/wiki/Web_Mercator_projection) for the maps on the web.
- **The Airbus A330-300:** Mach 0.82 from [Airbus A330](https://en.wikipedia.org/wiki/Airbus_A330) on Wikipedia. The 6.81 kg per km on a flight of 5,548 nautical miles (10,275 km) is in the table of long flights in [Fuel economy in aircraft](https://en.wikipedia.org/wiki/Fuel_economy_in_aircraft) on Wikipedia, from Aircraft Commerce (December 2018).
- **CO₂ and the 125 km:** [ICAO Carbon Emissions Calculator Methodology](https://www.icao.int/sites/default/files/sp-files/environmental-protection/CarbonOffset/Documents/ICAO%20MethodologyV3.pdf), version 3, 2010.
- **The wind:** [Jet stream](https://en.wikipedia.org/wiki/Jet_stream) on Wikipedia.
- **The map:** © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), downloaded on 23 December 2026.

**This was the last exercise.** Now it is your turn: what do *you* want to know? Look through [the library](https://github.com/jquanta/jquanta-physics#what-is-in-the-library), and make up your own question.
