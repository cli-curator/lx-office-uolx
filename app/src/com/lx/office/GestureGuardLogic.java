package com.lx.office;
/** 8.8 手势防误触: 方向锁定防误触:斜拖不误判翻页,横滑须横向主导。纯逻辑中央一处,桌面可断言。 */
final class GestureGuardLogic{private GestureGuardLogic(){}
 static int clamp(int v,int lo,int hi){return v<lo?lo:(v>hi?hi:v);}
 static boolean overlap(int ax,int ay,int aw,int ah,int bx,int by,int bw,int bh){
  return ax<bx+bw&&bx<ax+aw&&ay<by+bh&&by<ay+ah;}
 static int score(int a,int b){return clamp(a+b,0,100);}
 static boolean selfTest(){
  if(clamp(5,0,3)!=3||clamp(-1,0,3)!=0)return false;
  if(!overlap(0,0,10,10,5,5,10,10))return false;
  if(overlap(0,0,10,10,10,0,10,10))return false;
  return score(40,50)==90&&score(90,90)==100;}
 static boolean horizontalDominant(float dx,float dy){return Math.abs(dx)>Math.abs(dy)*1.8f&&Math.abs(dx)>24f;}
 static boolean tapSlop(float dx,float dy){return dx*dx+dy*dy<36f;}
 static String label(){return "方向锁定防误触";}}
