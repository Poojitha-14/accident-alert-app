# Accident Detection and Emergency Alert App

## What it does
An Android app that detects possible accidents and sends your location by SMS to your emergency contacts.

## How it works
1. Add your emergency contact numbers and tap **Save and Start.** The app displays **Monitoring is ON.**
2. You can enable monitoring before starting a ride or keep it ON after installation for continuous monitoring.
3. The app monitors the phone's motion sensors in the background, even when the screen is locked.
4. When a sudden impact or fall-like movement is detected, a 10-second alarm starts on the phone.
5. If no movement is detected during the countdown, you can tap **I am Safe** to cancel the alert if you are okay.
6. If no movement is detected and you do not tap **I am Safe** within the 10-second countdown, the app sends an emergency SMS to your saved contacts within 30 seconds, including your location and the message: **"Possible accident. Please help me."**
7. The phone also receives an emergency notification about the alert.

## Built with
- Flutter and Dart (screen) - App Interface
- Kotlin (background service, motion sensor, location, SMS)
- Android Motion Sensors – Accident detection
- Android Location Services – GPS location
- SMS Integration – Emergency alerts

## Install
Android only.
1. Download AccidentAlert-new.apk from the Assets section below.
2. Open it and tap Install.
3. Allow location, notification and SMS permissions.
4. Set battery usage to unrestricted.
5. Add your emergency contacts and tap "Save and start".

## Note:

If Google Play Protect displays a warning during installation, verify that you downloaded the APK from this official project release and review the warning carefully. If you choose to temporarily turn off Play Protect to complete installation, turn it back ON immediately afterward. The app will remain installed on your device.

## Demo video

https://github.com/user-attachments/assets/a5d54c60-57ae-492e-8d7a-bead47ccdde7
