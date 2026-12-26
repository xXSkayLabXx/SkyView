# weather-networking Specification

## Purpose

Give weather features a consistent way to authenticate requests and handle failures safely.

## Requirements

### Requirement: Credential scope
Weather requests SHALL use https://api.weatherapi.com/v1/ and keep credentials out of tracked files, logs and user messages.

#### Scenario: Configured request
- **WHEN** a weather operation runs with a configured credential
- **THEN** the request carries exactly one key query parameter containing that credential

#### Scenario: Missing configuration
- **WHEN** the credential is absent or blank
- **THEN** the operation returns a configuration failure without sending a request

#### Scenario: External destination
- **WHEN** a request or redirect targets another origin
- **THEN** no credential reaches that origin

### Requirement: Predictable outcomes
Each completed operation SHALL return either decoded data or a classified failure.

#### Scenario: Valid response
- **WHEN** a successful response contains required values and extra fields
- **THEN** the caller receives the decoded values

#### Scenario: Failed operation
- **WHEN** connectivity fails, a timeout occurs, HTTP returns a non-success status or the success payload is invalid
- **THEN** the caller receives the corresponding connectivity, timeout, HTTP status or decoding failure
- **AND** a displayed failure provides a Spanish explanation and an action to retry the operation

#### Scenario: Cancelled operation
- **WHEN** the caller cancels a pending operation
- **THEN** cancellation propagates without displaying an error or retrying
