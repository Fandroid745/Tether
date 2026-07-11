# Tether

Tether is a minimal, offline-first RSS reader developed with Kotlin Multiplatform. It is designed to provide a highly optimized, distraction-free news reading experience across Android and Desktop platforms.

## Core Features
* **Customizable Reading Experience:** Read articles directly within the app using a dedicated, distraction-free Reader Mode. If you prefer the original styling, you can seamlessly switch to an integrated web view or open links in your system browser.
* **Offline-First Synchronization:** Tether automatically fetches and caches your feed content. This ensures that you can always access your news, regardless of your internet connection status.
* **Granular Content Control:** Take charge of your timeline by utilizing the Blocked Keywords filter to automatically hide articles discussing topics you wish to avoid. 
* **Organization & Portability:** Keep track of important articles with local bookmarking and read-status tracking. When you want to back up or move your data, standard OPML feed import and export are fully supported.
* **Desktop-Optimized UI:** While the mobile experience is streamlined for touch, the Desktop application takes full advantage of larger screens with adaptive split-screen layouts and custom floating toolbars.

## Technical Details
Tether is a modern Kotlin Multiplatform project utilizing the following stack:
* **UI Framework:** Compose Multiplatform (Jetpack Compose)
* **Architecture Design:** MVVM (Model-View-ViewModel)
* **Network & Data:** Ktor Client for network requests and SQLDelight (SQLite) for the local offline-first database cache
* **Dependency Management:** Koin
* **Content Extraction:** Readability4J and Jsoup

## License
Tether is licensed under the GPL-3.0 License. See the `LICENSE` file for more details.
