# Mystery metal

**You find three painted blocks of metal. You can't see what they are made of. Can you find out without scratching them?**

![A block of metal pushes the water in a measuring jug up from 500 to 564 milliliters](metal.svg)

More than 2000 years ago, a king had the same problem. He had ordered a crown of pure gold, but he didn't trust the goldsmith. The story goes that Archimedes solved it when he stepped into his bath, and that he ran through the street shouting "Eureka!": I have found it!

- **Level:** 1, from about 13 years old
- **Physics:** density
- **Java:** finding the best one in a list, and searching with a `while` loop
- **You get:** two empty methods and a list of metals

It helps if you have done [Sink or float?](../2_sink_or_float/sink_or_float.md) first.

## The physics: measure with water

Every metal has its own density. If you know the density, you know the metal. You need the mass and the volume:

**density = mass ÷ volume**

For the mass, you use a scale. But what is the volume of a crown, with all its curls? Put it in water! The water goes up by exactly the volume of the crown.

The block in the picture weighs 500 grams. The water goes up from 500 to 564 milliliters. What is its volume?

<details>
<summary>The answer</summary>

564 - 500 = 64 milliliters.

</details>

A milliliter is the same as a cubic centimeter. In DJUnits, you write 64 milliliters as `new Volume(64, Volume.Unit.cm3)`.

## Step 1: the density

Open `MysteryMetal.java` and finish the method `density`. It gets the mass, and how much water the jug showed before and after. `MysteryMetalTest` checks it.

Then use it in `main` for the three blocks. They all weigh 500 grams, and the jug starts at 500 milliliters:

| Block | The water goes up to |
|---|---|
| A | 685 mL |
| B | 564 mL |
| C | 544 mL |

<details>
<summary>The answer</summary>

| Block | Density |
|---|---|
| A | about 2700 kg/m³ |
| B | about 7810 kg/m³ |
| C | about 11,360 kg/m³ |

</details>

## Step 2: ask the library

The physics library knows many materials. `Material.IRON.density()` gives you the density of iron.

At the top of the class, there is a list with the name `METALS`. Print every metal and its density, with a loop. Which one is block B?

```java
for (Material metal : METALS) {
    // print it
}
```

Do you see the problem? None of them is *exactly* the same. You never measure something perfectly. Maybe a drop of water stayed on the scale.

## Step 3: the closest one

So we don't look for the same density, but for the closest one. Finish the method `closestMetal`.

How would you do it yourself? You go through the list, and remember the best one so far. If you see a better one, you remember that one instead.

| In Java | What you get |
|---|---|
| `METALS.getFirst()` | the first metal of the list: the best one so far |
| `a.subtract(b)` | the difference between two densities |
| `a.abs()` | the difference without a minus sign |
| `a.lt(b)` | `true` if `a` is less than `b` |

<details>
<summary>Hint</summary>

```java
Material closest = METALS.getFirst();

for (Material metal : METALS) {
    // Is the difference with this metal less than
    // the difference with the closest one?
    // Then this metal is the closest one
}

return closest;
```

</details>

<details>
<summary>Another hint</summary>

Make a small method that calculates the difference, because you need it twice:

```java
private static Density difference(Material metal, Density density) {
    return metal.density().subtract(density).abs();
}
```

</details>

<details>
<summary>The answer</summary>

Block A is aluminum, block B is iron, and block C is lead.

</details>

## Step 4: the crown of the king

The crown weighs exactly 1 kilogram, as it should. The water goes up by 60 milliliters. Is it made of pure gold?

<details>
<summary>The answer</summary>

No! Its density is about 16,700 kg/m³, and that of gold is 19,300 kg/m³. A crown of pure gold would push the water up by only 52 milliliters.

`closestMetal` still says "gold", because that is the closest one. A program always gives an answer. You have to decide if it makes sense.

</details>

## Step 5: how much did the goldsmith steal?

The goldsmith replaced some of the gold by copper. How much gold is left?

Let your program search. Start with 0% gold, and calculate the volume of that crown. It is too large, because copper is much lighter for its size. So try 1%, 2%, 3%, until the volume is 60 milliliters or less.

A crown of 1 kg with 30% gold has 300 grams of gold and 700 grams of copper. `mass.divide(density)` gives you the volume of each part, and `add` adds them up.

<details>
<summary>Hint</summary>

```java
int percentage = 0;

while (percentage < 100 && volumeOfMix(crown, percentage).gt(volume)) {
    percentage++;
}
```

`percentage++` adds 1 to the percentage. `&&` means "and": it makes sure that the loop stops at 100%, whatever happens. You have to write the method `volumeOfMix` yourself.

</details>

<details>
<summary>The answer</summary>

87% gold. The goldsmith kept 130 grams of gold for himself.

</details>

## Extra challenges

- There is another way to recognize a metal. Heat the block to 100 degrees, and drop it in 500 grams of water of 20 degrees. How warm does the water get? `Heat.mixedTemperature` calculates it. Which metals can you tell apart like this, and which ones not?
- Add silver to your search. It is not in the library, so you have to look up its density, and find your own way to compare it.
- Find something small of metal at home, such as a key or a spoon. Measure it with a kitchen scale and a measuring jug. What does your program say?

<details>
<summary>The answer of the first one</summary>

The water gets 34 degrees with aluminum, 28 with iron, 27 with copper, and 22 with gold or lead. So you can't tell gold and lead apart like this. With their density, that is easy.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

**Next:** [Jump over a car](../7_jump_over_a_car/jump_over_a_car.md), on another planet.
