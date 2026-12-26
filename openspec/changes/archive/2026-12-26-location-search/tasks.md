## 1. Search contract and data

- [x] 1.1 Add MockK as a test dependency through the version catalog. Verify it resolves alongside Turbine and coroutines-test with `./gradlew :app:compileDebugUnitTestKotlin`.
- [x] 1.2 Define the location model, repository contract and SearchLocationsUseCase. Use MockK to verify delegation with the expected query and propagation of successful, empty and failed outcomes.
- [x] 1.3 Implement the Retrofit search.json service, DTO and mapper. Use the existing synthetic transport approach to verify the v1 path, one injected test key, round-trip encoding of "São Paulo", extra fields and separate matches sharing a name.
- [x] 1.4 Implement the repository using safeRequest and wire Hilt providers and bindings. Test ordered results, empty arrays, malformed responses, HTTP errors, timeouts, offline failures, missing credentials and cancellation. Verify Hilt compilation with `./gradlew assembleDebug`.

## 2. Search state and concurrency

- [x] 2.1 Implement the Hilt ViewModel with one immutable UI StateFlow and a ViewModel-owned pipeline using distinctUntilChanged, debounce and flatMapLatest. Use MockK and Turbine with virtual time to verify immediate text updates, short input, exactly two characters, 299/300 ms timing, rapid edits and surrounding spaces.
- [x] 2.2 Handle loading, matches, both empty states, errors and explicit retry. Verify state sequences and exactly one immediate same-query retry using a suspended fake response and Turbine.
- [x] 2.3 Guard against stale attempts and keep work alive across collector changes. Test clearing, cancellation, late success and failure during debounce, returning to a previous term and resubscription without duplicate requests.

## 3. Main screen and integration

- [x] 3.1 Connect Main to the search ViewModel with lifecycle-aware collection. Replace the placeholder with a labeled field, Spanish resources, animated feedback, NetworkErrorCard and Material 3 result cards. Verify each state, name and country visibility and retry callbacks in Compose tests.
- [x] 3.2 Implement stacked portrait and two-column landscape layouts with bounded scrolling and IME, cutout and system bar insets. Check long names, large fonts, both themes, keyboard visibility and 48 dp controls in both orientations.
- [x] 3.3 Update SkyViewTest and previews for the new guide. Verify offline launch and Back, then rotate during debounce, loading, error and success with deterministic responses and assert retained input, results and request counts.
- [x] 3.4 Run `./gradlew testDebugUnitTest`, `./gradlew assembleDebug` and `./gradlew connectedDebugAndroidTest` with an emulator for the instrumented suite. Confirm all three pass.
