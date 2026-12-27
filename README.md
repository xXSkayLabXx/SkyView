# SkyView — Android Weather App

Technical assessment for the **Senior Android Engineer (Kotlin)** position at Bold. SkyView lets users search for cities in real time and view a 3-day weather forecast with full portrait and landscape support.

## Features

- **Animated Splash Screen:** Smooth launch transition (`LaunchScreens.kt` + `LaunchViewModel.kt`) that works offline and removes itself from the back stack (`popUpTo` inclusive) so pressing Back never reopens it.
- **Real-Time City Search:** Queries WeatherAPI `search.json` as the user types (minimum 2 characters) using `debounce(300ms)`, `distinctUntilChanged`, and `flatMapLatest` in `SearchViewModel.kt`, guarded by an attempt sequence ID (`currentId`) to prevent stale results or race conditions.
- **Current Conditions:** The “Ahora” section shows the current temperature in Celsius (`current.temp_c`), Spanish condition text, and a Coil icon. The same `forecast.json` request returns the three daily averages (`avgtemp_c`). If `current` is unavailable, the app shows a Spanish notice and keeps the three-day forecast visible.
- **3-Day Weather Forecast:** Displays today and the next 2 days anchored to the selected city's local date (`location.localtime`), showing condition icons loaded with Coil (`ConditionIcon.kt`, with HTTPS normalization and an independent HTTP client), Spanish condition text (`lang=es`), and daily average temperature in Celsius (`avgtemp_c`).
- **Location Identity & Back Preservation:** Passes the optional WeatherAPI location ID (`id:<search ID>`) via type-safe Navigation Compose routes to distinguish homonymous cities while preserving search query and results when navigating back.
- **Adaptive Layout & Themes:** Responsive portrait and landscape layouts (two-column design in landscape) with light and dark Material 3 palettes (`Color.kt`, `Theme.kt`, `Type.kt`), edge-to-edge `WindowInsets`, and accessible touch targets (`48.dp`).
- **Resilient Error Handling:** Central `SafeRequest.kt` wrapper returning a sealed domain `Result` type that maps offline, timeout, HTTP, configuration, and decoding failures to Spanish messages rendered via `NetworkErrorCard.kt` with a retry action.

## Architecture & Project Structure

The app follows **Clean Architecture** (`data`, `domain`, `presentation`, `di`) combined with **MVVM**, unidirectional data flow (`StateFlow` + `collectAsStateWithLifecycle()`), and **Hilt** dependency injection.

```text
app/src/main/java/com/example/skyview/
├── MainActivity.kt
├── SkyViewApplication.kt
├── di/
│   ├── ForecastModule.kt
│   ├── LocationModule.kt
│   └── NetworkModule.kt
├── domain/
│   ├── DailyForecast.kt
│   ├── ForecastRepository.kt
│   ├── GetForecastUseCase.kt
│   ├── Location.kt
│   ├── LocationRepository.kt
│   ├── Result.kt
│   ├── SearchLocationsUseCase.kt
│   └── WeatherForecast.kt
├── data/
│   ├── ForecastMapper.kt
│   ├── WeatherForecastRepository.kt
│   ├── WeatherLocationRepository.kt
│   └── network/
│       ├── ForecastService.kt
│       ├── LocationService.kt
│       ├── SafeRequest.kt
│       └── WeatherKeyInterceptor.kt
└── presentation/
    ├── components/
    │   ├── NetworkErrorCard.kt
    │   └── WeatherMark.kt
    ├── forecast/
    │   ├── ConditionIcon.kt
    │   ├── ForecastScreen.kt
    │   └── ForecastViewModel.kt
    ├── launch/
    │   ├── LaunchScreens.kt
    │   ├── LaunchViewModel.kt
    │   └── SkyViewApp.kt
    ├── search/
    │   ├── CityIllustration.kt
    │   ├── SearchScreen.kt
    │   └── SearchViewModel.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose (type-safe routes)
- **Dependency Injection:** Hilt
- **Networking & Serialization:** Retrofit, OkHttp, Kotlinx Serialization, Coroutines & Flow
- **Images:** Coil (using an independent client so the WeatherAPI key is never sent to image hosts)
- **Testing:** JUnit, MockK, Turbine, and Compose UI tests (`connectedDebugAndroidTest`)
- **Min SDK:** 26

## Setup & Build Instructions

Install **Android SDK 37** and **JDK 25**. The Gradle daemon uses Java 25 as specified in `gradle/gradle-daemon-jvm.properties`.

1. Clone the repository.
2. Add your WeatherAPI key to `local.properties` in the project root (ignored by Git):
   ```properties
   WEATHER_API_KEY=your_api_key_here
   ```
3. Sync Gradle and run the build/verification commands:
   ```bash
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
   ./gradlew connectedDebugAndroidTest # Requires a connected device or emulator
   ```

> **Note:** At runtime, the key is read exclusively from `BuildConfig.WEATHER_API_KEY` and injected by `WeatherKeyInterceptor.kt`.

## Testing Summary

The suite includes **42 tests** in total.

- **31 unit tests:** Covering `SafeRequest`, repository mappers, use cases, `SearchViewModel` (debounce timing, deduplication, cancellation, retry), `ForecastViewModel`, and `LaunchViewModel` using JUnit, MockK, and Turbine.
- **11 instrumented tests:** Compose UI tests covering offline launch, Back navigation, search states, current conditions and forecast rendering, missing current data, error retry, rotation persistence, large font scaling, and accessibility.

## AI & Spec-Driven Development Disclosure

As requested in the assessment guidelines, this project used AI tools following a **Spec-Driven Development (SDD)** workflow:

- **OpenSpec** was used to propose, validate, and archive incremental changes (`core-networking-and-splash`, `location-search`, `weather-forecast-detail`, `current-weather`). The full `openspec/` directory and `AGENTS.md` are included in this repository for traceability.
- **Codex** was used to generate the specification artifacts, implement the Kotlin/Compose code incrementally, and write automated unit and UI tests.
- **Architecture decisions, specification reviews, UI bug fixes (such as preventing loading/error overlap during fast offline retries), and real-device validation** were led and verified by the developer.

## Screenshots

| Portrait | Landscape |
| --- | --- |
| <img src="screenshots/portrait 0.png" alt="City search prompt in portrait" width="280"/> | <img src="screenshots/landscape 0.png" alt="City search prompt in landscape" width="520"/> |
| <img src="screenshots/portrait 1.png" alt="City search results for “bo” in portrait" width="280"/> | <img src="screenshots/landscape 1.png" alt="City search results for Pereira in landscape" width="520"/> |
| <img src="screenshots/portrait 2.png" alt="Cartago current conditions and three-day forecast in portrait" width="280"/> | <img src="screenshots/landscape 2.png" alt="Cartago current conditions and three-day forecast in landscape" width="520"/> |
