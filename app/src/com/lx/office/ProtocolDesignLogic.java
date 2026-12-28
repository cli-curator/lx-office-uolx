package com.lx.office;
/** 10.1 协议设计导入修复:IR纯文本降级(#标记/页数与PDF套不符/盒子重叠)
 *  时走PDF设计层真渲染,不降级纯文本;独立协议设计IR封面+正文2页零重叠。
 *  内置协议合订113页/独立2页打开页数完整,竖向流逐页可达。 */
final class ProtocolDesignLogic{private ProtocolDesignLogic(){}
 static boolean isMdMarker(String t){
  if(t==null)return false; String s=t.trim();
  return s.startsWith("# ")||s.startsWith("## ")||s.startsWith("### ");}
 static boolean overlap(int ax,int ay,int aw,int ah,int bx,int by,int bw,int bh){
  return ax<bx+bw&&bx<ax+aw&&ay<by+bh&&by<ay+ah;}
 /** 设计层裁决:旧条件或MD标记>=2或IR页数少于PDF页数,任一即真渲染设计层。 */
 static boolean needDesign(boolean oldDesign,int mdMarkers,int irPages,int pdfPages){
  return oldDesign||mdMarkers>=2||(pdfPages>0&&irPages<pdfPages);}
 static boolean selfTest(){
  if(!isMdMarker("## 5 分卷")||isMdMarker("正文"))return false;
  if(!needDesign(false,2,1,2)||needDesign(false,0,113,113))return false;
  if(!needDesign(false,0,1,2))return false;
  return overlap(0,0,10,10,5,5,10,10)&&!overlap(0,0,10,10,0,10,10,10);}
 static String label(){return "协议设计导入修复 设计层真渲染 页数完整 零重叠";}}
