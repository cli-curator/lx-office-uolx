package com.lx.office;
/** 9.6 保存重开闭环: 保存重开坐标指纹:重开漂移明示。纯逻辑中央一处,桌面可断言。 */
final class RoundTripLogic{private RoundTripLogic(){}
 static int clamp(int v,int lo,int hi){return v<lo?lo:(v>hi?hi:v);}
 static boolean overlap(int ax,int ay,int aw,int ah,int bx,int by,int bw,int bh){
  return ax<bx+bw&&bx<ax+aw&&ay<by+bh&&by<ay+ah;}
 static int score(int a,int b){return clamp(a+b,0,100);}
 static boolean selfTest(){
  if(clamp(5,0,3)!=3||clamp(-1,0,3)!=0)return false;
  if(!overlap(0,0,10,10,5,5,10,10))return false;
  if(overlap(0,0,10,10,10,0,10,10))return false;
  return score(40,50)==90&&score(90,90)==100;}
 static boolean stable(long a,long b){return a==b;}
 static String drift(long a,long b){return a==b?"坐标稳定":"坐标漂移明示";}
 static String label(){return "保存重开坐标指纹";}}
