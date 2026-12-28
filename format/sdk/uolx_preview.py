#!/usr/bin/env python3
"""LX 独立预览引擎 / LX standalone preview engine.

解析 .uolx/.uolm/.uolt 载荷图层，按上下层渲染 HTML 预览；
装有 Pillow 时同时渲染 PNG。宏绝不执行，附件只列名不打开。
Parse payload layers and render an HTML preview in stacking order;
render PNG too when Pillow is available. Macros are never executed.

用法 / Usage:
  python3 uolx_preview.py demo.uolx -o demo.html --png demo.png
"""
import argparse, base64, hashlib, html, io, json, zipfile
from pathlib import Path

# 统一指向中央内核 / Point to the central kernel (one implementation)
import sys as _sys
from pathlib import Path as _P
for _c in (_P(__file__).resolve().parents[2]/"kernel",_P(__file__).resolve().parents[1]/"kernel",
           _P(__file__).resolve().parent/"kernel",_P(__file__).resolve().parent):
    if (_c/"lx_kernel.py").exists(): _sys.path.insert(0,str(_c)); break
import lx_kernel as K

SERIAL=K.SERIAL  # 中央表

def load(path):
    data = Path(path).read_bytes()
    ext = Path(path).suffix.lower()
    zpos = data.find(b"PK\x03\x04")
    if zpos < 0:
        raise SystemExit("未找到载荷 / Payload not found")
    z = zipfile.ZipFile(io.BytesIO(data[zpos:]))
    names = z.namelist()
    err=K.capability_error(ext,names)  # 中央能力校验
    if err: raise SystemExit(err)
    if ".sha256" in names:
        for line in z.read(".sha256").decode("utf-8","replace").splitlines():
            digest,_,name=line.partition("  ")
            if name in names and K.sha256_hex(z.read(name))!=digest:
                raise SystemExit(f"哈希不一致 / Hash mismatch: {name}")
    state = {}
    if "lx/layers.bin" in names:
        try:
            state = json.loads(z.read("lx/layers.bin").decode("utf-8"))
        except Exception:
            state = {"layers": [], "note": "图层状态非 JSON / Layer state is not plain JSON"}
    media = {n: z.read(n) for n in names if n.startswith("media/")}
    return ext, state, names, media

def layers_of(state):
    layers = state.get("layers") or state.get("boxes") or []
    return layers if isinstance(layers, list) else []

def render_html(path,out):
    ext,state,names,media=load(path)
    page=state.get("page") or {}
    title=str(state.get("title",Path(path).name))
    line=f"{title} · {ext} · {SERIAL.get(ext,'')} · 办公绘画格式 / Office-drawing format · 图层 / Layers: {len(layers_of(state))} · 部件 / Parts: {len(names)}"
    doc=K.dict_layers_html(layers_of(state),line,float(page.get("w_mm",210)),float(page.get("h_mm",297)))
    Path(out).write_text(doc,encoding="utf-8")
    print(f"HTML 预览 / HTML preview: {out}  图层 / layers={len(layers_of(state))}")
    return state

def render_png(path,out):
    try:
        ext,state,names,media=load(path)
        page=state.get("page") or {}
        K.dict_layers_png(layers_of(state),out,float(page.get("w_mm",210)),float(page.get("h_mm",297)),media=media)
    except ImportError:
        print("未装 Pillow，跳过 PNG / Pillow not installed, PNG skipped"); return False
    print(f"PNG 预览 / PNG preview: {out}")
    return True

if __name__ == "__main__":
    ap = argparse.ArgumentParser(description="LX 预览引擎 / LX preview engine")
    ap.add_argument("file", help=".uolx/.uolm/.uolt 文件 / Input file")
    ap.add_argument("-o", "--output", required=True, help="HTML 预览输出 / HTML output")
    ap.add_argument("--png", help="PNG 预览输出（需 Pillow）/ PNG output (needs Pillow)")
    a = ap.parse_args()
    render_html(a.file, a.output)
    if a.png:
        render_png(a.file, a.png)
