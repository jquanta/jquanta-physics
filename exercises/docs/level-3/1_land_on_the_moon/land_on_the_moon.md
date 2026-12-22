# Land on the Moon

**You are 1000 meters above the Moon, and you are falling. You have fuel for 30 seconds of full power. Can you land without crashing?**

![A lander above the Moon, with 300 kg of fuel. It falls at 40 meters per second](lander.svg)

On 20 July 1969, Neil Armstrong and Buzz Aldrin landed on the Moon. The place where the computer wanted to land was full of rocks, so Armstrong took over and flew on. When they landed, they had less than a minute of fuel left.

In the autumn of that same year, Jim Storer turned it into a computer game. He was still in high school. His program had no pictures: you read your height and your speed, and typed how much fuel you wanted to burn. People have made new versions of his *Lunar Landing Game* ever since. Now it's your turn.

First you fly yourself. Then you write a program that does it better than you.

- **Level:** 3, from about 17 years old
- **Physics:** rockets, forces, and a mass that changes all the time
- **Java:** records, interfaces, simulation and an autopilot
- **You get:** an empty file. You design the program yourself

It helps if you have done [The big drop](../../level-1/3_the_big_drop/the_big_drop.md) first. There you made a simulation with small steps, and you need that here again.

## Your lander

| | |
|---|---|
| Height at the start | 1000 m |
| Speed at the start | 40 m/s, down |
| Mass without fuel | 7000 kg |
| Fuel | 300 kg |
| Force of the engine at full power | 30,000 N |
| Fuel that it burns at full power | 10 kg per second |
| Fastest safe landing | 3 m/s |

You can choose any power between 0 and 100%. At half power, you get half of the force, and you burn half of the fuel. The lander only goes straight down or up.

## The physics: two forces

Gravity pulls you down, and the engine pushes you up. Together they change your speed:

**acceleration = force of the engine ÷ mass - gravity**

Without the engine, only gravity is left. And the mass gets less while you burn fuel, so the same force has more and more effect.

You can't put this in one simple formula, because the pilot can choose another power at any moment. So we let the computer do it in small steps.

## Step 1: fall

Write a simulation of the lander with its engine off. How fast does it hit the Moon?

Think about your design first. What do you have to know about the lander at each moment? That is a good place for a `record`. It can have a method that gives you the lander a very short time later.

You can check your answer, because without an engine there *is* a formula:

**speed² = speed at the start² + 2 × gravity × height**

<details>
<summary>Hint</summary>

```java
record Lander(Duration time, Length height, Speed speed, Mass fuel) {

    Lander next() {
        // Return a new Lander, 0.01 seconds later
    }
}
```

Choose which direction is positive, and be consistent. In our solution, up is positive, so the speed at the start is -40 m/s.

</details>

<details>
<summary>The answer</summary>

After 18.3 seconds, at 69.6 m/s. That is 250 km/h.

</details>

## Step 2: the engine

Now add the engine. `next` gets the power, as a number between 0 and 1. Don't forget that the fuel gets less, and that the engine stops when the tank is empty.

What happens if you give full power all the time? Guess first!

<details>
<summary>A test for your engine</summary>

With exactly enough power to carry the weight of the lander, the speed should stay the same. At the start, that is about 39.5%.

</details>

<details>
<summary>The answer</summary>

You crash after about 94 seconds, at about 67 m/s. That is almost as fast as without an engine!

You stop falling long before you reach the ground, and then you go up again. When the fuel is gone, you are high above the Moon, and you fall all the way down.

</details>

## Step 3: you are the pilot

Make a game of it. Every two seconds, the program shows the height, the speed and the fuel, and asks how much power you want. Land at 3 m/s or slower.

How many times do you crash before you land safely? Ask somebody else to try it as well.

<details>
<summary>Hint</summary>

`new Scanner(System.in)` reads what you type, and `nextDouble()` gives you the next number.

</details>

<details>
<summary>One way to land safely</summary>

Our solution asks for a percentage. These 22 numbers land at about 1 m/s:

20, 60, 60, 60, 70, 60, 60, 60, 60, 60, 70, 60, 60, 60, 60, 60, 60, 70, 40, 80, 90, 40

After that, you still have about 41 kg of fuel. Can you do better?

</details>

## Step 4: the autopilot

Now let the program fly. An autopilot looks at the lander, and decides how much power to give. It does that in every small step, so a lot more often than you can.

You will try several pilots, so it is useful if you can exchange them easily. This is what an `interface` is for:

```java
interface Pilot {
    double throttle(Lander lander);
}
```

Your simulation gets a `Pilot`, and doesn't have to know which one. The one that does nothing is simply `lander -> 0`.

How do you make a good one? Split the problem in two:

1. **Which speed do I want at this height?** The lower you are, the slower you want to go.
2. **How much power do I need for that?** Enough to carry the lander, and a bit more if it falls too fast, or a bit less if it falls too slowly.

Begin with a careful pilot: it wants to fall at *height ÷ 15 + 1*. So 21 m/s at a height of 300 meters, and 1 m/s at the ground. Does it land safely?

<details>
<summary>Hint for the power</summary>

```java
double hover =
        Dynamics.weight(lander.mass(), GRAVITY).divide(FULL_POWER).si;
double tooFast = ...;   // how many m/s faster than you want
return hover + tooFast;
```

The result can be more than 1 or less than 0, but the engine can't do that. `Math.clamp(throttle, 0, 1)` solves it.

</details>

<details>
<summary>The answer</summary>

No! It flies beautifully, but so slowly that the fuel is gone just before the end. It falls the last few meters, and crashes at about 7 m/s.

</details>

Being careful costs fuel. Every second that you hang above the Moon, the engine burns fuel only to carry you.

Can you make a pilot that does land safely?

<details>
<summary>Hint</summary>

Go fast for as long as you can still stop. If you brake with the same acceleration all the way, the formula of step 1 tells you how fast you can go at every height:

**speed = √(2 × acceleration × height)**

The engine can brake with about 2.5 m/s². Use less than that, so you have something left if it goes wrong.

</details>

<details>
<summary>The answer</summary>

With 1.5 m/s², and 1 m/s extra, our pilot lands after 34 seconds at 2.4 m/s. It has about 78 kg of fuel left.

</details>

## Step 5: how brave are you?

What is the least fuel that you need? Don't brake at all, until the very last moment. Then give full power. Let your program search for the lowest height at which you can begin to brake.

<details>
<summary>Hint</summary>

Begin with a height that is much too low, and go up one meter at a time until the landing is safe.

Your pilot also needs to know what to do if it has almost stopped, but is still above the ground. Let it go down at 1 m/s.

</details>

<details>
<summary>The answer</summary>

At about 584 meters. You have about 96 kg of fuel left, and you can hardly do better with this engine.

But if you begin only 5 meters lower, you crash at 7 m/s. At that moment you are falling at 54 m/s, so those 5 meters take less than a tenth of a second! Would you dare? Rockets that land on their tail, such as the Falcon 9, do something like this, and everything has to go right.

</details>

## Step 6: compare your pilots

Draw a chart with the speed of your pilots, with [`SimpleChart`](../../drawing_a_chart.md). Can you see in it when each pilot begins to brake, and who runs out of fuel?

<details>
<summary>What the chart should look like</summary>

![The speed of three pilots. The careful one goes slower and slower, but falls faster again at the very end](moon_chart.png)

At the end of the red line, the careful pilot has no fuel left, and begins to fall.

</details>

## Step 7: watch your pilots

Let your pilots land next to each other, with [`SimpleAnimation`](../../making_an_animation.md). Play it 5 times as fast. Who is the first on the ground, and who dares to fall the longest?

<details>
<summary>What the animation should look like</summary>

![After 25 seconds, the careful pilot is still at almost 200 meters, and the brave one is close to the ground](moon_animation.png)

The brave pilot lands after 29 seconds, the clever one after 34, and the careful one crashes after 57. The last marks of the brave pilot are still 100 meters apart, and there are only 5 seconds between them.

Now play it at normal speed, and look only at the brave one. Would you stay calm?

</details>

## Extra challenges

- **Rocks!** When you are 10 meters above the ground, you see that you can't land there. Let your pilot hang still until you have found a better place. How many seconds do you have?
- **Try it on Mars.** The gravity there is `SolarSystem.MARS.gravity()`. What goes wrong, and why?
- **Make it real.** Armstrong also flew sideways. Give your lander a horizontal speed, and an angle for the engine. You need to stop in both directions.
- **Make a contest.** Who in your class writes the pilot that lands safely with the most fuel left? And who still wins if the engine suddenly has 10% less power?

<details>
<summary>The answers of the first two</summary>

- About 12 seconds, depending on your pilot. Hanging still costs almost 4 kg of fuel per second.
- You crash, with any pilot. Gravity on Mars is more than twice as strong as on the Moon, so the engine needs 90% of its power only to carry the lander. There is almost nothing left to brake with. Even with full power all the way, you hit the ground at about 26 m/s. Luckily, Mars has some air, so real landers use a parachute first.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

**Next:** [The perfect golf shot](../2_the_perfect_golf_shot/the_perfect_golf_shot.md).
