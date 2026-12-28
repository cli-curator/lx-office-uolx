package com.lx.office;
import java.io.*;
import java.util.*;
import java.util.regex.*;
import java.util.zip.*;

/** OFD导出/导入 + UOTX/X XML参考层。LX2.7导出保真重写:
 * 旧版排版全乱根源:ID重复(字体/层/页/对象同为1)、无MaxUnitID、FillColor写成
 * 非法属性、媒体文件名带|fmt后缀、居中/右对齐一律X=0、不换行、无DeltaX、
 * 形状当文字、字体未嵌入、自定义Uotx属性进标准OFD。现按OFD规范:
 * 全局唯一ID、颜色子元素Value、DeltaX逐字距、对齐偏移、按盒宽换行、
 * 行距/斜体/高亮/下划/删除线/形状PathObject、子集字体嵌入Res。
 * 坐标单位mm,IR单位1/100mm;字号OFD为mm,IR为pt*10。 */
final class OfdTools {
    static String lastStats="";
    static final int FONT_ID=10;
    static final class Ids{int next;Ids(int s){next=s;}int alloc(){return next++;}}
    static String esc(String t){ return (t==null?"":t).replace("&","&amp;")
        .replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;"); }
    static String unesc(String t){ return t.replace("&lt;","<").replace("&gt;",">")
        .replace("&quot;","\"").replace("&apos;","'").replace("&amp;","&"); }
    static String mm(int units){ return String.format(Locale.US,"%.2f",units/100.0); }
    static String f3(double v){ return String.format(Locale.US,"%.3f",v); }
    static String boundary(OfficeDual.Box b){
        return mm(b.x)+" "+mm(b.y)+" "+mm(b.w)+" "+mm(b.h); }
    static boolean skipped(OfficeDual.Box b){
        return (b.style&16)!=0||"0".equals(OfficeDual.fmtVal(b,"v"))
         ||"1".equals(OfficeDual.fmtVal(b,"rf"))||"1".equals(OfficeDual.fmtVal(b,"clr")); }
    static String mediaFileName(String ref,Set<String> used){
        String base=ref==null?"image":ref;
        int fi=base.indexOf("|fmt:"); if(fi>=0)base=base.substring(0,fi);
        base=base.substring(base.lastIndexOf('/')+1);
        if(base.toLowerCase(Locale.US).endsWith(".lxvec")) // LX5.2 矢量笔画OFD导出为PNG媒体
            base=base.substring(0,base.length()-6)+".png";
        base=base.replaceAll("[^A-Za-z0-9._-]","_");
        if(base.length()==0||base.startsWith("."))base="image"+base;
        String name=base; int n=2;
        while(!used.add(name.toLowerCase(Locale.US))){
            int d=base.lastIndexOf('.');
            name=d>0?base.substring(0,d)+"-"+(n++)+base.substring(d):base+"-"+(n++); }
        return name; }
    /** refBase -> 资源ID;文件名另表,剥|fmt后缀防WPS找不到媒体。 */
    static Map<String,Integer> mediaIds(OfficeDual.Doc doc){
        Map<String,Integer> ids=new LinkedHashMap<String,Integer>(); int id=1000;
        for(OfficeDual.Page pg:doc.pages)for(OfficeDual.Box b:pg.boxes)
            if(b.kind==1&&!skipped(b)){String r=OfficeDual.refBase(b);
                if(r.length()>0&&!ids.containsKey(r))ids.put(r,id++);}
        return ids; }
    static Map<String,String> mediaNames(Map<String,Integer> ids){
        Map<String,String> names=new LinkedHashMap<String,String>();
        Set<String> used=new HashSet<String>();
        for(String ref:ids.keySet())names.put(ref,mediaFileName(ref,used));
        return names; }
    static String publicResXml(OfficeDual.Doc doc,String resPrefix){
        return publicResXml(doc,resPrefix,false,null); }
    static String publicResXml(OfficeDual.Doc doc,String resPrefix,boolean standard,String fontFile){
        Map<String,Integer> ids=mediaIds(doc); Map<String,String> names=mediaNames(ids);
        StringBuilder sb=new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
          .append("<ofd:Res xmlns:ofd=\"http://www.ofdspec.org/2016\"");
        if(!standard)sb.append(" Format=\"UOTX/X\" FormatVersion=\"1.5\"");
        sb.append(" BaseLoc=\"").append(esc(resPrefix)).append("\">\n<ofd:Fonts>\n")
          .append("<ofd:Font ID=\"").append(FONT_ID)
          .append("\" FontName=\"Noto Sans CJK SC\" FamilyName=\"Noto Sans CJK SC\" Charset=\"unicode\">");
        if(fontFile!=null)sb.append("<ofd:FontFile>").append(esc(fontFile)).append("</ofd:FontFile>");
        sb.append("</ofd:Font>\n</ofd:Fonts>\n<ofd:MultiMedias>\n");
        for(Map.Entry<String,Integer> e:ids.entrySet())
            sb.append("<ofd:MultiMedia ID=\"").append(e.getValue())
              .append("\" Type=\"Image\"><ofd:MediaFile>").append(esc(names.get(e.getKey())))
              .append("</ofd:MediaFile></ofd:MultiMedia>\n");
        sb.append("</ofd:MultiMedias>\n</ofd:Res>\n");
        return sb.toString(); }
    static boolean isTableCell(OfficeDual.Box b){ return b!=null&&b.kind!=1
        &&CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_TABLE); }
    static boolean isBookmark(OfficeDual.Box b){ return b!=null&&b.kind!=1
        &&CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_BOOKMARK); }
    static String rgbVal(int col){
        return ((col>>16)&255)+" "+((col>>8)&255)+" "+(col&255); }
    static String rgbAttr(String cmykStr){
        float[] k=ColorLogic.parseCmyk(cmykStr);
        int col=k!=null?ColorLogic.cmykToArgb(k):0xFF4D4D4D;
        return rgbVal(col); }
    static String fillColorXml(int col,int alpha){
        return "<ofd:FillColor Value=\""+rgbVal(col)+"\""
            +(alpha<255?" Alpha=\""+alpha+"\"":"")+"/>\n"; }
    static String strokeColorXml(int col,int alpha){
        return "<ofd:StrokeColor Value=\""+rgbVal(col)+"\""
            +(alpha<255?" Alpha=\""+alpha+"\"":"")+"/>\n"; }
    static double lineMul(OfficeDual.Box b){
        int[] pa=ParagraphLogic.decode(OfficeDual.fmtVal(b,"p"));
        return Math.max(0.5,pa[3]/100.0); }
    static double textWidthMm(String s,double sizeMm,VectorPdf.Font font){
        double w=0;
        for(int i=0;i<s.length();){int cp=s.codePointAt(i);i+=Character.charCount(cp);
            if(font!=null)w+=font.width1000(font.gid(cp))*sizeMm/1000.0;
            else w+=sizeMm*(cp>=0x2e80||cp==0x2022?1.0:0.5);}
        return w; }
    static List<String> wrapMm(String text,double widthMm,double sizeMm,VectorPdf.Font font){
        List<String> lines=new ArrayList<String>();
        for(String para:(text==null?"":text).split("\n",-1)){
            if(para.length()==0){lines.add("");continue;}
            int i=0;
            while(i<para.length()){
                int j=i; double w=0;
                while(j<para.length()){int cp=para.codePointAt(j);
                    double cw=textWidthMm(new String(Character.toChars(cp)),sizeMm,font);
                    if(w+cw>widthMm&&j>i)break;
                    w+=cw;j+=Character.charCount(cp);}
                if(j<=i)j=i+Character.charCount(para.codePointAt(i));
                lines.add(para.substring(i,j)); i=j;
                while(i<para.length()&&para.charAt(i)==' ')i++; } }
        return lines; }
    static String deltaX(String line,double sizeMm,double extra,VectorPdf.Font font){
        if(line.length()<=1)return "";
        StringBuilder sb=new StringBuilder();
        int n=line.codePointCount(0,line.length()); int idx=0;
        for(int i=0;i<line.length();){int cp=line.codePointAt(i);i+=Character.charCount(cp);
            if(idx>=n-1)break;
            if(sb.length()>0)sb.append(' ');
            sb.append(f3(textWidthMm(new String(Character.toChars(cp)),sizeMm,font)+extra));
            idx++; }
        return sb.toString(); }
    static String flipCtm(OfficeDual.Box b){
        boolean fh="1".equals(OfficeDual.fmtVal(b,"fh"));
        boolean fv="1".equals(OfficeDual.fmtVal(b,"fv"));
        if(!fh&&!fv)return "";
        return " CTM=\""+(fh?-1:1)+" 0 0 "+(fv?-1:1)+" "
            +f3(fh?b.w/100.0:0)+" "+f3(fv?b.h/100.0:0)+"\""; }
    static String shapeData(String kind,double w,double h){
        if("ellipse".equals(kind)){double cx=w/2,cy=h/2,rx=w/2,ry=h/2,k=0.5523;
            return "M "+f3(cx-rx)+" "+f3(cy)+" C "+f3(cx-rx)+" "+f3(cy-ry*k)+" "
             +f3(cx-rx*k)+" "+f3(cy-ry)+" "+f3(cx)+" "+f3(cy-ry)+" C "
             +f3(cx+rx*k)+" "+f3(cy-ry)+" "+f3(cx+rx)+" "+f3(cy-ry*k)+" "
             +f3(cx+rx)+" "+f3(cy)+" C "+f3(cx+rx)+" "+f3(cy+ry*k)+" "
             +f3(cx+rx*k)+" "+f3(cy+ry)+" "+f3(cx)+" "+f3(cy+ry)+" C "
             +f3(cx-rx*k)+" "+f3(cy+ry)+" "+f3(cx-rx)+" "+f3(cy+ry*k)+" "
             +f3(cx-rx)+" "+f3(cy)+" Z";}
        if("triangle".equals(kind))return "M "+f3(w/2)+" 0 L "+f3(w)+" "+f3(h)+" L 0 "+f3(h)+" Z";
        if("diamond".equals(kind))return "M "+f3(w/2)+" 0 L "+f3(w)+" "+f3(h/2)
            +" L "+f3(w/2)+" "+f3(h)+" L 0 "+f3(h/2)+" Z";
        if("line".equals(kind))return "M 0 "+f3(h/2)+" L "+f3(w)+" "+f3(h/2);
        if("arrow".equals(kind)){double my=h/2;
            return "M 0 "+f3(my-h*0.18)+" L "+f3(w*0.65)+" "+f3(my-h*0.18)
             +" L "+f3(w*0.65)+" 0 L "+f3(w)+" "+f3(my)+" L "+f3(w*0.65)+" "+f3(h)
             +" L "+f3(w*0.65)+" "+f3(my+h*0.18)+" L 0 "+f3(my+h*0.18)+" Z";}
        if("star".equals(kind)){StringBuilder sb=new StringBuilder();
            for(int i=0;i<10;i++){double ang=-Math.PI/2+i*Math.PI/5;
                double rr=(i%2==0)?0.5:0.21;
                sb.append(i==0?"M ":"L ").append(f3(w/2+Math.cos(ang)*rr*w)).append(' ')
                  .append(f3(h/2+Math.sin(ang)*rr*h)).append(' ');}
            return sb.append("Z").toString();}
        if("round".equals(kind)){double r=Math.min(w,h)*0.18;
            return "M "+f3(r)+" 0 L "+f3(w-r)+" 0 C "+f3(w)+" 0 "+f3(w)+" "+f3(r)
             +" "+f3(w)+" "+f3(r)+" L "+f3(w)+" "+f3(h-r)+" C "+f3(w)+" "+f3(h)
             +" "+f3(w-r)+" "+f3(h)+" "+f3(w-r)+" "+f3(h)+" L "+f3(r)+" "+f3(h)
             +" C 0 "+f3(h)+" 0 "+f3(h-r)+" 0 "+f3(h-r)+" L 0 "+f3(r)
             +" C 0 0 "+f3(r)+" 0 "+f3(r)+" 0 Z";}
        return "M 0 0 L "+f3(w)+" 0 L "+f3(w)+" "+f3(h)+" L 0 "+f3(h)+" Z"; }
    static String pathObject(Ids ids,OfficeDual.Box b,String name,int fillCol,int strokeCol,
            double lineWidthMm,String data,boolean standard){
        int alpha=OfficeDual.fmtAlpha(b);
        StringBuilder sb=new StringBuilder();
        sb.append("<ofd:PathObject ID=\"").append(ids.alloc())
          .append("\" Boundary=\"").append(boundary(b)).append('"');
        if(name!=null)sb.append(" Name=\"").append(esc(name)).append('"');
        sb.append(" Stroke=\"").append(strokeCol!=0).append("\" Fill=\"")
          .append(fillCol!=0).append('"');
        if(lineWidthMm>0)sb.append(" LineWidth=\"").append(f3(lineWidthMm)).append('"');
        if(alpha<255)sb.append(" Alpha=\"").append(alpha).append('"');
        sb.append(flipCtm(b)).append(">\n");
        if(fillCol!=0)sb.append(fillColorXml(fillCol,alpha));
        if(strokeCol!=0)sb.append(strokeColorXml(strokeCol,alpha));
        sb.append("<ofd:AbbreviatedData>").append(data).append("</ofd:AbbreviatedData>\n")
          .append("</ofd:PathObject>\n");
        return sb.toString(); }
    /** 表格网格/表头/书签丝带 PathObject(规范颜色子元素;自定义属性仅参考层)。 */
    static String gridRibbonXml(OfficeDual.Page pg,Ids ids,boolean standard){return gridRibbonXml(pg,ids,standard,2);}
    static String gridRibbonXml(OfficeDual.Page pg,Ids ids,boolean standard,int mode){
        StringBuilder sb=new StringBuilder();
        Map<String,List<OfficeDual.Box>> groups=new LinkedHashMap<String,List<OfficeDual.Box>>();
        List<OfficeDual.Box> marks=new ArrayList<OfficeDual.Box>();
        for(OfficeDual.Box b:pg.boxes){
            if(isTableCell(b)&&!skipped(b)){
                String g=TableLogic.groupOf(OfficeDual.refBase(b));
                List<OfficeDual.Box> l=groups.get(g);
                if(l==null){l=new ArrayList<OfficeDual.Box>();groups.put(g,l);}
                l.add(b);}
            if(isBookmark(b)&&!skipped(b))marks.add(b); }
        for(List<OfficeDual.Box> cells:groups.values()){
            TableLogic.Style st=null;
            for(OfficeDual.Box c:cells){String g=OfficeDual.fmtVal(c,"g");
                if(g.length()>0){st=TableLogic.parse(g);break;}}
            if(st==null)st=TableLogic.defaultStyle();
            if(!st.on)continue;
            int[][] rects=new int[cells.size()][6];
            int x0=Integer.MAX_VALUE,y0=Integer.MAX_VALUE,x1=0,y1=0;
            for(int i=0;i<cells.size();i++){OfficeDual.Box c=cells.get(i);
                rects[i]=new int[]{c.x,c.y,c.w,c.h,
                    TableLogic.rowOf(OfficeDual.refBase(c)),TableLogic.colOf(OfficeDual.refBase(c))};
                x0=Math.min(x0,c.x);y0=Math.min(y0,c.y);
                x1=Math.max(x1,c.x+c.w);y1=Math.max(y1,c.y+c.h);}
            OfficeDual.Box anchor=cells.get(0);
            if(st.header&&mode!=1){int[] hr=TableLogic.headerRect(rects);
                if(hr!=null){OfficeDual.Box hb=new OfficeDual.Box(hr[0],hr[1],hr[2],hr[3],"",120);
                    hb.ref=anchor.ref;
                    float[] hk=ColorLogic.parseCmyk(st.headerColor);
                    sb.append(pathObject(ids,hb,"lx-table-header",
                        hk!=null?ColorLogic.cmykToArgb(hk):0xFFDCE9F7,0,0,
                        shapeData("rect",hr[2]/100.0,hr[3]/100.0),standard));}}
            if(mode==0)continue;
            StringBuilder data=new StringBuilder();
            for(int[] seg:TableLogic.segments(rects,st))
                data.append("M ").append(mm(seg[0]-x0)).append(' ').append(mm(seg[1]-y0))
                    .append(" L ").append(mm(seg[2]-x0)).append(' ').append(mm(seg[3]-y0)).append(' ');
            OfficeDual.Box gb=new OfficeDual.Box(x0,y0,x1-x0,y1-y0,"",120); gb.ref=anchor.ref;
            float[] bk=ColorLogic.parseCmyk(st.color);
            sb.append(pathObject(ids,gb,"lx-table-grid",0,
                bk!=null?ColorLogic.cmykToArgb(bk):0xFF4D4D4D,
                Math.max(0.1,st.width/100.0),data.toString().trim(),standard)); }
        for(int i=0;mode!=0&&i<marks.size();i++){
            OfficeDual.Box b=marks.get(i);
            int[] r=BookmarkLogic.slot(pg.w,i,marks.size());
            int[][] poly=BookmarkLogic.polygon(r);
            float[] k=OfficeDual.fmtCmykAny(b);
            String colStr=k!=null?ColorLogic.formatCmyk(k):BookmarkLogic.DEFAULT_COLOR;
            StringBuilder data=new StringBuilder();
            for(int j=0;j<poly.length;j++)
                data.append(j==0?"M ":"L ").append(mm(poly[j][0]-r[0])).append(' ')
                    .append(mm(poly[j][1]-r[1])).append(' ');
            OfficeDual.Box rb=new OfficeDual.Box(r[0],r[1],r[2],r[3],"",120); rb.ref=b.ref;
            float[] ck=ColorLogic.parseCmyk(colStr);
            sb.append(pathObject(ids,rb,"lx-bookmark-ribbon",
                ck!=null?ColorLogic.cmykToArgb(ck):0xFFC0392B,0,0,
                data.toString().trim()+" Z",standard)); }
        return sb.toString(); }
    static String pageContentXml(OfficeDual.Doc doc,OfficeDual.Page pg,
            Map<String,Integer> ids,boolean withArea){
        return pageContentXml(doc,pg,ids,withArea,false,new Ids(100),null); }
    static String pageContentXml(OfficeDual.Doc doc,OfficeDual.Page pg,
            Map<String,Integer> mediaIds,boolean withArea,boolean standard,Ids ids,
            VectorPdf.Font font){
        StringBuilder sb=new StringBuilder();
        if(withArea)sb.append("<ofd:Area><ofd:PhysicalBox>0 0 ").append(mm(pg.w))
            .append(' ').append(mm(pg.h)).append("</ofd:PhysicalBox></ofd:Area>\n");
        sb.append("<ofd:Content><ofd:Layer ID=\"").append(ids.alloc()).append("\">\n");
        sb.append(gridRibbonXml(pg,ids,standard,0)); // 表头底色文字下层
        for(OfficeDual.Box b:pg.boxes){
            if(skipped(b))continue;
            int alpha=OfficeDual.fmtAlpha(b);
            if(b.kind==1){Integer rid=mediaIds.get(OfficeDual.refBase(b));
                if(rid==null)continue;
                sb.append("<ofd:ImageObject ID=\"").append(ids.alloc())
                  .append("\" Boundary=\"").append(boundary(b)).append('"')
                  .append(" ResourceID=\"").append(rid).append('"');
                if(alpha<255)sb.append(" Alpha=\"").append(alpha).append('"');
                sb.append(flipCtm(b)).append("/>\n"); continue; }
            String refBase=OfficeDual.refBase(b);
            boolean shape=CoreLogic.isRef(refBase,CoreLogic.RK_SHAPE);
            boolean pagebg=CoreLogic.isRef(refBase,CoreLogic.RK_PAGEBG);
            if(pagebg){
                int col=ColorLogic.parseArgb(refBase.substring(7))!=null
                    ?ColorLogic.parseArgb(refBase.substring(7)):0xFFFFFFFF;
                float[] ck=ColorLogic.parseCmyk(refBase.substring(7));
                if(ck!=null)col=ColorLogic.cmykToArgb(ck);
                sb.append(pathObject(ids,b,"lx-pagebg",col,0,0,
                    shapeData("rect",b.w/100.0,b.h/100.0),standard));
                continue; }
            if(isBookmark(b))continue; // 丝带形态另画,不画旧标签文字
            if(shape){
                String kind=refBase.substring(6);
                int fill=OfficeDual.fmtColor(b,0xFFDCE9F7);
                sb.append(pathObject(ids,b,"lx-shape-"+kind,fill,0xFF1B6AC9,0.3,
                    shapeData(kind,b.w/100.0,b.h/100.0),standard));
                if(b.text==null||b.text.trim().length()==0)continue;
                // 形状内文字继续走下面 TextObject(与编辑器一致)
            }
            if((b.text==null||b.text.length()==0)&&!isTableCell(b))continue;
            double sizeMm=(b.font/10.0)*25.4/72.0;
            boolean sup=OfficeDual.isSuper(b);
            double drawSize=sup?sizeMm*0.65:sizeMm;
            // 高亮/批注底色先画
            String hl=OfficeDual.fmtVal(b,"hl"); int hlCol=0;
            if(hl.length()>0){float[] hk=ColorLogic.parseCmyk(hl);
                Integer ha=ColorLogic.parseArgb(hl);
                hlCol=hk!=null?ColorLogic.cmykToArgb(hk):ha!=null?ha.intValue():0;}
            else if("highlight".equals(OfficeDual.fmtVal(b,"d")))hlCol=0xFFFFF3B0;
            else if((b.style&3)==2)hlCol=0xFFFFF6D6;
            if(hlCol!=0)sb.append(pathObject(ids,b,"lx-highlight",hlCol,0,0,
                shapeData("rect",b.w/100.0,b.h/100.0),standard));
            sb.append("<ofd:TextObject ID=\"").append(ids.alloc())
              .append("\" Boundary=\"").append(boundary(b)).append('"')
              .append(" Font=\"").append(FONT_ID).append("\" Size=\"")
              .append(f3(drawSize)).append('"');
            if((b.style&3)==1)sb.append(" Weight=\"700\"");
            if("1".equals(OfficeDual.fmtVal(b,"it"))
                ||"italic".equals(OfficeDual.fmtVal(b,"d")))sb.append(" Italic=\"true\"");
            if(alpha<255)sb.append(" Alpha=\"").append(alpha).append('"');
            sb.append(flipCtm(b));
            if(!standard){
                float[] cmyk=OfficeDual.fmtCmykAny(b);
                if(cmyk!=null)sb.append(" UotxCMYK=\"").append(Math.round(cmyk[0]*100)).append('-')
                    .append(Math.round(cmyk[1]*100)).append('-').append(Math.round(cmyk[2]*100))
                    .append('-').append(Math.round(cmyk[3]*100)).append('"');
                int fc0=OfficeDual.fmtColor(b,0);
                if(fc0!=0)sb.append(" UotxARGB=\"").append(ColorLogic.formatArgb(fc0)).append('"');
                if(isTableCell(b)){sb.append(" UotxTable=\"").append(esc(refBase)).append('"');
                    String gv=OfficeDual.fmtVal(b,"g");
                    sb.append(" UotxTableGrid=\"")
                      .append(esc(gv.length()>0?gv:TableLogic.defaultStyle().format())).append('"');}
                if(OfficeDual.fmtVal(b,"d").length()>0)
                    sb.append(" UotxDesign=\"").append(esc(OfficeDual.fmtVal(b,"d"))).append('"');
                sb.append(" UotxStyle=\"").append(b.style).append('"');
                sb.append(" UotxRef=\"").append(esc(b.ref==null?"":b.ref)).append('"');
            }
            sb.append(">\n");
            int fc=OfficeDual.fmtColor(b,CoreLogic.isRef(refBase,CoreLogic.RK_LINK)
                ?0xFF1B6AC9:0xFF1A1A1A);
            sb.append(fillColorXml(fc,alpha));
            double widthMm=b.w/100.0;
            List<String> lines=wrapMm(b.text,widthMm,drawSize,font);
            double lineH=drawSize*1.35*lineMul(b);
            int align=sup?0:(b.style&448); // LX4.0 整段上标左上锚定
            for(int i=0;i<lines.size();i++){String line=lines.get(i);
                double lw=textWidthMm(line,drawSize,font);
                double x=0,extra=0;
                boolean spread=align==256||(align==192&&i<lines.size()-1);
                if(align==64)x=Math.max(0,(widthMm-lw)/2);
                else if(align==128)x=Math.max(0,widthMm-lw);
                else if(spread&&line.codePointCount(0,line.length())>1&&lw<widthMm)
                    extra=(widthMm-lw)/(line.codePointCount(0,line.length())-1);
                double y=drawSize*0.88+i*lineH-(sup?sizeMm*0.38:0);
                sb.append("<ofd:TextCode X=\"").append(f3(x)).append("\" Y=\"")
                  .append(f3(y)).append('"');
                String dx=deltaX(line,drawSize,extra,font);
                if(dx.length()>0)sb.append(" DeltaX=\"").append(dx).append('"');
                sb.append(">").append(esc(line)).append("</ofd:TextCode>\n");
                // 下划线/删除线矢量线(相对盒坐标,随TextObject后单独PathObject在下方补)
                if(line.length()>0&&("1".equals(OfficeDual.fmtVal(b,"ul"))
                    ||"underline".equals(OfficeDual.fmtVal(b,"d"))
                    ||"1".equals(OfficeDual.fmtVal(b,"st")))){
                    // 存入待补列表用注释占位不可行,直接在TextObject后画:先关闭再开由外层处理
                }
            }
            sb.append("</ofd:TextObject>\n");
            // 下划/删除线:逐行PathObject(绝对坐标)
            boolean ul="1".equals(OfficeDual.fmtVal(b,"ul"))
                ||"underline".equals(OfficeDual.fmtVal(b,"d"))
                ||CoreLogic.isRef(refBase,CoreLogic.RK_LINK);
            boolean st="1".equals(OfficeDual.fmtVal(b,"st"));
            if(ul||st){
                for(int i=0;i<lines.size();i++){String line=lines.get(i);
                    if(line.length()==0)continue;
                    double lw=Math.min(widthMm,textWidthMm(line,drawSize,font));
                    double x=0; int align2=sup?0:(b.style&448);
                    if(align2==64)x=Math.max(0,(widthMm-lw)/2);
                    else if(align2==128)x=Math.max(0,widthMm-lw);
                    else if(align2==256||align2==192)lw=widthMm;
                    double baseY=b.y/100.0+drawSize*0.88+i*lineH-(sup?sizeMm*0.38:0);
                    if(ul){OfficeDual.Box lb=new OfficeDual.Box(
                        b.x+(int)(x*100),(int)((baseY+drawSize*0.14)*100),
                        (int)(lw*100),10,"",120); lb.ref=b.ref;
                        sb.append(pathObject(ids,lb,"lx-underline",0,fc,
                            Math.max(0.1,drawSize*0.06),
                            "M 0 0 L "+f3(lw)+" 0",standard));}
                    if(st){OfficeDual.Box lb=new OfficeDual.Box(
                        b.x+(int)(x*100),(int)((baseY-drawSize*0.32)*100),
                        (int)(lw*100),10,"",120); lb.ref=b.ref;
                        sb.append(pathObject(ids,lb,"lx-strike",0,fc,
                            Math.max(0.1,drawSize*0.06),
                            "M 0 0 L "+f3(lw)+" 0",standard));}
                }
            }
        }
        sb.append(gridRibbonXml(pg,ids,standard,1)); // 网格/丝带上层
        sb.append("</ofd:Layer></ofd:Content>\n");
        return sb.toString(); }
    static VectorPdf.Font fontMetrics(byte[] fontBytes){
        if(fontBytes==null)return null;
        try{return new VectorPdf.Font(fontBytes);}catch(Throwable e){return null;} }
    static byte[] subsetFont(OfficeDual.Doc doc,byte[] fontBytes){
        if(fontBytes==null)return null;
        try{VectorPdf.Font f=new VectorPdf.Font(fontBytes);
            Set<Integer> used=new HashSet<Integer>();
            for(OfficeDual.Page pg:doc.pages)for(OfficeDual.Box b:pg.boxes)
                if(b.kind!=1&&b.text!=null)
                    for(int i=0;i<b.text.length();){int cp=b.text.codePointAt(i);
                        i+=Character.charCount(cp); int g=f.gid(cp); if(g>0)used.add(g);}
            return f.subset(used);
        }catch(Throwable e){return null;} }
    /** UOTX/X包内XML参考层:与IR同源,自定义属性保留供兜底解析。 */
    static String documentXml(OfficeDual.Doc doc){
        Map<String,Integer> ids=mediaIds(doc);
        OfficeDual.Page p0=doc.pages.isEmpty()?new OfficeDual.Page():doc.pages.get(0);
        Ids alloc=new Ids(100); List<String> contents=new ArrayList<String>();
        for(OfficeDual.Page pg:doc.pages)
            contents.add(pageContentXml(doc,pg,ids,true,false,alloc,null));
        StringBuilder sb=new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
          .append("<!-- UOTX/X格式1.5 XML元素:XPS底+XML层,文字矢量零光栅,与document.fb同源 -->\n")
          .append("<ofd:Document xmlns:ofd=\"http://www.ofdspec.org/2016\" Format=\"UOTX/X\" FormatVersion=\"1.5\" Version=\"1.5\">\n<ofd:CommonData>\n")
          .append("<ofd:MaxUnitID>").append(alloc.next+1000).append("</ofd:MaxUnitID>\n")
          .append("<ofd:PageArea><ofd:PhysicalBox>0 0 ").append(mm(p0.w)).append(' ')
          .append(mm(p0.h)).append("</ofd:PhysicalBox></ofd:PageArea>\n")
          .append("<ofd:PublicRes>PublicRes.xml</ofd:PublicRes>\n</ofd:CommonData>\n<ofd:Pages>\n");
        for(int i=0;i<doc.pages.size();i++)
            sb.append("<ofd:Page ID=\"").append(20+i).append("\" BaseLoc=\"Pages/Page_")
              .append(i).append("/Content.xml\">\n").append(contents.get(i)).append("</ofd:Page>\n");
        sb.append("</ofd:Pages>\n</ofd:Document>\n");
        return sb.toString(); }
    static byte[] exportOfd(OfficeDual.Doc doc) throws Exception {
        return exportOfd(doc,null); }
    /** 导出.ofd:标准结构(ZIP+XML),子集字体嵌入,图片原图,全局唯一ID。 */
    static byte[] exportOfd(OfficeDual.Doc doc,byte[] fontBytes) throws Exception {
        Map<String,Integer> ids=mediaIds(doc); Map<String,String> names=mediaNames(ids);
        OfficeDual.Page p0=doc.pages.isEmpty()?new OfficeDual.Page():doc.pages.get(0);
        VectorPdf.Font metrics=fontMetrics(fontBytes);
        byte[] subset=subsetFont(doc,fontBytes);
        Ids alloc=new Ids(100); List<String> contents=new ArrayList<String>();
        for(OfficeDual.Page pg:doc.pages)
            contents.add(pageContentXml(doc,pg,ids,true,true,alloc,metrics));
        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        ZipOutputStream z=new ZipOutputStream(bos); z.setLevel(9);
        put(z,"OFD.xml","<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
            +"<ofd:OFD xmlns:ofd=\"http://www.ofdspec.org/2016\" Version=\"1.1\" DocType=\"OFD\">\n"
            +"<ofd:DocBody><ofd:DocInfo><ofd:DocID>"+UotxTools.sha256(
                (doc.title+doc.pages.size()).getBytes(UotxTools.UTF8)).substring(0,32)
            +"</ofd:DocID><ofd:Title>"+esc(doc.title)+"</ofd:Title>"
            +"<ofd:Creator>LX Office</ofd:Creator></ofd:DocInfo>"
            +"<ofd:DocRoot>Doc_0/Document.xml</ofd:DocRoot></ofd:DocBody>\n</ofd:OFD>\n");
        StringBuilder docXml=new StringBuilder();
        docXml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
          .append("<ofd:Document xmlns:ofd=\"http://www.ofdspec.org/2016\">\n<ofd:CommonData>\n")
          .append("<ofd:MaxUnitID>").append(alloc.next+1000).append("</ofd:MaxUnitID>\n")
          .append("<ofd:PageArea><ofd:PhysicalBox>0 0 ").append(mm(p0.w)).append(' ')
          .append(mm(p0.h)).append("</ofd:PhysicalBox></ofd:PageArea>\n")
          .append("<ofd:PublicRes>PublicRes.xml</ofd:PublicRes>\n</ofd:CommonData>\n<ofd:Pages>\n");
        for(int i=0;i<doc.pages.size();i++)
            docXml.append("<ofd:Page ID=\"").append(20+i)
              .append("\" BaseLoc=\"Pages/Page_").append(i).append("/Content.xml\"/>\n");
        docXml.append("</ofd:Pages>\n</ofd:Document>\n");
        put(z,"Doc_0/Document.xml",docXml.toString());
        put(z,"Doc_0/PublicRes.xml",publicResXml(doc,"Res",true,
            subset!=null?"lx-cjk.ttf":null));
        for(int i=0;i<doc.pages.size();i++)
            put(z,"Doc_0/Pages/Page_"+i+"/Content.xml",
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                +"<ofd:Page xmlns:ofd=\"http://www.ofdspec.org/2016\">\n"
                +contents.get(i)+"</ofd:Page>\n");
        for(Map.Entry<String,Integer> e:ids.entrySet()){
            byte[] data=mediaBytes(doc,e.getKey()); if(data==null)continue;
            if(BrushVector.isVec(data)){ data=BrushVector.rasterPng(data);
                if(data==null)continue; } // LX5.2 矢量笔画栅格化入OFD
            z.putNextEntry(new ZipEntry("Doc_0/Res/"+names.get(e.getKey())));
            z.write(data); z.closeEntry(); }
        if(subset!=null){z.putNextEntry(new ZipEntry("Doc_0/Res/lx-cjk.ttf"));
            z.write(subset); z.closeEntry();}
        z.close();
        int boxes=0; for(OfficeDual.Page pg:doc.pages)boxes+=pg.boxes.size();
        lastStats="OFD导出(ZIP+XML矢量,唯一ID/DeltaX/对齐换行"
            +(subset!=null?"/子集字体嵌入":"/字体未嵌入申报")+"): "+doc.pages.size()
            +"页/"+boxes+"盒/图片"+ids.size()+"原图";
        return bos.toByteArray(); }
    static void put(ZipOutputStream z,String name,String content) throws Exception {
        z.putNextEntry(new ZipEntry(name));
        z.write(content.getBytes(UotxTools.UTF8)); z.closeEntry(); }
    static byte[] mediaBytes(OfficeDual.Doc doc,String ref){
        return CoreLogic.mediaBytes(doc.media,ref); }
    static boolean isOfd(byte[] data,String name){
        if(name!=null&&name.toLowerCase(Locale.US).endsWith(".ofd"))return true;
        if(data==null||data.length<4||data[0]!='P'||data[1]!='K')return false;
        try{ ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(data));
            ZipEntry e; int n=0;
            while((e=z.getNextEntry())!=null&&n++<40){
                if(e.getName().equals("OFD.xml"))return true; }
        }catch(Throwable ex){}
        return false; }
    /** 导入.ofd或UOTX内document.xml参考层 -> IR盒子(文字矢量,保图层顺序不重排)。 */
    static OfficeDual.Doc parseOfd(byte[] data,String name) throws Exception {
        Map<String,byte[]> entries=new LinkedHashMap<String,byte[]>();
        ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(data));
        ZipEntry e; while((e=z.getNextEntry())!=null){
            ByteArrayOutputStream o=new ByteArrayOutputStream();
            byte[] buf=new byte[65536]; int r;
            while((r=z.read(buf))>0)o.write(buf,0,r);
            entries.put(e.getName(),o.toByteArray()); }
        z.close();
        String docKey=null;
        for(String k:entries.keySet())
            if(k.endsWith("Document.xml")||k.equals("uotx/document.xml")){docKey=k;break;}
        if(docKey==null)throw new Exception("OFD包内无Document.xml");
        String docXml=new String(entries.get(docKey),UotxTools.UTF8);
        String base=docKey.contains("/")?docKey.substring(0,docKey.lastIndexOf('/')+1):"";
        OfficeDual.Doc doc=new OfficeDual.Doc();
        doc.title=name==null?"OFD 文档":name.replaceAll("(?i)\\.ofd$","");
        byte[] ofdXml=entries.get("OFD.xml");
        if(ofdXml!=null){Matcher tm=Pattern.compile("<ofd:Title>([^<]*)</ofd:Title>")
                .matcher(new String(ofdXml,UotxTools.UTF8));
            if(tm.find()&&tm.group(1).trim().length()>0)doc.title=unesc(tm.group(1).trim());}
        Map<String,String> mediaById=new HashMap<String,String>();
        for(Map.Entry<String,byte[]> en:entries.entrySet())
            if(en.getKey().endsWith("PublicRes.xml")){
                Matcher m=Pattern.compile(
                    "<ofd:MultiMedia[^>]*ID=\"(\\d+)\"[^>]*>\\s*<ofd:MediaFile>([^<]*)</ofd:MediaFile>")
                    .matcher(new String(en.getValue(),UotxTools.UTF8));
                while(m.find())mediaById.put(m.group(1),m.group(2).trim());}
        int[] pageSize=physicalBox(docXml);
        List<String> pageXmls=new ArrayList<String>();
        Matcher pm=Pattern.compile("<ofd:Page\\s[^>]*BaseLoc=\"([^\"]+)\"[^>]*(/>|>)")
            .matcher(docXml);
        List<String> baseLocs=new ArrayList<String>();
        while(pm.find())baseLocs.add(pm.group(1));
        boolean inline=docXml.contains("<ofd:TextObject")||docXml.contains("<ofd:ImageObject");
        if(inline&&baseLocs.size()>0){
            String[] chunks=docXml.split("<ofd:Page\\s");
            for(int i=1;i<chunks.length;i++)pageXmls.add(chunks[i]);
        } else {
            for(String loc:baseLocs){byte[] px=entries.get(base+loc);
                if(px==null)px=entries.get(loc);
                if(px!=null)pageXmls.add(new String(px,UotxTools.UTF8));}}
        if(pageXmls.isEmpty())throw new Exception("OFD无页面内容");
        int boxes=0;
        for(String px:pageXmls){
            OfficeDual.Page pg=new OfficeDual.Page();
            int[] ps=physicalBox(px);
            if(ps!=null){pg.w=ps[0];pg.h=ps[1];}
            else if(pageSize!=null){pg.w=pageSize[0];pg.h=pageSize[1];}
            parseObjects(px,pg,mediaById,entries,doc);
            boxes+=pg.boxes.size(); doc.pages.add(pg); }
        doc.layoutLocked=true; doc.flowReflow=false;
        lastStats="OFD导入(ZIP+XML矢量,保图层顺序):"+doc.pages.size()+"页/"+boxes+"盒";
        return doc; }
    static int count(String s,String sub){int n=0,i=0;
        while((i=s.indexOf(sub,i))>=0){n++;i+=sub.length();}return n;}
    static int[] physicalBox(String xml){
        Matcher m=Pattern.compile("<ofd:PhysicalBox>([\\d.\\s-]+)</ofd:PhysicalBox>").matcher(xml);
        if(!m.find())return null;
        String[] p=m.group(1).trim().split("\\s+");
        if(p.length<4)return null;
        try{return new int[]{(int)Math.round(Double.parseDouble(p[2])*100),
            (int)Math.round(Double.parseDouble(p[3])*100)};}
        catch(Throwable e){return null;}}
    static Map<String,String> attrs(String tag){
        Map<String,String> m=new HashMap<String,String>();
        Matcher am=Pattern.compile("([A-Za-z]+)=\"([^\"]*)\"").matcher(tag);
        while(am.find())m.put(am.group(1),am.group(2));
        return m; }
    static int[] boundaryUnits(String b){
        if(b==null)return new int[]{0,0,10000,1000};
        String[] p=b.trim().split("\\s+"); int[] out=new int[4];
        for(int i=0;i<4&&i<p.length;i++)
            try{out[i]=(int)Math.round(Double.parseDouble(p[i])*100);}catch(Throwable e){}
        if(out[2]<=0)out[2]=10000; if(out[3]<=0)out[3]=1000;
        return out; }
    static Integer colorChild(String body,String tag){
        Matcher m=Pattern.compile("<ofd:"+tag+"[^>]*Value=\"([\\d\\s]+)\"").matcher(body);
        if(!m.find())return null;
        String[] p=m.group(1).trim().split("\\s+");
        if(p.length<3)return null;
        try{return 0xFF000000|(Integer.parseInt(p[0])<<16)
            |(Integer.parseInt(p[1])<<8)|Integer.parseInt(p[2]);}
        catch(Throwable e){return null;} }
    /** 按文档顺序解析全部对象,保图层顺序(旧版按y/x重排毁上下层)。 */
    static void parseObjects(String xml,OfficeDual.Page pg,Map<String,String> mediaById,
            Map<String,byte[]> entries,OfficeDual.Doc doc){
        Matcher om=Pattern.compile(
            "<ofd:(TextObject|ImageObject|PathObject)\\s([^>]*?)(/>|>(.*?)</ofd:\\1>)",
            Pattern.DOTALL).matcher(xml);
        while(om.find()){
            String kind=om.group(1); Map<String,String> a=attrs(om.group(2));
            String body=om.group(4)==null?"":om.group(4);
            int[] bd=boundaryUnits(a.get("Boundary"));
            if("ImageObject".equals(kind)){
                String file=mediaById.get(a.get("ResourceID")); String ref="";
                if(file!=null){String fn=file.substring(file.lastIndexOf('/')+1);
                    ref="media/"+fn;
                    for(Map.Entry<String,byte[]> en:entries.entrySet())
                        if(en.getKey().endsWith("/"+fn)||en.getKey().equals(fn)){
                            doc.media.put(ref,en.getValue());doc.media.put(fn,en.getValue());break;}}
                OfficeDual.Box b=new OfficeDual.Box(bd[0],bd[1],bd[2],bd[3],"",120);
                b.kind=1;b.ref=ref;
                if("false".equals(a.get("Visible")))b.style|=16;
                applyAlpha(b,a); pg.boxes.add(b); continue; }
            if("PathObject".equals(kind)){
                String nm=a.get("Name")==null?"":a.get("Name");
                if(nm.startsWith("lx-shape-")||nm.equals("lx-pagebg")){
                    OfficeDual.Box b=new OfficeDual.Box(bd[0],bd[1],bd[2],bd[3],"",120);
                    Integer fill=colorChild(body,"FillColor");
                    if(nm.equals("lx-pagebg"))
                        b.ref="pagebg:"+(fill!=null?ColorLogic.formatArgb(fill):"#FFFFFFFF");
                    else{b.ref="shape:"+nm.substring(9);
                        if(fill!=null)OfficeDual.setFmt(b,"c",ColorLogic.formatArgb(fill));}
                    applyAlpha(b,a); pg.boxes.add(b); }
                // 表格网格/表头/丝带/高亮/下划/删除线由盒子再生,不重复映射
                continue; }
            // TextObject
            StringBuilder text=new StringBuilder(); double firstX=0; boolean first=true;
            Matcher cm=Pattern.compile("<ofd:TextCode([^>]*)>(.*?)</ofd:TextCode>",
                Pattern.DOTALL).matcher(body);
            while(cm.find()){Map<String,String> ca=attrs(cm.group(1));
                if(first){first=false;
                    try{firstX=Double.parseDouble(ca.get("X"));}catch(Throwable e){}}
                if(text.length()>0)text.append('\n');
                text.append(unesc(cm.group(2)));}
            if(text.length()==0&&a.get("UotxTable")==null)continue;
            double sizeMm=4.23;
            try{if(a.get("Size")!=null)sizeMm=Double.parseDouble(a.get("Size"));}
            catch(Throwable e){}
            int font=(int)Math.round(sizeMm*72.0/25.4*10);
            OfficeDual.Box b=new OfficeDual.Box(bd[0],bd[1],bd[2],bd[3],
                text.toString(),CoreLogic.clampI(font,60,720));
            b.kind=0;
            if(a.get("UotxStyle")!=null){
                try{b.style=Integer.parseInt(a.get("UotxStyle"));}catch(Throwable e){}}
            else{
                try{if(a.get("Weight")!=null&&Integer.parseInt(a.get("Weight"))>=700)b.style|=1;}
                catch(Throwable e){}
                if("false".equals(a.get("Visible")))b.style|=16;
                // 对齐推断:TextCode X偏移接近居中/右
                double tw=textWidthMm(text.toString().split("\n")[0],sizeMm,null);
                double bw=bd[2]/100.0;
                if(firstX>1&&bw-tw>2){
                    if(Math.abs(firstX-(bw-tw)/2)<Math.max(1,(bw-tw)*0.25))b.style|=64;
                    else if(Math.abs(firstX-(bw-tw))<Math.max(1,(bw-tw)*0.25))b.style|=128; }
            }
            if("true".equals(a.get("Italic")))OfficeDual.setFmt(b,"it","1");
            Integer fill=colorChild(body,"FillColor");
            if(fill!=null&&fill.intValue()!=0xFF1A1A1A)
                OfficeDual.setFmt(b,"c",ColorLogic.formatArgb(fill));
            applyAlpha(b,a);
            if(a.get("UotxRef")!=null&&a.get("UotxRef").length()>0)b.ref=a.get("UotxRef");
            else if(a.get("UotxTable")!=null){b.ref=a.get("UotxTable");
                if(a.get("UotxTableGrid")!=null)
                    OfficeDual.setFmt(b,"g",a.get("UotxTableGrid"));}
            pg.boxes.add(b); }
    }
    static void applyAlpha(OfficeDual.Box b,Map<String,String> a){
        if(a.get("Alpha")!=null){try{int al=Integer.parseInt(a.get("Alpha"));
            if(al<255)OfficeDual.setFmt(b,"a",String.format(Locale.US,"%02X",
                CoreLogic.clampI(al,0,255)));}catch(Throwable e){}} }
}
