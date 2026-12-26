# location-search Specification

## Purpose

Help users find cities on SkyView's main screen and distinguish matches by country as they type.

## Requirements

### Requirement: Search timing and eligibility
The main screen SHALL display the user's input immediately and search automatically after 300 ms of stability with at least two characters, ignoring surrounding whitespace for matching and duplicate detection.

#### Scenario: Initial or short input
- **WHEN** the main screen first opens or the trimmed query has fewer than two characters
- **THEN** the screen shows Spanish guidance explaining the minimum and sends no search request

#### Scenario: Rapid typing
- **WHEN** the user types "Li" and changes it to "Lim" after 200 ms
- **THEN** no request starts during the next 299 ms
- **AND** at 300 ms after the last change the app starts exactly one authenticated WeatherAPI search for "Lim"

#### Scenario: Equivalent input
- **WHEN** the user adds surrounding spaces to an existing query
- **THEN** the field reflects the edit and the search is neither restarted nor repeated

### Requirement: Current search ownership
Only the latest query and attempt SHALL control the displayed results, loading indicator and error feedback.

#### Scenario: Superseded search
- **WHEN** the user changes "Lima" to "Lisboa" while "Lima" is in flight
- **THEN** the screen discards previous matches and errors immediately
- **AND** an older response cannot appear during the waiting period or overwrite the outcome for "Lisboa"

#### Scenario: Clear or shorten input
- **WHEN** the user reduces a pending or running query below the minimum
- **THEN** the search is cancelled and the guide returns immediately
- **AND** no late matches, cancellation error or retry action appear

### Requirement: Search outcomes and retry
The screen SHALL keep the field editable while presenting loading, results, no matches or a recoverable failure in Spanish.

#### Scenario: Matches found
- **WHEN** a search starts and returns a nonempty list
- **THEN** a visible loading indicator gives way to one card per match showing the city name and country in response order
- **AND** cities sharing a name remain separate entries

#### Scenario: No matches
- **WHEN** the current search succeeds with an empty list
- **THEN** the screen keeps the query and displays a no-results message inviting another search, distinct from the initial guide

#### Scenario: Search fails and the user retries
- **WHEN** a connectivity, timeout, configuration, HTTP or decoding failure occurs
- **THEN** the screen retains the query and presents a Spanish explanation and retry action
- **AND** activating retry immediately starts one attempt for the same query, shows loading and presents the new outcome

### Requirement: Adaptive search and rotation
The search field and results SHALL remain accessible in portrait and landscape, retaining the current search across rotation.

#### Scenario: Rotate with results
- **WHEN** the user rotates the device with matches on screen
- **THEN** the field retains the exact text and the same ordered matches remain available without another request

#### Scenario: Rotate while waiting or after failure
- **WHEN** the user rotates during the 300 ms wait, an active request or an error
- **THEN** the pending search keeps its original deadline, the active request continues once or the existing error remains available for manual retry, respectively

#### Scenario: Limited space
- **WHEN** the keyboard is open or text is enlarged in either orientation
- **THEN** users can edit the query, read each city and country and reach retry by scrolling as needed without clipped content

### Requirement: Select a search result and return
Every result card SHALL provide a single accessible action that opens the selected location's forecast while preserving the search underneath.

#### Scenario: Select a specific match
- **WHEN** two results share a city name and the user activates the second card
- **THEN** the app opens one forecast for the second result and immediately displays its name and country
- **AND** rapid repeated taps during the transition do not stack additional detail screens

#### Scenario: Return to the same search
- **WHEN** the user activates the detail back button or system Back during loading, success or error
- **THEN** the main screen displays the exact original query and the same ordered results without repeating the search
- **AND** a late response from the previous detail cannot affect the search or another selected city
