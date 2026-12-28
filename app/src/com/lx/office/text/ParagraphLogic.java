package com.lx.office;
/** 8.4 基础格式基石:对齐五种/项目符号/编号多级/行距段距/缩进(纯逻辑)。
 * 段落属性存 fmt p=align.bullet.level.line.para.indent,旧阅读器忽略。 */
final class ParagraphLogic{
 private ParagraphLogic(){}
 static final String[] ALIGN={"左对齐","居中对齐","右对齐","两端对齐","分散对齐"};
 static final String[] BULLETS={"无","•","◦","▪","–"};
 static String encode(int align,int bullet,int level,int linePct,int paraPt,int indentMm){
  return align+"."+bullet+"."+level+"."+linePct+"."+paraPt+"."+indentMm;}
 static int[] decode(String s){int[] d={0,0,0,100,0,0};if(s==null)return d;
  String[] v=s.split("\\.");for(int i=0;i<6&&i<v.length;i++)try{d[i]=Integer.parseInt(v[i]);}catch(Throwable e){}
  d[0]=clamp(d[0],0,4);d[1]=clamp(d[1],0,4);d[2]=clamp(d[2],0,4);
  d[3]=clamp(d[3],50,300);d[4]=clamp(d[4],0,72);d[5]=clamp(d[5],0,50);return d;}
 static int clamp(int v,int a,int b){return v<a?a:(v>b?b:v);}
 /** 编号前缀多级:1. / 1.1. / 1.1.1. */
 static String numberPrefix(int level,int index){
  StringBuilder sb=new StringBuilder();for(int i=0;i<=level;i++)sb.append(index).append('.');
  return sb.append(' ').toString();}
 static boolean hasListPrefix(String text){ return text!=null&&text.matches("(?s)^\\s*([•◦▪–]\\s|\\d+(\\.\\d+)*\\.\\s).*"); }
 static boolean hasNumberPrefix(String text){ return text!=null&&text.matches("(?s)^\\s*\\d+(\\.\\d+)*\\.\\s.*"); }
 /** LX1.8 反复剥掉累加的符号/编号前缀(含旧缩进),文字不重叠不乱序。 */
 static String stripList(String text){ if(text==null)return "";
  String t=text; String prev;
  do{ prev=t; t=t.replaceFirst("^\\s*([•◦▪–]\\s+|\\d+(\\.\\d+)*\\.\\s+)",""); }while(!t.equals(prev));
  return t; }
 static String applyList(String text,int bullet,int level,int index){
  String t=stripList(text==null?"":text);
  String ind="";for(int i=0;i<level;i++)ind+="    ";
  if(bullet>0)return ind+BULLETS[bullet]+" "+t;
  if(index>0)return ind+numberPrefix(level,index)+t; return ind+t;}
}
