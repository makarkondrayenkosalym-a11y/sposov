# Vought Powers

A Minecraft Forge 1.20.1 superpower roguelike mod themed around the Vought/Compound V concept.

## Target environment

- Minecraft **1.20.1**
- Minecraft Forge **47.2.0**
- Java **17**
- Mod ID: `voughtpowers`

## Current playable foundation

- Personal power timer and random choice for each player.
- Normally two cards; configured rare events can show three.
- Rare Vought-style hero packages, each with a separate drawback attached to every included power.
- Latest 15 chosen cards are retained. The oldest card and all of its effects are removed when a 16th is chosen.
- Server-authoritative ability activation and side-effect checks for multiplayer.
- Saved player profiles using Forge capabilities.
- Vought-inspired serum selection screen and subject profile.

The starter catalog is currently an initial set of implemented powers, not the promised final 500+ library. The project is structured for expansion.

## Controls

- **V** — open your subject profile.
- **G** — cycle through unlocked active abilities.
- **R** — activate the currently selected active ability.

## Commands

- `/powers open` — open a selection immediately.
- `/powers list` — list your retained selection cards.
- `/powers clear` — clear your profile.
- `/powers interval <seconds>` — set the server selection interval (operator only; 10–3600).

Default interval: **40 seconds**.

## Install / multiplayer

The JAR must be installed in the `mods` folder on the client and on the server. Everyone connecting to the server needs the same Forge version and mod JAR. Player powers, timers, selection validation and effects are handled server-side.

## Build

Every push to `main` starts the GitHub Actions workflow **Build Forge Mod**. After a successful run, download the artifact named `voughtpowers-forge-1.20.1` from the workflow run.

See [docs/BUILD_AND_PLAY.md](docs/BUILD_AND_PLAY.md) for more details.
