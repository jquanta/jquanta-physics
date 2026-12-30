# How fast is a marathon?

**You want to finish a marathon in 4 hours. How fast do you have to run, and how much does one second matter?**

![Two runners on the same road, 1 hour, 59 minutes and 30 seconds after the start. The record runner is at the finish, at 42.2 kilometers. You are at 21 kilometers, halfway](marathon.svg)

A marathon is 42.195 kilometers. In London, in April 2026, Sabastian Sawe was the first to run an official one in less than 2 hours: 1 hour, 59 minutes and 30 seconds. For many other runners, 4 hours is a dream.

You are going to make the plan for those 4 hours. A good plan is important, because a small mistake in every kilometer becomes a large one at the finish.

- **Level:** 1, from about 13 years old
- **Physics:** speed, pace, and why an average can fool you
- **Java:** your own methods, a `for` loop, and a list
- **You get:** a time for every 5 kilometers, and a chart of the record

**Guess first:** your pace is one second too slow in every kilometer. How much later are you at the finish: **4 seconds**, **40 seconds** or **4 minutes**?

## Two ways to say how fast

A car has a **speed**: 50 kilometers in every hour. A runner uses the **pace**: how many minutes for every kilometer. That is easier when you run, because there is a sign at every kilometer, and you have a watch.

It is the same thing, turned around:

| | Slow | Fast |
|---|---|---|
| Speed | 6 km/h | 12 km/h |
| Pace | 10:00 min/km | 5:00 min/km |

So a *larger* speed is a *smaller* pace. `5:00` means 5 minutes and 0 seconds.

And nobody says "1.5 hours" for a film. We say 1 hour and 30 minutes. DJUnits, the library for units, doesn't read times like that. That is why this exercise also uses a small library on top of it, [JQuanta Units](https://jquanta.dev/docs/jquanta_units.html):

| In Java | What you get |
|---|---|
| `MixedUnits.read("1 h 30 min", Duration.class)` | a `Duration` |
| `text(duration)` | such as `1 h 30 min 0 s` |
| `Pace.read("5:00 min/km")` | a `Speed` |
| `Pace.text(speed)` | such as `5:00 min/km` |

There is no type for a pace. You always calculate with a normal `Speed`.

## Step 1: one speed, all the way

Open `exercises/src/main/java/jquanta/physics/exercises/level1/HowFastIsAMarathon.java`. The distance is [`MARATHON`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/HowFastIsAMarathon.java#L18), and your time is [`GOAL`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/HowFastIsAMarathon.java#L19).

1. Finish the method `speed`.
2. How fast do you have to run, in km/h? That's `even.getInUnit(Speed.Unit.km_h)`, if your speed is called `even`.
3. What is your pace?

<details>
<summary>Hint</summary>

Speed is distance ÷ time. Then, in `main`:

```java
Speed even = speed(MARATHON, GOAL);
System.out.println(Pace.text(even));
```

</details>

<details>
<summary>The answer</summary>

**10.5 km/h, or 5:41 min/km.** That is slower than most people ride a bike. But you have to do it for 4 hours.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level1/HowFastIsAMarathonTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: a time for every sign

Runners write these times on their arm. Then they can see on the way if they are too slow, or too fast.

1. Finish the method `time`: how long you need for a distance.
2. Print the time at 5, 10, 15 kilometers and so on, until 40.
3. The record was [`RECORD`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/HowFastIsAMarathon.java#L22). The picture says that you are about halfway at that moment. Is that right?

<details>
<summary>Hint</summary>

Time is distance ÷ speed. A loop can take steps of 5:

```java
for (int km = 5; km <= 40; km = km + 5) {
    Duration time = time(kilometers(km), even);
    System.out.println(km + " km: " + text(time));
}
```

For the last question: distance is speed × time, so `even.multiply(RECORD)`.

</details>

<details>
<summary>The answer</summary>

| Sign | Your clock |
|---|---|
| 5 km | 28 min 26 s |
| 10 km | 56 min 53 s |
| 15 km | 1 h 25 min 19 s |
| 20 km | 1 h 53 min 45 s |
| 25 km | 2 h 22 min 12 s |
| 30 km | 2 h 50 min 38 s |
| 35 km | 3 h 19 min 5 s |
| 40 km | 3 h 47 min 31 s |

Yes: when the record runner is at the finish, you are at **21 kilometers**. That is almost exactly halfway.

</details>

## Step 3: one second

Your watch shows the pace in whole seconds. Is that good enough?

1. When are you at the finish, if you run exactly 5:41 min/km? Read it with `Pace.read`.
2. And at 5:42 min/km?
3. A friend says: "5:41, that's 5.41 minutes for every kilometer. Times 42.195, so you are at the finish in 3 hours and 48 minutes!" What went wrong?

<details>
<summary>The answer</summary>

1. 3 h 59 min 48 s. You have 12 seconds left.
2. **4 h 0 min 31 s.** One second more in every kilometer is about **40 seconds** at the finish, and your dream is gone.
3. There are 60 seconds in a minute, and not 100. So 5.41 minutes is 5 minutes and 25 seconds, and that is much faster than 5:41.

</details>

Your friend's mistake is easy to make with plain numbers. `Pace.read("5:41 min/km")` knows what the `:` means.

## Step 4: too fast, too early

At the start you feel great. The first half goes at 12 km/h, a pace of 5:00. "Now I have time left," you think. "I needed 10.5, so the second half can go at 9.1. The average of 12 and 9.1 is about 10.5."

1. Finish the method `secondHalf`. How fast do you really have to run the second half?
2. When are you at the finish, if you believe the average?

<details>
<summary>Hint</summary>

First calculate how much time is left:

```java
Length half = MARATHON.scaleBy(0.5);
Duration left = goal.subtract(time(half, firstHalf));
```

Then you know the distance and the time, and you have a method for that.

</details>

<details>
<summary>The answer</summary>

1. **9.4 km/h, or 6:23 min/km.**
2. At 9.1 km/h, you need 4 h 4 min 38 s. That's almost 5 minutes too late.

</details>

Why does the average fool you? You are *longer* on the road in the slow half than in the fast half. So the slow speed counts for more time.

With the pace, it does work: the middle of 5:00 and 6:23 is a bit more than 5:41. A pace counts for every kilometer, and both halves have the same number of kilometers.

## Step 5: how did they run the record?

At every 5 kilometers there was a clock. The times are in [`CLOCK`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/java/jquanta/physics/exercises/level1/HowFastIsAMarathon.java#L24-L25): the first one is at the start, the second one at 5 kilometers.

1. Finish the method `piece`: the speed in one piece of 5 kilometers.
2. Print the pace of all 8 pieces. Which one was the fastest?
3. From 40 kilometers to the finish took 5 minutes and 51 seconds. What was the pace there?

<details>
<summary>Hint</summary>

`CLOCK.get(1)` is the time at 5 kilometers, as a text. For piece 1, you need the time before it and the time after it:

```java
Duration before = MixedUnits.read(CLOCK.get(number - 1),
        Duration.class);
```

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of the speed in every piece of 5 kilometers. The line of the record is between 20.5 and 22 km/h, and goes up after 30 kilometers. The line for 4 hours is flat, at 10.5 km/h](record_chart.png)

`chart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

| Piece | Pace |
|---|---|
| 0 to 5 km | 2:51 min/km |
| 5 to 10 km | 2:52 min/km |
| 10 to 15 km | 2:55 min/km |
| 15 to 20 km | 2:50 min/km |
| 20 to 25 km | 2:52 min/km |
| 25 to 30 km | 2:52 min/km |
| 30 to 35 km | 2:47 min/km |
| 35 to 40 km | **2:44 min/km** |
| 40 km to the finish | 2:40 min/km |

It became faster and faster at the end.

</details>

Most people can't do that. Many go slower and slower after about 30 kilometers. Runners say that they "hit the wall": their muscles have used up most of their sugar. A scientist looked at the times of hundreds of thousands of runners. Of the men, 28% hit the wall, and of the women 17%.

## Do it for real

Measure 100 meters, and run it in 17 seconds. That's the pace of the record. How often can you do it, one after the other? The record is almost 422 times.

Then run 100 meters in 34 seconds, for your 4 hours. Which part of a marathon do you think you could do?

## How sure is this?

- **From real sources:** the distance, the record, and the times at every 5 kilometers.
- **Not so exact:** every time is in whole seconds, so the pace in one piece can be wrong by a fraction of a second.
- **Left out:** hills, wind, a warm day, and the crowd at the start. In a large marathon, it can take minutes before you even pass the starting line.
- **You run too far:** the road is measured along the shortest way. If you take the curves on the outside, you run more than 42.195 kilometers.

## Extra challenges

- **In miles.** In the United States, there is a sign at every mile. What is your pace there? `Pace.text` can do it, if you also give it `Length.Unit.mi`.
- **Usain Bolt.** He ran 100 meters in 9.58 seconds. What pace is that?
- **The wall.** You run 30 kilometers exactly as you planned. Then you hit the wall, and every kilometer takes 40% more time. When are you at the finish?

<details>
<summary>Some answers</summary>

- **In miles:** 9:09 min/mi.
- **Usain Bolt:** 1:36 min/km. Nobody can do that for a whole kilometer.
- **The wall:** 4 h 27 min 45 s.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The distance and the record:** [Marathon](https://en.wikipedia.org/wiki/Marathon) on Wikipedia.
- **The times at every 5 kilometers:** [Run247](https://run247.com/running-news/marathon-news/sebastian-sawe-world-record-splits-london-marathon-2026), 2026.
- **The wall:** Barry Smyth, [How recreational marathon runners hit the wall](https://pmc.ncbi.nlm.nih.gov/articles/PMC8133477), PLoS ONE, 2021. The 40% is about the average in this study.

**Next:** [How old is the mummy?](../../level-2/1_how_old_is_the_mummy/how_old_is_the_mummy.md), the first exercise of level 2.
