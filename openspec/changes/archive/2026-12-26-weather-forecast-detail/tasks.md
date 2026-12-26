## 1. Location identity and forecast data

- [x] 1.1 Retain the optional WeatherAPI ID in the search DTO, mapper and domain location. Update search fixtures and assert that same-name results retain distinct IDs, order, names and countries, including compatibility with missing IDs.
- [x] 1.2 Define daily forecast domain values, a repository interface and a use case. Use MockK to verify the selected location reaches the repository and both success and failure propagate.
- [x] 1.3 Add the forecast Retrofit service and serializable response DTOs. Use fixtureRetrofit to verify GET /v1/forecast.json, one test key, days=3, lang=es, the selected ID query and encoded name/country fallback with accented text.
- [x] 1.4 Map local dates, daily condition text and avgtemp_c to three ordered entries. Test a month boundary with differing device and city dates, unordered days, negative and decimal averages, missing or duplicate dates and malformed required values.
- [x] 1.5 Implement the repository using safeRequest and wire Retrofit and repository bindings through Hilt. Verify network, HTTP, configuration and decoding failures, cancellation and successful graph compilation with `./gradlew assembleDebug`.

## 2. Navigation and state

- [x] 2.1 Add a serializable forecast route carrying name, country and optional ID, and read it from SavedStateHandle in the Hilt ViewModel. Test route round trips for accents, spaces, punctuation and absent IDs.
- [x] 2.2 Expose a single immutable StateFlow and start one destination-owned load. Use MockK and Turbine to verify immediate location context, Loading to Success or Error, one retry for the same city, repeated taps, collector replacement and cancellation on disposal.

## 3. Forecast presentation and search integration

- [x] 3.1 Add Coil Compose and network support via the version catalog. Normalize protocol-relative URLs and implement AsyncImage with an independent client and local fallback. Test HTTPS preservation, malformed and absent URLs, failed downloads and credential isolation with deterministic image responses.
- [x] 3.2 Parameterize NetworkErrorCard's title and add Spanish forecast resources. Test the original search title, the distinct detail title, the mapped explanation and a single retry callback per activation.
- [x] 3.3 Build the Material 3 detail header, accessible back button, loading indicator, error state and three daily cards. With Compose fixtures, assert the selected location in every state and the correct date, condition, icon or fallback and average Celsius value for each day.
- [x] 3.4 Add a scrollable portrait layout and two landscape columns with system insets. Verify long names and conditions, large type, both themes, 48 dp controls and access to all three days on a compact emulator.
- [x] 3.5 Connect each search card to the typed destination in SkyViewApp, update previews and call sites, and collect state with collectAsStateWithLifecycle. Use Hilt test replacements and Compose tests to verify second-match selection, rapid taps, rotation in each state, retry, both Back paths, preserved search results and request counts.

## 4. Integration verification

- [x] 4.1 Run `./gradlew testDebugUnitTest`, `./gradlew assembleDebug` and `./gradlew connectedDebugAndroidTest` with an emulator for the instrumented suite. Confirm forecast, search and launch tests pass and the debug APK builds.
