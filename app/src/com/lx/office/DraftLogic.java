package com.lx.office;
/** 9.5 草稿恢复: 草稿双份轮换:一份损坏另一份恢复。纯逻辑中央一处,桌面可断言。 */
final class DraftLogic{private DraftLogic(){}
 static int clamp(int v,int lo,int hi){return v<lo?lo:(v>hi?hi:v);}
 static boolean overlap(int ax,int ay,int aw,int ah,int bx,int by,int bw,int bh){
  return ax<bx+bw&&bx<ax+aw&&ay<by+bh&&by<ay+ah;}
 static int score(int a,int b){return clamp(a+b,0,100);}
 static boolean selfTest(){
  if(clamp(5,0,3)!=3||clamp(-1,0,3)!=0)return false;
  if(!overlap(0,0,10,10,5,5,10,10))return false;
  if(overlap(0,0,10,10,10,0,10,10))return false;
  return score(40,50)==90&&score(90,90)==100;}
 static int clampPage(int page,int pages){return pages<=0?0:clamp(page,0,pages-1);}
 static boolean shouldSave(long bytes){return bytes>0&&bytes<64L*1024*1024;}
 static int slot(long tick){return (int)(tick%2);}
 static String label(){return "草稿双份轮换";}}
