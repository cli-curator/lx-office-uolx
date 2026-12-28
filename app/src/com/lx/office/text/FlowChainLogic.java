package com.lx.office;
/** 8.4 连通流式文本链:FlowBox内段落链式相连整链重排,段间不独立漂移。
 * 独立盒子只留标题/批注/文本框等显式元素;旧独立正文盒子按y序迁移入链。 */
final class FlowChainLogic{
 private FlowChainLogic(){}
 static final int GAP=300;
 /** 障碍压链时各段下移量:从首个被压段起链式级联,返回每段新y。 */
 static int[] reflow(int[] ys,int[] hs,int obsY,int obsH){
  int[] out=ys.clone(); int floor=obsY+obsH+GAP;
  for(int i=0;i<out.length;i++){
   if(out[i]<floor&&out[i]+hs[i]>obsY){ out[i]=floor; }
   if(i>0&&out[i]<out[i-1]+hs[i-1]+GAP)out[i]=out[i-1]+hs[i-1]+GAP;
   floor=Math.max(floor,out[i]+hs[i]+GAP); }
  return out; }
 static boolean zeroOverlap(int[] ys,int[] hs,int obsY,int obsH){
  for(int i=0;i<ys.length;i++){
   if(ys[i]<obsY+obsH&&ys[i]+hs[i]>obsY)return false;
   if(i>0&&ys[i]<ys[i-1]+hs[i-1])return false; }
  return true; }
}
