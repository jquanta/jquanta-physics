# The airbag

**A car hits a wall at 50 km/h. How can a bag of air save your life? And why do you still need a seat belt?**

![A head moves 2 cm into a dashboard, and 30 cm into an airbag](airbag.svg)

- **Level:** 2, from about 15 years old
- **Physics:** collisions, momentum and force
- **Java:** your own methods and tests, and a simulation with two movements at once
- **You get:** an empty file

It helps if you have done [The big drop](../../level-1/3_the_big_drop/the_big_drop.md) first, because you simulate something again.

## Step 1: how bad is 50 km/h?

50 km/h sounds slow. To feel what it means, compare it with falling. From which height must you fall, to hit the ground at 50 km/h?

<details>
<summary>Hint</summary>

Falling turns energy of height into energy of movement. Look for two methods in `Dynamics`. You need a mass for them. Does it matter which one?

</details>

<details>
<summary>The answer</summary>

From 9.8 meters. That is out of a window on the third floor. The mass makes no difference.

</details>

## Step 2: the same stop, but slower

In the end, your head has to stop. That can't be changed. What you *can* change is how long it takes:

**force = mass × change of speed ÷ time**

Suppose that the car stands still at once, and your head goes on at 50 km/h. It weighs 5 kg. It can stop in two ways:

- against the dashboard, which gives way by 2 cm
- in an airbag, which gives way by 30 cm

Calculate for both how long the stop takes, and the average force on your head. How many times as strong as gravity is that?

<details>
<summary>Hint: the time</summary>

If you slow down evenly, your average speed is half of the speed at the start. So:

**time = 2 × distance ÷ speed**

</details>

<details>
<summary>Hint: the force</summary>

`Collisions.averageForce` does exactly this.

</details>

<details>
<summary>The answer</summary>

| | Dashboard | Airbag |
|---|---|---|
| Time | 2.9 ms | 43 ms |
| Force | 24,100 N | 1600 N |
| Times gravity | 490 | 33 |

Both stop you from the same speed. But in the airbag, it takes 15 times as long, so the force is 15 times as small.

</details>

A dashboard has to be soft as well. An American rule tests it by letting a dummy head hit it: the head may not slow down harder than 80 times gravity for longer than 3 milliseconds. In how many centimeters must your head stop at 50 km/h, to stay at 80?

<details>
<summary>The answer</summary>

12.3 centimeters. `Kinematics.brakingDistance` can tell you. It was made for cars, but a head brakes in the same way.

</details>

## Step 3: a race against the airbag

An airbag is not there before the crash. A sensor has to notice the crash, and then the bag has to fill up. We assume that it is full 40 milliseconds after the car touches the wall. Is that fast enough?

A real car doesn't stand still at once. Its front crumples, and here that takes 70 cm. During that time, the car slows down evenly. You are not wearing a seat belt, so you don't slow down: you fly on at 50 km/h. The place where the airbag will be is 30 cm in front of your head.

1. How long does it take until you get there? Simulate it in small steps.
2. From which speed are you there *before* the airbag is full? Let a loop search for it, in steps of 1 km/h.

<details>
<summary>Hint: what do I simulate?</summary>

Look at it from inside the car. At the start, you sit still. Then the car slows down, and it looks as if you fall forward: you go faster and faster. It's The big drop, but sideways. Instead of gravity, you use how hard the car brakes.

</details>

<details>
<summary>Hint: how do I test it?</summary>

There is a formula for this case: time = 2 × √(0.3 m × 0.7 m) ÷ speed. Your simulation should come very close.

</details>

<details>
<summary>The answer</summary>

1. 66 milliseconds. The airbag is there in time.
2. From 83 km/h. Then your head is there first, while the bag is still shooting towards you.

That is why an airbag doesn't replace a seat belt. The belt holds you back, so that the airbag has time to fill up, and you have room to stop.

</details>

## Step 4: two cars

Now two cars drive straight at each other. Both go 50 km/h, and they stick together after the crash.

1. Both cars weigh 1000 kg. Is this as bad as hitting a wall at 50 km/h, or at 100 km/h? Guess first!
2. The other car weighs 2000 kg. By how much does the speed of each car change?

<details>
<summary>Hint</summary>

Use `Collisions.speedWhenStuck`. The other car comes from the other side, so its speed is negative.

</details>

<details>
<summary>The answer</summary>

1. At 50 km/h. Both cars stand still after the crash, so your speed changes by 50 km/h, just like at the wall. There is twice as much energy as in one car, but there are also two cars to crumple.
2. The small car changes by 66.7 km/h: it is pushed *backwards* at 16.7 km/h. The big one changes by only 33.3 km/h. The forces on both cars are equal, but the light car feels it twice as much.

</details>

## Step 5: draw it

Draw how many times gravity your head feels, if it stops from 50 km/h in 2 to 100 centimeters. Use [`SimpleChart`](../../drawing_a_chart.md), and add the dashboard and the airbag as dots.

<details>
<summary>What the chart should look like</summary>

![A line that falls very steeply at first, from 490 at 2 cm to 33 at 30 cm, and then becomes almost flat](airbag_chart.png)

The first centimeters help the most. That is why a bicycle helmet works, although the foam in it is only a few centimeters thick.

</details>

## Extra challenges

- **Twice as fast:** from which height must you fall, to hit the ground at 100 km/h?
- **Cars of rubber:** why don't we make cars that bounce back, instead of cars that crumple? Let a car of 1000 kg bounce off a wall at 50 km/h, and look at how much its speed changes.
- **A train** of 400 tonnes hits an empty car of 1000 kg at 100 km/h. How fast is the train after that?

<details>
<summary>The answers</summary>

- 39.3 meters: four times as high, not twice.
- It changes by 100 km/h, from 50 forward to 50 backward. So bouncing is twice as bad for you. `Collisions.speedAfterBounce` can calculate it, if you make the wall extremely heavy.
- 99.75 km/h. The train hardly notices it. That is why you always wait at a level crossing.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

**Next:** [The ambulance](../7_the_ambulance/the_ambulance.md).
