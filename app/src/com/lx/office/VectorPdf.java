package com.lx.office;
import java.io.*;
import java.util.*;
import java.util.zip.*;

/** 5.4 转换零光栅化:XPS/IR固定坐标为真相,PDF套由文字矢量+图片原图组装。
 *  文字:内嵌CJK字体子集(CIDFontType2/Identity-H/ToUnicode),逐行固定坐标;
 *  图片:JPEG原字节DCTDecode直嵌,其他格式由调用方无损解码为RGB Flate。
 *  整页永不渲染成JPEG;未编辑的PDF设计文档走原字节保留(见assemblePreserveVector)。 */
final class VectorPdf {
    static String lastStats="";
    static final class Img { int w,h; String filter; byte[] data; byte[] smask;
        Img(int w,int h,String f,byte[] d,byte[] s){this.w=w;this.h=h;filter=f;data=d;smask=s;} }
    interface ImageProvider { Img image(String ref) throws Exception; }

    // ---------- TTF ----------
    static int u16(byte[] b,int o){ return ((b[o]&0xff)<<8)|(b[o+1]&0xff); }
    static int i16(byte[] b,int o){ return (short)u16(b,o); }
    static long u32(byte[] b,int o){ return ((long)u16(b,o)<<16)|u16(b,o+2); }
    static final class Font {
        byte[] d; Map<String,int[]> tab=new HashMap<String,int[]>();
        int upem,numGlyphs,numH,asc,desc,capH; int[] bbox=new int[4];
        int cmapOff,cmapFmt; int[] loca; int locaFmt;
        Font(byte[] d) throws Exception { this.d=d;
            if(d.length<12)throw new Exception("字体文件太小");
            int n=u16(d,4);
            for(int i=0;i<n;i++){ int o=12+i*16;
                tab.put(new String(d,o,4,"ISO-8859-1"),
                    new int[]{(int)u32(d,o+8),(int)u32(d,o+12)}); }
            int[] head=need("head"),hhea=need("hhea"),maxp=need("maxp");
            upem=u16(d,head[0]+18); if(upem<=0)upem=1000;
            for(int i=0;i<4;i++)bbox[i]=i16(d,head[0]+36+i*2);
            locaFmt=i16(d,head[0]+50);
            asc=i16(d,hhea[0]+4); desc=i16(d,hhea[0]+6); numH=u16(d,hhea[0]+34);
            numGlyphs=u16(d,maxp[0]+4);
            int[] os2=tab.get("OS/2"); capH=(os2!=null&&os2[1]>=90)?i16(d,os2[0]+88):700;
            // cmap: prefer format12 (3,10), then format4 (3,1)/(0,*)
            int[] cmap=need("cmap"); int nsub=u16(d,cmap[0]+2); int bestScore=-1;
            for(int i=0;i<nsub;i++){ int rec=cmap[0]+4+i*8;
                int plat=u16(d,rec),enc=u16(d,rec+2);
                int off=cmap[0]+(int)u32(d,rec+4); int fmt=u16(d,off);
                int score=(fmt==12?40:fmt==4?20:0)+(plat==3&&enc==10?4:plat==3?2:plat==0?1:0);
                if(score>bestScore){ bestScore=score; cmapOff=off; cmapFmt=fmt; } }
            if(cmapFmt!=4&&cmapFmt!=12)throw new Exception("字体cmap格式不支持:"+cmapFmt);
            int[] locaT=need("loca"); loca=new int[numGlyphs+1];
            for(int i=0;i<=numGlyphs;i++)
                loca[i]=locaFmt==0?u16(d,locaT[0]+i*2)*2:(int)u32(d,locaT[0]+i*4);
        }
        int[] need(String t) throws Exception { int[] v=tab.get(t);
            if(v==null)throw new Exception("字体缺表:"+t); return v; }
        int gid(int cp){
            if(cmapFmt==12){ int n=(int)u32(d,cmapOff+12); int lo=0,hi=n-1;
                while(lo<=hi){ int mid=(lo+hi)/2,o=cmapOff+16+mid*12;
                    long s=u32(d,o),e=u32(d,o+4);
                    if(cp<s)hi=mid-1; else if(cp>e)lo=mid+1;
                    else return (int)(u32(d,o+8)+(cp-s)); }
                return 0; }
            int segCount=u16(d,cmapOff+6)/2;
            int endOff=cmapOff+14, startOff=endOff+2*segCount+2;
            int deltaOff=startOff+2*segCount, rangeOff=deltaOff+2*segCount;
            for(int i=0;i<segCount;i++){ int end=u16(d,endOff+i*2);
                if(cp>end)continue;
                int start=u16(d,startOff+i*2); if(cp<start)return 0;
                int delta=i16(d,deltaOff+i*2), ro=u16(d,rangeOff+i*2);
                if(ro==0)return (cp+delta)&0xffff;
                int gi=u16(d,rangeOff+i*2+ro+(cp-start)*2);
                return gi==0?0:(gi+delta)&0xffff; }
            return 0; }
        int width1000(int gid){ int[] hmtx=tab.get("hmtx"); if(hmtx==null)return 1000;
            int g=Math.min(gid,Math.max(0,numH-1));
            return (int)Math.round(u16(d,hmtx[0]+g*4)*1000.0/upem); }
        void collectUsed(Set<Integer> used){
            int[] glyf=tab.get("glyf"); if(glyf==null)return;
            ArrayDeque<Integer> q=new ArrayDeque<Integer>(used);
            while(!q.isEmpty()){ int g=q.removeFirst();
                if(g<0||g>=numGlyphs)continue;
                int s=loca[g],e=loca[g+1]; if(e-s<10)continue;
                int o=glyf[0]+s; if(i16(d,o)>=0)continue; // simple glyph
                int p=o+10; // composite
                while(p+4<=glyf[0]+e){ int flags=u16(d,p),comp=u16(d,p+2); p+=4;
                    p+=(flags&1)!=0?4:2;
                    if((flags&8)!=0)p+=2; else if((flags&0x40)!=0)p+=4;
                    else if((flags&0x80)!=0)p+=8;
                    if(used.add(comp))q.add(comp);
                    if((flags&0x20)==0)break; } } }
        /** retain-GID子集:未用字形清空,loca重建;cmap/hmtx保留故映射不变。 */
        byte[] subset(Set<Integer> usedIn) throws Exception {
            Set<Integer> used=new HashSet<Integer>(usedIn); used.add(0);
            collectUsed(used);
            int[] glyfT=need("glyf");
            ByteArrayOutputStream glyf=new ByteArrayOutputStream();
            int[] newLoca=new int[numGlyphs+1];
            for(int g=0;g<numGlyphs;g++){ newLoca[g]=glyf.size();
                if(used.contains(g)){ int s=loca[g],e=loca[g+1];
                    if(e>s)glyf.write(d,glyfT[0]+s,e-s);
                    while(glyf.size()%4!=0)glyf.write(0); } }
            newLoca[numGlyphs]=glyf.size();
            ByteArrayOutputStream locaB=new ByteArrayOutputStream();
            for(int v:newLoca)put32(locaB,v);
            Map<String,byte[]> out=new TreeMap<String,byte[]>();
            for(Map.Entry<String,int[]> e:tab.entrySet()){
                String tag=e.getKey(); int[] v=e.getValue();
                if(tag.equals("glyf"))out.put(tag,glyf.toByteArray());
                else if(tag.equals("loca"))out.put(tag,locaB.toByteArray());
                else if(tag.equals("head")){ byte[] h=Arrays.copyOfRange(d,v[0],v[0]+v[1]);
                    h[8]=h[9]=h[10]=h[11]=0; // checkSumAdjustment later
                    h[50]=0; h[51]=1; // indexToLocFormat=long
                    out.put(tag,h); }
                else out.put(tag,Arrays.copyOfRange(d,v[0],v[0]+v[1])); }
            int n=out.size(), header=12+n*16;
            int sr=16; while(sr*2<=n*16)sr*=2;
            int es=0; while((1<<(es+1))<=n)es++;
            ByteArrayOutputStream f=new ByteArrayOutputStream();
            put32(f,0x00010000); put16(f,n); put16(f,sr); put16(f,es); put16(f,n*16-sr);
            int off=header; Map<String,Integer> offs=new HashMap<String,Integer>();
            for(Map.Entry<String,byte[]> e:out.entrySet()){ offs.put(e.getKey(),off);
                off+=(e.getValue().length+3)/4*4; }
            for(Map.Entry<String,byte[]> e:out.entrySet()){
                f.write(e.getKey().getBytes("ISO-8859-1"));
                put32(f,checksum(e.getValue())); put32(f,offs.get(e.getKey()));
                put32(f,e.getValue().length); }
            for(Map.Entry<String,byte[]> e:out.entrySet()){ f.write(e.getValue());
                while(f.size()%4!=0)f.write(0); }
            byte[] fb=f.toByteArray();
            long adj=(0xB1B0AFBAL-checksum(fb))&0xffffffffL;
            int headOff=offs.get("head");
            fb[headOff+8]=(byte)(adj>>24); fb[headOff+9]=(byte)(adj>>16);
            fb[headOff+10]=(byte)(adj>>8); fb[headOff+11]=(byte)adj;
            return fb; }
        static long checksum(byte[] b){ long sum=0;
            for(int i=0;i<b.length;i+=4){ long w=0;
                for(int j=0;j<4;j++)w=(w<<8)|(i+j<b.length?b[i+j]&0xff:0);
                sum=(sum+w)&0xffffffffL; } return sum; }
        static void put16(ByteArrayOutputStream o,int v){ o.write(v>>8); o.write(v); }
        static void put32(ByteArrayOutputStream o,long v){
            o.write((int)(v>>24)); o.write((int)(v>>16)); o.write((int)(v>>8)); o.write((int)v); }
    }

    static byte[] flate(byte[] data) throws Exception {
        Deflater def=new Deflater(9); def.setInput(data); def.finish();
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        byte[] tmp=new byte[65536]; while(!def.finished())o.write(tmp,0,def.deflate(tmp));
        def.end(); return o.toByteArray(); }
    static String fmt(double v){ return String.format(Locale.US,"%.2f",v); }
    static double pt(int units){ return units*72.0/2540.0; }


    // ---------- 7.7 表格网格 + 书签丝带(PDF套矢量,中央 TableLogic/BookmarkLogic) ----------
    static boolean isTableCell(OfficeDual.Box b){ return b!=null&&b.kind!=1
        &&CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_TABLE); }
    static boolean isBookmark(OfficeDual.Box b){ return b!=null&&b.kind!=1
        &&CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_BOOKMARK); }
    static Map<String,List<OfficeDual.Box>> tableGroups(OfficeDual.Page pg){
        Map<String,List<OfficeDual.Box>> m=new LinkedHashMap<String,List<OfficeDual.Box>>();
        for(OfficeDual.Box b:pg.boxes){
            if(!isTableCell(b)||layerSkip(b))continue;
            String g=TableLogic.groupOf(OfficeDual.refBase(b));
            List<OfficeDual.Box> l=m.get(g);
            if(l==null){ l=new ArrayList<OfficeDual.Box>(); m.put(g,l); }
            l.add(b); }
        return m; }
    static TableLogic.Style tableStyle(List<OfficeDual.Box> cells){
        for(OfficeDual.Box c:cells){ String g=OfficeDual.fmtVal(c,"g");
            if(g.length()>0)return TableLogic.parse(g); }
        return TableLogic.defaultStyle(); } // 旧组表格默认补网格
    static int[][] cellRects(List<OfficeDual.Box> cells){
        int[][] out=new int[cells.size()][6];
        for(int i=0;i<cells.size();i++){ OfficeDual.Box c=cells.get(i);
            out[i]=new int[]{c.x,c.y,c.w,c.h,
                TableLogic.rowOf(OfficeDual.refBase(c)),
                TableLogic.colOf(OfficeDual.refBase(c))}; }
        return out; }
    /** CMYK 存储色 -> PDF RGB 描边/填充(保 PDF/A-3b sRGB 输出意图;
     *  CMYK 原值存 IR/XML 双标,屏幕与印刷变色以 CMYK 为准)。 */
    static String rgbOp(String cmykStr,boolean stroke){
        float[] k=ColorLogic.parseCmyk(cmykStr);
        int col=k!=null?ColorLogic.cmykToArgb(k):0xFF4D4D4D;
        return fmt(((col>>16)&255)/255.0)+" "+fmt(((col>>8)&255)/255.0)+" "
            +fmt((col&255)/255.0)+(stroke?" RG":" rg"); }
    /** 表头底色(文字下层)。 */
    static void appendHeaderBgs(StringBuilder c,OfficeDual.Page pg,double ph){
        for(List<OfficeDual.Box> cells:tableGroups(pg).values()){
            TableLogic.Style st=tableStyle(cells);
            if(!st.on||!st.header)continue;
            int[] hr=TableLogic.headerRect(cellRects(cells));
            if(hr==null)continue;
            c.append(rgbOp(st.headerColor,false)).append(' ')
             .append(fmt(pt(hr[0]))).append(' ').append(fmt(ph-pt(hr[1])-pt(hr[3])))
             .append(' ').append(fmt(pt(hr[2]))).append(' ').append(fmt(pt(hr[3])))
             .append(" re f\n"); } }
    /** 网格线矢量描边(文字上层):外框+行线+列线,空单元格也画。 */
    static void appendGridLines(StringBuilder c,OfficeDual.Page pg,double ph){
        for(List<OfficeDual.Box> cells:tableGroups(pg).values()){
            TableLogic.Style st=tableStyle(cells);
            if(!st.on)continue;
            c.append(rgbOp(st.color,true)).append(' ')
             .append(fmt(Math.max(0.4,pt(st.width)))).append(" w\n");
            for(int[] seg:TableLogic.segments(cellRects(cells),st))
                c.append(fmt(pt(seg[0]))).append(' ').append(fmt(ph-pt(seg[1])))
                 .append(" m ").append(fmt(pt(seg[2]))).append(' ')
                 .append(fmt(ph-pt(seg[3]))).append(" l S\n"); } }
    static boolean isShape(OfficeDual.Box b){ return b!=null&&b.kind!=1
        &&CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_SHAPE); }
    /** 7.7 形状矢量:下层衬文字先画,上层压文字后画;透明度按 alpha
     *  向白混合近似(PDF/A-3b 不用透明组,编辑器内真透明;申报)。 */
    static boolean layerSkip(OfficeDual.Box b){ // LX2.4 隐藏/参考/已清除不导出
        return (b.style&16)!=0||"0".equals(OfficeDual.fmtVal(b,"v"))
            ||"1".equals(OfficeDual.fmtVal(b,"rf"))
            ||"1".equals(OfficeDual.fmtVal(b,"clr")); }
    static void appendShape(StringBuilder c,OfficeDual.Box b,double ph){
        { if(!isShape(b)||layerSkip(b))return;
            double x=pt(b.x),y=ph-pt(b.y)-pt(b.h),w=pt(b.w),h=pt(b.h);
            int col=OfficeDual.fmtColor(b,0xFFDCE9F7);
            double a=OfficeDual.fmtAlpha(b)/255.0;
            double r=((col>>16)&255)/255.0*a+(1-a);
            double g=((col>>8)&255)/255.0*a+(1-a);
            double bl=(col&255)/255.0*a+(1-a);
            c.append(fmt(r)).append(' ').append(fmt(g)).append(' ')
             .append(fmt(bl)).append(" rg ");
            String k=OfficeDual.refBase(b).substring(6);
            if(k.equals("ellipse")){
                double cx=x+w/2,cy=y+h/2,rx=w/2,ry=h/2,k2=0.5523;
                c.append(fmt(cx-rx)).append(' ').append(fmt(cy)).append(" m ")
                 .append(fmt(cx-rx)).append(' ').append(fmt(cy+ry*k2)).append(' ')
                 .append(fmt(cx-rx*k2)).append(' ').append(fmt(cy+ry)).append(' ')
                 .append(fmt(cx)).append(' ').append(fmt(cy+ry)).append(" c ")
                 .append(fmt(cx+rx*k2)).append(' ').append(fmt(cy+ry)).append(' ')
                 .append(fmt(cx+rx)).append(' ').append(fmt(cy+ry*k2)).append(' ')
                 .append(fmt(cx+rx)).append(' ').append(fmt(cy)).append(" c ")
                 .append(fmt(cx+rx)).append(' ').append(fmt(cy-ry*k2)).append(' ')
                 .append(fmt(cx+rx*k2)).append(' ').append(fmt(cy-ry)).append(' ')
                 .append(fmt(cx)).append(' ').append(fmt(cy-ry)).append(" c ")
                 .append(fmt(cx-rx*k2)).append(' ').append(fmt(cy-ry)).append(' ')
                 .append(fmt(cx-rx)).append(' ').append(fmt(cy-ry*k2)).append(' ')
                 .append(fmt(cx-rx)).append(' ').append(fmt(cy)).append(" c f\n"); }
            else if(k.equals("triangle")){
                c.append(fmt(x+w/2)).append(' ').append(fmt(y+h)).append(" m ")
                 .append(fmt(x+w)).append(' ').append(fmt(y)).append(" l ")
                 .append(fmt(x)).append(' ').append(fmt(y)).append(" l f\n"); }
            else if(k.equals("diamond")){
                c.append(fmt(x+w/2)).append(' ').append(fmt(y+h)).append(" m ")
                 .append(fmt(x+w)).append(' ').append(fmt(y+h/2)).append(" l ")
                 .append(fmt(x+w/2)).append(' ').append(fmt(y)).append(" l ")
                 .append(fmt(x)).append(' ').append(fmt(y+h/2)).append(" l f\n"); }
            else if(k.equals("round")){
                double rr=Math.min(w,h)*0.18,k2=0.5523;
                c.append(fmt(x+rr)).append(' ').append(fmt(y+h)).append(" m ")
                 .append(fmt(x+w-rr)).append(' ').append(fmt(y+h)).append(" l ")
                 .append(fmt(x+w-rr+rr*k2)).append(' ').append(fmt(y+h)).append(' ')
                 .append(fmt(x+w)).append(' ').append(fmt(y+h-rr+rr*k2)).append(' ')
                 .append(fmt(x+w)).append(' ').append(fmt(y+h-rr)).append(" c ")
                 .append(fmt(x+w)).append(' ').append(fmt(y+rr)).append(" l ")
                 .append(fmt(x+w)).append(' ').append(fmt(y+rr-rr*k2)).append(' ')
                 .append(fmt(x+w-rr+rr*k2)).append(' ').append(fmt(y)).append(' ')
                 .append(fmt(x+w-rr)).append(' ').append(fmt(y)).append(" c ")
                 .append(fmt(x+rr)).append(' ').append(fmt(y)).append(" l ")
                 .append(fmt(x+rr-rr*k2)).append(' ').append(fmt(y)).append(' ')
                 .append(fmt(x)).append(' ').append(fmt(y+rr-rr*k2)).append(' ')
                 .append(fmt(x)).append(' ').append(fmt(y+rr)).append(" c ")
                 .append(fmt(x)).append(' ').append(fmt(y+h-rr)).append(" l ")
                 .append(fmt(x)).append(' ').append(fmt(y+h-rr+rr*k2)).append(' ')
                 .append(fmt(x+rr-rr*k2)).append(' ').append(fmt(y+h)).append(' ')
                 .append(fmt(x+rr)).append(' ').append(fmt(y+h)).append(" c f\n"); }
            else if(k.equals("line")){
                c.append("0.106 0.416 0.788 RG ").append(fmt(Math.max(1.5,pt(300))))
                 .append(" w ").append(fmt(x)).append(' ').append(fmt(y+h/2))
                 .append(" m ").append(fmt(x+w)).append(' ').append(fmt(y+h/2)).append(" l S\n"); }
            else if(k.equals("arrow")){double my=y+h/2;
                c.append(fmt(x)).append(' ').append(fmt(my-h*0.18)).append(" m ")
                 .append(fmt(x+w*0.65)).append(' ').append(fmt(my-h*0.18)).append(" l ")
                 .append(fmt(x+w*0.65)).append(' ').append(fmt(y+h)).append(" l ")
                 .append(fmt(x+w)).append(' ').append(fmt(my)).append(" l ")
                 .append(fmt(x+w*0.65)).append(' ').append(fmt(y)).append(" l ")
                 .append(fmt(x+w*0.65)).append(' ').append(fmt(my+h*0.18)).append(" l ")
                 .append(fmt(x)).append(' ').append(fmt(my+h*0.18)).append(" l f\n"); }
            else if(k.equals("star")){
                for(int i=0;i<10;i++){double ang=Math.PI/2+i*Math.PI/5;
                    double rr=(i%2==0)?0.5:0.21;
                    c.append(fmt(x+w/2+Math.cos(ang)*rr*w)).append(' ')
                     .append(fmt(y+h/2+Math.sin(ang)*rr*h)).append(i==0?" m ":" l ");}
                c.append("h f\n"); }
            else c.append(fmt(x)).append(' ').append(fmt(y)).append(' ')
                 .append(fmt(w)).append(' ').append(fmt(h)).append(" re f\n"); } }
    /** 书签丝带矢量:右上方垂挂燕尾多边形填充+竖排逐字正立堆叠。 */
    static void appendRibbons(StringBuilder c,OfficeDual.Page pg,double ph,
            Map<Integer,Integer> cpGid){
        List<OfficeDual.Box> marks=new ArrayList<OfficeDual.Box>();
        for(OfficeDual.Box b:pg.boxes)
            if(isBookmark(b)&&!layerSkip(b))marks.add(b);
        for(int i=0;i<marks.size();i++){
            OfficeDual.Box b=marks.get(i);
            int[] r=BookmarkLogic.slot(pg.w,i,marks.size());
            int[][] poly=BookmarkLogic.polygon(r);
            float[] k=OfficeDual.fmtCmykAny(b);
            String colStr=k!=null?ColorLogic.formatCmyk(k):BookmarkLogic.DEFAULT_COLOR;
            c.append(rgbOp(colStr,false)).append(' ');
            for(int j=0;j<poly.length;j++)
                c.append(fmt(pt(poly[j][0]))).append(' ')
                 .append(fmt(ph-pt(poly[j][1]))).append(j==0?" m ":" l ");
            c.append("h f\n");
            String name=BookmarkLogic.nameOf(OfficeDual.refBase(b));
            if(name.length()==0&&b.text!=null)name=b.text.replace("🔖","").trim();
            String disp=(String)BookmarkLogic.verticalText(name)[0];
            int n=disp.codePointCount(0,disp.length());
            double fontPt=pt(BookmarkLogic.fontUnits(n,r[2]));
            double cx=pt(r[0]+r[2]/2);
            int ci=0;
            for(int t=0;t<disp.length();){ int cp=disp.codePointAt(t);
                Integer gid=cpGid.get(cp);
                double cy=ph-pt(BookmarkLogic.charCenterY(ci,n));
                if(gid!=null&&gid.intValue()>0)
                    c.append("BT /F0 ").append(fmt(fontPt)).append(" Tf 1 1 1 rg ")
                     .append("1 0 0 1 ").append(fmt(cx-fontPt*0.32)).append(' ')
                     .append(fmt(cy-fontPt*0.35)).append(" Tm <")
                     .append(String.format(Locale.US,"%04X",gid.intValue()))
                     .append("> Tj ET\n");
                t+=Character.charCount(cp); ci++; } } }

    /** 矢量双套:PDF套文字矢量+图片原图,UOTX套IR(XPS固定坐标)+media+字体子集。 */
    static byte[] assembleVector(OfficeDual.Doc doc,byte[] fontBytes,byte[] icc,
            ImageProvider ip) throws Exception {
        return assembleVector(doc,fontBytes,icc,ip,true); }
    static byte[] assembleVector(OfficeDual.Doc doc,byte[] fontBytes,byte[] icc,
            ImageProvider ip,boolean xmlBranch) throws Exception {
        Font font=new Font(fontBytes);
        // collect used codepoints/gids + images
        Map<Integer,Integer> cpGid=new LinkedHashMap<Integer,Integer>();
        Set<Integer> usedGids=new HashSet<Integer>(); int missing=0,textBoxes=0,chars=0;
        for(OfficeDual.Page pg:doc.pages)for(OfficeDual.Box b:pg.boxes){
            if(b.kind==1||b.text==null)continue; textBoxes++;
            for(int i=0;i<b.text.length();){ int cp=b.text.codePointAt(i);
                i+=Character.charCount(cp); chars++;
                if(cp=='\n'||cp=='\r')continue;
                if(!cpGid.containsKey(cp)){ int g=font.gid(cp); cpGid.put(cp,g);
                    if(g==0)missing++; else usedGids.add(g); } } }
        byte[] subset=font.subset(usedGids);
        Map<String,Img> imgCache=new HashMap<String,Img>();
        Map<String,Integer> imgObj=new HashMap<String,Integer>();
        List<byte[]> objs=new ArrayList<byte[]>();
        // reserve: 1 catalog 2 pages; page/content pairs next; rest appended
        int n=doc.pages.size();
        for(int i=0;i<2+n*2;i++)objs.add(null);
        StringBuilder kids=new StringBuilder();
        for(int i=0;i<n;i++)kids.append(3+i*2).append(" 0 R ");
        for(int i=0;i<n;i++){ OfficeDual.Page pg=doc.pages.get(i);
            double pw=pt(pg.w),ph=pt(pg.h);
            StringBuilder res=new StringBuilder("<< /Font << /F0 FONTID 0 R >>");
            StringBuilder xo=new StringBuilder();
            StringBuilder c=new StringBuilder();
            c.append("1 1 1 rg 0 0 ").append(fmt(pw)).append(' ').append(fmt(ph)).append(" re f\n");
            appendHeaderBgs(c,pg,ph); // 7.7 表头底色在文字下层
            int imgIdx=0;
            for(OfficeDual.Box b:pg.boxes){ // LX2.4 按图层顺序画,拖动重排导出一致
                if(layerSkip(b))continue;
                if(CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_PAGEBG)){
                    String cv=OfficeDual.refBase(b).substring(7);
                    float[] ck=ColorLogic.parseCmyk(cv); Integer ca=ColorLogic.parseArgb(cv);
                    int col=ck!=null?ColorLogic.cmykToArgb(ck):ca!=null?ca.intValue():0xFFFFFFFF;
                    c.append(fmt(((col>>16)&255)/255.0)).append(' ')
                     .append(fmt(((col>>8)&255)/255.0)).append(' ')
                     .append(fmt((col&255)/255.0)).append(" rg ")
                     .append(fmt(pt(b.x))).append(' ').append(fmt(ph-pt(b.y)-pt(b.h)))
                     .append(' ').append(fmt(pt(b.w))).append(' ').append(fmt(pt(b.h)))
                     .append(" re f\n"); continue; }
                if(isShape(b)){ appendShape(c,b,ph);
                    if(b.text==null||b.text.trim().length()==0)continue; }
                double x=pt(b.x),yTop=pt(b.y),w=pt(b.w),h=pt(b.h),y=ph-yTop-h;
                if((b.style&32)!=0)c.append("1 1 1 rg ").append(fmt(x)).append(' ').append(fmt(y))
                    .append(' ').append(fmt(w)).append(' ').append(fmt(h)).append(" re f\n");
                if(b.kind==1){
                    Img im=imgCache.get(b.ref);
                    if(im==null&&ip!=null){ im=ip.image(b.ref); imgCache.put(b.ref,im); }
                    if(im==null){ c.append("0.95 0.95 0.95 rg ").append(fmt(x)).append(' ')
                        .append(fmt(y)).append(' ').append(fmt(w)).append(' ').append(fmt(h))
                        .append(" re f\n"); continue; }
                    Integer oid=imgObj.get(b.ref);
                    if(oid==null){ oid=objs.size()+1; imgObj.put(b.ref,oid);
                        int smaskId=0;
                        if(im.smask!=null){ smaskId=oid+1; }
                        objs.add(UotxTools.cat("<< /Type /XObject /Subtype /Image /Width "+im.w
                            +" /Height "+im.h+" /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /"
                            +im.filter+(smaskId>0?" /SMask "+smaskId+" 0 R":"")
                            +" /Length "+im.data.length+" >>\nstream\n",im.data,"\nendstream"));
                        if(im.smask!=null)objs.add(UotxTools.cat(
                            "<< /Type /XObject /Subtype /Image /Width "+im.w+" /Height "+im.h
                            +" /ColorSpace /DeviceGray /BitsPerComponent 8 /Filter /FlateDecode"
                            +" /Length "+im.smask.length+" >>\nstream\n",im.smask,"\nendstream")); }
                    String name="Im"+(imgIdx++);
                    xo.append('/').append(name).append(' ').append(oid).append(" 0 R ");
                    boolean brush=OfficeDual.refBase(b).contains("brush-");
                    double sc=Math.max(w/im.w,h/im.h);
                    double dw=brush?w:im.w*sc,dh=brush?h:im.h*sc; // LX2.7 笔画精确贴盒不cover裁切
                    c.append("q ").append(fmt(x)).append(' ').append(fmt(y)).append(' ')
                     .append(fmt(w)).append(' ').append(fmt(h)).append(" re W n q ")
                     .append(fmt(dw)).append(" 0 0 ").append(fmt(dh)).append(' ')
                     .append(fmt(x+(w-dw)/2)).append(' ').append(fmt(y+(h-dh)/2))
                     .append(" cm /").append(name).append(" Do Q Q\n");
                    continue; }
                if(isBookmark(b))continue; // 丝带形态另画,不画旧标签文字
                if(b.text==null||b.text.length()==0)continue;
                String hlv=OfficeDual.fmtVal(b,"hl"); // LX2.5 高亮色导出PDF套
                float[] hlk=ColorLogic.parseCmyk(hlv);
                Integer hla=hlk==null?ColorLogic.parseArgb(hlv):null;
                if(hla!=null)c.append(fmt(((hla>>16)&255)/255.0)).append(' ')
                    .append(fmt(((hla>>8)&255)/255.0)).append(' ')
                    .append(fmt((hla&255)/255.0)).append(" rg ")
                    .append(fmt(x)).append(' ').append(fmt(y)).append(' ')
                    .append(fmt(w)).append(' ').append(fmt(h)).append(" re f\n");
                if(hlk!=null)c.append(fmt(hlk[0])).append(' ').append(fmt(hlk[1])).append(' ')
                    .append(fmt(hlk[2])).append(' ').append(fmt(hlk[3])).append(" k ")
                    .append(fmt(x)).append(' ')
                    .append(fmt(y)).append(' ').append(fmt(w)).append(' ').append(fmt(h))
                    .append(" re f\n");
                else if("highlight".equals(OfficeDual.fmtVal(b,"d")))
                    c.append("1 0.953 0.69 rg ").append(fmt(x)).append(' ')
                    .append(fmt(y)).append(' ').append(fmt(w)).append(' ').append(fmt(h))
                    .append(" re f\n");
                else if((b.style&3)==2)c.append("1 0.965 0.839 rg ").append(fmt(x)).append(' ')
                    .append(fmt(y)).append(' ').append(fmt(w)).append(' ').append(fmt(h))
                    .append(" re f\n");
                double fontPt=b.font/10.0; if(fontPt<=0)fontPt=12;
                double basePt=fontPt; boolean sup=OfficeDual.isSuper(b);
                if(sup)fontPt*=0.65; // 6.6 上标缩小
                double asc=font.asc*fontPt/font.upem, lineH=fontPt*1.35*Math.max(0.5,ParagraphLogic.decode(OfficeDual.fmtVal(b,"p"))[3]/100.0); // LX2.7 行距与编辑器一致
                List<String> lines=wrap(b,font,fontPt,w);
                // 7.0 文字截断修:裁剪扩到字形伸出+上标抬高+多一行,不切字头字脚
                double padX=Math.max(1,fontPt*0.18), padTop=fontPt*0.35+(sup?basePt*0.38:0);
                double padBot=fontPt*0.35;
                c.append("q ").append(fmt(x-padX)).append(' ').append(fmt(y-padBot-lineH)).append(' ')
                 .append(fmt(w+2*padX)).append(' ').append(fmt(h+padTop+padBot+lineH)).append(" re W n\n");
                double baseline=ph-yTop-asc+(sup?basePt*0.38:0); // 6.6 上标抬高基线
                for(String line:lines){
                    if(baseline< y-lineH)break; // 7.0 多一行整行画完,不半截
                    if(line.length()>0){
                        double lw=lineWidth(line,font,fontPt), lx=x;
                        int am=sup?0:(b.style&448); // LX4.0 整段上标左上锚定 // LX2.5 对齐五种导出一致
                        if(am==64)lx=x+Math.max(0,(w-lw)/2);
                        else if(am==128)lx=x+Math.max(0,w-lw);
                        boolean spread=(am==256)||(am==192&&baseline-lineH>=y-lineH&&line!=lines.get(lines.size()-1));
                        boolean bold=(b.style&3)==1;
                        int col=OfficeDual.fmtColor(b,CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_LINK)
                            ?0xFF1B6AC9:0xFF1A1A1A);
                        float[] cmyk=OfficeDual.fmtCmyk(b);
                        // CMYK 真写入 PDF 套(k/K),打印以 CMYK 为准;无 CMYK 时 RGB
                        String fill=cmyk!=null?fmt(cmyk[0])+" "+fmt(cmyk[1])+" "+fmt(cmyk[2])+" "+fmt(cmyk[3])+" k"
                            :fmt(((col>>16)&255)/255.0)+" "+fmt(((col>>8)&255)/255.0)+" "+fmt((col&255)/255.0)+" rg";
                        String stroke=cmyk!=null?fmt(cmyk[0])+" "+fmt(cmyk[1])+" "+fmt(cmyk[2])+" "+fmt(cmyk[3])+" K"
                            :fmt(((col>>16)&255)/255.0)+" "+fmt(((col>>8)&255)/255.0)+" "+fmt((col&255)/255.0)+" RG";
                        String rgb=stroke;
                        boolean italic="1".equals(OfficeDual.fmtVal(b,"it"))||"italic".equals(OfficeDual.fmtVal(b,"d")); // LX2.5
                        c.append("BT /F0 ").append(fmt(fontPt)).append(" Tf ").append(fill).append(' ');
                        if(bold)c.append(stroke).append(' ').append(fmt(fontPt*0.035))
                            .append(" w 2 Tr ");
                        if(spread&&line.length()>1&&lw<w){ // LX2.5 两端/分散逐字拉开填满盒宽
                            double extra=(w-lw)/(line.length()-1), cx=lx;
                            for(int ci=0;ci<line.length();ci++){ String ch=line.substring(ci,ci+1);
                                c.append(italic?"1 0 0.25 1 ":"1 0 0 1 ").append(fmt(cx)).append(' ')
                                 .append(fmt(baseline)).append(" Tm <").append(hexLine(ch,cpGid))
                                 .append("> Tj ");
                                cx+=lineWidth(ch,font,fontPt)+extra; }
                            c.append("ET\n"); lw=w; }
                        else c.append(italic?"1 0 0.25 1 ":"1 0 0 1 ").append(fmt(lx)).append(' ').append(fmt(baseline))
                         .append(" Tm <").append(hexLine(line,cpGid)).append("> Tj ET\n");
                        if("1".equals(OfficeDual.fmtVal(b,"ul"))||"underline".equals(OfficeDual.fmtVal(b,"d"))
                            ||CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_LINK))
                            c.append(rgb).append(" ").append(fmt(Math.max(0.6,fontPt*0.06)))
                             .append(" w ").append(fmt(lx)).append(' ').append(fmt(baseline-fontPt*0.14))
                             .append(" m ").append(fmt(lx+lw)).append(' ').append(fmt(baseline-fontPt*0.14))
                             .append(" l S\n");
                        if("1".equals(OfficeDual.fmtVal(b,"st"))) // LX2.5 删除线导出
                            c.append(rgb).append(" ").append(fmt(Math.max(0.6,fontPt*0.06)))
                             .append(" w ").append(fmt(lx)).append(' ').append(fmt(baseline+fontPt*0.32))
                             .append(" m ").append(fmt(lx+lw)).append(' ').append(fmt(baseline+fontPt*0.32))
                             .append(" l S\n"); }
                    baseline-=lineH; }
                c.append("Q\n"); }
            appendGridLines(c,pg,ph); // 7.7 表格网格矢量线(文字上层)
            appendRibbons(c,pg,ph,cpGid); // 7.7 书签丝带矢量形状+竖排字
            if(xo.length()>0)res.append(" /XObject << ").append(xo).append(">>");
            res.append(" >>");
            byte[] content=flate(c.toString().getBytes(UotxTools.UTF8));
            objs.set(2+i*2,UotxTools.cat(String.format(Locale.US,
                "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %.2f %.2f] /Resources %s /Contents %d 0 R >>",
                pw,ph,res.toString(),4+i*2)));
            objs.set(3+i*2,UotxTools.cat("<< /Length "+content.length
                +" /Filter /FlateDecode >>\nstream\n",content,"\nendstream")); }
        // font objects
        int fontFileId=objs.size()+1;
        byte[] fontFlate=flate(subset);
        objs.add(UotxTools.cat("<< /Length "+fontFlate.length+" /Filter /FlateDecode /Length1 "
            +subset.length+" >>\nstream\n",fontFlate,"\nendstream"));
        int descId=objs.size()+1;
        objs.add(UotxTools.cat("<< /Type /FontDescriptor /FontName /UOTXCJK /Flags 4"
            +" /FontBBox ["+font.bbox[0]*1000/font.upem+" "+font.bbox[1]*1000/font.upem+" "
            +font.bbox[2]*1000/font.upem+" "+font.bbox[3]*1000/font.upem+"]"
            +" /ItalicAngle 0 /Ascent "+font.asc*1000/font.upem
            +" /Descent "+font.desc*1000/font.upem
            +" /CapHeight "+font.capH*1000/font.upem+" /StemV 80 /FontFile2 "+fontFileId+" 0 R >>"));
        StringBuilder widths=new StringBuilder();
        List<Integer> gids=new ArrayList<Integer>(usedGids); Collections.sort(gids);
        for(int g:gids)widths.append(g).append(" [").append(font.width1000(g)).append("] ");
        int cidId=objs.size()+1;
        objs.add(UotxTools.cat("<< /Type /Font /Subtype /CIDFontType2 /BaseFont /UOTXCJK"
            +" /CIDSystemInfo << /Registry (Adobe) /Ordering (Identity) /Supplement 0 >>"
            +" /FontDescriptor "+descId+" 0 R /DW 1000 /W ["+widths+"]"
            +" /CIDToGIDMap /Identity >>"));
        int tuId=objs.size()+1;
        byte[] tu=flate(toUnicode(cpGid).getBytes(UotxTools.UTF8));
        objs.add(UotxTools.cat("<< /Length "+tu.length+" /Filter /FlateDecode >>\nstream\n",
            tu,"\nendstream"));
        int type0Id=objs.size()+1;
        objs.add(UotxTools.cat("<< /Type /Font /Subtype /Type0 /BaseFont /UOTXCJK"
            +" /Encoding /Identity-H /DescendantFonts ["+cidId+" 0 R] /ToUnicode "+tuId+" 0 R >>"));
        // patch FONTID in page resources
        for(int i=0;i<n;i++){ String s=new String(objs.get(2+i*2),UotxTools.UTF8);
            objs.set(2+i*2,s.replace("FONTID",String.valueOf(type0Id)).getBytes(UotxTools.UTF8)); }
        byte[] fb=OfficeDual.buildFb(doc); String irSha=UotxTools.sha256(fb);
        int xmpId=objs.size()+1;
        byte[] xmpB=UotxTools.xmp(doc.title,irSha).getBytes(UotxTools.UTF8);
        objs.add(UotxTools.cat("<< /Type /Metadata /Subtype /XML /Length "+xmpB.length
            +" >>\nstream\n",xmpB,"\nendstream"));
        int iccId=0;
        if(icc!=null){ iccId=objs.size()+1; byte[] iccF=flate(icc);
            objs.add(UotxTools.cat("<< /Length "+iccF.length
                +" /Filter /FlateDecode /N 3 >>\nstream\n",iccF,"\nendstream")); }
        int infoId=objs.size()+1;
        String tEsc=doc.title.replace("\\","\\\\").replace("(","\\(").replace(")","\\)");
        objs.add(UotxTools.cat("<< /Title ("+tEsc+") /Producer (LX Office vector) >>"));
        objs.set(0,UotxTools.cat("<< /Type /Catalog /Pages 2 0 R /Metadata "+xmpId+" 0 R"
            +(icc!=null?" /OutputIntents [<< /Type /OutputIntent /S /GTS_PDFA1"
              +" /OutputConditionIdentifier (sRGB IEC61966-2.1) /Info (sRGB IEC61966-2.1)"
              +" /DestOutputProfile "+iccId+" 0 R >>]":"")+" >>"));
        objs.set(1,UotxTools.cat("<< /Type /Pages /Kids ["+kids+"] /Count "+n+" >>"));
        ByteArrayOutputStream pdf=new ByteArrayOutputStream();
        pdf.write(UotxTools.cat("%PDF-1.7\n%".getBytes(UotxTools.UTF8),
            new byte[]{(byte)0xe2,(byte)0xe3,(byte)0xcf,(byte)0xd3}));
        pdf.write(UotxTools.MAGIC); pdf.write('\n'); // 信标@14
        int[] offs=new int[objs.size()];
        for(int i=0;i<objs.size();i++){ offs[i]=pdf.size();
            pdf.write(UotxTools.cat((i+1)+" 0 obj\n",objs.get(i),"\nendobj\n")); }
        int xref=pdf.size(); StringBuilder xr=new StringBuilder();
        xr.append("xref\n0 ").append(objs.size()+1).append("\n0000000000 65535 f \n");
        for(int o:offs)xr.append(String.format(Locale.US,"%010d 00000 n \n",o));
        String docid=irSha.substring(0,32);
        xr.append("trailer\n<< /Size ").append(objs.size()+1)
          .append(" /Root 1 0 R /Info ").append(infoId)
          .append(" 0 R /ID [<").append(docid).append("><").append(docid)
          .append(">] >>\nstartxref\n").append(xref).append("\n%%EOF\n");
        pdf.write(xr.toString().getBytes(UotxTools.UTF8));
        lastStats="零光栅矢量:"+n+"页/"+textBoxes+"文字盒/"+chars+"字/图片"+imgObj.size()
            +"原图/字体子集"+subset.length+"B"+(missing>0?"/缺字"+missing+"种":"");
        Map<String,byte[]> extra=new LinkedHashMap<String,byte[]>();
        extra.put("fonts/uotx-cjk-subset.ttf",subset);
        return OfficeDual.finishDual(doc,pdf.toByteArray(),xref,"vector-zero-raster",
            ",\"rasterized\":false,\"textVector\":true,\"fontPart\":\"fonts/uotx-cjk-subset.ttf\""
            +",\"missingGlyphs\":"+missing,extra,xmlBranch); }

    /** 未编辑PDF设计文档:PDF套原字节保留(矢量/设计零损失),UOTX套IR盒级矢量文字。 */
    static byte[] assemblePreserveVector(OfficeDual.Doc doc,byte[] srcPdf) throws Exception {
        return assemblePreserveVector(doc,srcPdf,true); }
    static byte[] assemblePreserveVector(OfficeDual.Doc doc,byte[] srcPdf,boolean xmlBranch)
            throws Exception {
        if(srcPdf==null||srcPdf.length<5||srcPdf[0]!='%'||srcPdf[1]!='P')
            throw new Exception("不是 PDF 文件(魔数不符)");
        long xref=UotxTools.lastStartxref(srcPdf);
        if(xref<0)throw new Exception("源 PDF 找不到 startxref,无法原样保留");
        int boxes=0; for(OfficeDual.Page pg:doc.pages)boxes+=pg.boxes.size();
        lastStats="零光栅原字节保留:"+doc.pages.size()+"页/"+boxes+"盒(IR盒级矢量文字)";
        return OfficeDual.finishDual(doc,srcPdf,xref,"preserve-zero-raster",
            ",\"rasterized\":false,\"textVector\":true"
            +",\"beacon\":\"absent-declared-original-bytes\""
            +",\"irGranularity\":\"box-level-vector\""
            +",\"sourceLength\":"+srcPdf.length
            +",\"sourceSha256\":\""+UotxTools.sha256(srcPdf)+"\"",
            new LinkedHashMap<String,byte[]>(),xmlBranch); }

    static List<String> wrap(OfficeDual.Box b,Font font,double fontPt,double wPt){
        List<String> lines=new ArrayList<String>();
        String text=b.text==null?"":b.text;
        for(String para:text.split("\n",-1)){
            if(para.length()==0){ lines.add(""); continue; }
            int i=0;
            while(i<para.length()){
                double width=0; int j=i,lastBreak=-1;
                while(j<para.length()){ int cp=para.codePointAt(j);
                    double cw=font.width1000(font.gid(cp))*fontPt/1000.0;
                    if(width+cw>wPt&&j>i)break;
                    width+=cw; j+=Character.charCount(cp);
                    if(cp==' ')lastBreak=j; }
                if(j<para.length()&&lastBreak>i&&lastBreak<j
                        &&para.codePointAt(j)!=0x20
                        &&!isCjk(para.codePointAt(Math.max(i,j-1))))j=lastBreak;
                if(j<=i)j=i+Character.charCount(para.codePointAt(i));
                lines.add(para.substring(i,j).replaceAll("^ +",""));
                i=j; while(i<para.length()&&para.charAt(i)==' ')i++; } }
        return lines; }
    static boolean isCjk(int cp){ return cp>=0x2e80; }
    static double lineWidth(String line,Font font,double fontPt){
        double w=0; for(int i=0;i<line.length();){ int cp=line.codePointAt(i);
            i+=Character.charCount(cp);
            w+=font.width1000(font.gid(cp))*fontPt/1000.0; } return w; }
    static String hexLine(String line,Map<Integer,Integer> cpGid){
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<line.length();){ int cp=line.codePointAt(i);
            i+=Character.charCount(cp);
            Integer g=cpGid.get(cp);
            sb.append(String.format(Locale.US,"%04X",g==null?0:g)); }
        return sb.toString(); }
    static String toUnicode(Map<Integer,Integer> cpGid){
        StringBuilder sb=new StringBuilder();
        sb.append("/CIDInit /ProcSet findresource begin\n12 dict begin\nbegincmap\n")
          .append("/CIDSystemInfo << /Registry (Adobe) /Ordering (UCS) /Supplement 0 >> def\n")
          .append("/CMapName /Adobe-Identity-UCS def /CMapType 2 def\n")
          .append("1 begincodespacerange\n<0000> <FFFF>\nendcodespacerange\n");
        List<Map.Entry<Integer,Integer>> es=new ArrayList<Map.Entry<Integer,Integer>>();
        for(Map.Entry<Integer,Integer> e:cpGid.entrySet())if(e.getValue()>0)es.add(e);
        for(int i=0;i<es.size();i+=100){ int m=Math.min(100,es.size()-i);
            sb.append(m).append(" beginbfchar\n");
            for(int j=i;j<i+m;j++){ int cp=es.get(j).getKey();
                sb.append(String.format(Locale.US,"<%04X> <",es.get(j).getValue()));
                for(char ch:Character.toChars(cp))sb.append(String.format(Locale.US,"%04X",(int)ch));
                sb.append(">\n"); }
            sb.append("endbfchar\n"); }
        sb.append("endcmap\nCMapName currentdict /CMap defineresource pop\nend\nend\n");
        return sb.toString(); }
}
