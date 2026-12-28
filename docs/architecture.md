# Inside the physics library

All subjects of JQuanta are built in the same way, in layers. [The architecture](https://jquanta.dev/docs/architecture.html) shows how, what they share, and how to add a formula. This page is about what is special in physics.

![Programs at the top, the physics library and JQuanta Common in the middle, and DJUnits as the foundation](architecture.svg)

The first four exercises of level 1 don't use the library. That is on purpose: finding the formula is the exercise. From The impossible throw on, the exercises use it.

## From question to answer

How high does a ball get that you throw straight up at 50 km/h? This is how the layers work together:

1. **The program** asks the question, with quantities from DJUnits:

   ```java
   Speed ball = new Speed(50, Speed.Unit.km_h);
   Length height =
           Kinematics.highestPoint(ball, new Angle(90, Angle.Unit.deg));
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
    // does not compile: this is not a Length
    return energy.divide(mass);
}
```

Java can't catch everything:

- **Plain numbers** have no unit. If you forget the 1/2 in 1/2 * m * v^2, the answer is still an energy, but twice too much. That is why every formula has a test.
- **Steps that DJUnits has no name for**, such as m²/s², are checked when the program runs instead of while you type. `Root` and `as(..)` do this.

## Where do constants live?

1. **Does DJUnits have it already?** Then use that one, such as the speed of light.
2. **Does it belong to a material or a planet?** Then it is in `Material` or `SolarSystem`.
3. **Is it the same everywhere?** Then it is in `PhysicalConstants`, with its unit and where we found it.

Gravity is special, because it depends on where you are. So most formulas with gravity come in two versions: one for Earth, and one where you choose the gravity yourself:

```java
Dynamics.weight(you);
Dynamics.weight(you, SolarSystem.MOON.gravity());
```

## Formula or simulation?

A formula gives the answer at once, but there is not always one. If a ball flies through the air, the drag depends on the speed, and the drag changes the speed. `Flight` solves that like a computer game does: it calculates where the ball is 5 milliseconds later, and starts again.

Without air, the formula and the simulation must agree. `FlightTest` checks that.

## What comes from JQuanta Common?

What more than one subject needs exists once, in JQuanta Common. The library uses only the parts that calculate. `Navigation`, for example, asks `GreatCircle` and `RhumbLine` how far it is over the round Earth. So a formula and a map always give the same answer.

The library never opens a window: charts and animations are for the exercises. `OnlyCalculationsTest` checks that.

## Packages

Every part of physics has its own package. Packages may use each other, but never in a circle: `matter` uses `mechanics`, so `mechanics` does not use `matter`. `PhysicalConstants` is above them all, because it belongs to all of them. `ArchitectureTest` fails if there is a circle.

The package `internal` has two helpers: `Root` for square roots, and `AbsoluteZero` for temperatures. They are public because all packages need them, but they are not meant for your own program. They can change at any time.
