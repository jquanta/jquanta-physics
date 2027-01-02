# How old is the mummy?

**Somebody wants to sell three mummies to a museum. "All from the time of Tutankhamun," the seller says. Can you find out which ones are?**

![A mummy on a table. A counter measures 0.152 becquerel for 1 gram of carbon. Alive, it was 0.226 becquerel](mummy.svg)

Tutankhamun lived about 3300 years ago. You can't see that from the outside of a mummy, and fake ones have been sold for centuries. But every mummy has a clock inside, and it has been ticking since the day that the person died.

- **Level:** 2, from about 15 years old
- **Physics:** radioactivity, and how sure you can be of a measurement
- **Java:** your own methods and tests, and finding what you need in a library
- **You get:** one number. The rest is yours

**Guess first:** the counter in the picture measures how strongly the clock still ticks. When this person was alive, it was 0.226. Now it is 0.152, so two thirds is left. Is this mummy about 300, 3000 or 30,000 years old?

Welcome to level 2! You should know your way around in Java by now. You get fewer hints, and you decide yourself which methods you need.

## The physics: a clock of carbon

There is carbon in everything that lives. A tiny part of it is *carbon-14*, which is radioactive: now and then, one of the atoms falls apart.

As long as you live, you eat, and you get new carbon-14. When you die, that stops. From then on, there is less and less. After **5730 years**, half of it is left. That time is called the *half-life*.

Here is a question to think about. After 5730 years, half is left. How much is left after 11,460 years: nothing?

<details>
<summary>The answer</summary>

A quarter. Every half-life takes away half of *what is still there*.

Think of a big pile of coins. Toss them all, and take away the heads. About half is left. Toss the rest again, and you have a quarter. An atom is like such a coin: it doesn't know how old it is. It just tosses again.

</details>

We can't see the atoms, but we can hear them. Each time one falls apart, a counter clicks. The number of clicks per second is the *activity*, in becquerel (Bq). 1 gram of carbon from something that is alive gives 0.226 Bq. In `HowOldIsTheMummy.java`, that number has the name `ALIVE`.

## Step 1: years

DJUnits knows seconds, days and weeks, but no years. A year has about 365.25 days. Write two small methods: one that makes a `Duration` from a number of years, and one that does the opposite. Then make a constant for the half-life.

<details>
<summary>Hint</summary>

`duration.getInUnit(Duration.Unit.day)` gives you the number of days.

</details>

## Step 2: the age

Write a method that gets the activity of 1 gram of carbon, and returns how old it is. The class [`Decay`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/modern/Decay.java) in the library can do the difficult part. Look at its methods and their comments. What do you have to give it?

How do you know that your method is right? Write a test. You need a mummy of which you already know the age.

<details>
<summary>Hint: which method of Decay?</summary>

`Decay.age`. It needs the part that is left. If you divide one activity by another, you get a `Dimensionless`: a quantity without a unit. Its `.si` is a normal number.

</details>

<details>
<summary>Hint: which mummy?</summary>

If exactly half of the activity is left, the mummy must be 5730 years old. You can also test that something with the activity of `ALIVE` is 0 years old.

</details>

## Step 3: three mummies

The museum took 1 gram of carbon from the linen around each mummy, and measured this:

| Mummy | Activity |
|---|---|
| A | 0.152 Bq |
| B | 0.131 Bq |
| C | 0.221 Bq |

How old are they? What would you advise the museum?

<details>
<summary>The answer</summary>

| Mummy | Age |
|---|---|
| A | about 3280 years |
| B | about 4510 years |
| C | about 185 years |

- **A** can be from the time of Tutankhamun.
- **B** is real, but the seller is wrong. It is more than 1000 years older: from the time of the great pyramids!
- **C** is a fake. The linen is less than 200 years old.

</details>

## Step 4: how sure are you?

Your program says that mummy A is 3279 years old. Not 3278, and not 3280. Do you believe that?

Atoms fall apart by chance. If you count for an hour, and then for another hour, you don't get the same number of clicks. There is a simple rule for this:

**If you count N clicks, you can easily be √N clicks off.**

So 100 clicks means "about 90 to 110". That is 10% off. And 10,000 clicks means "about 9900 to 10,100": only 1%.

The museum counted the clicks of mummy A for **one hour**. Let your program calculate:

1. How many clicks is that?
2. How old is the mummy if there were √N clicks too many? And if there were √N too few?

Are you still sure that this mummy is from the time of Tutankhamun? And what if you count for a week?

<details>
<summary>Hint</summary>

Activity times time gives you the number of clicks. `Math.sqrt` gives you the square root. What percentage is that of all clicks? The activity can be off by the same percentage.

</details>

<details>
<summary>The answer</summary>

| You count for | Clicks | The age is between |
|---|---|---|
| 1 hour | 547 | 2930 and 3640 years |
| 1 week | about 91,900 | 3250 and 3310 years |

After one hour, you know that it is an old mummy, but not from which pharaoh. Patience helps: if you count 100 times as long, you are 10 times as precise.

A good scientist never says only "3279 years", but "3280 years, give or take 30".

</details>

## Step 5: don't wait, count the atoms

Counting for a week is slow. And 1 gram of carbon is a lot of linen to take from a mummy. Is there a better way?

A click is an atom that falls apart. But how many atoms are there that *don't* click? Physics has a formula for it:

**atoms = activity × half-life ÷ 0.693**

(0.693 is the natural logarithm of 2. In Java, that is `Math.log(2)`.)

1. How many atoms of carbon-14 are there in 1 gram of carbon of mummy A?
2. In one hour, you heard 547 of them. One in how many is that?
3. Since the 1970s, there are machines that count the atoms themselves. Take only 1 *milligram* of carbon, and let the machine catch 1 of every 100 atoms of carbon-14. How many years can the age be off now?

<details>
<summary>The answer</summary>

1. About 40 billion.
2. One in 72 million. All the others are silent.
3. The machine counts almost 400,000 atoms, so √N is about 630. That makes the age only 13 years off.

With a thousand times less linen, you get a better answer than after a week of listening. This is how laboratories do it now. They need only a tiny piece.

</details>

## Step 6: a real mummy

In 1991, two people found a man in the ice of the Alps. At first, everybody thought that he was a mountaineer who had an accident. He is called Ötzi, and he turned out to be one of the oldest mummies of Europe. About 57% of his carbon-14 was left.

How old does your program say he is?

<details>
<summary>The answer</summary>

About 4650 years.

</details>

But scientists say that Ötzi lived between 5100 and 5400 years ago. They counted enough atoms, and your formula is right. Still, you are more than 400 years off. What is wrong? Think about what we believed without checking it.

<details>
<summary>The answer</summary>

We believed that living things always had as much carbon-14 as today. But in Ötzi's time, there was about 8% more of it in the air. So he started with more than we thought, and looks too young.

How do we know? From trees. They grow a ring every year. If you count the rings, you know how old each ring is, and then you can measure how much carbon-14 it has. Scientists made a long table of that, and use it to correct the age.

So a formula can be right, and still give the wrong answer, if what you put into it is not true.

</details>

## Step 7: draw it

Draw how the activity of 1 gram of carbon goes down in 50,000 years, with [`SimpleChart`](../../drawing_a_chart.md). Add the three mummies as dots.

There is one problem: the chart shows time in seconds, and 50,000 years is a lot of seconds. Find something better to put on that side. What do you get if you divide the time by the half-life? With `chart.setXAxis("...")`, you can write next to it what it is.

<details>
<summary>What the chart should look like</summary>

![A line that goes down quickly at first, and then more and more slowly. The three mummies are at the beginning](mummy_chart.png)

You see the number of half-lives. After 50,000 years, there is almost nothing left to measure. That is why this clock doesn't work for older things.

</details>

## How sure is this?

**From real sources:** the half-life, the activity of something that is alive, and the 57% of Ötzi.

**Our choice:** the three mummies and their measurements. We also chose that the machine catches 1 of every 100 atoms.

**Left out:**

- **The air changed.** You saw in step 6 that this can matter more than 400 years. Your ages of the three mummies are not corrected for it.
- **Dirt.** Dirt from a later time also has carbon in it, and makes the mummy look too young. A laboratory cleans the linen first.
- **What you measure.** You measured the linen, not the person. You know when the plant for the linen was cut. A clever faker takes old linen!
- **The half-life** is not known exactly either. A newer measurement says 5700 years, give or take 30. That is half a percent, so about 17 years for mummy A.

So you can trust that B is much older than A, and that C is a fake. But you can't say in which year somebody died.

## Extra challenges

- **A dinosaur** died 66 million years ago. Which part of its carbon-14 is left? Look closely at the answer of your program. Is it really that?
- **How long must you count** to know the age of mummy A to within 50 years? Let a loop search for it.
- **Toss the coins:** begin with 1000 atoms. In every half-life, each atom has a chance of 50% to fall apart. `Math.random()` gives you a number between 0 and 1. How many half-lives does it take until the last atom is gone? Run it a few times.
- **Correct your program for Ötzi:** give your method the activity at the start as well. Which age do you get with 8% more?

<details>
<summary>The answers</summary>

- The program says 0.0. The real answer is not exactly zero, but a number with more than 3000 zeros behind the decimal point. That is too small for a `double`. There is certainly not one atom left.
- For about 2 days.
- Usually between 9 and 14 half-lives. It is different every time, because it is chance.
- About 5280 years. That fits!

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The clock:** [Radiocarbon dating](https://en.wikipedia.org/wiki/Radiocarbon_dating) on Wikipedia, for the half-life of 5730 years, the tree rings, and the machines that count atoms. The newer half-life, and 226 becquerel for 1 kilogram of carbon, come from [Carbon-14](https://en.wikipedia.org/wiki/Carbon-14).
- **Tutankhamun:** he was king from about 1332 to 1323 BC, see [Tutankhamun](https://en.wikipedia.org/wiki/Tutankhamun) on Wikipedia.
- **Ötzi:** the story comes from [Ötzi](https://en.wikipedia.org/wiki/%C3%96tzi) on Wikipedia. The 57% comes from [the measurement of a bit of his body, his bones, and grass that was found with him](https://www.cambridge.org/core/journals/radiocarbon/article/ams-14c-age-determinations-of-tissue-bone-and-grass-samples-from-the-otztal-ice-man/91BC7943558A041387DEEDD6E4A82071) (1994).

**Next:** [Ice in your lemonade](../2_ice_in_your_lemonade/ice_in_your_lemonade.md).
