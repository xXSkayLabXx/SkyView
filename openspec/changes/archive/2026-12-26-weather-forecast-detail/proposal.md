## Why

SkyView users can find cities but cannot see their weather. Opening a result should show a three-day outlook for the exact place selected and let the user return to the same search.

## What Changes

- Make each result card open a typed forecast destination. Show its name and country immediately, including during loading and errors.
- Request three days from WeatherAPI and display today and the next two dates in local order, each with a Spanish condition, an HTTPS icon loaded by Coil and the daily average in Celsius.
- Keep forecasts readable if an icon fails. Offer retry for offline, timeout, configuration, HTTP and invalid forecast failures.
- Adapt the layout for both orientations and retain the current forecast state across rotation. Support an accessible back button and system Back.

## Capabilities

### New Capabilities

- `weather-forecast-detail` covers the selected location, three daily forecasts, image handling, recovery and adaptive presentation.

### Modified Capabilities

- `location-search` gains result selection and restoration of the existing query and matches on return.

## Impact

Changes affect location mapping, navigation, the network and domain layers, Hilt, the shared error card and Spanish resources. Add Coil with network support. Extend MockK, Turbine and Compose coverage with deterministic responses. The existing WeatherAPI credential and launch flow remain in use.
