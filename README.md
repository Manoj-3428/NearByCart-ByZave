# NearByCart

NearByCart is an Android app built with Kotlin and Jetpack Compose that helps users find nearby stores using the Google Places API. It supports offline viewing of recent searches, light/dark themes, and a simple sign-in flow.

## Features

- Search for nearby stores by keyword
- Uses current location with a sensible fallback if GPS is unavailable
- Remote Config controls default radius, featured category, and banner message
- Online search respects the selected radius; if the API returns zero results, the UI shows “No stores in this radius”
- Cached results are shown only when the online request fails, not when online results are empty
- Recent searches with quick access chips
- Store list with images, distance, and rating
- Open directions in Google Maps
- Save stores and mark favorites
- Theming: light and dark modes with animated banner
- Clean Compose UI with subtle animations

## Tech Stack

- Language: Kotlin
- UI: Jetpack Compose (Material 3)
- Architecture: MVVM
- Networking: Retrofit, OkHttp
- Image Loading: Coil
- Data: Room (SQLite)
- Coroutines/Flow for async and state
- Firebase Remote Config

## Project Structure

- `app/src/main/java/com/example/nearbycart/ui` — Compose screens and UI components
- `viewmodel` — ViewModels for each screen
- `repository` — Data sources (network, cache, remote config)
- `network` — Retrofit API and client
- `data` — Room entities, DAOs, and database
- `service` — Location service
- `navigation` — App navigation
- `ui/theme` — Theming utilities

## Behavior Notes

- When the device is online, the app calls Places API with the current radius.
- If the API returns `OK`, results are displayed; if it returns `ZERO_RESULTS`, the list is empty and the UI shows the empty-state message.
- Cached results are used only if the online call fails (network error). This ensures shrinking the radius does not incorrectly display old results.

## Setup

1. Create a Google Cloud project and enable Places API.
2. Create an Android API key and restrict it to your app’s package and SHA-1.
3. Put the key in `app/src/main/AndroidManifest.xml` or wire it into `NetworkModule` as needed.
4. Add `google-services.json` to the `app` module if using Firebase features.
5. Build and run from Android Studio with a device or emulator that has Google Play services.

## Building

- Android Studio Giraffe or newer
- JDK 17
- Gradle wrapper included; run from the IDE or use `./gradlew assembleDebug`.

## Testing Tips

- Try searches with different radii to observe the empty-state message.
- Disable the network to verify cached fallback behavior.
- Toggle theme in the Home screen top bar.

## License

This project is for educational and demonstration purposes.
