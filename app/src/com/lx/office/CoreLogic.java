package com.lx.office;
import java.util.Locale;
import java.util.Map;

/** 7.3 中央逻辑一处(纯逻辑,无 Android 依赖,可桌面单测)。
 *  借开源办公套件的中央文档模型思路(canvas-editor/LibreOffice 一类:
 *  元素种类/属性/限度只在一处定义,各功能查表,不各写一份判断);
 *  WPS 为闭源,未取其代码。重复统一指向这里,不能统一的表驱动×N,
 *  展开效果与 7.2 逐项等价,不删功能:
 *  - 夹取 clampI/F/D:全工程 Math.max(lo,Math.min(hi,v)) 只剩这一处公式
 *  - ref 种类表:图标/批注/文本框/表格/形状/链接/附件/页背景/上标…
 *    前缀只登记一次,自由移动/绕排豁免/双击资格/显示名全查表
 *  - 后缀↔MIME 表:导出 MIME、图片后缀/魔数、图片部件判定一处
 *  - 导出文件名清理/拆名、媒体部件多重匹配一处
 *  坐标单位 1/100mm,字号 font=pt*10(与 IR 一致)。 */
final class CoreLogic {
    private CoreLogic(){}

    // ---------- 中央夹取(唯一公式,lo>hi 时与旧 Math.max/min 嵌套同为 lo) ----------
    static int clampI(int v,int lo,int hi){ return Math.max(lo,Math.min(hi,v)); }
    static float clampF(float v,float lo,float hi){ return Math.max(lo,Math.min(hi,v)); }
    static double clampD(double v,double lo,double hi){ return Math.max(lo,Math.min(hi,v)); }
    /** 缩放限度 0.4–3 倍防闪退;NaN/无穷回 1(同 7.2)。 */
    static float clampZoom(float z){
        if(Float.isNaN(z)||Float.isInfinite(z))return 1f;
        return clampF(z,0.4f,3f); }
    /** 渲染 PPI 限度 72–600,默认 300(同 7.2)。 */
    static int clampPpi(int ppi){ return clampI(ppi<=0?300:ppi,72,600); }
    /** 页面宽高限度 50–500mm(1/100mm)。 */
    static int clampPage(int v){ return clampI(v,5000,50000); }
    /** 字号限度 6–72pt。 */
    static double clampFontPt(double pt){ return clampD(pt,6,72); }
    /** 上标底字字号夹取 80–220(font=pt*10)。 */
    static int clampSuperFont(int font){ return clampI(font,80,220); }

    // ---------- 中央错误文案(7.5:全工程 getMessage 只剩这一处) ----------
    /** 借开源办公的中央错误服务模式(ods_editor/OAF 一类:失败只报人话
     *  不报 null);自行实现,未复制代码。message 为空时报异常类名,
     *  不再出现「打开失败: null」这种没法查的提示。 */
    static String errText(Throwable t){
        if(t==null)return "未知错误";
        String m=t.getMessage();
        if(m!=null&&m.trim().length()>0)return m;
        String n=t.getClass().getSimpleName();
        return n.length()>0?n:"未知错误"; }

    // ---------- ref 种类表(表驱动×N:新元素只加一行) ----------
    // 列:{ref 前缀(或全名),种类码,显示名,标志位}
    // 标志:FREE=自由移动候选(仍须 kind/定死/只读判定),WRAP_X=绕排豁免,
    //      SUPER_X=不能作上标底字,DBL_X=双击移动不参加
    static final int F_FREE=1,F_WRAP_X=2,F_SUPER_X=4,F_DBL_X=8;
    static final int RK_NONE=0,RK_ICON=1,RK_NOTE=2,RK_TEXTBOX=3,RK_TABLE=4,
        RK_SHAPE=5,RK_LINK=6,RK_ATTACH=7,RK_PAGEBG=8,RK_SUPERMARK=9,
        RK_SUPERTEXT=10,RK_BOOKMARK=11,RK_FOOTNOTE=12,RK_HEADER=13,RK_FOOTER=14;
    private static final Object[][] REF_TABLE={
        {"icon-glyph",RK_ICON,"图标",F_FREE|F_WRAP_X},
        {"media/icon.",RK_ICON,"图标",F_FREE},
        {"note:",RK_NOTE,"批注",F_FREE},
        {"textbox:",RK_TEXTBOX,"文本框",F_FREE},
        {"table:",RK_TABLE,"表格",F_FREE},
        {"shape:",RK_SHAPE,"形状",F_WRAP_X},
        {"link:",RK_LINK,"超链接",F_DBL_X},
        {"attach:",RK_ATTACH,"附件",F_DBL_X},
        {"pagebg:",RK_PAGEBG,"页面背景",F_WRAP_X|F_SUPER_X|F_DBL_X},
        {"supermark:",RK_SUPERMARK,"上标标记",F_WRAP_X|F_SUPER_X},
        {"supertext:",RK_SUPERTEXT,"文字上标",F_WRAP_X|F_SUPER_X},
        {"bookmark:",RK_BOOKMARK,"书签",0},
        {"footnote:",RK_FOOTNOTE,"脚注",0},
        {"header",RK_HEADER,"页眉",0},
        {"footer",RK_FOOTER,"页脚",0},
    };
    /** ref 基名(已去 |fmt: 后缀)->种类码;无匹配 RK_NONE。
     *  icon-glyph/header/footer 为全名匹配,其余为前缀(同 7.2 各处判断)。 */
    static int refKind(String refBase){
        if(refBase==null||refBase.length()==0)return RK_NONE;
        for(Object[] r:REF_TABLE){
            String p=(String)r[0];
            boolean exact=p.equals("icon-glyph")||p.equals("header")||p.equals("footer");
            if(exact?refBase.equals(p):refBase.startsWith(p))
                return ((Integer)r[1]).intValue(); }
        return RK_NONE; }
    static boolean refFlag(String refBase,int flag){
        int k=refKind(refBase); if(k==RK_NONE)return false;
        for(Object[] r:REF_TABLE)
            if(((Integer)r[1]).intValue()==k&&refBase!=null
                &&(refBase.startsWith((String)r[0])||refBase.equals((String)r[0])))
                return (((Integer)r[3]).intValue()&flag)!=0;
        return false; }
    static boolean isRef(String refBase,int kind){ return refKind(refBase)==kind; }
    /** 自由移动显示名(同 7.2:表格/批注/文本框/图片/图标)。 */
    static String freeMoveName(String refBase,int boxKind){
        int k=refKind(refBase);
        if(k==RK_TABLE)return "表格";
        if(k==RK_NOTE)return "批注";
        if(k==RK_TEXTBOX)return "文本框";
        return boxKind==1&&k!=RK_ICON?"图片":"图标"; }

    // ---------- 后缀↔MIME 表(导出/图片共用一处) ----------
    private static final String[][] MIME_TABLE={
        {"pdf","application/pdf"},{"zip","application/zip"},
        {"png","image/png"},{"jpg","image/jpeg"},{"jpeg","image/jpeg"},
        {"gif","image/gif"},{"webp","image/webp"},
        {"txt","text/plain"},{"md","text/plain"},{"log","text/plain"},
        {"json","application/json"},{"xml","text/xml"},
        {"html","text/html"},{"htm","text/html"},{"csv","text/csv"},
        {"xlsx","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"},
        {"docx","application/vnd.openxmlformats-officedocument.wordprocessingml.document"},
    };
    static String mimeForExt(String ext){
        if(ext!=null)for(String[] r:MIME_TABLE)if(r[0].equals(ext))return r[1];
        return "application/octet-stream"; }
    static String mimeForName(String fn){ return mimeForExt(ZipFiles.ext(fn)); }
    /** 图片部件后缀判定(同 7.2 isImagePart 六种)。 */
    static boolean isImagePart(String n){
        if(n==null)return false;
        String e=ZipFiles.ext(n);
        return e.equals("png")||e.equals("jpg")||e.equals("jpeg")
            ||e.equals("webp")||e.equals("gif")||e.equals("bmp"); }
    /** 图片字节魔数/ ref 后缀 -> 规范后缀(jpeg 归 jpg,未知 png;同 7.2)。 */
    static String imageExt(byte[] d,String ref){
        if(d!=null&&d.length>3&&(d[0]&0xff)==0x89)return "png";
        if(d!=null&&d.length>2&&(d[0]&0xff)==0xff)return "jpg";
        if(d!=null&&d.length>12&&d[8]=='W'&&d[9]=='E'&&d[10]=='B'&&d[11]=='P')return "webp";
        if(d!=null&&d.length>3&&d[0]=='G'&&d[1]=='I'&&d[2]=='F')return "gif";
        String e=ZipFiles.ext(ref==null?"":ref);
        if(e.equals("jpeg"))return "jpg";
        if(e.equals("png")||e.equals("jpg")||e.equals("webp")
            ||e.equals("gif")||e.equals("bmp"))return e;
        return "png"; }
    static String imageMime(String ext){
        if("bmp".equals(ext))return "image/bmp";
        String m=mimeForExt(ext);
        return m.startsWith("image/")?m:"image/png"; }

    // ---------- 导出文件名(同 7.2 清理/拆名,中央一处) ----------
    static String sanitizeExportBase(String raw){
        if(raw==null)return "";
        StringBuilder b=new StringBuilder();
        for(int i=0;i<raw.length();i++){ char c=raw.charAt(i);
            if(c<32||c==127||"/\\:*?\"<>|".indexOf(c)>=0)continue;
            b.append(c); }
        String t=b.toString().trim();
        while(t.startsWith("."))t=t.substring(1).trim();
        while(t.endsWith(".")||t.endsWith(" "))t=t.substring(0,t.length()-1);
        if(t.length()>120)t=t.substring(0,120).trim();
        while(t.endsWith(".")||t.endsWith(" "))t=t.substring(0,t.length()-1);
        return t; }
    static String[] splitExportName(String name){
        String n=name==null?"":name.trim();
        int i=n.lastIndexOf('.');
        if(i>0&&i<n.length()-1&&n.length()-i<=10)
            return new String[]{n.substring(0,i),n.substring(i+1)};
        return new String[]{n,""}; }

    // ---------- 媒体部件多重匹配(ref/文件名/路径后缀,中央一处) ----------
    static byte[] mediaBytes(Map<String,byte[]> media,String ref){
        if(media==null||ref==null||ref.length()==0)return null;
        // LX2.3 根源:盒子ref带|fmt:格式后缀(m=overlay/l=lower/bw=细度),
        // 媒体表键是纯路径;不剥后缀查表恒空,笔画落层后变灰盒消失。
        // 中央一处剥后缀,绘制/导出/取图全走这里,旧文件笔画一并恢复显示。
        int fi=ref.indexOf("|fmt:"); if(fi>=0)ref=ref.substring(0,fi);
        byte[] data=media.get(ref);
        if(data==null)data=media.get(ref.substring(ref.lastIndexOf('/')+1));
        if(data==null)for(Map.Entry<String,byte[]> e:media.entrySet())
            if(e.getKey().endsWith("/"+ref)||ref.endsWith("/"+e.getKey())){
                data=e.getValue(); break; }
        return data; }

    /** 位图安全尺寸:宽封 1920、像素封 450 万防 OOM(同 7.2)。 */
    static int[] safeBitmapDims(int w,int h){
        w=Math.max(1,w); h=Math.max(1,h);
        double scale=Math.min(1.0,1920.0/w);
        scale=Math.min(scale,Math.sqrt(4500000.0/((double)w*h)));
        if(scale<1.0){ w=Math.max(1,(int)Math.floor(w*scale));
            h=Math.max(1,(int)Math.floor(h*scale)); }
        return new int[]{w,h}; }

    // ---------- 三层锁中央判定(7.7 一键解锁/重置模式) ----------
    // 三层:①排版锁定 doc.layoutLocked(防版式漂移,文字仍可编辑)
    //       ②定死盒子(文字 style bit4 / 图片 style 低两位=3,单盒不可编辑/移动/删除)
    //       ③封存只读 doc.readOnly(密码哈希,无密码不可绕过,一键解锁不碰这一层)
    /** 盒子是否定死(与 MainActivity.boxLocked 同一口径,中央一处)。 */
    static boolean boxLocked(int kind,int style){
        // 7.9 旧表格单元格 kind=3 的 style 5/6 是表头/单元格样式不是定死,
        // 定死改认 bit8,免得整表被误判锁死或定死无效。
        if(kind==3)return (style&8)!=0;
        return kind==1?(style&3)==3:(style&4)!=0; }
    static int lockStyle(int kind,int style){
        if(kind==3)return style|8;
        return kind==1?(style|3):(style|4); }
    /** 解锁单盒后的 style:只清定死位,加粗/批注/对齐等其余位保留。 */
    static int unlockStyle(int kind,int style){
        if(kind==3)return style&~8;
        return kind==1?(style&~3):(style&~4); }
    static String lower(String s){ return s==null?"":s.toLowerCase(Locale.US); }
}
