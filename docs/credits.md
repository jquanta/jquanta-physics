# Thanks and sources

Stevin Physics stands on the work of others. These are the people and projects that we thank, and the sources that we used.

## DJUnits

**By [Alexander Verbraeck](https://github.com/averbraeck), Peter Knoppers and Wouter Schakel, at Delft University of Technology.**

Without DJUnits, there would be no Stevin Physics. It knows what a speed is, how many meters go in a mile, and that a distance divided by a time is a speed. All our formulas calculate with it, and it is the reason that Java can check our physics.

- Website: [djunits.org](https://djunits.org/manual/)
- Code: [github.com/averbraeck/djunits](https://github.com/averbraeck/djunits)
- Version that we use: 6.1.0
- License: BSD 3-Clause

## JFreeChart

**By David Gilbert and contributors.**

JFreeChart draws all our charts. Our own `SimpleChart` is only a small layer on top, so that you can start with three lines of code. JFreeChart can do much more: if `SimpleChart` gets too simple for you, look there.

- Website: [jfree.org/jfreechart](https://www.jfree.org/jfreechart/)
- Code: [github.com/jfree/jfreechart](https://github.com/jfree/jfreechart)
- Version that we use: 1.5.6
- License: GNU LGPL, version 2.1 or later

## Other software

| Project | What it does for us | License |
|---|---|---|
| [JUnit](https://junit.org/) | Runs all our tests | EPL 2.0 |
| [pandoc](https://pandoc.org/) | Makes the web pages of the exercises | GPL 2.0 or later |

DJUnits brings a few libraries of its own: DJUtils (BSD 3-Clause), SLF4J (MIT), Logback (EPL 1.0 or LGPL 2.1) and Jakarta Annotations (EPL 2.0 or GPL 2.0 with the Classpath Exception).

None of this software is copied into our code, and each project keeps its own license. Maven downloads the Java libraries when you build the project.

## Where our numbers come from

- **The Sun, the planets and the Moon:** the [planetary fact sheets](https://nssdc.gsfc.nasa.gov/planetary/factsheet/) of NASA.
- **The materials:** values from the tables in [University Physics](https://openstax.org/details/books/university-physics-volume-1) by William Moebs, Samuel J. Ling and Jeff Sanny, published by OpenStax (CC BY-NC-SA 4.0). We also test some of our formulas with the answers from this book. You can read it for free.
- **The density of air:** the International Standard Atmosphere, at sea level and 15 degrees Celsius.
- **The constants of Stefan-Boltzmann and Wien:** [NIST](https://physics.nist.gov/cuu/Constants/), CODATA 2022. The other fundamental constants come from DJUnits.
- **The golf ball:** that a smooth ball has about twice as much drag comes from [Scientific American](https://www.scientificamerican.com/article/how-do-dimples-in-golf-ba/). The other numbers are rounded, and the lift is our own estimate.
- **The journey to a star:** the [distance to Proxima Centauri](https://en.wikipedia.org/wiki/Proxima_Centauri) and the [energy that the world uses](https://ourworldindata.org/grapher/primary-energy-cons) (Our World in Data, for 2025).
- **The clock that was too slow:** [Jean Richer](https://en.wikipedia.org/wiki/Jean_Richer) in Cayenne, with the number of 2 minutes and 28 seconds a day that Isaac Newton gives.
- **The rescue at sea:** we made up the story. The density of jet fuel, 1.77 pounds per liter, and the plane that ran out of fuel come from the story of the [Gimli Glider](https://en.wikipedia.org/wiki/Gimli_Glider).
- **The parachute and the Moon lander:** rounded numbers that we chose ourselves, so that the exercises work out well.

## Our name

Simon Stevin (1548-1620) explained physics in a language that everybody could read. Read more about [his life](https://en.wikipedia.org/wiki/Simon_Stevin) and [his experiment in Delft](https://en.wikipedia.org/wiki/Delft_tower_experiment).
