# Basketball

**You throw a basketball from 8 meters away. How fast must it go to fall through the hoop?**

![The player throws from a height of 1.6 meters, at an angle of 45 degrees. The hoop is 8 meters away and 3.05 meters high](question.png)

In [The big drop](../3_the_big_drop/the_big_drop.md), you followed a ball that fell straight down. This ball flies forward as well. You will write a simulation again, and then let the computer search for the best throw.

- **Physics:** gravity, and moving in two directions at the same time
- **Java:** a method that uses your other method, and searching with a loop
- **You get:** the numbers, and two empty methods

Do The big drop first. You need what you learned there.

## The physics: two directions

A ball that flies through the air looks difficult, but there is a trick. Look at both directions separately:

- **Forward**, nothing slows the ball down (we leave out the air). So this speed stays the same.
- **Up**, gravity pulls the ball back. So this speed gets less and less, and then the ball falls.

You throw the ball with *one* speed, at an angle. How much of it goes forward, and how much goes up? That is what the *cosine* and the *sine* are for:

| Angle | Forward (cosine) | Up (sine) |
|---|---|---|
| 0 degrees: straight ahead | 100% | 0% |
| 30 degrees | 87% | 50% |
| 45 degrees | 71% | 71% |
| 60 degrees | 50% | 87% |
| 90 degrees: straight up | 0% | 100% |

Have you never heard of sine and cosine? No problem. The table tells you all you need, and Java knows the numbers in between.

## DJUnits for this exercise

| In Java | What you get |
|---|---|
| `speed.scaleBy(Math.cos(angle.si))` | the part of the speed that goes forward |
| `speed.scaleBy(Math.sin(angle.si))` | the part of the speed that goes up |
| `Length.ZERO` | 0 meters |
| `distance.lt(otherDistance)` | `true` if the distance is *less than* the other one |
| `height.ge(otherHeight)` | `true` if the height is *greater than or equal to* the other one |

`Math.cos` and `Math.sin` need a normal number. `angle.si` gives them the right one.

## Step 1: split the speed

Open `Basketball.java`. The numbers from the picture are already there, at the top.

Start in the method `heightAtHoop`. Make two variables: `forward` and `up`. Print them, and run `main`. It throws at 45 degrees with 9 m/s. Do both speeds match the table?

<details>
<summary>Hint</summary>

```java
Speed forward = speed.scaleBy(Math.cos(angle.si));
Speed up = speed.scaleBy(Math.sin(angle.si));
```

Both are 6.36 m/s. That is 71% of 9 m/s.

</details>

## Step 2: follow the ball

Now write the rest of `heightAtHoop`. Follow the ball in small steps, until it has flown 8 meters forward. Then return its height.

You need two more variables: the `distance`, which starts at zero, and the `height`, which starts at `START_HEIGHT`. In every step:

1. The ball flies forward, so the distance goes up.
2. Gravity pulls, so the speed `up` gets less.
3. The ball goes up with that speed, so the height changes.

Will the ball fall? You don't need to do anything for that. After a while `up` is less than zero, and then the height goes down by itself.

There are two tests for this method in `BasketballTest`. Remove the lines with `@Disabled("Step 2: ...")` and run them.

<details>
<summary>Hint: when does the loop stop?</summary>

```java
while (distance.lt(HOOP_DISTANCE)) {
    // one step: change the distance, the speed up and the height
}
return height;
```

</details>

<details>
<summary>Hint: one step</summary>

```java
distance = distance.add(forward.multiply(STEP));
up = up.subtract(GRAVITY.multiply(STEP));
height = height.add(up.multiply(STEP));
```

</details>

<details>
<summary>Only the test with the steep throw is red</summary>

Then you probably swapped the sine and the cosine. At 45 degrees they are the same, so the first test doesn't notice. That is why there are two.

</details>

## Step 3: can you score?

The hoop is 3.05 meters high. Change the speed in `main`, and try to get the ball there. How close do you get in five throws?

<details>
<summary>The height is less than zero!</summary>

Then your throw is too weak. The ball hit the ground before it reached the hoop, but your program doesn't know that there is a ground.

</details>

<details>
<summary>The answer</summary>

At 45 degrees, you need about 9.8 m/s. That is 35 km/h.

</details>

## Step 4: let the computer search

Trying is boring, so let the computer do it. Write the method `scoringSpeed`:

1. Start with a speed of 5 m/s. That is too slow.
2. As long as the ball is too low at the hoop, add 0.1 m/s.
3. Return the speed.

You already have a method that tells you how high the ball is. Use it! Then switch on the last test.

<details>
<summary>Hint</summary>

```java
Speed speed = new Speed(5, Speed.Unit.m_s);

while (heightAtHoop(speed, angle).lt(HOOP_HEIGHT)) {
    speed = speed.add(new Speed(0.1, Speed.Unit.m_s));
}
return speed;
```

</details>

## Step 5: the easiest throw

At which angle do you need the *lowest* speed? Guess first. Then let `main` print the speed for every angle from 25 to 75 degrees, in steps of 5.

<details>
<summary>Hint</summary>

```java
for (int degrees = 25; degrees <= 75; degrees += 5) {
    Angle angle = new Angle(degrees, Angle.Unit.deg);
    System.out.println(degrees + " degrees: " + scoringSpeed(angle));
}
```

</details>

<details>
<summary>The answer</summary>

Around 50 degrees, with 9.7 m/s. If the hoop was as high as your hands, it would be 45 degrees. But the hoop is higher, so you have to aim a bit higher as well.

A throw at 45 or 55 degrees needs almost the same speed. So you don't have to be very precise.

</details>

## Step 6: draw it

Draw three throws in one chart: at 35, 50 and 65 degrees, each with the speed that you need to score. Put the distance on one side and the height on the other. Add the hoop as well: a name with only one point becomes a dot.

```java
chart.addPoint("Hoop", HOOP_DISTANCE, HOOP_HEIGHT);
```

[Drawing a chart](../drawing_a_chart.md) explains how it works. Do the three lines meet at the hoop?

<details>
<summary>What the chart should look like</summary>

![Three curved lines that start at the player and meet at the hoop](basketball_chart.png)

</details>

## Extra challenges

- **Free throw:** the middle of the hoop is then only 4.2 meters away. How fast must you throw?
- **Taller players** throw from higher up. How much does it help if you start at 2.2 meters?
- **On the Moon**, gravity is 1.6 m/s². Can you score there by throwing very softly? Tip: your search starts at 5 m/s. Is that slow enough?
- **A very flat throw** of 15 degrees reaches the right height too, but it doesn't score. Draw it. Can you see why?
- **Many throws:** draw all angles from step 5 in one chart, and different speeds at the same angle in another one.

<details>
<summary>What the many throws look like</summary>

![Left: for every angle, the speed that you need to score. Right: different speeds at 50 degrees](solution_chart.png)

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/markhm/stevin-physics#for-parents-and-teachers).

**Next:** [The impossible throw](../5_the_impossible_throw/the_impossible_throw.md), about a program that makes a mistake.
