# The plane that grows

**The Blackbird flies so fast that it gets longer. How much? And why couldn't they build it from aluminum, like other planes?**

![A long black plane, seen from above. Cold in the hangar it is 32.74 meters long, and hot at Mach 3.2 it is 89 millimeters longer](blackbird.svg)

The SR-71 Blackbird was a spy plane from the 1960s. It flew at 24 km, more than three times as fast as sound. In 1976, it set a speed record of 3,529.6 km/h.

On the ground, it was a strange machine. The panels of its skin fitted loosely, and it leaked fuel. The engineers knew that. They had built it for another temperature.

- **Level:** 3, from about 17 years old. Step 1 also works from about 13, and steps 2 and 3 from about 15
- **Physics:** thermal expansion, air that gets hot when you stop it, radiation, balance
- **Java:** methods that you use for two planes and two metals, binary search, and a chart
- **You get:** an empty file. You design the program yourself

**Guess first:** what goes wrong if you fly this fast in a plane of aluminum: does it melt, get too weak, or catch fire?

## Step 1: how much longer?

The Blackbird is 32.74 meters long. In the hangar, it is 20 °C. In flight, its skin gets about 300 °C. It is made almost completely of titanium.

1. How much longer does it get? `Heat.expansion` and [`Material.TITANIUM`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/matter/Material.java#L30) can help you.
2. And if it was made of aluminum?
3. A tank doesn't only get longer, but also wider and higher. How many liters does a titanium tank of 1,000 liters gain?

<details>
<summary>The answer</summary>

1. **89 mm**. NASA says that a plane of the same family, the YF-12, "grows up to four inches in length when hot". Four inches is 102 mm.
2. 229 mm. Aluminum grows more than twice as much.
3. 8.2 liters. That is three times the part that the length grows, because it grows in three directions.

</details>

## Step 2: where does the heat come from?

It is freezing cold at 24 km. So why does the plane get hot? Many people say "friction", but at the nose it is something else. The air can't get out of the way in time, so the plane squeezes it. The speed turns into heat, just like a bicycle pump gets warm.

If the air is stopped completely, its temperature becomes:

**T × (1 + 0.2 × Mach²)**, with T in kelvin

Here T is the temperature of the air outside. `Atmosphere.temperature` knows it.

How hot does the nose get at 24 km, at Mach 0.8, 1, 2, 3 and 3.2? And at Mach 3.2 just above the sea?

<details>
<summary>Hint</summary>

Kelvin is degrees Celsius plus 273.15. If your answer looks far too low, you probably forgot that. Make your temperatures in degrees Celsius, and only use kelvin inside your formula. [An Earth without air](https://jquanta.dev/climate/exercises/docs/level-3/2_an_earth_without_air/an_earth_without_air.html), in JQuanta Climate, explains why.

</details>

<details>
<summary>The answer</summary>

The air outside is −53 °C.

| Speed at 24 km | The nose |
|---|---|
| Mach 0.8, like an airliner | −24 °C |
| Mach 1 | −8 °C |
| Mach 2 | 124 °C |
| Mach 3 | 344 °C |
| **Mach 3.2** | **399 °C** |

Just above the sea, it would be 605 °C, because the air is warmer there. NASA writes that the surface of the Blackbird reached about 800 °F, and that is 427 °C.

The Mach number is squared. So going from 2 to 3 adds much more heat than going from 1 to 2.

</details>

## Step 3: which metal?

- The aluminum of Concorde could take 127 °C for its whole life. Above that, it slowly gets weak.
- Titanium gets weak above 430 °C.

Turn the formula around: how fast can a plane of titanium go, at 24 km? And one of aluminum, at 17 km?

Then look up how fast Concorde flew. That was a passenger plane made of aluminum, and it flew at about 17 km.

<details>
<summary>The answer</summary>

- Aluminum: **Mach 2.06**. Concorde flew at Mach 2.02, and that makes its nose 120 °C.
- Titanium: **Mach 3.31**. The Blackbird was made for Mach 3.2, and its record is about Mach 3.3.

Two planes, two metals, and one formula. The engineers of Concorde first wanted to fly at Mach 2.2, but then the aluminum wouldn't last.

So what goes wrong with a plane of aluminum? It gets too weak. It doesn't melt: that only happens at 660 °C.

![The temperature of the nose goes up in a curve, from 53 degrees below zero to 650 degrees at Mach 4. It crosses the limit of aluminum at Mach 2, and that of titanium at Mach 3.3](nose_chart.png)

</details>

## Step 4: why is it black?

Behind the nose, the air streams along the skin. It heats the skin a bit less there: use 0.89 × 0.2 instead of 0.2.

But the skin doesn't get as hot as that air, because it also loses heat. It *radiates*, like the Earth in [How warm should the Earth be?](../../level-1/17_how_warm_should_the_earth_be/how_warm_should_the_earth_be.md). So the skin gets the temperature at which both are equal, for every square meter:

**40 W × (temperature of the air at the skin − temperature of the skin) = heat that the skin radiates**

The 40 W for every degree is our own estimate, for thin air at Mach 3.2.

`Heat.radiatedPower` needs an *emissivity*: how well a surface radiates. Black paint has 0.93, and polished titanium 0.19. How hot does the skin get with paint, and without?

<details>
<summary>The answer</summary>

The air at the skin is 349 °C.

- With black paint: **250 °C**
- Bare titanium: **317 °C**

So the paint makes the skin 67 degrees cooler. Every square meter of it radiates 4 kW, as much as two electric heaters.

That feels wrong: a black car gets *hotter* in the Sun. But black works both ways. What takes in light well, also radiates well. A car gets its heat from the Sun, and the Blackbird from the air.

The estimate matters, but not for the idea. With 30 W, the black skin is 234 °C, and with 50 W it is 263 °C.

</details>

## Step 5: how wide is the gap?

Now you design a panel of 1 meter. It lies in a frame of titanium. In flight, the skin is 300 °C, but the frame behind it is close to the fuel, so it is only 100 °C.

1. How wide must the gap be in the hangar, so that it just closes in flight?
2. And if the frame gets just as hot as the panel?
3. How much of the gap is left when the skin is 100 and 200 °C? The frame always gets the same part of the warming.

<details>
<summary>The answer</summary>

1. **1.9 mm** for every meter. Make it smaller, and the panel pushes itself crooked.
2. Then a gap is no use. The frame grows as much as the panel, so nothing closes. It isn't the heat that closes a gap, but the *difference*.
3. 1.4 mm and 0.7 mm. So everything only fits when the plane is fast.

Fuel tanks have seams as well. In the YF-12, there were 3 km of them, filled with a sealant that had to stretch and shrink in every flight. They never stayed completely tight.

</details>

## How sure is this?

- **Measured:** the length, the growth of about 4 inches, the speeds, and the limits of the metals.
- **Our estimate:** the 40 W for every degree. It is really higher near the nose, and lower at the tail.
- **Our choice:** 300 °C for the whole plane in step 1, and the frame of 100 °C. In reality, every part of the plane has its own temperature.
- **Left out:** the light of the Sun, the heat that goes into the fuel, and the heat of the engines.
- **Too simple:** the 0.2 in the formula is for air that isn't too hot. At Mach 5, you need a better one.

## Extra challenges

- **Mach 5.** Which temperature does the nose get? Look for a metal that can take that.
- **White or black?** Concorde was painted white. Why was that better there? Think about how much a surface of 120 °C radiates, and about the Sun.
- **A bridge in summer.** A steel bridge of 200 meters is −10 °C in winter and 40 °C in summer. How wide must its gaps be, all together? Use [`Material.IRON`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/matter/Material.java#L26). Then look for them the next time you cross one.

<details>
<summary>The answers</summary>

- About 1,050 °C at 24 km. In reality it is a bit less, because our formula is too simple for so much heat. Titanium is much too weak then. The rocket plane X-15 flew at Mach 6.7 in 1967, but only for a short time. Its skin was made of Inconel X, a metal with a lot of nickel. Metals like that melt only above about 1,260 °C.
- White paint reflects sunlight. Something of 120 °C radiates about 3 times less than something of 250 °C, so for Concorde the Sun mattered more than it did for the Blackbird.
- 120 mm. You feel those gaps when you ride over them.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The Blackbird:** the [fact sheet](https://www.nasa.gov/centers/dryden/pdf/495839main_FS-030_SR-71.pdf) of NASA, and [Lockheed SR-71 Blackbird](https://en.wikipedia.org/wiki/Lockheed_SR-71_Blackbird) on Wikipedia, for the length, the record, the loose panels, the leaking fuel and the paint.
- **The four inches and the sealant:** [a book about the YF-12](https://www.nasa.gov/centers/dryden/pdf/88796main_YF-12.pdf), by NASA.
- **Titanium:** [Titanium](https://en.wikipedia.org/wiki/Titanium) on Wikipedia, for the expansion and the limit of 430 °C.
- **Concorde and the limit of its aluminum:** [Concorde](https://en.wikipedia.org/wiki/Concorde) on Wikipedia.
- **How well a surface radiates:** the [Engineering ToolBox](https://www.engineeringtoolbox.com/emissivity-coefficients-d_447.html), for black silicone paint and polished titanium.
- **The melting point of aluminum:** [Aluminium](https://en.wikipedia.org/wiki/Aluminium) on Wikipedia.
- **Mach 5:** [North American X-15](https://en.wikipedia.org/wiki/North_American_X-15) and [Inconel](https://en.wikipedia.org/wiki/Inconel), both on Wikipedia.

**Next:** [Steal speed from Jupiter](../16_steal_speed_from_jupiter/steal_speed_from_jupiter.md)
