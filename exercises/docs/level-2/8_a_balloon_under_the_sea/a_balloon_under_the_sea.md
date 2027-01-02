# A balloon under the sea

**You take a balloon with you into the sea. It pulls you up, of course. But at some depth it changes its mind, and sinks by itself. Where?**

![A balloon of 5 liters at the surface is smaller at 10 meters, and even smaller at 30 meters](balloon.svg)

- **Level:** 2, from about 15 years old
- **Physics:** pressure, Boyle's law and floating
- **Java:** small methods that build on each other, and a clever way to search
- **You get:** an empty file

**Guess first:** you tie a bag of stones to a balloon with 5 liters of air. Near the surface, the balloon wins easily. At which depth do the stones win? At about 7, 70 or 700 meters?

## The physics: squeezing air

All the water above you presses on you. The deeper you go, the more water there is. You can't squeeze water, but you can squeeze air. Twice the pressure gives half the volume. That is *Boyle's law*:

**volume after = volume before × pressure before ÷ pressure after**

## Step 1: going down

You blow up a balloon until there are 5 liters of air in it, and go down. How big is it at 10, 20, 30 and 40 meters? Seawater has a density of 1025 kg/m³. The air at the surface has a pressure of 1 atmosphere (`Pressure.Unit.atm`).

Look in [`Fluids`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/matter/Fluids.java) and [`Gases`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/matter/Gases.java), and read the comments well. What presses on the balloon, besides the water?

We forget the rubber of the balloon, which presses a little bit as well.

<details>
<summary>Is your balloon 10 liters at 5 meters, or infinitely big at the surface?</summary>

Then you forgot the air. The air presses on the sea, and the sea passes that on. So the whole pressure is that of the water *plus* 1 atmosphere.

</details>

<details>
<summary>The answer</summary>

| Depth | Pressure | Volume |
|---|---|---|
| 0 m | 1 atm | 5 L |
| 10 m | 2.0 atm | 2.5 L |
| 20 m | 3.0 atm | 1.7 L |
| 30 m | 4.0 atm | 1.3 L |
| 40 m | 5.0 atm | 1.0 L |

Easy to remember: every 10 meters of seawater press as hard as the whole atmosphere, which is many kilometers high.

</details>

## Step 2: draw it

Draw the volume from 0 to 40 meters, with [`SimpleChart`](../../drawing_a_chart.md). Where does the balloon shrink the fastest?

<details>
<summary>What the chart should look like</summary>

![A line that goes down, steeply at first and then less and less](balloon_chart.png)

Right below the surface. The first 10 meters take away half of the balloon. The next 10 take away only a sixth of it.

</details>

## Step 3: the first rule of diving

A diver at 10 meters breathes air from a bottle. Their lungs are full, with 6 liters. Now they hold their breath, and swim to the surface. How much space does that air want to have?

<details>
<summary>The answer</summary>

12 liters. Lungs can't become that big. They get injured, and that can kill you. That is why every diver learns first: **never hold your breath, and always keep breathing.**

It's most dangerous close to the surface, because there the volume changes the fastest. And what if you take a breath at the surface, dive, and come up again? Then it's no problem. Your lungs only get back to the size they had.

</details>

## Step 4: the point of no return

Tie a bag of stones to the balloon. Under water, the stones pull down with a force of 30 N. The balloon pulls up.

1. How hard does the balloon pull up, just below the surface? Who wins?
2. At which depth do both pull equally hard?

You could make a formula for the second question, but let your program search for it. Walking down in steps of a millimeter works, but there is a smarter way. Do you know the game "guess my number, from 1 to 100"? What is your first guess?

<details>
<summary>Hint: which method?</summary>

`Fluids.buoyancy` tells you how hard something is pushed up. It needs the volume at that depth, and you have a method for that.

</details>

<details>
<summary>Hint: the smart way</summary>

Guess the middle: 50. "Lower" or "higher" then throws away half of all numbers at once.

Here, you begin with everything between 0 and 40 meters. Take the middle. Does the balloon still go up there? Then the point is deeper. Otherwise, it's less deep. Either way, half is left. Repeat that until what is left is smaller than a millimeter. How many rounds does it take?

This is called a *binary search*, or *bisection*. You can use it as long as you know which half to keep.

</details>

<details>
<summary>The answer</summary>

1. With 50 N, so the balloon wins easily.
2. At 6.8 meters. Was your guess close? It takes only 16 rounds to find it, instead of 6800 steps.

</details>

What happens if you let go a bit above that point? And a bit below it?

<details>
<summary>The answer</summary>

Above it, the balloon goes up. It gets bigger, so it goes up faster and faster. Below it, the balloon sinks. It gets smaller, so it sinks faster and faster. It never comes back by itself.

It's like a ball on the top of a hill: it can lie still there, but the smallest push decides where it goes.

</details>

You can try this at home, without a sea. Fill a plastic bottle to the top with water. Put in something with a bit of air in it that only just floats, such as a closed sachet of ketchup, or a piece of a straw with some clay. Close the bottle, and squeeze it. This is called a *Cartesian diver*.

## Step 5: how long does the bottle last?

A diving bottle has a volume of 12 liters. The air in it has a pressure of 200 bar, and the diver goes up when 50 bar are left. The diver breathes 15 liters every minute, always with the pressure of the water around them. How long can they stay at 0, 10, 20, 30 and 40 meters?

<details>
<summary>Hint</summary>

Don't count liters, because they change. Count the air itself: `Gases.amount` tells you how much there is, in mole. How much is in the bottle, how much must stay in it, and how much goes into one breath of 15 liters? The temperature doesn't matter, as long as you use the same one everywhere.

</details>

<details>
<summary>The answer</summary>

| Depth | Time |
|---|---|
| 0 m | 118 minutes |
| 10 m | 59 minutes |
| 20 m | 40 minutes |
| 30 m | 30 minutes |
| 40 m | 24 minutes |

The same 15 liters hold more air when you are deeper. Real divers stay even shorter: they also have to go up slowly, and there are other dangers that we didn't calculate.

</details>

## How sure is this?

**From real sources:** the density of seawater, and Boyle's law.

**Our choice:** a balloon of 5 liters, the stones, 6 liters of air in the lungs, and the numbers of the diving bottle.

**Left out:**

- **Cold water.** Cold air takes less space. If you fill the balloon at 25 degrees and the sea is 15 degrees, the point of no return is at 6.2 meters instead of 6.8.
- **The rubber.** It squeezes the air as well, but in a party balloon by less than 5%. That moves the point by less than a meter.
- **Waves.** They lift the water above you up and down, so the pressure changes all the time. Near the point of no return, that can decide where the balloon goes.

So the point is somewhere between 6 and 8 meters. And this exercise is not a diving course: a real diver uses tables or a computer, and never dives alone.

## Extra challenges

- **Cold water:** you fill the balloon in the sun, at 25 degrees. The water at 10 meters is 5 degrees. How big is the balloon there?
- **How heavy is air?** One mole of air weighs 29 grams. How much does the air in a full bottle weigh?
- **The deepest place** in the sea is almost 11 kilometers deep. How big is your balloon there? Calculate its density as well. Can you believe that?

<details>
<summary>The answers</summary>

- 2.3 liters instead of 2.5. First calculate how much air is in it, and then use `Gases.volume`.
- 2.9 kilograms. So an empty bottle floats better than a full one.
- 4.6 cm³, about a teaspoon. The 5 liters of air weigh 6 grams, so it would be heavier than water! You can't believe it. Boyle's law works as long as there is a lot of space between the particles of the air. Here, they almost touch each other, and then they can't be squeezed that easily anymore.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The density of seawater:** [Seawater](https://en.wikipedia.org/wiki/Seawater) on Wikipedia.
- **Squeezing air:** [Boyle's law](https://en.wikipedia.org/wiki/Boyle%27s_law) on Wikipedia.
- **The rubber of a balloon:** [a calculation](https://journals.le.ac.uk/index.php/pst/article/view/2439) by students of the University of Leicester.
- **The diving bottle:** [Diving cylinder](https://en.wikipedia.org/wiki/Diving_cylinder) on Wikipedia. We rounded the numbers.
- **The deepest place:** [Challenger Deep](https://en.wikipedia.org/wiki/Challenger_Deep) on Wikipedia: about 10,935 meters.
- **The bottle with ketchup:** [Cartesian diver](https://en.wikipedia.org/wiki/Cartesian_diver) on Wikipedia.

**Next:** [Dry a lake with windmills](../9_dry_a_lake_with_windmills/dry_a_lake_with_windmills.md).
