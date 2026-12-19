# Quick Expense (مصاريفي السريعة)

Offline-first Android expense tracker with a native Java shell and a lightweight WebView UI. Expenses stay on the device: the app makes no network requests and uses no third-party libraries.

## Overview

**Quick Expense** is a privacy-first personal finance app for logging daily spending in a few taps. The Android host is written in native **Java 17**. The interface is a compact **WebView** built with **HTML, CSS, and JavaScript**.

The project has **zero external dependencies** and **zero network requests**. All data is stored locally, which keeps the app GDPR-friendly and usable without an account, a backend, or an internet connection.

## Key Features

- **Quick entry** with a number pad and one-tap categories (food, transport, shopping, bills, health, other)
- **Daily and monthly totals** on the home screen, including remaining monthly budget
- **Monthly budget** and a category breakdown chart in expense history
- **Reminders** so you can check whether today's expenses have been logged
- **Monthly reports** with export to **CSV** and **native Android printing** (including PDF)
- **Multilingual UI**: Dutch, English, and Arabic with **full RTL support**
- **Currency selection** (SAR, USD, EUR)
- **Automatic dark mode** that follows the system color scheme

## Architecture

`MainActivity.java` is a native Android activity that hosts a `WebView` and loads `assets/index.html`. JavaScript talks to Android through a bridge named `Android`:

| Bridge method | Android API | Purpose |
| --- | --- | --- |
| `Android.saveCsv(name, text)` | Storage Access Framework (`ACTION_CREATE_DOCUMENT`) | Save CSV exports through the system file picker |
| `Android.print()` | `PrintManager` | Print the monthly report or save it as PDF |

Build configuration:

- Android Gradle Plugin **8.5.2**
- `compileSdk` / `targetSdk` **34**
- `minSdk` **24**
- Java source/target **17**

Expense records, language, currency, budget, and reminder settings are persisted in WebView `localStorage`. The native layer only handles CSV saving, printing, and back-navigation between screens.

## Project Structure

```
.
├── .github/workflows/build.yml    # GitHub Actions debug APK build
├── LICENSE
├── README.md
└── quick-expense-android/
    ├── build.gradle               # AGP 8.5.2
    ├── settings.gradle
    ├── gradlew
    └── app/
        ├── build.gradle           # compileSdk 34, minSdk 24, Java 17
        └── src/main/
            ├── AndroidManifest.xml
            ├── assets/index.html  # UI, localization, local storage
            └── java/com/example/quickexpense/MainActivity.java
```

## Building

Requirements: JDK 17 and the Android SDK (API 34).

From the Android project directory:

```bash
cd quick-expense-android
gradle assembleDebug
```

The debug APK is written to:

```
quick-expense-android/app/build/outputs/apk/debug/app-debug.apk
```

You can also open `quick-expense-android/` in Android Studio and run the `app` module on a device or emulator (Android 7.0 / API 24 or newer).

### GitHub Actions

The workflow in [`.github/workflows/build.yml`](.github/workflows/build.yml) builds the debug APK on every push and on manual dispatch. It sets up Temurin JDK 17 and Gradle 8.7, runs `gradle assembleDebug` in `quick-expense-android/`, and uploads `quick-expense-apk` as a workflow artifact.

## Privacy & Security

- **100% offline**: the UI is loaded from local assets; the app does not call remote APIs
- **Only the `VIBRATE` permission** is declared, used for a short haptic confirmation after saving an expense
- **No cloud tracking**, analytics, ads, or account system
- CSV files are written only after the user picks a destination in the system file picker
- Printing uses the platform print dialog

## License

This project is licensed under the [MIT License](LICENSE). Copyright (c) 2026 Aseel Hussein.
