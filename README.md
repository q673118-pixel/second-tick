# SECOND TICK

**Minecraft Java 26.3 · Fabric · V0.1 test build**

An atmospheric horror prototype built around impossible openings, quiet spaces and spatial anomalies.

## Requirements

- Minecraft Java 26.3
- Java 25
- Fabric Loader 0.20.1 or newer
- Fabric API 0.167.0+26.3 or newer

## Install

Download the JAR from the latest successful **Build SECOND TICK** workflow run and place it in the instance `mods` folder together with Fabric API.

## Test world

Create a separate Creative world with cheats enabled. Build a solid wall at least two blocks high.

Press **O** to open the SECOND TICK field interface.

### Interface

- Anomaly control: create or remove the slippage in the wall you are looking at.
- Settings: enable or disable distant ambient sounds.
- Field notes: quick test instructions.

### Commands

| Command | Description |
|---|---|
| `/secondtick help` | Show command reference |
| `/secondtick version` | Show version |
| `/secondtick debug` | Show the block targeted by your crosshair |
| `/secondtick anomaly list` | List implemented anomaly types |
| `/secondtick anomaly place` | Create a slippage in the targeted wall |
| `/secondtick anomaly place 16` | Use a 16-block raycast distance |
| `/secondtick anomaly spawn slippage` | Explicitly spawn the slippage anomaly |
| `/secondtick anomaly remove` | Remove the targeted slippage |

## Slippage

A slippage occupies two vertical wall blocks. Its central opening is passable while narrow solid side frames remain. It is designed to be walked through, rather than acting as a full one-block hole.

Each slippage block stores the original block state, so removal restores the exact block material and its properties. This data is saved with the world.

## Localization

- English: `en_us`
- Russian: `ru_ru`

## Client settings

Distant ambient sounds can be toggled in the SECOND TICK interface. The preference is stored in `config/second-tick-client.properties`.

## Current scope

Implemented in this test build:
- Fabric initialization for Minecraft 26.3.
- Two-block-high slippage block with a narrow passable center.
- Wall raycast placement and targeted removal commands.
- Persistent original-block storage and wall restoration when a slippage is removed.
- Explicit `spawn slippage` command.
- Debug command for crosshair target inspection.
- In-game control interface opened with O.
- Settings page and persistent ambient-sound toggle.
- Rare distant ambient sound events.
- Russian and English localization.
- GitHub Actions build artifact.

The story campaign, procedural generation, alternate dimension and Windows companion are not included in this test build yet.
