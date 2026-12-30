# AdSkipper VOSS

A small Android app that taps YouTube's **Skip** button for you as soon as it appears.

It has no internet access and only looks at the YouTube app. Ads without a Skip button still play.

[![Download APK](https://img.shields.io/badge/Download-APK-2E7D5B?style=for-the-badge&logo=android&logoColor=white)](https://github.com/MiguelMarcal/adskipper-voss/releases/latest/download/adskipper.apk)

## What is VOSS?

**VOSS** means **Vibe-coded Open Source Software**. It's a play on FOSS (Free and Open Source Software): the app was made
by describing what it should do to an AI, which wrote the code. The source is here so you can check what the app does
before you install it.

## Install

Needs Android 11 or newer. Do all of this on the phone:

1. **Samsung only:** turn off Settings > Security and privacy > **Auto Blocker**. You can turn it back on afterwards.
2. Download **[adskipper.apk](https://github.com/MiguelMarcal/adskipper-voss/releases/latest/download/adskipper.apk)** and open it. If asked, allow your browser to install apps.
   If you see "App blocked to protect your device", [install over USB](#app-blocked-to-protect-your-device) instead.
3. Open **AdSkipper VOSS**, tap **Open accessibility settings**, then turn on **Installed apps > AdSkipper VOSS**.
4. **If Android says "Restricted setting":** go back to AdSkipper, tap **Blocked?**, then **⋮ > Allow restricted settings**, and repeat step 3.

AdSkipper should now say it is ON. Just open YouTube.

### "App blocked to protect your device"

This message comes from Google Play Protect. It blocks apps downloaded from a browser if they ask for powerful permissions,
such as accessibility, because scam apps use them too. It doesn't mean that something harmful was found in AdSkipper.

Installing over USB from a computer usually avoids the block, and Play Protect stays on:

1. On the computer, download [adskipper.apk](https://github.com/MiguelMarcal/adskipper-voss/releases/latest/download/adskipper.apk)
   and Google's [platform tools](https://developer.android.com/tools/releases/platform-tools), and unzip the tools.
2. On the phone, open Settings > About phone (on Samsung, then **Software information**) and tap **Build number** 7 times.
   Then turn on **USB debugging** in Developer options. On Samsung, **Auto Blocker** has to be off.
3. Connect the phone by USB and tap **Allow** when it asks about USB debugging.
4. Put `adskipper.apk` in the unzipped `platform-tools` folder, open a terminal there and run:

   ```sh
   ./adb install -r adskipper.apk     # Linux and Mac
   .\adb install -r adskipper.apk     # Windows (PowerShell)
   ```

5. Continue from step 3 of [Install](#install), then turn **USB debugging** off again.

### Good to know

If your phone stops AdSkipper in the background, set its battery use to **Unrestricted** in the app's settings page.
Android may also warn that the developer is unverified, because AdSkipper is not on the Play Store.

## How it works

AdSkipper is an [accessibility service](app/src/main/java/com/skiper/SkipAdService.kt). Android wakes it when YouTube's
screen changes, and it also checks once a second while YouTube is visible. It finds the button by its ID, or by its
label if the ID changes, and clicks it.

## Battery

AdSkipper stays switched on, but it only works while YouTube is on screen:

- **YouTube closed:** it sits in memory doing nothing. Android only wakes it for events from YouTube.
- **YouTube on screen:** it looks for the Skip button when the screen changes (a few times a second at most), plus once a
  second as a backup. It takes no screenshots.

Battery use should be very small, but it hasn't been measured. You can check it on your phone in Settings > Battery.

## Security

- **The permission is powerful.** Android's accessibility access could let an app read and tap things in any app. The limit
  to YouTube comes from AdSkipper's own settings and code, not from Android.
- **What it looks at:** while YouTube is visible, it checks which app each window on screen belongs to, and only searches
  YouTube's. It doesn't save what you do. It only writes a short technical log line when it presses Skip.
- **Backup screen tap (off by default, less safe):** if a normal click ever fails, you can turn on a backup in the app that
  taps the place on the screen where the button says it is. A malicious app posing as YouTube could choose that place and
  make AdSkipper tap something else, such as "Allow" on a permission prompt. Android makes posing as YouTube hard, but not
  impossible. With the backup off, a fake app could only get its own button pressed. Android lists the ability to perform
  gestures either way, because an app can't ask for it later.
- **No internet permission:** it can't send data online itself.
- **No automatic updates:** the app only changes when you install a new version. Only download it from this repo.
- **Banking apps** may complain or refuse to open while an accessibility service is on. If so, turn AdSkipper off in
  Accessibility settings while you use them.

After installing, turn **Auto Blocker** back on, and turn off **USB debugging** and **Install unknown apps** for your browser.

## Build

Needs JDK 21 and the Android SDK (platform 36).

```sh
./gradlew assembleDebug        # build the app
./gradlew testDebugUnitTest    # run the tests
```

## Note

AdSkipper is not affiliated with YouTube or Google. Skipping ads automatically may go against YouTube's terms of service.

## License

Copyright (C) 2026 MiguelMarcal. Licensed under the [GNU GPL v3.0](LICENSE): you can use, change and share this app, but
if you share your own version, you have to share its source code under the same license.
