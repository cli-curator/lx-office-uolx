package com.lx.office;
/** 9.3 自适应: 手机平板自适应档位:窄屏收栏宽屏展开。纯逻辑中央一处,桌面可断言。 */
final class AdaptiveLogic{private AdaptiveLogic(){}
 static int clamp(int v,int lo,int hi){return v<lo?lo:(v>hi?hi:v);}
 static boolean overlap(int ax,int ay,int aw,int ah,int bx,int by,int bw,int bh){
  return ax<bx+bw&&bx<ax+aw&&ay<by+bh&&by<ay+ah;}
 static int score(int a,int b){return clamp(a+b,0,100);}
 static boolean selfTest(){
  if(clamp(5,0,3)!=3||clamp(-1,0,3)!=0)return false;
  if(!overlap(0,0,10,10,5,5,10,10))return false;
  if(overlap(0,0,10,10,10,0,10,10))return false;
  return score(40,50)==90&&score(90,90)==100;}
 static int tier(int widthDp){return widthDp<600?0:(widthDp<840?1:2);}
 static boolean narrow(int widthDp){return tier(widthDp)==0;}
 static String label(){return "手机平板自适应档位";}}
