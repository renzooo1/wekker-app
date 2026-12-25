# Alarm app

An Android alarm clock that only stops after you beat a mini game.

> **Status:** the design is finished and the app is being built. There is no version to install yet. The name is temporary.

<p>
  <img src="docs/alarm-ringing.png" width="24%" alt="The alarm ringing at 07:00, with the buttons Turn off and Snooze">
  <img src="docs/skill-check.png" width="24%" alt="The Skill check game: stop the needle in the zone">
  <img src="docs/my-alarms.png" width="24%" alt="The list of alarms">
  <img src="docs/edit-alarm.png" width="24%" alt="Editing an alarm: time, days and snooze time">
</p>

*Screens from the design.*

## Why

You can turn off a normal alarm half asleep, and then you doze off again. This one makes you look, think and react first. You can't do that on autopilot.

The app is for anyone who has to get up early and finds it hard to wake up. It is an alarm clock, not a treatment for sleep problems.

## How it works

1. The alarm rings and your phone vibrates.
2. You choose **Turn off** or **Snooze**.
3. You play one random mini game.
4. If you win, the alarm turns off, or stays quiet for the snooze time you picked. If you lose, you try again.
5. A few minutes later the app asks if you are still awake. If you don't answer, the alarm rings again.

You can snooze twice at most. If something gets stuck, the emergency stop always turns the alarm off: hold it for 30 seconds.

## The mini games

| Skill check | Fly | Spot the mistake | Sequence |
|:---:|:---:|:---:|:---:|
| <img src="docs/skill-check.png" width="180" alt="Skill check"> | <img src="docs/fly.png" width="180" alt="Fly"> | <img src="docs/spot-the-typo.png" width="180" alt="Spot the mistake"> | <img src="docs/sequence.png" width="180" alt="Sequence"> |
| Stop the needle in the zone 4 times | Fly through 3 gates in a row | Tap the typo in 2 sentences | Tap 1-A-2-B up to 5-E |

You never get the same game twice in a row. The sky gets lighter as you play, until the sun is up.

## Settings

<img src="docs/settings.png" width="220" align="right" alt="The Settings screen">

- Built-in sounds or your own music
- Sound that starts soft and gets louder
- Vibration on or off
- Games in English, Dutch or Russian
- A check if you are still awake, after 3, 5 or 10 minutes
- A preview, so you can see and hear the alarm beforehand

The app will work without internet and without an account.

<br clear="right">

## Tech

Kotlin and Jetpack Compose, for Android 12 and higher.

## Roadmap

Everything that still has to be built is in the [issues](../../issues), split into five [milestones](../../milestones).
