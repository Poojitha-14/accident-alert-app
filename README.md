# Accident Detection and Emergency Alert App

## What it does
An Android app that detects possible accidents and sends your location by SMS to your emergency contacts.

## How it works
1. Add your emergency contact numbers and tap **Save and Start.** The app displays **Monitoring is ON.**
2. You can enable monitoring before starting a ride or keep it ON after installation for continuous monitoring.
3. The app monitors the phone's motion sensors in the background, even when the screen is locked.
4. When a sudden impact is detected, the app first checks for movement for about 12 seconds. If there is movement, no alert is sent. If there is no movement, the phone vibrates and a 10-second countdown starts, where you can tap **I am safe** to cancel.
5. If no movement is detected and you do not tap **I am Safe** within the 10-second countdown, the app sends an emergency SMS to your saved contacts within 30 seconds, including your location and the message: **"Possible accident. Please call me."**
6. The phone also receives an emergency notification about the alert.

## Built with
- Flutter and Dart: app screen
- Kotlin: background service, motion sensor, location and SMS

## Install
Android only.
1. Download AccidentAlert-new.apk from the [latest release](https://github.com/Poojitha-14/accident-alert-app/releases/latest).
2. Open it and tap Install.
3. Allow location, notification and SMS permissions.
4. Set battery usage to unrestricted.
5. Add your emergency contacts and tap "Save and start".


## Demo video
https://github.com/user-attachments/assets/a5d54c60-57ae-492e-8d7a-bead47ccdde7
