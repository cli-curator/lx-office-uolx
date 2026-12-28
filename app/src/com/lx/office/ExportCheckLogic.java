package com.lx.office;
import java.util.*;
/** 9.1 导出闭环 + LX2.7 导出保真:导出前预览核对真检测(纯逻辑中央一处,桌面可断言)。
 * 辛辛苦苦编辑一天,见领导才发现导出乱了是信任问题:选格式后先预览+检测,
 * 坐标越界/文字重叠/缺媒体当场明示,不等打开外部应用才知道。 */
final class ExportCheckLogic{private ExportCheckLogic(){}
 static int clamp(int v,int lo,int hi){return v<lo?lo:(v>hi?hi:v);}
 static boolean overlap(int ax,int ay,int aw,int ah,int bx,int by,int bw,int bh){
  return ax<bx+bw&&bx<ax+aw&&ay<by+bh&&by<ay+ah;}
 static int score(int a,int b){return clamp(a+b,0,100);}
 static boolean exportable(int pages,long bytes){return pages>0&&bytes>0&&bytes<512L*1024*1024;}
 static String verdict(int pages,long bytes){return exportable(pages,bytes)?"可导出":"不可导出明示";}
 static String label(){return "导出前预览核对";}
 static boolean skipped(OfficeDual.Box b){
  return (b.style&16)!=0||"0".equals(OfficeDual.fmtVal(b,"v"))
   ||"1".equals(OfficeDual.fmtVal(b,"rf"))||"1".equals(OfficeDual.fmtVal(b,"clr"));}
 static boolean isTextBox(OfficeDual.Box b){
  if(b.kind==1||b.text==null||b.text.trim().length()==0)return false;
  String r=OfficeDual.refBase(b);
  return !CoreLogic.isRef(r,CoreLogic.RK_SHAPE)&&!CoreLogic.isRef(r,CoreLogic.RK_PAGEBG)
   &&!CoreLogic.isRef(r,CoreLogic.RK_BOOKMARK);}
 /** 审计结果:counts=[页,盒,越界,文字重叠对,缺媒体,隐藏不导出];text 明示行。 */
 static final class Audit{int[] counts=new int[6];String text="";boolean ok(){return counts[2]==0&&counts[4]==0;}}
 static Audit audit(OfficeDual.Doc doc,String formatLabel){
  Audit a=new Audit(); StringBuilder sb=new StringBuilder();
  if(doc==null||doc.pages.isEmpty()){a.counts[2]=1;a.text="⚠ 文档为空,没有可导出的页面";return a;}
  a.counts[0]=doc.pages.size();
  List<String> warns=new ArrayList<String>();
  for(int pi=0;pi<doc.pages.size();pi++){OfficeDual.Page pg=doc.pages.get(pi);
   a.counts[1]+=pg.boxes.size();
   for(OfficeDual.Box b:pg.boxes){
    if(skipped(b)){a.counts[5]++;continue;}
    if(b.x<0||b.y<0||b.x+b.w>pg.w||b.y+b.h>pg.h||b.w<=0||b.h<=0){
     a.counts[2]++;
     if(warns.size()<6)warns.add("第"+(pi+1)+"页「"+nameOf(b)+"」坐标越界 "
      +(b.x/100.0)+","+(b.y/100.0)+" "+(b.w/100.0)+"×"+(b.h/100.0)
      +"mm(页 "+(pg.w/100.0)+"×"+(pg.h/100.0)+"mm)");}
    if(b.kind==1&&CoreLogic.mediaBytes(doc.media,b.ref)==null){
     a.counts[4]++;
     if(warns.size()<6)warns.add("第"+(pi+1)+"页「"+nameOf(b)+"」媒体缺失,导出会是空白占位");}
   }
   // 文字-文字重叠:零排斥允许叠加设计,只报大面积压字(>较小盒30%),形状/笔画/图片衬底不报
   List<OfficeDual.Box> tx=new ArrayList<OfficeDual.Box>();
   for(OfficeDual.Box b:pg.boxes)if(!skipped(b)&&isTextBox(b))tx.add(b);
   for(int i=0;i<tx.size();i++)for(int j=i+1;j<tx.size();j++){
    OfficeDual.Box x=tx.get(i),y=tx.get(j);
    int ox=Math.min(x.x+x.w,y.x+y.w)-Math.max(x.x,y.x);
    int oy=Math.min(x.y+x.h,y.y+y.h)-Math.max(x.y,y.y);
    if(ox>0&&oy>0){long inter=(long)ox*oy;
     long smaller=Math.min((long)x.w*x.h,(long)y.w*y.h);
     if(smaller>0&&inter*10>smaller*3){a.counts[3]++;
      if(warns.size()<6)warns.add("第"+(pi+1)+"页文字重叠「"+nameOf(x)+"」压「"+nameOf(y)
       +"」,请确认是故意叠加");}}}
  }
  sb.append(formatLabel==null?"导出":formatLabel).append("预览核对:")
   .append(a.counts[0]).append("页 · ").append(a.counts[1]).append("图层");
  if(a.counts[5]>0)sb.append(" · 隐藏/参考").append(a.counts[5]).append("不导出");
  sb.append("\n");
  if(a.counts[2]==0&&a.counts[4]==0)sb.append("✓ 坐标检测通过:无越界、无缺媒体");
  else sb.append("⚠ 坐标检测发现问题:越界").append(a.counts[2])
   .append(" · 缺媒体").append(a.counts[4]).append(",导出前请确认");
  if(a.counts[3]>0)sb.append("\n⚠ 文字重叠").append(a.counts[3]).append("对(零排斥叠加设计除外请核对)");
  else sb.append("\n✓ 文字重叠检测通过");
  for(String w:warns)sb.append("\n· ").append(w);
  sb.append("\n预览图与编辑页同一渲染,位置对不对当场看;确认后再选保存位置。");
  a.text=sb.toString(); return a;}
 static String nameOf(OfficeDual.Box b){
  String nm=OfficeDual.fmtVal(b,"nm");
  if(nm.length()>0){try{return java.net.URLDecoder.decode(nm,"UTF-8");}catch(Throwable e){}}
  if(b.kind==1)return OfficeDual.refBase(b).contains("brush-")?"画笔笔画":"图片";
  String t=b.text==null?"":b.text.trim().replace("\n"," ");
  return t.length()>12?t.substring(0,12)+"…":(t.length()>0?t:"图层");}
 static boolean selfTest(){
  if(clamp(5,0,3)!=3||clamp(-1,0,3)!=0)return false;
  if(!overlap(0,0,10,10,5,5,10,10))return false;
  if(overlap(0,0,10,10,10,0,10,10))return false;
  if(score(40,50)!=90||score(90,90)!=100)return false;
  OfficeDual.Doc d=new OfficeDual.Doc(); OfficeDual.Page p=new OfficeDual.Page(); d.pages.add(p);
  p.boxes.add(new OfficeDual.Box(3000,3000,15000,1200,"标题",280));
  p.boxes.add(new OfficeDual.Box(20000,3000,5000,1200,"越界",140));
  p.boxes.add(new OfficeDual.Box(3200,3200,15000,1200,"压字",140));
  Audit a=audit(d,"OFD");
  return a.counts[2]==1&&a.counts[3]>=1&&a.text.contains("预览核对")&&a.text.contains("越界");}}
