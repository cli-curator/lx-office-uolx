#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
LX 绘画办公内核 / LX Painting-Office Kernel
锚点图层 + 上下层 + 磁吸辅助线 + 两段式移动 + 代码视图标记 + 画家渲染。
Anchor layers + stacking + magnetic guides + two-stage move + code-view markup + painter rendering.
零排斥、不用流式排版：文字自由移动、重叠正常，Z 轴只管遮挡。
Zero repulsion, no flow typesetting: text moves freely, overlap is normal, Z only occludes.
坐标单位 1/100 mm（与 LX Office 一致）/ Units are 1/100 mm, same as LX Office.
MIT License. 无第三方依赖（PNG 需 Pillow，可选）/ No deps (PNG needs Pillow, optional).
"""
from __future__ import annotations
import html, json, re
from dataclasses import dataclass, field, asdict

MARGIN=1500            # 安全区 15mm / safe margin
SNAP_CAPTURE=320       # 磁吸捕获阈值 3.2mm / capture threshold
SNAP_RELEASE=560       # 磁吸释放阈值（滞回）/ release threshold (hysteresis)
FINE_VELOCITY=600.0    # px/s 以下精调 / below this: fine move
FINE_DAMPING=0.35      # 精调阻尼 / fine damping
EQUAL_GAP=500          # 等间距候选 5mm / equal-spacing candidate
A4=(21000,29700)

@dataclass
class Layer:
    """锚点图层 / Anchor layer. kind: text|image|shape|stroke|table|background"""
    id:str; kind:str="text"; text:str=""
    x:int=2000; y:int=2000; w:int=8000; h:int=1000; z:int=0
    size:int=140          # 1/10 pt / tenths of a point
    bold:bool=False; italic:bool=False; align:str="left"
    fill:str=""           # 背景色 #RRGGBB / background fill
    color:str="#111111"; hidden:bool=False; locked:bool=False
    ref:str=""            # 媒体/形状引用 / media or shape reference

@dataclass
class Page:
    w:int=A4[0]; h:int=A4[1]; layers:list=field(default_factory=list)
    def add(self,layer):
        if not self.layers or layer.z==0 and self.layers:
            layer.z=max([l.z for l in self.layers],default=-1)+1
        self.layers.append(layer); return layer
    def sorted(self):  # 画家顺序：自底向上 / painter order bottom->top
        return sorted(self.layers,key=lambda l:l.z)
    def move_z(self,layer_id,delta):
        ls=self.sorted(); i=[l.id for l in ls].index(layer_id)
        j=max(0,min(len(ls)-1,i+delta)); ls[i],ls[j]=ls[j],ls[i]
        for n,l in enumerate(ls): l.z=n
    def hit(self,x,y):  # 最上层命中 / topmost hit test
        for l in reversed(self.sorted()):
            if not l.hidden and l.x<=x<=l.x+l.w and l.y<=y<=l.y+l.h: return l
        return None
    def overlaps(self):  # 重叠只报告不阻止 / report overlap, never prevent it
        out=[]; ls=[l for l in self.sorted() if not l.hidden]
        for i,a in enumerate(ls):
            for b in ls[i+1:]:
                if a.x<b.x+b.w and b.x<a.x+a.w and a.y<b.y+b.h and b.y<a.y+a.h:
                    out.append((a.id,b.id))
        return out
    def to_json(self): return json.dumps({"w":self.w,"h":self.h,
        "layers":[asdict(l) for l in self.sorted()]},ensure_ascii=False,indent=1)

# ---- 磁吸辅助线 / Magnetic guides ----
def guides(page,others,bw,bh):
    """四维辅助线：安全区/页边中线 + 静止图层边缘中线基线 + 等间距。
    Four guide families: safe margin/page edges+centre, other layers'
    edges/centres/baseline, equal-spacing candidates."""
    gx=[MARGIN,page.w-MARGIN,page.w//2,0,page.w]
    gy=[MARGIN,page.h-MARGIN,page.h//2,0,page.h]
    for o in others:
        gx+=[o.x,o.x+o.w//2,o.x+o.w,o.x-bw-EQUAL_GAP,o.x+o.w+EQUAL_GAP]
        gy+=[o.y,o.y+o.h//2,o.y+o.h,o.y+o.h*4//5,o.y-bh-EQUAL_GAP,o.y+o.h+EQUAL_GAP]
    return gx,gy

def snap_box(page,x,y,w,h,others,capture=SNAP_CAPTURE,
             held_x=-1,held_y=-1,release=SNAP_RELEASE,fx_off=None,fy_off=None):
    """盒子磁吸（滞回）：左/中/右对竖线，上/中/下/基线对横线，阈值内最近捕获；
    已吸住的线须越过更大释放阈值才脱吸，形成停顿感。fx_off/fy_off 可传表格内部网格线偏移整组吸附。
    Sticky snap with hysteresis; pass table grid offsets to snap a table as one group.
    返回/Returns (nx,ny,guide_x,guide_y)，guide=-1 表示未吸 / -1 = no snap."""
    gx,gy=guides(page,others,w,h)
    fx=[x+o for o in (fx_off or [0,w//2,w])]
    fy=[y+o for o in (fy_off or [0,h//2,h,h*4//5])]
    def axis(pos,feats,lines,held):
        if held>=0:
            c=[held-f for f in feats if abs(held-f)<=release]
            if c: return pos+min(c,key=abs),held
        best=None
        for f in feats:
            for line in lines:
                d=line-f
                if abs(d)<=capture and (best is None or abs(d)<abs(best[0])):
                    best=(d,line)
        return (pos+best[0],best[1]) if best else (pos,-1)
    nx,guide_x=axis(x,fx,gx,held_x); ny,guide_y=axis(y,fy,gy,held_y)
    nx=max(0,min(page.w-w,nx)); ny=max(0,min(page.h-h,ny))
    return nx,ny,guide_x,guide_y

def two_stage_delta(delta,velocity_px_per_sec):
    """两段式移动：快甩粗调 1:1，慢移精调阻尼 0.35 消抖。
    Two-stage move: fast = coarse 1:1, slow = fine with 0.35 damping."""
    return delta if velocity_px_per_sec>FINE_VELOCITY else delta*FINE_DAMPING

# ---- 代码视图标记 / Code-view markup ----
_COLORS={"yellow":"#FFEB3B","lightblue":"#BBDEFB","pink":"#F8BBD0","green":"#C8E6C9",
         "orange":"#FFE0B2","gray":"#E0E0E0","red":"#FFCDD2","blue":"#90CAF9"}
def parse_code(src):
    """代码标记 -> 图层列表（自上而下排布锚点，之后自由拖动）。
    Markup -> layers laid out top-down, freely draggable afterwards.
    支持/Supports: = 标题 title, == 小标题, 正文, *加粗*, - 列表 list, + 编号 numbered,
    #align(center|right)[..], #text(size: Npt)[..], #highlight(fill: c)[..],
    #rect(fill: c)[..], #table(columns: N, [..], ..), #footnote[..], // 注释 comment.
    未知函数明示报错不假装 / Unknown functions are reported, never faked."""
    layers=[]; errors=[]; y=2000; num=0; n=0
    def add(text,size=140,bold=False,align="left",fill="",kind="text",h=None):
        nonlocal y,n; n+=1
        hh=h or max(700,int(size*5))
        layers.append(Layer(id=f"L{n}",kind=kind,text=text,x=2000,y=y,
            w=17000,h=hh,z=n,size=size,bold=bold,align=align,fill=fill))
        y+=hh+300
    for ln,raw in enumerate(src.replace("\r\n","\n").split("\n"),1):
        line=raw.strip()
        if not line: y+=400; continue
        if line.startswith("//"): continue
        m=re.match(r"#(highlight|rect)\(fill:\s*([A-Za-z]+|#[0-9A-Fa-f]{6})\)\[(.*)\]$",line)
        if m:
            fill=_COLORS.get(m.group(2).lower(),m.group(2))
            if not fill.startswith("#"): errors.append(f"line {ln}: unknown color {m.group(2)}"); continue
            add(m.group(3),fill=fill,kind="shape" if m.group(1)=="rect" else "text"); continue
        m=re.match(r"#align\((center|right|left)\)\[(.*)\]$",line)
        if m: add(m.group(2),align=m.group(1)); continue
        m=re.match(r"#text\(size:\s*([0-9.]+)pt\)\[(.*)\]$",line)
        if m: add(m.group(2),size=int(float(m.group(1))*10)); continue
        if line.startswith("#table("):
            cm=re.search(r"columns:\s*([0-9]+)",line); cols=int(cm.group(1)) if cm else 2
            cells=re.findall(r"\[([^\]]*)\]",line)
            if not cells: errors.append(f"line {ln}: table needs cells"); continue
            rows=[" | ".join(cells[i:i+cols]) for i in range(0,len(cells),cols)]
            add("\n".join(rows),kind="table",h=700*len(rows)); continue
        m=re.match(r"#footnote\[(.*)\]$",line)
        if m: add("¹ "+m.group(1),size=110); continue
        if line.startswith("#"):
            errors.append(f"line {ln}: unknown function {line.split('(')[0]} skipped"); continue
        lvl=len(line)-len(line.lstrip("="))
        if lvl and line[lvl:lvl+1]==" ":
            add(line[lvl+1:].strip(),size=[320,260,210,180,160,150][min(lvl,6)-1],bold=True); num=0; continue
        if line.startswith("- "): add("• "+line[2:]); continue
        if line.startswith("+ "): num+=1; add(f"{num}. "+line[2:]); continue
        add(line.replace("*",""),bold="*" in line)
    return layers,errors

# ---- 画家渲染 / Painter rendering ----
def render_html(page,title="LX Kernel Preview"):
    """自底向上合成 HTML 预览（绝对定位=锚点坐标）。/ Bottom-up HTML, absolute = anchor coords."""
    scale=3.0  # px per mm
    parts=[f"<!doctype html><meta charset=utf-8><title>{html.escape(title)}</title>",
      f"<div style='position:relative;width:{page.w/100*scale:.0f}px;height:{page.h/100*scale:.0f}px;"
      "background:#fff;border:1px solid #999;font-family:sans-serif'>"]
    for l in page.sorted():
        if l.hidden: continue
        style=(f"position:absolute;left:{l.x/100*scale:.0f}px;top:{l.y/100*scale:.0f}px;"
          f"width:{l.w/100*scale:.0f}px;min-height:{l.h/100*scale:.0f}px;z-index:{l.z};"
          f"font-size:{l.size/10*scale*0.35:.0f}px;text-align:{l.align};color:{l.color};"
          +("font-weight:bold;" if l.bold else "")+(f"background:{l.fill};" if l.fill else ""))
        parts.append(f"<div style='{style}'>{html.escape(l.text).replace(chr(10),'<br>')}</div>")
    parts.append("</div>"); return "\n".join(parts)

def render_svg(page):
    """自底向上合成 SVG。/ Bottom-up SVG rendering."""
    out=[f"<svg xmlns='http://www.w3.org/2000/svg' width='{page.w/100}mm' height='{page.h/100}mm' "
         f"viewBox='0 0 {page.w/100} {page.h/100}'><rect width='100%' height='100%' fill='white'/>"]
    for l in page.sorted():
        if l.hidden: continue
        if l.fill: out.append(f"<rect x='{l.x/100}' y='{l.y/100}' width='{l.w/100}' height='{l.h/100}' fill='{l.fill}'/>")
        anchor={"left":"start","center":"middle","right":"end"}[l.align]
        tx={"left":l.x/100,"center":(l.x+l.w/2)/100,"right":(l.x+l.w)/100}[l.align]
        for i,row in enumerate(l.text.split("\n")):
            out.append(f"<text x='{tx}' y='{(l.y+l.size*3.5)/100+i*l.size/28:.1f}' font-size='{l.size/28:.1f}' "
              f"text-anchor='{anchor}' fill='{l.color}'{' font-weight=\"bold\"' if l.bold else ''}>{html.escape(row)}</text>")
    out.append("</svg>"); return "\n".join(out)

def render_png(page,path,scale=3.0):
    """PNG 预览（需 Pillow）/ PNG preview (requires Pillow)."""
    from PIL import Image,ImageDraw
    img=Image.new("RGB",(int(page.w/100*scale),int(page.h/100*scale)),"white")
    d=ImageDraw.Draw(img)
    for l in page.sorted():
        if l.hidden: continue
        box=[l.x/100*scale,l.y/100*scale,(l.x+l.w)/100*scale,(l.y+l.h)/100*scale]
        if l.fill: d.rectangle(box,fill=l.fill)
        d.multiline_text((box[0]+4,box[1]+4),l.text,fill=l.color)
    img.save(path); return path

# ---- 中央表与共享逻辑 / Central tables & shared logic（统一指向，只登记一处）----
COLORS=_COLORS
FORMAT_META={  # 表驱动 x3 / table-driven x3
 ".uolx":("11031-7","UOLX","application/vnd.uol.document+oxps","RGB/ARGB",".otf"),
 ".uolm":("11032-8","UOLM","application/vnd.uol.macro-enabled+oxps","RGB/ARGB+sRGB",".ttf"),
 ".uolt":("11036-4","UOLT","application/vnd.uol.template+oxps","RGB/ARGB+sRGB",".otf")}
SERIAL={k:v[0] for k,v in FORMAT_META.items()}

# 全部格式版本编号中央登记 / All-format version & serial registry (labeling only, structure/brush unchanged)
ALL_FORMATS=[
 (".uotx","10031-1","1.5","10文档系 UOTX双套无XML"),
 (".uotx","10031-3","1.5","10文档系 UOTX/X双套XML完整说明"),
 (".uols","10034-8","1.0","10文档系 模板加宏对标dotm半流半声明"),
 (".uolx","11031-7","1.7","11办公绘画 无宏无附件矢量画笔"),
 (".uolm","11032-8","1.7","11办公绘画 只宏矢量画笔"),
 (".uolt","11036-4","1.7","11办公绘画 只附件矢量画笔"),
 (".part","12007-3","现行","12压缩加密 分卷合并校验"),
 (".micb","12007-9","现行","12压缩加密 加密封装")]
UOLS_SERIAL="10034-8"; UOLS_VERSION="1.0"
FORMAT_VERSION="1.7"  # 家族统一版本: .uolx/.uolm/.uolt 同升矢量画笔向2.0; .uols 独立分支不在此表
def beacon(ext):
    """双层魔数信标(中央登记) / Dual-magic beacon, one place only. 旧 LX1.5 信标仍可读(解析只认标签前缀)。"""
    serial,tag,mime,colors,_f=FORMAT_META[ext]
    return f"\n%{tag}-LX{FORMAT_VERSION}-WEIF-OXPS {mime} {colors} {serial}\n".encode()
def index_line(ext):
    """载荷索引行(中央登记) / Payload index line."""
    serial,tag,mime,colors,_f=FORMAT_META[ext]
    return f"LXIDX1 {ext} {serial} 格式{FORMAT_VERSION}矢量画笔 办公绘画格式 / office-drawing format {mime}\n".encode()
def sha256_hex(b):
    import hashlib; return hashlib.sha256(b).hexdigest()
def capability_error(ext,names):
    """能力强校验中央判定 / Central capability check. 返回错误串或 None。"""
    rules={".uolx":(("macro/","attach/"),".uolx 不许宏或附件 / .uolx must not contain macros or attachments"),
           ".uolm":(("attach/",),".uolm 不许附件 / .uolm must not contain attachments"),
           ".uolt":(("macro/",),".uolt 不许宏 / .uolt must not contain macros")}
    if ext in rules:
        bad,msg=rules[ext]
        if any(n.startswith(bad) for n in names): return msg
    return None
def normalize_state(state):
    """真实 LX 导出状态归一化 / Normalize real LX export state.
    pages[].boxes(1/100mm,kind数字,ref带|fmt:) 与 SDK layers(mm) 统一。"""
    if not isinstance(state,dict): return [],210,297
    if isinstance(state.get("layers"),list):
        p=state.get("page") or {}; return state["layers"],float(p.get("w_mm",210)),float(p.get("h_mm",297))
    pages=state.get("pages") or []
    if not pages: return [],210,297
    kinds={0:"text",1:"image",2:"shape",3:"table"}
    out=[]; pw=pages[0].get("w",21000)/100; ph=pages[0].get("h",29700)/100
    for pi,page in enumerate(pages):
        for zi,b in enumerate(page.get("boxes") or []):
            ref=str(b.get("ref","")).split("|fmt:")[0]
            style=int(b.get("style",0) or 0)
            out.append({"kind":kinds.get(b.get("kind"),str(b.get("kind","text"))),
              "text":b.get("text",""),"x_mm":b.get("x",0)/100,"y_mm":b.get("y",0)/100,
              "w_mm":b.get("w",0)/100,"h_mm":b.get("h",0)/100,
              "font_pt":(b.get("font",140) or 140)/10,"bold":bool(style&1),
              "align":"center" if style&64 else "right" if style&128 else "left",
              "ref":ref,"page":pi+1,"z":zi,"hidden":bool(style&16)})
    return out,pw,ph
def layers_to_dicts(layers):
    """内核图层 -> mm 字典图层（SDK 共用）/ Kernel layers -> mm dict layers."""
    return [{"kind":l.kind,"text":l.text,"x_mm":l.x/100,"y_mm":l.y/100,
             "w_mm":l.w/100,"h_mm":l.h/100,"font_pt":l.size/10,"bold":l.bold,
             "align":l.align,**({"fill":l.fill} if l.fill else {})} for l in layers]

def encode_brush_vector(pts,color=0xFF123A6D,width_units=120,box_w=8000,box_h=3000):
    """LX5.3 矢量笔画编码(LXV1,与 LX Office BrushVector 同格式) / Encode vector stroke.
    pts 相对盒左上角 1/100mm;三后缀共用同一载荷部件 media/brush-*.lxvec。"""
    out=bytearray(b"LXV1")+(color&0xffffffff).to_bytes(4,"big")
    def var(v):
        v=int(v)
        while True:
            b=v&0x7f; v>>=7
            if v: out.append(b|0x80)
            else: out.append(b); break
    def zig(v): var((v<<1)^(v>>31) if v>=0 else ((-v<<1)-1))
    var(width_units); var(box_w); var(box_h); var(len(pts))
    px=py=0
    for i,(x,y) in enumerate(pts):
        if i==0: var(x); var(y)
        else: zig(x-px); zig(y-py)
        px,py=x,y
    return bytes(out)
def decode_brush_vector(data):
    """LX5.3 家族统一矢量笔画解码 / Decode vector brush stroke (LXV1).
    返回 dict(color,width_units,box_w,box_h,pts相对盒左上角1/100mm)或 None(旧PNG走原路)。"""
    if not data or len(data)<=10 or data[:4]!=b"LXV1": return None
    color=int.from_bytes(data[4:8],"big"); pos=[8]
    def var():
        v=0;sh=0
        while pos[0]<len(data):
            b=data[pos[0]];pos[0]+=1;v|=(b&0x7f)<<sh
            if not b&0x80: break
            sh+=7
        return v
    def zig():
        v=var(); return (v>>1)^-(v&1)
    try:
        width,bw,bh,n=var(),var(),var(),var()
        pts=[];x=y=0
        for i in range(n):
            if i==0: x,y=var(),var()
            else: x+=zig();y+=zig()
            pts.append((x,y))
        return {"color":color,"width_units":width,"box_w":bw,"box_h":bh,"pts":pts} if pts else None
    except Exception:
        return None
def dict_layers_html(layers,title_line,pw=210,ph=297,scale=3.0,media=None):
    """字典图层画家渲染 HTML（预览/uols 共用）/ Shared dict-layer HTML painter."""
    divs=[]
    for i,l in enumerate(layers):
        if l.get("hidden"): continue
        g=lambda k,d: float(l.get(k,l.get(k[:-3],d)))
        ref=str(l.get("ref","")).split("|fmt:")[0].split("|fmt:")[0]
        pos=(f'position:absolute;left:{g("x_mm",20)*scale:.0f}px;top:{g("y_mm",20)*scale:.0f}px;'
          f'width:{g("w_mm",170)*scale:.0f}px;height:{g("h_mm",10)*scale:.0f}px;z-index:{i}')
        if media and ref in media and decode_brush_vector(media[ref]):
            vs=decode_brush_vector(media[ref]); c=vs["color"]
            pts=" ".join(f'{px/100*scale:.1f},{py/100*scale:.1f}' for px,py in vs["pts"])
            divs.append(f'<svg title="矢量笔画 / Vector stroke" style="{pos};overflow:visible">'
              f'<polyline points="{pts}" fill="none" stroke="#{c&0xffffff:06x}" '
              f'stroke-width="{max(1,vs["width_units"]/100*scale):.1f}" '
              f'stroke-linecap="round" stroke-linejoin="round"/></svg>'); continue
        if media and ref in media:
            import base64 as _b64
            mime="image/png" if ref.lower().endswith(".png") else "image/jpeg"
            divs.append(f'<img title="图层 {i+1} / Layer {i+1}" style="{pos}" '
              f'src="data:{mime};base64,{_b64.b64encode(media[ref]).decode()}">'); continue
        divs.append(f'<div title="图层 {i+1} / Layer {i+1}" style="{pos};'
          f'background:{l.get("fill") or "transparent"};font-size:{float(l.get("font_pt",l.get("size",14)))*1.35:.0f}px;'
          f'font-weight:{"700" if l.get("bold") in (True,"True") else "400"};'
          f'text-align:{l.get("align","left")};white-space:pre-wrap">'
          f'{html.escape(str(l.get("text",""))).replace(chr(10),"<br>")}</div>')
    return ("<!DOCTYPE html><html lang=\"zh\"><head><meta charset=\"utf-8\">"
      f"<title>{html.escape(title_line)}</title></head>"
      "<body style=\"background:#ddd;font-family:sans-serif\">"
      f"<p>{html.escape(title_line)}</p>"
      f'<div style="position:relative;background:#fff;margin:auto;box-shadow:0 2px 12px #999;'
      f'width:{pw*scale:.0f}px;height:{ph*scale:.0f}px;overflow:hidden">{"".join(divs)}</div>'
      "</body></html>")
def dict_layers_png(layers,out,pw=210,ph=297,scale=3.0,media=None):
    """字典图层 PNG 画家渲染（预览/uols 共用，需 Pillow）。"""
    from PIL import Image,ImageDraw,ImageFont
    import io as _io
    img=Image.new("RGB",(int(pw*scale),int(ph*scale)),"white"); d=ImageDraw.Draw(img,"RGBA")
    for l in layers:
        if l.get("hidden"): continue
        g=lambda k,dd: float(l.get(k,l.get(k[:-3],dd)))*scale
        x,y,w,h=g("x_mm",20),g("y_mm",20),g("w_mm",170),g("h_mm",10)
        if l.get("fill"): d.rectangle([x,y,x+w,y+h],fill=l["fill"])
        ref=str(l.get("ref","")).split("|fmt:")[0]
        if media and ref in media and decode_brush_vector(media[ref]):
            vs=decode_brush_vector(media[ref]); c=vs["color"]
            rgba=((c>>16)&255,(c>>8)&255,c&255,(c>>24)&255)
            pts=[(x+px/100*scale,y+py/100*scale) for px,py in vs["pts"]]
            wd=max(1,int(vs["width_units"]/100*scale))
            if len(pts)==1: d.ellipse([pts[0][0]-wd/2,pts[0][1]-wd/2,pts[0][0]+wd/2,pts[0][1]+wd/2],fill=rgba)
            else: d.line(pts,fill=rgba,width=wd,joint="curve")
            continue
        if media and ref in media:
            try:
                pic=Image.open(_io.BytesIO(media[ref])).convert("RGBA")
                pic=pic.resize((max(1,int(w)),max(1,int(h)))); img.paste(pic,(int(x),int(y)),pic); continue
            except Exception: pass
        size=max(10,int(float(l.get("font_pt",l.get("size",14)))*1.35))
        font=None
        for _fp in ("/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc",
                    "/usr/share/fonts/truetype/noto/NotoSansCJK-Regular.ttc",
                    "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"):
            try: font=ImageFont.truetype(_fp,size); break
            except Exception: pass
        if font is None: font=ImageFont.load_default()
        d.multiline_text((x,y),str(l.get("text","")),fill="#111",font=font)
    img.save(out); return out
def load_kernel():
    return None

def self_test():
    page=Page(); layers,errors=parse_code(
      "= 标题 Title\n#highlight(fill: yellow)[重点 1280]\n- 列表 item\n"
      "#table(columns: 2, [项目], [数量], [苹果], [3])\n#unknown()")
    for l in layers: page.layers.append(l)
    assert not errors or len(errors)==1, errors
    assert layers[1].fill=="#FFEB3B" and layers[3].kind=="table"
    nx,ny,gx,gy=snap_box(page,1750,3000,4000,1000,[])
    assert nx==1500 and gx==1500,(nx,gx)          # 吸安全区 / snaps to safe margin
    nx,_,gx,_=snap_box(page,1900,3000,4000,1000,[],held_x=1500)
    assert nx==1500 and gx==1500                    # 滞回保持 / hysteresis holds
    assert two_stage_delta(10,900)==10 and abs(two_stage_delta(10,100)-3.5)<1e-9
    page.move_z(layers[0].id,1); assert page.sorted()[1].id==layers[0].id
    assert page.hit(2100,layers[1].y+100) is not None
    assert "<div" in render_html(page) and "<svg" in render_svg(page)
    _pts=[(100,200),(900,500),(2000,300),(3500,1200)]
    _vs=decode_brush_vector(encode_brush_vector(_pts,0xFF1FA8A0,150,8000,3000))
    assert _vs["pts"]==_pts and _vs["width_units"]==150,_vs
    assert all(b"-LX1.7-WEIF" in beacon(e) for e in FORMAT_META)
    print(f"kernel self-test PASS layers={len(layers)} errors={errors} overlaps={page.overlaps()}")
    return True

if __name__=="__main__":
    self_test()
