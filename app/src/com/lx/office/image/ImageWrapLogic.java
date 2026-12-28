package com.lx.office;
/** 8.4 图片编辑:八点缩放/绕排五样式与排斥叠加映射/解锁拖(纯逻辑)。
 * 绕排样式存 fmt w=inline|topbottom|square|front|behind。 */
final class ImageWrapLogic{
 private ImageWrapLogic(){}
 static final String[] STYLES={"inline","topbottom","square","front","behind"};
 static final String[] NAMES={"嵌入型","上下型","四周型","浮于文字上方","衬于文字下方"};
 /** 样式->模式:嵌入/上下/四周=排斥(0),浮上/浮下=叠加(1)。 */
 static int modeOf(String w){return ("front".equals(w)||"behind".equals(w))?1:0;}
 static boolean valid(String w){for(String s:STYLES)if(s.equals(w))return true;return false;}
 /** 八点缩放:handle 0..7(四角四边),返回{x,y,w,h}最小5mm夹页内。 */
 static int[] resize8(int x,int y,int w,int h,int handle,int dx,int dy,int pageW,int pageH){
  int x2=x+w,y2=y+h;
  if(handle==0||handle==3||handle==5)x+=dx;
  if(handle==2||handle==4||handle==7)x2+=dx;
  if(handle==0||handle==1||handle==2)y+=dy;
  if(handle==5||handle==6||handle==7)y2+=dy;
  if(x2-x<500)x2=x+500; if(y2-y<500)y2=y+500;
  x=Math.max(0,Math.min(x,pageW-500)); y=Math.max(0,Math.min(y,pageH-500));
  x2=Math.min(pageW,x2); y2=Math.min(pageH,y2);
  return new int[]{x,y,x2-x,y2-y};}
}
