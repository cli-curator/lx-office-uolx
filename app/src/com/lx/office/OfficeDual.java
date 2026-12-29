package com.lx.office;
import java.io.*;
import java.util.*;
/** IR盒子为编辑真相(XPS固定坐标);PDF套矢量组装见VectorPdf,零光栅化。 */
final class OfficeDual {
    static final class Box { int id,x,y,w,h,kind,style,font; String text="",ref="";
        Box(){} Box(int x,int y,int w,int h,String t,int f){this.x=x;this.y=y;this.w=w;this.h=h;text=t;font=f;} }
    // 6.5 直接编辑格式:颜色/字体/设计存 ref 后缀 |fmt:c=cmyk-C-M-Y-K;a=AA(alpha,CMYK无透明度单独存);f=sans|serif|mono|kai;d=plain|italic|underline|highlight;s=super(6.6上标)
    // 随 document.fb/IR 保存,旧阅读器忽略后缀;refBase() 给原有前缀逻辑(shape:/link:/header 等)用。
    static String refBase(Box b){ if(b==null||b.ref==null)return "";
        int i=b.ref.indexOf("|fmt:"); return i>=0?b.ref.substring(0,i):b.ref; }
    static String fmtVal(Box b,String k){ if(b==null||b.ref==null)return "";
        int i=b.ref.indexOf("|fmt:"); if(i<0)return "";
        for(String kv:b.ref.substring(i+5).split(";")){ int e=kv.indexOf('=');
            if(e>0&&kv.substring(0,e).equals(k))return kv.substring(e+1); } return ""; }
    // 7.3 格式后缀表驱动:存储顺序 c,a,f,d,s,g;默认值不落盘(a=FF/d=plain/s 非 super)
    // 7.7 g=表格网格样式(TableLogic.Style.format,随 IR 保存,旧阅读器忽略)
    // 7.7 m=插入模式(repel 排斥默认不落盘/overlay 叠加,随元素保存)
    // 7.7 l=形状层(upper 上层默认不落盘/lower 下层衬文字);a=透明度 alpha
    private static final String[][] FMT_TABLE={
        {"c",""},{"a","FF"},{"f",""},{"d","plain"},{"s",""},{"g",""},{"m","repel"},{"l","upper"},{"p",""},{"w","square"},{"u","0"},{"pin","1"},{"bw",""},{"v","1"},{"bm","normal"},{"fx","none"},{"nm",""},{"fh","0"},{"fv","0"},{"rf","0"},{"clr","0"},{"mk","none"},{"lt","0"},{"cp","0"},{"fl","none"},{"it","0"},{"ul","0"},{"st","0"},{"hl",""},{"wb",""}}; // LX2.5 斜体/下划/删除/高亮色独立键可叠加随IR保存; // LX2.4 图层设置入表:显隐/混合/Fx/名/翻转/参考/清除/蒙版/锁透明/剪贴/滤镜,随IR保存
    static void setFmt(Box b,String k,String v){
        StringBuilder fm=new StringBuilder();
        for(String[] r:FMT_TABLE){
            String val=r[0].equals(k)?(v==null?"":v):fmtVal(b,r[0]);
            if(r[0].equals("s")){ if("super".equals(val))fm.append("s=super;"); }
            else if(val.length()>0&&!(r[0].equals("a")?val.equalsIgnoreCase(r[1]):val.equals(r[1])))
                fm.append(r[0]).append('=').append(val).append(';'); }
        b.ref=refBase(b)+(fm.length()>0?"|fmt:"+fm:""); }
    /** 6.5 颜色以 CMYK 为准(c=cmyk-C-M-Y-K,0-100);屏幕预览转 RGB 近似,
     *  打印提示:屏幕与印刷成品会有变色,以 CMYK 数值为准。旧 ARGB/RRGGBB 仍可读。 */
    static float[] fmtCmyk(Box b){ String c=fmtVal(b,"c");
        if(!c.startsWith("cmyk-"))return null;
        String[] v=c.substring(5).split("-"); if(v.length!=4)return null;
        float[] o=new float[4];
        try{ for(int i=0;i<4;i++)o[i]=CoreLogic.clampI(Integer.parseInt(v[i]),0,100)/100f; }
        catch(Throwable e){ return null; } return o; }
    /** 7.1 所有颜色 CMYK ⇄ ARGB 互转走 ColorLogic 中央一处:
     *  CMYK 存印刷值,ARGB 为屏幕值;alpha 单独存 a=AA 不丢。 */
    static int cmykToRgb(float[] k){ return ColorLogic.cmykToArgb(k); }
    static int fmtAlpha(Box b){ String a=fmtVal(b,"a");
        if(a.length()==2)try{ return Integer.parseInt(a,16); }catch(Throwable e){}
        return 255; }
    /** 存储的旧 ARGB/RGB 原值(无则 null),不做往返避免色移。 */
    static Integer fmtStoredArgb(Box b){ String c=fmtVal(b,"c");
        if(c.startsWith("cmyk-"))return null;
        return ColorLogic.parseArgb(c); }
    /** 任意存储颜色 -> CMYK:存 CMYK 直接读,存旧 ARGB/RGB 互转得到。 */
    static float[] fmtCmykAny(Box b){ float[] k=fmtCmyk(b);
        if(k!=null)return k;
        Integer argb=fmtStoredArgb(b);
        return argb==null?null:ColorLogic.argbToCmyk(argb.intValue()); }
    /** 任意存储颜色 -> ARGB:存 ARGB 原值,存 CMYK 互转+alpha。无颜色返回 def。 */
    static int fmtColor(Box b,int def){ float[] k=fmtCmyk(b);
        if(k!=null)return ColorLogic.cmykToArgb(k,fmtAlpha(b));
        Integer argb=fmtStoredArgb(b);
        return argb==null?def:argb.intValue(); }
    /** 6.6 上标:整盒文字缩小并抬高基线(数字标记/注释号);与颜色/字体/设计可叠加。 */
    static boolean isSuper(Box b){ return "super".equals(fmtVal(b,"s")); }
    static int clampPpi(int ppi){ return CoreLogic.clampPpi(ppi); }
    static final class Page { int w=21000,h=29700; List<Box> boxes=new ArrayList<Box>(); }
    static final class Doc { String title="未命名文档"; List<Page> pages=new ArrayList<Page>();
        boolean readOnly=false; String sealHash="";
        // 代码视图可编辑字段(3.5):manifest producer/layout 与 _rels/.rels 原文
        String producer="LX Office"; String layout="fixed-locked"; String relsXml=null;
        // 4.0 排版锁定:默认锁坐标/尺寸/字号,流式重排默认关,打开绝不重排
        boolean layoutLocked=true; boolean flowReflow=false; String layoutDigest="";
        // 4.8 PDF 设计层:背景呈现原设计,文字/图片盒为隐藏层(bit16)不双画
        boolean pdfDesign=false;
        // 5.6 分支:打开时按 manifest 申报(UOTX/UOTX/X,旧1.1为空);导出选择后更新。
        String branch="UOTX/X"; String formatVersion="1.5";
        int ppi=300; // 10.3 PPI创建时定版不能再改,随manifest走
        boolean cmykMode=false; // LX1.9 新建选CMYK还是ARGB创建定版单色板,编辑期不能切换
        String fontFamily="Noto Sans CJK SC (embedded)";
        java.util.Map<String,byte[]> fontParts=new java.util.LinkedHashMap<String,byte[]>();
        java.util.Map<String,byte[]> media=new java.util.LinkedHashMap<String,byte[]>(); }

    static Doc parseFb(byte[] b){
        Doc doc=new Doc(); int root=UotxTools.rd32(b,0);
        doc.title=UotxTools.fbStr(b,root,3); if(doc.title.length()==0)doc.title="UOTX 文档";
        int fo=UotxTools.field(b,root,4); int pp=fo+UotxTools.rd32(b,fo); int np=UotxTools.rd32(b,pp);
        for(int i=0;i<np;i++){ int e=pp+4+i*4; int pg=e+UotxTools.rd32(b,e); Page p=new Page();
            int wf=UotxTools.field(b,pg,0); if(wf!=0)p.w=UotxTools.rd32(b,wf);
            int hf=UotxTools.field(b,pg,1); if(hf!=0)p.h=UotxTools.rd32(b,hf);
            int bf=UotxTools.field(b,pg,2);
            if(bf!=0){ int bp=bf+UotxTools.rd32(b,bf); int nb=UotxTools.rd32(b,bp);
                for(int j=0;j<nb;j++){ int be=bp+4+j*4; int bx=be+UotxTools.rd32(b,be); Box box=new Box();
                    box.id=ival(b,bx,0); box.x=ival(b,bx,1); box.y=ival(b,bx,2);
                    box.w=ival(b,bx,3); box.h=ival(b,bx,4);
                    int kf=UotxTools.field(b,bx,5); box.kind=kf==0?0:(b[kf]&0xff);
                    box.text=UotxTools.fbStr(b,bx,6);
                    int sf=UotxTools.field(b,bx,7); box.style=sf==0?0:(b[sf]&0xff);
                    int ff=UotxTools.field(b,bx,8); box.font=ff==0?120:UotxTools.rd16(b,ff);
                    if(box.font==0)box.font=120;
                    box.ref=UotxTools.fbStr(b,bx,9); p.boxes.add(box); } }
            doc.pages.add(p); }
        if(doc.pages.isEmpty())doc.pages.add(new Page());
        return doc;
    }
    /** 布局指纹:只含页尺寸+盒子坐标/尺寸/类型/样式/字号/ref,不含正文。
     *  改文字不算漂移;任何盒子被挪动/缩放/改字号,指纹立刻变化。 */
    static String layoutDigest(Doc doc){
        StringBuilder sb=new StringBuilder("UOTX-LAYOUT-v1\n");
        for(Page pg:doc.pages){ sb.append("page ").append(pg.w).append('x').append(pg.h).append('\n');
            for(Box b:pg.boxes){ if(LineEditLogic.shouldRemove(b.kind,refBase(b),b.text))continue; // 8.7 空盒不入指纹
                sb.append(b.x).append(',').append(b.y).append(',')
                .append(b.w).append(',').append(b.h).append(',').append(b.kind).append(',')
                .append(b.style).append(',').append(b.font).append(',')
                .append(b.ref==null?"":b.ref).append('\n'); } }
        return UotxTools.sha256(sb.toString().getBytes(UotxTools.UTF8)); }
    static java.util.List<String> layoutLines(Doc doc){
        java.util.List<String> out=new ArrayList<String>();
        for(int i=0;i<doc.pages.size();i++){ Page pg=doc.pages.get(i);
            out.add("page"+i+" "+pg.w+"x"+pg.h);
            for(Box b:pg.boxes){ if(LineEditLogic.shouldRemove(b.kind,refBase(b),b.text))continue;
                out.add(i+":"+b.x+","+b.y+","+b.w+","+b.h+",k"+b.kind
                +",s"+b.style+",f"+b.font+","+(b.ref==null?"":b.ref)); } }
        return out; }
    static int ival(byte[] b,int t,int s){int f=UotxTools.field(b,t,s);return f==0?0:UotxTools.rd32(b,f);}

    static byte[] buildFb(Doc doc){
        UotxTools.FbOut fb=new UotxTools.FbOut();
        fb.u32(0); fb.bytes(new byte[]{'U','O','T','X'});
        int[][] d=new int[5][]; d[1]=UotxTools.f(2,2,1); d[2]=UotxTools.f(2,2,1);
        d[0]=UotxTools.fo(-1); d[3]=UotxTools.fo(-1); d[4]=UotxTools.fo(-1);
        int docPos=fb.table(5,d);
        int magicPos=fb.string("UOTX"); int titlePos=fb.string(doc.title);
        int pagesVec=fb.offsetVector(doc.pages.size());
        fb.patches.get(0)[1]=magicPos; fb.patches.get(1)[1]=titlePos; fb.patches.get(2)[1]=pagesVec;
        int idc=1;
        for(int i=0;i<doc.pages.size();i++){ Page p=doc.pages.get(i);
            int base=fb.patches.size();
            int[][] pg=new int[3][]; pg[0]=UotxTools.f(4,4,p.w); pg[1]=UotxTools.f(4,4,p.h); pg[2]=UotxTools.fo(-1);
            int pagePos=fb.table(3,pg); fb.patchVecElem(pagesVec,i,pagePos);
            // 8.7 删除彻底:序列化中央剪除删空残留空盒,保存重开无空编辑目标
            List<Box> keep=new ArrayList<Box>();
            for(Box bx0:p.boxes)if(!LineEditLogic.shouldRemove(bx0.kind,refBase(bx0),bx0.text)||"1".equals(fmtVal(bx0,"clr")))keep.add(bx0); // LX2.4 已清除图层保留
            int boxesVec=fb.offsetVector(keep.size()); fb.patches.get(base)[1]=boxesVec;
            for(int j=0;j<keep.size();j++){ Box box=keep.get(j);
                int bb=fb.patches.size();
                int[][] bx=new int[10][];
                bx[0]=UotxTools.f(4,4,idc++); bx[1]=UotxTools.f(4,4,box.x); bx[2]=UotxTools.f(4,4,box.y);
                bx[3]=UotxTools.f(4,4,box.w); bx[4]=UotxTools.f(4,4,box.h);
                bx[5]=UotxTools.f(1,1,box.kind); bx[6]=UotxTools.fo(-1);
                bx[7]=UotxTools.f(1,1,box.style); bx[8]=UotxTools.f(2,2,box.font); bx[9]=UotxTools.fo(-1);
                int boxPos=fb.table(10,bx); fb.patchVecElem(boxesVec,j,boxPos);
                int tp=fb.string(box.text==null?"":box.text); int rp=fb.string(box.ref==null?"":box.ref);
                fb.patches.get(bb)[1]=tp; fb.patches.get(bb+1)[1]=rp; } }
        return fb.finish(docPos);
    }

    static boolean exportSkipped(Box b){
        return (b.style&16)!=0||"0".equals(fmtVal(b,"v"))
         ||"1".equals(fmtVal(b,"rf"))||"1".equals(fmtVal(b,"clr")); }
    /** LX3.8 MD表格:单元格转义竖线/反斜线,换行用<br>,表头分隔行真GFM语法。 */
    static String mdCell(Box b){
        String t=b==null||b.text==null?"":b.text.trim();
        t=t.replace("\\","\\\\").replace("|","\\|")
           .replace("\r\n","<br>").replace("\n","<br>").replace("\r","<br>");
        if(b!=null){
            if((b.style&3)==1&&t.length()>0)t="**"+t+"**";
            if("1".equals(fmtVal(b,"it"))||"italic".equals(fmtVal(b,"d")))t="*"+t+"*";
            if("1".equals(fmtVal(b,"st")))t="~~"+t+"~~";
            if("1".equals(fmtVal(b,"ul"))||"underline".equals(fmtVal(b,"d")))t="<u>"+t+"</u>";
            if(fmtVal(b,"hl").length()>0&&t.length()>0)t="=="+t+"==";
        }
        return t; }
    static boolean isMdTableCell(Box b){
        return b!=null&&b.kind!=1&&(CoreLogic.isRef(refBase(b),CoreLogic.RK_TABLE)
            ||TableLogic.isLegacyCell(b.kind)); }
    static String mdTableKey(Page pg,Box b){
        if(CoreLogic.isRef(refBase(b),CoreLogic.RK_TABLE))
            return "g:"+TableLogic.groupOf(refBase(b));
        int[][] arr=new int[pg.boxes.size()][5]; int sel=-1;
        for(int i=0;i<pg.boxes.size();i++){Box x=pg.boxes.get(i);
            arr[i]=new int[]{x.x,x.y,x.w,x.h,x.kind}; if(x==b)sel=i;}
        int[] g=TableLogic.legacyGroupIndices(arr,sel);
        return "legacy:"+(g.length>0?g[0]:sel); }
    static List<Box> mdTableCells(Page pg,Box b){
        List<Box> out=new ArrayList<Box>(); String key=mdTableKey(pg,b);
        for(Box x:pg.boxes)if(isMdTableCell(x)&&!exportSkipped(x)
            &&mdTableKey(pg,x).equals(key))out.add(x);
        if(out.isEmpty())out.add(b); return out; }
    /** 表格组 -> 行列网格:显式ref行列优先,缺失/旧表按坐标聚行列,空格补齐不丢列。 */
    static Box[][] mdTableGrid(List<Box> cells){
        int maxR=-1,maxC=-1; boolean explicit=true;
        for(Box b:cells){int r=TableLogic.rowOf(refBase(b)),c=TableLogic.colOf(refBase(b));
            if(r<0||c<0)explicit=false; else {maxR=Math.max(maxR,r);maxC=Math.max(maxC,c);}}
        if(explicit&&maxR>=0&&maxC>=0){
            Box[][] g=new Box[maxR+1][maxC+1];
            for(Box b:cells)g[TableLogic.rowOf(refBase(b))][TableLogic.colOf(refBase(b))]=b;
            return g; }
        List<Box> sorted=new ArrayList<Box>(cells);
        Collections.sort(sorted,new Comparator<Box>(){public int compare(Box a,Box b){
            return a.y!=b.y?a.y-b.y:a.x-b.x;}});
        List<List<Box>> rows=new ArrayList<List<Box>>();
        for(Box b:sorted){List<Box> row=null;
            for(List<Box> r:rows)if(Math.abs(r.get(0).y-b.y)<=300){row=r;break;}
            if(row==null){row=new ArrayList<Box>();rows.add(row);} row.add(b);}
        int cols=1; for(List<Box> r:rows){Collections.sort(r,new Comparator<Box>(){
            public int compare(Box a,Box b){return a.x-b.x;}}); cols=Math.max(cols,r.size());}
        Box[][] g=new Box[rows.size()][cols];
        for(int r=0;r<rows.size();r++)for(int c=0;c<rows.get(r).size();c++)g[r][c]=rows.get(r).get(c);
        return g; }
    static String mdTable(Page pg,Box first,boolean md){
        Box[][] g=mdTableGrid(mdTableCells(pg,first)); if(g.length==0)return "";
        StringBuilder sb=new StringBuilder();
        for(int r=0;r<g.length;r++){
            if(md)sb.append("|");
            for(int c=0;c<g[r].length;c++){
                if(md)sb.append(" ").append(mdCell(g[r][c])).append(" |");
                else {if(c>0)sb.append("\t");
                    sb.append(g[r][c]==null||g[r][c].text==null?"":g[r][c].text.trim()
                        .replace("\n"," "));}}
            sb.append("\n");
            if(md&&r==0){sb.append("|");
                for(int c=0;c<g[r].length;c++){Box h=g[r][c];
                    sb.append(h!=null&&(h.style&64)!=0?" :---: |"
                        :h!=null&&(h.style&128)!=0?" ---: |":" --- |");}
                sb.append("\n");}}
        sb.append("\n"); return sb.toString(); }
    /** 纯文本提取:阅读序,表格组整组输出真MD表格(表头+分隔行+转义),不逐格散段。 */
    static String extractText(Doc doc,boolean md){
        StringBuilder sb=new StringBuilder();
        if(md)sb.append("# ").append(doc.title).append("\n\n");
        else sb.append(doc.title).append("\n\n");
        for(int i=0;i<doc.pages.size();i++){ Page pg=doc.pages.get(i);
            if(md)sb.append("## 第").append(i+1).append("页\n\n");
            else sb.append("----- 第").append(i+1).append("页 -----\n\n");
            List<Box> sorted=new ArrayList<Box>(pg.boxes);
            Collections.sort(sorted,new Comparator<Box>(){public int compare(Box a,Box b){
                if(Math.abs(a.y-b.y)>300)return a.y-b.y; return a.x-b.x; }});
            java.util.Set<String> emitted=new java.util.HashSet<String>();
            for(Box b:sorted){
                if(exportSkipped(b))continue;
                String rb=refBase(b);
                if(CoreLogic.isRef(rb,CoreLogic.RK_SHAPE)
                    ||CoreLogic.isRef(rb,CoreLogic.RK_PAGEBG)
                    ||CoreLogic.isRef(rb,CoreLogic.RK_BOOKMARK))continue;
                if(isMdTableCell(b)){String key=mdTableKey(pg,b);
                    if(emitted.contains(key))continue; emitted.add(key);
                    sb.append(mdTable(pg,b,md)); continue;}
                if(b.kind==1){ if(rb.contains("brush-"))continue;
                    sb.append(md?"![图片]\n\n":"[图片]\n\n"); continue; }
                String t=b.text==null?"":b.text.trim(); if(t.length()==0)continue;
                if(md){
                    if((b.style&3)==1)t="**"+t+"**";
                    if("1".equals(fmtVal(b,"it"))||"italic".equals(fmtVal(b,"d")))t="*"+t+"*";
                    if("1".equals(fmtVal(b,"st")))t="~~"+t+"~~";
                    if("1".equals(fmtVal(b,"ul"))||"underline".equals(fmtVal(b,"d")))
                        t="<u>"+t+"</u>";
                    if(fmtVal(b,"hl").length()>0)t="=="+t+"==";
                    if((b.style&3)==2)t="> "+t.replace("\n","\n> ");
                }
                sb.append(t).append("\n\n"); } }
        return sb.toString(); }

    static String xmlEsc(String t){ return t.replace("&","&amp;").replace("<","&lt;")
        .replace(">","&gt;").replace("\"","&quot;"); }
    static String colName(int c){ StringBuilder sb=new StringBuilder(); c++;
        while(c>0){ int m=(c-1)%26; sb.insert(0,(char)('A'+m)); c=(c-1)/26; } return sb.toString(); }
    /** 检测表格盒子:同页按 y 聚行(容差300=3mm),每行>=2盒且>=2行视为表格,行内按 x 排。 */
    static boolean isTableCellX(Box b){return CoreLogic.isRef(refBase(b),CoreLogic.RK_TABLE);}
    static List<List<List<Box>>> detectTables(Doc doc){
        List<List<List<Box>>> tables=new ArrayList<List<List<Box>>>();
        for(Page pg:doc.pages){
            List<Box> txt=new ArrayList<Box>();
            for(Box b:pg.boxes)if(b.kind!=1&&!exportSkipped(b)&&b.text!=null&&b.text.trim().length()>0&&!CoreLogic.isRef(refBase(b),CoreLogic.RK_SHAPE)&&!CoreLogic.isRef(refBase(b),CoreLogic.RK_PAGEBG)&&!CoreLogic.isRef(refBase(b),CoreLogic.RK_BOOKMARK))txt.add(b);
            Collections.sort(txt,new Comparator<Box>(){public int compare(Box a,Box b){
                return a.y!=b.y?a.y-b.y:a.x-b.x; }});
            List<List<Box>> rows=new ArrayList<List<Box>>();
            for(Box b:txt){ List<Box> row=null;
                for(List<Box> r:rows)if(Math.abs(r.get(0).y-b.y)<=300){row=r;break;}
                if(row==null){row=new ArrayList<Box>();rows.add(row);} row.add(b); }
            List<List<Box>> grid=new ArrayList<List<Box>>();
            for(List<Box> r:rows)if(r.size()>=2){
                Collections.sort(r,new Comparator<Box>(){public int compare(Box a,Box b){return a.x-b.x;}});
                grid.add(r); }
            if(grid.size()>=2)tables.add(grid); }
        return tables; }
    /** 表格导出 XLSX:OOXML zip 自写,每张检测到的表格一个工作表;无表格时回退全文字盒子一列。 */
    static byte[] extractXlsx(Doc doc) throws Exception {
        List<List<List<Box>>> tables=detectTables(doc);
        List<List<List<String>>> sheets=new ArrayList<List<List<String>>>();
        List<String> names=new ArrayList<String>();
        if(tables.isEmpty()){ List<List<String>> sh=new ArrayList<List<String>>();
            for(Page pg:doc.pages)for(Box b:pg.boxes)if(b.kind!=1&&b.text!=null&&b.text.trim().length()>0){
                List<String> r=new ArrayList<String>(); r.add(b.text); sh.add(r); }
            sheets.add(sh); names.add("文字"); }
        else for(int i=0;i<tables.size();i++){ List<List<String>> sh=new ArrayList<List<String>>();
            for(List<Box> row:tables.get(i)){ List<String> r=new ArrayList<String>();
                for(Box b:row)r.add(b.text==null?"":b.text); sh.add(r); }
            sheets.add(sh); names.add("表格"+(i+1)); }
        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        java.util.zip.ZipOutputStream z=new java.util.zip.ZipOutputStream(bos);
        StringBuilder ct=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            +"<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
            +"<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
            +"<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
            +"<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>");
        for(int i=0;i<sheets.size();i++)ct.append("<Override PartName=\"/xl/worksheets/sheet")
            .append(i+1).append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
        ct.append("</Types>");
        zipPut(z,"[Content_Types].xml",ct.toString());
        zipPut(z,"_rels/.rels","<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            +"<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
            +"<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>");
        StringBuilder wb=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            +"<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
            +"xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets>");
        StringBuilder wr=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            +"<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for(int i=0;i<sheets.size();i++){ wb.append("<sheet name=\"").append(xmlEsc(names.get(i)))
                .append("\" sheetId=\"").append(i+1).append("\" r:id=\"rId").append(i+1).append("\"/>");
            wr.append("<Relationship Id=\"rId").append(i+1)
              .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
              .append(i+1).append(".xml\"/>"); }
        wb.append("</sheets></workbook>"); wr.append("</Relationships>");
        zipPut(z,"xl/workbook.xml",wb.toString());
        zipPut(z,"xl/_rels/workbook.xml.rels",wr.toString());
        for(int i=0;i<sheets.size();i++){ StringBuilder sh=new StringBuilder(
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            +"<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
            List<List<Box>> tbl=i<tables.size()?tables.get(i):null;
            if(tbl!=null&&!tbl.isEmpty()){sh.append("<cols>");
                for(int c=0;c<tbl.get(0).size();c++)
                    sh.append("<col min=\"").append(c+1).append("\" max=\"").append(c+1)
                      .append("\" width=\"").append(String.format(Locale.US,"%.1f",
                        Math.max(8,tbl.get(0).get(c).w/100.0*0.55)))
                      .append("\" customWidth=\"1\"/>");
                sh.append("</cols>");}
            sh.append("<sheetData>");
            List<List<String>> rows=sheets.get(i);
            for(int r=0;r<rows.size();r++){ sh.append("<row r=\"").append(r+1).append("\"");
                if(tbl!=null&&r<tbl.size()&&!tbl.get(r).isEmpty())
                    sh.append(" ht=\"").append(String.format(Locale.US,"%.1f",
                        Math.max(15,tbl.get(r).get(0).h/100.0*2.83)))
                      .append("\" customHeight=\"1\"");
                sh.append(">");
                List<String> row=rows.get(r);
                for(int c=0;c<row.size();c++)sh.append("<c r=\"").append(colName(c)).append(r+1)
                    .append("\" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
                    .append(xmlEsc(row.get(c))).append("</t></is></c>");
                sh.append("</row>"); }
            sh.append("</sheetData></worksheet>");
            zipPut(z,"xl/worksheets/sheet"+(i+1)+".xml",sh.toString()); }
        z.close(); return bos.toByteArray(); }
    static void zipPut(java.util.zip.ZipOutputStream z,String name,String content) throws Exception {
        z.putNextEntry(new java.util.zip.ZipEntry(name));
        z.write(content.getBytes("UTF-8")); z.closeEntry(); }

    /** 双套收尾:PDF套(矢量或原字节)+UOTX套(IR/media/字体部件)+绑定manifest。
     *  5.4 零光栅化:此处不再生成任何整页光栅图。 */
    static byte[] finishDual(Doc doc,byte[] pdfSet,long xref,String mode,
            String extraManifest,Map<String,byte[]> extraParts) throws Exception {
        return finishDual(doc,pdfSet,xref,mode,extraManifest,extraParts,true); }
    /** 5.6 分支收尾:xmlBranch=true=UOTX/X 1.3(XML元素写全并登记);
     *  false=UOTX 1.3(无XML:不写 document.xml/PublicRes.xml,rels/content-types 不登记)。 */
    static byte[] finishDual(Doc doc,byte[] pdfSet,long xref,String mode,
            String extraManifest,Map<String,byte[]> extraParts,boolean xmlBranch) throws Exception {
        doc.branch=UotxTools.branchName(xmlBranch); doc.formatVersion="1.5";
        // 8.5 已保存段落坐标冻结:落盘即钉死(pin=0 清除),保存重开坐标稳定
        for(Page pg:doc.pages)for(Box bx:pg.boxes)if(bx.kind!=1)setFmt(bx,"pin","1");
        byte[] fb=buildFb(doc);
        Map<String,byte[]> parts=UotxTools.opcParts(fb,"",doc.relsXml,xmlBranch);
        for(Map.Entry<String,byte[]> e:doc.media.entrySet())parts.put(e.getKey(),e.getValue());
        for(Map.Entry<String,byte[]> e:doc.fontParts.entrySet())parts.put(e.getKey(),e.getValue());
        if(extraParts!=null)for(Map.Entry<String,byte[]> e:extraParts.entrySet())
            parts.put(e.getKey(),e.getValue());
        if(xmlBranch){
            // UOTX/X:OFD ZIP+XML参考层加入XPS底:与IR同源的XML矢量描述,可互验/兜底解析
            parts.put("uotx/document.xml",OfdTools.documentXml(doc).getBytes(UotxTools.UTF8));
            parts.put("uotx/PublicRes.xml",OfdTools.publicResXml(doc,"../media")
                .getBytes(UotxTools.UTF8));
        } else {
            parts.remove("uotx/document.xml"); parts.remove("uotx/PublicRes.xml");
        }
        String man="{\"format\":\"UOTX\",\"formatVersion\":\"1.5\",\"weif\":\"10031-1(1.5)\",\"producer\":\""
            +CodeTools.esc(doc.producer)+"\",\"mode\":\""+mode+"\",\"layout\":\""
            +CodeTools.esc(doc.layout)+"\""
            +",\"layoutLock\":"+(doc.layoutLocked?"true":"false")
            +",\"flowReflow\":"+(doc.flowReflow?"true":"false")
            +",\"layoutDigest\":\""+layoutDigest(doc)+"\""
            +",\"colorMode\":\""+(doc.cmykMode?"CMYK":"ARGB")+"\""
            +",\"renderPpi\":"+clampPpi(doc.ppi)
            +",\"fontFamily\":\""+CodeTools.esc(doc.fontFamily)+"\",\"embeddedFont\":true"
            +(doc.pdfDesign?",\"pdfDesign\":true":"")
            +(doc.readOnly?",\"readOnly\":true,\"sealHash\":\""+doc.sealHash+"\"":"")
            +","+UotxTools.branchManifestJson(xmlBranch)
            +(extraManifest==null?"":extraManifest)
            +",\"sha256\":{"+UotxTools.partsShaJson(parts)+"}";
        // 8.3 落盘封印:覆盖改写原 sha256(XMP双写+manifest integrity),不留旧哈希
        boolean preservePdf=UotxTools.sealTag(pdfSet,"pdfSha256").length()!=64;
        byte[] sealedPdf=UotxTools.sealPdfSet(pdfSet,parts);
        man=man+UotxTools.integrityJson(sealedPdf,parts,UotxTools.sha256(fb),preservePdf)+"}";
        parts.put("META-INF/manifest.json",man.getBytes(UotxTools.UTF8));
        return UotxTools.cat(sealedPdf,UotxTools.MAGIC,UotxTools.zipParts(parts,xref));
    }
}
