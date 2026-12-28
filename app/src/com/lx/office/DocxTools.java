package com.lx.office;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;

/** 4.1 DOCX 导入转固定:DOCX 是流式排版(换设备/字体就漂),导入时一次性
 *  把段落/表格/图片落成固定坐标盒子并排版锁定,之后打开绝不重排。
 *  纯 Java 无 Android 依赖,可桌面实测。坐标单位 1/100mm,字号 pt*10。 */
final class DocxTools {
    static String lastStats="";
    static boolean isDocx(byte[] d){
        if(d==null||d.length<4||d[0]!='P'||d[1]!='K')return false;
        try{ ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(d));
            ZipEntry e; int n=0;
            while((e=z.getNextEntry())!=null&&n++<200){
                if(e.getName().equals("word/document.xml")){ z.close(); return true; } }
            z.close();
        }catch(Exception ex){}
        return false; }
    static int twip(int v){ return (int)Math.round(v*2540.0/1440.0); } // twip->1/100mm
    static String ln(Node n){ String s=n.getLocalName(); return s==null?n.getNodeName():s; }
    static List<Element> kids(Element e,String name){
        List<Element> out=new ArrayList<Element>();
        NodeList nl=e.getChildNodes();
        for(int i=0;i<nl.getLength();i++){ Node c=nl.item(i);
            if(c.getNodeType()==Node.ELEMENT_NODE&&(name==null||name.equals(ln(c))))
                out.add((Element)c); }
        return out; }
    static Element kid(Element e,String name){
        if(e==null)return null;
        for(Element c:kids(e,name))return c; return null; }
    static String attr(Element e,String name){
        if(e==null)return null;
        NamedNodeMap m=e.getAttributes();
        for(int i=0;i<m.getLength();i++){ Node a=m.item(i);
            String an=a.getLocalName(); if(an==null)an=a.getNodeName();
            if(name.equals(an))return a.getNodeValue(); }
        return null; }
    static int attrInt(Element e,String name,int def){
        String v=attr(e,name); if(v==null)return def;
        try{ return (int)Math.round(Double.parseDouble(v)); }catch(Exception ex){ return def; } }
    static Document xml(byte[] b) throws Exception {
        DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        try{ f.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true); }catch(Exception e){}
        return f.newDocumentBuilder().parse(new ByteArrayInputStream(b)); }
    static void collectText(Element e,StringBuilder sb,List<Element> drawings){
        NodeList nl=e.getChildNodes();
        for(int i=0;i<nl.getLength();i++){ Node c=nl.item(i);
            if(c.getNodeType()!=Node.ELEMENT_NODE)continue;
            Element el=(Element)c; String n=ln(el);
            if(n.equals("t"))sb.append(el.getTextContent());
            else if(n.equals("tab"))sb.append("    ");
            else if(n.equals("br")||n.equals("cr")){
                if("page".equals(attr(el,"type")))sb.append("\u0001");
                else sb.append("\n"); }
            else if(n.equals("drawing")||n.equals("pict"))drawings.add(el);
            else if(n.equals("AlternateContent")){
                Element ch=kid(el,"Choice");
                if(ch!=null)collectText(ch,sb,drawings); }
            else if(!n.equals("pPr")&&!n.equals("rPr")&&!n.equals("bookmarkStart")
                    &&!n.equals("bookmarkEnd")&&!n.equals("proofErr"))
                collectText(el,sb,drawings); } }
    static final class Style{ String name="",basedOn=""; int sz=0; boolean bold=false,boldSet=false;
        int before=0,after=-1,line=0; }
    static Map<String,Style> styles(byte[] b,int[] defSz){
        Map<String,Style> map=new LinkedHashMap<String,Style>();
        if(b==null)return map;
        try{ Element root=xml(b).getDocumentElement();
            Element dd=kid(root,"docDefaults");
            if(dd!=null){ Element rpr=kid(kid(dd,"rPrDefault"),"rPr");
                Element sz=kid(rpr,"sz"); if(sz!=null)defSz[0]=attrInt(sz,"val",defSz[0])*5; }
            for(Element st:kids(root,"style")){
                Style s=new Style(); String id=attr(st,"styleId");
                Element nm=kid(st,"name"); if(nm!=null)s.name=attr(nm,"val");
                Element bo=kid(st,"basedOn"); if(bo!=null)s.basedOn=attr(bo,"val");
                Element rpr=kid(st,"rPr");
                if(rpr!=null){ Element sz=kid(rpr,"sz");
                    if(sz!=null)s.sz=attrInt(sz,"val",0)*5; // half-pt -> pt*10
                    Element bb=kid(rpr,"b");
                    if(bb!=null){ s.boldSet=true;
                        String v=attr(bb,"val"); s.bold=v==null||!(v.equals("0")||v.equals("false")); } }
                Element ppr=kid(st,"pPr"); Element sp=kid(ppr,"spacing");
                if(sp!=null){ s.before=attrInt(sp,"before",0); s.after=attrInt(sp,"after",-1);
                    s.line=attrInt(sp,"line",0); }
                if(id!=null)map.put(id,s); }
        }catch(Exception e){}
        return map; }
    static Style resolve(Map<String,Style> map,String id){
        Style out=new Style(); Set<String> seen=new HashSet<String>();
        String cur=id;
        while(cur!=null&&!seen.contains(cur)){ seen.add(cur);
            Style s=map.get(cur); if(s==null)break;
            if(out.name.length()==0&&s.name!=null)out.name=s.name;
            if(out.sz==0)out.sz=s.sz;
            if(!out.boldSet&&s.boldSet){ out.bold=s.bold; out.boldSet=true; }
            if(out.before==0)out.before=s.before;
            if(out.after<0)out.after=s.after;
            if(out.line==0)out.line=s.line;
            cur=s.basedOn; }
        return out; }
    static float estWidth(String text,int font){
        float em=font/10f*35.2778f, w=0;
        for(int i=0;i<text.length();i++){ char c=text.charAt(i);
            if(c=='\n'||c=='\u0001')continue;
            if(c==' ')w+=em*0.28f;
            else if(c<128)w+=em*0.52f;
            else w+=em; }
        return w; }
    static int estLines(String text,int font,int boxW){
        int lines=0;
        for(String para:text.split("\n",-1)){
            if(para.length()==0){ lines++; continue; }
            lines+=Math.max(1,(int)Math.ceil(estWidth(para,font)/Math.max(1000,boxW-200))); }
        return Math.max(1,lines); }

    static OfficeDual.Doc parse(byte[] data,String name) throws Exception {
        Map<String,byte[]> parts=new LinkedHashMap<String,byte[]>();
        ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(data));
        ZipEntry e;
        while((e=z.getNextEntry())!=null){
            if(e.isDirectory())continue;
            String en=e.getName();
            if(en.equals("word/document.xml")||en.equals("word/styles.xml")
                    ||en.equals("word/_rels/document.xml.rels")||en.equals("docProps/core.xml")
                    ||en.startsWith("word/media/")
                    ||en.matches("word/(header|footer)[0-9]*\\.xml")
                    ||en.matches("word/_rels/(header|footer)[0-9]*\\.xml\\.rels")){
                ByteArrayOutputStream o=new ByteArrayOutputStream();
                byte[] buf=new byte[65536]; int n;
                while((n=z.read(buf))>0)o.write(buf,0,n);
                parts.put(en,o.toByteArray()); } }
        z.close();
        byte[] docXml=parts.get("word/document.xml");
        if(docXml==null)throw new Exception("不是 DOCX(缺 word/document.xml)");
        Map<String,String> rels=new HashMap<String,String>();
        byte[] relB=parts.get("word/_rels/document.xml.rels");
        if(relB!=null)try{ Element rr=xml(relB).getDocumentElement();
            for(Element r:kids(rr,"Relationship")){
                String id=attr(r,"Id"),tg=attr(r,"Target");
                if(id!=null&&tg!=null)rels.put(id,tg.startsWith("word/")?tg:"word/"+tg); }
        }catch(Exception ex){}
        int[] defSz={120};
        Map<String,Style> styleMap=styles(parts.get("word/styles.xml"),defSz);
        OfficeDual.Doc doc=new OfficeDual.Doc();
        doc.title=name==null?"DOCX 文档":name.replaceAll("(?i)\\.docx$","");
        byte[] core=parts.get("docProps/core.xml");
        if(core!=null)try{ NodeList nl=xml(core).getElementsByTagNameNS("*","title");
            if(nl.getLength()>0){ String t=nl.item(0).getTextContent().trim();
                if(t.length()>0)doc.title=t; } }catch(Exception ex){}
        doc.layoutLocked=true; doc.flowReflow=false; doc.layout="fixed-locked";
        doc.producer="LX Office (DOCX 导入转固定)";
        Element body=kid(xml(docXml).getDocumentElement(),"body");
        if(body==null)throw new Exception("DOCX 正文为空");
        // page setup from last sectPr (body level) else A4
        int pageW=21000,pageH=29700,mT=2000,mB=2000,mL=2000,mR=2000;
        Element sect=kid(body,"sectPr");
        if(sect!=null){ Element ps=kid(sect,"pgSz");
            if(ps!=null){ pageW=twip(attrInt(ps,"w",11906)); pageH=twip(attrInt(ps,"h",16838));
                if("landscape".equals(attr(ps,"orient"))&&pageW<pageH){ int t=pageW;pageW=pageH;pageH=t; } }
            Element pm=kid(sect,"pgMar");
            if(pm!=null){ mT=twip(attrInt(pm,"top",1134)); mB=twip(attrInt(pm,"bottom",1134));
                mL=twip(attrInt(pm,"left",1134)); mR=twip(attrInt(pm,"right",1134)); } }
        mT=CoreLogic.clampI(mT,600,pageH/4); mB=CoreLogic.clampI(mB,600,pageH/4);
        mL=CoreLogic.clampI(mL,600,pageW/4); mR=CoreLogic.clampI(mR,600,pageW/4);
        final int contentW=pageW-mL-mR, bottom=pageH-mB;
        OfficeDual.Page page=newPage(doc,pageW,pageH);
        int y=mT, paras=0,tables=0,images=0,textBoxes=0;
        Map<String,Integer> listCount=new HashMap<String,Integer>();
        List<Element> flow=new ArrayList<Element>();
        flattenFlow(body,flow);
        for(Element child:flow){
            String cn=ln(child);
            if(cn.equals("p")){
                ParaRes pr=para(child,styleMap,defSz[0],listCount);
                String[] segs=pr.text.split("\u0001",-1);
                for(int si=0;si<segs.length;si++){ String seg=segs[si];
                    if(si>0){ page=newPage(doc,pageW,pageH); y=mT; } // explicit page break
                    if(seg.trim().length()==0&&pr.drawings.isEmpty()){
                        y+=Math.max(300,pr.font*35/10); continue; }
                    int lineH=(int)(pr.font/10f*35.2778f*1.35f);
                    if(pr.line>0)lineH=Math.max(lineH,twip(pr.line));
                    // 4.2:长段落按页切分,整盒溢出会被裁掉(大型设计文档 / large designed document只剩一页真凶之一)
                    String rest=seg; boolean firstChunk=true;
                    while(rest.length()>0){
                    int avail=bottom-y-(firstChunk?pr.before:0);
                    if(avail<lineH*2&&y>mT){ page=newPage(doc,pageW,pageH); y=mT; avail=bottom-y; }
                    int maxLines=Math.max(1,(avail-200)/lineH);
                    String[] chunk=chunkText(rest,pr.font,contentW-pr.indent,maxLines);
                    String seg2=chunk[0]; rest=chunk[1];
                    int lines=estLines(seg2,pr.font,contentW-pr.indent);
                    int h=Math.max(lineH,lines*lineH)+200;
                    if(firstChunk)y+=pr.before;
                    int bw=contentW-pr.indent, bx=mL+pr.indent;
                    if(pr.align.equals("center")||pr.align.equals("right")){
                        int tw2=(int)Math.min(bw,estWidth(seg2,pr.font)+400);
                        if(tw2>2000){ bx=pr.align.equals("center")?mL+(contentW-tw2)/2:pageW-mR-tw2; bw=tw2; } }
                    OfficeDual.Box b=new OfficeDual.Box(bx,y,bw,h,seg2,pr.font);
                    b.style=pr.bold?1:0; page.boxes.add(b); paras++;
                    y+=h+(rest.length()>0?0:pr.after);
                    firstChunk=false;
                    if(rest.length()>0){ page=newPage(doc,pageW,pageH); y=mT; } } }
                for(Element dr:pr.drawings){
                    int[] wh=drawingBox(doc,page,parts,rels,dr,mL,y,contentW,pageW,pageH,
                        styleMap,defSz[0],listCount);
                    if(wh!=null){ images+=wh[2]; textBoxes+=wh[3];
                        if(wh[1]>0){ y+=wh[1]+300;
                            if(y>bottom){ page=newPage(doc,pageW,pageH); y=mT; } } } }
            } else if(cn.equals("tbl")){
                tables++;
                List<Integer> cols=new ArrayList<Integer>();
                Element grid=kid(child,"tblGrid");
                if(grid!=null)for(Element gc:kids(grid,"gridCol"))
                    cols.add(twip(attrInt(gc,"w",0)));
                List<Element> rows=kids(child,"tr");
                int nCol=cols.size();
                if(nCol==0){ for(Element tr:rows)nCol=Math.max(nCol,kids(tr,"tc").size());
                    for(int i=0;i<nCol;i++)cols.add(contentW/Math.max(1,nCol)); }
                int sum=0; for(int c:cols)sum+=c;
                if(sum<=0){ cols.clear(); for(int i=0;i<nCol;i++)cols.add(contentW/Math.max(1,nCol)); sum=contentW; }
                for(int i=0;i<cols.size();i++)cols.set(i,(int)((long)cols.get(i)*contentW/sum));
                for(Element tr:rows){
                    List<Element> cells=kids(tr,"tc");
                    List<String> texts=new ArrayList<String>();
                    List<Integer> spans=new ArrayList<Integer>(); int rowH=900;
                    for(Element tc:cells){
                        Element tcPr=kid(tc,"tcPr");
                        int span=1; Element gs=kid(tcPr,"gridSpan");
                        if(gs!=null)span=Math.max(1,attrInt(gs,"val",1));
                        spans.add(span);
                        StringBuilder sb=new StringBuilder();
                        for(Element p:kids(tc,"p")){
                            ParaRes pr=para(p,styleMap,defSz[0],listCount);
                            if(sb.length()>0)sb.append("\n");
                            sb.append(pr.text.replace("\u0001","\n")); }
                        for(Element nt:kids(tc,"tbl")){ // nested table: rows as text lines
                            for(Element ntr:kids(nt,"tr")){
                                StringBuilder rb=new StringBuilder();
                                for(Element ntc:kids(ntr,"tc")){
                                    if(rb.length()>0)rb.append(" | ");
                                    for(Element p:kids(ntc,"p")){
                                        ParaRes pr=para(p,styleMap,defSz[0],listCount);
                                        rb.append(pr.text.replace("\u0001"," ")); } }
                                if(sb.length()>0)sb.append("\n"); sb.append(rb); } }
                        texts.add(sb.toString()); }
                    int ci=0;
                    for(int i=0;i<cells.size();i++){
                        int cw=0; for(int s2=0;s2<spans.get(i)&&ci+s2<cols.size();s2++)cw+=cols.get(ci+s2);
                        if(cw<=0)cw=contentW/Math.max(1,nCol);
                        int lines=estLines(texts.get(i),110,Math.max(1500,cw-300));
                        rowH=Math.max(rowH,lines*560+300); ci+=spans.get(i); }
                    if(y+rowH>bottom&&y>mT){ page=newPage(doc,pageW,pageH); y=mT; }
                    ci=0; int cx=mL;
                    boolean header=kid(kid(tr,"trPr"),"tblHeader")!=null;
                    for(int i=0;i<cells.size();i++){
                        int cw=0; for(int s2=0;s2<spans.get(i)&&ci+s2<cols.size();s2++)cw+=cols.get(ci+s2);
                        if(cw<=0)cw=contentW/Math.max(1,nCol);
                        OfficeDual.Box b=new OfficeDual.Box(cx,y,cw,rowH,texts.get(i),110);
                        b.style=header?1:0; page.boxes.add(b);
                        cx+=cw; ci+=spans.get(i); }
                    y+=rowH; }
                y+=400;
            } }
        if(doc.pages.isEmpty())newPage(doc,pageW,pageH);
        addHeaderFooter(doc,parts,styleMap,defSz[0],pageW,pageH,mL,contentW);
        int chars=0,boxes=0;
        for(OfficeDual.Page pg:doc.pages){ boxes+=pg.boxes.size();
            for(OfficeDual.Box b:pg.boxes)if(b.text!=null)chars+=b.text.length(); }
        lastStats=doc.pages.size()+" 页 · 段落 "+paras+" · 表格 "+tables+" · 图片 "+images
            +" · 文本框 "+textBoxes+" · 盒子 "+boxes+" · 全文 "+chars+" 字";
        return doc; }
    static OfficeDual.Page newPage(OfficeDual.Doc doc,int w,int h){
        OfficeDual.Page p=new OfficeDual.Page(); p.w=w; p.h=h; doc.pages.add(p); return p; }
    static final class ParaRes{ String text=""; int font=120,before=0,after=200,line=0,indent=0;
        boolean bold=false; String align=""; List<Element> drawings=new ArrayList<Element>(); }
    static ParaRes para(Element p,Map<String,Style> styleMap,int defSz,Map<String,Integer> listCount){
        ParaRes pr=new ParaRes(); pr.font=defSz;
        Element pPr=kid(p,"pPr"); String styleId=null;
        if(pPr!=null){ Element ps=kid(pPr,"pStyle"); if(ps!=null)styleId=attr(ps,"val");
            Element jc=kid(pPr,"jc"); if(jc!=null)pr.align=attr(jc,"val")==null?"":attr(jc,"val");
            Element ind=kid(pPr,"ind");
            if(ind!=null)pr.indent=Math.max(0,twip(attrInt(ind,"left",0)));
            Element sp=kid(pPr,"spacing");
            if(sp!=null){ pr.before=twip(attrInt(sp,"before",0));
                pr.after=twip(attrInt(sp,"after",120)); pr.line=attrInt(sp,"line",0); } }
        Style st=resolve(styleMap,styleId);
        if(st.sz>0)pr.font=st.sz;
        if(st.boldSet)pr.bold=st.bold;
        String sn=(st.name==null?"":st.name).toLowerCase(Locale.US);
        if(sn.startsWith("heading")||sn.startsWith("标题")){
            pr.bold=true;
            if(st.sz==0)pr.font=sn.contains("1")?220:sn.contains("2")?180:160; }
        else if(sn.equals("title")||sn.equals("标题")){ pr.bold=true; if(st.sz==0)pr.font=260; }
        // run-level size/bold: take max size, bold if most text bold
        int maxSz=0,boldChars=0,totalChars=0;
        StringBuilder sb=new StringBuilder();
        collectText(p,sb,pr.drawings);
        NodeList runs=p.getElementsByTagNameNS("*","r");
        for(int i=0;i<runs.getLength();i++){ Element r=(Element)runs.item(i);
            Element rPr=kid(r,"rPr"); if(rPr==null)continue;
            Element sz=kid(rPr,"sz"); if(sz!=null)maxSz=Math.max(maxSz,attrInt(sz,"val",0)*5);
            StringBuilder rb=new StringBuilder(); collectText(r,rb,new ArrayList<Element>());
            totalChars+=rb.length();
            Element bb=kid(rPr,"b");
            if(bb!=null){ String v=attr(bb,"val");
                if(v==null||!(v.equals("0")||v.equals("false")))boldChars+=rb.length(); } }
        if(maxSz>0&&(styleId==null||st.sz==0))pr.font=maxSz;
        else if(maxSz>pr.font)pr.font=maxSz;
        if(totalChars>0&&boldChars*2>=totalChars)pr.bold=true;
        pr.text=sb.toString();
        // list numbering prefix
        if(pPr!=null){ Element numPr=kid(pPr,"numPr");
            if(numPr!=null){ Element numId=kid(numPr,"numId"),ilvl=kid(numPr,"ilvl");
                String key=(numId==null?"0":attr(numId,"val"))+":"+(ilvl==null?"0":attr(ilvl,"val"));
                int c=listCount.containsKey(key)?listCount.get(key)+1:1;
                listCount.put(key,c);
                pr.indent+=600;
                if(pr.text.trim().length()>0)pr.text=c+". "+pr.text; } }
        pr.font=CoreLogic.clampI(pr.font,80,720);
        pr.before=CoreLogic.clampI(pr.before,0,3000);
        pr.after=CoreLogic.clampI(pr.after,0,3000);
        return pr; }
    static int[] imageBox(OfficeDual.Doc doc,OfficeDual.Page page,Map<String,byte[]> parts,
            Map<String,String> rels,Element drawing,int x,int y,int contentW){
        NodeList blips=drawing.getElementsByTagNameNS("*","blip");
        if(blips.getLength()==0)return null;
        String embed=attr((Element)blips.item(0),"embed");
        String target=embed==null?null:rels.get(embed);
        if(target==null)return null;
        byte[] img=parts.get(target);
        if(img==null)return null;
        int w=contentW/2,h=w*3/4;
        NodeList exts=drawing.getElementsByTagNameNS("*","extent");
        if(exts.getLength()>0){ Element ex=(Element)exts.item(0);
            long cx=attrInt(ex,"cx",0),cy=attrInt(ex,"cy",0);
            if(cx>0&&cy>0){ w=(int)(cx*2540.0/914400.0); h=(int)(cy*2540.0/914400.0); } }
        if(w>contentW){ h=(int)((long)h*contentW/w); w=contentW; }
        h=CoreLogic.clampI(h,600,page.h-4000);
        String base=target.substring(target.lastIndexOf('/')+1);
        String ref="media/docx-"+base;
        doc.media.put(ref,img);
        OfficeDual.Box b=new OfficeDual.Box(x,y,w,h,"图片",120);
        b.kind=1; b.ref=ref; page.boxes.add(b);
        return new int[]{w,h}; }
    static void flattenFlow(Element e,List<Element> out){
        for(Element c:kids(e,null)){ String n=ln(c);
            if(n.equals("p")||n.equals("tbl"))out.add(c);
            else if(n.equals("sdt")){ Element sc=kid(c,"sdtContent");
                if(sc!=null)flattenFlow(sc,out); }
            else if(n.equals("smartTag")||n.equals("customXml")||n.equals("ins"))
                flattenFlow(c,out); } }
    /** 按估算行宽把长文本切成一页装得下的块,返回{块,剩余}。 */
    static String[] chunkText(String text,int font,int boxW,int maxLines){
        if(estLines(text,font,boxW)<=maxLines)return new String[]{text,""};
        float em=font/10f*35.2778f, lineW=Math.max(1000,boxW-200);
        int lines=1; float w=0; int i=0;
        for(;i<text.length();i++){ char c=text.charAt(i);
            if(c=='\n'){ lines++; w=0; if(lines>maxLines)break; continue; }
            float cw=c==' '?em*0.28f:c<128?em*0.52f:em;
            if(w+cw>lineW){ lines++; w=0; if(lines>maxLines)break; }
            w+=cw; }
        if(i<=0)i=Math.min(text.length(),100);
        return new String[]{text.substring(0,i),text.substring(i)}; }
    static int emu(long v){ return (int)Math.round(v*2540.0/914400.0); }
    static Element descendant(Element e,String name){
        NodeList nl=e.getElementsByTagNameNS("*",name);
        return nl.getLength()>0?(Element)nl.item(0):null; }
    /** 浮动/内嵌图形:图片部件保留 + 文本框(txbxContent)按锚点定位成固定盒子。
     *  返回{w,流式占用高,图片数,文本框数};锚定浮动不占流式高度。 */
    static int[] drawingBox(OfficeDual.Doc doc,OfficeDual.Page page,Map<String,byte[]> parts,
            Map<String,String> rels,Element dr,int mL,int flowY,int contentW,int pageW,int pageH,
            Map<String,Style> styleMap,int defSz,Map<String,Integer> listCount){
        Element anchor=descendant(dr,"anchor");
        boolean floating=anchor!=null;
        int w=contentW/2,h=w*3/4;
        Element ext=descendant(dr,"extent");
        if(ext!=null){ long cx=attrInt(ext,"cx",0),cy=attrInt(ext,"cy",0);
            if(cx>0&&cy>0){ w=emu(cx); h=emu(cy); } }
        int x=mL,y=flowY;
        if(floating){
            Element ph=descendant(anchor,"positionH"),pv=descendant(anchor,"positionV");
            if(ph!=null){ Element off=kid(ph,"posOffset");
                if(off!=null){ int v=emu(Long.parseLong(off.getTextContent().trim()));
                    x="page".equals(attr(ph,"relativeFrom"))?v:mL+v; } }
            if(pv!=null){ Element off=kid(pv,"posOffset");
                if(off!=null){ int v=emu(Long.parseLong(off.getTextContent().trim()));
                    String rel=attr(pv,"relativeFrom");
                    y="page".equals(rel)?v:("paragraph".equals(rel)||"line".equals(rel)?flowY+v:1200+v); } } }
        w=CoreLogic.clampI(w,800,pageW-800); h=CoreLogic.clampI(h,500,pageH-1000);
        x=CoreLogic.clampI(x,0,pageW-w); y=CoreLogic.clampI(y,0,pageH-h);
        int imgs=0,tbs=0;
        Element blip=descendant(dr,"blip");
        if(blip!=null){ String embed=attr(blip,"embed");
            String target=embed==null?null:rels.get(embed);
            byte[] img=target==null?null:parts.get(target);
            if(img!=null){ String ref="media/docx-"+target.substring(target.lastIndexOf('/')+1);
                doc.media.put(ref,img);
                OfficeDual.Box b=new OfficeDual.Box(x,y,w,h,"图片",120);
                b.kind=1; b.ref=ref; page.boxes.add(b); imgs++; } }
        NodeList txs=dr.getElementsByTagNameNS("*","txbxContent");
        for(int i=0;i<txs.getLength();i++){ Element tx=(Element)txs.item(i);
            StringBuilder sb=new StringBuilder(); int font=defSz; boolean bold=false;
            for(Element p:kids(tx,"p")){ ParaRes pr=para(p,styleMap,defSz,listCount);
                if(sb.length()>0)sb.append("\n");
                sb.append(pr.text.replace("\u0001","\n"));
                font=Math.max(font,pr.font); bold=bold||pr.bold; }
            if(sb.toString().trim().length()>0){
                OfficeDual.Box b=new OfficeDual.Box(x,y,w,h,sb.toString(),font);
                b.style=bold?1:0; page.boxes.add(b); tbs++; } }
        if(imgs==0&&tbs==0)return null;
        return new int[]{w,floating?0:h,imgs,tbs}; }
    /** 页眉/页脚:段落与图片克隆到每一页,设计不丢。 */
    static void addHeaderFooter(OfficeDual.Doc doc,Map<String,byte[]> parts,
            Map<String,Style> styleMap,int defSz,int pageW,int pageH,int mL,int contentW){
        List<String> keys=new ArrayList<String>(parts.keySet());
        Collections.sort(keys);
        for(String key:keys){
            boolean header=key.matches("word/header[0-9]*\\.xml");
            boolean footer=key.matches("word/footer[0-9]*\\.xml");
            if(!header&&!footer)continue;
            Map<String,String> rels=new HashMap<String,String>();
            String relKey="word/_rels/"+key.substring(5)+".rels";
            byte[] relB=parts.get(relKey);
            if(relB!=null)try{ Element rr=xml(relB).getDocumentElement();
                for(Element r:kids(rr,"Relationship")){
                    String id=attr(r,"Id"),tg=attr(r,"Target");
                    if(id!=null&&tg!=null)rels.put(id,tg.startsWith("word/")?tg:"word/"+tg); }
            }catch(Exception ex){}
            try{ Element root=xml(parts.get(key)).getDocumentElement();
                List<Element> flow=new ArrayList<Element>(); flattenFlow(root,flow);
                List<OfficeDual.Box> proto=new ArrayList<OfficeDual.Box>();
                int yy=header?500:pageH-1500;
                Map<String,Integer> lc=new HashMap<String,Integer>();
                for(Element child:flow){
                    if(ln(child).equals("p")){
                        ParaRes pr=para(child,styleMap,defSz,lc);
                        if(pr.text.trim().length()>0){
                            OfficeDual.Box b=new OfficeDual.Box(mL,yy,contentW,800,pr.text,pr.font);
                            b.style=pr.bold?1:0; proto.add(b); yy+=850; }
                        for(Element dr:pr.drawings){
                            OfficeDual.Page tmp=new OfficeDual.Page(); tmp.w=pageW; tmp.h=pageH;
                            int[] wh=drawingBox(doc,tmp,parts,rels,dr,mL,yy,contentW,pageW,pageH,
                                styleMap,defSz,lc);
                            if(wh!=null)proto.addAll(tmp.boxes); } }
                    else if(ln(child).equals("tbl")){
                        for(Element tr:kids(child,"tr")){
                            StringBuilder sb=new StringBuilder();
                            for(Element tc:kids(tr,"tc")){
                                if(sb.length()>0)sb.append(" | ");
                                for(Element p:kids(tc,"p"))
                                    sb.append(para(p,styleMap,defSz,lc).text); }
                            if(sb.toString().trim().length()>0){
                                proto.add(new OfficeDual.Box(mL,yy,contentW,800,sb.toString(),110));
                                yy+=850; } } } }
                for(OfficeDual.Page pg:doc.pages)
                    for(OfficeDual.Box b:proto){
                        OfficeDual.Box c=new OfficeDual.Box(b.x,b.y,b.w,b.h,b.text,b.font);
                        c.kind=b.kind; c.style=b.style; c.ref=b.ref; pg.boxes.add(c); }
            }catch(Exception ex){} } }
}
