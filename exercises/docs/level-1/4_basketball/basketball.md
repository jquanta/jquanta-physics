# Basketball

**You throw a basketball from 8 meters away. How fast must it go to fall through the hoop? And what if you choose another angle?**

![You throw from a height of 1.6 meters, at an angle of 45 degrees. The hoop is 8 meters away and 3.05 meters high](hoop.svg)

In [The big drop](../3_the_big_drop/the_big_drop.md), you followed a ball that fell straight down. This ball flies forward as well. You will write a simulation again, and then let the computer search for the best throw.

- **Level:** 1, from about 13 years old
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

## Step 5: another angle

Until now, you threw at 45 degrees. But is that the best angle? At which angle do you need the *lowest* speed? Guess first. Then let `main` print the speed for every angle from 25 to 75 degrees, in steps of 5.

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

## Step 6: draw both

You have now looked at the throw in two ways. Draw a chart for each of them:

1. **One angle, different speeds.** Throw at 50 degrees with 8.7, 9.7 and 10.7 m/s. Which ball scores, and where do the other two go?
2. **Different angles, each with its own speed.** Throw at 35, 50 and 65 degrees, and use `scoringSpeed` to find the speed for each angle. Do the three lines meet at the hoop?

Put the distance on one side and the height on the other. Add the hoop as well: a name with only one point becomes a dot.

```java
chart.addPoint("Hoop", HOOP_DISTANCE, HOOP_HEIGHT);
```

That is six throws. Write one method that draws a throw, and use it six times. The loop in it is almost the same as in `heightAtHoop`, but now you follow the ball until it hits the ground.

[Drawing a chart](../../drawing_a_chart.md) explains how a chart works. Do you see only one window? Then the other one is right behind it. Drag the first one away.

<details>
<summary>Hint</summary>

```java
public static void draw(String name, Speed speed, Angle angle,
                        SimpleChart chart) {
```

Inside the loop, add a point in every step:

```java
chart.addPoint(name, distance, height);
```

</details>

<details>
<summary>What the first chart should look like</summary>

![Three throws at 50 degrees. The slow one falls short, the middle one goes through the hoop, and the fast one flies over it](speeds_chart.png)

</details>

<details>
<summary>What the second chart should look like</summary>

![Throws at 35, 50 and 65 degrees. The three lines start at the player and meet at the hoop](angles_chart.png)

</details>

## Step 7: see it fly

Your second chart shows three balls that all score. But which one reaches the hoop first? The chart doesn't tell you, because there is no time in it. Guess first!

Then make an animation of the same three throws, with `SimpleAnimation`. Write a method that looks like the one that draws a throw. This one also needs to keep track of the time:

```java
animation.addPoint(name, time, distance, height);
```

The hoop doesn't move, so it needs only one point, at time zero:

```java
animation.addPoint("Hoop", Duration.ZERO, HOOP_DISTANCE, HOOP_HEIGHT);
```

It goes fast. With `animation.setPace(0.5)`, you see it in slow motion. [Making an animation](../../making_an_animation.md) tells you more.

<details>
<summary>Hint</summary>

```java
public static void animate(String name, Speed speed, Angle angle,
                           SimpleAnimation animation) {
```

Copy what is inside `draw`. Above the loop, add a variable for the time, which starts at `Duration.ZERO`. In every step, add the point first, and then let the time go on:

```java
time = time.add(STEP);
```

</details>

<details>
<summary>The answer</summary>

![After 0.9 seconds, the ball of 35 degrees is at the hoop, and the ball of 65 degrees is still going up](throws_animation.png)

The flat throw, at 35 degrees. It is there after 0.9 seconds. The throw at 50 degrees takes 1.3 seconds, and the one at 65 degrees 1.8 seconds: twice as long.

A steep ball has to go all the way up first, and less of its speed goes forward. So a flat throw gives the other team less time to stop it.

</details>

## Extra challenges

- **Free throw:** the middle of the hoop is then only 4.2 meters away. How fast must you throw?
- **Taller players** throw from higher up. How much does it help if you start at 2.2 meters?
- **On the Moon**, gravity is 1.6 m/s². Can you score there by throwing very softly? Tip: your search starts at 5 m/s. Is that slow enough?
- **A very flat throw** of 15 degrees reaches the right height too, but it doesn't score. Draw it. Can you see why?
- **Many throws:** draw both charts from step 6 again, but with many more angles and speeds.

<details>
<summary>What the many throws look like</summary>

![Left: for every angle, the speed that you need to score. Right: different speeds at 50 degrees](solution_chart.png)

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

**Next:** [The impossible throw](../5_the_impossible_throw/the_impossible_throw.md), about a program that makes a mistake.
