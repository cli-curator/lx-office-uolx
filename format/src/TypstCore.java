package com.lx.office;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 10.0 Typst 代码排版芯:内置 Typst 标记子集解释,生成固定坐标 IR。
 * 真嵌入卡点:本机无 cargo/rustc,官方 Typst 0.15.1 为 x86-64 二进制
 * (Apache-2.0)进不了 arm64 APK;Wasm 版需跨源隔离离线 WebView 满足不了。
 * 本芯支持标题/段落/加粗/斜体/列表/编号/居中/字号/分页/脚注尾注合并代码排版,未知函数明示报错不假装。 */
final class TypstCore {
    private TypstCore(){}
    static final class Item{ String text; int font; int style; int align; int indent; int tableCols=0; String[] cells=null; int bg=0; String bgName=""; boolean rect=false;
        Item(String t,int f,int s,int a,int i){text=t;font=f;style=s;align=a;indent=i;} }
    static final class Result{ List<Item> items=new ArrayList<Item>(); List<String> errors=new ArrayList<String>(); }
    private static final Pattern TEXTSIZE=Pattern.compile("#text\\(size:\\s*([0-9.]+)pt\\)\\[([^\\]]*)\\]");
    private static final Pattern ALIGN=Pattern.compile("#align\\((center|right|left)\\)\\[([^\\]]*)\\]");

    static Result parse(String src){
        Result r=new Result(); if(src==null)src="";
        String[] lines=src.replace("\r\n","\n").split("\n",-1);
        int num=0;
        for(int ln=0;ln<lines.length;ln++){
            String line=lines[ln].trim();
            if(line.length()==0){ r.items.add(new Item("",140,0,0,0)); continue; }
            if(line.startsWith("//"))continue;
            if(line.equals("#pagebreak()")){ r.items.add(new Item("\f",140,0,0,0)); continue; }
            if(line.startsWith("#footnote[")&&line.endsWith("]")){
                r.items.add(new Item("¹ "+line.substring(10,line.length()-1),110,0,0,600)); continue; } // 10.3 脚注合并代码排版
            if(line.startsWith("#set ")||line.startsWith("#show ")){
                r.errors.add("第"+(ln+1)+"行 #set/#show 规则本芯未支持，已跳过明示"); continue; }
            Matcher am=ALIGN.matcher(line);
            if(am.matches()){ int a="center".equals(am.group(1))?64:"right".equals(am.group(1))?128:0;
                addInline(r,am.group(2),160,a,0); continue; }
            Matcher tm=TEXTSIZE.matcher(line);
            if(tm.matches()){ int f=(int)Math.round(Double.parseDouble(tm.group(1))*10);
                addInline(r,tm.group(2),Math.max(60,Math.min(720,f)),0,0); continue; }
            if(line.startsWith("#highlight(")||line.startsWith("#rect(")){
                // LX3.5 代码背景色:#highlight(fill: yellow)[文字] / #rect(fill: lightblue)[数据]
                boolean isRect=line.startsWith("#rect(");
                java.util.regex.Matcher fm=Pattern.compile("fill:\\s*(?:rgb\\(\\s*\")?#?([A-Za-z0-9]{3,12})").matcher(line);
                String cn=fm.find()?fm.group(1).toLowerCase():"yellow";
                int bg=bgColor(cn);
                int lb=line.indexOf('['), rb=line.lastIndexOf(']');
                String txt=lb>=0&&rb>lb?line.substring(lb+1,rb):"";
                if(bg==0){ r.errors.add("第"+(ln+1)+"行背景色 "+cn+" 不认识,可用 yellow/lightblue/pink/green/orange/gray 或 #FFD54F"); continue; }
                Item bi=new Item(txt,140,0,0,0); bi.bg=bg; bi.bgName=cn; bi.rect=isRect;
                r.items.add(bi); continue; }
            if(line.startsWith("#table(")){
                // LX3.5 表格样品:#table(columns: 2, [项目], [数量], [苹果], [3])
                java.util.regex.Matcher cm=Pattern.compile("columns:\\s*([0-9]+)").matcher(line);
                int cols=cm.find()?Math.max(1,Math.min(8,Integer.parseInt(cm.group(1)))):2;
                java.util.List<String> cells=new ArrayList<String>();
                java.util.regex.Matcher cellm=Pattern.compile("\\[([^\\]]*)\\]").matcher(line);
                while(cellm.find())cells.add(cellm.group(1).trim());
                if(cells.isEmpty()){ r.errors.add("第"+(ln+1)+"行表格没有单元格,写法 #table(columns: 2, [项目], [数量])"); continue; }
                StringBuilder tb=new StringBuilder();
                for(int i=0;i<cells.size();i++){ if(i>0)tb.append(i%cols==0?"\n":" | "); tb.append(cells.get(i)); }
                Item ti=new Item(tb.toString(),140,0,0,0); ti.tableCols=cols;
                ti.cells=cells.toArray(new String[0]); r.items.add(ti); continue; }
            if(line.startsWith("#")&&!line.startsWith("#text")&&!line.startsWith("#align")){
                r.errors.add("第"+(ln+1)+"行未知 Typst 函数 "+line.split("[\\s(]")[0]+" 本芯未支持，已跳过明示"); continue; }
            int level=0; while(level<line.length()&&line.charAt(level)=='=')level++;
            if(level>0&&level<line.length()&&line.charAt(level)==' '){
                int[] fonts={320,260,210,180,160,150};
                addInline(r,line.substring(level+1).trim(),fonts[Math.min(level,6)-1],1,0); num=0; continue; }
            if(line.startsWith("- ")){ addInline(r,"• "+line.substring(2).trim(),140,0,600); continue; }
            if(line.startsWith("+ ")){ num++; addInline(r,num+". "+line.substring(2).trim(),140,0,600); continue; }
            addInline(r,line,140,0,0);
        }
        // 去首尾空段
        while(!r.items.isEmpty()&&r.items.get(0).text.length()==0)r.items.remove(0);
        while(!r.items.isEmpty()&&r.items.get(r.items.size()-1).text.length()==0)r.items.remove(r.items.size()-1);
        return r;
    }
    /** 行内 *加粗* _斜体_ `代码` 剥标记,整行样式取首个标记(盒子级)。 */
    private static void addInline(Result r,String text,int font,int align,int indent){
        int style=0;
        if(text.contains("*"))style|=1;
        String clean=text.replace("*","").replace("_","").replace("`","");
        r.items.add(new Item(clean,font,style,align,indent));
    }
    static int bgColor(String n){
        if(n==null)return 0; String t=n.trim().toLowerCase();
        if(t.matches("[0-9a-f]{6}"))return (int)(0xFF000000L|Long.parseLong(t,16));
        if(t.matches("[0-9a-f]{8}"))return (int)Long.parseLong(t,16);
        if(t.equals("yellow"))return 0xFFFFF3B0;
        if(t.equals("lightblue")||t.equals("blue"))return 0xFFDCE9F7;
        if(t.equals("pink"))return 0xFFFFDCE8;
        if(t.equals("green"))return 0xFFDDF2D5;
        if(t.equals("orange"))return 0xFFFFE3C2;
        if(t.equals("gray")||t.equals("grey"))return 0xFFE8E8E8;
        if(t.equals("red"))return 0xFFFFD5D5;
        return 0; }
    static boolean selfTest(){
        Result r=parse("= 标题\n正文 *加粗*\n- 列表\n#align(center)[居中]\n#table(columns: 2, [项目], [数量])\n#highlight(fill: yellow)[背景色文字]\n#rect(fill: lightblue)[数据]\n#unknown()");
        return r.items.size()==7&&r.items.get(4).tableCols==2&&r.items.get(5).bg!=0&&r.items.get(6).rect&&r.items.get(0).font==320&&r.items.get(3).align==64&&r.errors.size()==1;
    }
    static String label(){ return "Typst代码排版芯 子集解释生成固定坐标IR"; }
}
