# AGENTS.md — Project Guidelines (Android Weather App)

## Role & Standards
Act as a Senior Android Engineer. Prioritize clean, readable, modular, and testable code. Keep all code, comments, documentation, and commit messages in English; keep user-facing copy in `strings.xml` (Spanish).

## Technical Conventions
- **UI:** 100% Jetpack Compose + Material 3. No XML layouts or LiveData.
- **State Management:** One `StateFlow` per screen exposing a sealed `UiState` or immutable `data class`. Collect state using `collectAsStateWithLifecycle()`.
- **Architecture:**
    - `data/`: DTOs, Retrofit API services, mappers, and repository implementations.
    - `domain/`: Domain models, repository interfaces, and UseCases.
    - `presentation/`: Screens, reusable components, ViewModels, and UI state.
- **Dependency Injection:** Hilt (`@HiltViewModel`, `@Inject`, `@Module`).
- **Error Handling:** Never leave exceptions unhandled. Map network/HTTP errors to clear user-facing messages with a retry action.
- **Security:** Read the API key exclusively from `BuildConfig.WEATHER_API_KEY`.

## Visual Design Rules (UI/UX)
Ensure the app looks polished, intentional, and production-ready:
- **Visual Identity:** Clean, modern aesthetic inspired by contemporary weather apps. Enable **edge-to-edge** display and properly respect `WindowInsets` (`systemBars`).
- **Palette & Theme:** Define cohesive light and dark Material 3 themes (`Color.kt`, `Theme.kt`, `Type.kt`) with strong contrast. Avoid default Android Studio purple templates. Use slate/indigo/blue tones paired with a warm accent (soft amber/orange) for temperatures and sunny conditions.
- **Surfaces & Spacing:** Use `ElevatedCard` or `Surface` with subtle borders and `RoundedCornerShape(16.dp - 24.dp)`, generous padding (`16.dp`–`24.dp`), and clear typographic hierarchy (e.g., prominent temperature in `displayMedium` / `headlineLarge`).
- **Polished UI States:**
    - *Loading:* Clean centered indicator or subtle shimmer/skeleton.
    - *Empty:* Subtle icon + clear message guiding the user to search for a city.
    - *Error:* Friendly icon + understandable message + "Retry" button.
- **Smooth Animations:** Use `AnimatedVisibility`, `AnimatedContent`, or `animateContentSize` when transitioning between states or search results.
- **Orientation Support (Portrait & Landscape):** In landscape mode, reorganize content into two columns or scrollable horizontal layouts (`Row`/`LazyRow`) to prevent text or card clipping.
- **Accessibility:** Provide `contentDescription` for meaningful icons and keep touch targets at a minimum of `48.dp`.

## Verification
After implementing relevant changes, run:
- `./gradlew testDebugUnitTest` (validate unit tests).
- `./gradlew assembleDebug` (verify the project builds cleanly).