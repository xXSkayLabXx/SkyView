## Context

The Main destination currently renders a static guide inside a vertically scrolling SkyLayout shared with the splash. NetworkModule already provides authenticated Retrofit and Json. safeRequest maps failures to domain Result and propagates cancellation. NetworkErrorCard supplies Spanish messages and retry. Turbine and coroutines-test are installed. MockK is missing.

## Goals / Non-Goals

Keep one active search owner through configuration changes. Preserve raw input independently of the trimmed request value. This change ends at the list of matches. Process-death persistence, search history, city selection and weather retrieval are outside scope.

## Decisions

### Reuse the authenticated network boundary

Add a Retrofit suspend GET for `search.json` with a single `@Query("q")` argument. Retrofit encodes the trimmed input and WeatherKeyInterceptor supplies the sole key. A successful response is a list of serializable DTOs with required name and country. Map entries in order to domain locations, preserving duplicate names. Wrap the request with safeRequest and pass failures through to presentation. Bind the service and repository with Hilt and inject a SearchLocationsUseCase into the search ViewModel. Keeping the DTOs in data lets the UI and unit tests operate on domain values.

### Own the search in the main destination

Scope a Hilt ViewModel to Main and launch the search pipeline once in viewModelScope. Expose one immutable StateFlow containing the exact text and a sealed status with Empty (guide or no matches), Loading, Success or Error. Collect it with collectAsStateWithLifecycle() at the route and pass state and callbacks to a stateless screen. This keeps the request alive across changes of collector and avoids coupling search to the splash timer.

### Separate edits from request timing

- Display each edit synchronously. Trim only the edges for request identity, preserving case, accents and internal spaces. Use distinctUntilChanged on normalized edits before the debounce so equivalent edits keep the original deadline.
- Invalidate the previous attempt immediately on a distinct edit. Associate each attempt with a sequence number and accept emissions only for the current number, including when a user returns to an earlier term. Clear stale results and use the guide below the minimum. Eligible edits can show Loading while waiting.
- Merge explicit retries with the distinct edits. Apply debounce with a 300 ms timeout for eligible edits and zero for retries and short input. Pass short input through to flatMapLatest so it cancels pending work. For eligible terms flatMapLatest replaces the previous call with the current use case flow. Propagate coroutine cancellation.
- Accept retry only from the current Error, switch to Loading immediately and issue a fresh attempt. Keeping retry outside query deduplication permits repeating identical text.

### Give the list bounded space

Use a search-specific layout in Main. In portrait put the field above a bounded LazyColumn. In landscape place the field and compact branding in the left column and the scrollable state or result list on the right. Allow the input pane to scroll when height is constrained. Use one scroll owner per pane because placing a lazy list inside SkyLayout's vertical scroll would give it unbounded height.

Retain the existing sky theme and edge-to-edge treatment. Apply system bar, cutout and IME padding once. Use a labeled field, rounded Material 3 cards with prominent names and secondary country text, and subtle animated transitions between statuses. Support wrapping, 48 dp controls and accessible descriptions. Put Spanish copy in strings.xml. Reuse NetworkErrorCard and keep results informational.

## Risks / Trade-offs

- A previous call can finish during the next debounce interval. Verify attempt identity before rendering successes and failures, including an A to B to A sequence.
- Existing Compose tests assert placeholder text. Update their assertions to the search guide and retain offline launch, Back and large-text coverage.
- Real API responses vary. Use deterministic synthetic HTTP responses, MockK and Turbine with virtual time for repeatable tests.

## Migration Plan

Wire the domain and data layers, then connect the ViewModel and replace the placeholder in Main. Validate the existing launch path and search together. Reverting the feature restores the static guide without a storage migration.
