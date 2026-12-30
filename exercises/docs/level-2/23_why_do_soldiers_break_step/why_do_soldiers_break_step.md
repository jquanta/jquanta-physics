# Why do soldiers break step on a bridge?

**Soldiers march in step: left, right, left, right. But when they come to a bridge, they hear an order: break step! Now everybody must walk in their own rhythm. What is the bridge afraid of?**

![Above, a row of soldiers in step on a bridge that swings far up and down. Below, the same soldiers out of step, on a bridge that hardly moves](soldiers.svg)

On 12 April 1831, 74 soldiers came home over a bridge in Broughton, near Manchester. They felt the bridge bounce in the rhythm of their steps. That was fun, so they started to whistle, and stepped even harder. Then they heard a sound like gunshots. A corner of the bridge fell 5 meters down, and about forty men fell with it. Luckily, the water was only 60 centimeters deep. Twenty were injured, and nobody died.

After that, the British army got a new rule: break step on a bridge.

- **Level:** 2, from about 15 years old
- **Physics:** vibrations, damping and resonance
- **Java:** a simulation with small steps, lambdas, and chance
- **You get:** a bridge of our own, and the types of the simulation

**Guess first:** 74 soldiers in step shake a bridge. How much less does it shake when they break step? Half as much, a tenth, or a twentieth?

## The science: a bridge has a rhythm

Push a child on a swing. If you push at the right moment, every time, small pushes make a large swing. That is **resonance**. A bridge is also a kind of swing: if you jump on it once, it goes up and down in its own rhythm.

Nobody measured the rhythm of the bridge in Broughton. So we use a bridge of our own, `OURS`:

| | |
|---|---|
| The mass that moves | 20 tons |
| Its own rhythm | 2 times each second (2 Hz) |
| Damping | 0.5%: it calms down slowly |

People walk with about 2 steps each second. So this is a dangerous rhythm for a bridge.

## Step 1: one soldier

When you walk, you don't push on the ground with your weight all the time. It's a bit more, then a bit less. The change is about 40% of your weight:

**push = 0.4 × weight × sin(2π × rhythm × time)**

Open `exercises/src/main/java/jquanta/physics/exercises/level2/WhyDoSoldiersBreakStep.java`.

1. Finish the method `push`. It gives you a `Push`: something that knows how hard it pushes at every moment. How hard does one soldier push at most?
2. Finish the method `next`, without the weight for now. In every small step, three forces work on the bridge: the push, the stiffness that pulls it back, and the drag that slows it down.
3. Finish the method `largest`: let the simulation run, and remember the highest point. How far does the bridge move with one soldier, after 5, 10, 30 and 60 seconds?

<details>
<summary>Hint for push</summary>

A `Push` has one method, so a lambda is enough:

```java
return time -> most.scaleBy(Math.sin(/* ... */));
```

</details>

<details>
<summary>Hint for next</summary>

```java
double force = push.si - bridge.stiffness() * now.height().si
        - bridge.drag() * now.speed().si;
// First the new speed, then the new height with that new speed
```

</details>

<details>
<summary>The answer</summary>

1. 294 newtons.
2. This one has no answer. The test checks it.
3. The bridge moves more and more:

| After | Up |
|---|---|
| 5 s | 2.4 mm |
| 10 s | 4.3 mm |
| 30 s | 7.9 mm |
| 60 s | **9.1 mm** |

One person, and a bridge of 20 tons moves almost a centimeter! If the soldier just stood there and pushed with those 294 newtons, it would be 0.09 millimeters.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level2/WhyDoSoldiersBreakStepTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: another rhythm

Let the soldier walk a bit slower or faster, for one minute. Try 1.6, 1.8, 1.9, 2.0, 2.1, 2.2 and 2.4 steps each second.

<details>
<summary>The answer</summary>

| Steps each second | Up |
|---|---|
| 1.6 | 0.4 mm |
| 1.8 | 0.9 mm |
| 1.9 | 1.6 mm |
| **2.0** | **9.1 mm** |
| 2.1 | 1.6 mm |
| 2.2 | 0.9 mm |
| 2.4 | 0.4 mm |

Only 5% slower or faster, and it's almost six times less.

</details>

## Step 3: 74 soldiers in step

Now all of them march, exactly together. How far does the bridge go up after 30 seconds? And after 60?

<details>
<summary>The answer</summary>

**58 centimeters**, and 67 after a minute. No bridge like this one survives that. It breaks long before.

</details>

## Step 4: break step!

Now everybody walks in their own way. Scientists once counted the steps of 505 people. On average, it was 1.99 steps each second, and most people were not more than 0.17 away from that.

1. Finish the method `crowd`. Give everybody their own rhythm, `random.nextGaussian(1.99, 0.173)`, and their own moment to start, somewhere in the first second. Add up all pushes.
2. How far does the bridge move with one crowd? Every crowd is different, so take the average of 100 crowds: `brokenStep`.
3. Four times as many people come. How much more does the bridge move?

<details>
<summary>Hint</summary>

Make a list with a `Walker` for everybody. `wave` tells you how hard somebody pushes: 1 is the most, and -1 the least. Add up all waves with a stream:

```java
return time -> most.scaleBy(all.stream()
        .mapToDouble(one -> one.wave(time))
        .sum());
```

</details>

<details>
<summary>The answer</summary>

2. About **3.6 centimeters**, instead of 67. That's 19 times less, with the same people and the same weight.
3. 7 centimeters. Four times as many people, but only twice as much.

</details>

When one soldier pushes down, another one just goes up. Most pushes cancel each other. What is left grows with the *square root* of the number of people, and not with the number itself.

## Step 5: hang a weight below it

You can't give orders to everybody. Is there also something that you can do to the bridge? Yes: hang a heavy weight below it, on a spring. When the bridge goes up, the weight wants to go down, and it pulls the bridge back. A damper between them turns the movement into heat.

`HELP` is such a weight: 400 kilograms, only 2% of the bridge. Its own rhythm is almost the same as that of the bridge.

1. Add the weight to the method `next`. Its spring and its damper pull at the bridge with

   **mass of the weight × (ω² × how much higher the weight is + 2 × damping × ω × how much faster it goes up)**

   with ω = 2π × the rhythm of the weight. The weight itself feels the same force, the other way around.
2. How far does the bridge move now, with 74 soldiers in step?
3. Draw `resonanceChart`. What happens to the peak?

<details>
<summary>What the chart should look like</summary>

![A chart of how far the bridge moves with 74 soldiers in step, for every rhythm. Without the weight, there is a sharp peak of 67 centimeters at 2 steps each second. With the weight, there is only a low hill of about 6 centimeters](resonance_chart.png)

</details>

<details>
<summary>The answer</summary>

2. **6 centimeters**: 11 times less than without the weight.
3. The sharp peak becomes a low, wide hill. There is no dangerous rhythm anymore.

</details>

The tower Taipei 101 has such a weight too, a ball of 660 tons that hangs near the top. It makes the tower move up to 40% less in a storm. You can visit it.

## Step 6: the bridge that made people march

On 10 June 2000, London opened the Millennium Bridge, only for people who walk. About 90,000 of them came on the first day. The bridge started to sway *sideways*, up to 7 centimeters. Two days later, it was closed.

Nobody marched there. The people were just walking. So was it their rhythm?

When a bridge sways a little, you want to keep your balance. So you put your feet a bit wider, without thinking. That gives the bridge a small extra push, exactly in the way it is already moving. So every person takes away a bit of the drag of the bridge. The engineers tested it with more and more people on one part of the bridge. Until about 165 people, almost nothing happened. Then it suddenly began.

**drag that is left = drag × (1 − people ÷ 165)**

1. Finish the method `sway`. The bridge starts with a tiny movement of 1 millimeter, and nobody pushes with a rhythm. How far does it sway after 3 minutes, with 150, 165, 180 and 200 people?
2. Would breaking step help here?
3. The engineers gave the bridge 40 times as much drag, with 37 dampers. How many people does it need now, before it begins?

<details>
<summary>What the chart should look like</summary>

![A chart of the sway in three minutes. With 150 people, it dies out. With 165, it stays at 1 millimeter. With 180 it grows to 8 millimeters, and with 190 to 34](sway_chart.png)

`swayChart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

1. Above 165 people, the bridge sways more and more:

| People | After 3 minutes |
|---|---|
| 150 | 0.1 mm |
| 165 | 1.0 mm |
| 180 | 8.4 mm |
| 200 | **141 mm** |

2. **No.** The people were already out of step. The drag is below zero, so every small movement grows by itself.
3. 6,600 people. So many don't fit on it: it was very full with 2,000.

</details>

So there are two different dangers. Against the first one, you can break step. Against the second one, you need a better bridge. After almost two years, the Millennium Bridge opened again, and it doesn't wobble anymore.

## What it means for people

Was it really the marching in Broughton? It was the last push. But when people investigated the bridge, they found a bolt that was badly made. There was only one, where there should have been two. An engineer had warned about those chains three years before. He asked for a test, and nobody did it. The bridge would have broken one day anyway.

Breaking step isn't enough either. In 1850, 483 soldiers walked over a bridge in Angers, in France, in a storm. They had the order to break step. But the bridge was swaying, and everybody tried to keep their balance in the same way. The cables were rusty, in a place that nobody could see. The bridge fell, and 226 people died.

Today, engineers know the rhythm of a bridge before they build it. The same is true for the stands of a stadium. When people jump to music, they do it 2 or 3 times each second. So a stand must have a rhythm that is a lot faster.

## How sure is this?

- **From real sources:** the stories, the 40% of your weight, the steps of 505 people, and the mass, the drag and the 165 people of the Millennium Bridge.
- **Our choice:** our own bridge, with its 20 tons, its 2 Hz and its 0.5%. For steel bridges for people, 0.2% to 0.4% is normal, and for concrete ones about 1%.
- **Too simple:** all our soldiers stand in the middle of the bridge, for a minute. Real soldiers walk on. Near the ends, their steps move the bridge much less.
- **Still studied:** scientists long thought that the people on the Millennium Bridge first fell into step, and that the sway came from that. Newer research says that it's the other way around: first the bridge sways, and then some people fall into step.
- **Left out:** people who stop walking when the bridge moves too much. That's what happened in London. So the sway didn't grow forever.

## Extra challenges

- **How long is safe?** After how many seconds have the 74 soldiers moved the bridge by 10 centimeters?
- **A lazy weight.** Give `HELP` a rhythm of 1.5 Hz instead of 1.96. Does it still help?
- **A concrete bridge.** Give our bridge a damping of 1.3%. How far do the 74 soldiers move it in a minute?

<details>
<summary>Some answers</summary>

- **How long is safe?** 2.8 seconds.
- **A lazy weight:** yes, but not nearly as well. The bridge moves 23 centimeters instead of 6.
- **A concrete bridge:** 26 centimeters.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The bridge in Broughton:** [Broughton Suspension Bridge](https://en.wikipedia.org/wiki/Broughton_Suspension_Bridge), and **the one in Angers:** [Angers Bridge](https://en.wikipedia.org/wiki/Angers_Bridge), both on Wikipedia.
- **How people walk and jump, the 505 people, and the damping of real bridges:** S. Živanović and others, [Vibration serviceability of footbridges under human-induced excitation](https://wrap.warwick.ac.uk/id/eprint/40683/1/WRAP_Zivanovic_0872117-es-211211-2005_jsv_sz.pdf), 2005.
- **The Millennium Bridge, its mass and its drag:** I. Belykh and others, [Emergence of the London Millennium Bridge instability](https://pmc.ncbi.nlm.nih.gov/articles/PMC8664840), Nature Communications, 2021. The 165 people: [Foot force models of crowd dynamics on a wobbly bridge](https://arxiv.org/pdf/1610.05366).
- **The first day and the 7 centimeters:** [Millennium Bridge, London](https://en.wikipedia.org/wiki/Millennium_Bridge,_London) on Wikipedia, and [the article of its engineers](https://ingenia.org.uk/articles/stabilising-the-london-millennium-bridge/) in Ingenia.
- **40 times as much drag:** [the company that made the dampers](https://www.taylordevices.com/wp-content/uploads/66-Damper-Retrofit-of-London.pdf).
- **Taipei 101:** [Business Insider](https://ca.news.yahoo.com/660-ton-pendulum-protects-taiwans-180430672.html).

**More structures:** [What broke the Tacoma Narrows Bridge?](../../level-3/14_what_broke_the_tacoma_narrows_bridge/what_broke_the_tacoma_narrows_bridge.md), about a wind that makes a bridge twist, without any rhythm.

**Next:** [How do you build a dome with nothing below it?](../24_how_do_you_build_a_dome_with_nothing_below_it/how_do_you_build_a_dome_with_nothing_below_it.md)
