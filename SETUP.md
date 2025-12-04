# Setup Instructions

## Google Cloud Console Configuration

### 1. Create Google Cloud Project

1. Go to [Google Cloud Console](https://console.cloud.google.com)
2. Click "Select a project" → "New Project"
3. Enter project name: "TV Photos Viewer"
4. Click "Create"

### 2. Enable Google Photos Library API

1. In the Cloud Console, go to "APIs & Services" → "Library"
2. Search for "Photos Library API"
3. Click on it and press "Enable"

### 3. Configure OAuth Consent Screen

1. Go to "APIs & Services" → "OAuth consent screen"
2. Select "External" user type
3. Fill in required fields:
   - App name: "TV Photos Viewer"
   - User support email: your email
   - Developer contact: your email
4. Click "Save and Continue"
5. Add scopes:
   - Click "Add or Remove Scopes"
   - Search for "Photos Library API"
   - Select: `https://www.googleapis.com/auth/photoslibrary.readonly`
   - Click "Update" then "Save and Continue"
6. Add test users (your Google account email)
7. Click "Save and Continue"

### 4. Create OAuth 2.0 Credentials

1. Go to "APIs & Services" → "Credentials"
2. Click "Create Credentials" → "OAuth client ID"
3. Select "Android" as application type
4. Fill in:
   - Name: "TV Photos Viewer Android"
   - Package name: `com.tvphotos.viewer`
   - SHA-1 certificate fingerprint (get from debug keystore):
     ```bash
     keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
     ```
     Copy the SHA-1 value
5. Click "Create"

### 5. Get SHA-1 Fingerprint

For **debug** builds:
```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

For **release** builds (create keystore first):
```bash
keytool -genkey -v -keystore release.keystore -alias release -keyalg RSA -keysize 2048 -validity 10000
keytool -list -v -keystore release.keystore -alias release
```

### 6. Privacy Policy (Required for Production)

Create a simple privacy policy and host it publicly. Example content:

```
Privacy Policy for TV Photos Viewer

This app accesses your Google Photos library to display your photos on Android TV.

Data Collection:
- We do not collect, store, or transmit any personal data
- Photos are cached locally on your device for offline access
- Authentication tokens are stored securely using Android's EncryptedSharedPreferences

Third-Party Services:
- Google Photos Library API (read-only access)
- Google Sign-In for authentication

Data Deletion:
- All cached data is deleted when you sign out
- Uninstalling the app removes all local data

Contact: your-email@example.com
```

Host this on:
- GitHub Pages
- Google Sites
- Your own website

Then update `AndroidManifest.xml` with the URL.

## Building the App

### Debug Build

1. Open project in Android Studio
2. Sync Gradle files
3. Create Android TV emulator:
   - Tools → Device Manager → Create Device
   - Select "TV" category
   - Choose "Android TV (1080p)" or similar
   - Select system image (API 31+)
4. Run app on emulator

### Release Build

1. Create signing keystore (if not exists):
   ```bash
   keytool -genkey -v -keystore release.keystore -alias release -keyalg RSA -keysize 2048 -validity 10000
   ```

2. Add to `app/build.gradle.kts`:
   ```kotlin
   android {
       signingConfigs {
           create("release") {
               storeFile = file("../release.keystore")
               storePassword = "your-password"
               keyAlias = "release"
               keyPassword = "your-password"
           }
       }
       buildTypes {
           release {
               signingConfig = signingConfigs.getByName("release")
               // ... existing config
           }
       }
   }
   ```

3. Build release APK:
   ```bash
   ./gradlew assembleRelease
   ```

## Testing

### On Emulator

1. Create Android TV emulator (API 31+)
2. Run app from Android Studio
3. Use keyboard for D-pad simulation:
   - Arrow keys: D-pad navigation
   - Enter: Select/Click
   - Escape: Back

### On Physical Android TV

1. Enable Developer Options on TV:
   - Settings → About → Build number (click 7 times)
2. Enable USB debugging:
   - Settings → Developer Options → USB debugging
3. Connect TV via USB or network ADB
4. Install app:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

## Troubleshooting

### "Sign-in failed" Error

**Cause**: OAuth credentials not configured correctly

**Solution**:
1. Verify package name is exactly `com.tvphotos.viewer`
2. Double-check SHA-1 fingerprint matches your keystore
3. Ensure Photos Library API is enabled
4. Add your Google account as test user in OAuth consent screen

### "API not enabled" Error

**Cause**: Google Photos Library API not enabled

**Solution**:
1. Go to Google Cloud Console
2. APIs & Services → Library
3. Search "Photos Library API"
4. Click "Enable"

### No Photos Showing

**Cause**: Multiple possible reasons

**Solution**:
1. Check internet connection
2. Verify Google account has photos in Google Photos
3. Check Logcat for errors:
   ```bash
   adb logcat | grep TVPhotos
   ```
4. Try manual sync (refresh button on home screen)

### App Not in TV Launcher

**Cause**: Manifest not configured for TV

**Solution**:
Verify `AndroidManifest.xml` has:
```xml
<uses-feature
    android:name="android.software.leanback"
    android:required="true" />

<intent-filter>
    <action android:name="android.intent.action.MAIN" />
    <category android:name="android.intent.category.LEANBACK_LAUNCHER" />
</intent-filter>
```

## Next Steps

1. Complete Google Cloud Console setup
2. Build and test on Android TV emulator
3. Test with your Google Photos account
4. Create privacy policy for production
5. Test on physical Android TV device
6. Submit to Google Play Store (optional)
