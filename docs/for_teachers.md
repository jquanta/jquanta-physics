# For teachers

**Twenty exercises in which students discover physics by programming it. This page helps you choose one, prepare it and discuss it.**

They work for physics lessons in which students can program a little, and for programming lessons that need a real question. If you help somebody at home, this page is for you as well.

**On this page:** [Where to start](#where-to-start) · [Why Java checks the units](#why-java-checks-the-units) · [Choose an exercise](#choose-an-exercise) · [Do it for real](#do-it-for-real) · [Questions to discuss](#questions-to-discuss) · [The computers](#the-computers) · [Answers and solutions](#answers-and-solutions) · [Use and change it](#use-and-change-it)

## Where to start

- **They are new to Java:** begin with [The race](../exercises/docs/level-1/1_the_race/the_race.md), and do the first four exercises in order. This is not a complete Java course. Somebody who has never programmed needs help with the first one.
- **They know some Java:** do [The race](../exercises/docs/level-1/1_the_race/the_race.md) to learn how quantities work, and [The big drop](../exercises/docs/level-1/3_the_big_drop/the_big_drop.md) to learn how a simulation works. After that, choose what fits your lesson.

Every exercise begins with a question, and is divided into steps. Hints and answers are folded, so students decide for themselves when they need one. Let them write down a guess before they calculate anything. A wrong guess makes the answer much more interesting.

## Why Java checks the units

In these exercises, a speed is not just a number. Every quantity has its own type, such as `Length`, `Duration` and `Speed`. Programmers call that *strongly typed*. Students who multiply a distance by a time, and call the answer a speed, get an error right away:

```text
error: incompatible types: SIQuantity cannot be converted to Speed
```

That is the same check as working out the units on paper, but nobody can skip it. It doesn't find everything: if you forget the ½ in ½ × m × v², the unit is still right, and the answer is not. So it is still worth asking whether an answer makes sense.

The types come from [DJUnits](https://djunits.org/manual/), by Alexander Verbraeck and colleagues at Delft University of Technology.

## Choose an exercise

The ages are a hint, not a rule. *Maths* is what students need besides adding, subtracting, multiplying and dividing. Short on time? After the step in the last column, they have a complete result.

### Level 1: from about 13 years old

The exercises go from a program that is almost finished to an empty file.

| Exercise | Physics | Java | Maths | Stop after |
|---|---|---|---|---|
| [1. The race](../exercises/docs/level-1/1_the_race/the_race.md) | Speed | Variables, methods | | Step 4 |
| [2. Sink or float?](../exercises/docs/level-1/2_sink_or_float/sink_or_float.md) | Density | `if`, records, lists, loops | Volume of a ball | Step 4 |
| [3. The big drop](../exercises/docs/level-1/3_the_big_drop/the_big_drop.md) | Gravity | `while`, writing a test | | Step 5 |
| [4. Basketball](../exercises/docs/level-1/4_basketball/basketball.md) | Moving in two directions | Methods that use each other | Sine and cosine, explained with a table | Step 4 |
| [5. The impossible throw](../exercises/docs/level-1/5_the_impossible_throw/the_impossible_throw.md) | Energy, weight | Finding a bug, types | Squares | Step 4 |
| [6. Mystery metal](../exercises/docs/level-1/6_mystery_metal/mystery_metal.md) | Density | Finding the best in a list | Percentages, in step 5 | Step 3 |
| [7. Jump over a car](../exercises/docs/level-1/7_jump_over_a_car/jump_over_a_car.md) | Energy, escape speed | From an empty file | Volume of a ball, in step 4 | Step 3 |
| [8. Charge a phone with lemons](../exercises/docs/level-1/8_charge_a_phone_with_lemons/charge_a_phone_with_lemons.md) | Ohm's law, circuits | A loop in a loop | Fractions | Step 3 |

**Do these first:** The big drop before Basketball. It also helps to do The big drop before The impossible throw, Sink or float? before Mystery metal, and The impossible throw before Jump over a car.

### Level 2: from about 15 years old

Students combine several formulas, write their own tests, and get fewer hints.

| Exercise | Physics | Java | Maths | Stop after |
|---|---|---|---|---|
| [1. How old is the mummy?](../exercises/docs/level-2/1_how_old_is_the_mummy/how_old_is_the_mummy.md) | Radioactivity, uncertainty | Own methods and tests | Square roots, percentages | Step 4 |
| [2. Ice in your lemonade](../exercises/docs/level-2/2_ice_in_your_lemonade/ice_in_your_lemonade.md) | Heat, melting | Small methods, special cases | Negative numbers | Step 3 |
| [3. Jump with a parachute](../exercises/docs/level-2/3_jump_with_a_parachute/jump_with_a_parachute.md) | Air drag, forces | A simulation that changes halfway | Area of a circle | Step 3 |
| [4. Lift a car by yourself](../exercises/docs/level-2/4_lift_a_car_by_yourself/lift_a_car_by_yourself.md) | Levers, pressure, work | Own `record` with methods | Area of a circle, in step 5 | Step 2 |
| [5. Measure gravity with a string](../exercises/docs/level-2/5_measure_gravity_with_a_string/measure_gravity_with_a_string.md) | Pendulums, uncertainty | A list of measurements | Turning a formula around, square roots | Step 4 |
| [6. The airbag](../exercises/docs/level-2/6_the_airbag/the_airbag.md) | Momentum, force | Two movements at once | Negative speeds, in step 4 | Step 2 |
| [7. The ambulance](../exercises/docs/level-2/7_the_ambulance/the_ambulance.md) | Sound, Doppler effect | Turning a formula around | Logarithms, two equations, Pythagoras | Step 3 |
| [8. A balloon under the sea](../exercises/docs/level-2/8_a_balloon_under_the_sea/a_balloon_under_the_sea.md) | Pressure, Boyle's law | Binary search | | Step 4 |

**Do these first:** it helps to do The big drop before the parachute and the airbag.

### Level 3: from about 17 years old

Students design the whole program themselves.

| Exercise | Physics | Java | Maths | Stop after |
|---|---|---|---|---|
| [1. Land on the Moon](../exercises/docs/level-3/1_land_on_the_moon/land_on_the_moon.md) | Rockets, changing mass | Records, interfaces, autopilot | Square roots | Step 3 |
| [2. The perfect golf shot](../exercises/docs/level-3/2_the_perfect_golf_shot/the_perfect_golf_shot.md) | Drag and lift | Functions as parameters | Splitting a force with sine and cosine | Step 2 |
| [3. Journey to a star](../exercises/docs/level-3/3_journey_to_a_star/journey_to_a_star.md) | Relativity | The limits of a `double` | Powers of ten | Step 4 |
| [4. What a fish sees](../exercises/docs/level-3/4_what_a_fish_sees/what_a_fish_sees.md) | Refraction, Fermat's principle | Two ways to search | Sine, tangent, Pythagoras | Step 2 |

**Do these first:** it helps to do The big drop before Land on the Moon, Basketball and The impossible throw before the golf shot, Land on the Moon before Journey to a star, and the balloon before the fish.

## Do it for real

Many answers can be checked with simple things. Comparing a program with a real measurement is worth the mess.

| Exercise | What you do | What you need |
|---|---|---|
| The race | Measure how fast you run 20 meters | Tape measure, stopwatch |
| Sink or float? | Predict what floats, and then try it | Kitchen scales, measuring jug, some fruit |
| Jump over a car | Measure how high you jump | A wall |
| Charge a phone with lemons | Build a battery | Lemon, zinc-coated nail, copper coin, voltmeter |
| Ice in your lemonade | Cool a glass of water | Ice, scales, thermometer |
| Lift a car by yourself | Balance coins on a lever | Ruler, pencil, coins |
| Measure gravity with a string | Time ten swings | String, something small and heavy, stopwatch |
| The ambulance | Record something that drives past | Phone with an app that shows frequencies |
| A balloon under the sea | Make a Cartesian diver | Plastic bottle, sachet of ketchup |

**Take care:** nobody eats the lemon afterwards, or connects it to a phone. Nobody tries the lever with a real car. For the ambulance, stay on the pavement or behind the fence.

Can't measure the swings? There are measurements in the exercise that you can use instead.

## Questions to discuss

A program always gives an answer. These are good moments to stop and ask: *can it be right?*

- **Mystery metal, step 4:** the program says that the crown is made of gold. Why is that wrong?
- **Ice in your lemonade, step 4:** many programs say that eight ice cubes make the drink colder than 0 degrees. What did they forget?
- **How old is the mummy?, step 5:** the formula is right, and still more than 400 years off. How is that possible?
- **A balloon under the sea, the deepest place:** at 11 kilometers, the air would be heavier than water. Where does Boyle's law stop working?
- **Journey to a star, Andromeda:** smaller steps make the answer worse. Why?

And these are questions on which many people guess wrong:

- **The impossible throw, step 5:** does a bowling ball get less high than a basketball, if you throw it just as fast?
- **Ice in your lemonade, extra challenge:** does water of 0 degrees cool as well as ice?
- **Jump with a parachute, extra challenge:** must a parachute for two people be twice as wide?
- **The airbag, step 4:** two equal cars crash head-on, both at 50 km/h. Is that like a wall at 50, or at 100?

Do you want a contest? In Land on the Moon, students can compete for the autopilot that lands safely with the most fuel left.

## The computers

[Getting started](./getting_started.md) explains the installation step by step. For a school, this is important:

- **Installing:** students need IntelliJ IDEA and Java 25 or newer. Ask in time if they are not allowed to install programs.
- **The computer:** Windows, Mac or Linux, with at least 8 GB of memory. It doesn't work on a tablet, a phone or a Chromebook without Linux.
- **Internet:** the first time, the project downloads what it needs from Maven Central. Check that your school network allows this.
- **Accounts:** students don't need an account to download or use Stevin Physics.

Try it on one of the school computers first: do Getting started, and then the first step of The race, with its test. Then you have had all the downloads, and you know what your students will see.

## Answers and solutions

**The answers are on the exercise pages**, folded, where every student can open them. So the number at the end says little about what somebody understands. Better ask them to explain their program, or to change it: what if the tower stood on Mars? The extra challenges are useful for this too.

**The complete programs** are on a separate branch on GitHub, with the name `solutions`. It is public, so a curious student can find it.

- [See the solutions](https://github.com/markhm/stevin-physics/tree/solutions/exercises/src/main/java/stevin/exercises), in a folder for each level
- [See their tests](https://github.com/markhm/stevin-physics/tree/solutions/exercises/src/test/java/stevin/exercises)
- [Download everything with the solutions](https://github.com/markhm/stevin-physics/archive/refs/heads/solutions.zip), to run them yourself

They show one way to do it. A program that looks very different can be just as good.

**Tests for students:** The race, Sink or float?, Basketball and Mystery metal come with tests that students switch on themselves. From The big drop on, they also learn to write their own. The tests of the other solutions only fit our own programs, because students choose their own names for methods.

## Use and change it

Everything is free. You may use, change, translate and share it, as long as you keep the [copyright notice](https://github.com/markhm/stevin-physics/blob/master/LICENSE). Each exercise page is a single file with its pictures inside, so you can also save it and hand it out.

The formulas are simple models, and the exercises say what they leave out. [What it cannot do](https://github.com/markhm/stevin-physics#what-it-cannot-do) lists the most important limits.

We have not measured how long the exercises take in a class, so try one yourself before you plan a lesson. Did you use one? We would love to hear how long it took, and where your students got stuck: [tell us on GitHub](https://github.com/markhm/stevin-physics/issues). You need a GitHub account for that.
