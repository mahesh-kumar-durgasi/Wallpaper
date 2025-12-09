# 🎨 AutoWallpaperMe

A lightweight, privacy-focused Android app that automatically changes your wallpaper at selected intervals.

> **Status**: ✅ Complete & Ready to Build | **Version**: 1.0 | **Min SDK**: 31 (Android 12)

---

## 🚀 Quick Start

**New here?** Start with **[QUICKSTART.md](QUICKSTART.md)** for a 5-minute setup guide!

**Need help?** Check **[INDEX.md](INDEX.md)** for complete documentation navigation.

---

## Features

- 🔄 **Automatic Wallpaper Changes**: Set intervals of 15, 30, 45, or 60 minutes
- 📁 **Folder Selection**: Choose any folder with images using Storage Access Framework (SAF)
- 🔒 **Privacy First**: No internet permission, no data collection, works completely offline
- 🔋 **Battery Efficient**: Uses WorkManager with battery-friendly constraints
- 📱 **Modern UI**: Built with Jetpack Compose and Material 3
- 🎯 **Supports Android 12-14**: Optimized for modern Android versions

## Technical Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Background Work**: WorkManager (PeriodicWorkRequest)
- **Storage**: DataStore (Preferences)
- **File Access**: Storage Access Framework (SAF)
- **Wallpaper**: WallpaperManager API

## Architecture

```
com.autowallpaperme/
├── data/
│   ├── AppPreferences.kt      # DataStore for settings
│   └── ImageRepository.kt     # SAF image access
├── worker/
│   ├── WallpaperWorker.kt     # Background wallpaper changer
│   └── WorkManagerHelper.kt   # WorkManager scheduling
├── ui/
│   ├── HomeScreen.kt          # Main UI
│   └── theme/                 # Material 3 theme
├── utils/
│   └── UriUtils.kt            # URI permission handling
└── MainActivity.kt
```

## How It Works

1. **Folder Selection**: User selects a folder containing images via SAF
2. **Persistent Permissions**: App requests and stores persistent URI permissions
3. **Image Discovery**: Scans folder for supported image formats (JPEG, PNG, WebP, HEIC)
4. **Scheduling**: WorkManager schedules periodic tasks based on selected interval
5. **Wallpaper Change**: Worker reads next image and applies it using WallpaperManager
6. **Index Tracking**: Current image index stored in DataStore, wraps around at end

## Permissions

- `SET_WALLPAPER`: Required to change device wallpaper
- `READ_EXTERNAL_STORAGE`: For Android 12 and below
- `READ_MEDIA_IMAGES`: For Android 13+
- `WAKE_LOCK`: For WorkManager background execution
- `FOREGROUND_SERVICE`: For WorkManager on Android 14+

**Note**: No `INTERNET` permission - app works completely offline!

## Building

```bash
./gradlew assembleDebug
```

## Requirements

- Android Studio Hedgehog or later
- Minimum SDK: 31 (Android 12)
- Target SDK: 34 (Android 14)
- Kotlin 1.9.22
- Gradle 8.2

## Battery Optimization

- Uses `PeriodicWorkRequest` with minimum 15-minute intervals (Android limitation)
- Includes battery-not-low constraint
- Flex interval for optimal scheduling
- No foreground services or wake locks held continuously

## Privacy

- ✅ No internet connection
- ✅ No analytics or tracking
- ✅ No data collection
- ✅ All processing happens locally
- ✅ Open source and transparent

## License

MIT License - Feel free to use and modify!
