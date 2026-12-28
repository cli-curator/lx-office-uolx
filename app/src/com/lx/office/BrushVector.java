package com.lx.office;
import java.io.*;
import java.util.*;
import java.util.zip.*;
/** LX5.3 家族统一画笔矢量路径载荷(.uolx/.uolm/.uolt 同为格式1.7向2.0迭代,.uols不动):新笔画存平滑后点列+颜色+粗细,
 *  不再存透明PNG位图。坐标相对笔画盒左上角,单位1/100mm,盒子移动路径跟随。
 *  编码:魔数LXV1 + 颜色ARGB(4B) + 粗细1/100mm(varint) + 盒宽高(varint x2)
 *       + 点数(varint) + 首点(varint x2) + 后续增量zigzag varint。
 *  纯Java无Android依赖,可桌面实测;导出PDF/DOCX/OFD时才栅格化PNG,PDF套结构不动。
 *  旧PNG笔画(media/brush-*.png)原路可读,不转换不丢弃。 */
final class BrushVector {
    private BrushVector(){}
    static final byte[] MAGIC={'L','X','V','1'};
    static final class Stroke{
        int color; int widthUnits; int boxW; int boxH;
        final List<float[]> pts=new ArrayList<float[]>(); }
    static boolean isVec(byte[] d){
        return d!=null&&d.length>10&&d[0]=='L'&&d[1]=='X'&&d[2]=='V'&&d[3]=='1'; }
    static boolean isVecRef(String ref){
        return ref!=null&&ref.toLowerCase(Locale.US).contains("brush-")
            &&ref.toLowerCase(Locale.US).endsWith(".lxvec"); }
    private static void wVar(ByteArrayOutputStream o,long v){
        while((v&~0x7fL)!=0){ o.write((int)((v&0x7f)|0x80)); v>>>=7; }
        o.write((int)v); }
    private static void wZig(ByteArrayOutputStream o,int v){
        wVar(o,((long)v<<1)^(v>>31)); }
    static byte[] encode(List<float[]> relPts,int color,float widthUnits,int boxW,int boxH){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        try{
            o.write(MAGIC);
            o.write(color>>24); o.write(color>>16); o.write(color>>8); o.write(color);
            wVar(o,Math.max(1,Math.round(widthUnits)));
            wVar(o,Math.max(1,boxW)); wVar(o,Math.max(1,boxH));
            wVar(o,relPts.size());
            int px=0,py=0;
            for(int i=0;i<relPts.size();i++){
                int x=Math.round(relPts.get(i)[0]),y=Math.round(relPts.get(i)[1]);
                if(i==0){ wVar(o,Math.max(0,x)); wVar(o,Math.max(0,y)); }
                else{ wZig(o,x-px); wZig(o,y-py); }
                px=x; py=y; }
        }catch(IOException e){ throw new RuntimeException(e); }
        return o.toByteArray(); }
    private static final class Rd{
        final byte[] d; int p; Rd(byte[] d,int p){this.d=d;this.p=p;}
        long var(){ long v=0; int s=0;
            while(p<d.length){ int b=d[p++]&0xff; v|=(long)(b&0x7f)<<s;
                if((b&0x80)==0)break; s+=7; if(s>63)break; } return v; }
        int zig(){ long v=var(); return (int)((v>>>1)^-(v&1)); } }
    static Stroke decode(byte[] d){
        if(!isVec(d))return null;
        try{
            Stroke s=new Stroke();
            s.color=((d[4]&0xff)<<24)|((d[5]&0xff)<<16)|((d[6]&0xff)<<8)|(d[7]&0xff);
            Rd r=new Rd(d,8);
            s.widthUnits=(int)r.var(); s.boxW=(int)r.var(); s.boxH=(int)r.var();
            int n=(int)r.var(); if(n<0||n>200000)return null;
            int x=0,y=0;
            for(int i=0;i<n;i++){
                if(i==0){ x=(int)r.var(); y=(int)r.var(); }
                else{ x+=r.zig(); y+=r.zig(); }
                s.pts.add(new float[]{x,y}); }
            return s.pts.isEmpty()?null:s;
        }catch(Throwable e){ return null; } }
    /** 栅格化为透明PNG(导出用):与旧落笔同口径 scale=min(2,1800/max边),
     *  中点二次贝塞尔+圆头圆角,抗锯齿4x超采样后降采样。 */
    static byte[] rasterPng(byte[] d){
        Stroke s=decode(d); if(s==null)return null;
        float scale=Math.min(2f,1800f/Math.max(s.boxW,s.boxH));
        int w=Math.max(2,Math.round(s.boxW*scale)),h=Math.max(2,Math.round(s.boxH*scale));
        return rasterPng(s,w,h); }
    static byte[] rasterPng(Stroke s,int w,int h){
        final int SS=4;
        int W=w*SS,H=h*SS;
        float sx=(float)W/Math.max(1,s.boxW),sy=(float)H/Math.max(1,s.boxH);
        float rad=Math.max(0.6f,s.widthUnits*sx/2f);
        int[] px=new int[W*H];
        // 沿贝塞尔曲线密采样盖圆盘(纯Java,无Android Canvas)
        List<float[]> curve=curvePoints(s.pts);
        if(curve.size()==1){
            stamp(px,W,H,curve.get(0)[0]*sx,curve.get(0)[1]*sy,rad,s.color);
        }else{
            float step=Math.max(1f,rad*0.4f);
            for(int i=1;i<curve.size();i++){
                float x0=curve.get(i-1)[0]*sx,y0=curve.get(i-1)[1]*sy;
                float x1=curve.get(i)[0]*sx,y1=curve.get(i)[1]*sy;
                float dist=(float)Math.hypot(x1-x0,y1-y0);
                int steps=Math.max(1,(int)Math.ceil(dist/step));
                for(int k=0;k<=steps;k++){
                    float t=(float)k/steps;
                    stamp(px,W,H,x0+(x1-x0)*t,y0+(y1-y0)*t,rad,s.color); } } }
        // 降采样 SSxSS 平均(预乘alpha平均防边缘发灰)
        byte[] rgba=new byte[w*h*4];
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            long a=0,r=0,g=0,b=0;
            for(int dy=0;dy<SS;dy++)for(int dx=0;dx<SS;dx++){
                int c=px[(y*SS+dy)*W+x*SS+dx]; int al=(c>>>24)&0xff;
                a+=al; r+=((c>>16)&0xff)*al; g+=((c>>8)&0xff)*al; b+=(c&0xff)*al; }
            int o=(y*w+x)*4;
            rgba[o+3]=(byte)(a/(SS*SS));
            if(a>0){ rgba[o]=(byte)(r/a); rgba[o+1]=(byte)(g/a); rgba[o+2]=(byte)(b/a); } }
        return pngEncode(rgba,w,h); }
    private static void stamp(int[] px,int W,int H,float cx,float cy,float rad,int color){
        int x0=Math.max(0,(int)Math.floor(cx-rad)),x1=Math.min(W-1,(int)Math.ceil(cx+rad));
        int y0=Math.max(0,(int)Math.floor(cy-rad)),y1=Math.min(H-1,(int)Math.ceil(cy+rad));
        for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++){
            float dx=x+0.5f-cx,dy=y+0.5f-cy;
            if(dx*dx+dy*dy<=rad*rad)px[y*W+x]=color; } }
    /** 中点二次贝塞尔采样(与编辑器 smoothBrushPath 同口径)。 */
    static List<float[]> curvePoints(List<float[]> pts){
        List<float[]> out=new ArrayList<float[]>();
        if(pts.size()<=2){ out.addAll(pts); return out; }
        out.add(pts.get(0));
        float[] prev=pts.get(0);
        for(int i=1;i<pts.size()-1;i++){
            float[] c=pts.get(i),nx=pts.get(i+1);
            float ex=(c[0]+nx[0])/2f,ey=(c[1]+nx[1])/2f;
            int steps=8;
            for(int k=1;k<=steps;k++){ float t=(float)k/steps,u=1-t;
                out.add(new float[]{u*u*prev[0]+2*u*t*c[0]+t*t*ex,
                                    u*u*prev[1]+2*u*t*c[1]+t*t*ey}); }
            prev=new float[]{ex,ey}; }
        out.add(pts.get(pts.size()-1));
        return out; }
    /** 最小PNG编码(RGBA8,filter none,Deflater)。 */
    static byte[] pngEncode(byte[] rgba,int w,int h){
        try{
            ByteArrayOutputStream raw=new ByteArrayOutputStream();
            for(int y=0;y<h;y++){ raw.write(0); raw.write(rgba,y*w*4,w*4); }
            Deflater def=new Deflater(9);
            def.setInput(raw.toByteArray()); def.finish();
            byte[] buf=new byte[raw.size()+1024];
            int n=def.deflate(buf); def.end();
            ByteArrayOutputStream o=new ByteArrayOutputStream();
            o.write(new byte[]{(byte)137,80,78,71,13,10,26,10});
            ByteArrayOutputStream ih=new ByteArrayOutputStream();
            w32(ih,w); w32(ih,h); ih.write(8); ih.write(6); ih.write(0); ih.write(0); ih.write(0);
            chunk(o,"IHDR",ih.toByteArray());
            chunk(o,"IDAT",Arrays.copyOf(buf,n));
            chunk(o,"IEND",new byte[0]);
            return o.toByteArray();
        }catch(IOException e){ throw new RuntimeException(e); } }
    private static void w32(ByteArrayOutputStream o,int v){
        o.write(v>>24); o.write(v>>16); o.write(v>>8); o.write(v); }
    private static void chunk(ByteArrayOutputStream o,String type,byte[] data) throws IOException{
        w32(o,data.length);
        byte[] t=type.getBytes("US-ASCII");
        o.write(t); o.write(data);
        CRC32 crc=new CRC32(); crc.update(t); crc.update(data);
        w32(o,(int)crc.getValue()); }
}
