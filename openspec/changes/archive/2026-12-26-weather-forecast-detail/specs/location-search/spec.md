## ADDED Requirements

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
