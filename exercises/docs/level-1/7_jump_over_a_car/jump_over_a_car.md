# Jump over a car

**On Earth, you can't jump over a car. On which planet can you? And can you jump so hard that you never come back?**

![Somebody jumps over a car on the Moon](jump.svg)

- **Level:** 1, from about 13 years old
- **Physics:** energy, gravity and escape speed
- **Java:** everything you know
- **You get:** an empty file, and fewer hints than you are used to

It helps if you have done [The impossible throw](../5_the_impossible_throw/the_impossible_throw.md) first.

**Guess first:** on how many of the other planets can you jump over a car?

## The physics: your legs don't know where they are

When you jump, your legs give you energy. They give you the same energy on every planet. But how high you get with it depends on the gravity:

**energy = mass × gravity × height**

If gravity is half as strong, you get twice as high.

## Step 1: measure your jump

Stand next to a wall and reach up as high as you can. Remember that place. Now jump, and touch the wall at the highest point. The distance between both places is your jump. The answers below are for a jump of 40 centimeters.

Make the class in `JumpOverACar.java`. Calculate the energy of your jump. The library can help you: look at the methods in [`Dynamics`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/mechanics/Dynamics.java).

<details>
<summary>Hint</summary>

```java
Energy jump =
        Dynamics.potentialEnergy(you, new Length(40, Length.Unit.cm));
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

What was your guess: on how many planets can you do it?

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

## Step 4: put on your space suit

You did something very dangerous in step 2: you jumped on the Moon without a space suit! The suit of the astronauts, with everything on their back, was 96 kg. That is a lot more than you.

Your legs still give the same energy. But now they must lift you *and* the suit. How high do you jump on the Moon now?

<details>
<summary>Hint</summary>

The energy stays the same, so calculate it with only `you`. For the height, you need the mass of both: `you.add(suit)`.

</details>

<details>
<summary>The answer</summary>

83 centimeters. So you *can't* jump over a car on the Moon!

In step 3 your mass made no difference, and now it does. Why? If you weigh more, your own legs are stronger too: you measured your jump with your own body. But a suit is only extra weight. It doesn't make your legs stronger.

In 1972, the astronauts John Young and Charlie Duke really tried who could jump highest on the Moon. Duke thought that they got about 120 centimeters high. Then he fell on his back, and was very scared: the pack with his air was there.

</details>

## Step 5: never come back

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
Volume volume = radius.multiply(radius).multiply(radius)
        .scaleBy(4.0 / 3 * Math.PI);
```

Keep going as long as the escape speed is less than the speed of your jump.

</details>

<details>
<summary>The answer</summary>

You jump with 2.8 m/s, or 10 km/h. That is enough for an asteroid with a radius of up to about 2.3 kilometers. So be careful if you ever walk on one!

</details>

## How sure is this?

**From real sources:** the gravity everywhere, and the mass of the space suit.

**Our choice:** you are 50 kg and you jump 40 cm. The asteroid is a perfect ball of rock.

**Left out:**

- Your legs also have to lift you while you stretch them. On the Moon that takes less energy, so more is left for the jump. You get a bit higher than we say.
- A space suit is stiff. You can't bend your knees well, so you get less high than we say.
- On Jupiter, Saturn, Uranus and Neptune there is no ground. On the Sun it is 5500 °C. On Venus it is hot enough to melt lead. So please stay at home.

You see: one thing makes the answer higher, and the other makes it lower. The real jump of the astronauts was about what you expect for two strong adults. So our simple idea is not bad at all.

## Extra challenges

- How high must your jump be on Earth, to get over a car on Mars?
- What is the best place for the long jump? Use `Kinematics.lengthOfThrow`: for a formula, you are just a ball.
- Think of your own question about another planet, and answer it. [`SolarSystem`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/SolarSystem.java), [`Gravitation`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/space/Gravitation.java) and `Dynamics` are your tools.

<details>
<summary>Some answers</summary>

**Over a car on Mars:** 57 centimeters. Gravity on Mars is 2.63 times as weak, so you need 1.5 m ÷ 2.63.

**The long jump:** the Moon. With 2.8 m/s at 45 degrees you get 80 centimeters far on Earth, and 4.8 meters on the Moon. (Real long jumpers run first, so they are much faster.)

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The planets, the Sun and the Moon:** the [planetary fact sheets](https://nssdc.gsfc.nasa.gov/planetary/factsheet/) of NASA.
- **The space suit:** 96.2 kg for Apollo 15 to 17, from [Apollo/Skylab spacesuit](https://en.wikipedia.org/wiki/Apollo/Skylab_spacesuit) on Wikipedia.
- **The high jump on the Moon:** [Why did the astronauts only make such low jumps?](https://www.moonhoaxdebunked.com/2017/07/67-why-did-astronauts-only-make-miserly.html) by Paolo Attivissimo, with the words of Duke himself.

**Next:** [Charge a phone with lemons](../8_charge_a_phone_with_lemons/charge_a_phone_with_lemons.md), about a very weak battery.
