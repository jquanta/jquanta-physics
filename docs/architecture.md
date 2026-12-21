# The architecture

There are three layers. A layer never uses the ones above it.

![Programs at the top, the physics library and SimpleChart in the middle, and DJUnits as the foundation](architecture.svg)

## The three layers

| Layer | What it knows | Where it lives |
|---|---|---|
| **Programs** | The question, such as "How far does a car drive before it stops?" | `jquanta.physics.exercises` |
| **Building blocks** | How it works: the formulas, the data, and how to draw a chart | `jquanta.physics`, and `SimpleChart`, `SimpleAnimation`, `PlanetaryAnimation` and `Animation3D` in `jquanta.common.charts` |
| **Foundation** | What a speed is, and that a distance divided by a time is a speed | The DJUnits library |

The first four exercises of level 1 don't use `jquanta.physics`. That is on purpose: finding the formula is the exercise. From The impossible throw on, the exercises use the library.

## From question to answer

How high does a ball get that you throw straight up at 50 km/h? This is how the layers work together:

1. **The program** asks the question, with quantities from DJUnits:

   ```java
   Speed ball = new Speed(50, Speed.Unit.km_h);
   Length height = Kinematics.highestPoint(ball, new Angle(90, Angle.Unit.deg));
   ```

2. **The building block** `Kinematics` knows how it works. Gravity is the brake of the ball, so this is the same formula as for a car that brakes:

   ```java
   Duration brakingTime = speed.divide(deceleration);
   return speed.scaleBy(0.5).multiply(brakingTime);
   ```

3. **The foundation** does the calculation and watches over the units. Speed divided by acceleration is a time, and speed times time is a distance: 9.8 meters.

## Java checks the physics

The formulas calculate with quantities instead of plain numbers. Only the sine and cosine of an angle and the square root need the number itself. That way, Java can see whether a formula makes sense. Suppose that you forget gravity when you calculate how high something gets:

```java
public static Length heightFromEnergy(Energy energy, Mass mass) {
    return energy.divide(mass); // does not compile: this is not a Length
}
```

Java can't catch everything:

- **Plain numbers** have no unit. If you forget the 1/2 in 1/2 * m * v^2, the answer is still an energy, but twice too much. That is why every formula has a test.
- **Steps that DJUnits has no name for**, such as m²/s², are checked when the program runs instead of while you type. `Root` and `as(..)` do this.

## Where do constants live?

1. **Look in DJUnits first.** `org.djunits.util.Constants` has the speed of light, Planck's constant and many more.
2. **Does it belong to a material or a planet?** Then it is in `Material` or `SolarSystem`.
3. **Is it the same everywhere?** Put it in `PhysicalConstants`, with its unit and where you found it. Only add what a formula needs.
4. **Never write down how to convert units**, such as 3.6 for km/h. DJUnits does that for you.

Gravity is special, because it depends on where you are. So most formulas with gravity come in two versions: one for Earth, and one where you choose the gravity yourself:

```java
Dynamics.weight(you);
Dynamics.weight(you, SolarSystem.MOON.gravity());
```

## Formula or simulation?

A formula gives the answer at once, but there is not always one. If a ball flies through the air, the drag depends on the speed, and the drag changes the speed. `Flight` solves that like a computer game does: it calculates where the ball is 5 milliseconds later, and starts again.

Without air, the formula and the simulation must agree. `FlightTest` checks that.

## Adding a formula

1. Choose the class it belongs to, or make a new one in a package of `jquanta.physics`.
2. Let it take quantities and return a quantity.
3. Write the formula in the comment, and say when it does not work. The formulas in `Kinematics`, for example, know nothing about air drag.
4. Test it with an answer that you calculated by hand or looked up.

## Two modules

- **`lib`** is the library. It needs nothing but DJUnits. For Maven, its name is `jquanta-physics`.
- **`exercises`** has the exercises and the examples. It needs the library and `jquanta-common`.

`SimpleChart`, `SimpleAnimation`, `PlanetaryAnimation` and `Animation3D` are not in this project. They are in `jquanta-common`, so that all subjects can use them. JFreeChart comes with it, and Maven downloads both.

So you can use the formulas in your own program, without getting the charts and the exercises too. That is why `lib` does not use `jquanta-common`.

The `pom.xml` in the root has the versions and settings for both. The ones in the modules only say what they are and what they need.

## Packages

Every subject has its own package. Packages may use each other, but never in a circle: `matter` uses `mechanics`, so `mechanics` does not use `matter`. `PhysicalConstants` is above them all, because it belongs to no subject. `ArchitectureTest` fails if there is a circle.

The package `internal` has two helpers: `Root` for square roots, and `AbsoluteZero` for temperatures. They are public because all packages need them, but they are not meant for your own program. They can change at any time.
