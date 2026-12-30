# The perfect golf shot

**At which angle do you hit a golf ball as far as possible? Your physics book says 45 degrees. Your physics book forgets something.**

![A golf ball with dimples flies up. The air slows it down, and its spin pushes it up](golf.svg)

- **Level:** 3, from about 17 years old
- **Physics:** air drag, and the lift of a spinning ball
- **Java:** a simulation in two directions, functions as parameters, and clever ways to search
- **You get:** an empty file. You design the program yourself

**Guess first:** what is the best angle for a real golf ball that spins: about 25, 45 or 60 degrees?

It helps if you have done [Basketball](../../level-1/4_basketball/basketball.md) and [The impossible throw](../../level-1/5_the_impossible_throw/the_impossible_throw.md) first.

## Your ball

| | |
|---|---|
| Mass | 45.9 grams |
| Radius | 21.3 mm |
| Speed | 70 m/s, or 252 km/h |
| Drag coefficient, smooth ball | 0.5 |
| Drag coefficient, ball with dimples | 0.25 |
| Lift coefficient, with spin | 0.15 |

The lift is our own estimate. In step 7, you check it with real players.

## Step 1: the physics book

Begin without air. `Kinematics.lengthOfThrow` tells you how far the ball flies. Let your program try all angles from 1 to 89 degrees. Which one is the best, and how far does the ball get?

<details>
<summary>The answer</summary>

45 degrees, just like in the book. The ball flies 500 meters.

</details>

## Step 2: air and dimples

500 meters is much further than any golfer gets. `Flight.simulate` in the library knows about the air. Search for the best angle again, for a smooth ball and for a ball with dimples.

<details>
<summary>The answer</summary>

| | Best angle | Distance |
|---|---|---|
| Without air | 45 degrees | 500 m |
| Smooth ball | 36 degrees | 137 m |
| Ball with dimples | 38 degrees | 202 m |

So 45 degrees is not the best angle anymore. The air slows the ball down all the time, so a long flight high up in the air costs too much speed.

And look at the dimples! You would think that a smooth ball flies better. But the little holes stir up the air close to the ball. That way, the air follows the ball further around to the back, and pulls at it only about half as hard.

</details>

## Step 3: your own simulation

A golfer hits the ball a bit from below, so that it spins backwards. A spinning ball drags air along and bends it down, and so the air pushes the ball up. This is called *lift*. `Flight` can't do that, so you need your own simulation.

There are now three forces on the ball:

- **Gravity** pulls it down.
- **Drag** pushes against the direction in which it flies.
- **Lift** pushes at a right angle to that direction: to the upper side.

Lift has the same formula as drag, only with another coefficient. So `Fluids.drag` can calculate both.

Write the simulation, but leave the lift at zero for now. Why? Because then you can test it: it must give the same answer as `Flight`.

<details>
<summary>Hint: split the forces</summary>

Keep the speed in two parts: forward and up. If `v` is the total speed, then `cos = forward / v` and `sin = up / v` tell you the direction of the ball. In each direction, this is added:

| | Drag | Lift | Gravity |
|---|---|---|---|
| **Forward** | -drag × cos | -lift × sin | |
| **Up** | -drag × sin | +lift × cos | -weight |

</details>

<details>
<summary>The answer</summary>

The ball with dimples gets to 202 meters at 38 degrees, like in step 2. A difference of less than a meter is fine.

</details>

## Step 4: spin

Now switch on the lift. What is the best angle, and how far do you get? And what if you still believe in 45 degrees?

<details>
<summary>The answer</summary>

The best angle is now only 24 degrees, and the ball flies 225 meters. The lift keeps the ball in the air, so you don't have to hit it up so steeply.

At 45 degrees, you get only 187 meters. The lift then makes the ball go high instead of far.

</details>

## Step 5: search smarter

You tried 89 angles. What if you want to know the answer to a tenth of a degree? Then you need almost 900 flights. That can be done smarter.

If you draw the distance for each angle, you see a hill with one top. Compare two angles, at one third and at two thirds of the range. The top can't be on the outer side of the *lowest* one. So you can throw that part away, and start again with the rest.

Write this as a method that can find the top of *any* hill. Java can pass a function to a method, just like a number:

```java
static double best(DoubleUnaryOperator hill, double from, double to)
```

How many flights do you need now?

<details>
<summary>Hint</summary>

You call it like this, and inside the method, `hill.applyAsDouble(angle)` gives you the distance:

```java
double angle = best(a -> distance(speed, a), 1, 89);
```

</details>

<details>
<summary>The answer</summary>

Each round throws away a third of the range. After 17 rounds, less than a tenth of a degree is left. A round takes two flights, so that is 34 flights instead of almost 900.

Be careful: this only works if there is one top. With two hills, you may end up on the wrong one.

</details>

## Step 6: the hole

The hole is at 150 meters, and you want the ball to land exactly there. You can do that with many different angles, but each angle needs its own speed. Which shot is the gentlest?

So you have two searches, one inside the other:

1. For one angle: which speed lands the ball at exactly 150 meters?
2. Which angle needs the lowest speed?

<details>
<summary>Hint</summary>

For the first one, halve the range each time. Try a speed in the middle. Does the ball fall short? Then the answer is in the upper half, and otherwise in the lower half.

For the second one, you already have `best`. It looks for the highest point, and you want the lowest. A minus sign turns a valley into a hill.

</details>

<details>
<summary>The answer</summary>

At about 31 degrees, with 48.9 m/s. That is 176 km/h.

The best angle is not 24 degrees now. The ball flies more slowly, so there is less drag and less lift, and we come a bit closer to the 45 degrees of the book.

</details>

## Step 7: check it with real players

The drag and the lift in our table are not exact. Is our ball any good? Ask the professionals. Radar measures every shot at their tournaments. This is the average of the women of the LPGA, when they hit as far as they can:

| | |
|---|---|
| Speed of the ball | 62.6 m/s |
| Angle | 13.2 degrees |
| Distance through the air | 199 m |

1. How far does your program say that this shot flies?
2. Which lift coefficient do you need to get exactly 199 meters? Leave the drag as it is.
3. Use that lift for your own shot of 70 m/s. What are the best angle and the distance now?

<details>
<summary>Hint</summary>

You halved the range in step 6 to find a speed. Now do the same to find the lift: more lift, and the ball lands further away. Can you write one search that works for both?

</details>

<details>
<summary>The answer</summary>

1. 181 meters. That is 18 meters too short.
2. 0.20, instead of our 0.15.
3. The best angle is 19 degrees, and the ball flies 232 meters.

Look at what changed. The distance is only 7 meters more, but the best angle went from 24 to 19 degrees. Near the top of the hill, it is almost flat: a few degrees more or less hardly matter for the distance. So your program knows the distance much better than the angle.

Is 0.20 the truth? Test it with somebody else. The men of the PGA hit the ball at 74.7 m/s and 10.9 degrees, and it flies 251 meters. With a lift of 0.20, you get 243 meters. With 0.15, it was 223. Better, but still not perfect.

</details>

## Step 8: draw it

Draw the best shot of the smooth ball, the ball with dimples, and the ball with dimples and spin, with [`SimpleChart`](../../drawing_a_chart.md).

<details>
<summary>What the chart should look like</summary>

![Three flights. The ball with dimples and spin starts lower, but gets the furthest](golf_chart.png)

</details>

## Step 9: see it fly

Now let the three balls fly at the same time, with [`SimpleAnimation`](../../making_an_animation.md). You hit them all equally hard. Which one lands first, and which one last? Where are the marks close together, and why?

<details>
<summary>What the animation should look like</summary>

![After 4 seconds, the smooth ball is far behind and already coming down. The other two are still high in the air](golf_animation.png)

The smooth ball lands first, after 5.5 seconds. The ball with dimples takes 6.7 seconds. The one with spin starts the flattest, but still lands last, after 7.4 seconds, because the lift carries it.

The marks get closer together along the way. The balls leave at 70 m/s, and the air takes away more than half of that speed.

</details>

## How sure is this?

**From real sources:** the size and the mass of the ball, that dimples halve the drag, and the shots of the professionals.

**Our choice:** the speed of 70 m/s, and the lift of 0.15. Step 7 shows that 0.20 is closer to real players.

**Left out:**

- **Drag and lift that change.** In reality, they depend on the speed, and the spin gets slower during the flight. We keep both numbers the same all the time.
- **Rolling.** We stop when the ball touches the ground. A real ball bounces and rolls on.
- **A choice that a golfer doesn't have.** The angle, the speed and the spin all come from one swing. If you change one, the others change too.

So believe that the best angle is far below 45 degrees. But whether it is 24 or 19, our program can't tell. The distance can be wrong by about 10%.

## Extra challenges

- **Wind:** what is the best angle with a wind of 10 m/s against you? And if it comes from behind? Think carefully: which speed does the drag depend on?
- **On the Moon:** in 1971, the astronaut Alan Shepard hit two golf balls on the Moon. How far would your shot of 70 m/s get there? And do dimples and spin still help?
- **A tree** of 20 meters high stands halfway to the hole. Does your gentlest shot fly over it? If not, find one that does.
- **Make it more real:** the spin gets slower during the flight. Let the lift go down a bit every second. What happens to the best angle?

<details>
<summary>The answers of the first three</summary>

- It depends on the speed *through the air*, so subtract the wind first. Against the wind, the best angle is 16 degrees, and you get 181 meters: stay low. With the wind from behind, it is 30 degrees, and you get 268 meters.
- About 3 kilometers, at 45 degrees! There is no air on the Moon, so dimples and spin do nothing at all. For once, the physics book is right.
- Yes, it does. Halfway, the ball is about 34 meters high.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **Dimples:** [How do dimples in golf balls affect their flight?](https://www.scientificamerican.com/article/how-do-dimples-in-golf-ba/), Scientific American. A smooth ball has about twice as much drag.
- **The size and the mass:** [Golf ball](https://en.wikipedia.org/wiki/Golf_ball) on Wikipedia, from the rules of golf.
- **Why a spinning ball goes up:** [Magnus effect](https://en.wikipedia.org/wiki/Magnus_effect) on Wikipedia.
- **The professionals:** the averages of the radar company Trackman for 2019, in [Golfmagic](https://www.golfmagic.com/pga-tour/revealed-trackman-launches-2019-pga-tour-and-lpga-tour-stats), and [in meters](https://support.trackmangolf.com/hc/en-us/article_attachments/7349802113051) for the men. A mile per hour is 0.447 m/s, and a yard is 0.914 meters.
- **Golf on the Moon:** [Alan Shepard](https://en.wikipedia.org/wiki/Alan_Shepard) on Wikipedia. He hit his balls with one hand, in a space suit.

**Next:** [Journey to a star](../3_journey_to_a_star/journey_to_a_star.md).
