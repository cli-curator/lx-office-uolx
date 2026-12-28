package com.lx.office;

/** 7.6 手势中央逻辑一处(纯逻辑,无 Android 依赖,可桌面单测)。
 *  此前阈值散在各手势里各写一份:单击<450ms/长按500ms 之间有
 *  450–500ms 死区(按下松手什么都不发生)、文字单拖零阈值(手指
 *  抖 1px 就变成拖动、单击点文字直接编辑失效)、平移/自由拖 4dp、
 *  双击拖 8dp、单击判定 10dp 单轴、长按取消 300 单位,互相打架。
 *  现在全部手势只查这里:阈值只登记一次,元素种类×锁定状态
 *  表驱动判定拖动归谁/单击做什么/长按做什么,结果唯一。
 *  借开源办公/平台手势的中央状态机模式(Android GestureDetector/
 *  ScaleGestureDetector 的 slop+长按+双击统一判定、canvas-editor
 *  一类编辑器的元素×手势查表),自行实现,未复制代码;WPS 闭源
 *  未取未逆向。已定口径不变:点文字直接编辑、单击图片导出
 *  面板、长按文字左上角四选项、长按图片定死/解锁、双击拖动
 *  移动文字、自由拖动绕排、拖空白 360° 平移惯性、双指捏合。 */
final class GestureLogic {
    private GestureLogic(){}

    // ---------- 中央阈值(只登记一处) ----------
    /** 双击间隔:上次单击松手到第二次按下 ≤450ms 算双击候选。 */
    static final long DOUBLE_MS=450;
    /** 长按时长 500ms;单击上限与长按同值,消灭 450–500 死区。 */
    static final long LONG_MS=500;
    /** 统一拖动阈值(dp,向量距离):平移/自由拖/文字拖/双击拖/
     *  长按取消全用这一个,不再 4/8/10 各一份。 */
    static final float SLOP_DP=6f;
    /** 双击第二次按下与上次单击位置的最大距离(dp)。 */
    static final float DOUBLE_DIST_DP=56f;
    /** 编辑中第二次按下后须在此时间内起拖才算移动,超时让给选词。 */
    static final long INLINE_DRAG_DEADLINE_MS=500;
    /** 放大超过此倍率后单指拖文字改为平移(双击拖仍移动文字)。 */
    static final float PAN_ZOOM=1.02f;
    /** 360° 平移:越界橡皮筋阻尼/最大过冲(dp)/撞边过冲(dp)/惯性摩擦倍率。 */
    static final float RUBBER_K=0.35f, RUBBER_MAX_DP=72f, OVERSCROLL_DP=56f;
    static final float FLING_FRICTION_K=0.75f;
    /** 翻页圆钮半径(dp):只认圆内,盒子与移动模式优先于翻页。 */
    static final float PAGE_BTN_R_DP=34f;

    // ---------- 元素种类(与 CoreLogic ref 种类表配合,调用方分类) ----------
    static final int EL_BLANK=0,EL_TEXT=1,EL_IMAGE=2,EL_FREE=3,EL_LINK=4,EL_ATTACH=5,EL_BRUSH=6; // LX2.6 笔画独立分类,不再当图片
    // ---------- 拖动归属(唯一结果) ----------
    static final int OWN_NONE=0,OWN_PAN=1,OWN_DRAG=2,OWN_DOUBLE=3;
    // ---------- 单击动作 ----------
    static final int TAP_NONE=0,TAP_EDIT=1,TAP_IMAGE=2,TAP_LINK=3,
        TAP_ATTACH=4,TAP_LOCKED=5,TAP_READONLY=6;
    // ---------- 长按动作 ----------
    static final int LONG_NONE=0,LONG_TEXT_MENU=1,LONG_IMAGE_LOCK=2,LONG_BRUSH_MENU=3; // LX2.6 长按笔画出四选项

    /** 拖动归谁:双击武装(长按菜单移动/解锁后显式移动) > 自由移动类
     *  (图片/图标/批注/文本框/表格,排版锁定与放大不拦) > 平移。
     *  7.7 正文定版:正文文字默认固定在原地,单指拖正文不移动
     *  (编辑/选字/平移),不像照片;移动正文只走长按四选项「移动文字」
     *  或解锁模式下显式双击拖动。定死与只读永远不拖盒子。 */
    static int dragOwner(int elem,boolean locked,boolean readOnly,
            boolean layoutLocked,boolean zoomed,boolean doubleArmed){
        if(doubleArmed)return OWN_DOUBLE;
        if(elem==EL_BLANK||readOnly||locked)return OWN_PAN;
        if(elem==EL_BRUSH)return OWN_DRAG; // LX2.6 笔画可直接按住拖动移动锚点,排版锁定/放大不拦
        if(elem==EL_IMAGE)return OWN_PAN; // 8.2 图片不可拖拽坐标固定,单指=平移/翻页不抢
        if(elem==EL_FREE)return OWN_DRAG;
        return OWN_PAN; } // 正文固定:单指拖=平移,不移动文字

    /** 单击做什么:链接/附件/图片优先,其次定死/只读明示,其余点文字直接编辑。 */
    static int tapAction(int elem,boolean locked,boolean readOnly){
        if(elem==EL_BLANK)return TAP_NONE;
        if(elem==EL_LINK)return TAP_LINK;
        if(elem==EL_ATTACH)return TAP_ATTACH;
        if(elem==EL_IMAGE)return TAP_IMAGE;
        if(locked)return TAP_LOCKED;
        if(readOnly)return TAP_READONLY;
        return TAP_EDIT; }

    /** 长按做什么:笔画像文字出左上角四选项(移动/定死/上下层/删除),
     *  图片直接定死/解锁,其余盒子出四选项,空白无。LX2.6 */
    static int longAction(int elem){
        if(elem==EL_BLANK)return LONG_NONE;
        if(elem==EL_BRUSH)return LONG_BRUSH_MENU;
        if(elem==EL_IMAGE)return LONG_IMAGE_LOCK;
        return LONG_TEXT_MENU; }

    /** 双击候选:同盒同页、间隔内、位置够近,三者全满足才武装。 */
    static boolean doubleCandidate(long gapMs,float distDp,boolean sameBoxPage){
        return sameBoxPage&&gapMs>=0&&gapMs<=DOUBLE_MS&&distDp<=DOUBLE_DIST_DP; }

    /** 单击时长判定:与长按同界,按下到松手 <500ms 且未触发长按
     *  即单击,不再有 450–500ms 按了没反应的死区。 */
    static boolean isTapDuration(long durationMs,boolean longFired){
        return !longFired&&durationMs>=0&&durationMs<LONG_MS; }

    /** 是否已越过统一拖动阈值(向量距离,斜拖与直拖同判据)。 */
    static boolean pastSlop(float distDp){ return distDp>SLOP_DP; }

    /** 编辑中双击拖起拖判定:越阈值且在截止时间内;超时让给选词。 */
    static boolean inlineDragStart(float distDp,long elapsedMs){
        return pastSlop(distDp)&&elapsedMs<=INLINE_DRAG_DEADLINE_MS; }

    // ---------- 状态机(按下→待定→各手势,取消路径齐全) ----------
    static final int ST_IDLE=0,ST_PENDING=1,ST_DRAG=2,ST_PAN=3,
        ST_DOUBLE_ARMED=4,ST_DOUBLE_MOVE=5,ST_LONG=6,ST_PINCH=7;
    static final int EV_DOWN=0,EV_DOWN_DOUBLE=1,EV_MOVE_SLOP=2,EV_UP=3,
        EV_LONG_FIRE=4,EV_POINTER_DOWN=5,EV_CANCEL=6,EV_MOVE_SMALL=7;
    /** 状态转换表:同一(状态,事件)只有一个下一状态。
     *  待定中越阈值按拖动归属走(调用方以 owner 区分 DRAG/PAN/
     *  DOUBLE_MOVE,见 nextOnSlop);双指按下任何状态进捏合并取消
     *  单指手势;松手/取消回空闲,长按触发后松手不误进单击。 */
    static int nextState(int state,int event){
        if(event==EV_POINTER_DOWN)return ST_PINCH;
        if(event==EV_UP||event==EV_CANCEL)return ST_IDLE;
        switch(state){
            case ST_IDLE:
                if(event==EV_DOWN)return ST_PENDING;
                if(event==EV_DOWN_DOUBLE)return ST_DOUBLE_ARMED;
                return ST_IDLE;
            case ST_PENDING:
                if(event==EV_LONG_FIRE)return ST_LONG;
                return ST_PENDING;
            case ST_DOUBLE_ARMED:
                if(event==EV_LONG_FIRE)return ST_DOUBLE_ARMED; // 武装时不排长按
                return ST_DOUBLE_ARMED;
            default: return state; } }
    /** 待定/双击武装越阈值后按拖动归属进入唯一状态。 */
    static int nextOnSlop(int state,int owner){
        if(state==ST_DOUBLE_ARMED)return ST_DOUBLE_MOVE;
        if(state!=ST_PENDING)return state;
        if(owner==OWN_PAN)return ST_PAN;
        if(owner==OWN_DOUBLE)return ST_DOUBLE_MOVE;
        return ST_DRAG; }
}
