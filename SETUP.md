# Build & Setup Guide for NutriSnap

This guide explains how to configure, build, test, and run the NutriSnap Android application.

---

## 1. Prerequisites

- **Android Studio**: Android Studio Ladybug (2024.2.1+) or newer.
- **Java Development Kit**: JDK 17 or JDK 21.
- **Android SDK**:
  - `compileSdk`: 35 (Android 15)
  - `minSdk`: 26 (Android 8.0 Oreo)
  - `targetSdk`: 35
- **Gradle Version**: 8.11.1 (configured in `gradle/wrapper/gradle-wrapper.properties`).

---

## 2. Opening the Project in Android Studio

1. Launch Android Studio.
2. Select **Open** and navigate to `/Users/astitva/Desktop/android app`.
3. Allow Android Studio to sync Gradle dependencies.
4. If prompted to select a JDK for Gradle, choose JDK 17 or JDK 21 in **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK**.

---

## 3. Configuring API Keys

NutriSnap works out of the box with offline verified Indian Food Composition Tables (IFCT 2017).

For online search fallback via USDA FoodData Central:
1. The app includes the default `"DEMO_KEY"`.
2. For personal higher-quota keys (up to 1,000 requests/hour), register at [fdc.nal.usda.gov](https://fdc.nal.usda.gov/api-key-signup.html).
3. Enter your personal key directly in the app under **Settings > USDA FoodData Central API Key**.

---

## 4. Running Unit Tests

Execute the unit test suite covering nutrition scaling, Mifflin-St Jeor calculations, ICMR-NIN 2020 RDA targets, allergy exclusions, and recommendation engines:

```bash
./gradlew testDebugUnitTest
```

---

## 5. Building & Running the App

### Debug Build:
```bash
./gradlew assembleDebug
```
The output APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

### Run on Connected Device or Emulator:
```bash
./gradlew installDebug
```
Or click the green **Run** button in Android Studio.
