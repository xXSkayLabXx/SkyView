## 1. Forecast data and state

- [x] 1.1 Add `CurrentWeather` and `WeatherForecast` to the domain and extend `ForecastResponse` in `ForecastService.kt`. Verify the DTO accepts a missing current block and the service still declares one three-day Spanish forecast request.
- [x] 1.2 Update `ForecastMapper.kt` to decode and validate current conditions independently and normalize icons. Verify with `WeatherForecastRepositoryTest` fixtures for distinct current and daily data, zero, negative fractions, missing or malformed current fields, invalid icons and invalid days.
- [x] 1.3 Propagate the aggregate through `ForecastRepository`, `WeatherForecastRepository`, `GetForecastUseCase` and `ForecastStatus.Success`. Adapt consumers, previews and test fakes. Verify `GetForecastUseCaseTest` and `ForecastViewModelTest` preserve both sections, cancellation, one load across collectors and one request per retry.

## 2. Adaptive detail screen

- [x] 2.1 Add Spanish strings and a Material 3 current section in `ForecastScreen.kt` using shared Celsius formatting and `ConditionIcon`. Check previews for a labeled reading, a fallback icon and an unavailable observation without a fabricated temperature.
- [x] 2.2 Move the forecast heading next to the three daily cards. Place the current section below the location in portrait and in the scrollable left pane in landscape. Verify long descriptions, enlarged text, light and dark themes, system insets and an accessible back action in both orientations.
- [x] 2.3 Extend `SkyViewTest` to assert separate current and daily values, all three days, the availability notice, retry recovery and rotation without duplicate requests. Confirm `ConditionIconTest` still covers image fallback.

## 3. Integration verification

- [x] 3.1 Run `./gradlew testDebugUnitTest` and `./gradlew assembleDebug`. Verify both succeed and inspect the repository tests for the unchanged location query, date ordering and authenticated request count.
- [x] 3.2 Run `./gradlew connectedDebugAndroidTest` on an emulator or device. Verify the new detail scenarios and existing search, navigation and rotation tests pass.
