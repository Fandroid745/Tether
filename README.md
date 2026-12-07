# Tether

Tether is a minimal, offline-first RSS reader developed with Kotlin Multiplatform. It is designed to provide a highly optimized, distraction-free news reading experience across Android and Desktop platforms.

## Core Features
* **Customizable Reading Experience:** Read articles directly within the app using a dedicated, distraction-free Reader Mode. If you prefer the original styling, you can seamlessly switch to an integrated web view or open links in your system browser.
* **Offline-First Synchronization:** Tether automatically fetches and caches your feed content. This ensures that you can always access your news, regardless of your internet connection status.
* **Granular Content Control:** Take charge of your timeline by utilizing the Blocked Keywords filter to automatically hide articles discussing topics you wish to avoid. 
* **Organization & Portability:** Keep track of important articles with local bookmarking and read-status tracking. When you want to back up or move your data, standard OPML feed import and export are fully supported.
* **Desktop-Optimized UI:** While the mobile experience is streamlined for touch, the Desktop application takes full advantage of larger screens with adaptive split-screen layouts and custom floating toolbars.

## Get from
[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" alt="Get it on Google Play" height="80">](https://play.google.com/store/apps/details?id=com.fandroid745.tether)

## Run on Linux

The Linux desktop package is a native x86-64 Debian installer. To build it from the repository, install JDK 17, then run:

```bash
./gradlew :composeApp:packageDistributionForCurrentOS
```

On Debian or Ubuntu, install the generated package with:

```bash
sudo apt install ./composeApp/build/compose/binaries/main/deb/tether_1.0.0_amd64.deb
```

Launch **Tether** from your desktop application menu. The installer bundles its Java runtime; the package manager installs required system libraries. To run directly from source instead, use `./gradlew :composeApp:run`.

To try the main features, add an RSS feed, refresh it, open an article in Reader Mode, and bookmark it. You can also try blocked-keyword filtering in Settings and OPML import/export under Manage Feeds.

## Other desktop builds

Compose Desktop creates a native installer for the operating system where the command runs. On Windows, run `.\gradlew.bat :composeApp:packageDistributionForCurrentOS`; on macOS, run `./gradlew :composeApp:packageDistributionForCurrentOS`. Installers are generated under `composeApp/build/compose/binaries/main/` as an `.msi` on Windows or `.dmg` on macOS. Android is available through the Google Play link above.

## License
Tether is licensed under the GPL-3.0 License. See the `LICENSE` file for more details.
