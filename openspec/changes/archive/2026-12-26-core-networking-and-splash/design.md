## Context

The single API 26+ app module uses AGP 9.5.3, Compose and a dynamic template theme. MainActivity enables edge-to-edge. The manifest lacks Internet permission and tests are samples.

## Goals / Non-Goals

Keep startup independent of weather calls and the domain independent of Android. Defer feature endpoints, persistence, search and forecasting.

## Decisions

- Keep package boundaries within com.example.skyview to avoid extra module configuration. Place Retrofit services, DTOs, mappers and repository implementations in data, sealed Result<T> and failure types in domain alongside future repository interfaces and use cases, and screens, theme and ViewModels in presentation. Use a separate di package. Register a Hilt application and activity entry point, with singleton Json, OkHttp and Retrofit providers to share connections across screens.
- Load WEATHER_API_KEY from ignored local.properties with safe string escaping and an empty default for credential-free builds. Read only BuildConfig.WEATHER_API_KEY at runtime. A dedicated client sets one key query parameter for the exact HTTPS origin and v1 path. Reject other targets and disable redirects to prevent forwarding. Omit URL logging.
- Use Retrofit with Kotlinx Serialization and ignore unknown JSON fields for forward compatibility. Wrap suspend calls centrally to avoid duplicated catch blocks. Propagate cancellation first, distinguish serialization, timeout, connectivity and HTTP status errors, and sanitize unexpected exceptions. Map failures to Spanish resources and a reusable retry callback in presentation.
- Use type-safe Navigation Compose destinations. A Hilt ViewModel exposes one immutable StateFlow collected with collectAsStateWithLifecycle(). Drive a brief logo fade from elapsed monotonic time retained through rotation. Complete immediately with motion disabled. Remove splash inclusively on entry to main and use single-top navigation. A composable-only timer would restart on recreation.
- Replace dynamic colors with fixed slate surfaces, indigo/blue primary roles and amber highlights in Color.kt, Theme.kt and Type.kt. Match platform launch colors to Compose. Apply systemBars and cutout insets once inside edge-to-edge backgrounds. Stack artwork and title vertically in portrait and split them into columns in landscape. Allow scrolling with large fonts. Use a simple branded main surface until features exist.

## Risks / Trade-offs

- Bundled credentials can be extracted → keep keys out of source and diagnostics and review provider restrictions before distribution.
- Plugin incompatibility → check KSP, Hilt and serialization against existing built-in Kotlin during Gradle verification.

## Migration Plan

Introduce build wiring and the network boundary before replacing Greeting. Verify both orientations and revert the change together if launch regresses. No stored data needs migration.
