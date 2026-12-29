# Skiper

A small Android app that taps YouTube's **Skip** button for you as soon as it appears.

It has no internet access and only looks at the YouTube app. Ads without a Skip button still play.

## Install

Needs Android 11 or newer. Do all of this on the phone:

1. **Samsung only:** turn off Settings > Security and privacy > **Auto Blocker**. You can turn it back on afterwards.
2. Download **[skiper.apk](https://github.com/MiguelMarcal/skiper/releases/latest/download/skiper.apk)** and open it. If asked, allow your browser to install apps.
3. Open **Skiper**, tap **Open accessibility settings**, then turn on **Installed apps > Skiper**.
4. **If Android says "Restricted setting":** go back to Skiper, tap **Blocked?**, then **⋮ > Allow restricted settings**, and repeat step 3.

Skiper should now say it is ON. Just open YouTube.

If your phone stops Skiper in the background, set its battery use to **Unrestricted** in the app's settings page.
Android may also warn that the developer is unverified, because Skiper is not on the Play Store.

## How it works

Skiper is an [accessibility service](app/src/main/java/com/skiper/SkipAdService.kt). Android wakes it when YouTube's
screen changes, and it also checks once a second while YouTube is visible. It finds the button by its ID, or by its
label if the ID changes, and clicks it.

## Build

Needs JDK 21 and the Android SDK (platform 36).

```sh
./gradlew assembleDebug
```

## Note

Skiper is not affiliated with YouTube or Google. Skipping ads automatically may go against YouTube's terms of service.
