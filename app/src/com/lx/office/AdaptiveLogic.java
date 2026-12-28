package com.lx.office;
/** LX4.8 手机端自适应画面中央表:三档 手机<600dp / 小平板600-839 / 平板>=840。
 *  顶栏/页签/面板/图层/工具栏尺寸全查表一处,桌面尺寸模拟可断言。 */
final class AdaptiveLogic{private AdaptiveLogic(){}
 static int clamp(int v,int lo,int hi){return v<lo?lo:(v>hi?hi:v);}
 static boolean overlap(int ax,int ay,int aw,int ah,int bx,int by,int bw,int bh){
  return ax<bx+bw&&bx<ax+aw&&ay<by+bh&&by<ay+ah;}
 static int score(int a,int b){return clamp(a+b,0,100);}
 static int tier(int widthDp){return widthDp<600?0:(widthDp<840?1:2);}
 static boolean narrow(int widthDp){return tier(widthDp)==0;}
 static String label(){return "手机平板自适应档位";}
 static String tierName(int widthDp){return new String[]{"手机","小平板","平板"}[tier(widthDp)];}
 // 表驱动 xN:每档一行 [侧栏,图层面板上限,功能区高,顶栏按钮最小宽,面板边距,预览卡数]
 static final int[][] ROWS={
  {60,300,92,48,4,2},    // 手机:图标轨/覆盖抽屉/矮功能区/按钮收紧/贴边/2卡
  {150,232,104,56,8,3},  // 小平板
  {210,264,104,56,8,3}}; // 平板
 static int sidebarDp(int w){return ROWS[tier(w)][0];}
 static int layerPaneDp(int w){int cap=ROWS[tier(w)][1];
  // 手机抽屉不超过屏宽78%,页面至少留22%可见不被盖满
  return narrow(w)?Math.min(cap,Math.max(220,(int)(w*0.78f))):cap;}
 static int ribbonHeightDp(int w){return ROWS[tier(w)][2];}
 static int topBtnMinDp(int w){return ROWS[tier(w)][3];}
 static int panelMarginDp(int w){return ROWS[tier(w)][4];}
 static int dashCards(int w){return ROWS[tier(w)][5];}
 static boolean selfTest(){
  if(clamp(5,0,3)!=3||clamp(-1,0,3)!=0)return false;
  if(!overlap(0,0,10,10,5,5,10,10))return false;
  if(overlap(0,0,10,10,10,0,10,10))return false;
  if(score(40,50)!=90||score(90,90)!=100)return false;
  // 桌面尺寸模拟:手机360/393/430,小平板700,平板1024/1280
  int[] ws={360,393,430,700,1024,1280};
  int[] tiers={0,0,0,1,2,2};
  for(int i=0;i<ws.length;i++){int w=ws[i];
   if(tier(w)!=tiers[i])return false;
   if(sidebarDp(w)>=w)return false;
   if(layerPaneDp(w)>w*0.8f&&narrow(w))return false; // 抽屉不盖满页
   if(!narrow(w)&&sidebarDp(w)+layerPaneDp(w)>=w)return false; // 平板双栏不溢出
   if(topBtnMinDp(w)*6>w&&!narrow(w))return false;}
  return sidebarDp(360)==60&&layerPaneDp(360)==280&&ribbonHeightDp(360)==92
   &&sidebarDp(1280)==210&&layerPaneDp(1280)==264&&dashCards(360)==2;}}
