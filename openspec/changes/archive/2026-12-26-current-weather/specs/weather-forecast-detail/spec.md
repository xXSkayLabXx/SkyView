## ADDED Requirements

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
