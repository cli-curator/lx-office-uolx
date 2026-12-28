package com.lx.office;
/** LX1.7 已停用编辑放大聚焦(原位行编辑不放大);旧 8.6 编辑放大聚焦(用户真机截图定):文字编辑时页面缩小居中一小块、
 * 标题框小、看不到下面文字、透明被挡、键盘占下半。进入直接编辑自动
 * 放大聚焦到编辑段落(适应宽度/编辑区放大,字号屏幕可读),键盘弹出时
 * 页面上移避让光标段落可见,下方文字不被键盘/编辑框遮挡,完成编辑
 * 恢复原缩放位置。编辑框高度按实际行数自适应:一行文字就一行高,
 * 不预留两三行空白遮挡下方;多行才随行数长高。放大只改视图
 * (zoom/pan),不改固定坐标,不翘钉。纯逻辑可桌面单测。 */
final class FocusLogic{
 private FocusLogic(){}
 static final String NAME="编辑放大聚焦";
 static final float MAX_FOCUS_ZOOM=2.6f;
 /** zoom=1 时的基础比例(px/单位):整页适应 host(与 EditView.scale 同式)。 */
 static float baseScale(float hostW,float hostH,float pageW,float pageH,float marginPx){
  float aw=Math.max(1f,hostW-marginPx), ah=Math.max(1f,hostH-marginPx);
  float sx=Math.min(aw/Math.max(1f,pageW),ah/Math.max(1f,pageH));
  return sx>0f?sx:0.0001f; }
 /** 聚焦缩放:取当前缩放、适应宽度、字号可读三者所需之大者,封顶防闪退。
  * 键盘顶起 host 变矮时 baseScale 变小,适应宽度/可读所需 zoom 随之变大,
  * 页面不再被键盘压成一小块。 */
 static float focusZoom(float curZoom,float hostW,float hostH,float pageW,float pageH,
   float marginPx,int fontTenthsPt,float targetFontPx,float maxZoom){
  float base=baseScale(hostW,hostH,pageW,pageH,marginPx);
  float fitWidth=((Math.max(1f,hostW-marginPx))/Math.max(1f,pageW))/base;
  float fontPxAt1=(fontTenthsPt/10f)*35.2778f*base;
  float readable=fontPxAt1>0f?targetFontPx/fontPxAt1:curZoom;
  float want=Math.max(curZoom,Math.max(Math.min(fitWidth,MAX_FOCUS_ZOOM),readable));
  float cap=Math.min(maxZoom,MAX_FOCUS_ZOOM);
  if(want>cap)want=cap;
  return want<0.4f?0.4f:want; }
 /** 编辑段落屏幕落点 Y:靠上但给下方留至少两行可见(键盘避让);
  * 段落太高时贴顶,下方文字靠页面滚动让位。 */
 static float targetY(float hostH,float boxHPx,float linePx,float topPadPx){
  float prefer=hostH*0.16f;
  float maxY=hostH-boxHPx-linePx*2f-topPadPx;
  float y=Math.min(prefer,maxY);
  return y<topPadPx?topPadPx:y; }
 /** 编辑段落屏幕落点 X:盒宽放得下则居中,放不下左贴边距。 */
 static float targetX(float hostW,float boxWPx,float leftPadPx){
  if(boxWPx>=hostW-leftPadPx*2f)return leftPadPx;
  return (hostW-boxWPx)/2f; }
 /** 由目标落点反算 pan(ox=(hostW-pageW*sx)/2+panX,落点=ox+boxX*sx)。 */
 static float panFor(float host,float page,float sx,float boxPos,float target){
  return target-(host-page*sx)/2f-boxPos*sx; }
 /** 实际行数:显式换行分段,段内按盒宽与字宽估算折行。
  * 字宽:CJK 全角 1em,半角 0.55em;1pt=35.2778 单位(1/100mm)。 */
 static int lineCount(String text,int boxWUnits,int fontTenthsPt){
  if(text==null||text.length()==0)return 1;
  float em=Math.max(1f,(fontTenthsPt/10f)*35.2778f);
  float avail=Math.max(em,(float)boxWUnits);
  int lines=0;
  String[] paras=text.split("\n",-1);
  for(int i=0;i<paras.length;i++){
   String s=paras[i]; float w=0f; int ln=1;
   for(int j=0;j<s.length();j++){
    char c=s.charAt(j);
    float cw=(c>=0x1100)?em:em*0.55f;
    if(w+cw>avail&&w>0f){ ln++; w=cw; } else w+=cw; }
   lines+=ln; }
  return Math.max(1,lines); }
 /** 10.2 键盘避让:可见区高度=窗口可见底边-宿主顶边,键盘/面板盖住部分
  *  不算可见;打字不印到键盘上。frameBottom<=0 时退回宿主高。 */
 static int visibleHeight(int hostH,int hostTopOnScreen,int frameBottom){
  if(frameBottom<=0||hostH<=0)return Math.max(1,hostH);
  int vis=frameBottom-hostTopOnScreen;
  if(vis<1)vis=1; if(vis>hostH)vis=hostH; return vis; }
 static boolean selfTest(){
  return visibleHeight(1000,100,700)==600&&visibleHeight(1000,100,1200)==1000
   &&visibleHeight(1000,100,0)==1000&&targetY(600,40,20,10)<=600-40-40; }
 /** 编辑框高度:实际行数*行高+内边距,一行就一行高不预留空白;
  * 封顶 host 高 45%,超出框内滚动,下方文字始终可见。 */
 static int editorHeightPx(int lines,float fontPx,float lineSpacingMul,
   int padPx,int hostH){
  float linePx=Math.max(1f,fontPx*lineSpacingMul);
  int h=Math.round(lines*linePx)+padPx;
  int cap=Math.max(Math.round(linePx)+padPx,(int)(hostH*0.45f));
  return h>cap?cap:h; }
}
