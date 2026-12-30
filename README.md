# JQuanta Physics

**Learn and play with physics, in Java.** Exercises to discover physics and programming, and a library of formulas that know a speed from a distance.

```java
Speed speed = new Speed(50, Speed.Unit.km_h);
Length height = Kinematics.highestPoint(speed, new Angle(90, Angle.Unit.deg));
System.out.println(height.format(Length.Unit.m)); // how high a ball gets that you throw straight up
```

The formulas are easy to read, and you can try them in a few lines. They are made for learning.

Part of [Learn and play with science, in Java](https://jquanta.dev/), together with [JQuanta Chemistry](https://jquanta.dev/chemistry/), [JQuanta Biology](https://jquanta.dev/biology/) and [JQuanta Maths](https://jquanta.dev/maths/).

**Contents:** [Background](#background) · [Getting started](#getting-started) · [What is in the library](#what-is-in-the-library) · [Concepts](#concepts) · [Architecture](#architecture) · [Examples](#examples) · [Exercises](#exercises) · [What it cannot do](#what-it-cannot-do)

## Background

In 1999, NASA lost the [Mars Climate Orbiter](https://en.wikipedia.org/wiki/Mars_Climate_Orbiter). One program calculated in pounds, the other one expected newtons. To a computer, both are just numbers, so nobody got a warning.

The same happens in small programs. An early version of this library calculated how high you can throw a ball:

```text
height = energy / mass
```

The answer was 96 meters, for a throw at 50 km/h. The formula had forgotten gravity, and the right answer is 9.8 meters. The program didn't complain, because a number divided by a number is a number.

[DJUnits](https://djunits.org/manual/), made by Alexander Verbraeck and colleagues at Delft University of Technology, solves this. It is *strongly typed*: every quantity has its own type, such as `Speed`, `Length` and `Energy`. And it knows that a distance divided by a time is a speed. What it doesn't have is formulas. This library adds them. The mistake from above doesn't even compile anymore:

```text
error: incompatible types: SIQuantity cannot be converted to Length
        return energy.divide(mass);
```

### What did Simon Stevin do for physics?

Simon Stevin (1548-1620) was an engineer who was born in Bruges and worked in the Netherlands. He showed that you can discover the laws of nature yourself: by thinking, by trying, and by calculating. He dropped a heavy and a light ball of lead from a church tower in Delft, and they [landed at the same time](https://en.wikipedia.org/wiki/Delft_tower_experiment). In the exercise The big drop, you drop a ball from a tower yourself. He also explained why water presses harder the deeper you go, and you need that in A finger in the dike.

He wrote in Dutch instead of Latin, so that everybody could read it. Physics for everybody: that is what this library is about as well.

## Getting started

**New to Java?** [Getting started](https://jquanta.dev/docs/getting_started.html) shows you step by step how to install everything and run your first program.

You need Java 25 or newer. For the exercises, download this repository and open it in your IDE, for example IntelliJ IDEA. There are two parts:

| Folder | What it is |
|---|---|
| [`lib`](./lib) | The library. It uses DJUnits, and the parts of JQuanta Common that calculate, such as `GreatCircle`. It never opens a window |
| [`exercises`](./exercises) | The exercises and examples. They use `SimpleChart` to draw charts, and `SimpleAnimation`, `PlanetaryAnimation` and `Animation3D` to see things move |

- Run [`EverydayPhysics`](./exercises/src/main/java/jquanta/physics/exercises/examples/EverydayPhysics.java) to see what the library can do.
- Run `./mvnw test` in a terminal to check that everything works, or `.\mvnw test` on Windows. It gets [Maven](https://maven.apache.org/) for you. A few tests are skipped: they belong to the exercises, and are for you to switch on.
- Then start with the first [exercise](#exercises).

## What is in the library

Every subject has its own package in `jquanta.physics`. In `mechanics`, for example, you find `jquanta.physics.mechanics.Kinematics`.

| Package | Class | What you can calculate |
|---|---|---|
| `mechanics` | `Kinematics` | How things move: speed, braking distance, falling and throwing |
| | `Dynamics` | Why they move: weight, friction, slopes, momentum, energy, work and power |
| | `Collisions` | Objects that stick together or bounce, and what an airbag does |
| | `Rotation` | Curves, merry-go-rounds, levers and seesaws |
| | `Oscillations` | Pendulums and springs |
| | `AngularMotion` | Spinning faster or slower: angular acceleration, torque and the energy of a spinning object |
| `matter` | `Fluids` | Floating, pressure under water, air drag and terminal speed |
| | `Gases` | Balloons, tires and diving bottles |
| | `Heat` | Warming up, melting, boiling, expanding, insulating and radiating |
| | `Material` | Data: density, specific heat and more, for 21 materials |
| `structures` | `LeaningTower` | How hard a leaning tower pushes on the ground at both sides, and when the high side comes loose |
| | `Roof` | The snow that a roof must carry, and what it really could |
| | `PointedDome` | The shape of a dome with a point, and how steep its bricks lie |
| | `BracedTower` | A tall building with braces like a V in every wall |
| | `Brace` | How much of the wind each of its braces gets |
| `waves` | `Waves` | The speed of sound, echoes and the Doppler effect |
| | `Light` | Colors, photons, refraction and lenses |
| | `VibratingString` | The speed of a wave on a string, its note, and the tension to tune it |
| `electricity` | `Electricity` | Ohm's law, power, resistors, batteries, capacitors and charges |
| | `Magnetism` | How a magnetic field pushes a charge that moves, the field around a wire, the field of the Earth, and the voltage of a dynamo |
| | `PowerLine` | The current in a power line, and its magnetic field at a distance |
| `space` | `Gravitation` | The attraction between planets, satellites and escape speed, and the mass of a planet from the orbit of its moon |
| | `SolarSystem` | Data: the Sun, the planets and the Moon |
| | `Sundial` | The hour lines of a garden sundial, and the equation of time |
| | `Parallax` | The distance to a star from its parallax |
| | `Body` | Stars and planets that pull at each other, for your own simulation |
| | `Orbit` | An orbit that is a circle or an ellipse: its period, and your speed and place at every moment |
| `earth` | `Horizon` | How far you can see on a round Earth, and how much of a far tower is hidden |
| | `Atmosphere` | How cold, thin and heavy the air is at each height, and the speed of sound there |
| | `Thermosphere` | The last bit of air, where satellites fly, with a quiet or an active Sun |
| | `Earthquake` | The distance to an earthquake from the time between its P and S waves |
| | `Navigation` | The shortest way over the Earth (a great circle) and the way with one compass course (a rhumb line): lengths and courses |
| `modern` | `Relativity` | Slow clocks, by speed and by gravity, E = mc² and black holes |
| | `Decay` | Half-life, and the age of a mummy |
| | `Radiation` | Absorbed and equivalent dose: gray, sievert and the weighting factor |
| `quantum` | `Metal` | Data: how much energy it takes to free an electron from six metals |
| | `MatterWave` | The wavelength of an electron, or of anything else that moves |
| `particles` | `Quark` | Data: the charge and the mass of the six quarks |
| | `Particle` | Data: the charge, baryon number, lepton number and mass of nine particles |
| `simulation` | `Flight` | The path of a `Ball` through the air, step by step |

`jquanta.physics.PhysicalConstants` has the constants that DJUnits does not have.

## Concepts

**Quantities in, quantities out.** You give a formula a `Speed` in any unit you like, and you get a `Length` that you can show in any unit you like. You never have to convert anything yourself.

**Java checks the physics.** The formulas calculate with quantities instead of plain numbers. If you forget the gravity or swap the speed and the mass, it doesn't compile.

**Some steps are checked later.** DJUnits has no name for things like m²/s² or the stiffness of a spring. There, the units are checked when the program runs. You get an error, and never a wrong unit.

**Gravity is up to you.** Most formulas with gravity come in two versions: one for Earth, and one where you choose:

```java
Mass you = new Mass(50, Mass.Unit.kg);
Force onEarth = Dynamics.weight(you);
Force onMars = Dynamics.weight(you, SolarSystem.MARS.gravity());
```

**Better no answer than a wrong one.** Faster than light, or a property of a material that we don't know? Then you get an error that explains why.

**Every formula is tested.** The tests compare with answers that you can calculate by hand, or that were published by others. For example, we calculate the gravity, escape speed and year of all planets, and compare them with the [fact sheets of NASA](https://nssdc.gsfc.nasa.gov/planetary/factsheet/).

## Architecture

There are three layers: programs ask the question, building blocks know how it works, and DJUnits knows quantities and units.

![Programs at the top, the physics library and JQuanta Common in the middle, and DJUnits as the foundation](./docs/architecture.svg)

The library uses DJUnits, and the parts of JQuanta Common that calculate. [Inside the physics library](./docs/architecture.md) tells you more: how a formula works, where constants live, and when we simulate. [The architecture](https://jquanta.dev/docs/architecture.html) of all subjects is on our website, with how to add a formula.

## Examples

### In the kitchen

How long does it take to boil a liter of water for tea?

```java
Energy energy = Heat.energyToWarm(new Mass(1, Mass.Unit.kg), Material.WATER,
        new TemperatureDifference(80, Temperature.Unit.degC));
Power kettle = Electricity.power(new ElectricPotential(230, ElectricPotential.Unit.V),
        new ElectricCurrent(10, ElectricCurrent.Unit.A));
Duration time = Dynamics.timeNeeded(energy, kettle); // 2.43 minutes
```

### On another planet

[`SpaceTrip`](./exercises/src/main/java/jquanta/physics/exercises/examples/SpaceTrip.java) takes you to other planets:

```text
EARTH: you weigh 491 N, jump 39.9 cm high, and leave with a rocket at 11.2 km/s
MOON: you weigh 81.2 N, jump 242 cm high, and leave with a rocket at 2.38 km/s
MARS: you weigh 186 N, jump 105 cm high, and leave with a rocket at 5.03 km/s
JUPITER: you weigh 1300 N, jump 15.1 cm high, and leave with a rocket at 60.2 km/s
```

### Does the air matter?

You shoot a basketball, a football and a table tennis ball away at 100 km/h. The formula gives the same answer for all of them: 78.7 meters. But it forgets the air. `Flight` doesn't:

```java
Ball football = new Ball(new Mass(430, Mass.Unit.g), new Length(11, Length.Unit.cm), 0.5);
Length distance = Flight.simulate(football, new Speed(100, Speed.Unit.km_h),
        new Angle(45, Angle.Unit.deg), Length.ZERO).getLast().distance(); // 33.1 meters
```

![The football lands after 33 meters, the table tennis ball after 12. Without air, both would get almost 79 meters far](./docs/air_matters.png)

This chart comes from [`AirMatters`](./exercises/src/main/java/jquanta/physics/exercises/examples/AirMatters.java). It needs only a few lines, because `SimpleChart` does the drawing.

### What else DJUnits can do

A yacht is in trouble, and a helicopter takes off. The wind is in knots, the distance in nautical miles, the height in feet and the fuel in gallons, pounds and kilograms. [`SeaRescue`](./exercises/src/main/java/jquanta/physics/exercises/examples/SeaRescue.java) is our most difficult example. It shows what else is in DJUnits: directions, clocks, vectors, matrices, tables, and units that you make yourself. [Rescue at sea](./docs/sea_rescue.md) tells the story step by step.

```text
The yacht is at 21.7 NM from the southern station
The call came at 14:05 in London. The helicopter arrives at 14:25, and that is 15:25 in Copenhagen
The pilot steers 46 degrees on the compass
The yacht has drifted 8.26 cables, and you can see only 5 cables far
Crew, look at 9 o'clock!
```

## Exercises

From easy to difficult. In the first one, only the calculations are missing. In the last one, you start with an empty file. The `.html` version looks best in your browser.

### Level 1: from about 13 years old

You need to know what a speed is, and a little bit of Java, or somebody who can help you start. The age is only a hint: if you are curious, just try.

In the first four, you find the formulas yourself:

1. [The race](./exercises/docs/level-1/1_the_race/the_race.md) - How much of a head start do you need to beat Usain Bolt? About speed, variables and methods.
2. [Sink or float?](./exercises/docs/level-1/2_sink_or_float/sink_or_float.md) - Does a bowling ball float? About density, `if`/`else`, lists and loops.
3. [The big drop](./exercises/docs/level-1/3_the_big_drop/the_big_drop.md) - How long does a ball fall from the Rundetaarn, and on the Moon? About gravity, simulation and your own test.
4. [Basketball](./exercises/docs/level-1/4_basketball/basketball.md) - How fast must you throw to score, and at which angle? A big one, so you can also keep it for later.

After that, you use the library:

5. [The impossible throw](./exercises/docs/level-1/5_the_impossible_throw/the_impossible_throw.md) - A program says that your ball gets 96 meters high. Can you find the mistake? About energy, types and bugs.
6. [Mystery metal](./exercises/docs/level-1/6_mystery_metal/mystery_metal.md) - Which metal is this, and is the crown of the king made of gold? About density, and searching for the best answer.
7. [Jump over a car](./exercises/docs/level-1/7_jump_over_a_car/jump_over_a_car.md) - On which planet can you do it? About energy and gravity, with an empty file.
8. [Charge a phone with lemons](./exercises/docs/level-1/8_charge_a_phone_with_lemons/charge_a_phone_with_lemons.md) - 5 lemons, 50, or 500? About voltage, resistance, and a loop in a loop.
9. [How far is the lightning?](./exercises/docs/level-1/9_how_far_is_the_lightning/how_far_is_the_lightning.md) - Is the storm coming closer, and why does thunder rumble? About the speed of sound, and your own `record`.
10. [Is your desk bright enough?](./exercises/docs/level-1/10_is_your_desk_bright_enough/is_your_desk_bright_enough.md) - Your lamp gives 800 lumen. Is that enough for your homework? About light, and why it gets dark so quickly.
11. [Why is your bike light dim?](./exercises/docs/level-1/11_why_is_your_bike_light_dim/why_is_your_bike_light_dim.md) - Your dynamo makes light from turning. Why is it weak when you ride slowly? About magnets, coils, and how turning makes a voltage.
12. [How many bananas is an X-ray?](./exercises/docs/level-1/12_how_many_bananas_is_an_x_ray/how_many_bananas_is_an_x_ray.md) - A banana is a tiny bit radioactive. So how many bananas is an X-ray of your lungs? About radiation dose, gray and sievert.
13. [How far away is a star?](./exercises/docs/level-1/13_how_far_away_is_a_star/how_far_away_is_a_star.md) - Nobody has ever been to a star. So how do we know how far away it is? About parallax: from your thumb to Proxima Centauri.
14. [How far can you see a wind turbine at sea?](./exercises/docs/level-1/14_how_far_can_you_see_a_wind_turbine/how_far_can_you_see_a_wind_turbine.md) - On a clear day, you see wind turbines far out at sea from a Dutch beach. Of some of them, you only see the top. Where is the rest? About the horizon: Pythagoras on a round Earth, with a real wind farm on a real map.
15. [Why does a thick string sound low?](./exercises/docs/level-1/15_why_does_a_thick_string_sound_low/why_does_a_thick_string_sound_low.md) - The six strings of a guitar are just as long, and pulled about as hard. So why does the thick one sound so low? About waves on a string, tension and mass per meter, with a real set of strings.
16. [How do you find an invisible planet?](./exercises/docs/level-1/16_how_do_you_find_an_invisible_planet/how_do_you_find_an_invisible_planet.md) - A planet at another star is too small and too dark to see. How do you find it, and even measure it? About shadows, orbits and Kepler's third law, with real measurements of the space telescope TESS.
17. [How warm should the Earth be?](./exercises/docs/level-1/17_how_warm_should_the_earth_be/how_warm_should_the_earth_be.md) - The Sun warms the Earth, and still the answer is far below zero. What keeps us warm? About heat that is radiated, and a balance.
18. [Why does a cable reel get hot?](./exercises/docs/level-1/18_why_does_a_cable_reel_get_hot/why_does_a_cable_reel_get_hot.md) - The heater is on, and the cable gets warm too. Why must you unwind it first? About current, resistance and heat.
19. [When does the Tower of Pisa fall?](./exercises/docs/level-1/19_when_does_the_tower_of_pisa_fall/when_does_the_tower_of_pisa_fall.md) - It has leaned for 800 years. How far can it go, and why was it suddenly closed? About the center of mass, and the ground below a tower.
20. [What is a proton made of?](./exercises/docs/level-1/20_what_is_a_proton_made_of/what_is_a_proton_made_of.md) - Every atom has protons in it. But what is inside a proton, and why did nobody ever find a third of a charge? About quarks, exact fractions, and where mass comes from.
21. [What is the Sun made of?](./exercises/docs/level-1/21_what_is_the_sun_made_of/what_is_the_sun_made_of.md) - Nobody ever went there. How can you find out from your own street? About dark lines in sunlight, the ladder of energies in an atom, and a star that was no star.
22. [Why did the walkway fall?](./exercises/docs/level-1/22_why_did_the_walkway_fall/why_did_the_walkway_fall.md) - Two walkways fall on a dance floor. Somebody had only changed how a rod was attached. About weight, forces in balance, and one nut that carried too much.
23. [Can a ship knock down a bridge?](./exercises/docs/level-1/23_can_a_ship_knock_down_a_bridge/can_a_ship_knock_down_a_bridge.md) - A ship without power drifts toward a bridge, as slowly as a bike. Does the bridge have a chance? About energy, the room that you need to stop, and small chances that last for years.
24. [How fast is a marathon?](./exercises/docs/level-1/24_how_fast_is_a_marathon/how_fast_is_a_marathon.md) - How fast do you have to run to finish in 4 hours? About speed, the pace of a runner, and an average that fools you.

Do you want to go further with 17 or 18? They are the start of [JQuanta Climate](https://jquanta.dev/climate/) and [JQuanta Energy](https://jquanta.dev/energy/).

### Level 2: from about 15 years old

You know your way around in Java. You combine several formulas, write your own tests, and get fewer hints.

1. [How old is the mummy?](./exercises/docs/level-2/1_how_old_is_the_mummy/how_old_is_the_mummy.md) - Which mummies are real, and how sure can you be? About radioactivity and measuring.
2. [Ice in your lemonade](./exercises/docs/level-2/2_ice_in_your_lemonade/ice_in_your_lemonade.md) - How many ice cubes make it cold, and does it help to add even more? About heat, melting and special cases.
3. [Jump with a parachute](./exercises/docs/level-2/3_jump_with_a_parachute/jump_with_a_parachute.md) - How big must it be, and how long can you wait before you open it? About air drag and simulation.
4. [Lift a car by yourself](./exercises/docs/level-2/4_lift_a_car_by_yourself/lift_a_car_by_yourself.md) - You are 24 times as light as the car. Can you still lift it? About levers, pressure and making your own classes.
5. [Measure gravity with a string](./exercises/docs/level-2/5_measure_gravity_with_a_string/measure_gravity_with_a_string.md) - All you need is a string, a stone and the stopwatch on your phone. About pendulums, and how sure you can be of a measurement.
6. [The airbag](./exercises/docs/level-2/6_the_airbag/the_airbag.md) - How can a bag of air save your life, and why do you still need a seat belt? About collisions and force.
7. [The ambulance](./exercises/docs/level-2/7_the_ambulance/the_ambulance.md) - Find out how fast it was, only by listening. About sound and the Doppler effect.
8. [A balloon under the sea](./exercises/docs/level-2/8_a_balloon_under_the_sea/a_balloon_under_the_sea.md) - At which depth does it sink by itself? About pressure, diving and a clever way to search.
9. [Dry a lake with windmills](./exercises/docs/level-2/9_dry_a_lake_with_windmills/dry_a_lake_with_windmills.md) - Builders promised to do it with 16. Could that work? About wind, energy, and a simulation day by day.
10. [A finger in the dike](./exercises/docs/level-2/10_a_finger_in_the_dike/a_finger_in_the_dike.md) - Can you stop the sea with one finger? About pressure, and adding up thin layers.
11. [Build the solar system](./exercises/docs/level-2/11_build_the_solar_system/build_the_solar_system.md) - Where were the planets when you were born, and why does Mars sometimes go back? About orbits, dates, and looking from another place.
12. [Why so many volts?](https://jquanta.dev/energy/exercises/docs/level-2/3_why_so_many_volts/why_so_many_volts.html) - This one moved to JQuanta Energy.
13. [Make your own sundial](./exercises/docs/level-2/13_make_your_own_sundial/make_your_own_sundial.md) - A stick, a piece of cardboard and the Sun make a clock. But why is it 40 minutes behind your phone? About the turning Earth, angles, and time zones.
14. [Weigh Jupiter](./exercises/docs/level-2/14_weigh_jupiter/weigh_jupiter.md) - You can't put a planet on a scale. But its moons tell you how heavy it is. About gravity, orbits, and Kepler's third law.
15. [Where was the earthquake?](./exercises/docs/level-2/15_where_was_the_earthquake/where_was_the_earthquake.md) - Three seismometers felt the same earthquake, a few seconds apart. Where was it? About P and S waves, distance from a time difference, and a real map.
16. [Why does a fidget spinner stop?](./exercises/docs/level-2/16_why_does_a_fidget_spinner_stop/why_does_a_fidget_spinner_stop.md) - One flick, and it hums for a minute and a half. Then it stops. Where did its spin go? About rotation, angular acceleration, torque, and rotational energy.
17. [Why does induction not heat an aluminum pan?](./exercises/docs/level-2/17_why_does_induction_not_heat_an_aluminum_pan/why_does_induction_not_heat_an_aluminum_pan.md) - A steel pan is hot in a minute, but an aluminum pan hardly gets warm. Both are metal, so why? About a coil and a capacitor in resonance, the skin effect, and resistance and heat.
18. [Does your phone need Einstein?](./exercises/docs/level-2/18_does_your_phone_need_einstein/does_your_phone_need_einstein.md) - The clocks in GPS satellites tick faster than yours. Would your phone be 11 kilometers wrong without Einstein? About relativity, clocks in space, and a famous mistake.
19. [How do you aim at Mars?](./exercises/docs/level-2/19_how_do_you_aim_at_mars/how_do_you_aim_at_mars.md) - When your rocket arrives, Mars is somewhere else. Where do you aim, and when do you leave? About orbits, ellipses, and a calendar that predicts 25 years of real launches.
20. [How much snow can a roof carry?](./exercises/docs/level-2/20_how_much_snow_can_a_roof_carry/how_much_snow_can_a_roof_carry.md) - 30 centimeters of snow, and the roof of a large hall falls down. How can that be too much? About loads, a real winter, and a roof that was too weak.
21. [Why does bright red light do nothing?](./exercises/docs/level-2/21_why_does_bright_red_light_do_nothing/why_does_bright_red_light_do_nothing.md) - A weak ultraviolet lamp knocks electrons out of a metal, and a strong red one never does. Why? About photons, and the measurements of a man who wanted to prove Einstein wrong.
22. [The missing particle](./exercises/docs/level-2/22_the_missing_particle/the_missing_particle.md) - Nine particles fit a pattern with ten places. Can you predict the one that nobody has ever seen? About quarks and antiquarks, and a prediction that came true.
23. [Why do soldiers break step on a bridge?](./exercises/docs/level-2/23_why_do_soldiers_break_step/why_do_soldiers_break_step.md) - Soldiers march in step, but not on a bridge. What is the bridge afraid of? About vibrations, resonance, and a weight that calms a bridge down.
24. [How do you build a dome with nothing below it?](./exercises/docs/level-2/24_how_do_you_build_a_dome_with_nothing_below_it/how_do_you_build_a_dome_with_nothing_below_it.md) - A hole of 45 meters wide, and not enough wood to fill it. How can wet bricks hang in the air? About friction, forces in balance, and the secret of Brunelleschi.
25. [What was rusting inside the bridge?](./exercises/docs/level-2/25_what_was_rusting_inside_the_bridge/what_was_rusting_inside_the_bridge.md) - A famous bridge falls down on an ordinary Tuesday. Could somebody have calculated it before? About stress, thin wires, and rust that nobody could see.
26. [What holds up a needle of 646 meters?](./exercises/docs/level-2/26_what_holds_up_a_needle_of_646_meters/what_holds_up_a_needle_of_646_meters.md) - The tallest thing on Earth falls down, because some workers replace one cable. How can it be so strong and so weak? About buckling, steel that is far apart, and cables that only work together.

### Level 3: from about 17 years old

No single formula gives the answer, so you design the whole program yourself.

1. [Land on the Moon](./exercises/docs/level-3/1_land_on_the_moon/land_on_the_moon.md) - Can you land before the fuel runs out, and can your program do it better? About rockets, simulation and an autopilot.
2. [The perfect golf shot](./exercises/docs/level-3/2_the_perfect_golf_shot/the_perfect_golf_shot.md) - Your physics book says 45 degrees. What does the air say? About drag, lift and clever ways to search.
3. [Journey to a star](./exercises/docs/level-3/3_journey_to_a_star/journey_to_a_star.md) - Your twin stays at home. Who is older when you return? About relativity, and the limits of a `double`.
4. [What a fish sees](./exercises/docs/level-3/4_what_a_fish_sees/what_a_fish_sees.md) - Where are you in its round window, and how does light know the fastest way? About refraction, and two ways to find the same answer.
5. [An Earth without air](https://jquanta.dev/climate/exercises/docs/level-3/2_an_earth_without_air/an_earth_without_air.html) - This one moved to JQuanta Climate.
6. [Throw a ball around the Earth](./exercises/docs/level-3/6_throw_a_ball_around_the_earth/throw_a_ball_around_the_earth.md) - How hard must you throw, so that it never comes down? About orbits, Kepler's laws, and a bug that you can't see in the code.
7. [Under a power line](./exercises/docs/level-3/7_under_a_power_line/under_a_power_line.md) - How far does its magnetic field reach, and why do the wires come in threes? About currents that take turns, and a real map.
8. [A proton that cannot escape](./exercises/docs/level-3/8_a_proton_that_cannot_escape/a_proton_that_cannot_escape.md) - It flies at a third of the speed of light, and nothing holds it. Why can't it get away? About magnetic fields, the Van Allen belt, and a simulation that breaks a law of nature.
9. [Three stars that pull at each other](./exercises/docs/level-3/9_three_stars_that_pull_at_each_other/three_stars_that_pull_at_each_other.md) - Two stars go around each other forever. What happens when there are three? About gravity between several stars, energy that must stay the same, and chaos.
10. [Why does a plane fly a curve?](./exercises/docs/level-3/10_why_does_a_plane_fly_a_curve/why_does_a_plane_fly_a_curve.md) - On a map, the flight from Amsterdam to Vancouver makes a big curve to the north. Isn't a straight line shorter? About great circles, compass courses, and a map that can't tell the truth.
11. [Catch a rocket with chopsticks](./exercises/docs/level-3/11_catch_a_rocket_with_chopsticks/catch_a_rocket_with_chopsticks.md) - A booster of 71 meters falls from space, and it has no legs. Can you stop it exactly between the arms of a tower? About air drag, thrust, a landing in the last seconds, and the numbers of a real flight.
12. [Why does a spaceship fall on its belly?](./exercises/docs/level-3/12_why_does_a_spaceship_fall_on_its_belly/why_does_a_spaceship_fall_on_its_belly.md) - It comes down flat, and only stands up in the last seconds. What does that save? About terminal speed, torque, and an autopilot that steers.
13. [Faster than sound, without an engine](./exercises/docs/level-3/13_faster_than_sound_without_an_engine/faster_than_sound_without_an_engine.md) - A man jumps from a balloon, 39 kilometers high. When does he go faster than sound, and what stops him? About free fall, air drag, the speed of sound, and the numbers of a real jump.
14. [What broke the Tacoma Narrows Bridge?](./exercises/docs/level-3/14_what_broke_the_tacoma_narrows_bridge/what_broke_the_tacoma_narrows_bridge.md) - A bridge twists in a steady wind until it falls. Many books say it was resonance. Are they right? About frequency, damping, resonance, and a wind that needs no rhythm.
15. [The plane that grows](./exercises/docs/level-3/15_the_plane_that_grows/the_plane_that_grows.md) - The Blackbird gets longer in every flight. How much, and why is it not made of aluminum? About expansion, air that gets hot when you stop it, and why black paint cools.
16. [Steal speed from Jupiter](./exercises/docs/level-3/16_steal_speed_from_jupiter/steal_speed_from_jupiter.md) - Voyager 1 was too slow to leave the solar system. Who helped, and where is it now? About bouncing, escape speed, and a flight with the real positions of NASA.
17. [The year without a summer](https://jquanta.dev/climate/exercises/docs/level-3/3_the_year_without_a_summer/the_year_without_a_summer.html) - This one moved to JQuanta Climate.
18. [Where do you park a space telescope?](./exercises/docs/level-3/18_where_do_you_park_a_space_telescope/where_do_you_park_a_space_telescope.md) - The Webb telescope goes around a point where there is nothing at all. Why there, and why does it stay? About gravity, a balance that is not stable, and the real orbit of Webb.
19. [When does space junk start a chain reaction?](./exercises/docs/level-3/19_when_does_space_junk_start_a_chain_reaction/when_does_space_junk_start_a_chain_reaction.md) - Two satellites crash, and the pieces hit other satellites. When does it never stop? About kinetic energy, the last bit of air, chance, and tipping points.
20. [The student who asked](./exercises/docs/level-3/20_the_student_who_asked/the_student_who_asked.md) - What if the wind comes from the corner? One question, and a skyscraper is repaired in secret. About wind, forces in braces, and chance.
21. [Who steals the energy?](./exercises/docs/level-3/21_who_steals_the_energy/who_steals_the_energy.md) - A neutron falls apart, and more than half of the energy is gone. Is there a thief? About conservation laws, chance, and the neutrino.
22. [One electron, two slits](./exercises/docs/level-3/22_one_electron_two_slits/one_electron_two_slits.md) - Electrons fly to a wall one by one, and together they make stripes. Does each one go through both slits? About waves of chance, and a film of an electron.
23. [Which buildings does an earthquake choose?](./exercises/docs/level-3/23_which_buildings_does_an_earthquake_choose/which_buildings_does_an_earthquake_choose.md) - Small houses stay up, and so does the tallest tower. The buildings in between fall down. Why? About resonance, cracks that make a building slower, and a hospital on rubber.
24. [Why do they dig a tunnel too large?](./exercises/docs/level-3/24_why_do_they_dig_a_tunnel_too_large/why_do_they_dig_a_tunnel_too_large.md) - The mountain pushes the tunnel smaller. The workers know it, and let it happen. Why don't they push back? About pressure deep in the ground, broken rock that carries itself, and arches that give way.
25. [When does a wind turbine get tired?](./exercises/docs/level-3/25_when_does_a_wind_turbine_get_tired/when_does_a_wind_turbine_get_tired.md) - No wave can break a wind turbine. But what about 130 million waves? About steel that gets tired, resonance, and one small weld.

### Good to know

[Drawing a chart](./exercises/docs/drawing_a_chart.md) explains how to show your own results in a chart. With [Making an animation](./exercises/docs/making_an_animation.md), you see them move, and with [Making a planetary animation](./exercises/docs/making_a_planetary_animation.md), you see them move in space. With [Making a 3D animation](./exercises/docs/making_a_3d_animation.md), you can look at them from all sides.

The exercises are written in Markdown. After changing one, or a page in `docs`, run `exercises/docs/make-html.sh` to update the `.html` version.

### For parents and teachers

[For teachers](./docs/for_teachers.md) helps you to choose an exercise, prepare it and discuss it.

There is a solution for every exercise. To make cheating a bit less easy, they are not in this download, but on a separate branch: [`solutions`](https://github.com/jquanta/jquanta-physics/tree/solutions/exercises/src/main/java/jquanta/physics/exercises).

## What it cannot do

- **Plain numbers are not checked.** If you forget the ½ in ½mv², the answer is still an energy, but twice too much. That is why there are tests.
- **The formulas are simple models.** Their comments say what they leave out. `Kinematics` forgets the air, and most orbits are perfect circles.
- **The data are averages.** One piece of oak is heavier than another one.
- **Speeds and forces have no direction**, apart from plus and minus. There are no vectors.
- **Use Celsius or kelvin for temperatures.** In DJUnits 6.1.0, `new Temperature(..)` gives the wrong temperature for other units. For Fahrenheit, `Temperature.of(68, "degF")` works.

## Thanks and sources

Made by [Mark Hissink Muller](https://github.com/markhm) and [Claude Code](https://claude.com/claude-code).

JQuanta Physics is built on [DJUnits](https://djunits.org/manual/) by Alexander Verbraeck, Peter Knoppers and Wouter Schakel, and draws its charts with [JFreeChart](https://www.jfree.org/jfreechart/) by David Gilbert and contributors. The website [thanks the people who made them](https://jquanta.dev/docs/about.html#acknowledgments), and has [all libraries with their licenses](https://jquanta.dev/docs/development.html#libraries).

The sources of our numbers are at the bottom of every exercise page, and in the comments of the library. The data of others are in `exercises/src/main/resources`: the first lines of every file tell you who made them, and which license they have.

## License

[BSD 3-Clause](./LICENSE). You may use, change and share everything, as long as you keep the copyright notice.
