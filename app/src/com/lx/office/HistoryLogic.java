package com.lx.office;
import java.util.List;

/** 7.4 历史/防抖中央逻辑(纯逻辑,无 Android 依赖,可桌面单测)。
 *  开源办公参考:canvas-editor(Hufe921,MIT)的 HistoryManager 模式——
 *  历史只在一处提交、有上限、内容没变不重复记、新操作清重做栈;
 *  本文件为按该模式自行实现的 Java 版,未复制其 TypeScript 代码
 *  (语言与运行环境不同;且取回的克隆触发执行风险检查,未运行未搬运)。
 *  许可与来源登记见 assets/third-party/NOTICE.txt 与交付报告。
 *  修 7.3 的屎山点:压撤销栈三处各写一份、撤销/重做时对侧栈无上限、
 *  连点/取消操作产生一模一样的重复撤销步(按撤销像没反应)。 */
final class HistoryLogic {
    private HistoryLogic(){}
    static final int MAX_HISTORY=30;

    /** 快照签名:FNV-1a 64 位,混入元数据串;同内容同签名。 */
    static long signature(byte[] data,String meta){
        long h=0xcbf29ce484222325L;
        if(data!=null)for(byte b:data){ h^=(b&0xffL); h*=0x100000001b3L; }
        if(meta!=null)for(int i=0;i<meta.length();i++){
            h^=meta.charAt(i); h*=0x100000001b3L; }
        h^=(data==null?0:data.length); h*=0x100000001b3L;
        return h;
    }

    /** 中央压栈:与栈顶签名相同=内容没变,不重复记(返回 false);
     *  超上限从最旧丢弃。签名由调用方随快照保存。 */
    static <T> boolean pushBounded(List<T> stack,T item,long sig,long[] topSig){
        if(item==null)return false;
        if(!stack.isEmpty()&&topSig!=null&&topSig[0]==sig)return false;
        stack.add(item);
        while(stack.size()>MAX_HISTORY)stack.remove(0);
        return true;
    }
    /** 对侧栈(撤销时压重做、重做时压撤销)同样有上限,不无界增长。 */
    static <T> void pushCapped(List<T> stack,T item){
        if(item==null)return;
        stack.add(item);
        while(stack.size()>MAX_HISTORY)stack.remove(0);
    }

    // ---------- 防抖令牌:连点只认最后一次,旧任务自废 ----------
    static final class Debouncer {
        private int token=0;
        /** 新一次触发,返回令牌;旧令牌随即失效。 */
        int next(){ return ++token; }
        boolean isCurrent(int t){ return t==token; }
        void cancel(){ token++; }
    }
}
