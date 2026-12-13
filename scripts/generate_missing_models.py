"""Generate the missing plain-JSON model wrappers for the 26.4 Fabric port.

Maps the current runtime reference IDs (used by AllPartialModels and the
blockstates) onto existing hand-authored source models in
src/main/resources. One file per object; thin wrapper JSONs only.

Loader-based models that the current bake pipeline cannot resolve
(porting_lib obj / composite: valve_handle parent, nixie_tube) are skipped
and listed as skipped.
"""

import json
from pathlib import Path

BLOCK_DIR = Path("src/main/resources/assets/create/models/block")
ITEM_DIR = Path("src/main/resources/assets/create/models/item")

RARE_NAMES = [
    "creeper", "darcy", "evan", "jinx", "kryppers",
    "simi", "starlotte", "thunder", "up", "vector",
]

# id -> (parent, textures) ; parent paths are resource ids
WRAPPER_MODELS = {}

# cogwheel / large cogwheel / shafts: existing flat models
WRAPPER_MODELS["block/cogwheel/block"] = ("block/cogwheel", {})
WRAPPER_MODELS["block/cogwheel/shaft"] = ("block/cogwheel_shaft", {})
WRAPPER_MODELS["block/cogwheel/shaftless"] = ("block/cogwheel_shaftless", {})
WRAPPER_MODELS["block/cogwheel/shaftless_cull"] = ("block/cogwheel/shaftless", {})
WRAPPER_MODELS["block/large_cogwheel/shaftless"] = ("block/large_cogwheel_shaftless", {})
WRAPPER_MODELS["block/encased_shaft/shaft"] = ("block/shaft", {})
WRAPPER_MODELS["block/encased_shaft/shaft_half"] = ("block/shaft_half", {})
WRAPPER_MODELS["block/encased_shaft/metal_girder_shaft"] = ("block/metal_girder_encased_shaft/block", {})
WRAPPER_MODELS["block/belt/pulley"] = ("block/belt_pulley", {})

# belt casings: existing belt_casing/* geometry models
CASING_MAP = {
    "casing_start": "horizontal_start",
    "casing_middle": "horizontal_middle",
    "casing_end": "horizontal_end",
    "casing_start_vertical": "sideways_start",
    "casing_middle_vertical": "sideways_middle",
    "casing_middle_vertical_pulley": "sideways_pulley",
    "casing_end_vertical": "sideways_end",
    "casing_diagonal_start": "diagonal_start",
    "casing_diagonal_middle": "diagonal_middle",
    "casing_diagonal_end": "diagonal_end",
}
for ref, source in CASING_MAP.items():
    WRAPPER_MODELS[f"block/belt/{ref}"] = (f"block/belt_casing/{source}", {})

# gantry shaft variants: parent = non-generated gantry base, texture override
GANTRY_TEXTURES = {
    False: {False: "create:block/gantry_shaft", True: "create:block/gantry_shaft_flipped"},
    True: {False: "create:block/gantry_shaft_powered", True: "create:block/gantry_shaft_powered_flipped"},
}
for part in ("single", "start", "middle", "end"):
    for powered in (False, True):
        for flipped in (False, True):
            if not (powered or flipped):
                continue
            suffix = ("_powered" if powered else "") + ("_flipped" if flipped else "")
            WRAPPER_MODELS[f"block/gantry_shaft_{part}{suffix}"] = (
                f"block/gantry_shaft/block_{part}",
                {"2": GANTRY_TEXTURES[powered][flipped]},
            )

# valve handles: same shape as the generated per-colour wrappers
for color in (
    "black", "blue", "brown", "copper", "cyan", "gray", "green",
    "light_blue", "light_gray", "lime", "magenta", "orange", "pink",
    "purple", "red", "white", "yellow",
):
    WRAPPER_MODELS[f"block/{color}_valve_handle"] = (
        "block/valve_handle",
        {"3": f"create:block/valve_handle/valve_handle_{color}"},
    )

# sliding doors: single-half proxy (blockstates use top/bottom separately)
for door in ("brass_door", "train_door", "framed_glass_door"):
    WRAPPER_MODELS[f"block/{door}/block"] = (f"block/{door}/block_top", {})

# rare packages: thin wrappers over custom_12x10 with rare texture
for name in RARE_NAMES:
    WRAPPER_MODELS[f"item/rare_{name}_package"] = (
        "item/package/custom_12x10",
        {"2": f"create:item/package/rare_{name}"},
    )

SKIPPED = [
    # nixie_tube composites are handled by convert_porting_lib_models.py
    # (flatten) and the tube/tube_single wrappers added in r114.
    "block/nixie_tube/tube",
    "block/nixie_tube/tube_single",
]


def write_model(path: Path, parent: str, textures: dict) -> Path:
    payload = {"parent": f"create:{parent}"}
    if textures:
        payload["textures"] = textures
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(payload, indent="\t") + "\n", encoding="utf-8")
    return path


def main() -> None:
    written = 0
    for ref_id, (parent, textures) in WRAPPER_MODELS.items():
        if ref_id.startswith("block/"):
            target = BLOCK_DIR / (ref_id[len("block/"):] + ".json")
        else:
            target = ITEM_DIR / (ref_id[len("item/"):] + ".json")
        path = write_model(target, parent, textures)
        written += 1
        print(f"  {path}")
    print(f"written={written} skipped={len(SKIPPED)}")
    for skipped in SKIPPED:
        print(f"  skipped: {skipped}")


if __name__ == "__main__":
    main()