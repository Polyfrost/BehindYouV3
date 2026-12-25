# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Added a link to the Polyfrost Discord in Mod Menu

### Changed

- Updated to OneConfig 1.12.1
- Raised the minimum Fabric Loader version to 0.19.5

### Fixed

- Updating from an old version no longer says that the mod was turned off or the animation time was reset when they weren't

## [3.5.5] - 2026-12-24

### Changed

- Made the settings names and descriptions clearer

## [3.5.4] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [3.5.3] - 2026-12-03

### Changed

- Smoothed the snaplook camera animation

## [3.5.2] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0

## [3.5.1] - 2026-11-14

### Added

- Added a mod icon (#15)

### Changed

- Updated to OneConfig 1.6.2+post.1

### Fixed

- Fixed view not refreshing after perspective switch on 1.8

## [3.5.0] - 2026-09-15

### Added

- Added SnapLook as an alias for BehindYou
- Added support for Minecraft 26.3
- Added support for Minecraft 1.8.9

### Changed

- Updated to OneConfig 1.1.16

## [3.4.6] - 2026-08-18

### Added

- Individual front/back view animations can now be configured in BehindYou's animation settings

### Changed

- BehindYou no longer modifies Minecraft's perspective key (F5) by default; this can be re-enabled in BehindYou's keybind settings
- Improved animation smoothness
- Updated to OneConfig 1.1.6

### Fixed

- Fixed compatibility issues with other mods

## [3.4.5] - 2026-08-13

### Fixed

- Custom FOV is now rendered without modifying settings
- Made camera animations consistent
- Settings changes are now reflected live

## [3.4.4] - 2026-07-26

### Changed

- If you previously had the mod enabled, it will be disabled when installing this version, to avoid disruption for players who already installed OneClient in the default-enabled state before. Once you enable it again manually, it will stay enabled
- Updated to OneConfig 1.0.8

## [3.4.3] - 2026-07-24

### Changed

- The mod is now disabled by default
- Options are now hidden if the mod is disabled
- Updated to OneConfig 1.0.7

## [3.4.2] - 2026-07-24

### Fixed

- Fixed camera zoom animation not working on 26.1 and 26.2

## [3.4.1] - 2026-07-23

### Fixed

- Fixed front and back perspectives being flipped

## [3.4.0] - 2026-07-17

### Added

- Initial stable release for 1.21.1–26.2

### Fixed

- Fixed still using PolyUI by accident
- Fixed being stuck out of first person

## [3.2.2] - 2024-08-07

### Fixed

- Fixed compatibility with perspective mods
- Fixed toggling BehindYou and then switching perspective via F5 breaking

## [3.2.1] - 2024-06-29

### Changed

- Updated wrapper

### Fixed

- Fixed toggling PolyPatcher's Parallax Fix not resetting animation / state

## [3.2.0] - 2024-06-24

### Added

- Added perspective change animations

### Fixed

- Fixed mod icon

## [3.1.2] - 2023-11-24

### Added

- Added OneConfig
- Ported to 1.12.2

### Removed

- Removed OneCore / Essential

## [3.1.0] - 2022-04-03

### Added

- Added OneCore
- Added front view
- The FOV now changes on key press

### Fixed

- Fixed rendering glitch when changing perspective

## [3.0.0] - 2022-01-16

### Added

- The FOV now changes on press

### Changed

- Rewrote the mod

## [2.1.0] - 2021-08-27

### Changed

- Completely rewrote keybind handling

### Removed

- Removed Requisite due to current problems with it

## [2.0.0] - 2021-08-26

### Added

- Initial release
