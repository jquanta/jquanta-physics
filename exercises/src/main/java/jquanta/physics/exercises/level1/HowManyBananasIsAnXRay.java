package jquanta.physics.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.modern.Radiation;
import org.djunits.quantity.AbsorbedDose;
import org.djunits.quantity.Duration;
import org.djunits.quantity.EquivalentDose;
import org.djunits.quantity.Mass;
import org.djunits.quantity.RadioActivity;

import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-1/12_how_many_bananas_is_an_x_ray.
 */
public class HowManyBananasIsAnXRay {

    /** One banana: the dose of the potassium in it, if your body would keep all of it. */
    static final EquivalentDose BANANA = new EquivalentDose(0.1, EquivalentDose.Unit.muSv);

    static final EquivalentDose DENTAL_X_RAY = new EquivalentDose(0.005, EquivalentDose.Unit.mSv);
    static final EquivalentDose CHEST_X_RAY = new EquivalentDose(0.04, EquivalentDose.Unit.mSv);
    /** From Amsterdam to New York, one way. */
    static final EquivalentDose FLIGHT_TO_NEW_YORK = new EquivalentDose(35.9, EquivalentDose.Unit.muSv);
    static final EquivalentDose CT_SCAN_OF_THE_BELLY = new EquivalentDose(10, EquivalentDose.Unit.mSv);
    /** All natural radiation in a year, for somebody in the Netherlands. */
    static final EquivalentDose NATURAL_YEAR = new EquivalentDose(1.7, EquivalentDose.Unit.mSv);
    /** The most that somebody who works with radiation may get in a year. */
    static final EquivalentDose WORKER_LIMIT = new EquivalentDose(20, EquivalentDose.Unit.mSv);

    static final Duration YEAR = new Duration(365, Duration.Unit.day);

    /** Something that gives you a dose. */
    record Dose(String what, EquivalentDose dose) {
    }

    static final List<Dose> DOSES = List.of(
            new Dose("A dental X-ray", DENTAL_X_RAY),
            new Dose("An X-ray of your lungs", CHEST_X_RAY),
            new Dose("A flight to New York", FLIGHT_TO_NEW_YORK),
            new Dose("A year in the Netherlands", NATURAL_YEAR),
            new Dose("A CT scan of the belly", CT_SCAN_OF_THE_BELLY),
            new Dose("The limit for workers, in a year", WORKER_LIMIT));

    /** Step 3: we chose this ourselves. */
    static final AbsorbedDose ONE_MILLIGRAY = new AbsorbedDose(1, AbsorbedDose.Unit.mGy);

    // Step 4
    static final Mass POTASSIUM_IN_A_BANANA = new Mass(422, Mass.Unit.mg);
    static final Mass ONE_GRAM = new Mass(1, Mass.Unit.g);
    /** The radioactivity of one gram of natural potassium, because a tiny part of it is potassium-40. */
    static final RadioActivity ONE_GRAM_OF_POTASSIUM = new RadioActivity(30.5, RadioActivity.Unit.Bq);
    /** The potassium-40 in a grown-up of 70 kilograms. */
    static final RadioActivity GROWN_UP = new RadioActivity(4200, RadioActivity.Unit.Bq);
    /** What the potassium-40 inside your own body gives you in a year. */
    static final EquivalentDose POTASSIUM_IN_YOUR_BODY = new EquivalentDose(0.16, EquivalentDose.Unit.mSv);

    // Step 5: the days of the year on which something happens
    static final Duration DAY_OF_THE_DENTIST = days(40);
    static final Duration DAY_TO_NEW_YORK = days(200);
    static final Duration DAY_BACK_HOME = days(214);

    // Extra challenges
    static final EquivalentDose FLIGHT_TO_BARCELONA_AND_BACK = new EquivalentDose(10.1, EquivalentDose.Unit.muSv);
    /** The highest dose of somebody of the crew of KLM, in 2019. */
    static final EquivalentDose HIGHEST_DOSE_OF_A_PILOT = new EquivalentDose(5.1, EquivalentDose.Unit.mSv);
    static final EquivalentDose RADON_IN_A_YEAR = new EquivalentDose(0.44, EquivalentDose.Unit.mSv);

    public static void main(String[] args) {
        // Step 1
        System.out.println("An X-ray of your lungs is " + Math.round(bananas(CHEST_X_RAY)) + " bananas");

        // Step 2
        for (Dose dose : DOSES) {
            System.out.printf("%s: %.0f bananas, like %.1f days of living here%n", dose.what(), bananas(dose.dose()),
                    daysOfLivingHere(dose.dose()).getInUnit(Duration.Unit.day));
        }
        System.out.printf("Living here: %.1f bananas a day%n", bananasPerDay(NATURAL_YEAR));
        System.out.printf("A CT scan of the belly is like %.1f years of living here%n",
                yearsOfLivingHere(CT_SCAN_OF_THE_BELLY));

        // Step 3
        System.out.println("1 mGy of X-rays: " + Radiation.equivalentDose(ONE_MILLIGRAY, Radiation.PHOTONS)
                .format(EquivalentDose.Unit.mSv));
        System.out.println("1 mGy of alpha particles: " + Radiation.equivalentDose(ONE_MILLIGRAY, Radiation.ALPHA_PARTICLES)
                .format(EquivalentDose.Unit.mSv));
        System.out.println("The wrong way, with as(): " + ONE_MILLIGRAY.as(EquivalentDose.Unit.mSv)
                .format(EquivalentDose.Unit.mSv));

        // Step 4
        RadioActivity banana = radioactivity(POTASSIUM_IN_A_BANANA);
        System.out.println("A banana: " + banana.format(RadioActivity.Unit.Bq));
        System.out.printf("A grown-up is as radioactive as %.0f bananas%n", GROWN_UP.divide(banana).si);
        System.out.printf("Your own potassium: %.0f bananas a year, %.1f a day%n", bananas(POTASSIUM_IN_YOUR_BODY),
                bananasPerDay(POTASSIUM_IN_YOUR_BODY));

        // Step 5
        chart().show();
        System.out.println("After a year with the trip: " + doseWithTheTrip(YEAR).format(EquivalentDose.Unit.mSv));
        System.out.println("Flights to New York for a year of living here: " + flightsFor(NATURAL_YEAR));

        // Extra challenges
        System.out.printf("Barcelona and back: %.0f bananas%n", bananas(FLIGHT_TO_BARCELONA_AND_BACK));
        System.out.printf("The pilot: %d flights to New York, %.0f%% of the limit for workers%n",
                flightsFor(HIGHEST_DOSE_OF_A_PILOT), 100 * HIGHEST_DOSE_OF_A_PILOT.divide(WORKER_LIMIT).si);
        System.out.printf("Radon: %.0f bananas a day%n", bananasPerDay(RADON_IN_A_YEAR));
    }

    static Duration days(double days) {
        return new Duration(days, Duration.Unit.day);
    }

    /** How many bananas give the same dose. */
    static double bananas(EquivalentDose dose) {
        return dose.divide(BANANA).si;
    }

    /** How long you have to live in the Netherlands, to get this dose from natural radiation. */
    static Duration daysOfLivingHere(EquivalentDose dose) {
        return YEAR.scaleBy(dose.divide(NATURAL_YEAR).si);
    }

    static double yearsOfLivingHere(EquivalentDose dose) {
        return daysOfLivingHere(dose).divide(YEAR).si;
    }

    /** How many bananas a day this dose in a year is. */
    static double bananasPerDay(EquivalentDose perYear) {
        return bananas(perYear) / YEAR.getInUnit(Duration.Unit.day);
    }

    /** The radioactivity of this much natural potassium. */
    static RadioActivity radioactivity(Mass potassium) {
        return ONE_GRAM_OF_POTASSIUM.scaleBy(potassium.divide(ONE_GRAM).si);
    }

    /** The natural dose from the start of the year until this day. */
    static EquivalentDose naturalDose(Duration time) {
        return NATURAL_YEAR.scaleBy(time.divide(YEAR).si);
    }

    /** The same, plus a dental X-ray and a trip to New York and back. */
    static EquivalentDose doseWithTheTrip(Duration time) {
        EquivalentDose dose = naturalDose(time);
        if (time.ge(DAY_OF_THE_DENTIST)) {
            dose = dose.add(DENTAL_X_RAY);
        }
        if (time.ge(DAY_TO_NEW_YORK)) {
            dose = dose.add(FLIGHT_TO_NEW_YORK);
        }
        if (time.ge(DAY_BACK_HOME)) {
            dose = dose.add(FLIGHT_TO_NEW_YORK);
        }
        return dose;
    }

    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("Your dose in a year");
        chart.setXAxis("Day of the year", Duration.Unit.day);
        chart.setYAxis("Dose since New Year", EquivalentDose.Unit.mSv);
        for (int day = 0; day <= 365; day++) {
            chart.addPoint("Only natural radiation", days(day), naturalDose(days(day)));
            chart.addPoint("With the dentist and a trip to New York", days(day), doseWithTheTrip(days(day)));
        }
        return chart;
    }

    /** How many flights to New York give at least this dose. Adds one flight at a time. */
    static int flightsFor(EquivalentDose dose) {
        int flights = 0;
        while (FLIGHT_TO_NEW_YORK.scaleBy(flights).lt(dose)) {
            flights++;
        }
        return flights;
    }
}
