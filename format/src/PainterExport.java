package com.lx.office;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;
/** 画家算法导出：自底向上按 Z 合成同一绝对坐标树，生成 PDF 套。 */
public final class PainterExport {
  public static final String DESC="画家算法导出双套 背景->涂鸦->半透明色块->文字 所见即所得同一坐标树";
  static float num(String s,String k,float d){
    Matcher m=Pattern.compile("\""+k+"\"\\s*:\\s*(-?[0-9.]+)").matcher(s);
    return m.find()?Float.parseFloat(m.group(1)):d;
  }
  static String str(String s,String k){
    Matcher m=Pattern.compile("\""+k+"\"\\s*:\\s*\"([^\"]*)\"").matcher(s);
    return m.find()?m.group(1):"";
  }
  public static byte[] pdf(String stateJson) throws Exception{
    // 按 z 升序画家算法
    List<String> objs=new ArrayList<>();
    Matcher m=Pattern.compile("\\{[^{}]*\\}").matcher(stateJson);
    while(m.find()) objs.add(m.group());
    Collections.sort(objs,new Comparator<String>(){
      public int compare(String a,String b){return Float.compare(num(a,"z",0),num(b,"z",0));}});
    StringBuilder c=new StringBuilder("1 1 1 rg 0 0 595 842 re f\n");
    for(String o:objs){
      if(o.contains("\"hidden\":true")) continue; // 隐藏图层不进 PDF 套，UOL 套保留
      float x=num(o,"x",0),y=num(o,"y",0),w=num(o,"w",80),h=num(o,"h",40);
      String col=str(o,"color"); int rgb=0x1B6AC9;
      try{ if(col.startsWith("#")&&col.length()>=7) rgb=Integer.parseInt(col.substring(1,7),16);}catch(Exception ignored){}
      float r=((rgb>>16)&255)/255f,g=((rgb>>8)&255)/255f,b=(rgb&255)/255f;
      float py=842-y-h;
      if("text".equals(str(o,"type"))){
        String t=str(o,"text").replaceAll("[^\\x20-\\x7E]","?").replace("\\","").replace("(","").replace(")","");
        c.append(String.format(Locale.US,"%.3f %.3f %.3f rg BT /F1 16 Tf %.1f %.1f Td (%s) Tj ET\n",r,g,b,x,py+h-18,t));
      }else{
        c.append(String.format(Locale.US,"%.3f %.3f %.3f rg %.1f %.1f %.1f %.1f re f\n",r,g,b,x,py,w,h));
      }
    }
    byte[] stream=c.toString().getBytes(StandardCharsets.US_ASCII);
    String[] objsPdf={
      "<< /Type /Catalog /Pages 2 0 R >>",
      "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
      "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>",
      null,
      "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"};
    ByteArrayOutputStream bos=new ByteArrayOutputStream();
    bos.write("%PDF-1.7\n%\u00e2\u00e3\u00cf\u00d3\n".getBytes(StandardCharsets.ISO_8859_1));
    long[] off=new long[6];
    for(int i=1;i<=5;i++){
      off[i]=bos.size();
      bos.write((i+" 0 obj\n").getBytes(StandardCharsets.US_ASCII));
      if(i==4){ bos.write(("<< /Length "+stream.length+" >>\nstream\n").getBytes(StandardCharsets.US_ASCII));
        bos.write(stream); bos.write("endstream\n".getBytes(StandardCharsets.US_ASCII)); }
      else bos.write((objsPdf[i-1]+"\n").getBytes(StandardCharsets.US_ASCII));
      bos.write("endobj\n".getBytes(StandardCharsets.US_ASCII));
    }
    long xref=bos.size();
    StringBuilder x=new StringBuilder("xref\n0 6\n0000000000 65535 f \n");
    for(int i=1;i<=5;i++) x.append(String.format(Locale.US,"%010d 00000 n \n",off[i]));
    x.append("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF");
    bos.write(x.toString().getBytes(StandardCharsets.US_ASCII));
    return bos.toByteArray();
  }
}
