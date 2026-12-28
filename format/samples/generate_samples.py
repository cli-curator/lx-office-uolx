#!/usr/bin/env python3
"""生成最小样品 / Generate minimal samples. 需要 ../parser 同目录运行 / Run beside the parser if desired."""
import zipfile,io,json,os

# 统一指向中央内核 / Point to the central kernel (one implementation)
import sys as _sys
from pathlib import Path as _P
for _c in (_P(__file__).resolve().parents[2]/"kernel",_P(__file__).resolve().parents[1]/"kernel",
           _P(__file__).resolve().parent/"kernel",_P(__file__).resolve().parent):
    if (_c/"lx_kernel.py").exists(): _sys.path.insert(0,str(_c)); break
import lx_kernel as K

PDF=b"%PDF-1.7\n%LX sample\n1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 595 842]>>endobj\ntrailer<</Root 1 0 R>>\n%%EOF\n"
META=K.FORMAT_META
for ext,(serial,tag,mime,colors,font) in META.items():
    stroke=K.encode_brush_vector([(200,1500),(2500,300),(5000,1400),(7600,500)],0xFF1FA8A0,160,8000,2000)
    parts={'lx/index.bin':K.index_line(ext),
    'lx/layers.bin':json.dumps({'title':'样品 / Sample','format_version':K.FORMAT_VERSION,'layers':[{'kind':'text','text':'你好 LX / Hello LX','x_mm':20,'y_mm':20,'w_mm':80,'h_mm':10},{'kind':'image','text':'画笔笔画 / Brush stroke','x_mm':20,'y_mm':40,'w_mm':80,'h_mm':20,'ref':'media/brush-sample.lxvec'}]},ensure_ascii=False).encode(),
    'media/brush-sample.lxvec':stroke,
    'lx/palette.bin':f"调色板 / Palette {colors}\n".encode(),
    'fonts/deep-subset'+font:"sample font placeholder / 样品字体占位\n".encode()}
    if ext!='.uolx': parts['color/srgb.icc']="sample ICC placeholder / 样品 ICC 占位\n".encode()
    if ext=='.uolm': parts['macro/batch.uolmacro']="// sample macro, never auto-run / 样品宏，绝不自动执行\n".encode()
    if ext=='.uolt': parts['attach/readme.txt']="模板附件样品 / Template attachment sample\n".encode()
    parts['.sha256']=''.join(f"{K.sha256_hex(v)}  {k}\n" for k,v in parts.items()).encode()
    buf=io.BytesIO()
    with zipfile.ZipFile(buf,'w',zipfile.ZIP_DEFLATED) as z:
        for k,v in parts.items(): z.writestr(k,v)
    beacon=K.beacon(ext)
    open('sample'+ext,'wb').write(PDF+beacon+buf.getvalue())
    print('sample'+ext)
