package com.lx.office;
/** 8.4 竖向页面流:纵向连续滚动/溢出自动下一页/大图自动分页(纯逻辑可单测)。 */
final class VerticalFlowLogic{
 private VerticalFlowLogic(){}
 static final int GAP=1200; // 页间隙 12mm(1/100mm)
 /** 内容底部溢出页高则需下一页。 */
 static boolean overflow(int y,int h,int pageH){return y+h>pageH;}
 /** 竖向滚动偏移->页号(每页高+间隙),夹取。 */
 static int pageAtOffset(int offset,int pageH,int pages){
  if(pages<=0)return 0; int step=Math.max(1,pageH+GAP);
  int i=offset/step; return i<0?0:(i>=pages?pages-1:i);}
 /** 大元素分页落位:当前页剩余高不够则落下一页顶部边距;返回{页偏移,y}。 */
 static int[] paginate(int curY,int elemH,int pageH,int margin){
  if(elemH<=pageH-margin*2&&curY+elemH<=pageH-margin)return new int[]{0,curY};
  return new int[]{1,margin};}
 /** 插入后自动建页判定:落位页偏移>0 或内容满。 */
 static boolean needNewPage(int curY,int elemH,int pageH,int margin){
  return paginate(curY,elemH,pageH,margin)[0]>0;}
}
