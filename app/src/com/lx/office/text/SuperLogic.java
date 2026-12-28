package com.lx.office;

/** 7.1 上标三选项的纯几何/编号逻辑(无 Android 依赖,可桌面单测)。
 *  三种上标:
 *  1) 数字标记:词语¹,自动编号 1-99 贴在底字左上角;
 *  2) 文字上标组合:一段文字缩小抬高,成为另一段文字的上标;
 *  3) 整段上标:整盒缩小抬高(由 fmt s=super 实现,不在此)。
 *  坐标单位与 IR 一致:1/100mm;字号 font=pt*10。 */
final class SuperLogic {
    private SuperLogic(){}

    /** 下一个数字标记编号:已有最大值+1;超过 99 返回 -1(明示到顶,不静默绕回)。 */
    static int nextMark(int maxExisting){
        int n=maxExisting+1;
        return n>99?-1:n;
    }

    /** 估算一段文字的实际排版宽度(1/100mm):CJK 约 1em,ASCII 约 0.55em,
     *  空格 0.3em;em=pt*35.2778。底字盒子常是整行宽,贴上标要贴在
     *  文字末尾(词语¹ 的 ¹ 在词旁),不是盒子最右端。 */
    static int estimateTextWidth(String text,int font){
        if(text==null||text.length()==0)return 0;
        double em=Math.max(60,font)/10.0*35.2778;
        double w=0;
        for(int i=0;i<text.length();i++){
            char c=text.charAt(i);
            if(c=='\n'){ w=0; continue; }
            if(c==' '||c=='\t')w+=em*0.3;
            else if(c<128)w+=em*0.55;
            else w+=em;
        }
        return (int)Math.ceil(w);
    }

    /** 底字末尾 x(相对页):盒子左+最后一行文字宽,夹在盒子内。 */
    static int baseEndX(int boxX,int boxW,String text,int font){
        int tw=estimateTextWidth(text,font);
        int lastLine=boxW>0?tw%Math.max(1,boxW):tw;
        if(tw>0&&lastLine==0)lastLine=Math.min(tw,boxW);
        int end=boxX+Math.min(boxW,Math.max(0,lastLine));
        return CoreLogic.clampI(end,boxX,boxX+boxW);
    }

    /** 上标段盒宽:按缩小后(0.65 倍)字宽估算+留白,夹 900..9000。 */
    static int superBoxWidth(String text,int font){
        int tw=(int)Math.ceil(estimateTextWidth(text,font)*0.65);
        return CoreLogic.clampI(tw+300,900,9000);
    }

    /** 上标段盒高:随字号,计入抬高量防截断(同 7.0 标记盒高公式)。 */
    static int superBoxHeight(int font){
        int bf=CoreLogic.clampSuperFont(font);
        return Math.max(900,(int)Math.ceil(bf/10.0*35.2778*1.35+420));
    }

    /** LX4.0 上标贴位 x:盒右缘贴底字左缘外侧,位于文字左上角,不压字。
     *  左侧空间不足时贴页左缘,并由 attachY 抬到文字上方避让。 */
    static int attachX(int baseX,int superW,int pageW){
        return CoreLogic.clampI(baseX-superW+100,0,Math.max(0,pageW-superW));
    }

    /** LX4.0 上标贴位 y:盒底贴底字顶边附近,斜贴左上角;左侧空间不足
     *  (baseX<superW)时整盒抬到底字上方,仍不压字。夹在页内。 */
    static int attachY(int baseX,int baseY,int superW,int superH,int pageH){
        int y=(baseX-superW+100<0)?baseY-superH-100:baseY-superH+100;
        return CoreLogic.clampI(y,0,Math.max(0,pageH-superH));
    }
}
