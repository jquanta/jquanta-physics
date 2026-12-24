package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.electricity.AlternatingCurrent;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-2/17_why_does_induction_not_heat_an_aluminum_pan.
 */
public class WhyDoesInductionNotHeatAnAluminumPan {

    /** The coil under the glass, from the application note AND9166 of onsemi. */
    static final ElectricalInductance COIL = ElectricalInductance.of(29.5, "muH");

    /** The hob has two of these capacitors. For the current through the coil, they are side by side. */
    static final ElectricalCapacitance ONE_CAPACITOR = new ElectricalCapacitance(680, ElectricalCapacitance.Unit.nF);

    /** The most power that the hob of the note gave, at 24.7 kHz. */
    static final Power FULL_POWER = new Power(2450, Power.Unit.W);

    /** The highest sound that young people hear. */
    static final Frequency HIGHEST_YOU_HEAR = new Frequency(20, Frequency.Unit.kHz);

    /** The top layer of the pan bottom in step 3. */
    static final Length TOP_LAYER = new Length(0.1, Length.Unit.mm);

    /** Household aluminum foil. */
    static final Length FOIL = new Length(0.016, Length.Unit.mm);

    /** The highest frequency of the "all-metal" hobs of Panasonic. */
    static final Frequency ALL_METAL_HOB = new Frequency(120, Frequency.Unit.kHz);

    /** A metal for the bottom of a pan: how hard a current gets through it, and how magnetic it is. */
    record Metal(String name, SIQuantity resistivity, double relativePermeability) {
    }

    // From the table of Moreland (1973), at 24 kHz
    static final Metal STEEL = new Metal("Carbon steel", microOhmMeter(0.23), 200);
    static final Metal ALUMINUM = new Metal("Aluminum", microOhmMeter(0.0285), 1);
    static final Metal COPPER = new Metal("Copper", microOhmMeter(0.0173), 1);
    static final List<Metal> METALS = List.of(STEEL, ALUMINUM, COPPER);

    public static void main(String[] args) {
        // Step 1
        System.out.println("Both capacitors together: " + capacitance().format(ElectricalCapacitance.Unit.muF));
        System.out.printf("The coil and the capacitors swing at %.1f kHz%n", kilohertz(frequency()));

        // Step 2
        for (int microfarad = 1; microfarad <= 4; microfarad++) {
            Frequency f = frequencyWith(new ElectricalCapacitance(microfarad, ElectricalCapacitance.Unit.muF));
            System.out.printf("%d µF: %.1f kHz. Can you hear it? %s%n", microfarad, kilohertz(f), canYouHear(f));
        }

        // Step 3
        for (Metal metal : METALS) {
            System.out.printf("%s: skin depth %.3f mm, %.0f%% of the heat in the top 0.1 mm%n", metal.name(),
                    skinDepth(metal, frequency()).getInUnit(Length.Unit.mm), percentInTopLayer(metal, TOP_LAYER));
        }

        // Step 4
        for (Metal metal : METALS) {
            System.out.printf("%s: %.4f milliohm. Steel gets %.0f times as much heat. With the same current: %.0f W%n",
                    metal.name(), surfaceResistance(metal, frequency()).getInUnit(ElectricalResistance.Unit.mohm),
                    timesAsMuchHeatInSteel(metal), heatWithSameCurrent(metal, frequency()).getInUnit(Power.Unit.W));
        }
        System.out.printf("For full power, aluminum needs %.1f times the current%n", timesTheCurrent(ALUMINUM, frequency()));

        // Step 5
        SimpleChart chart = new SimpleChart("Why does induction not heat an aluminum pan?");
        chart.setXAxis("Frequency", Frequency.Unit.kHz);
        chart.setYAxis("Heat in the pan, with the same current", Power.Unit.W);
        for (Metal metal : METALS) {
            for (int kilohertz = 10; kilohertz <= 100; kilohertz++) {
                Frequency f = new Frequency(kilohertz, Frequency.Unit.kHz);
                chart.addPoint(metal.name(), f, heatWithSameCurrent(metal, f));
            }
        }
        chart.show();
        System.out.printf("Aluminum gets as much heat as steel at %.1f MHz%n",
                frequencyForSameHeatAsSteel(ALUMINUM).getInUnit(Frequency.Unit.MHz));

        // Extra challenges
        System.out.printf("With 29.5 mH: %.0f Hz%n", frequencyWith(ElectricalInductance.of(29.5, "mH"), capacitance()).si);
        System.out.printf("Foil: %.2f milliohm, %.0f W%n", foilResistance().getInUnit(ElectricalResistance.Unit.mohm),
                heatInFoil().getInUnit(Power.Unit.W));
        System.out.printf("Aluminum at 120 kHz: %.0f W. For full power, it needs %.1f times the current%n",
                heatWithSameCurrent(ALUMINUM, ALL_METAL_HOB).getInUnit(Power.Unit.W), timesTheCurrent(ALUMINUM, ALL_METAL_HOB));
    }

    /** A resistivity, such as 0.23 µΩ·m: a resistance times a length. */
    static SIQuantity microOhmMeter(double value) {
        return new ElectricalResistance(value, ElectricalResistance.Unit.muohm).multiply(new Length(1, Length.Unit.m));
    }

    static double kilohertz(Frequency frequency) {
        return frequency.getInUnit(Frequency.Unit.kHz);
    }

    /** The two capacitors side by side: their capacitances add up. */
    static ElectricalCapacitance capacitance() {
        return ONE_CAPACITOR.add(ONE_CAPACITOR);
    }

    /** The frequency of the hob: its coil and its two capacitors. */
    static Frequency frequency() {
        return frequencyWith(capacitance());
    }

    /** The frequency of the same coil with another capacitor. */
    static Frequency frequencyWith(ElectricalCapacitance capacitance) {
        return frequencyWith(COIL, capacitance);
    }

    static Frequency frequencyWith(ElectricalInductance coil, ElectricalCapacitance capacitance) {
        return AlternatingCurrent.resonantFrequency(coil, capacitance);
    }

    /** Could young people hear the coil buzz at this frequency? */
    static boolean canYouHear(Frequency frequency) {
        return frequency.le(HIGHEST_YOU_HEAR);
    }

    static Length skinDepth(Metal metal, Frequency frequency) {
        return AlternatingCurrent.skinDepth(metal.resistivity(), metal.relativePermeability(), frequency);
    }

    /**
     * Which part of the heat is made in the top layer of the bottom, in percent. The current gets smaller deeper down, and
     * the heat goes with the current squared: 1 - e^(-2 d / δ).
     */
    static double percentInTopLayer(Metal metal, Length layer) {
        double depths = layer.divide(skinDepth(metal, frequency())).si;
        return 100 * (1 - Math.exp(-2 * depths));
    }

    /** The resistance of one square of the pan bottom. With the same current, the heat goes with this. */
    static ElectricalResistance surfaceResistance(Metal metal, Frequency frequency) {
        return AlternatingCurrent.surfaceResistance(metal.resistivity(), metal.relativePermeability(), frequency);
    }

    /** How many times as much heat a steel pan gets as a pan of this metal, with the same current in the coil. */
    static double timesAsMuchHeatInSteel(Metal metal) {
        return surfaceResistance(STEEL, frequency()).divide(surfaceResistance(metal, frequency())).si;
    }

    /**
     * The heat in a pan of this metal, at this frequency, with the same current as the one that gives a steel pan the full
     * power at the frequency of the hob. Heat is current squared times resistance, so with the same current, it goes with the
     * resistance.
     */
    static Power heatWithSameCurrent(Metal metal, Frequency frequency) {
        return FULL_POWER.scaleBy(surfaceResistance(metal, frequency).divide(surfaceResistance(STEEL, frequency())).si);
    }

    /**
     * The frequency at which a pan of this metal gets as much heat as steel at the frequency of the hob. The surface
     * resistance is √(π f µ₀ µᵣ ρ), so f × µᵣ × ρ must be the same.
     */
    static Frequency frequencyForSameHeatAsSteel(Metal metal) {
        double steel = STEEL.relativePermeability() * STEEL.resistivity().si;
        double other = metal.relativePermeability() * metal.resistivity().si;
        return frequency().scaleBy(steel / other);
    }

    /** Foil is much thinner than the skin depth, so the current fills it all. */
    static ElectricalResistance foilResistance() {
        return AlternatingCurrent.surfaceResistance(ALUMINUM.resistivity(), ALUMINUM.relativePermeability(), frequency(), FOIL);
    }

    static Power heatInFoil() {
        return FULL_POWER.scaleBy(foilResistance().divide(surfaceResistance(STEEL, frequency())).si);
    }

    /** How many times as much current this metal needs at this frequency, to get the full power: heat goes with I². */
    static double timesTheCurrent(Metal metal, Frequency frequency) {
        return Math.sqrt(FULL_POWER.divide(heatWithSameCurrent(metal, frequency)).si);
    }
}
