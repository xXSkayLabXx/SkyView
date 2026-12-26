## Why

SkyView currently launches a sample greeting. A shared network boundary and a reliable launch flow will let weather features reuse authentication, failure handling and visual conventions.

## What Changes

- Organize the app into data, domain and presentation packages wired with Hilt.
- Configure Retrofit and Kotlinx Serialization for https://api.weatherapi.com/v1/ using a local BuildConfig credential.
- Return sealed results for offline, timeout, HTTP, configuration and decoding failures while preserving cancellation.
- Replace the greeting with an animated splash and main container that work offline and preserve launch state during rotation.
- Apply light and dark Material 3 palettes with inset-safe, adaptive layouts.

## Capabilities

### New Capabilities

- `weather-networking` provides authenticated requests and predictable results.
- `app-launch` covers themed startup, orientation changes and entry into the main container.

### Modified Capabilities

None.

## Impact

Changes affect Gradle, the manifest, application entry points, theme resources and tests. Developers configure WEATHER_API_KEY in ignored local.properties. Search and forecast features remain outside scope.
