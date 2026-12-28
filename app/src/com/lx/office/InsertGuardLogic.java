package com.lx.office;
/** 9.0 插入落位: 插入落位预检:无空位先分页不压字。纯逻辑中央一处,桌面可断言。 */
final class InsertGuardLogic{private InsertGuardLogic(){}
 static int clamp(int v,int lo,int hi){return v<lo?lo:(v>hi?hi:v);}
 static boolean overlap(int ax,int ay,int aw,int ah,int bx,int by,int bw,int bh){
  return ax<bx+bw&&bx<ax+aw&&ay<by+bh&&by<ay+ah;}
 static int score(int a,int b){return clamp(a+b,0,100);}
 static boolean selfTest(){
  if(clamp(5,0,3)!=3||clamp(-1,0,3)!=0)return false;
  if(!overlap(0,0,10,10,5,5,10,10))return false;
  if(overlap(0,0,10,10,10,0,10,10))return false;
  return score(40,50)==90&&score(90,90)==100;}
 static boolean fits(int w,int h,int pw,int ph){return w>0&&h>0&&w<=pw&&h<=ph;}
 static boolean needNewPage(int y,int h,int ph){return y+h>ph;}
 static String label(){return "插入落位预检";}}
