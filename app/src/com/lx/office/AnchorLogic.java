package com.lx.office;
import java.util.*;
/** LX 1.6 锚点图层内核(思维图 Fixed-Anchor Layered Canvas):
 *  固定坐标锚点 + 独立图层叠加,零排斥纯重叠,Z 轴只管遮挡,绝不推挤,
 *  不用排版引擎不用流式逻辑;文字块内局部断行自洽,绝不向外推挤。
 *  速度感知两段式磁吸:粗调甩位 1:1 屏蔽参考线,精调微操降速阻尼
 *  + 四维磁吸辅助线(纸张安全区/边缘/等间距/文字基线),5px 阈值捕获
 *  写回精准锚点。画家算法自底向上合成同一绝对坐标树。 */
public final class AnchorLogic {
  public static final String DESC="锚点图层内核 固定坐标零排斥不用排版不用流式 文字自动对齐辅助线 四维磁吸 安全区/边缘/等间距/基线 两段式粗调精调 单画笔 调色板 批量脚本 画家算法";
  public static final int MARGIN=1500; // 纸张安全区(1/100mm)
  public static float snap(float v,float[] guides,float threshold){
    float best=v,bd=threshold;
    for(float g:guides){ float d=Math.abs(v-g); if(d<=bd){bd=d;best=g;} }
    return best;
  }
  /** 两段式:速度快粗调 1:1 无阻尼,速度慢精调阻尼 0.35 消抖。 */
  public static float twoStageDelta(float delta,float velocityPxPerSec){
    return velocityPxPerSec>600f ? delta : delta*0.35f;
  }
  public static boolean isFine(float velocityPxPerSec){ return velocityPxPerSec<=600f; }
  /** 四维辅助线快照:安全区/页中线 + 静止图层边缘中线基线 + 等间距候选。
   *  others 每项 {x,y,w,h};返回 {xGuides,yGuides}。 */
  public static int[][] guides(int pageW,int pageH,int[][] others,int bw,int bh){
    List<Integer> gx=new ArrayList<Integer>(), gy=new ArrayList<Integer>();
    gx.add(MARGIN); gx.add(pageW-MARGIN); gx.add(pageW/2); gx.add(0); gx.add(pageW);
    gy.add(MARGIN); gy.add(pageH-MARGIN); gy.add(pageH/2); gy.add(0); gy.add(pageH);
    for(int[] o:others){
      gx.add(o[0]); gx.add(o[0]+o[2]/2); gx.add(o[0]+o[2]);       // 左/中/右边缘
      gy.add(o[1]); gy.add(o[1]+o[3]/2); gy.add(o[1]+o[3]);       // 上/中/下边缘
      gy.add(o[1]+o[3]*4/5);                                      // 文字基线
      gx.add(o[0]-bw-500); gx.add(o[0]+o[2]+500);                 // 等间距 5mm
      gy.add(o[1]-bh-500); gy.add(o[1]+o[3]+500);
    }
    return new int[][]{toArr(gx),toArr(gy)};
  }
  static int[] toArr(List<Integer> l){ int[] a=new int[l.size()];
    for(int i=0;i<a.length;i++)a[i]=l.get(i); return a; }
  /** 盒子磁吸:左/中/右对 x 线,上/中/下/基线对 y 线,阈值内最近捕获。
   *  返回 {nx,ny,guideX(-1无),guideY(-1无)}。 */
  public static int[] snapBox(int x,int y,int w,int h,int pageW,int pageH,
      int[][] others,int threshold){
    int[][] g=guides(pageW,pageH,others,w,h);
    int[] fx={x,x+w/2,x+w}, fy={y,y+h/2,y+h,y+h*4/5};
    int bestDx=threshold+1,nx=x,guideX=-1;
    for(int f:fx)for(int line:g[0]){ int d=line-f;
      if(Math.abs(d)<=threshold&&Math.abs(d)<Math.abs(bestDx)){bestDx=d;nx=x+d;guideX=line;} }
    int bestDy=threshold+1,ny=y,guideY=-1;
    for(int f:fy)for(int line:g[1]){ int d=line-f;
      if(Math.abs(d)<=threshold&&Math.abs(d)<Math.abs(bestDy)){bestDy=d;ny=y+d;guideY=line;} }
    nx=Math.max(0,Math.min(pageW-w,nx)); ny=Math.max(0,Math.min(pageH-h,ny));
    return new int[]{nx,ny,guideX,guideY};
  }
  /** LX2.7 磁吸手感:捕获阈值放大(旧120=1.2mm约6px太小够不着),
   *  吸附后滞回保持:手指须越过更大释放阈值才脱吸,形成明显停顿感。 */
  public static final int SNAP_CAPTURE=320, SNAP_RELEASE=560;
  public static int[] snapBoxSticky(int x,int y,int w,int h,int pageW,int pageH,
      int[][] others,int capture,int heldGuideX,int heldGuideY,int release){
    return snapBoxSticky(x,y,w,h,pageW,pageH,others,capture,heldGuideX,heldGuideY,release,
        new int[]{0,w/2,w},new int[]{0,h/2,h,h*4/5}); }
  /** LX2.7 表格整组磁吸:特征点含内部列/行网格线偏移,网格锁定只整组吸附。 */
  public static int[] snapBoxSticky(int x,int y,int w,int h,int pageW,int pageH,
      int[][] others,int capture,int heldGuideX,int heldGuideY,int release,
      int[] fxOff,int[] fyOff){
    int[][] g=guides(pageW,pageH,others,w,h);
    int[] fx=new int[fxOff.length], fy=new int[fyOff.length];
    for(int i=0;i<fx.length;i++)fx[i]=x+fxOff[i];
    for(int i=0;i<fy.length;i++)fy[i]=y+fyOff[i];
    int nx=x,ny=y,guideX=-1,guideY=-1;
    if(heldGuideX>=0){int best=release+1,bd=0;
      for(int f:fx){int d=heldGuideX-f;
        if(Math.abs(d)<=release&&Math.abs(d)<best){best=Math.abs(d);bd=d;}}
      if(best<=release){nx=x+bd;guideX=heldGuideX;}}
    if(guideX<0){int best=capture+1,bd=0;
      for(int f:fx)for(int line:g[0]){int d=line-f;
        if(Math.abs(d)<=capture&&Math.abs(d)<best){best=Math.abs(d);bd=d;guideX=line;}}
      if(guideX>=0)nx=x+bd;}
    if(heldGuideY>=0){int best=release+1,bd=0;
      for(int f:fy){int d=heldGuideY-f;
        if(Math.abs(d)<=release&&Math.abs(d)<best){best=Math.abs(d);bd=d;}}
      if(best<=release){ny=y+bd;guideY=heldGuideY;}}
    if(guideY<0){int best=capture+1,bd=0;
      for(int f:fy)for(int line:g[1]){int d=line-f;
        if(Math.abs(d)<=capture&&Math.abs(d)<best){best=Math.abs(d);bd=d;guideY=line;}}
      if(guideY>=0)ny=y+bd;}
    nx=Math.max(0,Math.min(pageW-w,nx)); ny=Math.max(0,Math.min(pageH-h,ny));
    return new int[]{nx,ny,guideX,guideY};
  }
  public static String selfTest(){
    float s=snap(103f,new float[]{100f,200f},5f);
    float c=twoStageDelta(10f,900f), f=twoStageDelta(10f,100f);
    int[] r=snapBox(1580,3000,4000,1000,21000,29700,new int[][]{{6000,3000,4000,1000}},120);
    // 左缘 1580 吸安全区 1500;基线/上缘吸同高图层 3000
    int[] st=snapBoxSticky(1900,3000,4000,1000,21000,29700,new int[0][],SNAP_CAPTURE,1500,-1,SNAP_RELEASE);
    int[] cap=snapBoxSticky(1750,3000,4000,1000,21000,29700,new int[0][],SNAP_CAPTURE,-1,-1,SNAP_RELEASE);
    boolean ok=s==100f&&c==10f&&Math.abs(f-3.5f)<0.01f&&r[0]==1500&&r[1]==3000&&r[2]==1500
      &&st[0]==1500&&st[2]==1500&&cap[0]==1500
      &&snapBoxSticky(1200,3000,8000,2000,21000,29700,new int[0][],SNAP_CAPTURE,-1,-1,
          SNAP_RELEASE,new int[]{0,4000,8000},new int[]{0,1000,2000})[2]>=0; // 表格列线特征捕获
    return ok?"AnchorLogic 自检通过":"AnchorLogic 自检失败 "+r[0]+","+r[1]+","+r[2]+","+r[3];
  }
}
