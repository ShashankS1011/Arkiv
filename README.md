# Arkiv - Internet Archive Explorer 📚🎬🎵💾

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android SDK](https://img.shields.io/badge/Min%20SDK-24%20%7C%20Target%20SDK-37-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com/)
[![Build](https://img.shields.io/badge/Build-Passing-brightgreen.svg)]()

**Arkiv** is a production-grade, modern Android application built with Kotlin and Material 3 that allows users to search, explore, inspect, stream, and download content from the [Internet Archive](https://archive.org/) (`archive.org`) as well as check website historical snapshots on the **Wayback Machine**.

Created with ❤️ by **Shashank** ([@ShashankS1011](https://github.com/ShashankS1011)).

---

## ✨ Features

* 🔍 **Advanced Archive Search**: Search millions of digitized books, historic films, live music recordings, and vintage software.
* 🏷️ **Dynamic Mediatype Filtering & Presets**: Filter search results between **Texts**, **Movies**, **Audio**, **Software**, or explore quick curated topics (**NASA**, **Old Time Radio**, **Classic Films**, **MS-DOS Games**).
* 🔀 **Custom Sort Orders**: Sort results by Most Downloaded (`downloads desc`), Newest First (`date desc`), Oldest First (`date asc`), or Title (`title asc`).
* ❤️ **Favorites & Bookmarks System**: Save your favorite items locally to view anytime in the **Favorites** tab.
* 🎧 **In-App Audio Streaming**: Play and preview MP3/Audio files directly within the item detail bottom sheet.
* 📜 **Infinite Pagination & Swipe-to-Refresh**: Smooth scrolling with automatic next-page loading and pull-to-refresh capabilities.
* 📄 **Item Metadata & File Explorer**: Inspect detailed item descriptions, view/download metrics, file hashes, and explore all original/derived file formats.
* 📥 **Native File Downloading**: Queue direct downloads into Android's system `DownloadManager` with notification progress updates.
* 🌐 **Wayback Machine Checker**: Verify historical web snapshot availability, timestamps, and open archived versions instantly in-browser.
* 📡 **Live Network Monitor**: Offline warning banner alerting users when network connection drops.
* ℹ️ **Dedicated About & Developer Info**: Interactive modal detailing the developer profile, GitHub repository, and an educational background on the Internet Archive.
* 📤 **One-Tap Share**: Share items and archive links via native Android Share Chooser (`Intent.ACTION_SEND`).
* 🛡️ **Play Store & R8 Ready**: Fully optimized with ProGuard keep rules and `@Keep` annotations to prevent R8 serialization issues in release builds.

---

## 🛠️ Tech Stack & Architecture

Built following Modern Android Development (MAD) best practices:

* **Language**: [Kotlin](https://kotlinlang.org/)
* **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern + Local Persistence
* **Networking**: [Retrofit 2.11.0](https://square.github.io/retrofit/) + [OkHttp 4.12.0](https://square.github.io/okhttp/) with custom User-Agent interceptors
* **Serialization**: [Gson 2.11.0](https://github.com/google/gson) with custom array/object deserializers
* **Asynchronous / State**: Kotlin Coroutines & `StateFlow` collected safely via `repeatOnLifecycle`
* **Local Persistence**: `SharedPreferences` + Gson serialization (`FavoritesManager`, `SearchHistoryManager`)
* **Audio Engine**: Android `MediaPlayer` streaming engine
* **Network Status**: `ConnectivityManager` NetworkCallback Flow
* **Image Loading**: [Coil 2.7.0](https://coil-kt.github.io/coil/) with crossfade and mediatype-specific vector fallback drawables
* **UI Toolkit**: Material Design 3 (View Binding, ConstraintLayout, MaterialCardView, BottomSheetDialog, SwipeRefreshLayout)
* **Minimum SDK**: Android 7.0 (API 24)
* **Target SDK**: Android 15 / SDK 37

---

## 📂 Project Structure

```
Arkiv/
├── app/
│   ├── src/main/java/com/example/arkiv/
│   │   ├── data/
│   │   │   ├── api/
│   │   │   │   ├── InternetArchiveApiService.kt  # Retrofit API interface
│   │   │   │   └── RetrofitClient.kt             # OkHttp client & Singleton
│   │   │   ├── local/
│   │   │   │   ├── FavoritesManager.kt           # Bookmarks & Favorites storage
│   │   │   │   └── SearchHistoryManager.kt       # Recent search history manager
│   │   │   ├── model/                            # Data classes (@Keep annotated)
│   │   │   │   ├── SearchModels.kt               # Advanced Search API models
│   │   │   │   ├── ItemMetadataModels.kt         # Metadata & File metadata models
│   │   │   │   ├── WaybackModels.kt              # Wayback Machine models
│   │   │   │   └── ItemViewsModels.kt            # Engagement/Views models
│   │   │   └── repository/
│   │   │       └── InternetArchiveRepository.kt  # Coroutine repository returning Result<T>
│   │   ├── ui/
│   │   │   ├── MainViewModel.kt                  # StateFlow VM with pagination & sorting
│   │   │   ├── ArchiveAdapter.kt                 # Search results & favorites RecyclerView Adapter
│   │   │   └── FilesAdapter.kt                   # File listing & Audio streaming Adapter
│   │   ├── utils/
│   │   │   ├── AudioPlayerManager.kt             # Streaming audio engine
│   │   │   └── NetworkMonitor.kt                 # Live Connectivity Flow
│   │   └── MainActivity.kt                       # ViewBinding & Material 3 UI controller
│   ├── src/main/res/                             # Material 3 themes, vector icons, layouts
│   └── keepRules/rules.keep                      # ProGuard/R8 release keep rules
```

---

## 👨‍💻 About the Developer

Developed by **Shashank** ([@ShashankS1011](https://github.com/ShashankS1011)).

* **GitHub Repository**: [https://github.com/ShashankS1011/Arkiv](https://github.com/ShashankS1011/Arkiv)

---

## 🏛️ What is the Internet Archive?

The **Internet Archive** is a 501(c)(3) non-profit digital library founded in 1996 by Brewster Kahle with the mission to provide *"Universal Access to All Knowledge"*. It provides free public access to collections of digitized materials, including over 40 million books and texts, 11 million movies, 14 million audio recordings, and over 860 billion web pages via the **Wayback Machine**.

---

## 🚀 Getting Started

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

## 📜 License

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
