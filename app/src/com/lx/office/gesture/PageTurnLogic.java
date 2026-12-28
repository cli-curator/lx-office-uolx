package com.lx.office;
/** 8.0 翻页/平移隔离判定:横向主导+够距+未放大才翻页,方向锁定。 */
final class PageTurnLogic{private PageTurnLogic(){}
 static final float TURN_DP=64f,RATIO=1.8f;
 /** 返回-1上一页/1下一页/0不翻(平移)。左滑下一页,右滑上一页。 */
 static int turn(float dxDp,float dyDp,float zoom){
  if(zoom>GestureLogic.PAN_ZOOM)return 0;
  if(Math.abs(dxDp)<TURN_DP)return 0;
  if(Math.abs(dxDp)<Math.abs(dyDp)*RATIO)return 0;
  return dxDp<0?1:-1;}}
