package com.lx.office;
/** 1.5 照搬UOTP页面:PPI创建时定版不能再改/上传链接合并到分享/扫描文本去掉/
 *  导入图标去掉/ARGB转换为CMYK模式单向转换后只能用CMYK色板。 */
final class SimplifyLogic {
    private SimplifyLogic(){}
    static final int[] NEW_PPI={150,246,257,273,300,450,600};
    static String label(){ return "按钮精简"; }
    static boolean validNewPpi(int ppi){
        for(int v:NEW_PPI)if(v==ppi)return true; return false; }
    /** 单向:ARGB->CMYK 可转,CMYK->ARGB 不可转回。 */
    static boolean canConvert(boolean cmykMode){ return !cmykMode; }
    static boolean selfTest(){
        return validNewPpi(300)&&validNewPpi(273)&&!validNewPpi(301)
            &&canConvert(false)&&!canConvert(true); }
}
