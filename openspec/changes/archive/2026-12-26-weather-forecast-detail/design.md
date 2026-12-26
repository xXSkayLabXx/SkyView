## Context

SkyViewApp hosts typed Splash and Main destinations. Main owns SearchViewModel and the search list uses passive Surface cards. LocationDto and Location currently keep only name and country. NetworkModule provides authenticated Retrofit, while WeatherKeyInterceptor rejects non-API hosts. NetworkErrorCard hardcodes a search-specific title. Hilt test substitution, MockK, Turbine and a synthetic Retrofit transport are available. Coil is new to this module.

## Goals / Non-Goals

Keep the selected place visible from the first frame and isolate each forecast request from search state. Limit content to three daily summaries. Hourly weather, current conditions, saved places, persistent caching and background refresh are outside this change.

## Decisions

### Preserve selection and search history

Retain the optional WeatherAPI search ID in LocationDto and Location with a default for existing constructors. Make the whole LocationCard a clickable Material 3 Surface. Pass a selection callback through SearchScreen and its list to SkyViewApp, keeping the controller at the navigation boundary. Clear input focus on selection and guard rapid taps while leaving Main.

Add a serializable ForecastDetail route carrying the unmodified name, country and optional ID. Navigation Compose handles argument encoding. Read the route with SavedStateHandle.toRoute in a destination-scoped Hilt ViewModel. A shared mutable selection could point at a different city after recreation. Use the current back stack for both the visible arrow and system Back so Main retains its query and ordered matches.

### Request the chosen city's local days

Provide a Retrofit forecast service and repository binding through Hilt. Use the existing client for GET `forecast.json`, with `days=3`, `lang=es` and one encoded `q`. Use `id:<search ID>` to distinguish namesakes. Fall back to the city name with country context for results missing an ID. The existing interceptor alone supplies the key. See [WeatherAPI query formats](https://www.weatherapi.com/docs/request-parameters/) and [condition languages](https://www.weatherapi.com/docs/multilingual/).

Model only relevant response fields with Kotlinx Serialization. Map `forecast.forecastday[].date` and each `day` object's `avgtemp_c`, `condition.text` and optional `condition.icon` to domain values. Use the local date from the response's `location.localtime` as today's anchor and select that date and its next two calendar dates using LocalDate. A device clock can be a day ahead or behind. Preserve decimal values and use Spanish formatting with a temperature resource. See the [forecast fields](https://www.weatherapi.com/docs/forecast-api/) and [location fields](https://www.weatherapi.com/docs/location-object/).

Use safeRequest and the existing sealed Result. Validate after decoding and return NetworkError.Decoding for malformed dates, duplicate or missing required days, invalid temperatures or blank descriptions. Keep parsing exceptions inside the mapper and propagate cancellation. Expose the domain repository through a forecast use case.

### Keep icon failures local

Add Coil Compose and its compatible network module via the version catalog. Use AsyncImage with an image client separate from the authenticated WeatherAPI client. Normalize protocol-relative icon paths by prefixing `https:`, keep valid HTTPS URLs and reject unusable or insecure inputs. Use a local weather fallback for missing or failed images. Reserve icon space to avoid layout shifts. Group the image with its adjacent condition label so screen readers announce the condition once.

### Drive the detail from a single state

Initialize one immutable StateFlow with the route header and Loading. Start the use case once per ViewModel in viewModelScope. Publish Success with three daily values or Error with the mapped failure. Accept retry only from Error and switch synchronously to Loading before relaunching. Collect with collectAsStateWithLifecycle in the destination. This preserves requests across rotation and lets popping the destination cancel pending work.

Allow NetworkErrorCard to receive a title resource with its existing search title as the default. Provide a forecast-specific title and reuse the mapped Spanish messages and retry action. Put all new UI copy, date labels, accessible navigation labels and format strings in strings.xml.

### Adapt the layout to available space

Use a consistent system-bar and cutout inset owner, a 48 dp back action and a wrapping location header in every state. In portrait, stack the heading and rounded daily cards in a vertically scrollable layout. Highlight today's average using a high-contrast warm accent. In landscape, use a scrollable location pane on the left and a bounded vertical list of days or feedback on the right. Keep Back reachable and allow text and cards to grow in both themes. Animate state changes without restarting the request.

## Risks / Trade-offs

- Partial forecasts could mislabel a later day as today. Match by local date and provide a retryable error if the three required days cannot be assembled.
- A name-only lookup can be ambiguous. Preserve the provider ID through navigation and test selection of a second same-name result. Text fallback can only be as precise as the provider's match.
- Live network and image availability can make tests flaky. Reuse fixtureRetrofit and Hilt replacements with controlled outcomes and a deterministic Coil image source.

## Migration Plan

Add the optional search ID and forecast data path first. Wire the destination and activate search cards together. Verify the search and launch regressions alongside detail. Rollback restores passive cards and removes the forecast route and its dependencies. No stored data needs migration.
