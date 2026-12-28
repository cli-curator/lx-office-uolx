package com.lx.office;
import java.util.ArrayList;
import java.util.List;

/** 8.2 混合固定式(用户术语):图片坐标固定=刚体障碍物,文字流式自由绕排避让。
 * 单一空间裁决权在固定层,单向依赖 DAG:固定->浮动排斥体->流式容器->随流锚定,
 * 后层只避让绝不改前层坐标。两阶段通行:Pass1 固定层冻结注册包围盒进
 * 全局障碍物占用图(固定文字与固定图片同为刚体);Pass2 流式行扫描线
 * 区间减法同时减全部障碍,容器 FlowBox 明确边界不越界。纯逻辑可桌面单测。 */
final class HybridLayoutLogic {
    private HybridLayoutLogic(){}
    static final int L_FIXED=0,L_FLOAT=1,L_FLOW=2,L_ANCHORED=3;
    static final String NAME="混合固定式";
    /** 单向依赖:后层可避让前层,前层永不被后层改坐标。 */
    static boolean mayMove(int layer,int targetLayer){ return layer<targetLayer; }
    static boolean imageFixed(int mode){ return mode==ModeLogic.REPEL; }
    static boolean changedW(int w,int bw){ return w<bw; }

    /** Pass1 全局障碍物占用图:注册全部刚体包围盒 {x,y,w,h,layer}。 */
    static final class ObstructionMap{
        final List<int[]> rects=new ArrayList<int[]>();
        void register(int x,int y,int w,int h,int layer){
            if(w>0&&h>0)rects.add(new int[]{x,y,w,h,layer}); }
        int size(){ return rects.size(); }
        /** 扫描线区间减法:给定行 y/高与 FlowBox 水平边界,返回可用区间 {x,w}[]。 */
        int[][] freeIntervals(int flowX,int flowW,int y,int h){
            List<int[]> iv=new ArrayList<int[]>();
            iv.add(new int[]{flowX,flowX+flowW});
            for(int[] r:rects){
                if(y>=r[1]+r[3]+WrapLogic.GAP||y+h<=r[1]-WrapLogic.GAP)continue;
                int ox0=r[0]-WrapLogic.GAP,ox1=r[0]+r[2]+WrapLogic.GAP;
                List<int[]> next=new ArrayList<int[]>();
                for(int[] s:iv){
                    if(ox1<=s[0]||ox0>=s[1]){ next.add(s); continue; }
                    if(ox0>s[0])next.add(new int[]{s[0],ox0});
                    if(ox1<s[1])next.add(new int[]{ox1,s[1]}); }
                iv=next; if(iv.isEmpty())break; }
            int[][] out=new int[iv.size()][];
            for(int i=0;i<iv.size();i++)out[i]=new int[]{iv.get(i)[0],iv.get(i)[1]-iv.get(i)[0]};
            return out; }
        boolean overlapsAny(int x,int y,int w,int h){
            for(int[] r:rects)if(WrapLogic.overlaps(r[0],r[1],r[2],r[3],x,y,w,h))return true;
            return false; }
        int nearestBottomBelow(int y,int h){
            int best=Integer.MAX_VALUE;
            for(int[] r:rects)if(y<r[1]+r[3]+WrapLogic.GAP&&y+h>r[1]-WrapLogic.GAP)
                best=Math.min(best,r[1]+r[3]+WrapLogic.GAP);
            return best==Integer.MAX_VALUE?y:best; }
    }

    /** Pass2 流式行计划:FlowBox 内逐行区间减法,选最宽可用区间;
     * 无够宽区间整行下移到最近障碍下方(不越 FlowBox 下界,越界返回 null
     * 由调用方拒绝/分页,不画到下方元素头上)。段格式同 WrapLogic.rowPlan。 */
    static int[][] rowPlanHybrid(ObstructionMap map,int flowX,int flowY,int flowW,int flowH,
            int bx,int by,int bw,int lineH,int[] lineWidths){
        if(map==null||lineWidths==null||lineWidths.length==0||lineH<=0)return null;
        int flowBottom=flowY+flowH;
        List<int[]> segs=new ArrayList<int[]>();
        int shift=0; boolean any=false;
        for(int i=0;i<lineWidths.length;i++){
            int ly=by+i*lineH+shift;
            int x=bx,w=bw,need=1; boolean changed=false;
            int guard=0;
            while(guard++<64){
                int[][] free=map.freeIntervals(flowX,flowW,ly,lineH);
                int[] best=null;
                for(int[] f:free)if(best==null||f[1]>best[1])best=f;
                if(best!=null&&best[1]>=WrapLogic.MIN_W){
                    // 优先贴近原 x 的够宽区间,避免无谓横跳
                    for(int[] f:free)if(f[1]>=WrapLogic.MIN_W&&bx>=f[0]&&bx<f[0]+f[1]){best=f;break;}
                    x=Math.max(flowX,best[0]); w=Math.min(bw,best[1]-(x-best[0]));
                    if(w<WrapLogic.MIN_W){x=best[0];w=Math.min(bw,best[1]);}
                    int nd=(changedW(w,bw)&&lineWidths[i]>w)
                        ?(int)Math.ceil((double)lineWidths[i]/Math.max(1,w)):1;
                    if(nd>1&&map.overlapsAny(x,ly,w,nd*lineH)){
                        int ny2=map.nearestBottomBelow(ly,lineH);
                        if(ny2<=ly||ny2+lineH>flowBottom)return null;
                        shift+=ny2-ly; ly=ny2; changed=true; continue; }
                    changed=(x!=bx||w!=bw||ly!=by+i*lineH);
                    break; }
                int ny=map.nearestBottomBelow(ly,lineH);
                if(ny<=ly||ny+lineH>flowBottom)return null; // 容器溢出:拒绝,不叠压
                shift+=ny-ly; ly=ny; changed=true; }
            if(ly+lineH>flowBottom)return null;
            if(changed&&w<bw&&lineWidths[i]>w)
                need=(int)Math.ceil((double)lineWidths[i]/Math.max(1,w));
            if(ly+need*lineH>flowBottom&&need>1){
                // 变窄增高越界:整行下移重试一次,仍越界拒绝
                return null; }
            int h=need*lineH;
            if(changed)any=true;
            if(need>1)shift+=(need-1)*lineH;
            int[] last=segs.isEmpty()?null:segs.get(segs.size()-1);
            if(last!=null&&last[0]==x&&last[2]==w&&last[1]+last[3]==ly&&(last[6]==1)==changed){
                last[3]+=h; last[5]++; }
            else segs.add(new int[]{x,ly,w,h,i,1,changed?1:0}); }
        if(!any)return null;
        return segs.toArray(new int[segs.size()][]); }
}
