package com.lx.office;
import java.util.ArrayList;
import java.util.List;

/** 绕排/排斥中央逻辑一处(纯逻辑,无 Android 依赖,可桌面单测)。
 *  图片/批注/文本框/表格/图标全走同一套:
 *  - 障碍矩形含边距 GAP:贴边压字形也算重叠,不只盒子相交才让
 *  - 盒子级 repel:文字让到空间较大一侧变窄,两侧太窄整段下移
 *  - 行级 rowPlan:逐行变窄/下移,障碍旁的行让开、障碍下的行恢复全宽,
 *    变窄行按实测行宽估算重排高度,后续行顺延不压字
 *  - pushOut:被压的是定死/表格单元格等不可让文字时,把障碍推到最近
 *    无重叠位置;推不出去返回 null,由调用方回原位并如实报告
 *  - overlapCount:松手后实际剩余重叠计数,状态栏不假报
 *  坐标单位 1/100mm。 */
final class WrapLogic {
    static final int GAP=300, MIN_W=1800;

    /** 含边距重叠判定:障碍四边各扩 GAP 后与文字盒相交即重叠。 */
    static boolean overlaps(int ox,int oy,int ow,int oh,
                            int bx,int by,int bw,int bh){
        return bx<ox+ow+GAP&&bx+bw>ox-GAP&&by<oy+oh+GAP&&by+bh>oy-GAP;
    }
    /** 盒子级让位:返回 {newX,newW,newY} 或 null(不重叠)。 */
    static int[] repel(int ox,int oy,int ow,int oh,int bx,int by,int bw,int bh,int pageH){
        if(!overlaps(ox,oy,ow,oh,bx,by,bw,bh))return null;
        int leftW=ox-GAP-bx, rightX=ox+ow+GAP, rightW=(bx+bw)-rightX;
        if(leftW>=MIN_W&&leftW>=rightW)return new int[]{bx,leftW,by};
        if(rightW>=MIN_W)return new int[]{rightX,rightW,by};
        int ny=oy+oh+GAP;
        if(ny+bh>pageH)ny=Math.max(0,pageH-bh); // 夹回页内(可能仍重叠,由计数如实报)
        return new int[]{bx,bw,ny};
    }
    /** 行级让位计划:逐行判定,受压行变窄到较大一侧或整行下移,
     *  变窄行按 lineWidths 估算重排行数增高,后续行顺延。
     *  返回段 {x,y,w,h,起始行,行数,是否变化}[],相邻同宽同 x 段合并;
     *  无一行受压返回 null。 */
    static int[][] rowPlan(int ox,int oy,int ow,int oh,
            int bx,int by,int bw,int lineH,int[] lineWidths,int pageH){
        if(lineWidths==null||lineWidths.length==0||lineH<=0)return null;
        List<int[]> segs=new ArrayList<int[]>();
        int shift=0; boolean any=false;
        for(int i=0;i<lineWidths.length;i++){
            int ly=by+i*lineH+shift;
            int x=bx,w=bw,need=1; boolean changed=false;
            if(overlaps(ox,oy,ow,oh,bx,ly,bw,lineH)){
                int leftW=ox-GAP-bx, rightX=ox+ow+GAP, rightW=(bx+bw)-rightX;
                if(leftW>=MIN_W&&leftW>=rightW){ w=leftW; changed=true; }
                else if(rightW>=MIN_W){ x=rightX; w=rightW; changed=true; }
                else { // 两侧太窄:整行下移到障碍下方,后续行一起顺延
                    int dy=(oy+oh+GAP)-ly;
                    if(dy>0){ shift+=dy; ly+=dy; }
                    changed=true; }
                if(changed&&w<bw&&lineWidths[i]>w)
                    need=(int)Math.ceil((double)lineWidths[i]/Math.max(1,w));
            }
            int h=need*lineH;
            if(changed)any=true;
            if(need>1)shift+=(need-1)*lineH;
            int[] last=segs.isEmpty()?null:segs.get(segs.size()-1);
            if(last!=null&&last[0]==x&&last[2]==w&&last[1]+last[3]==ly
                    &&(last[6]==1)==changed){
                last[3]+=h; last[5]++; }
            else segs.add(new int[]{x,ly,w,h,i,1,changed?1:0});
        }
        if(!any)return null;
        return segs.toArray(new int[segs.size()][]);
    }
    /** 剩余重叠计数:障碍(含边距)压住的文字盒数,状态栏据实报告。 */
    static int overlapCount(int ox,int oy,int ow,int oh,int[][] boxes){
        int n=0;
        if(boxes!=null)for(int[] b:boxes)
            if(overlaps(ox,oy,ow,oh,b[0],b[1],b[2],b[3]))n++;
        return n;
    }
    /** 把障碍推到最近无重叠位置:候选为压住区域的左/右/上/下贴边,
     *  须在页内且与全部 blockers 零重叠(含边距);返回 {dx,dy} 或 null。 */
    static int[] pushOut(int ox,int oy,int ow,int oh,int[][] blockers,
                         int pageW,int pageH){
        if(blockers==null||blockers.length==0)return new int[]{0,0};
        int ux0=Integer.MAX_VALUE,uy0=Integer.MAX_VALUE,ux1=0,uy1=0;
        for(int[] b:blockers)if(overlaps(ox,oy,ow,oh,b[0],b[1],b[2],b[3])){
            ux0=Math.min(ux0,b[0]); uy0=Math.min(uy0,b[1]);
            ux1=Math.max(ux1,b[0]+b[2]); uy1=Math.max(uy1,b[1]+b[3]); }
        if(ux0==Integer.MAX_VALUE)return new int[]{0,0};
        int[][] cand={
            {ux0-GAP-ow,oy},{ux1+GAP,oy},{ox,uy0-GAP-oh},{ox,uy1+GAP},
            {ux0-GAP-ow,uy0},{ux1+GAP,uy0},{ux0,uy1+GAP},{ux0,uy0-GAP-oh}};
        int[] best=null; int bestDist=Integer.MAX_VALUE;
        for(int[] c:cand){
            if(c[0]<0||c[1]<0||c[0]+ow>pageW||c[1]+oh>pageH)continue;
            if(overlapCount(c[0],c[1],ow,oh,blockers)>0)continue;
            int dist=Math.abs(c[0]-ox)+Math.abs(c[1]-oy);
            if(dist<bestDist){ bestDist=dist; best=new int[]{c[0]-ox,c[1]-oy}; } }
        return best;
    }
    /** 7.9 排斥模式不叠压兜底:网格扫描全页找最近零重叠位置(含边距),
     *  pushOut 贴边候选找不到时用;找不到返回 null 由调用方回原位。 */
    static int[] findFreeSpot(int ox,int oy,int ow,int oh,int[][] blockers,
                              int pageW,int pageH){
        if(ow>pageW||oh>pageH)return null;
        int[] best=null; int bestDist=Integer.MAX_VALUE;
        for(int y=0;y+oh<=pageH;y+=500)
            for(int x=0;x+ow<=pageW;x+=500){
                if(overlapCount(x,y,ow,oh,blockers)>0)continue;
                int d=Math.abs(x-ox)+Math.abs(y-oy);
                if(d<bestDist){ bestDist=d; best=new int[]{x-ox,y-oy}; } }
        // 贴右/下边补扫,免得步长漏掉边缘空位
        int[][] edge={{pageW-ow,oy},{ox,pageH-oh},{pageW-ow,pageH-oh},{0,oy},{ox,0}};
        for(int[] c:edge){
            if(c[0]<0||c[1]<0)continue;
            if(overlapCount(c[0],c[1],ow,oh,blockers)>0)continue;
            int d=Math.abs(c[0]-ox)+Math.abs(c[1]-oy);
            if(d<bestDist){ bestDist=d; best=new int[]{c[0]-ox,c[1]-oy}; } }
        return best; }
    /** 组拖动夹取:整组包围盒不超出页面,返回实际 {dx,dy}。 */
    static int[] clampGroupDelta(int minX,int minY,int maxX,int maxY,int dx,int dy,int pageW,int pageH){
        if(minX+dx<0)dx=-minX; if(maxX+dx>pageW)dx=pageW-maxX;
        if(minY+dy<0)dy=-minY; if(maxY+dy>pageH)dy=pageH-maxY;
        return new int[]{dx,dy};
    }
}
