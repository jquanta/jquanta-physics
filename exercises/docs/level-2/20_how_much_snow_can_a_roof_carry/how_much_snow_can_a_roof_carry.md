# How much snow can a roof carry?

**On a cold Saturday in January 2006, the roof of a large hall in Poland falls down, with more than a thousand people below it. There were only about 30 centimeters of snow on the ground. How can that be too much?**

![Three square meters of a roof that all carry the same weight, 57 kilograms: 57 centimeters of fresh snow, 23 centimeters of old snow, or 6 centimeters of ice](just_as_heavy.svg)

In the hall, near Katowice, people showed their pigeons to each other. At a quarter past five, the roof came down. 65 people died, and more than 140 were injured. A roof must carry snow, in a country where it snows every winter. What went wrong?

- **Level:** 2, from about 15 years old
- **Physics:** the load on a roof, what the rules ask, and how strong a roof really is
- **Java:** streams, `Optional`, a `record`, and a simulation of a whole winter
- **You get:** the snow of every day of that winter, and the roof

**Guess first:** how much did the snow and the ice on that roof weigh together? As much as 10 cars, 100 cars, or 1,000 cars?

## Step 1: snow is not just snow

Fresh snow is mostly air. When it lies for a few weeks, it sinks and gets heavier. And ice is almost as heavy as water.

| | One cubic meter |
|---|---|
| Fresh snow | about 100 kg |
| Old snow | about 250 kg |
| Ice | about 900 kg |

Engineers write the load on a roof as a pressure:

**load = density × depth × 9.81**

A load of 9.81 pascal is 1 kilogram on every square meter. The method `kilos` goes from one to the other.

1. Open `exercises/src/main/java/jquanta/physics/exercises/level2/SnowOnTheRoof.java`, and finish the method `load` for a depth and a density. How heavy is 30 centimeters of each kind?
2. By the rules of that time, this roof had to carry `ROOF.rule()`. How many kilograms on every square meter is that?
3. Finish the method `deepest`, the other way around. How deep can each kind of snow be?

<details>
<summary>The answer</summary>

2. **57 kilograms**: about one person on every square meter.

| | 30 cm weighs | The rule is reached at |
|---|---|---|
| Fresh snow | 30 kg/m² | 57 cm |
| Old snow | 75 kg/m² | 23 cm |
| Ice | 270 kg/m² | **6 cm** |

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/physics/exercises/level2/SnowOnTheRoofTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: a large roof

The hall was 97 by 103 meters. That's more than a football field.

A day after the disaster, scientists measured the snow and the ice that were still there. In most places, it was between 100 and 140 kilograms on every square meter. We take 130.

Finish the method `onWholeRoof`. How heavy was everything on the roof together, in tons?

<details>
<summary>The answer</summary>

**1,302 tons**: about 1,000 cars.

And 130 kilograms is more than twice the 57 of the rule.

</details>

## Step 3: a real winter

Was that winter so special? [`DAYS`](https://github.com/jquanta/jquanta-physics/blob/master/exercises/src/main/resources/katowice/winter.csv) has every day from December to February, on the ground around Katowice.

1. Finish `load(WinterDay day)`: the load of the snow on that day.
2. Finish the method `firstDay`: the first day on which the snow is heavier than a limit. Maybe there is no such day, so it gives you an `Optional`.
3. On which day was it heavier than the rule?
4. After the disaster, an engineer calculated what this roof could really carry: `ROOF.strength()`. On which day was it heavier than that?

<details>
<summary>Hint</summary>

```java
return DAYS.stream()
        .filter(day -> /* is it too heavy? */)
        .map(WinterDay::date)
        .findFirst();
```

</details>

<details>
<summary>The answer</summary>

3. On **4 January**, 24 days before the disaster.
4. On **30 December**. The roof could carry only 31 kilograms, about half of what the rule asked.

</details>

## Step 4: don't trust a ruler

1. Finish `deepestDay`: when was the snow the deepest, until the disaster?
2. Finish `heaviestDay`: when was it the heaviest, in the whole winter?
3. Compare 31 December with 28 January. On which day was the snow deeper? And heavier?

<details>
<summary>The answer</summary>

| Day | Deep | One cubic meter | Load |
|---|---|---|---|
| 31 December | 36 cm | 154 kg | 55 kg/m² |
| 4 January, the deepest until the disaster | 39 cm | 174 kg | 67 kg/m² |
| 28 January, the disaster | 32 cm | 198 kg | **63 kg/m²** |
| 16 February, the heaviest | 43 cm | 228 kg | 98 kg/m² |

On 28 January, the snow was 4 centimeters *less* deep than on 31 December, and still it was heavier. If you only look out of the window, you think that it's getting better.

</details>

## Step 5: a roof isn't the ground

There is something strange. On the ground, it was 63 kilograms. On the roof, scientists found 100 to 140. How can there be more snow on a roof?

When snow melts on the ground, the water runs away. This roof was completely flat, and its narrow drains were full of ice. So nothing could leave. Water that freezes again is still just as heavy.

1. Finish the method `nothingLeaves`. Each day, `day.fell()` tells you how much snow and rain fell, as a layer of water. Add it all up.
2. Suppose that the drains froze on 17 December. How much is there on 28 January?

<details>
<summary>Hint</summary>

`between(first, last)` gives you the days. It's a layer of water, so its density is `WATER`.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of 42 days since 17 December. On the ground, the snow goes up and down and ends at 63 kilograms. On the roof that nothing can leave, it only goes up, to 122 kilograms. The rule is a flat line at 57, and what the roof could carry is a flat line at 31](winter_chart.png)

`winterChart().show()` draws it.

</details>

<details>
<summary>The answer</summary>

**122 kilograms.** That fits what the scientists found on the roof.

</details>

We don't know on which day the drains froze: 17 December is our choice. With 27 December, you find 77 kilograms. That's also too much.

## Step 6: clear the roof

People can take the snow off a roof. But when? It costs money, and it's dangerous work. Make a plan: as soon as the snow is heavier than a limit, people clear the roof, until 10 kilograms are left: `LEFT_BEHIND`.

1. Finish the method `clear`. It gives you a `RoofDay` for every day.
2. Try a limit of 57, 50, 30 and 20 kilograms, from 17 December to 28 January. How often do they have to come? And what is the heaviest moment, just before they come?
3. Would one of these limits have saved this roof?

<details>
<summary>The answer</summary>

| Limit | How often | The heaviest moment |
|---|---|---|
| 57 kg/m² | 2 times | 65 kg/m² |
| 50 kg/m² | 2 times | 53 kg/m² |
| 30 kg/m² | 4 times | 41 kg/m² |
| 20 kg/m² | 8 times | 31 kg/m² |

A good roof, one that follows the rule, needs people only twice, if they come at 50 and not at 57. Then the snow never gets heavier than the rule. For this roof, even 30 is too late: a day with a lot of snow brings almost 13 kilograms at once. With a limit of 20, it comes to 31, and that is exactly what it could carry. So even with people on the roof 8 times in six weeks, it isn't safe. And nobody knew that this roof was so weak.

</details>

## Step 7: was it the snow?

On 18 January 1978, the roof of a stadium in Hartford, in the United States, fell down. There was snow on it. Just a few hours before, about 5,000 people had watched a basketball game there. At 4:19 in the morning, nobody was inside.

| Hartford | Load on the roof |
|---|---|
| It should carry, with its own weight | at least 6.70 kPa |
| On that night, with its own weight | 3.16 to 3.50 kPa |

1. How much of what it should carry was on the roof of Hartford?
2. How strong was the roof in Katowice, compared with the rule?
3. So whose fault was it: the snow?

<details>
<summary>The answer</summary>

1. **47% to 52%.**
2. **54%.**
3. Snow was the last push. But both roofs were only about half as strong as they had to be.

</details>

In Hartford, steel bars that were pushed together could bend sideways much more easily than the engineers thought. When the frame was built, it already hung down twice as far as they had calculated. People asked questions about that. The engineers said that it was fine.

## What it means for people

In Katowice, the roof had bent before, in an earlier winter. It was repaired, but nobody calculated the whole roof again. The rules said that the snow must be cleared, and that didn't happen well. Later, a court sent the designer to prison for 9 years. Managers, an expert and an inspector were punished too.

A roof often gives a warning: it hangs lower, it makes noises, or doors don't close anymore. If you ever see that under a lot of snow, go out first, and tell people then.

And don't climb on a roof to clear it. That is work for people with ropes.

## How sure is this?

- **Measured:** the snow and ice on the roof on 29 January 2006, between 39 and 142 kilograms on every square meter. Our 130 is the average that the engineer uses. Newspapers wrote 190.
- **The snow of every day** is from ERA5, a computer model that uses millions of measurements. It's the average of a large area. Next to the hall, people measured 77 kilograms on the ground, and ERA5 says 62 for that day.
- **What the roof could carry:** calculated by one engineer after the disaster. Other experts also found that it was far too weak, with other numbers.
- **Our choice:** the drains that froze on 17 December, and the 10 kilograms that stay behind. Also, we let nothing leave at all. In reality, wind blows snow away, and also makes heaps of it.
- **Safety:** a rule isn't the edge. A good roof can carry more than its rule, because engineers add something extra.

## Extra challenges

- **Rain on snow.** There are 30 centimeters of old snow on a roof, and then 20 millimeters of rain fall that the snow keeps, like a sponge. How heavy is it now?
- **The rest of the winter.** Suppose that the roof had stayed up, with frozen drains. How heavy would it be on 28 February?
- **Your own roof.** Find the rule for snow where you live. How many centimeters of fresh snow, old snow and ice is that?

<details>
<summary>Some answers</summary>

- **Rain on snow:** 95 kg/m². It doesn't look any deeper.
- **The rest of the winter:** 170 kg/m².

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The measurements on the roof, the rule, and what the roof could carry:** a [lecture by the engineer Maciej Gwóźdź](https://old.map.piib.org.pl/uploads/pliki/materia%C5%82y%20szkoleniowe/2018/7Gw%C3%B3%C5%BAd%C5%BA%20M_Udzia%C5%82%20b%20s%C4%85dowych%20i%20rzecz%20w%20rozpoznaniu.pdf), 2018, in Polish.
- **The hall:** [Collapse of Katowice Fair Building](https://www.sciencedirect.com/science/article/abs/pii/S135063070800263X), in Engineering Failure Analysis. The flat roof and the frozen drains: [Inżynier Budownictwa](https://inzynierbudownictwa.pl/refleksje-po-chorzowsko-katowickiej-katastrofie-budowlanej-2/), in Polish.
- **The people and the court:** [RMF24](https://www.rmf24.pl/regiony/slaskie/news-bledy-kosztowaly-zycie-65-osob-to-byla-najwieksza-katastrofa,nId,8058064) and [Onet](https://wiadomosci.onet.pl/slask/katastrofa-hali-miedzynarodowych-targow-katowickich-20-lat-po-tragedii/hrm9lwt), in Polish.
- **The snow of every day:** [ERA5](https://cds.climate.copernicus.eu/datasets/reanalysis-era5-single-levels), from the Copernicus Climate Change Service ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)). Contains modified Copernicus Climate Change Service information 2026. The European Commission and ECMWF, the center that makes ERA5, are not responsible for what we do with it.
- **How heavy snow and ice are, and the warnings of a roof:** [Managing Snow Loads on Roofs](https://basc.pnnl.gov/resource-guides/managing-snow-loads-roofs-and-decks), from a laboratory of the American government.
- **Hartford:** [Another look at Hartford Civic Center Coliseum collapse](https://engagedscholarship.csuohio.edu/cgi/viewcontent.cgi?article=1036&context=encee_facpub), and the [case study](https://web.archive.org/web/20260316182339/https://www.engr.psu.edu/ae/thesis/failures/MKP/failures/failures.wikispaces.com/Hartford_Civic_Center.html) of Penn State University.

**More structures:** [The student who asked](../../level-3/20_the_student_who_asked/the_student_who_asked.md), about a skyscraper that was repaired in secret.

**Next:** [Why does bright red light do nothing?](../21_why_does_bright_red_light_do_nothing/why_does_bright_red_light_do_nothing.md)
