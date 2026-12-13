"""Verify converted porting-lib models: every face #key resolves in textures."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MODELS = ROOT / "src" / "main" / "resources" / "assets" / "create" / "models"

paths = [
    "block/mechanical_roller/wheel.json",
    "block/valve_handle.json",
    "block/water_wheel/wheel.json",
    "block/blaze_burner/flame.json",
    "block/track/tie.json",
    "block/blaze_burner/block.json",
    "block/flywheel/block.json",
    "block/nixie_tube/block.json",
    "block/display_link/block.json",
]

def all_converted() -> list[str]:
    """Every model JSON under models/block that still carries no porting loader key."""
    out = []
    for p in sorted(MODELS.rglob("*.json")):
        try:
            d = json.loads(p.read_text(encoding="utf-8"))
        except Exception:
            continue
        loader = d.get("porting_lib:loader") or d.get("loader")
        if loader:
            continue  # unconverted loader model
        out.append(str(p.relative_to(MODELS)))
    return out
def load_model(p: Path) -> dict:
    return json.loads(p.read_text(encoding="utf-8"))


def resolve_ref(ref: str) -> Path | None:
    if ref.startswith("create:"):
        return (MODELS / ref[len("create:"):]).with_suffix(".json")
    if ref.startswith("block/"):
        # vanilla block models: not shipped in this repo's resources;
        # parent chain stops here (textures are merged from parents found above)
        return None
    return None


def merged_textures(model: dict) -> dict[str, str]:
    """Resolve parent chain and merge textures (child wins), like vanilla."""
    tex: dict[str, str] = {}
    seen: set[str] = set()
    ref = model.get("parent")
    while ref and ref not in seen:
        seen.add(ref)
        p = resolve_ref(ref)
        if p is None or not p.exists():
            break
        cur = load_model(p)
        tex.update(cur.get("textures") or {})
        ref = cur.get("parent")
    tex.update(model.get("textures") or {})
    return tex


def check_bounds(d: dict) -> list[tuple[int, str, float]]:
    """26.4 CuboidModelElement.getPosition requires from/to in [-16, 32]."""
    out = []
    for i, e in enumerate(d.get("elements") or []):
        for k in ("from", "to"):
            v = e.get(k)
            if not isinstance(v, list):
                continue
            for c in v:
                if isinstance(c, (int, float)) and (c < -16.0 or c > 32.0):
                    out.append((i, k, float(c)))
    return out


def scan_all(rels: list[str]) -> int:
    """Scan every model for missing files, out-of-bounds coords and dangling refs."""
    bad = 0
    for rel in rels:
        p = MODELS / rel
        if not p.exists():
            print("MISSING FILE", rel.encode("ascii", "replace"))
            bad += 1
            continue
        d = load_model(p)
        bounds = check_bounds(d)
        if bounds:
            bad += 1
            print("OUT-OF-BOUNDS", rel, "| count", len(bounds), "| first", bounds[:3])
        tex = set(merged_textures(d).keys())
        used = set()
        for e in d.get("elements") or []:
            for f in (e.get("faces") or {}).values():
                t = f.get("texture")
                used.add(t[1:] if isinstance(t, str) and t.startswith("#") else str(t))
        dangling = sorted(used - tex)
        if dangling:
            bad += 1
            print("DANGLING", rel, "| tex", sorted(tex), "| used", sorted(used), "| dangling", dangling)
    return bad


def main() -> None:
    rels = paths + all_converted()
    bad = scan_all(rels)
    print("SCANNED", len(rels), "BAD", bad)


if __name__ == "__main__":
    main()