# Lift a car by yourself

**A car weighs 1200 kilograms, and you weigh 50. Can you lift it all alone? Yes, if you are clever.**

![A car on the short end of a lever, and somebody who hangs on the long end](lever.svg)

More than 2000 years ago, Archimedes said: "Give me a place to stand, and I will move the Earth." Was he right? You will find out at the end.

- **Level:** 2, from about 15 years old
- **Physics:** levers, pressure, and why nothing is free
- **Java:** your own `record` with methods, and searching for an answer
- **You get:** the numbers. You decide which methods you need

**Guess first:** the car is on the short end of a beam, 30 centimeters from the point where it turns. You hang on the other end. How long must your side be? 2, 7 or 20 meters?

**Never try this with a real car.** It can slip, and that is deadly. Use a ruler on a pencil, with coins on both ends. One coin at 10 centimeters from the pencil lifts two coins at 5 centimeters.

## The physics: twice as far counts double

A lever turns around a fixed point. How hard something turns it, depends on two things: the force, and the distance to that point. Together they are called the *torque*:

**torque = force × distance**

If both sides have the same torque, the lever is in balance. So you can be 24 times as light as a car, if you are 24 times as far away.

Simon Stevin wrote a whole book about things like this in 1586: *The Principles of the Art of Weighing*.

## Step 1: the car

The whole car rests on one end of the lever, 30 centimeters from the fixed point. What is its torque? Look in the class [`Rotation`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/mechanics/Rotation.java) of the library. `Dynamics.weight` makes a force of a mass.

<details>
<summary>The answer</summary>

About 3530 newton meter.

</details>

## Step 2: you

You hang on the other end with your whole weight. How long must your side of the lever be? Find the method that can tell you, and write a test.

<details>
<summary>The answer</summary>

7.2 meters: 24 times as far as the car, because you are 24 times as light. For your test, you can use two people who weigh the same: then both sides must be equally long.

</details>

## Step 3: the beam itself

We forgot something. The lever is a beam of pine wood, 10 centimeters wide and 20 centimeters high. It has a weight too, and most of it is on your side. So it helps you, and your side can be shorter.

But how much shorter? If the beam is shorter, it also weighs less, so it helps you less. You can't simply calculate one after the other. Let your program search: make your side 1 centimeter longer each time, until you win.

<details>
<summary>Hint</summary>

The weight of one side of the beam acts in the *middle* of that side. The short side is also there, and helps the car a little bit.

For the mass, you need the volume: `Material.PINE.density()` times the width, the height and the length.

</details>

<details>
<summary>The answer</summary>

5.2 meters. The whole beam weighs about 41 kilograms, and does a good part of the work for you.

</details>

## Step 4: nothing is free

You want to lift the car by 10 centimeters. How far do you have to go down?

Also calculate the *work* on both sides, for the lever of step 2 that weighs nothing. Work is force times distance, and `Dynamics.work` knows how. What do you see?

<details>
<summary>The answer</summary>

With the beam of 5.2 meters, you have to go down 1.73 meters. With the lever of 7.2 meters, it is 2.4 meters.

The work is the same on both sides: 1177 joule. A lever doesn't give you energy. You push less hard, but over a longer distance. Every machine that makes you stronger works like this.

</details>

## Step 5: the jack

Nobody carries a beam of 5.5 meters in a car. There is a *jack* instead. Many jacks are filled with oil, and have two pistons: you push a small one down, and a large one lifts the car.

The trick is that the pressure in the oil is the same everywhere:

**pressure = force ÷ area**

The small piston has a diameter of 1 centimeter, and the large one of 5 centimeters. Each push moves the small one down by 5 centimeters. Make a `record Jack`, with methods that tell you:

1. How hard do you have to push?
2. How much does the car go up with one push?
3. How many pushes do you need for 10 centimeters?

<details>
<summary>Hint</summary>

In DJUnits, a `Force` divided by an `Area` is a `Pressure`, and a `Pressure` times an `Area` is a `Force`.

The oil can't disappear. What leaves the small cylinder, must go to the large one, but there it is spread out over a larger area.

</details>

<details>
<summary>The answer</summary>

1. 471 newton. That is a bit less than your own weight, so you can do it by standing on it.
2. 2 millimeters.
3. 50 pushes.

The large piston is 5 times as wide, so it has 25 times the area. You push 25 times less hard, and 25 times as far. Nothing is free here either.

</details>

## Step 6: draw it

Draw how much force you need for a lever between 1 and 12 meters, with [`SimpleChart`](../../drawing_a_chart.md). Forget the weight of the beam. Also draw a line for your own weight. Where do the lines cross?

<details>
<summary>What the chart should look like</summary>

![A line that goes down quickly at first and then more slowly, and crosses the line of your weight](lever_chart.png)

They cross at 7.2 meters: your answer of step 2.

</details>

## How sure is this?

**From real sources:** how heavy and how strong pine wood is, and the laws of the lever and the oil.

**Our choice:** the car, your weight, the beam, and the sizes of the jack.

**Left out:**

- **The beam bends.** Your end hangs about 5 centimeters lower than a stiff beam. That is not much for 5.2 meters.
- **Can the beam break?** The wood at the fixed point is pulled with 5 megapascal, and good pine breaks at about 59. So it can carry you both. But a real beam has knots and cracks, and then it is weaker.
- **Friction.** In a real jack, the oil and the pistons rub. You have to push a bit harder than you calculated.
- **One wheel.** To change a tire, you only lift one corner of the car. That takes much less than 1200 kilograms.

So the lengths are right to within a few percent. The big lesson doesn't depend on any of these: less force always costs more distance.

## Extra challenges

- **Move the Earth:** let's help Archimedes. Put the Earth at 1 meter from the fixed point, and imagine that it has a weight, just like the car. How long must his side be? And how far must he go down to lift the Earth by 1 centimeter? `SolarSystem.EARTH.mass()` helps you, and `Length.Unit.ly` is a light-year.
- **With one hand:** a real jack also has a handle, and that is a lever too. Add it to your `Jack`. How long must it be, if you only want to push with 50 newton?
- **Look around you:** which levers are there in your kitchen, and in your body?

<details>
<summary>The answers</summary>

- His side must be about 12.6 million light-years long. To lift the Earth by only 1 centimeter, he must go down 126,000 light-years. That is further than from one side of our Milky Way to the other! So he was right, but it would take him a very long time.
- It depends on your design. You have to push 9.4 times less hard, so your side must be 9.4 times as long as the other side.
- For example a nutcracker, scissors, a bottle opener and a door handle. In your body, your lower arm is one. But it works the other way around: your muscle is very close to your elbow, so it has to pull much harder than the weight in your hand.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **Archimedes:** [Archimedes](https://en.wikipedia.org/wiki/Archimedes) on Wikipedia. Other writers wrote down his words, long after he lived.
- **The book of 1586:** [Simon Stevin](https://en.wikipedia.org/wiki/Simon_Stevin) on Wikipedia.
- **The wood:** [Eastern White Pine](https://www.wood-database.com/eastern-white-pine/) in The Wood Database, for its strength and for how much it bends. Its density is in [`Material`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/matter/Material.java), from [University Physics](https://openstax.org/details/books/university-physics-volume-1).
- **The jack:** [Jack](https://en.wikipedia.org/wiki/Jack_(device)) on Wikipedia.

**Next:** [Measure gravity with a string](../5_measure_gravity_with_a_string/measure_gravity_with_a_string.md).
