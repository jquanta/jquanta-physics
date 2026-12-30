# What broke the Tacoma Narrows Bridge?

**A new bridge starts to twist in the wind, and an hour later it falls into the water. Many books explain it with resonance. Are they right?**

![The deck of a bridge hangs between two cables, twisted like a seesaw, while a steady wind blows against its side](bridge.svg)

In 1940, the third-longest suspension bridge in the world opened near Tacoma, in the United States. It moved up and down in the wind so much that people called it *Galloping Gertie*.

On 7 November, four months later, the wind was strong but not special. At 10:03 in the morning, the bridge stopped making waves and started to *twist*. One side of the road went up while the other went down, again and again, every 5 seconds. At 11:02, a piece of 180 meters fell into the water, and by 11:10 it was all over. The only victim was a dog, Tubby, who was too scared to let anyone take him out of a car.

A professor filmed it, so you can still watch it. Search for *Tacoma Narrows Bridge collapse*.

- **Level:** 3, from about 17 years old. Step 1 also works from about 13, and steps 2 to 4 from about 15
- **Physics:** frequency, damping, resonance, and flutter
- **Java:** an interface with a lambda, a simulation, a chart and an animation
- **You get:** an empty file. You design the program yourself

**Guess first:** what made the twisting grow: gusts of wind in exactly the right rhythm, whirls of air behind the bridge in the rhythm of the bridge, or the twisting itself?

## The bridge

| | |
|---|---|
| Length between the towers | 853 m |
| Width of the deck | 12 m |
| Height of the steel wall along the deck | 2.4 m |
| Wind that morning | 68 km/h |
| The waves, before 10:00 | 36 per minute |
| The twisting, after 10:00 | 12 per minute |
| The largest twist | about 45° |

## Step 1: count and calculate

1. How long does one twist take? What is its frequency, in hertz? And for the waves?
2. At a twist of 45°, how much higher is one side of the road than the other?
3. How fast does the edge of the road move at most, in km/h?

<details>
<summary>Hint for 3</summary>

For something that swings, the top speed is 2π × frequency × how far it swings. For a twist, use radians: that gives a top speed in radians per second. Multiply it by half the width.

</details>

<details>
<summary>The answer</summary>

1. The twist takes 5 seconds, so 0.20 Hz. A wave takes 1.67 seconds, so 0.60 Hz.
2. 8.5 meters. The history of the bridge says 28 feet, and that is 8.5 meters as well.
3. 21 km/h. Now imagine that you have to walk there.

</details>

## Step 2: a bridge that calms down

Without wind, a twisted bridge swings back, too far, and back again. Every swing is a bit smaller. That is *damping*: the steel and the cables lose energy.

For every step in time:

**angular acceleration = −ω² × twist − 2 × damping × ω × angular velocity**

Here ω = 2π × frequency. We say that the damping of this bridge is 0.005, a small number. With a damping of 1, it would stop without swinging once.

Start with a twist of 10°, and simulate in steps of 0.01 seconds. How long does it take until the swings are only 5°?

<details>
<summary>Hint</summary>

```java
record Deck(Duration time, Angle twist, AngularVelocity turning) {

    Deck next(Bridge bridge) {
        // First the new angular velocity, then the new twist
    }
}

interface Bridge {
    AngularAcceleration acceleration(Deck deck);
}
```

In every step of this exercise, only the `Bridge` changes. A lambda is enough for each.

How large is a swing, when you are somewhere in the middle of it? Use Pythagoras: √(twist² + (angular velocity ÷ ω)²), in radians.

</details>

<details>
<summary>The answer</summary>

110 seconds, or 22 swings. This bridge doesn't calm down quickly, but it does calm down.

</details>

## Step 3: push it with a rhythm

Now something pushes the bridge, left, right, left, right. Add this to the angular acceleration:

**push × sin(2π × rhythm × time)**, with push = 1° × ω²

If you pushed like that without a rhythm, just steadily, the deck would twist by 1°. Try a rhythm of 0.10, 0.15, 0.19, 0.20, 0.21, 0.25 and 0.40 Hz. Wait 25 minutes. How far does the deck twist then? Do it again with a damping of 0.02 and 0.1.

<details>
<summary>The answer</summary>

| Rhythm | Damping 0.005 | Damping 0.02 | Damping 0.1 |
|---|---|---|---|
| 0.10 Hz | 1.3° | 1.3° | 1.3° |
| 0.15 Hz | 2.3° | 2.3° | 2.2° |
| 0.19 Hz | 10.2° | 9.5° | 4.7° |
| **0.20 Hz** | **100°** | **25°** | **5.0°** |
| 0.21 Hz | 9.7° | 9.0° | 4.3° |
| 0.25 Hz | 1.8° | 1.8° | 1.6° |
| 0.40 Hz | 0.3° | 0.3° | 0.3° |

This is *resonance*. With exactly the right rhythm, a small push becomes enormous. The damping decides how enormous. But look how picky it is: 5% too fast, and the 100° becomes 10°.

(A real bridge never gets to 100°. It breaks before that.)

</details>

## Step 4: does the wind have the right rhythm?

So for resonance, the wind must push 0.20 times per second. The wind was steady, so where does a rhythm come from?

From the bridge itself. Behind the flat steel wall, the air makes *vortices*: whirls that let go at the top, then at the bottom, then at the top. The same thing makes a flag wave behind its pole. For this bridge:

**vortices per second = 0.11 × speed of the wind ÷ height of the wall**

1. How many vortices per second were there that morning?
2. How far would they twist the bridge, in your simulation of step 3?
3. How fast must the wind be to get the rhythm of the twisting? And the rhythm of the waves?

So: was it resonance?

<details>
<summary>The answer</summary>

1. 0.87 per second. That is more than four times too fast.
2. 0.06°. You wouldn't even see it.
3. For the twisting, 16 km/h: a gentle breeze. For the waves, 47 km/h.

So **the twisting was not resonance with the vortices**. If it was, the bridge would twist in a gentle breeze, and not in a strong wind. It did the opposite.

The *waves* are another story. Their rhythm is much closer to that of the vortices, and scientists think that the vortices did cause them. The waves shook the bridge for four months. They didn't break it.

</details>

## Step 5: the bridge pushes itself

Here is what really happened. When the deck twists, the wind hits it from another side, and makes a large vortex over it. That vortex pushes the deck further in the way it is *already turning*. So the wind doesn't need a rhythm. The bridge makes the rhythm, and the wind follows. This is called *flutter*.

In your simulation, that is a small change with a big effect. The wind takes away some of the damping:

**damping in the wind = 0.005 × (1 − wind ÷ critical wind)**

For a deck like this one, the critical wind is about 4 × frequency × width.

1. What is the critical wind, in km/h?
2. What is the damping at 68 km/h? What does that mean?
3. Start with a tiny twist of 1°, and let the wind blow. How large are the swings after 5 and 10 minutes?

<details>
<summary>The answer</summary>

1. 35 km/h.
2. −0.0048. It is *below zero*! Every swing now gets energy instead of losing it.
3. 6° and 38°. The swings grow, faster and faster. And in this simulation, they never stop growing.

</details>

## Step 6: why 45 degrees, and not 400?

Nothing grows forever. When the deck is twisted far, the wind can't get a grip on it anymore. So we make the help of the wind smaller:

**damping in the wind = 0.005 × (1 − wind ÷ critical wind × (1 − (twist ÷ 26°)²))**

Let it blow for an hour with 20, 30, 40, 50, 68 and 80 km/h, and always start at 1°. Draw the size of the swings in a [chart](../../drawing_a_chart.md).

<details>
<summary>The answer</summary>

| Wind | 10° after | After an hour |
|---|---|---|
| 20 km/h | never | 0° |
| 30 km/h | never | 0.1° |
| 40 km/h | 41 minutes | 17° |
| 50 km/h | 14 minutes | 29° |
| **68 km/h** | **6.4 minutes** | **36°** |
| 80 km/h | 4.7 minutes | 39° |

![Four lines. With a wind of 30 km/h, the twist dies out. With 40, 50 and 68 km/h it grows, first slowly and then fast, and the strongest winds end at the largest twist](bridge_chart.png)

See the difference with resonance? There, only one rhythm is dangerous. Here, *every* wind above the critical wind is dangerous, and more wind is worse.

The steel couldn't take these swings for an hour. The cables that held the deck broke, and the road fell.

</details>

Now watch it, with [`SimpleAnimation`](../../making_an_animation.md). Show the two edges of the deck as two balls, 12 meters apart.

## How sure is this?

- **Measured:** the size of the bridge, the wind, the 12 twists per minute and the 28 feet.
- **From scientists:** the rule of 4 × frequency × width, and that the twisting was flutter. How the air does it exactly is still studied, and new articles appear.
- **Our choice:** a damping of 0.005, and the 26° at which the wind lets go. We chose the 26° so that the swings end near 35°.
- **Too simple:** the real bridge went from almost nothing to 45° in about 4 minutes. Ours needs more than 10 for 30°. So the real wind helped more than our formula says.
- **Left out:** why it started that morning. Our formula says that 35 km/h is enough, but the bridge had seen stronger winds before, and then it only made waves. Shortly after 10:00, a clamp slipped that held a cable in the middle of the bridge. That helped the waves to turn into twisting.

## Extra challenges

- **Save the bridge.** It was designed for a wind of 160 km/h. Which frequency must the twisting have, so that the critical wind is 160 km/h? The frequency grows with the square root of the stiffness. How many times as stiff must the bridge be?
- **A wider bridge.** Or you make the deck wider. Which width would do the same, if the frequency stays 0.20 Hz? Why is that not a good plan?
- **A damper.** Engineers sometimes hang a heavy, slow weight in a tower or a bridge. Give your bridge a damping of 0.02, while the wind takes away just as much as before. What happens to the critical wind?

<details>
<summary>The answers</summary>

- 0.93 Hz, so 21 times as stiff. The new bridge of 1950 got an open frame of steel instead of a flat wall, and openings in the road, so the wind can blow through it.
- 56 meters, 4.6 times as wide. All that extra steel makes the bridge much heavier and more expensive, and the cables and towers must carry it.
- It goes up from 35 to 138 km/h. Four times as much damping needs four times as much wind. That morning, the wind was only 68 km/h, so the bridge would not have started to twist.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The morning of the collapse, the wind and the 28 feet:** [the collapse](https://wsdot.wa.gov/TNBhistory/collapse.htm), and [why it failed](https://wsdot.wa.gov/tnbhistory/bridges-failure.htm), with the clamp that slipped, by the Washington State Department of Transportation.
- **The size of the bridge:** [Tacoma Narrows Bridge (1940)](https://en.wikipedia.org/wiki/Tacoma_Narrows_Bridge_(1940)), and the new one: [Tacoma Narrows Bridge](https://en.wikipedia.org/wiki/Tacoma_Narrows_Bridge), both on Wikipedia.
- **The 12 twists per minute:** [an article in Physics Today](https://physicstoday.aip.org/article/68/11/64/414979), 2015. Many videos on the internet run 1.5 times too fast, so there you count 18.
- **The waves:** [Revisiting Galloping Gertie](https://www.structuremag.org/article/revisiting-the-galloping-gertie/), Structure magazine.
- **The design for 160 km/h:** [A new mathematical explanation of the Tacoma Narrows Bridge collapse](https://web.ma.utexas.edu/mp_arc/c/13/13-25.pdf) by G. Arioli and F. Gazzola. Structure magazine says 120 miles per hour, and that is 193 km/h.
- **The vortices (0.11), the critical wind and the cause of the waves:** [Vertical and torsional vibrations before the collapse of the Tacoma Narrows Bridge in 1940](https://www.cambridge.org/core/services/aop-cambridge-core/content/view/C2CFEF100A9D081515C09310070BEEEB/S0022112022007480a.pdf/vertical-and-torsional-vibrations-before-the-collapse-of-the-tacoma-narrows-bridge-in-1940.pdf), Journal of Fluid Mechanics, 2022.
- **Flutter instead of resonance:** K. Y. Billah and R. H. Scanlan, *Resonance, Tacoma Narrows bridge failure, and undergraduate physics textbooks*, American Journal of Physics, 1991.

**Next:** [The plane that grows](../15_the_plane_that_grows/the_plane_that_grows.md)
