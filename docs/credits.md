# Thanks and sources

JQuanta Physics stands on the work of others. These are the people and projects that we thank, and the sources that we used.

## Who made it

Made by [Mark Hissink Muller](https://github.com/markhm) and [Claude Code](https://claude.com/claude-code), an AI assistant that writes programs and texts.

## DJUnits

**By [Alexander Verbraeck](https://github.com/averbraeck), Peter Knoppers and Wouter Schakel, at Delft University of Technology.**

Without DJUnits, there would be no JQuanta Physics. It knows what a speed is, how many meters go in a mile, and that a distance divided by a time is a speed. All our formulas calculate with it, and it is the reason that Java can check our physics.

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
| [JXMapViewer2](https://github.com/msteiger/jxmapviewer2) | Moves and zooms our maps | GNU LGPL |
| [pandoc](https://pandoc.org/) | Makes the web pages of the exercises | GPL 2.0 or later |

DJUnits brings a few libraries of its own: DJUtils (BSD 3-Clause), SLF4J (MIT), Logback (EPL 1.0 or LGPL 2.1) and Jakarta Annotations (EPL 2.0 or GPL 2.0 with the Classpath Exception).

None of this software is copied into our code, and each project keeps its own license. Maven downloads the Java libraries when you build the project.

## Where our numbers come from

- **The Sun, the planets and the Moon:** the [planetary fact sheets](https://nssdc.gsfc.nasa.gov/planetary/factsheet/) of NASA.
- **The map of the Earth:** the [Blue Marble](https://commons.wikimedia.org/wiki/File:Whole_world_-_land_and_oceans.jpg) of NASA Earth Observatory, made smaller. It is in the public domain.
- **The magnetic field of the Earth:** 31.2 microtesla at the equator, from the [dipole model](https://en.wikipedia.org/wiki/Dipole_model_of_Earth%27s_magnetic_field) on Wikipedia.
- **The materials:** values from the tables in [University Physics](https://openstax.org/details/books/university-physics-volume-1) by William Moebs, Samuel J. Ling and Jeff Sanny, published by OpenStax (CC BY-NC-SA 4.0). We also test some of our formulas with the answers from this book. You can read it for free.
- **The density of air:** the International Standard Atmosphere, at sea level and 15 degrees Celsius.
- **The constants of Stefan-Boltzmann and Wien:** [NIST](https://physics.nist.gov/cuu/Constants/), CODATA 2022. The other fundamental constants come from DJUnits.
- **The golf ball:** that a smooth ball has about twice as much drag comes from [Scientific American](https://www.scientificamerican.com/article/how-do-dimples-in-golf-ba/). The other numbers are rounded, and the lift is our own estimate.
- **The journey to a star:** the [distance to Proxima Centauri](https://en.wikipedia.org/wiki/Proxima_Centauri) and the [energy that the world uses](https://ourworldindata.org/grapher/primary-energy-cons) (Our World in Data, for 2025).
- **The clock that was too slow:** [Jean Richer](https://en.wikipedia.org/wiki/Jean_Richer) in Cayenne, with the number of 2 minutes and 28 seconds a day that Isaac Newton gives.
- **The rescue at sea:** we made up the story. The density of jet fuel, 1.77 pounds per liter, and the plane that ran out of fuel come from the story of the [Gimli Glider](https://en.wikipedia.org/wiki/Gimli_Glider).
- **Land on the Moon:** the idea goes back to the [Lunar Landing Game](https://en.wikipedia.org/wiki/Lunar_Lander_(video_game_genre)) that Jim Storer wrote in 1969.
- **The lemons:** a lemon gives [0.9 volt, and up to about 1 milliampere](https://en.wikipedia.org/wiki/Lemon_battery). The resistance inside is what you calculate from these two. The phone, the lamp and the AA battery have rounded numbers.
- **The airbag:** the limit of 80 times gravity for 3 milliseconds comes from an [American rule](https://www.law.cornell.edu/cfr/text/49/571.201) for dashboards. How fast the airbag is full, and how far everything gives way, are our own estimates.
- **The ambulance:** the story of Buys Ballot comes from the [KNMI](https://www.knmi.nl/over-het-knmi/nieuws/doppler-experiment-buys-ballot-160-jaar-geleden), which he founded, and from [Physics Today](https://physicstoday.aip.org/features/the-fall-and-rise-of-the-doppler-effect).
- **The balloon under the sea:** the [density of seawater](https://en.wikipedia.org/wiki/Seawater). The numbers for the diving bottle are rounded.
- **What a fish sees:** [Snell's window](https://en.wikipedia.org/wiki/Snell%27s_window), the [archerfish](https://en.wikipedia.org/wiki/Archerfish), the [principle of Fermat](https://en.wikipedia.org/wiki/Fermat%27s_principle), and the refractive index for [red and violet light](https://en.wikipedia.org/wiki/Optical_properties_of_water_and_ice).
- **The power line:** the nine wires, the current and the 80 meters that we test our formula with come from the [official calculation](https://rvo.nl/sites/default/files/2022-08/Magneetvelden-Zuid-West-380-kV-Oost-fase-1.pdf) of DNV for the line from Geertruidenberg to Eindhoven (2022, in Dutch). It follows the [guide of the RIVM](https://www.rivm.nl/sites/default/files/2023-04/Handreiking%20voor%20het%20berekenen%20van%20de%20magneetveldzone%20bij%20bovengrondse%20hoogspanningslijnen%2C%20versie%205.0%2C%2021%20april%202023.pdf). The limits come from the [RIVM](https://www.rivm.nl/hoogspanningslijnen/herijkt-voorzorgbeleid), [ICNIRP](https://www.icnirp.org/cms/upload/publications/ICNIRPLFgdl.pdf), the [European Union](https://eur-lex.europa.eu/eli/reco/1999/519/oj) and the [World Health Organization](https://web.archive.org/web/2020/https://www.who.int/peh-emf/publications/facts/fs322/en/).
- **The proton:** [Explorer 1](https://en.wikipedia.org/wiki/Explorer_1), the [Van Allen belt](https://en.wikipedia.org/wiki/Van_Allen_radiation_belt), [free neutron decay](https://en.wikipedia.org/wiki/Free_neutron_decay), the [magnetic mirror](https://en.wikipedia.org/wiki/Magnetic_mirror) and the [South Atlantic Anomaly](https://en.wikipedia.org/wiki/South_Atlantic_Anomaly), all on Wikipedia. The 50 megaelectronvolts and the starting place are our own choice, inside the belt.
- **The wires of a power line:** the resistance of 0.1095 ohm per kilometer and the largest current of 680 amperes of the wire Al/St 265/35 come from a [data sheet](https://www.hsp-online.de/Product/aluminium-conductor-steel-reinforced-acsr-265-35-264-al1-34-st1a-297-7-mm%C2%B2-o-22-4-mm-31/) of the supplier HSP. Bundles of wires, and why they help against sparks, come from [Bündelleiter](https://de.wikipedia.org/wiki/B%C3%BCndelleiter) on the German Wikipedia, [Overhead power line](https://en.wikipedia.org/wiki/Overhead_power_line), [Dielectric strength](https://en.wikipedia.org/wiki/Dielectric_strength) and [Corona discharge](https://en.wikipedia.org/wiki/Corona_discharge). The line of 1150 kilovolts is the [Ekibastuz–Kokshetau line](https://en.wikipedia.org/wiki/Ekibastuz%E2%80%93Kokshetau_high-voltage_line). The 600 megawatts and the 100 kilometers are our own choice.
- **The routes of the power lines:** © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright). The files in `exercises/src/main/resources/corridors` have their own license, the [Open Database License](https://opendatacommons.org/licenses/odbl/). You may use and change them, if you name OpenStreetMap and share your changed data in the same way.
- **The parachute and the Moon lander:** rounded numbers that we chose ourselves, so that the exercises work out well.

## Simon Stevin

Simon Stevin (1548-1620) explained physics in a language that everybody could read. Read more about [his life](https://en.wikipedia.org/wiki/Simon_Stevin) and [his experiment in Delft](https://en.wikipedia.org/wiki/Delft_tower_experiment).
