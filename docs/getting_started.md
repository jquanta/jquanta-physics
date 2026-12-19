# Getting started

**You have a computer, but no Java yet. After this page, your first program runs.**

Most of the time you are waiting for downloads. You do this only once. Are you not allowed to install programs on your computer? Then ask somebody who is.

## Step 1: install IntelliJ IDEA

IntelliJ IDEA is the program in which you write and run Java. It is free, and works on Windows, Mac and Linux.

1. Go to the [download page of IntelliJ IDEA](https://www.jetbrains.com/idea/download/) and download it.
2. Install it and start it.

It may offer you a trial of *Ultimate*. You don't need that: everything on this website works with the free part.

<details>
<summary>On a Mac: Apple Silicon or Intel?</summary>

Click the apple in the top left corner of your screen, and then **About This Mac**. Look at the chip or processor. Does it say Apple? Then you need Apple Silicon. Does it say Intel? Then you need Intel.

</details>

<details>
<summary>Is your computer good enough?</summary>

JetBrains, the maker of IntelliJ IDEA, asks for 8 GB of memory and 10 GB of free disk space. It doesn't work on a tablet, a phone or a Chromebook without Linux.

</details>

## Step 2: download Stevin Physics

1. [Download everything](https://github.com/markhm/stevin-physics/archive/refs/heads/master.zip). You get one file: `stevin-physics-master.zip`.
2. Unzip it. On Windows, click it with the right mouse button and choose **Extract All**. On a Mac, double-click it.
3. Put the folder in a place where you can find it again, such as your documents.

## Step 3: open it

1. In IntelliJ IDEA, click **Open**. Is there already a project on your screen? Then use the menu: **File > Open**.
2. Choose the whole folder `stevin-physics-master`: the one with `exercises`, `lib` and `pom.xml` in it. On Windows, that can be a folder inside a folder with the same name. Don't open only `exercises`, because it needs the library in `lib`.
3. IntelliJ asks if you trust this project. Choose **Trust Project**. Otherwise, you can only read it.
4. Wait. IntelliJ now downloads DJUnits and JFreeChart, which we need. At the bottom of the window, you see if it is still busy.

## Step 4: get Java

You need Java 25 or newer. IntelliJ can download it for you.

1. Go to **File > Project Structure**, and click **Project** on the left.
2. Look at **SDK**. Does it say 25 or higher? Then you are finished with this step.
3. Otherwise, open that list and choose **Download JDK**.
4. Choose version 25. There are several vendors, and all of them are fine. If you can't choose, take Eclipse Temurin.
5. Click **Download**, and then **OK**.

*JDK* means Java Development Kit: everything you need to make Java programs.

## Step 5: run your first program

1. Press the **Shift** key twice, quickly. A search box opens, in which you can find any file.
2. Type `EverydayPhysics` and press Enter.
3. Click the green triangle next to `main`, and choose **Run**.

The first time takes a bit longer. Then you see this at the bottom:

```
A ball that you throw up at 50 km/h reaches 9.84 m
At the bottom of the pool, the water presses on your ears with 0.294 bar
A skydiver falls no faster than about 182 km/h
Boiling water for tea takes 0.093 kWh, and at least 2.43 min
In summer, the Eiffel Tower is 10.8 cm taller
Thunder after 3 seconds: the lightning was 1.03 km away
```

A window with a chart opens as well. It shows how far a car drives before it stops. Close it when you have seen it.

It works! Now change something. Throw the ball at 100 km/h instead of 50, and run it again. Does it go twice as high?

<details>
<summary>The answer</summary>

No, four times as high: 39.3 meters. And that is without the air, which would slow it down a lot.

</details>

## It doesn't work

<details>
<summary>There is no green triangle</summary>

Probably, IntelliJ doesn't see that this is a Java project. Close it with **File > Close Project**, and do step 3 again. Take care that you choose the whole folder, with `exercises`, `lib` and `pom.xml` in it, and that you click **Trust Project**.

</details>

<details>
<summary>It says: release version 25 not supported</summary>

Your Java is too old. Do step 4 again.

</details>

<details>
<summary>Many words are red, such as Length and Speed</summary>

DJUnits is not there yet. Check that you are online, and that IntelliJ is not busy anymore. Then click with the right mouse button on `pom.xml`, the one in the main folder, and choose **Maven > Reload Project** or **Sync Project**.

</details>

<details>
<summary>Something else</summary>

Read the first red line carefully. It often tells you what is wrong, and in which line of the program. Still stuck? [Ask us on GitHub](https://github.com/markhm/stevin-physics/issues), and copy that red line into your question. You need a GitHub account for that, so you can also ask a parent or teacher to do it.

</details>

**Next:** [The race](../exercises/docs/level-1/1_the_race/the_race.md), the first exercise.
