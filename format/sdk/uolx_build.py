#!/usr/bin/env python3
"""LX 构建脚本引擎 SDK / LX build-script engine SDK.

把代码视图标记或图层 JSON 构建为 .uolx/.uolm/.uolt 双套文件。
Build code-view markup or layer JSON into .uolx/.uolm/.uolt dual-suite files.

用法 / Usage:
  python3 uolx_build.py demo.uolx-code -o demo.uolx
  python3 uolx_build.py layers.json -o demo.uolm --macro batch.uolmacro
  python3 uolx_build.py layers.json -o demo.uolt --attach readme.txt

能力强校验 / Strict capabilities:
  .uolx 无宏无附件；.uolm 只宏；.uolt 只附件。宏绝不自动执行。
  .uolx: no macros/attachments; .uolm: macros only; .uolt: attachments only.
  Macros are never executed by this SDK.
"""
import argparse, hashlib, io, json, re, sys, zipfile
from pathlib import Path

META = {
    ".uolx": ("11031-7", "UOLX", "application/vnd.uol.document+oxps", "RGB/ARGB", ".otf"),
    ".uolm": ("11032-8", "UOLM", "application/vnd.uol.macro-enabled+oxps", "RGB/ARGB+sRGB", ".ttf"),
    ".uolt": ("11036-4", "UOLT", "application/vnd.uol.template+oxps", "RGB/ARGB+sRGB", ".otf"),
}
COLORS = {"yellow": "#FFD54F", "lightblue": "#BBDEFB", "pink": "#F8BBD0",
          "green": "#C8E6C9", "orange": "#FFE0B2", "gray": "#E0E0E0",
          "red": "#FFCDD2", "blue": "#90CAF9"}

def esc_pdf(text):
    return text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")

def pdf_suite(title, layers):
    """最小 PDF 套 / Minimal PDF suite (A4, text lines in layer order)."""
    lines, y = [], 800
    for layer in layers:
        text = str(layer.get("text", "")).strip()
        if not text:
            continue
        size = max(8, min(48, float(layer.get("font_pt", 14))))
        safe = esc_pdf(text.encode("latin-1", "replace").decode("latin-1"))
        lines.append(f"BT /F1 {size:.0f} Tf 48 {y:.0f} Td ({safe}) Tj ET")
        y -= max(18, size + 8)
        if y < 48:
            break
    stream = "\n".join(lines).encode("latin-1", "replace")
    objs = [
        b"<< /Type /Catalog /Pages 2 0 R >>",
        b"<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
        b"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
        b"/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>",
        b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
        b"<< /Length " + str(len(stream)).encode() + b" >>\nstream\n" + stream + b"\nendstream",
    ]
    out, offsets = bytearray(b"%PDF-1.7\n%LX office-drawing\n"), []
    for i, body in enumerate(objs, 1):
        offsets.append(len(out))
        out += f"{i} 0 obj\n".encode() + body + b"\nendobj\n"
    xref = len(out)
    out += f"xref\n0 {len(objs)+1}\n0000000000 65535 f \n".encode()
    for off in offsets:
        out += f"{off:010d} 00000 n \n".encode()
    out += (f"trailer\n<< /Size {len(objs)+1} /Root 1 0 R >>\n"
            f"startxref\n{xref}\n%%EOF\n").encode()
    return bytes(out)

def parse_code(src):
    """代码标记 -> 图层 / Code markup -> anchored layers. 坐标 mm。"""
    layers, y, num = [], 18.0, 0
    def add(text, font=14, bold=False, align="left", fill=None, kind="text", h=9):
        nonlocal y
        x = 20.0 if align == "left" else 55.0 if align == "center" else 120.0
        layer = {"kind": kind, "text": text, "x_mm": x, "y_mm": round(y, 1),
                 "w_mm": 170.0 if align == "left" else 100.0, "h_mm": h,
                 "font_pt": font, "bold": bold, "align": align}
        if fill:
            layer["fill"] = COLORS.get(fill, fill)
        layers.append(layer); y += h + 3
    for raw in src.splitlines():
        line = raw.strip()
        if not line or line.startswith("//"):
            continue
        m = re.match(r"#(?:highlight|rect)\(fill:\s*([#\w]+)\)\[(.*)\]$", line)
        if m:
            add(m.group(2), fill=m.group(1), h=12); continue
        m = re.match(r"#align\((center|right|left)\)\[(.*)\]$", line)
        if m:
            add(m.group(2), align=m.group(1)); continue
        m = re.match(r"#text\(size:\s*([0-9.]+)pt\)\[(.*)\]$", line)
        if m:
            add(m.group(2), font=float(m.group(1)), h=max(12, float(m.group(1)) * 0.55)); continue
        m = re.match(r"#table\(columns:\s*(\d+),(.*)\)$", line)
        if m:
            cells = re.findall(r"\[([^\]]*)\]", m.group(2))
            cols = max(1, int(m.group(1)))
            rows = [" | ".join(cells[i:i+cols]) for i in range(0, len(cells), cols)]
            add("\n".join(rows), kind="table", h=max(14, len(rows) * 8)); continue
        if line.startswith("#footnote[") and line.endswith("]"):
            add("1 " + line[10:-1], font=10); continue
        if line.startswith("== "):
            add(line[3:], font=20, bold=True, h=13); continue
        if line.startswith("= "):
            add(line[2:], font=28, bold=True, h=17); continue
        if line.startswith("- "):
            add("• " + line[2:]); continue
        if line.startswith("+ "):
            num += 1; add(f"{num}. {line[2:]}"); continue
        add(line.replace("*", ""), bold="*" in line)
    return layers

def build(src_path, out_path, macro=None, attachments=(), font=None):
    ext = Path(out_path).suffix.lower()
    if ext not in META:
        raise SystemExit(f"不支持的后缀 / Unsupported extension: {ext}")
    if macro and ext != ".uolm":
        raise SystemExit(".uolx/.uolt 不许宏 / Macros are only allowed in .uolm")
    if attachments and ext != ".uolt":
        raise SystemExit(".uolx/.uolm 不许附件 / Attachments are only allowed in .uolt")
    raw = Path(src_path).read_text(encoding="utf-8")
    if Path(src_path).suffix.lower() == ".json":
        state = json.loads(raw)
        layers = state.get("layers", [])
        title = state.get("title", "LX 文档 / LX document")
    else:
        layers, title = parse_code(raw), "LX 文档 / LX document"
        for layer in layers:
            if layer.get("font_pt", 0) >= 28:
                title = layer["text"]; break
    serial, tag, mime, colors, font_ext = META[ext]
    state = {"format": ext, "serial": serial, "title": title,
             "page": {"w_mm": 210, "h_mm": 297}, "layers": layers}
    parts = {
        "lx/index.bin": f"LXIDX1 {ext} {serial} 办公绘画格式 / office-drawing format {mime}\n".encode(),
        "lx/layers.bin": json.dumps(state, ensure_ascii=False, indent=1).encode(),
        "lx/palette.bin": f"调色板 / Palette {colors}\n".encode(),
        "fonts/deep-subset" + font_ext: (Path(font).read_bytes() if font
            else b"sample font placeholder / \xe6\xa0\xb7\xe5\x93\x81\xe5\xad\x97\xe4\xbd\x93\xe5\x8d\xa0\xe4\xbd\x8d\n"),
    }
    if ext != ".uolx":
        parts["color/srgb.icc"] = b"sample ICC placeholder / \xe6\xa0\xb7\xe5\x93\x81 ICC \xe5\x8d\xa0\xe4\xbd\x8d\n"
    if macro:
        parts["macro/batch.uolmacro"] = Path(macro).read_bytes()
    for item in attachments:
        parts["attach/" + Path(item).name] = Path(item).read_bytes()
    parts[".sha256"] = "".join(
        f"{hashlib.sha256(v).hexdigest()}  {k}\n" for k, v in parts.items()).encode()
    buf = io.BytesIO()
    with zipfile.ZipFile(buf, "w", zipfile.ZIP_DEFLATED) as z:
        for name, data in parts.items():
            z.writestr(name, data)
    beacon = f"\n%{tag}-LX1.5-WEIF-OXPS {mime} {colors} {serial}\n".encode()
    data = pdf_suite(title, layers) + beacon + buf.getvalue()
    Path(out_path).write_bytes(data)
    print(f"已构建 / Built: {out_path}  {len(data)} B  图层 / layers={len(layers)}  编号 / serial={serial}")
    return data

if __name__ == "__main__":
    ap = argparse.ArgumentParser(description="LX 构建引擎 / LX build engine")
    ap.add_argument("source", help="代码文件或图层 JSON / Code file or layer JSON")
    ap.add_argument("-o", "--output", required=True, help="输出 .uolx/.uolm/.uolt / Output file")
    ap.add_argument("--macro", help="仅 .uolm 宏文件 / Macro file, .uolm only")
    ap.add_argument("--attach", action="append", default=[], help="仅 .uolt 附件，可重复 / Attachment, .uolt only, repeatable")
    ap.add_argument("--font", help="子集字体文件 / Subset font file")
    a = ap.parse_args()
    build(a.source, a.output, a.macro, a.attach, a.font)
