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

SERIAL = {".uolx": "11031-7", ".uolm": "11032-8", ".uolt": "11036-4"}

def load(path):
    data = Path(path).read_bytes()
    ext = Path(path).suffix.lower()
    zpos = data.find(b"PK\x03\x04")
    if zpos < 0:
        raise SystemExit("未找到载荷 / Payload not found")
    z = zipfile.ZipFile(io.BytesIO(data[zpos:]))
    names = z.namelist()
    # 强校验 / Strict capability validation
    if ext == ".uolx" and any(n.startswith(("macro/", "attach/")) for n in names):
        raise SystemExit(".uolx 不许宏或附件 / .uolx must not contain macros or attachments")
    if ext == ".uolm" and any(n.startswith("attach/") for n in names):
        raise SystemExit(".uolm 不许附件 / .uolm must not contain attachments")
    if ext == ".uolt" and any(n.startswith("macro/") for n in names):
        raise SystemExit(".uolt 不许宏 / .uolt must not contain macros")
    if ".sha256" in names:
        for line in z.read(".sha256").decode("utf-8", "replace").splitlines():
            digest, _, name = line.partition("  ")
            if name in names and hashlib.sha256(z.read(name)).hexdigest() != digest:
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

def render_html(path, out):
    ext, state, names, media = load(path)
    page = state.get("page") or {}
    pw, ph = float(page.get("w_mm", 210)), float(page.get("h_mm", 297))
    scale = 3.0  # px per mm
    title = html.escape(str(state.get("title", Path(path).name)))
    divs = []
    for i, layer in enumerate(layers_of(state)):
        if layer.get("hidden"):
            continue
        x = float(layer.get("x_mm", layer.get("x", 20))) * scale
        y = float(layer.get("y_mm", layer.get("y", 20))) * scale
        w = float(layer.get("w_mm", layer.get("w", 170))) * scale
        h = float(layer.get("h_mm", layer.get("h", 10))) * scale
        fill = layer.get("fill") or "transparent"
        font = float(layer.get("font_pt", 14)) * 1.35
        weight = "700" if layer.get("bold") else "400"
        align = layer.get("align", "left")
        text = html.escape(str(layer.get("text", ""))).replace("\n", "<br>")
        ref = str(layer.get("ref", ""))
        if ref in media:
            mime = "image/png" if ref.lower().endswith(".png") else "image/jpeg"
            src = f"data:{mime};base64," + base64.b64encode(media[ref]).decode()
            text = f'<img src="{src}" style="width:100%;height:100%;object-fit:contain">'
        divs.append(
            f'<div title="图层 {i+1} / Layer {i+1}" style="position:absolute;'
            f'left:{x:.0f}px;top:{y:.0f}px;width:{w:.0f}px;min-height:{h:.0f}px;'
            f'background:{fill};font-size:{font:.0f}px;font-weight:{weight};'
            f'text-align:{align};white-space:pre-wrap">{text}</div>')
    doc = f"""<!DOCTYPE html><html lang="zh"><head><meta charset="utf-8">
<title>{title} · LX 预览 / LX Preview</title></head>
<body style="background:#ddd;font-family:sans-serif">
<p>{title} · {ext} · {SERIAL.get(ext,'')} · 办公绘画格式 / Office-drawing format ·
图层 / Layers: {len(layers_of(state))} · 部件 / Parts: {len(names)}</p>
<div style="position:relative;background:#fff;margin:auto;box-shadow:0 2px 12px #999;
width:{pw*scale:.0f}px;height:{ph*scale:.0f}px;overflow:hidden">{''.join(divs)}</div>
</body></html>"""
    Path(out).write_text(doc, encoding="utf-8")
    print(f"HTML 预览 / HTML preview: {out}  图层 / layers={len(layers_of(state))}")
    return state

def render_png(path, out):
    try:
        from PIL import Image, ImageDraw, ImageFont
    except ImportError:
        print("未装 Pillow，跳过 PNG / Pillow not installed, PNG skipped")
        return False
    ext, state, names, media = load(path)
    page = state.get("page") or {}
    scale = 3.0
    img = Image.new("RGB", (int(float(page.get("w_mm", 210)) * scale),
                            int(float(page.get("h_mm", 297)) * scale)), "white")
    draw = ImageDraw.Draw(img, "RGBA")
    for layer in layers_of(state):
        if layer.get("hidden"):
            continue
        x = float(layer.get("x_mm", layer.get("x", 20))) * scale
        y = float(layer.get("y_mm", layer.get("y", 20))) * scale
        w = float(layer.get("w_mm", layer.get("w", 170))) * scale
        h = float(layer.get("h_mm", layer.get("h", 10))) * scale
        if layer.get("fill"):
            draw.rectangle([x, y, x + w, y + h], fill=layer["fill"])
        ref = str(layer.get("ref", ""))
        if ref in media:
            try:
                pic = Image.open(io.BytesIO(media[ref])).convert("RGBA")
                pic.thumbnail((max(1, int(w)), max(1, int(h))))
                img.paste(pic, (int(x), int(y)), pic)
                continue
            except Exception:
                pass
        size = max(10, int(float(layer.get("font_pt", 14)) * 1.35))
        try:
            font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", size)
        except Exception:
            font = ImageFont.load_default()
        draw.multiline_text((x, y), str(layer.get("text", "")), fill="#111", font=font)
    img.save(out)
    print(f"PNG 预览 / PNG preview: {out}  {img.width}x{img.height}")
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
