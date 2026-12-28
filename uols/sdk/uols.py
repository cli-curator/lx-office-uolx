#!/usr/bin/env python3
"""LX .uols 模板加宏绘画办公格式 / template+macro painting-office format.
对标 .dotm，结构套 DOCX 家族 OPC/ZIP+XML+rels，与 .uolx 双层魔数区分。
编号预留待定 / Serial reserved, pending owner decision. 宏绝不自动执行。
"""
import argparse, hashlib, html, json, re, sys, zipfile
import xml.etree.ElementTree as ET
from xml.sax.saxutils import escape, quoteattr

NS={'ct':'http://schemas.openxmlformats.org/package/2006/content-types',
 'r':'http://schemas.openxmlformats.org/package/2006/relationships',
 'uol':'http://uol.org/uols/2026','cp':'http://schemas.openxmlformats.org/package/2006/metadata/core-properties',
 'dc':'http://purl.org/dc/elements/1.1/'}
for k,v in NS.items(): ET.register_namespace('' if k in('ct','r') else k,v)
MIME='application/vnd.uol.template-macro+xml+zip'
CT_MAIN='application/vnd.uol.template.main+xml'; CT_MACRO='application/vnd.uol.macro'
CT_TPL='application/vnd.uol.template+xml'; CT_EMB='application/vnd.uol.embedding'
def sha(b): return hashlib.sha256(b).hexdigest()
def xdecl(root): return b'<?xml version="1.0" encoding="UTF-8" standalone="yes"?>\n'+ET.tostring(root,encoding='utf-8',xml_declaration=False)

def layers_from_markup(src):
    out=[]; y=20.0
    for raw in src.splitlines():
        s=raw.strip()
        if not s or s.startswith('//'): continue
        kind='text'; size=14; bold=False; fill=''
        m=re.match(r'#(highlight|rect)\(fill:\s*([#\w]+)\)\[(.*)\]',s)
        if m: fill=m.group(2); s=m.group(3)
        elif s.startswith('= '): s=s[2:]; size=32; bold=True
        elif s.startswith('== '): s=s[3:]; size=22; bold=True
        elif s.startswith('- '): s='• '+s[2:]
        elif s.startswith('#table('):
            cells=re.findall(r'\[([^\]]*)\]',s); cm=re.search(r'columns:\s*(\d+)',s); cols=int(cm.group(1)) if cm else 2
            rows=[' | '.join(cells[i:i+cols]) for i in range(0,len(cells),cols)]; s='\n'.join(rows); kind='table'
        elif s.startswith('#align(center)['): s=s[14:-1]
        s=s.replace('*','')
        out.append({'id':f'L{len(out)+1}','kind':kind,'x':20,'y':round(y,1),'w':170,'h':12,'z':len(out)+1,
                    'text':s,'size':size,'bold':bold,'fill':fill,'locked':False,'placeholder':bool(re.search(r'\{\{.+?\}\}',s))})
        y+=14 if size<20 else 20
    return out

def build(src,out,macro='',attachments=(),title='LX Template 模板'):
    layers=layers_from_markup(src) if isinstance(src,str) else src
    parts={}
    # document.xml 锚点图层 / anchor layers
    doc=ET.Element(f"{{{NS['uol']}}}document",{'serial':'reserved','format':'uols','template':'true','macro':'true'})
    page=ET.SubElement(doc,f"{{{NS['uol']}}}page",{'widthMm':'210','heightMm':'297','ppi':'273','color':'ARGB'})
    for L in layers:
        el=ET.SubElement(page,f"{{{NS['uol']}}}layer",{k:str(L.get(k,'')) for k in('id','kind','x','y','w','h','z','size','bold','fill','locked','placeholder')})
        t=ET.SubElement(el,f"{{{NS['uol']}}}text"); t.text=L.get('text','')
    parts['uol/document.xml']=xdecl(doc)
    tpl=ET.Element(f"{{{NS['uol']}}}template",{'name':title,'masterLocked':'true'})
    for L in layers:
        if L.get('placeholder'):
            for name in re.findall(r'\{\{(.+?)\}\}',L['text']):
                ET.SubElement(tpl,f"{{{NS['uol']}}}field",{'name':name.strip(),'layer':L['id'],'required':'true'})
    ET.SubElement(tpl,f"{{{NS['uol']}}}editableRegion",{'name':'body','description':'模板可编辑区 / Editable region'})
    parts['uol/template.xml']=xdecl(tpl)
    styles=ET.Element(f"{{{NS['uol']}}}styles"); ET.SubElement(styles,f"{{{NS['uol']}}}style",{'id':'Normal','font':'LX Sans','size':'14'})
    parts['uol/styles.xml']=xdecl(styles)
    theme=ET.Element(f"{{{NS['uol']}}}theme",{'accent':'#1B6FA8','background':'#FFFFFF'})
    parts['uol/theme.xml']=xdecl(theme)
    if macro: parts['uol/macros/macroProject.uolmacro']=macro.encode()
    for name,data in attachments: parts[f'uol/embeddings/{name}']=data if isinstance(data,bytes) else data.encode()
    core=ET.Element(f"{{{NS['cp']}}}coreProperties")
    d=ET.SubElement(core,f"{{{NS['dc']}}}title"); d.text=title
    ET.SubElement(core,f"{{{NS['uol']}}}serial",{'status':'reserved-pending'})
    parts['docProps/core.xml']=xdecl(core)
    # rels
    rels=ET.Element(f"{{{NS['r']}}}Relationships"); rid=1
    def rel(typ,target,mode=None):
        nonlocal rid; a={'Id':f'rId{rid}','Type':typ,'Target':target}; rid+=1
        if mode:a['TargetMode']=mode
        ET.SubElement(rels,f"{{{NS['r']}}}Relationship",a)
    rel('http://uol.org/officeDocument','uol/document.xml'); rel('http://uol.org/template','uol/template.xml')
    rel('http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties','docProps/core.xml')
    if macro: rel('http://uol.org/macro','uol/macros/macroProject.uolmacro')
    for name,_ in attachments: rel('http://uol.org/embedding',f'uol/embeddings/{name}')
    parts['_rels/.rels']=xdecl(rels)
    # hashes manifest (OPC custom part)
    man=ET.Element(f"{{{NS['uol']}}}hashes")
    for n,b in sorted(parts.items()): ET.SubElement(man,f"{{{NS['uol']}}}part",{'name':n,'sha256':sha(b),'size':str(len(b))})
    parts['uol/hashes.xml']=xdecl(man)
    # content types last, cover all
    ct=ET.Element(f"{{{NS['ct']}}}Types")
    for ext,typ in [('rels','application/vnd.openxmlformats-package.relationships+xml'),('xml','application/xml'),('uolmacro',CT_MACRO),('txt','text/plain'),('bin','application/octet-stream')]:
        ET.SubElement(ct,f"{{{NS['ct']}}}Default",{'Extension':ext,'ContentType':typ})
    for part,typ in [('/uol/document.xml',CT_MAIN),('/uol/template.xml',CT_TPL)]:
        ET.SubElement(ct,f"{{{NS['ct']}}}Override",{'PartName':part,'ContentType':typ})
    for name,_ in attachments:
        ET.SubElement(ct,f"{{{NS['ct']}}}Override",{'PartName':f'/uol/embeddings/{name}','ContentType':CT_EMB})
    parts['[Content_Types].xml']=xdecl(ct)
    with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as z:
        for n,b in parts.items(): z.writestr(n,b)
    return {'file':out,'layers':len(layers),'parts':len(parts),'macro':bool(macro),'attachments':len(attachments)}

class Reject(Exception): pass
def parse(path):
    try: z=zipfile.ZipFile(path)
    except Exception as e: raise Reject(f'不是 OPC/ZIP 包 / Not an OPC/ZIP package: {e}')
    names=z.namelist()
    if names and z.read(names[0])[:4]==b'%PDF': raise Reject('这是双层魔数 .uolx 家族，不是 .uols OPC / Dual-magic file, not .uols OPC')
    for req in('[Content_Types].xml','_rels/.rels','uol/document.xml','uol/template.xml','uol/hashes.xml'):
        if req not in names: raise Reject(f'缺必需部件 / Missing required part: {req}')
    ct=ET.fromstring(z.read('[Content_Types].xml'))
    overrides={e.get('PartName'):e.get('ContentType') for e in ct.findall(f"{{{NS['ct']}}}Override")}
    if overrides.get('/uol/document.xml')!=CT_MAIN: raise Reject('主部件 ContentType 不符 / Main part content type mismatch')
    if overrides.get('/uol/template.xml')!=CT_TPL: raise Reject('模板部件 ContentType 不符 / Template part content type mismatch')
    rels=ET.fromstring(z.read('_rels/.rels'))
    targets={e.get('Target') for e in rels.findall(f"{{{NS['r']}}}Relationship")}
    macros=[n for n in names if n.startswith('uol/macros/')]
    embeds=[n for n in names if n.startswith('uol/embeddings/')]
    for n in macros+embeds:
        if n not in targets: raise Reject(f'未声明的宏/附件部件拒绝 / Undeclared macro/attachment rejected: {n}')
    for n in embeds:
        if overrides.get('/'+n)!=CT_EMB: raise Reject(f'附件 ContentType 未声明 / Attachment content type undeclared: {n}')
    man=ET.fromstring(z.read('uol/hashes.xml'))
    for e in man.findall(f"{{{NS['uol']}}}part"):
        n=e.get('name')
        if n not in names or sha(z.read(n))!=e.get('sha256'): raise Reject(f'哈希不符 / Hash mismatch: {n}')
    doc=ET.fromstring(z.read('uol/document.xml'))
    if doc.get('format')!='uols' or doc.get('template')!='true': raise Reject('document 模板标记不符 / Template flag mismatch')
    layers=[]
    for el in doc.iter(f"{{{NS['uol']}}}layer"):
        t=el.find(f"{{{NS['uol']}}}text"); d=dict(el.attrib); d['text']=t.text if t is not None and t.text else ''; layers.append(d)
    tpl=ET.fromstring(z.read('uol/template.xml'))
    fields=[e.get('name') for e in tpl.iter(f"{{{NS['uol']}}}field")]
    macro_text=z.read(macros[0]).decode('utf-8','replace') if macros else ''
    if re.search(r'(?im)^\s*(autoexec|onopen|autorun)\b',macro_text): raise Reject('宏含自动执行入口拒绝 / Auto-exec macro entry rejected')
    return {'format':'uols','serial':'reserved-pending','layers':layers,'fields':fields,
            'macro':bool(macros),'macroExecuted':False,'attachments':embeds,'parts':names}

def preview(path,out,png=''):
    info=parse(path); rows=[]
    for L in sorted(info['layers'],key=lambda x:int(x.get('z',0))):
        fill=L.get('fill') or 'transparent'; size=float(L.get('size',14))*1.4
        rows.append(f'<div style="position:absolute;left:{float(L["x"])*3}px;top:{float(L["y"])*3}px;width:{float(L["w"])*3}px;'
                    f'font-size:{size}px;font-weight:{"700" if L.get("bold")=="True" else "400"};background:{html.escape(fill)};white-space:pre-wrap">{html.escape(L["text"])}</div>')
    doc=(f'<!doctype html><meta charset="utf-8"><title>.uols 预览 / Preview</title>'
         f'<p>模板字段 / Fields: {html.escape(", ".join(info["fields"]))} · 宏未执行 / Macro not executed · 附件 / Attachments: {len(info["attachments"])}</p>'
         f'<div style="position:relative;width:630px;height:891px;border:1px solid #999;background:#fff">{"".join(rows)}</div>')
    open(out,'w',encoding='utf-8').write(doc)
    if png:
        from PIL import Image,ImageDraw
        im=Image.new('RGB',(630,891),'white'); dr=ImageDraw.Draw(im)
        for L in info['layers']:
            x,y=float(L['x'])*3,float(L['y'])*3
            if L.get('fill'): dr.rectangle([x,y,x+float(L['w'])*3,y+36],fill=L['fill'])
            dr.text((x,y),L['text'][:60],fill='black')
        im.save(png)
    return info

def main():
    ap=argparse.ArgumentParser(description='.uols 构建/解析/预览 Build/Parse/Preview'); sub=ap.add_subparsers(dest='cmd',required=True)
    b=sub.add_parser('build'); b.add_argument('input'); b.add_argument('-o','--out',required=True); b.add_argument('--macro'); b.add_argument('--attach',action='append',default=[])
    p=sub.add_parser('parse'); p.add_argument('file')
    v=sub.add_parser('preview'); v.add_argument('file'); v.add_argument('-o','--out',required=True); v.add_argument('--png',default='')
    a=ap.parse_args()
    try:
        if a.cmd=='build':
            src=open(a.input,encoding='utf-8').read(); macro=open(a.macro,encoding='utf-8').read() if a.macro else ''
            atts=[(x.split('/')[-1],open(x,'rb').read()) for x in a.attach]
            print(json.dumps(build(src,a.out,macro,atts),ensure_ascii=False))
        elif a.cmd=='parse':
            i=parse(a.file); print(json.dumps({k:(len(v) if k=='layers' else v) for k,v in i.items()},ensure_ascii=False))
        else:
            i=preview(a.file,a.out,a.png); print(json.dumps({'preview':a.out,'layers':len(i['layers']),'fields':i['fields']},ensure_ascii=False))
    except Reject as e: print('拒绝 / REJECT:',e,file=sys.stderr); return 1
    return 0
if __name__=='__main__': sys.exit(main())
