## 1. Build and injection

- [x] 1.1 Add compatible Hilt, KSP, Retrofit, OkHttp, Kotlinx Serialization, Navigation Compose, lifecycle and test dependencies through the version catalog. Verify with ./gradlew :app:compileDebugKotlin.
- [x] 1.2 Generate BuildConfig.WEATHER_API_KEY from ignored local.properties and document setup. Verify builds with missing and dummy credentials without printing values.
- [x] 1.3 Register the Hilt application, activity entry point and Internet permission. Verify the merged manifest and generated injection graph.

## 2. Network boundary

- [x] 2.1 Define sealed domain Result and failure types and a data-layer suspend wrapper. Use JUnit to verify success, HTTP codes, offline, timeout, decoding, unexpected errors and cancellation.
- [x] 2.2 Provide singleton Retrofit, Json and OkHttp through Hilt for https://api.weatherapi.com/v1/. Use synthetic responses and a fake key to verify decoding, unknown fields, single-key injection, blank-key rejection, redirect isolation and sanitized diagnostics.
- [x] 2.3 Add Spanish strings.xml failure mappings and a reusable presentation error component. Verify a Compose test displays the mapped message and triggers one retry per tap.

## 3. Launch experience

- [x] 3.1 Move the theme to presentation and define light and dark palettes, typography and matching launch backgrounds. Review both previews for contrast and consistent amber accents.
- [x] 3.2 Implement the Hilt launch ViewModel with one StateFlow. Test elapsed progress, disabled motion and single completion with virtual time and Turbine.
- [x] 3.3 Replace Greeting with animated splash and main destinations using lifecycle-aware collection and type-safe navigation. Verify offline startup and Back behavior in a Compose test.
- [x] 3.4 Apply system insets, adaptive layouts and accessible Spanish resources. Rotate during and after launch in both themes with large fonts and verify preserved progress, readable content and 48 dp controls.

## 4. Integration

- [x] 4.1 Run ./gradlew testDebugUnitTest and ./gradlew assembleDebug and confirm both succeed.
- [x] 4.2 Run ./gradlew connectedDebugAndroidTest on an emulator or device and confirm launch and retry tests pass.
