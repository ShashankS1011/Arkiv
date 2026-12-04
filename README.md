# Arkiv - Internet Archive Explorer 📚🎬🎵💾

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android SDK](https://img.shields.io/badge/Min%20SDK-24%20%7C%20Target%20SDK-37-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com/)
[![Build](https://img.shields.io/badge/Build-Passing-brightgreen.svg)]()

**Arkiv** is a production-grade, modern Android application built with Kotlin and Material 3 that allows users to search, explore, inspect, and download content from the [Internet Archive](https://archive.org/) (`archive.org`) as well as check website historical snapshots on the **Wayback Machine**.

---

## ✨ Features

* 🔍 **Advanced Archive Search**: Search millions of digitized books, historic films, live music recordings, and vintage software.
* 🏷️ **Dynamic Mediatype Filtering**: Filter search results seamlessly between **Texts**, **Movies**, **Audio**, **Software**, or **All**.
* 📜 **Infinite Pagination & Swipe-to-Refresh**: Smooth scrolling with automatic next-page loading and pull-to-refresh capabilities.
* 📄 **Item Metadata & File Explorer**: Inspect detailed item descriptions, view/download metrics, and explore all original/derived file formats in a interactive bottom sheet.
* 📥 **Native File Downloading**: Queue direct downloads directly into Android's system `DownloadManager` with notification progress bar updates.
* 🌐 **Wayback Machine Checker**: Verify historical web snapshot availability, timestamps, and open archived versions instantly in-browser.
* 📤 **One-Tap Share**: Share items and archive links via native Android Share Chooser (`Intent.ACTION_SEND`).
* 🛡️ **Play Store & R8 Ready**: Fully optimized with ProGuard keep rules and `@Keep` annotations to prevent R8 serialization issues in release builds.

---

## 🛠️ Tech Stack & Architecture

Built following Modern Android Development (MAD) best practices:

* **Language**: [Kotlin](https://kotlinlang.org/)
* **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern
* **Networking**: [Retrofit 2.11.0](https://square.github.io/retrofit/) + [OkHttp 4.12.0](https://square.github.io/okhttp/) with custom User-Agent interceptors
* **Serialization**: [Gson 2.11.0](https://github.com/google/gson) with custom array/object deserializers
* **Asynchronous / State**: Kotlin Coroutines & `StateFlow` collected safely via `repeatOnLifecycle`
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
│   │   │   ├── model/                            # Data classes (@Keep annotated)
│   │   │   │   ├── SearchModels.kt               # Advanced Search API models
│   │   │   │   ├── ItemMetadataModels.kt         # Metadata & File metadata models
│   │   │   │   ├── WaybackModels.kt              # Wayback Machine models
│   │   │   │   └── ItemViewsModels.kt            # Engagement/Views models
│   │   │   └── repository/
│   │   │       └── InternetArchiveRepository.kt  # Coroutine repository returning Result<T>
│   │   ├── ui/
│   │   │   ├── MainViewModel.kt                  # StateFlow VM with pagination & search
│   │   │   ├── ArchiveAdapter.kt                 # Search results RecyclerView Adapter
│   │   │   └── FilesAdapter.kt                   # File listing RecyclerView Adapter
│   │   └── MainActivity.kt                       # ViewBinding & Material 3 UI controller
│   ├── src/main/res/                             # Material 3 themes, vector icons, layouts
│   └── keepRules/rules.keep                      # ProGuard/R8 release keep rules
```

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

## 🌐 Internet Archive APIs Used

This app integrates official public endpoints provided by [Internet Archive](https://archive.org/):

| Endpoint | Method | Description |
| :--- | :--- | :--- |
| `https://archive.org/advancedsearch.php` | `GET` | Solr search engine querying title, creator, mediatype, year, downloads |
| `https://archive.org/metadata/{identifier}` | `GET` | Full JSON item metadata & file manifest |
| `https://archive.org/services/views/v1/archive/{identifier}` | `GET` | Access and download statistics |
| `https://archive.org/wayback/available` | `GET` | Wayback Machine snapshot availability lookup |
| `https://archive.org/download/{identifier}/{file}` | `GET` | Direct download endpoint |
| `https://archive.org/services/img/{identifier}` | `GET` | Item thumbnail images |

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
