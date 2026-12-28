package com.lx.office;
/** 9.7 密集零重叠: 密集页重叠审计:逐对计数不假报零。纯逻辑中央一处,桌面可断言。 */
final class DenseLogic{private DenseLogic(){}
 static int clamp(int v,int lo,int hi){return v<lo?lo:(v>hi?hi:v);}
 static boolean overlap(int ax,int ay,int aw,int ah,int bx,int by,int bw,int bh){
  return ax<bx+bw&&bx<ax+aw&&ay<by+bh&&by<ay+ah;}
 static int score(int a,int b){return clamp(a+b,0,100);}
 static boolean selfTest(){
  if(clamp(5,0,3)!=3||clamp(-1,0,3)!=0)return false;
  if(!overlap(0,0,10,10,5,5,10,10))return false;
  if(overlap(0,0,10,10,10,0,10,10))return false;
  return score(40,50)==90&&score(90,90)==100;}
 static int countOverlaps(int[][] r){int n=0;for(int i=0;i<r.length;i++)for(int j=i+1;j<r.length;j++)if(overlap(r[i][0],r[i][1],r[i][2],r[i][3],r[j][0],r[j][1],r[j][2],r[j][3]))n++;return n;}
 static String label(){return "密集页重叠审计";}}
