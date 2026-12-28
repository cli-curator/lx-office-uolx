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
      "<uol:document xmlns:uol=\"http://uol.org/uols/2026\" serial=\"reserved\" format=\"uols\" template=\"true\" macro=\"true\">");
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
      +esc(doc.title)+"</dc:title><uol:serial status=\"reserved-pending\"/></cp:coreProperties>"));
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
    String macro=new String(parts.get("uol/macros/macroProject.uolmacro"),StandardCharsets.UTF_8);
    if(Pattern.compile("(?im)^\\s*(autoexec|onopen|autorun)\\b").matcher(macro).find())
      return "宏含自动执行入口";
    return null;
  }
}
