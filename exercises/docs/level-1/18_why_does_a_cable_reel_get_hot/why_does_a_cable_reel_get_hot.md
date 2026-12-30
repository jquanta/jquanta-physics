# Why does a cable reel get hot?

**You plug a heater into a cable reel, and the heater gets warm. But the cable gets warm too. Why? And why must you unwind it first?**

![A cable reel between a socket and a heater. The heater gets 2,000 watts, and the cable on the reel glows red](reel.svg)

On many cable reels, there is a label with two numbers: how much power you may use when the cable is wound up, and how much when it is all unwound. The first number is much lower. In this exercise, you find out why.

- **Level:** 1, from about 13 years old
- **Physics:** current, resistance, and power that is lost as heat
- **Java:** your own methods that use each other, a loop over an array, and a chart
- **You get:** an empty file

**Guess first:** a heater of 1,000 watts leaves a bit of heat in the cable. How much more is it with a heater of 2,000 watts? The same, twice as much, or four times as much?

## The physics: a wire is a small heater

A current in a wire has to push its way through. That warms the wire: every wire is a small heater, whether you want it or not. Three formulas are enough:

- **current = power ÷ voltage**
- **voltage lost in the wire = current × resistance**
- **heat in the wire = voltage lost × current**

[`Electricity`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/electricity/Electricity.java) in the library knows the last two.

## Step 1: how much current?

A socket gives 230 volts. How much current does a heater of 2,000 watts need?

Work in `exercises/src/main/java/jquanta/physics/exercises/level1/WhyDoesACableReelGetHot.java`. Write a method `current`, that gets a power and gives back an `ElectricCurrent`.

<details>
<summary>Hint</summary>

```java
ElectricPotential socket = new ElectricPotential(
        230, ElectricPotential.Unit.V);
```

A `Power` divided by an `ElectricPotential` is an `ElectricCurrent`.

</details>

<details>
<summary>The answer</summary>

**8.7 amperes.**

</details>

## Step 2: heat in the cable

The cable is 40 meters long. Inside are copper wires of 1.5 square millimeters, and 1 meter of such a wire has a resistance of 0.0133 ohm.

1. How large is the resistance of the whole cable? Think: which way does the current go?
2. How much heat stays behind in the cable? And how much is that for each meter?

<details>
<summary>Hint: the resistance</summary>

The current goes to the heater through one wire, and comes back through another one. So it goes through 80 meters of wire.

```java
ElectricalResistance oneMeter = new ElectricalResistance(
        0.0133, ElectricalResistance.Unit.ohm);
```

</details>

<details>
<summary>Hint: the heat</summary>

Use `Electricity.voltage(current, resistance)` for the voltage that is lost in the cable, and then `Electricity.power(voltage, current)`.

</details>

<details>
<summary>The answer</summary>

The cable has **1.06 ohm**, and **80 watts** stay behind in it. That's 4% of what the heater uses.

On the floor, that is 2 watts for every meter. The air takes it away, and you hardly feel it. But wound up, all 80 watts are together in something as big as a bucket, and the outside of the cable keeps the inside warm. So it gets hotter and hotter, until the plastic melts.

</details>

## Step 3: twice as much?

Now try 500, 1,000, 2,000 and 3,000 watts. How much heat is in the cable? Was your guess right?

Then draw a [chart](../../drawing_a_chart.md) from 0 to 3,000 watts, in steps of 100.

<details>
<summary>What the chart should look like</summary>

![A curve that starts flat and climbs faster and faster: 20 watts of heat at 1,000 watts, 80 at 2,000, and 181 at 3,000](cable_chart.png)

</details>

<details>
<summary>The answer</summary>

| You plug in | Current | Heat in the cable |
|---|---|---|
| 500 W | 2.2 A | 5 W |
| 1,000 W | 4.3 A | 20 W |
| 2,000 W | 8.7 A | 80 W |
| 3,000 W | 13.0 A | 181 W |

Twice the power gives **four times** the heat. Why? With twice the current, twice as much voltage is lost, *and* twice as much current goes through it. Two times two is four.

</details>

**Don't test this at home.** A reel that is wound up with a heater on it can start a fire. Always unwind the whole cable before you use something strong. Many reels have a switch that turns them off when they get too hot, but don't count on it.

## Now think bigger

A wind farm sends 600 megawatts to a city, 100 kilometers away. That is 300,000 of your heaters, and a cable 2,500 times as long. If the wires get warm, all that heat is lost.

You need less current, for the same power. Look at the first formula again. What can you change?

<details>
<summary>The idea</summary>

The voltage! With twice the voltage, you need half the current. And how much less heat is that? You know it already.

</details>

## How sure is this?

- **From real sources:** the resistance of the wire, and that a cable reel gets hot when it's wound up.
- **Our choice:** a cable of 40 meters, and the heaters.
- **Left out:** a warm wire has a bit more resistance, so in real life it gets even hotter. And the heater gets a bit less than 230 volts: the cable takes about 9 of them. That is only 4%, so our answer is close. We don't calculate how hot the cable gets: that depends on how it is wound up.

## Extra challenges

- **A thicker cable.** With copper of 2.5 square millimeters instead of 1.5, the resistance is 2.5 ÷ 1.5 times as small. How much heat is left with the heater of 2,000 watts?
- **A short cable.** What if it's 10 meters?
- **A phone charger** of 20 watts, on the long cable. Do you have to unwind it?

<details>
<summary>Some answers</summary>

- **A thicker cable:** 48 watts.
- **A short cable:** 20 watts, a quarter.
- **A phone charger:** 0.008 watts. The cable doesn't even notice.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The resistance:** at most 13.3 ohm for 1,000 meters at 20 °C, from the page of a cable maker, [Nexans](https://www.nexans.dk/en/products/Specialty-LV-cables-and-flexible-cords/H05VV-F-R-536929548/product~22532831-255-01~.html).
- **The two numbers on the label, the switch, and the fire:** [Brennenstuhl](https://www.brennenstuhl.com/en-HR/selection-of-themes/safety/why-you-should-always-unwind-a-cable-reel-completely-and-untangle-an-extension-cable-completely), a maker of cable reels.
- **The heat that can't get out:** a [warning](https://hsa.ie/eng/Safety_Alerts/2014/Electric_Cable_Reel_Alert) of the Health and Safety Authority of Ireland.

## Go on in JQuanta Energy

You found the secret of the whole power grid, in a cable reel. In [JQuanta Energy](https://jquanta.dev/energy/), you use it for real:

- [Why so many volts?](https://jquanta.dev/energy/exercises/docs/level-2/3_why_so_many_volts/why_so_many_volts.html): bring the 600 megawatts to the city, and find out why a power line has 380,000 volts.
- [When do you charge the car?](https://jquanta.dev/energy/exercises/docs/level-1/2_charge_the_car/charge_the_car.html): for some hours, you got money for using electricity. This one is level 1 too.
- [Every car charges at six](https://jquanta.dev/energy/exercises/docs/level-3/2_every_car_at_six/every_car_at_six.html): what if the whole street plugs in at the same time?

**Next:** [When does the Tower of Pisa fall?](../19_when_does_the_tower_of_pisa_fall/when_does_the_tower_of_pisa_fall.md)
