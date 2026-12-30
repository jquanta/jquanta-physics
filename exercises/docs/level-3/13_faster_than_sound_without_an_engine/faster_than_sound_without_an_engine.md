# Faster than sound, without an engine

**A man steps out of a balloon, 39 kilometers high. Can he fall faster than sound? And what stops him?**

![A man in a white suit falls from a balloon, through a black sky that turns blue. He passes Mach 1 at 33.6 km, reaches 1,357 km/h at 27.5 km, and is slower than sound again at 21 km](jump.svg)

On 14 October 2012, Felix Baumgartner stood on a small step outside his capsule. Below him was New Mexico, and above him the sky was black. He wore a pressure suit, because the air up there is so thin that you can't live in it. Then he let himself fall.

He had no engine and no wings. Even so, he became the first person to break the sound barrier with only his body. And the strange thing is: he was the fastest when he was still 28 km high. After that, he only went slower.

- **Level:** 3, from about 17 years old. Steps 1 and 2 also work from about 13, and steps 3 and 4 from about 15
- **Physics:** free fall, the density of the air, air drag, the speed of sound
- **Java:** a record, a simulation with small steps, streams, and charts
- **You get:** an empty file and the numbers of the real jump. You design the program yourself

**Guess first:** when does the air brake him the hardest: before he reaches his top speed, at his top speed, or after it?

## The real jump

| | |
|---|---|
| Height of the jump | 38,969.4 m |
| Free fall, until the parachute | 36,402.6 m |
| Time of the free fall | 4 minutes and 20 seconds |
| Mass, with suit and parachutes | 118 kg |
| Faster than sound | from 34 until 64 seconds after the jump |
| Top speed | 1,357.6 km/h, after 50 seconds, at 27.8 km |

Don't use the time of the fall and the last two lines in your program. You use them to check it.

## Step 1: without air

**Guess first:** how long does it take to reach 1,357.6 km/h, when nothing slows you down: about 20, 40 or 60 seconds?

Then let your jumper fall without air, in steps of 0.01 seconds. Gravity is a bit weaker up there. `Gravitation.surfaceGravity` can tell you how much: use the mass of the Earth, and the radius of the Earth plus the height.

1. When does he reach the real top speed?
2. How fast is he after 50 seconds?
3. How fast is he when the parachute must open?

<details>
<summary>The answer</summary>

Gravity is 9.70 m/s² at the start, instead of 9.81.

1. After 38.9 seconds. In the real jump, it took 50.
2. 1,749 km/h. The real speed was 1,357.6 km/h.
3. 3,034 km/h, after only 87 seconds. In reality, he fell for more than four minutes.

So there was air. But for the first half minute, you hardly notice it.

</details>

## Step 2: how fast is sound?

"The speed of sound" is not one number. Sound goes slower in cold air. `Atmosphere.speedOfSound` knows how fast it goes at every height.

Print it for 39, 30, 20, 11 and 0 km. Print the density of the air as well, as a part of the density at sea level. Where is it the easiest to go faster than sound?

<details>
<summary>The answer</summary>

| Height | Speed of sound | Density of the air |
|---|---|---|
| 39 km | 1,136 km/h | 0.4% |
| 30 km | 1,086 km/h | 1.5% |
| 20 km | 1,062 km/h | 7.3% |
| 11 km | 1,063 km/h | 30% |
| 0 km | 1,225 km/h | 100% |

High up. The air is very thin there, so it hardly brakes. And the speed of sound is lower than on the ground.

</details>

## Step 3: add the air

The air pushes back with:

**drag = ½ × density of the air × speed² × drag area**

The *drag area* is the area that the air feels, times the drag coefficient. We take them together, because you only see what they do together. And he moved his arms and legs all the time.

Make a `Jumper` that knows its time, height and speed, and returns the next one. Then try a drag area of 0.4, 0.5, 0.6, 0.7 and 0.8 m². When does he pass the speed of sound? What is his top speed? And when is he slower than sound again? Which drag area fits the real jump best?

<details>
<summary>Hint</summary>

```java
record Jumper(Duration time, Length height, Speed speed) {

    Jumper next(Area dragArea) {
        // Return a new Jumper, 0.01 seconds later
    }
}
```

`Fluids.drag` asks for an area and a drag coefficient. Give it your drag area, and 1. A force divided by a mass is an `Acceleration`.

`Atmosphere.machNumber` divides a speed by the speed of sound at that height. Above 1, he is *supersonic*.

</details>

<details>
<summary>The answer</summary>

| Drag area | Mach 1 | Top speed | After | Below Mach 1 |
|---|---|---|---|---|
| 0.4 m² | 33.0 s | 1,474 km/h | 53.9 s | 75.3 s |
| 0.5 m² | 33.4 s | 1,409 km/h | 52.3 s | 72.3 s |
| **0.6 m²** | **33.8 s** | **1,357 km/h** | **51.0 s** | **69.6 s** |
| 0.7 m² | 34.2 s | 1,312 km/h | 49.9 s | 67.1 s |
| 0.8 m² | 34.7 s | 1,274 km/h | 48.9 s | 64.7 s |
| *The real jump* | *34 s* | *1,357.6 km/h* | *50 s* | *64 s* |

0.6 m² gives the right top speed. It also fits what scientists found: with his head down, the air felt about 0.25 m², with a drag coefficient of 2.0 to 2.4. And 0.25 × 2.4 = 0.6.

But the last column is more than 5 seconds wrong. After his top speed, the real jumper braked harder than ours. During the fall, he got into a spin, about one turn every second. A body that spins doesn't keep its head down. That may be the reason.

</details>

## Step 4: see it

Put three lines in one [chart](../../drawing_a_chart.md): the speed of your jumper, the speed of sound *around him*, and the speed without air.

After about 80 seconds, the real jumper turned over and was in control again. On your belly, the air feels more of you: 0.80 m², with a drag coefficient of about 1.05. So give your jumper a drag area of 0.84 m² from then on.

<details>
<summary>What the chart should look like</summary>

![Our jump goes up to 1,357 km/h after 51 seconds, and then down again. Between 34 and 70 seconds, it is above the speed of sound. The line without air goes straight up](jump_chart.png)

The small bend at 80 seconds is where he turns over.

</details>

## Step 5: the sound barrier, and the brake

1. Between which heights is your jumper supersonic?
2. When does the air brake the hardest? How many g is that? Is it when he goes the fastest?
3. After how many seconds would he *feel* the air? Say that you feel 0.06 g.

<details>
<summary>The answer</summary>

1. From 33.6 km down to 21.1 km. His highest Mach number is 1.26, at 27.5 km. The official number is Mach 1.25.
2. After 70 seconds, at 20.9 km, with **1.69 g**. That is almost 20 seconds after his top speed! He goes slower there, but the air is much thicker.
3. After about 20 seconds. After 10 seconds, the air brakes with 0.012 g: almost nothing. He was nearly weightless, with nothing around him to show how fast he went.

And why does he have a top speed at all? At that moment, the drag is exactly as large as his weight. After that, he comes into thicker air, so the drag wins.

</details>

## Step 6: all the way down

How long does your jumper fall until the parachute opens, and how fast does he go then?

<details>
<summary>The answer</summary>

**262 seconds**, and the real jump took 260. He then falls with 195 km/h, just like other skydivers who lie on their belly. The air doesn't remember that he once went faster than sound.

</details>

## How sure is this?

- **Measured:** the heights, the top speed, the times and the mass.
- **Found by trying:** the drag area of 0.6 m². We chose the one that gives the right top speed. So the top speed is no proof that the program is right. The time of Mach 1 and the time of the whole fall are better proof, because we didn't choose those.
- **Left out:** the drag coefficient changes near the speed of sound, because of shock waves. We used one number for the first 80 seconds.
- **Our choice:** the standard atmosphere. The real air over New Mexico was a bit different that day.

## Extra challenges

- **How low can you start?** With a drag area of 0.6 m², what is the lowest balloon from which you still reach Mach 1?
- **Jump on Mars.** The air on the ground there is about as thin as the air on Earth at 31 km. Which comes first, the ground or the speed of sound? You have to find out how cold it is, and what the air is made of.
- **Change the step.** Use steps of 1 second instead of 0.01. How much does your top speed change?

<details>
<summary>The answers</summary>

- From 32.5 km. Joseph Kittinger jumped from 31.3 km in 1960, so he was just too low. He also had a small parachute to keep him steady, and reached 988 km/h.
- The speed of sound comes first. The air of Mars is carbon dioxide, and it is about 59 °C below zero. So sound goes only 830 km/h there. If you jump from the same height, with the gravity of Mars, you get there after 64 seconds, at 31.6 km. And then nothing slows you down enough: you hit the ground at about 1,400 km/h.
- Only 3 km/h: 1,360 instead of 1,357. His speed changes slowly, so big steps are fine here.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The height, the length of the fall and the top speed:** the records of the FAI, on Wikipedia: [Red Bull Stratos](https://en.wikipedia.org/wiki/Red_Bull_Stratos).
- **The times, the heights at those times, and the spin:** [Supersonic skydiver fell faster than previously thought](https://www.nbcnews.com/id/wbna50700999), NBC News, 2013.
- **The mass, the areas, the drag coefficients and the jump of Kittinger:** [Dynamics of a skydiver's epic free fall](https://physicstoday.aip.org/quick-study/dynamics-of-a-skydivers-epic-free-fall), Physics Today.
- **The air:** the [U.S. Standard Atmosphere, 1976](https://ntrs.nasa.gov/citations/19770009539) of NOAA, NASA and the U.S. Air Force.
- **Mars:** the [Mars Fact Sheet](https://nssdc.gsfc.nasa.gov/planetary/factsheet/marsfact.html) of NASA, for the air, its temperature and how fast it gets thinner. We kept the temperature the same at every height.

**Next:** [What broke the Tacoma Narrows Bridge?](../14_what_broke_the_tacoma_narrows_bridge/what_broke_the_tacoma_narrows_bridge.md)
