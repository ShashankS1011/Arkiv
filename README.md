# Arkiv - Internet Archive Explorer

[![Download Latest Release](https://img.shields.io/github/v/release/ShashankS1011/Arkiv?style=for-the-badge&logo=github&color=006B76&label=Latest%20Release)](https://github.com/ShashankS1011/Arkiv/releases/latest)
[![Download APK](https://img.shields.io/badge/Download_APK-v1.1.0-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ShashankS1011/Arkiv/releases/latest/download/app-debug.apk)

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0%2B-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Platform](https://img.shields.io/badge/Platform-Android_7.0%2B_(API_24--37)-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com/)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM_--_Repository-006B76.svg?logo=android&logoColor=white)](https://developer.android.com/topic/architecture)
[![CI Build](https://github.com/ShashankS1011/Arkiv/actions/workflows/android-ci.yml/badge.svg)](https://github.com/ShashankS1011/Arkiv/actions/workflows/android-ci.yml)

---

## 📥 Download & Releases

Get the latest version of Arkiv for Android:

[<img src="https://img.shields.io/badge/Download_Latest_APK-v1.1.0-3DDC84?style=for-the-badge&logo=android&logoColor=white" height="42"/>](https://github.com/ShashankS1011/Arkiv/releases/latest/download/app-debug.apk)

* **Direct Download**: [Download Arkiv v1.1.0 APK](https://github.com/ShashankS1011/Arkiv/releases/latest/download/app-debug.apk)
* **All Releases**: [Browse Release History](https://github.com/ShashankS1011/Arkiv/releases)

---

**Arkiv** is a production-grade, open-source Android application built with Kotlin and Material Design 3. It serves as an intuitive portal to search, explore, inspect, stream, and download millions of free digitized items from the [Internet Archive](https://archive.org/) (`archive.org`), as well as audit web history via the **Wayback Machine**.

Created and maintained by **Shashank** ([@ShashankS1011](https://github.com/ShashankS1011)).

---

## Features

* **Advanced Archive Search Engine**: Perform Solr-powered queries across 40+ million books, historic motion pictures, live concert recordings, classic radio broadcasts, and vintage software programs.
* **Dynamic Mediatype Filtering & Curated Topics**: Filter search results instantly between **Texts**, **Movies**, **Audio**, **Software**, or explore quick curated preset topics (**NASA Space Flight**, **Old Time Radio**, **Prelinger Classic Films**, **MS-DOS Games**).
* **Multi-Criteria Sorting**: Order search results by **Most Downloaded** (`downloads desc`), **Newest First** (`date desc`), **Oldest First** (`date asc`), or **Title A-Z** (`title asc`).
* **Offline Favorites & Bookmarks**: Bookmark favorite items with one tap and access them anytime in the dedicated **Favorites** tab.
* **In-App Streaming Audio Player**: Stream and preview MP3, OGG, and FLAC audio files directly inside the item detail bottom sheet with play/pause and position controls.
* **In-Sheet File Format Filtering**: Search and filter among hundreds of item files by format type (**PDF**, **Audio**, **Video**) or file extension.
* **Infinite Scroll & Pull-to-Refresh**: Seamless infinite pagination with automatic next-page fetching and swipe-to-refresh query re-execution.
* **Item Metadata Explorer**: Inspect complete uploader information, public release dates, licenses, total item download sizes, and individual file hashes (MD5, CRC32, SHA1).
* **Native Android Download Manager**: Queue direct downloads into Android's system `DownloadManager` with notification progress updates and meter-aware download settings.
* **Wayback Machine Snapshot Auditor**: Verify historical web snapshot availability, HTTP status codes, timestamps, and open archived versions instantly in-browser.
* **Wayback Quick Domains**: Pre-configured quick-check chips for historical domain auditing (`google.com`, `wikipedia.org`, `apple.com`, `geocities.com`).
* **Live Network Connectivity Monitor**: Automatic network status monitoring alerting users with a top warning banner when internet connection drops.
* **Interactive About & Developer Portal**: Detailed modal featuring developer profile, GitHub repository links, educational Internet Archive background, and Apache 2.0 license disclosures.
* **One-Tap Share & Clipboard Chooser**: Copy direct item links, file download URLs, or share archive content via native Android Share Chooser (`Intent.ACTION_SEND`).
* **Play Store & R8 Release Protection**: Fully optimized with ProGuard keep rules and `@Keep` annotations to prevent R8 serialization issues in release builds.

---

## Tech Stack & Architecture

Arkiv strictly adheres to Modern Android Development (MAD) architecture guidelines:

* **Language**: [Kotlin 2.0+](https://kotlinlang.org/)
* **Design System**: Material Design 3 (Dynamic Light/Dark Themes, MaterialCardView, BottomSheetDialog, SwipeRefreshLayout)
* **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern + Clean Data Layer
* **Networking**: [Retrofit 3.0.0](https://square.github.io/retrofit/) + [OkHttp 5.5.1](https://square.github.io/okhttp/) with Gzip compression and custom User-Agent interceptors
* **Serialization**: [Gson 2.15.0](https://github.com/google/gson) with custom JsonElement type adapters
* **Asynchronous / State Flow**: Kotlin Coroutines & `StateFlow` collected safely via `repeatOnLifecycle`
* **Caching Layer**: OkHttp 10MB HTTP disk cache & Coil 50MB image disk cache
* **Image Engine**: [Coil 2.7.0](https://coil-kt.github.io/coil/) with native SVG vector decoder support
* **Local Persistence**: `SharedPreferences` + Gson serialization (`FavoritesManager`, `SearchHistoryManager`, `WaybackHistoryManager`)
* **Minimum SDK**: Android 7.0 (API 24)
* **Target SDK**: Android 15 (SDK 37)

---

## Project Structure

```
Arkiv/
├── .github/
│   ├── SECURITY.md                             # Security vulnerability disclosure policy
│   ├── dependabot.yml                          # Weekly Dependabot configuration
│   └── workflows/
│       ├── android-ci.yml                      # GitHub Actions build & unit test workflow
│       └── codeql.yml                          # CodeQL automated security analysis workflow
├── app/
│   ├── src/main/java/com/example/arkiv/
│   │   ├── ArkivApp.kt                         # Application class with Coil & OkHttp cache setup
│   │   ├── data/
│   │   │   ├── api/
│   │   │   │   ├── InternetArchiveApiService.kt# Retrofit endpoint declarations
│   │   │   │   └── RetrofitClient.kt           # OkHttp Client & Retrofit Singleton
│   │   │   ├── local/
│   │   │   │   ├── FavoritesManager.kt         # Local bookmarks storage
│   │   │   │   ├── SearchHistoryManager.kt     # Recent search history manager
│   │   │   │   └── WaybackHistoryManager.kt    # Recent Wayback domains manager
│   │   │   ├── model/                          # Data classes (@Keep annotated)
│   │   │   │   ├── SearchModels.kt             # Search API response models
│   │   │   │   ├── ItemMetadataModels.kt       # Metadata & File metadata models
│   │   │   │   ├── WaybackModels.kt            # Wayback Machine models
│   │   │   │   └── ItemViewsModels.kt          # Engagement/Views models
│   │   │   └── repository/
│   │   │       └── InternetArchiveRepository.kt# Coroutine repository returning Result<T>
│   │   ├── ui/
│   │   │   ├── MainViewModel.kt                # StateFlow VM with pagination & sorting
│   │   │   ├── ArchiveAdapter.kt               # Search results & favorites Adapter
│   │   │   └── FilesAdapter.kt                 # File listing & Audio streaming Adapter
│   │   ├── utils/
│   │   │   ├── AudioPlayerManager.kt           # Streaming audio engine
│   │   │   └── NetworkMonitor.kt               # Live Connectivity Flow
│   │   └── MainActivity.kt                     # ViewBinding & Material 3 UI controller
│   ├── src/main/res/                           # Material 3 themes, vector icons, layouts
│   └── keepRules/rules.keep                    # ProGuard/R8 release keep rules
```

---

## About the Developer

Developed and maintained by **Shashank** ([@ShashankS1011](https://github.com/ShashankS1011)).

* **GitHub Profile**: [github.com/ShashankS1011](https://github.com/ShashankS1011)
* **GitHub Repository**: [github.com/ShashankS1011/Arkiv](https://github.com/ShashankS1011/Arkiv)
* **Issue Tracker**: [github.com/ShashankS1011/Arkiv/issues](https://github.com/ShashankS1011/Arkiv/issues)

---

## What is the Internet Archive?

The **Internet Archive** is a 501(c)(3) non-profit digital library founded in 1996 by Brewster Kahle with the mission to provide *"Universal Access to All Knowledge"*. It provides free public access to collections of digitized materials, including:

* 📚 **40+ Million** Books and Texts
* 🎬 **11+ Million** Movies, Videos, and Films
* 🎵 **14+ Million** Audio Recordings and Live Concerts
* 🎮 **1+ Million** Software Programs and Retro Games
* 🌐 **860+ Billion** Web Pages preserved on the **Wayback Machine**

---

## Getting Started

### Prerequisites
* **Android Studio**: Ladybug / 2024.2+ or Android Studio Meerkat/2026+
* **JDK**: 11 or higher
* **Gradle**: 9.5+

### Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/ShashankS1011/Arkiv.git
   cd Arkiv
   ```
2. Open the project in **Android Studio**.
3. Sync Gradle and build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
4. Run Unit Tests:
   ```bash
   ./gradlew test
   ```

---

## License

```text
Copyright 2025 Shashank (ShashankS1011)

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, embodiment or distributed
on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and limitations under the License.
```
