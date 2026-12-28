package com.lx.office;

/** 7.8 批注中央逻辑:批注只留一个主入口(审阅页签「新建批注」,
 *  按办公习惯批注归审阅),创建/判定/文案只在一处定义,
 *  编辑/删除/定死/绕排/叠加走通用盒子中央逻辑,不另写一份。 */
final class NoteLogic {
    private NoteLogic(){}
    static final String REF="note:";
    static final int STYLE=2;              // 黄底批注(定死为 6=2|4)
    static final String DEFAULT_TEXT="批注：";
    static final int FONT=140, HEIGHT=2200;
    /** 批注判定:ref note: 或旧 style 低两位=2(含定死 6),图片除外。 */
    static boolean isNote(int kind,int style,String refBase){
        return kind!=1&&(CoreLogic.isRef(refBase,CoreLogic.RK_NOTE)||(style&3)==2); }
    /** 新批注几何:页右侧三分之一宽,逐条下移错开,不出页。返回 {x,y,w,h}。 */
    static int[] geometry(int pageW,int pageH,int boxCount){
        int nw=Math.min(8000,Math.max(4000,pageW/3));
        int nx=Math.max(1000,pageW-nw-1000);
        int ny=3000+(boxCount%6)*1800;
        if(ny+HEIGHT>pageH)ny=Math.max(1000,pageH-3200);
        return new int[]{nx,ny,nw,HEIGHT}; }
    static String createdMsg(boolean overlay,String wrapMsg){
        return overlay
            ?"批注已新建（锚点图层上下层，移动不排斥不推字；单指可拖动）"
            :"批注已新建，直接在页面打字（锚点图层，单指可拖动"+wrapMsg+"）"; }
}
