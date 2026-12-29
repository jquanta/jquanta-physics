package jquanta.physics.quantum;

import org.djunits.quantity.Energy;

/// Metals, and how hard they hold on to their electrons.
///
/// Source: [Work function](https://en.wikipedia.org/wiki/Work_function) on Wikipedia. A real piece of metal can differ by some
/// tenths of an electronvolt: it depends on how clean and how smooth it is.
public enum Metal {
    /// Lets its electrons go more easily than any other metal here.
    CESIUM(1.95),
    /// The metal in bananas.
    POTASSIUM(2.29),
    /// The metal in kitchen salt.
    SODIUM(2.75),
    /// The metal in your bones.
    CALCIUM(2.87),
    /// The metal in fireworks that burn white.
    MAGNESIUM(3.66),
    /// Holds on to its electrons the most here.
    GOLD(5.10);

    private final Energy workFunction;

    Metal(double electronvolts) {
        workFunction = new Energy(electronvolts, Energy.Unit.eV);
    }

    /// The energy that you need to get one electron out: the work function.
    public Energy workFunction() {
        return workFunction;
    }
}
