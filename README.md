# Proximity Clap App

## Overview

This Android application uses the phone's proximity sensor (`TYPE_PROXIMITY`) to simulate clapping with a hand movement over the device.

The app detects a quick `near -> far` motion:

- `near`: the user's hand covers the proximity sensor
- `far`: the user's hand moves away from the sensor

When that motion happens quickly, the app counts it as one clap.

## Learning Objective

The purpose of this project is to demonstrate how to use the Android proximity sensor to build a simple mobile clap app.

## Features

- Detects whether a hand is near or away from the proximity sensor
- Displays the current proximity sensor value
- Counts each valid clap motion
- Shows live status messages on screen
- Includes a reset button to clear the clap counter

## How It Works

1. The app gets the default proximity sensor using `Sensor.TYPE_PROXIMITY`.
2. It listens for sensor changes with a `SensorEventListener`.
3. When the sensor changes from `near` to `far` within a short time window, the app treats that as one clap.
4. The clap count is updated on the screen.

## How To Run

1. Open the project in Android Studio.
2. Let Gradle sync complete.
3. Run the app on a physical Android phone with a proximity sensor.
4. Move your hand over the top front area of the phone where the proximity sensor is located.
5. Remove your hand quickly to simulate a clap.

## Expected Behavior

- When your hand is close to the sensor, the app shows `Hand detected near sensor`.
- When your hand moves away, the app shows `Hand removed from sensor`.
- A quick cover-and-remove motion increases the clap count.
- Pressing `Reset Counter` sets the count back to zero.

## Main Files

- `app/src/main/java/com/androidbook/sensors/list/MainActivity.java`
- `app/src/main/res/layout/main.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/AndroidManifest.xml`

## Notes

- This app works best on a real phone rather than an emulator.
- Some emulators do not support a real proximity sensor.
- The exact sensor name may vary depending on the device.
