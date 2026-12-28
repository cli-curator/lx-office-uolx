package com.lx.office;
import java.util.LinkedHashMap;
import java.util.Map;

/** 8.2 中央命令注册表(借 wordcraft 422 命令统一驱动模式,MIT/Apache,
 * 自行实现未复制代码;canvas-editor 命令模式 MIT 同理)。
 * 全部 WebUI 按钮命令一处登记:命令名/类别/参数型,按钮独立只发命令,
 * dispatch 先查注册表再执行,未知命令明示不静默。 */
final class CommandRegistry {
    private CommandRegistry(){}
    static final String[][] TABLE={
        {"save","开始","none"},{"bold","开始","none"},{"font-dec","开始","none"},{"font-inc","开始","none"},
        {"panel:color","设计","panel"},{"panel:font","开始","panel"},
        {"panel:design","设计","panel"},{"panel:size","开始","panel"},
        {"panel:fontsize","开始","panel"},{"panel:table","插入","panel"},
        {"align-panel","开始","none"},{"align:64","开始","align"},{"align:128","开始","align"},
        {"super","开始","none"},{"finish-edit","开始","none"},
        
        {"align:0","开始","align"},{"align:1","开始","align"},{"align:2","开始","align"},
        {"image","插入","mode"},{"table","插入","mode"},{"shape","插入","mode"},
        {"textbox","插入","mode"},{"rule","插入","none"},
        {"page-num","插入","none"},
        {"bookmark","插入","none"},
        {"toggle-mode","插入","none"},
        {"page-add","页面","none"},{"page-dup","页面","none"},{"page-del","页面","none"},
        {"page-up","页面","none"},{"page-down","页面","none"},
        {"page-prev","页面","none"},{"page-next","页面","none"},
        {"margins","页面","none"},{"orientation","页面","none"},{"paper","页面","none"},
        {"page-setup","页面","none"},
        {"header-footer","页面","none"},
        {"preview","查看","none"},{"zoom-in","查看","none"},{"zoom-out","查看","none"},
        {"count","查看","none"},{"to-pdf","查看","none"},{"layout","查看","none"},
        {"code","查看","none"},{"diag","查看","none"},
        {"typst","设计","none"},{"brush","设计","none"},{"brush-color","设计","none"},{"brush-width","设计","none"},{"brush-layer","设计","none"},
        {"note","审阅","mode"},{"seal","审阅","none"},
        {"unseal","审阅","none"},{"drift","审阅","none"},
        {"reflow","审阅","none"},{"delete-file","审阅","none"},
        {"align:192","开始","align"},{"align:256","开始","align"},{"bullet","开始","none"},{"panel:spacing","开始","panel"},{"indent","开始","none"},{"outdent","开始","none"},{"vertical-flow","页面","none"},{"auto-page","页面","none"},{"undo","开始","none"},{"redo","开始","none"},{"image-resize8","插入","none"},{"image-position","插入","none"}
    };
    private static final Map<String,String[]> MAP=new LinkedHashMap<String,String[]>();
    static{ for(String[] r:TABLE)MAP.put(r[0],r); }
    static boolean known(String cmd){ return cmd!=null&&MAP.containsKey(cmd); }
    static int count(){ return MAP.size(); }
    static String category(String cmd){ String[] r=MAP.get(cmd); return r==null?"":r[1]; }
    static boolean takesMode(String cmd){ String[] r=MAP.get(cmd); return r!=null&&"mode".equals(r[2]); }
    static String summary(){ return "中央命令注册表 "+count()+" 条命令统一驱动"; }
}
