package com.lx.office;

/** 7.9 文本层独立模块(纯逻辑,可桌面单测):文本单独一层,不与形状/图片
 *  等浮动元素混在一起。目录组织(src/com/uotx/office/):
 *  - 文本层: TextLogic(本文件:正文行网格/固定坐标/截断高度)+SuperLogic(上标)
 *  - 浮动元素层: WrapLogic(绕排)/ModeLogic(排斥叠加互斥)/TableLogic/
 *    BookmarkLogic/NoteLogic(表格/书签/批注几何)
 *  - 中央接口: CoreLogic(ref种类表/夹取/定死)/GestureLogic(手势查表)/
 *    OrientLogic(纸张横向语义)
 *  层间只走中央接口:浮动层给障碍矩形+模式,文本层决定让位;形状/图片
 *  代码不直接改文本坐标,文本坐标只由文本层规则(行网格/固定/点文字直接编辑
 *  盒高适配)与中央绕排接口改动。先把文本修好再开一层,互不打扰。
 *  坐标单位 1/100mm,字号 font=pt*10。 */
final class TextLogic {
    private TextLogic(){}
    // 正文行网格(7.7 空行选文本定版,自 MainActivity 迁入,数值不变)
    static final int LINE_GRID_TOP=2000, LINE_GRID_MARGIN=2000, LINE_GRID_H=667;
    /** 点选空行:返回该行 y,或 -1(页边距外/不在网格区)。 */
    static int emptyLineY(int mx,int my,int pageW,int pageH){
        if(mx<LINE_GRID_MARGIN||mx>pageW-LINE_GRID_MARGIN)return -1;
        if(my<LINE_GRID_TOP||my>pageH-LINE_GRID_MARGIN)return -1;
        int row=(my-LINE_GRID_TOP)/LINE_GRID_H;
        return LINE_GRID_TOP+row*LINE_GRID_H; }
    static int emptyLineRow(int y){ return (y-LINE_GRID_TOP)/LINE_GRID_H; }
    /** 正文固定坐标判定:非浮动、非图片的文字盒默认定在原地,
     *  单指拖不移动;移动只走长按四选项/解锁后显式双击(中央手势表)。 */
    static boolean isBodyText(int kind,boolean freeMove){
        return kind!=1&&!freeMove; }
    /** 截断防护盒高:按行数与字号估算最小盒高(上标抬高另加 0.38em),
     *  与编辑器 ensureBoxHeight 同口径的纯逻辑下限,盒高只增不减。 */
    static int minBoxHeight(int lines,int font,boolean superscript){
        if(lines<1)lines=1;
        double lineH=(font/10.0)*35.2778*1.35;
        double extra=superscript?(font/10.0)*35.2778*0.38:0;
        return (int)Math.ceil(lines*lineH+extra)+200; }
}
