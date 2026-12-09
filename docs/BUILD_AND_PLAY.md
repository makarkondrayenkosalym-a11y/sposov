# Vought Powers — build and play

## Target environment

- Minecraft 1.20.1
- Minecraft Forge 47.2.0 (47.2.x)
- Java 17
- Mod ID: `voughtpowers`

## Build

Every push to `main` starts the GitHub Actions workflow **Build Forge Mod**.

The workflow:
1. Checks that every catalogue ability has an active or passive runtime implementation.
2. Checks that every referenced drawback has a server-side handler and display label.
3. Runs the Forge Gradle build.
4. Uploads the built JAR as `voughtpowers-forge-1.20.1`.

Open the successful workflow run and download its artifact ZIP. The Forge mod JAR is inside that archive.

## Install

Install the same Forge 1.20.1 / 47.2.x build on the client and on the dedicated server. Put the JAR into the `mods` folder on both sides, then restart. Every player connecting to the server needs the same mod JAR.

## Controls

- **V** — open the Vought subject profile (latest 15 selections, subject type, side-effect summary and next-choice timer).
- **G** — cycle through unlocked active abilities.
- **R** — activate the currently selected active ability.

Key bindings can be changed in Minecraft's Controls menu. Active ability requests are validated on the server.

## Commands

- `/powers list` — list your retained selection cards and current archetype.
- `/powers clear` — clear your own profile.
- `/powers interval <seconds>` — change the server interval (operator only; 10–3600).
- `/powers open` — force a test draft (operator only). If a draft is already pending, it is re-sent rather than rerolled.
- `/powers help` — list commands.

Default interval is 40 seconds. Selection cards and timers are personal to each player. The profile keeps the latest 15 selection cards; removing the oldest card also removes all powers and drawbacks belonging to that card. A hero package occupies one selection slot, and each component ability has its own side effect.

## Multiplayer and persistence

Player profiles, timer ticks, pending offer cards, offer validation, active ability requests and gameplay effects are server-authoritative. The player's pending draft is serialized with their Forge capability, so reconnecting or restarting the server does not silently generate a different pair of choices. The same mod JAR must be installed on the server and every connecting client.

## Current development status

The current starter catalogue has 36 implemented standalone abilities and 14 rare hero packages. It is not yet the final 500+ ability release. The code is organized into data, engine, networking, client GUI, player persistence and command modules so the catalogue can grow without rewriting the multiplayer core.
