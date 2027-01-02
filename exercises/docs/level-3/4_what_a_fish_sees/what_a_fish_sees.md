# What a fish sees

**A fish looks up, and sees the whole world in one round window. Where are you in that window? And how does light know the fastest way?**

![Light goes from the eyes of a person to a fish, and bends where it enters the water](fish.svg)

- **Level:** 3, from about 17 years old
- **Physics:** refraction, and the principle of the fastest way
- **Java:** two completely different ways to search, which must find the same answer
- **You get:** an empty file. You design the program yourself

**Guess first:** you stand next to a pond, and a fish looks at your face. Does it see your face lower than it really is, higher, or exactly where it is?

It helps if you have done [A balloon under the sea](../../level-2/8_a_balloon_under_the_sea/a_balloon_under_the_sea.md) first. There you learned a smart way to search.

## The physics: light bends

Light is 1.33 times as slow in water as in air. That number is the *refractive index* of water. Where light enters the water, it changes direction. *Snell's law* tells you how much:

**1 × sin(angle in air) = 1.33 × sin(angle in water)**

Take care: you measure these angles from the line that stands *straight up* on the water, not from the water itself. Light that comes straight from above has an angle of 0, and doesn't bend.

The class [`Light`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/waves/Light.java) in the library knows this law.

## Step 1: the window

Light that comes in almost flat over the water has an angle of 90 degrees in air. What is its angle in water? All light from above the water is within that angle. So a fish sees everything above the water in a round window.

1. How many degrees wide is the window?
2. The fish is 1 meter deep. How wide is the window at the surface? And if the fish is 3 meters deep?

What does the fish see *outside* the window?

<details>
<summary>Hint</summary>

Look for `Light.criticalAngle`. The window goes to both sides.

</details>

<details>
<summary>The answer</summary>

1. 97.5 degrees. Without water, everything from horizon to horizon would be 180 degrees wide. So the world is squeezed together, like in a fisheye lens. Now you know where that name comes from!
2. 2.28 meters, and 6.8 meters. The angle stays the same, but the window gets wider.

Outside the window, the surface is a mirror. There, the fish sees the bottom, and perhaps itself.

</details>

## Step 2: find the way

You stand at the edge of a pond. Your eyes are 1.6 meters above the water. The fish is 1 meter deep, and 4 meters away from you, measured along the surface.

At which point does the light from your eyes to the fish enter the water?

There is no simple formula for this. But you can check a guess: if the light enters at *this* point, where does it arrive? In front of the fish, or behind it? Make a program that finds the point to within a millimeter.

How many degrees from straight up does the fish see your eyes? And how many would it be without refraction?

<details>
<summary>Hint: from a point to an angle</summary>

Draw a triangle. The angle from the line that stands straight up has the tangent "sideways ÷ height". `Math.atan2(sideways, height)` gives you the angle, in radians.

</details>

<details>
<summary>Hint: how to search</summary>

Enter further away, and the light also arrives further away. So you know which half to keep, and a binary search works.

</details>

<details>
<summary>The answer</summary>

At 3.10 meters from you, so 90 centimeters before the fish. The fish sees your eyes at 41.9 degrees from straight up. Without refraction, it would be 57.0 degrees. So to the fish, you seem to stand higher, like a giant who leans over the pond.

</details>

## Step 3: light is in a hurry

Forget Snell's law. Here is a completely different idea, which Pierre de Fermat had in 1662:

**Light takes the way that takes the least time.**

Think of a lifeguard on the beach, who sees somebody in trouble in the sea. Running is faster than swimming. So the lifeguard doesn't take the straight line, but runs a bit further along the beach, to swim less.

Write a second method that finds the point where the light enters the water. This one may not use any angles or sines. It only calculates how long a way takes, and searches for the shortest time.

Does it find the same point?

<details>
<summary>Hint: the time</summary>

Pythagoras gives you the distance in air, and the distance in water. The speed of light in water is `Constants.LIGHTSPEED` divided by 1.33.

</details>

<details>
<summary>Hint: how to search for the lowest point</summary>

In a valley, you can't say "too far" at one point. But if you look at *two* points, then the lowest place can't be on the other side of the highest of the two.

So take two points, at 1/3 and 2/3 of what is left. Which one takes more time? Throw away the part behind that one. Repeat it.

</details>

<details>
<summary>How precise can you search?</summary>

Not as precise as with Snell's law, but far better than a millimeter. At the bottom of a valley, it is almost flat. If both points are extremely close to it, the difference in time is so small that a `double` can't see it anymore.

</details>

<details>
<summary>The answer</summary>

Yes, the same point: 3.10 meters. Is that a coincidence? Try other distances and depths. It always works. Snell's law and Fermat's idea are two ways to say the same thing.

The straight line takes 0.33 nanoseconds longer. The whole way takes only 17.6 nanoseconds.

How does the light know the fastest way *before* it leaves? That question has puzzled people for centuries. Today's answer: light is a wave, and takes all ways at once. Only around the fastest way do the waves arrive together. Everywhere else, they cancel each other out.

</details>

## Step 4: now you look at the fish

Light can go the same way back. So you see the fish through that same point in the surface. But you don't know that the light was bent. You think that the fish is straight ahead.

1. How deep does the fish *seem* to be? Follow the straight line from your eyes through that point, until you are above the real fish.
2. You want to catch it with a spear. Do you aim at the fish that you see, above it, or below it?
3. And if you have a laser instead of a spear?

<details>
<summary>The answer</summary>

1. 46 centimeters, and it is really 1 meter deep.
2. Below it. A spear goes straight, so you have to aim at where the fish really is.
3. Straight at the fish that you see! The light of the laser bends in exactly the same way as the light from the fish.

</details>

Some fish have this problem too. An archerfish spits water at insects above the surface, up to 3 meters high. It looks through the water, and still hits almost every time. It corrects for refraction, without knowing what a sine is.

## Step 5: draw the window

Draw where the fish sees things that are 0 to 90 degrees above the horizon, with [`SimpleChart`](../../drawing_a_chart.md). On the other side, put how many degrees from straight up the fish sees them. Draw a second line for a world without water.

Then look at the lowest 10 degrees above the horizon. That is where trees, houses and people are. How much space do they get in the window? And how much do the highest 10 degrees get?

<details>
<summary>What the chart should look like</summary>

![A straight line from 90 to 0 degrees for a world without water, and a bent line from 48.8 to 0 degrees for the fish](fish_chart.png)

The lowest 10 degrees get only 1.0 degree, at the very edge of the window. The highest 10 degrees get 7.5. So fishermen who stay low are hard to see.

</details>

## How sure is this?

**From real sources:** the refractive index of water, the two laws, and the archerfish.

**Our choice:** your height, the depth of the fish, and the distance.

**Left out:**

- **Salt.** Our 1.33 is for fresh water. In the sea it is about 1.34, and the window is 96.5 degrees wide instead of 97.5. So that hardly matters.
- **Waves.** We use water that is as flat as glass. Even small waves break up the window.
- **How bright it is.** At the edge of the window, most light bounces off the water. The lowest 10 degrees are not only narrow for the fish, but also dark.
- **Two eyes.** We say how deep the fish *seems* to be: straight above the real fish. With two eyes, you can get another answer.

So your angles are right to about one degree, as long as the water is flat.

## Extra challenges

- **An aquarium:** the light goes from the water through glass, with a refractive index of 1.52, and then into the air. It has an angle of 30 degrees in the water. What is its angle in the air? And if there were no glass?
- **A lamp under water** shines up at an angle of 50 degrees. What does your program say?
- **The edge of the window** has the colors of the rainbow. For red light, the refractive index of water is 1.331, and for violet light 1.339. How wide is the colored edge, in degrees?
- **Make it general:** the light goes through *three* layers, such as air, oil and water. Does your method from step 2 still work? And the one from step 3?

<details>
<summary>The answers</summary>

- 41.7 degrees, with and without glass. A flat window only moves the light a bit to the side.
- It refuses. No light gets out: all of it is reflected back into the water.
- 0.4 degrees: the window ends at 48.7 degrees for red, and at 48.3 degrees for violet.
- The method from step 2 needs only a small change: let the light go through one more layer before you look where it arrives. The method from step 3 now has to search for two points at the same time, and that is a lot harder.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The window:** [Snell's window](https://en.wikipedia.org/wiki/Snell%27s_window) on Wikipedia, also about waves and the dark edge.
- **The fastest way:** [Fermat's principle](https://en.wikipedia.org/wiki/Fermat%27s_principle) on Wikipedia.
- **The archerfish:** [Archerfish](https://en.wikipedia.org/wiki/Archerfish) on Wikipedia.
- **The refractive index of water:** [Optical properties of water and ice](https://en.wikipedia.org/wiki/Optical_properties_of_water_and_ice) on Wikipedia, also for red and violet light. For the sea: [Christopher Parrish](https://research.engr.oregonstate.edu/parrish/node/16), Oregon State University.

**Next:** [Throw a ball around the Earth](../6_throw_a_ball_around_the_earth/throw_a_ball_around_the_earth.md).
