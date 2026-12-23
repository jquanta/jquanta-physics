# What changed

Every version of JQuanta Physics, newest first. The version on top, with "Not released yet", is the one that is being made: add a line there for every change that you notice when you use it. Start a version with one sentence that sums it up: the page Development shows it on the line of that version.

## 0.2.0

Not released yet.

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
