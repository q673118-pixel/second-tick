# SECOND TICK

**Minecraft Java 26.3 · Fabric · V0.1 test build**

An atmospheric horror prototype built around impossible openings, quiet spaces and spatial anomalies.

## Requirements

- Minecraft Java 26.3
- Java 25
- Fabric Loader 0.20.1 or newer
- Fabric API 0.167.0+26.3 or newer
- Immersive Portals Reborn 7.0.18 or newer (Fabric, Minecraft 26.3)

## Install

Install Fabric API and Immersive Portals Reborn in the instance `mods` folder. Download the SECOND TICK JAR from the latest successful **Build SECOND TICK** workflow run and place it in the same folder.

## Test world

Create a separate Creative world with cheats enabled. Build a solid wall at least two blocks high.

Press **O** to open the SECOND TICK field interface.

### Interface

- Anomaly control: create or remove a narrow portal opening on a nearby wall.
- Settings: enable or disable distant ambient sounds.
- Field notes: quick test instructions.

### Commands

| Command | Description |
|---|---|
| `/secondtick help` | Show command reference |
| `/secondtick version` | Show version |
| `/secondtick debug` | Show the block targeted by your crosshair |
| `/secondtick anomaly list` | List implemented anomaly types |
| `/secondtick anomaly place` | Find a nearby wall in the direction you are looking and create a portal |
| `/secondtick anomaly place 16` | Search up to 16 blocks away |
| `/secondtick anomaly spawn slippage` | Create the slippage portal |
| `/secondtick anomaly remove` | Remove the nearest SECOND TICK portal pair |

## Slippage portal

The slippage is now a native Immersive Portals portal pair, not a custom block replacing the wall. The opening is 0.68 blocks wide and 1.88 blocks high. The original wall blocks remain in the world; the portal engine handles the view and crossing.

This first integration links the two sides of the same wall in the current dimension. Separate hidden-space dimensions and story progression are not implemented yet.

## Localization

- English: `en_us`
- Russian: `ru_ru`

## Client settings

Distant ambient sounds can be toggled in the SECOND TICK interface. The preference is stored in `config/second-tick-client.properties`.

## Current scope

Implemented in this test build:
- Fabric initialization for Minecraft 26.3.
- Immersive Portals Reborn 7.0.18 integration.
- Native two-way portal pair for the slippage anomaly.
- Automatic nearby wall search in the direction of the player's view.
- Portal removal by command.
- In-game control interface opened with O.
- Settings page and persistent ambient-sound toggle.
- Rare distant ambient sound events.
- Russian and English localization.
- GitHub Actions build artifact.

The story campaign, separate hidden-space dimension, procedural generation and Windows companion are not included in this test build yet.
