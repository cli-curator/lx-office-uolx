package com.lx.office;
/** 8.5 固定坐标钉死(用户定):人家有固定坐标,不会随便让文字好像刚钉好
 * 一个钉子,结果翘起来又钉到另外一个地方。已落位文字坐标钉死,
 * 不被后续插入/移动/绕排随意改写;新元素先找真空位,无空位拒绝
 * 或自动分页,绝不翘起已钉文字挪地方。连通文本链重排只发生在
 * 链内未钉段落;已定死/已保存段落坐标冻结。移动显式才改坐标
 * 且一步撤销。叠加模式不挪字。纯逻辑可桌面单测。 */
final class PinLogic{
 private PinLogic(){}
 static final String NAME="固定坐标钉死";
 static final int FREE=0,MOVE_OBSTACLE=1,REJECT_OR_PAGE=2;
 /** 钉死判定:定死盒子恒钉;已保存/旧文件文字无 pin=0 标记即钉;
  * 仅本会话新建未保存段落显式 pin=0 未钉,可在链内重排。 */
 static boolean pinned(boolean dead,String pinFmt){
  if(dead)return true;
  return !"0".equals(pinFmt); }
 /** 已钉文字绝不被绕排/插入/他人移动改写坐标;显式移动本人除外。 */
 static boolean mayDisplace(boolean pinned,boolean explicitSelfMove){
  return explicitSelfMove||!pinned; }
 /** 障碍落位裁决:不压已钉文字=自由;压已钉但障碍有真空位可去=
  * 挪障碍不挪字;无空位=拒绝或自动分页,绝不翘钉。 */
 static int verdict(boolean overlapsPinned,boolean obstacleHasFreeSpot){
  if(!overlapsPinned)return FREE;
  return obstacleHasFreeSpot?MOVE_OBSTACLE:REJECT_OR_PAGE; }
 /** 链内重排:未钉段落避让障碍与已钉段落级联下移;已钉段落坐标
  * 原样冻结(翘钉禁止),只作刚体下限。返回各段新 y。 */
 static int[] reflowChain(int[] ys,int[] hs,boolean[] pinned,int obsY,int obsH){
  int[] out=ys.clone(); int floor=obsY+obsH+FlowChainLogic.GAP;
  for(int i=0;i<out.length;i++){
   if(pinned[i]){ // 已钉:不挪,只抬高后续未钉段的下限
    floor=Math.max(floor,out[i]+hs[i]+FlowChainLogic.GAP); continue; }
   if(out[i]<floor&&out[i]+hs[i]>obsY)out[i]=floor;
   if(i>0&&out[i]<out[i-1]+hs[i-1]+FlowChainLogic.GAP)
    out[i]=out[i-1]+hs[i-1]+FlowChainLogic.GAP;
   floor=Math.max(floor,out[i]+hs[i]+FlowChainLogic.GAP); }
  return out; }
 /** 钉死不漂移断言:重排前后已钉段坐标逐一不变。 */
 static boolean pinnedUnchanged(int[] before,int[] after,boolean[] pinned){
  if(before.length!=after.length)return false;
  for(int i=0;i<before.length;i++)
   if(pinned[i]&&before[i]!=after[i])return false;
  return true; }
}
