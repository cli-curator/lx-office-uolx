package com.lx.office;
/** 9.4 性能内存: 位图预算守卫:超预算降级不闪退。纯逻辑中央一处,桌面可断言。 */
final class PerfLogic{private PerfLogic(){}
 static int clamp(int v,int lo,int hi){return v<lo?lo:(v>hi?hi:v);}
 static boolean overlap(int ax,int ay,int aw,int ah,int bx,int by,int bw,int bh){
  return ax<bx+bw&&bx<ax+aw&&ay<by+bh&&by<ay+ah;}
 static int score(int a,int b){return clamp(a+b,0,100);}
 static boolean selfTest(){
  if(clamp(5,0,3)!=3||clamp(-1,0,3)!=0)return false;
  if(!overlap(0,0,10,10,5,5,10,10))return false;
  if(overlap(0,0,10,10,10,0,10,10))return false;
  return score(40,50)==90&&score(90,90)==100;}
 static long bitmapBytes(int w,int h){return (long)w*h*4L;}
 static boolean withinBudget(int w,int h,long budget){return bitmapBytes(w,h)<=budget;}
 static int safeWidth(int w,int h,long budget){while(w>64&&!withinBudget(w,h,budget)){w=w*3/4;h=h*3/4;}return w;}
 static String label(){return "位图预算守卫";}}
