# weather-forecast-detail Specification

## Purpose

Let users read the daily weather outlook for a selected city and recover from failed requests without losing their place.

## Requirements

### Requirement: Selected location and loading
The detail screen SHALL immediately identify the chosen city and country and start one authenticated WeatherAPI forecast request for that location covering three days.

#### Scenario: Open a forecast
- **WHEN** the detail opens for a city whose name includes spaces or accents
- **THEN** the original name and country, a loading indicator and a back button are visible before the response arrives
- **AND** the request targets the selected result even when other cities have the same name

### Requirement: Three local forecast days
A successful detail SHALL display exactly three chronological entries for today and the following two calendar days at the selected location. Each entry SHALL identify the day, show its Spanish condition description and associated weather icon, and label the daily average temperature in degrees Celsius.

#### Scenario: Forecast across a month boundary
- **WHEN** the location's forecast starts on January 31 and the device is already on February 1
- **THEN** the screen identifies January 31 as today, followed by February 1 and February 2
- **AND** each entry pairs its own condition with its daily average, preserving fractional and negative values and the °C unit

#### Scenario: Incomplete forecast
- **WHEN** the response lacks a required date, average temperature or condition description for any of the three days
- **THEN** the screen offers a retryable forecast error and retains the selected location

### Requirement: Secure and resilient condition icons
The app SHALL load condition icons over HTTPS without sending the weather credential to the image service.

#### Scenario: Protocol-relative icon
- **WHEN** a condition icon starts with two slashes followed by the image host and path
- **THEN** the app requests the corresponding HTTPS URL and displays the image for that day
- **AND** an existing valid HTTPS icon URL remains usable without an extra prefix

#### Scenario: Missing or failed icon
- **WHEN** an individual icon is missing, invalid or fails to load
- **THEN** a local fallback appears in its place and all three daily descriptions and temperatures remain readable

### Requirement: Recoverable forecast errors
A failed request SHALL retain the city, country and back action and show a Spanish explanation with a retry control specific to the forecast.

#### Scenario: Retry the selection
- **WHEN** the forecast fails due to connectivity, timeout, configuration, HTTP or decoding and the user retries
- **THEN** the app returns to loading and makes one new attempt for the same location
- **AND** repeated taps while loading cannot create simultaneous requests
- **AND** a successful retry replaces the error with all three days

### Requirement: Adaptive detail layout
The detail SHALL support light and dark themes, portrait and landscape, and enlarged text while preserving its current state across rotation.

#### Scenario: Rotate during any state
- **WHEN** the user rotates while loading, reading the forecast or viewing an error
- **THEN** the same selection and state persist, an ongoing request can complete, and rotation triggers no additional forecast request

#### Scenario: Compact landscape or large text
- **WHEN** space is limited in either orientation with a long city or condition name
- **THEN** the location, daily content and applicable controls are reachable without clipping or system bar overlap, using scrolling as needed
- **AND** the back and retry controls have Spanish accessible names and touch targets of at least 48 dp

### Requirement: Current conditions for the selected city
The detail screen SHALL present the current temperature in Celsius and Spanish condition from the selected city's single `forecast.json` response, clearly labeled separately from the three daily averages. Each successful load or retry SHALL use the observation and days from that same response.

#### Scenario: Current conditions differ from today's forecast
- **WHEN** a valid response contains `current.temp_c` of -1.5 and `current.condition.text` of "Nieve" while today's `day.avgtemp_c` is 4 and its condition is "Sol"
- **THEN** the current section shows "Ahora", "-1,5 °C" and "Nieve" with the current condition icon
- **AND** today's card shows "4 °C", "Media diaria" and "Sol" followed by the next two local days
- **AND** the app makes no separate request for current weather

#### Scenario: Current icon unavailable
- **WHEN** the current observation has valid text and temperature but its icon is missing, unsafe or fails to load
- **THEN** a local fallback appears and both the current reading and all three daily forecasts remain readable

#### Scenario: Unavailable observation with a valid forecast
- **WHEN** the three days are valid but the current block is missing, null, malformed, lacks a finite temperature or has no nonblank condition text
- **THEN** a Spanish notice indicates that current weather is unavailable and all three days remain visible
- **AND** the app never substitutes a forecast value or a previous city's observation

#### Scenario: Retry restores both sections
- **WHEN** the request fails or a required day is invalid and a retry returns a valid observation and three complete days
- **THEN** the retryable error is replaced by both sections for the same city after one new weather request

### Requirement: Accessible current conditions across orientations
The current section SHALL remain distinguishable from the daily forecast in both orientations, including with enlarged text.

#### Scenario: Rotate the detail with long descriptions
- **WHEN** a user rotates between portrait and compact landscape with enlarged text and a long current condition
- **THEN** the same location, current reading or availability notice, all three days and back action remain reachable without clipping or system bar overlap, using scrolling as needed
- **AND** rotation does not trigger another weather request
