# Why does a fidget spinner stop?

**One flick, and it hums for a minute and a half. Then it stops. Where did its spin go?**

![A fidget spinner with three weighted arms turns around its ball bearing. Friction in the bearing and drag of the air slow it down. A small graph shows its angular velocity falling to zero.](spinner.svg)

In 2017, fidget spinners were everywhere. You hold the middle between two fingers, flick one of the arms, and the whole thing spins. It hums, it feels smooth in your hand, and it keeps going for a long time. But never forever.

That year, Rhett Allain measured one for Wired. He pointed a laser through the arms at a light sensor, and counted how often an arm blocked the light. He found how fast it spun, and how fast it slowed down. With his numbers, you can work out how long it spins, how many rounds it makes, and what slows it down.

- **Level:** 2, from about 15 years old
- **Physics:** rotation: angular velocity, angular acceleration, torque, moment of inertia, and rotational energy
- **Java:** the DJUnits quantities `AngularVelocity`, `AngularAcceleration`, `Angle` and `Torque`, a `record`, a loop with small time steps, and a chart
- **You get:** an empty file

**Guess first:** from one flick until it stops, how many rounds does a fidget spinner make? About 100, about 1000, or about 10,000?

## The physics: turning instead of moving

A car that drives has a speed, in meters per second. A spinner stays in your hand, but it turns. So it has an **angular velocity**, ω (the Greek letter omega): the angle it turns every second.

Physicists measure that angle in **radians**. One round is 2π radians, so about 6.28 rad. If a spinner makes *f* rounds per second:

**ω = 2π × f**

When it slows down, ω gets smaller. How quickly, is the **angular acceleration**, α (alpha). Here it is negative, because the spinner slows down:

**α = Δω ÷ Δt**

That is just like a car that brakes, but with angles instead of meters. And it works the same way: if α stays the same, the spinner stops after ω ÷ α seconds. The angle that it turns is its *average* angular velocity times the time.

What slows it down? A **torque**: a force that turns. Here it comes from the friction in the ball bearing in the middle, and from the air that the arms push away. How much a torque slows the spinner down depends on its **moment of inertia**, I. That tells how hard it is to get something turning, or to stop it. A weight *m* at a distance *r* from the middle has:

**I = m × r²**

Then Newton's law for turning is:

**τ = I × α**

with τ (tau) the torque in newton meters. A spinning spinner also has energy, its **rotational energy**:

**E = ½ × I × ω²**

The friction takes that energy away, bit by bit, and turns it into heat. When it is all gone, the spinner stops.

You don't have to type these formulas. They are in [`AngularMotion`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/mechanics/AngularMotion.java), in the `jquanta.physics.mechanics` package. DJUnits has the quantities `AngularVelocity` (in `rad_s`), `AngularAcceleration` (in `rad_s2`), `Angle` and `Torque`. It has no quantity for a moment of inertia, so `AngularMotion.momentOfInertia(mass, radius)` gives you a general `SIQuantity` in kg·m². The other methods of `AngularMotion` know what to do with it.

## The numbers

| What | Value | Where from |
|---|---|---|
| Rounds per second at the start | 20.14 | measured by Rhett Allain |
| Slowing down, α | −1.346 rad/s² | measured by Rhett Allain |
| Weight in each of the three arms | 10.9 grams | our choice: a small steel ball bearing, type 608 |
| Distance of each weight to the middle | 2.6 cm | our choice |

Allain didn't weigh his spinner. So we chose the weights: in each arm a small steel ball bearing of type 608, 2.6 cm from the middle. If you have a spinner yourself, you can weigh it and measure it with a ruler.

## Step 1: how fast?

At the start, the spinner made 20.14 rounds per second. What is its angular velocity in rad/s? And in rounds per minute (rpm)? How fast do the weights in the arms move, in m/s and in km/h?

Work in `exercises/src/main/java/jquanta/physics/exercises/level2/WhyDoesAFidgetSpinnerStop.java`.

<details>
<summary>Hint</summary>

20.14 rounds per second is a `Frequency`: `new Frequency(20.14, Frequency.Unit.Hz)`. Then `AngularMotion.angularVelocity(frequency)` gives the angular velocity. For rounds per minute, print the frequency with `format(Frequency.Unit.rpm)`.

For the weights: one round takes 1 ÷ 20.14 seconds, and in that time each weight goes once around a circle. `Rotation.speed(radius, oneRound)` knows how fast that is.

</details>

<details>
<summary>The answer</summary>

Your program prints **126.5433521 rad/s**, that is 1208.4 rpm.

The weights move at **3.29 m/s**, that is 11.8 km/h: as fast as somebody who goes for a run. And they go around twenty times every second.

</details>

## Step 2: how long does it spin?

Allain found that the spinner slowed down by 1.346 rad/s every second. If it keeps doing that, how many seconds does it spin?

<details>
<summary>Hint</summary>

Every second, ω gets 1.346 rad/s smaller. How many seconds until 126.5 rad/s is gone? `AngularMotion.timeToStop(angularVelocity, slowingDown)` does that for you.

</details>

<details>
<summary>The answer</summary>

It stops after **94.0 seconds**: about a minute and a half.

That fits a story from 2026. James Goh, an engineering student in Cambridge, built a spinner that spun on one finger for 30 minutes and 34.54 seconds: a Guinness World Record. That was "around 20 times longer than a standard spinner bought in a shop". And 30.5 minutes ÷ 20 is about 92 seconds.

</details>

## Step 3: how many rounds?

Now the guess from the start. How many radians does the spinner turn, from 126.5 rad/s until it stops? And how many rounds is that?

<details>
<summary>Hint</summary>

If it slows down evenly, its average angular velocity is halfway between the start and 0. That times the time is the angle. `AngularMotion.angleTurned(start, end, time)` does it, and `AngularMotion.rounds(angle)` divides by 2π.

Use `AngularVelocity.ZERO` for the end.

</details>

<details>
<summary>The answer</summary>

It turns 5948 rad. That is **947 rounds**. So about 1000 was the right guess.

</details>

## Step 4: what slows it down?

For this you need the moment of inertia of the spinner. Count only the three weights, as points at 2.6 cm from the middle, each of 10.9 grams. What is the torque of the friction? And how large a force is that at the weights?

Then the energy: how much rotational energy does the spinner have at the start? How much energy does the friction take away? Torque times angle is the work of a torque, just like force times distance.

<details>
<summary>Hint</summary>

`AngularMotion.momentOfInertia(mass, radius)` is for one weight. There are three, so `.scaleBy(3)`.

Then `AngularMotion.torque(momentOfInertia, slowingDown)`, `AngularMotion.rotationalEnergy(momentOfInertia, angularVelocity)` and `AngularMotion.work(torque, angle)`. For the force at the weights, `Rotation.forceForTorque(torque, arm)` gives the force. Use `torque.abs()` to leave out the minus sign.

</details>

<details>
<summary>The answer</summary>

The moment of inertia is **0.0000221 kg·m²**. The torque of the friction is −2.98 × 10⁻⁵ N·m (Java prints −2.97535992E-05 Nm). The minus sign means that it works against the spin. At the weights, that is a force of only **0.00114 N**. That is the weight of about a tenth of a gram. Tiny! That is why a spinner keeps going so long.

At the start the spinner has **177 mJ** (millijoules) of rotational energy. The work of the friction over all 947 rounds is also 177 mJ: exactly all of it. That energy is not lost. It becomes a little bit of heat in the ball bearing and in the air.

</details>

## Step 5: is the slowing down really even?

So far you assumed that α is the same all the time. Is that true? A team at the University of Szeged, in Hungary, measured it. A small motor brought their spinner to 110 rad/s, and a laser and a light sensor timed every round. These are points of their first run, read from their graph:

| Time (s) | 0 | 10 | 20 | 30 | 40 | 50 | 60 | 70 | 79 |
|---|---|---|---|---|---|---|---|---|---|
| Angular velocity (rad/s) | 110 | 77 | 55 | 41 | 31 | 24 | 17 | 10 | 2 |

What is α in the first 10 seconds? In the last 10 seconds, from 60 to 70 s? And on average, from the start to the last point?

<details>
<summary>Hint</summary>

`AngularMotion.angularAcceleration(start, end, time)` is Δω ÷ Δt. Put the points in a list of records, with a time, an angular velocity and an angle so far. You need the angle in step 6.

</details>

<details>
<summary>The answer</summary>

| From | To | α |
|---|---|---|
| 0 s | 10 s | **−3.3 rad/s²** |
| 60 s | 70 s | **−0.7 rad/s²** |
| 0 s | 79 s | −1.37 rad/s² |

No, it is not even! At the start, it slows down almost five times as fast as near the end. The average is almost the same as Allain's −1.346 rad/s², but that hides a lot.

The reason is the air. The arms push air away, and the faster they go, the harder the air pushes back. For a fast spin, air drag grows with the *square* of the speed. In the model of step 6, the friction in the ball bearing stays the same.

</details>

## Step 6: a better model

Make a model with two parts. The ball bearing slows the spinner down by 0.7 rad/s², always. The air slows it down by 3.0 rad/s² at 100 rad/s, and with the square of the speed: at 50 rad/s a quarter of that, at 200 rad/s four times as much. Those two numbers are our choice: we chose them to fit the measurement.

Start at 110 rad/s. Every 0.01 second, calculate the slowing down, and from that the new angular velocity and the angle so far, until the spinner stops.

Then draw a chart with [`SimpleChart`](../../drawing_a_chart.md): the angular velocity against time. Draw three lines: the measurement, a spinner that slows down evenly with the average α from step 5, and your model. How many rounds does each one make?

<details>
<summary>Hint: the loop</summary>

```java
record Moment(Duration time, AngularVelocity speed, Angle angle) {
}
```

In a `while` loop, as long as the speed is more than 0 (`speed.gt0()`):

- the slowing down is `friction.add(dragAt100.scaleBy(x * x)).negate()`. Here `friction` is 0.7 rad/s², `dragAt100` is 3.0 rad/s², and `x = speed.divide(hundred).si`, with `hundred` an `AngularVelocity` of 100 rad/s;
- the new speed is `speed.add(slowingDown.multiply(step))`. An `AngularAcceleration` times a `Duration` is an `AngularVelocity`;
- the new angle is the old angle plus `AngularMotion.angleTurned(speed, newSpeed, step)`.

In the very last step, the speed would get below 0. Then use `AngularMotion.timeToStop` for the last little bit of time, and stop at 0.

</details>

<details>
<summary>Hint: the chart</summary>

The x-axis is a `Duration`, in `Duration.Unit.s`, and the y-axis an `AngularVelocity`, in `AngularVelocity.Unit.rad_s`. For your model, a point every 0.5 seconds is enough. Even evenly slowing down needs only two points: the start and the stop.

</details>

<details>
<summary>What the chart should look like</summary>

![The measured angular velocity falls from 110 rad/s to 0 in about 80 seconds, fast at first and slowly later. The line for slowing down evenly is straight and lies far above the measurement. The model with friction and air drag follows the measured line closely](spinner_chart.png)

</details>

<details>
<summary>The answer</summary>

| Line | Stops after | Rounds |
|---|---|---|
| Measured in Szeged | 79 s | **494** |
| Slowing down evenly | 80.5 s | 704 |
| Friction and air drag | 79.8 s | **483** |

The straight line stops at almost the same time as the real spinner, but it makes 704 rounds instead of 494. That is more than 40% too many! The real spinner loses its speed quickly at the start, so it spends most of its time going slowly.

Your model follows the measurement much better. At the start, the air slows it down by 3.6 rad/s², five times as much as the ball bearing. Near the end, the air hardly matters any more, and the ball bearing does the last bit.

</details>

## How sure is this?

- **From real sources:** the 20.14 rounds per second and the −1.346 rad/s² of Allain, the measured points from Szeged (read from their graph by us, so each one can be off by about 1 rad/s), the weight of a 608 ball bearing, the world record of James Goh, and that a slow motion video on a phone can have 240 frames per second.
- **Our choice:** the weights in the arms (10.9 grams at 2.6 cm), and the model of step 6: 0.7 rad/s² for the ball bearing and 3.0 rad/s² for the air at 100 rad/s.
- **Left out:** the plastic body and the ball bearing in the middle also have a moment of inertia, so the real I is a bit larger. Steps 1 to 4 mix the measurement of Allain with weights that we chose, so the torque and the energy are only as good as that choice. In steps 1 to 3, the slowing down is even. Allain wrote that his data looked "fairly linear". But he also wrote that his data went on for "over 2 minutes", while his α gives only 94 seconds. We don't know why. Maybe the slowing down was not even after all.

The Szeged team found more: even with much less air, the slowing down was not even. So the ball bearing also slows down a bit more when it goes faster. Our model of step 6 is good enough for one spinner, but not a law of nature.

## Extra challenges

- **Twice as fast.** If you could flick the spinner twice as fast, and it kept slowing down evenly by 1.346 rad/s², how long would it spin? How many rounds would it make, and how much energy would it get? Would it really go like that?
- **Weights further out.** Put the weights at 5.2 cm instead of 2.6 cm. Say that the torque of the friction stays the same. How long does it spin now? Use `AngularMotion.angularAcceleration(torque, momentOfInertia)`. Why did James Goh put the heavy metal tungsten at the outside of his spinner?
- **No air.** Take the air out of your model of step 6. How long does the spinner spin from 110 rad/s? The Szeged team put their spinner in a box with less air, at 17 kPa. That is about a sixth of normal air pressure. It spun about 40 seconds longer than in normal air. Is that close to your model?
- **Measure your own spinner.** You don't need a laser. Put a small piece of tape on one arm and film the spinner from above, in slow motion on a phone. At 240 frames per second, how many frames is one round at the start, at 20.14 rounds per second? And at the end, at 2 rounds per second? Every 10 seconds of the video, count the frames for 5 rounds. That gives you your own table for step 5.

<details>
<summary>Some answers</summary>

- **Twice as fast:** 188 seconds, twice as long. But it makes **3787 rounds**, four times as many, and it gets 708 mJ, four times as much energy: twice the time *and* twice the average speed. In real life it would not go like that, because the air drag at that speed would be four times as large.
- **Weights further out:** **376 seconds**, four times as long. Twice as far makes the moment of inertia four times as large (r²!), so the same torque slows it down four times less. That is why record spinners carry heavy metal at their edge. In real life, the weights would also go twice as fast through the air.
- **No air:** with the ball bearing alone, your model spins for 157 seconds. That is 77 seconds longer than with air. In Szeged it was about 40 seconds longer. But their box still had a sixth of the air in it, and their ball bearing also slowed down more when it went faster.
- **Measure your own spinner:** at the start, one round takes about **12 frames**. That is few, but enough to count rounds, if you watch the piece of tape. At the end, at 2 rounds per second, it is 120 frames. Allain wrote that his spinner went too fast for a good video. With 240 frames per second it works, but it is a lot of counting.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The spinner of Allain:** [The Physics of Fidget Spinners](https://www.wired.com/2017/05/the-phyiscs-of-fidget-spinners/), by Rhett Allain in Wired, May 2017.
- **The measurement in Szeged:** Somogyi, Kelemen, Mellár and Mingesz, [Investigation of the Rotational Motion of the Fidget Spinner by Means of Technical Informatics](https://doi.org/10.36427/CEJNTREP.3.1.515), Central-European Journal of New Technologies in Research, Education and Practice, 2021 ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)). The points are from figure 7, the first run in air.
- **The 608 ball bearing:** [608 deep groove ball bearing](https://www.skf.com/group/products/rolling-bearings/ball-bearings/deep-groove-ball-bearings/productid-608) of SKF: 22 mm across, 7 mm wide, 10.9 grams.
- **The world record:** [Cambridge student cracks formula for Guinness World Record-breaking fidget spinner](https://www.cam.ac.uk/stories/cambridge-fidget-spinner-guinness-record), University of Cambridge, May 2026.
- **Slow motion on a phone:** [iPhone 16e technical specifications](https://support.apple.com/en-us/122208) of Apple: slow motion at 120 or 240 frames per second.
- **The physics:** [Fidget spinner](https://en.wikipedia.org/wiki/Fidget_spinner), [Rotation around a fixed axis](https://en.wikipedia.org/wiki/Rotation_around_a_fixed_axis) and [Rotational energy](https://en.wikipedia.org/wiki/Rotational_energy) on Wikipedia.

**Next:** [Why does induction not heat an aluminum pan?](../17_why_does_induction_not_heat_an_aluminum_pan/why_does_induction_not_heat_an_aluminum_pan.md)
