# Ice in your lemonade

**It is 25 degrees, and so is your lemonade. How many ice cubes do you need to make it nice and cold? And does it help to add even more?**

![A glass of lemonade of 25 degrees, and ice cubes of 20 grams from a freezer of 18 degrees below zero](lemonade.svg)

- **Level:** 2, from about 15 years old
- **Physics:** heat, and why ice is so good at cooling
- **Java:** splitting a problem in small methods, and special cases
- **You get:** the numbers. You decide which methods you need

## The physics: where does the heat go?

Cold is not something that goes from the ice to the lemonade. It is the other way around: *heat* goes from the lemonade to the ice. The lemonade loses energy, the ice gets that energy, and nothing disappears:

**energy that the lemonade loses = energy that the ice gets**

Ice from the freezer does three things with that energy, one after the other:

1. The **ice** warms up, from -18 to 0 degrees.
2. The ice **melts**. It stays at 0 degrees until the last bit is gone.
3. The **water** that it has become warms up, to the temperature of your drink.

Which of the three takes the most energy, do you think?

## Your glass

| | |
|---|---|
| Lemonade | 250 grams, 25 °C |
| One ice cube | 20 grams, -18 °C |
| You want to drink it at | 5 °C |

Lemonade is almost completely water, so we calculate with water. We also forget that the air and the glass warm your drink a bit.

## Step 1: the lemonade

How much energy must the lemonade lose to get from 25 to 5 degrees? The class `Heat` in the library has a method for it, and `Material.WATER` knows everything about water.

<details>
<summary>Hint</summary>

`Heat.energyToWarm` needs a `TemperatureDifference`. You get one if you subtract two temperatures:

```java
Temperature warm = new Temperature(25, Temperature.Unit.degC);
TemperatureDifference difference = warm.subtract(cold);
```

Cooling down by 20 degrees gives exactly as much energy as warming up by 20 degrees takes.

</details>

<details>
<summary>The answer</summary>

20,930 joule.

</details>

## Step 2: one kilogram of ice

Now calculate the three parts for 1 kilogram of ice that ends up as water of 5 degrees. Was your guess right?

<details>
<summary>Hint</summary>

Pay attention to the material. First it is `Material.ICE`, and after it has melted it is `Material.WATER`. For the melting itself, there is `Heat.energyToMelt`.

</details>

<details>
<summary>The answer</summary>

| | Energy for 1 kg |
|---|---|
| Warm up the ice, from -18 to 0 degrees | 37,620 J |
| Melt it | 334,000 J |
| Warm up the water, from 0 to 5 degrees | 20,930 J |

Melting takes 85% of all energy! The ice gets no warmer from it at all: the energy is needed to pull the ice apart.

</details>

## Step 3: how many cubes?

How many grams of ice do you need, and how many cubes is that?

Write a method `iceNeeded` that gets the temperature that you want. Twice as much ice takes twice as much energy, so you can use what you know about 1 kilogram.

<details>
<summary>The answer</summary>

53 grams. That is 2.7 cubes, so you need 3.

</details>

## Step 4: the other way around

With 3 cubes, it gets a bit colder than 5 degrees. How cold exactly? Write a method `temperatureWith` that gets the amount of ice, and returns the temperature of your drink. Try it with 0 to 8 cubes.

How do you test it? You already know two answers: without ice it stays 25 degrees, and with the amount from `iceNeeded` it must be 5 degrees.

Look carefully at what your program says for 8 cubes. Is that possible?

<details>
<summary>Hint</summary>

Let the lemonade cool all the way down to 0 degrees first, and see how much energy that gives. Warm up and melt the ice with it. What is left over warms everything up again: the lemonade *and* the water from the ice. `Heat.warming` tells you by how many degrees.

</details>

<details>
<summary>Does your drink get colder than 0 degrees?</summary>

That can't be right. If there is a lot of ice, the lemonade doesn't have enough energy to melt it all. Then some ice stays in your glass, and everything is 0 degrees.

So this is a special case, and your method needs an `if` for it. How much ice is left then?

</details>

<details>
<summary>The answer</summary>

| Cubes | Temperature | Ice that is left |
|---|---|---|
| 0 | 25.0 °C | |
| 1 | 16.6 °C | |
| 2 | 9.3 °C | |
| 3 | 3.0 °C | |
| 4 | 0 °C | 11 grams |
| 5 | 0 °C | 33 grams |
| 8 | 0 °C | 100 grams |

More than 4 cubes don't make your drink any colder. They do keep it cold for longer.

</details>

## Step 5: draw it

Draw the temperature for 0 to 8 cubes, with [`SimpleChart`](../../drawing_a_chart.md).

A chart can't show a `Temperature`, because 0 is not really zero there. But it can show a `TemperatureDifference`: how many degrees it is warmer than 0 °C. For the number of cubes, use `Dimensionless.ONE.scaleBy(cubes)`.

You can also choose what it says along the sides:

```java
chart.setXAxis("Ice cubes");
chart.setYAxis("Temperature", Temperature.Unit.degC);
```

<details>
<summary>What the chart should look like</summary>

![A line that goes down from 25 degrees, and stays at 0 degrees from 4 cubes on](lemonade_chart.png)

Without `setYAxis`, the chart says K, for kelvin. The line stays the same, because a difference of 1 kelvin is the same as a difference of 1 degree Celsius.

</details>

## Step 6: is it true?

You can test this one in the kitchen! Weigh a glass of water and some ice cubes, and measure the temperature before and after. Stir until the ice has melted. How close is your program?

<details>
<summary>Is your drink warmer than your program says?</summary>

That is probably because of what we forgot: the glass was warm too, and so is the air in the kitchen. Maybe your freezer is also not exactly -18 degrees. A thermometer in the freezer tells you.

</details>

## Extra challenges

- **Just cold water:** what if you add 60 grams of water of 0 degrees, instead of 3 ice cubes? Guess first, and then use `Heat.mixedTemperature`.
- **Cubes that don't melt:** you can buy cubes of steel for in your drink. They don't make it watery. Steel is almost completely iron. How much iron from the freezer do you need to get to 5 degrees?
- **A watery drink:** how much of your drink is melted ice, with 3 cubes?

<details>
<summary>The answers</summary>

- Only 20 degrees. The same amount of ice brings it to 3 degrees, because ice has to melt.
- 2 kilograms! That doesn't even fit in your glass. Iron doesn't melt in your drink, so it misses the best part.
- 60 of the 310 grams, so about 19%.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

**Next:** [Jump with a parachute](../3_jump_with_a_parachute/jump_with_a_parachute.md).
