package com.lx.office;
import java.util.ArrayList;
import java.util.List;

/** 7.7 书签丝带中央逻辑一处(纯逻辑,无 Android 依赖,可桌面单测)。
 *  形态按用户手绘图:页面右上方垂下一条竖长丝带,底端燕尾缺口(双尖),
 *  丝带内竖排逐字自上而下堆叠(B-O-O-K),每字正立不旋转整串,
 *  中文一字一行竖排;书签名最多三个字,旧长名截断显示前三字并明示。
 *  多书签多条丝带在右上方并排(向左排),不重叠;条数多时丝带变窄。
 *  数据仍存书签盒子(ref bookmark:<名称>,颜色 fmt c=CMYK),旧书签
 *  (7.6 前 🔖 标签盒子)打开即按丝带形态显示,不改原数据。
 *  编辑器绘制、PDF 套矢量丝带、XML 层登记全查这里。坐标 1/100mm。 */
final class BookmarkLogic {
    private BookmarkLogic(){}
    static final int RIBBON_W=380, RIBBON_H=980, NOTCH=220, GAP=120, RIGHT=260; // 6.7 与页面丝带同尺寸,预览导出一致
    static final int MAX_CHARS=3; // 书签名最多三个字(输入限长,旧长名截断显示)
    static final String DEFAULT_COLOR="cmyk-0-90-80-20"; // 深红丝带

    /** 第 i 条丝带矩形 {x,y,w,h}:右上方垂挂,多条向左并排不重叠。 */
    static int[] slot(int pageW,int i,int count){
        int w=RIBBON_W;
        if(count>6){ // 条数多时变窄,总宽不超过页宽六成
            int avail=(int)(pageW*0.6)-RIGHT;
            w=Math.max(240,Math.min(RIBBON_W,avail/Math.max(1,count)-GAP)); }
        int x=pageW-RIGHT-(i+1)*w-i*GAP;
        return new int[]{Math.max(0,x),0,w,RIBBON_H};
    }
    /** 燕尾丝带多边形顶点 {x,y}×5:上边平、底端中间缺口双尖。 */
    static int[][] polygon(int[] r){
        int x=r[0],y=r[1],w=r[2],h=r[3];
        return new int[][]{{x,y},{x+w,y},{x+w,y+h},{x+w/2,y+h-NOTCH},{x,y+h}};
    }
    /** 竖排显示字串:逐字堆叠;超 MAX_CHARS 截断,末字换 … 明示。
     *  返回 {显示串, 是否截断1/0}。空名回 BOOK。 */
    static Object[] verticalText(String name){
        String n=name==null?"":name.trim();
        if(n.startsWith("🔖"))n=n.substring(2).trim();
        if(n.length()==0)n="BOOK";
        // 按码点切,中文一字一行、字母逐字堆叠,代理对不拆
        List<String> chars=new ArrayList<String>();
        for(int i=0;i<n.length();){ int cp=n.codePointAt(i);
            chars.add(new String(Character.toChars(cp)));
            i+=Character.charCount(cp); }
        boolean truncated=chars.size()>MAX_CHARS;
        StringBuilder sb=new StringBuilder();
        int show=Math.min(chars.size(),MAX_CHARS); // 旧长名只显示前三字,面板明示
        for(int i=0;i<show;i++)sb.append(chars.get(i));
        return new Object[]{sb.toString(),truncated?1:0};
    }
    /** 竖排字号(1/100mm):字多先缩小,夹在 300–560 之间且不超丝带宽。 */
    static int fontUnits(int charCount,int ribbonW){
        int avail=RIBBON_H-NOTCH-40;
        int cell=avail/Math.max(1,charCount);
        int f=Math.min(230,Math.min((int)(cell*0.82),(int)(ribbonW*0.62)));
        return CoreLogic.clampI(f,140,230);
    }
    /** 第 i 个字的中心 y(自上而下堆叠,避开燕尾缺口区)。 */
    static int charCenterY(int i,int charCount){
        int avail=RIBBON_H-NOTCH-40;
        int cell=avail/Math.max(1,charCount);
        return 20+cell*i+cell/2;
    }
    static String nameOf(String refBase){
        if(refBase==null||!refBase.startsWith("bookmark:"))return "";
        return refBase.substring(9);
    }
}
