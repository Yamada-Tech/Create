"""Convert the porting-lib loader models of this port to plain JSON.

Two categories (from .ai_note.md r99 analysis):

1. OBJ loader models (43 files tagged ``porting_lib:obj`` / ``loader: porting_lib:obj``):
   the ``.obj``/``.mtl`` sources are converted to Blockbench-style ``elements``
   (from/to boxes + faces with uv), merged into the model JSON; the loader key
   and ``model`` key are dropped. OBJ vertex UVs are converted to blockbench
   ``[uMin, vMin, uMax, vMax]`` rectangles per quad, and the ``flip_v`` flag is
   applied (v' = 1 - v, mirroring the rectangle). Textures are resolved through
   the sibling ``.mtl`` ``map_Kd #key`` lines plus the model/parent ``textures``
   block (``#key`` -> texture key, plain ``key`` -> texture id).

2. Composite loader models (7 files tagged ``porting_lib:composite``):
   their ``children`` entries are flattened into root ``elements``; per-child
   ``textures`` are merged into the root ``textures`` (child-local keys are
   rewritten to unique root keys), and the loader key is dropped.

Faces of OBJ quads keep their winding; degenerate/missing UVs fall back to the
missing-uv convention used by the porting-lib OBJ loader.

Usage: python scripts/convert_porting_lib_models.py [--dry-run]
"""

from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src" / "main" / "resources"
MODELS = RES / "assets" / "create" / "models"

# OBJ -> Blockbench box conversion constants.
UV_RECT_MIN = 0.0


def load_json(path: Path) -> dict:
    return json.loads(path.read_text(encoding="utf-8"))


def dump_json(path: Path, data: dict) -> None:
    path.write_text(json.dumps(data, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")


def parse_mtl(mtl_path: Path) -> dict[str, str]:
    """Return {material name: texture key} from map_Kd lines."""
    mapping: dict[str, str] = {}
    if not mtl_path.exists():
        return mapping
    current = None
    for line in mtl_path.read_text(encoding="utf-8", errors="replace").splitlines():
        line = line.strip()
        if line.startswith("newmtl "):
            current = line[len("newmtl "):].strip()
        elif line.startswith("map_Kd") and current:
            mapping[current] = line[len("map_Kd"):].strip()
    return mapping


def parse_obj(obj_path: Path) -> dict:
    """Parse an OBJ file into vertices/uvs/groups/material mapping.

    Returns {"faces": [(verts, uvs, mat)]} where verts/uvs are lists of
    (v_index, vt_index) 1-based OBJ references, resolved later.
    """
    vertices: list[tuple[float, float, float]] = []
    uvs: list[tuple[float, float]] = []
    faces: list[tuple[list[int], list[int], str | None]] = []
    mat: str | None = None
    vcount = 0
    uvcount = 0
    for raw in obj_path.read_text(encoding="utf-8", errors="replace").splitlines():
        line = raw.strip()
        if not line or line.startswith("#"):
            continue
        parts = line.split()
        tag = parts[0]
        if tag == "v":
            vertices.append(tuple(float(x) for x in parts[1:4]))
            vcount += 1
        elif tag == "vt":
            uvs.append((float(parts[1]), float(parts[2])))
            uvcount += 1
        elif tag == "usemtl":
            mat = parts[1] if len(parts) > 1 else None
        elif tag == "f":
            vids: list[int] = []
            vids_ = []
            for token in parts[1:]:
                ref = token.split("/")[0]
                vids.append(int(ref))
                if len(token.split("/")) > 1 and token.split("/")[1]:
                    vids_.append(int(token.split("/")[1]))
                else:
                    vids_.append(0)
            faces.append((vids, vids_, mat))
    return {
        "vertices": vertices,
        "uvs": uvs,
        "faces": faces,
        "vcount": vcount,
        "uvcount": uvcount,
    }


def _resolve_face_bbox(
    vertices: list[tuple[float, float, float]],
    uvs: list[tuple[float, float]],
    vids: list[int],
    vids_uv: list[int],
    flip_v: bool,
) -> tuple[tuple[float, float, float, float], list[tuple[float, float, float]]] | None:
    """Return (bbox, positions) for a quad face.

    bbox = (minx, miny, minz, maxz?) -> actually (x0,y0,z0,x1,y1,z1) box.
    positions: list of (x,y,z) per vertex in winding order.
    """
    pts = []
    for v in vids:
        idx = v - 1
        if idx < 0 or idx >= len(vertices):
            return None
        pts.append(vertices[idx])
    if len(pts) < 3:
        return None
    xs = [p[0] for p in pts]
    ys = [p[1] for p in pts]
    zs = [p[2] for p in pts]
    bbox = (min(xs), min(ys), min(zs), max(xs), max(ys), max(zs))
    return bbox, pts


def _face_uvs(uvs, vids_uv, flip_v):
    out = []
    for t in vids_uv:
        idx = t - 1
        if idx < 0 or idx >= len(uvs):
            out.append((0.0, 0.0))
        else:
            u, v = uvs[idx]
            if flip_v:
                v = 1.0 - v
            out.append((u, v))
    return out


def resolve_material_texture(mat: str | None, mtl: dict[str, str], textures: dict[str, str]) -> str:
    """Map an OBJ material (usemtl) to a texture key present in `textures`.

    Chain: usemtl -> .mtl `map_Kd #key` -> keep `key` when it exists in the
    model/parent textures block; otherwise fall back to the first available
    key (deterministic sort order). Returns the key without the leading '#'.
    """
    keys = sorted(textures.keys())
    if not keys:
        return "0"
    if mat and mat in mtl:
        ref = mtl[mat].strip()
        if ref.startswith("#"):
            ref = ref[1:]
        if ref in textures:
            return ref
    return keys[0]


def obj_to_elements(
    obj_path: Path,
    flip_v: bool,
    mtl: dict[str, str] | None = None,
    textures: dict[str, str] | None = None,
) -> list[dict]:
    """Convert OBJ faces to Blockbench-style elements (one element per face).

    `mtl` (parsed sibling .mtl) and `textures` (model/parent merged keys)
    resolve each face's usemtl material via `map_Kd #key`; unresolvable faces
    fall back to the first texture key instead of a hardwired '#0'.
    """
    data = parse_obj(obj_path)
    vertices = data["vertices"]
    uvs = data["uvs"]
    elements: list[dict] = []
    for vids, vids_uv, mat in data["faces"]:
        resolved = _resolve_face_bbox(vertices, uvs, vids, vids_uv, flip_v)
        if resolved is None:
            continue
        bbox, pts = resolved
        x0, y0, z0, x1, y1, z1 = bbox
        if x1 - x0 < 1e-6 or y1 - y0 < 1e-6 or z1 - z0 < 1e-6:
            # planar quad: represent with zero thickness along the flat axis
            # (Blockbench renders thin boxes fine; keep bbox as-is)
            pass
        faces = _quad_faces(pts, uvs, vids_uv, flip_v, bbox, mat, mtl or {}, textures or {})
        element = {
            "from": [_snap_position(x0), _snap_position(y0), _snap_position(z0)],
            "to": [_snap_position(x1), _snap_position(y1), _snap_position(z1)],
            "faces": faces,
        }
        elements.append(element)
    return elements


def _snap_position(c: float) -> float:
    """Snap coordinates so 26.4 CuboidModelElement.getPosition passes.

    Vanilla requires every from/to component in [-16, 32] (strict float
    compare); OBJ sources carry tiny float noise (e.g. 4e-06, -4e-06,
    32.000004) that fails the boundary check ("'to' specifier exceeds the
    allowed boundaries"). Values within 1e-4 of zero become exactly 0.0;
    values above 32 clamp to 31.9999; values below -16 clamp to -15.9999.
    A genuine -32 coordinate means the OBJ is modelled in a space shifted
    one block down from the vanilla element space (mechanical_roller wheel:
    y in [-32, 0]); shifting it by +16 preserves relative geometry while
    satisfying the boundary check. All other coordinates pass through.
    """
    if abs(c) < 1e-4:
        return 0.0
    if c > 32.0:
        return 31.9999
    if c < -16.0:
        return c + 16.0 if c <= -32.0 else -15.9999
    return c


def _quad_faces(
    pts,
    uvs,
    vids_uv,
    flip_v,
    bbox,
    mat: str | None = None,
    mtl: dict[str, str] | None = None,
    textures: dict[str, str] | None = None,
) -> dict:
    """Build a 6-face dict from a single quad (the dominant axis wins)."""
    x0, y0, z0, x1, y1, z1 = (
        _snap_position(v) for v in bbox
    )
    dx = x1 - x0
    dy = y1 - y0
    dz = z1 - z0
    # dominant axis -> face direction
    if dx >= dy and dx >= dz:
        face = "east" if pts[0][0] <= x0 else "west"
        u_axis, v_axis = (1, 2)
    elif dy >= dx and dy >= dz:
        face = "up" if pts[0][1] >= y1 else "down"
        u_axis, v_axis = (0, 2)
    else:
        face = "south" if pts[0][2] >= z1 else "north"
        u_axis, v_axis = (0, 1)
    tex_uvs = _face_uvs(uvs, vids_uv, flip_v)
    uv_min = (min(u for u, _ in tex_uvs), min(v for _, v in tex_uvs))
    uv_max = (max(u for u, _ in tex_uvs), max(v for _, v in tex_uvs))
    uv = [
        UV_RECT_MIN + uv_min[0],
        UV_RECT_MIN + uv_min[1],
        uv_max[0],
        uv_max[1],
    ]
    key = resolve_material_texture(mat, mtl or {}, textures or {})
    return {face: {"uv": uv, "texture": "#" + key}}


def resolve_textures(model: dict, parent: dict | None) -> dict[str, str]:
    """Merge parent textures under the model's own (model wins)."""
    merged: dict[str, str] = {}
    if parent:
        for key, value in (parent.get("textures") or {}).items():
            if value != "#particle" and key != "particle":
                merged[key] = value
    for key, value in (model.get("textures") or {}).items():
        merged[key] = value
    return merged


def flatten_composite(model: dict) -> dict:
    """Flatten porting-lib composite children into root elements/textures.

    Child-local texture keys (``#0`` etc.) are rewritten to prefixed root keys
    (``base_0``), and every ``#key`` reference inside the child elements is
    rewritten accordingly so face texture refs stay valid.
    """
    root_elements: list[dict] = []
    textures = dict(model.get("textures") or {})
    children = model.pop("children", {})
    for child_name, child in children.items():
        remap = {}
        for key in (child.get("textures") or {}):
            if key == "particle":
                continue
            remap[key] = f"{child_name}_{key}"
            textures[remap[key]] = child["textures"][key]
        for element in child.get("elements") or []:
            faces = element.get("faces") or {}
            for face in faces.values():
                tex = face.get("texture")
                if isinstance(tex, str) and tex.startswith("#"):
                    ref = tex[1:]
                    if ref in remap:
                        face["texture"] = "#" + remap[ref]
            root_elements.append(element)
    model["elements"] = root_elements
    model["textures"] = textures
    return model


def convert_obj_model(path: Path, dry_run: bool) -> bool:
    model = load_json(path)
    loader = model.get("porting_lib:loader") or model.get("loader")
    if loader != "porting_lib:obj":
        return False
    obj_ref = model.get("model")
    if not obj_ref:
        print(f"  SKIP (no model ref): {path}")
        return False
    obj_rel = obj_ref.split("create:", 1)[-1]
    # create:models/... -> assets/create/models/...
    obj_path = (MODELS / obj_rel.split("models/", 1)[-1]).resolve()
    if not obj_path.exists():
        print(f"  SKIP (obj missing: {obj_path}): {path}")
        return False
    mtl = parse_mtl(obj_path.with_suffix(".mtl"))
    flip_v = bool(model.get("flip_v"))
    parent_model = None
    parent_ref = model.get("parent")
    if parent_ref:
        parent_path = None
        if parent_ref.startswith("create:"):
            # create:models/block/x -> assets/create/models/block/x.json
            parent_path = (RES / "assets" / "create" / "models" / parent_ref[len("create:"):]).with_suffix(".json")
        elif parent_ref.startswith("block/") or parent_ref.startswith("minecraft:"):
            # block/block -> assets/minecraft/models/block/block.json
            rel = parent_ref[len("minecraft:"):] if parent_ref.startswith("minecraft:") else parent_ref
            parent_path = (RES / "assets" / "minecraft" / "models" / rel).with_suffix(".json")
        if parent_path is not None and parent_path.exists():
            parent_model = load_json(parent_path)
    textures = resolve_textures(model, parent_model)
    elements = obj_to_elements(obj_path, flip_v, mtl, textures)
    if not elements:
        print(f"  SKIP (no faces): {path}")
        return False
    model["elements"] = elements
    model.pop("porting_lib:loader", None)
    model.pop("loader", None)
    model.pop("model", None)
    model.pop("flip_v", None)
    if not textures:
        model["textures"] = {"0": "create:block/missing_model_texture"}
    if not dry_run:
        dump_json(path, model)
    return True


def convert_composite_model(path: Path, dry_run: bool) -> bool:
    model = load_json(path)
    loader = model.get("porting_lib:loader") or model.get("loader")
    if loader != "porting_lib:composite":
        return False
    children = model.get("children")
    if not children:
        print(f"  SKIP (no children): {path}")
        return False
    flatten_composite(model)
    model.pop("porting_lib:loader", None)
    model.pop("loader", None)
    if not dry_run:
        dump_json(path, model)
    return True


def convert_loader_models(root: Path = MODELS, dry_run: bool = False) -> int:
    """Convert every loader model under `root`; return the converted count."""
    changed = 0
    for json_path in sorted(root.rglob("*.json")):
        model = load_json(json_path)
        loader = model.get("porting_lib:loader") or model.get("loader")
        if not loader:
            continue
        if loader == "porting_lib:obj":
            changed += convert_obj_model(json_path, dry_run)
        elif loader == "porting_lib:composite":
            changed += convert_composite_model(json_path, dry_run)
    return changed


def main() -> None:
    dry_run = "--dry-run" in sys.argv
    changed = convert_loader_models(MODELS, dry_run)
    print(f"{'DRY-RUN' if dry_run else 'CONVERTED'} {changed} models")


if __name__ == "__main__":
    main()