# Why does a spaceship fall on its belly?

**A spaceship as long as an Olympic swimming pool comes down flat, like a skydiver. Only in the last seconds, it swings upright. Why does it wait so long, and does it save anything?**

![A silver spaceship with a black belly falls flat through the air. Then it lights three engines, swings upright, and comes down between the two arms of a tower](ship.svg)

On 21 December 2026, SpaceX launched the 16th test flight of Starship. The booster, the lower half, was back in the arms of a launch tower after six and a half minutes. You know how that works from [Catch a rocket with chopsticks](../11_catch_a_rocket_with_chopsticks/catch_a_rocket_with_chopsticks.md).

The *ship*, the upper half, came back as well, 22 and a half hours after the launch. But it did something strange. It fell with its long side down, without a single engine on. Then three engines started, the whole ship swung upright, and moments later it hung in the arms of a tower too. Never before had both halves of a rocket for orbit come back.

People call it the *belly flop*. Rockets are not made to fly sideways, and a swing so close to the ground looks like a terrible idea. So there must be a very good reason. You are going to find it.

- **Level:** 3, from about 17 years old
- **Physics:** air drag and terminal speed, energy, thrust and weight, torque and moment of inertia
- **Java:** records, interfaces, an autopilot that steers, reading a file with real measurements, and an animation with pictures that turn
- **You get:** an empty file, the numbers of a real flight, and pictures of the ship and the tower. You design the program yourself

**Guess first:** the ship lands with 20 tons of fuel. How much more would it need if it fell with its tail down all the way: about half a ton, 5 tons or 15 tons?

Do [Catch a rocket with chopsticks](../11_catch_a_rocket_with_chopsticks/catch_a_rocket_with_chopsticks.md) first. There, your rocket only moved. This one also turns.

## Your ship

We take the ship of an earlier flight, Flight 5 of October 2024, because every second of it is in a file. That ship landed upright on the Indian Ocean, as planned. There was no tower in the ocean, and 16 seconds later it exploded. In your program, it gets a tower.

| | |
|---|---|
| Time at the start | 3,830 seconds after liftoff |
| Height at the start | 12 km |
| Speed at the start | 603 km/h, straight down |
| Length and diameter | 50.3 m and 9 m |
| Mass without fuel | 120,000 kg (a good guess) |
| Fuel for the landing | 20,000 kg (a good guess) |
| Force of one engine at full power | 2,256,000 N |
| Lowest power of an engine | 40% (a good guess) |
| Speed of the gas that comes out | 3,200 m/s (a good guess) |
| Engines that you can use | 3, or 2, or 1 |
| How far an engine can swivel | 15° |
| Height of the middle of the ship, when it hangs in the arms | 85 m (our choice) |
| A safe catch | At most 3 m/s down, 1 m/s sideways, and 5° from upright (our choice) |

The real flight is in the file `flight-5-ship.csv`, in the folder `exercises/src/main/resources/belly-fall`. It has one line for every second: the seconds since liftoff, the speed in km/h, and the height in whole kilometers, rounded down.

## The physics: big enough to brake

You know the force of the air:

**drag = ½ × density of the air × speed² × area × drag coefficient**

It becomes four times as large when you go twice as fast. So something that falls speeds up until the drag is as large as its weight. After that, it doesn't speed up anymore. That is its *terminal speed*:

**terminal speed = √(2 × weight ÷ (density of the air × area × drag coefficient))**

In the library, they are `Fluids.drag` and `Fluids.terminalSpeed`. `Atmosphere.density` knows the density of the air at every height.

A skydiver uses this: flat on your belly you fall slowly, and head down you fall much faster. You weigh the same, but the air feels another area.

## Step 1: how large is the belly?

Calculate the area that the air feels when the ship falls on its belly: say that it is a rectangle of 50.3 by 9 meters. Then calculate the area when it falls with its tail down, like the booster: a circle of 9 meters wide.

How many times as large is the belly? And what do you expect: how many times as slow does it fall?

<details>
<summary>The answer</summary>

The belly is 453 m², and the tail 63.6 m². That is **7.1 times** as large.

The area is under a square root, so you would expect the ship to fall √7.1 = 2.7 times as slowly. We will see.

</details>

## Step 2: measure the drag coefficient

Write a simulation of the ship that falls on its belly, with its engines off. Begin at 12 km.

What is the drag coefficient of a belly? SpaceX doesn't tell. So measure it, like you did for the booster. Try 0.5, 0.7 and 0.9. In the real flight, the ship passed 1 km at 3,920 seconds, with 335 km/h. Which number fits best?

<details>
<summary>Hint</summary>

Begin with a `Ship` that can already turn. You need that in step 5.

```java
record Ship(Duration time, Length distance, Length height,
            Speed sideways, Speed up,
            Angle tilt, AngularVelocity turning, Mass fuel) {

    Ship next() {
        // Return a new Ship, 0.01 seconds later
    }
}
```

We say that a tilt of 90° is flat on its belly, with the nose to the right, and that 0° is upright. The distance and the height are those of the middle of the ship.

</details>

<details>
<summary>The answer</summary>

| Drag coefficient | Time at 1 km | Speed at 1 km |
|---|---|---|
| 0.5 | 3,906.6 s | 388 km/h |
| **0.7** | **3,920.3 s** | **325 km/h** |
| 0.9 | 3,932.4 s | 285 km/h |
| *The real flight* | *3,920 s* | *335 km/h* |

About 0.7. The time fits within a second, and the speed within 3%.

You found this number with a mass that we guessed. A heavier ship with a higher drag coefficient falls in exactly the same way. But for the rest of this exercise, that matters less than you think: the ship in your program falls like the real one.

</details>

## Step 3: the free brake

Now find out what the belly is good for.

**Guess first:** the ship keeps falling, and all its engines are off. Can it slow down?

1. How fast is the ship at 8, 4 and 1 km? Compare it with the terminal speed at that height.
2. Let the same ship fall with its tail down. Use the area of the circle, and a drag coefficient of 0.8. How fast is it now at 1 km?
3. At 12 km, the ship has energy because of its height and because of its speed. How much of that has the air taken away when it is at 1 km? Calculate it for both ways to fall.

<details>
<summary>Hint for the energy</summary>

The mass is the same all the time, so you can leave it out. For every kilogram:

**energy = ½ × speed² + gravity × height above the catch**

</details>

<details>
<summary>The answer</summary>

| Height | On its belly | Its terminal speed there | Tail down |
|---|---|---|---|
| 8 km | 490 km/h | 462 km/h | 971 km/h |
| 4 km | 382 km/h | 370 km/h | 994 km/h |
| 1 km | 325 km/h | 318 km/h | 899 km/h |

1. The ship is always just a little faster than its terminal speed. And it slows down all the way: the lower it gets, the thicker the air, and the lower the terminal speed.
2. 899 km/h, almost three times as fast. At its fastest, it goes at 0.89 times the speed of sound.
3. The air takes 90% of the energy on its belly, and 69% with its tail down.

That looks like a small difference. But look at what is *left*, because the engines have to take that away. The energy of the speed grows with the speed times itself. So at 1 km, the ship that falls with its tail down has (899 ÷ 325)² = 7.7 times as much of it.

</details>

## Step 4: can it hang still?

On its last piece, the ship weighs about 130,000 kg. Divide the force of the engines by the weight, for 1, 2 and 3 engines, at 40% and at 100%.

The booster could not hang still on its three engines. Can the ship?

<details>
<summary>The answer</summary>

| Engines | At 40% | At 100% |
|---|---|---|
| 1 | 0.71 | 1.77 |
| 2 | 1.42 | 3.54 |
| 3 | 2.12 | 5.31 |

With two or three engines, even the lowest power is more than the weight. Only with **one engine** can it hang still, at 57% of its power. So that is the engine to end with. The real ship does the same: on Flight 16 it went from three engines to two, and then to one.

</details>

## Step 5: the swing

Now the scary part. The ship lies flat, and it must stand up. Its engines are at the tail, and they can swivel 15°. So they push the tail a bit to the side, and the ship starts to turn.

Calculate by hand, or with a few lines of Java, how long that takes with 3 engines at 40%. Speed up the turn during the first 45°, and slow it down during the other 45°.

- The part of the force that turns the ship: force × sin(15°)
- The torque: that part × half the length of the ship
- The moment of inertia of a long stick that turns around its middle: mass × length² ÷ 12
- The angular acceleration: torque ÷ moment of inertia

And think about this: while the ship still lies flat, where do the engines push it?

<details>
<summary>Hint</summary>

The library has `Rotation.torque` and `AngularMotion.angularAcceleration`. `AngularMotion.momentOfInertia` is for a small weight at the end of an arm, so take 1/12 of it for a stick.

For something that speeds up evenly from standing still:

**angle = ½ × angular acceleration × time²**

Use radians: 45° is π ÷ 4.

</details>

<details>
<summary>The answer</summary>

The three engines push with 2.7 million newtons, and 700,000 of those turn the ship. The torque is 17.6 million N·m, and the moment of inertia of a stick of 140,000 kg is 29.5 million kg·m². So the angular acceleration is 0.60 rad/s².

The first half takes √(2 × 0.785 ÷ 0.60) = 1.6 seconds, and the second half as well. Together **3.2 seconds**, for something as high as a building of 14 floors.

And in the meantime, the engines push the ship *sideways*! They always push from the tail to the nose, and the nose still points to the right. So after the swing, the ship flies to the right, and somebody has to stop that.

</details>

## Step 6: the landing

Write the autopilot. It must do three things at the same time: stand up, stop the sideways speed, and brake.

- **Engines:** start 3 at 600 meters, at 40%. Go on with 2 when the ship is less than 10° from upright and slower than 80 m/s. Go on with 1 when it falls slower than 15 m/s.
- **Tilt:** to stop the sideways speed, the ship has to lean *back* a little. Lean back 2° for every m/s, but never more than 15°. Swivel the engines until the ship has the tilt that you want.
- **Power:** 40% during the swing. After that, follow a speed that belongs to your height, as you did with the booster: **speed = √(2 × 3.5 × height above the catch + 2²)**, in meters and seconds.

When do the engines switch? How fast does the ship go sideways at most? And does the catch work?

Then put the speed of your ship in one [chart](../../drawing_a_chart.md) with that of the real one.

<details>
<summary>Hint for the forces</summary>

Let an interface decide what the engines do:

```java
record Burn(int engines, double throttle, Angle swivel) { }

interface Pilot {
    Burn burn(Ship ship);
}
```

The engines push in the direction **tilt + swivel**: the sine of that angle is the part to the right, and the cosine is the part up. The same swivel makes the tilt smaller.

During the swing, the air first feels the belly, and then the tail. For a tilt in between, we use sin²(tilt) of the drag of the belly, and cos²(tilt) of the drag of the tail.

</details>

<details>
<summary>Hint for steering</summary>

If you only look at the tilt, the ship swings too far, back again, and too far again. So look at how fast it turns as well:

```java
double swivel = 2 * (tilt - wantedTilt) + 2 * turning;
```

Everything is in radians here. Keep the answer between -15° and 15° with `Math.clamp`.

This is how many machines steer: a drone, for example, looks at how far it is off, *and* at how fast that changes.

</details>

<details>
<summary>The answer</summary>

| | Time after liftoff | Height | Speed down | Speed sideways | Fuel left |
|---|---|---|---|---|---|
| 3 engines on | 3,924.8 s | 598 m | 318 km/h | 1 km/h | 20.0 tons |
| On with 2 engines | 3,927.3 s | 381 m | 265 km/h | 108 km/h | 17.7 tons |
| On with 1 engine | 3,935.3 s | 118 m | 54 km/h | 1 km/h | 11.9 tons |
| In the arms | 3,939.1 s | 85 m | 7 km/h | 0 km/h | 9.8 tons |

The ship gets a sideways speed of up to 112 km/h. It stops that in time, but by then it is 153 meters further to the right. So it has to fall 153 meters to the *left* of the tower, and the swing brings it to the arms.

![The speed of the real ship and of ours. Both go down slowly from 603 to about 330 km/h in 95 seconds, go up a tiny bit when the engines start, and then drop to almost nothing in about 15 seconds](ship_chart.png)

Look at the moment just before the big drop. The speed goes *up* a little, for the real ship and for ours! The engines are on, but the ship still lies almost flat, so they give it speed to the side. You can see the swing in the numbers of the webcast.

</details>

## Step 7: how much can go wrong?

You started the engines at 600 meters. Try every height from 300 to 2,400 meters, in steps of 20 meters. When is the catch safe, and what goes wrong outside of that?

For the booster, you had 2.5 seconds to press the button. How many do you have now?

<details>
<summary>The answer</summary>

Between 460 and 1,620 meters. The ship falls through that in about **13 seconds**, five times as long as the booster gave you.

If you start too late, there is not enough height for the swing. At 400 meters, the ship reaches the arms with 97 km/h down and 64 km/h sideways. If you start too early, it hangs in the air for too long, and the tank is empty before it arrives.

So the swing close to the ground looks more dangerous than it is. The ship falls so slowly that there is time for it.

</details>

## Step 8: what does the belly save?

Now the question of the title. Let the ship fall with its tail down, and land it with the same autopilot. It doesn't have to swing. At which heights can you start the engines now?

Then take the lowest safe height for both ways to fall. How much fuel do you need for the landing?

<details>
<summary>The answer</summary>

| | Safe between | Time to press the button | Fuel used, from the lowest safe height |
|---|---|---|---|
| On its belly | 460 and 1,620 m | 13 seconds | 8.2 tons |
| Tail down | 820 and 1,440 m | 2.5 seconds | 12.9 tons |

So the belly saves **4.7 tons of fuel**, and it gives you five times as much time. With its tail down, the ship is as hard to land as the booster.

And 4.7 tons is a lot, because this fuel goes all the way to space and back. Every ton that the ship keeps for the landing is a ton of cargo that it can't take along.

The booster falls with its tail down. It lets go of the ship after less than three minutes, so a ton extra in the booster costs much less cargo than a ton extra in the ship. And it has no flaps to keep it flat.

That is why the ship falls on its belly: **the air brakes for free, and it brakes best when you make yourself large.**

</details>

## Step 9: watch it

Let your ship land, with [`SimpleAnimation`](../../making_an_animation.md). Show the last kilometer, at real speed.

The pictures are in the same folder as the file: `ship.png`, `ship-1-engine.png`, `ship-2-engines.png`, `ship-3-engines.png`, `tower-open.png` and `tower-closed.png`. The pictures of the ship are 100 by 100 meters, with the middle of the ship exactly in the middle, and they show it upright. The pictures of the tower are 66 meters wide, with the place of the catch in the middle.

An animation can't turn a picture. So you do that yourself, and give it a new picture for every few degrees.

<details>
<summary>Hint for turning a picture</summary>

```java
static BufferedImage turned(BufferedImage picture, double degrees) {
    int size = picture.getWidth();
    BufferedImage turned = new BufferedImage(size, size,
            BufferedImage.TYPE_INT_ARGB);
    Graphics2D pen = turned.createGraphics();
    pen.rotate(Math.toRadians(degrees), size / 2.0, size / 2.0);
    pen.drawImage(picture, 0, 0, null);
    pen.dispose();
    return turned;
}
```

The point of your ship is its middle, so half of the picture is below it:

```java
animation.setPicture("Ship", from, turned(picture, degrees),
        new Length(100, Length.Unit.m), new Length(50, Length.Unit.m));
```

Keep the pictures that you turned in a `Map`, or your program turns the same picture again and again. Call `allowZoom()` too: the ship is small in a picture of a kilometer high.

</details>

<details>
<summary>What the animation should look like</summary>

![The ship lies flat in the blue sky, 730 meters high, with its black belly down and all engines off](ship_falling.png)

Zoomed in: still flat on its belly, without engines.

![The ship is halfway its swing, 45 degrees from upright, with a flame at its tail. Its way through the air bends to the right](ship_turning.png)

Three seconds later. The way it falls already bends to the right.

![The ship hangs upright between the arms of the tower, on the flame of one engine](ship_catch.png)

And the catch, on one engine.

</details>

## How sure is this?

- **From real sources:** the size of the ship, the force of its engines, how far they swivel, and the order of 3, 2 and 1 engines. The speed and height of Flight 5 were on the screen of SpaceX's webcast, and somebody let a computer read them.
- **Good guesses:** SpaceX doesn't publish how heavy this ship is without fuel, how much fuel it keeps for the landing, and how low its engines can go. The German space agency DLR calculated 118 tons for a ship like this one, with 20 tons of fuel for the landing and for leaving its orbit. With other numbers, the drag coefficient and the safe heights change as well.
- **Our choice:** the height of the catch, the safe speeds, and starting the engines at 600 meters. That comes close to the real Flight 5, where the speed began to change about 3,924 seconds after liftoff. The drag coefficient of 0.8 for the tail is that of a cylinder with a flat end.
- **Our choice:** the rule with sin² and cos² for the drag during the swing. It is simple, and it is right at the beginning and at the end. In between, nobody checked it.
- **Left out:** the four flaps that keep the ship flat, the wind, and air that pushes the ship sideways when it is tilted. Our ship also always arrives at the right place, because we move the tower there afterwards.
- **Left out:** everything above 12 km. The ship comes from space, and loses most of its speed there, on the same belly, with a shield of black tiles against the heat.

## Extra challenges

- **Don't lean back.** Change the autopilot so that it only stands upright, and never leans back. How does the ship arrive?
- **Only one engine.** Two of the three engines don't start. Can your autopilot still save the ship with one? Which height should you start at?
- **Two engines.** How hard must two engines push to swing the ship just as fast as three at 40%? Why would you start three of them anyway?
- **Bring something back.** The ship comes back from space with 35 tons of cargo. What is its terminal speed at 1 km now? And what does that do to your safe heights?
- **Use less fuel.** Our autopilot is careful, and not very clever. Can you find one that catches the ship safely, and uses less than 8.2 tons?

<details>
<summary>Some answers</summary>

- It arrives with 105 km/h to the side. Standing upright doesn't stop you: without a force to the left, you keep going to the right.
- Yes! If you start at 1,000 meters or higher (we tried up to 2,400 meters). The swing takes longer with one engine, so you need more height. At 600 meters, it is too late.
- At 60%, because 2 × 60% = 3 × 40%. But if you start two engines and one of them fails, you only have one. If you start three, you can lose one and still have two.
- 355 km/h instead of 318. The ship is 25% heavier, and √1.25 = 1.12. For the safe heights, you have to run your program.
- We don't have the best answer. Do you?

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **Flight 16:** [Starship flight 16](https://en.wikipedia.org/wiki/Starship_flight_16) on Wikipedia, for the date, the two catches and the order of the engines.
- **Flight 5:** [Starship flight test 5](https://en.wikipedia.org/wiki/Starship_flight_test_5) on Wikipedia, for the landing on the ocean.
- **The speed and height of every second:** [Starship Flight Telemetry](https://github.com/Boldz5/Starship_Flight_Telemetry) by Boldz5, read from the webcast of SpaceX (MIT License), downloaded on 26 December 2026.
- **The ship:** [SpaceX Starship (spacecraft)](https://en.wikipedia.org/wiki/SpaceX_Starship_(spacecraft)) on Wikipedia, for the length, the diameter, the flaps and the tiles, and [SpaceX Raptor](https://en.wikipedia.org/wiki/SpaceX_Raptor) for the 230 tons of force of a Raptor 2.
- **The swivel of 15°:** the [comparison of rocket engines](https://everydayastronaut.com/spacex-raptor-engine-comparison/) of Everyday Astronaut.
- **The mass and the fuel:** a [study of Starship](https://elib.dlr.de/214509/1/s12567-025-00625-8.pdf) by the DLR (2025).
- **The drag of a cylinder with a flat end:** [Aerospaceweb](https://aerospaceweb.org/question/aerodynamics/q0231.shtml), after Hoerner.
- **The air:** the [U.S. Standard Atmosphere, 1976](https://ntrs.nasa.gov/citations/19770009539) of NOAA, NASA and the U.S. Air Force.
- **The pictures of the ship and the tower:** we drew them ourselves. JQuanta has nothing to do with SpaceX.

**Next:** [Faster than sound, without an engine](../13_faster_than_sound_without_an_engine/faster_than_sound_without_an_engine.md)
