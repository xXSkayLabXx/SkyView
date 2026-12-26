# app-launch Specification

## Purpose

Provide a consistent, accessible launch experience that works without connectivity.

## Requirements

### Requirement: Launch independently of weather
SkyView SHALL show a brief animated brand introduction and enter the main container exactly once without requesting weather data.

#### Scenario: Offline cold start
- **WHEN** the app opens offline with no API credential
- **THEN** the introduction completes automatically and the main container appears
- **AND** Back cannot reopen the introduction

#### Scenario: Motion disabled
- **WHEN** system animations are disabled
- **THEN** the main container opens without waiting for an animation

### Requirement: Adaptive themed content
Both screens SHALL follow system light and dark modes with contrasting slate, indigo, blue and amber colors, Spanish copy and edge-to-edge backgrounds.

#### Scenario: Rotate during launch
- **WHEN** the device rotates during the animation
- **THEN** the introduction continues from elapsed progress and completes once

#### Scenario: Rotate after launch
- **WHEN** the device rotates on the main screen
- **THEN** the main screen remains active with its state intact

#### Scenario: Compact landscape and portrait
- **WHEN** either screen appears in either orientation with large text in either theme
- **THEN** content remains readable and reachable without clipping or system bar overlap
- **AND** meaningful icons have accessible names and controls have touch targets of at least 48 dp
