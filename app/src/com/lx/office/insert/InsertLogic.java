package com.lx.office;
/** 8.0 插入层隔离:落位只找真空位,不用盒数伪随机。纯逻辑可桌面测。 */
final class InsertLogic{private InsertLogic(){}
 static final int MARGIN=1500;
 /** blockers含边距零重叠的最近空位{dx,dy},无则null。复用WrapLogic中央扫描。 */
 static int[] freeDelta(int x,int y,int w,int h,int[][] blockers,int pw,int ph){
  if(WrapLogic.overlapCount(x,y,w,h,blockers)==0)return new int[]{0,0};
  return WrapLogic.findFreeSpot(x,y,w,h,blockers,pw,ph);}
 static int conflictCount(int x,int y,int w,int h,int[][] blockers){
  return WrapLogic.overlapCount(x,y,w,h,blockers);}
 static String rejectMsg(String what){return what+"无真空位:本页已满,已拒绝插入不留重叠,请翻页或移到下层";}}
