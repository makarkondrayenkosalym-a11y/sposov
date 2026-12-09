# Vought Powers — build and play

## Target environment

- Minecraft 1.20.1
- Minecraft Forge 47.2.0
- Java 17
- Mod ID: `voughtpowers`

## Build

Every push to `main` starts the GitHub Actions workflow **Build Forge Mod**.
When the workflow succeeds, open its run and download the artifact named
`voughtpowers-forge-1.20.1`. The JAR is inside the artifact archive.

## Install

Install the same Forge 1.20.1 build on the client and on the dedicated server.
Put the built JAR into the `mods` folder on both sides, then restart.
Every player connecting to the server needs the mod installed.

## Controls

- **V** — open the Vought subject profile (latest 15 selections and current archetype).
- **G** — cycle through unlocked active abilities.
- **R** — activate the currently selected active ability.

The in-game HUD shows the next selection countdown and the selected active ability.
Key bindings can be changed in Minecraft's Controls menu.

## Commands

- `/powers open` — request a selection immediately.
- `/powers list` — list your retained selection cards and archetype in chat.
- `/powers clear` — clear your profile.
- `/powers interval <seconds>` — change the server interval (operator only; 10–3600).
- `/powers help` — list commands.

The default interval is 40 seconds. Selection cards are personal to each player.
The profile keeps the latest 15 selection cards; removing the oldest card also
removes all powers and side effects belonging to that card. A hero package uses
one selection slot, and each component power has its own side effect.

## Multiplayer

Player data, offer validation, selection timers, active ability requests and
gameplay effects are server-authoritative. The same mod JAR must be installed
on the server and on every connecting client.

## Development status

This is the first playable foundation, not the final 500+ ability release.
The current starter catalog includes standalone abilities and rare themed
packages. The code is organized into data, engine, networking, client GUI,
player persistence and command modules so the catalog can grow without
rewriting the core.
