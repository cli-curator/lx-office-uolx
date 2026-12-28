package com.lx.office;
import java.util.*;
/** 批量修改档案脚本：矩阵生成图层，人手可二次精调。语法每行：
 *  rect x y w h #RRGGBB / text x y 内容 / grid cols rows dx dy w h #RRGGBB */
public final class BatchScript {
  public static final String DESC="批量脚本矩阵生成 批量修改档案";
  public static String run(String script){
    StringBuilder out=new StringBuilder("["); boolean first=true; int z=10;
    for(String line: script.split("\n")){
      String[] t=line.trim().split("\\s+"); if(t.length==0||t[0].length()==0) continue;
      try{
        if("rect".equals(t[0])&&t.length>=6){
          if(!first)out.append(","); first=false;
          out.append(layer("shape",t[1],t[2],t[3],t[4],t[5],"",z++));
        }else if("text".equals(t[0])&&t.length>=4){
          if(!first)out.append(","); first=false;
          StringBuilder txt=new StringBuilder(); for(int i=3;i<t.length;i++){if(i>3)txt.append(" ");txt.append(t[i]);}
          out.append(layer("text",t[1],t[2],"220","36","#222222",txt.toString(),z++));
        }else if("grid".equals(t[0])&&t.length>=8){
          int cols=Integer.parseInt(t[1]),rows=Integer.parseInt(t[2]);
          float dx=Float.parseFloat(t[3]),dy=Float.parseFloat(t[4]);
          for(int r=0;r<rows;r++)for(int c=0;c<cols;c++){
            if(!first)out.append(","); first=false;
            out.append(layer("shape",String.valueOf(40+c*dx),String.valueOf(40+r*dy),t[5],t[6],t[7],"",z++));
          }
        }
      }catch(Exception ignored){}
    }
    return out.append("]").toString();
  }
  static String layer(String type,String x,String y,String w,String h,String color,String text,int z){
    return "{\"type\":\""+type+"\",\"x\":"+x+",\"y\":"+y+",\"w\":"+w+",\"h\":"+h+
      ",\"color\":\""+color+"\",\"text\":\""+text.replace("\\","").replace("\"","")+"\",\"z\":"+z+"}";
  }
}
