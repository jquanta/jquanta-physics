package jquanta.physics.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.physics.space.Sundial;
import org.djunits.quantity.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * Solution of the exercise in exercises/docs/level-2/13_make_your_own_sundial.
 */
public class MakeYourOwnSundial {

    /** A garden in Utrecht, next to the Dom tower. */
    static final Angle LATITUDE = degrees(52.09);
    static final Angle LONGITUDE = degrees(5.12);

    /** Central European Time is the time of the Sun at 15 degrees east. */
    static final Angle TIME_ZONE = degrees(15);
    /** Until 1940, Dutch clocks were 20 minutes ahead of London: the time of the Sun at 5 degrees east. */
    static final Angle OLD_DUTCH_TIME_ZONE = degrees(5);
    static final ZoneId DUTCH_CLOCKS = ZoneId.of("Europe/Amsterdam");

    /** The Martini tower in Groningen, for an extra challenge. */
    static final Angle GRONINGEN_LATITUDE = degrees(53.22);
    static final Angle GRONINGEN_LONGITUDE = degrees(6.57);

    /** The slanted edge of the triangle of cardboard that makes the shadow. */
    static final Length STICK = new Length(20, Length.Unit.cm);

    /** The Earth turns once in 24 hours, so the Sun seems to go around us at this speed. */
    static final AngularVelocity SUN_TURNING = Angle.TWO_PI.divide(new Duration(24, Duration.Unit.h));

    static final Duration NOON = hours(12);

    public static void main(String[] args) {
        // Step 1
        System.out.printf("The stick points to %d degrees on the compass, and is %.1f degrees steep%n",
                compass(stickDirection()), LATITUDE.getInUnit(Angle.Unit.deg));
        System.out.printf("Its tip is %.1f cm high, and %.1f cm from its foot%n",
                tipHeight().getInUnit(Length.Unit.cm), tipDistance().getInUnit(Length.Unit.cm));

        // Step 2
        System.out.printf("The Sun turns %.0f degrees per hour%n", degreesPerHour());
        for (double hour : new double[] {9, 12, 15.5}) {
            System.out.printf("At %s, the Sun has turned %.1f degrees since noon%n", clock(hours(hour)),
                    hourAngle(hours(hour)).getInUnit(Angle.Unit.deg));
        }

        // Step 3
        for (int hour = 6; hour <= 18; hour++) {
            System.out.printf("%2d o'clock: line at %6.1f degrees, the shadow points to %3d on the compass%n", hour,
                    hourLine(LATITUDE, hours(hour)).getInUnit(Angle.Unit.deg), compass(shadowDirection(hours(hour))));
        }

        // Step 4
        SimpleChart chart = new SimpleChart("Make your own sundial");
        chart.setXAxis("Time by the Sun", Duration.Unit.h);
        chart.setYAxis("Angle of the hour line", Angle.Unit.deg);
        for (int minutes = 6 * 60; minutes <= 18 * 60; minutes += 10) {
            Duration time = new Duration(minutes, Duration.Unit.min);
            chart.addPoint("Utrecht", time, hourLine(LATITUDE, time));
            chart.addPoint("North Pole", time, hourLine(degrees(90), time));
        }
        chart.show();
        System.out.printf("From 12 to 13 o'clock: %.1f degrees. From 17 to 18 o'clock: %.1f degrees%n",
                space(12).getInUnit(Angle.Unit.deg), space(17).getInUnit(Angle.Unit.deg));

        // Step 5
        System.out.printf("The Sun is %.1f minutes later than at 15 degrees east%n",
                lateBy(LONGITUDE, TIME_ZONE).getInUnit(Duration.Unit.min));
        System.out.println("The shadow is on 12 at " + clock(clockTime(NOON, false)) + ", in summer at "
                + clock(clockTime(NOON, true)));
        System.out.println("When the clock says 12:00 in summer, the sundial says " + clock(sundialTime(NOON, true)));

        // Extra challenges
        System.out.printf("Groningen: the stick is %.1f degrees steep, the line of 15:00 is at %.1f instead of %.1f degrees, "
                        + "and the shadow is on 12 at %s%n", GRONINGEN_LATITUDE.getInUnit(Angle.Unit.deg),
                hourLine(GRONINGEN_LATITUDE, hours(15)).getInUnit(Angle.Unit.deg),
                hourLine(LATITUDE, hours(15)).getInUnit(Angle.Unit.deg), clock(NOON.add(lateBy(GRONINGEN_LONGITUDE, TIME_ZONE))));
        System.out.println("Sunrise on 21 June 2027 at 05:18 is " + clock(sundialTime(new Duration(5 * 60 + 18, Duration.Unit.min), true))
                + " by the Sun");
        for (int hour = 4; hour <= 5; hour++) {
            System.out.printf("%d o'clock: line at %.1f degrees%n", hour, hourLine(LATITUDE, hours(hour)).getInUnit(Angle.Unit.deg));
        }
        for (LocalDate date : new LocalDate[] {LocalDate.of(2027, 2, 11), LocalDate.of(2027, 6, 21), LocalDate.of(2027, 11, 3)}) {
            System.out.printf("%s: the sundial is %.1f minutes ahead, and the shadow is on 12 at %s%n", date,
                    Sundial.equationOfTime(date).getInUnit(Duration.Unit.min), clock(noonByTheClock(date)));
        }
        System.out.printf("Before 1940, the shadow was on 12 at %.1f minutes before 12 by the clock%n",
                lateBy(LONGITUDE, OLD_DUTCH_TIME_ZONE).negate().getInUnit(Duration.Unit.min));
    }

    static Angle degrees(double degrees) {
        return new Angle(degrees, Angle.Unit.deg);
    }

    static Duration hours(double hours) {
        return new Duration(hours, Duration.Unit.h);
    }

    /** A time of the day, such as 12:40, rounded to whole minutes. */
    static String clock(Duration timeOfDay) {
        long minutes = Math.round(timeOfDay.getInUnit(Duration.Unit.min));
        return LocalTime.MIDNIGHT.plusMinutes(minutes).toString();
    }

    /**
     * The degrees that a compass shows, from 0 to 360. A compass counts clockwise, and DJUnits counts the other way around, like
     * in mathematics. That is why there is a minus sign.
     */
    static int compass(Direction direction) {
        double angle = direction.relativeTo(Direction.Reference.NORTH).getQuantity().getInUnit(Angle.Unit.deg);
        return (int) Math.floorMod(Math.round(-angle), 360L);
    }

    /** The stick is parallel to the axis of the Earth, so it points to the north. */
    static Direction stickDirection() {
        return new Direction(Angle.ZERO, Direction.Reference.NORTH);
    }

    /** How high the tip of the stick is above the dial. The stick is as steep as the latitude. */
    static Length tipHeight() {
        return STICK.scaleBy(Math.sin(LATITUDE.si));
    }

    /** How far the tip is from the foot of the stick, measured over the dial. */
    static Length tipDistance() {
        return STICK.scaleBy(Math.cos(LATITUDE.si));
    }

    static double degreesPerHour() {
        return hours(1).multiply(SUN_TURNING).getInUnit(Angle.Unit.deg);
    }

    /** How far the Sun has turned since noon, by the time of the Sun. Negative in the morning. */
    static Angle hourAngle(Duration solarTime) {
        return solarTime.subtract(NOON).multiply(SUN_TURNING);
    }

    /** The angle between the line of this hour and the line of 12 o'clock. Positive in the afternoon. */
    static Angle hourLine(Angle latitude, Duration solarTime) {
        return Sundial.hourLineAngle(latitude, hourAngle(solarTime));
    }

    /** The shadow points to the north at noon, to the west in the morning, and to the east in the afternoon. */
    static Direction shadowDirection(Duration solarTime) {
        // DJUnits counts counterclockwise, and the afternoon is clockwise from the north
        return new Direction(hourLine(LATITUDE, solarTime).negate(), Direction.Reference.NORTH);
    }

    /** The angle between the line of this hour and the line of the next hour. */
    static Angle space(int hour) {
        return hourLine(LATITUDE, hours(hour + 1)).subtract(hourLine(LATITUDE, hours(hour)));
    }

    /** How much later the Sun is here than at the middle of the time zone: it needs that long to turn the difference. */
    static Duration lateBy(Angle longitude, Angle timeZone) {
        return timeZone.subtract(longitude).divide(SUN_TURNING);
    }

    /** What the clock says when the sundial in Utrecht says this, without the equation of time. */
    static Duration clockTime(Duration solarTime, boolean summerTime) {
        Duration clock = solarTime.add(lateBy(LONGITUDE, TIME_ZONE));
        return summerTime ? clock.add(hours(1)) : clock;
    }

    /** What the sundial in Utrecht says when the clock says this, without the equation of time. */
    static Duration sundialTime(Duration clockTime, boolean summerTime) {
        return clockTime.subtract(clockTime(Duration.ZERO, summerTime));
    }

    /** When the shadow is on 12 by the clock, on this day: with summer time and the equation of time. */
    static Duration noonByTheClock(LocalDate date) {
        // Java knows when the Dutch clocks have summer time
        boolean summerTime = DUTCH_CLOCKS.getRules().isDaylightSavings(date.atTime(LocalTime.NOON).atZone(DUTCH_CLOCKS).toInstant());
        return clockTime(NOON, summerTime).subtract(Sundial.equationOfTime(date));
    }
}
