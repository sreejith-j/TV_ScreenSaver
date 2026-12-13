# Ambient TV

Ambient TV is an Android TV / Google TV screensaver that displays a clock, date, and optional weather on an idle television. It is a small native Kotlin app built on Android `DreamService`, with custom Canvas views and remote-friendly settings.

## Features

- Four clock styles: horizontal, stacked, analog, and monospaced digital.
- Eight accent choices, including a circadian theme that updates while the screensaver is running.
- Optional day and night profiles with configurable start times, a separate night clock style, particle effect, and brightness.
- Four display-size settings to make the content smaller for overscan or larger for comfortable viewing.
- Optional weather and animated rain, snow, stars, and sun motes.
- Adjustable night dimming, aura toggle, temperature/time formats, date style, digital seconds, and slow content shifting for burn-in mitigation.
- Full-screen preview and settings navigable with a TV remote.
- A setup checker that reports service registration, screensaver selection, enabled state, and whether direct secure-setting access is available.

Weather is **off by default**. Enable it from **Weather and Location** in the app settings. You can use automatic network-based location or enter a label and coordinates manually. Automatic location sends the network IP to `ipwho.is` to estimate a city; weather coordinates are sent to Open-Meteo. Manual mode skips the IP lookup. Weather data and location settings are stored locally, and **Turn weather off and clear** removes them. Cached weather is shown for up to 12 hours; the display reports its age and credits Open-Meteo, identifies that values are formatted by Ambient TV, and links to the data license. Open-Meteo's free API is for non-commercial use; commercial distribution should use an appropriate plan.

The particle animation is paced at about 30 frames per second and stops when effects are disabled. The project does not currently publish power or CPU benchmark results, so performance will vary by TV hardware. Day settings remain the main display settings; when profiles are enabled, the selected night profile takes over during its configured time range.

## Compatibility

- Android TV / Google TV devices that support Android `DreamService`.
- Minimum Android API: 21.
- Compile / target SDK: 34.
- The app requests network access only for the optional weather feature. It does not include analytics or advertising SDKs.

Third-party screensaver selection varies across TV brands and Android versions. Some Google TV devices hide third-party screensavers from their settings UI. The in-app activation action tries the system screensaver settings when direct activation is unavailable; on some devices, selecting the service requires ADB. This is device behavior, not a guarantee that every TV exposes the same menu.

## Build

### Requirements

- JDK 17
- Android SDK Platform 34

Build a debug APK:

```bash
git clone https://github.com/sreejith-j/TV_ScreenSaver.git
cd TV_ScreenSaver
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Install and activate with ADB

1. On the TV, enable Developer options and Wireless debugging. The menu names differ by device; look under **Settings → System / Device Preferences → About** and select the build number several times.
2. Pair and connect from a computer with Android Platform Tools:

```bash
adb pair <TV_IP>:<PAIRING_PORT> <PAIRING_CODE>
adb connect <TV_IP>:<PORT>
adb -s <TV_IP>:<PORT> install -r app/build/outputs/apk/debug/app-debug.apk
```

3. If the TV does not offer the app in its screensaver picker, grant the protected setting permission over ADB and select the component:

```bash
adb -s <TV_IP>:<PORT> shell pm grant com.ambient.tv.screensaver android.permission.WRITE_SECURE_SETTINGS
adb -s <TV_IP>:<PORT> shell settings put secure screensaver_components com.ambient.tv.screensaver/.AmbientDreamService
adb -s <TV_IP>:<PORT> shell settings put secure screensaver_enabled 1
```

The manifest declaration does not grant `WRITE_SECURE_SETTINGS` by itself. The ADB grant can be unavailable or restricted on some manufacturer builds. If the screensaver does not start automatically, check the TV's own screensaver timeout and power settings as well as its selected screensaver.

To return to the TV's built-in screensaver, use that device's settings UI or restore its original `screensaver_components` value through ADB.

## Contributing

Bug reports and pull requests are welcome. Include the TV model, Android / Google TV version, reproduction steps, and relevant logs for device-specific issues. Please avoid posting public IP addresses, precise home coordinates, or other private location data in issue reports.

The GitHub Actions workflow builds the debug APK and runs Android lint on pushes and pull requests. There are currently no automated UI or device tests; testing on a physical TV remains useful for remote navigation, screensaver activation, and visual behavior.

## License

Licensed under the [Apache License 2.0](LICENSE).
