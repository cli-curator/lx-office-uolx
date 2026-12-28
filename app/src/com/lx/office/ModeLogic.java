package com.lx.office;

/** 7.9 浮动元素模式互斥中央判定一处(纯逻辑,可桌面单测)。
 *  排斥模式才排斥,叠加/重叠模式绝不排斥,不能两个都有:
 *  模式只认元素保存的 fmt m 字段一处(插入时选、面板切换随元素保存);
 *  旧元素无 m 标记默认归排斥模式(7.7 前行为),明示不假装叠加。
 *  全部移动路径(单指拖/双击拖/长按移动/调大小/插入/切换)查这里。 */
final class ModeLogic {
    private ModeLogic(){}
    static final int REPEL=0, OVERLAY=1;
    /** fmt m 值 -> 模式;只有明确 overlay 才是叠加,其余(含无标记旧元素)排斥。 */
    static int fromFmt(String m){ return "overlay".equals(m)?OVERLAY:REPEL; }
    static boolean isOverlay(String m){ return fromFmt(m)==OVERLAY; }
    static String fmtOf(int mode){ return mode==OVERLAY?"overlay":"repel"; }
    static String name(int mode){ return mode==OVERLAY?"锚点图层上下层":"锚点图层"; }
    /** 是否允许绕排推字:排斥模式且浮动元素才行;叠加零绕排零推字。 */
    static boolean shouldWrap(int mode,boolean freeMove){
        return freeMove&&mode==REPEL; }
    static boolean shouldWrapFmt(String m,boolean freeMove){
        return shouldWrap(fromFmt(m),freeMove); }
}
