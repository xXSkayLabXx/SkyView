## Context

`ForecastService.forecast` already requests three days in Spanish. `ForecastResponse` models only location and forecast, so the configured JSON decoder ignores the current observation. `ForecastResponse.toForecast()` validates three dates anchored to `location.localtime`. The repository, use case and success state carry only a list of days. `LocationHeader` currently contains the forecast heading.

## Goals / Non-Goals

**Goals**

- Keep one request, one coherent result and one lifecycle-aware UI state per detail destination.
- Isolate optional observation errors while preserving strict daily validation and safe icon handling.

**Non-Goals**

- No polling, separate current endpoint, cache, extra location access, search changes or new routes. Current conditions reflect the observation returned at load time.

## Decisions

### Return one forecast with an optional observation

Introduce domain models `WeatherForecast(current: CurrentWeather?, days: List<DailyForecast>)` and `CurrentWeather(temperatureCelsius: Double, condition: String, iconUrl: String?)`. Keep `DailyForecast` unchanged. A fourth list entry would mix observations with dated averages. A second request would introduce independent loading and retry states.

Propagate `Result<WeatherForecast>` through `WeatherForecastRepository`, `ForecastRepository` and `GetForecastUseCase`. Let `ForecastStatus.Success` hold the aggregate. Keep the destination-scoped `ForecastViewModel`, its load and retry guards, and the existing StateFlow collector. Rotation only changes layout.

### Decode the observation independently

Add optional `current: JsonElement? = null` to the response DTO. In the data layer decode that subtree into a typed DTO for `temp_c` and `condition` with unknown fields ignored. A directly nested nullable DTO would still fail the entire response on a wrong field type. Handle only local decoding failures, nulls, non-finite temperatures and blank descriptions as unavailable. Trim valid descriptions, preserve zero, negatives and fractions, and treat an invalid icon alone as absent. Use `normalizeIconUrl` and `ConditionIcon` with the existing independent Coil client.

Keep `safeRequest`, the selected location query, credentials and daily validation intact. Invalid JSON documents, request failures and invalid required days still produce the existing retryable error.

### Separate the observation from the daily heading

Move the daily title from `LocationHeader` to the daily section. Add a reusable Material 3 current section with a Spanish heading or availability notice from `strings.xml`. Share Celsius formatting with `DayCard`, allow wrapping and group the observation for accessibility. The adjacent condition text describes the decorative icon.

- Portrait stacks city, current conditions and titled daily cards in the existing scrollable column below Back.
- Landscape places city and current conditions in the scrollable left pane below Back, with the titled daily cards scrolling independently on the right. This uses the available width and avoids a tall fixed header.
- Render the current section only on success. Keep loading, error, retry and system insets in the existing layout.

## Risks / Trade-offs

- Optional decoding can mask a provider change → cover malformed and missing observations with fixtures and show an explicit notice.
- Similar current and daily data can conceal a binding error → use different temperatures, conditions and icons in tests.
- Enlarged text can push the forecast below the fold → verify scrolling in both orientations and preserve the fixed back action.

## Migration Plan

Update the internal contract and its consumers, previews and test doubles together. No persisted schema or navigation arguments change. Reverting the change restores the daily-only view without a data migration.
