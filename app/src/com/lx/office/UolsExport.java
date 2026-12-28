package com.lx.office;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.regex.*;
import java.util.zip.*;
/** .uols 导出：对标 .dotm 模板加宏，结构套 DOCX 家族 OPC/ZIP+XML+rels。
 *  绘画办公锚点图层，宏声明式绝不自动执行，能力边界强校验后才交付。
 *  与 Python SDK uols.py 同部件同口径，导出后可被其 parse/preview 重开核对。 */
final class UolsExport {
  private UolsExport(){}
  static final String MIME="application/vnd.uol.template-macro+xml+zip";
  private static String esc(String s){ return s==null?"":s.replace("&","&amp;")
      .replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;"); }
  private static String sha(byte[] b) throws Exception{
    byte[] d=MessageDigest.getInstance("SHA-256").digest(b);
    StringBuilder s=new StringBuilder(); for(byte x:d)s.append(String.format("%02x",x));
    return s.toString(); }
  private static byte[] x(String body){ return ("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"+body)
      .getBytes(StandardCharsets.UTF_8); }
  /** doc -> .uols 字节。模板字段 {{字段}} 自动登记，宏为批量脚本声明。 */
  static byte[] build(OfficeDual.Doc doc) throws Exception{
    LinkedHashMap<String,byte[]> parts=new LinkedHashMap<String,byte[]>();
    StringBuilder docXml=new StringBuilder(
      "<uol:document xmlns:uol=\"http://uol.org/uols/2026\" serial=\"10034-8\" version=\"1.0\" format=\"uols\" template=\"true\" macro=\"true\">");
    StringBuilder tpl=new StringBuilder(
      "<uol:template xmlns:uol=\"http://uol.org/uols/2026\" name=\""+esc(doc.title)+"\" masterLocked=\"true\">");
    Pattern field=Pattern.compile("\\{\\{(.+?)\\}\\}");
    int z=0;
    for(OfficeDual.Page pg:doc.pages){
      docXml.append("<uol:page widthMm=\"").append(pg.w/100).append("\" heightMm=\"")
        .append(pg.h/100).append("\" ppi=\"").append(doc.ppi)
        .append("\" color=\"").append(doc.cmykMode?"CMYK":"ARGB").append("\">");
      for(OfficeDual.Box b:pg.boxes){
        z++; String id="L"+z; String text=b.text==null?"":b.text;
        boolean ph=field.matcher(text).find();
        String fill=OfficeDual.fmtVal(b,"bg");
        docXml.append("<uol:layer id=\"").append(id).append("\" kind=\"")
          .append(b.kind==1?"image":b.kind==2?"shape":"text")
          .append("\" x=\"").append(b.x/100.0).append("\" y=\"").append(b.y/100.0)
          .append("\" w=\"").append(b.w/100.0).append("\" h=\"").append(b.h/100.0)
          .append("\" z=\"").append(z).append("\" size=\"").append(b.font/10.0)
          .append("\" bold=\"").append((b.style&1)!=0).append("\" fill=\"").append(esc(fill))
          .append("\" locked=\"false\" placeholder=\"").append(ph).append("\"><uol:text>")
          .append(esc(text)).append("</uol:text></uol:layer>");
        Matcher m=field.matcher(text);
        while(m.find()) tpl.append("<uol:field name=\"").append(esc(m.group(1).trim()))
          .append("\" layer=\"").append(id).append("\" required=\"true\"/>");
      }
      docXml.append("</uol:page>");
    }
    docXml.append("</uol:document>");
    tpl.append("<uol:editableRegion name=\"body\" description=\"模板可编辑区 / Editable region\"/></uol:template>");
    parts.put("uol/document.xml",x(docXml.toString()));
    parts.put("uol/template.xml",x(tpl.toString()));
    parts.put("uol/styles.xml",x("<uol:styles xmlns:uol=\"http://uol.org/uols/2026\"><uol:style id=\"Normal\" font=\"LX Sans\" size=\"14\"/></uol:styles>"));
    parts.put("uol/theme.xml",x("<uol:theme xmlns:uol=\"http://uol.org/uols/2026\" accent=\"#1B6FA8\" background=\"#FFFFFF\"/>"));
    parts.put("uol/macros/macroProject.uolmacro",
      "// LX 批量脚本宏，手动运行，绝不自动执行 / Batch macro, manual run only\nbatch grid 3x3\n"
        .getBytes(StandardCharsets.UTF_8));
    parts.put("uol/embeddings/readme.txt",
      ("LX .uols 模板附件 / Template attachment: "+doc.title+"\n").getBytes(StandardCharsets.UTF_8));
    parts.put("docProps/core.xml",x("<cp:coreProperties xmlns:cp=\"http://schemas.openxmlformats.org/package/2006/metadata/core-properties\" "
      +"xmlns:dc=\"http://purl.org/dc/elements/1.1/\" xmlns:uol=\"http://uol.org/uols/2026\"><dc:title>"
      +esc(doc.title)+"</dc:title><uol:serial status=\"10034-8\" version=\"1.0\"/></cp:coreProperties>"));
    parts.put("_rels/.rels",x("<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
      +"<Relationship Id=\"rId1\" Type=\"http://uol.org/officeDocument\" Target=\"uol/document.xml\"/>"
      +"<Relationship Id=\"rId2\" Type=\"http://uol.org/template\" Target=\"uol/template.xml\"/>"
      +"<Relationship Id=\"rId3\" Type=\"http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties\" Target=\"docProps/core.xml\"/>"
      +"<Relationship Id=\"rId4\" Type=\"http://uol.org/macro\" Target=\"uol/macros/macroProject.uolmacro\"/>"
      +"<Relationship Id=\"rId5\" Type=\"http://uol.org/embedding\" Target=\"uol/embeddings/readme.txt\"/></Relationships>"));
    StringBuilder man=new StringBuilder("<uol:hashes xmlns:uol=\"http://uol.org/uols/2026\">");
    for(Map.Entry<String,byte[]> e:parts.entrySet())
      man.append("<uol:part name=\"").append(e.getKey()).append("\" sha256=\"")
         .append(sha(e.getValue())).append("\" size=\"").append(e.getValue().length).append("\"/>");
    parts.put("uol/hashes.xml",x(man.append("</uol:hashes>").toString()));
    parts.put("[Content_Types].xml",x("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
      +"<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
      +"<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
      +"<Default Extension=\"uolmacro\" ContentType=\"application/vnd.uol.macro\"/>"
      +"<Default Extension=\"txt\" ContentType=\"text/plain\"/>"
      +"<Override PartName=\"/uol/document.xml\" ContentType=\"application/vnd.uol.template.main+xml\"/>"
      +"<Override PartName=\"/uol/template.xml\" ContentType=\"application/vnd.uol.template+xml\"/>"
      +"<Override PartName=\"/uol/embeddings/readme.txt\" ContentType=\"application/vnd.uol.embedding\"/></Types>"));
    String v=validate(parts);
    if(v!=null) throw new IllegalStateException("拒绝导出 .uols："+v);
    ByteArrayOutputStream bos=new ByteArrayOutputStream();
    ZipOutputStream zip=new ZipOutputStream(bos);
    for(Map.Entry<String,byte[]> e:parts.entrySet()){
      zip.putNextEntry(new ZipEntry(e.getKey())); zip.write(e.getValue()); zip.closeEntry(); }
    zip.close(); return bos.toByteArray();
  }
  /** 能力边界强校验：必需部件/ContentType/rels 声明/哈希/宏不自动执行。 */
  static String validate(Map<String,byte[]> parts) throws Exception{
    for(String req:new String[]{"[Content_Types].xml","_rels/.rels","uol/document.xml","uol/template.xml","uol/hashes.xml"})
      if(!parts.containsKey(req)) return "缺必需部件 "+req;
    String ct=new String(parts.get("[Content_Types].xml"),StandardCharsets.UTF_8);
    if(!ct.contains("application/vnd.uol.template.main+xml")) return "主部件 ContentType 不符";
    if(!ct.contains("application/vnd.uol.template+xml")) return "模板部件 ContentType 不符";
    String rels=new String(parts.get("_rels/.rels"),StandardCharsets.UTF_8);
    for(String n:parts.keySet())
      if((n.startsWith("uol/macros/")||n.startsWith("uol/embeddings/"))&&!rels.contains(n))
        return "未声明的宏/附件部件 "+n;
    byte[] macroB=parts.get("uol/macros/macroProject.uolmacro");
    String macro=macroB==null?"":new String(macroB,StandardCharsets.UTF_8);
    if(Pattern.compile("(?im)^\\s*(autoexec|onopen|autorun)\\b").matcher(macro).find())
      return "宏含自动执行入口";
    return null;
  }

  // ---------- LX4.6 .uols 导入:能导出就能重开,宏绝不执行 ----------
  static String lastImportStats="";
  static boolean isUols(byte[] data){
    if(data==null||data.length<4||data[0]!='P'||data[1]!='K')return false;
    try{ ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(data));
      ZipEntry e; int n=0;
      while((e=z.getNextEntry())!=null&&n++<200)
        if(e.getName().equals("uol/document.xml")){ z.close(); return true; }
      z.close();
    }catch(Exception ex){}
    return false; }
  static OfficeDual.Doc parse(byte[] data,String name) throws Exception {
    Map<String,byte[]> parts=new LinkedHashMap<String,byte[]>();
    ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(data));
    ZipEntry e;
    while((e=z.getNextEntry())!=null){
      if(e.isDirectory())continue;
      ByteArrayOutputStream o=new ByteArrayOutputStream();
      byte[] buf=new byte[65536]; int n;
      while((n=z.read(buf))>0)o.write(buf,0,n);
      parts.put(e.getName(),o.toByteArray()); }
    z.close();
    String v=validate(parts);
    if(v!=null)throw new Exception("拒绝导入 .uols:"+v);
    // hashes.xml 逐部件核 sha256,不符拒绝不假装打开
    byte[] hb=parts.get("uol/hashes.xml");
    if(hb!=null){
      org.w3c.dom.Element hr=DocxTools.xml(hb).getDocumentElement();
      for(org.w3c.dom.Element pe:DocxTools.kids(hr,"part")){
        String pn=DocxTools.attr(pe,"name"),ph=DocxTools.attr(pe,"sha256");
        byte[] pb=parts.get(pn);
        if(pb==null||ph==null||!sha(pb).equals(ph))
          throw new Exception("拒绝导入 .uols:部件 "+pn+" sha256 校验不符"); } }
    OfficeDual.Doc doc=new OfficeDual.Doc();
    doc.title=name==null?".uols 模板":name.replaceAll("(?i)\\.uols$","");
    byte[] core=parts.get("docProps/core.xml");
    if(core!=null)try{
      org.w3c.dom.NodeList nl=DocxTools.xml(core).getElementsByTagNameNS("*","title");
      if(nl.getLength()>0){ String t=nl.item(0).getTextContent().trim();
        if(t.length()>0)doc.title=t; } }catch(Exception ex){}
    doc.producer="LX Office (.uols 模板加宏导入,宏未执行)";
    org.w3c.dom.Element root=DocxTools.xml(parts.get("uol/document.xml"))
        .getDocumentElement();
    int layers=0,fields=0;
    for(org.w3c.dom.Element pgEl:DocxTools.kids(root,"page")){
      OfficeDual.Page pg=new OfficeDual.Page();
      pg.w=(int)Math.round(dbl(DocxTools.attr(pgEl,"widthMm"),210)*100);
      pg.h=(int)Math.round(dbl(DocxTools.attr(pgEl,"heightMm"),297)*100);
      String ppi=DocxTools.attr(pgEl,"ppi");
      if(ppi!=null)try{ doc.ppi=OfficeDual.clampPpi(Integer.parseInt(ppi)); }
        catch(Exception ex){}
      doc.cmykMode="CMYK".equals(DocxTools.attr(pgEl,"color"));
      for(org.w3c.dom.Element le:DocxTools.kids(pgEl,"layer")){
        String kind=DocxTools.attr(le,"kind");
        org.w3c.dom.Element te=DocxTools.kid(le,"text");
        String text=te==null?"":te.getTextContent();
        if("true".equals(DocxTools.attr(le,"placeholder")))fields++;
        int x=(int)Math.round(dbl(DocxTools.attr(le,"x"),15)*100);
        int y=(int)Math.round(dbl(DocxTools.attr(le,"y"),15)*100);
        int w=(int)Math.round(dbl(DocxTools.attr(le,"w"),100)*100);
        int h=(int)Math.round(dbl(DocxTools.attr(le,"h"),10)*100);
        int font=(int)Math.round(dbl(DocxTools.attr(le,"size"),12)*10);
        // 申报:.uols 导出未带媒体原图,图片层只恢复文字标签,不假装画作还在
        if("image".equals(kind)&&text.trim().length()==0)text="[图片层 · .uols 未带原图]";
        OfficeDual.Box b=new OfficeDual.Box(x,y,Math.max(500,w),Math.max(300,h),
            text,font>0?font:120);
        if("true".equals(DocxTools.attr(le,"bold")))b.style=1;
        if("shape".equals(kind))b.ref="shape:rect";
        pg.boxes.add(b); layers++; }
      doc.pages.add(pg); }
    if(doc.pages.isEmpty())doc.pages.add(new OfficeDual.Page());
    int macros=0,embeds=0;
    for(String pn:parts.keySet()){
      if(pn.startsWith("uol/macros/"))macros++;
      if(pn.startsWith("uol/embeddings/"))embeds++; }
    lastImportStats=".uols 模板加宏:"+doc.pages.size()+" 页 · 图层 "+layers
        +" · 模板字段 "+fields+" · 宏 "+macros+"(未执行) · 附件 "+embeds;
    return doc; }
  private static double dbl(String s,double def){
    if(s==null)return def;
    try{ return Double.parseDouble(s); }catch(Exception ex){ return def; } }
}
