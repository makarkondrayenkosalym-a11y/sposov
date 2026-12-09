# Vought Powers — build and play

## Target

- Minecraft 1.20.1
- Minecraft Forge 47.2.0
- Java 17
- Mod id: `voughtpowers`

## Build

Every push to `main` starts the GitHub Actions workflow **Build Forge Mod**.
When the workflow succeeds, open its run and download the artifact named
`voughtpowers-forge-1.20.1`. The JAR is inside the artifact archive.

## Install

Install the same Forge 1.20.1 build on the client and on the dedicated server.
Put the built JAR into the `mods` folder on both sides, then restart.
All players connecting to the server need the mod.

## Controls

- **V** — open the Vought subject profile.
- **R** — activate the first available active power in the current profile.
- **/powers open** — request a selection immediately.
- **/powers list** — list retained selections in chat.
- **/powers clear** — clear the player's profile.
- **/powers interval <seconds>** — change the server interval (operator, 10–3600).

The default selection interval is 40 seconds. Selection cards are personal to
each player. The profile keeps the latest 15 selection cards; removing the
oldest card also removes all powers and side effects belonging to that card.

## Current development milestone

This repository contains the first playable foundation: per-player capability
storage, timer/selection flow, a Vought-themed card GUI, a profile screen,
server-validated activation, a starter catalog, and the first gameplay
side effects. The catalog is intentionally expandable; it is not yet a
500-ability release.
