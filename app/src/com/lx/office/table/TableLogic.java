package com.lx.office;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

/** 7.7 表格网格中央逻辑一处(纯逻辑,无 Android 依赖,可桌面单测)。
 *  沿用 CoreLogic ref 种类表(table:<组>:<行>:<列>)、WrapLogic 绕排、
 *  GestureLogic 手势判定,网格几何/样式/旧表认领只在这里定义,
 *  编辑器绘制、PDF 套矢量线、XML 层登记全查这里,不各写一份。
 *  样式存 IR 盒子 ref 的 |fmt:g= 字段(随 document.fb 保存,旧阅读器忽略):
 *    g=<网格开>:<外框>:<内线>:<线宽1/100mm>:<边框色cmyk-C-M-Y-K>
 *      :<表头底色开>:<表头色cmyk-C-M-Y-K>
 *  缺省(7.2–7.6 旧组表格无 g 字段)= 默认补完整网格,不假装无网格;
 *  显式关网格写 g=0:... 与缺省区分。坐标单位 1/100mm。 */
final class TableLogic {
    private TableLogic(){}

    static final class Style {
        boolean on=true, outer=true, inner=true, header=false;
        int width=25; // 0.25mm
        String color="cmyk-0-0-0-70";       // 深灰边框(CMYK 印刷值)
        String headerColor="cmyk-15-5-0-0"; // 浅蓝表头底色
        Style copy(){ Style s=new Style(); s.on=on; s.outer=outer; s.inner=inner;
            s.header=header; s.width=width; s.color=color; s.headerColor=headerColor;
            return s; }
        String format(){ return (on?1:0)+":"+(outer?1:0)+":"+(inner?1:0)+":"
            +clampWidth(width)+":"+color+":"+(header?1:0)+":"+headerColor; }
    }
    static Style defaultStyle(){ return new Style(); }
    static int clampWidth(int w){ return CoreLogic.clampI(w,5,200); } // 0.05–2mm

    /** 解析 g 字段;空/坏值回默认(旧组表格默认补网格)。 */
    static Style parse(String v){
        Style s=new Style();
        if(v==null||v.length()==0)return s;
        String[] f=v.split(":",-1);
        try{
            if(f.length>0)s.on=!"0".equals(f[0]);
            if(f.length>1)s.outer=!"0".equals(f[1]);
            if(f.length>2)s.inner=!"0".equals(f[2]);
            if(f.length>3)s.width=clampWidth(Integer.parseInt(f[3]));
            if(f.length>4&&ColorLogic.parseCmyk(f[4])!=null)s.color=f[4];
            if(f.length>5)s.header="1".equals(f[5]);
            if(f.length>6&&ColorLogic.parseCmyk(f[6])!=null)s.headerColor=f[6];
        }catch(Throwable e){ return new Style(); }
        return s;
    }

    // ---------- ref table:<组>:<行>:<列> 解析(中央一处) ----------
    static String groupOf(String refBase){
        if(refBase==null)return "";
        int i=refBase.lastIndexOf(':'), j=i>0?refBase.lastIndexOf(':',i-1):-1;
        return j>0?refBase.substring(0,j+1):refBase; }
    static int rowOf(String refBase){ return partOf(refBase,true); }
    static int colOf(String refBase){ return partOf(refBase,false); }
    private static int partOf(String refBase,boolean row){
        if(refBase==null)return -1;
        int i=refBase.lastIndexOf(':'), j=i>0?refBase.lastIndexOf(':',i-1):-1;
        if(i<0||j<0)return -1;
        try{ return Integer.parseInt(row?refBase.substring(j+1,i)
                                        :refBase.substring(i+1)); }
        catch(Throwable e){ return -1; } }

    /** 网格线段:cells={x,y,w,h}[] -> {x1,y1,x2,y2,外框1/内线0}[]。
     *  外框=整组包围盒四边;内线=内部列界竖线+内部行界横线,全跨整表,
     *  行高长高/整组移动后按新坐标重算,网格跟着长不重叠。 */
    static List<int[]> segments(int[][] cells,Style st){
        List<int[]> out=new ArrayList<int[]>();
        if(cells==null||cells.length==0||st==null||!st.on)return out;
        int x0=Integer.MAX_VALUE,y0=Integer.MAX_VALUE,x1=Integer.MIN_VALUE,y1=Integer.MIN_VALUE;
        TreeSet<Integer> xs=new TreeSet<Integer>(), ys=new TreeSet<Integer>();
        for(int[] c:cells){ x0=Math.min(x0,c[0]); y0=Math.min(y0,c[1]);
            x1=Math.max(x1,c[0]+c[2]); y1=Math.max(y1,c[1]+c[3]);
            xs.add(c[0]); xs.add(c[0]+c[2]); ys.add(c[1]); ys.add(c[1]+c[3]); }
        if(st.outer){
            out.add(new int[]{x0,y0,x1,y0,1}); out.add(new int[]{x0,y1,x1,y1,1});
            out.add(new int[]{x0,y0,x0,y1,1}); out.add(new int[]{x1,y0,x1,y1,1}); }
        if(st.inner){
            for(int x:xs)if(x>x0&&x<x1)out.add(new int[]{x,y0,x,y1,0});
            for(int y:ys)if(y>y0&&y<y1)out.add(new int[]{x0,y,x1,y,0}); }
        return out;
    }
    /** 表头行包围盒:cells={x,y,w,h,row,col}[],取最小行整行;无则 null。 */
    static int[] headerRect(int[][] cells){
        if(cells==null||cells.length==0)return null;
        int minRow=Integer.MAX_VALUE;
        for(int[] c:cells)if(c.length>4&&c[4]>=0)minRow=Math.min(minRow,c[4]);
        if(minRow==Integer.MAX_VALUE)return null;
        int x0=Integer.MAX_VALUE,y0=Integer.MAX_VALUE,x1=Integer.MIN_VALUE,y1=Integer.MIN_VALUE;
        for(int[] c:cells)if(c.length>4&&c[4]==minRow){
            x0=Math.min(x0,c[0]); y0=Math.min(y0,c[1]);
            x1=Math.max(x1,c[0]+c[2]); y1=Math.max(y1,c[1]+c[3]); }
        return x0==Integer.MAX_VALUE?null:new int[]{x0,y0,x1-x0,y1-y0};
    }

    /** 7.9 旧样本表格单元格:IR kind=3(table-cell)无 table: ref 标记,
     *  旧版被当普通文字,每一格都能单独拖走(用户截图新 bug)。中央判定:
     *  kind=3 即表格单元格,按相邻平铺聚成整组,拖任一格整组移动。 */
    static boolean isLegacyCell(int kind){ return kind==3; }
    /** 旧单元格聚组:boxes={x,y,w,h,kind}[],只认 kind=3,矩形扩 200(2mm)
     *  相接/相交即同组(平铺表格行列相贴),相距更远的另一张表不并组。
     *  返回含 selIdx 的组下标数组;sel 非旧单元格返回空。 */
    static int[] legacyGroupIndices(int[][] boxes,int selIdx){
        if(boxes==null||selIdx<0||selIdx>=boxes.length
            ||boxes[selIdx].length<5||!isLegacyCell(boxes[selIdx][4]))
            return new int[0];
        java.util.Set<Integer> group=new java.util.TreeSet<Integer>();
        java.util.ArrayDeque<Integer> q=new java.util.ArrayDeque<Integer>();
        group.add(selIdx); q.add(selIdx);
        while(!q.isEmpty()){ int i=q.poll().intValue(); int[] a=boxes[i];
            for(int j=0;j<boxes.length;j++){ int[] b=boxes[j];
                if(b.length<5||!isLegacyCell(b[4])||group.contains(j))continue;
                if(b[0]<a[0]+a[2]+200&&b[0]+b[2]+200>a[0]
                    &&b[1]<a[1]+a[3]+200&&b[1]+b[3]+200>a[1]){
                    group.add(j); q.add(j); } } }
        int[] out=new int[group.size()]; int k=0;
        for(Integer i:group)out[k++]=i.intValue();
        return out; }

    /** 旧表格无组标记一键认领:同页文字盒按 y 聚行(容差 300=3mm),
     *  每行>=2 盒、>=2 行且包含选中盒才认领;返回 {盒下标,行,列}[] 或 null。
     *  只在用户明确点「一键补网格」时调用,不自动改旧文件。 */
    static int[][] clusterLegacy(final int[][] boxes,int selIdx){
        if(boxes==null||selIdx<0||selIdx>=boxes.length)return null;
        List<Integer> idx=new ArrayList<Integer>();
        for(int i=0;i<boxes.length;i++)if(boxes[i].length>4&&boxes[i][4]!=1)idx.add(i);
        Collections.sort(idx,new Comparator<Integer>(){
            public int compare(Integer a,Integer b){
                int[] A=boxes[a.intValue()],B=boxes[b.intValue()];
                return A[1]!=B[1]?A[1]-B[1]:A[0]-B[0]; }});
        List<List<Integer>> rows=new ArrayList<List<Integer>>();
        for(int i:idx){ List<Integer> row=null;
            for(List<Integer> r:rows)
                if(Math.abs(boxes[r.get(0).intValue()][1]-boxes[i][1])<=300){row=r;break;}
            if(row==null){row=new ArrayList<Integer>();rows.add(row);} row.add(i); }
        List<List<Integer>> grid=new ArrayList<List<Integer>>();
        boolean hasSel=false;
        for(List<Integer> r:rows)if(r.size()>=2){
            Collections.sort(r,new Comparator<Integer>(){
                public int compare(Integer a,Integer b){
                    return boxes[a.intValue()][0]-boxes[b.intValue()][0]; }});
            grid.add(r); if(r.contains(selIdx))hasSel=true; }
        if(grid.size()<2||!hasSel)return null;
        List<int[]> out=new ArrayList<int[]>();
        for(int r=0;r<grid.size();r++)
            for(int c=0;c<grid.get(r).size();c++)
                out.add(new int[]{grid.get(r).get(c).intValue(),r,c});
        return out.toArray(new int[out.size()][]);
    }
}
