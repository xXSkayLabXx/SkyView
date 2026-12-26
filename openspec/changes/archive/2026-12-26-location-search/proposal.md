## Why

SkyView asks users to find a city but provides no search field. A live search lets users identify cities by name and country while limiting requests during typing.

## What Changes

- Add a city search field to the main screen and query WeatherAPI's `search.json` after 300 ms of inactivity with at least two characters.
- Suppress duplicate queries and prevent previous searches from replacing the current results.
- Show Spanish guidance, a loading indicator, a distinct no-results message, or Material 3 cards with each city's name and country.
- Offer retry for failed searches, including offline, timeout, HTTP and decoding failures.
- Retain the query and results across portrait and landscape rotation without repeating the request.

## Capabilities

### New Capabilities

- `location-search` covers real-time matching, result presentation, recovery and rotation on the main screen.

### Modified Capabilities

None.

## Impact

The Android app gains a Retrofit service, location data mapping, a repository, a use case and a Hilt search ViewModel. It reuses the existing authenticated client, network errors and main destination. Add MockK to unit tests alongside Turbine and update Compose tests that reference the placeholder. City selection and weather details are outside this change.
