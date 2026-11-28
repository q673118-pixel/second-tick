# SECOND TICK

**Minecraft Java 26.3 · Fabric · V0.1**

An experimental atmospheric horror mod focused on impossible openings and spatial anomalies.

## Install the test build

1. Use Minecraft Java 26.3 with Java 25.
2. Install Fabric Loader 0.20.1 and Fabric API 0.167.0+26.3.
3. Download the JAR from the latest successful Build SECOND TICK workflow run.
4. Put the JAR in the instance's mods folder.

## Build

The project targets Java 25, Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.167.0+26.3, Fabric Loom 1.19-SNAPSHOT and Gradle 9.8.2.

A build runs automatically on every push to main. Open the Actions tab, select Build SECOND TICK, and download the artifact named second-tick-0.1.0-minecraft-26.3.

## First-version test

Create a separate creative test world with cheats enabled. Build a solid wall at least two blocks high.

Commands:

| Command | Description |
|---|---|
| /secondtick help | Show the command list |
| /secondtick version | Show mod and game target |
| /secondtick anomaly list | List implemented anomaly types |
| /secondtick anomaly place | Turn the wall block you are looking at and the block above it into a passable two-block-high slit |
| /secondtick anomaly place 16 | Same, with a 16-block raycast distance |
| /secondtick anomaly remove | Remove the targeted slit blocks |

The first prototype deliberately replaces two wall blocks. Removing a slippage leaves an opening, so restore the wall manually. Use a disposable test world.

## Languages

- English (en_us)
- Russian (ru_ru)

Minecraft selects the language using the client's language setting.

## Current V0.1 scope

- Fabric mod initialization for Minecraft 26.3.
- Registered, non-colliding slippage block with horizontal wall orientation.
- Two-block-high anomaly placement and removal commands.
- Placement particles and spatial sound.
- Russian and English command/block localization.
- GitHub Actions build artifact.

This is the first playable systems prototype, not the finished story release. Dreamspaces, procedural anomaly generation, advanced portal rendering, story progression, and the Windows companion are not part of this initial build.
