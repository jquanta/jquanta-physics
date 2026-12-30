package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static jquanta.physics.PhysicalConstants.EARTH_GRAVITY;

/** Solution of the exercise in exercises/docs/level-2/23_why_do_soldiers_break_step/why_do_soldiers_break_step.md. */
public class WhyDoSoldiersBreakStep {

    /** A bridge that moves up and down by itself, in its own rhythm. It loses energy because of its drag, in newtons for each m/s. */
    record Bridge(Mass mass, Frequency rhythm, double drag) {

        /** How hard it pulls itself back, in newtons for each meter. */
        double stiffness() {
            double omega = 2 * Math.PI * rhythm.si;
            return mass.si * omega * omega;
        }

        Bridge withDrag(double newDrag) {
            return new Bridge(mass, rhythm, newDrag);
        }
    }

    /** Where the bridge is at one moment, how fast it moves, and where the weight of step 5 is. */
    record Moment(Length height, Speed speed, Length weightHeight, Speed weightSpeed) {
        static final Moment STILL = new Moment(Length.ZERO, Speed.ZERO, Length.ZERO, Speed.ZERO);
    }

    /** Somebody or something that pushes at the bridge. */
    interface Push {
        Force at(Duration time);
    }

    /** A weight on a spring, below the bridge. */
    record Weight(Mass mass, Frequency rhythm, double damping) {
        static final Weight NONE = new Weight(Mass.ZERO, hertz(1), 0);
    }

    /** Somebody who walks in their own rhythm. */
    record Walker(Frequency rhythm, Duration start) {

        /** Between 1, for the hardest push, and -1. */
        double wave(Duration time) {
            return Math.sin(2 * Math.PI * rhythm.si * (time.si + start.si));
        }
    }

    static final Duration STEP = new Duration(0.005, Duration.Unit.s);
    static final Mass PERSON = new Mass(75, Mass.Unit.kg);
    static final int SOLDIERS = 74;
    /** Our own bridge. It moves up and down twice each second, and it calms down slowly: 0.5% of what stops it at once. */
    static final Bridge OURS = new Bridge(new Mass(20, Mass.Unit.t), hertz(2.0), 0.005 * 2 * 20_000 * 2 * Math.PI * 2.0);
    /** Step 5: 400 kilograms, 2% of the bridge. */
    static final Weight HELP = new Weight(new Mass(400, Mass.Unit.kg), hertz(1.96), 0.08);

    /** Step 6: one part of the Millennium Bridge, that moves sideways. */
    static final Bridge MILLENNIUM = new Bridge(new Mass(113, Mass.Unit.t), hertz(1.035), 29_251);
    /** Step 6: with this many people, the drag is gone. */
    static final int LIMIT = 165;

    public static void main(String[] args) {
        // Step 1
        System.out.printf("One step pushes with %.0f N%n", push(1, hertz(2)).at(new Duration(0.125, Duration.Unit.s)).si);
        for (int seconds : new int[] {5, 10, 30, 60}) {
            System.out.printf("One soldier, after %d s: %.1f mm%n", seconds,
                    1000 * largest(OURS, Weight.NONE, push(1, hertz(2)), seconds(seconds)).si);
        }

        // Step 2
        for (double rhythm : new double[] {1.6, 1.8, 1.9, 2.0, 2.1, 2.2, 2.4}) {
            System.out.printf("%.1f Hz: %.1f mm%n", rhythm,
                    1000 * largest(OURS, Weight.NONE, push(1, hertz(rhythm)), seconds(60)).si);
        }
        resonanceChart().show();

        // Step 3
        System.out.printf("%d in step: %.0f mm after 30 s, %.0f mm after 60 s%n", SOLDIERS,
                1000 * largest(OURS, Weight.NONE, push(SOLDIERS, hertz(2)), seconds(30)).si,
                1000 * largest(OURS, Weight.NONE, push(SOLDIERS, hertz(2)), seconds(60)).si);

        // Step 4
        System.out.printf("Broken step, first crowd: %.0f mm%n", 1000 * largest(OURS, Weight.NONE, crowd(SOLDIERS, new Random(1)), seconds(60)).si);
        System.out.printf("Broken step, average of 100: %.0f mm%n", 1000 * brokenStep(SOLDIERS, 100).si);
        System.out.printf("Broken step, 4 times as many: %.0f mm%n", 1000 * brokenStep(4 * SOLDIERS, 100).si);

        // Step 5
        System.out.printf("In step, with the weight: %.0f mm%n", 1000 * largest(OURS, HELP, push(SOLDIERS, hertz(2)), seconds(60)).si);
        for (double rhythm = 1.6; rhythm < 2.45; rhythm += 0.1) {
            System.out.printf("%.1f Hz: %.0f mm%n", rhythm, 1000 * largest(OURS, HELP, push(SOLDIERS, hertz(rhythm)), seconds(60)).si);
        }

        // Step 6
        System.out.printf("One person takes away %.0f%n", MILLENNIUM.drag() / LIMIT);
        for (int people : new int[] {0, 100, 150, 165, 180, 200}) {
            System.out.printf("%d people: %.1f mm after 3 minutes%n", people, 1000 * sway(people, seconds(180)).si);
        }
        System.out.printf("With 40 times the drag: %d people%n", LIMIT * 40);

        // Extra challenges
        Push inStep = push(SOLDIERS, hertz(2));
        double safe = 0;
        while (largest(OURS, Weight.NONE, inStep, seconds(safe)).si < 0.10) {
            safe += 0.1;
        }
        System.out.printf("10 cm after %.1f s%n", safe);
        Weight lazy = new Weight(HELP.mass(), hertz(1.5), HELP.damping());
        System.out.printf("With a lazy weight: %.0f cm%n", 100 * largest(OURS, lazy, inStep, seconds(60)).si);
        Bridge concrete = OURS.withDrag(OURS.drag() * 1.3 / 0.5);
        System.out.printf("A concrete bridge: %.0f cm%n", 100 * largest(concrete, Weight.NONE, inStep, seconds(60)).si);
    }

    /** Step 1: this many people who all push at the same moment. */
    static Push push(int people, Frequency rhythm) {
        Force most = PERSON.multiply(EARTH_GRAVITY).scaleBy(0.4 * people);
        return time -> most.scaleBy(Math.sin(2 * Math.PI * rhythm.si * time.si));
    }

    /** Steps 1 and 5: the next moment of the bridge, a tiny bit later. */
    static Moment next(Moment now, Bridge bridge, Weight weight, Force push) {
        double step = STEP.si;
        double omega = 2 * Math.PI * weight.rhythm().si;
        // How hard the spring and the damper of the weight pull the bridge up
        double pull = weight.mass().si * (omega * omega * (now.weightHeight().si - now.height().si)
                + 2 * weight.damping() * omega * (now.weightSpeed().si - now.speed().si));
        double force = push.si - bridge.stiffness() * now.height().si - bridge.drag() * now.speed().si + pull;
        double speed = now.speed().si + force / bridge.mass().si * step;
        double weightSpeed = weight.mass().si == 0 ? 0 : now.weightSpeed().si - pull / weight.mass().si * step;
        return new Moment(meters(now.height().si + speed * step), new Speed(speed, Speed.Unit.m_s),
                meters(now.weightHeight().si + weightSpeed * step), new Speed(weightSpeed, Speed.Unit.m_s));
    }

    /** Step 1: how far the bridge moves up at most, in this time. */
    static Length largest(Bridge bridge, Weight weight, Push push, Duration duration) {
        Moment now = Moment.STILL;
        Length largest = Length.ZERO;
        long steps = Math.round(duration.si / STEP.si);
        for (long i = 0; i < steps; i++) {
            now = next(now, bridge, weight, push.at(STEP.scaleBy(i)));
            if (now.height().gt(largest)) {
                largest = now.height();
            }
        }
        return largest;
    }

    /** Step 4: people who all have their own rhythm, and who start at their own moment. */
    static Push crowd(int people, Random random) {
        List<Walker> all = new ArrayList<>();
        for (int i = 0; i < people; i++) {
            all.add(new Walker(hertz(random.nextGaussian(1.99, 0.173)), seconds(random.nextDouble())));
        }
        Force most = PERSON.multiply(EARTH_GRAVITY).scaleBy(0.4);
        return time -> most.scaleBy(all.stream().mapToDouble(one -> one.wave(time)).sum());
    }

    /** Step 4: the average of many crowds. */
    static Length brokenStep(int people, int crowds) {
        double total = IntStream.range(0, crowds).parallel()
                .mapToDouble(i -> largest(OURS, Weight.NONE, crowd(people, new Random(i)), seconds(60)).si).sum();
        return meters(total / crowds);
    }

    /** Step 6: how far the Millennium Bridge sways after this time. It starts with 1 millimeter. */
    static Length sway(int people, Duration duration) {
        Bridge bridge = MILLENNIUM.withDrag(MILLENNIUM.drag() * (1 - (double) people / LIMIT));
        Moment now = new Moment(new Length(1, Length.Unit.mm), Speed.ZERO, Length.ZERO, Speed.ZERO);
        double omega = 2 * Math.PI * bridge.rhythm().si;
        long steps = Math.round(duration.si / STEP.si);
        for (long i = 0; i < steps; i++) {
            now = next(now, bridge, Weight.NONE, Force.ZERO);
        }
        return meters(Math.hypot(now.height().si, now.speed().si / omega));
    }

    static Frequency hertz(double number) {
        return new Frequency(number, Frequency.Unit.Hz);
    }

    static Duration seconds(double number) {
        return new Duration(number, Duration.Unit.s);
    }

    static Length meters(double number) {
        return new Length(number, Length.Unit.m);
    }

    /** Steps 2 and 5: 74 soldiers in step, in every rhythm. */
    static SimpleChart resonanceChart() {
        SimpleChart chart = new SimpleChart("74 soldiers in step, for one minute");
        chart.setXAxis("Steps each second");
        chart.setYAxis("How far the bridge moves (cm)");
        for (int i = 150; i <= 250; i++) {
            Push push = push(SOLDIERS, hertz(i / 100.0));
            chart.addPoint("The bridge", i / 100.0, 100 * largest(OURS, Weight.NONE, push, seconds(60)).si);
            chart.addPoint("With a weight on a spring", i / 100.0, 100 * largest(OURS, HELP, push, seconds(60)).si);
        }
        return chart;
    }

    /** Step 6: how the Millennium Bridge sways, with different numbers of people. */
    static SimpleChart swayChart() {
        SimpleChart chart = new SimpleChart("The Millennium Bridge, one part of it");
        chart.setXAxis("Seconds");
        chart.setYAxis("How far it sways (mm)");
        for (int time = 0; time <= 180; time += 5) {
            for (int people : new int[] {150, 165, 180, 190}) {
                chart.addPoint(people + " people", time, 1000 * sway(people, seconds(time)).si);
            }
        }
        return chart;
    }
}
