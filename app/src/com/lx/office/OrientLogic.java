package com.lx.office;

/** 7.9 纸张横向两种语义中央判定一处(纯逻辑,可桌面单测)。
 *  两种模式互斥,切换时明确选,默认页面横向:
 *  - 页面横向(内容不重排):页面宽高互换,盒子尺寸/字号不变(文字不重新
 *    断行成新版式),位置按相对比例适配并夹取页内,相对位置不变;
 *    横竖往返坐标漂移 <=2(0.02mm 舍入),尺寸逐字节不变。
 *  - 内容重排:盒子位置与尺寸按新页面等比适配(remapPage),文字按新
 *    盒宽重新断行,是另一个显式动作,不与页面横向混做。 */
final class OrientLogic {
    private OrientLogic(){}
    static final int PAGE_ONLY=0, REFLOW=1;
    static String name(int mode){
        return mode==REFLOW?"内容重排":"页面横向（内容不重排）"; }
    /** 页面横向单盒变换:尺寸不变,左上角按相对比例映射后夹取页内。
     *  返回 {x,y,w,h};盒子比新页面还宽/高时贴左/上边,尺寸仍不改。 */
    static int[] mapNoReflow(int x,int y,int w,int h,int ow,int oh,int nw,int nh){
        if(ow<=0||oh<=0)return new int[]{x,y,w,h};
        int nx=(int)Math.round((double)x*nw/ow);
        int ny=(int)Math.round((double)y*nh/oh);
        nx=CoreLogic.clampI(nx,0,Math.max(0,nw-w));
        ny=CoreLogic.clampI(ny,0,Math.max(0,nh-h));
        return new int[]{nx,ny,w,h}; }
}
