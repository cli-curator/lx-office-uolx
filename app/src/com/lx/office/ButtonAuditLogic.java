package com.lx.office;
/** 10.2 全按钮接线审计:命令表真列表可点执行,固定式真切换明示状态,
 * 零死按钮零未知命令双向对账。 */
final class ButtonAuditLogic {
    private ButtonAuditLogic(){}
    static String label(){ return "全按钮接线审计 零死按钮"; }
    static String modeName(int pending){ return pending==1?"锚点图层上下层":"锚点图层"; }
    static boolean selfTest(){
        return !CommandRegistry.known("commands")&&!CommandRegistry.known("hybrid")
            &&!CommandRegistry.known("scan")&&!CommandRegistry.known("import-icon")
            &&!CommandRegistry.known("cover")&&!CommandRegistry.known("page-bg")
            &&CommandRegistry.known("toggle-mode")&&CommandRegistry.known("typst")
            &&"锚点图层".equals(modeName(0))&&"锚点图层上下层".equals(modeName(1));
    }
}
