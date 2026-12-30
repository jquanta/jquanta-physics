# Where was the earthquake?

**Three seismometers felt the same earthquake, a few seconds apart. With those seconds, you find where it was.**

![Three seismometers on the ground feel the waves of an earthquake deep below. A P wave comes first, an S wave later. Where was the earthquake?](where_was_the_earthquake.svg)

On 13 April 1992, at 3:20 at night, people in the south of the Netherlands woke up because their beds were shaking. Many houses were damaged, and two old churches in the town of Roermond very badly. It was the strongest earthquake that was ever measured in the Netherlands: 5.8 on the Richter scale. People felt it in Germany, Belgium, France, Switzerland and even in England.

Nobody saw where it started. It was 19 kilometers deep under the ground. But seismometers in three countries wrote down when its waves arrived, to a hundredth of a second. Those times are real, and they are enough to find the earthquake yourself.

- **Level:** 2, from about 15 years old
- **Physics:** P waves and S waves, speed and distance, and how a small mistake moves your answer
- **Java:** your own `record` with a method, a list, a search over a grid of places, a chart, and a real map
- **You get:** an empty file

**Guess first:** in Bensberg, near Cologne in Germany, the second wave came 10.6 seconds after the first one. How far away was the earthquake: about 10 km, 90 km or 400 km?

## The physics: two waves in a race

In an earthquake, two huge blocks of rock suddenly slip along a crack in the ground, a *fault*. That sends waves through the rock, in all directions. The place deep down where it starts is the *focus*. The place on the ground right above it is the *epicenter*.

There are two kinds of waves:

- The **P wave** (P for *primary*, the first) pushes and pulls the rock, like sound does in air. It is the fastest.
- The **S wave** (S for *secondary*, the second) shakes the rock sideways. It is slower.

Both waves start at the same moment, but the P wave wins the race. The farther away you are, the more it wins. So the time between the two waves, the *S-minus-P time*, tells you how far away the earthquake is. You don't even need to know when the earthquake started.

A wave that goes a distance d with speed v needs a time d ÷ v. So the S-minus-P time is:

**Δt = d ÷ v<sub>S</sub> − d ÷ v<sub>P</sub>**

Turn it around, and you get the distance:

**d = Δt × v<sub>P</sub> × v<sub>S</sub> ÷ (v<sub>P</sub> − v<sub>S</sub>)**

For this earthquake, the Royal Observatory of Belgium found that the P waves went 6.6 km/s on average, and the S waves 3.7 km/s.

One distance is not enough: the earthquake can be anywhere on a circle around the station. Two circles meet in two places. With three circles, there is only one place where they all meet. That is how the U.S. Geological Survey explains it too.

## The measurements

The Royal Observatory of Belgium put the times of 44 stations on its website. These are three of them, in three countries. The times are on 13 April 1992, in UTC. That night, the clocks in Belgium and the Netherlands were two hours ahead of UTC, so 01:20 UTC was 3:20 at night.

| Station | Country | Where | P wave arrived | S wave arrived |
|---|---|---|---|---|
| Bensberg | Germany | 50.964° N, 7.176° E | 01:20:18.21 | 01:20:28.81 |
| Lessines | Belgium | 50.711° N, 3.843° E | 01:20:26.72 | 01:20:45.69 |
| Wibrin | Belgium | 50.163° N, 5.724° E | 01:20:21.63 | 01:20:34.45 |

All three times start with 01:20, so you only need the seconds. A place on the Earth is `new GeoPlace(50.964, 7.176)`: first how far north, then how far east.

## Step 1: how far was Bensberg?

Calculate the S-minus-P time of Bensberg, and from that the distance to the earthquake. How many kilometers is one second between the waves?

Work in `exercises/src/main/java/jquanta/physics/exercises/level2/WhereWasTheEarthquake.java`.

<details>
<summary>Hint</summary>

A speed in kilometers per second is `new Speed(6.6, Speed.Unit.km_s)`, and a time is `new Duration(18.21, Duration.Unit.s)`. `sWave.subtract(pWave)` gives the time between them.

You don't have to type the formula: `Earthquake.distance(sMinusP, pWave, sWave)` knows it. Print the answer with `distance.getInUnit(Length.Unit.km)`.

</details>

<details>
<summary>The answer</summary>

The S-minus-P time is 28.81 − 18.21 = **10.60 s**. That makes the earthquake **89.3 km** away from Bensberg.

Every second between the waves is **8.4 km**. That is an easy rule: count the seconds, and multiply by 8. So the guess was 90 km.

</details>

## Step 2: three stations, three distances

Make a `record` for a station, with its name, its place and the two times. Give it a method for the S-minus-P time. Put the three stations in a list, and calculate the distance for each of them.

<details>
<summary>Hint</summary>

```java
record Station(String name, GeoPlace place,
        Duration pWave, Duration sWave) {

    Duration sMinusP() {
        return sWave.subtract(pWave);
    }
}
```

</details>

<details>
<summary>The answer</summary>

| Station | S-minus-P time | Distance |
|---|---|---|
| Bensberg | 10.60 s | 89.3 km |
| Lessines | 18.97 s | 159.7 km |
| Wibrin | 12.82 s | 108.0 km |

</details>

## Step 3: three circles on the map

Draw a circle around each station, as large as its distance. `SimpleMap` can do that. It draws a zone around a route, and if the route is one place twice, the zone is a circle:

```java
SimpleMap map = new SimpleMap("Where was the earthquake?");
map.addBuffer("Bensberg", GeoCorridor.of(place, place), distance);
map.addPlace("Bensberg", place);
map.addInfo("Bensberg", "89 km");
map.show();
```

Add the three circles first, and then the three stations. Where do the edges of the circles meet?

You need internet for the map. Without anything else, it shows OpenStreetMap. If you want, you can use Mapbox instead, with a token of your own: the [page about JQuanta Common](https://jquanta.dev/docs/jquanta_common.html#mapbox) tells you how. You don't need it.

<details>
<summary>What the map should look like</summary>

![A map of Belgium, the south of the Netherlands and the west of Germany. A large blue circle around Lessines, a green circle around Wibrin and a red circle around Bensberg. Their edges almost meet in one point, near Roermond](earthquake_map.png)

This map also has the best place of step 4 on it.

</details>

<details>
<summary>The answer</summary>

The three edges almost meet in one point: near the town of Roermond, in the Netherlands, close to the border with Germany. They don't meet *exactly*. Each circle is a few kilometers too large or too small. In step 4, you find the place that fits best.

</details>

## Step 4: search for the best place

For any place, you can calculate how much it *misses* a circle: its distance to the station, minus the radius of the circle. Less than 0 means that the place is inside the circle, and more than 0 outside it. On the edge, the miss is 0.

Square the three misses and add them up. That tells you how badly a place fits. The best place has the smallest sum.

Now let your program try many places. Go from 50.5° to 51.5° north, and from 5.0° to 7.0° east, in steps of 0.01°. Which place fits best? How much does it miss each circle? And how far is it from the epicenter that the Royal Observatory of Belgium found with all its 44 stations, at 51.148° N, 5.937° E?

<details>
<summary>Hint: the grid</summary>

Use two loops, one inside the other, and count with whole numbers:

```java
for (int row = 0; row <= 100; row++) {
    for (int column = 0; column <= 200; column++) {
        GeoPlace place = new GeoPlace(
                50.5 + row * 0.01, 5.0 + column * 0.01);
        ...
    }
}
```

If you add 0.01 to a `double` again and again, it gets a tiny bit off each time, and you might miss the last row.

</details>

<details>
<summary>Hint: the misses</summary>

`place.distanceTo(station.place())` is the distance over the Earth, as a `Length`. Subtract the radius, and you have the miss. A `Length` times a `Length` is an `Area`, so the sum of the squares is an `Area` too. Start with `Area.ZERO`, and compare two of them with `lt`, "less than".

Why squares? Then a place that misses one circle by 10 km is worse than a place that misses all three by 3 km. And a miss inside the circle counts as much as a miss outside.

</details>

<details>
<summary>The answer</summary>

Your program tries 101 × 201 = 20,301 places. The best place is **51.14° N, 5.97° E**. It is:

- 2.7 km inside the circle of Bensberg,
- 3.2 km inside the circle of Lessines,
- 2.1 km outside the circle of Wibrin.

It is only **2.5 km** from the epicenter that the observatory found with 44 stations. The observatory says that the epicenter was 6 km south-west of Roermond. You found it with three stations and a formula of one line.

</details>

## Step 5: the chart

Now that you know where the epicenter was, you can check the formula. Draw a chart with [`SimpleChart`](../../drawing_a_chart.md): the distance against the S-minus-P time. First draw a line with your formula, for every S-minus-P time from 0 to 20 seconds. Then add a dot for each station: its S-minus-P time, and its real distance to the epicenter of the observatory, at 51.148° N, 5.937° E. Are the dots on the line?

<details>
<summary>Hint: dots and a line</summary>

Points with the same name are connected to a line. A name with only one point becomes a dot. So give every station its own name.

The x-axis is a `Duration`, in `Duration.Unit.s`, and the y-axis is a `Length`, in `Length.Unit.km`. Take a point every 0.1 second.

</details>

<details>
<summary>What the chart should look like</summary>

![A straight line from 0 km at 0 seconds to almost 170 km at 20 seconds. Bensberg is a dot on the line, Wibrin a little above it, and Lessines a little below it](earthquake_chart.png)

</details>

<details>
<summary>The answer</summary>

The line is straight: twice as many seconds is twice as far.

| Station | Real distance | From your formula |
|---|---|---|
| Bensberg | 89.0 km | 89.3 km |
| Lessines | 154.6 km | 159.7 km |
| Wibrin | 110.6 km | 108.0 km |

Bensberg is right on the line. Wibrin is 2.6 km farther than the formula says, and Lessines 5.1 km closer. The speeds of 6.6 and 3.7 km/s are averages. The real waves go through many kinds of rock, and some are faster than others. Lessines is the farthest away, so there, a small difference in speed adds up to the most kilometers.

</details>

## Step 6: half a second

The S wave doesn't start with a clear click. Often it starts in the middle of the shaking of the P wave, so it is hard to see exactly when it begins. Say that you read it half a second too late. How much larger does the circle get?

Then move the S wave of one station half a second later, and search for the best place again. How far does it move? Do it for each station.

<details>
<summary>Hint</summary>

Give your record a method that makes a new station with a later S wave: `new Station(name, place, pWave, sWave.add(extra))`. A record can't change, so you make a new one.

</details>

<details>
<summary>The answer</summary>

Half a second is **4.2 km** more. And the best place moves:

| S wave half a second later at | Best place | Moves |
|---|---|---|
| Bensberg | 51.15° N, 5.94° E | 2.4 km |
| Lessines | 51.14° N, 6.00° E | 2.1 km |
| Wibrin | 51.17° N, 5.97° E | 3.3 km |

So half a second at one station moves your answer by 2 to 3 km. That is about as far as your best place is from the epicenter of the observatory. The observatory says that its own S times differ by about 1 second, on average, from what its best answer predicts. That is why it uses as many stations as it can get.

</details>

## How sure is this?

- **From real sources:** the times when the waves arrived, the places of the stations, the speeds of 6.6 and 3.7 km/s, the epicenter, the depth and the other numbers of the earthquake, all from the Royal Observatory of Belgium. The speeds of IASP91 and the story of the earthquake.
- **These times are real.** They were measured on the night of the earthquake. They were not calculated back from the answer. That is why your circles don't meet exactly.
- **Our choice:** the three stations (the observatory has 44), the grid from 50.5° to 51.5° north and from 5.0° to 7.0° east, the steps of 0.01°, the sum of the squared misses as a score, and the half second of step 6.
- **Not everybody agrees on the depth:** the observatory says 19 km, the KNMI says 15 km on one page and 17 km on another. The depth is the hardest part to measure, because all the stations are on the ground above it.
- **Left out:** the depth of the focus (that is an extra challenge). One average speed for all rocks, while the real waves go faster in some and slower in others. And the Earth is not perfectly round: `GeoPlace` treats it as a ball, and can be up to half a percent off. The observatory calculates on a slightly flattened Earth, so it says that Bensberg is 89.3 km from the epicenter, where you get 89.0 km.

## Extra challenges

- **19 kilometers deep.** Your formula gives the distance from the station to the focus, 19 km under the ground, straight through the rock. With Pythagoras, calculate the distance over the ground to the epicenter instead, and search again. Does the answer get better?
- **Another Earth.** Seismologists also use a model of the whole Earth, IASP91. In its upper crust, from 0 to 20 km deep, the P waves go 5.80 km/s and the S waves 3.36 km/s. How many kilometers is one second now? And where does the best place end up?
- **A fourth station.** In Bochum, in Germany, at 51.4455° N, 7.2643° E, the P wave arrived at 01:20:19.02 and the S wave at 01:20:31.83. Add it to your list. Does the best place get closer to the epicenter of the observatory?

<details>
<summary>Some answers</summary>

- **19 kilometers deep:** over the ground, the circles get a bit smaller: Bensberg 87.2 km, Lessines 158.6 km, Wibrin 106.3 km. The best place is 51.11° N, 5.98° E, now 5.2 km from the epicenter. It doesn't get better! The depth makes the circles only 1 to 2 km smaller, and that is less than what half a second of reading does. The depth is lost in the mistakes.
- **Another Earth:** one second is 8.0 km. The circles get 5% smaller, and the best place is 51.07° N, 5.95° E: 8.7 km from the epicenter. The average speeds of the observatory were found for this earthquake, in this part of the world. A model of the whole Earth doesn't know these rocks so well.
- **A fourth station:** Bochum has an S-minus-P time of 12.81 s, so its circle is 107.9 km. With four stations, the best place is 51.12° N, 5.92° E, 3.3 km from the epicenter. That is a little worse, not better. Bochum is really about 98 km from the epicenter, so its circle is 10 km too large. Maybe the waves were slower on the way to Bochum, or its S wave was hard to read. More stations only help if you have many, so that the mistakes cancel out.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The times, the stations, the speeds, the epicenter and the depth:** [the earthquake of Roermond](https://seismologie.be/en/seismology/earthquakes-in-belgium/xq187gr23) on the website of the Royal Observatory of Belgium. It also says that the earthquake was 6 km south-west of Roermond, and that its S times differ by about 1 second from its best answer.
- **The places of the stations,** checked: the [station registry](http://www.isc.ac.uk/registries/) of the International Seismological Centre, for Bensberg and Bochum.
- **The story:** [The earthquake of Roermond of 1992](https://www.knmi.nl/kennis-en-datacentrum/uitleg/aardbeving-roermond-1992) and [Roermond, 13 April 1992](https://www.knmi.nl/over-het-knmi/nieuws/roermond-13-april-1992-de-zwaarste-aardbeving-in-nederland-ooit) of the KNMI, the Dutch weather and earthquake service (both in Dutch), and [1992 Roermond earthquake](https://en.wikipedia.org/wiki/1992_Roermond_earthquake) on Wikipedia.
- **P waves, S waves and three circles:** [The Science of Earthquakes](https://www.usgs.gov/natural-hazards/earthquake-hazards/science/science-earthquakes) of the U.S. Geological Survey, and [Seismic wave](https://en.wikipedia.org/wiki/Seismic_wave) on Wikipedia.
- **IASP91:** B. L. N. Kennett and E. R. Engdahl, [Traveltimes for global earthquake location and phase identification](https://doi.org/10.1111/j.1365-246X.1991.tb06724.x), Geophysical Journal International 105 (1991). The speeds are in [the model file](https://seis.sc.edu/webtaup/doc/_static/StdModels/iasp91.tvel) of the program TauP.
- **The map:** © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), downloaded on 23 December 2026.

**Next:** [Why does a fidget spinner stop?](../16_why_does_a_fidget_spinner_stop/why_does_a_fidget_spinner_stop.md)
