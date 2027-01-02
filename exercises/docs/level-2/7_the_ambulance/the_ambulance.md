# The ambulance

**An ambulance drives past you, and its siren suddenly sounds lower. Can you find out how fast it was, only by listening?**

![An ambulance drives to the right. In front of it, the sound waves are close together. Behind it, they are far apart](ambulance.svg)

- **Level:** 2, from about 15 years old
- **Physics:** sound waves, and the Doppler effect
- **Java:** turning a formula around, a `record`, and a chart of something that moves
- **You get:** an empty file

**Guess first:** you stand on the pavement, and an ambulance passes you at 90 km/h. How much lower does the siren get? Less than one key on a piano, two or three keys, or a whole octave?

## The physics: squeezed waves

A siren sends out waves of sound, hundreds every second. That number is the *frequency*, in hertz (Hz). More waves per second sound higher.

If the ambulance drives towards you, it runs after its own waves. They get squeezed together, so more of them reach your ear every second. If it drives away, they get stretched. This is the *Doppler effect*.

The driver hears nothing special. The siren itself doesn't change.

## Step 1: predict

The siren has a frequency of 700 Hz, and the ambulance drives 90 km/h. It is 15 degrees outside. Which frequency do you hear before it passes you, and which one after that?

You find everything you need in the class [`Waves`](https://github.com/jquanta/jquanta-physics/blob/master/lib/src/main/java/jquanta/physics/waves/Waves.java). Read the comments: what do you do when it drives away?

<details>
<summary>The answer</summary>

756 Hz before, and 652 Hz after. The speed of sound is 340 m/s at 15 degrees. When the ambulance drives away, its speed is negative.

</details>

## Step 2: how many notes lower?

On a piano, every next key is a *halftone* higher. Twelve halftones make an octave, and then the frequency has doubled. Every halftone multiplies the frequency by the same number.

Write a method that tells you how many halftones there are between two frequencies. How much lower does the siren get?

<details>
<summary>Hint: the formula</summary>

**halftones = 12 × log₂(high ÷ low)**

log₂ is the question "how many times must I double?". Java doesn't have it, but you can make it: `Math.log(x) / Math.log(2)`.

</details>

<details>
<summary>Hint: how do I test it?</summary>

From 440 to 880 Hz is exactly one octave, so it must be 12.

</details>

<details>
<summary>The answer</summary>

About 2.6 halftones, so two or three keys on a piano. You can hear that very well.

</details>

## Step 3: be a detective

Another ambulance drives past, and you record it with your phone. An app shows you the frequencies: **818 Hz** before, and **716 Hz** after. You don't know how the siren sounds when it stands still. How fast was the ambulance?

You have two measurements, and there are two things that you don't know: the speed and the siren. Write down the formula for both measurements, and try to get rid of the siren.

<details>
<summary>Hint: the formulas</summary>

- before = siren × sound ÷ (sound - speed)
- after = siren × sound ÷ (sound + speed)

What happens if you divide the first one by the second?

</details>

<details>
<summary>Hint: the result</summary>

**speed = sound × (before - after) ÷ (before + after)**

How do you test it? Use your numbers from step 1. You know how fast that ambulance was.

</details>

<details>
<summary>The answer</summary>

81 km/h.

</details>

How sure are you? Suppose that your app can be 3 Hz off. What are the lowest and the highest speed that are possible?

<details>
<summary>The answer</summary>

Between 77 and 86 km/h. The worst case is when one frequency is too high and the other too low: 815 and 719, or 821 and 713.

</details>

## Step 4: trumpets on a train

In 1845, nobody had a siren, and nobody had a phone. So how do you test this? The Dutch scientist Christophorus Buys Ballot put trumpet players on an open railway car, between Utrecht and Maarssen. Other musicians stood beside the track and listened.

In February, it failed: there was so much hail and snow that the players couldn't blow properly. In June, he tried again. The musicians heard the trumpets a halftone higher when the train came, and a halftone lower when it went away.

How fast must a train go, to sound exactly one halftone higher? Take 15 degrees again.

<details>
<summary>Hint</summary>

A halftone is 1/12 of a doubling, so it multiplies the frequency by 2 to the power of 1/12. In Java, that is `Math.pow(2, 1.0 / 12)`. Fill it in for "before ÷ siren", and turn the formula around.

</details>

<details>
<summary>The answer</summary>

About 69 km/h. That was really fast in 1845!

</details>

## Step 5: not straight at you

Fortunately, the ambulance doesn't drive straight at you. You stand on the pavement, a few meters *beside* the road. So the sound doesn't jump from high to low, but slides. How does that look?

Draw it with [`SimpleChart`](../../drawing_a_chart.md), for the ambulance from step 1. Put the time on one side, and on the other side how many halftones higher than the siren it sounds. Do it for somebody who stands 3, 10 and 30 meters from the road.

Two things to think of:

- Only the part of the speed that points *at you* counts.
- The sound needs time to reach you. What you hear now has left the siren a moment ago.

<details>
<summary>Hint: the part of the speed that counts</summary>

Call the moment that the ambulance is right next to you 0. At time *t*, it is speed × *t* further along the road. With Pythagoras, you find the distance to you. Then:

**approaching speed = -speed × (how far along the road) ÷ distance**

Check it: far away on the left, that is the full speed. Right next to you, it is 0.

</details>

<details>
<summary>Hint: a useful record</summary>

```java
record Heard(Duration time, Frequency frequency) {
}
```

Write a method that gets the moment at which the sound *leaves* the siren, and returns a `Heard` with the moment at which it *arrives*.

</details>

<details>
<summary>What the chart should look like</summary>

![Three lines that go from high to low. The line for 3 meters drops steeply, and the line for 30 meters goes down slowly](ambulance_chart.png)

The closer you stand, the more sudden it is. And when the ambulance is right next to you, you don't hear the real tone of the siren yet: at 10 meters, that sound arrives 29 milliseconds later.

</details>

## How sure is this?

**From real sources:** the story of Buys Ballot, and how the speed of sound changes with the temperature.

**Our choice:** the siren of 700 Hz, the speeds, and the recording of step 3. A real siren plays two or more tones. Then you have to compare the same tone, before and after.

**Left out:** what else could spoil the work of your detective?

| What we didn't know | Your answer changes by |
|---|---|
| The app is 3 Hz off | 5 km/h |
| It was 10 degrees colder | 1.4 km/h |
| A strong wind of 36 km/h | 0.1 km/h |

Are you surprised by the wind? It carries the sound, so on one side the sound comes faster, and on the other side slower. That almost cancels out.

You also need to stand close to the road. From far away, the ambulance never drives straight at you, and then you find a speed that is too low. Echoes from houses make it harder as well. So "about 80 km/h" is a fair answer, and "81.4 km/h" is not.

## Extra challenges

- **A whole octave:** how fast must something drive past you, to drop by exactly one octave?
- **The detective made a mistake:** the recording of step 3 was made in winter, at -10 degrees. How fast was the ambulance really?
- **Faster than sound:** what does your program say if the ambulance drives 400 m/s? Why?
- **Do it yourself:** record a siren, a car or a train that drives past. There are free apps that show the frequency of a sound. Stay on the pavement, or behind the fence!

<details>
<summary>The answers</summary>

- 408 km/h, a third of the speed of sound.
- 78 km/h. Sound is slower when it's cold.
- The library refuses to answer. Something that is faster than its own waves leaves them all behind. You hear nothing until it has passed you, and then all the sound arrives at once: a sonic boom.

</details>

Finished, or really stuck? There is a solution as well. Ask your parent or teacher: [this is where they find it](https://github.com/jquanta/jquanta-physics#for-parents-and-teachers).

## Where the numbers come from

- **The trumpets on the train:** the [KNMI](https://www.knmi.nl/over-het-knmi/nieuws/doppler-experiment-buys-ballot-160-jaar-geleden) (in Dutch), the weather institute that Buys Ballot founded, and [Physics Today](https://physicstoday.aip.org/features/the-fall-and-rise-of-the-doppler-effect).
- **The formulas:** [Doppler effect](https://en.wikipedia.org/wiki/Doppler_effect) on Wikipedia.

**Next:** [A balloon under the sea](../8_a_balloon_under_the_sea/a_balloon_under_the_sea.md).
