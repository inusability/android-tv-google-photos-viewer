# TV Photos Viewer - Android TV App

A production-ready Android TV application for browsing and viewing Google Photos on TV screens with D-pad navigation.

## Features

- **Google Sign-In**: Secure authentication with Google account
- **Photo Browsing**: Browse your Google Photos library with TV-optimized UI
- **Album Support**: View photos organized by albums
- **Full-Screen Viewer**: View photos in full resolution with navigation controls
- **Offline Caching**: Room database for offline access and faster loading
- **Background Sync**: Automatic synchronization with Google Photos
- **TV-Optimized**: D-pad navigation, focus handling, and large UI elements

## Architecture

- **MVVM**: Model-View-ViewModel architecture pattern
- **Jetpack Compose for TV**: Modern declarative UI framework
- **Hilt**: Dependency injection
- **Room**: Local database for caching
- **Coroutines & Flow**: Asynchronous programming
- **WorkManager**: Background synchronization

## Prerequisites

Before running this app, you need to:

1. **Google Cloud Console Setup**:
   - Create a project at [Google Cloud Console](https://console.cloud.google.com)
   - Enable the **Google Photos Library API**
   - Create OAuth 2.0 credentials (Android client)
   - Add your app's SHA-1 fingerprint:
     ```bash
     keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
     ```
   - Download `google-services.json` (if using Firebase) or configure OAuth client ID

2. **Update Configuration**:
   - The app uses Google Sign-In which requires proper OAuth configuration
   - Ensure your package name matches: `com.tvphotos.viewer`

## Building the App

1. **Clone or open the project** in Android Studio

2. **Sync Gradle** dependencies:
   ```bash
   ./gradlew build
   ```

3. **Run on Android TV Emulator**:
   - Create an Android TV emulator (API 31+ recommended)
   - Run the app from Android Studio

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/tvphotos/viewer/
│   │   │   ├── data/
│   │   │   │   ├── local/          # Room database, DAOs, entities
│   │   │   │   ├── remote/         # Google Photos API service
│   │   │   │   └── repository/     # Repository pattern implementation
│   │   │   ├── domain/
│   │   │   │   └── model/          # Domain models (Photo, Album, AuthState)
│   │   │   ├── ui/
│   │   │   │   ├── components/     # Reusable UI components
│   │   │   │   ├── login/          # Login screen
│   │   │   │   ├── home/           # Home screen with photo rows
│   │   │   │   ├── album/          # Album detail screen
│   │   │   │   ├── viewer/         # Full-screen photo viewer
│   │   │   │   └── navigation/     # Navigation setup
│   │   │   ├── di/                 # Hilt dependency injection
│   │   │   ├── worker/             # Background sync worker
│   │   │   ├── util/               # Utilities and constants
│   │   │   ├── MainActivity.kt
│   │   │   └── PhotosApp.kt
│   │   └── res/                    # Resources (strings, colors, themes)
│   ├── test/                       # Unit tests
│   └── androidTest/                # Instrumented tests
└── build.gradle.kts
```

## Key Technologies

- **Kotlin**: 1.9.20
- **Compose for TV**: 1.0.0-alpha10
- **Hilt**: 2.48
- **Room**: 2.6.1
- **Coil**: 2.5.0 (image loading)
- **Google Photos Library API**: v1
- **WorkManager**: 2.9.0

## Testing

### Unit Tests
```bash
./gradlew test
```

### Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## Privacy & Security

- **Encrypted Storage**: Uses `EncryptedSharedPreferences` for token storage
- **Read-Only Access**: Only requests `photoslibrary.readonly` scope
- **HTTPS Only**: All API calls use HTTPS
- **No Data Collection**: App doesn't collect or transmit user data beyond Google Photos API

## TV-Specific Features

- **D-Pad Navigation**: Full support for remote control navigation
- **Focus Handling**: Visual feedback for focused elements
- **Large UI Elements**: Optimized for 10-foot viewing distance
- **Leanback Launcher**: Appears in Android TV launcher
- **No Touch Required**: Fully functional without touchscreen

## Troubleshooting

### Sign-In Fails
- Verify OAuth client ID is configured correctly
- Check SHA-1 fingerprint matches your debug/release keystore
- Ensure Google Photos Library API is enabled

### No Photos Loading
- Check internet connection
- Verify Google account has photos in Google Photos
- Check Logcat for API errors

### App Not Appearing on TV
- Verify `android.software.leanback` is set to required in manifest
- Check that app is installed on TV device, not phone

## Future Enhancements

- Slideshow mode
- Video playback support
- Search functionality
- Favorites/collections
- Chromecast support
- Voice search integration

## License

This is a sample/educational project. Ensure compliance with Google's API Terms of Service when using Google Photos Library API.

## Support

For issues related to:
- **Google Photos API**: [Google Photos Library API Documentation](https://developers.google.com/photos)
- **Android TV Development**: [Android TV Developer Guide](https://developer.android.com/tv)
- **Jetpack Compose for TV**: [Compose for TV Documentation](https://developer.android.com/jetpack/androidx/releases/tv)
