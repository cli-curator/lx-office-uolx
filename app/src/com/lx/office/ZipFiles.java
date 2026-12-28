package com.lx.office;
import java.nio.charset.Charset;
import java.util.HashSet;
import java.util.Set;

/** 6.0 整包 ZIP 全部文件导入:文件分类/安全显示名/代码预览解码(纯逻辑,可桌面测)。
 *  ZIP 里每一个文件都进 Office 私有目录与最近列表;打开时按类型分流:
 *  文档进编辑器,代码/文本进等宽预览,图片进图片预览,压缩包可再整包导入,
 *  其余二进制明示已保存暂无预览,不假装能打开。
 *  6.2:分类以内容魔数为准,扩展名只作参考。最近列表存的是文档标题
 *  (如协议合订本标题无后缀、M200 的 .SynPA 实为 PDF 字节),旧版只看
 *  显示名后缀把真文档误判成未知文件「暂无此类预览」;现嗅探文件头
 *  魔数(PDF/UOTX信标/MICB/ZIP容器条目/图片/音视频/文本)再分流。 */
public final class ZipFiles {
    public static final int DOC=0, CODE=1, TEXT=2, IMAGE=3, ARCHIVE=4, BINARY=5;
    private ZipFiles(){}

    private static Set<String> set(String s){ Set<String> o=new HashSet<String>();
        for(String x:s.split(" "))o.add(x); return o; }
    private static final Set<String> DOC_EXT=set("uotx uolx uolm uolt uols pdf docx ofd micb"); // LX4.6 白名单文档后缀
    private static final Set<String> IMG_EXT=set("png jpg jpeg jpe jfif gif webp bmp dib svg svgz tif tiff heic heif avif ico cur tga icb vda vst pbm pgm ppm pnm pam pcx qoi psd emf wmf jp2 j2k jpf jpx jxl dds exr hdr"); // LX4.7 常用办公图片+稀有SVG/TIFF全收,真预览或明示解不了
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
                ||n.equals("word/document.xml")||n.equals("uol/document.xml")||n.equals("OFD.xml")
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
        if(bytesAt(d,n,0,'I','I',42,0)||bytesAt(d,n,0,'M','M',0,42)
            ||bytesAt(d,n,0,'I','I',43,0)||bytesAt(d,n,0,'M','M',0,43))return IMAGE; // TIFF/BigTIFF
        if(starts(d,n,0,"qoif")||starts(d,n,0,"8BPS")||starts(d,n,0,"DDS "))return IMAGE; // QOI/PSD/DDS
        if(n>44&&bytesAt(d,n,40,' ','E','M','F'))return IMAGE; // EMF
        if(bytesAt(d,n,0,0xd7,0xcd,0xc6,0x9a))return IMAGE; // WMF placeable
        if(bytesAt(d,n,0,0xff,0x0a))return IMAGE; // JPEG XL
        if(bytesAt(d,n,0,0,0,0,0x0c,'j','P',' ',0x20))return IMAGE; // JPEG2000
        if(bytesAt(d,n,0,0x76,0x2f,0x31,0x01))return IMAGE; // OpenEXR
        if(n>2&&d[0]=='P'&&d[1]>='1'&&d[1]<='7')return IMAGE; // PNM/PAM
        if(looksText(d,n)){ String head=new String(d,0,Math.min(n,8192),
                Charset.forName("UTF-8"));
            if(head.contains("<svg"))return IMAGE; // SVG 矢量图真渲染
            if(head.startsWith("#?RADIANCE")||head.startsWith("#?RGBE"))return IMAGE; }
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

    // ---------- LX4.6 导入白名单:任何格式都能导入不对,未知明确拒绝 ----------
    /** 支持导入清单(明示给用户,中央一处)。编辑器真能打开/预览的才收,
     *  其余明确拒绝不保存不进最近列表,不假装打开。 */
    public static final String SUPPORTED_IMPORT_LIST=
        "支持导入(白名单):\n"
        +"· 文档编辑:.uolx / .uolm / .uolt / .uols / .uotx 双套 / .pdf / .docx / .ofd / .micb(输口令)\n"
        +"· 代码文本预览编辑:.txt / .md / .csv / .json / .xml / .html 及常见代码文件\n"
        +"· 图片预览:.png / .jpg / .jpeg / .gif / .webp / .bmp / .svg / .svgz / .tif / .tiff / .heic / .heif / .avif / .ico / .cur / .tga / .pbm / .pgm / .ppm / .pnm / .pam / .pcx / .qoi / .psd / .emf(稀有格式真渲染;WMF/JPEG2000/JXL 等解不了会明示,不假装)\n"
        +"· 整包导入:.zip(包内同样按白名单收,未知文件跳过明示);.part 分片走导入菜单\n"
        +"不支持:.xlsx / .pptx / .doc / .xls / .ppt / .epub / .rar / .7z / .tar / .gz / "
        +".exe / .apk / 音视频 / 字体 / 未知二进制,选了会明确拒绝,不会假装打开。";
    private static final Set<String> REJECT_EXT=set(
        "xlsx xlsm xls pptx pptm ppt docm doc epub mobi azw3 rar 7z tar gz tgz bz2 xz zst "
        +"exe dll so apk aab ipa dmg iso img bin dat mp3 mp4 mov avi mkv wav flac ogg webm "
        +"ttf otf woff woff2 ai sketch fig db sqlite");
    /** 白名单判定:返回 null=可导入;非 null=拒绝原因(人话)。
     *  内容魔数优先于后缀(改后缀的真文档可开,假后缀的未知二进制拒绝);
     *  allowZipAnyName=true 时普通 ZIP 不限 .zip 后缀(导入ZIP菜单专用)。 */
    public static boolean isRejectExt(String name){ return REJECT_EXT.contains(ext(name)); }
    public static String importRejectReason(String name,byte[] data,boolean allowZipAnyName){
        if(data==null||data.length==0)return "空文件,没有内容可导入";
        String e=ext(name);
        int n=Math.min(data.length,65536);
        if(bytesAt(data,n,0,'M','I','C','B',1))return null; // .micb 输口令
        if(hasUotxMagic(data,n))return null; // .uotx 双套
        String head=new String(data,0,Math.min(data.length,4096),
            Charset.forName("ISO-8859-1"));
        if(head.contains("%UOLX")||head.contains("%UOLM")||head.contains("%UOLT"))
            return null; // .uolx/.uolm/.uolt 双层魔数
        for(int i=0;i+5<=Math.min(n,1024);i++)
            if(starts(data,n,i,"%PDF-"))return null; // PDF
        if(isZipHead(data,n)){
            java.util.Set<String> entries=new HashSet<String>();
            try{ java.util.zip.ZipInputStream z=new java.util.zip.ZipInputStream(
                    new java.io.ByteArrayInputStream(data));
                java.util.zip.ZipEntry ze; int c=0;
                while((ze=z.getNextEntry())!=null&&c++<10000)entries.add(ze.getName());
                z.close();
            }catch(Exception ex){ return "ZIP 容器损坏,读不出部件清单,拒绝导入"; }
            if(entries.contains("word/document.xml"))return null; // DOCX
            if(entries.contains("uol/document.xml"))return null; // .uols
            if(entries.contains("uotx/document.fb")||entries.contains("uotx/document.xml"))
                return null; // .uotx 载荷
            if(entries.contains("OFD.xml"))return null; // OFD
            for(String en:entries)
                if(en.startsWith("Doc_0/")&&en.endsWith("Document.xml"))return null;
            if(entries.contains("xl/workbook.xml"))
                return ".xlsx 只支持导出,不支持导入(表格请导出后用表格软件打开,或把数据存 .csv/.md 再导入)";
            if(entries.contains("ppt/presentation.xml"))
                return ".pptx 演示文稿不支持导入,不会假装打开";
            if(entries.contains("mimetype")&&entries.contains("META-INF/container.xml"))
                return ".epub 电子书不支持导入,不会假装打开";
            if(allowZipAnyName||e.equals("zip"))return null; // 整包 ZIP
            return "这是普通 ZIP 压缩包,不是文档;请走「导入ZIP」整包导入,或改回 .zip 后缀再选";
        }
        int sk=sniffKind(data,n);
        if(sk==IMAGE)return null; // LX4.7 图片全家桶:真预览,解不了预览时明示
        if(e.equals("svgz")&&bytesAt(data,n,0,0x1f,0x8b))return null; // gzip 压缩 SVG
        if(IMG_EXT.contains(e)){
            if(sk==BINARY||sk==ARCHIVE)
                return "后缀 ."+e+" 是图片,但内容魔数不是图片(疑改后缀的未知二进制),明确拒绝";
            return null; } // TGA/PCX 等无魔数图片按后缀收,解码失败预览明示
        if(REJECT_EXT.contains(e))
            return "."+e+" 不在导入白名单内,不支持导入,不会假装打开";
        if(sk==TEXT||looksText(data,n)){
            int k=kind(name);
            if(k==CODE||k==TEXT||e.length()==0)return null;
            return "内容像文本但后缀 ."+e+" 不在白名单内;请改成 .txt/.md 或代码后缀再导入"; }
        if(sk==ARCHIVE)
            return "此压缩格式不支持展开(.rar/.7z/.tar/.gz 等),只收 .zip 整包与 .part 分片";
        return "未知格式(内容魔数不在白名单内),明确拒绝导入,不会假装打开";
    }
}
