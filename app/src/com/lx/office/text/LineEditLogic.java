package com.lx.office;
/** 8.7 无框行编辑中央逻辑:编辑去框透明、按行编辑、删除彻底不留空盒。
 *  纯逻辑可桌面单测;MainActivity/OfficeDual 只调用,不各写一份判定。 */
final class LineEditLogic {
    private LineEditLogic(){}
    /** 删空判定:空或纯空白即空段落。 */
    static boolean isBlank(String t){ return t==null||t.trim().length()==0; }
    /** 空了可移除的元素:普通文字/标题/批注/文本框/链接/上标等删空即移除盒子与链节点。
     *  结构元素保留:图片(kind=1)、表格单元格(kind=3 或 table:)、形状、书签、
     *  附件、页面背景、页眉页脚——它们空文字仍是结构本身,不冒充删干净。 */
    static boolean removableEmpty(int kind,String refBase){
        if(kind==1||kind==3)return false;
        String r=refBase==null?"":refBase;
        return !(r.startsWith("table:")||r.startsWith("shape:")||r.startsWith("bookmark:")
            ||r.startsWith("attach:")||r.startsWith("pagebg:")
            ||r.equals("header")||r.equals("footer")
            ||r.startsWith("header:")||r.startsWith("footer:"));
    }
    /** 删空是否彻底移除:可移除元素且文字已空。 */
    static boolean shouldRemove(int kind,String refBase,String text){
        return removableEmpty(kind,refBase)&&isBlank(text); }
    /** 光标所在行(0 起):多少行编辑那一行,当前行微示只认这一行。 */
    static int currentLine(String text,int cursor){
        if(text==null)return 0;
        int c=Math.max(0,Math.min(cursor,text.length())),line=0;
        for(int i=0;i<c;i++)if(text.charAt(i)=='\n')line++;
        return line; }
    /** 当前行在编辑区内的纵向区间(px):行高均分,夹在编辑区内不遮下方。 */
    static int[] lineBandPx(int line,int lines,int editorH){
        int n=Math.max(1,lines),h=Math.max(1,editorH);
        int lh=Math.max(1,h/n),top=Math.min(h-lh,Math.max(0,line)*lh);
        return new int[]{top,top+lh}; }
    /** 保存剪除计数(桌面断言):序列化时应剪掉的空盒数。 */
    static int pruneCount(int[] kinds,String[] refs,String[] texts){
        int n=0; for(int i=0;i<kinds.length;i++)
            if(shouldRemove(kinds[i],refs[i],texts[i]))n++;
        return n; }
}
