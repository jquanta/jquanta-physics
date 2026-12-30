# How many bananas is an X-ray?

**A banana is a tiny bit radioactive. So how many bananas is an X-ray of your lungs? And a flight to New York?**

![An X-ray of the lungs on the left, a pile of bananas on the right, and an equals sign with a question mark between them](x_ray_and_bananas.svg)

Your friend says that bananas are radioactive. It's true! A banana has a lot of potassium, and a tiny part of all potassium is radioactive. Some people even use "one banana" as a unit of radiation. In this exercise you use it to compare an X-ray, a flight and a scan in the hospital. And you find out why the banana is a bit of a joke.

- **Level:** 1, from about 13 years old
- **Physics:** radiation dose: gray, sievert and becquerel
- **Java:** your own `record`, a list, a chart, searching, and a trap that Java doesn't see
- **You get:** an empty file

**Guess first:** how many bananas is one X-ray of your lungs? 4? 400? 40,000?

## The physics: how much radiation did you get?

Radiation carries energy. When it goes through your body, it leaves a bit of that energy behind. The **absorbed dose** tells how much energy each kilogram of your body gets. You measure it in **gray** (Gy): 1 gray is 1 joule per kilogram.

But with the same energy, not every kind of radiation does the same damage. Alpha particles do 20 times as much damage as X-rays. That's why there is a second dose, the **equivalent dose**, in **sievert** (Sv):

**equivalent dose = weighting factor × absorbed dose**

For X-rays, the weighting factor is 1. For alpha particles, it's 20.

A sievert is a lot. Everyday doses are in *millisievert* (mSv, a thousandth) and *microsievert* (µSv, a millionth). In Java, the two doses are an `AbsorbedDose` and an `EquivalentDose`.

And the banana? Suppose that your body keeps the radioactive potassium of one banana. Then you get about **0.1 µSv**. That's the *banana equivalent dose*.

These are the doses in this exercise:

| What | Dose |
|---|---|
| A dental X-ray | 0.005 mSv |
| An X-ray of your lungs | 0.04 mSv |
| A flight from Amsterdam to New York | 35.9 µSv |
| All natural radiation in a year, in the Netherlands | 1.7 mSv |
| A CT scan of the belly | 10 mSv |
| The most that somebody who works with radiation may get in a year | 20 mSv |

Natural radiation is everywhere: from space, from the ground, from the stones of your house, from the air, and from your food. Everybody gets it, every day.

**The sources don't agree.** For an X-ray of your lungs, the British health agency says 0.02 mSv, the Dutch RIVM 0.04 mSv, and American radiologists 0.1 mSv. Machines are different, and so are people. We chose the Dutch number. For a flight to New York, the RIVM gives 35.9 µSv in a report, and "about 0.05 mSv" on its website. We use the exact number of the report. For natural radiation, the RIVM gives 1.7 mSv a year, or 2.5 mSv if you count the radon gas in another way. Scientists still discuss which way is better. We use 1.7, just like the RIVM does so far.

## Step 1: one X-ray

How many bananas is one X-ray of your lungs?

Work in `exercises/src/main/java/jquanta/physics/exercises/level1/HowManyBananasIsAnXRay.java`. Write a method `bananas`, that gets a dose and gives back the number of bananas.

<details>
<summary>Hint</summary>

```java
EquivalentDose banana = new EquivalentDose(
        0.1, EquivalentDose.Unit.muSv);
EquivalentDose chestXRay = new EquivalentDose(
        0.04, EquivalentDose.Unit.mSv);
```

Divide one dose by the other. You get a `Dimensionless`: a plain number without a unit. `.si` gives it to you as a `double`.

</details>

<details>
<summary>The answer</summary>

**400 bananas.** Did you guess right?

</details>

## Step 2: the whole list

Put all six doses of the table in a list. For each of them, print how many bananas it is.

Bananas are fun, but there is a better way to compare. How many days do you need to live in the Netherlands, to get the same dose from natural radiation? Write a method for that as well. It gives back a `Duration`.

<details>
<summary>Hint: a name and a dose</summary>

Every line of the table has a name and a dose. Make your own type for it:

```java
record Dose(String what, EquivalentDose dose) {
}
```

Then put the six doses in a `List<Dose>`, and go through it with a `for` loop.

</details>

<details>
<summary>Hint: days of living here</summary>

A year is 365 days. Which part of a year of natural radiation is your dose?

```java
Duration year = new Duration(365, Duration.Unit.day);
```

`year.scaleBy(...)` gives you that part of a year.

</details>

<details>
<summary>The answer</summary>

| What | Bananas | Days of living here |
|---|---|---|
| A dental X-ray | 50 | 1.1 |
| An X-ray of your lungs | 400 | 8.6 |
| A flight to New York | 359 | 7.7 |
| A year in the Netherlands | 17,000 | 365 |
| A CT scan of the belly | 100,000 | 2147 |
| The limit for workers, in a year | 200,000 | 4294 |

So just by living here, you get about **47 bananas a day**. An X-ray of your lungs is like a week of normal life, and a flight to New York too. A CT scan is much more: almost 6 years of natural radiation.

</details>

**Did you have an X-ray or a scan?** Then there is no need to worry. A doctor or a dentist only makes one when it helps you more than the small risk of the radiation. An X-ray of your lungs is like a bit more than a week of natural radiation, and everybody gets that anyway. Do you still have a question? Ask your teacher, or the doctor.

## Step 3: gray or sievert?

Your lungs absorb 1 milligray of X-rays. The lungs of somebody else absorb 1 milligray of alpha particles. That happens for real: radon is a radioactive gas from the ground and from the stones of houses. You breathe it in, and inside your lungs it sends out alpha particles.

What is the equivalent dose of both? [`Radiation`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/modern/Radiation.java) in the library knows the formula and the weighting factors.

<details>
<summary>Hint</summary>

```java
AbsorbedDose absorbed = new AbsorbedDose(1, AbsorbedDose.Unit.mGy);
EquivalentDose xRays = Radiation.equivalentDose(
        absorbed, Radiation.PHOTONS);
```

X-rays are made of *photons*, little packets of light. For the alpha particles, use `Radiation.ALPHA_PARTICLES`.

</details>

<details>
<summary>The answer</summary>

1 mSv for the X-rays, and 20 mSv for the alpha particles. The same energy, but 20 times the dose.

</details>

Now try a shortcut. What do you get with `absorbed.as(EquivalentDose.Unit.mSv)`? And what happens if you try `xRays.add(absorbed)`?

<details>
<summary>The answer</summary>

`as` gives 1 mSv, also for the alpha particles. That's 20 times too little! Java accepts it, because a gray and a sievert are both a joule per kilogram. But `add` doesn't compile: Java won't add an `AbsorbedDose` to an `EquivalentDose`.

So Java checks a lot, but not everything. Here, you have to think yourself: which kind of radiation is it?

</details>

## Step 4: the banana itself

A medium banana has 422 milligrams of potassium. One gram of normal potassium has 30.5 *becquerel* (Bq): every second, 30.5 of its atoms fall apart and send out radiation. In Java, that is a `RadioActivity`.

1. How radioactive is one banana?
2. The body of a grown-up of 70 kilograms has about 4200 Bq of radioactive potassium. How many bananas is that?
3. That potassium inside your body gives you 0.16 mSv a year. How many bananas a day is that?

<details>
<summary>Hint</summary>

```java
RadioActivity oneGram = new RadioActivity(30.5, RadioActivity.Unit.Bq);
Mass potassium = new Mass(422, Mass.Unit.mg);
```

How many grams is the potassium? Divide it by a `Mass` of 1 gram, and `.si` gives you the number.

</details>

<details>
<summary>The answer</summary>

1. 12.9 Bq.
2. 326 bananas. A grown-up is as radioactive as a few big boxes of bananas!
3. 1600 bananas a year, so 4.4 a day.

</details>

**Now the joke.** Your body keeps the amount of potassium inside it the same. Eat an extra banana, and your body gets rid of the extra potassium again, mostly when you pee. So the radioactive potassium inside you stays the same: about 4 bananas a day, whether you eat bananas or not. A banana doesn't really give you a banana of dose. That's why it's a joke unit. But it is a nice way to feel how small 0.1 µSv is.

## Step 5: your year

On day 40 of the year, the dentist makes an X-ray of your teeth. On day 200 you fly to New York, and on day 214 you fly back home.

Draw a [chart](../../drawing_a_chart.md) of your dose since New Year, for every day. Draw two lines: one with only natural radiation, and one with the dentist and the trip as well.

<details>
<summary>Hint</summary>

Make a method that gets a day of the year, and gives back your dose until that day. Start with the natural radiation. Then add the X-ray if the day is 40 or later, and do the same for both flights.

`first.ge(second)` is true if the first one is *greater or equal*.

</details>

<details>
<summary>What the chart should look like</summary>

![Two straight lines go up from 0 to about 1.7 millisievert in a year. The line with the trip has a tiny step on day 40, and two small steps on day 200 and day 214](bananas_chart.png)

</details>

<details>
<summary>The answer</summary>

At the end of the year, you have 1.78 mSv instead of 1.70. The dentist and the trip together are only 76.8 µSv: 768 bananas. You can hardly see the steps.

</details>

How many flights to New York give you as much as a year of living here? Let your program try it, one flight at a time.

<details>
<summary>The answer</summary>

**48 flights.** After 47, you are not there yet.

</details>

## How sure is this?

- **From real sources:** all doses in the table, the dose of a banana, the potassium in a banana and in a grown-up, the becquerels of potassium, the weighting factors, and the doses of the extra challenges. Where the sources don't agree, we say so above, and we use the Dutch number of the RIVM.
- **Our choice:** the 1 milligray in step 3, the days of the dentist and the trip, and the grown-up of 70 kilograms.
- **Left out:** every person, every machine and every flight is different. The flight dose also depends on the Sun, and the natural radiation depends on your house. And the doses of doctors and the RIVM are really an *effective dose*: the doses of all parts of the body, added up, with an extra weight for the parts that are most sensitive. That's also in sievert. It's made for an average person, and not for you exactly.

## Extra challenges

- **A holiday in Spain:** a flight from Amsterdam to Barcelona and back gives 10.1 µSv. How many bananas is that?
- **The pilot:** in 2019, the person of the crew of KLM with the highest dose got 5.1 mSv extra in a year. How many flights to New York is that? And which part of the limit for workers?
- **Radon:** the radon in Dutch homes gives the average person 0.44 mSv a year. How many bananas a day is that?

<details>
<summary>Some answers</summary>

- **A holiday in Spain:** 101 bananas.
- **The pilot:** 143 flights (after 142, you are just short), and about a quarter of the limit. On average, the crew got 1.9 mSv extra.
- **Radon:** 12 bananas a day. If you count radon in the other way of the RIVM, it's 0.83 mSv a year: almost twice as much.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The X-ray of your lungs, 0.04 mSv, the potassium in your body, 0.16 mSv a year, and "about 0.05 mSv" for a flight to America:** [Effecten van straling op de gezondheid](https://www.rivm.nl/straling-en-radioactiviteit/effecten-straling-gezondheid) of the RIVM (in Dutch).
- **Natural radiation, 1.7 or 2.5 mSv a year, the flights to New York and Barcelona, the crew of KLM, and radon in homes:** [Blootstelling aan natuurlijke bronnen van ioniserende straling in Nederland](https://www.rivm.nl/bibliotheek/rapporten/2021-0032.pdf), RIVM report 2021-0032 (in Dutch, with an English summary). Tables 5 and 6 have the flights, and Table I the natural radiation.
- **The dental X-ray, 0.005 mSv, and the American numbers:** [Radiation dose](https://www.radiologyinfo.org/en/info/safety-xray) of RadiologyInfo, from the American College of Radiology and the RSNA.
- **The CT scan of the belly, 10 mSv, and the British numbers:** [Patient dose information](https://www.gov.uk/government/publications/medical-radiation-patient-doses/patient-dose-information-guidance) of the UK Health Security Agency. The RIVM uses 10 mSv as well, in [Risico's in perspectief](https://www.rivm.nl/straling-en-radioactiviteit/uitleg/risicos-in-perspectief) (in Dutch). RadiologyInfo gives 7.7 mSv.
- **The limit for workers, 20 mSv a year:** article 9 of the European rules for radiation protection, [Directive 2013/59/Euratom](https://www.legislation.gov.uk/eudr/2013/59/chapter/III/section/2). The Netherlands follows them.
- **The weighting factors and the formula:** [ICRP Publication 103](https://www.icrp.org/publication.asp?id=ICRP+Publication+103), explained in [Conversion from gray to sievert](https://www.env.go.jp/en/chemi/rhm/basic-info/2024/02-03-04.html) by the Japanese Ministry of the Environment.
- **The banana, 0.1 µSv, and that your body gets rid of extra potassium:** [Banana equivalent dose](https://www.rug.nl/education/courses/other-education/radiation-protection/a-z/a-z-data/banana-equivalent-dose?lang=en) of the University of Groningen, and [Banana equivalent dose](https://en.wikipedia.org/wiki/Banana_equivalent_dose) on Wikipedia. Calculations give 0.08 to 0.1 µSv, so 0.1 is rounded up.
- **The potassium in a banana:** 358 milligrams in 100 grams, and a medium banana weighs 118 grams, from [FoodData Central](https://fdc.nal.usda.gov/food-details/173944/nutrients) of the American Department of Agriculture.
- **The becquerels of potassium and of a grown-up:** [Are our bodies naturally radioactive?](https://hps.org/ate_faq/faqradbods/) of the Health Physics Society. It gives 4200 Bq, and in another place 5000 Bq. The [ORAU museum of health physics](https://www.orau.org/health-physics-museum/collection/consumer/food/no-salt.html) gives about 3700 Bq. We chose 4200.

**Next:** [How far away is a star?](../13_how_far_away_is_a_star/how_far_away_is_a_star.md)
