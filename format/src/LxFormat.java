package com.lx.office;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;
/** LX 新家族格式核心：基于 WEIF，基座 OXPS，无 XML 无 rels。
 *  .uolx 无宏无附件 .otf RGB/ARGB；.uolm 宏 .ttf +sRGB；.uolt 只附件不支持宏 .otf +sRGB（附件仅 uolt 申报）。
 *  双层魔数：PDF 魔数在前 + 新家族魔数信标，载荷 ZIP 压缩，内置 .sha256。 */
public final class LxFormat {
  /** 全部格式版本编号中央登记（统一指向，只登记一处）：10 文档系 .uotx 10031-1/UOTX-X 10031-3 格式1.5、.uols 10034-8 格式1.0定版；11 办公绘画系 .uolx/.uolm/.uolt 格式1.7矢量画笔向2.0；12 压缩加密系 .part 12007-3/.micb 12007-9。旧信标 LX1.5/旧 PNG 笔画原路可读，结构与画笔不因编号定版而改。 */
  public static final String FORMAT_VERSION="1.7";
  public static final String UOLS_SERIAL="10034-8";
  public static final String UOLS_VERSION="1.0";
  /** 全部自有格式：后缀/编号/版本/定位，表驱动同步界面与文档。 */
  public static final String[][] ALL_FORMATS={
    {".uotx","10031-1","1.5","10文档系 UOTX双套无XML"},
    {".uotx","10031-3","1.5","10文档系 UOTX/X双套XML完整说明"},
    {".uols","10034-8","1.0","10文档系 模板加宏对标dotm半流半声明"},
    {".uolx","11031-7","1.7","11办公绘画 无宏无附件矢量画笔"},
    {".uolm","11032-8","1.7","11办公绘画 只宏矢量画笔"},
    {".uolt","11036-4","1.7","11办公绘画 只附件矢量画笔"},
    {".part","12007-3","现行","12压缩加密 分卷合并校验"},
    {".micb","12007-9","现行","12压缩加密 加密封装"}};
  public static String allFormatsLabel(){
    StringBuilder s=new StringBuilder("全部格式版本编号同步：");
    for(String[] r:ALL_FORMATS) s.append(r[0]).append(" 编号").append(r[1]).append(" 版本").append(r[2]).append(" ").append(r[3]).append("；");
    s.append("外部格式 .pdf/.docx/.xlsx/.ofd/.md/.txt/.png/.jpeg 为外部标准，无自有编号。");
    return s.toString(); }
  public static String uolsLabel(){ return ".uols 序列编号 "+UOLS_SERIAL+"（10 开头文档系）· 版本"+UOLS_VERSION+"定版 · 模板加宏对标dotm · 半流半声明"; }
  public static final String NS = "xmlns:uol=\"http://uol.org\" 命名空间隔离";
  /** 中央表 x3（统一指向）：后缀/编号/信标/MIME/字体/颜色/能力，只登记一处。
   *  Central table x3: ext/serial/tag/mime/font/colors/capability, one place only. */
  public static final String[][] ROWS={
    {".uolx","11031-7","UOLX","application/vnd.uol.document+oxps",".otf","RGB/ARGB","无宏无附件"},
    {".uolm","11032-8","UOLM","application/vnd.uol.macro-enabled+oxps",".ttf","RGB/ARGB+sRGB","只支持宏不支持附件"},
    {".uolt","11036-4","UOLT","application/vnd.uol.template+oxps",".otf","RGB/ARGB+sRGB","只支持附件不支持宏"}};
  public static String[] row(String ext){
    for(String[] r:ROWS) if(r[0].equals(ext)) return r; return ROWS[0]; }
  public static String serial(String ext){ return row(ext)[1]; }
  public static String serialLabel(String ext){
    return ext+" 序列编号 "+serial(ext)+"（11 开头）· 定位办公绘画格式 · 格式"+FORMAT_VERSION+"矢量画笔"; }
  public static String mime(String ext){ return row(ext)[3]; }
  public static String fontExt(String ext){ return row(ext)[4]; }
  public static String colorSpaces(String ext){ return row(ext)[5]; }
  public static String capability(String ext){ return row(ext)[6]; }
  public static boolean allowsMacro(String ext){ return ".uolm".equals(ext); }
  public static boolean allowsAttach(String ext){ return ".uolt".equals(ext); }
  public static String exportLabel(String ext){
    return "编号 "+serial(ext)+" · 办公绘画格式"+FORMAT_VERSION+"矢量画笔 · "+capability(ext)
      +" · 字体 "+fontExt(ext)+" · "+colorSpaces(ext); }
  public static byte[] beacon(String ext){
    return ("\n%"+row(ext)[2]+"-LX"+FORMAT_VERSION+"-WEIF-OXPS "+mime(ext)+" "+colorSpaces(ext)+" "+serial(ext)+"\n").getBytes(StandardCharsets.US_ASCII);
  }
  /** 强校验后缀与内容一致：uolx 发现宏/附件部件直接拒绝，防改名绕过。 */
  public static String validate(String ext, Collection<String> entries){
    for(String e: entries){
      String l=e.toLowerCase(Locale.US);
      if(l.endsWith(".xml")||l.contains(".rels")||l.contains("[content_types]"))
        return "拒绝：无 XML 无 rels 部件 "+e;
      if(".uolx".equals(ext)&&(l.startsWith("macro/")||l.contains("vnd.uol.macro")||l.startsWith("attach/")||l.contains("relationships/attachment")))
        return "拒绝：.uolx 无宏无附件，发现 "+e;
      if(".uolt".equals(ext)&&(l.startsWith("macro/")||l.contains("vnd.uol.macro")))
        return "拒绝：.uolt 只附件不支持宏，发现 "+e;
      if(!".uolm".equals(ext)&&l.startsWith("macro/"))
        return "拒绝：宏仅 .uolm，发现 "+e;
      if(".uolm".equals(ext)&&(l.startsWith("attach/")||l.contains("relationships/attachment")))
        return "拒绝：.uolm 只支持宏不支持附件，发现 "+e;
      if(!".uolt".equals(ext)&&l.startsWith("attach/"))
        return "拒绝：附件仅 .uolt（申报），发现 "+e;
      if(l.startsWith("fonts/")&&!(l.endsWith(fontExt(ext))))
        return "拒绝："+ext+" 字体须 "+fontExt(ext)+"，源轮廓不强转冲突须申报，发现 "+e;
    }
    boolean hasIcc=false;
    for(String e: entries) if(e.toLowerCase(Locale.US).endsWith(".icc")) hasIcc=true;
    if(".uolx".equals(ext)&&hasIcc) return "拒绝：.uolx 仅 RGB/ARGB 无 sRGB .icc 配置";
    if(!".uolx".equals(ext)&&!hasIcc) return "拒绝："+ext+" 须内置 sRGB 配置 .icc";
    if(!entries.contains(".sha256")) return "拒绝：缺内置 .sha256";
    return "强校验通过 "+ext+" "+mime(ext);
  }
  static String sha256(byte[] b) throws Exception{
    byte[] d=MessageDigest.getInstance("SHA-256").digest(b);
    StringBuilder s=new StringBuilder(); for(byte x:d)s.append(String.format("%02x",x)); return s.toString();
  }
  /** 组装载荷 ZIP：二进制索引/图层/调色板/深度子集字体占位/.sha256，无 XML 无 rels。 */
  public static byte[] payload(String ext,String stateJson,String macro,String attachName,byte[] attachBytes,byte[] fontBytes,byte[] iccBytes) throws Exception{
    return payload(ext,stateJson,macro,attachName,attachBytes,fontBytes,iccBytes,null); }
  /** LX2.7 全量保真:媒体原图随包(media/),状态JSON全字段,重开不丢图层。 */
  public static byte[] payload(String ext,String stateJson,String macro,String attachName,byte[] attachBytes,byte[] fontBytes,byte[] iccBytes,Map<String,byte[]> extraParts) throws Exception{
    LinkedHashMap<String,byte[]> parts=new LinkedHashMap<>();
    parts.put("lx/index.bin",("LXIDX1 "+ext+" "+serial(ext)+" 格式"+FORMAT_VERSION+"矢量画笔 办公绘画格式 "+mime(ext)+" "+NS+" 基座OXPS WEIF\n").getBytes(StandardCharsets.UTF_8));
    parts.put("lx/layers.bin",stateJson.getBytes(StandardCharsets.UTF_8));
    parts.put("lx/palette.bin",("调色板 "+colorSpaces(ext)+"\n").getBytes(StandardCharsets.UTF_8));
    parts.put("fonts/deep-subset"+fontExt(ext),
      fontBytes!=null&&fontBytes.length>0?fontBytes:
      ("深度子集字体 ZIP压缩 源轮廓不强转 "+fontExt(ext)+"\n").getBytes(StandardCharsets.UTF_8));
    if(!".uolx".equals(ext)&&iccBytes!=null&&iccBytes.length>0)
      parts.put("color/srgb.icc",iccBytes);
    if(allowsMacro(ext)) parts.put("macro/batch.uolmacro",(macro==null?"":macro).getBytes(StandardCharsets.UTF_8));
    if(allowsAttach(ext)&&attachName!=null&&attachName.length()>0)
      parts.put("attach/"+attachName,attachBytes!=null&&attachBytes.length>0?attachBytes:
        "附件仅.uolt申报".getBytes(StandardCharsets.UTF_8));
    if(extraParts!=null)for(Map.Entry<String,byte[]> e:extraParts.entrySet())
      if(e.getValue()!=null)parts.put(e.getKey(),e.getValue());
    StringBuilder sums=new StringBuilder();
    for(Map.Entry<String,byte[]> e:parts.entrySet()) sums.append(sha256(e.getValue())).append("  ").append(e.getKey()).append("\n");
    parts.put(".sha256",sums.toString().getBytes(StandardCharsets.UTF_8));
    String v=validate(ext,parts.keySet());
    if(v.startsWith("拒绝")) throw new IllegalStateException(v);
    ByteArrayOutputStream bos=new ByteArrayOutputStream();
    ZipOutputStream z=new ZipOutputStream(bos);
    for(Map.Entry<String,byte[]> e:parts.entrySet()){
      ZipEntry ze=new ZipEntry(e.getKey()); ze.setMethod(ZipEntry.DEFLATED);
      z.putNextEntry(ze); z.write(e.getValue()); z.closeEntry();
    }
    z.close(); return bos.toByteArray();
  }
  /** 双套并列：PDF 套在前 + 双层魔数信标 + ZIP 载荷。 */
  public static byte[] dual(byte[] pdf,String ext,String stateJson,String macro,String attachName,byte[] attachBytes,byte[] fontBytes,byte[] iccBytes) throws Exception{
    return dual(pdf,ext,stateJson,macro,attachName,attachBytes,fontBytes,iccBytes,null); }
  public static byte[] dual(byte[] pdf,String ext,String stateJson,String macro,String attachName,byte[] attachBytes,byte[] fontBytes,byte[] iccBytes,Map<String,byte[]> extraParts) throws Exception{
    ByteArrayOutputStream bos=new ByteArrayOutputStream();
    bos.write(pdf); bos.write(beacon(ext)); bos.write(payload(ext,stateJson,macro,attachName,attachBytes,fontBytes,iccBytes,extraParts));
    return bos.toByteArray();
  }
  // ---------- 字体按用字子集瘦身（LX3.3）：只留文档实际用字 ----------
  static int fu16(byte[] b,int o){ return ((b[o]&0xff)<<8)|(b[o+1]&0xff); }
  static long fu32(byte[] b,int o){ return ((long)fu16(b,o)<<16)|fu16(b,o+2); }
  static Map<String,int[]> sfntTables(byte[] d){
    Map<String,int[]> tab=new HashMap<String,int[]>();
    int n=fu16(d,4);
    for(int i=0;i<n;i++){ int o=12+i*16;
      try{ tab.put(new String(d,o,4,"ISO-8859-1"),
        new int[]{(int)fu32(d,o+8),(int)fu32(d,o+12),o}); }catch(Exception e){} }
    return tab; }
  /** cmap format4/12 查 gid（与 VectorPdf 同口径，OTF 无 loca 不能走 Font 类）。 */
  static int cmapGid(byte[] d,Map<String,int[]> tab,int cp){
    int[] cmap=tab.get("cmap"); if(cmap==null)return 0;
    int nsub=fu16(d,cmap[0]+2),best=-1,cmapOff=0,cmapFmt=0;
    for(int i=0;i<nsub;i++){ int rec=cmap[0]+4+i*8;
      int plat=fu16(d,rec),enc=fu16(d,rec+2);
      int off=cmap[0]+(int)fu32(d,rec+4),fmt=fu16(d,off);
      int score=(fmt==12?40:fmt==4?20:0)+(plat==3&&enc==10?4:plat==3?2:plat==0?1:0);
      if(score>best){ best=score; cmapOff=off; cmapFmt=fmt; } }
    if(cmapFmt==12){ int n=(int)fu32(d,cmapOff+12),lo=0,hi=n-1;
      while(lo<=hi){ int mid=(lo+hi)/2,o=cmapOff+16+mid*12;
        long s=fu32(d,o),e=fu32(d,o+4);
        if(cp<s)hi=mid-1; else if(cp>e)lo=mid+1;
        else return (int)(fu32(d,o+8)+(cp-s)); }
      return 0; }
    if(cmapFmt!=4)return 0;
    int segCount=fu16(d,cmapOff+6)/2;
    int endOff=cmapOff+14,startOff=endOff+2*segCount+2;
    int deltaOff=startOff+2*segCount,rangeOff=deltaOff+2*segCount;
    for(int i=0;i<segCount;i++){ int end=fu16(d,endOff+i*2);
      if(cp>end)continue;
      int start=fu16(d,startOff+i*2); if(cp<start)return 0;
      int delta=(short)fu16(d,deltaOff+i*2),ro=fu16(d,rangeOff+i*2);
      if(ro==0)return (cp+delta)&0xffff;
      int gi=fu16(d,rangeOff+i*2+ro+(cp-start)*2);
      return gi==0?0:(gi+delta)&0xffff; }
    return 0; }
  static Set<Integer> usedGids(byte[] d,String usedText){
    Map<String,int[]> tab=sfntTables(d);
    Set<Integer> used=new HashSet<Integer>(); used.add(0);
    if(usedText!=null)for(int i=0;i<usedText.length();){
      int cp=usedText.codePointAt(i); i+=Character.charCount(cp);
      int g=cmapGid(d,tab,cp); if(g>0)used.add(g); }
    return used; }
  static int cffIndexEnd(byte[] d,int off){
    int count=fu16(d,off); if(count==0)return off+2;
    int offSize=d[off+2]&0xff;
    long last=0; int o=off+3+count*offSize;
    for(int i=0;i<offSize;i++)last=(last<<8)|(d[o+i]&0xff);
    return off+3+(count+1)*offSize+(int)last-1; }
  /** TopDict 解析找 CharStrings 偏移（operator 17）。 */
  static int cffCharStringsOff(byte[] d,int cffOff){
    int p=cffOff+(d[cffOff+2]&0xff); // header
    p=cffIndexEnd(d,p); // Name INDEX
    int topStart=p;
    int count=fu16(d,p),offSize=d[p+2]&0xff;
    long first=0; for(int i=0;i<offSize;i++)first=(first<<8)|(d[p+3+i]&0xff);
    long second=0; for(int i=0;i<offSize;i++)second=(second<<8)|(d[p+3+offSize+i]&0xff);
    int dictOff=topStart+3+(count+1)*offSize+(int)first-1;
    int dictEnd=topStart+3+(count+1)*offSize+(int)second-1;
    List<Double> stack=new ArrayList<Double>();
    int i=dictOff;
    while(i<dictEnd){ int b=d[i]&0xff;
      if(b==28){ stack.add((double)(short)fu16(d,i+1)); i+=3; }
      else if(b==29){ stack.add((double)(int)fu32(d,i+1)); i+=5; }
      else if(b==30){ i++; StringBuilder sb=new StringBuilder();
        boolean done=false;
        while(i<dictEnd&&!done){ int v=d[i++]&0xff;
          for(int k=0;k<2;k++){ int nib=k==0?v>>4:v&15;
            if(nib<10)sb.append((char)('0'+nib));
            else if(nib==10)sb.append('.');
            else if(nib==11)sb.append('E');
            else if(nib==12)sb.append("E-");
            else if(nib==14)sb.append('-');
            else if(nib==15)done=true; } }
        try{ stack.add(Double.parseDouble(sb.toString())); }catch(Exception e){ stack.add(0.0); } }
      else if(b>=32&&b<=246){ stack.add((double)(b-139)); i++; }
      else if(b>=247&&b<=250){ stack.add((double)((b-247)*256+(d[i+1]&0xff)+108)); i+=2; }
      else if(b>=251&&b<=254){ stack.add((double)(-(b-251)*256-(d[i+1]&0xff)-108)); i+=2; }
      else if(b==12){ stack.clear(); i+=2; }
      else { if(b==17&&!stack.isEmpty())return (int)Math.round(stack.get(stack.size()-1));
        stack.clear(); i++; } }
    return -1; }
  /** 字体按用字子集：TTF 走 glyf retain-GID 真子集；OTF(CFF) 保留 GID 清空未用字形
   *  （endchar+零填充，ZIP 压缩后大幅瘦身）并去掉布局表内容。失败回原字体不假成功。 */
  public static byte[] subsetFont(String ext,byte[] fontBytes,String usedText){
    if(fontBytes==null||fontBytes.length<12)return fontBytes;
    try{
      Map<String,int[]> tab=sfntTables(fontBytes);
      Set<Integer> used=usedGids(fontBytes,usedText);
      if(tab.containsKey("glyf")){
        VectorPdf.Font f=new VectorPdf.Font(fontBytes);
        return f.subset(used); }
      int[] cff=tab.get("CFF "); if(cff==null)return fontBytes;
      byte[] d=fontBytes.clone();
      int csRel=cffCharStringsOff(d,cff[0]); if(csRel<0)return fontBytes;
      int idx=cff[0]+csRel;
      int count=fu16(d,idx),offSize=d[idx+2]&0xff;
      long[] offs=new long[count+1];
      for(int i=0;i<=count;i++){ long v=0; int o=idx+3+i*offSize;
        for(int k=0;k<offSize;k++)v=(v<<8)|(d[o+k]&0xff); offs[i]=v; }
      int dataStart=idx+3+(count+1)*offSize-1;
      for(int gid=0;gid<count;gid++){ if(used.contains(gid))continue;
        int s=dataStart+(int)offs[gid],e=dataStart+(int)offs[gid+1];
        if(e>s&&s>=0&&e<=d.length){ d[s]=14; // endchar 空字形
          for(int j=s+1;j<e;j++)d[j]=0; } }
      // 布局/竖排表子集后不用：清内容改未知标签，解析器跳过，ZIP 压缩瘦身
      for(String tag:new String[]{"GPOS","GSUB","VORG","vhea","vmtx"}){
        int[] t=tab.get(tag); if(t==null)continue;
        for(int j=t[0];j<t[0]+t[1]&&j<d.length;j++)d[j]=0;
        byte[] z="zzzz".getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(z,0,d,t[2],4);
        d[t[2]+4]=d[t[2]+5]=d[t[2]+6]=d[t[2]+7]=0; }
      // head checkSumAdjustment 重算
      int[] head=tab.get("head");
      if(head!=null){ d[head[0]+8]=d[head[0]+9]=d[head[0]+10]=d[head[0]+11]=0;
        long adj=(0xB1B0AFBAL-VectorPdf.Font.checksum(d))&0xffffffffL;
        d[head[0]+8]=(byte)(adj>>24); d[head[0]+9]=(byte)(adj>>16);
        d[head[0]+10]=(byte)(adj>>8); d[head[0]+11]=(byte)adj; }
      return d;
    }catch(Throwable e){ return fontBytes; } }
}
