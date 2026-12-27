## Why

SkyView highlights today's daily average, which can differ from the temperature measured right now. Users need a clearly identified current observation alongside the three-day outlook.

## What Changes

- Show the selected city's current temperature in Celsius, Spanish condition and icon from the same `forecast.json` response.
- Separate current conditions from today's daily average and preserve all three local forecast days.
- Keep both sections readable in portrait and landscape. Retain the selection and request state across rotation without reloading.
- If only current conditions are unavailable, show a short Spanish notice and keep the valid forecast. Preserve the existing retry flow for network errors and invalid daily forecasts.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `weather-forecast-detail` adds current conditions and defines how they coexist with the daily outlook across screen sizes and partial responses.

## Impact

Extend forecast decoding, domain models, repository and use case return types, the detail success state, Compose layout, Spanish resources and tests. Reuse the existing WeatherAPI request, image loader and navigation. No new endpoint, permission or dependency is needed.
