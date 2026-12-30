# Rota Auto

**Android Auto on compatible Royal Enfield Tripper Dash displays.**

[Português (Brasil)](README.pt-BR.md) · English

**[Download the APK](https://github.com/MatheusCastellar/Rota-Auto/releases/latest)**

## Live preview and display simulator

Captured on a phone running **Rota Auto 0.1.54** in English. Select an image to enlarge it.

<table>
  <tr><th>Phone preview</th><th>Dashboard simulator</th></tr>
  <tr>
    <td><a href="docs/images/app-connect-live.png"><img src="docs/images/app-connect-live.png" width="290" alt="Phone preview"></a></td>
    <td><a href="docs/images/app-customization-live.png"><img src="docs/images/app-customization-live.png" width="290" alt="Dashboard simulator"></a></td>
  </tr>
</table>

Created by **Matheus Castellar**. A free, community project developed for riders, with no Rota Auto account required. Current source version: **0.1.55**.

Rota Auto receives Android Auto video on the phone and streams it over the motorcycle's Wi-Fi connection to the Tripper Dash. Maps and compatible media apps run through Android Auto. Rota Auto handles the connection, display adaptation and motorcycle controls. This is the main Android Auto project, not a standalone Google Maps SDK app.

## Available in four languages

**🇧🇷 Português (Brasil) · 🇺🇸 🇬🇧 English · 🇪🇸 Español · 🇮🇳 हिन्दी (Hindi)**

Choose the interface language from the flag button beside Settings. The app includes a language selector. The project documentation is available in English and Portuguese.

<a href="docs/images/app-languages-live.png"><img src="docs/images/app-languages-live.png" width="260" alt="Rota Auto language selector: Brazilian Portuguese, English, Spanish and Hindi"></a>

## On the motorcycle

Real photos of Rota Auto running on a Guerrilla 450. The **Guerrilla logo, information widget and display layout are optional customizations**, not the default appearance.

<table>
  <tr><th>Spotify</th><th>Maps and music together</th></tr>
  <tr>
    <td><a href="docs/images/dashboard-spotify.jpg"><img src="docs/images/dashboard-spotify.jpg" height="360" alt="Spotify on Tripper Dash with the optional Guerrilla logo and information widget"></a></td>
    <td><a href="docs/images/dashboard-maps-music.jpg"><img src="docs/images/dashboard-maps-music.jpg" height="360" alt="Android Auto split view with Google Maps and Spotify on the motorcycle"></a></td>
  </tr>
</table>

## Bike connection

Use **Disconnect** to leave Android Auto running on your phone, or **Stop all** to end both connections. The Wi-Fi icon opens the network picker for another bike.

In **Settings → Bike connection**, choose **Default** or **Custom**. Default adjusts retry timing to Wi-Fi availability and dashboard responses. Custom applies the same 2–32 second delay to Wi-Fi and authentication retries. Android may take additional time to complete each Wi-Fi request. The app keeps retrying a saved bike and dashboard authentication until connected or stopped. Optional **Auto stop** stops both services after 2–30 minutes without seeing the bike’s network. Detecting it resets the timer even before connection. Android Wi-Fi scan limits can delay detection.

<table>
  <tr><th>Settings</th><th>Reconnection and auto stop</th><th>Frame rate and bitrate</th></tr>
  <tr>
    <td><a href="docs/images/app-settings.png"><img src="docs/images/app-settings.png" width="240" alt="Settings"></a></td>
    <td><a href="docs/images/app-connection.png"><img src="docs/images/app-connection.png" width="240" alt="Reconnection and auto stop"></a></td>
    <td><a href="docs/images/app-video.png"><img src="docs/images/app-video.png" width="240" alt="Frame rate and bitrate"></a></td>
  </tr>
</table>

## Handlebar controls

Assign actions separately for the map and media controls. The command wheel can show your shortcuts when you switch profiles. The profile names and button assignments below are examples.

<table>
  <tr><th>Profiles and modes</th><th>Button actions</th><th>Command wheel</th></tr>
  <tr>
    <td><a href="docs/images/app-menu-settings.png"><img src="docs/images/app-menu-settings.png" width="240" alt="Profiles and modes"></a></td>
    <td><a href="docs/images/app-controls.png"><img src="docs/images/app-controls.png" width="240" alt="Button actions"></a></td>
    <td><a href="docs/images/app-command-preview.png"><img src="docs/images/app-command-preview.png" width="240" alt="Command wheel"></a></td>
  </tr>
</table>

## Display customization

The dashboard preview shows your changes as you make them. The logo and phone information widget are optional.

<table>
  <tr><th>Image and framing</th><th>Bike logo</th><th>Phone information</th></tr>
  <tr>
    <td><a href="docs/images/app-geometry-live.png"><img src="docs/images/app-geometry-live.png" width="240" alt="Image and framing"></a></td>
    <td><a href="docs/images/app-logo-live.png"><img src="docs/images/app-logo-live.png" width="240" alt="Bike logo"></a></td>
    <td><a href="docs/images/app-widget-live.png"><img src="docs/images/app-widget-live.png" width="240" alt="Phone information"></a></td>
  </tr>
</table>

<details>
<summary>Android Auto taskbar</summary>

<a href="docs/images/app-taskbar.png"><img src="docs/images/app-taskbar.png" width="280" alt="Android Auto taskbar"></a>

</details>

## Updates

Open **Settings → Updates** to check, download and install releases from this repository. Automatic checks are enabled by default when opening the app, at most once every six hours. They can be disabled. Downloads are started by the user. Android asks you to allow installs from Rota Auto and confirm installation. The updater checks the APK checksum, package, newer version and matching signing certificate before installation. Settings are kept.

## Features

- Wi-Fi discovery and reconnection for the motorcycle, plus a touch-enabled phone preview.
- Adjustable video frame rate and bitrate, display fitting, taskbar visibility and a panel simulator.
- Optional motorcycle logo and clock/date/battery/mobile-network widget with positioning controls.
- Three configurable control profiles, separate map/media inputs and an optional radial menu with three profiles.
- App shortcuts, voice-assistant actions, music controls and scrolling track information.
- Navigation maneuver/distance information when supplied by Android Auto; optional native navigation circle.
- Map day/night controls and configuration import/export.
- Portuguese (Brazil), English, Spanish and Hindi interface.

Audio can stay on the phone or its connected intercom. Available behavior depends on the phone, Android Auto version, installed apps and dashboard firmware.

## Requirements and setup

- Android **10 or newer**, with Android Auto installed and working.
- A compatible **Tripper Dash with Wi-Fi**. The older Bluetooth-only Tripper is a different device.
- Install Rota Auto and grant the permissions needed for the features you use.

1. Open Android Auto settings on the phone. Tap **Version** ten times to enable Android Auto developer settings.
2. In the main Android Auto settings menu (⋮), select **Start head unit server**.
3. Open Rota Auto, press **Start Android Auto**, then connect to the motorcycle's `RE_` Wi-Fi network. Use the reconnect option for a previously selected motorcycle.
4. Set a route in Google Maps or another supported navigation app. Configure controls and display options in Rota Auto.

Menu wording can vary by language/version. The server setting belongs to **Android Auto**, not Android's USB debugging menu. A USB cable is not required for the motorcycle Wi-Fi connection. Some phones behave differently when locked; the in-app tutorial includes the USB-debugging workaround observed on affected devices, but it is not a universal requirement.

## Known limitations

- This is an **unofficial receiver**, not a Google- or Royal Enfield-certified product. Compatibility can change after updates.
- Hiding the native navigation circle can prevent the dashboard from sending some map controls. This is a dashboard behavior, not just a visual setting.
- Video delay and smoothness depend on encoding settings, Wi-Fi conditions and dashboard processing. The recommended factory default is **12 fps with a 200 kb/s variable bitrate target**. Existing saved settings are preserved.
- Some app-opening shortcuts depend on the Android Auto interface layout. Not every app exposes the same behavior.
- Screen-off operation, intercom routing and reconnection should be checked on your own phone and motorcycle. Configure and test while parked.

## Build from source

Open this folder in Android Studio, install **Android SDK 36**, and select a Gradle-compatible **JDK 17 or newer**. The repository includes the Gradle wrapper (9.4.1); Android Gradle Plugin is 9.2.1.

Set the SDK path using Android Studio or a local, untracked `local.properties` file, then run:

```sh
./gradlew testDebugUnitTest assembleDebug
```

On Windows, use `gradlew.bat`. The debug APK is created in `app/build/outputs/apk/debug/`. Release signing keys are not included; a build signed with another key cannot update an existing installation signed by the author.

## Contributing and privacy

Bug reports are welcome through GitHub Issues. Include the Rota Auto/Android versions, dashboard model and steps to reproduce. Review logs and screenshots before posting: remove locations, Wi-Fi names, account details and other personal information. Never post API keys or signing keys.

The source contains a **public receiver interoperability certificate/key fixture** inherited from Open Headunit (`res/raw/cert` and `res/raw/privkey`). These are protocol fixtures, not the author's private signing credentials. Original Royal Enfield APKs, firmware files, extracted credentials and personal diagnostic recordings are not part of this repository.

## License and acknowledgments

Distributed under **GNU AGPL v3**; see [LICENSE](LICENSE). Attribution and component licenses are preserved in [NOTICE](NOTICE) and [licenses/](licenses/).

Thanks to [OpenDash](https://github.com/Nukeio/open-dash), [NorthStar](https://github.com/adityadasika21/NorthStar), [better-dash](https://github.com/norbertFeron/better-dash), [Open Headunit](https://github.com/andreknieriem/open-headunit), [WayFindR Dash Bridge](https://github.com/1857rebels/WayFindR-Dash-Bridge), [REau by murkiriel](https://github.com/murkiriel/reau) and [Bootstrap Icons](https://github.com/twbs/icons). See NOTICE for revisions, authors and the scope of reused components.

Royal Enfield, motorcycle model logos, Android Auto, Google Maps, WhatsApp and YouTube belong to their respective owners. Third-party trademarks are not relicensed by the code license. This project is not affiliated with or endorsed by those companies.

[Testers' WhatsApp group](https://chat.whatsapp.com/C5hLBC3MRAWK0Avu2F1eXS) · [Matheus's YouTube channel](https://www.youtube.com/@Castellar450)
