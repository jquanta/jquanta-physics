# Catch a rocket with chopsticks

**A rocket booster as high as a 20-floor building falls from the edge of space, at four times the speed of sound. It has no legs. Can you stop it exactly between the two arms of a tower?**

![At sunrise, a silver booster of 71 meters high comes down on its flame, between the two arms of a launch tower. A dashed line shows its way back from 96 km high](booster.svg)

On 13 October 2024, SpaceX launched the fifth test flight of Starship, from Starbase in Texas. After 2 minutes and 40 seconds, the *booster*, the lower half of the rocket, had done its work. It let go of the ship on top, flipped around, and fired 13 engines to fly back to where it came from.

Four minutes later, it hung in the arms of its own launch tower. People call the tower *Mechazilla*, and its arms the *chopsticks*. Nobody had ever caught a rocket like that before. Legs strong enough for this booster would be heavy, and it would have to carry them on every flight. So SpaceX left the legs on the ground: they are the tower.

Now you fly it. You begin at the highest point, 96 km up, and you have the numbers of the real flight to compare with.

- **Level:** 3, from about 17 years old
- **Physics:** air drag from space to the ground, the speed of sound, thrust and weight, and the force of a catch
- **Java:** records, interfaces, an autopilot, reading a file with real measurements, and an animation that you can zoom into
- **You get:** an empty file, the numbers of the real flight, and pictures of the booster and the tower. You design the program yourself

**Guess first:** the engines must start at exactly the right moment. Too early, and the fuel runs out. Too late, and you crash. How many seconds do you have to press the button: about 2, 15 or 60?

It helps if you have done [Land on the Moon](../1_land_on_the_moon/land_on_the_moon.md) first. This is the same idea, but with air, and with a lot more rocket.

## Your booster

| | |
|---|---|
| Time at the start | 235 seconds after liftoff |
| Height at the start, the highest point | 96 km |
| Speed at the start | 1,853 km/h sideways, and nothing up or down |
| Length and diameter | 71 m and 9 m |
| Mass without fuel | 200,000 kg (a good guess) |
| Fuel for the landing | 50,000 kg (a good guess) |
| Force of one engine at full power | 2,256,000 N |
| Lowest power of an engine | 40% (a good guess) |
| Speed of the gas that comes out | 3,200 m/s (a good guess) |
| Engines that you can use | 13, or 3, or 1 |
| Height of the bottom, when it hangs in the arms | 37.5 m (a good guess) |
| Fastest safe catch | 3 m/s (our choice) |

SpaceX doesn't tell everything. [Below](#how-sure-is-this), you read which numbers are real.

The real flight is in the file `flight-5-booster.csv`, in the folder `exercises/src/main/resources/booster-catch`. It has one line for every second: the seconds since liftoff, the speed in km/h, and the height in whole kilometers.

## The physics: three forces

**Gravity** pulls the booster down. **The air** pushes against its speed, and so do **the engines**, because the booster flies with its engines in front.

The force of the air is:

**drag = ½ × density of the air × speed² × area × drag coefficient**

The area is that of a circle of 9 meters wide. In the library, that is `Fluids.drag`. The density of the air is the interesting part, because it changes a lot on the way down. `Atmosphere.density` knows it for every height.

An engine that pushes harder, burns more fuel:

**fuel per second = force ÷ speed of the gas**

## Step 1: fall without air

Write a simulation of the booster with its engines off. Leave out the air for now. How fast does it go when it reaches the tower, at 37.5 meters?

The booster moves in two directions: sideways and up. So you need two distances and two speeds.

<details>
<summary>Hint</summary>

```java
record Booster(Duration time, Length distance, Length height,
               Speed sideways, Speed up, Mass fuel) {

    Booster next() {
        // Return a new Booster, 0.01 seconds later
    }
}
```

Without air, only `up` changes. `Math.hypot` gives you the total speed.

</details>

<details>
<summary>The answer</summary>

At 5,276 km/h, 374.9 seconds after liftoff. The formula of [Land on the Moon](../1_land_on_the_moon/land_on_the_moon.md) gives the same: speed² = speed at the start² + 2 × gravity × height.

</details>

## Step 2: add the air

Now add the drag. The force pushes against the speed, so you split it: a part sideways, and a part up. If the booster falls much faster than it goes sideways, the largest part pushes up.

But what is the drag coefficient of a booster? Nobody tells you. So you measure it: try 0.5, 1.0, 1.5 and 2.0, and compare with the real flight. It was fastest at 26 km high, with 4,395 km/h. And 390 seconds after liftoff, just before the engines started, it was about 2 km high, and flew at 1,292 km/h. Which number fits best?

<details>
<summary>Hint for the two parts</summary>

```java
double partUp = up.divide(speed()).si;
```

If the booster falls straight down, this is -1. The drag is then `-partUp` times the whole force: straight up.

</details>

<details>
<summary>The answer</summary>

| Drag coefficient | Fastest | At this height | Speed at 2 km |
|---|---|---|---|
| 0.5 | 4,599 km/h | 20.1 km | 3,151 km/h |
| 1.0 | 4,483 km/h | 24.2 km | 1,977 km/h |
| **1.5** | **4,413 km/h** | **26.6 km** | **1,322 km/h** |
| 2.0 | 4,362 km/h | 28.3 km | 963 km/h |
| *The real flight* | *4,395 km/h* | *26 km* | *1,292 km/h* |

About 1.5. That is a lot: a ball has about 0.5. The booster falls with its flat side full of engines in front, it has four *grid fins* that stick out, and air resists more when you go faster than sound. Perhaps there is something else as well: a real booster can fly a bit tilted, and then the air also pushes against its long side.

You have just found out something that SpaceX never told you, from the numbers on a screen. But be careful: a heavier booster falls through the air more easily. If it weighs more than we guessed, its drag coefficient must be higher too.

</details>

## Step 3: the free brake

Without air, you arrive at 5,276 km/h. With air, it is only about 1,300. So the air does most of the braking, and it costs no fuel at all!

**Guess first:** does the air push the hardest where the booster is fastest?

Let your program find out:

1. How many times faster than sound does the booster go? Use `Atmosphere.machNumber`.
2. Where does the air push the hardest, and how hard? Compare the force with the weight of the booster.
3. If the engines stay off, where does it become slower than sound?

<details>
<summary>The answer</summary>

1. 4.1 times.
2. At 10.9 km, about as high as an airliner flies. The booster has already slowed down to 3,196 km/h there. But the air is much thicker than at 26 km, and that matters more. The air pushes with 14 million newtons, 5.7 times the weight of the booster.
3. Only at about 1,280 meters. So when the engines start, it is still a little faster than sound. People near the tower hear a loud sonic boom.

</details>

## Step 4: can it hang still?

At the end, the booster weighs about 213,000 kg. Divide the force of the engines by the weight. Do that for 1, 3 and 13 engines, at 40% and at 100%.

With exactly 1, a rocket hangs still. With more than 1, it brakes. Which engines would you use, and when?

<details>
<summary>The answer</summary>

| Engines | At 40% | At 100% |
|---|---|---|
| 1 | 0.43 | 1.08 |
| 3 | 1.30 | 3.24 |
| 13 | 5.62 | 14.04 |

With 13 engines, you stop in seconds, but it is far too much for a careful landing. With 3 engines, even the lowest power is more than the weight. So the booster **can't hang still** on three engines: if it stops too early, it goes up again! Only one engine could do it, and then there is almost nothing left for braking.

So the speed must become zero at exactly the right height. Rocket builders call this a *hoverslam*.

</details>

## Step 5: the landing

Now write the autopilot. Do it like SpaceX: start 13 engines, and when most of the speed is gone, go on with 3.

- Start the 13 engines at 1,800 meters, at 40%.
- Go on with 3 engines at 240 km/h. That is what the real booster did.
- With 3 engines, follow a speed that belongs to your height, as in Land on the Moon: **speed = √(2 × acceleration × height above the catch) + a little bit**.

Does your booster arrive slower than 3 m/s, with fuel left? And how far away from the tower did it have to begin?

<details>
<summary>Hint</summary>

An `interface` lets you exchange pilots:

```java
record Burn(int engines, double throttle) { }

interface Pilot {
    Burn burn(Booster booster);
}
```

The pilot must remember that it already switched to 3 engines. The easiest way is to keep the last `Burn` in your `Booster`.

For the 3 engines, we use an acceleration of 3.5 m/s², and 2 m/s extra.

</details>

<details>
<summary>The answer</summary>

| | Time after liftoff | Height | Speed | Fuel left |
|---|---|---|---|---|
| 13 engines on | 386 s | 1,800 m | 1,287 km/h | 50.0 tons |
| On with 3 engines | 392 s | 640 m | 240 km/h | 28.5 tons |
| In the arms | 408 s | 37.5 m | 10 km/h | 13.4 tons |

The engines burn for 22 seconds. In the real flight, that was about 24 seconds. In our simulation, the highest point is 71 km to the east of the tower, above the sea.

</details>

## Step 6: how much can go wrong?

You started the engines at 1,800 meters. Is that the only height that works? Let your program try every height from 500 to 3,000 meters, in steps of 10 meters. When is the catch safe? What goes wrong below that, and what goes wrong above it?

How many seconds do you have to press the button?

<details>
<summary>Hint</summary>

Every flight is the same until the engines start. So let the booster fall to 4 km once, and begin all your flights there. That saves a lot of time.

</details>

<details>
<summary>The answer</summary>

Between 1,150 and 1,970 meters. That is a window of 820 meters, and the booster falls through it in about **2.5 seconds**, after a flight of almost seven minutes.

Below it, the engines start too late, and the booster hits the arms too fast. Above it, it brakes too early. Then it comes down slowly, and all that time the engines burn fuel only to carry it. The tank is empty before it arrives.

</details>

## Step 7: in the arms

The booster comes in at about 2.7 m/s, slower than you run. But it is still 213 tons.

1. How much *momentum* (mass × speed) must the arms take away?
2. Say that the arms give way over 1 meter, like a spring. How hard do they push? Don't forget that they also have to carry the booster.
3. And if they give way only 10 centimeters?

<details>
<summary>Hint</summary>

To stop over a distance, you need an acceleration of **speed² ÷ (2 × distance)**. The arms also have to beat gravity, so:

**force = mass × (acceleration + gravity)**

</details>

<details>
<summary>The answer</summary>

1. About 565,000 kg·m/s. A car of 1,500 kg would have to drive 1,360 km/h for that.
2. About 2.8 million newtons. Only 2.1 million is the weight of the booster itself, so the catch adds just a third.
3. About 9.6 million newtons, more than four times the weight. So for a soft catch, a bit of bending helps a lot.

</details>

## Step 8: compare with the real flight

Read the file of the real flight, and put both speeds in one [chart](../../drawing_a_chart.md): yours, and that of SpaceX. You didn't use the file for your simulation, only two numbers of it. Do the lines agree?

<details>
<summary>Hint for the file</summary>

```java
InputStream file = CatchARocketWithChopsticks.class
        .getResourceAsStream("/booster-catch/flight-5-booster.csv");
BufferedReader lines = new BufferedReader(
        new InputStreamReader(file, StandardCharsets.UTF_8));
```

Then `lines.lines()` gives you all lines. Skip the ones that begin with `#`, and split the others at the comma and the space.

</details>

<details>
<summary>What the chart should look like</summary>

![The speed of the real booster and of ours. Both rise to about 1,220 meters per second, then drop steeply in the air, drop even more steeply when 13 engines burn, and end with a slow piece on 3 engines](booster_chart.png)

You can see the whole flight in it: falling in space, the air that begins to brake, the 13 engines, and the slow last part with 3 engines. Our booster is a few seconds early, because small differences add up over almost three minutes. The first extra challenge finds one of them.

</details>

## Step 9: watch the catch

Now let it fly, with [`SimpleAnimation`](../../making_an_animation.md). Make one animation of the whole flight, 5 times as fast, and one of only the last 400 meters, at real speed.

The pictures are in the same folder as the file: `booster.png`, `booster-13-engines.png`, `booster-3-engines.png`, `tower-open.png` and `tower-closed.png`. The pictures of the booster are 15.4 meters wide, and the lowest 42 meters are room for the flame. The pictures of the tower are 66 meters wide, with the place of the catch exactly in the middle.

Call `showSky()` to fly from the black of space into the blue sky, and `allowZoom()` to zoom with your mouse wheel and to drag the picture. Zoom in on the tower while the booster comes down!

<details>
<summary>Hint for the pictures</summary>

```java
BufferedImage picture = ImageIO.read(CatchARocketWithChopsticks.class
        .getResourceAsStream("/booster-catch/booster.png"));
animation.setPicture("Booster", from, picture,
        new Length(15.4, Length.Unit.m), new Length(42, Length.Unit.m));
```

`from` is the time at which this picture begins. You can call `setPicture` again for a later time, with another picture. Add the tower last: then its arms are in front of the booster.

</details>

<details>
<summary>What the animation should look like</summary>

![The booster falls along a curve through a black sky with stars. Far below, the sky is blue, and the tower stands on the ground](booster_from_space.png)

From 96 km high. The booster and the tower are drawn much larger than they are, or you would not see them.

![Zoomed in: the booster falls through a blue sky with a long flame, 1,200 meters above the ground](booster_landing_burn.png)

The same animation, 40 times larger, while 13 engines burn.

![The booster hangs between the arms of the tower, above the launch mount, with a small flame](booster_catch.png)

And the catch. The booster comes in, the arms are closed, and the engines can stop.

</details>

## How sure is this?

- **From real sources:** the size of the booster, the force of its engines, the 13 and 3 engines, and the height of the tower. The speed and height of the real flight were on the screen of SpaceX's webcast, and somebody let a computer read them. The height was in whole kilometers.
- **Good guesses:** SpaceX doesn't publish how heavy this booster is without fuel, how much fuel it keeps for the landing, how low its engines can go, and how high exactly it hangs. Without fuel, we found everything from 160 to 275 tons, and we chose 200. With other numbers, the drag coefficient of step 2 and the window of step 6 change as well.
- **Our choice:** an arm that gives way 1 meter, and a safe speed of 3 m/s. The webcast showed 9 km/h (2.5 m/s) around the catch.
- **Left out:** a drag coefficient that changes with the speed. A real one is highest around the speed of sound.
- **Left out:** the tilt. Our booster always falls with its engines exactly in front. If the real one was tilted for a part of the way, it had more area to brake with, and our drag coefficient of 1.5 is a bit too high for its shape alone.
- **Left out:** the wind, steering, and the grid fins that aim the booster at the tower. Our booster always arrives at exactly the right place, because we move the tower there afterwards. A real one has to hit a gap that is only a little wider than itself. That is the hardest part!

## Extra challenges

- **Gravity gets weaker.** At 96 km, you are further away from the center of the Earth. So gravity is a bit weaker there: multiply it by (*R* ÷ (*R* + height))², with *R* = 6,371 km. Does your booster fit the real flight better now?
- **A broken engine.** At the end, one of the three engines stops working. Can your autopilot still save the booster, if the other two push harder? And with only one engine left?
- **Always three.** Leave out the 13 engines, and brake with 3 engines from the beginning. At which heights can you start now? Why doesn't SpaceX do this?
- **A step to the side.** Just before the catch, the real booster was not above the right place yet, and slid sideways to the tower. Say that it has to move 10 meters in 15 seconds, and hang still again at the end. How far must it tilt?
- **The flip.** Just after it let go of the ship, the booster turned around, half a circle. Say that this takes 10 seconds: 5 to speed up the turn, and 5 to slow it down. Take a stick of 250,000 kg and 71 meters long, with a moment of inertia of mass × length² ÷ 12. How hard must the engines push sideways, at the end of the stick?

<details>
<summary>Some answers</summary>

- At 96 km, gravity is about 3% weaker. The highest speed is now 4,377 km/h, at 355.9 seconds. The real one was 4,395 km/h at 357 seconds. That is closer than the 354.2 seconds that you had before.
- With two engines, it still works: they can brake with more than twice the weight. With one engine, you hit the arms at almost 200 km/h. One engine can carry the booster, but it can hardly brake.
- Between about 2,300 and 4,200 meters. So it is possible, and the window is even larger! But three engines have to give everything they have, for a long time. If one of them stops, nothing can save the booster. With 13 engines, you have plenty left.
- About 1 degree. Speed up during the first 7.5 seconds, and slow down in the other 7.5. For that, you need 0.18 m/s² sideways, and gravity is 55 times as strong. So a very small angle is enough, but you also have to tilt back in time.
- With about 370,000 newtons. The angular acceleration is π ÷ 5² = 0.126 rad/s², and the moment of inertia is 105 million kg·m². Three engines at 40% have to point about 8° to the side for that. The real booster was heavier at that moment, because it still had the fuel to fly back.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The flight:** [Starship flight test 5](https://en.wikipedia.org/wiki/Starship_flight_test_5) on Wikipedia, for the date, the times, the flip, the catch and the slide to the side.
- **The speed and height of every second:** [Starship Flight Telemetry](https://github.com/Boldz5/Starship_Flight_Telemetry) by Boldz5, read from the webcast of SpaceX (MIT License), downloaded on 24 December 2026.
- **The booster:** [SpaceX Super Heavy](https://en.wikipedia.org/wiki/SpaceX_Super_Heavy) on Wikipedia, for the length, the diameter, the grid fins and the engines, and [SpaceX Raptor](https://en.wikipedia.org/wiki/SpaceX_Raptor) for the 230 tons of force of a Raptor 2.
- **The mass without fuel:** 160 to 200 tons from Elon Musk, in the [Starbase tour of Everyday Astronaut](https://everydayastronaut.com/starbase-tour-and-interview-with-elon-musk/) (2021), and 275 tons, without a source, on Wikipedia.
- **The tower:** [SpaceX Starbase](https://en.wikipedia.org/wiki/SpaceX_Starbase) on Wikipedia.
- **The air:** the [U.S. Standard Atmosphere, 1976](https://ntrs.nasa.gov/citations/19770009539) of NOAA, NASA and the U.S. Air Force.
- **The pictures of the booster and the tower:** we drew them ourselves. JQuanta has nothing to do with SpaceX.

**Next:** [Why does a spaceship fall on its belly?](../12_why_does_a_spaceship_fall_on_its_belly/why_does_a_spaceship_fall_on_its_belly.md)
