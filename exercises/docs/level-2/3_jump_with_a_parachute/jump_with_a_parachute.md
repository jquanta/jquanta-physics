# Jump with a parachute

**You jump out of a plane, 1000 meters above the ground. How big must your parachute be? And how long can you wait before you open it?**

![Somebody hangs under an open parachute. Gravity pulls down and the air pushes up](parachute.svg)

- **Level:** 2, from about 15 years old
- **Physics:** air drag, and forces on your body
- **Java:** a simulation in which something changes halfway
- **You get:** the numbers. You decide which methods you need

**Guess first:** how wide must a round parachute be, to land safely? 3, 7 or 20 meters?

It helps if you have done [The big drop](../../level-1/3_the_big_drop/the_big_drop.md) first. That ball fell without air. Now the air is the most important part.

## The physics: air pushes back

When you fall, you bump into air. The faster you go, and the bigger you are, the harder it pushes back. That is called *drag*.

In the beginning you fall slowly, so there is little drag, and you go faster and faster. But the drag grows as well. At some speed, the air pushes up exactly as hard as gravity pulls down. From then on you don't go any faster. This is called the *terminal speed*.

A parachute doesn't stop gravity. It makes you a lot bigger, so that your terminal speed becomes low enough to land.

## Your jump

| | |
|---|---|
| You, with your parachute and clothes | 80 kg |
| You, seen from below | 0.5 m², drag coefficient 1 |
| The open parachute | a circle, drag coefficient 1.4 |
| Safe landing | 5 m/s or slower |
| You jump at | 1000 m |

The *drag coefficient* tells how well a shape catches the air. Landing at 5 m/s feels like jumping off a wall of 1.3 meters.

## Step 1: without a parachute

What is your terminal speed if your parachute stays closed? Look for a method in [`Fluids`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/matter/Fluids.java). `Material.AIR.density()` gives you the density of air.

<details>
<summary>The answer</summary>

50.6 m/s, or 182 km/h. Real skydivers who fall flat on their belly go about 200 km/h, so you are close.

</details>

## Step 2: how big?

How big must the parachute be to land safely? Give the diameter. Let your program try: start small, and make it 10 centimeters larger each time.

<details>
<summary>Hint</summary>

You need a method that calculates the area of a circle from its diameter. In DJUnits, `diameter.multiply(diameter)` is an `Area`, and `scaleBy(Math.PI / 4)` makes it a circle.

</details>

<details>
<summary>The answer</summary>

6.9 meters. Was that your guess? Let's take one of 7 meters in the next steps.

</details>

## Step 3: the whole jump

Now simulate the jump, in steps of 0.01 seconds. You open the parachute at a height that you can choose. Let it open at once, in the same step.

When do you land, and how fast, if you open it at 500 meters? And if you never open it?

<details>
<summary>Hint</summary>

In every step:

1. Calculate the drag of your body. Is the parachute open? Then add the drag of the parachute. `Fluids.drag` does both.
2. The acceleration is gravity minus *drag ÷ mass*. `PhysicalConstants.EARTH_GRAVITY` gives you the gravity.
3. Change the speed, the height and the time.

</details>

<details>
<summary>The answer</summary>

| | You land after | With |
|---|---|---|
| Never open | 23 seconds | 50.6 m/s |
| Open at 500 m | 116 seconds | 4.9 m/s |

</details>

## Step 4: ouch!

You land softly, so is everything all right? Your simulation also knows what you *feel*. If the air pushes as hard as your own weight, you feel normal, as if you stand on the ground. If it pushes twice as hard, you feel twice as heavy.

Calculate in every step how many times your own weight you feel: *drag ÷ weight*. What is the highest number during the jump?

<details>
<summary>The answer</summary>

More than 100 times your own weight! For a moment, it is as if you weigh 8500 kg. In a wild roller coaster you feel about 4 times your weight, and that is already a lot.

So a parachute that opens at once saves you from the ground, but not from the parachute.

</details>

## Step 5: slowly

That is why real parachutes are made to open slowly. Change your simulation: the parachute now takes 3 seconds to open. After 1 second, a third of its area is open.

1. What is the highest load now?
2. What is the lowest height at which you can open it, and still land safely? Let your program search.

<details>
<summary>Hint</summary>

You have to remember *when* you opened the parachute. Then *time since opening ÷ 3 seconds* tells you which part is open. It can't get more than 1.

</details>

<details>
<summary>The answer</summary>

1. About 7 times your own weight. Not nice, but only for a moment.
2. About 47 meters. At that height, you are less than a second away from the ground!

If you open it 10 meters lower, you land at 8 m/s, or 29 km/h. Real skydivers must open their parachute hundreds of meters higher: at 760 meters or more, and students at more than 900. If something goes wrong, they still have time for their second one.

</details>

## Step 6: draw it

Draw your speed at every height, with [`SimpleChart`](../../drawing_a_chart.md): without a parachute, opened at 500 meters, and opened as late as possible. [Choose km/h](../../drawing_a_chart.md#choosing-names-and-units) for the speed: that is easier to imagine.

<details>
<summary>What the chart should look like</summary>

![Three lines. The speed goes up to 182 km/h, and drops to 18 when the parachute opens](parachute_chart.png)

Read it from the right to the left, because you start at 1000 meters. The lines go down very steeply when the parachute opens.

</details>

## Step 7: see it

Show the same three jumps next to each other, with [`SimpleAnimation`](../../making_an_animation.md). The longest jump takes almost two minutes, so play it 10 times as fast.

Look at the marks of the jumper who opens the parachute at 500 meters. Below 400 meters, they are all equally far apart. What does that tell you? And can you calculate the speed from them?

<details>
<summary>The answer</summary>

![After 60 seconds, two jumpers are on the ground. The third one hangs below a parachute, at about 240 meters](parachute_animation.png)

The speed doesn't change anymore: this is the terminal speed, now with a parachute. There are 49 meters between two marks, and 10 seconds. So the speed is 4.9 m/s.

</details>

## How sure is this?

**From real sources:** the density of the air, and the heights at which real skydivers open their parachute.

**Our choice:** your weight and your size, the drag coefficients, and the 3 seconds. For a parachute we took 1.4. NASA uses about 1.75 for the parachute of a model rocket. With that number, yours can be smaller.

**Left out:**

- **Thinner air.** At 1000 meters, the air is about 10% thinner than on the ground. So high up, you fall about 5% faster than your program says.
- **How a parachute opens.** Ours opens evenly. A real one opens in jerks, so for a moment the load can be higher than 7 times your weight.
- **The wind,** which takes you with it. And most skydivers now have a parachute that is not round. It works like a wing, and they can steer it.

So the size of about 7 meters is a good estimate. But never use the 47 meters: that only works if nothing goes wrong, and nobody is a second too late.

## Extra challenges

- **Two people** jump together with one parachute, 160 kg in total. Guess first: must it be twice as wide? And for an elephant of 4000 kg?
- **On Mars,** the air is very thin: about 0.02 kg/m³. How wide must your parachute be there? And what about the Moon?
- **Check your simulation:** make the steps 10 times as small. Which answers change, and how much?

<details>
<summary>The answers</summary>

- No, only 1.4 times as wide: 9.7 meters. It needs twice the *area*. The elephant is 50 times as heavy as you, and needs about 48 meters.
- On Mars, about 33 meters, although you weigh less there. On the Moon a parachute doesn't work at all, because there is no air. That is why you need an engine to [land on the Moon](../../level-3/1_land_on_the_moon/land_on_the_moon.md).
- They hardly change, so the steps were small enough. It is good to check this for every simulation that you write.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The density of air:** the International Standard Atmosphere, at sea level and 15 degrees.
- **The speed of a skydiver:** [Terminal velocity](https://en.wikipedia.org/wiki/Terminal_velocity) on Wikipedia.
- **What you feel in a roller coaster:** [g-force](https://en.wikipedia.org/wiki/G-force) on Wikipedia.
- **When skydivers open their parachute:** the [safety rules](https://www.uspa.org/sim/2-1) of the American skydivers: 2500 feet, and 3000 feet for students.
- **The drag of a parachute:** [NASA](https://www.grc.nasa.gov/WWW/k-12/VirtualAero/BottleRocket/airplane/rktvrecv.html), about model rockets.
- **The air on Mars:** the [fact sheet](https://nssdc.gsfc.nasa.gov/planetary/factsheet/marsfact.html) of NASA. It changes with the seasons, and 0.02 kg/m³ is inside that range.

**Next:** [Lift a car by yourself](../4_lift_a_car_by_yourself/lift_a_car_by_yourself.md).
