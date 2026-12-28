package com.lx.office;
/** 9.2 首页体验: 首页最近文件排序:星标优先同名路径区分。纯逻辑中央一处,桌面可断言。 */
final class HomeLogic{private HomeLogic(){}
 static int clamp(int v,int lo,int hi){return v<lo?lo:(v>hi?hi:v);}
 static boolean overlap(int ax,int ay,int aw,int ah,int bx,int by,int bw,int bh){
  return ax<bx+bw&&bx<ax+aw&&ay<by+bh&&by<ay+ah;}
 static int score(int a,int b){return clamp(a+b,0,100);}
 static boolean selfTest(){
  if(clamp(5,0,3)!=3||clamp(-1,0,3)!=0)return false;
  if(!overlap(0,0,10,10,5,5,10,10))return false;
  if(overlap(0,0,10,10,10,0,10,10))return false;
  return score(40,50)==90&&score(90,90)==100;}
 static int rank(boolean star,long ageMin){return (star?100000:0)-clamp((int)ageMin,0,99999);}
 static boolean sameNameDistinct(String a,String b){return a!=null&&!a.equals(b);}
 static String label(){return "首页最近文件排序";}}
