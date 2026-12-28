package com.lx.office;
import android.graphics.*;
import java.io.*;
import java.util.*;
import java.util.regex.*;
import java.util.zip.*;

/** LX4.7 图片格式全家桶预览:常用办公图片 + 稀有 SVG/TIFF 真预览。
 *  系统解码:PNG/JPG/WEBP/GIF/BMP/HEIC/HEIF/AVIF(BitmapFactory,解不了明示);
 *  自研解码:SVG 矢量渲染/TIFF/ICO/CUR/TGA/PNM(PBM/PGM/PPM/PAM)/PCX/QOI/PSD/EMF;
 *  明示暂解不了:WMF/JPEG2000/JXL/DDS/EXR 等已知图片格式收进来保存,预览时说清原因,不假装打开。
 *  光栅自研部分走 decodePixels 纯像素层,可桌面实测;SVG/EMF 走 Canvas 矢量层。 */
public final class ImageCodecs {
    private ImageCodecs(){}
    public static final class Result{
        public Bitmap bmp; public String format="",note="",error=""; public int w,h; }
    public static final class Pix{
        public int w,h; public int[] argb; public String format="",note="",error=""; }

    static String ext(String name){ return ZipFiles.ext(name==null?"":name); }
    static boolean starts(byte[] d,String s){ if(d==null||d.length<s.length())return false;
        for(int i=0;i<s.length();i++)if(d[i]!=(byte)s.charAt(i))return false; return true; }
    static boolean bytesAt(byte[] d,int off,int... bs){ if(d==null||d.length<off+bs.length)return false;
        for(int i=0;i<bs.length;i++)if((d[off+i]&0xff)!=bs[i])return false; return true; }
    public static boolean isSvg(byte[] d){ if(d==null)return false;
        String h=new String(d,0,Math.min(d.length,8192),java.nio.charset.Charset.forName("UTF-8"));
        return h.contains("<svg"); }
    public static boolean isTiff(byte[] d){
        return bytesAt(d,0,'I','I',42,0)||bytesAt(d,0,'M','M',0,42)
            ||bytesAt(d,0,'I','I',43,0)||bytesAt(d,0,'M','M',0,43); }
    /** 格式人话名:魔数优先,后缀兜底。 */
    public static String formatLabel(String name,byte[] d){
        String e=ext(name);
        if(d!=null){
            if(bytesAt(d,0,0x89,'P','N','G'))return "PNG";
            if(bytesAt(d,0,0xff,0xd8,0xff))return "JPEG";
            if(starts(d,"GIF87a")||starts(d,"GIF89a"))return "GIF";
            if(starts(d,"RIFF")&&bytesAt(d,8,'W','E','B','P'))return "WEBP";
            if(starts(d,"BM"))return "BMP";
            if(isTiff(d))return "TIFF";
            if(isSvg(d))return "SVG 矢量图";
            if(bytesAt(d,0,0,0,1,0))return "ICO 图标";
            if(bytesAt(d,0,0,0,2,0))return "CUR 光标";
            if(starts(d,"qoif"))return "QOI";
            if(starts(d,"8BPS"))return "PSD";
            if(d.length>44&&bytesAt(d,40,' ','E','M','F'))return "EMF 矢量图";
            if(bytesAt(d,0,0xd7,0xcd,0xc6,0x9a))return "WMF 矢量图";
            if(bytesAt(d,4,'f','t','y','p')&&d.length>=12){
                String b=new String(d,8,4,java.nio.charset.Charset.forName("US-ASCII"));
                if(b.startsWith("heic")||b.startsWith("heix")||b.startsWith("heim"))return "HEIC";
                if(b.startsWith("mif")||b.startsWith("msf"))return "HEIF";
                if(b.startsWith("avif")||b.startsWith("avis"))return "AVIF"; }
            if(bytesAt(d,0,0xff,0x0a))return "JPEG XL";
            if(bytesAt(d,0,0,0,0,0x0c,'j','P',' ',0x20))return "JPEG 2000";
            if(d.length>2&&d[0]=='P'&&d[1]>='1'&&d[1]<='7')return "PNM";
        }
        if(e.length()>0)return e.toUpperCase(Locale.US);
        return "图片"; }

    public static Result decode(String name,byte[] data,int maxDim){
        Result r=new Result(); r.format=formatLabel(name,data);
        if(data==null||data.length==0){ r.error="空文件,没有图片数据"; return r; }
        String e=ext(name);
        try{
            if(isSvg(data)||e.equals("svg"))return decodeSvg(data,maxDim,r);
            if(e.equals("svgz")||(bytesAt(data,0,0x1f,0x8b)&&e.contains("svg"))){
                byte[] raw=gunzip(data);
                if(raw==null){ r.error="SVGZ 解压失败,已保存原文件"; return r; }
                r.format="SVGZ 矢量图"; return decodeSvg(raw,maxDim,r); }
            if(detectEmf(data)||e.equals("emf"))return decodeEmf(data,maxDim,r);
            Pix p=decodePixels(name,data);
            if(p!=null){
                if(p.error.length()>0){ r.error=p.error; r.format=p.format; return r; }
                r.format=p.format; r.note=p.note; r.w=p.w; r.h=p.h;
                Bitmap b=Bitmap.createBitmap(p.argb,p.w,p.h,Bitmap.Config.ARGB_8888);
                r.bmp=scaleDown(b,maxDim); return r; }
            // 已知但本机暂无解码器的图片格式:明示,不假装
            if(e.equals("wmf")||bytesAt(data,0,0xd7,0xcd,0xc6,0x9a)){
                r.error="WMF 是旧式 Windows 矢量图,本机暂无解码器,已保存原文件;可先转成 EMF/SVG/PNG 再导入预览"; return r; }
            if(e.equals("jp2")||e.equals("j2k")||e.equals("jpf")||e.equals("jpx")
                    ||bytesAt(data,0,0,0,0,0x0c,'j','P',' ',0x20)){
                r.error="JPEG 2000 本机暂无解码器,已保存原文件;可先转成 PNG/JPG 再导入预览"; return r; }
            if(e.equals("jxl")||bytesAt(data,0,0xff,0x0a)){
                r.error="JPEG XL 本机暂无解码器,已保存原文件;可先转成 PNG/JPG/WEBP 再导入预览"; return r; }
            if(e.equals("dds")||starts(data,"DDS ")){
                r.error="DDS 是游戏贴图格式,本机暂无解码器,已保存原文件"; return r; }
            if(e.equals("exr")||bytesAt(data,0,0x76,0x2f,0x31,0x01)){
                r.error="OpenEXR 高动态图本机暂无解码器,已保存原文件"; return r; }
            if(e.equals("hdr")||starts(data,"#?RADIANCE")||starts(data,"#?RGBE")){
                r.error="Radiance HDR 本机暂无解码器,已保存原文件"; return r; }
            // 系统解码:PNG/JPG/WEBP/GIF/BMP/HEIC/HEIF/AVIF
            BitmapFactory.Options o=new BitmapFactory.Options(); o.inJustDecodeBounds=true;
            BitmapFactory.decodeByteArray(data,0,data.length,o);
            r.w=o.outWidth; r.h=o.outHeight;
            if(o.outWidth<=0||o.outHeight<=0){
                r.error="本机系统解码器解不了这个 "+r.format+" 文件(编码变体可能不受支持,或文件已损坏),已保存原文件,不假装预览";
                return r; }
            int sample=1; while(sample<64&&(o.outWidth/sample>maxDim||o.outHeight/sample>maxDim))sample*=2;
            o.inJustDecodeBounds=false; o.inSampleSize=sample;
            r.bmp=BitmapFactory.decodeByteArray(data,0,data.length,o);
            if(r.bmp==null)r.error="本机系统解码器解不了这个 "+r.format+" 文件,已保存原文件,不假装预览";
            else if(r.format.equals("GIF"))r.note="GIF 显示第一帧";
            return r;
        }catch(Throwable ex){
            r.bmp=null; r.error=r.format+" 预览解码失败:"+(ex.getMessage()==null?ex.toString():ex.getMessage())+",已保存原文件";
            return r; } }
    static Bitmap scaleDown(Bitmap b,int maxDim){
        if(b==null)return null;
        int w=b.getWidth(),h=b.getHeight(),m=Math.max(w,h);
        if(m<=maxDim)return b;
        float s=(float)maxDim/m;
        return Bitmap.createScaledBitmap(b,Math.max(1,Math.round(w*s)),Math.max(1,Math.round(h*s)),true); }
    static byte[] gunzip(byte[] d){ try{
        GZIPInputStream g=new GZIPInputStream(new ByteArrayInputStream(d));
        ByteArrayOutputStream o=new ByteArrayOutputStream(); byte[] buf=new byte[65536]; int n;
        while((n=g.read(buf))>0){ o.write(buf,0,n); if(o.size()>32*1024*1024)return null; }
        return o.toByteArray(); }catch(Exception e){ return null; } }
    static boolean detectEmf(byte[] d){ return d!=null&&d.length>44&&bytesAt(d,40,' ','E','M','F'); }

    /** 自研光栅解码入口:认不出返回 null(交系统解码),认出但解不了 Pix.error 明示。 */
    public static Pix decodePixels(String name,byte[] d){
        if(d==null||d.length==0)return null;
        String e=ext(name);
        try{
            if(isTiff(d))return decodeTiff(d);
            // TGA 无魔数且头字节像 CUR,后缀优先判,防误认
            if(e.equals("tga")||e.equals("icb")||e.equals("vda")||e.equals("vst"))return decodeTga(d);
            if(e.equals("pcx"))return decodePcx(d);
            if(bytesAt(d,0,0,0,1,0)||bytesAt(d,0,0,0,2,0))return decodeIco(d);
            if(starts(d,"qoif"))return decodeQoi(d);
            if(starts(d,"8BPS"))return decodePsd(d);
            if(d.length>2&&d[0]=='P'&&d[1]>='1'&&d[1]<='7'
                    &&(e.equals("pbm")||e.equals("pgm")||e.equals("ppm")||e.equals("pnm")||e.equals("pam")||e.length()==0))
                return decodePnm(d);
            if(e.equals("tif")||e.equals("tiff")){ Pix p=new Pix(); p.format="TIFF";
                p.error="TIFF 文件头损坏(不是 II*\\0 / MM\\0*),已保存原文件"; return p; }
        }catch(Throwable ex){ Pix p=new Pix(); p.format=formatLabel(name,d);
            p.error=p.format+" 解码失败:"+(ex.getMessage()==null?ex.toString():ex.getMessage())+",已保存原文件"; return p; }
        return null; }
    static Pix pixErr(String fmt,String msg){ Pix p=new Pix(); p.format=fmt; p.error=msg; return p; }
    static void checkSize(Pix p,int w,int h)throws Exception{
        if(w<=0||h<=0||w>32768||h>32768||(long)w*h>64L*1024*1024)
            throw new Exception("图片尺寸异常 "+w+"×"+h+",拒绝解码防内存爆"); }

    // ---------- TIFF:条带/图块,无压缩/PackBits/LZW/Deflate,灰度/调色板/RGB/CMYK/YCbCr ----------
    static final class TiffReader{
        final byte[] d; final boolean le;
        TiffReader(byte[] d,boolean le){ this.d=d; this.le=le; }
        int u8(int o){ return d[o]&0xff; }
        int u16(int o){ return le?u8(o)|(u8(o+1)<<8):(u8(o)<<8)|u8(o+1); }
        long u32(int o){ return le?(u8(o)|(u8(o+1)<<8)|(u8(o+2)<<16)|((long)u8(o+3)<<24))
            :(((long)u8(o)<<24)|(u8(o+1)<<16)|(u8(o+2)<<8)|u8(o+3)); } }
    static int tiffTypeSize(int t){ int[] s={0,1,1,2,4,8,1,1,2,4,8,4,8};
        return t>=0&&t<s.length?s[t]:1; }
    public static Pix decodeTiff(byte[] d)throws Exception{
        boolean le=bytesAt(d,0,'I','I');
        TiffReader r=new TiffReader(d,le);
        int magic=r.u16(2);
        if(magic==43)return pixErr("TIFF","BigTIFF(64 位偏移)暂不支持预览,已保存原文件;可另存为普通 TIFF 再导入");
        if(magic!=42)return pixErr("TIFF","TIFF 魔数不对,已保存原文件");
        long ifdOff=r.u32(4);
        if(ifdOff<=0||ifdOff+2>d.length)return pixErr("TIFF","TIFF 目录偏移损坏,已保存原文件");
        int count=r.u16((int)ifdOff);
        Map<Integer,long[]> tags=new HashMap<Integer,long[]>();
        Map<Integer,Integer> tagType=new HashMap<Integer,Integer>();
        for(int i=0;i<count;i++){ int o=(int)ifdOff+2+i*12; if(o+12>d.length)break;
            int tag=r.u16(o),type=r.u16(o+2); long num=r.u32(o+4);
            int ts=tiffTypeSize(type); long total=num*ts;
            int vo=total<=4?o+8:(int)r.u32(o+8);
            if(vo<0||vo>=d.length||num>100000)continue;
            long[] vals=new long[(int)Math.min(num,100000)];
            for(int j=0;j<vals.length;j++){ int p=vo+j*ts; if(p+ts>d.length)break;
                if(type==3)vals[j]=r.u16(p);
                else if(type==4||type==13)vals[j]=r.u32(p);
                else if(type==1||type==6||type==7)vals[j]=r.u8(p);
                else if(type==8)vals[j]=(short)r.u16(p);
                else if(type==9)vals[j]=(int)r.u32(p);
                else if(type==5||type==10){ long den=r.u32(p+4);
                    vals[j]=den==0?0:r.u32(p)*1000/den; }
                else vals[j]=r.u8(p); }
            tags.put(tag,vals); tagType.put(tag,type); }
        long[] wv=tags.get(256),hv=tags.get(257);
        if(wv==null||hv==null||wv.length==0||hv.length==0)
            return pixErr("TIFF","TIFF 缺宽高标签,已保存原文件");
        int w=(int)wv[0],h=(int)hv[0];
        Pix p=new Pix(); p.format="TIFF"; checkSize(p,w,h); p.w=w; p.h=h;
        int spp=(int)tag1(tags,277,1);
        int photo=(int)tag1(tags,262,spp>=3?2:1);
        int comp=(int)tag1(tags,259,1);
        int planar=(int)tag1(tags,284,1);
        int predictor=(int)tag1(tags,317,1);
        long[] bitsArr=tags.get(258);
        int[] bits=new int[Math.max(1,spp)];
        for(int i=0;i<bits.length;i++)bits[i]=bitsArr!=null&&i<bitsArr.length?(int)bitsArr[i]
            :(bitsArr!=null&&bitsArr.length>0?(int)bitsArr[0]:1);
        if(photo==3&&spp==1){ /* 调色板 */ }
        else if(photo==0||photo==1){ if(spp>2)spp=spp; }
        for(int b:bits)if(b!=1&&b!=2&&b!=4&&b!=8&&b!=16&&b!=32)
            return pixErr("TIFF","TIFF 每样本 "+b+" 位暂不支持预览,已保存原文件");
        if(bits[0]==32)return pixErr("TIFF","TIFF 32 位浮点样本暂不支持预览,已保存原文件");
        String compName=comp==1?"无压缩":comp==5?"LZW":comp==32773?"PackBits"
            :(comp==8||comp==32946)?"Deflate":comp==7?"JPEG":(comp==3||comp==4)?"CCITT 传真":"压缩方式 "+comp;
        if(comp!=1&&comp!=5&&comp!=32773&&comp!=8&&comp!=32946)
            return pixErr("TIFF","TIFF 内部是 "+compName+" 压缩,本机暂无此解码器,已保存原文件;可另存为无压缩/LZW TIFF 再导入");
        p.note="TIFF "+compName+(planar==2?" · 分平面":"")+" · "+spp+" 通道 "+bits[0]+" 位";
        int[] argb=new int[w*h];
        // 收集条带或图块
        boolean tiled=tags.containsKey(322)&&tags.containsKey(323);
        long[] offsets,counts; int tileW=w,tileH=h,rowsPerStrip=h;
        if(tiled){ tileW=(int)tag1(tags,322,w); tileH=(int)tag1(tags,323,h);
            offsets=tags.get(324); counts=tags.get(325); }
        else{ rowsPerStrip=(int)tag1(tags,278,h); if(rowsPerStrip<=0)rowsPerStrip=h;
            offsets=tags.get(273); counts=tags.get(279); }
        if(offsets==null||offsets.length==0)
            return pixErr("TIFF","TIFF 缺图像数据偏移,已保存原文件");
        int tilesX=tiled?(w+tileW-1)/tileW:1, tilesY=tiled?(h+tileH-1)/tileH:1;
        int stripsPerPlane=tiled?tilesX*tilesY:(h+rowsPerStrip-1)/rowsPerStrip;
        int planes=planar==2?spp:1;
        // 每平面样本缓存(planar=2 时逐平面填)
        int[][] planeSamples=planar==2?new int[spp][w*h]:null;
        for(int plane=0;plane<planes;plane++){
            for(int s=0;s<stripsPerPlane;s++){
                int idx=plane*stripsPerPlane+s;
                if(idx>=offsets.length)break;
                int off=(int)offsets[idx];
                int cnt=counts!=null&&idx<counts.length?(int)counts[idx]:d.length-off;
                if(off<0||off>=d.length)continue;
                cnt=Math.min(cnt,d.length-off);
                byte[] raw=tiffDecompress(comp,d,off,cnt);
                int bw=tiled?tileW:w, bh=tiled?tileH:Math.min(rowsPerStrip,h-s*rowsPerStrip);
                int ox=tiled?(s%tilesX)*tileW:0, oy=tiled?(s/tilesX)*tileH:s*rowsPerStrip;
                int sppHere=planar==2?1:spp;
                int[] samples=tiffUnpack(raw,bw,bh,sppHere,planar==2?new int[]{bits[plane]}:bits);
                if(predictor==2)tiffPredictor(samples,bw,bh,sppHere,bits[planar==2?plane:0]);
                for(int y=0;y<bh&&oy+y<h;y++)for(int x=0;x<bw&&ox+x<w;x++){
                    int si=(y*bw+x)*sppHere;
                    if(planar==2)planeSamples[plane][(oy+y)*w+ox+x]=samples[si];
                    else argb[(oy+y)*w+ox+x]=tiffPixel(samples,si,spp,bits,photo,tags); }
            } }
        if(planar==2){ int[] tmp=new int[spp];
            for(int i=0;i<w*h;i++){ for(int c=0;c<spp;c++)tmp[c]=planeSamples[c][i];
                argb[i]=tiffPixel(tmp,0,spp,bits,photo,tags); } }
        p.argb=argb; return p; }
    static long tag1(Map<Integer,long[]> tags,int tag,long def){
        long[] v=tags.get(tag); return v!=null&&v.length>0?v[0]:def; }
    static int tiffPixel(int[] s,int si,int spp,int[] bits,int photo,Map<Integer,long[]> tags){
        final int max0=bits[0]>=16?65535:(1<<Math.min(bits[0],16))-1;
        if(photo==3){ long[] cmap=tags.get(320); int idx=s[si];
            if(cmap!=null&&idx>=0){ int n=cmap.length/3;
                if(idx<n)return 0xff000000|((int)(cmap[idx]>>8)<<16)
                    |((int)(cmap[n+idx]>>8)<<8)|(int)(cmap[2*n+idx]>>8); }
            int g=normVal(bits[0],max0,idx); return 0xff000000|(g<<16)|(g<<8)|g; }
        if(photo==5&&spp>=4){ int c=normVal(bits[0],max0,s[si]),m=normVal(bits[0],max0,s[si+1]),
                y=normVal(bits[0],max0,s[si+2]),k=normVal(bits[0],max0,s[si+3]);
            int rr=255-Math.min(255,c+k),gg=255-Math.min(255,m+k),bb=255-Math.min(255,y+k);
            return 0xff000000|(rr<<16)|(gg<<8)|bb; }
        if(spp>=3){ int rr=normVal(bits[0],max0,s[si]),gg=normVal(bits[0],max0,s[si+1]),bb=normVal(bits[0],max0,s[si+2]);
            if(photo==6){ int yy=rr,cb=gg-128,cr=bb-128;
                rr=clamp255((int)(yy+1.402*cr)); gg=clamp255((int)(yy-0.34414*cb-0.71414*cr));
                bb=clamp255((int)(yy+1.772*cb)); }
            int a=spp>=4?normVal(bits[0],max0,s[si+3]):255;
            return (a<<24)|(rr<<16)|(gg<<8)|bb; }
        int g=normVal(bits[0],max0,s[si]);
        if(photo==0)g=255-g;
        int a=spp>=2?normVal(bits[0],max0,s[si+1]):255;
        return (a<<24)|(g<<16)|(g<<8)|g; }
    static int normVal(int b,int max0,int v){ if(b==8)return v&0xff;
        if(b==16)return (v>>8)&0xff; if(b==1)return v==0?0:255;
        return max0==0?0:v*255/max0; }
    static int clamp255(int v){ return v<0?0:v>255?255:v; }
    static int[] tiffUnpack(byte[] raw,int bw,int bh,int spp,int[] bits){
        int total=bw*bh*spp; int[] out=new int[total];
        int b0=bits[0];
        if(b0==8&&spp==bits.length){ for(int i=0;i<total&&i<raw.length;i++)out[i]=raw[i]&0xff; return out; }
        // 通用按位取样(大端位序,TIFF FillOrder 默认 1)
        long bitPos=0; long totalBits=(long)raw.length*8;
        for(int i=0;i<total;i++){ int b=bits[Math.min(i%spp,bits.length-1)];
            int v=0;
            for(int k=0;k<b;k++){ if(bitPos>=totalBits)break;
                int byteIdx=(int)(bitPos>>3); int bitIdx=7-(int)(bitPos&7);
                v=(v<<1)|((raw[byteIdx]>>bitIdx)&1); bitPos++; }
            out[i]=v;
            // 行尾对齐到字节(每行样本位宽不是 8 倍数时)
            if(b0<8&&(i+1)%(bw*spp)==0)bitPos=((bitPos+7)/8)*8; }
        return out; }
    static void tiffPredictor(int[] s,int bw,int bh,int spp,int bits){
        int mask=bits>=16?0xffff:(1<<bits)-1;
        for(int y=0;y<bh;y++)for(int x=1;x<bw;x++)for(int c=0;c<spp;c++){
            int i=(y*bw+x)*spp+c; s[i]=(s[i]+s[i-spp])&mask; } }
    static byte[] tiffDecompress(int comp,byte[] d,int off,int cnt)throws Exception{
        if(comp==1){ byte[] o=new byte[cnt]; System.arraycopy(d,off,o,0,cnt); return o; }
        if(comp==32773)return packBits(d,off,cnt);
        if(comp==5)return tiffLzw(d,off,cnt);
        // Deflate:先 zlib 头,失败试裸 deflate
        for(boolean nowrap:new boolean[]{false,true}){
            try{ Inflater inf=new Inflater(nowrap); inf.setInput(d,off,cnt);
                ByteArrayOutputStream o=new ByteArrayOutputStream(); byte[] buf=new byte[65536];
                while(!inf.finished()){ int n=inf.inflate(buf); if(n<=0)break; o.write(buf,0,n);
                    if(o.size()>256*1024*1024)throw new Exception("TIFF 解压过大"); }
                inf.end(); if(o.size()>0)return o.toByteArray();
            }catch(Exception e){ if(nowrap)throw e; } }
        throw new Exception("TIFF Deflate 解压失败"); }
    static byte[] packBits(byte[] d,int off,int cnt){
        ByteArrayOutputStream o=new ByteArrayOutputStream(); int i=off,end=off+cnt;
        while(i<end){ int n=d[i++];
            if(n>=0&&n<=127){ int len=n+1; int take=Math.min(len,end-i);
                o.write(d,i,take); i+=take; }
            else if(n>=-127&&n<=-1){ if(i>=end)break; int len=1-n; byte v=d[i++];
                for(int k=0;k<len;k++)o.write(v); }
            /* -128 空操作 */ }
        return o.toByteArray(); }
    static void lzwReset(List<byte[]> table){ table.clear();
        for(int i=0;i<256;i++)table.add(new byte[]{(byte)i});
        table.add(null); table.add(null); }
    static byte[] tiffLzw(byte[] d,int off,int cnt)throws Exception{
        // TIFF LZW:MSB 位序,ClearCode=256,EOI=257,起始码长 9,early change
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        List<byte[]> table=new ArrayList<byte[]>();
        lzwReset(table);
        int codeLen=9; long bitPos=0; long totalBits=(long)cnt*8; byte[] prev=null;
        while(bitPos+codeLen<=totalBits){
            int code=0;
            for(int k=0;k<codeLen;k++){ long bp=bitPos+k;
                int byteIdx=off+(int)(bp>>3); int bitIdx=7-(int)(bp&7);
                code=(code<<1)|((d[byteIdx]>>bitIdx)&1); }
            bitPos+=codeLen;
            if(code==256){ lzwReset(table); codeLen=9; prev=null; continue; }
            if(code==257)break;
            byte[] entry;
            if(code<table.size()&&table.get(code)!=null)entry=table.get(code);
            else if(prev!=null){ entry=new byte[prev.length+1];
                System.arraycopy(prev,0,entry,0,prev.length); entry[prev.length]=prev[0]; }
            else throw new Exception("TIFF LZW 码流损坏");
            o.write(entry,0,entry.length);
            if(prev!=null){ byte[] ne=new byte[prev.length+1];
                System.arraycopy(prev,0,ne,0,prev.length); ne[prev.length]=entry[0];
                table.add(ne);
                if(table.size()+1>=(1<<codeLen)&&codeLen<12)codeLen++; }
            prev=entry;
            if(o.size()>256*1024*1024)throw new Exception("TIFF LZW 解压过大"); }
        return o.toByteArray(); }

    // ---------- ICO/CUR ----------
    static int le16(byte[] d,int o){ return (d[o]&0xff)|((d[o+1]&0xff)<<8); }
    static int le32(byte[] d,int o){ return (d[o]&0xff)|((d[o+1]&0xff)<<8)|((d[o+2]&0xff)<<16)|((d[o+3]&0xff)<<24); }
    public static Pix decodeIco(byte[] d)throws Exception{
        int type=le16(d,2),count=le16(d,4);
        if(count<=0||count>256)return pixErr("ICO","ICO 图标条目数异常,已保存原文件");
        int best=-1,bestArea=-1;
        for(int i=0;i<count;i++){ int o=6+i*16; if(o+16>d.length)break;
            int w=d[o]==0?256:d[o]&0xff, h=d[o+1]==0?256:d[o+1]&0xff;
            if(w*h>bestArea){ bestArea=w*h; best=o; } }
        if(best<0)return pixErr("ICO","ICO 无可用条目,已保存原文件");
        int size=le32(d,best+8),off=le32(d,best+12);
        if(off<0||off>=d.length)return pixErr("ICO","ICO 条目偏移损坏,已保存原文件");
        size=Math.min(size,d.length-off);
        Pix p=new Pix(); p.format=type==2?"CUR 光标":"ICO 图标";
        p.note="共 "+count+" 个尺寸,显示最大";
        if(bytesAt(d,off,0x89,'P','N','G')){
            Bitmap b=BitmapFactory.decodeByteArray(d,off,size);
            if(b==null)return pixErr(p.format,"ICO 内嵌 PNG 解码失败,已保存原文件");
            p.w=b.getWidth(); p.h=b.getHeight(); p.argb=new int[p.w*p.h];
            b.getPixels(p.argb,0,p.w,0,0,p.w,p.h); return p; }
        // BMP DIB:高度含 XOR+AND 两倍
        int hdr=le32(d,off); if(hdr<40)return pixErr(p.format,"ICO 内嵌位图头不支持,已保存原文件");
        int w=le32(d,off+4),h2=le32(d,off+8),h=Math.abs(h2)/2,bpp=le16(d,off+14);
        int colorsUsed=le32(d,off+32);
        checkSize(p,w,h); p.w=w; p.h=h; p.argb=new int[w*h];
        int palCount=bpp<=8?(colorsUsed>0?colorsUsed:(1<<bpp)):0;
        int palOff=off+hdr, dataOff=palOff+palCount*4;
        int rowBytes=((w*bpp+31)/32)*4;
        boolean anyAlpha=false;
        for(int y=0;y<h;y++){ int sy=h-1-y;
            for(int x=0;x<w;x++){ int argb;
                if(bpp==32){ int o=dataOff+sy*rowBytes+x*4;
                    int a=d[o+3]&0xff; if(a!=0)anyAlpha=true;
                    argb=(a<<24)|((d[o+2]&0xff)<<16)|((d[o+1]&0xff)<<8)|(d[o]&0xff); }
                else if(bpp==24){ int o=dataOff+sy*rowBytes+x*3;
                    argb=0xff000000|((d[o+2]&0xff)<<16)|((d[o+1]&0xff)<<8)|(d[o]&0xff); }
                else if(bpp==8||bpp==4||bpp==1){ int idx;
                    if(bpp==8)idx=d[dataOff+sy*rowBytes+x]&0xff;
                    else if(bpp==4){ int v=d[dataOff+sy*rowBytes+x/2]&0xff;
                        idx=(x%2==0)?(v>>4):(v&15); }
                    else { int v=d[dataOff+sy*rowBytes+x/8]&0xff;
                        idx=(v>>(7-x%8))&1; }
                    int po=palOff+idx*4;
                    argb=po+3<d.length?0xff000000|((d[po+2]&0xff)<<16)|((d[po+1]&0xff)<<8)|(d[po]&0xff):0xff000000; }
                else return pixErr(p.format,"ICO 内嵌位图 "+bpp+" 位暂不支持,已保存原文件");
                p.argb[y*w+x]=argb; } }
        if(bpp==32&&!anyAlpha){ // 老图标 alpha 全 0,按不透明显示
            for(int i=0;i<p.argb.length;i++)p.argb[i]|=0xff000000; }
        return p; }

    // ---------- QOI ----------
    public static Pix decodeQoi(byte[] d)throws Exception{
        int w=(d[4]&0xff)<<24|(d[5]&0xff)<<16|(d[6]&0xff)<<8|(d[7]&0xff);
        int h=(d[8]&0xff)<<24|(d[9]&0xff)<<16|(d[10]&0xff)<<8|(d[11]&0xff);
        Pix p=new Pix(); p.format="QOI"; checkSize(p,w,h); p.w=w; p.h=h;
        p.argb=new int[w*h]; int[] index=new int[64];
        int r=0,g=0,b=0,a=255,pos=14,run=0;
        for(int i=0;i<w*h;i++){
            if(run>0)run--;
            else { int tag=d[pos++]&0xff;
                if(tag==0xfe){ r=d[pos++]&0xff; g=d[pos++]&0xff; b=d[pos++]&0xff; }
                else if(tag==0xff){ r=d[pos++]&0xff; g=d[pos++]&0xff; b=d[pos++]&0xff; a=d[pos++]&0xff; }
                else if((tag&0xc0)==0x00){ int v=index[tag&0x3f];
                    a=(v>>>24)&0xff; r=(v>>16)&0xff; g=(v>>8)&0xff; b=v&0xff; }
                else if((tag&0xc0)==0x40){ r=(r+(((tag>>4)&3)-2))&0xff;
                    g=(g+(((tag>>2)&3)-2))&0xff; b=(b+((tag&3)-2))&0xff; }
                else if((tag&0xc0)==0x80){ int dg=(tag&0x3f)-32; int t=d[pos++]&0xff;
                    r=(r+dg+(((t>>4)&15)-8))&0xff; g=(g+dg)&0xff;
                    b=(b+dg+((t&15)-8))&0xff; }
                else run=tag&0x3f;
                index[(r*3+g*5+b*7+a*11)%64]=(a<<24)|(r<<16)|(g<<8)|b; }
            p.argb[i]=(a<<24)|(r<<16)|(g<<8)|b; }
        return p; }

    // ---------- TGA ----------
    public static Pix decodeTga(byte[] d)throws Exception{
        if(d.length<18)return pixErr("TGA","TGA 文件头不完整,已保存原文件");
        int idLen=d[0]&0xff,cmapType=d[1]&0xff,imgType=d[2]&0xff;
        int cmapStart=le16(d,3),cmapLen=le16(d,5),cmapBits=d[7]&0xff;
        int w=le16(d,12),h=le16(d,14),bpp=d[16]&0xff,desc=d[17]&0xff;
        Pix p=new Pix(); p.format="TGA"; checkSize(p,w,h); p.w=w; p.h=h;
        boolean rle=imgType==9||imgType==10||imgType==11;
        int base=rle?imgType-8:imgType;
        if(base!=1&&base!=2&&base!=3)
            return pixErr("TGA","TGA 类型 "+imgType+" 暂不支持预览,已保存原文件");
        int pos=18+idLen;
        int[] palette=null;
        if(cmapType==1){ int bytes=(cmapBits+7)/8; palette=new int[cmapStart+cmapLen];
            for(int i=0;i<cmapLen;i++){ int o=pos+i*bytes;
                if(bytes>=3)palette[cmapStart+i]=0xff000000|((d[o+2]&0xff)<<16)
                    |((d[o+1]&0xff)<<8)|(d[o]&0xff);
                else if(bytes==2){ int v=le16(d,o);
                    palette[cmapStart+i]=0xff000000|(((v>>10)&31)*255/31<<16)
                        |(((v>>5)&31)*255/31<<8)|((v&31)*255/31); } }
            pos+=cmapLen*bytes; }
        int bytes=(bpp+7)/8;
        int[] px=new int[w*h]; int filled=0;
        while(filled<w*h){
            int count=1; boolean packetRle=false;
            if(rle){ int head=d[pos++]&0xff; count=(head&0x7f)+1; packetRle=(head&0x80)!=0; }
            int first=0;
            for(int k=0;k<count&&filled<w*h;k++){
                int argb;
                if(packetRle&&k>0)argb=first;
                else { int o=pos; pos+=bytes;
                    if(base==3){ int g=d[o]&0xff; argb=0xff000000|(g<<16)|(g<<8)|g; }
                    else if(base==1){ int idx=bytes==2?le16(d,o):d[o]&0xff;
                        argb=palette!=null&&idx<palette.length?palette[idx]:0xff000000; }
                    else if(bpp==32)argb=((d[o+3]&0xff)<<24)|((d[o+2]&0xff)<<16)
                        |((d[o+1]&0xff)<<8)|(d[o]&0xff);
                    else if(bpp==24)argb=0xff000000|((d[o+2]&0xff)<<16)
                        |((d[o+1]&0xff)<<8)|(d[o]&0xff);
                    else if(bpp==16||bpp==15){ int v=le16(d,o);
                        argb=0xff000000|(((v>>10)&31)*255/31<<16)
                            |(((v>>5)&31)*255/31<<8)|((v&31)*255/31); }
                    else if(bpp==8){ int g=d[o]&0xff; argb=0xff000000|(g<<16)|(g<<8)|g; }
                    else return pixErr("TGA","TGA "+bpp+" 位暂不支持预览,已保存原文件");
                    first=argb; }
                px[filled++]=argb; }
            if(pos>d.length&&filled<w*h)return pixErr("TGA","TGA 数据截断,已保存原文件"); }
        boolean topOrigin=(desc&0x20)!=0, rightOrigin=(desc&0x10)!=0;
        p.argb=new int[w*h];
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int sx=rightOrigin?w-1-x:x, sy=topOrigin?y:h-1-y;
            p.argb[y*w+x]=px[sy*w+sx]; }
        p.note="TGA "+(rle?"RLE 压缩":"未压缩")+" "+bpp+" 位";
        return p; }

    // ---------- PNM: PBM/PGM/PPM/PAM ----------
    public static Pix decodePnm(byte[] d)throws Exception{
        String head=new String(d,0,Math.min(d.length,4096),
            java.nio.charset.Charset.forName("ISO-8859-1"));
        Pix p=new Pix(); p.format="PNM";
        if(head.startsWith("P7")){ // PAM
            int end=head.indexOf("ENDHDR"); if(end<0)return pixErr("PAM","PAM 缺 ENDHDR,已保存原文件");
            Map<String,String> m=new HashMap<String,String>();
            for(String line:head.substring(0,end).split("\n")){ String[] kv=line.trim().split("\\s+",2);
                if(kv.length==2)m.put(kv[0],kv[1].trim()); }
            int w=Integer.parseInt(m.get("WIDTH")),h=Integer.parseInt(m.get("HEIGHT"));
            int depth=Integer.parseInt(m.get("DEPTH")),max=Integer.parseInt(m.get("MAXVAL"));
            checkSize(p,w,h); p.w=w; p.h=h; p.format="PAM"; p.argb=new int[w*h];
            int pos=end+6; while(pos<d.length&&(d[pos]=='\n'||d[pos]=='\r'))pos++;
            int bps=max>255?2:1;
            for(int i=0;i<w*h;i++){ int[] v=new int[4];
                for(int c=0;c<depth;c++){ int val=bps==2?((d[pos]&0xff)<<8)|(d[pos+1]&0xff):d[pos]&0xff;
                    pos+=bps; v[c]=max==255?val:val*255/Math.max(1,max); }
                if(depth>=3)p.argb[i]=((depth>=4?v[3]:255)<<24)|(v[0]<<16)|(v[1]<<8)|v[2];
                else p.argb[i]=((depth>=2?v[1]:255)<<24)|(v[0]<<16)|(v[0]<<8)|v[0]; }
            return p; }
        int type=d[1]-'0';
        // 解析头三个数(宽 高 [最大值]),跳注释
        int[] pos={2}; int[] nums=new int[3]; int need=type==1||type==4?2:3;
        for(int i=0;i<need;i++){ skipPnmSpace(d,pos);
            int v=0; while(pos[0]<d.length&&d[pos[0]]>='0'&&d[pos[0]]<='9')
                v=v*10+(d[pos[0]++]-'0'); nums[i]=v; }
        int w=nums[0],h=nums[1],max=need==3?nums[2]:1;
        checkSize(p,w,h); p.w=w; p.h=h; p.argb=new int[w*h];
        p.format=type==1||type==4?"PBM":type==2||type==5?"PGM":"PPM";
        if(type<=3){ // ASCII
            for(int i=0;i<w*h;i++){
                if(type==3){ int rr=nextPnmNum(d,pos)*255/max,gg=nextPnmNum(d,pos)*255/max,
                        bb=nextPnmNum(d,pos)*255/max;
                    p.argb[i]=0xff000000|(rr<<16)|(gg<<8)|bb; }
                else { int v=nextPnmNum(d,pos); int g=type==1?(v==0?255:0):v*255/max;
                    p.argb[i]=0xff000000|(g<<16)|(g<<8)|g; } }
            return p; }
        pos[0]++; // 头后单个空白
        if(type==4){ int rowBytes=(w+7)/8;
            for(int y=0;y<h;y++)for(int x=0;x<w;x++){
                int bit=(d[pos[0]+y*rowBytes+x/8]>>(7-x%8))&1;
                int g=bit==0?255:0; p.argb[y*w+x]=0xff000000|(g<<16)|(g<<8)|g; }
            return p; }
        int spp=type==6?3:1,bps=max>255?2:1;
        for(int i=0;i<w*h;i++){ int[] v=new int[3];
            for(int c=0;c<spp;c++){ int val=bps==2?((d[pos[0]]&0xff)<<8)|(d[pos[0]+1]&0xff):d[pos[0]]&0xff;
                pos[0]+=bps; v[c]=max==255?val:val*255/Math.max(1,max); }
            p.argb[i]=spp==3?0xff000000|(v[0]<<16)|(v[1]<<8)|v[2]
                :0xff000000|(v[0]<<16)|(v[0]<<8)|v[0]; }
        return p; }
    static void skipPnmSpace(byte[] d,int[] pos){
        while(pos[0]<d.length){ byte c=d[pos[0]];
            if(c=='#'){ while(pos[0]<d.length&&d[pos[0]]!='\n')pos[0]++; }
            else if(c==' '||c=='\t'||c=='\n'||c=='\r')pos[0]++;
            else break; } }
    static int nextPnmNum(byte[] d,int[] pos){ skipPnmSpace(d,pos); int v=0;
        while(pos[0]<d.length&&d[pos[0]]>='0'&&d[pos[0]]<='9')v=v*10+(d[pos[0]++]-'0');
        return v; }

    // ---------- PCX ----------
    public static Pix decodePcx(byte[] d)throws Exception{
        if(d.length<128||(d[0]&0xff)!=0x0a)return pixErr("PCX","PCX 文件头不对,已保存原文件");
        int bpp=d[3]&0xff,xmin=le16(d,4),ymin=le16(d,6),xmax=le16(d,8),ymax=le16(d,10);
        int planes=d[65]&0xff,bytesPerLine=le16(d,66);
        int w=xmax-xmin+1,h=ymax-ymin+1;
        Pix p=new Pix(); p.format="PCX"; checkSize(p,w,h); p.w=w; p.h=h;
        if(bpp!=1&&bpp!=8)return pixErr("PCX","PCX 每平面 "+bpp+" 位暂不支持,已保存原文件");
        int[] palette=new int[256];
        if(d.length>=769&&(d[d.length-769]&0xff)==0x0c){
            for(int i=0;i<256;i++){ int o=d.length-768+i*3;
                palette[i]=0xff000000|((d[o]&0xff)<<16)|((d[o+1]&0xff)<<8)|(d[o+2]&0xff); } }
        else for(int i=0;i<16;i++){ int o=16+i*3;
            palette[i]=0xff000000|((d[o]&0xff)<<16)|((d[o+1]&0xff)<<8)|(d[o+2]&0xff); }
        p.argb=new int[w*h]; int pos=128;
        byte[] line=new byte[planes*bytesPerLine];
        for(int y=0;y<h;y++){ int filled=0;
            while(filled<line.length&&pos<d.length){ int v=d[pos++]&0xff;
                if((v&0xc0)==0xc0){ int cnt=v&0x3f; int val=d[pos++]&0xff;
                    for(int k=0;k<cnt&&filled<line.length;k++)line[filled++]=(byte)val; }
                else line[filled++]=(byte)v; }
            for(int x=0;x<w;x++){
                if(planes>=3&&bpp==8){ int rr=line[x]&0xff,gg=line[bytesPerLine+x]&0xff,
                        bb=line[2*bytesPerLine+x]&0xff;
                    p.argb[y*w+x]=0xff000000|(rr<<16)|(gg<<8)|bb; }
                else if(bpp==8)p.argb[y*w+x]=palette[line[x]&0xff];
                else { int idx=0;
                    for(int pl=0;pl<planes;pl++){ int bit=(line[pl*bytesPerLine+x/8]>>(7-x%8))&1;
                        idx|=bit<<pl; }
                    p.argb[y*w+x]=palette[idx]; } } }
        return p; }

    // ---------- PSD:合成图层原始/RLE ----------
    public static Pix decodePsd(byte[] d)throws Exception{
        if(d.length<26)return pixErr("PSD","PSD 文件头不完整,已保存原文件");
        int channels=((d[12]&0xff)<<8)|(d[13]&0xff);
        int h=(int)(((long)(d[14]&0xff)<<24)|((d[15]&0xff)<<16)|((d[16]&0xff)<<8)|(d[17]&0xff));
        int w=(int)(((long)(d[18]&0xff)<<24)|((d[19]&0xff)<<16)|((d[20]&0xff)<<8)|(d[21]&0xff));
        int depth=((d[22]&0xff)<<8)|(d[23]&0xff);
        int mode=((d[24]&0xff)<<8)|(d[25]&0xff);
        Pix p=new Pix(); p.format="PSD"; checkSize(p,w,h); p.w=w; p.h=h;
        if(depth!=8&&depth!=16)return pixErr("PSD","PSD "+depth+" 位深度暂不支持预览,已保存原文件");
        if(mode!=3&&mode!=1&&mode!=4)
            return pixErr("PSD","PSD 颜色模式 "+mode+" 暂不支持预览(只支持 RGB/灰度/CMYK),已保存原文件");
        int pos=26;
        for(int s=0;s<3;s++){ if(pos+4>d.length)return pixErr("PSD","PSD 段表损坏,已保存原文件");
            long len=((long)(d[pos]&0xff)<<24)|((d[pos+1]&0xff)<<16)|((d[pos+2]&0xff)<<8)|(d[pos+3]&0xff);
            pos+=4+(int)len; }
        if(pos+2>d.length)return pixErr("PSD","PSD 缺合成图数据,已保存原文件");
        int comp=((d[pos]&0xff)<<8)|(d[pos+1]&0xff); pos+=2;
        int bps=depth/8;
        int[][] chan=new int[channels][w*h];
        if(comp==0){ for(int c=0;c<channels;c++)for(int i=0;i<w*h;i++){
                int v=bps==2?d[pos]&0xff:d[pos]&0xff; pos+=bps; chan[c][i]=v; } }
        else if(comp==1){ // PackBits:先每行每通道字节数表
            pos+=channels*h*2;
            for(int c=0;c<channels;c++)for(int y=0;y<h;y++){
                int filled=0;
                while(filled<w*bps&&pos<d.length){ int n=d[pos++];
                    if(n>=0&&n<=127){ int len=n+1;
                        for(int k=0;k<len&&filled<w*bps;k++){ int v=d[pos++]&0xff;
                            if(bps==1||filled%2==0)chan[c][y*w+filled/bps]=v; filled++; } }
                    else if(n>=-127&&n<=-1){ int len=1-n; int v=d[pos++]&0xff;
                        for(int k=0;k<len&&filled<w*bps;k++){
                            if(bps==1||filled%2==0)chan[c][y*w+filled/bps]=v; filled++; } } } } }
        else return pixErr("PSD","PSD 合成图压缩方式 "+comp+" 暂不支持预览,已保存原文件");
        p.argb=new int[w*h];
        for(int i=0;i<w*h;i++){
            if(mode==3&&channels>=3){ int a=channels>=4?chan[3][i]:255;
                p.argb[i]=(a<<24)|(chan[0][i]<<16)|(chan[1][i]<<8)|chan[2][i]; }
            else if(mode==4&&channels>=4){ int c=chan[0][i],m=chan[1][i],yy=chan[2][i],k=chan[3][i];
                // PSD CMYK 存的是反相值
                int rr=255-Math.min(255,(255-c)+(255-k)),gg=255-Math.min(255,(255-m)+(255-k)),
                    bb=255-Math.min(255,(255-yy)+(255-k));
                p.argb[i]=0xff000000|(rr<<16)|(gg<<8)|bb; }
            else { int g=chan[0][i]; int a=channels>=2?chan[1][i]:255;
                p.argb[i]=(a<<24)|(g<<16)|(g<<8)|g; } }
        p.note="PSD 合成图预览";
        return p; }

    // ---------- SVG 矢量渲染:常用形状/路径/文字/变换,渐变等不支持明示计数 ----------
    static String attr(String tag,String name){
        Matcher m=Pattern.compile("(?:^|\\s)"+Pattern.quote(name)+"\\s*=\\s*\"([^\"]*)\"").matcher(tag);
        if(m.find())return m.group(1);
        m=Pattern.compile("(?:^|\\s)"+Pattern.quote(name)+"\\s*=\\s*'([^']*)'").matcher(tag);
        return m.find()?m.group(1):null; }
    static float num(String s,float def){ if(s==null)return def;
        try{ return Float.parseFloat(s.trim().replaceAll("(px|pt|mm|cm|in|%)$","")); }
        catch(Exception e){ return def; } }
    static final Map<String,Integer> SVG_COLORS=new HashMap<String,Integer>();
    static{ String[][] c={{"black","000000"},{"white","ffffff"},{"red","ff0000"},{"green","008000"},
        {"lime","00ff00"},{"blue","0000ff"},{"yellow","ffff00"},{"cyan","00ffff"},{"aqua","00ffff"},
        {"magenta","ff00ff"},{"fuchsia","ff00ff"},{"gray","808080"},{"grey","808080"},
        {"silver","c0c0c0"},{"maroon","800000"},{"olive","808000"},{"purple","800080"},
        {"teal","008080"},{"navy","000080"},{"orange","ffa500"},{"pink","ffc0cb"},
        {"brown","a52a2a"},{"gold","ffd700"},{"lightblue","add8e6"},{"lightgreen","90ee90"},
        {"darkblue","00008b"},{"darkgreen","006400"},{"lightgray","d3d3d3"},{"lightgrey","d3d3d3"},
        {"transparent","00000000"}};
        for(String[] e:c)SVG_COLORS.put(e[0],(int)Long.parseLong(
            e[1].length()==8?e[1]:"ff"+e[1],16)); }
    static Integer svgColor(String s,int[] unsupported){
        if(s==null)return null; s=s.trim().toLowerCase(Locale.US);
        if(s.equals("none"))return 0;
        if(s.startsWith("url(")){ unsupported[0]++; return 0xff999999; }
        if(s.equals("currentcolor"))return 0xff000000;
        if(SVG_COLORS.containsKey(s))return SVG_COLORS.get(s);
        if(s.startsWith("#")){ String h=s.substring(1);
            try{ if(h.length()==3)return 0xff000000
                    |(Integer.parseInt(""+h.charAt(0)+h.charAt(0),16)<<16)
                    |(Integer.parseInt(""+h.charAt(1)+h.charAt(1),16)<<8)
                    |Integer.parseInt(""+h.charAt(2)+h.charAt(2),16);
                if(h.length()==6)return 0xff000000|Integer.parseInt(h,16);
                if(h.length()==8)return (int)Long.parseLong(h.substring(6,8)+h.substring(0,6),16);
            }catch(Exception e){} }
        Matcher m=Pattern.compile("rgba?\\(([^)]+)\\)").matcher(s);
        if(m.find()){ String[] p=m.group(1).split(",");
            try{ int rr=svgChan(p[0]),gg=svgChan(p[1]),bb=svgChan(p[2]);
                int a=p.length>3?(int)(Float.parseFloat(p[3].trim())*255):255;
                return (clamp255(a)<<24)|(rr<<16)|(gg<<8)|bb; }catch(Exception e){} }
        return null; }
    static int svgChan(String s){ s=s.trim();
        if(s.endsWith("%"))return clamp255(Math.round(Float.parseFloat(s.substring(0,s.length()-1))*255/100f));
        return clamp255(Math.round(Float.parseFloat(s))); }
    static Map<String,String> styleMap(String tag){
        Map<String,String> m=new HashMap<String,String>();
        String st=attr(tag,"style");
        if(st!=null)for(String kv:st.split(";")){ int i=kv.indexOf(':');
            if(i>0)m.put(kv.substring(0,i).trim(),kv.substring(i+1).trim()); }
        for(String k:new String[]{"fill","stroke","stroke-width","opacity","fill-opacity",
                "stroke-opacity","font-size","font-family","text-anchor","display","visibility"}){
            String v=attr(tag,k); if(v!=null&&!m.containsKey(k))m.put(k,v); }
        return m; }
    static Matrix svgTransform(String t){
        Matrix m=new Matrix(); if(t==null)return m;
        Matcher mm=Pattern.compile("(translate|scale|rotate|matrix|skewX|skewY)\\s*\\(([^)]*)\\)").matcher(t);
        while(mm.find()){ String fn=mm.group(1);
            String[] ps=mm.group(2).trim().split("[,\\s]+");
            float[] v=new float[ps.length];
            for(int i=0;i<ps.length;i++)v[i]=num(ps[i],0);
            Matrix one=new Matrix();
            if(fn.equals("translate"))one.setTranslate(v[0],v.length>1?v[1]:0);
            else if(fn.equals("scale"))one.setScale(v[0],v.length>1?v[1]:v[0]);
            else if(fn.equals("rotate")){ if(v.length>=3)one.setRotate(v[0],v[1],v[2]);
                else one.setRotate(v[0]); }
            else if(fn.equals("matrix")&&v.length>=6)
                one.setValues(new float[]{v[0],v[2],v[4],v[1],v[3],v[5],0,0,1});
            else if(fn.equals("skewX"))one.setSkew((float)Math.tan(Math.toRadians(v[0])),0);
            else if(fn.equals("skewY"))one.setSkew(0,(float)Math.tan(Math.toRadians(v[0])));
            m.preConcat(one); }
        return m; }
    static final class SvgState{
        Matrix m=new Matrix(); Map<String,String> style=new HashMap<String,String>();
        SvgState copy(){ SvgState s=new SvgState(); s.m=new Matrix(m);
            s.style=new HashMap<String,String>(style); return s; } }
    public static Result decodeSvg(byte[] data,int maxDim,Result r){
        String xml=new String(data,java.nio.charset.Charset.forName("UTF-8"));
        xml=xml.replaceAll("(?s)<!--.*?-->","");
        Matcher rootM=Pattern.compile("<svg\\b([^>]*)>").matcher(xml);
        if(!rootM.find()){ r.error="SVG 缺 <svg> 根元素,已保存原文件,可按代码查看源码"; return r; }
        String root=rootM.group(1);
        float vbX=0,vbY=0,vbW=0,vbH=0;
        String vb=attr(root,"viewBox");
        if(vb!=null){ String[] p=vb.trim().split("[,\\s]+");
            if(p.length>=4){ vbX=num(p[0],0); vbY=num(p[1],0); vbW=num(p[2],0); vbH=num(p[3],0); } }
        float aw=num(attr(root,"width"),0),ah=num(attr(root,"height"),0);
        if(vbW<=0){ vbW=aw>0?aw:300; vbH=ah>0?ah:150; }
        if(aw<=0)aw=vbW; if(ah<=0)ah=vbH;
        float scale=Math.min(maxDim/Math.max(aw,1),maxDim/Math.max(ah,1));
        if(scale>4)scale=4;
        int outW=Math.max(16,Math.round(aw*scale)),outH=Math.max(16,Math.round(ah*scale));
        r.w=Math.round(aw); r.h=Math.round(ah);
        Bitmap bmp=Bitmap.createBitmap(outW,outH,Bitmap.Config.ARGB_8888);
        Canvas cv=new Canvas(bmp);
        // viewBox -> 输出:meet 居中
        float s=Math.min(outW/vbW,outH/vbH);
        Matrix base=new Matrix();
        base.setTranslate((outW-vbW*s)/2-vbX*s,(outH-vbH*s)/2-vbY*s);
        base.preScale(s,s);
        int[] unsupported={0};
        Deque<SvgState> stack=new ArrayDeque<SvgState>();
        SvgState cur=new SvgState(); cur.m=new Matrix(base);
        cur.style.put("fill","#000000"); cur.style.put("stroke","none");
        cur.style.put("stroke-width","1"); cur.style.put("font-size","16");
        Matcher em=Pattern.compile("<(/?)([a-zA-Z][\\w:-]*)((?:[^>\"']|\"[^\"]*\"|'[^']*')*?)(/?)>").matcher(xml);
        boolean inDefs=false; int defsDepth=0;
        while(em.find()){
            boolean closing=em.group(1).equals("/"),selfClose=em.group(4).equals("/");
            String name=em.group(2).toLowerCase(Locale.US),attrs=em.group(3);
            if(name.equals("defs")||name.equals("lineargradient")||name.equals("radialgradient")
                    ||name.equals("pattern")||name.equals("clippath")||name.equals("mask")
                    ||name.equals("filter")||name.equals("symbol")||name.equals("marker")){
                if(closing){ if(defsDepth>0)defsDepth--; if(defsDepth==0)inDefs=false; }
                else if(!selfClose){ inDefs=true; defsDepth++; unsupported[0]++; }
                continue; }
            if(inDefs)continue;
            if(name.equals("svg"))continue;
            if(closing){ if(name.equals("g")&&!stack.isEmpty())cur=stack.pop(); continue; }
            SvgState st=cur.copy();
            st.style.putAll(styleMap(attrs));
            String tr=attr(attrs,"transform");
            if(tr!=null)st.m.preConcat(svgTransform(tr));
            if(name.equals("g")){ if(!selfClose){ stack.push(cur); cur=st; } continue; }
            if("none".equals(st.style.get("display"))||"hidden".equals(st.style.get("visibility")))
                continue;
            Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG),stroke=new Paint(Paint.ANTI_ALIAS_FLAG);
            float opacity=num(st.style.get("opacity"),1);
            Integer fc=svgColor(st.style.get("fill"),unsupported);
            if(fc!=null){ fill.setColor(fc); fill.setStyle(Paint.Style.FILL);
                fill.setAlpha(clamp255(Math.round(Color.alpha(fc)*opacity
                    *num(st.style.get("fill-opacity"),1)))); }
            Integer sc=svgColor(st.style.get("stroke"),unsupported);
            if(sc!=null&&sc!=0){ stroke.setColor(sc); stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeWidth(Math.max(0.1f,num(st.style.get("stroke-width"),1)));
                stroke.setAlpha(clamp255(Math.round(Color.alpha(sc)*opacity
                    *num(st.style.get("stroke-opacity"),1))));
                stroke.setStrokeCap(Paint.Cap.ROUND); stroke.setStrokeJoin(Paint.Join.ROUND); }
            boolean doFill=fc!=null&&fc!=0,doStroke=sc!=null&&sc!=0;
            cv.save(); cv.setMatrix(st.m);
            try{
            if(name.equals("rect")){ float x=num(attr(attrs,"x"),0),y=num(attr(attrs,"y"),0),
                    w=num(attr(attrs,"width"),0),h=num(attr(attrs,"height"),0),
                    rx=num(attr(attrs,"rx"),num(attr(attrs,"ry"),0));
                RectF rf=new RectF(x,y,x+w,y+h);
                if(doFill)cv.drawRoundRect(rf,rx,rx,fill);
                if(doStroke)cv.drawRoundRect(rf,rx,rx,stroke); }
            else if(name.equals("circle")){ float cx=num(attr(attrs,"cx"),0),cy=num(attr(attrs,"cy"),0),
                    rr=num(attr(attrs,"r"),0);
                if(doFill)cv.drawCircle(cx,cy,rr,fill);
                if(doStroke)cv.drawCircle(cx,cy,rr,stroke); }
            else if(name.equals("ellipse")){ float cx=num(attr(attrs,"cx"),0),cy=num(attr(attrs,"cy"),0),
                    rx=num(attr(attrs,"rx"),0),ry=num(attr(attrs,"ry"),0);
                RectF rf=new RectF(cx-rx,cy-ry,cx+rx,cy+ry);
                if(doFill)cv.drawOval(rf,fill); if(doStroke)cv.drawOval(rf,stroke); }
            else if(name.equals("line")){ if(doStroke)cv.drawLine(
                    num(attr(attrs,"x1"),0),num(attr(attrs,"y1"),0),
                    num(attr(attrs,"x2"),0),num(attr(attrs,"y2"),0),stroke); }
            else if(name.equals("polyline")||name.equals("polygon")){
                Path path=svgPoints(attr(attrs,"points"),name.equals("polygon"));
                if(path!=null){ if(doFill&&name.equals("polygon"))cv.drawPath(path,fill);
                    if(doStroke)cv.drawPath(path,stroke); } }
            else if(name.equals("path")){ Path path=svgPath(attr(attrs,"d"));
                if(path!=null){ if(doFill)cv.drawPath(path,fill);
                    if(doStroke)cv.drawPath(path,stroke); } }
            else if(name.equals("text")){
                int end=xml.indexOf("</text>",em.end());
                String text=end>em.end()?xml.substring(em.end(),end):"";
                text=text.replaceAll("<[^>]+>","").replace("&lt;","<").replace("&gt;",">")
                    .replace("&amp;","&").replace("&quot;","\"").trim();
                if(text.length()>0&&doFill){ fill.setTextSize(num(st.style.get("font-size"),16));
                    String anchor=st.style.get("text-anchor");
                    fill.setTextAlign("middle".equals(anchor)?Paint.Align.CENTER
                        :"end".equals(anchor)?Paint.Align.RIGHT:Paint.Align.LEFT);
                    cv.drawText(text,num(attr(attrs,"x"),0),num(attr(attrs,"y"),0),fill); } }
            else if(name.equals("image")){
                String href=attr(attrs,"href");
                if(href==null)href=attr(attrs,"xlink:href");
                if(href!=null&&href.startsWith("data:")&&href.contains("base64,")){
                    try{ byte[] raw=android.util.Base64.decode(
                            href.substring(href.indexOf("base64,")+7),android.util.Base64.DEFAULT);
                        Bitmap ib=BitmapFactory.decodeByteArray(raw,0,raw.length);
                        if(ib!=null){ float x=num(attr(attrs,"x"),0),y=num(attr(attrs,"y"),0),
                                w=num(attr(attrs,"width"),ib.getWidth()),h=num(attr(attrs,"height"),ib.getHeight());
                            cv.drawBitmap(ib,null,new RectF(x,y,x+w,y+h),fill); }
                    }catch(Throwable e){ unsupported[0]++; } }
                else unsupported[0]++; }
            else if(name.equals("use")||name.equals("foreignobject"))unsupported[0]++;
            }finally{ cv.restore(); }
        }
        r.bmp=bmp;
        r.note="SVG 矢量渲染 "+outW+"×"+outH
            +(unsupported[0]>0?" · "+unsupported[0]+" 处渐变/引用等高级特性未渲染(明示,不假装完整)":"");
        return r; }
    static Path svgPoints(String pts,boolean close){
        if(pts==null)return null;
        String[] p=pts.trim().split("[,\\s]+"); if(p.length<4)return null;
        Path path=new Path();
        for(int i=0;i+1<p.length;i+=2){ float x=num(p[i],0),y=num(p[i+1],0);
            if(i==0)path.moveTo(x,y); else path.lineTo(x,y); }
        if(close)path.close(); return path; }
    static Path svgPath(String d){
        if(d==null)return null;
        Path path=new Path();
        Matcher m=Pattern.compile("([MmLlHhVvCcSsQqTtAaZz])|(-?\\d*\\.?\\d+(?:[eE][-+]?\\d+)?)").matcher(d);
        List<Object> tok=new ArrayList<Object>();
        while(m.find()){ if(m.group(1)!=null)tok.add(m.group(1));
            else tok.add(Float.parseFloat(m.group(2))); }
        int i=0; char cmd=0; float cx=0,cy=0,sx=0,sy=0,pcx=0,pcy=0; boolean hasPrevC=false,hasPrevQ=false;
        while(i<tok.size()){
            if(tok.get(i) instanceof String){ cmd=((String)tok.get(i)).charAt(0); i++;
                if(cmd=='Z'||cmd=='z'){ path.close(); cx=sx; cy=sy; cmd=0; continue; } }
            if(cmd==0)break;
            boolean rel=Character.isLowerCase(cmd); char C=Character.toUpperCase(cmd);
            float[] a=new float[7]; int need=C=='M'||C=='L'||C=='T'?2:C=='H'||C=='V'?1
                :C=='C'?6:C=='S'||C=='Q'?4:C=='A'?7:0;
            if(need==0||i+need>tok.size())break;
            for(int k=0;k<need;k++){ Object o=tok.get(i++);
                a[k]=o instanceof Float?(Float)o:0; }
            float ox=rel?cx:0,oy=rel?cy:0;
            if(C=='M'){ cx=a[0]+ox; cy=a[1]+oy; sx=cx; sy=cy; path.moveTo(cx,cy);
                cmd=rel?'l':'L'; hasPrevC=hasPrevQ=false; }
            else if(C=='L'){ cx=a[0]+ox; cy=a[1]+oy; path.lineTo(cx,cy); hasPrevC=hasPrevQ=false; }
            else if(C=='H'){ cx=a[0]+ox; path.lineTo(cx,cy); hasPrevC=hasPrevQ=false; }
            else if(C=='V'){ cy=a[0]+oy; path.lineTo(cx,cy); hasPrevC=hasPrevQ=false; }
            else if(C=='C'){ float x1=a[0]+ox,y1=a[1]+oy,x2=a[2]+ox,y2=a[3]+oy;
                cx=a[4]+ox; cy=a[5]+oy; path.cubicTo(x1,y1,x2,y2,cx,cy);
                pcx=x2; pcy=y2; hasPrevC=true; hasPrevQ=false; }
            else if(C=='S'){ float x1=hasPrevC?2*cx-pcx:cx,y1=hasPrevC?2*cy-pcy:cy;
                float x2=a[0]+ox,y2=a[1]+oy; cx=a[2]+ox; cy=a[3]+oy;
                path.cubicTo(x1,y1,x2,y2,cx,cy); pcx=x2; pcy=y2; hasPrevC=true; hasPrevQ=false; }
            else if(C=='Q'){ float x1=a[0]+ox,y1=a[1]+oy; cx=a[2]+ox; cy=a[3]+oy;
                path.quadTo(x1,y1,cx,cy); pcx=x1; pcy=y1; hasPrevQ=true; hasPrevC=false; }
            else if(C=='T'){ float x1=hasPrevQ?2*cx-pcx:cx,y1=hasPrevQ?2*cy-pcy:cy;
                cx=a[0]+ox; cy=a[1]+oy; path.quadTo(x1,y1,cx,cy);
                pcx=x1; pcy=y1; hasPrevQ=true; hasPrevC=false; }
            else if(C=='A'){ float rx=Math.abs(a[0]),ry=Math.abs(a[1]);
                boolean large=a[3]!=0,sweep=a[4]!=0;
                float ex=a[5]+ox,ey=a[6]+oy;
                svgArc(path,cx,cy,rx,ry,a[2],large,sweep,ex,ey);
                cx=ex; cy=ey; hasPrevC=hasPrevQ=false; }
        }
        return path; }
    static void svgArc(Path path,float x1,float y1,float rx,float ry,float angle,
            boolean large,boolean sweep,float x2,float y2){
        if(rx==0||ry==0){ path.lineTo(x2,y2); return; }
        double phi=Math.toRadians(angle%360),cos=Math.cos(phi),sin=Math.sin(phi);
        double dx=(x1-x2)/2,dy=(y1-y2)/2;
        double x1p=cos*dx+sin*dy,y1p=-sin*dx+cos*dy;
        double lam=x1p*x1p/(rx*rx)+y1p*y1p/(ry*ry);
        if(lam>1){ double s=Math.sqrt(lam); rx*=s; ry*=s; }
        double num=rx*rx*ry*ry-rx*rx*y1p*y1p-ry*ry*x1p*x1p;
        double den=rx*rx*y1p*y1p+ry*ry*x1p*x1p;
        double co=Math.sqrt(Math.max(0,num/Math.max(den,1e-9)));
        if(large==sweep)co=-co;
        double cxp=co*rx*y1p/ry,cyp=-co*ry*x1p/rx;
        double cx=cos*cxp-sin*cyp+(x1+x2)/2,cy=sin*cxp+cos*cyp+(y1+y2)/2;
        double th1=Math.atan2((y1p-cyp)/ry,(x1p-cxp)/rx);
        double dth=Math.atan2((-y1p-cyp)/ry,(-x1p-cxp)/rx)-th1;
        while(dth<0)dth+=2*Math.PI; if(!sweep)dth-=2*Math.PI;
        int segs=Math.max(4,(int)Math.ceil(Math.abs(dth)/(Math.PI/12)));
        for(int i=1;i<=segs;i++){ double t=th1+dth*i/segs;
            double ex=rx*Math.cos(t),ey=ry*Math.sin(t);
            path.lineTo((float)(cx+cos*ex-sin*ey),(float)(cy+sin*ex+cos*ey)); } }

    // ---------- EMF 矢量渲染:常用记录(线/矩形/椭圆/多边形/文字/笔刷) ----------
    public static Result decodeEmf(byte[] d,int maxDim,Result r){
        if(d.length<88||le32(d,0)!=1){ r.error="EMF 文件头不对,已保存原文件"; return r; }
        int bl=le32(d,8),bt=le32(d,12),br=le32(d,16),bb=le32(d,20);
        int fw=Math.max(1,br-bl),fh=Math.max(1,bb-bt);
        float scale=Math.min((float)maxDim/fw,(float)maxDim/fh);
        if(scale>4)scale=4;
        int outW=Math.max(16,Math.round(fw*scale)),outH=Math.max(16,Math.round(fh*scale));
        r.w=fw; r.h=fh;
        Bitmap bmp=Bitmap.createBitmap(outW,outH,Bitmap.Config.ARGB_8888);
        Canvas cv=new Canvas(bmp); cv.drawColor(Color.WHITE);
        cv.translate(-bl*scale,-bt*scale); cv.scale(scale,scale);
        Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG); pen.setStyle(Paint.Style.STROKE);
        pen.setColor(Color.BLACK); pen.setStrokeWidth(1);
        Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG); brush.setStyle(Paint.Style.FILL);
        brush.setColor(Color.WHITE);
        Paint textP=new Paint(Paint.ANTI_ALIAS_FLAG); textP.setColor(Color.BLACK);
        textP.setTextSize(12);
        Map<Integer,Paint> objects=new HashMap<Integer,Paint>();
        Map<Integer,Boolean> objIsPen=new HashMap<Integer,Boolean>();
        float curX=0,curY=0; int unsupported=0,drawn=0;
        int pos=0;
        while(pos+8<=d.length){
            int type=le32(d,pos),size=le32(d,pos+4);
            if(size<8||pos+size>d.length+8)break;
            int o=pos+8;
            try{
            switch(type){
                case 14: break; // EOF
                case 54: curX=le32(d,o); curY=le32(d,o+4); break; // MOVETOEX
                case 55: { float x=le32(d,o),y=le32(d,o+4);
                    cv.drawLine(curX,curY,x,y,pen); curX=x; curY=y; drawn++; break; }
                case 43: { RectF rf=new RectF(le32(d,o),le32(d,o+4),le32(d,o+8),le32(d,o+12));
                    cv.drawRect(rf,brush); cv.drawRect(rf,pen); drawn++; break; }
                case 42: { RectF rf=new RectF(le32(d,o),le32(d,o+4),le32(d,o+8),le32(d,o+12));
                    cv.drawOval(rf,brush); cv.drawOval(rf,pen); drawn++; break; }
                case 3: case 4: case 6: case 7: { // POLYGON/POLYLINE(+16位版)
                    boolean is16=type>=6;
                    int n=le32(d,o+16); int po=o+20; Path path=new Path();
                    for(int i=0;i<n;i++){ float x,y;
                        if(is16){ x=(short)le16(d,po+i*4); y=(short)le16(d,po+i*4+2); }
                        else { x=le32(d,po+i*8); y=le32(d,po+i*8+4); }
                        if(i==0)path.moveTo(x,y); else path.lineTo(x,y); }
                    if(type==3||type==6){ path.close(); cv.drawPath(path,brush); }
                    cv.drawPath(path,pen); drawn++; break; }
                case 38: { // CREATEPEN: style,width,color(BGR)
                    int handle=le32(d,o); Paint p=new Paint(pen);
                    p.setStrokeWidth(Math.max(1,le32(d,o+8)));
                    p.setColor(emfColor(d,o+16));
                    objects.put(handle,p); objIsPen.put(handle,true); break; }
                case 39: { // CREATEBRUSHINDIRECT
                    int handle=le32(d,o); Paint p=new Paint(brush);
                    int style=le32(d,o+4);
                    p.setColor(style==1?0:emfColor(d,o+8));
                    objects.put(handle,p); objIsPen.put(handle,false); break; }
                case 37: { int handle=le32(d,o); // SELECTOBJECT
                    Paint p=objects.get(handle);
                    if(p!=null){ if(Boolean.TRUE.equals(objIsPen.get(handle)))pen=new Paint(p);
                        else brush=new Paint(p); }
                    else if(handle<0){ /* 库存对象:黑笔/白刷等近似 */
                        if(handle==-7||handle==-8)brush.setColor(Color.WHITE);
                        if(handle==-6)brush.setColor(Color.BLACK); }
                    break; }
                case 40: objects.remove(le32(d,o)); break; // DELETEOBJECT
                case 24: textP.setColor(emfColor(d,o)); break; // SETTEXTCOLOR
                case 83: case 84: { // EXTTEXTOUTW/A
                    float x=le32(d,o+24),y=le32(d,o+28);
                    int chars=le32(d,o+32),offStr=le32(d,o+36);
                    String text="";
                    if(type==83){ StringBuilder sb=new StringBuilder();
                        for(int i=0;i<chars;i++){ int p=pos+offStr+i*2;
                            if(p+1<d.length)sb.append((char)le16(d,p)); }
                        text=sb.toString(); }
                    else text=new String(d,pos+offStr,Math.min(chars,d.length-pos-offStr),
                            java.nio.charset.Charset.forName("GBK"));
                    if(text.length()>0){ cv.drawText(text,x,y,textP); drawn++; }
                    break; }
                case 1: case 9: case 10: case 11: case 12: case 17: case 18:
                case 20: case 21: case 22: case 23: case 25: case 27: case 28:
                case 29: case 30: case 31: case 32: case 33: case 34: case 35:
                case 36: case 41: case 44: case 45: case 46: case 47: case 48:
                case 49: case 50: case 51: case 52: case 53: case 56: case 57:
                case 58: case 59: case 60: case 61: case 62: case 63: case 64:
                case 65: case 66: case 67: case 68: case 69: case 70: case 71:
                case 72: case 73: case 74: case 75: case 76: case 77: case 78:
                case 79: case 80: case 81: case 82: case 85: case 86: case 87:
                case 88: case 89: case 90: case 91: case 92: case 93: case 94:
                case 95: case 96: case 97: case 98: case 99: case 100: case 101:
                case 102: case 103: case 104: case 105: case 106: case 107:
                case 108: case 109: case 110: case 111: case 112: case 113:
                case 114: case 115: case 116: case 117: case 118: case 119:
                case 120: case 121: case 122:
                    if(type!=1)unsupported++; break;
                default: unsupported++; break;
            } }catch(Throwable e){ unsupported++; }
            if(type==14)break;
            pos+=size; }
        r.bmp=bmp;
        r.note="EMF 矢量渲染,已画 "+drawn+" 个图形"
            +(unsupported>0?" · "+unsupported+" 条高级记录未渲染(明示)":"");
        if(drawn==0)r.error="EMF 里没有本机能画的图形记录,已保存原文件,不假装预览";
        return r; }
    static int emfColor(byte[] d,int o){ // COLORREF 0x00BBGGRR
        return 0xff000000|((d[o]&0xff)<<16)|((d[o+1]&0xff)<<8)|(d[o+2]&0xff); }
}
