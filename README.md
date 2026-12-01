# TMDealer Android 2.0

New native Android application for the TMDealer platform.

## Scope
- Buyer / ordinary User experience.
- Approved Retail Seller profile experience.
- Manufacturer and Dealer dashboards remain web-only.
- Product authenticity checks, buyer purchase confirmation, Retail Seller sale registration, account and history workflows.
- Russian, English and Turkmen localization.

## Technology
- Kotlin, Jetpack Compose and Material 3
- Retrofit / OkHttp
- CameraX and ML Kit QR scanning
- Android Keystore-backed encrypted token storage

## Backend
Production API base URL: `https://tmdealer.nstruebel.com/api/v1/`

The app consumes the existing TMDealer API. It does not modify the server or database.

## Build
Open in Android Studio (JDK 17, Android SDK 35), sync Gradle, then run the `app` configuration.
GitHub Actions builds a debug APK on pushes and pull requests.
