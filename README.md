# Vought Powers

A multiplayer superpower roguelike mod for **Minecraft Forge 1.20.1**, built around the fictional Vought / Compound V laboratory theme.

## Target environment

- Minecraft **1.20.1**
- Minecraft Forge **47.2.0**
- Java **17**
- Mod ID: `voughtpowers`

## Current implemented foundation

- Independent personal serum timer and draft for every player.
- Normally two options; rare drafts can show three.
- Rare hero packages. Every power inside a package has its own drawback.
- Latest **15 chosen cards** are retained. The oldest card and every ability and side effect it owns are removed when a 16th card is accepted.
- Server-authoritative ability activation, cooldowns and side-effect checks.
- Per-player Forge capability data, including pending choice drafts, saved in player data.
- Vought-style serum selection screen, vanilla item sprites, animated scan accents, responsive cards, profile screen and HUD.
- Server commands for interval changes and operator-only forced test rolls.
- GitHub Actions catalogue consistency check and Forge JAR build.

The current starter catalogue contains **36 implemented standalone abilities and 14 rare hero packages**. This is a working starter set, not the final 500+ ability target. Ability definitions and runtime handlers are separated so the catalogue can be expanded without replacing the multiplayer core.

## Controls

- **V** — open your Vought subject profile.
- **G** — cycle through unlocked active abilities.
- **R** — activate the currently selected active ability.

Controls can be rebound in Minecraft's Controls menu.

## Commands

- `/powers list` — list your retained selection cards and archetype.
- `/powers clear` — clear your own profile.
- `/powers interval <seconds>` — change the server interval (operator only; 10–3600).
- `/powers open` — force a test draft (operator only; an existing pending draft is re-opened, never replaced).
- `/powers help` — list commands.

Default interval: **40 seconds**.

## Install / multiplayer

Install the same mod JAR on the client and on the dedicated server. Everyone connecting must use the same Minecraft 1.20.1, Forge 47.2.x and mod JAR version. Player profiles, timers, pending drafts, ability activation and side effects are handled server-side.

## Build

Every push to `main` starts GitHub Actions. The workflow first runs a static catalogue consistency check, then builds the Forge mod. After a successful run, download the artifact named `voughtpowers-forge-1.20.1`.

See [docs/BUILD_AND_PLAY.md](docs/BUILD_AND_PLAY.md) for details.
