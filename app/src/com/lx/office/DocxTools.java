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
                    // 4.2:长段落按页切分,整盒溢出会被裁掉(真实大文件只剩一页真凶之一)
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
                // LX4.6 浮动真表格(tblpPr 钉页坐标)导入回原位,不按流式排到文末
                int tblX=-1,tblY=-1,flowYBefore=y;
                Element tblp=kid(kid(child,"tblPr"),"tblpPr");
                if(tblp!=null){ int px=attrInt(tblp,"tblpX",-1),py=attrInt(tblp,"tblpY",-1);
                    if(px>=0)tblX="page".equals(attr(tblp,"horzAnchor"))?twip(px):mL+twip(px);
                    if(py>=0)tblY="page".equals(attr(tblp,"vertAnchor"))?twip(py):mT+twip(py); }
                if(tblY>=0)y=tblY;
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
                // LX4.6 浮动表(tblpPr)列宽原样不缩放,锚定坐标往返不漂;流式表才缩放贴内容宽
                if(tblY<0)for(int i=0;i<cols.size();i++)cols.set(i,(int)((long)cols.get(i)*contentW/sum));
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
                    if(tblY<0&&y+rowH>bottom&&y>mT){ page=newPage(doc,pageW,pageH); y=mT; }
                    ci=0; int cx=tblX>=0?tblX:mL;
                    boolean header=kid(kid(tr,"trPr"),"tblHeader")!=null;
                    for(int i=0;i<cells.size();i++){
                        int cw=0; for(int s2=0;s2<spans.get(i)&&ci+s2<cols.size();s2++)cw+=cols.get(ci+s2);
                        if(cw<=0)cw=contentW/Math.max(1,nCol);
                        OfficeDual.Box b=new OfficeDual.Box(cx,y,cw,rowH,texts.get(i),110);
                        b.style=header?1:0; page.boxes.add(b);
                        cx+=cw; ci+=spans.get(i); }
                    y+=rowH; }
                if(tblY>=0)y=flowYBefore; else y+=400;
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
        if(imgs==0&&tbs==0){
            // LX4.6 锚定形状(无图无文本框)解析回形状图层,导出形状重开不丢
            Element geom=descendant(dr,"prstGeom");
            String prst=geom==null?null:attr(geom,"prst");
            if(prst==null)return null;
            String kind=prst.equals("roundRect")?"round":prst.equals("rightArrow")?"arrow"
                :prst.equals("star5")?"star":prst;
            OfficeDual.Box b=new OfficeDual.Box(x,y,w,h,"",160);
            b.ref="shape:"+kind;
            Element clr=descendant(dr,"srgbClr");
            String cv=clr==null?null:attr(clr,"val");
            if(cv!=null&&cv.length()==6)OfficeDual.setFmt(b,"c","FF"+cv);
            page.boxes.add(b); tbs++; }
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

    // ---------- LX4.6 DOCX 导出:能导入就能导出,锚定保留画作 ----------
    /** DOCX 是流式容器,但 wp:anchor 浮动锚定可钉页面坐标:文字=锚定文本框,
     *  表格=浮动真表格(tblpPr 钉页坐标),图片/画笔笔画=锚定图片(笔画透明PNG原图),
     *  形状=锚定形状;relativeHeight 按图层序,上下层不乱。纯 Java 可桌面实测。
     *  申报:隐藏/参考/已清除图层不导出(同其他格式);书签不导出;附件只留文字标签不嵌入;
     *  字体用通用名(微软雅黑/Calibri),换设备字宽可能微漂,坐标锚点本身不漂。 */
    static String lastExportStats="";
    static long emuOf(int v){ return Math.max(1L,(long)v*360L); } // 1/100mm -> EMU
    static int twipOf(int v){ return (int)Math.round(v*1440.0/2540.0); } // 1/100mm -> twip
    static String hex6(int argb){ return String.format(Locale.US,"%06X",argb&0xFFFFFF); }
    static String xesc(String t){ return OfficeDual.xmlEsc(t==null?"":t)
        .replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]",""); }
    static boolean docxSkip(OfficeDual.Box b){ return OfficeDual.exportSkipped(b); }
    static String runXml(OfficeDual.Box b,String text){
        int font=b.font>0?b.font:120;
        if(OfficeDual.isSuper(b))font=(int)(font*0.65);
        StringBuilder r=new StringBuilder("<w:r><w:rPr>");
        r.append("<w:rFonts w:ascii=\"Calibri\" w:hAnsi=\"Calibri\" w:eastAsia=\"Microsoft YaHei\"/>");
        if((b.style&3)==1)r.append("<w:b/>");
        if("1".equals(OfficeDual.fmtVal(b,"it"))||"italic".equals(OfficeDual.fmtVal(b,"d")))
            r.append("<w:i/>");
        if("1".equals(OfficeDual.fmtVal(b,"st")))r.append("<w:strike/>");
        int col=OfficeDual.fmtColor(b,CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_LINK)
            ?0xFF1B6AC9:0xFF1A1A1A);
        r.append("<w:color w:val=\"").append(hex6(col)).append("\"/>");
        r.append("<w:sz w:val=\"").append(Math.max(12,font/5)).append("\"/>");
        r.append("<w:szCs w:val=\"").append(Math.max(12,font/5)).append("\"/>");
        if("1".equals(OfficeDual.fmtVal(b,"ul"))||"underline".equals(OfficeDual.fmtVal(b,"d"))
            ||CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_LINK))
            r.append("<w:u w:val=\"single\"/>");
        if(OfficeDual.isSuper(b))r.append("<w:vertAlign w:val=\"superscript\"/>");
        String hl=OfficeDual.fmtVal(b,"hl");
        Integer hla=hl.length()>0?ColorLogic.parseArgb(hl):null;
        float[] hlk=hl.length()>0?ColorLogic.parseCmyk(hl):null;
        if(hla!=null||hlk!=null)r.append("<w:shd w:val=\"clear\" w:color=\"auto\" w:fill=\"")
            .append(hex6(hla!=null?hla.intValue():ColorLogic.cmykToArgb(hlk))).append("\"/>");
        r.append("</w:rPr>");
        String[] lines=text.split("\n",-1);
        for(int i=0;i<lines.length;i++){
            if(i>0)r.append("<w:br/>");
            if(lines[i].length()>0)r.append("<w:t xml:space=\"preserve\">")
                .append(xesc(lines[i])).append("</w:t>"); }
        return r.append("</w:r>").toString(); }
    static String paraXml(OfficeDual.Box b,String text){
        StringBuilder p=new StringBuilder("<w:p><w:pPr>");
        int am=b.style&448;
        if(am==64)p.append("<w:jc w:val=\"center\"/>");
        else if(am==128)p.append("<w:jc w:val=\"right\"/>");
        else if(am==192)p.append("<w:jc w:val=\"both\"/>");
        else if(am==256)p.append("<w:jc w:val=\"distribute\"/>");
        int[] pa=ParagraphLogic.decode(OfficeDual.fmtVal(b,"p"));
        p.append("<w:spacing w:before=\"0\" w:after=\"0\" w:line=\"")
         .append(Math.round(324*pa[3]/100.0)).append("\" w:lineRule=\"auto\"/>");
        p.append("</w:pPr>").append(runXml(b,text)).append("</w:p>");
        return p.toString(); }
    static String anchorOpen(OfficeDual.Box b,int relH,int id,String name,String descr){
        return "<w:r><w:drawing><wp:anchor simplePos=\"0\" relativeHeight=\""+relH
            +"\" behindDoc=\"0\" locked=\"0\" layoutInCell=\"1\" allowOverlap=\"1\">"
            +"<wp:simplePos x=\"0\" y=\"0\"/>"
            +"<wp:positionH relativeFrom=\"page\"><wp:posOffset>"+(long)b.x*360L
            +"</wp:posOffset></wp:positionH>"
            +"<wp:positionV relativeFrom=\"page\"><wp:posOffset>"+(long)b.y*360L
            +"</wp:posOffset></wp:positionV>"
            +"<wp:extent cx=\""+emuOf(b.w)+"\" cy=\""+emuOf(b.h)+"\"/>"
            +"<wp:effectExtent l=\"0\" t=\"0\" r=\"0\" b=\"0\"/><wp:wrapNone/>"
            +"<wp:docPr id=\""+id+"\" name=\""+xesc(name)+"\" descr=\""+xesc(descr)+"\"/>"
            +"<wp:cNvGraphicFramePr/>"; }
    static String picXml(OfficeDual.Box b,int relH,int id,String rid,String name){
        String flip=("1".equals(OfficeDual.fmtVal(b,"fh"))?" flipH=\"1\"":"")
            +("1".equals(OfficeDual.fmtVal(b,"fv"))?" flipV=\"1\"":"");
        return anchorOpen(b,relH,id,name,name)
            +"<a:graphic><a:graphicData uri=\"http://schemas.openxmlformats.org/drawingml/2006/picture\">"
            +"<pic:pic><pic:nvPicPr><pic:cNvPr id=\""+id+"\" name=\""+xesc(name)+"\" descr=\""
            +xesc(name)+"\"/><pic:cNvPicPr/></pic:nvPicPr>"
            +"<pic:blipFill><a:blip r:embed=\""+rid+"\"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill>"
            +"<pic:spPr><a:xfrm"+flip+"><a:off x=\"0\" y=\"0\"/><a:ext cx=\""+emuOf(b.w)
            +"\" cy=\""+emuOf(b.h)+"\"/></a:xfrm><a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom>"
            +"</pic:spPr></pic:pic></a:graphicData></a:graphic>"
            +"</wp:anchor></w:drawing></w:r>"; }
    static String shapeXml(OfficeDual.Box b,int relH,int id,String prst,int fillArgb,
            boolean noFill,boolean lineOnly,String text){
        int alpha=OfficeDual.fmtAlpha(b);
        String fill;
        if(noFill)fill="<a:noFill/>";
        else fill="<a:solidFill><a:srgbClr val=\""+hex6(fillArgb)+"\">"
            +(alpha<255?"<a:alpha val=\""+(alpha*100000/255)+"\"/>":"")
            +"</a:srgbClr></a:solidFill>";
        String ln=lineOnly?"<a:ln w=\"19050\"><a:solidFill><a:srgbClr val=\""
            +hex6(fillArgb)+"\"/></a:solidFill></a:ln>":"<a:ln><a:noFill/></a:ln>";
        StringBuilder s=new StringBuilder(anchorOpen(b,relH,id,"LX图层","LX anchored layer"));
        s.append("<a:graphic><a:graphicData uri=\"http://schemas.microsoft.com/office/word/2010/wordprocessingShape\">")
         .append("<wps:wsp><wps:cNvSpPr").append(text!=null?" txBox=\"1\"":"").append("/>")
         .append("<wps:spPr><a:xfrm><a:off x=\"0\" y=\"0\"/><a:ext cx=\"").append(emuOf(b.w))
         .append("\" cy=\"").append(emuOf(b.h)).append("\"/></a:xfrm>")
         .append("<a:prstGeom prst=\"").append(prst).append("\"><a:avLst/></a:prstGeom>")
         .append(fill).append(ln).append("</wps:spPr>");
        if(text!=null)s.append("<wps:txbx><w:txbxContent>").append(paraXml(b,text))
            .append("</w:txbxContent></wps:txbx>");
        s.append("<wps:bodyPr rot=\"0\" vert=\"horz\" wrap=\"square\" lIns=\"0\" tIns=\"0\" ")
         .append("rIns=\"0\" bIns=\"0\" anchor=\"t\" anchorCtr=\"0\"><a:noAutofit/></wps:bodyPr>")
         .append("</wps:wsp></a:graphicData></a:graphic></wp:anchor></w:drawing></w:r>");
        return s.toString(); }
    static String tableXml(OfficeDual.Page pg,OfficeDual.Box first){
        OfficeDual.Box[][] g=OfficeDual.mdTableGrid(OfficeDual.mdTableCells(pg,first));
        int rows=g.length,cols=rows>0?g[0].length:0;
        int minX=Integer.MAX_VALUE,minY=Integer.MAX_VALUE;
        int[] colW=new int[cols]; int[] rowH=new int[rows];
        for(int r=0;r<rows;r++)for(int c=0;c<cols;c++){ OfficeDual.Box b=g[r][c];
            if(b==null)continue;
            minX=Math.min(minX,b.x); minY=Math.min(minY,b.y);
            colW[c]=Math.max(colW[c],b.w); rowH[r]=Math.max(rowH[r],b.h); }
        if(minX==Integer.MAX_VALUE){minX=first.x;minY=first.y;}
        int totalW=0; for(int c=0;c<cols;c++){ if(colW[c]<=0)colW[c]=3000; totalW+=colW[c]; }
        StringBuilder t=new StringBuilder("<w:tbl><w:tblPr>");
        t.append("<w:tblpPr w:leftFromText=\"0\" w:rightFromText=\"0\" w:topFromText=\"0\" ")
         .append("w:bottomFromText=\"0\" w:vertAnchor=\"page\" w:horzAnchor=\"page\" w:tblpX=\"")
         .append(twipOf(minX)).append("\" w:tblpY=\"").append(twipOf(minY)).append("\"/>");
        t.append("<w:tblOverlap w:val=\"overlap\"/>");
        t.append("<w:tblW w:w=\"").append(twipOf(totalW)).append("\" w:type=\"dxa\"/>");
        t.append("<w:tblBorders>");
        for(String edge:new String[]{"top","left","bottom","right","insideH","insideV"})
            t.append("<w:").append(edge)
             .append(" w:val=\"single\" w:sz=\"4\" w:space=\"0\" w:color=\"808080\"/>");
        t.append("</w:tblBorders><w:tblLayout w:type=\"fixed\"/>");
        t.append("<w:tblCellMar><w:top w:w=\"0\" w:type=\"dxa\"/><w:left w:w=\"60\" w:type=\"dxa\"/>")
         .append("<w:bottom w:w=\"0\" w:type=\"dxa\"/><w:right w:w=\"60\" w:type=\"dxa\"/></w:tblCellMar>");
        t.append("</w:tblPr><w:tblGrid>");
        for(int c=0;c<cols;c++)t.append("<w:gridCol w:w=\"").append(twipOf(colW[c])).append("\"/>");
        t.append("</w:tblGrid>");
        for(int r=0;r<rows;r++){
            t.append("<w:tr><w:trPr><w:trHeight w:val=\"")
             .append(Math.max(200,twipOf(rowH[r]>0?rowH[r]:900)))
             .append("\" w:hRule=\"atLeast\"/></w:trPr>");
            for(int c=0;c<cols;c++){ OfficeDual.Box b=g[r][c];
                t.append("<w:tc><w:tcPr><w:tcW w:w=\"").append(twipOf(colW[c]))
                 .append("\" w:type=\"dxa\"/>");
                if(b!=null&&(b.style&32)!=0)
                    t.append("<w:shd w:val=\"clear\" w:color=\"auto\" w:fill=\"DCE9F7\"/>");
                t.append("<w:vAlign w:val=\"center\"/></w:tcPr>");
                if(b!=null)t.append(paraXml(b,b.text==null?"":b.text));
                else t.append("<w:p/>");
                t.append("</w:tc>"); }
            t.append("</w:tr>"); }
        return t.append("</w:tbl>").toString(); }
    static byte[] exportDocx(OfficeDual.Doc doc) throws Exception {
        // 媒体收集:画笔笔画与图片原图入 word/media,文件名保留 brush- 标记可往返识别
        Map<String,String> mediaRid=new LinkedHashMap<String,String>();
        Map<String,byte[]> mediaParts=new LinkedHashMap<String,byte[]>();
        Map<String,String> mediaName=new LinkedHashMap<String,String>();
        int brushN=0,imgN=0,missing=0;
        for(OfficeDual.Page pg:doc.pages)for(OfficeDual.Box b:pg.boxes){
            if(b.kind!=1||docxSkip(b))continue;
            String rb=OfficeDual.refBase(b);
            if(mediaRid.containsKey(rb))continue;
            byte[] data=doc.media.get(rb);
            if(data==null)data=doc.media.get(b.ref);
            if(data==null||data.length==0){ missing++; continue; }
            if(BrushVector.isVec(data)){ // LX5.2 矢量笔画导出DOCX时栅格化PNG锚定,画作保留
                data=BrushVector.rasterPng(data);
                if(data==null){ missing++; continue; } }
            boolean brush=rb.contains("brush-");
            String ext=CoreLogic.imageExt(data,rb);
            String name=brush?("brush-"+(++brushN)+"."+ext):("image"+(++imgN)+"."+ext);
            String rid="rId"+(10+mediaRid.size());
            mediaRid.put(rb,rid); mediaName.put(rb,name);
            mediaParts.put("word/media/"+name,data); }
        int texts=0,tables=0,pics=0,brushes=0,shapes=0,skipped=0;
        StringBuilder body=new StringBuilder();
        int relH=251658240,id=1;
        for(int pi=0;pi<doc.pages.size();pi++){
            OfficeDual.Page pg=doc.pages.get(pi);
            StringBuilder anchored=new StringBuilder();
            java.util.Set<String> emittedTables=new java.util.HashSet<String>();
            List<String> floatingTables=new ArrayList<String>();
            for(OfficeDual.Box b:pg.boxes){
                if(docxSkip(b)){ skipped++; continue; }
                String rb=OfficeDual.refBase(b);
                if(CoreLogic.isRef(rb,CoreLogic.RK_BOOKMARK)){ skipped++; continue; }
                relH+=1024; id++;
                if(OfficeDual.isMdTableCell(b)){
                    String key=OfficeDual.mdTableKey(pg,b);
                    if(emittedTables.contains(key))continue;
                    emittedTables.add(key); tables++;
                    floatingTables.add(tableXml(pg,b)); continue; }
                if(b.kind==1){
                    String rid=mediaRid.get(rb);
                    if(rid==null)continue;
                    boolean brush=rb.contains("brush-");
                    if(brush)brushes++; else pics++;
                    anchored.append(picXml(b,relH,id,rid,
                        (brush?"画笔笔画 ":"图片 ")+mediaName.get(rb)));
                    continue; }
                if(CoreLogic.isRef(rb,CoreLogic.RK_PAGEBG)){
                    String cv=rb.substring(7);
                    float[] ck=ColorLogic.parseCmyk(cv);
                    Integer ca=ColorLogic.parseArgb(cv);
                    int col=ck!=null?ColorLogic.cmykToArgb(ck)
                        :ca!=null?ca.intValue():0xFFFFFFFF;
                    shapes++;
                    anchored.append(shapeXml(b,relH,id,"rect",col,false,false,null));
                    continue; }
                if(CoreLogic.isRef(rb,CoreLogic.RK_SHAPE)){
                    String k=rb.substring(6);
                    String prst=k.equals("round")?"roundRect":k.equals("ellipse")?"ellipse"
                        :k.equals("triangle")?"triangle":k.equals("diamond")?"diamond"
                        :k.equals("arrow")?"rightArrow":k.equals("star")?"star5"
                        :k.equals("line")?"line":"rect";
                    int col=OfficeDual.fmtColor(b,0xFFDCE9F7);
                    shapes++;
                    anchored.append(shapeXml(b,relH,id,prst,col,
                        k.equals("line"),k.equals("line"),
                        b.text!=null&&b.text.trim().length()>0?b.text:null));
                    continue; }
                String text=b.text==null?"":b.text;
                if(text.trim().length()==0)continue;
                texts++;
                Integer hlArgb=null; String hl=OfficeDual.fmtVal(b,"hl");
                if(hl.length()>0){ hlArgb=ColorLogic.parseArgb(hl);
                    float[] hlk=ColorLogic.parseCmyk(hl);
                    if(hlArgb==null&&hlk!=null)hlArgb=ColorLogic.cmykToArgb(hlk); }
                anchored.append(shapeXml(b,relH,id,"rect",
                    hlArgb!=null?hlArgb.intValue():0xFFFFFFFF,hlArgb==null,false,text)); }
            body.append("<w:p><w:pPr><w:spacing w:before=\"0\" w:after=\"0\" w:line=\"20\" ")
                .append("w:lineRule=\"exact\"/></w:pPr>").append(anchored).append("</w:p>");
            for(String ft:floatingTables)body.append(ft).append("<w:p/>");
            if(pi<doc.pages.size()-1)
                body.append("<w:p><w:r><w:br w:type=\"page\"/></w:r></w:p>"); }
        OfficeDual.Page first=doc.pages.isEmpty()?new OfficeDual.Page():doc.pages.get(0);
        String sect="<w:sectPr><w:pgSz w:w=\""+twipOf(first.w)+"\" w:h=\""+twipOf(first.h)
            +"\""+(first.w>first.h?" w:orient=\"landscape\"":"")+"/>"
            +"<w:pgMar w:top=\"0\" w:right=\"0\" w:bottom=\"0\" w:left=\"0\" w:header=\"0\" "
            +"w:footer=\"0\" w:gutter=\"0\"/><w:cols w:space=\"0\"/><w:docGrid w:linePitch=\"360\"/>"
            +"</w:sectPr>";
        String document="<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
            +"<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" "
            +"xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\" "
            +"xmlns:wp=\"http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing\" "
            +"xmlns:a=\"http://schemas.openxmlformats.org/drawingml/2006/main\" "
            +"xmlns:pic=\"http://schemas.openxmlformats.org/drawingml/2006/picture\" "
            +"xmlns:wps=\"http://schemas.microsoft.com/office/word/2010/wordprocessingShape\" "
            +"xmlns:mc=\"http://schemas.openxmlformats.org/markup-compatibility/2006\" "
            +"mc:Ignorable=\"wps\"><w:body>"+body+sect+"</w:body></w:document>";
        StringBuilder rels=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            +"<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for(Map.Entry<String,String> e:mediaRid.entrySet())
            rels.append("<Relationship Id=\"").append(e.getValue())
                .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/image\" Target=\"media/")
                .append(mediaName.get(e.getKey())).append("\"/>");
        rels.append("</Relationships>");
        String styles="<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            +"<w:styles xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\">"
            +"<w:docDefaults><w:rPrDefault><w:rPr><w:rFonts w:ascii=\"Calibri\" w:hAnsi=\"Calibri\" "
            +"w:eastAsia=\"Microsoft YaHei\"/><w:sz w:val=\"24\"/></w:rPr></w:rPrDefault>"
            +"<w:pPrDefault><w:pPr><w:spacing w:after=\"0\" w:line=\"324\" w:lineRule=\"auto\"/></w:pPr>"
            +"</w:pPrDefault></w:docDefaults>"
            +"<w:style w:type=\"paragraph\" w:default=\"1\" w:styleId=\"Normal\">"
            +"<w:name w:val=\"Normal\"/></w:style></w:styles>";
        String core="<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            +"<cp:coreProperties xmlns:cp=\"http://schemas.openxmlformats.org/package/2006/metadata/core-properties\" "
            +"xmlns:dc=\"http://purl.org/dc/elements/1.1/\">"
            +"<dc:title>"+xesc(doc.title)+"</dc:title><dc:creator>LX Office</dc:creator>"
            +"</cp:coreProperties>";
        StringBuilder ct=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            +"<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
            +"<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
            +"<Default Extension=\"xml\" ContentType=\"application/xml\"/>");
        java.util.Set<String> exts=new java.util.HashSet<String>();
        for(String n:mediaName.values())exts.add(n.substring(n.lastIndexOf('.')+1));
        for(String e:exts)ct.append("<Default Extension=\"").append(e)
            .append("\" ContentType=\"").append(CoreLogic.imageMime(e)).append("\"/>");
        ct.append("<Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/>")
          .append("<Override PartName=\"/word/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml\"/>")
          .append("<Override PartName=\"/docProps/core.xml\" ContentType=\"application/vnd.openxmlformats-package.core-properties+xml\"/>")
          .append("</Types>");
        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        ZipOutputStream z=new ZipOutputStream(bos);
        OfficeDual.zipPut(z,"[Content_Types].xml",ct.toString());
        OfficeDual.zipPut(z,"_rels/.rels","<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            +"<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
            +"<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/>"
            +"<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties\" Target=\"docProps/core.xml\"/>"
            +"</Relationships>");
        OfficeDual.zipPut(z,"word/document.xml",document);
        OfficeDual.zipPut(z,"word/styles.xml",styles);
        OfficeDual.zipPut(z,"word/_rels/document.xml.rels",rels.toString());
        OfficeDual.zipPut(z,"docProps/core.xml",core);
        for(Map.Entry<String,byte[]> e:mediaParts.entrySet()){
            z.putNextEntry(new ZipEntry(e.getKey()));
            z.write(e.getValue()); z.closeEntry(); }
        z.close();
        lastExportStats="DOCX锚定导出:"+doc.pages.size()+" 页 · 文字 "+texts
            +" · 表格 "+tables+" · 图片 "+pics+" · 画笔笔画 "+brushes
            +" · 形状 "+shapes+(skipped>0?" · 隐藏/书签跳过 "+skipped:"")
            +(missing>0?" · 缺媒体 "+missing:"");
        return bos.toByteArray(); }
}
