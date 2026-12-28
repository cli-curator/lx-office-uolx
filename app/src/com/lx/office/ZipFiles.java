package com.lx.office;
import java.nio.charset.Charset;
import java.util.HashSet;
import java.util.Set;

/** 6.0 整包 ZIP 全部文件导入:文件分类/安全显示名/代码预览解码(纯逻辑,可桌面测)。
 *  ZIP 里每一个文件都进 Office 私有目录与最近列表;打开时按类型分流:
 *  文档进编辑器,代码/文本进等宽预览,图片进图片预览,压缩包可再整包导入,
 *  其余二进制明示已保存暂无预览,不假装能打开。
 *  6.2:分类以内容魔数为准,扩展名只作参考。最近列表存的是文档标题
 *  (如协议合订本标题无后缀、自定义后缀文件 / custom-suffix file 实为 PDF 字节),旧版只看
 *  显示名后缀把真文档误判成未知文件「暂无此类预览」;现嗅探文件头
 *  魔数(PDF/UOTX信标/MICB/ZIP容器条目/图片/音视频/文本)再分流。 */
public final class ZipFiles {
    public static final int DOC=0, CODE=1, TEXT=2, IMAGE=3, ARCHIVE=4, BINARY=5;
    private ZipFiles(){}

    private static Set<String> set(String s){ Set<String> o=new HashSet<String>();
        for(String x:s.split(" "))o.add(x); return o; }
    private static final Set<String> DOC_EXT=set("uotx pdf docx ofd micb");
    private static final Set<String> IMG_EXT=set("png jpg jpeg gif webp bmp ico svg avif heic heif tif tiff");
    private static final Set<String> ARC_EXT=set("zip jar war ear apk aab tar gz tgz bz2 xz 7z rar part");
    private static final Set<String> CODE_EXT=set(
        "java kt kts scala groovy gradle js mjs cjs ts tsx jsx vue svelte html htm xhtml css scss less sass styl "
        +"json json5 jsonc xml xsl xslt xsd plist properties toml yaml yml ini cfg conf env "
        +"py pyw rb php pl pm lua r swift go rs c h cpp cxx cc hh hpp cs fs fsx vb vbs "
        +"sh bash zsh fish ps1 psm1 bat cmd sql graphql gql proto thrift sol dart ex exs erl hrl "
        +"hs lhs ml mli clj cljs edn nim zig v d pas pp asm s f f90 f95 for tex bib sty cls "
        +"diff patch smali reg awk sed vim el lisp scm ss rkt jl m mm cu cuh glsl hlsl wgsl "
        +"dockerfile makefile cmake mk ninja bazel bzl star toml lock sum mod work");
    private static final Set<String> TEXT_EXT=set("txt text md markdown rst log csv tsv srt vtt ass lrc");
    private static final Set<String> CODE_NAME=set(
        "dockerfile makefile cmakelists.txt .gitignore .gitattributes .editorconfig .npmrc .babelrc "
        +"license licence copying notice authors changelog readme gemfile rakefile podfile brewfile vagrantfile");

    public static String ext(String name){
        if(name==null)return "";
        String b=name.replace('\\','/');
        int s=b.lastIndexOf('/'); if(s>=0)b=b.substring(s+1);
        int d=b.lastIndexOf('.');
        if(d<=0||d==b.length()-1)return "";
        return b.substring(d+1).toLowerCase(java.util.Locale.US); }
    public static String baseName(String name){
        if(name==null)return "";
        String b=name.replace('\\','/');
        int s=b.lastIndexOf('/'); return s>=0?b.substring(s+1):b; }

    public static int kind(String name){
        String b=baseName(name).toLowerCase(java.util.Locale.US);
        String e=ext(name);
        if(DOC_EXT.contains(e))return DOC;
        if(e.equals("svg"))return CODE; // SVG 是 XML 文本,代码预览看源码
        if(IMG_EXT.contains(e))return IMAGE;
        if(ARC_EXT.contains(e))return ARCHIVE;
        if(CODE_EXT.contains(e)||CODE_NAME.contains(b))return CODE;
        if(TEXT_EXT.contains(e)||b.startsWith("readme")||b.startsWith("license")||b.startsWith("changelog"))
            return TEXT;
        return BINARY; }
    // 7.3 种类标签/徽标表驱动(下标=种类码,越界走文件/·)
    private static final String[][] KIND_TABLE={
        {"文档","U"},{"代码","</>"},{"文本","文"},{"图片","图"},{"压缩包","ZIP"}};
    public static String kindLabel(int k){
        return k>=0&&k<KIND_TABLE.length?KIND_TABLE[k][0]:"文件"; }
    public static String badge(int k){
        return k>=0&&k<KIND_TABLE.length?KIND_TABLE[k][1]:"·"; }
    public static boolean previewableText(int k){ return k==CODE||k==TEXT; }

    // ---------- 6.2 内容魔数嗅探(纯逻辑,桌面可测) ----------
    /** UOTX 16B 魔数(信标 @14 或纯 UOTX @0 或载荷前)。 */
    public static final byte[] UOTX_MAGIC={'U','O','T','X',0,1,1,0,'W','E','I','F',0x10,3,0,1};
    public static boolean hasUotxMagic(byte[] d,int len){
        if(d==null)return false; int n=Math.min(len,d.length);
        for(int i=0;i+16<=n;i++){ boolean ok=true;
            for(int j=0;j<16;j++)if(d[i+j]!=UOTX_MAGIC[j]){ok=false;break;}
            if(ok)return true; }
        return false; }
    private static boolean starts(byte[] d,int len,int off,String s){
        if(d==null||len<off+s.length()||d.length<off+s.length())return false;
        for(int i=0;i<s.length();i++)if(d[off+i]!=(byte)s.charAt(i))return false;
        return true; }
    private static boolean bytesAt(byte[] d,int len,int off,int... bs){
        if(d==null||len<off+bs.length||d.length<off+bs.length)return false;
        for(int i=0;i<bs.length;i++)if((d[off+i]&0xff)!=bs[i])return false;
        return true; }
    /** 是否 ZIP 容器头(PK\x03\x04 / 空包 PK\x05\x06 / 分卷 PK\x07\x08)。 */
    public static boolean isZipHead(byte[] d,int len){
        return bytesAt(d,len,0,'P','K',3,4)||bytesAt(d,len,0,'P','K',5,6)
            ||bytesAt(d,len,0,'P','K',7,8); }
    /** ZIP 容器条目名判定文档:UOTX(document.fb)/DOCX/OFD/XLSX/PPTX 等
     *  Office 容器都算文档进编辑器或明示;普通 ZIP 返回 ARCHIVE。 */
    public static int kindOfZipEntries(java.util.Collection<String> names){
        if(names==null)return ARCHIVE;
        for(String n:names){ if(n==null)continue;
            // 只认编辑器真能解析的容器;XLSX/PPTX 等走压缩包整包导入预览部件,不冒充能打开
            if(n.equals("uotx/document.fb")||n.equals("uotx/document.xml")
                ||n.equals("word/document.xml")||n.equals("OFD.xml")
                ||n.startsWith("Doc_0/")&&n.endsWith("Document.xml"))
                return DOC; }
        return ARCHIVE; }
    /** 按文件头魔数判类型;判不出返回 -1,调用方再退回扩展名。
     *  head 建议至少前 64KB(UOTX 信标在头部,PDF 头在前 1KB 内)。 */
    public static int sniffKind(byte[] d,int len){
        if(d==null||len<=0)return -1; int n=Math.min(len,d.length);
        // UOTX 双套:PDF 头 + 信标,或纯 UOTX 魔数在头
        if(hasUotxMagic(d,n))return DOC;
        // PDF:%PDF- 应在文件头附近(容忍少量前导字节)
        for(int i=0;i+5<=Math.min(n,1024);i++)
            if(starts(d,n,i,"%PDF-"))return DOC;
        // MICB 加密包
        if(bytesAt(d,n,0,'M','I','C','B',1))return DOC;
        // 图片魔数
        if(bytesAt(d,n,0,0x89,'P','N','G',0x0d,0x0a,0x1a,0x0a))return IMAGE;
        if(bytesAt(d,n,0,0xff,0xd8,0xff))return IMAGE;
        if(starts(d,n,0,"GIF87a")||starts(d,n,0,"GIF89a"))return IMAGE;
        if(starts(d,n,0,"RIFF")&&starts(d,n,8,"WEBP"))return IMAGE;
        if(starts(d,n,0,"BM")&&n>14)return IMAGE;
        if(bytesAt(d,n,0,0,0,1,0)||bytesAt(d,n,0,0,0,2,0))return IMAGE; // ico/cur
        if(bytesAt(d,n,4,'f','t','y','p')){ // mp4/mov/heic/avif 家族
            String brand=n>=12?new String(d,8,4,Charset.forName("US-ASCII")):"";
            if(brand.startsWith("heic")||brand.startsWith("heix")||brand.startsWith("mif")
                ||brand.startsWith("avif")||brand.startsWith("avis"))return IMAGE;
            return BINARY; }
        // ZIP 容器:条目判定在调用方(需读中央目录),这里先报 ARCHIVE,
        // 调用方若查到文档条目再升级 DOC。
        if(isZipHead(d,n))return ARCHIVE;
        // gzip/bzip2/xz/7z/rar/zstd 压缩魔数
        if(bytesAt(d,n,0,0x1f,0x8b)||starts(d,n,0,"BZh")
            ||bytesAt(d,n,0,0xfd,'7','z','X','Z',0)
            ||bytesAt(d,n,0,'7','z',0xbc,0xaf,0x27,0x1c)
            ||bytesAt(d,n,0,'R','a','r','!',0x1a,0x07)
            ||bytesAt(d,n,0,0x28,0xb5,0x2f,0xfd))return ARCHIVE;
        // ELF/PE 可执行:二进制,不预览
        if(bytesAt(d,n,0,0x7f,'E','L','F')||bytesAt(d,n,0,'M','Z'))return BINARY;
        // 纯文本/代码:无 NUL 且可 UTF-8 解码(容忍 BOM)
        if(looksText(d,n))return TEXT;
        return -1; }
    public static boolean looksText(byte[] d,int len){
        if(d==null||len<=0)return false; int n=Math.min(len,8192);
        int off=0;
        if(bytesAt(d,n,0,0xef,0xbb,0xbf))off=3;
        else if(bytesAt(d,n,0,0xff,0xfe)||bytesAt(d,n,0,0xfe,0xff))return true; // UTF-16 文本
        int ctrl=0;
        for(int i=off;i<n;i++){ int c=d[i]&0xff;
            if(c==0)return false;
            if(c<0x09||(c>0x0d&&c<0x20&&c!=0x1b))ctrl++; }
        if(ctrl>n/32+2)return false;
        try{ java.nio.charset.CharsetDecoder dec=Charset.forName("UTF-8").newDecoder()
                .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT);
            // 尾部可能截断多字节字符,退掉最后 3 字节再验
            int end=Math.max(off,n-3);
            dec.decode(java.nio.ByteBuffer.wrap(d,off,end-off)); return true;
        }catch(Exception e){ return false; } }
    /** 显示名 + 实际文件名双判:显示名是标题时看实际文件名后缀,
     *  两者都判不出才 BINARY。内容嗅探由调用方在此之上覆盖。 */
    public static int kindFor(String displayName,String actualName){
        int k2=kind(actualName);
        if(k2==DOC)return DOC; // 实际文件是文档,标题再像代码也按文档
        int k=kind(displayName);
        if(k!=BINARY)return k;
        return k2; }

    /** ZIP 条目名 -> 安全显示名:保留相对路径(同名文件靠路径区分),
     *  去掉绝对路径与 ../ 穿越段,去掉会破坏最近列表格式的 | 与换行。 */
    public static String displayName(String entry){
        if(entry==null)return "未命名文件";
        String p=entry.replace('\\','/');
        StringBuilder sb=new StringBuilder();
        for(String seg:p.split("/")){
            if(seg.length()==0||seg.equals(".")||seg.equals(".."))continue;
            if(sb.length()>0)sb.append('/');
            sb.append(seg.replace('|','_').replace('\n','_').replace('\r','_')); }
        String out=sb.toString().trim();
        return out.length()==0?"未命名文件":out; }

    public static String humanSize(long n){
        if(n<1024)return n+" B";
        if(n<1024*1024)return String.format(java.util.Locale.US,"%.1f KB",n/1024.0);
        if(n<1024L*1024*1024)return String.format(java.util.Locale.US,"%.1f MB",n/1048576.0);
        return String.format(java.util.Locale.US,"%.2f GB",n/1073741824.0); }

    /** 代码/文本预览解码:BOM 识别 UTF-8/UTF-16,其余按 UTF-8(坏字节替换不崩);
     *  二进制混入(大量 NUL)明示。maxChars 截断并在尾部申报。 */
    public static String decodePreview(byte[] data,int maxChars){
        if(data==null||data.length==0)return "（空文件）";
        Charset cs=Charset.forName("UTF-8"); int off=0;
        if(data.length>=3&&(data[0]&0xff)==0xef&&(data[1]&0xff)==0xbb&&(data[2]&0xff)==0xbf)off=3;
        else if(data.length>=2&&(data[0]&0xff)==0xff&&(data[1]&0xff)==0xfe){ cs=Charset.forName("UTF-16LE"); off=2; }
        else if(data.length>=2&&(data[0]&0xff)==0xfe&&(data[1]&0xff)==0xff){ cs=Charset.forName("UTF-16BE"); off=2; }
        int nul=0,probe=Math.min(data.length,4096);
        for(int i=off;i<probe;i++)if(data[i]==0)nul++;
        if(off==0&&nul>probe/16)return "（内容含大量二进制字节，不是纯文本代码，已保存原文件，暂不预览）";
        String s=new String(data,off,data.length-off,cs);
        s=s.replace("\r\n","\n").replace('\r','\n');
        if(s.length()>maxChars)
            s=s.substring(0,maxChars)+"\n\n…（预览截断：共 "+s.length()+" 字符，只显示前 "+maxChars+"，原文件完整保存）";
        return s; }

    /** 加行号(右对齐),行数上限申报。 */
    public static String withLineNumbers(String s,int maxLines){
        if(s==null)return "";
        String[] lines=s.split("\n",-1);
        int n=Math.min(lines.length,maxLines);
        int w=String.valueOf(n).length();
        StringBuilder sb=new StringBuilder(s.length()+n*(w+2));
        for(int i=0;i<n;i++){
            String num=String.valueOf(i+1);
            for(int k=num.length();k<w;k++)sb.append(' ');
            sb.append(num).append("  ").append(lines[i]);
            if(i<n-1)sb.append('\n'); }
        if(lines.length>maxLines)
            sb.append("\n…（共 ").append(lines.length).append(" 行，只显示前 ")
              .append(maxLines).append(" 行，原文件完整保存）");
        return sb.toString(); }
    public static int lineCount(String s){
        if(s==null||s.length()==0)return 0;
        int n=1; for(int i=0;i<s.length();i++)if(s.charAt(i)=='\n')n++;
        return s.endsWith("\n")?n-1:n; }
}
