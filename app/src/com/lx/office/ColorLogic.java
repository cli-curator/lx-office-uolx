package com.lx.office;

/** 7.1 所有颜色 CMYK ⇄ ARGB 互转(纯逻辑,无 Android 依赖,可桌面单测)。
 *  CMYK 为印刷值(C-M-Y-K 各 0-100),ARGB 为屏幕值(#AARRGGBB)。
 *  CMYK 没有透明度:alpha 单独保留,互转时不丢。
 *  公式为标准无 ICC 近似:屏幕与印刷会有变色,以 CMYK 数值为准。 */
final class ColorLogic {
    private ColorLogic(){}

    static float clamp01(float v){ return CoreLogic.clampF(v,0f,1f); }

    /** CMYK(各 0..1)+alpha(0..255) -> ARGB int。 */
    static int cmykToArgb(float[] k,int alpha){
        float c=clamp01(k[0]),m=clamp01(k[1]),y=clamp01(k[2]),kk=clamp01(k[3]);
        int r=Math.round(255*(1-c)*(1-kk));
        int g=Math.round(255*(1-m)*(1-kk));
        int b=Math.round(255*(1-y)*(1-kk));
        int a=CoreLogic.clampI(alpha,0,255);
        return (a<<24)|(r<<16)|(g<<8)|b;
    }
    static int cmykToArgb(float[] k){ return cmykToArgb(k,255); }

    /** ARGB int -> CMYK(各 0..1)。alpha 不进 CMYK,另行保留。 */
    static float[] argbToCmyk(int argb){
        float r=((argb>>16)&255)/255f, g=((argb>>8)&255)/255f, b=(argb&255)/255f;
        float kk=1-Math.max(r,Math.max(g,b));
        if(kk>=0.999f)return new float[]{0,0,0,1};
        float c=(1-r-kk)/(1-kk), m=(1-g-kk)/(1-kk), y=(1-b-kk)/(1-kk);
        return new float[]{clamp01(c),clamp01(m),clamp01(y),clamp01(kk)};
    }

    /** 解析 CMYK 文本:"cmyk-100-80-0-40" 或 "100-80-0-40" 或 "100,80,0,40"。失败 null。 */
    static float[] parseCmyk(String s){
        if(s==null)return null;
        String t=s.trim().toLowerCase();
        if(t.startsWith("cmyk-"))t=t.substring(5);
        else if(t.startsWith("cmyk:"))t=t.substring(5);
        String[] v=t.split("[-,，\\s]+");
        if(v.length!=4)return null;
        float[] o=new float[4];
        try{ for(int i=0;i<4;i++){
            float f=Float.parseFloat(v[i]);
            if(f<0||f>100)return null;
            o[i]=f/100f; } }
        catch(Throwable e){ return null; }
        return o;
    }

    /** 解析 ARGB 文本:"#AARRGGBB"/"AARRGGBB"/"#RRGGBB"/"RRGGBB"/"argb-AARRGGBB"。
     *  6 位补 alpha=FF。失败返回 null。 */
    static Integer parseArgb(String s){
        if(s==null)return null;
        String t=s.trim();
        if(t.toLowerCase().startsWith("argb-"))t=t.substring(5);
        if(t.startsWith("#"))t=t.substring(1);
        if(t.length()==6)t="FF"+t;
        if(t.length()!=8)return null;
        try{ return Integer.valueOf((int)Long.parseLong(t,16)); }
        catch(Throwable e){ return null; }
    }

    /** CMYK -> 存储串 "cmyk-C-M-Y-K"(整数百分比)。 */
    static String formatCmyk(float[] k){
        return "cmyk-"+Math.round(clamp01(k[0])*100)+"-"+Math.round(clamp01(k[1])*100)
            +"-"+Math.round(clamp01(k[2])*100)+"-"+Math.round(clamp01(k[3])*100);
    }
    /** CMYK -> 显示串 "CMYK 100-80-0-40"。 */
    static String displayCmyk(float[] k){
        return "CMYK "+Math.round(clamp01(k[0])*100)+"-"+Math.round(clamp01(k[1])*100)
            +"-"+Math.round(clamp01(k[2])*100)+"-"+Math.round(clamp01(k[3])*100);
    }
    /** ARGB -> "#AARRGGBB"(大写)。 */
    static String formatArgb(int argb){
        return String.format("#%08X",argb);
    }
}
