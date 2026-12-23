# What changed

Every version of JQuanta Physics, newest first. The version on top, with "Not released yet", is the one that is being made: add a line there for every change that you notice when you use it. Start a version with one sentence that sums it up: the page Development shows it on the line of that version.

## 0.2.0

Not released yet.

### The exercises

- New in level 1: Why is your bike light dim?, about a bike dynamo, Faraday's law, and why the light is weak at walking speed.
- New in level 1: How many bananas is an X-ray?, about radiation dose, gray and sievert, with every dose from a source.
- New in level 2: Make your own sundial, about the hour lines of a garden sundial in Utrecht, and why it doesn't agree with your clock.
- New in level 1: How far away is a star?, about parallax, from the jump of your thumb to Proxima Centauri, with real parallaxes of Gaia and Hipparcos.
- New in level 2: Weigh Jupiter, about the mass of Jupiter from the orbits of its four Galilean moons, and how a small measuring error grows.
- New in level 3: Three stars that pull at each other, about the three-body problem, Alpha Centauri, a figure eight of stars, and chaos.
- On the homepage, six topic buttons, such as Space and Electricity and magnetism, show the exercises about one topic from all levels together.

### The formulas

- `Magnetism.inducedVoltage`: the voltage of a coil when the magnetic flux through it changes (Faraday's law).
- `Radiation`, new: the equivalent dose H = w · D, with the radiation weighting factors of ICRP 103.
- `Sundial`, new: the hour lines of a garden sundial, and the equation of time.
- `Gravitation.centralMass`: the mass of a planet or star from the radius and the time of one round of something that orbits it (Kepler's third law, turned around).
- `Parallax`, new: the distance from a jump and a baseline, and the distance to a star from its parallax, and back.
- `Body`, new: a star or planet with a mass, a position and a velocity, the pull of other bodies on it, and the total energy of a group.

## 0.1.0 (23 December 2026)

The first version: 30 exercises, and the formulas on Maven Central.

### The exercises

- 30 exercises: 10 in level 1 (from about 13 years old), 12 in level 2 (from about 15) and 8 in level 3 (from about 17).
- The newest: Why so many volts?, Under a power line, with the routes of three real power lines, and A proton that cannot escape.
- The answers and their tests are on the branch `solutions`.

### The formulas

- The library `dev.jquanta:jquanta-physics`, on Maven Central: mechanics, matter, electricity and magnetism, waves, space, modern physics, and a simple simulation of flight.
- It doesn't need JQuanta Common, so you can use the formulas without the charts.
- A comment on every public part in the Javadoc, with the formulas written as at school, such as E = ½ · m · v². Each topic has a table of the letters in its formulas, with their units. A test fails when a comment is missing, so it stays complete.
- The Javadoc links to the DJUnits types, and leaves out the helpers that are only for the library itself.

### Uses

- Java 25, DJUnits 6.1.0, and JQuanta Common 0.3.0 for the charts and maps of the exercises.

### Before

- Under the old name Stevin Physics, there was a version 0.9.0 (19 December 2026). JQuanta Physics starts again at 0.1.0, with new package names: `jquanta.physics`.

Did you use Stevin Physics 0.9.0? Then change these four things, and your program works again:

| In 0.9.0 | Now |
|---|---|
| `io.github.markhm:stevin-physics` in your pom.xml | `dev.jquanta:jquanta-physics` |
| `import stevin.physics...` | `import jquanta.physics...`: the same packages, with a new first part |
| `Flight.Moment` | `Flight.Snapshot` |
| `Material.ALUMINIUM` | `Material.ALUMINUM` |

All other classes and methods kept their names.
