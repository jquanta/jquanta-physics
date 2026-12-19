# Basketball

**A player throws a ball from 8 meters away. How fast must it go to fall through the hoop?**

![The player throws from a height of 1.6 meters, at an angle of 45 degrees. The hoop is 8 meters away and 3.05 meters high](question.png)

- **Physics:** gravity, and moving in two directions at the same time
- **Java:** everything from the first three exercises
- **You get:** only the question

It helps if you have done [The big drop](../3_the_big_drop/the_big_drop.md) first.

## Some help to start

The ball in The big drop only fell down. This one flies forward as well. The trick is to look at both directions separately:

- **Forward**, nothing slows the ball down (we forget the air). So this speed stays the same.
- **Up**, gravity pulls the ball back. So this speed gets less, and then the ball falls.

You have to split the speed of the throw in these two parts. That is what the sine and cosine are for:

```java
Speed forward = speed.scaleBy(Math.cos(angle.si));
Speed up = speed.scaleBy(Math.sin(angle.si));
```

Then follow the ball in small steps, like in The big drop. Draw the flight with [`SimpleChart`](../drawing_a_chart.md), and try different speeds. When does the ball go through the hoop?

## Extra challenges

- Does it also work with another angle? Which angle needs the lowest speed?
- Let your program find the right speed by itself.
- Does the ball fall *into* the hoop, or does it come from below?

<details>
<summary>The answer</summary>

At 45 degrees, the ball needs 9.8 m/s. At 50 degrees, 9.7 m/s is enough.

![Left: for every angle, the speed that you need to score. Right: different speeds at 50 degrees](solution_chart.png)

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/markhm/stevin-physics#for-parents-and-teachers).

**Next:** [The impossible throw](../5_the_impossible_throw/the_impossible_throw.md), about a program that makes a mistake.
