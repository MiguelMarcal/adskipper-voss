# AdSkipper VOSS

A small Android app that taps YouTube's **Skip** button for you as soon as it appears.

It has no internet access and only looks at the YouTube app. Ads without a Skip button still play.

## What is VOSS?

**VOSS** means **Vibe-coded Open Source Software**. It's a play on FOSS (Free and Open Source Software): the app was made
by describing what it should do to an AI, which wrote the code. The source is here so you can check what the app does
before you install it.

## Install

Needs Android 11 or newer. Do all of this on the phone:

1. **Samsung only:** turn off Settings > Security and privacy > **Auto Blocker**. You can turn it back on afterwards.
2. Download **[adskipper.apk](https://github.com/MiguelMarcal/adskipper-voss/releases/latest/download/adskipper.apk)** and open it. If asked, allow your browser to install apps.
3. Open **AdSkipper VOSS**, tap **Open accessibility settings**, then turn on **Installed apps > AdSkipper VOSS**.
4. **If Android says "Restricted setting":** go back to AdSkipper, tap **Blocked?**, then **⋮ > Allow restricted settings**, and repeat step 3.

AdSkipper should now say it is ON. Just open YouTube.

If your phone stops AdSkipper in the background, set its battery use to **Unrestricted** in the app's settings page.
Android may also warn that the developer is unverified, because AdSkipper is not on the Play Store.

## How it works

AdSkipper is an [accessibility service](app/src/main/java/com/skiper/SkipAdService.kt). Android wakes it when YouTube's
screen changes, and it also checks once a second while YouTube is visible. It finds the button by its ID, or by its
label if the ID changes, and clicks it.

## Build

Needs JDK 21 and the Android SDK (platform 36).

```sh
./gradlew assembleDebug
```

## Note

AdSkipper is not affiliated with YouTube or Google. Skipping ads automatically may go against YouTube's terms of service.

## License

Copyright (C) 2026 MiguelMarcal. Licensed under the [GNU GPL v3.0](LICENSE): you can use, change and share this app, but
if you share your own version, you have to share its source code under the same license.
