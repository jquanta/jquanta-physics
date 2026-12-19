# Jump over a car

**On Earth, you can't jump over a car. On which planet can you? And can you jump so hard that you never come back?**

![Somebody jumps over a car on the Moon](jump.svg)

- **Level:** 1, from about 13 years old
- **Physics:** energy, gravity and escape speed
- **Java:** everything you know
- **You get:** an empty file, and fewer hints than you are used to

It helps if you have done [The impossible throw](../5_the_impossible_throw/the_impossible_throw.md) first.

## The physics: your legs don't know where they are

When you jump, your legs give you energy. They give you the same energy on every planet. But how high you get with it depends on the gravity:

**energy = mass × gravity × height**

If gravity is half as strong, you get twice as high.

## Step 1: measure your jump

Stand next to a wall and reach up as high as you can. Remember that place. Now jump, and touch the wall at the highest point. The distance between both places is your jump. The answers below are for a jump of 40 centimeters.

Make the class in `JumpOverACar.java`. Calculate the energy of your jump. The library can help you: look at the methods in `Dynamics`.

<details>
<summary>Hint</summary>

```java
Energy jump = Dynamics.potentialEnergy(you, new Length(40, Length.Unit.cm));
```

`you` is your mass. For 50 kg, you need about 196 joule.

</details>

## Step 2: to the Moon

How high do you get on the Moon with this energy? `SolarSystem.MOON.gravity()` gives you the gravity. Which method of `Dynamics` do you need?

<details>
<summary>The answer</summary>

`Dynamics.heightFromEnergy`, with three ingredients: the energy, your mass and the gravity. You jump 2.4 meters high!

</details>

## Step 3: everywhere

`SolarSystem.values()` gives you the Sun, all planets and the Moon. Go through them with a loop, and print how high you jump. Also print a message where you can jump over a car of 1.5 meters high.

Guess first: on how many planets can you do it?

<details>
<summary>The answer</summary>

| | You jump |
|---|---|
| Moon | 242 cm |
| Mercury | 106 cm |
| Mars | 105 cm |
| Venus | 44 cm |
| Uranus | 44 cm |
| Earth | 40 cm |
| Saturn | 35 cm |
| Neptune | 35 cm |
| Jupiter | 15 cm |
| Sun | 1.4 cm |

On none of them! You can only do it on the Moon. And don't forget that Jupiter, Saturn, Uranus and Neptune have no ground to stand on.

</details>

Does your mass make a difference? Change it and see.

## Step 4: never come back

If you throw something up, it falls down again. But if it goes fast enough, it never does. That is the *escape speed*. On Earth, it is 11.2 km/s: even a rocket needs a lot of fuel for that.

On a small asteroid, gravity is very weak. How small must it be, so that you can jump off and never come back?

You need to find out two things:

1. **How fast do you jump?** You know the energy of your jump. Look for a method in `Dynamics` that makes a speed from it.
2. **What is the escape speed of an asteroid?** `Gravitation.escapeSpeed` needs its mass and its radius. For the mass, use the density of rock: 2700 kg/m³. In Sink or float? you calculated the volume of a ball.

Then let your program search. Start with a small asteroid, and make it larger and larger. When do you have to stop?

<details>
<summary>Hint</summary>

The volume of a ball is 4/3 × π × radius × radius × radius:

```java
Volume volume = radius.multiply(radius).multiply(radius).scaleBy(4.0 / 3 * Math.PI);
```

Keep going as long as the escape speed is less than the speed of your jump.

</details>

<details>
<summary>The answer</summary>

You jump with 2.8 m/s, or 10 km/h. That is enough for an asteroid with a radius of up to about 2.3 kilometers. So be careful if you ever walk on one!

</details>

## Extra challenges

- How high must your jump be on Earth, to get over a car on Mars?
- What is the best place for the long jump? Use `Kinematics.lengthOfThrow`: for a formula, you are just a ball.
- Think of your own question about another planet, and answer it. `SolarSystem`, `Gravitation` and `Dynamics` are your tools.

<details>
<summary>The answer of the first one</summary>

57 centimeters. Gravity on Mars is 2.63 times as weak, so you need 1.5 m ÷ 2.63.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/markhm/stevin-physics#for-parents-and-teachers).

**Next:** [How old is the mummy?](../../level-2/1_how_old_is_the_mummy/how_old_is_the_mummy.md), the first exercise of level 2.
