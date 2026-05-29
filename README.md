# Neon Sounds - Premium Android Media Player App

Neon Sounds is a premium-looking, fully functional Android Media Player application built using **Kotlin**, **Jetpack Compose (Material 3)**, and **Clean Architecture** patterns. It features beautiful cosmic neon themes, custom canvas equalizer animations, and robust background playback.

---

## 📸 Screenshots & UI Design

The app includes:
* **Splash Screen**: Scaling and bouncing logo animations.
* **Home Dashboard**: Custom visual cards, recently played horizontally scrolling carousels, and category selectors.
* **All Songs List**: Search functionality, lazy column animations, and playing equalizer states.
* **Now Playing Overlay**: Glassmorphic blur background, rotating record art, elapsed/remaining time slider, and full playback controls (Shuffle, Repeat, Skip Next/Prev, Play/Pause).
* **Favorites Feed**: Room DB-backed bookmarking.
* **Settings Panel**: Persistent DataStore preferences (e.g. toggle Dark/Light mode).

---

## 🛠️ Architecture & Tech Stack

The application follows the **MVVM + Clean Architecture** guidelines to separate UI, domain logic, and data layers:

* **Language**: Kotlin
* **UI**: Jetpack Compose (Material 3)
* **Audio Engine**: Android Media3 (ExoPlayer + MediaSession) - for gapless, background audio playback and notification panel controls.
* **Dependency Injection**: Dagger Hilt
* **Database**: Room Database (for Favorites and Recent History storage).
* **Preferences**: Jetpack DataStore (for theme and playback preferences).
* **Image Loading**: Coil (Compose)
* **Concurrency**: Coroutines & Flows
* **Minimum SDK**: 24 (Android 7.0)
* **Target SDK**: 36 (Android 16)

---

## 📂 Folder Structure

```
com.example.mediaplayerapp/
├── data/
│   ├── local/
│   │   ├── db/                 # Room Database & DAOs
│   │   ├── preferences/        # DataStore Preference manager
│   │   └── contentresolver/    # MediaStore Scanner (local scanner & online fallbacks)
│   └── repository/             # Data repository implementation
├── domain/
│   ├── model/                  # Domain Song model
│   └── repository/             # Repository interfaces
├── di/
│   └── AppModule.kt            # Dagger Hilt Module
├── service/
│   └── MusicService.kt         # Media3 Session background playback service
└── ui/
    ├── theme/                  # Neon HSL palette, Typography, and System Bars config
    ├── navigation/             # Navigation Graph routes (Splash, Home, Player)
    ├── components/             # Reusable UI widgets (EqualizerView, MiniPlayer, Shimmer)
    └── screens/                # Tabs (Dashboard, Songs, Favorites, Settings) and Screens
```

---

## 🚀 Setup & Installation

### Prerequisites
* Android Studio (Koala or newer recommended).
* Java Development Kit (JDK) 17.

### Running with Command Line
1. Clone or download the repository.
2. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
3. Install on a connected emulator or device:
   ```bash
   ./gradlew installDebug
   ```
4. Start the application:
   ```bash
   adb shell am start -n com.example.mediaplayerapp/.MainActivity
   ```
