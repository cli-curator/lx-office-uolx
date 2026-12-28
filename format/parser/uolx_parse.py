#!/usr/bin/env python3
"""解析 .uolx/.uolm/.uolt 双套文件 / Parse .uolx/.uolm/.uolt dual-suite files.
用法 / Usage: python3 uolx_parse.py file.uolx [--list]
只读解析，不执行宏 / Read-only parsing; macros are never executed.
"""
import sys,zipfile,io,json,re

# 统一指向中央内核 / Point to the central kernel (one implementation)
import sys as _sys
from pathlib import Path as _P
for _c in (_P(__file__).resolve().parents[2]/"kernel",_P(__file__).resolve().parents[1]/"kernel",
           _P(__file__).resolve().parent/"kernel",_P(__file__).resolve().parent):
    if (_c/"lx_kernel.py").exists(): _sys.path.insert(0,str(_c)); break
import lx_kernel as K
SERIAL=K.SERIAL
def parse(path):
    data=open(path,'rb').read(); ext='.'+path.rsplit('.',1)[-1].lower()
    print(f"文件 / File: {path}\n后缀 / Extension: {ext}  编号 / Serial: {SERIAL.get(ext,'未知/unknown')}  大小 / Size: {len(data)} B")
    print("PDF 魔数 / PDF magic:",data[:5])
    m=re.search(rb'-LX([0-9]+\.[0-9]+)-WEIF',data[:8192])
    print("格式版本 / Format version:",m.group(1).decode() if m else "旧版未登记 / legacy unmarked","(家族现行 / family current:",K.FORMAT_VERSION+")")
    for tag in [b'UOLX-',b'UOLM-',b'UOLT-']:
        i=data.find(tag)
        if i>=0: print("信标 / Beacon:",data[max(0,i-2):data.find(b'\n',i)].decode('ascii','replace'))
    zpos=data.find(b'PK\x03\x04')
    if zpos<0: print("未找到载荷 ZIP / Payload ZIP not found"); return 1
    z=zipfile.ZipFile(io.BytesIO(data[zpos:]))
    for n in z.namelist():
        b=z.read(n); print(f"{n}\t{len(b)} B\tsha256={K.sha256_hex(b)[:16]}…")
    if 'lx/layers.bin' in z.namelist():
        try:
            state=json.loads(z.read('lx/layers.bin').decode('utf-8'))
            layers,pw,ph=K.normalize_state(state)
            print(f"页面 / Page: {pw}x{ph}mm  图层 / Layers: {len(layers)}")
            for i,l in enumerate(layers,1):
                print(f"  {i}. {l['kind']} x={l['x_mm']} y={l['y_mm']} w={l['w_mm']} h={l['h_mm']} text={l.get('text','')!r} ref={l.get('ref','')}")
        except Exception as e: print("图层状态非 JSON 或已封装 / Layer state is not plain JSON:",e)
    return 0
if __name__=='__main__':
    if len(sys.argv)<2: print(__doc__); raise SystemExit(2)
    raise SystemExit(parse(sys.argv[1]))
