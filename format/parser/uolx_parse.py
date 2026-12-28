#!/usr/bin/env python3
"""解析 .uolx/.uolm/.uolt 双套文件 / Parse .uolx/.uolm/.uolt dual-suite files.
用法 / Usage: python3 uolx_parse.py file.uolx [--list]
只读解析，不执行宏 / Read-only parsing; macros are never executed.
"""
import sys,zipfile,io,hashlib,json
SERIAL={'.uolx':'11031-7','.uolm':'11032-8','.uolt':'11036-4'}
def parse(path):
    data=open(path,'rb').read(); ext='.'+path.rsplit('.',1)[-1].lower()
    print(f"文件 / File: {path}\n后缀 / Extension: {ext}  编号 / Serial: {SERIAL.get(ext,'未知/unknown')}  大小 / Size: {len(data)} B")
    print("PDF 魔数 / PDF magic:",data[:5])
    for tag in [b'UOLX-',b'UOLM-',b'UOLT-']:
        i=data.find(tag)
        if i>=0: print("信标 / Beacon:",data[max(0,i-2):data.find(b'\n',i)].decode('ascii','replace'))
    zpos=data.find(b'PK\x03\x04')
    if zpos<0: print("未找到载荷 ZIP / Payload ZIP not found"); return 1
    z=zipfile.ZipFile(io.BytesIO(data[zpos:]))
    for n in z.namelist():
        b=z.read(n); print(f"{n}\t{len(b)} B\tsha256={hashlib.sha256(b).hexdigest()[:16]}…")
    if 'lx/layers.bin' in z.namelist():
        try:
            state=json.loads(z.read('lx/layers.bin').decode('utf-8'))
            print("图层状态键 / Layer-state keys:",list(state)[:20])
        except Exception as e: print("图层状态非 JSON 或已封装 / Layer state is not plain JSON:",e)
    return 0
if __name__=='__main__':
    if len(sys.argv)<2: print(__doc__); raise SystemExit(2)
    raise SystemExit(parse(sys.argv[1]))
