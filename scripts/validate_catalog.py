#!/usr/bin/env python3
"""Static consistency checks for the Vought Powers catalogue and runtime."""

from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "src/main/java/com/makarkondrayenkosalym/voughtpowers"


def read(relative: str) -> str:
    file_path = ROOT / relative
    if not file_path.is_file():
        raise SystemExit(f"ERROR: required file is missing: {relative}")
    return file_path.read_text(encoding="utf-8")


catalog = read("src/main/java/com/makarkondrayenkosalym/voughtpowers/data/PowerCatalog.java")
engine = read("src/main/java/com/makarkondrayenkosalym/voughtpowers/engine/PowerEngine.java")
events = read("src/main/java/com/makarkondrayenkosalym/voughtpowers/event/PowerEvents.java")
power_text = read("src/main/java/com/makarkondrayenkosalym/voughtpowers/client/PowerText.java")
client_state = read("src/main/java/com/makarkondrayenkosalym/voughtpowers/client/ClientPowerState.java")
data = read("src/main/java/com/makarkondrayenkosalym/voughtpowers/data/PowerData.java")
runtime = read("src/main/java/com/makarkondrayenkosalym/voughtpowers/data/PowerRuntime.java")
config = read("src/main/java/com/makarkondrayenkosalym/voughtpowers/config/VoughtConfig.java")

errors: list[str] = []

# Standalone abilities and their individual side effects.
individual_matches = re.findall(
    r'one\("([^"]+)".*?PowerRarity\.\w+,\s*"([^"]+)"\)', catalog
)
individual_abilities = {ability for ability, _ in individual_matches}
drawbacks = {drawback for _, drawback in individual_matches}

# Bundles are single selection cards but contain several individually paired effects.
kit_effects = re.findall(
    r'new PowerEffect\("([^"]+)",\s*"([^"]+)"\)', catalog
)
all_abilities = individual_abilities | {ability for ability, _ in kit_effects}
drawbacks |= {drawback for _, drawback in kit_effects}
kit_ids = set(re.findall(r'new PowerOffer\("(kit_[^"]+)"', catalog))

active_block_match = re.search(
    r'ACTIVE_ABILITIES\s*=\s*Set\.of\((.*?)\);', engine, re.S
)
active_ids = set(re.findall(r'"([^"]+)"', active_block_match.group(1))) if active_block_match else set()
client_active_match = re.search(
    r'ACTIVE_IDS\s*=\s*Set\.of\((.*?)\);', client_state, re.S
)
client_active_ids = set(re.findall(r'"([^"]+)"', client_active_match.group(1))) if client_active_match else set()

flight_block = engine.split("private static void applyFlight", 1)[-1].split(
    "private static void applyPassives", 1
)[0]
passive_block = engine.split("private static void applyPassives", 1)[-1].split(
    "private static void applyDrawbacks", 1
)[0]

for ability in sorted(all_abilities):
    active_is_implemented = ability in active_ids and f'case "{ability}"' in engine
    passive_is_implemented = f'"{ability}"' in flight_block or f'"{ability}"' in passive_block
    if not (active_is_implemented or passive_is_implemented):
        errors.append(f"Ability has no server implementation: {ability}")

for ability in sorted(active_ids):
    if ability not in all_abilities:
        errors.append(f"Server active ability is not in the catalogue: {ability}")

if active_ids != client_active_ids:
    missing_client = sorted(active_ids - client_active_ids)
    extra_client = sorted(client_active_ids - active_ids)
    errors.append(
        f"Client/server active ability lists differ (missing client={missing_client}, "
        f"extra client={extra_client})"
    )

for drawback in sorted(drawbacks):
    if f'hasDrawback("{drawback}")' not in engine and f'hasDrawback("{drawback}")' not in events:
        errors.append(f"Drawback has no server-side handler: {drawback}")
    if f'Map.entry("{drawback}"' not in power_text:
        errors.append(f"Drawback has no display label: {drawback}")

for ability in sorted(all_abilities):
    if f'Map.entry("{ability}"' not in power_text:
        errors.append(f"Ability has no display label: {ability}")

# Persistence, choice cardinality and the 15-card rolling window are core invariants.
if '"PendingOffers"' not in data or "pendingOffers()" not in runtime:
    errors.append("Pending serum drafts are not persisted and restored through player data.")
if 'defineInRange("maxSelections", 15, 0, 500)' not in config:
    errors.append("The server config must support 15 by default, 0 for unlimited, and values up to 500.")
if "trimToConfiguredLimit()" not in data or "if (limit <= 0) return;" not in data:
    errors.append("PowerData does not correctly support the configurable/unlimited selection limit.")
commands = read("src/main/java/com/makarkondrayenkosalym/voughtpowers/command/PowerCommands.java")
if "limitCommand()" not in commands or "IntegerArgumentType.integer(0, 500)" not in commands:
    errors.append("The /powers limit <0-500> command is missing or has the wrong range.")
if "random.nextDouble() < VoughtConfig.THREE_CHOICE_CHANCE.get() ? 3 : 2" not in catalog:
    errors.append("Draft generation must default to two options with a configured rare three-option event.")

for lang_file in (
    "src/main/resources/assets/voughtpowers/lang/ru_ru.json",
    "src/main/resources/assets/voughtpowers/lang/en_us.json",
):
    try:
        json.loads(read(lang_file))
    except json.JSONDecodeError as exc:
        errors.append(f"Invalid language JSON in {lang_file}: {exc}")

if not individual_abilities:
    errors.append("No standalone powers were found in PowerCatalog.")
if not kit_ids:
    errors.append("No hero packages were found in PowerCatalog.")

if errors:
    print("Vought catalogue validation FAILED:")
    for error in errors:
        print(f" - {error}")
    sys.exit(1)

print(
    "Vought catalogue validation passed: "
    f"{len(individual_abilities)} standalone abilities, "
    f"{len(kit_ids)} hero packages, {len(drawbacks)} distinct drawbacks; "
    "all labels and server handlers are present."
)
