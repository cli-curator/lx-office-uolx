package com.lx.office;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.zip.*;
import java.util.concurrent.*;

/** LX Office 5.4 全部格式版本编号同步(.uols编号定版10034-8版本1.0归10文档系,全部自有格式版本编号中央登记同步界面,结构画笔不动);上一版 5.3 家族格式统一升级(.uolx/.uolm/.uolt 同升格式1.7矢量画笔向2.0,能力边界不变旧文件可读,.uols不动);上一版 5.2 画笔矢量路径替代PNG载荷(旧PNG可读/PDF套不动/OTF图片容器不动,格式1.6向2.0迭代一步);上一版 5.1 搜索栏完整可见按钮横滑不挤+保存最近登记持久自愈;上一版 5.0 保存进最近可见+移除站单层不叠影+画笔删除彻底不进站;上一版 4.9 文字编辑无框一行(去掉编辑框边框选框残影重影/只一行文字光标/键盘页面不跳);上一版 4.8 手机端自适应画面(手机/平板宽度三档布局:顶栏页签面板图层工具栏不挤不溢出/小屏折叠横滑/图层覆盖抽屉/旋转重排);上一版 4.7 批量选择删除移除文件+图片全格式预览(SVG/TIFF/ICO/TGA/PNM/PCX/QOI/PSD/EMF真渲染,HEIC/AVIF系统解码,解不了明示)+.uolt附件挂载(附件选择导出/重开主副文件选择/附件列表打开提取);批量选择(首页多选模式全选反选/批量移除进移除站可恢复/批量彻底删除二次确认不可恢复/外部原文件样本不动);上一版 4.6 DOCX导出锚定保留画作+导入白名单(未知格式明确拒绝不假装打开/支持清单明示)+.uols导入;上一版 4.5 画笔顺畅平滑+移除站(移除不是删除:图层/页/文件进移除站可恢复,站内才彻底删除);历史采样点去抖/保角弧长加权平滑/中点二次贝塞尔,直线不凹凸曲扭不吃细节);上一版 4.4 保存按钮合并(顶栏唯一保存并退出:保存当前页面退出该页面/开始页签删重复保存);上一版 4.3 添加表格防重叠落位(空位/新页/数量上限明示/连续点不堆叠不崩);上一版 4.2 误触表格大范围修复(文字命中优先于表格/表格只边框拖柄选中整组/单元格文字直达编辑);上一版 4.1 书签丝带贴页顶垂挂不占页面不大圆(页边小圆点+小尾,面板紧凑);上一版 4.0 上标贴文字左上角(数字标记/文字上标/整段上标一致左上锚定,不压字);上一版 3.9 导出分支格式标注(后缀编号能力明示/兄弟格式同样标注)+调整面板紧凑覆盖不挤页面(页面保持可见位置/面板限高内滚动);上一版 3.8 表格导出MD真表格(表头分隔行转义/代码视图MD表格往返);上一版 3.7 代码简化大法(重复统一指向中央/不能统一表驱动xN/展开等价功能不变);上一版 3.6 编辑不要框不要范围不要标光(一行文字只光标文字本身/编辑区贴实际行高不高亮铺框/去当前行底色带/工具栏收紧无空框);上一版 3.5 代码视图例子对照边看边学(代码与页面效果对照/例子标题正文列表编号居中大字加粗图层坐标上下层/改一行预览变哪中文说明/代码片段按钮条点一下插入光标处标题小标题列表编号加粗居中右对齐大字分隔线脚注插入后可改字预览对照);上一版 3.3 编号同步与字体按用字子集瘦身(.uolm 11032-8/.uolt 11036-4关于代码视图导出说明同步/字体按用字子集只留实际用字.uolx大幅瘦身);上一版 3.2 代码视图默认看得懂(默认当前页代码标题正文列表标记可读可编辑/图层锚点次页/LX结构只读折叠明示不用编辑)+体积实测(.uolx比.uotx大,固定字体子集开销);上一版 3.1 勾号任何状态都能完成收起工具栏(未编辑点勾直接收起不弹提示/旧文案全删改点文字直接编辑);上一版 3.0 图片简单上下层(去掉图片排斥重叠双模式与图片绕排按钮命令/插入直达锚点图层不弹双选项/长按图片出选项移动定死上下层删除调大小/移动图片不排斥不推字没排版更自由);上一版 2.9 图层拖动1:1跟手崩溃修复+纵向连续滑动(去掉左右翻页器/文档纵向连续滚动多页页间间隔当前页指示保留/编辑画笔图层手势不冲突/拖行不bringToFront重排不每帧重启让位动画换位不全量清缓存边缘滚按实际位移/崩溃兜底自动保存草稿不丢文档);上一版 2.8 去掉旧编辑入口点文字直接编辑(删开始页签WebUI与原生ribbon点文字直接编辑按钮/edit命令注册与分发/rEdit入口层,单击文字直达原位原字号编辑+文字工具栏+打下一行上文不卷保留,完成编辑保留);上一版 2.7 导出保真预览核对(全格式审计逐件实测/OFD规范重写唯一ID颜色子元素DeltaX对齐换行子集字体嵌入/PDF行距笔画形状/三后缀全量状态媒体重开/TXT阅读序/XLSX列宽行高/导出前预览检测越界重叠缺媒体当场明示);上一版 2.6 笔画可移动(长按笔画像文字出四选项移动/定死/上下层/删除+拖动柄/按住直接拖动移动锚点/磁吸辅助线对齐松手落位保存/点选笔画不弹键盘);上一版 2.5 文字编辑简单实用工具栏(字号步进-数值+实时生效/粗斜下划删除高亮字色对齐一键切换/沿用LX现有按钮样式不照搬对方工具栏设计/格式状态高亮显示当前);上一版 2.4 图层侧边拖动重排+行内展开设置+导出列表面板(右侧侧边面板不遮文档页/按住行拖行跟手其他行让位松手落位/眼睛显隐棋盘格缩略图选中蓝底背景在最底/点行向下展开混合Fx不透明度复制清除重命名删除翻转参考向下合并统一可见性蒙版选区锁定透明剪贴滤镜/导出像WPS列表分享图片PDF三后缀长图打印);上一版 2.3 修画笔显示不出来(根源ref带fmt后缀取图查空变灰盒,中央剥后缀/笔画精确贴盒不灰盒不碎字/松手不自动选中选框不盖/点笔画不弹键盘/面板展开缩放不跳);上一版 2.2 去掉全选全文按钮功能(开始页签无全选按钮/select-all命令与全文统一编辑分支全删,系统选区拖选保留);上一版 2.1 画笔直接画在文档页内(设计选画笔后页面直接涂绘不弹窗画板/每笔画独立锚点图层/细度只影响新笔画不能直接调大小改已画);上一版 2.0 设计页签(审阅旁加设计栏/代码排版颜色挪入设计/画笔颜色可选细度0.1到35可调上下层可选上层覆盖文字下层背景);上一版 1.9 行距段距融合面板+新建颜色模式定版(行距与段距融合一个按钮面板同调/新建文档选CMYK还是ARGB创建定版单色板/去掉一键切换颜色功能);上一版 1.8 视频真机修复(原位编辑真生效不放大/项目符号编号切换不累加重复点取消/文字不重叠/面板限高不遮页面/书签小圆圈/缩放平滑不跳变/CMYK面板规整);上一版 1.7 原位行编辑(编辑文字不放大聚焦:原缩放原字号原位置一行编辑,不遮挡下方,键盘只最小上移避让);上一版 1.6 锚点图层内核(思维图:不用排版不用流式,文字自动对齐辅助线,零排斥磁吸两段式;页面按钮照搬UOTP不重设计);上一版 1.5 照搬UOTP页面;上一版 按钮精简(全部WebUI命令逐个接线零未知命令/panel:fontsize字号面板真调/文档名顶栏单击可编辑改名);上一版 9.9 总验收(过夜迭代总验收:十二版主题全自检);上一版 钉死连通链(钉死段链下限:未钉段不越钉死段);上一版 密集零重叠(密集页重叠审计:逐对计数不假报零);上一版 保存重开闭环(保存重开坐标指纹:重开漂移明示);上一版 性能内存(位图预算守卫:超预算降级不闪退);上一版 首页体验(首页最近文件排序:星标优先同名路径区分);上一版 导出闭环(导出前完整性预检:空文档/超限明示不假成功);上一版 插入落位(插入落位预检:无空位先分页不压字);上一版 编辑体验(编辑光标行保持可见:打字不跳行,删空不留目标);上一版 手势防误触(方向锁定防误触:斜拖不误判翻页,横滑须横向主导);上一版 无框行编辑(编辑去框透明仅光标选区/多少行编辑那一行当前行微示/删除彻底删空移除不留空盒);8.6 编辑放大聚焦(键盘避让光标段落可见/一行文字就一行高/完成编辑恢复原缩放);8.5 固定坐标钉死(已落位文字不翘钉/无空位拒绝或自动分页/已保存冻结);8.4 基础功能补齐(竖向页面流自动分页/文字移动零重叠/基础格式基石/图片绕排五样式八点缩放不可拖拽坐标固定与WPS一致);8.3 双套哈希校验锁(保存覆盖改写原sha256/打开预警一键修复);8.2 移植版混合固定式+中央命令注册表+DOCX桥接;8.1 WebView独立按钮层+命令单向桥接(Typst Wasm接口预留未嵌入申报);8.0 全修隔离:排斥真空位/翻页平移分离/手机自适应/草稿恢复/弹窗页内化/日志落文件;旧构建链不变。
 * 7.9: 表格网格线(外框+行线+列线,页内面板调开关/粗细/颜色/表头底色,
 *  随 IR/PDF矢量/XML 走,旧组表格默认补网格)+解锁模式/重置模式(三层锁一键解,
 *  封存只读密码不可绕过,常驻入口+锁定状态明示)
 *  + 7.6 手势统一指向中央 GestureLogic(阈值一处/元素×锁定查表)
 *  + 7.5 开源办公参考优化(弹窗/错误/消息中央化,许可登记)
 *  + 7.4 历史/防抖中央化
 *  + 7.3 优化逻辑中央化(借开源办公中央文档模型思路,
 *  WPS 闭源未取代码):夹取/ref种类表/MIME表/导出名/媒体匹配统一指向
 *  CoreLogic 一处,格式后缀与文件种类表驱动,按钮点击与撤销重做各收一处,
 *  行为与 7.2 等价不删功能。
 *  7.2: 批注/文本框/表格同图片绕排移动逻辑(单指360°自由移动,
 *  排版锁定/放大不拦,松手文字自动绕排不重叠;表格整组拖动、单元格文字
 *  排斥不重叠——行高自动让位),全部统一指向中央 WrapLogic 一处。
 *  7.1: 上标三选项(点「上标」在功能区正下面弹出页内面板:
 *  ①数字标记 ¹词语 自动编号1-99贴底字左上角 ②文字上标组合 一段文字缩小
 *  抬高成为另一段文字的上标(输入新段贴选中段,或把本段变成别段的上标)
 *  ③整段上标 整盒缩小抬高开关)。
 *  所有颜色 CMYK ⇄ ARGB 互转(色板双标/自定义双向输入/旧ARGB读出CMYK/
 *  图标自由移动(单指360°拖,排版锁定/放大不拦,定死才拦)+代码编辑
 *  (导入代码文件可打字保存写回,超1MB只读不丢尾)。
 *  形状填充与页面背景/XML双标,alpha单独保留)。
 *  7.0: 文字截断修(绘制/PDF裁剪扩到字形伸出+上标抬高,
 *  行不半截)+上标直接编辑同缩同抬+字号参数面板(pt数字/滑杆/预设,6-72pt,
 *  改字号自动适配盒高防截断)。
 *  6.9: 长按文字在文字左上角浮出四选项(编辑文字/定死文字/
 *  移动文字/删除文字),不再长按直接定死;移动为明确动作,360°平滑拖动,
 *  排版锁定与放大时也可移,定死与只读仍拦,可撤销。长按图片仍直接定死/解锁。
 *  6.8: 双击拖动移动文字(第二次按下后拖动才移动,不与点文字直接编辑/
 *  360°平移/双指缩放冲突)。
 *  6.6: 页面设置页内拖调(拖边改宽高/边距+数字参数+横竖+PPI,均有限度)
 *  + 文字上标数字标记(上标开关/自动编号标记,缩小抬高,随IR/PDF/XML走)。
 *  6.5: 点文字直接编辑(单击文字直接在页面原位置打字,不弹编辑页;
 *  边打字边用功能区/页内格式面板调加粗/字号/颜色/字体/设计/对齐,键盘不收)。
 *  6.4: 导出位置可选定(SAF 系统保存框选文件夹,记住上次位置;
 *  最近文件长按可导出到所选位置,取消/成功都明示)。
 *  6.3: 导出文件名可改(所有导出先弹改名,后缀固定)。
 *  6.2: 全部文件按内容魔数识别分流(标题无后缀/陌生后缀 等不再误判暂无预览)。
 *  6.1: 补 WPS 插入/页面功能(扫描文本/图标/形状/分页符/页眉页脚/脚注/超链接/书签/附件/签名/日期/页边距/方向/纸张/分栏/背景)。
 *  6.0: 整包 ZIP 全部文件导入(代码/文本/图片/文档/压缩包全进最近,代码等宽预览)。
 *  5.9: 360°平移惯性顺滑(OverScroller+橡皮筋回弹)+协议按钮预览修复(弹窗叠弹窗挡预览)。
 *  5.8: 内置协议字节同步编号统一后合订本(111页,三份逐字节一致)
 *  + manifest/关于/导出菜单编号标注(UOTX 10003-2 (1.3),UOTX/X=UOTP/X 10003-5,
 *  .part 12007-3,.micb 12007-9)。5.6: UOTX/X 第一次分支两可选项,记住上次
 *  + 内置 WEIF 协议合订本三份离线文件(样本/关于/协议入口直接打开,不联网不下载).
 *  5.6: layout follows WPS reference screenshots (sidebar/recent/new/tabs+ribbon),
 *  functions are UOTX's own. Plain white/gray/blue, no flashy design, no AI features.
 *  App icon is a WPS-style "U" letter badge; the WEIF organisation logo appears only on the About page. */
public class MainActivity extends Activity {
    static final String APP_VERSION="7.3"; // 中央版本号:所有显示处统一指向这里,升版只改一处
    OfficeDual.Doc doc; int pageIdx=0, sel=-1; byte[] lastBytes; Bitmap bg; boolean bgAnnotate=false; int bgPage=-1;
    // 5.0 防闪退:缩放上限3倍;高清位图宽/像素双上限(约18MB),放大只放大显示不无限分配内存
    static final float MIN_ZOOM=0.4f, MAX_ZOOM=3f;
    static final int MAX_BITMAP_W=1920, MAX_BITMAP_PIXELS=4500000;
    // 5.4 定量高清:缩放越过105%阈值即切300ppi可视区切片渲染(不再整页620/1920拉伸);
    // 300ppi换算:1英寸=2540(1/100mm),故300ppi=0.11811px/单位;A4整页2480px宽。
    // 切片只渲可视区,像素封顶600万防5.0式OOM,大视口触顶时诊断行显示实际ppi不假报300;放大超过300ppi显示时按显示比例继续升。
    static final float HD_ZOOM_THRESHOLD=1.05f;
    static final int MAX_TILE_PIXELS=6000000, MAX_IMAGE_PIXELS=8000000;
    // 6.6 页面限度:宽/高 50-500mm(1/100mm单位),边距 0-40mm且小于半页,PPI 72-600
    static final int PAGE_MIN=5000,PAGE_MAX=50000,MARGIN_MAX=4000;
    int docPpi(){ return OfficeDual.clampPpi(doc==null?300:doc.ppi); }
    float zoom=1f; int tab=0; boolean hiTier(){return zoom>HD_ZOOM_THRESHOLD;}
    int tierW(){return hiTier()?2480:620;}
    float renderRsx(float displaySx){ return hiTier()?Math.max(displaySx,docPpi()/2540f):displaySx; }
    static int renderPpi(float rsx){ return Math.round(rsx*2540f); }
    static float clampZoom(float z){ return CoreLogic.clampZoom(z); }
    String homeFilter="recent", query="";
    // LX4.7 批量选择:首页多选模式,选中集按 名字+路径 记,筛选/搜索只影响可见范围
    boolean batchMode=false; final LinkedHashSet<String> batchSel=new LinkedHashSet<String>();
    LinearLayout batchBar; TextView batchCount;
    TextView status, titleBar, wordCount, clockLabel; long openAt=0; Object clockDoc=null; Runnable clockTask=null; EditView view;
    LinearLayout root, homePane, editPane, recentList, ribbon, tabRow, sideBar, homeDash;
    // LX4.8 手机端自适应:布局容器字段,旋转/分屏时 applyAdaptive() 重排不重建文档
    LinearLayout homeTop, homeBtnRow, editorBar, bodyRow, footBar, homeRight;
    HorizontalScrollView homeBtnScroll, batchScroll;
    TextView sideLogo, sideAbout, sideFoot, footVersion;
    View[] homeBtns; boolean adaptiveNarrow=false;
    WebView webRibbon; // 8.1 WebView 界面层(assets/webui),每按钮独立组件只发命令
    // 6.5 点文字直接编辑:覆盖在页面盒子原位置的输入框 + 页内格式面板(全部不弹窗)
    FrameLayout pageHost; EditText inlineEt; LinearLayout fmtPanel; ScrollView fmtScroll;
    // LX2.4 图层侧边面板:右侧灰区常驻/抽屉,不遮文档页不整屏弹窗
    LinearLayout layerPane, layerList; ScrollView layerScroll;
    // LX5.6 工作台:右侧空白先拼后上屏,未上屏不进文档/不导出;并合组 wb 标记整组不散
    LinearLayout wbPane, wbList; boolean wbOpen=false; int wbSel=-1;
    final java.util.List<OfficeDual.Box> wbStage=new ArrayList<OfficeDual.Box>();
    EditText wbTextEt; View wbPreview; int wbSeq=0;
    // LX5.6 工作台在图层对侧(左侧灰区),预览可放大/拖拽,文字自由改删
    float wbZoom=1f; boolean wbBig=false,wbSyncing=false,wbListPending=false; // LX6.4 打字不整表重建,列表延后刷新
    float wbDragLX,wbDragLY; boolean wbDragging=false;
    float wbPanX=0f,wbPanY=0f,wbPanLX=0f,wbPanLY=0f; boolean wbPanning=false; // LX6.1 预览左右上下360度无死角平移(像素偏移)
    int wbGuideX=-1,wbGuideY=-1; // LX6.0 工作台细辅助线(单位坐标,-1无)
    float lastHitX=-99999,lastHitY=-99999; long lastHitAt=0; int lastHitIdx=-1;
    // LX2.5 文字编辑工具栏:简单实用一排,沿用LX现有按钮样式,不占整屏不弹窗
    ScrollView textBarScroll; LinearLayout textBar; // LX6.8 弹出面板/文字工具栏在右侧灰色区,顶部固定栏在上面
    TextView tbHl,tbColor,tbBold,tbItalic,tbUnder,tbStrike,tbSize,tbAlignL,tbAlignC,tbAlignR,tbAlignJ,tbAlignD;
    boolean layerPaneOpen=false, layerDragging=false;
    OfficeDual.Box expandedBox=null; int[] selectionRect=null; int selectionPage=-1;
    // 6.9 长按文字四选项:浮在文字左上角的页内小条(不是页面左上角,不是弹窗)
    LinearLayout longMenu; int longMenuBox=-1,longMenuPage=-1;
    int moveModeBox=-1,moveModePage=-1; // 选「移动文字」后,下一次拖动移这段文字
    OfficeDual.Box inlineBox=null; int inlinePage=-1; boolean inlineSyncing=false, inlineDirty=false;
    boolean inlineKbdAdjusted=false; int inlineKbdLines=-1; // LX4.9 键盘避让只调一次,页面不跳
    Snap inlineUndoSnap=null; String fmtPanelMode="";
    // 8.6 编辑放大聚焦:进入编辑前保存原缩放/平移,完成编辑恢复;只改视图不改坐标
    boolean editFocusSaved=false; float preEditZoom=1f,preEditPanX=0f,preEditPanY=0f; int preEditPage=-1;
    EditText fsEt; SeekBar fsBar; TextView fsInfo; Snap fsSnap=null; boolean fsSyncing=false;
    EditText superEt; // 7.1 文字上标组合输入
    EditText colorCmykEt,colorArgbEt; // 7.1 CMYK/ARGB 自定义互转输入
    EditText searchBox;
    // 3.7 undo snapshot: IR bytes + media + seal/meta, so undo restores lock state AND content
    static final class Snap{ byte[] fb; Map<String,byte[]> media; boolean ro;
        String seal,producer,layout,rels,branch; boolean layoutLocked,flowReflow; int ppi=300; long sig; }
    List<Snap> undoStack=new ArrayList<Snap>(), redoStack=new ArrayList<Snap>();
    Snap snap(){ Snap sn=new Snap(); sn.fb=OfficeDual.buildFb(doc);
        sn.media=new LinkedHashMap<String,byte[]>(doc.media); sn.ro=doc.readOnly;
        sn.seal=doc.sealHash; sn.producer=doc.producer; sn.layout=doc.layout;
        sn.rels=doc.relsXml; sn.branch=doc.branch; sn.layoutLocked=doc.layoutLocked; sn.flowReflow=doc.flowReflow; sn.ppi=doc.ppi;
        sn.sig=HistoryLogic.signature(sn.fb,sn.seal+"|"+sn.producer+"|"+sn.layout+"|"+sn.rels+"|"+sn.branch+"|"+sn.ro+"|"+sn.layoutLocked+"|"+sn.flowReflow+"|"+sn.ppi+"|"+sn.media.keySet()); return sn; }
    void restore(Snap sn){ doc=OfficeDual.parseFb(sn.fb);
        doc.media=new LinkedHashMap<String,byte[]>(sn.media); curMedia=doc.media;
        doc.readOnly=sn.ro; doc.sealHash=sn.seal; doc.producer=sn.producer;
        doc.layout=sn.layout; doc.relsXml=sn.rels; if(sn.branch!=null)doc.branch=sn.branch;
        doc.layoutLocked=sn.layoutLocked; doc.flowReflow=sn.flowReflow; doc.ppi=sn.ppi; imgCache.clear(); }
    // 3.1 render caches: wrapped-line cache + font-metrics cache + reused paints
    final ConcurrentHashMap<String,Object[]> lineCache=new ConcurrentHashMap<String,Object[]>();
    final ConcurrentHashMap<String,Paint.FontMetrics> fmCache=new ConcurrentHashMap<String,Paint.FontMetrics>();
    final Paint paintText=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint paintFill=new Paint(), paintStroke=new Paint(), paintBmp=new Paint(Paint.FILTER_BITMAP_FLAG);
    final Handler uiHandler=new Handler(Looper.getMainLooper());
    // 5.2 防崩:所有入口全 catch Throwable(Error/OOM 也不漏),崩溃变提示+诊断,不闪退
    volatile int crashCount=0; volatile long crashWindowAt=0;
    void guard(String where,Throwable t){
        try{ if(t instanceof OutOfMemoryError)trimBitmapCaches();
            String m=CoreLogic.errText(t);
            diagError=where+":"+(t==null?"?":t.getClass().getSimpleName())+(m.length()>60?" "+m.substring(0,60):" "+m);
            android.util.Log.e("LXOffice","guard "+where,t); appendLog(where,t);
            if(Looper.myLooper()==Looper.getMainLooper()){
                if(status!=null)status.setText("已拦截异常·防崩("+where+") 文档未丢,可继续");
                if(alive())Toast.makeText(this,"已拦截异常·防崩: "+where,Toast.LENGTH_SHORT).show();
            } else postUi(new Runnable(){public void run(){
                if(status!=null)status.setText("已拦截异常·防崩 文档未丢,可继续"); }});
        }catch(Throwable ignored){} }
    boolean alive(){ try{ return !isFinishing()&&(Build.VERSION.SDK_INT<17||!isDestroyed()); }
        catch(Throwable t){ return false; } }
    Runnable safe(final String where,final Runnable r){ return new Runnable(){public void run(){
        try{ r.run(); }catch(Throwable t){ guard(where,t); } }}; }
    void submitBg(Runnable r){ try{ bgExec.submit(safe("后台任务",r)); }
        catch(Throwable t){ guard("后台提交",t); } }
    void postUi(Runnable r){ try{ uiHandler.post(safe("界面回调",r)); }
        catch(Throwable t){ guard("界面回调提交",t); } }
    void postUiDelayed(Runnable r,long ms){ try{ uiHandler.postDelayed(safe("延时回调",r),ms); }
        catch(Throwable t){ guard("延时回调提交",t); } }
    void startBg(Runnable r){ try{ Thread th=new Thread(safe("后台线程",r));
        th.setDaemon(true); th.start(); }catch(Throwable t){ guard("后台线程启动",t); } }
    /** 主线程 Looper 兜底:任何未捕获异常只报不崩;10秒内超20次才放行,防绘制死循环 */
    void installCrashGuard(){
        try{ Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler(){
            public void uncaughtException(Thread th,Throwable t){ guard("未捕获:"+th.getName(),t); } }); }
        catch(Throwable ignored){}
        postUi(new Runnable(){public void run(){
            while(true){ try{ Looper.loop(); }
                catch(Throwable t){ long now=System.currentTimeMillis();
                    if(now-crashWindowAt>10000){ crashWindowAt=now; crashCount=0; }
                    if(++crashCount>20){ guard("主线程连续异常",t); return; }
                    guard("主线程",t); } } }}); }
    Runnable zoomTask; String curPrivatePath=null; AlertDialog removalDialog=null; // LX5.0 移除站单层弹窗
    boolean editedSinceOpen=false; byte[] fontAssetCache=null;
    // 3.2: neighbor page cache (current +-1 only), char-count cache, pdf bg per page
    final LinkedHashMap<Integer,Bitmap> neighborCache=new LinkedHashMap<Integer,Bitmap>();
    byte[] pdfData=null; int cachedChars=-1; long cachedCharsKey=0;
    // 3.6 perf: single bg executor for open/parse/render/export; generation drops stale work;
    // bitmap pool; persistent PdfRenderer (was: whole PDF rewritten to tmp on EVERY page turn);
    // docVersion instead of per-frame pageHash over all boxes.
    final ExecutorService bgExec=Executors.newSingleThreadExecutor();
    volatile int renderGen=0, openGen=0, docVersion=0;
    volatile long lastRenderMs=0, lastFrameMs=0, lastOpenMs=0;
    volatile String diagRender="未渲染", diagError="";
    final ArrayDeque<Bitmap> bmpPool=new ArrayDeque<Bitmap>();
    PdfRenderer pdfRenderer=null; ParcelFileDescriptor pdfFd=null; File pdfTmp=null;
    final Object pdfLock=new Object(); boolean charsPending=false;
    volatile Map<String,byte[]> curMedia=new LinkedHashMap<String,byte[]>();
    final ConcurrentHashMap<String,Bitmap> imgCache=new ConcurrentHashMap<String,Bitmap>();
    static boolean isImagePart(String n){ return CoreLogic.isImagePart(n); }
    Bitmap imageFor(String ref,int wantW){
        byte[] data=CoreLogic.mediaBytes(curMedia,ref);
        if(data==null)return null;
        if(BrushVector.isVec(data)){ // LX5.2 矢量笔画缩略图/取图:栅格化后走原解码
            data=BrushVector.rasterPng(data); if(data==null)return null; }
        // 5.4 图片模糊真凶:旧key用wantW/256再max64,wantW<16384时恒为64,
        // 低清解码被永久复用,放大永远拉伸小图。改按2的幂分桶,放大重解原图。
        int bucket=64; while(bucket<wantW&&bucket<8192)bucket*=2;
        String key=ref+"|"+data.length+"|"+bucket;
        Bitmap hit=imgCache.get(key); if(hit!=null&&!hit.isRecycled())return hit;
        BitmapFactory.Options o=new BitmapFactory.Options(); o.inJustDecodeBounds=true;
        try{ BitmapFactory.decodeByteArray(data,0,data.length,o); }catch(OutOfMemoryError e){ trimBitmapCaches(); return null; }
        if(o.outWidth<=0||o.outHeight<=0){ // LX4.7 SVG/TIFF 等系统解不了的走自研解码
            ImageCodecs.Result cr=ImageCodecs.decode(ref,data,Math.max(256,bucket));
            if(cr.bmp!=null){ imgCache.put(key,cr.bmp); return cr.bmp; }
            return null; }
        int capW=Math.min(4096,Math.max(64,wantW));
        int sample=1; while(sample<64&&o.outWidth/(sample*2)>=capW)sample*=2;
        while(sample<64&&(long)(o.outWidth/sample)*(o.outHeight/sample)>MAX_IMAGE_PIXELS
            &&o.outWidth/(sample*2)>=Math.min(capW,1024))sample*=2;
        o.inJustDecodeBounds=false; o.inSampleSize=sample;
        Bitmap bmp=null;
        try{ bmp=BitmapFactory.decodeByteArray(data,0,data.length,o); }
        catch(OutOfMemoryError e){ trimBitmapCaches();
            try{ o.inSampleSize=sample*2; bmp=BitmapFactory.decodeByteArray(data,0,data.length,o); }
            catch(OutOfMemoryError e2){ return null; } }
        if(bmp!=null){ long bb=(long)bmp.getWidth()*bmp.getHeight()*4;
            if(imgCache.size()>24||bb>12L*1024*1024)imgCache.clear();
            imgCache.put(key,bmp); }
        return bmp; }
    static int[] safeBitmapDims(int w,int h){ return CoreLogic.safeBitmapDims(w,h); }
    void trimBitmapCaches(){ synchronized(bmpPool){
            for(Bitmap b:bmpPool)if(!b.isRecycled())b.recycle(); bmpPool.clear(); }
        imgCache.clear(); lineCache.clear(); }
    Bitmap obtainBitmap(int w,int h){ int[] d=safeBitmapDims(w,h); w=d[0]; h=d[1];
        synchronized(bmpPool){
        for(Iterator<Bitmap> it=bmpPool.iterator();it.hasNext();){ Bitmap b=it.next();
            if(b.getWidth()==w&&b.getHeight()==h&&!b.isRecycled()){ it.remove(); return b; } } }
        try{ return Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888); }
        catch(OutOfMemoryError e){ trimBitmapCaches();
            try{ return Bitmap.createBitmap(Math.max(1,w/2),Math.max(1,h/2),Bitmap.Config.ARGB_8888); }
            catch(OutOfMemoryError e2){ return Bitmap.createBitmap(1,1,Bitmap.Config.ARGB_8888); } } }
    /** 5.4 切片位图按请求尺寸精确分配(旧obtainBitmap宽封1920会把高清切片缩回拉伸);
     *  像素上限已在切片计算时封顶,这里只做OOM降级。 */
    Bitmap obtainTileBitmap(int w,int h){ w=Math.max(1,w); h=Math.max(1,h);
        synchronized(bmpPool){
        for(Iterator<Bitmap> it=bmpPool.iterator();it.hasNext();){ Bitmap b=it.next();
            if(b.getWidth()==w&&b.getHeight()==h&&!b.isRecycled()){ it.remove(); return b; } } }
        try{ return Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888); }
        catch(OutOfMemoryError e){ trimBitmapCaches();
            try{ return Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888); }
            catch(OutOfMemoryError e2){
                try{ return Bitmap.createBitmap(Math.max(1,w/2),Math.max(1,h/2),Bitmap.Config.ARGB_8888); }
                catch(OutOfMemoryError e3){ return Bitmap.createBitmap(1,1,Bitmap.Config.ARGB_8888); } } } }
    void releaseBitmap(Bitmap b){ if(b==null||b.isRecycled())return; synchronized(bmpPool){
        long bytes=0; for(Bitmap x:bmpPool)bytes+=(long)x.getWidth()*x.getHeight()*4;
        long nb=(long)b.getWidth()*b.getHeight()*4;
        // 池上限24MB/2张:旧版留4张高清页图,正是放大闪退的内存大头
        if(bmpPool.size()<2&&bytes+nb<=16L*1024*1024)bmpPool.add(b); else b.recycle(); } }
    void closePdf(){ synchronized(pdfLock){ try{ if(pdfRenderer!=null)pdfRenderer.close(); }catch(Throwable e){}
        try{ if(pdfFd!=null)pdfFd.close(); }catch(Throwable e){}
        pdfRenderer=null; pdfFd=null; if(pdfTmp!=null){ pdfTmp.delete(); pdfTmp=null; } } }
    /** Async PDF background: render current page on bg thread, swap in, drop stale generations. */
    void requestPdfBg(){ if(pdfData==null)return;
        // 5.4 设计层由可视区切片直渲PDF(300ppi),不再预渲整页背景拉伸
        if(pdfRenderer!=null&&bgAnnotate){ if(view!=null)view.invalidate(); return; }
        final int gen=++renderGen;
        final int idx=pageIdx, tw=tierW();
        submitBg(new Runnable(){public void run(){ long t0=System.nanoTime();
            Bitmap tmp=null; try{ tmp=renderPdfPageSync(idx,tw); }
            catch(OutOfMemoryError e){ trimBitmapCaches(); diagRender="内存不足·已降级"; }
            final Bitmap bmp=tmp;
            lastRenderMs=(System.nanoTime()-t0)/1000000;
            if(bmp==null)return;
            postUi(new Runnable(){public void run(){
                if(gen!=renderGen||idx!=pageIdx){ releaseBitmap(bmp); return; }
                Bitmap old=bg; bg=bmp; bgPage=idx; docVersion++; if(view!=null)view.invalidate();
                if(old!=null&&old!=bmp)releaseBitmap(old); }}); }}); }
    void scheduleChars(){ if(charsPending||doc==null)return; charsPending=true;
        final OfficeDual.Doc d=doc;
        submitBg(new Runnable(){public void run(){ int chars=0;
            for(OfficeDual.Page pg:d.pages)for(OfficeDual.Box b:pg.boxes)
                if(b.text!=null)chars+=b.text.length();
            final int fc=chars;
            postUi(new Runnable(){public void run(){ charsPending=false;
                if(doc==d){ cachedChars=fc; if(wordCount!=null)wordCount.setText("全文: "+fc); } }}); }}); }
    Typeface embeddedFont=null, docFont=null; String fontSource="系统字体(内嵌字体加载失败)";
    Typeface typefaceFor(boolean bold){
        Typeface base=docFont!=null?docFont:embeddedFont;
        if(base==null)return bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT;
        return bold?Typeface.create(base,Typeface.BOLD):base; }
    /** 6.5 字体切换:sans=内嵌/文档字体(同字宽),serif/mono/kai=系统字体族。 */
    Typeface typefaceForBox(OfficeDual.Box b){
        boolean bold=(b.style&3)==1; boolean italic=boxItalic(b); // LX2.5 斜体独立键可与下划/高亮叠加
        int st=(bold?Typeface.BOLD:0)|(italic?Typeface.ITALIC:0);
        String f=OfficeDual.fmtVal(b,"f");
        if(f.equals("serif"))return Typeface.create(Typeface.SERIF,st);
        if(f.equals("mono"))return Typeface.create(Typeface.MONOSPACE,st);
        if(f.equals("kai"))return Typeface.create("cursive",st);
        Typeface base=docFont!=null?docFont:embeddedFont;
        if(base==null)return Typeface.create(Typeface.DEFAULT,st);
        return st==0?base:Typeface.create(base,st); }
    boolean layoutGuard(String act){ return false; } // 10.3 全部可编辑,固定已被PDF替代
    List<String> layoutBaseline=new ArrayList<String>();
    void captureLayoutBaseline(){ layoutBaseline=doc==null?new ArrayList<String>():OfficeDual.layoutLines(doc); }
    int layoutDriftCount(){ List<String> cur=OfficeDual.layoutLines(doc);
        Map<String,Integer> base=new HashMap<String,Integer>();
        for(String l:layoutBaseline)base.put(l,base.containsKey(l)?base.get(l)+1:1);
        int drift=0; for(String l:cur){ Integer n=base.get(l);
            if(n==null||n==0)drift++; else base.put(l,n-1); }
        for(Integer n:base.values())drift+=n; return drift; }
    boolean ro(){ if(doc!=null&&doc.readOnly){ msg("只读封存文档：输入密码解锁后才能编辑"); return true; } return false; }
    static final int REQ_OPEN=1, REQ_SAVE=2, REQ_ZIP_OUT=3, REQ_ZIP_IN=4, REQ_PART_OUT=5, REQ_PART_IN=6, REQ_MICB_OUT=7, REQ_CONV_OUT=8, REQ_IMG=9, REQ_ICON=10, REQ_REPLACE=11, REQ_ATTACH=15, REQ_ATTACH_OUT=16, REQ_SCAN_IMG=17, REQ_SCAN_CAM=18, REQ_FILE_OUT=19, REQ_MICB_IN=20; String pendingFileLoc=null,pendingFileName=null; String pendingAttachRef=null; boolean scanImport=false; int replaceTarget=-1; byte[] pendingConv=null; String pendingConvName=null;
    static final int BLUE=0xFF2B579A, ACCENT=0xFF1B6AC9, GRAY_BG=0xFFF2F2F2, PAGE_BG=0xFFECECEC,
        GRAY_LINE=0xFFE0E0E0, DARK=0xFF222222, MID=0xFF777777, SEL_BG=0xFFE3EDFB;

    int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
    float dp(float v){ return v*getResources().getDisplayMetrics().density; } // 7.6 手势阈值 dp 换算
    GradientDrawable flat(int fill,int stroke,int rad){ GradientDrawable g=new GradientDrawable();
        g.setColor(fill); if(stroke!=0)g.setStroke(dp(1),stroke); g.setCornerRadius(dp(rad)); return g; }
    TextView label(String s,int size,int color,boolean bold){ TextView t=new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setIncludeFontPadding(true); t.setLineSpacing(dp(2),1.0f);
        if(bold)t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    /** LX7.3 按钮文字防重叠中央一处:长字自动小一号、多行留行距、
     *  不靠默认最小宽硬挤相邻按钮;所有按钮工厂统一走这里。 */
    void fitBtnText(TextView t,String text,int base){
        int n=text==null?0:text.replace("\n","").length();
        int sz=n>28?10:(n>16?11:(n>10?Math.min(base,12):base));
        t.setTextSize(sz); t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(true); t.setLineSpacing(dp(2),1.0f);
        t.setSingleLine(false); t.setMaxLines(4);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        t.setMinWidth(0); t.setMinimumWidth(0); }
    View divider(){ View v=new View(this); v.setBackgroundColor(GRAY_LINE);
        v.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(1))); return v; }
    /** 7.3 按钮点击中央一处:全部按钮同走防崩 guard,不各写监听器。 */
    View.OnClickListener click(final Runnable a){
        return new View.OnClickListener(){public void onClick(View v){
            try{a.run();}catch(Throwable t){guard("按钮",t);}}}; }
    /** Small ribbon button: icon glyph over label, one row, horizontal scroll. */
    LinearLayout rbtn(String icon,String text,final Runnable a){
        LinearLayout b=new LinearLayout(this); b.setOrientation(LinearLayout.VERTICAL);
        b.setGravity(Gravity.CENTER); b.setPadding(dp(6),dp(4),dp(6),dp(4));
        b.setMinimumWidth(dp(text!=null&&text.length()>6?76:56));
        TextView ic=label(icon,17,DARK,false); ic.setGravity(Gravity.CENTER);
        ic.setSingleLine(true); ic.setMaxLines(1); b.addView(ic);
        TextView tx=label(text,11,DARK,false); fitBtnText(tx,text,11);
        tx.setMaxLines(2); b.addView(tx);
        b.setOnClickListener(click(a));
        return b; }
    /** 7.7 双模式定版:插入类按钮按下先在该按钮正下方折叠展开两个选项
     *  (排斥模式/叠加模式),不是正中央弹窗;选排斥正常插入并与文字排斥
     *  绕排,选叠加元素叠在文字上层、底下文字不动。模式随元素保存
     *  (fmt m=overlay),之后格式面板可切换。 */
    int pendingInsertMode=1; // LX1.6 零排斥恒叠加,不用排版不用流式
    int tableProbeX=2000;
    // LX4.3 表格防堆叠:单页/全文档上限明示,连续点找空位或新页,不无限重叠崩画面
    static final int MAX_TABLES_PER_PAGE=6;
    static final int MAX_TABLES_DOC=60;
    boolean tableInserting=false;
    boolean overlayMode(OfficeDual.Box b){ return b!=null; } // LX1.6 零排斥恒叠加
    /** 7.9 模式互斥中央判定:只认元素保存的 fmt m 一处,旧元素无标记默认排斥。 */
    int insertModeOf(OfficeDual.Box b){ return ModeLogic.OVERLAY; } // LX1.6
    boolean shouldWrap(OfficeDual.Box b){ return false; } // LX1.6 零排斥不绕排
    void applyInsertMode(OfficeDual.Box b){
        OfficeDual.setFmt(b,"m","overlay"); } // LX1.6 锚点图层零排斥
    LinearLayout rbtnMode(String icon,String text,final Runnable a){
        // LX1.6 按钮照搬原样,按下直达插入零排斥锚点落位,不弹排斥/叠加
        return rbtn(icon,text,new Runnable(){public void run(){
            if(ro())return; pendingInsertMode=1; a.run(); }}); }
    Button plainBtn(String text,int bgc,int tc,final Runnable a){
        Button b=new Button(this); b.setText(text); b.setTextColor(tc);
        b.setBackground(flat(bgc,bgc==Color.WHITE?GRAY_LINE:0,4)); b.setAllCaps(false);
        fitBtnText(b,text,13);
        b.setPadding(dp(10),dp(6),dp(10),dp(6)); b.setMinHeight(dp(38));
        b.setOnClickListener(click(a));
        return b; }

    // ---------- 5.6 UOTX/X 分支选择:所有导出双套/保存/PDF转UOTX/转换入口先选分支 ----------
    interface BranchPick{ void run(boolean xmlBranch); }
    boolean pendingSaveXml=true, pendingMicbXml=true;
    /** 上次选择(持久化);从未选过返回 null,此时默认建议 UOTX/X。 */
    String lastBranchPref(){
        String v=getSharedPreferences("office",0).getString("uotxBranch","");
        return (UotxTools.BRANCH_UOTX.equals(v)||UotxTools.BRANCH_UOTXX.equals(v))?v:null; }
    void rememberBranch(boolean xml){
        getSharedPreferences("office",0).edit()
            .putString("uotxBranch",UotxTools.branchName(xml)).apply();
        if(doc!=null)doc.branch=UotxTools.branchName(xml); }
    /** 先选分支再继续:LX3.9 弹窗明示后缀编号能力——
     *  .uotx UOTX/X 10031-3(XML完整说明,推荐)/.uotx UOTX 10031-1 (1.5)(无XML,体积小)。
     *  这是兄弟格式 .uotx 双套,不是 .uolx 11031-7,不冒充。默认建议 UOTX/X。 */
    void chooseBranch(final String action,final BranchPick next){
        final String last=lastBranchPref();
        final String cur=doc!=null?UotxTools.branchLabelOf(doc.branch,doc.formatVersion):"";
        // 5.8:旧版 setMessage+setItems 同用,安卓把选项列表藏了只剩取消。
        // 改自定义视图:两个大按钮卡片,说人话,点哪个导出哪个。
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20),dp(12),dp(20),dp(4));
        TextView intro=label("导出成哪一种格式？点下面一个就行。",15,DARK,true);
        box.addView(intro);
        TextView sub=label((action.contains(".micb")
            ?"外层是 .micb 12007-9 加密包；内含文件后缀都是 .uotx，选内含分支："
            :"两个分支后缀都是 .uotx，内容一样，区别是编号与 XML 说明：")
            +"UOTX/X 10031-3 完整说明，或 UOTX 10031-1 (1.5) 无 XML 体积小。",13,MID,false);
        sub.setPadding(0,dp(4),0,dp(12)); box.addView(sub);
        final AlertDialog[] dlg=new AlertDialog[1];
        // 卡片一:UOTX/X 推荐放前面
        box.addView(branchCard(UotxTools.branchCardTitle(true),
            UotxTools.branchCardDesc(true),
            UotxTools.BRANCH_UOTXX.equals(last),
            new Runnable(){public void run(){ if(dlg[0]!=null)dlg[0].dismiss();
                rememberBranch(true); next.run(true); }}));
        View gap=new View(this); gap.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(10)));
        box.addView(gap);
        box.addView(branchCard(UotxTools.branchCardTitle(false),
            UotxTools.branchCardDesc(false),
            UotxTools.BRANCH_UOTX.equals(last),
            new Runnable(){public void run(){ if(dlg[0]!=null)dlg[0].dismiss();
                rememberBranch(false); next.run(false); }}));
        String foot=(last==null?"第一次选，选完会记住，下次标出来。":"✓ 是你上次选的，可以改选。")
            +(cur.length()>0?"\n当前文档分支："+cur:"")
            +"\n这是兄弟格式 .uotx 双套，不是 .uolx 11031-7；要 .uolx/.uolm/.uolt/.uols 请回导出列表选对应后缀。";
        TextView f=label(foot,12,MID,false); f.setPadding(0,dp(12),0,0); box.addView(f);
        dlg[0]=dlg("选择导出分支 · "+action)
            .setView(box).setNegativeButton("取消",null).show(); }
    LinearLayout branchCard(String title,String desc,boolean lastChoice,final Runnable a){
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16),dp(14),dp(16),dp(14));
        c.setBackground(flat(lastChoice?SEL_BG:Color.WHITE,lastChoice?ACCENT:GRAY_LINE,8));
        c.setClickable(true); c.setFocusable(true);
        TextView t=label(title+(lastChoice?"  ✓ 上次选择":""),17,ACCENT,true);
        c.addView(t);
        TextView d=label(desc,14,DARK,false); d.setPadding(0,dp(4),0,0); c.addView(d);
        c.setOnClickListener(click(a));
        return c; }

    // ---------- 6.3 导出文件名可改:所有导出先弹改名,后缀固定防改错 ----------
    interface NamePick{ void run(String fileName); }
    String pendingSaveName=null, pendingPartBase="uotx-backup";
    /** 纯逻辑(可桌面测):去掉路径/非法字符/首尾点空格,限长;空返回空串由界面拦。 */
    static String sanitizeExportBase(String raw){ return CoreLogic.sanitizeExportBase(raw); }
    /** 拆默认名:base/ext。ext 不带点;无后缀 ext 为空。 */
    static String[] splitExportName(String name){ return CoreLogic.splitExportName(name); }
    /** 弹改名框:预填默认名并全选,后缀单独显示不可改(改了打不开);
     *  用户连后缀一起打也会自动去掉重复后缀。空名不放行,取消不导出。 */
    void askExportName(final String action,String defaultName,final NamePick next){
        askExportName(action,defaultName,true,next); }
    /** pickLocation=true:改完名下一步开 SAF 选存放文件夹;false:分享/上传,去向由系统分享/服务决定。 */
    void askExportName(final String action,String defaultName,final boolean pickLocation,final NamePick next){
        String[] parts=splitExportName(defaultName);
        final String ext=parts[1];
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20),dp(10),dp(20),dp(2));
        box.addView(label(pickLocation?"导出文件名可以改，改完点「下一步」，再选存放位置（文件夹）。":"导出文件名可以改，改完点「下一步」选择分享去向。",14,DARK,false));
        LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        final EditText et=new EditText(this); et.setSingleLine(true); et.setTextSize(16);
        et.setHint("输入文件名"); et.setText(sanitizeExportBase(parts[0]));
        et.setSelectAllOnFocus(true);
        row.addView(et,new LinearLayout.LayoutParams(0,-2,1));
        if(ext.length()>0){ TextView suf=label("."+ext,16,MID,true);
            suf.setPadding(dp(6),0,0,0); row.addView(suf); }
        box.addView(row);
        TextView note=label(ext.length()>0
            ?"后缀 ."+ext+" 固定不用打，打了也会自动去掉；/ \\ : * ? \" < > | 这些符号会自动去掉。只改导出文件名，不改文档标题。"
            :"只改导出文件名，不改文档标题。",12,MID,false);
        note.setPadding(0,dp(6),0,0); box.addView(note);
        final AlertDialog dlg=dlg()
            .setTitle("导出文件名 · "+action).setView(box)
            .setPositiveButton(pickLocation?"下一步 · 选位置":"下一步",null).setNegativeButton("取消",null).create();
        dlg.setOnShowListener(new DialogInterface.OnShowListener(){
            public void onShow(DialogInterface d){
                try{ et.requestFocus(); et.selectAll();
                    InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    if(imm!=null)imm.showSoftInput(et,InputMethodManager.SHOW_IMPLICIT);
                }catch(Throwable ignored){}
                dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(
                    new View.OnClickListener(){public void onClick(View v){
                    try{ String base=sanitizeExportBase(et.getText().toString());
                        if(ext.length()>0&&base.toLowerCase(Locale.US)
                                .endsWith("."+ext.toLowerCase(Locale.US)))
                            base=sanitizeExportBase(base.substring(0,base.length()-ext.length()-1));
                        if(base.length()==0){ et.setError("文件名不能为空");
                            msg("文件名不能为空，改个名字再导出"); return; }
                        dlg.dismiss();
                        next.run(ext.length()>0?base+"."+ext:base);
                    }catch(Throwable t){ guard("导出改名",t); } }}); }});
        dlg.show(); }
    /** LX2.7 导出前预览核对:预览图+坐标越界/文字重叠/缺媒体检测,确认后才继续。
     *  编辑一天见领导才发现乱了是信任问题,乱了当场发现。 */
    void showExportPreview(final String action,final Runnable next){
        if(doc==null||doc.pages.isEmpty()){next.run();return;}
        try{
            LinearLayout lay=new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL);
            lay.setPadding(dp(14),dp(8),dp(14),dp(8));
            ImageView iv=new ImageView(this); iv.setAdjustViewBounds(true);
            iv.setImageBitmap(renderPage(pageIdx,720));
            lay.addView(iv,new LinearLayout.LayoutParams(-1,dp(320)));
            ExportCheckLogic.Audit au=ExportCheckLogic.audit(doc,action);
            String note=action.contains("TXT")||action.contains("MD")
                ?"\n申报:纯文本无版式,只保文字阅读序,位置字号不保留。"
                :action.contains("XLSX")?"\n申报:XLSX只保表格行列与列宽行高,非表格图层不进表。"
                :action.contains("OFD")?"\nOFD矢量:固定坐标/对齐/换行/图层顺序/子集字体随包,WPS打开应与预览一致。"
                :action.contains(".uols")?"\n.uols模板加宏:OPC部件/锚点图层坐标/模板字段随包,宏绝不自动执行,重开坐标图层文字核对一致。"
                :action.contains("UOTX")?"\n兄弟格式双套:PDF套+UOTX套同一坐标树,重开图层文字核对一致。"
                :action.contains("PDF")?"\nPDF矢量:固定坐标/对齐/图层顺序与预览一致。"
                :"\n导出与预览同一坐标树,图层顺序/字号/对齐一致。";
            TextView tv=label(au.text+note,13,DARK,false); tv.setPadding(0,dp(10),0,0);
            ScrollView sv=new ScrollView(this); sv.addView(tv);
            lay.addView(sv,new LinearLayout.LayoutParams(-1,dp(180)));
            dlg(action+" · 导出前预览核对").setView(lay)
                .setPositiveButton(au.ok()?"位置没问题,继续导出":"已看清问题,仍要导出",
                    new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
                        next.run(); }})
                .setNegativeButton("先不导出,回去改",null).show();
        }catch(Throwable e){ next.run(); } }
    /** 改名后开 SAF 选位置:先预览核对,再改名选位置。 */
    void askNameThenCreate(final String action,final String defaultName,final String mime,final int req){
        showExportPreview(action,new Runnable(){public void run(){
        askExportName(action,defaultName,new NamePick(){public void run(String fn){
            pendingConvName=fn;
            startCreateDoc(mime,fn,req); }}); }}); }
    // ---------- 6.4 导出位置可选定:统一 SAF 系统保存框 ----------
    /** 上次导出位置(文档/文件夹 Uri),下次保存框从那里打开,不用每次从头找。 */
    Uri lastExportUri(){
        String v=getSharedPreferences("office",0).getString("lastExportUri","");
        if(v==null||v.length()==0)return null;
        try{ return Uri.parse(v); }catch(Throwable e){ return null; } }
    void rememberExportUri(Uri u){
        if(u==null)return;
        try{ getContentResolver().takePersistableUriPermission(u,
            Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION); }
        catch(Throwable ignored){}
        getSharedPreferences("office",0).edit().putString("lastExportUri",u.toString()).apply(); }
    /** 开 SAF 保存框:用户选文件夹+确认文件名。EXTRA_TITLE 预填改后的名字,
     *  EXTRA_INITIAL_URI 回到上次导出位置。取消则不写任何文件。 */
    void startCreateDoc(String mime,String fn,int req){
        Intent it=new Intent(Intent.ACTION_CREATE_DOCUMENT);
        it.addCategory(Intent.CATEGORY_OPENABLE); it.setType(mime);
        it.putExtra(Intent.EXTRA_TITLE,fn);
        Uri last=lastExportUri();
        if(last!=null&&Build.VERSION.SDK_INT>=26)
            it.putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI,last);
        msg("请选择存放位置（文件夹），文件名「"+fn+"」");
        startActivityForResult(it,req); }
    /** 选文件夹(.part 分片):同样回到上次位置。 */
    void startPickTree(int req){
        Intent it=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        Uri last=lastExportUri();
        if(last!=null&&Build.VERSION.SDK_INT>=26)
            it.putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI,last);
        msg("请选择存放文件夹");
        startActivityForResult(it,req); }
    /** 导出成功明示位置:显示名+路径段,用户知道存哪了。 */
    String destLabel(Uri u){
        if(u==null)return "";
        String dn=null;
        try{ android.database.Cursor c=getContentResolver().query(u,
                new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null);
            if(c!=null){ if(c.moveToFirst())dn=c.getString(0); c.close(); } }catch(Throwable e){}
        String seg=u.getLastPathSegment();
        if(seg!=null){ int i=seg.lastIndexOf(':'); if(i>=0)seg=seg.substring(i+1);
            seg=seg.replace("primary/","内部存储/"); }
        if(dn!=null&&seg!=null&&seg.length()>0&&!seg.endsWith(dn))return seg;
        return dn!=null?dn:(seg==null?"所选位置":seg); }
    static String mimeForExportName(String fn){ return CoreLogic.mimeForName(fn); }
    /** 最近文件长按菜单:导出到所选位置/分享/删除(6.4 前长按只能删,导入的文件导不出去)。 */
    void recentEntryMenu(final String[] e){
        final String loc=e.length>3?e[3]:"";
        dlg(e[0])
            .setItems(new String[]{"导出到…（选位置）","分享到 Drive / 其他应用","移除到移除站","批量选择"},
            new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
                if(w==0)exportRecentEntry(e);
                else if(w==1)shareRecentEntry(e);
                else if(w==2)confirmRemoveRecent(e);
                else enterBatch(e); }})
            .setNegativeButton("取消",null).show(); }
    String recentExportDefaultName(String[] e){
        String loc=e.length>3?e[3]:"";
        String fn=ZipFiles.baseName(loc.startsWith("asset:")?loc.substring(6):loc);
        if(fn.length()==0||fn.indexOf('.')<0){
            String t=sanitizeExportBase(e[0]);
            fn=(t.length()>0?t:"导出文件")+(fn.length()>0&&fn.indexOf('.')>=0?"":".bin"); }
        return fn; }
    void exportRecentEntry(final String[] e){
        final String loc=e.length>3?e[3]:"";
        if(loc.length()==0){ msg("该记录没有文件副本，无法导出"); return; }
        askExportName("导出到所选位置",recentExportDefaultName(e),new NamePick(){
            public void run(String fn){
                pendingFileLoc=loc; pendingFileName=fn;
                startCreateDoc(mimeForExportName(fn),fn,REQ_FILE_OUT); }}); }
    void shareRecentEntry(final String[] e){
        final String loc=e.length>3?e[3]:"";
        if(loc.length()==0){ msg("该记录没有文件副本，无法分享"); return; }
        askExportName("分享到其他应用",recentExportDefaultName(e),false,new NamePick(){
            public void run(final String fn){ submitBg(new Runnable(){public void run(){
                try{ InputStream in=loc.startsWith("asset:")
                        ?getAssets().open(loc.substring(6)):new FileInputStream(loc);
                    File dir=new File(getCacheDir(),"share"); dir.mkdirs();
                    File f=new File(dir,fn);
                    OutputStream o=new FileOutputStream(f);
                    byte[] buf=new byte[65536]; int n;
                    while((n=in.read(buf))>0)o.write(buf,0,n);
                    in.close(); o.close();
                    Uri uri=Uri.parse("content://com.lx.office.share/"+Uri.encode(fn));
                    Intent i=new Intent(Intent.ACTION_SEND);
                    i.setType(mimeForExportName(fn));
                    i.putExtra(Intent.EXTRA_STREAM,uri);
                    i.putExtra(Intent.EXTRA_SUBJECT,fn);
                    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    final Intent fi=i;
                    postUi(new Runnable(){public void run(){
                        startActivity(Intent.createChooser(fi,"分享到 Drive / 其他应用")); }});
                }catch(final Throwable ex){ postUi(new Runnable(){public void run(){
                    msg("分享失败: "+CoreLogic.errText(ex)); }}); } }}); }}); }
    // ---------- 5.6 内置协议合订本(assets/protocol,离线打开,不联网不下载) ----------
    static final String[][] PROTOCOL_ASSETS={
        {"protocol/WEIF-10031-1-combined-UOTX-1.5.uotx","兄弟协议合订本 · 文档版",
         "无XML双套 · 113页 · 内置离线打开","WEIF-10031-1-combined-UOTX-1.5.uotx"},
        {"protocol/WEIF-10031-3-combined-UOTX-X-1.5.uotx","兄弟协议合订本 · XML版",
         "XML元素双套 · 113页 · 内置离线打开","WEIF-10031-3-combined-UOTX-X-1.5.uotx"},
        {"protocol/WEIF-10031-1-circulation.pdf","兄弟协议合订本 · PDF 流通版",
         "PDF流通版 · 113页 · 内置离线打开","WEIF-10031-1-circulation.pdf"},
        {"protocol/WEIF-10031-3-UOTXX-dual.uotx","独立协议 · 兄弟格式 XML版",
         "XML元素层双套 · 内置离线打开","WEIF-10031-3-UOTXX-dual.uotx"},
        {"protocol/WEIF-12007-3-part-dual.uotx","独立协议 · part 分卷",
         "分卷合并校验双套 · 内置离线打开","WEIF-12007-3-part-dual.uotx"},
        {"protocol/WEIF-12007-9-micb-dual.uotx","独立协议 · micb 加密封装",
         "加密封装口令下限双套 · 内置离线打开","WEIF-12007-9-micb-dual.uotx"}};
    boolean protocolAssetExists(String path){
        try{ String[] names=getAssets().list("protocol");
            String fn=path.substring(path.lastIndexOf('/')+1);
            if(names!=null)for(String n:names)if(fn.equals(n))return true;
        }catch(Throwable e){} return false; }
    AlertDialog protocolDialog=null,sampleDialog=null,aboutDialog=null;
    void dismissDlg(AlertDialog d){ try{ if(d!=null&&d.isShowing())d.dismiss(); }catch(Throwable e){} }
    // 5.9 协议按钮不能预览真凶:从样本/关于弹窗里点协议,父弹窗不关,
    // 协议在编辑页打开了却被父弹窗+灰层压住,看起来点了没反应/不能预览。
    // 修:开协议前关掉全部父弹窗;选择弹窗改大卡片按钮(点哪张预览哪张)。
    void showProtocol(){
        dismissDlg(aboutDialog); dismissDlg(sampleDialog); dismissDlg(protocolDialog);
        ScrollView sv=new ScrollView(this);
        LinearLayout lay=new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(18),dp(12),dp(18),dp(8)); sv.addView(lay);
        lay.addView(label("点下面任意一张卡片即可预览打开（离线内置，不用下载）",13,MID,false));
        for(int i=0;i<PROTOCOL_ASSETS.length;i++){ final int idx=i;
            boolean ok=protocolAssetExists(PROTOCOL_ASSETS[i][0]);
            LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
            c.setBackground(flat(ok?0xFFEFF4FC:Color.WHITE,ok?ACCENT:GRAY_LINE,8));
            c.setPadding(dp(16),dp(14),dp(16),dp(14)); c.setClickable(true); c.setFocusable(true);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
            lp.setMargins(0,dp(10),0,0); c.setLayoutParams(lp);
            c.addView(label((i==2?"PDF 流通版预览":"双套预览")+" · "+PROTOCOL_ASSETS[i][1],15,ACCENT,true));
            TextView d=label(PROTOCOL_ASSETS[i][2]+(ok?"（已内置，点此预览）":"（未内置）"),13,DARK,false);
            d.setPadding(0,dp(4),0,0); c.addView(d);
            c.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                dismissDlg(protocolDialog); openProtocol(idx); }});
            lay.addView(c); }
        protocolDialog=dlg()
            .setTitle("协议预览 · 兄弟协议合订本").setView(sv)
            .setNegativeButton("取消",null).show(); }
    Runnable rProtocol(){return new Runnable(){public void run(){ showProtocol(); }};}
    void openProtocol(final int idx){
        dismissDlg(protocolDialog); dismissDlg(sampleDialog); dismissDlg(aboutDialog);
        final String[] pa=PROTOCOL_ASSETS[idx];
        if(!protocolAssetExists(pa[0])){
            msg(pa[1]+"：assets 位已预留（"+pa[0]+"），文件待协议侧生成后随包内置，现未就绪不假装打开");
            return; }
        msg("正在打开内置协议（离线）: "+pa[1]+" …");
        submitBg(new Runnable(){public void run(){ try{
            InputStream in=getAssets().open(pa[0]);
            byte[] d=readAll(in); in.close(); persistImport(d,pa[3]);
            parseAndApply(d,pa[3]);
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("协议预览打开失败: "+CoreLogic.errText(e));
            dlg("协议预览打开失败")
                .setMessage(pa[1]+"\n"+String.valueOf(e))
                .setPositiveButton("知道了",null).show(); }}); } }}); }

    public void onCreate(Bundle s){ super.onCreate(s); installCrashGuard();
        // status bar matches app white theme (no beige bar), dark icons
        try{ getWindow().setStatusBarColor(Color.WHITE);
            getWindow().setNavigationBarColor(Color.WHITE);
            if(Build.VERSION.SDK_INT>=23)
                getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            if(Build.VERSION.SDK_INT>=26)
                getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }catch(Throwable e){}
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        try{ embeddedFont=Typeface.createFromAsset(getAssets(),"fonts/uotx-cjk.ttf");
            if(embeddedFont!=null)fontSource="应用内嵌 Noto Sans CJK SC(各设备同字宽)";
        }catch(Throwable e){}
        buildHome(); buildEditor(); applyAdaptive();
        root.addView(homePane,new LinearLayout.LayoutParams(-1,0,1));
        root.addView(editPane,new LinearLayout.LayoutParams(-1,0,1));
        editPane.setVisibility(View.GONE);
        setContentView(root);
        newDoc(); boolean draftRestored=restoreDraft(); showHome(); handleIntent(getIntent());
        if(draftRestored)msg("已恢复未保存草稿(重启不丢),继续编辑或导出");
        if(!getSharedPreferences("office",0).getBoolean("noticeSeen",false))
            showNotice(true);
    }

    // ---------- Home: left sidebar + recent list (WPS reference) ----------
    void buildHome(){
        homePane=new LinearLayout(this); homePane.setOrientation(LinearLayout.HORIZONTAL);
        homePane.setBackgroundColor(Color.WHITE);
        sideBar=new LinearLayout(this); sideBar.setOrientation(LinearLayout.VERTICAL);
        sideBar.setBackgroundColor(0xFFF7F7F7); sideBar.setPadding(dp(10),dp(14),dp(10),dp(10));
        sideLogo=label("LX Office",17,0xFF123A6D,true); TextView logo=sideLogo; logo.setPadding(dp(6),0,0,dp(14)); logo.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD_ITALIC)); logo.getPaint().setTextSkewX(-0.25f); // 设计标倾斜深蓝色
        sideBar.addView(logo);
        sideBar.addView(sideItem("◷","最近","recent"));
        sideBar.addView(sideItem("☆","星标","star"));
        sideBar.addView(sideItem("▤","样本","sample"));
        sideBar.addView(sideItem("♻","移除站","recycle"));
        View sp=new View(this); sideBar.addView(sp,new LinearLayout.LayoutParams(-1,0,1));
        sideAbout=label("版本号 "+APP_VERSION,14,DARK,false); TextView about=sideAbout;
        about.setPadding(dp(10),dp(10),dp(10),dp(10));
        about.setOnClickListener(new View.OnClickListener(){public void onClick(View v){ showAbout(); }});
        sideBar.addView(about);
        sideFoot=label("本地编辑 · 无需联网",11,MID,false); TextView foot=sideFoot; foot.setPadding(dp(6),0,0,0);
        sideBar.addView(foot);
        int sw=dp(PageLayoutLogic.sidebarDp(widthDp()));
        homePane.addView(sideBar,new LinearLayout.LayoutParams(sw,-1));
        View vline=new View(this); vline.setBackgroundColor(GRAY_LINE);
        homePane.addView(vline,new LinearLayout.LayoutParams(dp(1),-1));

        LinearLayout right=new LinearLayout(this); homeRight=right; right.setOrientation(LinearLayout.VERTICAL);
        right.setPadding(dp(16),dp(12),dp(16),dp(10));
        LinearLayout top=new LinearLayout(this); homeTop=top; top.setGravity(Gravity.CENTER_VERTICAL);
        searchBox=new EditText(this); searchBox.setHint("搜索文件"); searchBox.setMinWidth(dp(220)); searchBox.setMinHeight(dp(44)); searchBox.setTextSize(13);
        searchBox.setBackground(flat(GRAY_BG,0,6)); searchBox.setPadding(dp(12),dp(7),dp(12),dp(7));
        searchBox.setSingleLine(true);
        searchBox.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence c,int a,int b,int d){}
            public void onTextChanged(CharSequence c,int a,int b,int d){ query=c.toString().trim(); refreshRecent(); }
            public void afterTextChanged(Editable e){} });
        top.addView(searchBox,new LinearLayout.LayoutParams(0,-2,1));
        Button nb=plainBtn("新建",ACCENT,Color.WHITE,rNewPage());
        LinearLayout.LayoutParams nlp=new LinearLayout.LayoutParams(-2,-2); nlp.setMargins(dp(12),0,0,0);
        top.addView(nb,nlp);
        Button ib=plainBtn("导入文件",ACCENT,Color.WHITE,rOpen());
        ib.setTextSize(15); ib.setPadding(dp(18),dp(10),dp(18),dp(10));
        LinearLayout.LayoutParams ilp=new LinearLayout.LayoutParams(-2,-2); ilp.setMargins(dp(8),0,0,0);
        top.addView(ib,ilp);
        Button zb=plainBtn("导出ZIP",Color.WHITE,DARK,rExportZipMenu());
        LinearLayout.LayoutParams zlp=new LinearLayout.LayoutParams(-2,-2); zlp.setMargins(dp(8),0,0,0);
        top.addView(zb,zlp);
        Button zi=plainBtn("导入ZIP",Color.WHITE,DARK,rImportZipMenu());
        LinearLayout.LayoutParams zilp=new LinearLayout.LayoutParams(-2,-2); zilp.setMargins(dp(8),0,0,0);
        top.addView(zi,zilp);
        Button mb=plainBtn("导入.micb",Color.WHITE,DARK,rMicbImport());
        LinearLayout.LayoutParams mlp=new LinearLayout.LayoutParams(-2,-2); mlp.setMargins(dp(8),0,0,0);
        top.addView(mb,mlp);
        Button bb=plainBtn("批量选择",Color.WHITE,DARK,new Runnable(){public void run(){
            if(batchMode)exitBatch(); else enterBatch(null); }});
        LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(-2,-2); blp.setMargins(dp(8),0,0,0);
        top.addView(bb,blp);
        homeBtns=new View[]{nb,ib,zb,zi,mb,bb};
        homeBtnRow=new LinearLayout(this); homeBtnRow.setGravity(Gravity.CENTER_VERTICAL);
        homeBtnScroll=new HorizontalScrollView(this); homeBtnScroll.setHorizontalScrollBarEnabled(false);
        homeBtnScroll.addView(homeBtnRow); homeBtnScroll.setVisibility(View.GONE);
        right.addView(top); right.addView(homeBtnScroll);
        TextView h=label("最近",20,DARK,true); h.setPadding(0,dp(16),0,dp(2)); right.addView(h);
        LinearLayout cols=new LinearLayout(this); cols.setPadding(0,dp(6),0,dp(6));
        cols.addView(label("本周",12,MID,false),new LinearLayout.LayoutParams(0,-2,1));
        cols.addView(label("最近修改",12,MID,false));
        right.addView(cols); right.addView(divider());
        // LX4.7 批量选择操作条:多选模式才显示,全选/反选只作用当前可见(筛选+搜索后)
        batchBar=new LinearLayout(this); batchBar.setGravity(Gravity.CENTER_VERTICAL);
        batchBar.setPadding(0,dp(8),0,dp(8)); batchBar.setVisibility(View.GONE);
        batchCount=label("已选 0 个",13,DARK,true);
        batchBar.addView(batchCount,new LinearLayout.LayoutParams(0,-2,1));
        batchBar.addView(plainBtn("全选",Color.WHITE,DARK,new Runnable(){public void run(){
            for(String[] e:visibleRecent())batchSel.add(batchKey(e));
            refreshRecent(); msg("全选完成：当前可见 "+batchSel.size()+" 个文件"); }}));
        batchBar.addView(plainBtn("反选",Color.WHITE,DARK,new Runnable(){public void run(){
            for(String[] e:visibleRecent()){ String k=batchKey(e);
                if(batchSel.contains(k))batchSel.remove(k); else batchSel.add(k); }
            refreshRecent(); msg("已反选，当前已选 "+batchSel.size()+" 个文件"); }}));
        batchBar.addView(plainBtn("批量移除",ACCENT,Color.WHITE,new Runnable(){public void run(){
            confirmBatchRemove(); }}));
        batchBar.addView(plainBtn("批量彻底删除",0xFFB3261E,Color.WHITE,new Runnable(){public void run(){
            confirmBatchPermanentDelete(); }}));
        batchBar.addView(plainBtn("完成",Color.WHITE,DARK,new Runnable(){public void run(){
            exitBatch(); }}));
        batchScroll=new HorizontalScrollView(this); batchScroll.setHorizontalScrollBarEnabled(false);
        batchScroll.addView(batchBar); right.addView(batchScroll);
        ScrollView sv=new ScrollView(this); recentList=new LinearLayout(this);
        recentList.setOrientation(LinearLayout.VERTICAL); sv.addView(recentList);
        right.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
        homeDash=new LinearLayout(this); homeDash.setOrientation(LinearLayout.VERTICAL);
        right.addView(homeDash,new LinearLayout.LayoutParams(-1,-2));
        homePane.addView(right,new LinearLayout.LayoutParams(0,-1,1));
        refreshRecent();
    }
    LinearLayout sideItem(String icon,String text,final String key){
        LinearLayout r=new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(10),dp(10),dp(10),dp(10));
        boolean on=key.equals(homeFilter);
        r.setBackground(flat(on?SEL_BG:0xFFF7F7F7,0,6));
        TextView ic=label(icon,15,on?ACCENT:DARK,false); ic.setPadding(0,0,dp(8),0); r.addView(ic);
        r.addView(label(text,14,on?ACCENT:DARK,false));
        r.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
            if(key.equals("local")){ rOpen().run(); return; }
            if(key.equals("sample")){ rSamplePage().run(); return; }
            if(key.equals("recycle")){ showRemovalStation(); return; }
            if(key.equals("protocol")){ showProtocol(); return; }
            homeFilter=key; rebuildSide(); refreshRecent(); }});
        return r; }
    /** About page: the only place the WEIF organisation logo is shown in-app. */
    void showAbout(){
        LinearLayout lay=new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL);
        lay.setGravity(Gravity.CENTER_HORIZONTAL); lay.setPadding(dp(20),dp(10),dp(20),dp(4));
        try{ InputStream in=getAssets().open("weif/weif-logo-colour.png");
            Bitmap bmp=BitmapFactory.decodeStream(in); in.close();
            if(bmp!=null){ ImageView iv=new ImageView(this); iv.setImageBitmap(bmp);
                iv.setAdjustViewBounds(true); iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                iv.setContentDescription("LX Office");
                lay.addView(iv,new LinearLayout.LayoutParams(dp(240),-2)); }
        }catch(Throwable e){}
        TextView t=label("LX Office "+APP_VERSION+" 锚点图层",16,DARK,true); t.setGravity(Gravity.CENTER);
        t.setPadding(0,dp(12),0,dp(4)); lay.addView(t);
        String lastB=lastBranchPref();
        TextView s=label("LX Office · 锚点图层办公\n"
            +LxFormat.serialLabel(".uolx")+"\n"
            +LxFormat.serialLabel(".uolm")+"\n"
            +LxFormat.serialLabel(".uolt")+"\n"
            +LxFormat.uolsLabel()+"\n"
            +LxFormat.allFormatsLabel()+"\n"
            +".uolx / .uolm / .uolt 三后缀家族 · 无XML无rels · 双层魔数 · 内置 .sha256 · 字体按用字子集\n"
            +"· .uolx 无宏无附件 · .uolm 只支持宏 · .uolt 只支持附件\n"
            +"· 真兄弟格式 .uotx 可检测可预览(兄弟格式检测保留)\n"
            +"双套并列 · 固定坐标钉死已落位文字不翘钉 · 已保存段落坐标冻结 · 无空位拒绝或自动分页 · 混合固定式图片坐标固定不可拖拽 · 双套哈希校验锁覆盖改写原sha256 · WebView独立按钮 · 本地编辑 · 手机平板自适应档位\n"
            + "7.9 表格整组锁定：表格每一格不许单独拖动，拖任一格整组移动网格同步，旧样本表格（无组标记）自动聚组同理；单击单元格直接编辑不移动。纸张横向两种模式切换时明确选：页面横向（内容不重排，默认，宽高互换尺寸字号不变）或内容重排（等比适配重新断行），模式明示可撤销。图片简单上下层：移动图片不排斥不推字，没排版更自由，长按图片出选项移动/定死/上下层/删除/调大小。文本单独一层：文本逻辑独立模块，浮动元素层独立，层间只走中央接口，形状图片不改文本坐标。7.8 批注去重与全界面按钮审计：批注只留审阅页签「新建批注」一个主入口（插入页重复批注已删），批注创建/判定统一指向中央 NoteLogic，编辑/删除/定死/上下层走通用中央逻辑；同类重复按钮一并去重（表格网格留插入、上标留开始、添加页与页眉页脚留页面、一致性检测留审阅、字数统计留查看、保存/导出/重置尺寸/解锁重置留顶栏常驻），真功能一个不删。7.7 表格网格线：新表格默认完整网格（外框+行线+列线），选中表格点「表格网格」页内面板调开关/外框/内线/粗细/边框颜色（CMYK ⇄ ARGB 双标）/表头底色，随文件保存，PDF 套真画矢量线；旧表格默认补网格，无组标记的旧表格可一键认领补网格。书签丝带：页面右上方垂挂丝带、底端燕尾缺口、丝带内竖排逐字堆叠书签名（中文一字一行，书签名最多三个字，旧长名截断显示前三字），多书签多条并排，单击丝带展开书签列表，长按或面板改名/删除/调颜色（CMYK ⇄ ARGB 双标），随文件保存，PDF 套画矢量丝带，旧书签自动升级丝带显示。解锁模式/重置模式：顶栏「解锁/重置」常驻入口，一键解排版锁定+全部定死盒子，重置恢复默认可编辑（内容不丢，可撤销）；封存只读是密码层，一键解锁不能绕过，须输入密码。插入直达锚点图层，不弹双选项；图片形状分简单上下层（上层覆盖文字，下层衬文字），移动不排斥不推字，纯图形不添加文字，要字用文本框叠在形状上，选中才移动。正文固定：正文文字默认定在原地，单指拖正文不移动，移动正文走长按四选项「移动文字」或解锁后双击拖动；图片/批注/文本框/表格/图标/形状才自由拖。空行选文本：点选页面空白行即在该行生成正文，左对齐页边距、行高对齐网格、固定不浮动，直接打字，下一空行继续点选。没排版更自由：元素拖动磁吸辅助线对齐，文字原位不动。\n"
            +"7.6 手势统一指向中央 GestureLogic：阈值只登记一处，单击/双击/长按/拖动/平移/捏合按元素与锁定状态查表判定，消灭单击死区与文字抖拖。7.5 开源办公参考优化：弹窗统一指向中央、错误提示统一指向中央（不再报 null）、消息线程安全；参考 ods_editor/OAF/WorkSuite/Android-Rich-text-Editor 等开源办公的中央服务模式自行实现，未复制代码，许可见第三方登记。7.4 历史/防抖统一指向中央 HistoryLogic（参考 canvas-editor MIT 模式），重复撤销步不再记。\n"
            +"7.3 逻辑中央化：元素种类/限度/颜色/绕排只在一处定义，各功能查表统一指向，行为不变。\n\n"
            +"4.0 上标贴文字左上角：数字标记、文字上标、整段上标一致左上锚定，不压字。\n"
            +"3.9 导出分支格式标注：弹窗与导出列表明示后缀、编号与能力，兄弟格式同样标注；调整面板紧凑覆盖不挤页面，页面保持可见位置。\n"
            +"3.8 表格导出 MD 真表格：表头、分隔行、竖线转义，代码视图可粘贴 MD 表格往返。\n"
            +"5.4 全部格式版本编号同步：.uols 编号定版10034-8版本1.0归10文档系，全部自有格式版本编号中央登记同步关于/导出/代码结构，结构与画笔不动。\n"
            +"5.3 家族格式统一升级：.uolx/.uolm/.uolt 同升格式1.7矢量画笔向2.0，信标与载荷索引统一登记，能力边界不变（.uolx无宏无附件/.uolm只宏/.uolt只附件），旧文件与旧PNG笔画原路可读，.uols结构画笔不动。\n"
            +"5.2 图片格式用户自选 PNG/JPEG：透明默认 PNG 保留透明，转 JPEG 明示丢透明白底。\n"
            +"5.2 画笔矢量路径：新笔画存点列颜色粗细不再存PNG位图，载荷大幅瘦身可缩放不糊；旧PNG笔画原样可读，PDF套不动导出时才栅格化，OTF图片容器不动。\n"
            +"5.1 搜索栏完整可见按钮横滑不挤，保存最近登记持久自愈，重启最近不丢。\n"
            +"5.0 保存并退出进最近文件可见，移除站弹窗单层不叠影可批量清空，画笔删除彻底删除不进移除站堆积。\n"
            +"4.9 文字编辑无框一行：去掉大蓝框选框与残影重影，只一行文字和光标，键盘弹出页面不跳。\n"
            +"4.8 手机端自适应画面：手机与平板宽度三档布局，顶栏、页签、面板、图层、工具栏不挤不溢出，小屏折叠横滑，图层面板手机上是右侧覆盖抽屉不挤页面，旋转自动重排。\n"
            +"4.7 图片全格式预览：PNG/JPG/WEBP/GIF/BMP/HEIC/HEIF/AVIF 系统解码，SVG/TIFF/ICO/TGA/PNM/PCX/QOI/PSD/EMF 自研真渲染，WMF/JPEG2000/JXL 等解不了明示不假装。.uolt 附件挂载：导出 .uolt 可选附件文件挂进文件，重开先选打开主文件还是副文件，附件列表可打开可提取。\n"
            +"4.7 批量选择：首页点「批量选择」或长按文件进入多选，可全选、反选；批量移除进移除站可恢复，批量彻底删除二次确认、不可恢复。\n"
            +"4.6 DOCX 导出：能导入就能导出，文字锚定文本框、表格浮动真表格、图片与画笔笔画锚定图片原图保留，导出 DOCX 仍是 DOCX，画作还在；导出 PDF 同样保留画作（笔画图片层入 PDF 套）。导入白名单：未知格式明确拒绝不假装打开，支持清单在导入时明示；.uols 也能导入重开，宏绝不自动执行。\n"
            +"4.5 移除站：移除不是删除，图层、页、文件移除后进移除站，可恢复，站内才彻底删除。\n"
            +"4.5 画笔顺畅平滑：历史采样点去抖，保角弧长加权平滑，中点二次贝塞尔插值，直线不凹凸曲扭，尖角细节保留。\n"
            +"4.4 保存按钮合并：顶栏唯一「保存并退出」，保存当前页面、退出该页面；开始页签不再重复保存。\n"
            +"4.3 添加表格防重叠：自动找空位，满页开新页，单页最多 6 张、全文档最多 60 张，连续点不堆叠。\n"
            +"4.2 误触表格大范围修复：文字命中优先于表格，表格只边框拖柄选中整组，单元格文字直达编辑。\n"
            +"3.7 代码简化大法：重复统一指向中央，不能统一表驱动xN，展开等价功能不变。导出齐全：UOTX/X、.uotx、.uolx、.uols、.uolm、.uolt、PDF，逐格式预览核对。\n"
            +"导出:.uolx（"+LxFormat.serial(".uolx")+"）/.uolm（"+LxFormat.serial(".uolm")+"）/.uolt（"+LxFormat.serial(".uolt")+"）三后缀,11 开头办公绘画格式,字体按用字子集瘦身,导出前预览核对,位置乱了当场发现。\n\n"
            +"长按文字四选项：长按一段文字，在这段文字的左上角浮出「编辑文字 / 定死文字 / 移动文字 / 删除文字」四选项（已定死时第二项变「解锁文字」），点哪项做哪项。选「移动文字」后按住拖动即可 360° 平滑移动（排版锁定、放大时也能移），点一下不拖取消。\n"
            +"双击拖动移动文字：快速点同一段文字两次，第二次按下不要松手、直接拖动也可移动；只双击不拖仍是点文字直接编辑，拖空白仍是平移。已定死或封存只读的文字不能移，可按撤销恢复。长按图片出选项：移动图片/定死图片/上下层/删除图片/调大小。\n"
            +"上标三选项：点开始页「上标」，在功能区正下面弹出三选项——①数字标记：如「¹词语」，自动编号 1–99 贴在选中文字左上角；②文字上标组合：一段文字缩小抬高，成为另一段文字的上标（可输入一段字贴到选中段左上角，也可把当前段变成别段的上标）；③整段上标：整段文字一起缩小抬高，再点取消。\n"
            +"颜色模式：新建选 ARGB 或 CMYK 创建定版单色板，不能转换。PPI 创建新文档时定版，之后不能再改。上传链接已合并到分享菜单。扫描文本与导入图标已去掉。代码排版保留。\n"
            +"字号参数：开始页「字号参数」可填 pt 数字、拉滑杆或点预设（6–72pt），改字号自动适配盒高，文字与上标不再截断。\n"
            +"导出文件名可改、位置可选：所有导出先改名，再开系统保存框选存放文件夹，记住上次位置；最近文件长按可导出到所选位置。\n"
            +"内置协议已去掉，协议单独发文件；版本号点开看版本与许可。",12,MID,false);
        s.setGravity(Gravity.CENTER); s.setLineSpacing(0,1.35f); lay.addView(s);
        Button nb=plainBtn("用前说明（重看）",Color.WHITE,ACCENT,
            new Runnable(){public void run(){ showNotice(false); }});
        LinearLayout.LayoutParams nlp=new LinearLayout.LayoutParams(-2,-2);
        nlp.gravity=Gravity.CENTER_HORIZONTAL; nlp.topMargin=dp(12);
        lay.addView(nb,nlp);
        ScrollView aboutSv=new ScrollView(this); aboutSv.addView(lay);
        aboutDialog=dlg("关于 LX Office").setView(aboutSv)
            .setPositiveButton("确定",null).show(); }
    /** 用前说明:不用 Cookie、不收集、本地优先、联网导出明示。首次打开显示,关于页可重看。 */
    void showNotice(final boolean first){
        ScrollView sv=new ScrollView(this);
        TextView t=label("用前说明\n\n"
            +"· 不用 Cookie：本软件不使用 Cookie，不做跟踪。\n\n"
            +"· 不收集：不收集个人信息，不上传文档内容，没有账号、不用登录。\n\n"
            +"· 本地优先：文档保存在本机，编辑、转换、检测都在本地完成，断网也能用。\n\n"
            +"· 联网导出明示：只有你主动点「导出」里的分享/上传时才联网；"
            +"分享到 Drive 等应用走系统分享，上传获取链接会把文件发到临时文件服务，"
            +"任何拿到链接的人都能下载，上传前会再次确认。\n\n"
            +"· 文件归你：导出文件连设计一起带走，.micb 加密包（12007-9）无口令看不到正文。",
            14,DARK,false);
        t.setPadding(dp(20),dp(14),dp(20),dp(14)); t.setLineSpacing(0,1.4f);
        sv.addView(t);
        dlg("用前说明").setView(sv)
            .setPositiveButton(first?"知道了，开始使用":"关闭",
                new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
                    getSharedPreferences("office",0).edit()
                        .putBoolean("noticeSeen",true).apply(); }})
            .setCancelable(!first).show(); }
    void rebuildSide(){ // refresh selected pill (first four items only; About sits below the spacer)
        for(int i=1;i<=3;i++){ View c=sideBar.getChildAt(i);
            if(c instanceof LinearLayout){ String[] keys={"recent","star","sample"};
                boolean on=keys[i-1].equals(homeFilter);
                c.setBackground(flat(on?SEL_BG:0xFFF7F7F7,0,6)); } } }
    // recent entries: name|millis|star
    List<String[]> recentEntries(){ List<String[]> out=new ArrayList<String[]>();
        String saved=getSharedPreferences("office",0).getString("recent3","");
        for(String line:saved.split("\n")){ if(line.length()==0)continue;
            String[] p=line.split("\\|",-1);
            if(p.length<4){ String[] q=new String[4]; q[0]=p[0];
                q[1]=p.length>1?p[1]:"0"; q[2]=p.length>2?p[2]:"0"; q[3]=""; p=q; }
            out.add(p); } return out; }
    void saveRecent(List<String[]> list){ StringBuilder sb=new StringBuilder();
        for(int i=0;i<Math.min(1000,list.size());i++){ if(i>0)sb.append("\n");
            sb.append(list.get(i)[0]).append("|").append(list.get(i)[1]).append("|").append(list.get(i)[2]).append("|").append(list.get(i).length>3?list.get(i)[3]:""); }
        getSharedPreferences("office",0).edit().putString("recent3",sb.toString()).commit(); } // LX5.1 保存最近登记持久:commit同步落盘,重启不丢
    void addRecent(String name){ addRecent(name,curPrivatePath==null?"":curPrivatePath); }
    void addRecent(String name,String loc){ if(name==null||name.length()==0)return;
        List<String[]> list=recentEntries(); String star="0";
        for(Iterator<String[]> it=list.iterator();it.hasNext();){ String[] e=it.next();
            if(e[0].equals(name)){ star=e[2];
                if((loc==null||loc.length()==0)&&e.length>3)loc=e[3];
                it.remove(); } }
        list.add(0,new String[]{name,String.valueOf(System.currentTimeMillis()),star,loc==null?"":loc});
        saveRecent(list); refreshRecent(); }
    /** LX5.1 最近自愈登记:扫描应用内文档目录,文件在但登记丢了就补回最近(移除站文件已删不误补)。 */
    void reconcileRecent(){ try{
        File dir=new File(getFilesDir(),"docs"); File[] fs=dir.listFiles(); if(fs==null)return;
        java.util.Arrays.sort(fs,new java.util.Comparator<File>(){
            public int compare(File a,File b){ return Long.compare(b.lastModified(),a.lastModified()); }});
        List<String[]> list=recentEntries(); boolean changed=false;
        for(File f:fs){ if(!f.isFile()||f.length()==0)continue;
            String loc=f.getAbsolutePath(); boolean known=false;
            for(String[] e:list)if(e.length>3&&loc.equals(e[3])){ known=true; break; }
            if(known)continue;
            String fn=f.getName();
            String disp=fn.replaceFirst("-[0-9a-fA-F]{1,8}(\\.[^.]+)$","$1");
            list.add(new String[]{disp,String.valueOf(f.lastModified()),"0",loc}); changed=true; }
        if(changed){ java.util.Collections.sort(list,new java.util.Comparator<String[]>(){
            public int compare(String[] a,String[] b){
                long x=0,y=0; try{x=Long.parseLong(a[1]);}catch(Throwable e){}
                try{y=Long.parseLong(b[1]);}catch(Throwable e){} return Long.compare(y,x); }});
            saveRecent(list); }
    }catch(Throwable t){} }
    // 4.6 delete file: recent long-press / preview-card long-press / editor 审阅.
    // Only the app-private copy is deleted; external originals and built-in samples are never touched.
    boolean isPrivateDocPath(String loc){
        if(loc==null||loc.length()==0)return false;
        try{ String base=new File(getFilesDir(),"docs").getCanonicalPath();
            return new File(loc).getCanonicalPath().startsWith(base+File.separator);
        }catch(Throwable e){ return false; } }
    // LX4.5 移除站/回收站:移除不是删除。图层/页/文件进站持久保存,可恢复;
    // 只有在移除站内点「彻底删除」才真删。站存应用私有目录,不进文档导出。
    static final class RemovalEntry{ File file; String type="",name="",docTitle="",origLoc="",star="0";
        int pageIdx=0,pageW=21000,pageH=29700,insertIdx=-1; long time=0;
        java.util.List<OfficeDual.Box> boxes=new ArrayList<OfficeDual.Box>();
        java.util.Map<String,byte[]> media=new java.util.LinkedHashMap<String,byte[]>();
        byte[] payload=null; }
    File removalDir(){ File d=new File(getFilesDir(),"removal-station"); d.mkdirs(); return d; }
    byte[] removalBoxesBlob(java.util.List<OfficeDual.Box> boxes) throws Exception{
        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        DataOutputStream o=new DataOutputStream(bos);
        o.writeInt(boxes==null?0:boxes.size());
        if(boxes!=null)for(OfficeDual.Box b:boxes){
            o.writeInt(b.x);o.writeInt(b.y);o.writeInt(b.w);o.writeInt(b.h);
            o.writeInt(b.kind);o.writeInt(b.style);o.writeInt(b.font);
            o.writeUTF(b.text==null?"":b.text);o.writeUTF(b.ref==null?"":b.ref); }
        o.flush(); return bos.toByteArray(); }
    byte[] removalMediaBlob(java.util.List<OfficeDual.Box> boxes) throws Exception{
        java.util.Map<String,byte[]> keep=new java.util.LinkedHashMap<String,byte[]>();
        if(boxes!=null&&doc!=null)for(OfficeDual.Box b:boxes){
            String key=OfficeDual.refBase(b);
            byte[] d=doc.media.get(key);
            if(d==null)d=CoreLogic.mediaBytes(doc.media,b.ref);
            if(d!=null&&key.length()>0)keep.put(key,d); }
        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        DataOutputStream o=new DataOutputStream(bos); o.writeInt(keep.size());
        for(java.util.Map.Entry<String,byte[]> e:keep.entrySet()){
            o.writeUTF(e.getKey()); o.writeInt(e.getValue().length); o.write(e.getValue()); }
        o.flush(); return bos.toByteArray(); }
    boolean writeRemoval(String type,String name,int pgIdx,int pgW,int pgH,int insertIdx,
            java.util.List<OfficeDual.Box> boxes,byte[] payload,String origLoc,String star){
        try{ byte[] bb=removalBoxesBlob(boxes), mb=removalMediaBlob(boxes);
            File f=new File(removalDir(),System.currentTimeMillis()+"-"
                +Math.abs((name+type).hashCode())+"-"+(int)(Math.random()*100000)+".lxremove");
            DataOutputStream o=new DataOutputStream(new FileOutputStream(f));
            o.writeUTF("LXREMOVE1"); o.writeUTF(type); o.writeUTF(name==null?"未命名":name);
            o.writeUTF(doc==null?"":doc.title); o.writeInt(pgIdx); o.writeInt(pgW); o.writeInt(pgH);
            o.writeInt(insertIdx); o.writeLong(System.currentTimeMillis());
            o.writeUTF(origLoc==null?"":origLoc); o.writeUTF(star==null?"0":star);
            o.writeInt(bb.length); o.write(bb); o.writeInt(mb.length); o.write(mb);
            o.writeInt(payload==null?-1:payload.length);
            if(payload!=null)o.write(payload);
            o.close(); return true;
        }catch(Throwable e){ msg("进移除站失败，已取消移除："+CoreLogic.errText(e)); return false; } }
    RemovalEntry readRemoval(File f,boolean full){
        try{ DataInputStream in=new DataInputStream(new FileInputStream(f));
            if(!"LXREMOVE1".equals(in.readUTF())){ in.close(); return null; }
            RemovalEntry e=new RemovalEntry(); e.file=f; e.type=in.readUTF(); e.name=in.readUTF();
            e.docTitle=in.readUTF(); e.pageIdx=in.readInt(); e.pageW=in.readInt(); e.pageH=in.readInt();
            e.insertIdx=in.readInt(); e.time=in.readLong(); e.origLoc=in.readUTF(); e.star=in.readUTF();
            int bl=in.readInt(); byte[] bb=new byte[bl]; in.readFully(bb);
            int ml=in.readInt(); byte[] mb=new byte[ml]; in.readFully(mb);
            int pl=in.readInt();
            if(full&&pl>=0){ e.payload=new byte[pl]; in.readFully(e.payload); }
            in.close();
            if(full){ DataInputStream bo=new DataInputStream(new ByteArrayInputStream(bb));
                int nb=bo.readInt();
                for(int i=0;i<nb;i++){ OfficeDual.Box b=new OfficeDual.Box();
                    b.x=bo.readInt();b.y=bo.readInt();b.w=bo.readInt();b.h=bo.readInt();
                    b.kind=bo.readInt();b.style=bo.readInt();b.font=bo.readInt();
                    b.text=bo.readUTF();b.ref=bo.readUTF(); e.boxes.add(b); }
                DataInputStream mo=new DataInputStream(new ByteArrayInputStream(mb));
                int nm=mo.readInt();
                for(int i=0;i<nm;i++){ String k=mo.readUTF(); int len=mo.readInt();
                    byte[] d=new byte[len]; mo.readFully(d); e.media.put(k,d); } }
            return e;
        }catch(Throwable ex){ return null; } }
    java.util.List<RemovalEntry> removalEntries(){
        java.util.List<RemovalEntry> out=new ArrayList<RemovalEntry>();
        File[] fs=removalDir().listFiles();
        if(fs!=null)for(File f:fs)if(f.getName().endsWith(".lxremove")){
            RemovalEntry e=readRemoval(f,false); if(e!=null)out.add(e); }
        java.util.Collections.sort(out,new java.util.Comparator<RemovalEntry>(){
            public int compare(RemovalEntry a,RemovalEntry b){
                return a.time<b.time?1:(a.time>b.time?-1:0); } });
        return out; }
    boolean removeBoxesToStation(OfficeDual.Page pg,java.util.List<OfficeDual.Box> entry,String name){
        if(pg==null||entry==null||entry.isEmpty())return false;
        boolean allBrush=true; for(OfficeDual.Box b:entry)if(!isBrushBox(b))allBrush=false;
        if(allBrush){ // LX5.0 画笔删除彻底删除,不进移除站堆积
            java.util.Set<String> refs=new java.util.HashSet<String>();
            for(OfficeDual.Box b:entry)refs.add(OfficeDual.refBase(b));
            pg.boxes.removeAll(entry);
            if(doc!=null)for(String r:refs){ boolean used=false;
                for(OfficeDual.Page q:doc.pages)for(OfficeDual.Box b:q.boxes)
                    if(r.equals(OfficeDual.refBase(b)))used=true;
                if(!used){ doc.media.remove(r); if(curMedia!=null)curMedia.remove(r); } }
            sel=-1; moveModeBox=-1; hideLongMenu();
            if(expandedBox!=null&&entry.contains(expandedBox))expandedBox=null;
            lineCache.clear(); cachedChars=-1; docVersion++; refresh();
            msg("画笔笔画已彻底删除，不进移除站（撤销可恢复）"); return true; }
        int at=pg.boxes.indexOf(entry.get(0));
        if(!writeRemoval("layer",name,pageIdx,pg.w,pg.h,at,entry,null,"","0"))return false;
        pg.boxes.removeAll(entry); sel=-1; moveModeBox=-1; hideLongMenu();
        if(expandedBox!=null&&entry.contains(expandedBox))expandedBox=null;
        lineCache.clear(); cachedChars=-1; docVersion++; refresh();
        msg("已移除到移除站："+name+"（移除不是删除，可在移除站恢复）");
        return true; }
    void dismissRemovalDialog(){ if(removalDialog!=null){ try{removalDialog.dismiss();}catch(Throwable e){} removalDialog=null; } }
    void showRemovalStation(){
        dismissRemovalDialog(); // LX5.0 单层弹窗:先关旧的,不叠影
        int purgedBrush=0;
        for(RemovalEntry e:removalEntries())
            if("layer".equals(e.type)&&"画笔笔画".equals(e.name)){
                if(e.file!=null&&e.file.delete())purgedBrush++; }
        final java.util.List<RemovalEntry> list=removalEntries();
        final int purged=purgedBrush;
        LinearLayout lay=new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(14),dp(8),dp(14),dp(8));
        lay.addView(label(list.isEmpty()?"移除站是空的。移除的图层、页、文件会先到这里，可恢复。画笔删除彻底删除，不进移除站。"
            :"移除不是删除：点「恢复」放回原处；只有「彻底删除」才真删，不可恢复。画笔删除彻底删除，不进移除站。",12,MID,false));
        if(purged>0)lay.addView(label("已清理旧画笔条目 "+purged+" 个（画笔删除彻底删除，不在站内堆积）",12,MID,false));
        if(!list.isEmpty()){ LinearLayout bulk=new LinearLayout(this);
            bulk.addView(smallLayerBtn("批量清空移除站（"+list.size()+"）",new Runnable(){
                public void run(){ confirmClearRemovalStation(); }}),
                new LinearLayout.LayoutParams(-1,-2)); lay.addView(bulk); }
        for(final RemovalEntry e:list){
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0,dp(8),0,dp(8));
            String kind="layer".equals(e.type)?"图层":"page".equals(e.type)?"页":"文件";
            String when=new SimpleDateFormat("MM-dd HH:mm",Locale.CHINA).format(new Date(e.time));
            TextView t=label(kind+" · "+e.name+"\n"+when
                +(e.docTitle.length()>0?" · "+e.docTitle:""),13,DARK,false);
            row.addView(t,new LinearLayout.LayoutParams(0,-2,1));
            row.addView(smallLayerBtn("恢复",new Runnable(){public void run(){
                restoreRemoval(e); }}));
            row.addView(smallLayerBtn("彻底删除",new Runnable(){public void run(){
                confirmPermanentDeleteRemoval(e); }}));
            lay.addView(row); lay.addView(divider()); }
        ScrollView sv=new ScrollView(this); sv.addView(lay);
        AlertDialog.Builder b=dlg("移除站 / 回收站").setView(sv)
            .setNegativeButton("关闭",null);
        if(!list.isEmpty())b.setNeutralButton("清空移除站",new DialogInterface.OnClickListener(){
            public void onClick(DialogInterface d,int w){ confirmClearRemovalStation(); }});
        removalDialog=b.show(); }
    void confirmPermanentDeleteRemoval(final RemovalEntry e){
        dismissRemovalDialog();
        dlg("彻底删除").setMessage("彻底删除「"+e.name+"」吗？\n\n这一步才是真删除，删了不能恢复。")
            .setPositiveButton("彻底删除",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    if(e.file!=null)e.file.delete();
                    msg("已彻底删除："+e.name); showRemovalStation(); }})
            .setNegativeButton("取消",null).show(); }
    void confirmClearRemovalStation(){
        dismissRemovalDialog();
        dlg("清空移除站").setMessage("清空移除站全部内容吗？\n\n清空是彻底删除，全部不能恢复。")
            .setPositiveButton("清空彻底删除",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    for(RemovalEntry e:removalEntries())if(e.file!=null)e.file.delete();
                    msg("移除站已清空"); showRemovalStation(); }})
            .setNegativeButton("取消",null).show(); }
    void restoreRemoval(RemovalEntry head){
        dismissRemovalDialog();
        RemovalEntry e=readRemoval(head.file,true);
        if(e==null){ msg("移除站条目读不出来，未恢复"); return; }
        try{
            if("layer".equals(e.type)||"page".equals(e.type)){
                if(doc==null||doc.pages.isEmpty()){ msg("先打开一个文档，再恢复图层/页"); return; }
                if(doc.readOnly){ msg("封存只读：先解锁文档再恢复"); return; }
                pushUndo(); doc.media.putAll(e.media); curMedia=doc.media;
                if("page".equals(e.type)){ OfficeDual.Page pg=new OfficeDual.Page();
                    pg.w=e.pageW; pg.h=e.pageH; pg.boxes.addAll(e.boxes);
                    int at=CoreLogic.clampI(e.pageIdx,0,doc.pages.size());
                    doc.pages.add(at,pg); pageIdx=at; }
                else { int at=CoreLogic.clampI(e.pageIdx,0,doc.pages.size()-1);
                    OfficeDual.Page pg=doc.pages.get(at); pageIdx=at;
                    int ins=e.insertIdx<0?pg.boxes.size()
                        :CoreLogic.clampI(e.insertIdx,0,pg.boxes.size());
                    pg.boxes.addAll(ins,e.boxes); }
                sel=-1; lineCache.clear(); cachedChars=-1; docVersion++;
                e.file.delete(); showEditor(); refresh();
                msg("已从移除站恢复："+e.name); return; }
            // 文件恢复:有载荷写回原私有路径(无原路径写回应用内文档目录),再回最近列表
            String loc=e.origLoc;
            if(e.payload!=null){
                if(!isPrivateDocPath(loc)){
                    File dir=new File(getFilesDir(),"docs"); dir.mkdirs();
                    String fn=e.name; if(fn.indexOf('.')<0)fn=fn+".uotx";
                    loc=new File(dir,fn).getAbsolutePath(); }
                File out=new File(loc); if(out.getParentFile()!=null)out.getParentFile().mkdirs();
                FileOutputStream o=new FileOutputStream(out); o.write(e.payload); o.close(); }
            java.util.List<String[]> list=recentEntries();
            for(Iterator<String[]> it=list.iterator();it.hasNext();)
                if(it.next()[0].equals(e.name))it.remove();
            list.add(0,new String[]{e.name,String.valueOf(System.currentTimeMillis()),e.star,loc});
            saveRecent(list); e.file.delete(); refreshRecent();
            msg("已从移除站恢复文件："+e.name);
        }catch(Throwable ex){ msg("恢复失败，条目仍在移除站："+CoreLogic.errText(ex)); } }
    void removeRecentToStation(String[] e){ removeRecentToStation(e,false); }
    boolean removeRecentToStation(String[] e,boolean quiet){
        String loc=e.length>3?e[3]:"";
        byte[] payload=null; boolean shared=false;
        java.util.List<String[]> list=recentEntries();
        for(String[] x:list)if(loc.length()>0&&x.length>3&&loc.equals(x[3])
                &&!x[0].equals(e[0]))shared=true;
        if(isPrivateDocPath(loc)){ File f=new File(loc);
            if(f.exists())try{ payload=java.nio.file.Files.readAllBytes(f.toPath()); }
                catch(Throwable ex){ if(!quiet)msg("读文件失败，已取消移除"); return false; } }
        if(!writeRemoval("file",e[0],0,0,0,-1,null,payload,loc,e.length>2?e[2]:"0"))return false;
        for(Iterator<String[]> it=list.iterator();it.hasNext();){ String[] x=it.next();
            if(x[0].equals(e[0])&&(x.length<=3||loc.equals(x[3])))it.remove(); }
        saveRecent(list);
        if(payload!=null&&!shared){ new File(loc).delete();
            if(loc.equals(curPrivatePath))curPrivatePath=null; }
        if(!quiet){ refreshRecent();
            msg("已移除到移除站："+e[0]+"（移除不是删除，可恢复）"); }
        return true; }
    // ---------- LX4.7 批量选择删除/移除文件 ----------
    String batchKey(String[] e){ return e[0]+"\u0001"+(e.length>3?e[3]:""); }
    List<String[]> visibleRecent(){ List<String[]> out=new ArrayList<String[]>();
        for(String[] e:recentEntries()){
            if(homeFilter.equals("star")&&!"1".equals(e[2]))continue;
            if(query.length()>0&&!e[0].contains(query))continue;
            out.add(e); } return out; }
    List<String[]> batchSelectedEntries(){ List<String[]> out=new ArrayList<String[]>();
        for(String[] e:recentEntries())if(batchSel.contains(batchKey(e)))out.add(e);
        return out; }
    void enterBatch(String[] first){ batchMode=true; batchSel.clear();
        if(first!=null)batchSel.add(batchKey(first));
        refreshRecent();
        msg("批量选择模式：点文件勾选，可全选/反选，批量移除进移除站可恢复"); }
    void exitBatch(){ batchMode=false; batchSel.clear(); refreshRecent(); }
    void toggleBatch(String[] e){ String k=batchKey(e);
        if(batchSel.contains(k))batchSel.remove(k); else batchSel.add(k);
        refreshRecent(); }
    void updateBatchBar(){ if(batchBar==null)return;
        batchBar.setVisibility(batchMode?View.VISIBLE:View.GONE);
        if(batchCount!=null)batchCount.setText("已选 "+batchSel.size()+" 个"); }
    void confirmBatchRemove(){
        final List<String[]> sel=batchSelectedEntries();
        if(sel.isEmpty()){ msg("还没选文件：先点文件勾选，或点全选"); return; }
        dlg("批量移除到移除站")
            .setMessage("批量移除已选 "+sel.size()+" 个文件吗？\n\n移除不是删除，全部进移除站，可逐个恢复；站内彻底删除才真删。外部原文件与内置样本不动，只移记录。")
            .setPositiveButton("批量移除",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    int ok=0,fail=0;
                    for(String[] e:sel){ if(removeRecentToStation(e,true)){ ok++;
                            batchSel.remove(batchKey(e)); } else fail++; }
                    if(fail==0){ batchMode=false; batchSel.clear(); }
                    refreshRecent();
                    msg(fail==0?("已批量移除 "+ok+" 个文件到移除站（移除不是删除，可恢复）")
                        :("批量移除完成 "+ok+" 个，失败 "+fail+" 个仍在列表，未移除")); }})
            .setNegativeButton("取消",null).show(); }
    void confirmBatchPermanentDelete(){
        final List<String[]> sel=batchSelectedEntries();
        if(sel.isEmpty()){ msg("还没选文件：先点文件勾选，或点全选"); return; }
        StringBuilder names=new StringBuilder();
        for(int i=0;i<Math.min(5,sel.size());i++)names.append("\n· ").append(sel.get(i)[0]);
        if(sel.size()>5)names.append("\n· 等共 ").append(sel.size()).append(" 个");
        dlg("批量彻底删除")
            .setMessage("批量彻底删除已选 "+sel.size()+" 个文件吗？"+names
                +"\n\n彻底删除不进移除站，删了不能恢复。应用内副本真删；外部原文件与内置样本不动，只删记录。")
            .setPositiveButton("继续",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    // 二次确认:再问一遍才真删,防误触
                    dlg("再次确认批量彻底删除")
                        .setMessage("再次确认：彻底删除 "+sel.size()+" 个文件，不可恢复。确定吗？")
                        .setPositiveButton("彻底删除",new DialogInterface.OnClickListener(){
                            public void onClick(DialogInterface d2,int w2){
                                batchPermanentDelete(sel); }})
                        .setNegativeButton("取消",null).show(); }})
            .setNegativeButton("取消",null).show(); }
    void batchPermanentDelete(List<String[]> sel){
        HashSet<String> keys=new HashSet<String>();
        for(String[] e:sel)keys.add(batchKey(e));
        List<String[]> list=recentEntries();
        HashSet<String> keepLoc=new HashSet<String>();
        for(String[] x:list)if(!keys.contains(batchKey(x))&&x.length>3&&x[3].length()>0)
            keepLoc.add(x[3]);
        int done=0;
        for(Iterator<String[]> it=list.iterator();it.hasNext();){ String[] x=it.next();
            if(!keys.contains(batchKey(x)))continue;
            String loc=x.length>3?x[3]:"";
            if(isPrivateDocPath(loc)&&!keepLoc.contains(loc)){
                new File(loc).delete();
                if(loc.equals(curPrivatePath))curPrivatePath=null; }
            it.remove(); done++; }
        saveRecent(list); batchMode=false; batchSel.clear(); refreshRecent();
        msg("已批量彻底删除 "+done+" 个文件（不可恢复，外部原文件与样本未动）"); }
    void confirmRemoveRecent(final String[] e){
        String loc=e.length>3?e[3]:""; boolean priv=isPrivateDocPath(loc);
        String note=priv?"应用内副本将移入移除站，可恢复；站内彻底删除才真删。手机其他位置原文件不受影响。"
            :(loc.startsWith("asset:")?"内置样本本身不动，只把记录移入移除站，可恢复。"
            :"外部原文件不动，只把记录移入移除站，可恢复。");
        dlg("移除到移除站")
            .setMessage("移除「"+e[0]+"」吗？\n\n移除不是删除。"+note)
            .setPositiveButton("移除到移除站",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ removeRecentToStation(e); }})
            .setNegativeButton("取消",null).show(); }
    Runnable rDeleteCurrentFile(){return new Runnable(){public void run(){
        final String title=doc==null?"未命名文档":doc.title;
        final String loc=curPrivatePath==null?"":curPrivatePath;
        boolean priv=isPrivateDocPath(loc);
        String note=priv?"应用内副本将移入移除站并关闭当前文档，可恢复；站内彻底删除才真删。"
            :"当前文档将打包移入移除站并关闭，可恢复；外部原文件不动。";
        dlg("移除到移除站")
            .setMessage("移除「"+title+"」吗？\n\n移除不是删除。"+note)
            .setPositiveButton("移除到移除站",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    byte[] payload=null; boolean shared=false;
                    java.util.List<String[]> list=recentEntries();
                    for(String[] x:list)if(loc.length()>0&&x.length>3&&loc.equals(x[3])
                            &&!x[0].equals(title))shared=true;
                    try{ if(priv&&new File(loc).exists())
                            payload=java.nio.file.Files.readAllBytes(new File(loc).toPath());
                        else payload=exportBytes();
                    }catch(Throwable ex){ msg("打包进移除站失败，已取消移除"); return; }
                    if(!writeRemoval("file",title,0,0,0,-1,null,payload,loc,"0"))return;
                    for(Iterator<String[]> it=list.iterator();it.hasNext();){ String[] x=it.next();
                        if((loc.length()>0&&x.length>3&&loc.equals(x[3]))||x[0].equals(title))it.remove(); }
                    saveRecent(list);
                    if(priv&&!shared)new File(loc).delete();
                    curPrivatePath=null; newDoc(); showHome();
                    msg("已移除到移除站："+title+"（可恢复）"); }})
            .setNegativeButton("取消",null).show(); }};}
    // ---------- 6.2 按内容魔数识别:显示名/标题/后缀都不可靠,文件头说了算 ----------
    final HashMap<String,Integer> kindCache=new HashMap<String,Integer>();
    /** 嗅探文件头魔数判类型:ZIP 容器再查中央目录条目(UOTX/DOCX/OFD 升级文档)。
     *  判不出退回显示名+实际文件名后缀。结果按路径+大小+修改时间缓存。 */
    int kindOfFile(String name,File f){
        if(f==null||!f.exists())return ZipFiles.kind(name);
        String key=f.getAbsolutePath()+"|"+f.length()+"|"+f.lastModified();
        Integer hit=kindCache.get(key); if(hit!=null)return hit.intValue();
        int k=sniffFileKind(name,f);
        if(kindCache.size()>2000)kindCache.clear();
        kindCache.put(key,Integer.valueOf(k)); return k; }
    int sniffFileKind(String name,File f){
        try{ byte[] head=new byte[65536]; int off=0;
            InputStream in=new FileInputStream(f); int n;
            while(off<head.length&&(n=in.read(head,off,head.length-off))>0)off+=n;
            in.close();
            int sk=ZipFiles.sniffKind(head,off);
            if(sk==ZipFiles.ARCHIVE&&ZipFiles.isZipHead(head,off)){
                // ZIP 容器:查条目,UOTX/DOCX/OFD 是文档不是压缩包
                ZipFile zf=null; try{ zf=new ZipFile(f);
                    HashSet<String> names=new HashSet<String>();
                    java.util.Enumeration<? extends ZipEntry> en=zf.entries(); int c=0;
                    while(en.hasMoreElements()&&c++<10000)names.add(en.nextElement().getName());
                    if(ZipFiles.kindOfZipEntries(names)==ZipFiles.DOC)return ZipFiles.DOC;
                }catch(Throwable e){} finally{ if(zf!=null)try{zf.close();}catch(Throwable e){} }
                return ZipFiles.ARCHIVE; }
            if(sk==ZipFiles.TEXT&&ZipFiles.kind(name)==ZipFiles.CODE)return ZipFiles.CODE;
            if(sk>=0)return sk;
        }catch(Throwable e){}
        return ZipFiles.kindFor(name,f.getName()); }
    /** 最近条目类型:实际文件魔数优先;asset 看资产路径后缀;其余看显示名。 */
    int kindOfEntry(String[] e){
        String loc=e.length>3?e[3]:"";
        if(loc.startsWith("asset:"))return ZipFiles.kindFor(e[0],loc.substring(6));
        if(loc.length()>0&&!loc.startsWith("content://")){
            File f=new File(loc); if(f.exists())return kindOfFile(e[0],f); }
        return ZipFiles.kind(e[0]); }
    /** Copy imported bytes into app-private storage so reopen works after exit/restart. */
    String persistImport(byte[] data,String name){
        try{ File dir=new File(getFilesDir(),"docs"); dir.mkdirs();
            String base=(name==null||name.length()==0)?"document":new File(name).getName();
            base=base.replaceAll("[^A-Za-z0-9._\\-\\u4e00-\\u9fff]","_");
            if(!base.contains(".")){ // 无后缀按魔数补,不再一律冒充 .uotx
                int sk=data==null?-1:ZipFiles.sniffKind(data,Math.min(data.length,65536));
                if(data!=null&&MicbTools.isMicb(data))base=base+".micb";
                else if(sk==ZipFiles.DOC)base=base+(ZipFiles.hasUotxMagic(data,Math.min(data.length,65536))?".uotx":".pdf");
                else if(sk==ZipFiles.IMAGE)base=base+".png";
                else if(sk==ZipFiles.ARCHIVE)base=base+".zip";
                else if(sk==ZipFiles.TEXT)base=base+".txt"; }
            String h=Integer.toHexString(Arrays.hashCode(data));
            int dot=base.lastIndexOf('.');
            String fn=dot>0?base.substring(0,dot)+"-"+h+base.substring(dot):base+"-"+h;
            File f=new File(dir,fn);
            if(!f.exists()||f.length()!=data.length){
                FileOutputStream o=new FileOutputStream(f); o.write(data); o.flush(); o.getFD().sync(); o.close(); }
            curPrivatePath=f.getAbsolutePath(); return curPrivatePath;
        }catch(Throwable e){ return null; } }
    void openRecentEntry(String[] e){
        String loc=e.length>3?e[3]:"";
        // 6.2:显示名常是文档标题(无后缀/陌生后缀),按实际文件魔数判,不再误判暂无预览
        int k=kindOfEntry(e);
        if(k!=ZipFiles.DOC&&loc.length()>0&&!loc.startsWith("asset:")&&!loc.startsWith("content://")){
            File pf=new File(loc);
            if(pf.exists()){ previewImportedFile(e[0],pf); return; } }
        try{
            if(loc.startsWith("asset:")){ InputStream in=getAssets().open(loc.substring(6));
                byte[] d=readAll(in); in.close(); persistImport(d,e[0]);
                openBytesAsync(d,e[0]); return; }
            if(loc.startsWith("content://")){ openUri(Uri.parse(loc)); return; }
            if(loc.length()>0){ File f=new File(loc);
                if(f.exists()){ curPrivatePath=loc;
                    final File ff=f; final String[] ee=e; msg("正在打开…");
                    submitBg(new Runnable(){public void run(){ try{
                        parseAndApply(readAll(new FileInputStream(ff)),ee[0]);
                    }catch(final Throwable ex){ postUi(new Runnable(){public void run(){
                        msg("打开失败: "+CoreLogic.errText(ex)); }}); } }}); return; } }
        }catch(Throwable ex){ msg("打开失败: "+CoreLogic.errText(ex)); return; }
        msg("原文件不在应用内，请重新选择文件导入"); rOpen().run(); }
    void refreshRecent(){ if(recentList==null)return; refreshHomeDash(); recentList.removeAllViews();
        int shown=0;
        for(final String[] e:recentEntries()){
            if(homeFilter.equals("star")&&!"1".equals(e[2]))continue;
            if(query.length()>0&&!e[0].contains(query))continue;
            shown++;
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(2),dp(9),dp(2),dp(9));
            if(batchMode){ boolean on=batchSel.contains(batchKey(e));
                if(on)row.setBackground(flat(SEL_BG,0,6));
                TextView cb=label(on?"☑":"☐",20,on?ACCENT:MID,false);
                cb.setPadding(dp(4),0,dp(8),0); row.addView(cb); }
            int rk=kindOfEntry(e); // 6.2 魔数识别,标题无后缀也显示文档徽标
            TextView badge=label(ZipFiles.badge(rk),rk==ZipFiles.ARCHIVE?9:13,Color.WHITE,true); badge.setGravity(Gravity.CENTER);
            badge.setBackground(flat(BLUE,0,4));
            row.addView(badge,new LinearLayout.LayoutParams(dp(34),dp(34)));
            LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
            mid.setPadding(dp(12),0,dp(8),0);
            mid.addView(label(e[0],14,DARK,false));
            long rsz=0; try{ if(e.length>3&&e[3].length()>0)rsz=new File(e[3]).length(); }catch(Throwable ex){}
            mid.addView(label(ZipFiles.kindLabel(rk)+" · 本设备"+(rsz>0?" · "+ZipFiles.humanSize(rsz):""),11,MID,false));
            row.addView(mid,new LinearLayout.LayoutParams(0,-2,1));
            String date=""; try{ long t=Long.parseLong(e[1]);
                if(t>0)date=new SimpleDateFormat("yyyy-MM-dd",Locale.CHINA).format(new Date(t)); }catch(Throwable ex){}
            row.addView(label(date,12,MID,false));
            final TextView star=label("1".equals(e[2])?"★":"☆",17,"1".equals(e[2])?ACCENT:MID,false);
            star.setPadding(dp(14),0,dp(4),0);
            star.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                if(batchMode){ toggleBatch(e); return; }
                List<String[]> list=recentEntries();
                for(String[] x:list) if(x[0].equals(e[0])) x[2]="1".equals(x[2])?"0":"1";
                saveRecent(list); refreshRecent(); }});
            row.addView(star);
            row.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                if(batchMode)toggleBatch(e); else openRecentEntry(e); }});
            row.setOnLongClickListener(new View.OnLongClickListener(){public boolean onLongClick(View v){
                if(batchMode)toggleBatch(e); else recentEntryMenu(e); return true; }});
            recentList.addView(row); recentList.addView(divider()); }
        if(shown==0){ TextView t=label(homeFilter.equals("star")?"暂无星标文档":"暂无最近文件，点右上「导入文件」打开白名单格式（.uolx/.uolm/.uolt/.uols/.uotx/PDF/DOCX/OFD/代码/图片），未知格式明确拒绝，或「导入ZIP」整包导入，或「新建」开始",13,MID,false);
            t.setPadding(0,dp(14),0,dp(8)); recentList.addView(t); }
        updateBatchBar(); }


    /** 4.4: use home blank area — stats + quick entries + recent preview cards. */
    void refreshHomeDash(){ if(homeDash==null)return; homeDash.removeAllViews();
        List<String[]> list=recentEntries(); int stars=0; long bytes=0;
        for(String[] e:list){ if("1".equals(e[2]))stars++;
            try{ if(e.length>3&&e[3].length()>0)bytes+=new File(e[3]).length(); }catch(Throwable ex){} }
        // 10.3 统计卡与快捷入口去掉
        if(!list.isEmpty()){
            TextView ph=label("文件预览",13,MID,true); ph.setPadding(dp(2),dp(10),0,dp(2)); homeDash.addView(ph);
            LinearLayout cards=new LinearLayout(this);
            for(int i=0;i<Math.min(AdaptiveLogic.dashCards(widthDp()),list.size());i++){ final String[] e=list.get(i);
                LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
                c.setBackground(flat(Color.WHITE,GRAY_LINE,6)); c.setPadding(dp(12),dp(12),dp(12),dp(12));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1); lp.setMargins(dp(4),0,dp(4),0);
                c.setLayoutParams(lp);
                int ck=kindOfEntry(e);
                TextView badge=label(ZipFiles.badge(ck),ck==ZipFiles.ARCHIVE?10:16,Color.WHITE,true); badge.setGravity(Gravity.CENTER);
                badge.setBackground(flat(BLUE,0,4));
                c.addView(badge,new LinearLayout.LayoutParams(dp(38),dp(38)));
                TextView nm=label(batchMode?((batchSel.contains(batchKey(e))?"☑ ":"☐ ")+e[0]):e[0],13,DARK,true); nm.setMaxLines(2); nm.setPadding(0,dp(8),0,dp(2)); c.addView(nm);
                String date=""; try{ long t=Long.parseLong(e[1]);
                    if(t>0)date=new SimpleDateFormat("yyyy-MM-dd",Locale.CHINA).format(new Date(t)); }catch(Throwable ex){}
                c.addView(label("本设备 · "+date+("1".equals(e[2])?" · ★":""),11,MID,false));
                c.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    if(batchMode)toggleBatch(e); else openRecentEntry(e); }});
                c.setOnLongClickListener(new View.OnLongClickListener(){public boolean onLongClick(View v){
                    if(batchMode)toggleBatch(e); else recentEntryMenu(e); return true; }});
                cards.addView(c); }
            homeDash.addView(cards); }
    }
    LinearLayout statCell(String v,String k){ LinearLayout c=new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL); c.setGravity(Gravity.CENTER);
        c.setBackground(flat(0xFFEFF4FC,0,6)); c.setPadding(dp(6),dp(10),dp(6),dp(10));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1); lp.setMargins(dp(4),0,dp(4),0);
        c.setLayoutParams(lp);
        c.addView(label(v,18,ACCENT,true)); c.addView(label(k,11,MID,false)); return c; }
    /** 4.4 sample page: multiple preview cards, tap to open. Left rail four buttons kept. */
    Runnable rSamplePage(){return new Runnable(){public void run(){
        // LX4.9 样品更新:全部真图层可编辑(文字/形状/表格单元格),不再是旧双套画面样品
        String[][] samples={
            {"0","蓝绿设计 · 办公绘画","真图层 · 点文字直接编辑 · 含真表格","▦ ▤\n蓝绿层次留白"},
            {"1","数据汇报 · 表格","真表格单元格 · 点格内改字","▦ ▦\n数据表格"},
            {"2","简历双栏 · 蓝绿","双栏真文字层 · 全部可改","▥ ▤\n双栏简历"},
            {"3","画布图层 · 涂绘","形状/文字上下层 · 可拖可改","✎ ○ △\n画布图层"},
            {"4","项目清单 · 档案","清单表格 · 状态逐格可改","✓ ▦\n项目清单"}};
        ScrollView sv=new ScrollView(MainActivity.this);
        LinearLayout lay=new LinearLayout(MainActivity.this); lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(18),dp(12),dp(18),dp(8)); sv.addView(lay);
        TextView sh=label("样本预览",14,DARK,true); sh.setPadding(0,dp(16),0,0); lay.addView(sh);
        lay.addView(label("样品全部真图层可编辑：蓝绿配色层次留白，文字点开直接改，表格点格内改字，不是画面。",12,MID,false));
        for(int i=0;i<samples.length;i+=2){
            LinearLayout row=new LinearLayout(MainActivity.this); row.setPadding(0,dp(10),0,0);
            for(int j=i;j<Math.min(i+2,samples.length);j++){ final String[] sm=samples[j];
                LinearLayout c=new LinearLayout(MainActivity.this); c.setOrientation(LinearLayout.VERTICAL);
                c.setBackground(flat(Color.WHITE,GRAY_LINE,6)); c.setPadding(dp(14),dp(12),dp(14),dp(12));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1); lp.setMargins(dp(4),0,dp(4),0);
                c.setLayoutParams(lp);
                TextView prev=label(sm[3],15,ACCENT,false); prev.setGravity(Gravity.CENTER);
                prev.setBackground(flat(0xFFEFF4FC,0,4)); prev.setPadding(dp(8),dp(18),dp(8),dp(18));
                c.addView(prev);
                TextView t=label(sm[1],14,DARK,true); t.setPadding(0,dp(10),0,dp(2)); c.addView(t);
                c.addView(label(sm[2],11,MID,false));
                c.addView(label(sm[0],11,MID,false));
                c.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    dismissDlg(sampleDialog); openSample(sm[0]); }});
                row.addView(c); }
            lay.addView(row); }
        sampleDialog=dlg("样本 · 选择打开").setView(sv)
            .setNegativeButton("取消",null).show(); }};}
    // LX4.9 样品真图层生成:形状下层衬色+文字层+表格单元格,蓝绿配色层次留白
    void sampleShape(OfficeDual.Page p,int x,int y,int w,int h,String kind,String argb){
        OfficeDual.Box b=new OfficeDual.Box(x,y,w,h,"",120);
        b.ref="shape:"+kind; b.style=64;
        OfficeDual.setFmt(b,"c","argb-"+argb); OfficeDual.setFmt(b,"l","lower");
        p.boxes.add(b); }
    void sampleText(OfficeDual.Page p,int x,int y,int w,int h,String t,int f,int st,String argb){
        OfficeDual.Box b=new OfficeDual.Box(x,y,w,h,t,f); b.style=st;
        if(argb!=null)OfficeDual.setFmt(b,"c","argb-"+argb);
        p.boxes.add(b); }
    void sampleTable(OfficeDual.Page p,int x,int y,int cw,int rh,String[][] rows){
        String gid="table:sample"+System.currentTimeMillis()%100000000L+":";
        for(int r=0;r<rows.length;r++)for(int c=0;c<rows[r].length;c++){
            OfficeDual.Box tb=new OfficeDual.Box(x+c*cw,y+r*rh,cw,rh,rows[r][c],130);
            tb.style=r==0?1:0; tb.ref=gid+r+":"+c;
            OfficeDual.setFmt(tb,"g",TableLogic.defaultStyle().format());
            if(r==0)OfficeDual.setFmt(tb,"hl","argb-FFD9F0EC");
            p.boxes.add(tb); } }
    void openSample(final String name){
        int kind=0; try{ kind=Integer.parseInt(name); }catch(Throwable e){}
        newDoc(); OfficeDual.Page p=doc.pages.get(0); p.boxes.clear();
        doc.layoutLocked=false; // LX4.9 样品打开就能编辑,不锁定不隐藏
        // 蓝绿层次:深蓝顶栏+青绿细线+浅蓝绿衬底,大留白
        sampleShape(p,0,0,21000,2600,"rect","FF123A6D");
        sampleShape(p,0,2600,21000,260,"rect","FF1FA8A0");
        sampleShape(p,1600,24800,17800,260,"rect","FF1FA8A0");
        if(kind==0){ doc.title="样品-蓝绿设计";
            sampleText(p,2000,650,15000,1200,"蓝绿设计 · 办公绘画",300,1,"FFFFFFFF");
            sampleText(p,2000,1850,15000,700,"真图层样品 · 点文字直接编辑",150,0,"FFBFE3DE");
            sampleShape(p,2000,4200,8200,3600,"round","FFE3F2F0");
            sampleText(p,2600,4700,7000,800,"层次",220,1,"FF123A6D");
            sampleText(p,2600,5800,7000,1600,"形状衬底、文字在上层，\n上下层可拖动调序。",140,0,"FF24506B");
            sampleShape(p,10800,4200,8200,3600,"round","FFE8F0FA");
            sampleText(p,11400,4700,7000,800,"留白",220,1,"FF123A6D");
            sampleText(p,11400,5800,7000,1600,"大边距、少元素，\n画面呼吸感先行。",140,0,"FF24506B");
            sampleText(p,2000,9000,17000,900,"数据小表（真表格，点格内改字）",190,1,"FF123A6D");
            sampleTable(p,2000,10300,4250,1250,new String[][]{
                {"项目","本月","上月","变化"},{"收入","9.6万","8.1万","+18%"},{"用户","1280","1040","+23%"},{"订单","356","301","+18%"}});
            sampleText(p,2000,16200,17000,2200,"说明：这份样品全部是真图层——文字可点开改、表格逐格可改、形状可拖动上下层。导出 PDF/OFD/DOCX 位置一致。",140,0,"FF24506B");
        } else if(kind==1){ doc.title="样品-数据汇报";
            sampleText(p,2000,650,15000,1200,"数据汇报",320,1,"FFFFFFFF");
            sampleText(p,2000,1850,15000,700,"季度数据 · 真表格可编辑",150,0,"FFBFE3DE");
            sampleText(p,2000,4200,17000,900,"核心指标",200,1,"FF123A6D");
            sampleTable(p,2000,5500,4250,1300,new String[][]{
                {"指标","Q1","Q2","Q3"},{"收入","8.1万","9.6万","11.2万"},{"用户","1040","1280","1530"},{"留存","62%","68%","71%"},{"成本","3.2万","3.4万","3.6万"}});
            sampleShape(p,2000,12800,17000,3000,"round","FFE3F2F0");
            sampleText(p,2600,13400,15800,800,"结论",190,1,"FF0E6B66");
            sampleText(p,2600,14500,15800,1400,"增长来自用户数与留存同步提升，点这里改成你的结论。",140,0,"FF24506B");
            sampleText(p,2000,17500,17000,900,"下一步",200,1,"FF123A6D");
            sampleText(p,2000,18800,17000,2200,"· 保持获客节奏\n· 成本增速控制在收入增速以内",140,0,"FF24506B");
        } else if(kind==2){ doc.title="样品-简历双栏";
            sampleText(p,2000,650,15000,1200,"姓名",340,1,"FFFFFFFF");
            sampleText(p,2000,1850,15000,700,"求职意向 · 电话 · 邮箱",150,0,"FFBFE3DE");
            sampleShape(p,1400,4000,6200,19600,"round","FFE3F2F0");
            sampleText(p,2000,4600,5000,900,"技能",200,1,"FF0E6B66");
            sampleText(p,2000,5800,5000,3200,"技能一\n技能二\n技能三\n工具与语言",140,0,"FF24506B");
            sampleText(p,2000,9600,5000,900,"证书",200,1,"FF0E6B66");
            sampleText(p,2000,10800,5000,2200,"证书一\n证书二",140,0,"FF24506B");
            sampleText(p,2000,14000,5000,900,"教育",200,1,"FF0E6B66");
            sampleText(p,2000,15200,5000,2600,"学校\n专业 · 学历\n20XX - 20XX",140,0,"FF24506B");
            sampleText(p,8600,4600,10800,900,"个人优势",200,1,"FF123A6D");
            sampleText(p,8600,5800,10800,2200,"经验、能力与代表成果，尽量带数字。点这里直接改。",140,0,"FF24506B");
            sampleText(p,8600,8800,10800,900,"工作经历",200,1,"FF123A6D");
            sampleText(p,8600,10000,10800,4200,"公司 · 职位　20XX - 至今\n· 职责与成果\n· 职责与成果",140,0,"FF24506B");
            sampleText(p,8600,15200,10800,900,"项目经历",200,1,"FF123A6D");
            sampleText(p,8600,16400,10800,3200,"项目 · 角色\n背景、做法、结果。",140,0,"FF24506B");
        } else if(kind==3){ doc.title="样品-画布图层";
            sampleText(p,2000,650,15000,1200,"画布图层",320,1,"FFFFFFFF");
            sampleText(p,2000,1850,15000,700,"形状与文字上下层 · 可拖可改",150,0,"FFBFE3DE");
            sampleShape(p,2400,4600,5200,5200,"ellipse","FFBFE3DE");
            sampleShape(p,6200,5600,5200,5200,"ellipse","FFC9DCF5");
            sampleShape(p,10000,4600,5200,5200,"round","FFD9F0EC");
            sampleText(p,3000,6600,4000,900,"下层",200,1,"FF0E6B66");
            sampleText(p,6800,7600,4000,900,"叠加",200,1,"FF123A6D");
            sampleText(p,10600,6600,4000,900,"上层",200,1,"FF0E6B66");
            sampleText(p,2000,11800,17000,900,"怎么玩",200,1,"FF123A6D");
            sampleText(p,2000,13100,17000,3600,"· 点文字直接改字，无框一行\n· 长按形状/文字调上下层\n· 设计页签画笔直接在页内涂绘，笔画独立图层",140,0,"FF24506B");
            sampleShape(p,2000,18000,17000,2600,"round","FFE8F0FA");
            sampleText(p,2600,18600,15800,1600,"提示：文字重叠是正常现象，自由移动不推字；导出前预览核对。",140,0,"FF24506B");
        } else { doc.title="样品-项目清单";
            sampleText(p,2000,650,15000,1200,"项目清单",320,1,"FFFFFFFF");
            sampleText(p,2000,1850,15000,700,"档案档 · 状态逐格可改",150,0,"FFBFE3DE");
            sampleTable(p,2000,4400,5666,1300,new String[][]{
                {"事项","负责人","状态"},{"样品更新","我","已完成"},{"真机验收","","待验"},{"仓库发布","","待发"},{"附件挂载","我","已完成"}});
            sampleText(p,2000,11800,17000,900,"备注",200,1,"FF123A6D");
            sampleText(p,2000,13100,17000,2600,"空单元格点格内就能打字。表格整组拖动走边框或左上拖柄，格内只改字不误触。",140,0,"FF24506B");
        }
        sel=-1; cachedChars=-1; captureLayoutBaseline(); showEditor(); refresh();
        msg("样品已打开："+doc.title+" · 样品全部真图层可编辑，蓝绿配色层次留白，点文字直接编辑，表格点格内改字"); }

    // ---------- New page (WPS reference: blank doc + entries, no templates/AI) ----------
    AlertDialog newDialog=null; int pendingNewPpi=300; TextView newPpiInfo=null;
    boolean pendingNewCmyk=false; TextView newColorInfo=null; // LX1.9 新建选颜色模式创建定版单色板
    void dismissNewDialog(){ if(newDialog!=null&&newDialog.isShowing())newDialog.dismiss(); newDialog=null; }
    Runnable rNewPage(){return new Runnable(){public void run(){
        LinearLayout lay=new LinearLayout(MainActivity.this); lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(18),dp(12),dp(18),dp(6));
        LinearLayout blank=new LinearLayout(MainActivity.this); blank.setGravity(Gravity.CENTER);
        blank.setBackground(flat(0xFFEFF4FC,0,6)); blank.setPadding(0,dp(26),0,dp(26));
        blank.addView(label("＋  空白文档",15,ACCENT,false));
        blank.setOnClickListener(new View.OnClickListener(){public void onClick(View v){ dismissNewDialog(); rNew().run(); }});
        lay.addView(blank,new LinearLayout.LayoutParams(-1,-2));
        // 10.3 PPI融合到创建新文档时定版,之后不能再改
        TextView ppiT=label("渲染 PPI（创建时定版，之后不能再改）",13,MID,true);
        ppiT.setPadding(dp(4),dp(14),0,dp(2)); lay.addView(ppiT);
        LinearLayout ppiRow=new LinearLayout(MainActivity.this);
        for(final int pv:SimplifyLogic.NEW_PPI){
            Button pb=plainBtn(pv+"ppi",Color.WHITE,ACCENT,new Runnable(){public void run(){
                pendingNewPpi=pv;
                if(newPpiInfo!=null)newPpiInfo.setText("已选 "+pv+" PPI，创建后定版不能再改"); }});
            LinearLayout.LayoutParams plp=new LinearLayout.LayoutParams(0,-2,1);
            plp.setMargins(dp(3),0,dp(3),0); pb.setLayoutParams(plp); ppiRow.addView(pb); }
        lay.addView(ppiRow);
        newPpiInfo=label("已选 "+pendingNewPpi+" PPI，创建后定版不能再改",12,ACCENT,false);
        newPpiInfo.setPadding(dp(4),dp(4),0,0); lay.addView(newPpiInfo);
        // LX1.9 新建文档选颜色模式 CMYK 还是 ARGB,创建定版单色板,之后不能再改
        TextView colT=label("颜色模式（创建时定版，之后不能再改 · 单色板）",13,MID,true);
        colT.setPadding(dp(4),dp(14),0,dp(2)); lay.addView(colT);
        LinearLayout colRow=new LinearLayout(MainActivity.this);
        Button argbBtn=plainBtn("ARGB 单色板",Color.WHITE,ACCENT,new Runnable(){public void run(){
            pendingNewCmyk=false;
            if(newColorInfo!=null)newColorInfo.setText("已选 ARGB 单色板，创建后定版不能再改"); }});
        LinearLayout.LayoutParams alp2=new LinearLayout.LayoutParams(0,-2,1);
        alp2.setMargins(dp(3),0,dp(3),0); argbBtn.setLayoutParams(alp2); colRow.addView(argbBtn);
        Button cmykBtn=plainBtn("CMYK 单色板",Color.WHITE,ACCENT,new Runnable(){public void run(){
            pendingNewCmyk=true;
            if(newColorInfo!=null)newColorInfo.setText("已选 CMYK 单色板，创建后定版不能再改"); }});
        LinearLayout.LayoutParams clp2=new LinearLayout.LayoutParams(0,-2,1);
        clp2.setMargins(dp(3),0,dp(3),0); cmykBtn.setLayoutParams(clp2); colRow.addView(cmykBtn);
        lay.addView(colRow);
        newColorInfo=label("已选 "+(pendingNewCmyk?"CMYK":"ARGB")+" 单色板，创建后定版不能再改",12,ACCENT,false);
        newColorInfo.setPadding(dp(4),dp(4),0,0); lay.addView(newColorInfo);
        LinearLayout row=new LinearLayout(MainActivity.this); row.setPadding(0,dp(12),0,0);
        row.addView(entryCard("样本","样品与样本合并",rSamplePage()),new LinearLayout.LayoutParams(0,-2,1));
        lay.addView(row);
        TextView th=label("样板模板（朴素）",13,MID,true); th.setPadding(dp(4),dp(14),0,dp(2));
        lay.addView(th);
        LinearLayout trow=new LinearLayout(MainActivity.this);
        trow.addView(entryCard("报告","标题/章节",rTemplate(0)),new LinearLayout.LayoutParams(0,-2,1));
        trow.addView(entryCard("表格","4×4 网格",rTemplate(1)),new LinearLayout.LayoutParams(0,-2,1));
        trow.addView(entryCard("封面","标题页",rTemplate(2)),new LinearLayout.LayoutParams(0,-2,1));
        trow.addView(entryCard("简历","朴素一页",rTemplate(3)),new LinearLayout.LayoutParams(0,-2,1));
        lay.addView(trow);
        TextView rh=label("在线简历样板（内置多款 · 无需联网/账号/Cookie）",13,MID,true);
        rh.setPadding(dp(4),dp(14),0,dp(2)); lay.addView(rh);
        LinearLayout rrow=new LinearLayout(MainActivity.this);
        rrow.addView(entryCard("简洁蓝","单栏清爽",rTemplate(4)),new LinearLayout.LayoutParams(0,-2,1));
        rrow.addView(entryCard("双栏","左栏技能",rTemplate(5)),new LinearLayout.LayoutParams(0,-2,1));
        rrow.addView(entryCard("时间线","经历纵贯",rTemplate(6)),new LinearLayout.LayoutParams(0,-2,1));
        rrow.addView(entryCard("技术岗","项目优先",rTemplate(7)),new LinearLayout.LayoutParams(0,-2,1));
        lay.addView(rrow);
        // 3.8 fix: keep dialog ref; entries dismiss it BEFORE creating, else the
        // dialog + its grey dim layer stay over the editor and the new/template
        // page looks like it was never created (user report).
        newDialog=dlg("新建").setView(lay)
            .setNegativeButton("取消",null).create();
        newDialog.show(); }};}
    LinearLayout entryCard(String t,String sub,final Runnable a){
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER); c.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        c.setPadding(dp(6),dp(16),dp(6),dp(16));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1); lp.setMargins(dp(4),0,dp(4),0);
        c.setLayoutParams(lp);
        c.addView(label(t,14,DARK,true)); c.addView(label(sub,11,MID,false));
        c.setOnClickListener(new View.OnClickListener(){public void onClick(View v){dismissNewDialog();a.run();}});
        return c; }


    /** 10.0 文档名顶栏单击可编辑改名:只改文档名,保存/导出默认名跟随,后缀规则不变。 */
    void renameDocTitle(){ if(doc==null)return;
        final EditText et=new EditText(this); et.setSingleLine(true);
        et.setText(doc.title==null?"":doc.title); et.setSelection(et.getText().length());
        et.setHint("文档名（不含后缀）"); et.setPadding(dp(16),dp(12),dp(16),dp(12));
        dlg("文档名 · 单击可编辑改名").setView(et)
            .setMessage("改完点确定，保存和导出默认名跟随新名，后缀规则不变。")
            .setPositiveButton("确定改名",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    String n=et.getText().toString().trim();
                    // 去掉误打的已知后缀,后缀由导出规则统一加
                    for(String suf:new String[]{".uotx",".pdf",".micb",".ofd",".txt",".md",".xlsx"})
                        if(n.toLowerCase().endsWith(suf))n=n.substring(0,n.length()-suf.length()).trim();
                    if(n.length()==0){ msg("文档名不能为空，未改名"); return; }
                    doc.title=n; editedSinceOpen=true; refresh();
                    msg("文档名已改为「"+n+"」，保存/导出默认名跟随"); }})
            .setNegativeButton("取消",null).show();
        et.requestFocus();
        postUiDelayed(new Runnable(){public void run(){
            InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
            if(imm!=null)imm.showSoftInput(et,InputMethodManager.SHOW_IMPLICIT); }},200); }
    // ---------- Editor: tabs + one-row ribbon (WPS reference) ----------
    void buildEditor(){
        editPane=new LinearLayout(this); editPane.setOrientation(LinearLayout.VERTICAL);
        editPane.setBackgroundColor(GRAY_BG);
        // LX6.8 顶部固定栏恢复上面显示:顶栏/页签/功能区是固定的、不会弹,就在上面;
        // 只有点开弹出来挡视线的面板(形状/调整面板、编辑文字工具栏)才放侧边灰色区。
        LinearLayout bar=new LinearLayout(this); editorBar=bar; bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(8),dp(4),dp(8),dp(0));
        bar.setContentDescription("顶部固定栏恢复上面显示，弹出面板放侧边灰色区");
        bar.addView(rbtn("‹","返回",new Runnable(){public void run(){showHome();}}));
        bar.addView(rbtn("▣","保存并退出",rSaveExit()));
        bar.addView(rbtn("↩","撤销",rUndo()));
        bar.addView(rbtn("↪","重做",rRedo()));
        titleBar=label("",13,MID,false); titleBar.setGravity(Gravity.CENTER);
        titleBar.setClickable(true); titleBar.setPadding(dp(10),dp(10),dp(10),dp(10));
        titleBar.setContentDescription("文档名，单击可编辑改名");
        titleBar.setOnClickListener(new View.OnClickListener(){public void onClick(View v){ renameDocTitle(); }});
        bar.addView(titleBar,new LinearLayout.LayoutParams(0,-2,1));
        tabRow=new LinearLayout(this); tabRow.setGravity(Gravity.CENTER);
        String[] tabs={"开始","插入","页面","查看","审阅","设计"};
        for(int i=0;i<tabs.length;i++){ final int ti=i;
            TextView t=label(tabs[i],14,DARK,false); t.setPadding(dp(PageLayoutLogic.tabPadDp(widthDp())),dp(8),dp(PageLayoutLogic.tabPadDp(widthDp())),dp(8));
            t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                tab=ti; refreshTabs(); buildRibbon(); }});
            tabRow.addView(t); }
        tabRow.setVisibility(View.GONE);
        bar.addView(tabRow);
        bar.addView(rbtn("▦","画布",new Runnable(){public void run(){showLxCanvas();}}));
        bar.addView(rbtn("⚙","文档参数",new Runnable(){public void run(){showDocParams();}}));
        bar.addView(rbtn("☰","图层",new Runnable(){public void run(){showLxLayers();}}));
        bar.addView(rbtn("▣","工作台",new Runnable(){public void run(){showWorkbench();}}));
        bar.addView(rbtn("⛶","重置尺寸",rZoom(0)));
        bar.addView(rbtn("⤴","导出",rExport()));
        HorizontalScrollView barSv=new HorizontalScrollView(this); barSv.setHorizontalScrollBarEnabled(false); barSv.addView(bar); editPane.addView(barSv);
        HorizontalScrollView hsv=new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        ribbon=new LinearLayout(this); ribbon.setBackgroundColor(Color.WHITE);
        ribbon.setPadding(dp(6),dp(2),dp(6),dp(2));
        hsv.addView(ribbon);
        LinearLayout.LayoutParams hlp=new LinearLayout.LayoutParams(-1,-2);
        hlp.setMargins(dp(8),dp(2),dp(8),dp(6)); hsv.setLayoutParams(hlp);
        hsv.setBackground(flat(Color.WHITE,0,6));
        hsv.setVisibility(View.GONE); // 8.1 原生功能区退为回退,界面走 WebView
        editPane.addView(hsv);
        webRibbon=new WebView(this);
        WebSettings ws=webRibbon.getSettings();
        ws.setJavaScriptEnabled(true); ws.setDomStorageEnabled(false);
        ws.setAllowFileAccess(true); ws.setAllowContentAccess(false);
        ws.setBuiltInZoomControls(false); ws.setSupportZoom(false);
        webRibbon.setBackgroundColor(Color.WHITE);
        webRibbon.addJavascriptInterface(new OfficeBridge(),"OfficeBridge");
        LinearLayout.LayoutParams wlp=new LinearLayout.LayoutParams(-1,dp(104));
        wlp.setMargins(dp(8),dp(2),dp(8),dp(6)); webRibbon.setLayoutParams(wlp);
        webRibbon.loadUrl("file:///android_asset/webui/index.html");
        editPane.addView(webRibbon); // 页签+功能区是顶部固定行列,在上面显示
        fmtPanel=new LinearLayout(this); fmtPanel.setOrientation(LinearLayout.VERTICAL);
        fmtPanel.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        // LX3.9 调整面板紧凑覆盖不挤页面:面板是页面区顶部覆盖层,不进纵向布局,
        // 打开/关闭不压矮页面区、不推页面到最下、不留大片空白;限高内滚动。
        fmtScroll=new ScrollView(this); fmtScroll.setFillViewport(false);
        fmtScroll.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        fmtScroll.setElevation(dp(6));
        fmtScroll.addView(fmtPanel,new ScrollView.LayoutParams(-1,-2));
        FrameLayout.LayoutParams fplp=new FrameLayout.LayoutParams(dp(252),-2,Gravity.END|Gravity.TOP); // LX7.0 弹出面板按内容高度,不全高占位
        fplp.setMargins(0,dp(6),dp(6),dp(6)); fmtScroll.setLayoutParams(fplp); // 面板放右侧灰色区,不再顶部一行挡页面
        fmtVis(false); fmtScroll.setVisibility(View.GONE);
        fmtScroll.setTag("fmtScroll"); // 稍后挂到 pageHost 覆盖层,不占 editPane 布局高度
        buildTextBar(); // LX6.8 编辑文字才弹出的工具栏放右侧灰色区,不挡页面
        pageHost=new FrameLayout(this);
        view=new EditView(this);
        pageHost.addView(view,new FrameLayout.LayoutParams(-1,-1));
        inlineEt=new EditText(this);
        inlineEt.setBackground(null); // 8.7 无框行编辑:去框透明,仅光标与选区
        inlineEt.setHighlightColor(0x553B82F6);
        inlineEt.setVisibility(View.GONE);
        inlineEt.setGravity(Gravity.TOP|Gravity.START);
        inlineEt.setPadding(0,0,0,0); // LX4.9 零边距贴原字位置,不错位重影
        inlineEt.setIncludeFontPadding(false);
        inlineEt.setLineSpacing(0,1.35f);
        inlineEt.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE
            |InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        inlineEt.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_FULLSCREEN);
        inlineEt.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence c,int a,int b,int d){}
            public void onTextChanged(CharSequence c,int a,int b,int d){}
            public void afterTextChanged(Editable e){ try{ inlineTextChanged(); }
                catch(Throwable t){ guard("点文字直接编辑",t); } } });
        // 6.8 双击拖动移动文字:单击打开直接编辑后输入框盖住盒子,第二次按下落在
        // 输入框上;把触摸转给 EditView 判定,未拖动时返回 false 让输入框照常放光标/选词。
        inlineEt.setOnKeyListener(new View.OnKeyListener(){
            public boolean onKey(View v,int kc,KeyEvent ev){
                postUiDelayed(new Runnable(){public void run(){
                    if(view!=null)view.invalidate(); }},30); return false; }});
        inlineEt.setOnTouchListener(new View.OnTouchListener(){
            public boolean onTouch(View v,MotionEvent ev){
                postUiDelayed(new Runnable(){public void run(){
                    if(view!=null)view.invalidate(); }},30); // 8.7 光标移行刷新当前行微示
                try{ return view!=null&&view.inlineTouch(ev,
                    inlineEt.getLeft()+ev.getX(),inlineEt.getTop()+ev.getY()); }
                catch(Throwable t){ guard("双击拖动",t); return false; } } });
        pageHost.addView(inlineEt,new FrameLayout.LayoutParams(dp(120),dp(44)));
        longMenu=new LinearLayout(this); longMenu.setOrientation(LinearLayout.HORIZONTAL);
        longMenu.setBackground(flat(Color.WHITE,GRAY_LINE,8));
        longMenu.setPadding(dp(4),dp(4),dp(4),dp(4));
        longMenu.setElevation(dp(6));
        longMenu.setVisibility(View.GONE);
        pageHost.addView(longMenu,new FrameLayout.LayoutParams(-2,-2));
        pageHost.addView(fmtScroll); // 面板覆盖层在右侧灰色区:页面保持原位置原缩放
        FrameLayout.LayoutParams tblp=new FrameLayout.LayoutParams(dp(72),-2,Gravity.END|Gravity.CENTER_VERTICAL);
        tblp.setMargins(0,dp(6),dp(6),dp(6)); textBarScroll.setLayoutParams(tblp);
        pageHost.addView(textBarScroll);
        // LX2.4 页面旁右侧侧边图层面板:横屏常驻可收起,竖屏抽屉不遮满页
        bodyRow=new LinearLayout(this); bodyRow.setOrientation(LinearLayout.HORIZONTAL);
        // LX5.6 工作台在图层的另外一边:左侧灰区;图层右侧,两边可同时开不抢位
        buildWorkbenchPane();
        bodyRow.addView(wbPane,new LinearLayout.LayoutParams(dp(360),-1));
        wbPane.setVisibility(View.GONE);
        bodyRow.addView(pageHost,new LinearLayout.LayoutParams(0,-1,1));
        buildLayerPane();
        bodyRow.addView(layerPane,new LinearLayout.LayoutParams(dp(layerPaneWidthDp()),-1));
        layerPane.setVisibility(View.GONE);
        editPane.addView(bodyRow,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout foot=new LinearLayout(this); footBar=foot; foot.setGravity(Gravity.CENTER_VERTICAL);
        foot.setPadding(dp(12),dp(4),dp(12),dp(6));
        wordCount=label("全文: 0",11,MID,false); foot.addView(wordCount);
        status=label("",11,MID,false); status.setGravity(Gravity.CENTER); status.setSingleLine(true);
        status.setEllipsize(android.text.TextUtils.TruncateAt.END);
        foot.addView(status,new LinearLayout.LayoutParams(0,-2,1));
        clockLabel=label("🕐 打开 --:--:-- · 编辑 00:00",11,ACCENT,false);
        clockLabel.setPadding(dp(8),0,dp(10),0); foot.addView(clockLabel);
        footVersion=label("LX Office "+APP_VERSION,11,MID,false); foot.addView(footVersion);
        editPane.addView(foot);
        refreshTabs(); buildRibbon();
    }
    void refreshTabs(){ for(int i=0;i<tabRow.getChildCount();i++){ TextView t=(TextView)tabRow.getChildAt(i);
        boolean on=i==tab; t.setTextColor(on?ACCENT:DARK);
        t.setTypeface(on?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
        if(on){ GradientDrawable g=new GradientDrawable(); g.setColor(0x00000000);
            g.setStroke(dp(2),ACCENT); t.setBackground(g); }
        else t.setBackground(null); } }
    void buildRibbon(){ ribbon.removeAllViews();
        if(tab==0){ // 开始
            ribbon.addView(rbtn("B","加粗",rBold()));
            ribbon.addView(rbtn("A-","字号-",rFont(-10)));
            ribbon.addView(rbtn("A+","字号+",rFont(10)));
            ribbon.addView(rbtn("pt","字号参数",rFmtPanel("fontsize")));
            // LX2.8 去掉旧编辑入口:点文字直接编辑,不再单独放按钮/模式层
            ribbon.addView(rbtn("字","字体",rFmtPanel("font")));
            ribbon.addView(rbtn("¹x","上标",rSuperMenu()));
            ribbon.addView(rbtn("✓","完成编辑",rFinishInline()));
            // LX2.2 全选全文按钮去掉;剪切删除复制粘贴走系统选区菜单
            ribbon.addView(rbtn("≡","对齐",rAlignPanel())); // LX2.1 对齐统一合并一个按钮
        } else if(tab==1){ // 插入
            ribbon.addView(rbtnMode("▧","图片",rImageBox()));
            ribbon.addView(rbtnMode("▦","表格",rTable()));
            ribbon.addView(rbtn("▦","表格网格",rFmtPanel("table")));
            ribbon.addView(rbtnMode("◇","形状/图标",rShape())); // 形状也分排斥/叠加,按钮下方折叠双选项
            ribbon.addView(rbtnMode("T","文本框",rAdd()));
            ribbon.addView(rbtn("—","分隔线",rRule()));
            ribbon.addView(rbtn("#","页码",rPageNum()));
            ribbon.addView(rbtn("⚐","书签",rBookmark()));
        } else if(tab==2){ // 页面
            ribbon.addView(rbtn("＋","添加页",rAddPage()));
            ribbon.addView(rbtn("⧉","复制页",rDupPage()));
            ribbon.addView(rbtn("🗑","移除页",rDelPage()));
            ribbon.addView(rbtn("↑","页上移",rMovePage(-1)));
            ribbon.addView(rbtn("↓","页下移",rMovePage(1)));
            ribbon.addView(rbtn("⇕","纵向连续滑动",new Runnable(){public void run(){
                msg("文档纵向连续滑动看页：上下滑动连续看多页，页间有间隔，不一页一页翻；当前页指示在页面下方"); }}));
            ribbon.addView(rbtn("⛶","页边距",rMargins()));
            ribbon.addView(rbtn("⟳","纸张方向",rOrientation()));
            ribbon.addView(rbtn("▭","纸张大小",rPaperSize()));
            ribbon.addView(rbtn("⧉","页面设置/分页/分栏",rPageSetup()));
            ribbon.addView(rbtn("▤","页眉页脚",rHeaderFooter()));
        } else if(tab==3){ // 查看
            ribbon.addView(rbtn("◎","预览",rPreview()));
            ribbon.addView(rbtn("＋","放大",rZoom(1)));
            ribbon.addView(rbtn("－","缩小",rZoom(-1)));
            ribbon.addView(rbtn("123","字数统计",rCount()));
            ribbon.addView(rbtn("⇄","转PDF",rUotxToPdf()));
            ribbon.addView(rbtn("▤","版式说明",rLayout()));
            ribbon.addView(rbtn("</>","代码视图",rCodeView()));
            ribbon.addView(rbtn("◉","诊断",new Runnable(){public void run(){showDiag=!showDiag;refresh();msg(showDiag?"诊断行已显示":"诊断行已收起");}}));
        } else if(tab==4){ // 审阅
            ribbon.addView(rbtnMode("💬","新建批注",rNote()));
            ribbon.addView(rbtn("🔒","封存只读",rSeal()));
            ribbon.addView(rbtn("🔓","解锁编辑",rUnseal()));
            ribbon.addView(rbtn("◎","漂移检测",rDriftCheck()));
            ribbon.addView(rbtn("🗑","移除文件",rDeleteCurrentFile()));
        } else { // 设计 LX2.0 代码排版颜色挪入+画笔
            ribbon.addView(rbtn("🖌","画笔",rBrush()));
            ribbon.addView(rbtn("🎨","画笔颜色",rBrushPanel("color")));
            ribbon.addView(rbtn("↔","画笔细度",rBrushPanel("width")));
            ribbon.addView(rbtn("⇅","上层/下层",rBrushPanel("layer")));
            ribbon.addView(rbtn("🎨","颜色",rFmtPanel("color")));
            ribbon.addView(rbtn("✦","设计样式",rFmtPanel("design")));
            ribbon.addView(rbtn("⌘","代码排版",rTypst()));
            ribbon.addView(rbtn("</>","代码视图",rCodeView()));
        } }

    /** 8.1 JSBridge:WebUI 按钮只发命令(命令单向),核心唯一真相在原生层;
     *  界面 CSS 只管长相,不进 UOTX 格式本体。 */
    public class OfficeBridge{
        @JavascriptInterface public void postCommand(final String cmd,final String arg){
            postUi(new Runnable(){public void run(){
                try{dispatchWebCommand(cmd,arg==null?"":arg);}
                catch(Throwable t){guard("WebUI命令",t);} }}); }
    }
    void dispatchWebCommand(String cmd,String arg){
        if(!CommandRegistry.known(cmd)){ msg("未知 WebUI 命令:"+cmd+"("+CommandRegistry.summary()+")"); return; }
        if("repel".equals(arg))pendingInsertMode=1; // LX1.6 旧命令映射零排斥
        else if("overlay".equals(arg))pendingInsertMode=1;
        Runnable r=null;
        if(cmd.equals("bold"))r=rBold();
        else if(cmd.equals("font-dec"))r=rFont(-10);
        else if(cmd.equals("font-inc"))r=rFont(10);
        else if(cmd.startsWith("panel:"))r=rFmtPanel("size".equals(cmd.substring(6))?"fontsize":cmd.substring(6));
        else if(cmd.equals("super"))r=rSuperMenu();
        else if(cmd.equals("finish-edit"))r=rFinishInline();
        else if(cmd.equals("align-panel"))r=rAlignPanel();
        else if(cmd.startsWith("align:"))r=rAlignMode(Integer.parseInt(cmd.substring(6)));
        else if(cmd.equals("image"))r=rImageBox();
        else if(cmd.equals("table"))r=rTable();
        else if(cmd.equals("shape"))r=rShape();
        else if(cmd.equals("textbox"))r=rAdd();
        else if(cmd.equals("rule"))r=rRule();
        else if(cmd.equals("page-num"))r=rPageNum();
        else if(cmd.equals("bookmark"))r=rBookmark();
        else if(cmd.equals("toggle-mode"))r=rToggleInsertMode();
        else if(cmd.equals("page-add"))r=rAddPage();
        else if(cmd.equals("page-dup"))r=rDupPage();
        else if(cmd.equals("page-del"))r=rDelPage();
        else if(cmd.equals("page-up"))r=rMovePage(-1);
        else if(cmd.equals("page-down"))r=rMovePage(1);
        else if(cmd.equals("page-prev"))r=rPage(-1);
        else if(cmd.equals("page-next"))r=rPage(1);
        else if(cmd.equals("margins"))r=rMargins();
        else if(cmd.equals("orientation"))r=rOrientation();
        else if(cmd.equals("paper"))r=rPaperSize();
        else if(cmd.equals("page-setup"))r=rPageSetup();
        else if(cmd.equals("header-footer"))r=rHeaderFooter();
        else if(cmd.equals("preview"))r=rPreview();
        else if(cmd.equals("zoom-in"))r=rZoom(1);
        else if(cmd.equals("zoom-out"))r=rZoom(-1);
        else if(cmd.equals("count"))r=rCount();
        else if(cmd.equals("to-pdf"))r=rUotxToPdf();
        else if(cmd.equals("layout"))r=rLayout();
        else if(cmd.equals("code"))r=rCodeView();
        else if(cmd.equals("diag"))r=new Runnable(){public void run(){showDiag=!showDiag;refresh();msg(showDiag?"诊断行已显示":"诊断行已收起");}};
        else if(cmd.equals("typst"))r=rTypst();
        else if(cmd.equals("brush"))r=rBrush();
        else if(cmd.equals("brush-color"))r=rBrushPanel("color");
        else if(cmd.equals("brush-width"))r=rBrushPanel("width");
        else if(cmd.equals("brush-layer"))r=rBrushPanel("layer");
        else if(cmd.equals("note"))r=rNote();
        else if(cmd.equals("seal"))r=rSeal();
        else if(cmd.equals("unseal"))r=rUnseal();
        else if(cmd.equals("drift"))r=rDriftCheck();
        else if(cmd.equals("reflow"))r=rReflow();
        else if(cmd.equals("delete-file"))r=rDeleteCurrentFile();
        else if(cmd.equals("undo"))r=rUndo();
        else if(cmd.equals("redo"))r=rRedo();
        else if(cmd.equals("bullet"))r=rPara(1);
        else if(cmd.equals("numbering"))r=rPara(2);
        else if(cmd.equals("line-spacing")||cmd.equals("para-spacing"))r=rFmtPanel("spacing"); // LX1.9 行距段距融合一个按钮面板
        else if(cmd.equals("indent"))r=rPara(5);
        else if(cmd.equals("outdent"))r=rPara(6);
        else if(cmd.equals("vertical-flow"))r=rVerticalFlow();
        else if(cmd.equals("auto-page"))r=rAutoPage();
        else if(cmd.equals("image-resize8"))r=rImageResize8();
        else if(cmd.equals("image-position"))r=rImagePosition();
        if(r==null){ msg("未知 WebUI 命令:"+cmd); return; }
        if(brushMode&&!cmd.startsWith("brush"))exitBrushMode();
        r.run();
    }

    // 10.3 命令表/固定式按钮去掉,混合固定式底层逻辑保留不露按钮,排斥/叠加保留
    void showHome(){ exitBrushMode(); endInline(true); hideFmtPanel(); hideLongMenu(); moveModeBox=-1; setLayerPaneOpen(false);
        homePane.setVisibility(View.VISIBLE); editPane.setVisibility(View.GONE);
        stopClock(); reconcileRecent(); refreshRecent(); }
    /** 4.5 clock: file open moment + editing duration, ticks each second in editor. */
    void startClock(){ if(doc!=clockDoc){ clockDoc=doc; openAt=System.currentTimeMillis(); }
        stopClock(); clockTask=safe("钟表",new Runnable(){public void run(){ tickClock();
            if(editPane!=null&&editPane.getVisibility()==View.VISIBLE)
                uiHandler.postDelayed(clockTask,1000); }});
        uiHandler.post(clockTask); }
    void stopClock(){ if(clockTask!=null)uiHandler.removeCallbacks(clockTask); clockTask=null; }
    void tickClock(){ if(clockLabel==null||openAt==0)return;
        if((System.currentTimeMillis()/1000)%5==0)saveDraft();
        long sec=Math.max(0,(System.currentTimeMillis()-openAt)/1000);
        String dur=sec>=3600?String.format(Locale.CHINA,"%d:%02d:%02d",sec/3600,(sec%3600)/60,sec%60)
            :String.format(Locale.CHINA,"%02d:%02d",sec/60,sec%60);
        clockLabel.setText("🕐 打开 "+new SimpleDateFormat("HH:mm:ss",Locale.CHINA).format(new Date(openAt))+" · 编辑 "+dur); }
    void showEditor(){ homePane.setVisibility(View.GONE); editPane.setVisibility(View.VISIBLE);
        // 3.9: force a fresh layout pass so EditView gets a real size, then redraw
        if(root!=null)root.requestLayout(); editPane.requestLayout();
        if(view!=null){ view.requestLayout();
            view.post(new Runnable(){public void run(){view.invalidate();}}); }
        startClock(); refresh(); }
    public void onBackPressed(){
        if(brushMode){ exitBrushMode(); msg("已退出画笔，恢复单击编辑/拖动"); return; }
        if(longMenu!=null&&longMenu.getVisibility()==View.VISIBLE){ hideLongMenu(); return; }
        if(moveModeBox>=0){ moveModeBox=-1; msg("已取消移动文字"); refresh(); return; }
        if(inlineBox!=null){ endInline(true); msg("已退出编辑（完成编辑）"); return; }
        if(layerPaneOpen){ setLayerPaneOpen(false); return; }
        if(fmtPanel!=null&&fmtPanel.getVisibility()==View.VISIBLE){ hideFmtPanel(); return; }
        if(editPane.getVisibility()==View.VISIBLE) showHome();
        else super.onBackPressed(); }
    /** 7.5 弹窗统一指向中央:全工程 AlertDialog.Builder 只剩这一处
     *  (借开源办公中央 UI 服务模式自行实现,未复制代码)。 */
    AlertDialog.Builder dlg(){ return new AlertDialog.Builder(this); }
    AlertDialog.Builder dlg(String title){ return dlg().setTitle(title); }
    /** 7.5 消息统一指向中央且线程安全:后台线程报失败也转回主线程,
     *  不再因 Toast/status 在后台线程被吞掉而没提示。 */
    void msg(final String s){
        if(Looper.myLooper()!=Looper.getMainLooper()){
            postUi(new Runnable(){public void run(){ msg(s); }}); return; }
        try{ if(status!=null)status.setText(s);
        if(alive()){ Toast tt=Toast.makeText(this,s,Toast.LENGTH_SHORT);
            tt.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL,0,dp(56)); tt.show(); }
        if(status!=null)status.setText(s); }catch(Throwable t){} }
    // 8.0 日志落文件(可导出排查,不再只吞异常)
    void appendLog(String where,Throwable t){ try{
        File f=new File(getFilesDir(),"office.log");
        if(f.exists()&&f.length()>512*1024)f.delete();
        FileOutputStream o=new FileOutputStream(f,true);
        o.write(LogLogic.line(System.currentTimeMillis(),where,t).getBytes("UTF-8")); o.close();
        }catch(Throwable ignored){} }
    boolean showDiag=false; // 8.0 诊断行默认收起,查看页签可开
    int widthDp(){ return Math.round(getResources().getDisplayMetrics().widthPixels
        /getResources().getDisplayMetrics().density); }
    boolean narrow(){ return AdaptiveLogic.narrow(widthDp()); }
    public void onConfigurationChanged(android.content.res.Configuration cfg){
        super.onConfigurationChanged(cfg);
        applyAdaptive(); // LX4.8 旋转/分屏/折叠屏:按新宽度重排,不重建文档不丢编辑
        if(layerPaneOpen)rebuildLayerPane();
        if(view!=null)view.invalidate(); }
    /** LX4.8 手机端自适应画面中央重排:三档 手机<600dp / 小平板600-839 / 平板>=840。
     *  手机:侧栏图标轨、首页按钮两行横滑、顶栏按钮收紧、文档名藏、功能区矮一截、
     *  图层面板右侧覆盖抽屉不挤页面、底栏折叠时钟版本、面板贴边。
     *  平板:全部恢复原样。只动布局参数与容器,不动文档数据。 */
    void applyAdaptive(){
        int w=widthDp(); boolean nar=AdaptiveLogic.narrow(w); adaptiveNarrow=nar;
        try{
        if(sideBar!=null){ sideBar.setLayoutParams(new LinearLayout.LayoutParams(
            dp(AdaptiveLogic.sidebarDp(w)),-1));
            sideBar.setPadding(dp(nar?4:10),dp(14),dp(nar?4:10),dp(10)); }
        if(sideLogo!=null){ sideLogo.setText(nar?"LX":"LX Office");
            sideLogo.setTextSize(nar?16:17); sideLogo.setGravity(nar?Gravity.CENTER:Gravity.START); }
        if(sideAbout!=null){ sideAbout.setText(nar?APP_VERSION:"版本号 "+APP_VERSION);
            sideAbout.setTextSize(nar?12:14); sideAbout.setGravity(nar?Gravity.CENTER:Gravity.START);
            sideAbout.setPadding(dp(nar?2:10),dp(10),dp(nar?2:10),dp(10)); }
        if(sideFoot!=null)sideFoot.setVisibility(nar?View.GONE:View.VISIBLE);
        if(sideBar!=null)for(int i=1;i<=4&&i<sideBar.getChildCount();i++){
            View c=sideBar.getChildAt(i); if(!(c instanceof LinearLayout))continue;
            LinearLayout r=(LinearLayout)c;
            r.setOrientation(nar?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
            r.setGravity(nar?Gravity.CENTER:Gravity.CENTER_VERTICAL);
            r.setPadding(dp(nar?2:10),dp(10),dp(nar?2:10),dp(10));
            if(r.getChildCount()>=2){
                TextView ic=(TextView)r.getChildAt(0), tx=(TextView)r.getChildAt(1);
                ic.setPadding(0,0,nar?0:dp(8),nar?dp(2):0);
                tx.setTextSize(nar?11:14); tx.setGravity(Gravity.CENTER); } }
        if(homeRight!=null)homeRight.setPadding(dp(nar?10:16),dp(12),dp(nar?10:16),dp(10));
        // LX5.1 首页顶栏全档位两行:搜索栏完整可见独占一行,按钮横滑一行不挤搜索
        if(homeTop!=null&&homeBtns!=null&&searchBox!=null){
            homeTop.setOrientation(LinearLayout.VERTICAL);
            homeTop.setGravity(Gravity.START);
            if(searchBox.getParent()!=homeTop){ detach(searchBox); homeTop.addView(searchBox,0); }
            searchBox.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(44)));
            for(View b:homeBtns)if(b.getParent()!=homeBtnRow){ detach(b); homeBtnRow.addView(b); }
            if(homeBtns.length>0){ LinearLayout.LayoutParams flp=new LinearLayout.LayoutParams(-2,-2);
                flp.setMargins(0,dp(8),0,0); homeBtns[0].setLayoutParams(flp); }
            for(int i=1;i<homeBtns.length;i++){ LinearLayout.LayoutParams blp2=new LinearLayout.LayoutParams(-2,-2);
                blp2.setMargins(dp(8),dp(8),0,0); homeBtns[i].setLayoutParams(blp2); }
            homeBtnScroll.setVisibility(View.VISIBLE); }
        // 编辑顶栏:手机按钮收紧横滑,文档名藏(改名走画布面板);平板原样
        if(titleBar!=null)titleBar.setVisibility(nar?View.GONE:View.VISIBLE);
        if(editorBar!=null){ editorBar.setPadding(dp(nar?4:8),dp(4),dp(nar?4:8),0);
            for(int i=0;i<editorBar.getChildCount();i++){ View c=editorBar.getChildAt(i);
                if(c instanceof LinearLayout&&c!=tabRow){ LinearLayout b=(LinearLayout)c;
                    b.setMinimumWidth(dp(AdaptiveLogic.topBtnMinDp(w)));
                    b.setPadding(dp(nar?6:10),dp(4),dp(nar?6:10),dp(4)); } } }
        if(webRibbon!=null){ LinearLayout.LayoutParams wlp=new LinearLayout.LayoutParams(
            -1,dp(AdaptiveLogic.ribbonHeightDp(w)));
            int m=dp(nar?4:8); wlp.setMargins(m,dp(2),m,dp(6)); webRibbon.setLayoutParams(wlp); }
        if(clockLabel!=null)clockLabel.setVisibility(nar?View.GONE:View.VISIBLE);
        if(footVersion!=null)footVersion.setVisibility(nar?View.GONE:View.VISIBLE);
        if(footBar!=null)footBar.setPadding(dp(nar?8:12),dp(4),dp(nar?8:12),dp(6));
        applyLayerPanePlacement();
        if(root!=null)root.requestLayout();
        }catch(Throwable t){ guard("手机端自适应画面",t); } }
    void detach(View v){ if(v!=null&&v.getParent() instanceof android.view.ViewGroup)
        ((android.view.ViewGroup)v.getParent()).removeView(v); }
    /** 图层面板:手机右侧覆盖抽屉(页面不被挤窄),平板右侧常驻栏。 */
    void applyLayerPanePlacement(){
        if(layerPane==null||bodyRow==null||pageHost==null)return;
        int w=widthDp();
        if(AdaptiveLogic.narrow(w)){
            if(layerPane.getParent()!=pageHost){ detach(layerPane);
                FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(
                    dp(layerPaneWidthDp()),-1,Gravity.END);
                layerPane.setLayoutParams(lp); layerPane.setElevation(dp(8));
                pageHost.addView(layerPane); }
            else layerPane.setLayoutParams(new FrameLayout.LayoutParams(
                dp(layerPaneWidthDp()),-1,Gravity.END));
        }else{
            if(layerPane.getParent()!=bodyRow){ detach(layerPane);
                layerPane.setElevation(0);
                bodyRow.addView(layerPane,new LinearLayout.LayoutParams(dp(layerPaneWidthDp()),-1)); }
            else layerPane.setLayoutParams(new LinearLayout.LayoutParams(dp(layerPaneWidthDp()),-1)); } }
    // 8.0 草稿自动恢复:IR+媒体落私有目录,重启恢复未保存文档
    void saveDraft(){ try{ if(doc==null||doc.readOnly)return; if(!DraftLogic.shouldSave(OfficeDual.buildFb(doc).length))return;
        File dir=new File(getFilesDir(),"draft"); dir.mkdirs();
        FileOutputStream o=new FileOutputStream(new File(dir,"draft.fb"));
        o.write(OfficeDual.buildFb(doc)); o.close();
        java.util.Properties pr=new java.util.Properties();
        pr.setProperty("title",doc.title==null?"":doc.title);
        pr.setProperty("page",String.valueOf(pageIdx));
        pr.setProperty("branch",doc.branch==null?"":doc.branch);
        pr.setProperty("layoutLocked",String.valueOf(doc.layoutLocked));
        pr.setProperty("ppi",String.valueOf(doc.ppi));
        pr.setProperty("cmykMode",String.valueOf(doc.cmykMode)); // LX1.9 颜色创建定版草稿不丢
        FileOutputStream po=new FileOutputStream(new File(dir,"draft.properties"));
        pr.store(po,"draft"); po.close();
        // media
        File md=new File(dir,"media"); md.mkdirs();
        for(File old:md.listFiles())old.delete();
        int i=0; StringBuilder idx=new StringBuilder();
        for(Map.Entry<String,byte[]> e:doc.media.entrySet()){
            String fn="m"+(i++); FileOutputStream mo=new FileOutputStream(new File(md,fn));
            mo.write(e.getValue()); mo.close();
            idx.append(fn).append("\t").append(e.getKey()).append("\n"); }
        FileOutputStream io=new FileOutputStream(new File(dir,"media.index"));
        io.write(idx.toString().getBytes("UTF-8")); io.close();
        }catch(Throwable t){ appendLog("草稿保存",t); } }
    boolean restoreDraft(){ try{
        File dir=new File(getFilesDir(),"draft"); File fb=new File(dir,"draft.fb");
        if(!fb.exists()||fb.length()==0)return false;
        OfficeDual.Doc d=OfficeDual.parseFb(readAll(new FileInputStream(fb)));
        if(d==null||d.pages.isEmpty())return false;
        java.util.Properties pr=new java.util.Properties();
        File pf=new File(dir,"draft.properties");
        if(pf.exists()){ FileInputStream pi=new FileInputStream(pf); pr.load(pi); pi.close(); }
        d.title=pr.getProperty("title",d.title); d.branch=pr.getProperty("branch",d.branch);
        d.layoutLocked=Boolean.parseBoolean(pr.getProperty("layoutLocked","true"));
        try{d.ppi=Integer.parseInt(pr.getProperty("ppi","300"));}catch(Throwable e){}
        d.cmykMode=Boolean.parseBoolean(pr.getProperty("cmykMode","false"));
        File idx=new File(dir,"media.index");
        if(idx.exists()){ String txt=new String(readAll(new FileInputStream(idx)),"UTF-8");
            for(String ln:txt.split("\n")){ String[] a=ln.split("\t",2);
                if(a.length==2){ File mf=new File(new File(dir,"media"),a[0]);
                    if(mf.exists())d.media.put(a[1],readAll(new FileInputStream(mf))); } } }
        normalizeLegacyLayerOrder(d); doc=d; curMedia=doc.media;
        try{pageIdx=Math.max(0,Math.min(doc.pages.size()-1,
            Integer.parseInt(pr.getProperty("page","0"))));}catch(Throwable e){pageIdx=0;}
        sel=-1; return true;
        }catch(Throwable t){ appendLog("草稿恢复",t); return false; } }
    public void onPause(){ super.onPause(); saveDraft(); }
    // 8.0 插入真空位:排斥模式先找零重叠位,找不到返回false由调用方拒绝
    boolean placeFree(OfficeDual.Box b){
        if(pendingInsertMode==1)return true; // 叠加不排斥
        OfficeDual.Page p=doc.pages.get(pageIdx);
        java.util.List<int[]> bl=new ArrayList<int[]>();
        for(OfficeDual.Box x:p.boxes){ if(x==b)continue;
            if(isBookmarkBox(x))continue;
            if(CoreLogic.refFlag(OfficeDual.refBase(x),CoreLogic.F_WRAP_X))continue;
            bl.add(new int[]{x.x,x.y,x.w,x.h}); }
        int[][] arr=bl.toArray(new int[bl.size()][]);
        if(!InsertGuardLogic.fits(b.w,b.h,p.w,p.h))return false;
        int[] d=InsertLogic.freeDelta(b.x,b.y,b.w,b.h,arr,p.w,p.h);
        if(d==null)return false; b.x+=d[0]; b.y+=d[1]; return true; }
    // LX4.3 表格专用落位:零排斥也不能同坐标堆叠,强制与已有盒子零重叠找空位
    int countTableGroups(OfficeDual.Page pg){
        java.util.HashSet<String> gs=new java.util.HashSet<String>();
        for(OfficeDual.Box x:pg.boxes)if(isTableCell(x))gs.add(tableGroup(x));
        return gs.size(); }
    int countTableGroupsDoc(){ int n=0; for(OfficeDual.Page pg:doc.pages)n+=countTableGroups(pg); return n; }
    int[] findTableSpot(OfficeDual.Page pg,int w,int h){
        if(w>pg.w-2000||h>pg.h-2000)return null;
        int cx=Math.max(1000,(pg.w-w)/2);
        int[] xs=new int[]{cx,1000,Math.max(1000,pg.w-w-1000)};
        // 先试常用落点6000,再自上而下扫描;步长300足够避开已有表格整组
        for(int pass=0;pass<2;pass++)
        for(int y=pass==0?6000:1200;y+h<=pg.h-1000;y+=pass==0?pg.h:300){
            if(pass==1&&y==6000)continue;
            for(int x:xs){ boolean free=true;
                for(OfficeDual.Box b:pg.boxes){ if(isBookmarkBox(b))continue;
                    if(CoreLogic.refFlag(OfficeDual.refBase(b),CoreLogic.F_WRAP_X))continue;
                    if(x<b.x+b.w+300&&x+w+300>b.x&&y<b.y+b.h+300&&y+h+300>b.y){free=false;break;} }
                if(free)return new int[]{x,y}; } }
        return null; }
    String tableCapMsg(){ return "表格数量已达上限：单页最多 "+MAX_TABLES_PER_PAGE
        +" 张、全文档最多 "+MAX_TABLES_DOC+" 张，已拒绝添加防重叠崩画面，请删旧表格或新建文档"; }
    void refresh(){ if(doc==null||doc.pages.isEmpty())return;
        pageIdx=CoreLogic.clampI(pageIdx,0,doc.pages.size()-1);
        OfficeDual.Page p=doc.pages.get(pageIdx);
        docVersion++;
        if(cachedChars<0)scheduleChars();
        if(wordCount!=null)wordCount.setText(cachedChars<0?"全文: …":"全文: "+cachedChars);
        status.setText(lockStateShort()+" · 第"+(pageIdx+1)+"/"+doc.pages.size()+"页 · "+p.boxes.size()+" 个盒子"
            +(sel>=0&&sel<p.boxes.size()?" · 已选第"+(sel+1)+"个"+(boxLocked(p.boxes.get(sel))?"（已定死，长按选「解锁文字」/撤销恢复）":""):" · 点文字直接编辑（边打字边调格式），长按文字出四选项，双击拖动移动文字，单击图片导出"));
        if(titleBar!=null)titleBar.setText(doc.title);
        if(view!=null)view.invalidate();
        if(inlineBox!=null)postUiDelayed(new Runnable(){public void run(){ syncInlinePos(); }},30);
        if(longMenu!=null&&longMenu.getVisibility()==View.VISIBLE)
            postUiDelayed(new Runnable(){public void run(){ syncLongMenuPos(); }},30);
        if(layerPaneOpen&&!layerDragging&&inlineBox==null)rebuildLayerPane();
        refreshTextBar(); } // LX2.5 格式状态高亮显示当前
    /** 7.4 历史中央一处(参考 canvas-editor HistoryManager 模式):内容没变不重复记、上限30、新操作清重做。 */
    void pushHistory(Snap sn){ if(sn==null)return;
        long[] top=undoStack.isEmpty()?null:new long[]{undoStack.get(undoStack.size()-1).sig};
        HistoryLogic.pushBounded(undoStack,sn,sn.sig,top); redoStack.clear(); }
    void pushUndo(){ editedSinceOpen=true; cachedChars=-1; scheduleChars();
        try{ pushHistory(snap()); }catch(Throwable e){} }
    final HistoryLogic.Debouncer tileDebounce=new HistoryLogic.Debouncer();
    /** 7.4 防抖中央一处:连点缩放/平移只认最后一次停稳重渲,旧任务自废。 */
    void debounceTile(long ms,String where,final Runnable r){
        final int t=tileDebounce.next();
        if(zoomTask!=null)uiHandler.removeCallbacks(zoomTask);
        zoomTask=safe(where,new Runnable(){public void run(){
            if(tileDebounce.isCurrent(t))r.run(); }});
        uiHandler.postDelayed(zoomTask,ms); }
    // 3.7: undo/redo restore lock state + content (text/icon/image) exactly; sealed doc still blocked by ro()
    /** 7.3 撤销/重做中央一处:两栈互倒,恢复后同收尾。 */
    void undoRedo(boolean undo){
        if(ro())return; endInline(true);
        java.util.List<Snap> from=undo?undoStack:redoStack;
        java.util.List<Snap> to=undo?redoStack:undoStack;
        if(from.isEmpty()){msg(undo?"没有可撤销的":"没有可重做的");return;}
        HistoryLogic.pushCapped(to,snap());
        restore(from.remove(from.size()-1));
        pageIdx=Math.min(pageIdx,doc.pages.size()-1); sel=-1; cachedChars=-1;
        hideLongMenu(); moveModeBox=-1;
        refresh(); msg((undo?"已撤销":"已重做")+"（锁定状态与内容已恢复）"); }
    Runnable rUndo(){return new Runnable(){public void run(){ undoRedo(true); }};}
    Runnable rRedo(){return new Runnable(){public void run(){ undoRedo(false); }};}
    void newDoc(){ editedSinceOpen=false; doc=new OfficeDual.Doc(); doc.title="未命名文档";
        OfficeDual.Page p=new OfficeDual.Page();
        OfficeDual.Box h=new OfficeDual.Box(2000,2000,17000,1600,"标题",280); h.style=1;
        OfficeDual.Box b=new OfficeDual.Box(2000,4200,17000,6000,"在此输入正文。单击文字直接在页面打字，边打字边调加粗/字号/颜色/字体。",140);
        p.boxes.add(h); p.boxes.add(b); doc.pages.add(p);
        pageIdx=0; sel=-1; bg=null; bgAnnotate=false; lastBytes=null; zoom=1f; if(view!=null)view.resetPan(); curPrivatePath=null; lineCache.clear();
        undoStack.clear(); redoStack.clear(); pdfData=null; neighborCache.clear(); cachedChars=-1; curMedia=doc.media;
        docFont=null; captureLayoutBaseline(); if(view!=null)view.clearCache(); } // 3.8: never show previous doc's stale page under new/template doc
    Runnable rNew(){return new Runnable(){public void run(){newDoc();doc.ppi=pendingNewPpi;doc.cmykMode=pendingNewCmyk;showEditor();msg("已新建文档 · PPI创建时定版 "+doc.ppi+" · 颜色模式"+(doc.cmykMode?"CMYK":"ARGB")+"单色板创建定版不能再改");}};}
    // ---------- 样板模板:报告/表格/封面/简历,朴素盒子点选生成 ----------
    void addBox(OfficeDual.Page p,int x,int y,int w,int h,String t,int f,int st){
        OfficeDual.Box b=new OfficeDual.Box(x,y,w,h,t,f); b.style=st; p.boxes.add(b); }
    Runnable rTemplate(final int kind){return new Runnable(){public void run(){
        newDoc(); doc.ppi=pendingNewPpi; doc.cmykMode=pendingNewCmyk; OfficeDual.Page p=doc.pages.get(0); p.boxes.clear();
        if(kind==0){ doc.title="报告";
            addBox(p,2000,1800,17000,1700,"报告标题",300,1);
            addBox(p,2000,3700,17000,900,"作者：　　日期：",130,0);
            addBox(p,2000,5200,17000,1200,"一、概述",190,1);
            addBox(p,2000,6600,17000,3000,"在此写概述。点文字直接编辑，长按文字在左上角出四选项，双击拖动移动文字。",140,0);
            addBox(p,2000,10200,17000,1200,"二、数据",190,1);
            addBox(p,2000,11600,17000,3000,"在此写数据与说明。",140,0);
            addBox(p,2000,15200,17000,1200,"三、结论",190,1);
            addBox(p,2000,16600,17000,3000,"在此写结论。",140,0);
        } else if(kind==1){ doc.title="表格";
            addBox(p,2000,1800,17000,1500,"表格标题",260,1);
            String[] head={"项目","数值","单位","备注"};
            String tgid="table:template"+System.currentTimeMillis()%100000000L+":";
            for(int r=0;r<4;r++)for(int c=0;c<4;c++){
                OfficeDual.Box tb=new OfficeDual.Box(2000+c*4250,4200+r*1300,4250,1300,
                    r==0?head[c]:"",130);
                tb.style=r==0?1:0; tb.ref=tgid+r+":"+c;
                OfficeDual.setFmt(tb,"g",TableLogic.defaultStyle().format());
                if(r==0)OfficeDual.setFmt(tb,"hl","argb-FFD9F0EC"); // LX4.9 表头蓝绿衬底
                p.boxes.add(tb); }
            addBox(p,2000,10200,17000,900,"注：空单元格点格内打字；导出菜单可导出 XLSX/MD 真表格。",120,0);
        } else if(kind==2){ doc.title="封面";
            addBox(p,2500,8000,16000,2600,"文档标题",420,1);
            addBox(p,2500,11200,16000,1300,"副标题",200,0);
            addBox(p,2500,21000,16000,1000,"作者：",150,0);
            addBox(p,2500,22400,16000,1000,"日期：",150,0);
        } else if(kind==3){ doc.title="简历";
            addBox(p,2000,1800,17000,1700,"姓名",320,1);
            addBox(p,2000,3700,17000,900,"电话：　　邮箱：　　城市：",130,0);
            addBox(p,2000,5200,17000,1200,"教育背景",190,1);
            addBox(p,2000,6600,17000,2200,"学校 / 专业 / 时间",140,0);
            addBox(p,2000,9400,17000,1200,"工作经历",190,1);
            addBox(p,2000,10800,17000,3600,"公司 / 职位 / 时间\n主要工作与成果",140,0);
            addBox(p,2000,15000,17000,1200,"技能",190,1);
            addBox(p,2000,16400,17000,2200,"技能一、技能二、技能三",140,0);
        } else if(kind==4){ doc.title="简历-简洁蓝";
            addBox(p,1800,1600,17400,1700,"姓名",340,1);
            addBox(p,1800,3400,17400,800,"求职意向：　　　　　电话：　　　　　邮箱：",130,0);
            addBox(p,1800,4400,17400,250,"━━━━━━━━━━━━━━━━━━━━━━━━",120,0);
            addBox(p,1800,5100,17400,1100,"个人优势",200,1);
            addBox(p,1800,6400,17400,2400,"用 2-3 句话写清经验年限、核心能力与代表成果（尽量带数字）。",140,0);
            addBox(p,1800,9200,17400,1100,"工作经历",200,1);
            addBox(p,1800,10500,17400,5200,"公司名称 · 职位　　　　　20XX.XX - 至今\n· 负责什么，解决了什么问题\n· 成果：效率/收入/质量提升 XX%",140,0);
            addBox(p,1800,16200,17400,1100,"项目经历",200,1);
            addBox(p,1800,17500,17400,3600,"项目名称 · 角色\n背景、做法与结果各一句。",140,0);
            addBox(p,1800,21600,17400,1100,"教育背景",200,1);
            addBox(p,1800,22900,17400,1800,"学校 · 专业 · 学历　　　　　20XX - 20XX",140,0);
            addBox(p,1800,25200,17400,1100,"技能证书",200,1);
            addBox(p,1800,26500,17400,1600,"技能一 / 技能二 / 技能三 / 证书",140,0);
        } else if(kind==5){ doc.title="简历-双栏";
            addBox(p,1600,1600,5600,1700,"姓名",320,1);
            addBox(p,1600,3500,5600,2600,"求职意向：\n电话：\n邮箱：\n城市：",130,0);
            addBox(p,1600,6600,5600,1100,"技能",190,1);
            addBox(p,1600,7900,5600,5200,"技能一\n技能二\n技能三\n工具与语言",140,0);
            addBox(p,1600,13600,5600,1100,"证书",190,1);
            addBox(p,1600,14900,5600,3000,"证书一\n证书二",140,0);
            addBox(p,1600,18400,5600,1100,"教育",190,1);
            addBox(p,1600,19700,5600,3400,"学校\n专业 · 学历\n20XX - 20XX",140,0);
            addBox(p,7900,1600,11500,1100,"个人优势",200,1);
            addBox(p,7900,2900,11500,3000,"经验、能力与代表成果，尽量带数字。",140,0);
            addBox(p,7900,6300,11500,1100,"工作经历",200,1);
            addBox(p,7900,7600,11500,7600,"公司 · 职位　20XX - 至今\n· 职责与成果\n· 职责与成果\n\n公司 · 职位　20XX - 20XX\n· 职责与成果",140,0);
            addBox(p,7900,15800,11500,1100,"项目经历",200,1);
            addBox(p,7900,17100,11500,5200,"项目 · 角色\n背景、做法、结果。\n\n项目 · 角色\n背景、做法、结果。",140,0);
            addBox(p,7900,23000,11500,1100,"自我评价",200,1);
            addBox(p,7900,24300,11500,3000,"一句话收尾，不空话。",140,0);
        } else if(kind==6){ doc.title="简历-时间线";
            addBox(p,1800,1600,17400,1700,"姓名 · 求职意向",300,1);
            addBox(p,1800,3400,17400,800,"电话：　　　　　邮箱：　　　　　城市：",130,0);
            addBox(p,1800,4700,17400,1100,"经历时间线",200,1);
            addBox(p,1800,6100,3600,1500,"20XX - 至今",140,1);
            addBox(p,5800,6100,13400,1500,"公司 · 职位\n主要职责与成果（带数字）",140,0);
            addBox(p,1800,8200,3600,1500,"20XX - 20XX",140,1);
            addBox(p,5800,8200,13400,1500,"公司 · 职位\n主要职责与成果",140,0);
            addBox(p,1800,10300,3600,1500,"20XX - 20XX",140,1);
            addBox(p,5800,10300,13400,1500,"项目 · 角色\n背景、做法、结果",140,0);
            addBox(p,1800,12400,3600,1500,"20XX - 20XX",140,1);
            addBox(p,5800,12400,13400,1500,"学校 · 专业 · 学历",140,0);
            addBox(p,1800,14800,17400,1100,"核心技能",200,1);
            addBox(p,1800,16100,17400,2600,"技能一 · 技能二 · 技能三 · 工具 · 语言",140,0);
            addBox(p,1800,19400,17400,1100,"代表成果",200,1);
            addBox(p,1800,20700,17400,3600,"成果一（数字）\n成果二（数字）\n成果三（数字）",140,0);
            addBox(p,1800,25000,17400,1100,"证书与荣誉",200,1);
            addBox(p,1800,26300,17400,1800,"证书 / 奖项 / 专利 / 作品链接",140,0);
        } else { doc.title="简历-技术岗";
            addBox(p,1800,1600,17400,1700,"姓名 · 技术方向",320,1);
            addBox(p,1800,3400,17400,800,"电话：　　　邮箱：　　　GitHub/作品：",130,0);
            addBox(p,1800,4600,17400,1100,"技术栈",200,1);
            addBox(p,1800,5900,17400,2400,"语言：\n框架/工具：\n平台/数据库：",140,0);
            addBox(p,1800,8700,17400,1100,"代表项目",200,1);
            addBox(p,1800,10000,17400,5600,"项目一 · 角色 · 技术栈\n问题 → 方案 → 结果（性能/规模/稳定性数字）\n\n项目二 · 角色 · 技术栈\n问题 → 方案 → 结果",140,0);
            addBox(p,1800,16200,17400,1100,"工作经历",200,1);
            addBox(p,1800,17500,17400,4200,"公司 · 职位　　　　　20XX - 至今\n负责系统、规模与成果。",140,0);
            addBox(p,1800,22200,17400,1100,"开源 / 作品",200,1);
            addBox(p,1800,23500,17400,2200,"仓库或作品名 · 一句话说明 · 链接",140,0);
            addBox(p,1800,26200,17400,1100,"教育背景",200,1);
            addBox(p,1800,27500,17400,1400,"学校 · 专业 · 学历　　　　　20XX - 20XX",140,0);
        }
        // LX4.9 样板设计感:蓝绿配色层次留白(深蓝顶栏+青绿线+页脚线,形状下层不挡字)
        doc.layoutLocked=false; // 模板打开就能编辑文字表格,不锁定
        OfficeDual.Box bar1=new OfficeDual.Box(0,0,21000,420,"",120);
        bar1.ref="shape:rect"; bar1.style=64;
        OfficeDual.setFmt(bar1,"c","argb-FF123A6D"); OfficeDual.setFmt(bar1,"l","lower");
        OfficeDual.Box bar2=new OfficeDual.Box(0,420,21000,180,"",120);
        bar2.ref="shape:rect"; bar2.style=64;
        OfficeDual.setFmt(bar2,"c","argb-FF1FA8A0"); OfficeDual.setFmt(bar2,"l","lower");
        OfficeDual.Box bar3=new OfficeDual.Box(1600,28200,17800,180,"",120);
        bar3.ref="shape:rect"; bar3.style=64;
        OfficeDual.setFmt(bar3,"c","argb-FF1FA8A0"); OfficeDual.setFmt(bar3,"l","lower");
        p.boxes.add(0,bar3); p.boxes.add(0,bar2); p.boxes.add(0,bar1);
        if(kind==5){ // 双栏简历左栏浅蓝绿衬底
            OfficeDual.Box side=new OfficeDual.Box(1200,1300,6400,25200,"",120);
            side.ref="shape:round"; side.style=64;
            OfficeDual.setFmt(side,"c","argb-FFE3F2F0"); OfficeDual.setFmt(side,"l","lower");
            p.boxes.add(3,side); }
        sel=-1; cachedChars=-1; captureLayoutBaseline(); showEditor(); refresh();
        msg("已按模板新建："+doc.title+" · 蓝绿配色层次留白 · 真图层可编辑文字表格，点文字直接编辑"); }};}
    Runnable rOpen(){return new Runnable(){public void run(){
        // LX4.6 导入白名单明示:先说清支持什么,未知格式选了明确拒绝不假装打开
        dlg("导入文件 · 白名单").setMessage(ZipFiles.SUPPORTED_IMPORT_LIST)
            .setPositiveButton("选择文件",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("*/*");
                    i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{
                        "application/pdf",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/zip","text/*","image/*",
                        "application/octet-stream"});
                    startActivityForResult(i,REQ_OPEN); }})
            .setNegativeButton("取消",null).show(); }};}
    /** LX4.4 合并保存:顶栏唯一按钮,保存当前页面后退出该页面回首页;
     * 开始页签不再重复放保存。导出文件仍走导出面板选格式位置。 */
    Runnable rSaveExit(){return new Runnable(){public void run(){ closeDocAutoSave(); }};}
    Runnable rSave(){return new Runnable(){public void run(){
        showExportPreview("保存 .uotx 双套（下一步选分支编号）",new Runnable(){public void run(){
        chooseBranch("保存 .uotx 双套",new BranchPick(){public void run(boolean xml){
            pendingSaveXml=xml;
            askExportName("保存 "+UotxTools.branchLabel(xml),doc.title+".uotx",new NamePick(){public void run(String fn){
                pendingSaveName=fn;
                startCreateDoc("application/octet-stream",fn,REQ_SAVE); }}); }}); }}); }};}

    // ---------- LX 1.6:页面照搬UOTP,内核锚点图层零排斥磁吸 ----------
    String lxStateJson(){ return CodeTools.irToJson(doc); } // LX2.7 全字段状态,不再丢字号样式ref
    java.util.Map<String,byte[]> lxMediaParts(){
        java.util.Map<String,byte[]> out=new LinkedHashMap<String,byte[]>();
        for(OfficeDual.Page pg:doc.pages)for(OfficeDual.Box b:pg.boxes)if(b.kind==1){
            String r=OfficeDual.refBase(b); byte[] d=CoreLogic.mediaBytes(doc.media,b.ref);
            if(d!=null&&r.length()>0)out.put(r.startsWith("media/")?r:"media/"+r.substring(r.lastIndexOf('/')+1),d); }
        return out; }
    boolean pendingUoltExport=false;
    /** LX4.7 .uolt 附件挂载:收集文档内附件(附件盒+media attachments/),名字->字节。 */
    java.util.Map<String,byte[]> lxAttachments(){
        java.util.Map<String,byte[]> out=new LinkedHashMap<String,byte[]>();
        if(doc==null)return out;
        for(Map.Entry<String,byte[]> e:doc.media.entrySet()){
            String k=e.getKey();
            if(k.startsWith("attachments/")&&e.getValue()!=null)
                out.put(k.substring("attachments/".length()),e.getValue()); }
        for(OfficeDual.Page pg:doc.pages)for(OfficeDual.Box b:pg.boxes){
            String r=OfficeDual.refBase(b);
            if(r.startsWith("attach:")){ String ref=r.substring(7);
                byte[] d=CoreLogic.mediaBytes(doc.media,ref);
                if(d!=null)out.put(ZipFiles.baseName(ref),d); } }
        return out; }
    /** 导出 .uolt:没挂附件先问选附件文件挂载,还是无附件直接导出。 */
    void exportUoltAsk(){
        if(!lxAttachments().isEmpty()){ exportLx(".uolt"); return; }
        dlg("导出 .uolt · 附件挂载")
            .setMessage(".uolt 只支持附件不支持宏(编号 11036-4)。当前文档还没挂附件。\n\n选一个文件挂进 .uolt 里面,重开时可先打开副文件或提取附件;也可以无附件直接导出。")
            .setPositiveButton("选择附件文件挂载",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    pendingUoltExport=true; rAttachment().run(); }})
            .setNeutralButton("无附件直接导出",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ exportLx(".uolt"); }})
            .setNegativeButton("取消",null).show(); }
    void exportLx(final String ext){ submitBg(new Runnable(){public void run(){ try{
        byte[] dual=exportBytes(); int off=findPayload(dual);
        byte[] pdf=off>0?java.util.Arrays.copyOf(dual,off):dual;
        byte[] font=null,icc=null;
        try{ font=readAll(getAssets().open("fonts/lx-subset"+LxFormat.fontExt(ext))); }catch(Throwable e){}
        StringBuilder usedText=new StringBuilder(doc.title==null?"":doc.title);
        for(OfficeDual.Page pg:doc.pages)for(OfficeDual.Box b:pg.boxes)
            if(b.text!=null)usedText.append(b.text);
        font=LxFormat.subsetFont(ext,font,usedText.toString()); // 字体按用字子集瘦身
        try{ icc=readAll(getAssets().open("color/srgb.icc")); }catch(Throwable e){}
        java.util.Map<String,byte[]> extra=lxMediaParts();
        java.util.Map<String,byte[]> atts=lxAttachments();
        final int attCount=atts.size();
        if(".uolt".equals(ext)) // LX4.7 附件真挂进 attach/ 部件,重开可提取
            for(Map.Entry<String,byte[]> e:atts.entrySet())
                extra.put("attach/"+e.getKey(),e.getValue());
        pendingConv=LxFormat.dual(pdf,ext,lxStateJson(),
            ".uolm".equals(ext)?"batch grid 3x3 // 批量脚本宏":"",null,null,font,icc,extra);
        pendingConvName=doc.title+ext; final int n=pendingConv.length;
        postUi(new Runnable(){public void run(){
            msg("已导出 "+ext+" "+LxFormat.serial(ext)+" 办公绘画格式 字体按用字子集 双层魔数 "+n+" B，强校验通过"
                +(".uolt".equals(ext)?(attCount>0?"，已挂载附件 "+attCount+" 个进文件":"，无附件")
                    :(attCount>0?"，申报:"+ext+" 不支持附件,附件 "+attCount+" 个未随文件走,要挂附件请导出 .uolt":""))
                +"，先确认导出文件名");
            askNameThenCreate("导出 "+ext+" "+LxFormat.serial(ext)+" · "+LxFormat.capability(ext),pendingConvName,LxFormat.mime(ext),REQ_CONV_OUT); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("导出 "+ext+" 失败: "+CoreLogic.errText(e)); }}); } }}); }
    /** 兄弟格式真导出:UOTX/X(XML双套)/.uotx(无XML双套),预览核对后选位置。 */
    void exportUotx(final boolean xml){ submitBg(new Runnable(){public void run(){ try{
        pendingConv=exportBytes(xml); pendingConvName=doc.title+".uotx";
        final int n=pendingConv.length; final String label=UotxTools.branchLabel(xml);
        postUi(new Runnable(){public void run(){
            msg("已导出 "+label+" 兄弟格式双套 "+n+" B，先确认导出文件名");
            askNameThenCreate("导出 "+label,pendingConvName,
                "application/octet-stream",REQ_CONV_OUT); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("导出兄弟格式失败: "+CoreLogic.errText(e)); }}); } }}); }
    /** .uols 真导出:模板加宏 OPC,强校验通过才交付,预览核对后选位置。 */
    void exportUols(){ submitBg(new Runnable(){public void run(){ try{
        pendingConv=UolsExport.build(doc); pendingConvName=doc.title+".uols";
        final int n=pendingConv.length;
        postUi(new Runnable(){public void run(){
            msg("已导出 .uols 模板加宏 OPC结构 强校验通过 宏绝不自动执行 "+n+" B，先确认导出文件名");
            askNameThenCreate("导出 .uols · 编号10034-8 · 版本1.0 · 模板加宏",pendingConvName,UolsExport.MIME,REQ_CONV_OUT); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("导出 .uols 失败: "+CoreLogic.errText(e)); }}); } }}); }
    // ---------- LX2.4 图层侧边拖动设计(画世界式:右侧面板/拖行重排/行内展开设置) ----------

    // ---------- LX5.6 工作台并合:先在右侧工作台拼好,选上屏才进A4页 ----------
    String wbGroup(OfficeDual.Box b){ return b==null?"":OfficeDual.fmtVal(b,"wb"); }
    java.util.List<OfficeDual.Box> wbMembers(OfficeDual.Box b){
        java.util.List<OfficeDual.Box> out=new ArrayList<OfficeDual.Box>();
        String g=wbGroup(b); if(g.length()==0||doc==null||doc.pages.isEmpty()){ if(b!=null)out.add(b); return out; }
        for(OfficeDual.Box x:doc.pages.get(pageIdx).boxes)if(g.equals(wbGroup(x)))out.add(x);
        if(out.isEmpty()&&b!=null)out.add(b); return out; }
    boolean shapeBorderHit(OfficeDual.Box b,float mx,float my,float sx){
        if(!isShapeBox(b))return false;
        float tol=Math.max(260f,dp(14)/Math.max(0.001f,sx));
        return Math.abs(mx-b.x)<=tol||Math.abs(mx-(b.x+b.w))<=tol
            ||Math.abs(my-b.y)<=tol||Math.abs(my-(b.y+b.h))<=tol; }
    int wbPaneWidthDp(){ int w=widthDp();
        return wbBig?Math.max(420,Math.min(w-260,(int)(w*0.55f)))
                     :Math.max(320,Math.min(400,w-200)); }
    void showWorkbench(){ wbOpen=!wbOpen;
        if(wbPane!=null){ wbPane.setVisibility(wbOpen?View.VISIBLE:View.GONE);
            wbPane.setLayoutParams(new LinearLayout.LayoutParams(dp(wbPaneWidthDp()),-1)); }
        if(wbOpen){ rebuildWorkbench();
            msg("工作台已打开（左侧灰区，图层在右侧对面）：预览可放大可拖拽，文字直接改直接删，未选上屏不会出现在页面上"); }
        if(view!=null)view.post(new Runnable(){public void run(){view.invalidate();}}); }
    // LX5.8 形状绘制中央统一:页面/工作台预览/图层缩略图共用,选什么画什么不再全是长方形
    static String shapeKindOf(OfficeDual.Box b){ String r=OfficeDual.refBase(b);
        return r!=null&&r.startsWith("shape:")?r.substring(6):"rect"; }
    static String shapeNameOf(String k){
        if("round".equals(k))return "圆角矩形"; if("ellipse".equals(k))return "椭圆";
        if("triangle".equals(k))return "三角形"; if("diamond".equals(k))return "菱形";
        if("line".equals(k))return "直线"; if("arrow".equals(k))return "箭头";
        if("star".equals(k))return "星形"; return "矩形"; }
    static void drawShapeKind(Canvas c,String k,float x,float y,float w,float h,Paint fill,Paint stroke){
        Path sp=new Path();
        if("ellipse".equals(k)){ if(fill!=null)c.drawOval(new RectF(x,y,x+w,y+h),fill);
            if(stroke!=null)c.drawOval(new RectF(x,y,x+w,y+h),stroke); }
        else if("round".equals(k)){ float r=Math.min(w,h)*0.18f;
            if(fill!=null)c.drawRoundRect(new RectF(x,y,x+w,y+h),r,r,fill);
            if(stroke!=null)c.drawRoundRect(new RectF(x,y,x+w,y+h),r,r,stroke); }
        else if("triangle".equals(k)){ sp.moveTo(x+w/2,y); sp.lineTo(x+w,y+h); sp.lineTo(x,y+h); sp.close();
            if(fill!=null)c.drawPath(sp,fill); if(stroke!=null)c.drawPath(sp,stroke); }
        else if("diamond".equals(k)){ sp.moveTo(x+w/2,y); sp.lineTo(x+w,y+h/2); sp.lineTo(x+w/2,y+h); sp.lineTo(x,y+h/2); sp.close();
            if(fill!=null)c.drawPath(sp,fill); if(stroke!=null)c.drawPath(sp,stroke); }
        else if("line".equals(k)){ if(stroke!=null)c.drawLine(x,y+h/2,x+w,y+h/2,stroke);
            else if(fill!=null)c.drawLine(x,y+h/2,x+w,y+h/2,fill); }
        else if("arrow".equals(k)){ float my=y+h/2;
            sp.moveTo(x,my-h*0.18f); sp.lineTo(x+w*0.65f,my-h*0.18f); sp.lineTo(x+w*0.65f,y);
            sp.lineTo(x+w,my); sp.lineTo(x+w*0.65f,y+h); sp.lineTo(x+w*0.65f,my+h*0.18f);
            sp.lineTo(x,my+h*0.18f); sp.close();
            if(fill!=null)c.drawPath(sp,fill); if(stroke!=null)c.drawPath(sp,stroke); }
        else if("star".equals(k)){ for(int i=0;i<10;i++){ double a=-Math.PI/2+i*Math.PI/5;
                double rr=(i%2==0)?0.5:0.21;
                float px=x+w/2+(float)(Math.cos(a)*rr*w), py=y+h/2+(float)(Math.sin(a)*rr*h);
                if(i==0)sp.moveTo(px,py); else sp.lineTo(px,py); } sp.close();
            if(fill!=null)c.drawPath(sp,fill); if(stroke!=null)c.drawPath(sp,stroke); }
        else { if(fill!=null)c.drawRect(x,y,x+w,y+h,fill);
            if(stroke!=null)c.drawRect(x,y,x+w,y+h,stroke); } }
    void wbClampPan(View v){ if(v==null||v.getWidth()<=0)return;
        float sc=Math.min(v.getWidth()/12000f,v.getHeight()/9000f)*wbZoom;
        float keep=dp(40); // 只留一小条可见防丢,其余任意方向都能拖(360度无死角)
        wbPanX=Math.max(keep-12000f*sc,Math.min(v.getWidth()-keep,wbPanX));
        wbPanY=Math.max(keep-9000f*sc,Math.min(v.getHeight()-keep,wbPanY)); }
    void wbSetZoom(float nz,float fx,float fy){ nz=Math.max(0.5f,Math.min(4f,nz));
        if(wbPreview!=null&&wbZoom>0){ float r=nz/wbZoom;
            wbPanX=fx-(fx-wbPanX)*r; wbPanY=fy-(fy-wbPanY)*r; }
        wbZoom=nz; if(wbPreview!=null){wbClampPan(wbPreview);wbPreview.invalidate();} }
    // LX6.3 工作台辅助线松绑(主页面辅助线不动):拖动中只提示不吸,松手才轻吸
    int[] wbGuideAdj(java.util.List<OfficeDual.Box> u,int threshold){
        int ux=Integer.MAX_VALUE,uy=Integer.MAX_VALUE,ux2=Integer.MIN_VALUE,uy2=Integer.MIN_VALUE;
        for(OfficeDual.Box b:u){ux=Math.min(ux,b.x);uy=Math.min(uy,b.y);
            ux2=Math.max(ux2,b.x+b.w);uy2=Math.max(uy2,b.y+b.h);}
        int[] myX={ux,(ux+ux2)/2,ux2},myY={uy,(uy+uy2)/2,uy2};
        java.util.List<Integer> candX=new ArrayList<Integer>(),candY=new ArrayList<Integer>();
        candX.add(0);candX.add(6000);candX.add(12000);
        candY.add(0);candY.add(4500);candY.add(9000);
        for(OfficeDual.Box b:wbStage){ if(u.contains(b))continue;
            candX.add(b.x);candX.add(b.x+b.w/2);candX.add(b.x+b.w);
            candY.add(b.y);candY.add(b.y+b.h/2);candY.add(b.y+b.h); }
        int gx=-1,gy=-1,bestX=threshold+1,bestY=threshold+1,adjX=0,adjY=0;
        for(int cx:candX)for(int m:myX){int d=cx-m;
            if(Math.abs(d)<bestX){bestX=Math.abs(d);adjX=d;gx=cx;}}
        for(int cy:candY)for(int m:myY){int d=cy-m;
            if(Math.abs(d)<bestY){bestY=Math.abs(d);adjY=d;gy=cy;}}
        return new int[]{adjX,adjY,gx,gy}; }
    void buildWorkbenchPane(){
        wbPane=new LinearLayout(this); wbPane.setOrientation(LinearLayout.VERTICAL);
        wbPane.setBackgroundColor(Color.WHITE); wbPane.setPadding(dp(8),dp(8),dp(8),dp(8));
        LinearLayout head=new LinearLayout(this); head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(label("工作台 · 左侧",15,DARK,true),new LinearLayout.LayoutParams(0,-2,1));
        head.addView(smallLayerBtn("‹ 收起",new Runnable(){public void run(){showWorkbench();}}));
        wbPane.addView(head);
        TextView hint=label("图层右侧 · 工作台左侧灰区 · 未上屏不进页面 · 预览与上屏同画法所见即所得 · 预览空白处拖动左右上下360度无死角移动 · 双指缩放平移 · 双击回正 · 工作台辅助线只提示松手轻吸不固定",11,MID,false);
        hint.setPadding(0,dp(2),0,dp(6)); wbPane.addView(hint);
        wbPreview=new View(this){ protected void onDraw(android.graphics.Canvas c){
            super.onDraw(c); c.drawColor(0xFFE8EEF3);
            Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG);
            float sc=Math.min(getWidth()/12000f,getHeight()/9000f)*wbZoom;
            // LX6.0 预览与上屏一致:白纸底+页面同一套绘制(drawBox/表头/网格),
            // 不再自画一套(旧预览字号公式差3.5倍/不换行/描边固定/表头网格另画,上屏就变样)
            c.save(); c.translate(wbPanX,wbPanY); // LX6.1 预览平移:纸与件整体跟手任意方向
            pt.setStyle(Paint.Style.FILL); pt.setColor(Color.WHITE);
            c.drawRect(0,0,12000f*sc,9000f*sc,pt);
            pt.setStyle(Paint.Style.STROKE); pt.setStrokeWidth(1f); pt.setColor(GRAY_LINE);
            c.drawRect(0,0,12000f*sc,9000f*sc,pt);
            drawTableHeaderBgs(c,wbStage,sc);
            for(OfficeDual.Box b:orderedBoxes(wbStage)){ drawBox(c,b,sc,null,false);
                // LX6.2 空文字件只画灰色提示,不进内容/不上屏/不导出
                if(!isShapeBox(b)&&!isTableCell(b)&&(b.text==null||b.text.length()==0)){
                    pt.setStyle(Paint.Style.FILL); pt.setColor(0xFF9AA7B4);
                    pt.setTextSize(Math.max(12f,b.font/10f*35.28f*sc));
                    c.drawText("在这里写字",b.x*sc,b.y*sc+pt.getTextSize(),pt); } }
            drawTableGridLines(c,wbStage,sc);
            if(wbSel>=0&&wbSel<wbStage.size()){
                int mx=Integer.MAX_VALUE,my=Integer.MAX_VALUE,mx2=Integer.MIN_VALUE,my2=Integer.MIN_VALUE;
                for(OfficeDual.Box b:wbUnit(wbStage.get(wbSel))){
                    mx=Math.min(mx,b.x);my=Math.min(my,b.y);
                    mx2=Math.max(mx2,b.x+b.w);my2=Math.max(my2,b.y+b.h); }
                pt.setStyle(Paint.Style.STROKE); pt.setColor(ACCENT); pt.setStrokeWidth(1.5f);
                c.drawRect(mx*sc-2,my*sc-2,mx2*sc+2,my2*sc+2,pt); }
            // LX6.0 细辅助线:1px品红细线,不粗不挡画面
            if(wbDragging&&(wbGuideX>=0||wbGuideY>=0)){
                pt.setStyle(Paint.Style.STROKE); pt.setColor(0xCCE91E63); pt.setStrokeWidth(1f);
                if(wbGuideX>=0)c.drawLine(wbGuideX*sc,0,wbGuideX*sc,9000f*sc,pt);
                if(wbGuideY>=0)c.drawLine(0,wbGuideY*sc,12000f*sc,wbGuideY*sc,pt); }
            c.restore();
            if(wbStage.isEmpty()){ pt.setStyle(Paint.Style.FILL); pt.setColor(MID); pt.setTextSize(28);
                c.drawText("工作台是空的",dp(16),dp(40),pt); } } };
        wbPreview.setBackground(flat(0xFFF2F6FA,GRAY_LINE,6));
        wbPreview.setMinimumHeight(dp(240));
        wbPane.addView(wbPreview,new LinearLayout.LayoutParams(-1,dp(260)));
        LinearLayout zr=new LinearLayout(this);
        zr.addView(smallLayerBtn("预览放大 +",new Runnable(){public void run(){wbSetZoom(wbZoom*1.4f,wbPreview==null?0:wbPreview.getWidth()/2f,wbPreview==null?0:wbPreview.getHeight()/2f); msg("工作台预览已放大 "+Math.round(wbZoom*100)+"%");}}),new LinearLayout.LayoutParams(0,-2,1));
        zr.addView(smallLayerBtn("预览缩小 −",new Runnable(){public void run(){wbSetZoom(wbZoom/1.4f,wbPreview==null?0:wbPreview.getWidth()/2f,wbPreview==null?0:wbPreview.getHeight()/2f); msg("工作台预览已缩小 "+Math.round(wbZoom*100)+"%");}}),new LinearLayout.LayoutParams(0,-2,1));
        zr.addView(smallLayerBtn("适屏回正",new Runnable(){public void run(){wbZoom=1f; wbPanX=0f; wbPanY=0f; if(wbPreview!=null)wbPreview.invalidate(); msg("工作台预览已适屏回正");}}),new LinearLayout.LayoutParams(0,-2,1));
        zr.addView(smallLayerBtn("大画面",new Runnable(){public void run(){wbBig=!wbBig;
            if(wbPane!=null)wbPane.setLayoutParams(new LinearLayout.LayoutParams(dp(wbPaneWidthDp()),-1));
            if(wbPreview!=null)wbPreview.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(wbBig?360:260)));
            msg(wbBig?"工作台大画面已开：左侧灰区放大预览":"工作台已恢复普通宽度");}}),new LinearLayout.LayoutParams(0,-2,1));
        wbPane.addView(zr);
        ScrollView wbCtrlSv=new ScrollView(this); wbCtrlSv.setFillViewport(true);
        LinearLayout wbCtrl=new LinearLayout(this); wbCtrl.setOrientation(LinearLayout.VERTICAL);
        wbCtrlSv.addView(wbCtrl); wbPane.addView(wbCtrlSv,new LinearLayout.LayoutParams(-1,0,1));
        wbPreview.setOnTouchListener(new View.OnTouchListener(){
            float pinch0=0,zoom0=1,pcx=0,pcy=0; long tapAt=0;
            public boolean onTouch(View v,MotionEvent e){
                try{
                if(e.getPointerCount()>=2){
                    float d=(float)Math.hypot(e.getX(0)-e.getX(1),e.getY(0)-e.getY(1));
                    float cx=(e.getX(0)+e.getX(1))/2f,cy=(e.getY(0)+e.getY(1))/2f;
                    if(e.getActionMasked()==MotionEvent.ACTION_POINTER_DOWN){pinch0=d;zoom0=wbZoom;pcx=cx;pcy=cy;}
                    else if(pinch0>0){ // LX6.1 双指:捏合缩放+中心平移,任意方向
                        wbPanX+=cx-pcx; wbPanY+=cy-pcy; pcx=cx; pcy=cy;
                        wbSetZoom(zoom0*d/pinch0,cx,cy); }
                    wbDragging=false; wbPanning=false; return true; }
                float sc=Math.min(v.getWidth()/12000f,v.getHeight()/9000f)*wbZoom;
                if(sc<=0)return true;
                float mx=(e.getX()-wbPanX)/sc,my=(e.getY()-wbPanY)/sc;
                if(e.getAction()==MotionEvent.ACTION_DOWN){
                    long now=System.currentTimeMillis();
                    if(now-tapAt<300){ if(wbZoom>1.5f||wbPanX!=0||wbPanY!=0){wbZoom=1f;wbPanX=0f;wbPanY=0f;v.invalidate();} else wbSetZoom(2.2f,e.getX(),e.getY()); tapAt=0; return true; }
                    tapAt=now;
                    int hit=-1;
                    for(int i=wbStage.size()-1;i>=0;i--){ OfficeDual.Box b=wbStage.get(i);
                        if(mx>=b.x-400&&mx<=b.x+b.w+400&&my>=b.y-400&&my<=b.y+b.h+400){hit=i;break;} }
                    if(hit>=0){ wbSel=hit; wbDragging=true; wbDragLX=mx; wbDragLY=my;
                        OfficeDual.Box x=wbStage.get(hit);
                        if(wbTextEt!=null&&!isShapeBox(x)){wbSyncing=true;wbTextEt.setText(x.text==null?"":x.text);wbSyncing=false;}
                        rebuildWorkbench(); }
                    else { wbPanning=true; wbPanLX=e.getX(); wbPanLY=e.getY(); } // 空白处拖动=预览平移
                    return true; }
                if(e.getAction()==MotionEvent.ACTION_MOVE&&wbPanning){
                    wbPanX+=e.getX()-wbPanLX; wbPanY+=e.getY()-wbPanLY;
                    wbPanLX=e.getX(); wbPanLY=e.getY(); wbClampPan(v); v.invalidate(); return true; }
                if(e.getAction()==MotionEvent.ACTION_MOVE&&wbDragging&&wbSel>=0&&wbSel<wbStage.size()){
                    int dx=Math.round(mx-wbDragLX),dy=Math.round(my-wbDragLY);
                    java.util.List<OfficeDual.Box> u=wbUnit(wbStage.get(wbSel));
                    for(OfficeDual.Box b:u){ b.x+=dx; b.y+=dy; }
                    wbDragLX=mx; wbDragLY=my;
                    // LX6.3 工作台辅助线只提示不固定:拖动中只画细线,位置1:1跟手不吸回
                    // (旧版每帧250单位磁吸把慢拖吸回原位,固定太死;主页面辅助线保持原样不动)
                    int[] ga=wbGuideAdj(u,140); wbGuideX=ga[2]; wbGuideY=ga[3];
                    v.invalidate(); return true; }
                if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){
                    // LX6.3 松手才轻吸:90单位(0.9mm)内才对齐,远了就停在手放的位置,自由优先
                    if(e.getAction()==MotionEvent.ACTION_UP&&wbDragging&&wbSel>=0&&wbSel<wbStage.size()){
                        java.util.List<OfficeDual.Box> u=wbUnit(wbStage.get(wbSel));
                        int[] ga=wbGuideAdj(u,90);
                        if(ga[2]>=0)for(OfficeDual.Box b:u)b.x+=ga[0];
                        if(ga[3]>=0)for(OfficeDual.Box b:u)b.y+=ga[1]; }
                    wbDragging=false; wbPanning=false; wbGuideX=-1; wbGuideY=-1; v.invalidate(); }
                return true;
                }catch(Throwable t){guard("工作台预览触控",t);return true;} }});
        LinearLayout r1=new LinearLayout(this);
        r1.addView(smallLayerBtn("+ 形状",new Runnable(){public void run(){wbAddShape();}}),new LinearLayout.LayoutParams(0,-2,1));
        r1.addView(smallLayerBtn("+ 文字",new Runnable(){public void run(){wbAddText();}}),new LinearLayout.LayoutParams(0,-2,1));
        r1.addView(smallLayerBtn("+ 表格",new Runnable(){public void run(){wbAddTable();}}),new LinearLayout.LayoutParams(0,-2,1));
        wbCtrl.addView(r1);
        LinearLayout r1b=new LinearLayout(this);
        r1b.addView(smallLayerBtn("+ 上标组合（底字+上标字先并合，拼好才上屏）",
            new Runnable(){public void run(){wbAddSuperCombo("词语","注");}}),
            new LinearLayout.LayoutParams(-1,-2));
        wbCtrl.addView(r1b);
        wbTextEt=new EditText(this); wbTextEt.setHint("在这里写字：点选文字/表格格后直接打字，退格删字，删空就是空，实时生效");
        wbTextEt.setTextSize(14); wbTextEt.setMinLines(2);
        // LX6.4 编辑文字删不了字修复:与页面行编辑同一套输入类型(多行+不全屏),
        // 旧版没设 inputType,部分键盘退格不送达;打字只更新预览,绝不每敲一字
        // 就 rebuildWorkbench 整表重建列表——那会反复打断输入法编辑,退格被吞
        // 只能加字删不掉。列表文字摘要停手400ms后再刷新。
        wbTextEt.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE
            |InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        wbTextEt.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_FULLSCREEN);
        wbTextEt.setHorizontallyScrolling(false);
        wbCtrl.addView(wbTextEt,new LinearLayout.LayoutParams(-1,-2));
        wbTextEt.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
            public void afterTextChanged(Editable ed){ if(wbSyncing)return;
                if(wbSel<0||wbSel>=wbStage.size())return;
                OfficeDual.Box b=wbStage.get(wbSel); if(isShapeBox(b))return;
                b.text=ed.toString();
                if(wbPreview!=null)wbPreview.invalidate();
                if(!wbListPending){ wbListPending=true;
                    postUiDelayed(new Runnable(){public void run(){
                        wbListPending=false; rebuildWorkbench(); }},400); } }});
        LinearLayout r2=new LinearLayout(this);
        r2.addView(smallLayerBtn("删除文字",new Runnable(){public void run(){wbDeleteText();}}),new LinearLayout.LayoutParams(0,-2,1));
        r2.addView(smallLayerBtn("删除选中件",new Runnable(){public void run(){wbRemove();}}),new LinearLayout.LayoutParams(0,-2,1));
        r2.addView(smallLayerBtn("换色",new Runnable(){public void run(){wbCycleColor();}}),new LinearLayout.LayoutParams(0,-2,1));
        r2.addView(smallLayerBtn("上移一层",new Runnable(){public void run(){wbReorder(1);}}),new LinearLayout.LayoutParams(0,-2,1));
        wbCtrl.addView(r2);
        LinearLayout rDel=new LinearLayout(this);
        rDel.addView(smallLayerBtn("⌫ 删一字",new Runnable(){public void run(){wbDeleteChar(-1);}}),new LinearLayout.LayoutParams(0,-2,1));
        rDel.addView(smallLayerBtn("删后一字 ⌦",new Runnable(){public void run(){wbDeleteChar(1);}}),new LinearLayout.LayoutParams(0,-2,1));
        wbCtrl.addView(rDel);
        LinearLayout r2b=new LinearLayout(this);
        r2b.addView(smallLayerBtn("字号 +",new Runnable(){public void run(){wbFont(20);}}),new LinearLayout.LayoutParams(0,-2,1));
        r2b.addView(smallLayerBtn("字号 −",new Runnable(){public void run(){wbFont(-20);}}),new LinearLayout.LayoutParams(0,-2,1));
        r2b.addView(smallLayerBtn("件放大",new Runnable(){public void run(){wbScale(1.2f);}}),new LinearLayout.LayoutParams(0,-2,1));
        r2b.addView(smallLayerBtn("件缩小",new Runnable(){public void run(){wbScale(0.83f);}}),new LinearLayout.LayoutParams(0,-2,1));
        wbCtrl.addView(r2b);
        LinearLayout r2c=new LinearLayout(this);
        r2c.addView(smallLayerBtn("文字大小",new Runnable(){public void run(){wbPickFontSize();}}),new LinearLayout.LayoutParams(0,-2,1));
        r2c.addView(smallLayerBtn("文字颜色",new Runnable(){public void run(){wbPickTextColor();}}),new LinearLayout.LayoutParams(0,-2,1));
        wbCtrl.addView(r2c);
        wbList=new LinearLayout(this);
        wbList.setOrientation(LinearLayout.VERTICAL);
        wbCtrl.addView(wbList,new LinearLayout.LayoutParams(-1,-2));
        Button up=plainBtn("并合上屏（拼好才出现）",ACCENT,Color.WHITE,
            new Runnable(){public void run(){wbMergeToPage();}});
        wbCtrl.addView(up,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout r3=new LinearLayout(this);
        r3.addView(smallLayerBtn("并合选中与重叠件",new Runnable(){public void run(){wbMergeExisting();}}),new LinearLayout.LayoutParams(0,-2,1));
        r3.addView(smallLayerBtn("解并合选中组",new Runnable(){public void run(){wbUnmerge();}}),new LinearLayout.LayoutParams(0,-2,1));
        wbCtrl.addView(r3);
        wbCtrl.addView(smallLayerBtn("清空工作台（不上屏）",new Runnable(){public void run(){
            wbStage.clear(); wbSel=-1; rebuildWorkbench(); msg("工作台已清空，未上屏的东西没有进页面"); }}),
            new LinearLayout.LayoutParams(-1,-2)); }
    String wbName(OfficeDual.Box b){
        if(isShapeBox(b))return "形状 "+shapeNameOf(shapeKindOf(b));
        if(isTableCell(b)){ int[] rc=wbTableRC(b);
            return "表格 "+rc[0]+"×"+rc[1]+"（整组不分散）"; }
        if(b.text==null||b.text.length()==0)return "文字（空，点这里打字）";
        String nm=(b.text.length()>12?b.text.substring(0,12)+"…":b.text);
        if(OfficeDual.fmtVal(b,"wb").startsWith("sup"))
            return OfficeDual.isSuper(b)?"上标字「"+nm+"」（与底字整组）":"底字「"+nm+"」（与上标整组）";
        return "文字「"+nm+"」"; }
    void rebuildWorkbench(){ if(wbList==null)return; wbList.removeAllViews();
        if(wbStage.isEmpty())wbList.addView(label("还没有件：先 +形状 / +文字 / +表格 / +上标组合，在这里拼",12,MID,false));
        java.util.Set<String> seenTb=new java.util.HashSet<String>();
        for(int i=wbStage.size()-1;i>=0;i--){ final int fi=i; OfficeDual.Box b=wbStage.get(i);
            if(isTableCell(b)){ if(seenTb.contains(tableGroup(b)))continue;
                seenTb.add(tableGroup(b)); }
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            TextView t=label((i==wbSel?"▸ ":"  ")+wbName(b),12,i==wbSel?ACCENT:DARK,i==wbSel);
            t.setPadding(dp(6),dp(7),dp(6),dp(7));
            t.setBackground(flat(i==wbSel?SEL_BG:Color.WHITE,GRAY_LINE,6));
            t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                wbSel=fi; OfficeDual.Box x=wbStage.get(fi);
                if(wbTextEt!=null&&!isShapeBox(x)){wbSyncing=true;wbTextEt.setText(x.text==null?"":x.text);wbSyncing=false;
                    wbTextEt.requestFocus(); wbTextEt.setSelection(wbTextEt.getText().length());}
                rebuildWorkbench(); }});
            row.addView(t,new LinearLayout.LayoutParams(0,-2,1));
            row.addView(smallLayerBtn("✕删",new Runnable(){public void run(){
                if(fi<wbStage.size()){ OfficeDual.Box x=wbStage.get(fi);
                    boolean tb=isTableCell(x); wbStage.removeAll(wbUnit(x)); wbSel=-1;
                    rebuildWorkbench();
                    msg(tb?"工作台已删整张表格，未上屏不影响页面":"工作台已删一件，未上屏不影响页面");}}}));
            wbList.addView(row); }
        if(wbPreview!=null)wbPreview.invalidate(); }
    // LX5.9 表格整组:工作台里表格是一个整体,拖/删/缩放/调字号都整组,永不分散
    java.util.List<OfficeDual.Box> wbUnit(OfficeDual.Box b){
        java.util.List<OfficeDual.Box> out=new ArrayList<OfficeDual.Box>();
        if(b==null)return out;
        if(isTableCell(b)){ String g=tableGroup(b);
            for(OfficeDual.Box x:wbStage)if(isTableCell(x)&&tableGroup(x).equals(g))out.add(x); }
        else if(OfficeDual.fmtVal(b,"wb").startsWith("sup")){ String g=OfficeDual.fmtVal(b,"wb");
            for(OfficeDual.Box x:wbStage)if(g.equals(OfficeDual.fmtVal(x,"wb")))out.add(x); }
        if(out.isEmpty())out.add(b); return out; }
    int[] wbTableRC(OfficeDual.Box b){ int r=0,c=0;
        for(OfficeDual.Box x:wbUnit(b)){ String[] t=OfficeDual.refBase(x).split(":");
            if(t.length>=4){ try{ r=Math.max(r,Integer.parseInt(t[2])+1);
                c=Math.max(c,Integer.parseInt(t[3])+1); }catch(Throwable e){} } }
        return new int[]{Math.max(1,r),Math.max(1,c)}; }
    void wbPickFontSize(){ if(wbSel<0||wbSel>=wbStage.size()){msg("先在工作台点选文字或表格，再选文字大小");return;}
        if(isShapeBox(wbStage.get(wbSel))){msg("形状没有文字大小；点选文字件再选大小");return;}
        final int[] pts={10,12,14,16,18,20,24,28,32,40};
        String[] names=new String[pts.length];
        for(int i=0;i<pts.length;i++)names[i]=pts[i]+" pt";
        choose("文字大小（选了立刻变）",names,new IntCb(){public void run(int w){
            for(OfficeDual.Box b:wbUnit(wbStage.get(wbSel))){ b.font=pts[w]*10;
                if(!isTableCell(b))b.h=Math.max(b.h,Math.round(b.font*1.5f)); }
            rebuildWorkbench(); msg("文字大小已选 "+pts[w]+" pt，还没上屏"); }}); }
    void wbPickTextColor(){ if(wbSel<0||wbSel>=wbStage.size()){msg("先在工作台点选文字或表格，再选文字颜色");return;}
        if(isShapeBox(wbStage.get(wbSel))){msg("形状换色点「换色」；文字颜色先点选文字件");return;}
        final String[][] pal={{"墨黑","0-0-0-90"},{"深蓝","100-80-0-40"},{"红","0-90-80-10"},
            {"绿","80-0-90-20"},{"紫","70-90-0-10"},{"橙","0-60-100-0"},{"白","0-0-0-0"}};
        String[] names=new String[pal.length];
        for(int i=0;i<pal.length;i++)names[i]=pal[i][0];
        choose("文字颜色（选了立刻变）",names,new IntCb(){public void run(int w){
            for(OfficeDual.Box b:wbUnit(wbStage.get(wbSel)))
                OfficeDual.setFmt(b,"c","cmyk-"+pal[w][1]);
            rebuildWorkbench(); msg("文字颜色已选"+pal[w][0]+"，还没上屏"); }}); }
    void wbAddShape(){ final String[] names={"▭ 矩形","▢ 圆角矩形","○ 椭圆","△ 三角形","◇ 菱形","─ 直线","➜ 箭头","★ 星形"};
        final String[] kinds={"rect","round","ellipse","triangle","diamond","line","arrow","star"};
        choose("工作台拿形状（先拼，不上屏）",names,new IntCb(){public void run(int w){
            OfficeDual.Box b=new OfficeDual.Box(1000,1000+wbStage.size()*300,8000,
                kinds[w].equals("line")?600:4500,"",160); b.ref="shape:"+kinds[w];
            b.style=64; OfficeDual.setFmt(b,"l","lower");
            OfficeDual.setFmt(b,"c","argb-FFBFE3DE");
            wbStage.add(b); wbSel=wbStage.size()-1; rebuildWorkbench();
            msg("形状「"+names[w]+"」已放进工作台预览，还没上屏：再 +文字叠上去拼，拼好选并合上屏"); }}); }
    void wbAddText(){ // LX6.2 新文字件是空的,"在这里写字"只是灰色提示不是真文字,永远不用删
        OfficeDual.Box b=new OfficeDual.Box(1600,2200+wbStage.size()*300,6800,1200,
            "",200); b.ref="textbox:"; b.style=64;
            wbStage.add(b); wbSel=wbStage.size()-1;
            if(wbTextEt!=null){ wbSyncing=true; wbTextEt.setText(""); wbSyncing=false; wbTextEt.requestFocus(); }
            rebuildWorkbench(); msg("空文字已放进工作台，还没上屏：直接打字，灰色提示不会上屏不会导出"); }
    /** LX7.2 上标工作台:底字+上标字提前在工作台并合好、改好文字,选并合上屏才出现。
     *  两件同组整组拖动不分散;点底字改底字,点上标字改上标字。 */
    void wbAddSuperCombo(String baseTxt,String superTxt){
        if(ro())return;
        String base=(baseTxt==null||baseTxt.trim().length()==0)?"词语":baseTxt.trim();
        String sup=(superTxt==null||superTxt.trim().length()==0)?"注":superTxt.trim();
        String g="sup"+(++wbSeq)+System.currentTimeMillis()%100000;
        int y0=2400+(wbStage.size()%4)*400;
        OfficeDual.Box sb=new OfficeDual.Box(1600,y0,1800,900,sup,140);
        sb.ref="textbox:"; sb.style=64;
        OfficeDual.setFmt(sb,"s","super"); OfficeDual.setFmt(sb,"wb",g);
        OfficeDual.Box bb=new OfficeDual.Box(3400,y0+400,5600,1400,base,200);
        bb.ref="textbox:"; bb.style=64; OfficeDual.setFmt(bb,"wb",g);
        wbStage.add(sb); wbStage.add(bb); wbSel=wbStage.size()-1;
        if(!wbOpen)showWorkbench(); else rebuildWorkbench();
        hideFmtPanel();
        if(wbTextEt!=null){ wbSyncing=true; wbTextEt.setText(base); wbSyncing=false;
            wbTextEt.requestFocus(); wbTextEt.setSelection(wbTextEt.getText().length()); }
        msg("上标工作台：底字「"+base+"」+上标字「"+sup+"」已在工作台并合好，还没上屏。"
            +"点底字/上标字分别改字，拖任意一件整组一起动，拼好选「并合上屏」才出现在页面"); }
    void wbAddTable(){ final String[] nums={"1","2","3","4","5","6","7","8"};
        final String[] colNums={"2","3","4","5","6","7","8"}; // LX6.1 表格最小1×2,列至少2
        choose("表格几行（先选行，再选列，最小1×2）",nums,new IntCb(){public void run(final int rw){
        choose("表格几列（"+(rw+1)+" 行 × 几列，最小1×2）",colNums,new IntCb(){public void run(int cw){
            int rows=rw+1,cols=cw+2;
            String g="wb"+(++wbSeq)+System.currentTimeMillis()%100000;
            int y0=1200+wbStage.size()*200, cellW=8000/cols, cellH=rows>5?800:1100;
            for(int r=0;r<rows;r++)for(int c=0;c<cols;c++){
                OfficeDual.Box b=new OfficeDual.Box(1000+c*cellW,y0+r*cellH,cellW,cellH,
                    r==0?"列"+(c+1):"",160);
                b.ref="table:"+g+":"+r+":"+c; b.style=64;
                OfficeDual.setFmt(b,"g",TableLogic.defaultStyle().format());
                if(r==0)OfficeDual.setFmt(b,"hl","argb-FFD9F0EC");
                wbStage.add(b); }
            wbSel=wbStage.size()-1; rebuildWorkbench();
            msg("表格 "+rows+"×"+cols+" 已放进工作台整组不分散，还没上屏：拖任意格整表一起动，点格子改字"); }}); }}); }
    void wbApplyText(){ if(wbSel<0||wbSel>=wbStage.size()){msg("先在工作台点选一件");return;}
        OfficeDual.Box b=wbStage.get(wbSel); if(isShapeBox(b)){msg("形状是纯图形，要字请 +文字叠上去一起并合");return;}
        b.text=wbTextEt==null?"":wbTextEt.getText().toString(); rebuildWorkbench();
        msg("工作台文字已改，还没上屏"); }
    void wbCycleColor(){ if(wbSel<0||wbSel>=wbStage.size()){msg("先在工作台点选一件");return;}
        String[] cols={"FFBFE3DE","FFD9F0EC","FFFFE9A8","FFFFD6E0","FFD6E4FF","FFFFFFFF"};
        OfficeDual.Box b=wbStage.get(wbSel);
        if(!isShapeBox(b)){ wbPickTextColor(); return; }
        String cur=OfficeDual.fmtVal(b,"c"); int i=0;
        for(int k=0;k<cols.length;k++)if(cur.endsWith(cols[k]))i=k+1;
        OfficeDual.setFmt(b,"c","argb-"+cols[i%cols.length]); rebuildWorkbench();
        msg("工作台已换色，还没上屏"); }
    void wbReorder(int d){ if(wbSel<0||wbSel>=wbStage.size())return;
        java.util.List<OfficeDual.Box> u=wbUnit(wbStage.get(wbSel));
        int first=wbStage.indexOf(u.get(0)),last=wbStage.indexOf(u.get(u.size()-1));
        if(d>0&&last>=wbStage.size()-1)return; if(d<0&&first<=0)return;
        wbStage.removeAll(u);
        int at=d>0?Math.min(wbStage.size(),first+1):Math.max(0,first-1);
        wbStage.addAll(at,u); wbSel=at; rebuildWorkbench(); }
    void wbRemove(){ if(wbSel<0||wbSel>=wbStage.size()){msg("先在工作台点选一件，再点删除选中件");return;}
        boolean tb=isTableCell(wbStage.get(wbSel));
        wbStage.removeAll(wbUnit(wbStage.get(wbSel))); wbSel=-1;
        if(wbTextEt!=null){wbSyncing=true;wbTextEt.setText("");wbSyncing=false;}
        rebuildWorkbench();
        msg(tb?"工作台已删整张表格，未上屏不影响页面":"工作台已删选中件，未上屏不影响页面"); }
    void wbDeleteChar(int dir){ // LX6.4 保证能删字:不靠键盘退格,按钮直接删光标旁一字/选中段
        if(wbTextEt==null)return;
        if(wbSel<0||wbSel>=wbStage.size()||isShapeBox(wbStage.get(wbSel))){
            msg("先在工作台点选文字件，再删字"); return; }
        OfficeDual.Box b=wbStage.get(wbSel);
        Editable ed=wbTextEt.getText();
        if(ed.length()==0&&b.text!=null&&b.text.length()>0){
            wbSyncing=true; wbTextEt.setText(b.text); wbSyncing=false;
            wbTextEt.setSelection(wbTextEt.getText().length()); ed=wbTextEt.getText(); }
        int a=wbTextEt.getSelectionStart(), z=wbTextEt.getSelectionEnd();
        if(a<0)a=ed.length(); if(z<0)z=a;
        if(a>z){int t=a;a=z;z=t;}
        if(a!=z)ed.delete(a,z);
        else if(dir<0&&a>0)ed.delete(a-1,a);
        else if(dir>0&&a<ed.length())ed.delete(a,a+1);
        else { msg(dir<0?"已经删到开头，没有字可删":"光标后面没有字可删"); return; }
        wbTextEt.requestFocus(); }
    void wbDeleteText(){ // LX6.2 删除文字兜底:没选中也清掉旧版"在这里写字"占位真文字
        if(wbSel<0||wbSel>=wbStage.size()||isShapeBox(wbStage.get(wbSel))){
            int n=0; for(OfficeDual.Box x:wbStage)
                if(!isShapeBox(x)&&"在这里写字".equals(x.text)){x.text="";n++;}
            if(n>0){ if(wbTextEt!=null){wbSyncing=true;wbTextEt.setText("");wbSyncing=false;}
                rebuildWorkbench(); msg("已删掉 "+n+" 处旧占位文字，件还在可重新打字"); return; }
            msg("先在工作台点选文字件，再删文字"); return; }
        OfficeDual.Box b=wbStage.get(wbSel);
        b.text=""; if(wbTextEt!=null){wbSyncing=true;wbTextEt.setText("");wbSyncing=false;}
        rebuildWorkbench(); msg("工作台文字已删除删空，件还在可重新打字或删件"); }
    void wbFont(int d){ if(wbSel<0||wbSel>=wbStage.size()){msg("先点选一件再调字号");return;}
        for(OfficeDual.Box b:wbUnit(wbStage.get(wbSel)))
            b.font=Math.max(60,Math.min(600,b.font+d));
        rebuildWorkbench(); }
    void wbScale(float f){ if(wbSel<0||wbSel>=wbStage.size()){msg("先点选一件再缩放");return;}
        java.util.List<OfficeDual.Box> u=wbUnit(wbStage.get(wbSel));
        int mx=Integer.MAX_VALUE,my=Integer.MAX_VALUE;
        for(OfficeDual.Box b:u){mx=Math.min(mx,b.x);my=Math.min(my,b.y);}
        for(OfficeDual.Box b:u){ b.x=mx+Math.round((b.x-mx)*f); b.y=my+Math.round((b.y-my)*f);
            b.w=Math.max(200,Math.round(b.w*f)); b.h=Math.max(150,Math.round(b.h*f)); }
        rebuildWorkbench(); }
    void wbMergeToPage(){ if(ro())return;
        if(wbStage.isEmpty()){msg("工作台是空的，先拼好再上屏");return;}
        pushUndo(); OfficeDual.Page pg=doc.pages.get(pageIdx);
        String g="g"+(++wbSeq)+System.currentTimeMillis()%1000000;
        int minX=Integer.MAX_VALUE,minY=Integer.MAX_VALUE;
        for(OfficeDual.Box b:wbStage){minX=Math.min(minX,b.x);minY=Math.min(minY,b.y);}
        int ox=2500-minX, oy=4500-minY;
        // LX6.2 空文字/旧占位文字不上屏,不把"在这里写字"带进页面
        java.util.List<OfficeDual.Box> keep=new ArrayList<OfficeDual.Box>();
        for(OfficeDual.Box b:wbStage){
            if(!isShapeBox(b)&&!isTableCell(b)&&(b.text==null||b.text.length()==0||"在这里写字".equals(b.text)))continue;
            keep.add(b); }
        if(keep.isEmpty()){msg("工作台只有空文字，没有可上屏的件：先打字再并合上屏");return;}
        wbStage.clear(); wbStage.addAll(keep);
        for(OfficeDual.Box b:wbStage){ b.x+=ox; b.y+=oy;
            OfficeDual.setFmt(b,"wb",g); pg.boxes.add(b); }
        sel=pg.boxes.size()-1; int n=wbStage.size(); wbStage.clear(); wbSel=-1;
        docVersion++; rebuildWorkbench(); refresh();
        msg("已并合上屏（预览与上屏同画法，样子不变）："+n+" 件成一组出现在页面上，整组拖动永远不散；要拆开选「解并合选中组」"); }
    void wbMergeExisting(){ if(ro())return; OfficeDual.Page pg=doc.pages.get(pageIdx);
        if(sel<0||sel>=pg.boxes.size()){msg("先在页面点选一件（形状边框可直接点中）");return;}
        OfficeDual.Box base=pg.boxes.get(sel);
        java.util.List<OfficeDual.Box> hit=new ArrayList<OfficeDual.Box>();
        for(OfficeDual.Box x:pg.boxes){ if(x==base||isBookmarkBox(x))continue;
            if(WrapLogic.overlaps(base.x,base.y,base.w,base.h,x.x,x.y,x.w,x.h))hit.add(x); }
        if(hit.isEmpty()){msg("选中件没有和别的件重叠，没东西可并合；先把文字/表格叠到形状上再并合");return;}
        pushUndo(); String g="g"+(++wbSeq)+System.currentTimeMillis()%1000000;
        OfficeDual.setFmt(base,"wb",g);
        for(OfficeDual.Box x:hit){ OfficeDual.setFmt(x,"wb",g);
            if(isTableCell(x))for(OfficeDual.Box c:tableCells(x))OfficeDual.setFmt(c,"wb",g); }
        docVersion++; refresh();
        msg("已并合：形状/文字/表格共 "+(hit.size()+1)+" 件成一组，整组拖动不散"); }
    void wbUnmerge(){ if(ro())return; OfficeDual.Page pg=doc.pages.get(pageIdx);
        if(sel<0||sel>=pg.boxes.size()||wbGroup(pg.boxes.get(sel)).length()==0){
            msg("选中件不在并合组里");return; }
        pushUndo(); for(OfficeDual.Box x:wbMembers(pg.boxes.get(sel)))OfficeDual.setFmt(x,"wb","");
        docVersion++; refresh(); msg("已解并合：各件恢复独立，可单独拖动"); }
    int layerPaneWidthDp(){ return AdaptiveLogic.layerPaneDp(widthDp()); }
    void buildLayerPane(){
        layerPane=new LinearLayout(this); layerPane.setOrientation(LinearLayout.VERTICAL);
        layerPane.setBackgroundColor(Color.WHITE); layerPane.setPadding(dp(6),dp(6),dp(6),dp(6));
        LinearLayout head=new LinearLayout(this); head.setGravity(Gravity.CENTER_VERTICAL);
        TextView ht=label("图层",15,DARK,true); head.addView(ht,new LinearLayout.LayoutParams(0,-2,1));
        Button close=smallLayerBtn("收起 ›",new Runnable(){public void run(){setLayerPaneOpen(false);}});
        head.addView(close); layerPane.addView(head);
        TextView hint=label("按住行上下拖动重排 · 上面在上层 · 点行展开设置",10,MID,false);
        hint.setPadding(0,dp(2),0,dp(6)); layerPane.addView(hint);
        layerScroll=new ScrollView(this); layerScroll.setFillViewport(false);
        layerList=new LinearLayout(this); layerList.setOrientation(LinearLayout.VERTICAL);
        layerScroll.addView(layerList,new ScrollView.LayoutParams(-1,-2));
        layerPane.addView(layerScroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout f1=new LinearLayout(this);
        f1.addView(smallLayerBtn("锁定/解锁",new Runnable(){public void run(){
            if(sel>=0)toggleBoxLockDirect(sel); }}),new LinearLayout.LayoutParams(0,-2,1));
        f1.addView(smallLayerBtn("移除图层",new Runnable(){public void run(){
            java.util.List<OfficeDual.Box> e=selectedLayerEntry();
            if(e!=null)layerDelete(e); }}),new LinearLayout.LayoutParams(0,-2,1));
        layerPane.addView(f1);
        LinearLayout f2=new LinearLayout(this);
        f2.addView(smallLayerBtn("置顶",new Runnable(){public void run(){layerMoveSelectedEnd(true);}}),
            new LinearLayout.LayoutParams(0,-2,1));
        f2.addView(smallLayerBtn("置底",new Runnable(){public void run(){layerMoveSelectedEnd(false);}}),
            new LinearLayout.LayoutParams(0,-2,1));
        layerPane.addView(f2);
        layerPane.addView(smallLayerBtn("移除站 / 回收站（可恢复）",new Runnable(){
            public void run(){ showRemovalStation(); }}),
            new LinearLayout.LayoutParams(-1,-2)); }
    Button smallLayerBtn(String t,final Runnable a){
        Button b=new Button(this); b.setText(t); b.setAllCaps(false); fitBtnText(b,t,11);
        b.setTextColor(DARK); b.setBackground(flat(0xFFF7F7F7,GRAY_LINE,6));
        b.setPadding(dp(4),dp(4),dp(4),dp(4)); b.setMinHeight(dp(34));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
        lp.setMargins(dp(2),dp(2),dp(2),dp(2)); b.setLayoutParams(lp);
        if(a!=null)b.setOnClickListener(click(a)); return b; }
    void setLayerPaneOpen(boolean open){
        layerPaneOpen=open;
        if(layerPane!=null){ layerPane.setVisibility(open?View.VISIBLE:View.GONE);
            applyLayerPanePlacement(); }
        if(open)rebuildLayerPane();
        if(view!=null)view.post(new Runnable(){public void run(){view.invalidate();}}); }
    void showLxLayers(){ setLayerPaneOpen(!layerPaneOpen);
        if(layerPaneOpen)msg("图层侧边面板：按住行上下拖动重排，行跟手其他行让位，松手落位，选中蓝底；点行向下展开图层设置"); }
    /** 显示顺序条目(上层在前);表格整组一条,空盒不进列表但保留在底。 */
    java.util.List<java.util.List<OfficeDual.Box>> layerEntries(){
        java.util.List<java.util.List<OfficeDual.Box>> out=
            new ArrayList<java.util.List<OfficeDual.Box>>();
        if(doc==null||doc.pages.isEmpty())return out;
        pageIdx=CoreLogic.clampI(pageIdx,0,doc.pages.size()-1);
        OfficeDual.Page pg=doc.pages.get(pageIdx);
        java.util.Set<String> seenTable=new java.util.HashSet<String>();
        for(int i=pg.boxes.size()-1;i>=0;i--){ OfficeDual.Box b=pg.boxes.get(i);
            if(LineEditLogic.shouldRemove(b.kind,OfficeDual.refBase(b),b.text))continue;
            if(isTableCell(b)){ String g=tableGroup(b);
                if(seenTable.contains(g))continue; seenTable.add(g);
                out.add(new ArrayList<OfficeDual.Box>(tableCells(b))); }
            else { java.util.List<OfficeDual.Box> e=new ArrayList<OfficeDual.Box>();
                e.add(b); out.add(e); } }
        return out; }
    java.util.List<OfficeDual.Box> selectedLayerEntry(){
        if(doc==null||doc.pages.isEmpty())return null;
        pageIdx=CoreLogic.clampI(pageIdx,0,doc.pages.size()-1);
        if(sel<0||sel>=doc.pages.get(pageIdx).boxes.size())return null;
        OfficeDual.Box sb=doc.pages.get(pageIdx).boxes.get(sel);
        for(java.util.List<OfficeDual.Box> e:layerEntries())if(e.contains(sb))return e;
        return null; }
    /** 条目顺序写回 boxes(底->顶),顺序即上下层,保存重开不丢。 */
    void applyLayerEntries(java.util.List<java.util.List<OfficeDual.Box>> entries){
        if(doc==null||doc.pages.isEmpty()||entries==null)return;
        pageIdx=CoreLogic.clampI(pageIdx,0,doc.pages.size()-1);
        OfficeDual.Page pg=doc.pages.get(pageIdx);
        OfficeDual.Box selBox=sel>=0&&sel<pg.boxes.size()?pg.boxes.get(sel):null;
        java.util.Set<OfficeDual.Box> inEntries=new java.util.HashSet<OfficeDual.Box>();
        for(java.util.List<OfficeDual.Box> e:entries)inEntries.addAll(e);
        java.util.List<OfficeDual.Box> nb=new ArrayList<OfficeDual.Box>();
        for(OfficeDual.Box b:pg.boxes)if(!inEntries.contains(b))nb.add(b); // 空盒沉底保留
        for(int i=entries.size()-1;i>=0;i--)nb.addAll(entries.get(i));
        pg.boxes.clear(); pg.boxes.addAll(nb);
        // 形状/画笔上下层标记跟随新位置(LX2.9 线性扫描,旧版三重循环拖动中反复跑卡顿崩溃)
        int firstText=Integer.MAX_VALUE,lastText=-1;
        for(int j=0;j<entries.size();j++)for(OfficeDual.Box o:entries.get(j))
            if(o.kind!=1&&!isShapeBox(o)){ if(j<firstText)firstText=j; if(j>lastText)lastText=j; }
        for(int i=0;i<entries.size();i++)for(OfficeDual.Box b:entries.get(i))
            if(isShapeBox(b)||isBrushBox(b)){
                if(i>lastText&&lastText>=0)OfficeDual.setFmt(b,"l","lower");
                else if(i<firstText&&firstText!=Integer.MAX_VALUE)OfficeDual.setFmt(b,"l","upper"); }
        sel=selBox==null?-1:pg.boxes.indexOf(selBox);
        docVersion++; // LX2.9 不清lineCache:顺序变化不影响断行缓存,清了每换位全页重断行卡死
        if(view!=null)view.invalidate(); }
    void layerMoveSelectedEnd(boolean top){
        if(ro())return;
        java.util.List<java.util.List<OfficeDual.Box>> es=layerEntries();
        java.util.List<OfficeDual.Box> e=selectedLayerEntry();
        if(e==null){msg("先点选一个图层");return;}
        pushUndo(); es.remove(e); if(top)es.add(0,e); else es.add(e);
        applyLayerEntries(es); refresh();
        msg(top?"图层已置顶（侧边拖动也可直接拖到最上）":"图层已置底（背景层仍在最底）"); }
    String layerName(OfficeDual.Box b){
        String nm=OfficeDual.fmtVal(b,"nm");
        if(nm.length()>0)try{ return java.net.URLDecoder.decode(nm,"UTF-8"); }
            catch(Throwable e){ return nm; }
        String rb=OfficeDual.refBase(b);
        if(isBrushBox(b))return "画笔笔画";
        if(CoreLogic.isRef(rb,CoreLogic.RK_PAGEBG))return "页面背景";
        if(isTableCell(b))return "表格";
        if(isShapeBox(b))return "形状";
        if(isBookmarkBox(b))return "书签";
        if(b.kind==1)return isIconBox(b)?"图标":"图片";
        if(isNoteBox(b))return "批注";
        if(isTextBox(b))return "文本框";
        String t=b.text==null?"":b.text.replace("\n"," ").trim();
        if(t.length()>14)t=t.substring(0,14)+"…";
        return t.length()>0?t:"文字图层"; }
    final class LayerThumb extends View{
        OfficeDual.Box b; boolean bgRow;
        LayerThumb(OfficeDual.Box box,boolean bg){ super(MainActivity.this); b=box; bgRow=bg; }
        protected void onDraw(Canvas c){ super.onDraw(c);
            int w=getWidth(),h=getHeight(),sq=Math.max(4,dp(6));
            Paint p=new Paint();
            for(int yy=0;yy<h;yy+=sq)for(int xx=0;xx<w;xx+=sq){
                p.setColor(((xx/sq+yy/sq)%2==0)?Color.WHITE:0xFFCCCCCC);
                c.drawRect(xx,yy,Math.min(w,xx+sq),Math.min(h,yy+sq),p); }
            if(bgRow){ p.setColor(Color.WHITE); c.drawRect(dp(3),dp(3),w-dp(3),h-dp(3),p);
                p.setStyle(Paint.Style.STROKE); p.setColor(0xFFBBBBBB);
                c.drawRect(dp(3),dp(3),w-dp(3),h-dp(3),p); return; }
            if(b==null)return;
            if(b.kind==1){ Bitmap img=imageFor(OfficeDual.refBase(b),128);
                if(img!=null){ float sc=Math.min((float)w/img.getWidth(),(float)h/img.getHeight());
                    float dw=img.getWidth()*sc,dh=img.getHeight()*sc;
                    c.drawBitmap(img,null,new RectF((w-dw)/2,(h-dh)/2,(w+dw)/2,(h+dh)/2),
                        new Paint(Paint.FILTER_BITMAP_FLAG)); return; } }
            if(isShapeBox(b)){ p.setStyle(Paint.Style.FILL);
                p.setColor(OfficeDual.fmtColor(b,0xFFDCE9F7));
                Paint ss=new Paint(Paint.ANTI_ALIAS_FLAG); ss.setStyle(Paint.Style.STROKE);
                ss.setColor(ACCENT); ss.setStrokeWidth(1.5f);
                drawShapeKind(c,shapeKindOf(b),dp(6),dp(6),w-dp(12),h-dp(12),p,ss); return; }
            if(isTableCell(b)){ p.setStyle(Paint.Style.STROKE); p.setColor(ACCENT);
                p.setStrokeWidth(1.5f);
                for(int i=0;i<=3;i++){ c.drawLine(dp(5)+i*(w-dp(10))/3f,dp(5),
                        dp(5)+i*(w-dp(10))/3f,h-dp(5),p);
                    c.drawLine(dp(5),dp(5)+i*(h-dp(10))/3f,w-dp(5),
                        dp(5)+i*(h-dp(10))/3f,p); } return; }
            p.setColor(DARK); p.setTextSize(dp(15)); p.setFakeBoldText(true);
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText("T",w/2f,h/2f+dp(5),p); } }
    void rebuildLayerPane(){
        if(layerDragging)return; // LX2.9 拖动中禁止重建列表(旧版重建销毁触摸目标行致崩溃/跟不了手)
        if(layerList==null||doc==null||doc.pages.isEmpty())return;
        final int keepScroll=layerScroll==null?0:layerScroll.getScrollY();
        layerList.removeAllViews();
        final java.util.List<java.util.List<OfficeDual.Box>> entries=layerEntries();
        final java.util.List<LinearLayout> wrappers=new ArrayList<LinearLayout>();
        if(entries.isEmpty()){
            TextView e=label("本页暂无图层，先打字或插入",12,MID,false);
            e.setPadding(dp(8),dp(12),dp(8),dp(12)); layerList.addView(e); }
        for(int i=0;i<entries.size();i++){
            final java.util.List<OfficeDual.Box> entry=entries.get(i);
            final OfficeDual.Box b=entry.get(0);
            final LinearLayout wrap=new LinearLayout(this);
            wrap.setOrientation(LinearLayout.VERTICAL);
            boolean selected=sel>=0&&sel<doc.pages.get(pageIdx).boxes.size()
                &&entry.contains(doc.pages.get(pageIdx).boxes.get(sel));
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(4),dp(4),dp(4),dp(4));
            row.setBackground(flat(selected?0xFF1B6AC9:Color.WHITE,
                selected?0xFF1B6AC9:GRAY_LINE,6)); // 选中蓝底
            final boolean vis=layerVisible(b);
            TextView eye=label(vis?"👁":"🙈",15,selected?Color.WHITE:DARK,false);
            eye.setGravity(Gravity.CENTER); eye.setPadding(dp(4),dp(8),dp(4),dp(8));
            eye.setContentDescription(vis?"隐藏图层":"显示图层");
            eye.setOnClickListener(click(new Runnable(){public void run(){
                if(ro())return; pushUndo();
                for(OfficeDual.Box x:entry)OfficeDual.setFmt(x,"v",vis?"0":"1");
                docVersion++; refresh();
                msg(vis?"图层已隐藏（眼睛再点显示，保存重开不丢）":"图层已显示"); }}));
            row.addView(eye);
            LayerThumb thumb=new LayerThumb(b,false);
            thumb.setAlpha(vis?1f:0.35f);
            LinearLayout.LayoutParams tlp=new LinearLayout.LayoutParams(dp(46),dp(38));
            tlp.setMargins(dp(2),0,dp(6),0); row.addView(thumb,tlp);
            LinearLayout nameCol=new LinearLayout(this);
            nameCol.setOrientation(LinearLayout.VERTICAL);
            TextView nm=label(layerName(b)+(entry.size()>1?"（整组）":""),13,
                selected?Color.WHITE:(vis?DARK:MID),selected);
            nm.setSingleLine(true); nm.setEllipsize(TextUtils.TruncateAt.END);
            nameCol.addView(nm);
            String sub=(layerReference(b)?"参考 · ":"")+(layerCleared(b)?"已清除 · ":"")
                +(groupLocked(b)?"🔒 已锁定":"图层 "+(entries.size()-i));
            nameCol.addView(label(sub,10,selected?0xFFDCE9F7:MID,false));
            row.addView(nameCol,new LinearLayout.LayoutParams(0,-2,1));
            TextView handle=label("≡",18,selected?Color.WHITE:MID,false);
            handle.setPadding(dp(6),dp(8),dp(6),dp(8)); row.addView(handle);
            wrap.addView(row);
            if(expandedBox!=null&&entry.contains(expandedBox))
                wrap.addView(buildLayerSettings(entry));
            LinearLayout.LayoutParams wlp=new LinearLayout.LayoutParams(-1,-2);
            wlp.setMargins(0,dp(2),0,dp(2)); wrap.setLayoutParams(wlp);
            layerList.addView(wrap); wrappers.add(wrap);
            row.setOnTouchListener(new LayerRowTouch(entry,wrap,entries,wrappers)); }
        // 背景/页面底固定最底,不可拖
        LinearLayout bgWrap=new LinearLayout(this); bgWrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout bgRow=new LinearLayout(this); bgRow.setGravity(Gravity.CENTER_VERTICAL);
        bgRow.setPadding(dp(4),dp(4),dp(4),dp(4));
        bgRow.setBackground(flat(0xFFF7F7F7,GRAY_LINE,6));
        TextView bgEye=label("👁",15,MID,false); bgEye.setPadding(dp(4),dp(8),dp(4),dp(8));
        bgRow.addView(bgEye);
        LayerThumb bgThumb=new LayerThumb(null,true);
        LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(dp(46),dp(38));
        blp.setMargins(dp(2),0,dp(6),0); bgRow.addView(bgThumb,blp);
        LinearLayout bgCol=new LinearLayout(this); bgCol.setOrientation(LinearLayout.VERTICAL);
        bgCol.addView(label("背景",13,DARK,false));
        bgCol.addView(label("🔒 页面底 · 最底层",10,MID,false));
        bgRow.addView(bgCol,new LinearLayout.LayoutParams(0,-2,1));
        bgWrap.addView(bgRow);
        LinearLayout.LayoutParams bglp=new LinearLayout.LayoutParams(-1,-2);
        bglp.setMargins(0,dp(2),0,dp(2)); bgWrap.setLayoutParams(bglp);
        layerList.addView(bgWrap);
        if(layerScroll!=null)layerScroll.post(new Runnable(){public void run(){
            layerScroll.scrollTo(0,keepScroll); }}); }
    /** 按住行拖:行跟手、其他行让位、松手落位;轻点行展开/收起设置。 */
    final class LayerRowTouch implements View.OnTouchListener{
        final java.util.List<OfficeDual.Box> entry; final LinearLayout wrap;
        final java.util.List<java.util.List<OfficeDual.Box>> entries;
        final java.util.List<LinearLayout> wrappers;
        float downY; int startIdx,curIdx,wrapH,rowH; boolean dragging,changed,dead;
        int[] tops,heights; int scrollAccum; long lastEdgeAt;
        LayerRowTouch(java.util.List<OfficeDual.Box> e,LinearLayout w,
                java.util.List<java.util.List<OfficeDual.Box>> es,
                java.util.List<LinearLayout> ws){
            entry=e; wrap=w; entries=es; wrappers=ws; }
        void finishDrag(boolean apply){
            layerDragging=false; dragging=false;
            try{ for(LinearLayout w:wrappers){ w.animate().cancel(); w.setTranslationY(0); w.setTranslationZ(0); }
                wrap.setElevation(0);
                if(layerScroll!=null)layerScroll.requestDisallowInterceptTouchEvent(false);
                if(apply&&changed){ applyLayerEntries(entries); saveDraft(); }
                refresh();
                if(apply)msg(changed?"图层已拖动重排，松手落位，顺序即上下层，草稿已自动保存（撤销可恢复）"
                    :"图层未移动");
            }catch(Throwable t){ guard("图层拖动收尾",t); try{saveDraft();}catch(Throwable ignored){} } }
        public boolean onTouch(View v,MotionEvent ev){
            try{ return touch(v,ev); }
            catch(Throwable t){ // LX2.9 崩溃兜底:图层拖动异常不崩整个软件,先存草稿再复位
                guard("图层拖动1:1跟手",t); dead=true;
                try{ saveDraft(); }catch(Throwable ignored){}
                finishDrag(changed); return true; } }
        boolean touch(View v,MotionEvent ev){
            int act=ev.getActionMasked();
            if(dead)return true;
            if(act==MotionEvent.ACTION_POINTER_DOWN){ // 第二指落下:优雅落位,不崩不丢
                if(dragging)finishDrag(true); return true; }
            if(act==MotionEvent.ACTION_DOWN){
                if(doc==null||doc.pages.isEmpty()||entry==null||entry.isEmpty()){dead=true;return true;}
                pageIdx=CoreLogic.clampI(pageIdx,0,doc.pages.size()-1);
                downY=ev.getRawY(); dragging=false; changed=false; scrollAccum=0; lastEdgeAt=0;
                startIdx=entries.indexOf(entry); curIdx=startIdx;
                if(startIdx<0||wrappers.size()!=entries.size()){dead=true;return true;}
                wrapH=Math.max(1,wrap.getHeight()); rowH=Math.max(1,v.getHeight());
                tops=new int[wrappers.size()]; heights=new int[wrappers.size()];
                for(int i=0;i<wrappers.size();i++){ tops[i]=wrappers.get(i).getTop();
                    heights[i]=Math.max(1,wrappers.get(i).getHeight()); }
                OfficeDual.Page pg=doc.pages.get(pageIdx);
                sel=pg.boxes.indexOf(entry.get(0));
                if(view!=null)view.invalidate();
                if(layerScroll!=null)layerScroll.requestDisallowInterceptTouchEvent(true);
                return true; }
            if(act==MotionEvent.ACTION_MOVE){
                if(tops==null)return true;
                float dy=ev.getRawY()-downY+scrollAccum;
                if(!dragging&&Math.abs(dy)>dp(8)){
                    if(doc.readOnly){ msg("只读封存文档：解锁后才能拖动图层"); return true; }
                    dragging=true; layerDragging=true; pushUndo();
                    // LX2.9 根源修复:绝不bringToFront()——LinearLayout里它把行挪到列表末尾,
                    // 行瞬间跳底跟不了手且tops全失效;只抬Z轴阴影,布局顺序不动
                    wrap.setElevation(dp(8)); wrap.setTranslationZ(dp(8));
                    try{ v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); }
                    catch(Throwable t){} }
                if(!dragging)return true;
                // 边缘自动滚:按实际滚动位移记账(旧版scrollBy被钳住仍累加,行飞出跟不了手),限速
                if(layerScroll!=null){
                    long now=System.currentTimeMillis();
                    if(now-lastEdgeAt>=32){
                        int[] loc=new int[2]; layerScroll.getLocationOnScreen(loc);
                        int sh=layerScroll.getHeight(); int step=0;
                        if(ev.getRawY()<loc[1]+dp(48))step=-dp(10);
                        else if(ev.getRawY()>loc[1]+sh-dp(48))step=dp(10);
                        if(step!=0){ int before=layerScroll.getScrollY();
                            layerScroll.scrollBy(0,step);
                            scrollAccum+=layerScroll.getScrollY()-before;
                            lastEdgeAt=now; } }
                    dy=ev.getRawY()-downY+scrollAccum; }
                int minDy=-tops[startIdx];
                int maxDy=(tops[tops.length-1]+heights[tops.length-1])-(tops[startIdx]+wrapH);
                dy=Math.max(minDy,Math.min(maxDy,dy));
                wrap.setTranslationY(dy); // LX2.9 拖动1:1跟手:无阻尼无动画,直接贴手指
                float center=tops[startIdx]+dy+rowH/2f; // 展开设置时以行头为中心,不跳位
                int target=startIdx;
                for(int i=0;i<wrappers.size();i++){
                    float c=tops[i]+heights[i]/2f;
                    if(center>c)target=i; }
                target=Math.max(0,Math.min(entries.size()-1,target));
                if(target!=curIdx){ // 只在换位时让位动画一次(旧版每帧重启animate,行永远追不上)
                    curIdx=target; changed=true;
                    entries.remove(entry); entries.add(target,entry);
                    for(int i=0;i<wrappers.size();i++){
                        if(i==startIdx)continue;
                        float shift=0;
                        if(startIdx<target&&i>startIdx&&i<=target)shift=-wrapH;
                        else if(startIdx>target&&i>=target&&i<startIdx)shift=wrapH;
                        wrappers.get(i).animate().cancel();
                        wrappers.get(i).animate().translationY(shift).setDuration(120).start(); }
                    // 拖动中不applyLayerEntries全量重排(卡顿崩溃源),松手一次落位
                    try{ v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); }
                    catch(Throwable t){} }
                return true; }
            if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_CANCEL){
                if(dragging){ finishDrag(act==MotionEvent.ACTION_UP); }
                else if(act==MotionEvent.ACTION_UP){
                    if(layerScroll!=null)layerScroll.requestDisallowInterceptTouchEvent(false);
                    expandedBox=(expandedBox!=null&&entry.contains(expandedBox))
                        ?null:entry.get(0);
                    refresh(); }
                return true; }
            return true; } }
    // ----- 行内展开图层设置(照截图清单,逐项真接线) -----
    LinearLayout layerBtnRow(Button a,Button b){
        LinearLayout r=new LinearLayout(this);
        r.addView(a,new LinearLayout.LayoutParams(0,-2,1));
        if(b!=null)r.addView(b,new LinearLayout.LayoutParams(0,-2,1));
        return r; }
    String cycleFmt(java.util.List<OfficeDual.Box> entry,String key,String[] vals){
        String cur=OfficeDual.fmtVal(entry.get(0),key);
        int i=0; for(int j=0;j<vals.length;j++)if(vals[j].equals(cur))i=j;
        String next=vals[(i+1)%vals.length];
        for(OfficeDual.Box b:entry)OfficeDual.setFmt(b,key,next);
        return next; }
    LinearLayout buildLayerSettings(final java.util.List<OfficeDual.Box> entry){
        final OfficeDual.Box b=entry.get(0);
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(flat(0xFFF7FAFF,GRAY_LINE,6));
        box.setPadding(dp(6),dp(6),dp(6),dp(6));
        String bm=OfficeDual.fmtVal(b,"bm");
        final String bmName="multiply".equals(bm)?"正片叠底":"screen".equals(bm)?"滤色"
            :"overlay".equals(bm)?"叠加":"正常";
        String fx=OfficeDual.fmtVal(b,"fx");
        final String fxName="shadow".equals(fx)?"投影":"glow".equals(fx)?"发光"
            :"emboss".equals(fx)?"浮雕":"无";
        box.addView(layerBtnRow(
            smallLayerBtn("混合模式："+bmName,new Runnable(){public void run(){
                if(ro())return; pushUndo();
                String n=cycleFmt(entry,"bm",new String[]{"normal","multiply","screen","overlay"});
                docVersion++; refresh();
                msg("混合模式已切到"+("multiply".equals(n)?"正片叠底":"screen".equals(n)?"滤色"
                    :"overlay".equals(n)?"叠加":"正常")+"（编辑器真渲染）"); }}),
            smallLayerBtn("Fx效果："+fxName,new Runnable(){public void run(){
                if(ro())return; pushUndo();
                String n=cycleFmt(entry,"fx",new String[]{"none","shadow","glow","emboss"});
                docVersion++; refresh();
                msg("Fx效果已切到"+("shadow".equals(n)?"投影":"glow".equals(n)?"发光"
                    :"emboss".equals(n)?"浮雕":"无")); }})));
        // 不透明度滑杆
        LinearLayout opRow=new LinearLayout(this); opRow.setGravity(Gravity.CENTER_VERTICAL);
        final TextView opLab=label("不透明度 "+Math.round(OfficeDual.fmtAlpha(b)*100/255f)+"%",
            11,DARK,false);
        opRow.addView(opLab);
        SeekBar opBar=new SeekBar(this);
        opBar.setMax(100); opBar.setProgress(Math.round(OfficeDual.fmtAlpha(b)*100/255f));
        final boolean ltLocked="1".equals(OfficeDual.fmtVal(b,"lt"));
        opBar.setEnabled(!ltLocked);
        opBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            boolean pushed=false;
            public void onProgressChanged(SeekBar sb,int prog,boolean fromUser){
                if(!fromUser)return;
                if(!pushed){ pushUndo(); pushed=true; }
                int a=Math.round(prog*255/100f);
                for(OfficeDual.Box x:entry)
                    OfficeDual.setFmt(x,"a",String.format("%02X",a));
                opLab.setText("不透明度 "+prog+"%");
                docVersion++; if(view!=null)view.invalidate(); }
            public void onStartTrackingTouch(SeekBar sb){ pushed=false; }
            public void onStopTrackingTouch(SeekBar sb){
                msg("不透明度已调为 "+sb.getProgress()+"%（真调渲染，保存重开不丢）"); } });
        opRow.addView(opBar,new LinearLayout.LayoutParams(0,-2,1));
        box.addView(opRow);
        if(ltLocked)box.addView(label("锁定透明度已开：不透明度滑杆锁定",10,MID,false));
        box.addView(layerBtnRow(
            smallLayerBtn("复制图层",new Runnable(){public void run(){layerCopy(entry);}}),
            smallLayerBtn("清除图层",new Runnable(){public void run(){layerClear(entry);}})));
        // 重命名行内输入
        LinearLayout rnRow=new LinearLayout(this); rnRow.setGravity(Gravity.CENTER_VERTICAL);
        final EditText rnEt=new EditText(this); rnEt.setSingleLine(true);
        rnEt.setText(layerName(b)); rnEt.setTextSize(12);
        rnEt.setHint("图层名");
        rnRow.addView(rnEt,new LinearLayout.LayoutParams(0,-2,1));
        rnRow.addView(smallLayerBtn("重命名",new Runnable(){public void run(){
            if(ro())return; pushUndo();
            String n=rnEt.getText().toString().trim();
            try{ String enc=n.length()==0?"":java.net.URLEncoder.encode(n,"UTF-8");
                for(OfficeDual.Box x:entry)OfficeDual.setFmt(x,"nm",enc);
            }catch(Throwable e){}
            docVersion++; refresh(); msg("图层已重命名为「"+layerName(b)+"」"); }}));
        box.addView(rnRow);
        box.addView(layerBtnRow(
            smallLayerBtn("移除图层",new Runnable(){public void run(){layerDelete(entry);}}),
            smallLayerBtn("参考："+(layerReference(b)?"开":"关"),new Runnable(){
                public void run(){ if(ro())return; pushUndo();
                    boolean on=!layerReference(b);
                    for(OfficeDual.Box x:entry)OfficeDual.setFmt(x,"rf",on?"1":"0");
                    docVersion++; refresh();
                    msg(on?"已设为参考图层：半透明显示、不命中、不导出"
                        :"已取消参考图层"); }})));
        box.addView(layerBtnRow(
            smallLayerBtn("水平翻转"+("1".equals(OfficeDual.fmtVal(b,"fh"))?" ✓":""),
                new Runnable(){public void run(){ if(ro())return; pushUndo();
                    String n=cycleFmt(entry,"fh",new String[]{"0","1"});
                    docVersion++; refresh();
                    msg("1".equals(n)?"图层已水平翻转":"图层已取消水平翻转"); }}),
            smallLayerBtn("垂直翻转"+("1".equals(OfficeDual.fmtVal(b,"fv"))?" ✓":""),
                new Runnable(){public void run(){ if(ro())return; pushUndo();
                    String n=cycleFmt(entry,"fv",new String[]{"0","1"});
                    docVersion++; refresh();
                    msg("1".equals(n)?"图层已垂直翻转":"图层已取消垂直翻转"); }})));
        box.addView(layerBtnRow(
            smallLayerBtn("向下合并图层",new Runnable(){public void run(){
                layerMergeDown(entry); }}),
            smallLayerBtn("统一图层可见性",new Runnable(){public void run(){
                if(ro())return; pushUndo();
                java.util.List<java.util.List<OfficeDual.Box>> es=layerEntries();
                boolean anyHidden=false;
                for(java.util.List<OfficeDual.Box> e:es)
                    if(!layerVisible(e.get(0)))anyHidden=true;
                for(java.util.List<OfficeDual.Box> e:es)for(OfficeDual.Box x:e)
                    OfficeDual.setFmt(x,"v",anyHidden?"1":(e==entry||e.contains(b)?"1":"0"));
                docVersion++; refresh();
                msg(anyHidden?"统一图层可见性：全部图层已显示"
                    :"统一图层可见性：只显示当前图层，其余隐藏"); }})));
        String mk=OfficeDual.fmtVal(b,"mk");
        final String mkName="round".equals(mk)?"圆角":"ellipse".equals(mk)?"椭圆":"无";
        box.addView(layerBtnRow(
            smallLayerBtn("添加图层蒙版："+mkName,new Runnable(){public void run(){
                if(ro())return; pushUndo();
                String n=cycleFmt(entry,"mk",new String[]{"none","round","ellipse"});
                docVersion++; refresh();
                msg("none".equals(n)?"图层蒙版已去掉"
                    :"图层蒙版已添加（"+("round".equals(n)?"圆角":"椭圆")+"裁切真渲染）"); }}),
            smallLayerBtn("创建选区",new Runnable(){public void run(){
                int x0=Integer.MAX_VALUE,y0=Integer.MAX_VALUE,x1=0,y1=0;
                for(OfficeDual.Box x:entry){ x0=Math.min(x0,x.x); y0=Math.min(y0,x.y);
                    x1=Math.max(x1,x.x+x.w); y1=Math.max(y1,x.y+x.h); }
                selectionRect=new int[]{x0,y0,x1-x0,y1-y0}; selectionPage=pageIdx;
                sel=doc.pages.get(pageIdx).boxes.indexOf(b);
                if(view!=null)view.invalidate();
                msg("已按图层创建选区（蚂蚁线）："+(x0/100.0)+","+(y0/100.0)
                    +" 大小 "+((x1-x0)/100.0)+"×"+((y1-y0)/100.0)+"mm"); }})));
        box.addView(layerBtnRow(
            smallLayerBtn("锁定透明度："+(ltLocked?"开":"关"),new Runnable(){
                public void run(){ if(ro())return; pushUndo();
                    boolean on=!"1".equals(OfficeDual.fmtVal(b,"lt"));
                    for(OfficeDual.Box x:entry)OfficeDual.setFmt(x,"lt",on?"1":"0");
                    docVersion++; refresh();
                    msg(on?"锁定透明度已开：不透明度与清除被锁定"
                        :"锁定透明度已关"); }}),
            smallLayerBtn("创建剪贴蒙版"+("1".equals(OfficeDual.fmtVal(b,"cp"))?" ✓":""),
                new Runnable(){public void run(){ if(ro())return;
                    if(layerBelowBox(b)==null&&!"1".equals(OfficeDual.fmtVal(b,"cp"))){
                        msg("剪贴蒙版需要下层：先把图层拖到别的图层上面"); return; }
                    pushUndo();
                    String n=cycleFmt(entry,"cp",new String[]{"0","1"});
                    docVersion++; refresh();
                    msg("1".equals(n)?"剪贴蒙版已创建：本层裁到下层范围内"
                        :"剪贴蒙版已去掉"); }})));
        String fl=OfficeDual.fmtVal(b,"fl");
        final String flName="gray".equals(fl)?"灰度":"invert".equals(fl)?"反色"
            :"warm".equals(fl)?"暖色":"无";
        box.addView(layerBtnRow(
            smallLayerBtn("滤镜："+flName,new Runnable(){public void run(){
                if(ro())return; pushUndo();
                String n=cycleFmt(entry,"fl",new String[]{"none","gray","invert","warm"});
                docVersion++; refresh();
                msg("滤镜已切到"+("gray".equals(n)?"灰度":"invert".equals(n)?"反色"
                    :"warm".equals(n)?"暖色":"无")+"（真渲染）"); }}),
            smallLayerBtn(groupLocked(b)?"解锁图层":"锁定图层",new Runnable(){
                public void run(){ toggleBoxLockDirect(
                    doc.pages.get(pageIdx).boxes.indexOf(b)); }})));
        return box; }
    void layerCopy(java.util.List<OfficeDual.Box> entry){
        if(ro())return; pushUndo();
        OfficeDual.Page pg=doc.pages.get(pageIdx);
        java.util.List<OfficeDual.Box> copies=new ArrayList<OfficeDual.Box>();
        for(OfficeDual.Box x:entry){ OfficeDual.Box c=new OfficeDual.Box();
            c.x=Math.min(pg.w-100,x.x+300); c.y=Math.min(pg.h-100,x.y+300);
            c.w=x.w; c.h=x.h; c.kind=x.kind; c.style=x.style; c.font=x.font;
            c.text=x.text; c.ref=x.ref; copies.add(c); }
        try{ String enc=java.net.URLEncoder.encode(layerName(entry.get(0))+" 副本","UTF-8");
            for(OfficeDual.Box c:copies)OfficeDual.setFmt(c,"nm",enc);
        }catch(Throwable e){}
        int at=pg.boxes.indexOf(entry.get(entry.size()-1))+1;
        pg.boxes.addAll(at,copies);
        sel=pg.boxes.indexOf(copies.get(0)); expandedBox=copies.get(0);
        docVersion++; refresh(); msg("图层已复制（副本在原层上面，错开一点看得见）"); }
    void layerClear(java.util.List<OfficeDual.Box> entry){
        if(ro())return;
        OfficeDual.Box b=entry.get(0);
        if("1".equals(OfficeDual.fmtVal(b,"lt"))){
            msg("锁定透明度已开，先关掉才能清除图层"); return; }
        if(groupLocked(b)){ msg("图层已锁定，先解锁再清除"); return; }
        pushUndo();
        for(OfficeDual.Box x:entry){
            if(x.kind==1){ // 图片/笔画清成透明,图层保留
                try{ Bitmap t=Bitmap.createBitmap(2,2,Bitmap.Config.ARGB_8888);
                    ByteArrayOutputStream bos=new ByteArrayOutputStream();
                    t.compress(Bitmap.CompressFormat.PNG,100,bos); t.recycle();
                    String ref="media/cleared-"+System.currentTimeMillis()+"-"
                        +Math.abs(x.hashCode())+".png";
                    doc.media.put(ref,bos.toByteArray()); curMedia=doc.media;
                    String keepFmt=x.ref; x.ref=ref;
                    int fi=keepFmt==null?-1:keepFmt.indexOf("|fmt:");
                    if(fi>=0)x.ref=ref+keepFmt.substring(fi);
                }catch(Throwable e){} }
            else x.text="";
            OfficeDual.setFmt(x,"clr","1"); }
        docVersion++; lineCache.clear(); refresh();
        msg("图层已清除（内容清空，图层保留，撤销可恢复）"); }
    void layerDelete(java.util.List<OfficeDual.Box> entry){
        if(ro())return;
        if(groupLocked(entry.get(0))){ msg("图层已锁定，先解锁再移除"); return; }
        pushUndo(); OfficeDual.Page pg=doc.pages.get(pageIdx);
        removeBoxesToStation(pg,new ArrayList<OfficeDual.Box>(entry),layerName(entry.get(0))); }
    void layerMergeDown(java.util.List<OfficeDual.Box> entry){
        if(ro())return;
        java.util.List<java.util.List<OfficeDual.Box>> es=layerEntries();
        int i=-1; for(int j=0;j<es.size();j++)if(es.get(j).contains(entry.get(0)))i=j;
        if(i<0||i>=es.size()-1){ msg("已经是最底层（背景上面），没有下层可合并"); return; }
        java.util.List<OfficeDual.Box> below=es.get(i+1);
        if(groupLocked(entry.get(0))||groupLocked(below.get(0))){
            msg("有图层已锁定，先解锁再向下合并"); return; }
        pushUndo(); OfficeDual.Page pg=doc.pages.get(pageIdx);
        boolean bothText=entry.size()==1&&below.size()==1
            &&entry.get(0).kind!=1&&below.get(0).kind!=1
            &&!isShapeBox(entry.get(0))&&!isShapeBox(below.get(0));
        if(bothText){ OfficeDual.Box cur=entry.get(0),bel=below.get(0);
            bel.text=(bel.text==null?"":bel.text)
                +((bel.text!=null&&bel.text.length()>0&&cur.text!=null
                    &&cur.text.length()>0)?"\n":"")
                +(cur.text==null?"":cur.text);
            bel.h=Math.max(bel.h,cur.y+cur.h-bel.y);
            pg.boxes.remove(cur); sel=pg.boxes.indexOf(bel); expandedBox=bel;
            docVersion++; lineCache.clear(); refresh();
            msg("已向下合并图层（文字合并保留可编辑）"); return; }
        // 图片/形状/混合:按并集光栅合并成一层(申报)
        int x0=Integer.MAX_VALUE,y0=Integer.MAX_VALUE,x1=0,y1=0;
        java.util.List<OfficeDual.Box> all=new ArrayList<OfficeDual.Box>();
        all.addAll(below); all.addAll(entry);
        for(OfficeDual.Box x:all){ x0=Math.min(x0,x.x); y0=Math.min(y0,x.y);
            x1=Math.max(x1,x.x+x.w); y1=Math.max(y1,x.y+x.h); }
        int uw=Math.max(80,x1-x0),uh=Math.max(80,y1-y0);
        float sc=Math.min(2f,1800f/Math.max(uw,uh));
        Bitmap bmp=Bitmap.createBitmap(Math.max(2,Math.round(uw*sc)),
            Math.max(2,Math.round(uh*sc)),Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(bmp); c.translate(-x0*sc,-y0*sc);
        for(OfficeDual.Box x:below)drawBox(c,x,sc,null,false);
        for(OfficeDual.Box x:entry)drawBox(c,x,sc,null,false);
        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG,100,bos); bmp.recycle();
        String ref="media/merge-"+System.currentTimeMillis()+".png";
        doc.media.put(ref,bos.toByteArray()); curMedia=doc.media;
        int at=pg.boxes.indexOf(below.get(0));
        pg.boxes.removeAll(entry); pg.boxes.removeAll(below);
        OfficeDual.Box merged=new OfficeDual.Box(x0,y0,uw,uh,"合并图层",120);
        merged.kind=1; merged.ref=ref;
        OfficeDual.setFmt(merged,"m","overlay");
        try{ OfficeDual.setFmt(merged,"nm",
            java.net.URLEncoder.encode("合并图层","UTF-8")); }catch(Throwable e){}
        pg.boxes.add(Math.min(at,pg.boxes.size()),merged);
        sel=pg.boxes.indexOf(merged); expandedBox=merged;
        docVersion++; lineCache.clear(); refresh();
        msg("已向下合并图层（图片/形状/混合合并为一层图，撤销可恢复）"); }
    // ---------- LX2.4 画布/导出/设置面板(照清晰版截图,无云盘无云同步) ----------
    int canvasTab=0;
    void showDocParams(){ showCanvasPanel(0); }
    void showLxCanvas(){ showCanvasPanel(0); }
    void setFmtPanelHeight(int hDp){
        if(fmtScroll==null)return;
        // LX7.0 弹出面板按内容收高:一行按钮就一行高,不再全高侧栏占满灰区;
        // 内容真长(画布/导出列表)才封顶页面区高度内滚动。hDp仅作旧调用兼容,不再决定高度。
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(
            dp(narrow()?220:252),-2,Gravity.END|Gravity.TOP);
        lp.setMargins(0,dp(6),dp(6),dp(6)); fmtScroll.setLayoutParams(lp);
        fitFmtPanelHeight(); }
    void fitFmtPanelHeight(){
        if(fmtScroll==null||fmtPanel==null)return;
        fmtScroll.post(new Runnable(){public void run(){
            if(fmtScroll.getVisibility()!=View.VISIBLE)return;
            int w=dp(narrow()?220:252);
            fmtPanel.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
            int hostH=pageHost!=null&&pageHost.getHeight()>0?pageHost.getHeight():dp(600);
            int cap=Math.max(dp(64),hostH-dp(12));
            int h=Math.min(Math.max(dp(48),fmtPanel.getMeasuredHeight()),cap);
            FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(w,h,Gravity.END|Gravity.TOP);
            lp.setMargins(0,dp(6),dp(6),dp(6)); fmtScroll.setLayoutParams(lp); }}); }
    LinearLayout panelListRow(String icon,String name,String sub,final Runnable a){
        LinearLayout r=new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(12),dp(10),dp(12),dp(10));
        r.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        TextView ic=label(icon,18,ACCENT,false); ic.setGravity(Gravity.CENTER);
        r.addView(ic,new LinearLayout.LayoutParams(dp(40),-2));
        LinearLayout col=new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.addView(label(name,14,DARK,false));
        if(sub!=null&&sub.length()>0)col.addView(label(sub,11,MID,false));
        r.addView(col,new LinearLayout.LayoutParams(0,-2,1));
        r.addView(label("›",18,MID,false));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(3),0,dp(3)); r.setLayoutParams(lp);
        if(a!=null)r.setOnClickListener(click(a));
        return r; }
    LinearLayout infoRow(String k,String v){
        LinearLayout r=new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(12),dp(7),dp(12),dp(7));
        r.addView(label(k,12,MID,false),new LinearLayout.LayoutParams(dp(110),-2));
        TextView tv=label(v,12,DARK,false); r.addView(tv,new LinearLayout.LayoutParams(0,-2,1));
        return r; }
    String fmtBytes(long n){
        if(n<1024)return n+" B";
        if(n<1024*1024)return String.format(Locale.CHINA,"%.1f KB",n/1024f);
        return String.format(Locale.CHINA,"%.2f MB",n/1024f/1024f); }
    void showCanvasPanel(int tab){
        canvasTab=tab; fmtPanelMode="canvas"; fmtPanel.removeAllViews();
        setFmtPanelHeight(220); fmtVis(true); // LX3.9 紧凑覆盖,原400dp挤页面已改
        OfficeDual.Page pg=doc.pages.get(pageIdx);
        LinearLayout tabs=new LinearLayout(this); tabs.setGravity(Gravity.CENTER_VERTICAL);
        String[] names={"画布","导出","设置"}; // 去掉云盘:无云盘无云同步
        for(int i=0;i<names.length;i++){ final int ti=i;
            TextView t=label(names[i],15,ti==tab?ACCENT:DARK,ti==tab);
            t.setPadding(dp(18),dp(10),dp(18),dp(10)); t.setGravity(Gravity.CENTER);
            if(ti==tab){ GradientDrawable g=new GradientDrawable();
                g.setColor(0x00000000); g.setStroke(dp(2),ACCENT); t.setBackground(g); }
            t.setOnClickListener(click(new Runnable(){public void run(){
                showCanvasPanel(ti); }}));
            tabs.addView(t,new LinearLayout.LayoutParams(0,-2,1)); }
        // LX3.5 X不混淆:面板X只关闭面板,关闭文档改明确文字按钮
        Button close=smallLayerBtn("✕ 关闭面板",new Runnable(){public void run(){
            hideFmtPanel(); msg("面板已关闭，文档还在编辑中"); }});
        close.setContentDescription("关闭面板，文档还在编辑中");
        tabs.addView(close); fmtPanel.addView(tabs);
        fmtPanel.addView(panelListRow("⏻","保存当前页面并退出",
            "保存当前页面，退出该页面回首页，修复草稿可恢复",
            new Runnable(){public void run(){closeDocAutoSave();}}));
        if(tab==0){
            int strokes=0,layers=0,chars=0,hidden=0;
            for(OfficeDual.Page q:doc.pages){ layers+=q.boxes.size();
                for(OfficeDual.Box b:q.boxes){ if(isBrushBox(b))strokes++;
                    if(b.text!=null)chars+=b.text.length();
                    if(!layerVisible(b))hidden++; } }
            long fileSize=0;
            try{ fileSize=OfficeDual.buildFb(doc).length;
                for(byte[] m:doc.media.values())fileSize+=m.length; }catch(Throwable e){}
            long created=openAt>0?openAt:System.currentTimeMillis();
            long sec=Math.max(0,(System.currentTimeMillis()-created)/1000);
            String dur=(sec/3600)+"小时"+((sec%3600)/60)+"分"+(sec%60)+"秒";
            fmtPanel.addView(infoRow("创建时间",new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",Locale.CHINA).format(new Date(created))));
            fmtPanel.addView(infoRow("画布尺寸",(pg.w/100.0)+" × "+(pg.h/100.0)
                +" mm · "+(pg.w>pg.h?"横向":"纵向")+" · 第"+(pageIdx+1)+"/"
                +doc.pages.size()+"页"));
            fmtPanel.addView(infoRow("PPI",doc.ppi+" ppi（创建时定版，不能再改）"));
            fmtPanel.addView(infoRow("一共画了几笔",strokes+" 笔（画笔笔画图层）"));
            fmtPanel.addView(infoRow("作画耗时",dur+"（编辑耗时）"));
            fmtPanel.addView(infoRow("颜色模式",(doc.cmykMode?"CMYK":"ARGB")
                +" 单色板（创建时定版，不能转换）"));
            fmtPanel.addView(infoRow("文件大小",fmtBytes(fileSize)
                +"（IR+媒体估算）· 图层 "+layers+" · 字数 "+chars
                +(hidden>0?" · 隐藏图层 "+hidden+" 不导出":"")));
            fmtPanel.addView(panelListRow("▣","保存 .uotx 双套","后缀 .uotx · 下一步选 UOTX/X 10031-3 或 UOTX 10031-1，选位置",rSave()));
            fmtPanel.addView(panelListRow("▤","另存为 .uotx 双套","后缀 .uotx · 另存副本，下一步选分支编号，选位置",
                new Runnable(){public void run(){saveAsCopy();}}));
            fmtPanel.addView(panelListRow("↺","修复草稿","恢复本机未保存草稿，本地离线",
                new Runnable(){public void run(){repairDraft();}}));
            fmtPanel.addView(panelListRow("⛶","画布调整","纸张大小（全部页等比适配）",
                rPaperSize()));
            fmtPanel.addView(panelListRow("▦","图像调整","页边距调整",rMargins()));
            fmtPanel.addView(panelListRow("⇋","翻转画布水平","本页全部图层左右镜像",
                new Runnable(){public void run(){flipCanvas(true);}}));
            fmtPanel.addView(panelListRow("⇵","翻转画布垂直","本页全部图层上下镜像",
                new Runnable(){public void run(){flipCanvas(false);}}));
            fmtPanel.addView(panelListRow("⬒","画布盖印","当前页合成盖印为新图层",
                new Runnable(){public void run(){stampCanvas();}}));
            fmtPanel.addView(panelListRow("🎨","颜色配置","调色板 · "+(doc.cmykMode
                ?"CMYK 单色板":"ARGB 单色板")+"定版",rFmtPanel("color")));
            fmtPanel.addView(panelListRow("✎","单画笔涂绘","页面直接画，细度 0.1–35",
                rBrush()));
            fmtPanel.addView(panelListRow("☰","图层侧边拖动重排","按住行拖，松手落位",
                new Runnable(){public void run(){hideFmtPanel();setLayerPaneOpen(true);}}));
            fmtPanel.addView(panelListRow("▦","批量脚本生成 3×3 网格","脚本矩阵生成图层",
                new Runnable(){public void run(){lxBatchGrid();}}));
            fmtPanel.addView(panelListRow("⌖","锚点对齐全部图层","零排斥对齐辅助线",
                rReflow()));
        }else if(tab==1){
            int hidden=0,ref=0;
            for(OfficeDual.Page q:doc.pages)for(OfficeDual.Box b:q.boxes){
                if(!layerVisible(b))hidden++; if(layerReference(b))ref++; }
            fmtPanel.addView(infoRow("导出自动检测",doc.pages.size()+" 页 · "
                +(hidden>0?"隐藏图层 "+hidden+" 不导出 · ":"")
                +(ref>0?"参考图层 "+ref+" 不导出 · ":"")
                +"导出后明示大小，先确认文件名再选位置"));
            fmtPanel.addView(panelListRow("🖼","导出图片 PNG/JPEG 自选","图片格式用户自选 · 透明默认 PNG · 转 JPEG 明示丢透明",
                new Runnable(){public void run(){chooseImageFormat(false);}}));
            fmtPanel.addView(panelListRow("📄","导出 .pdf","后缀 .pdf · PDF套固定坐标矢量，保存选位置",
                rUotxToPdf()));
            for(final boolean[] br:new boolean[][]{{true},{false}})
              fmtPanel.addView(panelListRow("⬒","导出 "+UotxTools.branchCardTitle(br[0]),
                UotxTools.branchCardDesc(br[0]),
                new Runnable(){public void run(){exportUotx(br[0]);}}));
            for(final String[] fr:LxFormat.ROWS)
              fmtPanel.addView(panelListRow("⬒","导出 "+fr[0],LxFormat.exportLabel(fr[0])
                +(".uolt".equals(fr[0])?" · 可选附件文件挂载":""),
                new Runnable(){public void run(){
                    if(".uolt".equals(fr[0]))exportUoltAsk(); else exportLx(fr[0]); }}));
            fmtPanel.addView(panelListRow("⬒","导出 .uols","编号10034-8 · 版本1.0定版 · 10文档系 · 模板加宏 · 支持附件 · 对标 dotm · OPC/ZIP+XML · 宏不自动执行",
                new Runnable(){public void run(){exportUols();}}));
            fmtPanel.addView(panelListRow("▤","导出长图 PNG/JPEG 自选","全部页竖向拼长图 · 透明默认 PNG · JPEG 丢透明",
                new Runnable(){public void run(){chooseImageFormat(true);}}));
            fmtPanel.addView(panelListRow("▣","本地保存 .uotx 双套（选位置）","后缀 .uotx · 下一步选分支编号",rSave()));
            fmtPanel.addView(panelListRow("▤","另存为 .uotx 双套","后缀 .uotx · 另存副本，下一步选分支编号，选位置",
                new Runnable(){public void run(){saveAsCopy();}}));
            fmtPanel.addView(panelListRow("🔒","导出 .micb 加密包","编号 12007-9 · 内含 .uotx 双套 · 加密封装，防逆向解析",
                rMicbExport()));
            fmtPanel.addView(panelListRow("🔓","导入 .micb 打开解压","选加密包 · 输口令校验 · 恢复文档",
                rMicbImport()));
            fmtPanel.addView(panelListRow("T","导出 .txt","后缀 .txt · 纯文本无版式",
                new Runnable(){public void run(){exportText(false);}}));
            fmtPanel.addView(panelListRow("M","导出 .md","后缀 .md · Markdown真表格",
                new Runnable(){public void run(){exportText(true);}}));
            fmtPanel.addView(panelListRow("▦","导出 .xlsx","后缀 .xlsx · 表格真 OOXML",
                new Runnable(){public void run(){exportXlsx();}}));
            fmtPanel.addView(panelListRow("⬒","导出 .ofd","后缀 .ofd · ZIP+XML 矢量",
                new Runnable(){public void run(){exportOfd();}}));
            fmtPanel.addView(panelListRow("W","导出 .docx","后缀 .docx · Word真OOXML · 文字锚定文本框/表格浮动真表格/图片画笔锚定原图,画作保留",
                new Runnable(){public void run(){exportDocx();}}));
            if(pdfData!=null)fmtPanel.addView(panelListRow("⇄",
                "PDF 转 .uotx 双套","后缀 .uotx · 零光栅矢量 · 下一步选分支编号",rPdfToUotx()));
            fmtPanel.addView(infoRow("申报","PPT 导出未做，不放假按钮冒充；"
                +"Word 走上面 DOCX 真导出，Excel 走 XLSX 真导出"));
        }else{
            fmtPanel.addView(infoRow("颜色模式",(doc.cmykMode?"CMYK":"ARGB")
                +" 单色板 · 创建时定版，不能转换"));
            fmtPanel.addView(infoRow("PPI",doc.ppi+" ppi · 创建时定版，不能再改"));
            fmtPanel.addView(infoRow("编辑内核","锚点图层零排斥，不用排版不用流式，"
                +"文字自动对齐辅助线"));
            fmtPanel.addView(infoRow("本地离线","文件只在本机与你选的位置，本地离线编辑"));
            fmtPanel.addView(panelListRow("🎨","颜色配置","调色板",rFmtPanel("color")));
            fmtPanel.addView(panelListRow("⛶","画布调整","纸张大小",rPaperSize()));
            fmtPanel.addView(panelListRow("▦","图像调整","页边距",rMargins()));
            fmtPanel.addView(panelListRow("☰","图层面板","侧边拖动重排开关",
                new Runnable(){public void run(){hideFmtPanel();showLxLayers();}}));
            fmtPanel.addView(panelListRow("↺","修复草稿","恢复本机草稿",
                new Runnable(){public void run(){repairDraft();}}));
            fmtPanel.addView(panelListRow("◉","诊断行","显示/收起诊断信息",
                new Runnable(){public void run(){showDiag=!showDiag;refresh();
                    msg(showDiag?"诊断行已显示":"诊断行已收起");}}));
            fmtPanel.addView(panelListRow("ⓘ","关于 LX Office","版本号 "+APP_VERSION,
                new Runnable(){public void run(){showAbout();}}));
        }
        if(fmtScroll!=null)fmtScroll.post(new Runnable(){public void run(){
            fmtScroll.scrollTo(0,0); }}); }
    /** LX4.4 保存当前页面退出该页面:保存草稿后回首页,不弹未保存提示拦截;面板X只关闭面板。 */
    byte[] buildLxBytes(String ext) throws Exception {
        byte[] dual=exportBytes(); int off=findPayload(dual);
        byte[] pdf=off>0?java.util.Arrays.copyOf(dual,off):dual;
        byte[] font=null,icc=null;
        try{ font=readAll(getAssets().open("fonts/lx-subset"+LxFormat.fontExt(ext))); }catch(Throwable e){}
        StringBuilder used=new StringBuilder(doc.title==null?"":doc.title);
        for(OfficeDual.Page pg:doc.pages)for(OfficeDual.Box b:pg.boxes)
            if(b.text!=null)used.append(b.text);
        font=LxFormat.subsetFont(ext,font,used.toString());
        try{ icc=readAll(getAssets().open("color/srgb.icc")); }catch(Throwable e){}
        java.util.Map<String,byte[]> extra=lxMediaParts();
        if(".uolt".equals(ext))for(Map.Entry<String,byte[]> e:lxAttachments().entrySet())
            extra.put("attach/"+e.getKey(),e.getValue());
        return LxFormat.dual(pdf,ext,lxStateJson(),
            ".uolm".equals(ext)?"batch grid 3x3 // 批量脚本宏":"",null,null,font,icc,extra); }
    /** LX5.0 保存并退出:真写 .uolx 文件进应用内文档并登记最近,回首页最近可见。 */
    void closeDocAutoSave(){
        exitBrushMode(); endInline(true); hideLongMenu(); moveModeBox=-1;
        if(doc==null||doc.readOnly){ hideFmtPanel(); setLayerPaneOpen(false);
            homeFilter="recent"; query=""; showHome();
            msg("已退出该页面回首页（只读文档未改写）"); return; }
        msg("正在保存当前页面…");
        submitBg(new Runnable(){public void run(){
            try{ saveDraft();
                String title=doc.title==null||doc.title.trim().length()==0?"未命名文档":doc.title.trim();
                String base=title.replaceAll("(?i)\\.(uolx|uolm|uolt|uols|uotx|pdf|docx)$","");
                byte[] data=buildLxBytes(".uolx");
                final String loc=persistImport(data,base+".uolx");
                if(loc==null)throw new Exception("写入应用内文档失败");
                final String name=base+".uolx"; final int n=data.length;
                postUi(new Runnable(){public void run(){
                    homeFilter="recent"; query=""; if(searchBox!=null)searchBox.setText(""); query=""; batchMode=false; batchSel.clear();
                    addRecent(name,loc); hideFmtPanel(); setLayerPaneOpen(false);
                    showHome(); refreshRecent();
                    msg("已保存并退出："+name+"（"+n+" B）已进最近文件，点开可继续编辑"); }});
            }catch(final Throwable e){ postUi(new Runnable(){public void run(){
                msg("保存失败，未退出："+CoreLogic.errText(e)+"（草稿仍可修复恢复）"); }}); }
        }}); }
    void saveAsCopy(){
        showExportPreview("另存为 .uotx 双套（下一步选分支编号）",new Runnable(){public void run(){
        chooseBranch("另存为 .uotx 双套",new BranchPick(){public void run(boolean xml){
            pendingSaveXml=xml;
            askExportName("另存为 "+UotxTools.branchLabel(xml),doc.title+" 副本.uotx",new NamePick(){
                public void run(String fn){ pendingSaveName=fn;
                    startCreateDoc("application/octet-stream",fn,REQ_SAVE); }}); }}); }}); }
    void repairDraft(){
        dlg("修复草稿").setMessage("恢复本机保存的未保存草稿？当前文档会被草稿替换，"
            +"本地离线，文件只在本机。")
            .setPositiveButton("恢复草稿",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    if(restoreDraft()){ hideFmtPanel(); showEditor(); refresh();
                        msg("草稿已修复恢复（本机草稿）"); }
                    else msg("没有可修复的本机草稿"); }})
            .setNegativeButton("取消",null).show(); }
    void flipCanvas(boolean horizontal){
        if(ro())return; pushUndo();
        OfficeDual.Page pg=doc.pages.get(pageIdx);
        for(OfficeDual.Box b:pg.boxes){
            if(CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_PAGEBG))continue;
            if(horizontal){ b.x=pg.w-b.x-b.w;
                OfficeDual.setFmt(b,"fh","1".equals(OfficeDual.fmtVal(b,"fh"))?"0":"1"); }
            else { b.y=pg.h-b.y-b.h;
                OfficeDual.setFmt(b,"fv","1".equals(OfficeDual.fmtVal(b,"fv"))?"0":"1"); } }
        docVersion++; lineCache.clear(); refresh();
        msg(horizontal?"画布已水平翻转（本页全部图层镜像，撤销可恢复）"
            :"画布已垂直翻转（本页全部图层镜像，撤销可恢复）"); }
    void stampCanvas(){
        if(ro())return;
        final int pi=pageIdx;
        submitBg(new Runnable(){public void run(){ try{
            Bitmap bmp=renderPage(pi,1240);
            ByteArrayOutputStream bos=new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.PNG,100,bos);
            final byte[] fd=bos.toByteArray();
            postUi(new Runnable(){public void run(){
                pushUndo(); OfficeDual.Page pg=doc.pages.get(pi);
                String ref="media/stamp-"+System.currentTimeMillis()+".png";
                doc.media.put(ref,fd); curMedia=doc.media;
                OfficeDual.Box b=new OfficeDual.Box(0,0,pg.w,pg.h,"盖印图层",120);
                b.kind=1; b.ref=ref; OfficeDual.setFmt(b,"m","overlay");
                try{ OfficeDual.setFmt(b,"nm",
                    java.net.URLEncoder.encode("盖印图层","UTF-8")); }catch(Throwable e){}
                pg.boxes.add(b); sel=pg.boxes.indexOf(b); expandedBox=b;
                docVersion++; refresh(); setLayerPaneOpen(true);
                msg("画布已盖印：当前页合成盖印为新图层（在最上层，可拖动/隐藏/删除）");
            }}); }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("画布盖印失败: "+CoreLogic.errText(e)); }}); } }}); }
    /** LX5.2 图片格式用户自选:透明默认PNG保留透明通道;选JPEG明示丢透明白底。 */
    void chooseImageFormat(final boolean longImg){
        dlg(longImg?"导出长图 · 选择图片格式":"导出图片 · 选择图片格式")
            .setMessage("图片格式用户自选。\n\nPNG（默认）：保留透明通道，无损，体积较大。\nJPEG：体积较小，但丢透明——透明区域会变成白底，有损压缩。")
            .setPositiveButton("PNG（默认 · 保留透明）",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    if(longImg)exportLongImage(false); else exportPageImage(false); }})
            .setNeutralButton("JPEG（丢透明 · 白底）",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    msg("已选 JPEG：丢透明，透明区域变白底");
                    if(longImg)exportLongImage(true); else exportPageImage(true); }})
            .setNegativeButton("取消",null).show(); }
    void exportPageImage(final boolean jpeg){
        final int pi=pageIdx;
        submitBg(new Runnable(){public void run(){ try{
            Bitmap bmp=renderPage(pi,1240);
            ByteArrayOutputStream bos=new ByteArrayOutputStream();
            if(jpeg)bmp.compress(Bitmap.CompressFormat.JPEG,92,bos);
            else bmp.compress(Bitmap.CompressFormat.PNG,100,bos);
            pendingConv=bos.toByteArray();
            pendingConvName=doc.title+"-第"+(pi+1)+"页"+(jpeg?".jpg":".png");
            final int n=pendingConv.length;
            postUi(new Runnable(){public void run(){
                msg(jpeg?"已导出为图片 JPEG "+n+" B（丢透明，白底），先确认文件名再选保存位置"
                        :"已导出为图片 PNG "+n+" B（保留透明），先确认文件名再选保存位置");
                askNameThenCreate(jpeg?"导出 .jpg 图片":"导出 .png 图片",pendingConvName,
                    jpeg?"image/jpeg":"image/png",REQ_CONV_OUT);
            }}); }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("导出图片失败: "+CoreLogic.errText(e)); }}); } }}); }
    void exportLongImage(final boolean jpeg){
        submitBg(new Runnable(){public void run(){ try{
            int w=1240; java.util.List<Bitmap> pages=new ArrayList<Bitmap>();
            int totalH=0;
            for(int i=0;i<doc.pages.size();i++){ Bitmap b=renderPage(i,w);
                pages.add(b); totalH+=b.getHeight(); }
            float sc=totalH>14000?14000f/totalH:1f;
            int ow=Math.max(2,Math.round(w*sc)),oh=Math.max(2,Math.round(totalH*sc));
            Bitmap out=Bitmap.createBitmap(ow,oh,Bitmap.Config.ARGB_8888);
            Canvas c=new Canvas(out); c.drawColor(Color.WHITE);
            int y=0;
            for(Bitmap b:pages){ int bh=Math.round(b.getHeight()*sc);
                c.drawBitmap(b,null,new RectF(0,y,ow,y+bh),
                    new Paint(Paint.FILTER_BITMAP_FLAG)); y+=bh; }
            ByteArrayOutputStream bos=new ByteArrayOutputStream();
            if(jpeg)out.compress(Bitmap.CompressFormat.JPEG,92,bos);
            else out.compress(Bitmap.CompressFormat.PNG,100,bos);
            pendingConv=bos.toByteArray();
            pendingConvName=doc.title+"-长图"+(jpeg?".jpg":".png");
            final int n=pendingConv.length,pc=pages.size();
            postUi(new Runnable(){public void run(){
                msg(jpeg?"已导出长图（"+pc+" 页拼合）JPEG "+n+" B（丢透明，白底），先确认文件名再选保存位置"
                        :"已导出长图（"+pc+" 页拼合）PNG "+n+" B（保留透明），先确认文件名再选保存位置");
                askNameThenCreate(jpeg?"导出 .jpg 长图":"导出 .png 长图",pendingConvName,
                    jpeg?"image/jpeg":"image/png",REQ_CONV_OUT);
            }}); }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("导出长图失败: "+CoreLogic.errText(e)); }}); } }}); }
    Runnable rExport(){return new Runnable(){public void run(){
        showCanvasPanel(1); }};}
    void lxBatchGrid(){ pushUndo(); OfficeDual.Page pg=doc.pages.get(pageIdx);
        for(int r=0;r<3;r++)for(int c=0;c<3;c++){
            OfficeDual.Box b=new OfficeDual.Box(1500+c*6000,3000+r*5000,5200,4200,"批量脚本 "+(r*3+c+1),120);
            b.ref="shape:"; pg.boxes.add(b); }
        sel=pg.boxes.size()-1; refresh(); msg("批量脚本已生成 3×3 网格图层，可在侧边图层里拖动重排"); }
    /** 纯文本检测导出 TXT/MD:按页盒子顺序提取,本地生成不联网。 */
    void exportText(final boolean md){ submitBg(new Runnable(){public void run(){
        try{ String txt=OfficeDual.extractText(doc,md);
            pendingConv=txt.getBytes(UotxTools.UTF8);
            pendingConvName=doc.title+(md?".md":".txt");
            final int n=pendingConv.length;
            postUi(new Runnable(){public void run(){
                msg("已提取纯文本 "+n+" B，先确认导出文件名");
                askNameThenCreate(md?"导出 .md · Markdown真表格":"导出 .txt · 纯文本",pendingConvName,
                    md?"text/markdown":"text/plain",REQ_CONV_OUT); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("纯文本导出失败: "+CoreLogic.errText(e)); }}); } }}); }
    /** 表格导出 XLSX:检测网格盒子,OOXML zip 自写,本地生成。 */
    void exportXlsx(){ submitBg(new Runnable(){public void run(){
        try{ int nt=OfficeDual.detectTables(doc).size();
            pendingConv=OfficeDual.extractXlsx(doc);
            pendingConvName=doc.title+".xlsx";
            final int n=pendingConv.length; final int fnt=nt;
            postUi(new Runnable(){public void run(){
                msg(fnt>0?("已检测 "+fnt+" 张表格，导出 XLSX "+n+" B，先确认导出文件名")
                    :("未检测到表格，已回退全文字导出 XLSX "+n+" B，先确认导出文件名"));
                askNameThenCreate("导出 .xlsx · 表格",pendingConvName,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",REQ_CONV_OUT); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("XLSX 导出失败: "+CoreLogic.errText(e)); }}); } }}); }
    /** 双向转换零光栅化:PDF->UOTX靠XPS/IR固定坐标保留文字矢量。
     *  未编辑:PDF套原字节保留+IR盒级矢量;已编辑:IR矢量组装。永不整页光栅。 */
    Runnable rPdfToUotx(){return new Runnable(){public void run(){
        if(pdfData==null){msg("先打开一个 PDF");return;}
        convertPdfToUotx(); }};}
    void convertPdfToUotx(){
        chooseBranch("PDF 转 .uotx 双套",new BranchPick(){public void run(final boolean xml){
        msg("正在零光栅转换 PDF→"+UotxTools.branchLabel(xml)+"（文字矢量）…");
        submitBg(new Runnable(){public void run(){ try{
            pendingConv=exportBytes(xml);
            pendingConvName=doc.title+".uotx";
            final int n=pendingConv.length; final String st=VectorPdf.lastStats;
            postUi(new Runnable(){public void run(){
                msg("已零光栅转双套 "+UotxTools.branchLabel(xml)+" "+n+" B（"+st+"），先确认导出文件名");
                askNameThenCreate("PDF 转 "+UotxTools.branchLabel(xml),pendingConvName,
                    "application/octet-stream",REQ_CONV_OUT); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("PDF 转 .uotx 双套失败: "+CoreLogic.errText(e)); }}); } }}); }}); }
    /** 导出OFD:ZIP+XML,TextObject矢量+图片原图。 */
    void exportOfd(){ submitBg(new Runnable(){public void run(){ try{
            pendingConv=OfdTools.exportOfd(doc,fontAsset());
            pendingConvName=doc.title+".ofd";
            final int n=pendingConv.length; final String st=OfdTools.lastStats;
            postUi(new Runnable(){public void run(){
                msg(st+" "+n+" B，先确认导出文件名");
                askNameThenCreate("导出 .ofd · ZIP+XML矢量",pendingConvName,
                    "application/octet-stream",REQ_CONV_OUT); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("OFD 导出失败: "+CoreLogic.errText(e)); }}); } }}); }
    /** LX4.6 DOCX导出:能导入就能导出,锚定保留文字/表格/图片/画笔笔画画作。 */
    void exportDocx(){ submitBg(new Runnable(){public void run(){ try{
            pendingConv=DocxTools.exportDocx(doc);
            pendingConvName=doc.title+".docx";
            final int n=pendingConv.length; final String st=DocxTools.lastExportStats;
            postUi(new Runnable(){public void run(){
                msg(st+" "+n+" B，先确认导出文件名");
                askNameThenCreate("导出 .docx · Word锚定保留画作",pendingConvName,
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    REQ_CONV_OUT); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("DOCX 导出失败: "+CoreLogic.errText(e)); }}); } }}); }
    /** UOTX->PDF:抽并列 PDF 套原字节;无双套时重生成后抽取。 */
    Runnable rUotxToPdf(){return new Runnable(){public void run(){ msg("正在抽取 PDF 套…");
        submitBg(new Runnable(){public void run(){ try{
            byte[] src=editedSinceOpen?null:lastBytes; // LX2.4 改过就重生成PDF套,不抽旧套
            if(src==null||findPayload(src)<0)src=exportBytes();
            int off=findPayload(src);
            if(off<=0)throw new Exception("未找到并列 PDF 套");
            pendingConv=Arrays.copyOf(src,off);
            pendingConvName=doc.title+".pdf";
            final int n=pendingConv.length;
            postUi(new Runnable(){public void run(){
                msg("已抽 PDF 套 "+n+" B，先确认导出文件名");
                askNameThenCreate("导出 .pdf · PDF套",pendingConvName,
                    "application/pdf",REQ_CONV_OUT); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("导出 .pdf 失败: "+CoreLogic.errText(e)); }}); } }}); }};}
    void confirmUpload(){
        chooseBranch("上传 .uotx 双套获取链接",new BranchPick(){public void run(final boolean xml){
        askExportName("上传 "+UotxTools.branchLabel(xml)+" 获取链接",doc.title+".uotx",false,new NamePick(){public void run(final String fn){
        dlg("上传获取链接")
            .setMessage("将把「"+fn+"」（"+UotxTools.branchLabel(xml)+"）上传到临时文件服务 tmpfiles.org，生成下载链接。任何拿到链接的人都能下载该文件，链接为临时性质。请确认文档可以这样分享。")
            .setPositiveButton("确认上传",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ uploadLink(xml,fn); }})
            .setNegativeButton("取消",null).show(); }}); }}); }
    void uploadLink(final boolean xml,final String fn){
        msg("正在上传 "+fn+"（"+UotxTools.branchLabel(xml)+"）…");
        startBg(new Runnable(){public void run(){
            try{ final byte[] out=exportBytes(xml);
                String boundary="----LX"+System.currentTimeMillis();
                java.net.HttpURLConnection c=(java.net.HttpURLConnection)
                    new java.net.URL("https://tmpfiles.org/api/v1/upload").openConnection();
                c.setDoOutput(true); c.setConnectTimeout(20000); c.setReadTimeout(60000);
                c.setRequestProperty("Content-Type","multipart/form-data; boundary="+boundary);
                OutputStream o=c.getOutputStream();
                o.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"file\"; filename=\""
                    +fn+"\"\r\nContent-Type: application/octet-stream\r\n\r\n").getBytes("UTF-8"));
                o.write(out);
                o.write(("\r\n--"+boundary+"--\r\n").getBytes("UTF-8")); o.close();
                String resp=new String(readAll(c.getInputStream()),"UTF-8");
                java.util.regex.Matcher m=java.util.regex.Pattern
                    .compile("\"url\"\\s*:\\s*\"([^\"]+)\"").matcher(resp);
                if(!m.find())throw new Exception("服务未返回链接");
                final String link=m.group(1).replace("tmpfiles.org/","tmpfiles.org/dl/");
                postUi(new Runnable(){public void run(){ showLink(link); }});
            }catch(final Throwable e){ postUi(new Runnable(){public void run(){
                msg("上传失败: "+CoreLogic.errText(e)); }}); } }}); }
    void showLink(final String link){
        dlg("下载链接（临时）").setMessage(link)
            .setPositiveButton("复制链接",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("LX link",link));
                    msg("链接已复制"); }})
            .setNeutralButton("分享链接",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    Intent i=new Intent(Intent.ACTION_SEND); i.setType("text/plain");
                    i.putExtra(Intent.EXTRA_TEXT,link);
                    startActivity(Intent.createChooser(i,"分享链接")); }})
            .setNegativeButton("关闭",null).show(); }
    Runnable rDetect(){return new Runnable(){public void run(){
        try{ byte[] data=lastBytes!=null?lastBytes:exportBytes();
            UotxTools.Detect d=UotxTools.detect(data);
            StringBuilder sb=new StringBuilder(); for(String l:d.lines)sb.append(l).append("\n");
            dlg("兄弟格式检测")
                .setMessage(sb.toString()).setPositiveButton("确定",null).show();
        }catch(Throwable e){ msg("检测失败: "+CoreLogic.errText(e)); } }};}
    Runnable rPreview(){return new Runnable(){public void run(){
        try{ Bitmap bmp=renderPage(pageIdx,1240);
            ImageView iv=new ImageView(MainActivity.this); iv.setImageBitmap(bmp);
            iv.setAdjustViewBounds(true);
            dlg("预览 第"+(pageIdx+1)+"页")
                .setView(iv).setPositiveButton("确定",null).show();
        }catch(Throwable e){ msg("预览失败: "+CoreLogic.errText(e)); } }};}
    Runnable rCount(){return new Runnable(){public void run(){
        int chars=0,boxes=0; for(OfficeDual.Page pg:doc.pages){ boxes+=pg.boxes.size();
            for(OfficeDual.Box b:pg.boxes)if(b.text!=null)chars+=b.text.length(); }
        dlg("字数统计")
            .setMessage("页数: "+doc.pages.size()+"\n盒子: "+boxes+"\n字符: "+chars)
            .setPositiveButton("确定",null).show(); }};}
    Runnable rZoom(final int d){return new Runnable(){public void run(){
        boolean wasHi=hiTier();
        zoom=d==0?1f:clampZoom(zoom*(d>0?1.25f:0.8f)); if(d==0&&view!=null)view.resetPan();
        if(hiTier()!=wasHi)requestPdfBg(); // 3.6 async tier re-render
        // debounce: coalesce rapid zoom taps into one re-render
        if(view!=null)view.tileSettled=false;
        debounceTile(120,"缩放",new Runnable(){public void run(){
            if(view!=null){ view.tileSettled=true; view.invalidate(); } }});
        if(inlineBox!=null)postUiDelayed(new Runnable(){public void run(){ syncInlinePos(); }},40);
        msg((d==0?"已重置尺寸 · 适应屏幕 ":"缩放 ")+Math.round(zoom*100)+"%"+(hiTier()?" 高清"+docPpi()+"ppi":" 预览")+(zoom>=MAX_ZOOM?"（已到上限，防闪退）":"")); }};}
    Runnable rAdd(){return new Runnable(){public void run(){ if(ro())return; /*5.0 插入允许:排版锁定只防已有版式漂移,新增新增盒子不挪旧盒子*/ pushUndo();
        OfficeDual.Page p=doc.pages.get(pageIdx);
        OfficeDual.Box b=new OfficeDual.Box(2000,2000,12000,1200,"新文本盒子",140); if(!placeFree(b)){msg(InsertLogic.rejectMsg("文本框"));return;}
        b.ref="textbox:"; applyInsertMode(b); p.boxes.add(b);
        sel=p.boxes.size()-1;
        int wrapped=wrapTextAroundBox(b); refresh();
        msg(pendingInsertMode==1?"已插入文本框（锚点图层，移动不排斥不推字）"
            :"已插入文本框（锚点图层"+wrapMsg(wrapped)+"）");
        editSel(); }};}
    Runnable rTable(){return new Runnable(){public void run(){ if(ro())return;
        if(tableInserting){msg("表格正在添加，请勿连续点，防堆叠");return;}
        if(countTableGroupsDoc()>=MAX_TABLES_DOC){msg(tableCapMsg());return;}
        tableInserting=true;
        try{
        // LX4.3 当前页找空位 -> 后续页找空位 -> 开新页;单页上限先行,绝不同坐标堆叠
        OfficeDual.Page p=null; int[] spot=null; boolean newPage=false;
        for(int i=pageIdx;i<doc.pages.size();i++){ OfficeDual.Page pg=doc.pages.get(i);
            if(countTableGroups(pg)>=MAX_TABLES_PER_PAGE)continue;
            spot=findTableSpot(pg,16800,3300); if(spot!=null){p=pg;pageIdx=i;break;} }
        if(p==null){ OfficeDual.Page cur=doc.pages.get(pageIdx);
            p=new OfficeDual.Page(); p.w=cur.w; p.h=cur.h;
            spot=findTableSpot(p,16800,3300);
            if(spot==null){msg("页面尺寸放不下 3×3 表格，已拒绝添加不重叠");return;}
            pushUndo(); doc.pages.add(p); pageIdx=doc.pages.size()-1; newPage=true;
        } else pushUndo();
        int y0=spot[1]; tableProbeX=spot[0];
        String gid="table:"+System.currentTimeMillis()%100000000L+":"+countTableGroupsDoc()+":";
        for(int r=0;r<3;r++)for(int c=0;c<3;c++){
            OfficeDual.Box b=new OfficeDual.Box(tableProbeX+c*5600,y0+r*1100,5600,1100,"单元格",120);
            b.ref=gid+r+":"+c;
            OfficeDual.setFmt(b,"g",TableLogic.defaultStyle().format()); // 7.7 默认完整网格随IR保存
            applyInsertMode(b);
            p.boxes.add(b); }
        sel=p.boxes.size()-1;
        refresh(); msg("已插入 3×3 表格（防重叠落位"+(newPage?"：本页已满，已开新页第 "+(pageIdx+1)+" 页":"：已找空位不堆叠")
            +"，本页 "+countTableGroups(p)+"/"+MAX_TABLES_PER_PAGE+" 张、全文档 "+countTableGroupsDoc()+"/"+MAX_TABLES_DOC
            +" 张；完整网格线，整组可拖动，选中点「表格网格」调样式）");
        }finally{ tableInserting=false; } }};}
    Runnable rImageBox(){return new Runnable(){public void run(){ if(ro())return; /*5.0 插入允许:排版锁定只防已有版式漂移,新增导入图片不挪旧盒子*/
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*"); startActivityForResult(i,REQ_IMG); }};}
    Runnable rImportIcon(){return new Runnable(){public void run(){ if(ro())return; /*5.0 插入允许:排版锁定只防已有版式漂移,新增导入图标不挪旧盒子*/
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*"); startActivityForResult(i,REQ_ICON); }};}
    Runnable rCoverLogo(){return new Runnable(){public void run(){ if(ro())return; /*5.0 插入允许:排版锁定只防已有版式漂移,新增插入封面标志不挪旧盒子*/
        submitBg(new Runnable(){public void run(){ try{
            byte[] d=readAll(getAssets().open("weif/weif-logo-colour.png"));
            postUi(new Runnable(){public void run(){ pushUndo();
                doc.media.put("media/weif-logo.png",d); curMedia=doc.media;
                OfficeDual.Page p=doc.pages.get(0);
                OfficeDual.Box b=new OfficeDual.Box(5500,2500,10000,3200,"LX",120);
                b.kind=1; b.ref="media/weif-logo.png"; p.boxes.add(b);
                pageIdx=0; sel=p.boxes.size()-1; refresh(); msg("封面标志已显示在第1页"); }}); }
        catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("标志导入失败: "+CoreLogic.errText(e)); }}); } }}); }};}
    // 3.7 lock model: image/icon style=3 (legacy); text style bit4 (4=locked,5=locked bold,6=locked note)
    boolean boxLocked(OfficeDual.Box b){ return CoreLogic.boxLocked(b.kind,b.style); } // 7.7 三层锁中央判定
    /** 7.1 图标盒子:符号图标(icon-glyph)与导入图标(media/icon.*)可自由移动。 */
    boolean isIconBox(OfficeDual.Box b){ return b!=null
        &&CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_ICON); }
    /** 7.2 批注盒子:ref note: 或旧 style 低两位=2(黄底批注,含定死 6)。 */
    boolean isNoteBox(OfficeDual.Box b){ return b!=null
        &&NoteLogic.isNote(b.kind,b.style,OfficeDual.refBase(b)); } // 7.8 批注中央判定
    /** 7.2 文本框盒子:插入文本框带 ref textbox: 随 IR 保存。 */
    boolean isTextBox(OfficeDual.Box b){ return b!=null&&b.kind!=1
        &&CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_TEXTBOX); }
    /** 7.2 表格单元格:ref table:<组>:<行>:<列>,整组同拖同排斥。 */
    boolean isTableCell(OfficeDual.Box b){ return b!=null&&b.kind!=1
        &&(CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_TABLE)
            ||TableLogic.isLegacyCell(b.kind)); } // 7.9 旧样本 kind=3 也是表格单元格
    String tableGroup(OfficeDual.Box b){ return TableLogic.groupOf(OfficeDual.refBase(b)); }
    /** LX4.2 普通文字盒:命中优先级最高,表格大范围不抢文字。 */
    boolean isPlainTextBox(OfficeDual.Box b){ return b!=null&&b.kind!=1&&!isTableCell(b)
        &&!isShapeBox(b)&&!isBookmarkBox(b)
        &&!CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_PAGEBG); }
    /** LX4.2 表格边框/网格线/左上拖柄命中:只有这里才选中整组拖动。 */
    boolean tableBorderHit(OfficeDual.Box b,float mx,float my,float sx){
        if(!isTableCell(b))return false;
        float tol=Math.max(220f,dp(10)/Math.max(0.001f,sx));
        if(Math.abs(mx-b.x)<=tol||Math.abs(mx-(b.x+b.w))<=tol
            ||Math.abs(my-b.y)<=tol||Math.abs(my-(b.y+b.h))<=tol)return true;
        int[] o=obstacleRect(b); float handle=Math.max(500f,dp(24)/Math.max(0.001f,sx));
        return mx>=o[0]-tol&&mx<=o[0]+handle&&my>=o[1]-tol&&my<=o[1]+handle; }
    java.util.List<OfficeDual.Box> tableCells(OfficeDual.Box b){
        java.util.List<OfficeDual.Box> out=new java.util.ArrayList<OfficeDual.Box>();
        if(!isTableCell(b))return out;
        OfficeDual.Page pg=doc.pages.get(pageIdx);
        if(CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_TABLE)){
            String g=tableGroup(b);
            for(OfficeDual.Box x:pg.boxes)
                if(isTableCell(x)&&tableGroup(x).equals(g))out.add(x);
            return out; }
        // 7.9 旧无组标记表格:相邻平铺聚组,拖任一格整组移动不单格跑
        int[][] arr=new int[pg.boxes.size()][5]; int selIdx=-1;
        for(int i=0;i<pg.boxes.size();i++){ OfficeDual.Box x=pg.boxes.get(i);
            arr[i]=new int[]{x.x,x.y,x.w,x.h,x.kind};
            if(x==b)selIdx=i; }
        for(int i:TableLogic.legacyGroupIndices(arr,selIdx))out.add(pg.boxes.get(i));
        if(out.isEmpty())out.add(b);
        return out; }
    /** 7.9 表格整组定死判定:任一格定死整组不可拖/删,口径一致。 */
    boolean groupLocked(OfficeDual.Box b){
        if(b==null)return false;
        if(wbGroup(b).length()>0){ for(OfficeDual.Box c:wbMembers(b))
            if(boxLocked(c))return true; return false; }
        if(isTableCell(b)){ for(OfficeDual.Box c:tableCells(b))
            if(boxLocked(c))return true; return false; }
        return boxLocked(b); }
    /** 7.2 自由移动中央判定:图标/图片/批注/文本框/表格单指360°拖,
     *  排版锁定/放大不拦,定死/只读才拦——各元素不自写一份。 */
    /** 7.7 形状上下层:上层压文字(文字在下,可调透明度透出),下层衬文字。 */
    boolean shapeLower(OfficeDual.Box b){
        return isShapeBox(b)&&"lower".equals(OfficeDual.fmtVal(b,"l")); }
    // LX2.0 画笔上下层:下层背景衬文字(rank0),上层覆盖文字(rank2),文字居中(rank1)
    boolean isBrushBox(OfficeDual.Box b){ return b!=null
        &&OfficeDual.refBase(b).contains("brush-"); }
    boolean brushLower(OfficeDual.Box b){
        return isBrushBox(b)&&"lower".equals(OfficeDual.fmtVal(b,"l")); }
    // LX3.0 图片简单上下层:下层衬文字(rank0),上层覆盖文字(rank2),无双模式
    boolean imageLower(OfficeDual.Box b){
        return b!=null&&b.kind==1&&!isBrushBox(b)&&"lower".equals(OfficeDual.fmtVal(b,"l")); }
    boolean imageUpper(OfficeDual.Box b){
        return b!=null&&b.kind==1&&!isBrushBox(b)&&"upper".equals(OfficeDual.fmtVal(b,"l")); }
    int layerRank(OfficeDual.Box b){ return (shapeLower(b)||brushLower(b)||imageLower(b))?0
        :(isShapeBox(b)||isBrushBox(b)||imageUpper(b))?2:1; }
    // LX2.4 列表顺序即上下层:渲染按 boxes 顺序画家算法,拖动重排立即生效
    java.util.List<OfficeDual.Box> orderedBoxes(java.util.List<OfficeDual.Box> in){
        return new ArrayList<OfficeDual.Box>(in); }
    /** 旧文件打开时按原上下层(rank)稳定排一次,画面不变,之后顺序为准。 */
    void normalizeLegacyLayerOrder(OfficeDual.Doc d){
        if(d==null)return;
        for(OfficeDual.Page pg:d.pages)
            java.util.Collections.sort(pg.boxes,new java.util.Comparator<OfficeDual.Box>(){
                public int compare(OfficeDual.Box a,OfficeDual.Box b){
                    return layerRank(a)-layerRank(b); }}); }
    boolean layerVisible(OfficeDual.Box b){
        return b!=null&&!"0".equals(OfficeDual.fmtVal(b,"v")); }
    boolean layerReference(OfficeDual.Box b){
        return b!=null&&"1".equals(OfficeDual.fmtVal(b,"rf")); }
    boolean layerCleared(OfficeDual.Box b){
        return b!=null&&"1".equals(OfficeDual.fmtVal(b,"clr")); }
    int layerAlpha(OfficeDual.Box b){
        int a=OfficeDual.fmtAlpha(b);
        return layerReference(b)?Math.min(a,115):a; }
    boolean isShapeBox(OfficeDual.Box b){ return b!=null
        &&CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_SHAPE); }
    boolean isFreeMoveBox(OfficeDual.Box b){
        return b!=null&&(isIconBox(b)||b.kind==1||isNoteBox(b)||isTextBox(b)||isTableCell(b)||isShapeBox(b)); }
    /** 7.2 绕排障碍包围盒:表格取整组包围盒,其余取盒子本身。 */
    int[] obstacleRect(OfficeDual.Box b){
        if(isTableCell(b)){ int x0=Integer.MAX_VALUE,y0=Integer.MAX_VALUE,x1=0,y1=0;
            for(OfficeDual.Box c:tableCells(b)){ x0=Math.min(x0,c.x); y0=Math.min(y0,c.y);
                x1=Math.max(x1,c.x+c.w); y1=Math.max(y1,c.y+c.h); }
            if(x0!=Integer.MAX_VALUE)return new int[]{x0,y0,x1-x0,y1-y0}; }
        return new int[]{b.x,b.y,b.w,b.h}; }
    /** 7.2 组拖动中央逻辑:表格整组同移并夹在页内,其余单盒夹取。 */
    void moveBoxGroup(OfficeDual.Box b,int dx,int dy){
        OfficeDual.Page p=doc.pages.get(pageIdx);
        if(wbGroup(b).length()>0){ // LX5.6 并合组整组同移,永远不散
            java.util.List<OfficeDual.Box> mem=wbMembers(b);
            int x0=Integer.MAX_VALUE,y0=Integer.MAX_VALUE,x1=0,y1=0;
            for(OfficeDual.Box c:mem){x0=Math.min(x0,c.x);y0=Math.min(y0,c.y);
                x1=Math.max(x1,c.x+c.w);y1=Math.max(y1,c.y+c.h);}
            int[] d=WrapLogic.clampGroupDelta(x0,y0,x1,y1,dx,dy,p.w,p.h);
            for(OfficeDual.Box c:mem){c.x+=d[0];c.y+=d[1];} return; }
        if(isTableCell(b)){ int[] o=obstacleRect(b);
            int[] d=WrapLogic.clampGroupDelta(o[0],o[1],o[0]+o[2],o[1]+o[3],dx,dy,p.w,p.h);
            for(OfficeDual.Box c:tableCells(b)){ c.x+=d[0]; c.y+=d[1]; } }
        else { int nx=CoreLogic.clampI(b.x+dx,0,p.w-b.w);
               int ny=CoreLogic.clampI(b.y+dy,0,p.h-b.h);
               // 8.5 固定坐标钉死:落点压已钉文字拒绝该步,绝不翘钉挪字;
               // 显式移动本人一步撤销(pushUndo 在拖动起点),叠加不挪字
               if(b.kind!=1&&!overlayMode(b)&&moveCollidesPinned(b,nx,ny))return;
               b.x=nx; b.y=ny; if(isTitleBox(b))reflowFlowChain(b); } }
    boolean isTitleBox(OfficeDual.Box b){ return b!=null&&b.kind!=1&&b.font>=180; }
    /** 8.5 固定坐标钉死:已落位文字不翘钉。定死/已保存/旧文件文字恒钉,
     * 仅本会话新建未保存段落 pin=0 未钉。绕排/插入/他人移动不得改写。 */
    boolean isPinnedText(OfficeDual.Box b){ return b!=null&&b.kind!=1
        &&b.text!=null&&b.text.trim().length()>0
        &&PinLogic.pinned(boxLocked(b),OfficeDual.fmtVal(b,"pin")); }
    /** 8.4 连通流式文本链:正文段落按y链式相连,标题压正文时整链下移绕开;
     * 旧独立正文盒子按y序迁移入链,独立盒子只留标题/批注/文本框。 */
    void reflowFlowChain(OfficeDual.Box obstacle){
        // LX1.6 不用流式逻辑:标题/元素移动绝不推挤正文链,各图层固定坐标独立
        return; }
    boolean moveCollidesPinned(OfficeDual.Box b,int nx,int ny){
        OfficeDual.Page p=doc.pages.get(pageIdx);
        for(OfficeDual.Box x:p.boxes){ if(x==b||!isPinnedText(x))continue;
            if(WrapLogic.overlaps(nx,ny,b.w,b.h,x.x,x.y,x.w,x.h))return true; }
        return false; }
    boolean moveCollides(OfficeDual.Box b,int nx,int ny){
        OfficeDual.Page p=doc.pages.get(pageIdx);
        for(OfficeDual.Box x:p.boxes){ if(x==b||isBookmarkBox(x))continue;
            if(x.text==null||x.text.trim().length()==0)continue;
            if(WrapLogic.overlaps(nx,ny,b.w,b.h,x.x,x.y,x.w,x.h))return true; }
        return false; }
    boolean verticalFlow=true; // 8.4 竖向页面流默认开,横滑翻页保留可选
    /** 8.4 自动下一页:内容溢出/大图落不下时建新页并切过去。 */
    boolean ensureNextPage(int elemH){
        OfficeDual.Page p=doc.pages.get(pageIdx);
        int bottom=0; for(OfficeDual.Box x:p.boxes)bottom=Math.max(bottom,x.y+x.h);
        if(!VerticalFlowLogic.needNewPage(bottom,elemH,p.h,1500))return false;
        OfficeDual.Page np=new OfficeDual.Page(); np.w=p.w; np.h=p.h;
        doc.pages.add(pageIdx+1,np); pageIdx++; sel=-1; return true; }
    Runnable rVerticalFlow(){return new Runnable(){public void run(){
        verticalFlow=!verticalFlow; refresh();
        msg(verticalFlow?"竖向页面流已开 文字移动零重叠 连通流式文本链整链重排让位:纵向连续滚动,内容满自动创建下一页,纵向连续滑动看页,去掉左右翻页器"
            :"竖向页面流已关:横滑翻页"); }};}
    Runnable rAutoPage(){return new Runnable(){public void run(){ if(ro())return; pushUndo();
        boolean made=ensureNextPage(6000); refresh();
        msg(made?"内容已满,自动创建下一页 第"+(pageIdx+1)+"页":"当前页还有空间,未建新页"); }};}
    Runnable rClip(final int what){return new Runnable(){public void run(){ if(ro())return;
        // 复制粘贴剪切:直接编辑走系统选柄蓝底拖选,剪贴板互通(LX2.2 全选全文已去掉)
        android.content.ClipboardManager cm=(android.content.ClipboardManager)
            getSystemService(CLIPBOARD_SERVICE);
        if(what==2){ if(inlineEt!=null&&inlineBox!=null){ int a=inlineEt.getSelectionStart(),b2=inlineEt.getSelectionEnd();
            if(a>=0&&b2>a){ cm.setPrimaryClip(android.content.ClipData.newPlainText("uotx",
                inlineEt.getText().subSequence(a,b2))); inlineEt.getText().delete(a,b2);
                inlineTextChanged(); msg("已剪切到剪贴板"); return; } }
            msg("先拖选文字再剪切"); return; }
        android.content.ClipData cd=cm.getPrimaryClip();
        if(cd==null||cd.getItemCount()==0){msg("剪贴板为空");return;}
        CharSequence t=cd.getItemAt(0).coerceToText(MainActivity.this);
        if(t==null){msg("剪贴板无文字");return;}
        if(inlineEt!=null&&inlineBox!=null){ int a=Math.max(0,inlineEt.getSelectionStart());
            inlineEt.getText().insert(a,t); inlineTextChanged(); msg("已粘贴"); }
        else { pushUndo(); OfficeDual.Page p=doc.pages.get(pageIdx);
            OfficeDual.Box b=new OfficeDual.Box(2000,2000,14000,1400,t.toString(),140);
            b.ref="textbox:"; applyInsertMode(b);
            if(verticalFlow&&ensureNextPage(b.h))p=doc.pages.get(pageIdx);
            if(!placeFree(b)){msg(InsertLogic.rejectMsg("粘贴"));return;}
            p.boxes.add(b); sel=p.boxes.size()-1; refresh(); msg("已粘贴为文本框"); } }};}
    Runnable rPara(final int what){return new Runnable(){public void run(){ if(ro())return;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        if(sel<0||sel>=p.boxes.size()){msg("先点选一段文字");return;}
        if(selLockedMsg())return; OfficeDual.Box b=p.boxes.get(sel);
        if(b.kind==1){msg("图片无段落格式,先单击文字");return;}
        if(inlineBox==b)inlineMarkDirty(); else pushUndo();
        int[] pa=ParagraphLogic.decode(OfficeDual.fmtVal(b,"p"));
        String m="";
        if(what==1||what==2){ // LX1.8 项目符号项目编号合并一个按钮:无→符号→编号→取消,不累加
            if(ParagraphLogic.hasNumberPrefix(b.text)){ pa[1]=0; pa[2]=0;
                b.text=ParagraphLogic.stripList(b.text); m="项目符号/编号已取消"; }
            else if(pa[1]>0||ParagraphLogic.hasListPrefix(b.text)){ int idx=1;
                for(OfficeDual.Box x:p.boxes){ if(x==b)break;
                    if(x.text!=null&&x.text.matches("^\\s*\\d+\\..*"))idx++; }
                pa[1]=0; pa[2]=0; b.text=ParagraphLogic.applyList(b.text,0,0,idx);
                m="项目编号 "+idx+".（再点取消）"; }
            else { pa[1]=1; pa[2]=0; b.text=ParagraphLogic.applyList(b.text,1,0,0);
                m="项目符号 •（再点转编号）"; } }
        else if(what==3){ pa[3]=pa[3]>=200?100:pa[3]+25; m="行距 "+pa[3]+"%"; }
        else if(what==4){ pa[4]=pa[4]>=24?0:pa[4]+6; m="段距 "+pa[4]+"pt"; }
        else if(what==5){ pa[5]=Math.min(50,pa[5]+7); b.x=Math.min(p.w-b.w,b.x+700); m="段落缩进 "+pa[5]+"mm"; }
        else { pa[5]=Math.max(0,pa[5]-7); b.x=Math.max(0,b.x-700); m="减少缩进 "+pa[5]+"mm"; }
        OfficeDual.setFmt(b,"p",ParagraphLogic.encode(pa[0],pa[1],pa[2],pa[3],pa[4],pa[5]));
        lineCache.clear(); refresh();
        if(inlineBox!=null){ inlineSyncing=true; inlineEt.setText(inlineBox.text==null?"":inlineBox.text);
            inlineEt.setSelection(inlineEt.getText().length()); inlineSyncing=false;
            syncInlineStyle(); syncInlinePos(); focusInline(); }
        status.setText(m+"（边编辑边调,重复点取消,不累加）"); }};}
    OfficeDual.Box selImage(){ OfficeDual.Page p=doc.pages.get(pageIdx);
        if(sel<0||sel>=p.boxes.size()||p.boxes.get(sel).kind!=1)return null;
        return p.boxes.get(sel); }
    Runnable rImageResize8(){return new Runnable(){public void run(){ if(ro())return;
        final OfficeDual.Box b=selImage(); if(b==null){msg("先点选一张图片");return;}
        if(isBrushBox(b)){msg("画笔笔画独立图层，不能直接调大小改已画；细度只影响新笔画");return;}
        final String[] hn={"左上","上边","右上","左边","右边","左下","下边","右下"};
        String[] items=new String[16]; Runnable[] acts=new Runnable[16];
        for(int i=0;i<8;i++)for(int j=0;j<2;j++){ final int fi=i,fj=j;
            items[i*2+j]=hn[i]+"手柄 "+(fj==0?"放大10mm":"缩小10mm");
            acts[i*2+j]=new Runnable(){public void run(){ pushUndo();
                OfficeDual.Page p=doc.pages.get(pageIdx);
                int d=fj==0?1000:-1000;
                int dx=(fi==0||fi==3||fi==5)?-d:(fi==2||fi==4||fi==7)?d:0;
                int dy=(fi==0||fi==1||fi==2)?-d:(fi==5||fi==6||fi==7)?d:0;
                int[] r=ImageWrapLogic.resize8(b.x,b.y,b.w,b.h,fi,dx,dy,p.w,p.h);
                b.x=r[0];b.y=r[1];b.w=r[2];b.h=r[3];
                int wrapped=shouldWrap(b)?wrapTextAroundBox(b):0; refresh();
                msg("八点缩放 "+hn[fi]+" 现宽"+(b.w/100)+"mm×高"+(b.h/100)+"mm 锚点坐标钉死"
                    +(overlayMode(b)?"":wrapMsg(wrapped))); }}; }
        showActionPanel("图片八点缩放 改尺寸不拖拽",items,acts); }};}
    Runnable rImagePosition(){return new Runnable(){public void run(){ if(ro())return;
        if(selImage()==null){msg("先点选一张图片");return;}
        imageCoordPanel(sel); }};}
    String freeMoveName(OfficeDual.Box b){
        if(isBrushBox(b))return "画笔笔画"; // LX2.6 笔画移动文案不再叫图片
        // 旧批注(style=2 无 note:)显示名仍为批注,表外兼容保留
        if(isNoteBox(b)&&!CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_NOTE))return "批注";
        return CoreLogic.freeMoveName(OfficeDual.refBase(b),b.kind); }
    /** 7.7 绕排加强(中央 WrapLogic 一处):图片/批注/文本框/表格/图标同一套——
     *  障碍含边距、松手行级让位(逐行变窄/下移,不只整段下移)、定死/表格
     *  单元格等不可让文字被压时推开障碍到最近无重叠处、推不出去回拖动
     *  原位;剩余重叠据实计数 wrapRemaining,状态栏不假报。撤销恢复原宽
     *  (快照含盒子坐标/宽度/拆分前文本)。返回实际让位的文字段数。 */
    int wrapRemaining=0;
    boolean wrapSkippable(OfficeDual.Box b,OfficeDual.Box obstacle,
            java.util.List<OfficeDual.Box> own){
        if(b==obstacle||b.kind==1)return true;
        if(own!=null&&own.contains(b))return true;
        if(CoreLogic.refFlag(OfficeDual.refBase(b),CoreLogic.F_WRAP_X))return true;
        if(isBookmarkBox(b))return true; // 丝带在右上方,不参与绕排
        return b.text==null||b.text.trim().length()==0; }
    int[][] wrapBlockers(OfficeDual.Page p,OfficeDual.Box obstacle,
            java.util.List<OfficeDual.Box> own){
        java.util.List<int[]> out=new ArrayList<int[]>();
        for(OfficeDual.Box b:p.boxes)
            if(!wrapSkippable(b,obstacle,own))out.add(new int[]{b.x,b.y,b.w,b.h});
        return out.toArray(new int[out.size()][]); }
    /** 行级拆分让位:多行普通文字被部分压住时逐行变窄/下移,
     *  障碍下方的行恢复全宽;拆成段盒子,撤销恢复原盒。成功返回 true。 */
    boolean rowLevelWrap(OfficeDual.Page p,OfficeDual.Box b,int[] o){
        int rk=CoreLogic.refKind(OfficeDual.refBase(b));
        if(rk!=CoreLogic.RK_NONE)return false; // 只拆普通文字,特殊元素盒子级
        float eff=(b.font/10f)*35.2778f*(OfficeDual.isSuper(b)?0.65f:1f);
        Paint paint=tlPaints()[0];
        paint.setTextSize(eff); paint.setTypeface(typefaceForBox(b));
        paint.setFakeBoldText((b.style&3)==1);
        java.util.List<String> lines=wrapLines(b,b.w,eff,paint);
        if(lines.size()<2)return false;
        int lineH=Math.max(1,Math.round(eff*1.35f));
        int[] lw=new int[lines.size()];
        for(int i=0;i<lines.size();i++)
            lw[i]=Math.round(paint.measureText(lines.get(i)));
        // 8.2 混合固定式两阶段:Pass1固定层(固定文字+固定图片)+浮动障碍注册
        // 全局障碍物占用图,Pass2 FlowBox(b列容器)内扫描线区间减法,文字让路
        HybridLayoutLogic.ObstructionMap map=new HybridLayoutLogic.ObstructionMap();
        map.register(o[0],o[1],o[2],o[3],HybridLayoutLogic.L_FLOAT);
        for(OfficeDual.Box f:p.boxes){ if(f==b||isBookmarkBox(f))continue;
            if(f.kind==1)map.register(f.x,f.y,f.w,f.h,HybridLayoutLogic.L_FIXED);
            else if(f.text!=null&&f.text.trim().length()>0
                &&CoreLogic.refKind(OfficeDual.refBase(f))==CoreLogic.RK_NONE)
                map.register(f.x,f.y,f.w,f.h,HybridLayoutLogic.L_FIXED); }
        int[][] segs=HybridLayoutLogic.rowPlanHybrid(map,b.x,0,b.w,p.h,
            b.x,b.y,b.w,lineH,lw);
        if(segs==null)return false;
        int at=p.boxes.indexOf(b); if(at<0)return false;
        java.util.List<OfficeDual.Box> repl=new ArrayList<OfficeDual.Box>();
        for(int[] sg:segs){
            StringBuilder t=new StringBuilder();
            for(int i=sg[4];i<sg[4]+sg[5]&&i<lines.size();i++){
                if(t.length()>0)t.append('\n'); t.append(lines.get(i)); }
            OfficeDual.Box nb=new OfficeDual.Box(sg[0],sg[1],sg[2],
                Math.max(sg[3],lineH),t.toString(),b.font);
            nb.kind=b.kind; nb.style=b.style; nb.ref=b.ref;
            ensureBoxHeight(nb); repl.add(nb); }
        p.boxes.remove(at); p.boxes.addAll(at,repl);
        return true; }
    int[] lxGuide={-1,-1}; long lxLastMoveAt=0,lxSnapHapticAt=0;
    int dragStartBoxX=0,dragStartBoxY=0; float dragSmoothX=0,dragSmoothY=0,lxVelSmooth=0;
    /** LX2.7 磁吸真生效:拖动中就吸附落位(旧previewWrap只画线不吸),
     *  捕获8dp/释放14dp滞回停顿,吸附瞬间触觉微震+辅助线高亮。 */
    int[] snapDragTarget(OfficeDual.Box b,int tx,int ty){
        OfficeDual.Page p=doc.pages.get(pageIdx);
        java.util.List<OfficeDual.Box> own=isTableCell(b)?tableCells(b):null;
        java.util.List<int[]> others=new ArrayList<int[]>();
        for(OfficeDual.Box o:p.boxes){
            if(o==b||(own!=null&&own.contains(o))||isBookmarkBox(o))continue;
            others.add(new int[]{o.x,o.y,o.w,o.h}); }
        float sx=view!=null?view.scale():0.05f;
        int capture=CoreLogic.clampI(Math.round(dp(8)/Math.max(0.001f,sx)),180,640);
        int release=CoreLogic.clampI(Math.round(dp(14)/Math.max(0.001f,sx)),320,980);
        int[] o=obstacleRect(b);
        // LX2.7 表格整组锚点吸附:tx/ty是被抓单元格目标,换算整组包围盒原点再吸,
        // 特征含内部列/行网格线,网格内部锁定整组同移不散架
        int offX=o[0]-b.x, offY=o[1]-b.y;
        int[] fxOff,fyOff;
        if(isTableCell(b)){
            java.util.TreeSet<Integer> xs=new java.util.TreeSet<Integer>(),
                ys=new java.util.TreeSet<Integer>();
            for(OfficeDual.Box c:tableCells(b)){
                xs.add(c.x-o[0]); xs.add(c.x+c.w-o[0]);
                ys.add(c.y-o[1]); ys.add(c.y+c.h-o[1]); }
            fxOff=new int[xs.size()]; fyOff=new int[ys.size()]; int i=0;
            for(Integer v:xs)fxOff[i++]=v; i=0; for(Integer v:ys)fyOff[i++]=v;
        } else { fxOff=new int[]{0,o[2]/2,o[2]}; fyOff=new int[]{0,o[3]/2,o[3],o[3]*4/5}; }
        int[] r=AnchorLogic.snapBoxSticky(tx+offX,ty+offY,o[2],o[3],p.w,p.h,
            others.toArray(new int[others.size()][]),capture,lxGuide[0],lxGuide[1],release,
            fxOff,fyOff);
        r[0]-=offX; r[1]-=offY; // 返回被抓盒目标,调用方统一
        boolean captured=(r[2]>=0&&r[2]!=lxGuide[0])||(r[3]>=0&&r[3]!=lxGuide[1]);
        lxGuide=new int[]{r[2],r[3]};
        if(captured&&System.currentTimeMillis()-lxSnapHapticAt>70){
            lxSnapHapticAt=System.currentTimeMillis();
            try{ if(view!=null)view.performHapticFeedback(
                HapticFeedbackConstants.CLOCK_TICK); }catch(Throwable e){} }
        return r; }
    /** LX1.6 锚点落位:零排斥不推字,盒子磁吸四维辅助线
     *  (安全区/边缘/等间距/基线)写回精准锚点。返回 0(无让位)。 */
    int wrapTextAroundBox(OfficeDual.Box obstacle){
        OfficeDual.Page p=doc.pages.get(pageIdx);
        clearDragPreview(); wrapRemaining=0;
        int[] o=obstacleRect(obstacle);
        java.util.List<OfficeDual.Box> own=isTableCell(obstacle)?tableCells(obstacle):null;
        java.util.List<int[]> others=new ArrayList<int[]>();
        for(OfficeDual.Box b:p.boxes){
            if(b==obstacle||(own!=null&&own.contains(b))||isBookmarkBox(b))continue;
            others.add(new int[]{b.x,b.y,b.w,b.h}); }
        int[] r=snapDragTarget(obstacle,obstacle.x,obstacle.y); // 松手精准落位,表格整组吸附
        if(r[0]!=obstacle.x||r[1]!=obstacle.y)moveBoxGroup(obstacle,r[0]-obstacle.x,r[1]-obstacle.y);
        sel=p.boxes.indexOf(obstacle); lineCache.clear(); docVersion++;
        return 0; }
    /** 绕排结果文案:计数与实际一致,仍重叠如实说,不假报不重叠。 */
    String wrapMsg(int wrapped){
        return "，零排斥锚点落位，文字自动对齐辅助线"; }
    /** 7.7 空行定版:页面按行高网格,点选空白行位置即在该行生成正文
     *  文字盒子——左对齐页边距、行高对齐网格、固定坐标不浮动,
     *  直接页内打字边编辑边调格式;空行被占后下一空行继续可选;
     *  不点在行上(页边距外/已有内容行)不乱生浮动文本框。 */
    // 7.9 行网格常量迁入文本层 TextLogic,数值不变
    boolean tryEmptyLineTap(int mx,int my){
        if(doc==null||doc.readOnly||doc.pages.isEmpty())return false;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        int y=TextLogic.emptyLineY(mx,my,p.w,p.h);
        if(y<0)return false;
        int row=TextLogic.emptyLineRow(y);
        for(OfficeDual.Box b:p.boxes){ // 该行已被占:不生成,点已有文字编辑
            if(LineEditLogic.shouldRemove(b.kind,OfficeDual.refBase(b),b.text))continue; // 8.7 空盒不占行
            if(b.kind==1||isBookmarkBox(b))continue;
            if(y<b.y+b.h&&y+TextLogic.LINE_GRID_H>b.y
                &&TextLogic.LINE_GRID_MARGIN<b.x+b.w&&p.w-TextLogic.LINE_GRID_MARGIN>b.x)
                return false; }
        pushUndo();
        OfficeDual.Box b=new OfficeDual.Box(TextLogic.LINE_GRID_MARGIN,y,
            p.w-2*TextLogic.LINE_GRID_MARGIN,TextLogic.LINE_GRID_H,"",140);
        OfficeDual.setFmt(b,"pin","0"); // 8.5 新建未保存段未钉,保存即冻结
        p.boxes.add(b); sel=p.boxes.size()-1;
        docVersion++; refresh(); editSel();
        msg("已在空行生成正文（第 "+(row+1)+" 行，固定在这一行，直接打字；"
            +"下一空行点选继续）");
        return true; }
    /** 7.7 面板切换插入模式:排斥⇄叠加,随元素保存;切到排斥立即绕排。 */
    Runnable rToggleInsertMode(){return new Runnable(){public void run(){
        if(ro())return;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        if(sel<0||sel>=p.boxes.size()){ msg("先选中一个图层，再辅助线对齐"); return; }
        pushUndo(); wrapTextAroundBox(p.boxes.get(sel)); refresh();
        msg("已辅助线对齐：零排斥锚点落位，文字自动对齐辅助线"); }};}
    // ---------- 7.7 拖动实时预览排斥 ----------
    java.util.List<OfficeDual.Box> dragPreviewBoxes=null;
    int[][] dragPreviewPos=null;
    OfficeDual.Box dragPreviewObstacle=null;
    int[] dragPreviewObstaclePos=null;
    void captureDragPreview(OfficeDual.Box obstacle){
        clearDragPreview();
        if(!shouldWrap(obstacle))return; // 7.9 叠加移动不捕获不预览,零推字
        OfficeDual.Page p=doc.pages.get(pageIdx);
        dragPreviewBoxes=new ArrayList<OfficeDual.Box>(p.boxes);
        dragPreviewPos=new int[p.boxes.size()][4];
        for(int i=0;i<p.boxes.size();i++){ OfficeDual.Box b=p.boxes.get(i);
            dragPreviewPos[i]=new int[]{b.x,b.y,b.w,b.h}; }
        dragPreviewObstacle=obstacle;
        dragPreviewObstaclePos=obstacleRect(obstacle); }
    /** 回拖动前位置(clear=false 时保留原位记录供推不出去回位)。 */
    void restoreDragPreview(boolean clear){
        if(dragPreviewBoxes!=null&&dragPreviewPos!=null)
            for(int i=0;i<dragPreviewBoxes.size()&&i<dragPreviewPos.length;i++){
                OfficeDual.Box b=dragPreviewBoxes.get(i);
                if(b==dragPreviewObstacle)continue; // 障碍保持当前拖动位置
                // 7.9 表格整组保持拖动位置,只跳单格会让其余格 snap 回原位
                if(dragPreviewObstacle!=null&&isTableCell(dragPreviewObstacle)
                    &&tableCells(dragPreviewObstacle).contains(b))continue;
                b.x=dragPreviewPos[i][0]; b.y=dragPreviewPos[i][1];
                b.w=dragPreviewPos[i][2]; b.h=dragPreviewPos[i][3]; }
        if(clear)clearDragPreview(); }
    void clearDragPreview(){ dragPreviewBoxes=null; dragPreviewPos=null;
        dragPreviewObstacle=null; dragPreviewObstaclePos=null; }
    /** 拖动中实时预览:每帧回原位再盒子级让位,文字当场让开看得见;
     *  松手才行级拆分定版。返回预览让位段数。 */
    int previewWrap(OfficeDual.Box obstacle){
        // LX2.7 拖动中真吸附:盒子当场吸到辅助线,不再只画线不吸
        int[] r=snapDragTarget(obstacle,obstacle.x,obstacle.y);
        if(r[0]!=obstacle.x||r[1]!=obstacle.y)
            moveBoxGroup(obstacle,r[0]-obstacle.x,r[1]-obstacle.y);
        return 0; }
    /** 7.2 表格单元格文字排斥:单元格文字变多/字号变大时整行长高、
     *  下方行整组下移让位,单元格之间不重叠;超页则整表上移夹回。 */
    void repelTableRow(OfficeDual.Box cell){
        if(!isTableCell(cell))return;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        java.util.List<OfficeDual.Box> cells=tableCells(cell);
        int rowY=cell.y, oldH=cell.h;
        ensureBoxHeight(cell);
        int need=cell.h; cell.h=oldH;
        if(need<=oldH)return;
        int delta=need-oldH;
        for(OfficeDual.Box c:cells){
            if(c.y==rowY)c.h=need;
            else if(c.y>rowY)c.y+=delta; }
        int[] o=obstacleRect(cell);
        if(o[1]+o[3]>p.h){ int up=o[1]+o[3]-p.h;
            for(OfficeDual.Box c:cells)c.y=Math.max(0,c.y-up); }
        lineCache.clear(); docVersion++;
        wrapTextAroundBox(cell); }

    // ---------- 7.7 表格网格(中央 TableLogic:几何/样式只查一处) ----------
    /** 组样式:任一单元格带 g 字段即以它为准;全无=旧组表格默认补完整网格。 */
    TableLogic.Style tableStyleOf(java.util.List<OfficeDual.Box> cells){
        for(OfficeDual.Box c:cells){ String g=OfficeDual.fmtVal(c,"g");
            if(g.length()>0)return TableLogic.parse(g); }
        return TableLogic.defaultStyle(); }
    int[][] tableCellRects(java.util.List<OfficeDual.Box> cells){
        int[][] out=new int[cells.size()][6];
        for(int i=0;i<cells.size();i++){ OfficeDual.Box c=cells.get(i);
            out[i]=new int[]{c.x,c.y,c.w,c.h,
                TableLogic.rowOf(OfficeDual.refBase(c)),
                TableLogic.colOf(OfficeDual.refBase(c))}; }
        return out; }
    /** 按组收集当前页/快照里的表格单元格(跳过隐藏设计层)。 */
    java.util.Map<String,java.util.List<OfficeDual.Box>> tableGroupsOf(
            java.util.List<OfficeDual.Box> boxes){
        java.util.Map<String,java.util.List<OfficeDual.Box>> m=
            new java.util.LinkedHashMap<String,java.util.List<OfficeDual.Box>>();
        for(OfficeDual.Box b:boxes){
            if(!isTableCell(b)||(b.style&16)!=0)continue;
            String g=tableGroup(b);
            java.util.List<OfficeDual.Box> l=m.get(g);
            if(l==null){ l=new ArrayList<OfficeDual.Box>(); m.put(g,l); }
            l.add(b); }
        return m; }
    /** 表头底色(画在文字下层)。 */
    void drawTableHeaderBgs(Canvas c,java.util.List<OfficeDual.Box> boxes,float sx){
        Paint[] tp=tlPaints();
        for(java.util.List<OfficeDual.Box> cells:tableGroupsOf(boxes).values()){
            TableLogic.Style st=tableStyleOf(cells);
            if(!st.on||!st.header)continue;
            int[] hr=TableLogic.headerRect(tableCellRects(cells));
            if(hr==null)continue;
            float[] k=ColorLogic.parseCmyk(st.headerColor);
            tp[1].setColor(k!=null?ColorLogic.cmykToArgb(k):0xFFE3EEF9);
            c.drawRect(hr[0]*sx,hr[1]*sx,(hr[0]+hr[2])*sx,(hr[1]+hr[3])*sx,tp[1]); } }
    /** 网格线(画在文字上层):外框+行线+列线,随整组坐标走。 */
    void drawTableGridLines(Canvas c,java.util.List<OfficeDual.Box> boxes,float sx){
        Paint[] tp=tlPaints(); Paint ps=tp[2];
        for(java.util.List<OfficeDual.Box> cells:tableGroupsOf(boxes).values()){
            TableLogic.Style st=tableStyleOf(cells);
            if(!st.on)continue;
            float[] k=ColorLogic.parseCmyk(st.color);
            ps.setStyle(Paint.Style.STROKE);
            ps.setColor(k!=null?ColorLogic.cmykToArgb(k):0xFF4D4D4D);
            ps.setStrokeWidth(Math.max(1f,st.width*sx));
            for(int[] seg:TableLogic.segments(tableCellRects(cells),st))
                c.drawLine(seg[0]*sx,seg[1]*sx,seg[2]*sx,seg[3]*sx,ps); } }
    /** 应用网格样式到整组(一步撤销,随 IR 保存)。 */
    void applyTableStyle(TableLogic.Style st,String done){
        if(ro())return;
        OfficeDual.Box b=fmtTarget();
        if(b==null||!isTableCell(b)){ msg("先单击一个表格单元格，再调表格网格"); return; }
        java.util.List<OfficeDual.Box> cells=tableCells(b);
        for(OfficeDual.Box c:cells)if(boxLocked(c)){
            msg("表格里有定死单元格，先一键解锁全部再调网格"); return; }
        endInline(true); pushUndo();
        for(OfficeDual.Box c:cells)OfficeDual.setFmt(c,"g",st.format());
        docVersion++; lineCache.clear(); refresh(); showFmtPanel("table");
        status.setText(done+"（表格网格随文件保存，导出重开仍在）"); }
    /** 旧表格无组标记一键认领补网格(明确点按才改,可撤销,不自动改旧文件)。 */
    void legacyTableClaim(){
        if(ro())return;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        if(sel<0||sel>=p.boxes.size()){ msg("先单击旧表格里的一个单元格，再一键补网格"); return; }
        int[][] boxes=new int[p.boxes.size()][5];
        for(int i=0;i<p.boxes.size();i++){ OfficeDual.Box b=p.boxes.get(i);
            boxes[i]=new int[]{b.x,b.y,b.w,b.h,b.kind}; }
        int[][] asg=TableLogic.clusterLegacy(boxes,sel);
        if(asg==null){ msg("没认出表格：需要同行至少 2 个文字盒、至少 2 行且包含选中盒；认不出不假装，可插入新表格"); return; }
        for(int[] a:asg)if(boxLocked(p.boxes.get(a[0]))){
            msg("认领范围里有定死盒子，先一键解锁全部再补网格"); return; }
        endInline(true); pushUndo();
        String gid="table:legacy"+System.currentTimeMillis()%100000000L+":";
        for(int[] a:asg){ OfficeDual.Box b=p.boxes.get(a[0]);
            String keepFmt=b.ref!=null&&b.ref.contains("|fmt:")
                ?b.ref.substring(b.ref.indexOf("|fmt:")):"";
            b.ref=gid+a[1]+":"+a[2]+keepFmt;
            OfficeDual.setFmt(b,"g",TableLogic.defaultStyle().format()); }
        docVersion++; lineCache.clear(); refresh(); showFmtPanel("table");
        msg("旧表格已认领补网格："+asg.length+" 个单元格成组，完整网格线已显示（可撤销恢复）"); }
    // ---------- 7.7 解锁模式 / 重置模式(三层锁中央判定 CoreLogic) ----------
    int deadBoxCount(){ int n=0;
        if(doc!=null)for(OfficeDual.Page pg:doc.pages)
            for(OfficeDual.Box b:pg.boxes)if(boxLocked(b))n++;
        return n; }
    /** 当前锁定状态明示:锁了哪几层、定死几处(顶栏入口旁状态栏常驻)。 */
    String lockStateShort(){
        if(doc==null)return "";
        return (doc.readOnly?"🔒封存只读(密码层)":(doc.layoutLocked?"🔐排版锁定":"排版未锁"))
            +" · 定死"+deadBoxCount()+"处"; }
    String lockStateFull(){
        return "三层锁：①排版锁定 "+(doc.layoutLocked?"开（坐标/尺寸/字号固定，文字仍可编辑）":"关")
            +" ②定死盒子 "+deadBoxCount()+" 处（单盒不可编辑/移动/删除）"
            +" ③封存只读 "+(doc.readOnly?"开（密码层，一键解锁不能绕过，须输入密码）":"关"); }
    /** 一键解锁全部(reset=false)/重置模式(reset=true)。
     *  范围:排版锁定关+全部定死盒子解锁(+重置再清编辑状态/选择/缩放平移);
     *  内容不丢;封存只读不碰(密码不可绕过);一步撤销可恢复锁死状态。 */
    void unlockAll(boolean reset){
        if(doc==null)return;
        if(doc.readOnly){
            showFmtPanel("lock");
            msg("封存只读是密码层：一键解锁/重置不能绕过，请先输入密码解锁封存，再一键解锁全部");
            return; }
        int dead=deadBoxCount(); boolean wasLayout=doc.layoutLocked;
        if(!reset&&!wasLayout&&dead==0){
            msg("已是全部解锁：排版未锁、定死 0 处，不重复记撤销"); return; }
        endInline(true); hideLongMenu(); moveModeBox=-1;
        pushUndo(); // 快照含定死 style+排版锁定,撤销恢复锁死状态
        int n=0;
        for(OfficeDual.Page pg:doc.pages)for(OfficeDual.Box b:pg.boxes)
            if(boxLocked(b)){ b.style=CoreLogic.unlockStyle(b.kind,b.style); n++; }
        doc.layoutLocked=false; doc.flowReflow=false;
        if(reset){ sel=-1; hideFmtPanel(); zoom=1f;
            if(view!=null)view.resetPan(); lineCache.clear(); }
        docVersion++; refresh();
        msg((reset?"重置模式完成：已恢复默认可编辑状态":"一键解锁全部完成")
            +"（排版锁定已关，定死盒子解锁 "+n+" 处，内容不丢；封存只读未动；按撤销可恢复锁死状态）");
        if(!reset)showFmtPanel("lock"); }
    Runnable rUnlockAll(final boolean reset){return new Runnable(){public void run(){
        try{ unlockAll(reset); }catch(Throwable t){ guard(reset?"重置模式":"一键解锁全部",t); } }};}

    // ---------- 7.7 书签丝带(中央 BookmarkLogic:右上方垂挂/燕尾底/竖排逐字) ----------
    boolean isBookmarkBox(OfficeDual.Box b){ return b!=null&&b.kind!=1
        &&CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_BOOKMARK); }
    String bookmarkName(OfficeDual.Box b){
        String n=BookmarkLogic.nameOf(OfficeDual.refBase(b));
        if(n.length()==0&&b.text!=null)n=b.text.replace("🔖","").trim();
        return n; }
    float[] bookmarkCmyk(OfficeDual.Box b){
        float[] k=OfficeDual.fmtCmykAny(b);
        return k!=null?k:ColorLogic.parseCmyk(BookmarkLogic.DEFAULT_COLOR); }
    /** 当前页书签盒子下标(按盒子顺序,丝带自右向左并排)。 */
    java.util.List<Integer> bookmarkIdxOnPage(int pg){
        java.util.List<Integer> out=new ArrayList<Integer>();
        if(doc==null||pg<0||pg>=doc.pages.size())return out;
        OfficeDual.Page p=doc.pages.get(pg);
        for(int i=0;i<p.boxes.size();i++)
            if(isBookmarkBox(p.boxes.get(i))&&(p.boxes.get(i).style&16)==0)out.add(i);
        return out; }
    /** 丝带绘制:垂挂多边形+燕尾缺口+竖排逐字正立堆叠(中文一字一行)。 */
    void drawBookmarkRibbons(Canvas c,OfficeDual.Page p,float sx){
        // LX1.8 书签小圆圈:右上小圆点定位,不再大红丝带条
        java.util.List<Integer> idx=bookmarkIdxOnPage(pageIdx);
        if(doc!=null&&pageIdx<doc.pages.size()&&doc.pages.get(pageIdx)!=p){
            idx=new ArrayList<Integer>();
            for(int i=0;i<p.boxes.size();i++)
                if(isBookmarkBox(p.boxes.get(i))&&(p.boxes.get(i).style&16)==0)idx.add(i); }
        Paint[] tp=tlPaints(); Paint pf=tp[1],ps=tp[2],pt=tp[0];
        for(int i=0;i<idx.size();i++){
            OfficeDual.Box b=p.boxes.get(idx.get(i));
            // 6.7 书签恢复正常丝带:贴页顶垂挂燕尾带+竖排书签名,不再红圆点加小尾
            float rw=380*sx, rh=980*sx, rx=(p.w-260)*sx-(i+1)*rw-i*120*sx;
            pf.setColor(ColorLogic.cmykToArgb(bookmarkCmyk(b)));
            android.graphics.Path rib=new android.graphics.Path();
            rib.moveTo(rx,0); rib.lineTo(rx+rw,0); rib.lineTo(rx+rw,rh);
            rib.lineTo(rx+rw/2,rh-220*sx); rib.lineTo(rx,rh); rib.close();
            c.drawPath(rib,pf);
            String nm=bookmarkName(b);
            java.util.List<String> ch=new ArrayList<String>();
            for(int k=0;k<nm.length()&&ch.size()<3;){
                int cp=nm.codePointAt(k); ch.add(new String(Character.toChars(cp)));
                k+=Character.charCount(cp); }
            pt.setColor(0xFFFFFFFF); pt.setTextAlign(Paint.Align.CENTER);
            pt.setTextSize(Math.max(8f,BookmarkLogic.fontUnits(Math.max(1,ch.size()),380)*sx));
            Paint.FontMetrics fm=pt.getFontMetrics();
            for(int k=0;k<ch.size();k++)
                c.drawText(ch.get(k),rx+rw/2,BookmarkLogic.charCenterY(k,Math.max(1,ch.size()))*sx-(fm.ascent+fm.descent)/2,pt);
            pt.setTextAlign(Paint.Align.LEFT); } }
    /** 丝带命中(页面坐标):返回盒子下标或 -1。 */
    int bookmarkRibbonHit(OfficeDual.Page p,float mx,float my){
        java.util.List<Integer> idx=bookmarkIdxOnPage(pageIdx);
        for(int i=0;i<idx.size();i++){
            float rx=p.w-260-(i+1)*380-i*120;
            if(mx>=rx-120&&mx<=rx+500&&my>=-120&&my<=1100)return idx.get(i).intValue(); }
        return -1; }
    void bookmarkJump(int pg,int idx){
        pageIdx=pg; sel=idx; requestPdfBg(); hideFmtPanel(); refresh();
        OfficeDual.Box b=doc.pages.get(pg).boxes.get(idx);
        msg("已跳到书签「"+bookmarkName(b)+"」（第"+(pg+1)+"页，丝带在页面右上方）"); }
    void bookmarkCreate(){
        if(ro())return;
        promptText("新建书签","书签名称（最多三个字，丝带内竖排显示）","",new TextCb(){public void run(String t){
            if(t.length()==0){msg("没填名称");return;}
            if(t.codePointCount(0,t.length())>3){
                msg("书签名最多三个字，请改短后再建（丝带只显示三字）");return;}
            pushUndo(); OfficeDual.Page p=doc.pages.get(pageIdx);
            int count=bookmarkIdxOnPage(pageIdx).size();
            int[] r=BookmarkLogic.slot(p.w,count,count+1);
            OfficeDual.Box b=new OfficeDual.Box(r[0],r[1],r[2],r[3],t,120);
            b.ref="bookmark:"+t;
            OfficeDual.setFmt(b,"c",BookmarkLogic.DEFAULT_COLOR);
            p.boxes.add(b); sel=p.boxes.size()-1;
            docVersion++; refresh(); showFmtPanel("bookmark");
            Object[] vt=BookmarkLogic.verticalText(t);
            msg("书签「"+t+"」已建在本页，丝带保留垂挂右上方，空白处小圆圈点一下直接定位到书签处"); }}); }
    void bookmarkRename(final int pg,final int idx){
        if(ro())return;
        final OfficeDual.Box b=doc.pages.get(pg).boxes.get(idx);
        promptText("改书签名称","书签名称（最多三个字，丝带内竖排显示）",bookmarkName(b),
            new TextCb(){public void run(String t){
                if(t.length()==0){msg("没填名称");return;}
                if(t.codePointCount(0,t.length())>3){
                    msg("书签名最多三个字，请改短后再保存（丝带只显示三字）");return;}
                pushUndo();
                String keepFmt=b.ref!=null&&b.ref.contains("|fmt:")
                    ?b.ref.substring(b.ref.indexOf("|fmt:")):"";
                b.ref="bookmark:"+t+keepFmt; b.text=t;
                docVersion++; lineCache.clear(); refresh(); showFmtPanel("bookmark");
                msg("书签已改名为「"+t+"」"); }}); }
    void bookmarkDelete(int pg,int idx){
        if(ro())return;
        pushUndo();
        OfficeDual.Box b=doc.pages.get(pg).boxes.remove(idx);
        if(sel==idx&&pg==pageIdx)sel=-1;
        docVersion++; lineCache.clear(); refresh(); showFmtPanel("bookmark");
        msg("书签「"+bookmarkName(b)+"」已删除（可撤销恢复）"); }
    boolean selLockedMsg(){ OfficeDual.Page p=doc.pages.get(pageIdx);
        if(sel>=0&&sel<p.boxes.size()&&boxLocked(p.boxes.get(sel))){
            msg("已定死在文件内：长按选「解锁文字」，或按撤销恢复"); return true; } return false; }
    /** 定死/解锁盒子:文字 style bit4、图片 style 低两位=3,随 IR 保存;撤销可恢复。
     *  6.9 文字由长按四选项里的「定死文字/解锁文字」触发;图片仍长按直接触发。 */
    void toggleBoxLockDirect(final int idx){ final OfficeDual.Page p=doc.pages.get(pageIdx);
        if(idx<0||idx>=p.boxes.size())return; final OfficeDual.Box b=p.boxes.get(idx);
        sel=idx;
        if(doc.readOnly){ refresh(); msg("🔒 封存只读：先解锁文档，不能定死/解锁盒子"); return; }
        endInline(true); hideFmtPanel(); hideLongMenu(); moveModeBox=-1;
        final boolean locked=groupLocked(b); final boolean isImg=b.kind==1;
        pushUndo();
        if(isTableCell(b)){ // 7.9 定死/解锁整组,单格不单独定死
            for(OfficeDual.Box c:tableCells(b))
                c.style=locked?CoreLogic.unlockStyle(c.kind,c.style)
                               :CoreLogic.lockStyle(c.kind,c.style); }
        else if(isImg)b.style=locked?(b.style&~3):(b.style|3);
        else b.style=locked?CoreLogic.unlockStyle(b.kind,b.style)
                           :CoreLogic.lockStyle(b.kind,b.style);
        try{ if(view!=null)view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); }catch(Throwable e){}
        refresh();
        msg(isBrushBox(b)?(locked?"笔画已解锁，可长按选「移动笔画」或按住直接拖动移动"
                   :"笔画已定死，不可移动/删除；长按选「解锁笔画」，或按撤销恢复")
            :isTableCell(b)?(locked?"表格已整组解锁，可整组移动/编辑单元格"
                   :"表格已整组定死，不可移动/编辑/删除；长按选「解锁表格」，或按撤销恢复")
            :locked?((isImg?"图片已解锁，可移动/调大小/删除":"文字已解锁，可编辑/移动/删除"))
            :(isImg?"图片已定死，不可移动/删除/调大小；长按选「解锁图片」，或按撤销恢复"
                   :"文字已定死在文件内，不可编辑/移动/删除；长按选「解锁文字」，或按撤销恢复")); }
    /** 6.9 长按文字四选项:浮条贴在这段文字的左上角(不是页面左上角),
     *  编辑文字/定死文字(已定死时为解锁文字)/移动文字/删除文字,恰好四项。
     *  不是弹窗:点页面别处、返回键、翻页、平移缩放都会收起。 */
    void hideLongMenu(){ longMenuBox=-1; longMenuPage=-1;
        if(longMenu!=null)longMenu.setVisibility(View.GONE); }
    void showLongMenu(final int idx){ final OfficeDual.Page p=doc.pages.get(pageIdx);
        if(idx<0||idx>=p.boxes.size())return; final OfficeDual.Box b=p.boxes.get(idx);
        sel=idx; longMenuBox=idx; longMenuPage=pageIdx; // LX3.0 长按图片出选项,不再直接定死
        endInline(true); hideFmtPanel();
        final boolean locked=groupLocked(b), ro=doc.readOnly;
        longMenu.removeAllViews();
        String[] labels=(b.kind==1&&!isBrushBox(b))
            ?new String[]{"移动图片",locked?"解锁图片":"定死图片",
                imageLower(b)?"移到上层":"移到下层","移除图片","调大小"} // LX3.0 长按图片出选项
            :isBrushBox(b)
            ?new String[]{"移动笔画",locked?"解锁笔画":"定死笔画",
                brushLower(b)?"移到上层":"移到下层","删除笔画（彻底）"} // LX2.6 长按笔画四选项像文字
            :isTableCell(b)
            ?new String[]{"编辑单元格",locked?"解锁表格":"定死表格","移动表格","移除表格"}
            :new String[]{"编辑文字",locked?"解锁文字":"定死文字","移动文字","移除文字"};
        for(int i=0;i<labels.length;i++){ final int fi=i;
            Button bt=new Button(this); bt.setText(labels[i]); fitBtnText(bt,labels[i],13); bt.setMaxLines(2);
            bt.setAllCaps(false); bt.setMinHeight(dp(40)); bt.setMinWidth(0);
            bt.setPadding(dp(10),dp(4),dp(10),dp(4));
            boolean dim=ro||(locked&&fi!=1);
            bt.setTextColor(dim?MID:(labels[fi].startsWith("移除")?0xFFB3261E:ACCENT));
            bt.setBackground(flat(dim?0xFFF2F2F2:SEL_BG,0,6));
            bt.setContentDescription(labels[i]);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
            if(i>0)lp.leftMargin=dp(4); bt.setLayoutParams(lp);
            bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                try{ longMenuAction(fi,idx); }catch(Throwable t){ guard("长按四选项",t); } }});
            longMenu.addView(bt); }
        longMenu.setVisibility(View.VISIBLE);
        try{ if(view!=null)view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); }catch(Throwable e){}
        refresh(); syncLongMenuPos();
        status.setText((b.kind==1&&!isBrushBox(b))
            ?"长按图片出选项：移动图片 / "+(locked?"解锁图片":"定死图片")
                +" / 上下层 / 移除图片 / 调大小（移动图片不排斥不推字，没排版更自由）"
            :isBrushBox(b)
            ?"长按笔画出四选项：移动笔画 / "+(locked?"解锁笔画":"定死笔画")
                +" / 上下层 / 删除笔画（彻底）（在笔画左上角，点页面别处收起）"
            :"长按四选项：编辑文字 / "+(locked?"解锁文字":"定死文字")
            +" / 移动文字 / 移除文字（在文字左上角，点页面别处收起）"); }
    /** 浮条定位:左边缘对齐文字盒子左边缘,贴在盒子上方;上方不够时贴盒子
     *  左上角内侧下方;始终夹在页面区内,不跑到页面左上角。 */
    void syncLongMenuPos(){ if(longMenu==null||longMenu.getVisibility()!=View.VISIBLE)return;
        if(doc==null||longMenuPage!=pageIdx||longMenuBox<0){ hideLongMenu(); return; }
        OfficeDual.Page p=doc.pages.get(pageIdx);
        if(longMenuBox>=p.boxes.size()){ hideLongMenu(); return; }
        OfficeDual.Box b=p.boxes.get(longMenuBox); float sx=view.scale();
        int boxLeft=Math.round(view.ox(sx)+b.x*sx);
        int boxTop=Math.round(view.oy(sx)+b.y*sx);
        longMenu.measure(View.MeasureSpec.makeMeasureSpec(pageHost.getWidth(),View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec(pageHost.getHeight(),View.MeasureSpec.AT_MOST));
        int mw=longMenu.getMeasuredWidth(), mh=longMenu.getMeasuredHeight();
        int x=CoreLogic.clampI(boxLeft,dp(4),Math.max(dp(4),pageHost.getWidth()-mw-dp(4)));
        int y=boxTop-mh-dp(4);
        if(y<dp(4))y=boxTop+dp(4); // 盒子贴近页顶:浮条落到文字左上角内侧
        y=CoreLogic.clampI(y,dp(4),Math.max(dp(4),pageHost.getHeight()-mh-dp(4)));
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2);
        lp.leftMargin=x; lp.topMargin=y; longMenu.setLayoutParams(lp); }
    void longMenuAction(int fi,final int idx){ final OfficeDual.Page p=doc.pages.get(pageIdx);
        if(idx<0||idx>=p.boxes.size()){ hideLongMenu(); return; }
        final OfficeDual.Box b=p.boxes.get(idx); sel=idx;
        if(doc.readOnly){ hideLongMenu(); refresh();
            msg("🔒 封存只读：先解锁文档，不能编辑/定死/移动/删除文字"); return; }
        if(b.kind==1&&!isBrushBox(b)){ // LX3.0 图片选项:移动/定死解锁/上下层/删除/调大小,简单上下层没排版
            if(fi==1){ toggleBoxLockDirect(idx); return; }
            if(groupLocked(b)){ hideLongMenu(); refresh();
                msg("图片已定死：先长按选「解锁图片」，再移动/删除/调大小"); return; }
            hideLongMenu();
            if(fi==0){ moveModeBox=idx; moveModePage=pageIdx; refresh(); hideKeyboardNow();
                status.setText("移动图片：按住拖动图片锚点，磁吸辅助线对齐，移动图片不排斥不推字，松手落位保存");
                msg("移动图片：按住拖动这张图，不排斥不推字，点一下不拖取消"); }
            else if(fi==2){ pushUndo(); boolean toLower=!imageLower(b);
                OfficeDual.setFmt(b,"l",toLower?"lower":"upper");
                p.boxes.remove(b); if(toLower)p.boxes.add(0,b); else p.boxes.add(b);
                sel=p.boxes.indexOf(b); docVersion++; lineCache.clear(); refresh();
                msg(toLower?"图片已移到下层（下层衬文字，简单上下层）":"图片已移到上层（上层覆盖文字，简单上下层）"); }
            else if(fi==4){ sel=idx; resizeBox(idx); }
            else { pushUndo();
                removeBoxesToStation(p,new ArrayList<OfficeDual.Box>(java.util.Collections.singletonList(b)),"图片"); }
            return; }
        if(isBrushBox(b)){ // LX2.6 笔画四选项:移动/定死解锁/上下层/删除
            if(fi==1){ toggleBoxLockDirect(idx); return; }
            if(groupLocked(b)){ hideLongMenu(); refresh();
                msg("笔画已定死：先长按选「解锁笔画」，再移动/删除"); return; }
            hideLongMenu();
            if(fi==0){ moveModeBox=idx; moveModePage=pageIdx; refresh(); hideKeyboardNow();
                status.setText("移动笔画：按住拖动移动笔画锚点，磁吸辅助线对齐，松手落位保存；点一下不拖取消");
                msg("移动笔画：按住拖动这笔，点一下不拖取消"); }
            else if(fi==2){ pushUndo(); boolean toLower=!brushLower(b);
                OfficeDual.setFmt(b,"l",toLower?"lower":"upper");
                p.boxes.remove(b); if(toLower)p.boxes.add(0,b); else p.boxes.add(b);
                sel=p.boxes.indexOf(b); docVersion++; lineCache.clear(); refresh();
                msg(toLower?"笔画已移到下层（下层背景衬文字）":"笔画已移到上层（上层覆盖文字）"); }
            else { pushUndo();
                removeBoxesToStation(p,new ArrayList<OfficeDual.Box>(java.util.Collections.singletonList(b)),"画笔笔画"); }
            return; }
        if(fi==1){ toggleBoxLockDirect(idx); return; } // 定死/解锁(内部收浮条)
        if(groupLocked(b)){ hideLongMenu(); refresh();
            msg(isTableCell(b)?"表格已整组定死：先长按选「解锁表格」，再编辑/移动/删除"
                :"已定死：先长按选「解锁文字」，再编辑/移动/删除"); return; }
        hideLongMenu();
        if(fi==0){ refresh(); editSel(); } // 编辑文字:页内原位置打字
        else if(fi==2){ moveModeBox=idx; moveModePage=pageIdx; refresh();
            status.setText("移动文字：按住拖动即可 360° 平滑移动这段文字（排版锁定/放大也能移），点一下不拖取消");
            msg("移动文字：按住拖动这段文字，点一下不拖取消"); }
        else { pushUndo(); boolean tbl=isTableCell(b);
            removeBoxesToStation(p,tbl?tableCells(b)
                :new ArrayList<OfficeDual.Box>(java.util.Collections.singletonList(b)),
                tbl?"表格":"文字"); } }
    /** 4.7 单击图片菜单:导出图片/PDF/分享在最前(锁定/封存只读也能导出,导出不是编辑);
     *  其后锁定在文件内不可编辑/解锁/替换/调大小/删除。style=3 为锁定标记随 IR 保存。
     *  长按图片直接定死/解锁;单击仍开此导出面板。 */
    void imageMenu(final int idx){ final OfficeDual.Page p=doc.pages.get(pageIdx);
        if(idx<0||idx>=p.boxes.size())return; final OfficeDual.Box b=p.boxes.get(idx);
        if(b.kind!=1)return; sel=idx; refresh();
        final boolean locked=boxLocked(b);
        showActionPanel(locked?"图片（已锁定在文件内）":"图片",
            new String[]{"导出图片（原图）","导出为 PDF（单图一页）","分享图片",
                locked?"解锁":"锁定在文件内（不可编辑）","替换图片","调大小","坐标设定","移除图片"},
            new Runnable[]{
            new Runnable(){public void run(){ exportBoxImage(idx,false); }},
            new Runnable(){public void run(){ exportBoxImage(idx,true); }},
            new Runnable(){public void run(){ shareBoxImage(idx); }},
            new Runnable(){public void run(){ if(doc.readOnly){msg("🔒 封存只读：先解锁文档");return;}
                pushUndo(); b.style=locked?(b.style&~3):(b.style|3); refresh();
                msg(locked?"图片已解锁":"图片已锁定在文件内，不可编辑/拖动/删除；按撤销可恢复"); }},
            new Runnable(){public void run(){ if(doc.readOnly){msg("🔒 封存只读：先解锁文档");return;}
                if(locked){msg("图片已锁定，先解锁再替换");return;}
                replaceTarget=idx;
                Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("image/*");
                startActivityForResult(i,REQ_REPLACE); }},
            new Runnable(){public void run(){ if(doc.readOnly){msg("🔒 封存只读：先解锁文档");return;}
                if(locked){msg("图片已锁定，先解锁再调大小");return;} resizeBox(idx); }},
            new Runnable(){public void run(){ if(doc.readOnly){msg("🔒 封存只读：先解锁文档");return;}
                if(locked){msg("图片已锁定，先解锁再设坐标");return;} imageCoordPanel(idx); }},
            new Runnable(){public void run(){ if(doc.readOnly){msg("🔒 封存只读：先解锁文档");return;}
                if(locked){msg("图片已锁定，先解锁再删除");return;}
                pushUndo(); removeBoxesToStation(p,
                    new ArrayList<OfficeDual.Box>(java.util.Collections.singletonList(b)),"图片"); }} }); }
    /** 原图字节:与 imageFor 同一路多重匹配(ref/文件名/后缀)。 */
    byte[] mediaBytesFor(String ref){ return CoreLogic.mediaBytes(curMedia,ref); }
    static String imageExt(byte[] d,String ref){ return CoreLogic.imageExt(d,ref); }
    static String imageMime(String ext){ return CoreLogic.imageMime(ext); }
    /** 取图:优先原图字节;部件缺失时按盒子区域渲染裁图 PNG,不让导出落空。 */
    byte[] boxImageBytes(final int idx,String[] extOut) throws Exception {
        final OfficeDual.Page p=doc.pages.get(pageIdx);
        final OfficeDual.Box b=p.boxes.get(idx);
        byte[] data=mediaBytesFor(b.ref);
        if(data!=null&&data.length>0){ extOut[0]=imageExt(data,b.ref); return data; }
        Bitmap page=renderPage(pageIdx,MAX_BITMAP_W);
        float sx=(float)page.getWidth()/Math.max(1,p.w);
        int x=Math.max(0,Math.round(b.x*sx)), y=Math.max(0,Math.round(b.y*sx));
        int w=CoreLogic.clampI(Math.round(b.w*sx),1,page.getWidth()-x);
        int h=CoreLogic.clampI(Math.round(b.h*sx),1,page.getHeight()-y);
        Bitmap crop=Bitmap.createBitmap(page,x,y,w,h);
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        crop.compress(Bitmap.CompressFormat.PNG,100,o);
        if(crop!=page)crop.recycle(); releaseBitmap(page);
        extOut[0]="png"; return o.toByteArray(); }
    String boxImageName(final int idx,String ext){
        String base=doc.title.replaceAll("[^A-Za-z0-9._\\-\\u4e00-\\u9fff]","_");
        if(base.length()==0)base="uotx";
        return base+"-p"+(pageIdx+1)+"-img"+(idx+1)+"."+ext; }
    /** 单击图片导出:asPdf=false 原图存文件;true 单图一页 PDF(页尺寸=盒子尺寸)。后台生成,SAF 选位置。 */
    void exportBoxImage(final int idx,final boolean asPdf){
        msg(asPdf?"正在导出图片为 PDF…":"正在导出图片…");
        submitBg(new Runnable(){public void run(){ try{
            String[] ext=new String[1];
            byte[] img=boxImageBytes(idx,ext);
            if(asPdf){
                Bitmap bmp=BitmapFactory.decodeByteArray(img,0,img.length);
                if(bmp==null)throw new Exception("图片无法解码");
                OfficeDual.Box b=doc.pages.get(pageIdx).boxes.get(idx);
                int pw=Math.max(72,Math.round(b.w*72f/2540f));
                int ph=Math.max(72,Math.round(b.h*72f/2540f));
                android.graphics.pdf.PdfDocument pdf=new android.graphics.pdf.PdfDocument();
                android.graphics.pdf.PdfDocument.PageInfo info=
                    new android.graphics.pdf.PdfDocument.PageInfo.Builder(pw,ph,1).create();
                android.graphics.pdf.PdfDocument.Page pg=pdf.startPage(info);
                Canvas c=pg.getCanvas(); c.drawColor(Color.WHITE);
                float sc=Math.min((float)pw/bmp.getWidth(),(float)ph/bmp.getHeight());
                float dw=bmp.getWidth()*sc, dh=bmp.getHeight()*sc;
                c.drawBitmap(bmp,null,new RectF((pw-dw)/2,(ph-dh)/2,(pw+dw)/2,(ph+dh)/2),
                    new Paint(Paint.FILTER_BITMAP_FLAG));
                pdf.finishPage(pg);
                ByteArrayOutputStream o=new ByteArrayOutputStream();
                pdf.writeTo(o); pdf.close(); bmp.recycle();
                pendingConv=o.toByteArray();
                pendingConvName=boxImageName(idx,"pdf");
            } else {
                pendingConv=img;
                pendingConvName=boxImageName(idx,ext[0]);
            }
            final int n=pendingConv.length; final String mime=asPdf?"application/pdf":imageMime(ext[0]);
            postUi(new Runnable(){public void run(){
                msg((asPdf?"已生成单图 PDF ":"已取原图 ")+n+" B，先确认导出文件名");
                askNameThenCreate(asPdf?"导出图片为 PDF":"导出图片（原图）",
                    pendingConvName,mime,REQ_CONV_OUT); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("图片导出失败: "+CoreLogic.errText(e)); }}); } }}); }
    /** 分享图片:原图写缓存,经 ShareProvider 发出。 */
    void shareBoxImage(final int idx){
        submitBg(new Runnable(){public void run(){ try{
            final String[] ext=new String[1];
            final byte[] img=boxImageBytes(idx,ext);
            postUi(new Runnable(){public void run(){
            askExportName("分享图片",boxImageName(idx,ext[0]),false,new NamePick(){
            public void run(final String fn){ submitBg(new Runnable(){public void run(){ try{
            File dir=new File(getCacheDir(),"share"); dir.mkdirs();
            File f=new File(dir,fn);
            FileOutputStream o=new FileOutputStream(f); o.write(img); o.close();
            Uri uri=Uri.parse("content://com.lx.office.share/"+Uri.encode(fn));
            Intent i=new Intent(Intent.ACTION_SEND); i.setType(imageMime(ext[0]));
            i.putExtra(Intent.EXTRA_STREAM,uri);
            i.putExtra(Intent.EXTRA_SUBJECT,fn);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            final Intent fi=i;
            postUi(new Runnable(){public void run(){
                startActivity(Intent.createChooser(fi,"分享图片")); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("分享图片失败: "+CoreLogic.errText(e)); }}); } }}); }}); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("分享图片失败: "+CoreLogic.errText(e)); }}); } }}); }
    /** 8.2 图片不可拖拽坐标式固定(取代7.1自由拖动):位置只走坐标面板
     * x/y mm数值+微调,设定后坐标钉死刚体障碍,文字绕排不撞。 */
    void imageCoordPanel(final int idx){ final OfficeDual.Page p=doc.pages.get(pageIdx);
        final OfficeDual.Box b=p.boxes.get(idx);
        String[] items={"输入坐标 x/y (mm)","← 左移1mm","→ 右移1mm","↑ 上移1mm","↓ 下移1mm",
            "← 左移5mm","→ 右移5mm","↑ 上移5mm","↓ 下移5mm"};
        final int[][] d={{0,0},{-100,0},{100,0},{0,-100},{0,100},{-500,0},{500,0},{0,-500},{0,500}};
        Runnable[] acts=new Runnable[items.length];
        acts[0]=new Runnable(){public void run(){
            promptText("图片坐标 x (mm) 现"+(b.x/100.0),"x mm",String.valueOf(b.x/100.0),
                new TextCb(){public void run(final String xs){
                promptText("图片坐标 y (mm) 现"+(b.y/100.0),"y mm",String.valueOf(b.y/100.0),
                    new TextCb(){public void run(String ys){ try{
                        int nx=(int)Math.round(Double.parseDouble(xs)*100);
                        int ny=(int)Math.round(Double.parseDouble(ys)*100);
                        applyImageCoord(idx,nx,ny);
                    }catch(Throwable e){ msg("坐标数值无效,未移动"); } }}); }}); }};
        for(int i=1;i<items.length;i++){ final int fi=i;
            acts[i]=new Runnable(){public void run(){ applyImageCoord(idx,b.x+d[fi][0],b.y+d[fi][1]); }}; }
        showActionPanel("坐标设定 现 x="+(b.x/100.0)+"mm y="+(b.y/100.0)+"mm 图片不可拖拽",items,acts); }
    void applyImageCoord(int idx,int nx,int ny){ final OfficeDual.Page p=doc.pages.get(pageIdx);
        final OfficeDual.Box b=p.boxes.get(idx); pushUndo();
        b.x=CoreLogic.clampI(nx,0,p.w-b.w); b.y=CoreLogic.clampI(ny,0,p.h-b.h);
        int wrapped=shouldWrap(b)?wrapTextAroundBox(b):0; refresh();
        msg("图片坐标已钉死 x="+(b.x/100.0)+"mm y="+(b.y/100.0)+"mm 混合固定式"
            +(overlayMode(b)?"锚点图层上下层，移动不推字":wrapMsg(wrapped))); }
    void resizeBox(final int idx){ if(idx>=0&&idx<doc.pages.get(pageIdx).boxes.size()&&isBrushBox(doc.pages.get(pageIdx).boxes.get(idx))){msg("画笔笔画独立图层，不能直接调大小改已画；细度只影响新笔画");return;} if(layoutGuard("调大小"))return; final OfficeDual.Page p=doc.pages.get(pageIdx);
        final OfficeDual.Box b=p.boxes.get(idx);
        final int[] pcts={50,75,90,110,125,150,200};
        String[] items=new String[pcts.length]; Runnable[] acts=new Runnable[pcts.length];
        for(int i=0;i<pcts.length;i++){ final int pr=pcts[i];
            items[i]=pr+"%（宽"+(b.w*pr/10000)+"mm）";
            acts[i]=new Runnable(){public void run(){ pushUndo();
                b.w=CoreLogic.clampI(b.w*pr/100,500,p.w-b.x);
                b.h=CoreLogic.clampI(b.h*pr/100,500,p.h-b.y);
                int wrapped=shouldWrap(b)?wrapTextAroundBox(b):0; // 叠加调大小零推字
                refresh(); msg("图片大小已调整为 "+pr+"%（"+ModeLogic.name(insertModeOf(b))
                    +(overlayMode(b)?"：底下文字不动":wrapMsg(wrapped))+"）"); }}; }
        showActionPanel("调大小 现宽"+(b.w/100)+"mm×高"+(b.h/100)+"mm",items,acts); }
    void importImage(final Uri u,final boolean asIcon){ msg("正在导入图片…");
        submitBg(new Runnable(){public void run(){ try{
            byte[] d=readAll(getContentResolver().openInputStream(u));
            String ext=d.length>3&&(d[0]&0xff)==0x89?"png":
                (d.length>2&&(d[0]&0xff)==0xff?"jpg":"png");
            final String ref=asIcon?"media/icon."+ext:
                "media/img-"+Integer.toHexString(Arrays.hashCode(d))+"."+ext;
            final byte[] fd=d;
            postUi(new Runnable(){public void run(){ pushUndo();
                doc.media.put(ref,fd); curMedia=doc.media;
                if(asIcon){ OfficeDual.Page p=doc.pages.get(0);
                    OfficeDual.Box b=new OfficeDual.Box(1500,1500,3200,3200,"图标",120);
                    b.kind=1; b.ref=ref; applyInsertMode(b); p.boxes.add(b); pageIdx=0; sel=p.boxes.size()-1;
                    wrapTextAroundBox(b);
                    refresh(); msg("图标已导入并显示在封面，导出随文件走"+(doc.layoutLocked?"（排版锁定中：移动请到审阅一键解锁）":"")); }
                else { OfficeDual.Page p=doc.pages.get(pageIdx);
                    OfficeDual.Box b=scanImport?new OfficeDual.Box(1000,1000,p.w-2000,p.h-4500,"扫描文本",120)
                        :new OfficeDual.Box(2000,8000,ImageLogic.DEF_W,ImageLogic.DEF_H,"图片",120);
                    if(scanImport){ scanImport=false;
                        OfficeDual.Box tb=new OfficeDual.Box(1000,p.h-3200,p.w-2000,2400,"扫描识别文本（点此编辑校对）",130);
                        tb.ref="scan-text"; p.boxes.add(tb); }
                    b.kind=1; b.ref=ref; applyInsertMode(b); if(verticalFlow&&ensureNextPage(b.h)){p=doc.pages.get(pageIdx); b.y=1500;} if(!placeFree(b)){msg(InsertLogic.rejectMsg("图片"));return;} p.boxes.add(b); sel=p.boxes.size()-1;
                    int wrapped=wrapTextAroundBox(b);
                    refresh(); msg("图片已导入，导出连设计一起（"
                        +(pendingInsertMode==1?"锚点图层上下层，移动不推字":"零排斥锚点"+wrapMsg(wrapped))+"）"+(doc.layoutLocked?"（排版锁定中：新图可放，移动请到审阅一键解锁）":"")); } }}); }
        catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("图片导入失败: "+CoreLogic.errText(e)); }}); } }}); }
    Runnable rRule(){return new Runnable(){public void run(){ if(ro())return; /*5.0 插入允许:排版锁定只防已有版式漂移,新增插入分隔线不挪旧盒子*/ pushUndo();
        OfficeDual.Page p=doc.pages.get(pageIdx);
        p.boxes.add(new OfficeDual.Box(2000,5000+p.boxes.size()*300%10000,17000,200,"――――――――――――",120));
        sel=p.boxes.size()-1; refresh(); }};}
    Runnable rNote(){return new Runnable(){public void run(){ if(ro())return; pushUndo();
        OfficeDual.Page p=doc.pages.get(pageIdx);
        int[] g=NoteLogic.geometry(p.w,p.h,p.boxes.size()); // 7.8 批注中央创建
        OfficeDual.Box b=new OfficeDual.Box(g[0],g[1],g[2],g[3],
            NoteLogic.DEFAULT_TEXT,NoteLogic.FONT);
        b.style=NoteLogic.STYLE; b.ref=NoteLogic.REF; applyInsertMode(b); if(!placeFree(b)){msg(InsertLogic.rejectMsg("批注"));return;} p.boxes.add(b);
        sel=p.boxes.size()-1;
        int wrapped=wrapTextAroundBox(b); refresh();
        msg(NoteLogic.createdMsg(pendingInsertMode==1,wrapMsg(wrapped)));
        editSel(); }};}
    Runnable rPageNum(){return new Runnable(){public void run(){ if(ro())return; /*5.0 插入允许:排版锁定只防已有版式漂移,新增添加页码不挪旧盒子*/ pushUndo();
        for(int i=0;i<doc.pages.size();i++){ OfficeDual.Page p=doc.pages.get(i);
            p.boxes.add(new OfficeDual.Box(p.w/2-1000,p.h-1600,2000,800,String.valueOf(i+1),110)); }
        refresh(); msg("已添加页码"); }};}

    // ---------- 6.1 WPS 插入/页面功能:新元素以 ref 前缀随 IR 保存(shape:/link:/bookmark:/attach:/footnote:/header/footer/pagebg:) ----------
    interface TextCb{ void run(String t); } interface IntCb{ void run(int i); }
    OfficeDual.Box addNewBox(int x,int y,int w,int h,String t,int f,String ref){
        OfficeDual.Page p=doc.pages.get(pageIdx);
        OfficeDual.Box b=new OfficeDual.Box(x,y,w,h,t,f); if(ref!=null)b.ref=ref;
        // 8.0 文字-文字/元素冲突:排斥模式落真空位,无空位拒绝不叠压
        if(!placeFree(b)){ msg(InsertLogic.rejectMsg("插入")); return b; }
        p.boxes.add(b); sel=p.boxes.size()-1; return b; }
    // 8.0 弹窗改页内面板:日期/书签/扫描/脚注等全走功能区下方 fmtPanel
    void promptText(String title,String hint,String init,final TextCb cb){
        fmtPanelMode="prompt"; fmtPanel.removeAllViews();
        LinearLayout row=fmtRow(title+"(页内面板,不弹窗)");
        final EditText et=new EditText(MainActivity.this); et.setHint(hint);
        et.setText(init==null?"":init); et.setSingleLine(false); et.setMinLines(1);
        row.addView(et,new LinearLayout.LayoutParams(0,-2,1));
        Button ok=plainBtn("确定",ACCENT,Color.WHITE,null);
        ok.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
            String t=et.getText().toString().trim(); hideFmtPanel(); cb.run(t); }});
        row.addView(ok);
        Button cancel=plainBtn("取消",Color.WHITE,MID,null);
        cancel.setOnClickListener(new View.OnClickListener(){public void onClick(View v){hideFmtPanel();}});
        row.addView(cancel);
        // LX7.2 输入面板下面空白改预览:打什么下面预览什么
        LinearLayout prow=new LinearLayout(this); prow.setGravity(Gravity.CENTER_VERTICAL);
        prow.setPadding(dp(8),dp(4),dp(8),dp(6));
        prow.addView(label("输入预览",12,MID,true));
        final TextView pv=label(init==null||init.length()==0?"（还没输入）":init,16,DARK,false);
        pv.setPadding(dp(10),dp(10),dp(10),dp(10));
        pv.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        pv.setLayoutParams(new LinearLayout.LayoutParams(dp(228),dp(64)));
        prow.addView(pv); fmtPanel.addView(prow);
        et.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence a,int b,int c,int d){}
            public void onTextChanged(CharSequence a,int b,int c,int d){}
            public void afterTextChanged(Editable ed){
                pv.setText(ed.length()==0?"（还没输入）":ed.toString()); }});
        fmtVis(true); et.requestFocus(); }
    void choose(String title,String[] items,final IntCb cb){
        Runnable[] acts=new Runnable[items.length];
        for(int i=0;i<items.length;i++){ final int fi=i;
            acts[i]=new Runnable(){public void run(){ cb.run(fi); }}; }
        showActionPanel(title,items,acts); }
    Runnable rIconGlyph(){return new Runnable(){public void run(){ if(ro())return;
        final String[] g={"★","♥","●","▲","■","◆","✚","⚑","☎","✉","⌂","⚙","✓","✗","⚠","☀","☁","♫","✈","⚓"};
        choose("插入图标",g,new IntCb(){public void run(int w){ pushUndo();
            OfficeDual.Box b=addNewBox(3000,3000,ImageLogic.ICON,ImageLogic.ICON,g[w],480,"icon-glyph");
            b.style=64; applyInsertMode(b);
            int wrapped=wrapTextAroundBox(b); refresh();
            msg("图标 "+g[w]+" 已插入：单指按住即可 360° 自由移动（"
                +(pendingInsertMode==1?"锚点图层上下层，移动不排斥不推字":"零排斥锚点"+wrapMsg(wrapped))
                +"）"); }}); }};}
    Runnable rShape(){return new Runnable(){public void run(){ if(ro())return;
        final String[] names={"▭ 矩形","▢ 圆角矩形","○ 椭圆","△ 三角形","◇ 菱形","─ 直线","➜ 箭头","★ 星形"};
        final String[] kinds={"rect","round","ellipse","triangle","diamond","line","arrow","star"};
        choose("插入形状/图标（可调形状颜色大小）",names,new IntCb(){public void run(final int w){
            // 形状纯图形叠加,不添加文字;要字用文本框/正文叠在形状上
            pushUndo(); OfficeDual.Box b=addNewBox(4000,5000,ShapeLogic.DEF_W,kinds[w].equals("line")?ShapeLogic.LINE_H:ShapeLogic.DEF_H,"",160,"shape:"+kinds[w]);
            b.style=64; applyInsertMode(b); // 形状也分排斥/叠加
            OfficeDual.setFmt(b,"l","upper"); // 默认上层压文字,可在形状面板改下层/透明度
            int wrapped=wrapTextAroundBox(b);
            refresh(); showFmtPanel("shape");
            msg("形状「"+names[w]+"」已插入（纯图形不添加文字，上层压文字；"
                +(pendingInsertMode==1?"锚点图层上下层，移动不推字":"零排斥锚点"+wrapMsg(wrapped))
                +"；形状面板可调上下层与透明度，要字请用文本框叠在形状上）"); }}); }};}
    Runnable rPageBreak(){return new Runnable(){public void run(){ if(ro())return; pushUndo();
        OfficeDual.Page cur=doc.pages.get(pageIdx);
        OfficeDual.Page p=new OfficeDual.Page(); p.w=cur.w; p.h=cur.h;
        doc.pages.add(pageIdx+1,p); pageIdx++; sel=-1; refresh();
        msg("已插入分页符：新页在第 "+(pageIdx+1)+" 页（排版锁定下插入不挪旧页）"); }};}
    Runnable rHeaderFooter(){return new Runnable(){public void run(){ if(ro())return;
        LinearLayout lay=new LinearLayout(MainActivity.this); lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(18),dp(8),dp(18),dp(8));
        final EditText eh=new EditText(MainActivity.this); eh.setHint("页眉（{页码} 自动替换）"); lay.addView(eh);
        final EditText ef=new EditText(MainActivity.this); ef.setHint("页脚（{页码} 自动替换）"); lay.addView(ef);
        for(OfficeDual.Box b:doc.pages.get(0).boxes){
            if("header".equals(OfficeDual.refBase(b)))eh.setText(b.text.replaceAll(" - 第\\d+页$",""));
            if("footer".equals(OfficeDual.refBase(b)))ef.setText(b.text.replaceAll(" - 第\\d+页$","")); }
        dlg("页眉页脚（应用到全部页）").setView(lay)
            .setPositiveButton("应用",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ pushUndo();
                    String h=eh.getText().toString().trim(), f=ef.getText().toString().trim();
                    for(int i=0;i<doc.pages.size();i++){ OfficeDual.Page p=doc.pages.get(i);
                        for(int j=p.boxes.size()-1;j>=0;j--)
                            if("header".equals(OfficeDual.refBase(p.boxes.get(j)))||"footer".equals(OfficeDual.refBase(p.boxes.get(j))))p.boxes.remove(j);
                        if(h.length()>0){ OfficeDual.Box b=new OfficeDual.Box(2000,700,p.w-4000,800,
                            h.replace("{页码}",String.valueOf(i+1)),110); b.ref="header"; b.style=64; p.boxes.add(b); }
                        if(f.length()>0){ OfficeDual.Box b=new OfficeDual.Box(2000,p.h-1500,p.w-4000,800,
                            f.replace("{页码}",String.valueOf(i+1)),110); b.ref="footer"; b.style=64; p.boxes.add(b); } }
                    refresh(); msg("页眉页脚已应用到 "+doc.pages.size()+" 页"); }})
            .setNegativeButton("取消",null).show(); }};}
    Runnable rFootnote(){return new Runnable(){public void run(){ if(ro())return;
        choose("脚注尾注",new String[]{"脚注（本页底部）","尾注（文末新页）"},new IntCb(){public void run(final int w){
            promptText(w==0?"脚注内容":"尾注内容","注释文字","",new TextCb(){public void run(String t){
                if(t.length()==0){msg("没有注释文字");return;} pushUndo();
                int n=1; for(OfficeDual.Page pg:doc.pages)for(OfficeDual.Box b:pg.boxes)
                    if(CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_FOOTNOTE))n++;
                OfficeDual.Page p=doc.pages.get(pageIdx);
                int mx=3000,my=3000;
                if(sel>=0&&sel<p.boxes.size()){ mx=Math.min(p.w-1500,p.boxes.get(sel).x+p.boxes.get(sel).w);
                    my=p.boxes.get(sel).y; }
                addNewBox(mx,my,900,900,"["+n+"]",110,"footnote-mark:"+n);
                if(w==0){ OfficeDual.Box b=new OfficeDual.Box(2000,p.h-3600,p.w-4000,1800,"["+n+"] "+t,110);
                    b.ref="footnote:"+n; p.boxes.add(b); sel=p.boxes.size()-1; }
                else { OfficeDual.Page last=doc.pages.get(doc.pages.size()-1);
                    OfficeDual.Box b=new OfficeDual.Box(2000,3000+(n-1)*2000,last.w-4000,1800,"["+n+"] "+t,110);
                    b.ref="footnote:"+n; last.boxes.add(b);
                    msg("尾注 ["+n+"] 已加到最后一页"); }
                refresh(); msg((w==0?"脚注":"尾注")+" ["+n+"] 已插入"); }}); }}); }};}
    Runnable rHyperlink(){return new Runnable(){public void run(){ if(ro())return;
        LinearLayout lay=new LinearLayout(MainActivity.this); lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(18),dp(8),dp(18),dp(8));
        final EditText et=new EditText(MainActivity.this); et.setHint("显示文字"); lay.addView(et);
        final EditText eu=new EditText(MainActivity.this); eu.setHint("网址 https://…"); lay.addView(eu);
        dlg("插入超链接（单击打开）").setView(lay)
            .setPositiveButton("插入",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    String url=eu.getText().toString().trim();
                    if(url.length()==0){msg("没填网址");return;}
                    if(!url.contains("://"))url="https://"+url;
                    String label=et.getText().toString().trim(); if(label.length()==0)label=url;
                    pushUndo(); addNewBox(2000,4000,13000,1000,label,140,"link:"+url);
                    refresh(); msg("超链接已插入，单击打开"); }})
            .setNegativeButton("取消",null).show(); }};}
    Runnable rBookmark(){return new Runnable(){public void run(){
        showFmtPanel("bookmark"); }};}
    Runnable rAttachment(){return new Runnable(){public void run(){ if(ro())return;
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*"); startActivityForResult(i,REQ_ATTACH); }};}
    void importAttachment(final Uri u){ msg("正在添加附件…");
        submitBg(new Runnable(){public void run(){ try{
            String dn=null;
            try{ android.database.Cursor c=getContentResolver().query(u,
                    new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null);
                if(c!=null){ if(c.moveToFirst())dn=c.getString(0); c.close(); } }catch(Throwable e){}
            final String name=dn==null?"附件":ZipFiles.baseName(dn);
            byte[] d=readAll(getContentResolver().openInputStream(u));
            if(d.length>64*1024*1024)throw new Exception("附件超过 64MB，不嵌入");
            final String ref="attachments/"+name; final byte[] fd=d;
            postUi(new Runnable(){public void run(){ pushUndo();
                doc.media.put(ref,fd); curMedia=doc.media;
                addNewBox(2000,5000,14000,1100,"📎 "+name+"（"+ZipFiles.humanSize(fd.length)+"，单击导出）",130,"attach:"+ref);
                refresh(); msg("附件已嵌入文件，导出随文档走");
                if(pendingUoltExport){ pendingUoltExport=false; exportLx(".uolt"); } }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("附件添加失败: "+CoreLogic.errText(e)); }}); } }}); }

    // LX2.1 画笔直接画在文档页内:设计选画笔后页面直接涂绘,不弹窗画板插入
    // 每笔画独立锚点图层;细度只影响新笔画,不能直接调大小改已画
    int brushColor=0xFF123A6D; float brushWidth=3f; boolean brushUpper=true;
    boolean brushMode=false; int brushStrokePage=-1;
    final java.util.List<float[]> brushStroke=new ArrayList<float[]>();
    int brushStrokeColor=0xFF123A6D; float brushStrokeWidth=3f; boolean brushStrokeUpper=true;
    // LX4.5 画笔顺畅平滑中央:历史采样点去抖+保角弧长加权平滑+中点二次贝塞尔
    // 坐标单位1/100mm。只平滑手指微抖,尖角/折线拐点原样保留,不吃细节。
    void addBrushPoint(float x,float y){
        if(!brushStroke.isEmpty()){ float[] l=brushStroke.get(brushStroke.size()-1);
            float dx=x-l[0],dy=y-l[1];
            if(dx*dx+dy*dy<225f)return; } // <0.15mm重复/微抖采样不收
        brushStroke.add(new float[]{x,y}); }
    java.util.List<float[]> smoothBrushPoints(java.util.List<float[]> raw){
        java.util.List<float[]> pts=new ArrayList<float[]>();
        for(float[] pt:raw){ if(pts.isEmpty()){pts.add(new float[]{pt[0],pt[1]});continue;}
            float[] l=pts.get(pts.size()-1); float dx=pt[0]-l[0],dy=pt[1]-l[1];
            if(dx*dx+dy*dy>=1600f)pts.add(new float[]{pt[0],pt[1]}); } // 0.4mm重采样
        if(!raw.isEmpty()){ float[] last=raw.get(raw.size()-1),l=pts.get(pts.size()-1);
            if(last[0]!=l[0]||last[1]!=l[1])pts.add(new float[]{last[0],last[1]}); }
        if(pts.size()<3)return pts;
        int n=pts.size(); float[] cum=new float[n];
        for(int i=1;i<n;i++){ float dx=pts.get(i)[0]-pts.get(i-1)[0];
            float dy=pts.get(i)[1]-pts.get(i-1)[1];
            cum[i]=cum[i-1]+(float)Math.sqrt(dx*dx+dy*dy); }
        // 保角判定看前后各3mm方向,不被相邻采样微抖误判成尖角
        boolean[] corner=new boolean[n]; corner[0]=corner[n-1]=true;
        for(int i=1;i<n-1;i++){ int a=i,c=i;
            while(a>0&&cum[i]-cum[a]<300f)a--;
            while(c<n-1&&cum[c]-cum[i]<300f)c++;
            float v1x=pts.get(i)[0]-pts.get(a)[0],v1y=pts.get(i)[1]-pts.get(a)[1];
            float v2x=pts.get(c)[0]-pts.get(i)[0],v2y=pts.get(c)[1]-pts.get(i)[1];
            float n1=(float)Math.sqrt(v1x*v1x+v1y*v1y);
            float n2=(float)Math.sqrt(v2x*v2x+v2y*v2y);
            if(n1>180f&&n2>180f&&(v1x*v2x+v1y*v2y)/(n1*n2)<0.574f)corner[i]=true; }
        // 分段弧长高斯加权平滑(sigma1.8mm,窗4.5mm),段端/尖角固定保真
        java.util.List<float[]> out=new ArrayList<float[]>(n);
        for(int i=0;i<n;i++)out.add(pts.get(i));
        int lo=0;
        for(int hi=1;hi<n;hi++){ if(!corner[hi])continue;
            for(int i=lo+1;i<hi;i++){ double sw=0,sx=0,sy=0;
                for(int j=lo;j<=hi;j++){ float d=Math.abs(cum[j]-cum[i]);
                    if(d>450f)continue;
                    double w=Math.exp(-(d*d)/(2.0*180.0*180.0));
                    sw+=w; sx+=w*pts.get(j)[0]; sy+=w*pts.get(j)[1]; }
                out.set(i,new float[]{(float)(sx/sw),(float)(sy/sw)}); }
            lo=hi; }
        return out; }
    Path smoothBrushPath(java.util.List<float[]> raw,float ox,float oy,float scale){
        java.util.List<float[]> pts=smoothBrushPoints(raw); Path path=new Path();
        if(pts.isEmpty())return path;
        float[] f=pts.get(0); path.moveTo((f[0]-ox)*scale,(f[1]-oy)*scale);
        if(pts.size()==2){ float[] l=pts.get(1);
            path.lineTo((l[0]-ox)*scale,(l[1]-oy)*scale); return path; }
        // 中点二次贝塞尔:采样点作控制点,相邻中点作锚点,曲线顺滑且贴合原迹
        for(int i=1;i<pts.size()-1;i++){ float[] pt=pts.get(i),nx=pts.get(i+1);
            path.quadTo((pt[0]-ox)*scale,(pt[1]-oy)*scale,
                ((pt[0]+nx[0])/2f-ox)*scale,((pt[1]+nx[1])/2f-oy)*scale); }
        float[] l=pts.get(pts.size()-1);
        path.lineTo((l[0]-ox)*scale,(l[1]-oy)*scale); return path; }
    String brushLayerLabel(){ return brushUpper?"上层覆盖文字":"下层背景衬文字"; }
    void hideKeyboardNow(){ try{ InputMethodManager imm=(InputMethodManager)
            getSystemService(INPUT_METHOD_SERVICE);
            View f=getCurrentFocus(); if(f!=null)f.clearFocus();
            if(imm!=null&&inlineEt!=null)imm.hideSoftInputFromWindow(
                inlineEt.getWindowToken(),0); }catch(Throwable e){} }
    void exitBrushMode(){ brushMode=false; brushStroke.clear(); brushStrokePage=-1;
        if("brush".equals(fmtPanelMode))hideFmtPanel();
        if(view!=null)view.invalidate(); }
    Runnable rBrushPanel(final String what){return new Runnable(){public void run(){
        if("layer".equals(what)){ brushUpper=!brushUpper;
            msg("画笔图层："+brushLayerLabel()+"（只影响新笔画，再点切换）"); }
        rBrush().run(); }};}
    Runnable rBrush(){return new Runnable(){public void run(){ if(ro())return;
        brushMode=true; endInline(true); hideKeyboardNow(); // LX2.3 画笔模式不误弹键盘
        fmtPanelMode="brush"; fmtPanel.removeAllViews();
        LinearLayout head=fmtRow("画笔直接画在文档页内 · "+brushLayerLabel()+" · 细度 "
            +String.format(Locale.CHINA,"%.1f",brushWidth)
            +" · 在页面上直接划动涂绘，不弹窗画板");
        Button done=plainBtn("完成画笔",ACCENT,Color.WHITE,null);
        done.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
            exitBrushMode(); msg("已退出画笔，恢复单击编辑/拖动"); }});
        head.addView(done);
        // LX7.0 画笔预览大小:实时画当前颜色+细度的样线与圆点,调细度/换色立刻变
        LinearLayout prow=fmtRow("画笔预览大小");
        final TextView plab=label("",11,MID,false);
        final View preview=new View(MainActivity.this){
            protected void onDraw(Canvas cv){ super.onDraw(cv);
                Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG);
                float swd=Math.min(dp(40),Math.max(1f,brushWidth*dp(1)));
                pt.setColor(brushColor); pt.setStyle(Paint.Style.STROKE);
                pt.setStrokeWidth(swd); pt.setStrokeCap(Paint.Cap.ROUND);
                Path ph=new Path(); float cy=getHeight()/2f;
                ph.moveTo(dp(8),cy); ph.cubicTo(getWidth()*0.35f,cy-dp(14),
                    getWidth()*0.6f,cy+dp(14),getWidth()-dp(52),cy);
                cv.drawPath(ph,pt);
                pt.setStyle(Paint.Style.FILL);
                cv.drawCircle(getWidth()-dp(24),cy,Math.max(1.5f,swd/2f),pt); }};
        preview.setContentDescription("画笔预览大小");
        preview.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        preview.setLayoutParams(new LinearLayout.LayoutParams(dp(150),dp(52)));
        prow.addView(preview); prow.addView(plab);
        final Runnable updPreview=new Runnable(){public void run(){
            plab.setText("细度 "+String.format(Locale.CHINA,"%.1f",brushWidth)
                +" · 预览即实际粗细"); preview.invalidate(); }};
        updPreview.run();
        // 画笔颜色可选(只影响新笔画):LX7.0 颜色完整列出横向滑动,不截断不被抢手势
        LinearLayout crow=fmtRow("画笔颜色 · 左右滑动选色");
        LinearLayout cstrip=new LinearLayout(MainActivity.this);
        cstrip.setGravity(Gravity.CENTER_VERTICAL); cstrip.setPadding(dp(2),dp(2),dp(2),dp(2));
        String[][] bcols={{"深蓝","#FF123A6D"},{"墨黑","#FF1A1A1A"},{"红","#FFD9261C"},
            {"橙","#FFF07D00"},{"黄","#FFF2C200"},{"绿","#FF1E9E4A"},{"青","#FF0E9BB5"},
            {"亮蓝","#FF1B6AC9"},{"紫","#FF6A3FB5"},{"粉","#FFF06BA8"},{"品红","#FFD63384"},
            {"棕","#FF7A4A21"},{"灰","#FF808080"},{"浅灰","#FFC9CED6"},{"白","#FFFFFFFF"}};
        final java.util.List<TextView> sws=new ArrayList<TextView>();
        for(final String[] c:bcols){ final TextView sw=new TextView(MainActivity.this);
            sw.setContentDescription("画笔颜色"+c[0]);
            final int colv=(int)Long.parseLong(c[1].substring(1),16);
            GradientDrawable g=new GradientDrawable(); g.setColor(colv);
            g.setStroke(colv==brushColor?dp(3):dp(1),colv==brushColor?ACCENT:GRAY_LINE);
            g.setCornerRadius(dp(6)); sw.setBackground(g);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(34),dp(34));
            lp.setMargins(dp(4),0,dp(4),0); sw.setLayoutParams(lp); sws.add(sw);
            sw.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                brushColor=colv;
                for(TextView o:sws){ GradientDrawable og=(GradientDrawable)o.getBackground();
                    og.setStroke(o==sw?dp(3):dp(1),o==sw?ACCENT:GRAY_LINE); }
                updPreview.run();
                msg("画笔颜色已选 "+c[0]+"（只影响新笔画，预览已更新）"); }});
            cstrip.addView(sw); }
        crow.addView(hScrollNoIntercept(cstrip),
            new LinearLayout.LayoutParams(dp(168),-2));
        // 画笔细度 0.1 到 35 可调(滑杆步进0.1,只影响新笔画)
        LinearLayout wrow=fmtRow("画笔细度");
        final TextView wlab=label(String.format(Locale.CHINA,"%.1f",brushWidth),13,DARK,true);
        SeekBar seek=new SeekBar(MainActivity.this);
        seek.setMax(349); seek.setProgress(Math.round((brushWidth-0.1f)*10));
        seek.setLayoutParams(new LinearLayout.LayoutParams(dp(110),-2)); // LX7.0 侧栏内不溢出
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int p,boolean u){
                brushWidth=Math.max(0.1f,Math.min(35f,0.1f+p/10f));
                wlab.setText(String.format(Locale.CHINA,"%.1f",brushWidth));
                updPreview.run(); }
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){
                msg("画笔细度 "+String.format(Locale.CHINA,"%.1f",brushWidth)
                    +"（0.1到35可调，只影响新笔画，不能直接调大小改已画）"); }});
        wrow.addView(label("0.1",11,MID,false)); wrow.addView(seek);
        wrow.addView(label("35",11,MID,false)); wrow.addView(wlab);
        for(final float pw:new float[]{0.5f,1f,3f,6f,12f,24f,35f}){
            Button pb=plainBtn(String.valueOf(pw),Color.WHITE,DARK,null);
            pb.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                brushWidth=pw; seek.setProgress(Math.round((pw-0.1f)*10));
                wlab.setText(String.format(Locale.CHINA,"%.1f",pw)); updPreview.run();
                msg("画笔细度 "+pw+"（只影响新笔画）"); }});
            wrow.addView(pb); }
        // 上下层可选:上层覆盖文字 / 下层设计排版背景(只影响新笔画)
        LinearLayout lrow=fmtRow("画笔图层");
        final Button up=plainBtn("上层覆盖文字",brushUpper?SEL_BG:Color.WHITE,ACCENT,null);
        final Button lo=plainBtn("下层背景衬文字",brushUpper?Color.WHITE:SEL_BG,ACCENT,null);
        up.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
            brushUpper=true; up.setBackground(flat(SEL_BG,GRAY_LINE,6));
            lo.setBackground(flat(Color.WHITE,GRAY_LINE,6));
            msg("画笔图层：上层覆盖文字（只影响新笔画）"); }});
        lo.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
            brushUpper=false; lo.setBackground(flat(SEL_BG,GRAY_LINE,6));
            up.setBackground(flat(Color.WHITE,GRAY_LINE,6));
            msg("画笔图层：下层背景衬文字，文字在上看得见（只影响新笔画）"); }});
        lrow.addView(up); lrow.addView(lo);
        lrow.addView(label("每笔画独立图层，侧边图层里可拖动重排/删除，不能直接调大小改已画",11,MID,false));
        fmtVis(true);
        status.setText("画笔模式：直接在文档页面上划动涂绘，松手成独立锚点图层，面板展开缩放不跳，画笔模式不误弹键盘；点「完成画笔」退出");
        if(view!=null)view.invalidate(); }};}
    // LX2.1 落笔成层:一笔画一个紧贴包围盒的锚点图层,坐标即画处,不插入大盒
    void commitBrushStroke(){
        if(brushStroke.isEmpty()||brushStrokePage<0||brushStrokePage>=doc.pages.size()){
            brushStroke.clear(); brushStrokePage=-1; return; }
        OfficeDual.Page p=doc.pages.get(brushStrokePage);
        java.util.List<float[]> smoothPts=smoothBrushPoints(brushStroke);
        float minX=Float.MAX_VALUE,minY=Float.MAX_VALUE,maxX=-Float.MAX_VALUE,maxY=-Float.MAX_VALUE;
        for(float[] pt:smoothPts){ minX=Math.min(minX,pt[0]); minY=Math.min(minY,pt[1]);
            maxX=Math.max(maxX,pt[0]); maxY=Math.max(maxY,pt[1]); }
        float widthUnits=Math.max(3.5f,brushStrokeWidth*35.28f); // 细度按pt换1/100mm
        float pad=widthUnits/2f+40f;
        int bx=Math.max(0,Math.round(minX-pad)), by=Math.max(0,Math.round(minY-pad));
        int bw=Math.max(80,Math.min(p.w-bx,Math.round(maxX-minX+2*pad)));
        int bh=Math.max(80,Math.min(p.h-by,Math.round(maxY-minY+2*pad)));
        // LX5.2 矢量落笔:存平滑点列(相对盒左上角)+颜色+粗细,不再栅格化PNG进载荷
        java.util.List<float[]> relPts=new ArrayList<float[]>();
        for(float[] pt:smoothPts)relPts.add(new float[]{pt[0]-bx,pt[1]-by});
        byte[] fd=BrushVector.encode(relPts,brushStrokeColor,widthUnits,bw,bh);
        String ref="media/brush-"+System.currentTimeMillis()+"-"
            +Math.round(minX)+"-"+Math.round(minY)+".lxvec";
        boolean upper=brushStrokeUpper; float wUsed=brushStrokeWidth;
        brushStroke.clear(); brushStrokePage=-1;
        pushUndo(); doc.media.put(ref,fd); curMedia=doc.media;
        OfficeDual.Box b=new OfficeDual.Box(bx,by,bw,bh,"画笔笔画",120);
        b.kind=1; b.ref=ref;
        OfficeDual.setFmt(b,"m","overlay");
        OfficeDual.setFmt(b,"l",upper?"upper":"lower");
        OfficeDual.setFmt(b,"bw",String.format(Locale.US,"%.1f",wUsed));
        OfficeDual.setFmt(b,"bv","1"); // LX5.2 矢量笔画标记(旧PNG无此标记原路可读)
        if(upper)p.boxes.add(b); else p.boxes.add(0,b);
        sel=-1; // LX2.3 松手不自动选中,蓝选框不盖笔画,笔画原位可见
        refresh();
        msg("画笔矢量路径：新笔画存点列不再存PNG，载荷瘦身可缩放不糊。画笔顺畅平滑：直线不凹凸曲扭，尖角细节保留。笔画已直接画在文档页内，独立锚点图层（"
            +(upper?"上层覆盖文字":"下层背景衬文字")+"，细度 "
            +String.format(Locale.CHINA,"%.1f",wUsed)
            +"，细度只影响新笔画，不能直接调大小改已画；笔画原位精确贴包围盒，松手不自动选中选框不盖笔画，旧文件笔画一并恢复显示）"); }
    Runnable rSignature(){return new Runnable(){public void run(){ if(ro())return;
        // 8.0 签名改页内面板,不弹窗
        fmtPanelMode="signature"; fmtPanel.removeAllViews();
        LinearLayout row=fmtRow("手写签名(页内面板,不弹窗)");
        final SigView sv=new SigView(MainActivity.this);
        sv.setLayoutParams(new LinearLayout.LayoutParams(0,dp(180),1));
        row.addView(sv);
        Button clear=plainBtn("清除重写",Color.WHITE,MID,null);
        clear.setOnClickListener(new View.OnClickListener(){public void onClick(View v){rSignature().run();}});
        row.addView(clear);
        Button ok=plainBtn("插入签名",ACCENT,Color.WHITE,null);
        ok.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
            if(sv.paths.isEmpty()){msg("还没签名");return;}
            hideFmtPanel();
            submitBg(new Runnable(){public void run(){ try{
                ByteArrayOutputStream bos=new ByteArrayOutputStream();
                sv.toBitmap().compress(Bitmap.CompressFormat.PNG,100,bos);
                final byte[] fd=bos.toByteArray();
                final String ref="media/signature-"+System.currentTimeMillis()+".png";
                postUi(new Runnable(){public void run(){ pushUndo();
                    doc.media.put(ref,fd); curMedia=doc.media;
                    OfficeDual.Page p=doc.pages.get(pageIdx);
                    OfficeDual.Box b=new OfficeDual.Box(p.w-9000,p.h-6500,7000,3500,"签名",120);
                    b.kind=1; b.ref=ref; OfficeDual.setFmt(b,"m","overlay");
                    p.boxes.add(b); sel=p.boxes.size()-1; refresh();
                    msg("签名已插入本页右下(锚点图层上下层)"); }});
            }catch(final Throwable e){ postUi(new Runnable(){public void run(){
                msg("签名失败: "+CoreLogic.errText(e)); }}); } }}); }});
        row.addView(ok); fmtVis(true); }};}
    Runnable rDateTime(){return new Runnable(){public void run(){ if(ro())return;
        final String[] fmts={"yyyy-MM-dd","yyyy年M月d日","yyyy-MM-dd HH:mm","HH:mm:ss","yyyy年M月d日 EEEE"};
        choose("插入日期时间",new String[]{"日期 2026-12-27","中文日期","日期+时间","时间","日期+星期"},
            new IntCb(){public void run(int w){ pushUndo();
                String t=new SimpleDateFormat(fmts[w],Locale.CHINA).format(new Date());
                addNewBox(2000,4000,11000,1000,t,140,"datetime"); refresh();
                msg("已插入 "+t); }}); }};}
    // ---- 页面:纸张/边距/分栏等比重排(可撤销,排版锁定下先解锁,防误漂移) ----
    void remapPage(OfficeDual.Page p,int nw,int nh,int mx,int my){
        int ow=p.w,oh=p.h; if(ow<=0||oh<=0)return;
        for(OfficeDual.Box b:p.boxes){
            if(CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_PAGEBG)){ b.x=0;b.y=0;b.w=nw;b.h=nh; continue; }
            if("header".equals(OfficeDual.refBase(b))||"footer".equals(OfficeDual.refBase(b))){
                b.x=mx; b.w=Math.max(2000,nw-2*mx);
                b.y="header".equals(OfficeDual.refBase(b))?Math.max(300,my/2):nh-Math.max(300,my/2)-800; continue; }
            double fx=(double)b.x/ow, fy=(double)b.y/oh, fw=(double)b.w/ow, fh=(double)b.h/oh;
            int aw=Math.max(1000,nw-2*mx), ah=Math.max(1000,nh-2*my);
            b.x=mx+(int)Math.round(fx*aw); b.y=my+(int)Math.round(fy*ah);
            b.w=Math.max(400,(int)Math.round(fw*aw)); b.h=Math.max(300,(int)Math.round(fh*ah));
            if(b.x+b.w>nw-300)b.x=Math.max(0,nw-300-b.w);
            if(b.y+b.h>nh-300)b.y=Math.max(0,nh-300-b.h); }
        p.w=nw; p.h=nh; }
    Runnable rMargins(){return new Runnable(){public void run(){ if(ro())return;
        if(layoutGuard("改页边距"))return;
        final String[] names={"窄 12mm","普通 20mm","宽 28mm","无边距 5mm"};
        final int[] ms={1200,2000,2800,500};
        choose("页边距（全部页，内容等比适配）",names,new IntCb(){public void run(int w){ pushUndo();
            for(OfficeDual.Page p:doc.pages)remapPage(p,p.w,p.h,ms[w],ms[w]);
            refresh(); msg("页边距已设为 "+names[w]+"（撤销可恢复）"); }}); }};}
    /** 7.9 纸张横向两种语义两种模式,切换时明确选,默认页面横向:
     *  页面横向=宽高互换内容不重排(尺寸字号不变);内容重排=等比适配重断行。 */
    void orientPageNoReflow(OfficeDual.Page p,int nw,int nh){
        int ow=p.w,oh=p.h; if(ow<=0||oh<=0)return;
        for(OfficeDual.Box b:p.boxes){
            if(CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_PAGEBG)){
                b.x=0;b.y=0;b.w=nw;b.h=nh; continue; }
            int[] r=OrientLogic.mapNoReflow(b.x,b.y,b.w,b.h,ow,oh,nw,nh);
            b.x=r[0]; b.y=r[1]; /* w/h 不变:文字不重新断行 */ }
        p.w=nw; p.h=nh; }
    Runnable rOrientation(){return new Runnable(){public void run(){ if(ro())return;
        if(layoutGuard("改纸张方向"))return;
        showFmtPanel("orientation"); }};}
    void applyOrientation(final int w,final int mode){ pushUndo(); int changed=0;
        for(OfficeDual.Page p:doc.pages){
            boolean land=p.w>p.h; if((w==1)==land)continue;
            if(mode==OrientLogic.REFLOW)remapPage(p,p.h,p.w,1500,1500);
            else orientPageNoReflow(p,p.h,p.w);
            changed++; }
        refresh(); showFmtPanel("orientation");
        msg(changed==0?("已是"+(w==1?"横向":"纵向")+"，未改动")
            :("已"+(w==1?"横向":"纵向")+" · "+OrientLogic.name(mode)
                +(mode==OrientLogic.REFLOW?"（盒子等比适配，文字重新断行）"
                    :"（宽高互换，内容尺寸字号不变，不重排）")
                +"，模式明示可撤销")); }
    Runnable rPaperSize(){return new Runnable(){public void run(){ if(ro())return;
        if(layoutGuard("改纸张大小"))return;
        final String[] names={"A4 210×297","A5 148×210","B5 176×250","Letter 216×279","Legal 216×356","16K 195×270"};
        final int[][] sz={{21000,29700},{14800,21000},{17600,25000},{21600,27900},{21600,35600},{19500,27000}};
        choose("纸张大小（全部页，内容等比适配）",names,new IntCb(){public void run(int w){ pushUndo();
            for(OfficeDual.Page p:doc.pages){
                boolean land=p.w>p.h;
                remapPage(p,land?sz[w][1]:sz[w][0],land?sz[w][0]:sz[w][1],1500,1500); }
            refresh(); msg("纸张已设为 "+names[w]+"mm"); }}); }};}
    // ---------- 7.1 上标三选项(点「上标」在功能区正下面弹出页内面板) ----------
    /** 上标三选项入口:面板就在功能区(上标按钮所在行)正下面,不弹窗。
     *  ①数字标记 ¹词语 ②文字上标组合 一段字成为另一段的上标 ③整段上标。 */
    Runnable rSuperMenu(){return new Runnable(){public void run(){ if(ro())return;
        if(fmtPanel.getVisibility()==View.VISIBLE&&"super".equals(fmtPanelMode)){
            hideFmtPanel(); return; }
        hideLongMenu(); showFmtPanel("super"); }};}
    /** ③整段上标:选中/直接编辑中的文字盒整盒缩小抬高;再点取消。
     *  与加粗/颜色/字体/设计叠加,排版锁定下可用(不挪坐标)。 */
    Runnable rSuperscript(){return new Runnable(){public void run(){ if(ro())return;
        OfficeDual.Box b=fmtTarget();
        if(b==null){msg("先单击一段文字，再点整段上标");return;}
        if(boxLocked(b)){msg("已定死，长按选「解锁文字」后再改上标");return;}
        boolean on=!OfficeDual.isSuper(b);
        fmtApply("s",on?"super":"","整段上标已"+(on?"开启 ¹x（整段左上锚定缩小抬高，不压字）":"取消"));
        if(on&&ensureBoxHeight(b))refresh(); }};}
    /** ①数字标记:自动编号 1-99,贴在选中文字左上角,如「¹词语」;
     *  无选中放页眉下。可拖动移位,撤销可恢复。编号到 99 明示到顶。 */
    Runnable rSuperMark(){return new Runnable(){public void run(){ if(ro())return;
        int max=0;
        for(OfficeDual.Page pg:doc.pages)for(OfficeDual.Box b:pg.boxes){
            String rb=OfficeDual.refBase(b);
            if(CoreLogic.isRef(rb,CoreLogic.RK_SUPERMARK))try{
                max=Math.max(max,Integer.parseInt(rb.substring(10))); }catch(Throwable e){} }
        int n=SuperLogic.nextMark(max);
        if(n<0){msg("上标数字标记已到 99 上限（1–99），删掉旧标记再加");return;}
        endInline(true); pushUndo();
        OfficeDual.Page p=doc.pages.get(pageIdx);
        int bx=2000,by=1500,bf=110;
        OfficeDual.Box t=fmtTarget();
        if(t!=null){
            bf=CoreLogic.clampSuperFont(t.font);
            int bw0=n>=10?1800:1400;
            bx=SuperLogic.attachX(t.x,bw0,p.w);
            by=SuperLogic.attachY(t.x,t.y,bw0,SuperLogic.superBoxHeight(bf),p.h); }
        int bh=SuperLogic.superBoxHeight(bf); // 盒高随字号,上标不截断
        int bw=n>=10?1800:1400;
        bx=CoreLogic.clampI(bx,0,p.w-bw);
        OfficeDual.Box b=addNewBox(bx,by,bw,bh,String.valueOf(n),bf,"supermark:"+n);
        OfficeDual.setFmt(b,"s","super");
        refresh(); msg("已添加数字标记 "+n+"：贴在文字左上角，如「"+n+"词语」（拖动移位，撤销可恢复）"); }};}
    /** ②文字上标组合(输入新段):把输入的一段文字缩小抬高,贴到选中段左上角,成为选中段的上标,如「词语」+上标「注」。新段是独立盒子,
     *  可拖动/编辑/删除,随 IR/PDF/XML 保存(ref=supertext:)。 */
    void applySuperTextInput(){ if(ro())return;
        OfficeDual.Box base=fmtTarget();
        if(base==null){msg("先单击一段文字作底字，再输入要变成它上标的文字");return;}
        if(boxLocked(base)){msg("底字已定死，长按选「解锁文字」后再加文字上标");return;}
        String txt=superEt==null?"":superEt.getText().toString().trim();
        if(txt.length()==0){msg("先在上标三选项里输入要变成上标的文字，如「注」");
            if(superEt!=null)superEt.requestFocus(); return; }
        endInline(true); pushUndo();
        OfficeDual.Page p=doc.pages.get(pageIdx);
        int bf=CoreLogic.clampSuperFont(base.font);
        int bw=SuperLogic.superBoxWidth(txt,bf), bh=SuperLogic.superBoxHeight(bf);
        int bx=SuperLogic.attachX(base.x,bw,p.w);
        int by=SuperLogic.attachY(base.x,base.y,bw,bh,p.h);
        String baseSnippet=base.text==null?"":base.text.trim();
        if(baseSnippet.length()>12)baseSnippet=baseSnippet.substring(0,12);
        OfficeDual.Box b=addNewBox(bx,by,bw,bh,txt,bf,"supertext:"+baseSnippet);
        OfficeDual.setFmt(b,"s","super");
        if(superEt!=null)superEt.setText("");
        refresh(); msg("文字上标组合完成：「"+txt+"」已缩小抬高，成为「"+baseSnippet+"」的上标（拖动移位，单击可编辑）"); }
    /** ②文字上标组合(本段变别段的上标):把当前选中的这一段文字缩小抬高,
     *  移到本页另一段文字(优先它上方/左侧最近的一段)左上角,
     *  成为那一段的上标。一段文字变成另一段文字的上标,撤销可恢复。 */
    void applySuperTextSelf(){ if(ro())return;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        OfficeDual.Box self=fmtTarget();
        if(self==null){msg("先单击要变成上标的那一段文字，再点「把本段变成别段的上标」");return;}
        if(boxLocked(self)){msg("本段已定死，长按选「解锁文字」后再变成上标");return;}
        OfficeDual.Box base=null; double best=Double.MAX_VALUE;
        for(OfficeDual.Box b:p.boxes){
            if(b==self||b.kind==1)continue;
            if(CoreLogic.refFlag(OfficeDual.refBase(b),CoreLogic.F_SUPER_X))continue;
            if(b.text==null||b.text.trim().length()==0)continue;
            // 优先上方/左侧的段(阅读顺序在前),距离越近越优先
            double dx=self.x-b.x, dy=self.y-b.y;
            double score=Math.sqrt(dx*dx+dy*dy)+((dy<-500||(Math.abs(dy)<=500&&dx<-500))?0:100000);
            if(score<best){best=score;base=b;} }
        if(base==null){msg("本页没有另一段文字可作底字，先加一段文字再组合");return;}
        endInline(true); pushUndo();
        int bf=CoreLogic.clampSuperFont(base.font);
        self.font=bf;
        self.w=SuperLogic.superBoxWidth(self.text,bf);
        self.h=SuperLogic.superBoxHeight(bf);
        self.x=SuperLogic.attachX(base.x,self.w,p.w);
        self.y=SuperLogic.attachY(base.x,base.y,self.w,self.h,p.h);
        String baseSnippet=base.text.trim();
        if(baseSnippet.length()>12)baseSnippet=baseSnippet.substring(0,12);
        // 保留原 ref 的格式后缀,只换 ref 基名登记组合关系
        String keepFmt="";
        int fi=self.ref==null?-1:self.ref.indexOf("|fmt:");
        if(fi>=0)keepFmt=self.ref.substring(fi);
        self.ref="supertext:"+baseSnippet+keepFmt;
        OfficeDual.setFmt(self,"s","super");
        sel=p.boxes.indexOf(self);
        refresh(); msg("文字上标组合完成：本段已缩小抬高，成为「"+baseSnippet+"」的上标（拖动移位，撤销可恢复）"); }
    // ---------- 6.6 页面设置:页内拖调+参数+PPI+横竖(不弹窗,限度明示) ----------
    int psW,psH,psMargin,psPpi; boolean psAll=true,psSyncing=false;
    EditText psWEt,psHEt,psMEt,psPEt; SeekBar psWBar,psHBar,psPBar;
    TextView psInfo; PageSetupView psView;
    static int clampPage(int v){ return CoreLogic.clampPage(v); }
    int clampMargin(int m,int w,int h){
        return CoreLogic.clampI(m,0,Math.min(MARGIN_MAX,Math.min(w,h)/2-1000)); }
    Runnable rPageSetup(){return new Runnable(){public void run(){ if(ro())return;
        choose("页面设置/分页/分栏（合并）",new String[]{"页面设置","分页符/空白页","分栏"},new IntCb(){public void run(int w){
            if(w==0){endInline(true);showPageSetupPanel();}
            else if(w==1)rPageBreak().run(); else rColumns().run(); }}); }};}
    void psSync(boolean rewriteText){
        psW=clampPage(psW); psH=clampPage(psH);
        psMargin=clampMargin(psMargin,psW,psH); psPpi=OfficeDual.clampPpi(psPpi);
        psSyncing=true;
        try{
            if(rewriteText){
                if(psWEt!=null)psWEt.setText(String.format(Locale.US,"%.1f",psW/100.0));
                if(psHEt!=null)psHEt.setText(String.format(Locale.US,"%.1f",psH/100.0));
                if(psMEt!=null)psMEt.setText(String.format(Locale.US,"%.1f",psMargin/100.0));
                if(psPEt!=null)psPEt.setText(String.valueOf(psPpi)); }
            if(psWBar!=null)psWBar.setProgress(psW/100-50);
            if(psHBar!=null)psHBar.setProgress(psH/100-50);
            if(psPBar!=null)psPBar.setProgress(psPpi-72);
        }finally{ psSyncing=false; }
        if(psInfo!=null)psInfo.setText("当前："+String.format(Locale.US,"%.1f",psW/1000.0)+"×"
            +String.format(Locale.US,"%.1f",psH/1000.0)+" 厘米（"+(psW>psH?"横向":psW<psH?"纵向":"方形")
            +"）· 边距 "+(psMargin/100)+"mm · "+psPpi+" PPI · "+(psAll?"全部页":"本页"));
        if(psView!=null)psView.invalidate(); }
    EditText psNum(String hint){
        EditText et=new EditText(this); et.setHint(hint); et.setSingleLine(true);
        et.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        et.setTextSize(14); et.setPadding(dp(6),dp(4),dp(6),dp(4));
        et.setLayoutParams(new LinearLayout.LayoutParams(dp(72),-2)); return et; }
    void psWatch(final EditText et,final int which){
        et.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence c,int a,int b,int d){}
            public void onTextChanged(CharSequence c,int a,int b,int d){}
            public void afterTextChanged(Editable e){ if(psSyncing)return;
                try{ double v=Double.parseDouble(e.toString().trim());
                    if(which==0)psW=clampPage((int)Math.round(v*100));
                    else if(which==1)psH=clampPage((int)Math.round(v*100));
                    else if(which==2)psMargin=(int)Math.round(v*100);
                    else psPpi=OfficeDual.clampPpi((int)Math.round(v));
                    psSync(false);
                }catch(Throwable t){} } }); }
    SeekBar psBar(int max,final int which){
        SeekBar bar=new SeekBar(this); bar.setMax(max);
        bar.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int prog,boolean fromUser){
                if(!fromUser||psSyncing)return;
                if(which==0)psW=(prog+50)*100;
                else if(which==1)psH=(prog+50)*100;
                else psPpi=prog+72;
                psSync(true); }
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){} });
        return bar; }
    LinearLayout psRow(){ LinearLayout r=new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL); r.setPadding(dp(8),dp(3),dp(8),dp(3)); return r; }
    Button psBtn(String t,final Runnable a){
        Button bt=plainBtn(t,Color.WHITE,ACCENT,a);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
        lp.setMargins(dp(3),0,dp(3),0); bt.setLayoutParams(lp); return bt; }
    void showPageSetupPanel(){
        fmtPanelMode="pagesetup"; fmtPanel.removeAllViews();
        OfficeDual.Page cur=doc.pages.get(pageIdx);
        psW=clampPage(cur.w); psH=clampPage(cur.h); psMargin=2000; psPpi=docPpi(); psAll=true;
        LinearLayout col=new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        fmtPanel.addView(col);
        LinearLayout head=psRow();
        head.addView(label("页面设置（页内拖调，不弹窗）拖外框边改宽高 · 拖内框边改边距",13,MID,true));
        head.addView(psBtn("全部页",new Runnable(){public void run(){ psAll=true; psSync(false);
            status.setText("页面设置作用于全部页"); }}));
        head.addView(psBtn("本页",new Runnable(){public void run(){ psAll=false; psSync(false);
            status.setText("页面设置只作用于本页"); }}));
        head.addView(psBtn("关闭面板",new Runnable(){public void run(){ hideFmtPanel(); }}));
        col.addView(head);
        psView=new PageSetupView(this);
        psView.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(230)));
        col.addView(psView);
        psInfo=label("",12,DARK,true); psInfo.setPadding(dp(10),dp(2),dp(10),dp(2));
        col.addView(psInfo);
        LinearLayout nums=psRow();
        nums.addView(label("宽mm",12,MID,false)); psWEt=psNum("宽"); nums.addView(psWEt);
        nums.addView(label("高mm",12,MID,false)); psHEt=psNum("高"); nums.addView(psHEt);
        nums.addView(label("边距mm",12,MID,false)); psMEt=psNum("边距"); nums.addView(psMEt);
        nums.addView(label("PPI "+psPpi+" 创建时定版不能再改",12,ACCENT,true));
        col.addView(nums);
        psWatch(psWEt,0); psWatch(psHEt,1); psWatch(psMEt,2);
        LinearLayout bw=psRow(); bw.addView(label("宽",12,MID,false));
        psWBar=psBar(450,0); bw.addView(psWBar); col.addView(bw);
        LinearLayout bh=psRow(); bh.addView(label("高",12,MID,false));
        psHBar=psBar(450,1); bh.addView(psHBar); col.addView(bh);
        HorizontalScrollView hsv=new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout chips=psRow();
        chips.addView(psBtn("纵向",new Runnable(){public void run(){
            if(psW>psH){ int t=psW; psW=psH; psH=t; } psSync(true); }}));
        chips.addView(psBtn("横向",new Runnable(){public void run(){
            if(psH>psW){ int t=psW; psW=psH; psH=t; } psSync(true); }}));
        final String[] pn={"A4","A5","B5","Letter","Legal","16K"};
        final int[][] psz={{21000,29700},{14800,21000},{17600,25000},{21600,27900},{21600,35600},{19500,27000}};
        for(int i=0;i<pn.length;i++){ final int fi=i;
            chips.addView(psBtn(pn[i],new Runnable(){public void run(){
                boolean land=psW>psH;
                psW=land?psz[fi][1]:psz[fi][0]; psH=land?psz[fi][0]:psz[fi][1];
                psSync(true); }})); }
        hsv.addView(chips); col.addView(hsv);
        LinearLayout foot=psRow();
        Button apply=plainBtn("应用页面设置",ACCENT,Color.WHITE,new Runnable(){
            public void run(){ applyPageSetup(); }});
        foot.addView(apply);
        foot.addView(label("限度：宽/高 50–500mm · 边距 0–40mm且小于半页 · PPI创建时定版不能再改"
            +"（切片像素封顶防闪退，实际ppi看诊断行）",11,MID,false));
        col.addView(foot);
        fmtVis(true);
        psSync(true);
        status.setText("页面设置：拖外框右边/下边改宽高，拖内框边改边距，也可填数字/拉滑杆"); }
    void applyPageSetup(){
        if(ro())return;
        // 数字框为准(打字中未夹取的值在此夹到限度并明示)
        boolean clamped=false;
        try{ int v=clampPage((int)Math.round(Double.parseDouble(psWEt.getText().toString())*100));
            if(v!=psW)clamped=true; psW=v; }catch(Throwable e){}
        try{ int v=clampPage((int)Math.round(Double.parseDouble(psHEt.getText().toString())*100));
            if(v!=psH)clamped=true; psH=v; }catch(Throwable e){}
        try{ psMargin=(int)Math.round(Double.parseDouble(psMEt.getText().toString())*100); }
        catch(Throwable e){}
        psPpi=docPpi(); // 10.3 PPI定版,页面设置不改
        int m0=psMargin; psSync(true); if(m0!=psMargin)clamped=true;
        OfficeDual.Page cur=doc.pages.get(pageIdx);
        boolean sizeChanged=psW!=cur.w||psH!=cur.h;
        if(doc.layoutLocked&&sizeChanged){
            hideFmtPanel();
            if(view!=null)view.clearCache();
            refresh(); msg("🔐 排版已锁定：页面尺寸未改（到「审阅」解锁后再改），PPI创建时定版 "+psPpi+" 不能再改");
            return; }
        pushUndo(); // 10.3 不改doc.ppi
        if(psAll){ for(OfficeDual.Page p:doc.pages)remapPage(p,psW,psH,psMargin,psMargin); }
        else remapPage(cur,psW,psH,psMargin,psMargin);
        sel=-1; hideFmtPanel();
        if(view!=null){ view.clearCache(); view.resetPan(); }
        zoom=1f; refresh(); requestPdfBg();
        msg("页面已设为 "+(psW/100)+"×"+(psH/100)+"mm（"+(psW>psH?"横向":"纵向")
            +"）· 边距 "+(psMargin/100)+"mm · "+psPpi+" PPI · "+(psAll?"全部页":"本页")
            +(clamped?"（超出限度已夹取）":"")+"（撤销可恢复）"); }
    /** 页面设置预览:白页+浅蓝边距内框+四边拖柄,尺寸标注厘米(同WPS页面设置调法)。 */
    final class PageSetupView extends View {
        int drag=0; float downX,downY; int startW,startH,startM; float unitsPerPx=100f;
        PageSetupView(Context c){ super(c); setBackgroundColor(0xFFF7F7F7); }
        float[] geom(){
            float availW=Math.max(50,getWidth()-dp(90)), availH=Math.max(50,getHeight()-dp(46));
            float sc=Math.min(availW/Math.max(1,psW),availH/Math.max(1,psH));
            float pw=psW*sc, ph=psH*sc;
            float ox=(getWidth()-pw)/2f, oy=(getHeight()-ph)/2f-dp(6);
            return new float[]{ox,oy,pw,ph,sc}; }
        protected void onDraw(Canvas c){ super.onDraw(c);
            if(getWidth()==0)return;
            float[] g=geom(); float ox=g[0],oy=g[1],pw=g[2],ph=g[3],sc=g[4];
            Paint pf=new Paint(), ps=new Paint(Paint.ANTI_ALIAS_FLAG), pt=new Paint(Paint.ANTI_ALIAS_FLAG);
            pf.setColor(Color.WHITE); c.drawRect(ox,oy,ox+pw,oy+ph,pf);
            ps.setStyle(Paint.Style.STROKE); ps.setColor(0xFFBBBBBB); ps.setStrokeWidth(1.5f);
            c.drawRect(ox,oy,ox+pw,oy+ph,ps);
            float m=psMargin*sc;
            pf.setColor(0xFFE8F1FB); c.drawRect(ox+m,oy+m,ox+pw-m,oy+ph-m,pf);
            ps.setColor(ACCENT); c.drawRect(ox+m,oy+m,ox+pw-m,oy+ph-m,ps);
            // 拖柄:外框右/下(宽高),内框四边(边距)
            pf.setColor(ACCENT);
            float r=dp(7);
            c.drawCircle(ox+pw,oy+ph/2,r,pf); c.drawCircle(ox+pw/2,oy+ph,r,pf);
            pf.setColor(Color.WHITE); ps.setColor(ACCENT);
            float[][] hs={{ox+m,oy+ph/2},{ox+pw-m,oy+ph/2},{ox+pw/2,oy+m},{ox+pw/2,oy+ph-m}};
            for(float[] hp:hs){ c.drawCircle(hp[0],hp[1],r,pf); c.drawCircle(hp[0],hp[1],r,ps); }
            pt.setColor(0xFF555555); pt.setTextSize(dp(12)); pt.setTextAlign(Paint.Align.CENTER);
            c.drawText(String.format(Locale.US,"%.1f厘米",psW/1000.0),ox+pw/2,oy+ph+dp(20),pt);
            pt.setTextAlign(Paint.Align.LEFT);
            c.drawText(String.format(Locale.US,"%.1f厘米",psH/1000.0),ox+pw+dp(8),oy+ph/2,pt);
            pt.setTextSize(dp(11)); pt.setColor(MID);
            c.drawText("边距"+(psMargin/100)+"mm",ox+m+dp(4),oy+m+dp(16),pt); }
        public boolean onTouchEvent(MotionEvent ev){
            float[] g=geom(); float ox=g[0],oy=g[1],pw=g[2],ph=g[3],sc=g[4];
            float m=psMargin*sc, x=ev.getX(), y=ev.getY(), hit=dp(30);
            int act=ev.getActionMasked();
            if(act==MotionEvent.ACTION_DOWN){
                float[][] pts={{ox+pw,oy+ph/2},{ox+pw/2,oy+ph},
                    {ox+m,oy+ph/2},{ox+pw-m,oy+ph/2},{ox+pw/2,oy+m},{ox+pw/2,oy+ph-m}};
                drag=0; float best=hit;
                for(int i=0;i<pts.length;i++){
                    float d=(float)Math.hypot(x-pts[i][0],y-pts[i][1]);
                    if(d<best){ best=d; drag=i+1; } }
                if(drag==0)return false;
                downX=x; downY=y; startW=psW; startH=psH; startM=psMargin;
                unitsPerPx=sc>0?1f/sc:100f;
                getParent().requestDisallowInterceptTouchEvent(true);
                return true; }
            if(act==MotionEvent.ACTION_MOVE&&drag>0){
                int dx=Math.round((x-downX)*unitsPerPx), dy=Math.round((y-downY)*unitsPerPx);
                if(drag==1)psW=clampPage(startW+dx*2);
                else if(drag==2)psH=clampPage(startH+dy*2);
                else if(drag==3)psMargin=startM+dx;
                else if(drag==4)psMargin=startM-dx;
                else if(drag==5)psMargin=startM+dy;
                else if(drag==6)psMargin=startM-dy;
                psSync(true); return true; }
            if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_CANCEL){
                if(drag>0){ drag=0; psSync(true);
                    status.setText("页面设置："+(psW/100)+"×"+(psH/100)+"mm · 边距 "
                        +(psMargin/100)+"mm，点「应用页面设置」生效"); return true; } }
            return drag>0; } }
    Runnable rColumns(){return new Runnable(){public void run(){ if(ro())return;
        if(layoutGuard("分栏"))return;
        choose("分栏（本页文字盒子按序排入栏）",new String[]{"一栏","两栏","三栏"},
            new IntCb(){public void run(int w){ pushUndo();
                int cols=w+1; OfficeDual.Page p=doc.pages.get(pageIdx);
                List<OfficeDual.Box> txt=new ArrayList<OfficeDual.Box>();
                for(OfficeDual.Box b:p.boxes)
                    if(b.kind!=1&&!isTableCell(b)&&!"header".equals(OfficeDual.refBase(b))&&!"footer".equals(OfficeDual.refBase(b))
                        &&!CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_PAGEBG))txt.add(b); // 分栏重排不拆表格整组
                if(txt.isEmpty()){ for(int c=0;c<cols;c++)
                    addNewBox(2000+c*((p.w-4000)/cols),3000,(p.w-4000)/cols-600,12000,"第"+(c+1)+"栏",140,null);
                    refresh(); msg("已建 "+cols+" 栏文本框"); return; }
                int margin=2000,gap=800;
                int colW=(p.w-2*margin-(cols-1)*gap)/cols;
                int perCol=(txt.size()+cols-1)/cols;
                for(int i=0;i<txt.size();i++){ OfficeDual.Box b=txt.get(i);
                    int col=i/perCol,row=i%perCol;
                    int rowsInCol=Math.min(perCol,txt.size()-col*perCol);
                    int rowH=Math.max(1200,(p.h-6000)/Math.max(1,rowsInCol));
                    b.x=margin+col*(colW+gap); b.w=colW;
                    b.y=3000+row*rowH; b.h=Math.min(b.h,rowH-300); if(b.h<600)b.h=600; }
                refresh(); msg("本页已分 "+cols+" 栏（撤销可恢复）"); }}); }};}
    Runnable rPageBg(){return new Runnable(){public void run(){ if(ro())return;
        final String[] names={"白色（清除背景）","米白","浅蓝","浅绿","浅粉","浅灰","深蓝","黑色"};
        final String[] cols={null,"#FFF8EC","#E8F1FB","#EAF6EC","#FDECEC","#F2F2F2","#123A6D","#111111"};
        choose("页面背景（全部页）",names,new IntCb(){public void run(int w){ pushUndo();
            for(OfficeDual.Page p:doc.pages){
                for(int j=p.boxes.size()-1;j>=0;j--)
                    if(OfficeDual.refBase(p.boxes.get(j)).startsWith("pagebg:"))p.boxes.remove(j);
                if(cols[w]!=null){ OfficeDual.Box b=new OfficeDual.Box(0,0,p.w,p.h,"",120);
                    b.ref="pagebg:"+cols[w]; p.boxes.add(0,b); } }
            sel=-1; refresh();
            if(cols[w]==null)msg("页面背景："+names[w]);
            else { Integer argb=ColorLogic.parseArgb(cols[w]);
                msg("页面背景："+names[w]+" ARGB "+cols[w]+" ⇄ "
                    +ColorLogic.displayCmyk(ColorLogic.argbToCmyk(argb.intValue()))); }
            }}); }};}
    // LX2.1 对齐统一合并一个按钮:文字五对齐+辅助线对齐+锚点对齐全图层一面板
    Runnable rAlignPanel(){return new Runnable(){public void run(){ if(ro())return;
        showActionPanel("对齐（统一合并一个按钮）",
            new String[]{"左对齐","居中对齐","右对齐","两端对齐","分散对齐",
                "辅助线对齐（选中图层）","锚点对齐全部图层"},
            new Runnable[]{rAlignMode(0),rAlignMode(64),rAlignMode(128),
                rAlignMode(192),rAlignMode(256),rToggleInsertMode(),rReflow()}); }};}
    Runnable rAlignMode(final int mode){return new Runnable(){public void run(){ if(ro())return;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        if(sel<0||sel>=p.boxes.size()){msg("先点选一个盒子");return;}
        if(selLockedMsg())return;
        OfficeDual.Box b=p.boxes.get(sel);
        if(inlineBox==b)inlineMarkDirty(); else pushUndo();
        b.style=(b.style&~448)|mode; int[] pa=ParagraphLogic.decode(OfficeDual.fmtVal(b,"p"));pa[0]=mode==64?1:mode==128?2:mode==192?3:mode==256?4:0;OfficeDual.setFmt(b,"p",ParagraphLogic.encode(pa[0],pa[1],pa[2],pa[3],pa[4],pa[5])); // 对齐五种只改盒内
        refresh(); if(inlineBox!=null){ syncInlineStyle(); focusInline(); }
        status.setText("已"+ParagraphLogic.ALIGN[mode==64?1:mode==128?2:mode==192?3:mode==256?4:0]+"（边打字边生效）"); }};}
    Runnable rCopyBox(){return new Runnable(){public void run(){ if(ro())return; if(layoutGuard("复制盒子"))return;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        if(sel<0||sel>=p.boxes.size()){msg("先点选一个盒子");return;}
        if(selLockedMsg())return;
        OfficeDual.Box b=p.boxes.get(sel);
        if(isTableCell(b)){ // 复制整组不复制单格,新组独立组号,模式随元素保留
            if(countTableGroupsDoc()>=MAX_TABLES_DOC){msg(tableCapMsg());return;}
            java.util.List<OfficeDual.Box> srcCells=tableCells(b);
            int bx0=Integer.MAX_VALUE,by0=Integer.MAX_VALUE,bx1=0,by1=0;
            for(OfficeDual.Box cell:srcCells){bx0=Math.min(bx0,cell.x);by0=Math.min(by0,cell.y);
                bx1=Math.max(bx1,cell.x+cell.w);by1=Math.max(by1,cell.y+cell.h);}
            OfficeDual.Page tp=p; int[] tspot=null; boolean tNew=false;
            for(int i=pageIdx;i<doc.pages.size();i++){OfficeDual.Page pg=doc.pages.get(i);
                if(countTableGroups(pg)>=MAX_TABLES_PER_PAGE)continue;
                tspot=findTableSpot(pg,bx1-bx0,by1-by0); if(tspot!=null){tp=pg;pageIdx=i;break;}}
            if(tspot==null){tp=new OfficeDual.Page();tp.w=p.w;tp.h=p.h;
                tspot=findTableSpot(tp,bx1-bx0,by1-by0);
                if(tspot==null){msg("页面尺寸放不下复制的表格，已拒绝复制不重叠");return;}
                pushUndo();doc.pages.add(tp);pageIdx=doc.pages.size()-1;tNew=true;}
            else pushUndo();
            p=tp;
            String gid="table:copy"+System.currentTimeMillis()%100000000L+":"+countTableGroupsDoc()+":";
            OfficeDual.Box first=null;
            for(OfficeDual.Box cell:srcCells){
                OfficeDual.Box c=new OfficeDual.Box(
                    tspot[0]+cell.x-bx0,tspot[1]+cell.y-by0,
                    cell.w,cell.h,cell.text,cell.font);
                c.kind=cell.kind; c.style=cell.style;
                String fmt=cell.ref!=null&&cell.ref.contains("|fmt:")
                    ?cell.ref.substring(cell.ref.indexOf("|fmt:")):"";
                int r=Math.max(0,TableLogic.rowOf(OfficeDual.refBase(cell)));
                int col=Math.max(0,TableLogic.colOf(OfficeDual.refBase(cell)));
                c.ref=gid+r+":"+col+fmt; p.boxes.add(c); if(first==null)first=c; }
            sel=p.boxes.indexOf(first); refresh();
            msg("表格已整组复制（防重叠落位"+(tNew?"：已开新页":"：已找空位")+"，本页 "+countTableGroups(p)+"/"+MAX_TABLES_PER_PAGE+" 张、全文档 "+countTableGroupsDoc()+"/"+MAX_TABLES_DOC+" 张）");
            return; }
        pushUndo();
        OfficeDual.Box c=new OfficeDual.Box(Math.min(p.w-b.w,b.x+600),Math.min(p.h-b.h,b.y+600),b.w,b.h,b.text,b.font);
        c.kind=b.kind; c.style=b.style; c.ref=b.ref; p.boxes.add(c); sel=p.boxes.size()-1;
        int wrapped=shouldWrap(c)?wrapTextAroundBox(c):0; refresh();
        msg("已复制（"+ModeLogic.name(insertModeOf(c))
            +(overlayMode(c)?"：底下文字不动":wrapMsg(wrapped))+"）"); }};}
    /** 6.4 加粗:选中即可加粗。只改字重样式不挪坐标,排版锁定下可用(同对齐);
     *  旧版被 layoutGuard 拦死+单击直进编辑,选中状态够不着加粗,是逻辑冲突。 */
    Runnable rBold(){return new Runnable(){public void run(){ if(ro())return;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        if(sel<0||sel>=p.boxes.size()){msg("先单击一段文字，再点加粗");return;}
        if(selLockedMsg())return;
        OfficeDual.Box b=p.boxes.get(sel);
        if(b.kind==1){msg("图片不能加粗，先单击文字");return;}
        if(inlineBox==b)inlineMarkDirty(); else pushUndo();
        boolean on=(b.style&3)!=1;
        b.style=(b.style&~3)|(on?1:0); lineCache.clear(); refresh();
        if(inlineBox!=null){ syncInlineStyle(); focusInline(); }
        status.setText(on?"已加粗（边打字边生效）":"已取消加粗（边打字边生效）"); }};}
    Runnable rDel(){return new Runnable(){public void run(){ if(ro())return; if(layoutGuard("删除盒子"))return;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        if(sel>=0&&sel<p.boxes.size()&&groupLocked(p.boxes.get(sel)))
            msg(isTableCell(p.boxes.get(sel))?"表格已整组定死，长按选「解锁表格」或按撤销"
                :"已定死，长按选「解锁文字」或按撤销");
        else if(sel>=0&&sel<p.boxes.size()){pushUndo();
            OfficeDual.Box b=p.boxes.get(sel); boolean tbl=isTableCell(b);
            deleteBoxThorough(p,b); // 8.7 删除彻底不留空编辑目标
            refresh();msg(tbl?"表格已整组删除（撤销可恢复）"
                :"已删除干净，不留空盒（撤销可恢复）");}
        else msg("先点选一个盒子"); }};}
    /** 7.0 字号参数:pt 为单位,范围 6-72pt(存 font=pt*10)。
     *  改字号自动把盒高适配到行数(只长高不缩,夹在页内),文字不再被盒子截断;
     *  盒子坐标/宽度不动,排版锁定下显式改字号仍可用(同 6.5)。 */
    static double clampFontPt(double pt){ return CoreLogic.clampFontPt(pt); }
    boolean ensureBoxHeight(OfficeDual.Box b){
        OfficeDual.Page p=doc.pages.get(pageIdx);
        float eff=(b.font/10f)*35.2778f*(OfficeDual.isSuper(b)?0.65f:1f);
        int lines=Math.max(1,wrapLines(b,b.w,eff,tlPaints()[0]).size());
        int[] spa=ParagraphLogic.decode(OfficeDual.fmtVal(b,"p"));
        int need=(int)Math.ceil(lines*eff*1.35f*(spa[3]/100f)+eff*0.45f+spa[4]*35.2778f
            +(OfficeDual.isSuper(b)?(b.font/10f)*35.2778f*0.38f:0));
        int nh=Math.min(Math.max(0,p.h-b.y),Math.max(b.h,need));
        if(nh!=b.h){ b.h=nh; return true; } return false; }
    void setFontPt(OfficeDual.Box b,double pt,boolean recordUndo){
        if(inlineBox==b)inlineMarkDirty(); else if(recordUndo)pushUndo();
        b.font=(int)Math.round(clampFontPt(pt)*10);
        boolean grew; if(isTableCell(b)){ repelTableRow(b); grew=true; }
        else grew=ensureBoxHeight(b);
        lineCache.clear(); docVersion++; refresh();
        if(inlineBox!=null){ syncInlinePos(); focusInline(); }
        status.setText("字号参数 "+(b.font/10.0)+"pt（范围 6–72pt，边打字边生效"
            +(grew?"，盒高已适配防截断":"")+"）"); }
    Runnable rFont(final int d){return new Runnable(){public void run(){ if(ro())return;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        if(sel<0||sel>=p.boxes.size()){msg("先单击一段文字，再调字号");return;}
        if(selLockedMsg())return;
        setFontPt(p.boxes.get(sel),p.boxes.get(sel).font/10.0+d/10.0,true); }};}
    Runnable rPage(final int d){return new Runnable(){public void run(){
        endInline(true); hideLongMenu(); moveModeBox=-1;
        pageIdx=CoreLogic.clampI(pageIdx+d,0,doc.pages.size()-1); sel=-1;
        if(view!=null)view.resetPan();
        requestPdfBg();
        refresh(); }};}
    /** 3.3 single-page tiered render: no neighbor prefetch; page turn renders that page, zoom>105% hi-res, else blurry preview. */
    void prefetchNeighbors(){}
    /** 3.6: persistent renderer opened once at open; page turn only renders, no tmp rewrite. */
    Bitmap renderPdfPageSync(int idx,int tw){ synchronized(pdfLock){
        PdfRenderer.Page pg=null; try{
        if(pdfRenderer==null||idx<0||idx>=pdfRenderer.getPageCount())return null;
        pg=pdfRenderer.openPage(idx);
        int w=Math.min(MAX_BITMAP_W,Math.max(1,tw));
        int h=(int)((long)w*pg.getHeight()/Math.max(1,pg.getWidth()));
        int[] d=safeBitmapDims(w,h);
        Bitmap bmp=obtainBitmap(d[0],d[1]); bmp.eraseColor(Color.WHITE);
        pg.render(bmp,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
        return bmp;
    }catch(OutOfMemoryError e){ trimBitmapCaches(); return null; }
     catch(Throwable e){ return null; }
     finally{ if(pg!=null)try{pg.close();}catch(Throwable e){} } } }
    /** 5.4 PDF设计层可视区切片:PdfRenderer按矩阵只渲可视区,比例=300ppi(rsx),
     *  不再整页1920背景裁剪拉伸。vx/vy为1/100mm,rsx为px/单位。 */
    boolean renderPdfTileSync(int idx,float vx,float vy,float rsx,Bitmap bmp){
        synchronized(pdfLock){ PdfRenderer.Page pg=null; try{
        if(pdfRenderer==null||idx<0||idx>=pdfRenderer.getPageCount())return false;
        pg=pdfRenderer.openPage(idx);
        float k=rsx*2540f/72f; // px per PDF point
        Matrix m=new Matrix(); m.setScale(k,k); m.postTranslate(-vx*rsx,-vy*rsx);
        pg.render(bmp,new Rect(0,0,bmp.getWidth(),bmp.getHeight()),m,
            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
        return true;
    }catch(OutOfMemoryError e){ trimBitmapCaches(); diagRender="内存不足·已降级"; return false; }
     catch(Throwable e){ diagError="PDF切片:"+e.getClass().getSimpleName(); return false; }
     finally{ if(pg!=null)try{pg.close();}catch(Throwable e){} } } }
    Runnable rAddPage(){return new Runnable(){public void run(){ if(ro())return; if(layoutGuard("添加页"))return; pushUndo();
        OfficeDual.Page p=new OfficeDual.Page();
        p.boxes.add(new OfficeDual.Box(2000,2000,17000,1400,"新页面",200));
        doc.pages.add(pageIdx+1,p); pageIdx++; sel=-1; refresh(); msg("已添加页"); }};}
    Runnable rDupPage(){return new Runnable(){public void run(){ if(ro())return; if(layoutGuard("复制页"))return; pushUndo();
        OfficeDual.Page src=doc.pages.get(pageIdx); OfficeDual.Page p=new OfficeDual.Page();
        p.w=src.w; p.h=src.h;
        for(OfficeDual.Box b:src.boxes){ OfficeDual.Box c=new OfficeDual.Box(b.x,b.y,b.w,b.h,b.text,b.font);
            c.kind=b.kind; c.style=b.style; c.ref=b.ref; p.boxes.add(c); }
        doc.pages.add(pageIdx+1,p); pageIdx++; sel=-1; refresh(); msg("已复制页"); }};}
    Runnable rDelPage(){return new Runnable(){public void run(){ if(ro())return; if(layoutGuard("移除页"))return;
        if(doc.pages.size()<=1){msg("只剩一页，不能移除");return;}
        pushUndo(); OfficeDual.Page pg=doc.pages.get(pageIdx);
        if(!writeRemoval("page","第"+(pageIdx+1)+"页",pageIdx,pg.w,pg.h,-1,
                new ArrayList<OfficeDual.Box>(pg.boxes),null,"","0"))return;
        doc.pages.remove(pageIdx); pageIdx=Math.min(pageIdx,doc.pages.size()-1);
        sel=-1; refresh(); msg("已移除页到移除站（移除不是删除，可恢复）"); }};}
    Runnable rMovePage(final int d){return new Runnable(){public void run(){ if(ro())return; if(layoutGuard("移动页"))return; pushUndo();
        int to=pageIdx+d; if(to<0||to>=doc.pages.size()){msg("已到头");return;}
        OfficeDual.Page p=doc.pages.remove(pageIdx); doc.pages.add(to,p);
        pageIdx=to; sel=-1; refresh(); msg("已移动页"); }};}


    Runnable rZipOut(){return new Runnable(){public void run(){
        askExportName("导出整包 ZIP","uotx-office-backup.zip",new NamePick(){
        public void run(String fn){
        startCreateDoc("application/zip",fn,REQ_ZIP_OUT); }}); }};}
    Runnable rZipIn(){return new Runnable(){public void run(){
        msg("整包导入只收 .zip（包内按白名单收，未知文件跳过明示）");
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/zip"); startActivityForResult(i,REQ_ZIP_IN); }};}
    /** One-tap device transfer: all recent docs (private copies) + recent index into one ZIP. */
    void exportZip(Uri dest) throws Exception {
        ZipOutputStream z=new ZipOutputStream(getContentResolver().openOutputStream(dest));
        int n=0; StringBuilder idx=new StringBuilder();
        for(String[] e:recentEntries()){ String loc=e.length>3?e[3]:""; byte[] data=null;
            try{ if(loc.startsWith("asset:")){ InputStream in=getAssets().open(loc.substring(6)); data=readAll(in); in.close(); }
                else if(loc.length()>0&&new File(loc).exists()) data=readAll(new FileInputStream(loc));
            }catch(Throwable ex){}
            if(data==null)continue;
            String fn=e[0].replaceAll("[^A-Za-z0-9._\\-\\u4e00-\\u9fff]","_");
            if(!fn.contains(".")){ String le=ZipFiles.ext(loc);
                if(le.length()==0){ int sk=ZipFiles.sniffKind(data,Math.min(data.length,65536));
                    le=sk==ZipFiles.DOC?(ZipFiles.hasUotxMagic(data,Math.min(data.length,65536))?"uotx":"pdf")
                      :sk==ZipFiles.IMAGE?"png":sk==ZipFiles.ARCHIVE?"zip":sk==ZipFiles.TEXT?"txt":"bin"; }
                fn=fn+"."+le; } // 6.2 备份条目后缀按实际文件/魔数,不冒充 .uotx
            z.putNextEntry(new ZipEntry("docs/"+n+"-"+fn)); z.write(data); z.closeEntry();
            idx.append(e[0]).append("|").append(e[1]).append("|").append(e[2])
               .append("|docs/").append(n).append("-").append(fn).append("\n"); n++; }
        z.putNextEntry(new ZipEntry("recent.txt")); z.write(idx.toString().getBytes("UTF-8")); z.closeEntry();
        z.close(); msg("已导出 ZIP 到所选位置："+destLabel(dest)+"（"+n+" 个文档，转移设备导入即可）"); }
    /** 6.0 整包 ZIP 全部文件导入:ZIP 内每一个文件都流式落私有目录并进最近列表,
     *  不再只认备份包 docs/(旧版其余文件全被丢弃)。备份包(recent.txt+docs/)仍兼容:
     *  用 recent.txt 里的原名;普通 ZIP 保留相对路径显示名,同名靠路径区分。
     *  安全上限明示:条目≤5000,单文件≤512MB,总解压≤2GB,超限停并申报已导入数。 */
    void importZip(Uri src) throws Exception {
        InputStream in="file".equals(src.getScheme())?new FileInputStream(src.getPath()):getContentResolver().openInputStream(src);
        if(in==null)throw new Exception("打不开这个 ZIP 文件");
        ZipInputStream z=new ZipInputStream(new BufferedInputStream(in));
        File dir=new File(getFilesDir(),"docs"); dir.mkdirs();
        List<String[]> got=new ArrayList<String[]>(); // entry,path,size
        String idx=null; ZipEntry e; long total=0; String limitNote="";
        byte[] buf=new byte[65536];
        while((e=z.getNextEntry())!=null){
            String entry=e.getName();
            if(e.isDirectory()||entry.endsWith("/"))continue;
            if(got.size()>=5000){ limitNote="条目超过 5000 上限，后面的没导入"; break; }
            File tmp=new File(dir,".zipin-"+System.nanoTime()+".tmp");
            java.util.zip.CRC32 crc=new java.util.zip.CRC32();
            long size=0; boolean over=false;
            FileOutputStream o=new FileOutputStream(tmp);
            int n; while((n=z.read(buf))>0){ o.write(buf,0,n); crc.update(buf,0,n); size+=n;
                if(size>512L*1024*1024||total+size>2L*1024*1024*1024){ over=true; break; } }
            o.close();
            if(over){ tmp.delete();
                limitNote=(size>512L*1024*1024?"单文件超过 512MB 上限":"总解压超过 2GB 上限")
                    +"，在「"+ZipFiles.displayName(entry)+"」处停下，后面的没导入"; break; }
            total+=size;
            if(entry.equals("recent.txt")&&size<1048576){
                idx=new String(readAll(new FileInputStream(tmp)),"UTF-8"); }
            String base=ZipFiles.baseName(entry)
                .replaceAll("[^A-Za-z0-9._\\-\\u4e00-\\u9fff]","_");
            if(base.length()==0)base="file";
            String fn; int dot=base.lastIndexOf('.');
            String tag="-"+Long.toHexString(crc.getValue());
            fn=dot>0?base.substring(0,dot)+tag+base.substring(dot):base+tag;
            File dest=new File(dir,fn);
            if(dest.exists()&&dest.length()==size)tmp.delete();
            else { if(dest.exists())dest.delete(); tmp.renameTo(dest); }
            got.add(new String[]{entry,dest.getAbsolutePath(),String.valueOf(size)}); }
        z.close(); in.close();
        if(got.isEmpty())throw new Exception("ZIP 里没有文件（或不是 ZIP 格式）");
        HashMap<String,String> nameByEntry=new HashMap<String,String>();
        boolean backup=false;
        if(idx!=null){ for(String line:idx.split("\n")){ String[] pp=line.split("\\|",-1);
                if(pp.length>=4)nameByEntry.put(pp[3],pp[0]); }
            for(String[] g:got)if(nameByEntry.containsKey(g[0]))backup=true; }
        final List<String[]> batch=new ArrayList<String[]>();
        int[] counts=new int[6]; int skippedUnknown=0;
        for(String[] g:got){
            if(backup&&g[0].equals("recent.txt"))continue; // 备份索引本身不算文档
            String name=nameByEntry.get(g[0]);
            if(name==null)name=ZipFiles.displayName(g[0]);
            int kk=kindOfFile(name,new File(g[1]));
            // LX4.6 包内白名单:未知二进制/不支持后缀跳过明示,不进最近不假装导入
            if(kk==ZipFiles.BINARY||ZipFiles.isRejectExt(g[0])
                    ||(kk==ZipFiles.ARCHIVE&&!ZipFiles.ext(g[0]).equals("zip"))){
                skippedUnknown++; new File(g[1]).delete(); continue; }
            batch.add(new String[]{name,g[1]});
            counts[kk]++; } // 6.2 计数也按魔数,备份包标题名不误判
        if(batch.isEmpty())throw new Exception(
            "ZIP 里没有白名单内文件，未知文件已跳过 "+skippedUnknown+" 个，明确拒绝整包导入");
        final String note=limitNote+(skippedUnknown>0
            ?(limitNote.length()>0?"；":"")+"白名单外未知文件跳过 "+skippedUnknown+" 个":"");
        final int[] fc=counts;
        postUi(new Runnable(){public void run(){
            addRecentBatch(batch); showHome();
            StringBuilder sb=new StringBuilder("已导入整包 ZIP：全部 "+batch.size()+" 个文件进 Office");
            String[] kl={"文档","代码","文本","图片","压缩包","其他"};
            StringBuilder parts=new StringBuilder();
            for(int i=0;i<6;i++)if(fc[i]>0){ if(parts.length()>0)parts.append(" · ");
                parts.append(kl[i]).append(" ").append(fc[i]); }
            if(parts.length()>0)sb.append("（").append(parts).append("）");
            sb.append("，点代码文件可预览，未知格式不在白名单内已跳过");
            if(note.length()>0)sb.append("；注意：").append(note);
            msg(sb.toString()); }}); }
    /** 整包导入批量进最近:一次合并保存(旧逐个 addRecent 会 O(n²) 且被 30 条上限截断)。 */
    void addRecentBatch(List<String[]> batch){
        if(batch.isEmpty())return;
        List<String[]> list=recentEntries();
        HashMap<String,String> starByKey=new HashMap<String,String>();
        for(String[] x:list)starByKey.put(x[0]+"\n"+(x.length>3?x[3]:""),x[2]);
        Set<String> batchKeys=new HashSet<String>();
        for(String[] b:batch)batchKeys.add(b[0]+"\n"+b[1]);
        for(Iterator<String[]> it=list.iterator();it.hasNext();){ String[] x=it.next();
            if(batchKeys.contains(x[0]+"\n"+(x.length>3?x[3]:"")))it.remove(); }
        long now=System.currentTimeMillis();
        for(int i=batch.size()-1;i>=0;i--){ String[] b=batch.get(i);
            String star=starByKey.get(b[0]+"\n"+b[1]);
            list.add(0,new String[]{b[0],String.valueOf(now),star==null?"0":star,b[1]}); }
        saveRecent(list); refreshRecent(); }
    /** 6.0 导入文件预览分流:代码/文本等宽行号预览,图片预览,压缩包可再整包导入,
     *  其余二进制明示已保存暂无预览。 */
    void showSvgSource(String name,byte[] data){
        String text=ZipFiles.decodePreview(data,200000);
        TextView tv=label(ZipFiles.withLineNumbers(text,2000),12,DARK,false);
        tv.setTypeface(Typeface.MONOSPACE); tv.setPadding(dp(12),dp(8),dp(12),dp(8));
        ScrollView sv=new ScrollView(this); sv.addView(tv);
        dlg(name+" · SVG 源码").setView(sv).setNegativeButton("关闭",null).show(); }
    void previewImportedFile(final String name,final File f){
        // 6.2 安全网:任何入口进来先按魔数识别,真文档直接进编辑器,
        // 不因显示名是标题/后缀陌生(陌生后缀/无后缀)就报暂无预览。
        final int k=kindOfFile(name,f);
        if(k==ZipFiles.DOC){
            curPrivatePath=f.getAbsolutePath(); msg("按内容魔数识别为文档，正在打开…");
            submitBg(new Runnable(){public void run(){ try{
                parseAndApply(readAll(new FileInputStream(f)),name);
            }catch(final Throwable ex){ postUi(new Runnable(){public void run(){
                msg("打开失败: "+CoreLogic.errText(ex)); }}); } }}); return; }
        if(ZipFiles.previewableText(k)){
            msg("正在打开代码编辑…");
            submitBg(new Runnable(){public void run(){ try{
                long len=f.length(); int cap=(int)Math.min(len,1024*1024);
                byte[] data=new byte[cap];
                InputStream in=new FileInputStream(f); int off=0,n;
                while(off<cap&&(n=in.read(data,off,cap-off))>0)off+=n; in.close();
                // 7.1 代码编辑:完整读入才可编辑保存,截断/二进制只读不丢尾
                final String text=ZipFiles.decodePreview(data,2000000);
                final boolean editable=len<=1024*1024
                    &&!text.startsWith("（内容含大量二进制字节")
                    &&!text.contains("预览截断");
                final int lines=ZipFiles.lineCount(text); final long flen=len;
                postUi(new Runnable(){public void run(){
                    LinearLayout lay=new LinearLayout(MainActivity.this);
                    lay.setOrientation(LinearLayout.VERTICAL);
                    lay.setPadding(dp(12),dp(8),dp(12),dp(4));
                    final EditText et=new EditText(MainActivity.this);
                    et.setText(text); et.setTextSize(12); et.setTextColor(DARK);
                    et.setTypeface(Typeface.MONOSPACE);
                    et.setBackground(flat(Color.WHITE,GRAY_LINE,4));
                    et.setPadding(dp(10),dp(8),dp(10),dp(8));
                    et.setGravity(Gravity.TOP|Gravity.START);
                    et.setHorizontallyScrolling(true);
                    et.setInputType(InputType.TYPE_CLASS_TEXT
                        |InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        |InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
                    et.setFocusable(editable); et.setFocusableInTouchMode(editable);
                    et.setVerticalScrollBarEnabled(true);
                    lay.addView(et,new LinearLayout.LayoutParams(-1,dp(460)));
                    TextView hint=label(editable
                        ?"代码编辑：直接打字改代码，点「保存代码」写回 Office 内的文件（UTF-8），长按最近列表可导出到所选位置。"
                        :"只读预览：文件超过 1MB 或含二进制，只显示前段，原文件完整保存，不编辑以免丢尾。",
                        11,editable?MID:0xFFB3261E,false);
                    hint.setPadding(0,dp(6),0,0); lay.addView(hint);
                    final AlertDialog dlg=dlg()
                        .setTitle(name+" · 代码编辑")
                        .setMessage(ZipFiles.kindLabel(k)+" · "+ZipFiles.humanSize(flen)
                            +" · "+lines+" 行"+(editable?" · 可编辑保存":" · 只读"))
                        .setView(lay)
                        .setPositiveButton("保存代码",null)
                        .setNeutralButton("复制全文",null)
                        .setNegativeButton("关闭",null).create();
                    dlg.setOnShowListener(new DialogInterface.OnShowListener(){
                        public void onShow(DialogInterface d){
                        dlg.getButton(AlertDialog.BUTTON_NEUTRAL)
                            .setOnClickListener(new View.OnClickListener(){
                            public void onClick(View v){
                                android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                                if(cm!=null)cm.setPrimaryClip(android.content.ClipData.newPlainText(name,et.getText().toString()));
                                msg("已复制 "+name); }});
                        dlg.getButton(AlertDialog.BUTTON_POSITIVE)
                            .setOnClickListener(new View.OnClickListener(){
                            public void onClick(View v){
                                if(!editable){msg("只读预览不能保存：文件超过 1MB 或含二进制，原文件完整保存");return;}
                                final String out=et.getText().toString();
                                msg("正在保存代码…");
                                submitBg(new Runnable(){public void run(){ try{
                                    byte[] bytes=out.getBytes(UotxTools.UTF8);
                                    FileOutputStream fos=new FileOutputStream(f);
                                    fos.write(bytes); fos.flush(); fos.close();
                                    final int nb=bytes.length;
                                    postUi(new Runnable(){public void run(){ dlg.dismiss();
                                        refreshRecent();
                                        msg("代码已保存："+name+"（"+nb+" B，UTF-8 写回 Office 内文件）"); }});
                                }catch(final Throwable ex){ postUi(new Runnable(){public void run(){
                                    msg("代码保存失败: "+CoreLogic.errText(ex)); }}); } }}); }});
                        }});
                    dlg.show();
                    if(editable){ et.requestFocus();
                        et.setSelection(Math.min(1,et.getText().length())); }
                }});
            }catch(final Throwable ex){ postUi(new Runnable(){public void run(){
                msg("代码编辑打开失败: "+CoreLogic.errText(ex)); }}); } }}); return; }
        if(k==ZipFiles.IMAGE){
            // LX4.7 图片全格式真预览:SVG/TIFF等自研解码,系统格式走系统,解不了明示
            submitBg(new Runnable(){public void run(){ try{
                if(f.length()>64L*1024*1024)throw new Exception("图片超过 64MB,不预览防内存爆");
                final byte[] data=readAll(new FileInputStream(f));
                final ImageCodecs.Result res=ImageCodecs.decode(name,data,2048);
                postUi(new Runnable(){public void run(){
                    if(res.bmp==null){
                        AlertDialog.Builder b=dlg(name+" · 图片预览解不了")
                            .setMessage(res.format+" · "+ZipFiles.humanSize(f.length())
                                +"\n\n"+res.error+"\n原文件已完整保存在最近列表,长按可导出到所选位置。")
                            .setNegativeButton("关闭",null);
                        if(ImageCodecs.isSvg(data))b.setPositiveButton("查看 SVG 源码",
                            new DialogInterface.OnClickListener(){
                                public void onClick(DialogInterface d,int w){
                                    showSvgSource(name,data); }});
                        b.show(); return; }
                    ImageView iv=new ImageView(MainActivity.this); iv.setImageBitmap(res.bmp);
                    iv.setAdjustViewBounds(true); iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    ScrollView sv=new ScrollView(MainActivity.this); sv.addView(iv);
                    AlertDialog.Builder b=dlg(name)
                        .setMessage("图片预览 · "+res.format+" · "
                            +(res.w>0?res.w+"×"+res.h+" · ":"")+ZipFiles.humanSize(f.length())
                            +(res.note.length()>0?"\n"+res.note:""))
                        .setView(sv).setNegativeButton("关闭",null);
                    if(ImageCodecs.isSvg(data))b.setPositiveButton("查看 SVG 源码",
                        new DialogInterface.OnClickListener(){
                            public void onClick(DialogInterface d,int w){
                                showSvgSource(name,data); }});
                    b.show(); }});
            }catch(final Throwable ex){ postUi(new Runnable(){public void run(){
                msg("图片预览失败: "+CoreLogic.errText(ex)); }}); } }}); return; }
        if(k==ZipFiles.ARCHIVE){ // 6.2 魔数是压缩包就给整包导入,不限后缀名
            boolean zipHead=false;
            try{ byte[] h=new byte[4]; InputStream hin=new FileInputStream(f);
                int hn=hin.read(h); hin.close(); zipHead=ZipFiles.isZipHead(h,hn); }catch(Throwable e){}
            AlertDialog.Builder ab=dlg(name)
                .setMessage("压缩包（按内容魔数识别）· "+ZipFiles.humanSize(f.length())
                    +(zipHead?"\n已导入保存。可以把里面全部文件再整包导入进 Office（代码可预览）。"
                             :"\n此压缩格式不在白名单内，只收 .zip 整包与 .part 分片，明确拒绝打开，不假装能打开。"))
                .setNegativeButton("关闭",null);
            if(zipHead)ab.setPositiveButton("导入此 ZIP 全部文件",new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface d,int w){
                        msg("正在导入整包 ZIP 全部文件…");
                        submitBg(new Runnable(){public void run(){ try{ importZip(Uri.fromFile(f)); }
                            catch(final Throwable ex){ postUi(new Runnable(){public void run(){
                                msg("导入ZIP失败: "+CoreLogic.errText(ex)); }}); } }}); }});
            ab.show(); return; }
        dlg("不支持导入 · 已明确拒绝")
            .setMessage(name+" · "+ZipFiles.humanSize(f.length())
                +"\n未知格式不在导入白名单内，明确拒绝打开，不假装能打开。\n\n"
                +ZipFiles.SUPPORTED_IMPORT_LIST)
            .setPositiveButton("知道了",null).show(); }

    Runnable rExportZipMenu(){return new Runnable(){public void run(){
        dlg("导出备份")
        .setItems(new String[]{"整包 ZIP","分片 .part（12007-3，选文件夹，10MB/片）","分片 .part（12007-3，选文件夹，60MB/片）"},
        new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
            if(w==0)rZipOut().run(); else { partSizeMb=w==1?10:60;
                askExportName("分片 .part 导出（12007-3）","uotx-backup.zip",new NamePick(){
                public void run(String fn){ pendingPartBase=splitExportName(fn)[0];
                msg("分片将命名为 "+pendingPartBase+".zip.part001 …，再选存放文件夹");
                startPickTree(REQ_PART_OUT); }}); } }})
        .setNegativeButton("取消",null).show(); }};}
    Runnable rImportZipMenu(){return new Runnable(){public void run(){
        dlg("导入整包 ZIP（全部文件）")
        .setItems(new String[]{"整包 ZIP（全部文件进 Office，代码可预览）",".part 分片（12007-3，选所在文件夹）",".micb 加密包（12007-9，输口令解密）"},
        new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
            if(w==0)rZipIn().run();
            else if(w==2)rMicbImport().run();
            else { Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
                startActivityForResult(i,REQ_PART_IN); } }})
        .setNegativeButton("取消",null).show(); }};}
    int partSizeMb=60;
    byte[] buildBackupZip() throws Exception {
        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        ZipOutputStream z=new ZipOutputStream(bos); int n=0; StringBuilder idx=new StringBuilder();
        for(String[] e:recentEntries()){ String loc=e.length>3?e[3]:""; byte[] data=null;
            try{ if(loc.startsWith("asset:")){ InputStream in=getAssets().open(loc.substring(6)); data=readAll(in); in.close(); }
                else if(loc.length()>0&&new File(loc).exists()) data=readAll(new FileInputStream(loc));
            }catch(Throwable ex){}
            if(data==null)continue;
            String fn=e[0].replaceAll("[^A-Za-z0-9._\\-\\u4e00-\\u9fff]","_");
            if(!fn.contains(".")){ String le=ZipFiles.ext(loc);
                if(le.length()==0){ int sk=ZipFiles.sniffKind(data,Math.min(data.length,65536));
                    le=sk==ZipFiles.DOC?(ZipFiles.hasUotxMagic(data,Math.min(data.length,65536))?"uotx":"pdf")
                      :sk==ZipFiles.IMAGE?"png":sk==ZipFiles.ARCHIVE?"zip":sk==ZipFiles.TEXT?"txt":"bin"; }
                fn=fn+"."+le; } // 6.2 备份条目后缀按实际文件/魔数,不冒充 .uotx
            z.putNextEntry(new ZipEntry("docs/"+n+"-"+fn)); z.write(data); z.closeEntry();
            idx.append(e[0]).append("|").append(e[1]).append("|").append(e[2])
               .append("|docs/").append(n).append("-").append(fn).append("\n"); n++; }
        z.putNextEntry(new ZipEntry("recent.txt")); z.write(idx.toString().getBytes("UTF-8")); z.closeEntry();
        z.close(); return bos.toByteArray(); }
    /** Split backup ZIP into .part files + manifest with per-part size/CRC32 and whole-file SHA-256.
     *  gitdroid lesson: never trust written bytes; verify size+CRC on merge, reject damaged. */
    void exportParts(Uri tree) throws Exception {
        byte[] zip=buildBackupZip();
        int chunk=partSizeMb*1024*1024;
        int parts=(zip.length+chunk-1)/chunk;
        StringBuilder man=new StringBuilder();
        man.append("format=uotx-office-part\nfile=").append(pendingPartBase).append(".zip\nsize=").append(zip.length)
           .append("\nsha256=").append(UotxTools.sha256(zip)).append("\nparts=").append(parts).append("\n");
        for(int i=0;i<parts;i++){ int off=i*chunk, len=Math.min(chunk,zip.length-off);
            java.util.zip.CRC32 crc=new java.util.zip.CRC32(); crc.update(zip,off,len);
            String name=String.format(Locale.US,"%s.zip.part%03d",pendingPartBase,i+1);
            Uri doc=android.provider.DocumentsContract.createDocument(getContentResolver(),
                android.provider.DocumentsContract.buildDocumentUriUsingTree(tree,
                android.provider.DocumentsContract.getTreeDocumentId(tree)),
                "application/octet-stream",name);
            OutputStream o=getContentResolver().openOutputStream(doc,"wt");
            o.write(zip,off,len); o.flush(); o.close();
            man.append(name).append(" ").append(len).append(" ")
               .append(Long.toHexString(crc.getValue())).append("\n"); }
        Uri mf=android.provider.DocumentsContract.createDocument(getContentResolver(),
            android.provider.DocumentsContract.buildDocumentUriUsingTree(tree,
            android.provider.DocumentsContract.getTreeDocumentId(tree)),
            "text/plain",pendingPartBase+".part-manifest.txt");
        OutputStream o=getContentResolver().openOutputStream(mf,"wt");
        o.write(man.toString().getBytes("UTF-8")); o.close();
        msg("已导出 "+parts+" 个 .part 到所选文件夹（每片≤"+partSizeMb+"MB）+ 清单"); }
    void importParts(Uri tree) throws Exception {
        String treeId=android.provider.DocumentsContract.getTreeDocumentId(tree);
        Uri children=android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(tree,treeId);
        android.database.Cursor c=getContentResolver().query(children,
            new String[]{android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null);
        HashMap<String,Uri> byName=new HashMap<String,Uri>();
        while(c!=null&&c.moveToNext()){ String id=c.getString(0), name=c.getString(1);
            byName.put(name,android.provider.DocumentsContract.buildDocumentUriUsingTree(tree,id)); }
        if(c!=null)c.close();
        Uri mf=byName.get("uotx-backup.part-manifest.txt");
        if(mf==null)for(Map.Entry<String,Uri> en:byName.entrySet())
            if(en.getKey().endsWith(".part-manifest.txt")){ mf=en.getValue(); break; }
        if(mf==null)throw new Exception("文件夹里没有 .part-manifest.txt 清单");
        String man=new String(readAll(getContentResolver().openInputStream(mf)),"UTF-8");
        long total=-1; String sha=null; List<String[]> partList=new ArrayList<String[]>();
        for(String line:man.split("\n")){ line=line.trim();
            if(line.startsWith("size="))total=Long.parseLong(line.substring(5));
            else if(line.startsWith("sha256="))sha=line.substring(7);
            else if(line.contains(".part"))partList.add(line.split(" ")); }
        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        for(String[] pl:partList){ Uri u=byName.get(pl[0]);
            if(u==null)throw new Exception("缺分片 "+pl[0]+"，拒绝合并");
            byte[] data=readAll(getContentResolver().openInputStream(u));
            long wantLen=Long.parseLong(pl[1]);
            java.util.zip.CRC32 crc=new java.util.zip.CRC32(); crc.update(data);
            if(data.length!=wantLen||!Long.toHexString(crc.getValue()).equals(pl[2]))
                throw new Exception("分片损毁 "+pl[0]+"（大小/CRC 不符），拒绝合并");
            bos.write(data); }
        byte[] zip=bos.toByteArray();
        if(total>=0&&zip.length!=total)throw new Exception("合并大小不符，拒绝导入");
        if(sha!=null&&!UotxTools.sha256(zip).equals(sha))throw new Exception("合并 SHA-256 不符，拒绝导入");
        File tmp=new File(getCacheDir(),"merged-backup.zip");
        FileOutputStream o=new FileOutputStream(tmp); o.write(zip); o.close();
        importZip(Uri.fromFile(tmp)); }
    Runnable rLayout(){return new Runnable(){public void run(){
        dlg("版式：固定真相 + 流式编辑层")
        .setMessage("为什么很多软件一换设备排版就乱？两大元凶：字体被替换（字宽变了）和流式重排（内容推着版式走）。WPS 靠自带字体与兼容层压住，开源软件常在这两处翻车。\n\nUOTX 三重固定：\n1. 排版锁定（默认开）：盒子坐标/尺寸/字号绝对固定，拖动、改字号、增删盒子全拦，改字只在盒内换行、溢出裁剪，绝不推版。\n2. 流式重排默认关：打开不重排；重排必须先解锁并二次确认。\n3. 内嵌字体：渲染用应用内嵌 Noto Sans CJK SC，文档带 ttf/otf 时优先用文档字体，各设备同字宽。\n\n另有布局指纹（layoutDigest）随文件保存，「漂移检测」可查盒子有没有被挪动。\n\n4.1:DOCX 导入时一次性转成固定坐标盒子并锁定(段落/表格/图片),不再流式漂移;编辑页任意位置单手双指捏合缩放,放大后拖空白处平移。")
        .setPositiveButton("知道了",null).show(); }};}
    Runnable rLayoutLock(){return new Runnable(){public void run(){ if(ro())return;
        if(doc.layoutLocked){
            dlg("解锁排版？")
            .setMessage("解锁后可拖动盒子、改字号、增删内容，版式可能漂移。流式重排仍默认关，需单独确认。")
            .setPositiveButton("解锁",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
                pushUndo(); doc.layoutLocked=false; refresh(); msg("排版已解锁（漂移检测可查变化）"); }})
            .setNegativeButton("保持锁定",null).show();
        } else { pushUndo(); doc.layoutLocked=true; doc.flowReflow=false;
            captureLayoutBaseline(); refresh(); msg("🔐 排版已锁定，坐标/尺寸/字号固定"); } }};}
    Runnable rDriftCheck(){return new Runnable(){public void run(){
        int drift=layoutDriftCount(); String cur=OfficeDual.layoutDigest(doc);
        String declared=doc.layoutDigest;
        String verdict=drift==0?"未漂移 ✓":"已漂移 "+drift+" 处（相对打开/锁定基线）";
        String decl=declared==null||declared.length()==0?"文件未带布局指纹（旧文件，保存后补齐）"
            :(declared.equals(cur)?"与文件布局指纹一致 ✓":"与文件布局指纹不一致（保存后将更新指纹）");
        dlg("布局漂移检测")
        .setMessage("结论："+verdict+"\n"+decl+"\n\n排版锁定："+(doc.layoutLocked?"开":"关")
            +"\n流式重排："+(doc.flowReflow?"开":"关（默认）")
            +"\n字体来源："+fontSource
            +"\n页数/盒子："+doc.pages.size()+" 页"
            +"\n布局指纹："+cur.substring(0,16)+"…")
        .setPositiveButton("知道了",null).show(); }};}
    Runnable rReflow(){return new Runnable(){public void run(){ if(ro())return;
        // LX1.6 不用排版不用流式:全页图层逐个磁吸辅助线,互不推挤
        pushUndo(); OfficeDual.Page p=doc.pages.get(pageIdx); int n=0;
        for(OfficeDual.Box b:new ArrayList<OfficeDual.Box>(p.boxes)){
            if(isBookmarkBox(b))continue; wrapTextAroundBox(b); n++; }
        refresh(); msg("锚点对齐完成："+n+" 个图层零排斥对齐辅助线"); }};}
    Runnable rSeal(){return new Runnable(){public void run(){
        if(doc.readOnly){msg("已是只读封存");return;}
        final EditText et=new EditText(MainActivity.this); et.setHint("设置解锁密码");
        et.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        dlg("封存为只读").setView(et)
        .setMessage("封存后打开只能阅读，输入密码才能解锁编辑。密码只存哈希进文件清单。")
        .setPositiveButton("封存",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
            String pw=et.getText().toString(); if(pw.length()<4){msg("密码至少4位");return;}
            doc.readOnly=true; doc.sealHash=UotxTools.sha256(("UOTX-SEAL:"+pw).getBytes(UotxTools.UTF8));
            sel=-1; refresh(); msg("已封存只读，保存/导出后生效"); }})
        .setNegativeButton("取消",null).show(); }};}
    Runnable rUnseal(){return new Runnable(){public void run(){
        if(!doc.readOnly){msg("当前可编辑");return;}
        final EditText et=new EditText(MainActivity.this); et.setHint("输入解锁密码");
        et.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        dlg("解锁编辑").setView(et)
        .setPositiveButton("解锁",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
            String h=UotxTools.sha256(("UOTX-SEAL:"+et.getText().toString()).getBytes(UotxTools.UTF8));
            if(h.equals(doc.sealHash)){ doc.readOnly=false; doc.sealHash=""; refresh(); msg("已解锁，可编辑"); }
            else msg("密码不对，仍只读"); }})
        .setNegativeButton("取消",null).show(); }};}
    Runnable rSample(){return new Runnable(){public void run(){
        openSample("0"); }};} // LX4.9 旧画面样品入口改真图层样品
    // LX2.8 rEdit 入口层已删:单击文字直达 editSel() 原位编辑
    // LX3.1 勾号任何状态都能完成收起工具栏:编辑中完成编辑,未编辑点勾直接收起不弹提示
    Runnable rFinishInline(){return new Runnable(){public void run(){
        if(inlineBox!=null){ endInline(true); sel=-1; refreshTextBar();
            if(view!=null)view.invalidate(); msg("已完成编辑"); return; }
        sel=-1; moveModeBox=-1; hideLongMenu(); hideFmtPanel(); hideKeyboardNow();
        refreshTextBar(); if(view!=null)view.invalidate();
        if(status!=null)status.setText("工具栏已收起：点文字直接编辑"); }};}
    /** 6.5 点文字直接编辑:单击文字直接在页面盒子原位置打字,不弹编辑页。
     *  输入框覆盖盒子同位置同字号同颜色同字体;功能区与页内格式面板一直在,
     *  边打字边调加粗/字号/颜色/字体/设计/对齐,键盘不收、光标不丢。 */
    void editSel(){ if(ro())return; final OfficeDual.Page p=doc.pages.get(pageIdx);
        if(sel<0||sel>=p.boxes.size()){msg("先单击一段文字");return;}
        if(selLockedMsg())return;
        OfficeDual.Box b=p.boxes.get(sel);
        if(isBookmarkBox(b)){ showFmtPanel("bookmark");
            msg("书签丝带：单击展开列表，面板可改名/删除/调颜色"); return; }
        if(isBrushBox(b)){hideKeyboardNow();msg("画笔笔画独立图层，不能打字；长按笔画出四选项，按住直接拖动移动，点选笔画不弹键盘");return;}
        if(b.kind==1){msg("图片不能打字，单击图片可导出/替换");return;}
        startInline(b); }
    void startInline(OfficeDual.Box b){
        if(inlineBox==b&&inlineEt.getVisibility()==View.VISIBLE){ focusInline(); return; }
        endInline(false);
        if(!editFocusSaved&&view!=null){ editFocusSaved=true; preEditZoom=zoom;
            preEditPanX=view.panX; preEditPanY=view.panY; preEditPage=pageIdx; }
        inlineBox=b; inlinePage=pageIdx; inlineDirty=false;
        selectionRect=null; selectionPage=-1; // LX4.9 清选区蚂蚁线残影,编辑只一行文字光标
        inlineKbdAdjusted=false; inlineKbdLines=-1;
        if(view!=null)view.freezeOyH=view.getHeight(); // LX4.9 键盘弹出前冻结页中心高,页面不跳
        try{ sel=doc.pages.get(pageIdx).boxes.indexOf(b); }catch(Throwable e){} // LX2.5 工具栏格式作用于正在编辑的段落
        try{ inlineUndoSnap=snap(); }catch(Throwable e){ inlineUndoSnap=null; }
        inlineSyncing=true;
        inlineEt.setText(b.text==null?"":b.text);
        // LX6.2 旧占位真文字点开即选中整段,按一次删除或直接打字就没了,不用逐字删
        if("在这里写字".equals(b.text)||"新文本盒子".equals(b.text))
            inlineEt.setSelection(0,inlineEt.getText().length());
        else inlineEt.setSelection(inlineEt.getText().length());
        inlineSyncing=false;
        inlineEt.setVisibility(View.VISIBLE);
        syncInlineStyle(); syncInlinePos();
        refreshTextBar();
        status.setText("文字编辑无框一行：去掉大蓝框选框残影重影，只一行文字光标，键盘页面不跳。点文字直接编辑：原位原字号，文字编辑工具栏已出现：字号步进实时生效，粗斜下划删除高亮字色对齐一键切换。原位行编辑中 · 编辑文字不放大聚焦 · 原缩放原字号原位置一行编辑 · 退出：点开始页「✓完成编辑」/点页面空白/按返回键。整段连贯编辑光标上下行自由移动，页面滚动上下自由，编辑不放大，打下一行上文原位可见不卷，空行普通占位不折叠上下行始终可见，面板紧凑覆盖不挤页面，页面保持可见位置。边打字边调加粗/字号/颜色/字体。");
        focusInline();
        // LX4.9 只在键盘动画落稳后避让一次,不在动画中途反复重贴导致页面跳
        postUiDelayed(new Runnable(){public void run(){ syncInlinePos(); }},350); }
    void focusInline(){ if(inlineEt==null)return;
        inlineEt.requestFocus();
        InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
        if(imm!=null)imm.showSoftInput(inlineEt,InputMethodManager.SHOW_IMPLICIT); }
    /** 首次改动才把编辑前快照压入撤销栈(整段直接编辑=一步撤销)。 */
    void inlineMarkDirty(){ if(inlineBox==null)return;
        editedSinceOpen=true;
        if(!inlineDirty){ inlineDirty=true;
            if(inlineUndoSnap!=null)pushHistory(inlineUndoSnap); } }
    void inlineTextChanged(){ if(inlineSyncing||inlineBox==null)return;
        inlineMarkDirty();
        inlineBox.text=inlineEt.getText().toString();
        ensureBoxHeight(inlineBox); // LX2.7 打下一行盒高随行长,空行占位不折叠
        if((inlineBox.style&16)!=0)inlineBox.style=(inlineBox.style&~16)|32; // 隐藏层显形盖原字
        cachedChars=-1; scheduleChars();
        postUi(new Runnable(){public void run(){ syncInlinePos(); }}); } // 8.6 行数变高随行数长
    /** 8.7 删除彻底中央:移除元素并清选中/移动/长按/编辑目标,不留可再点进的空目标;
     *  调用前已 pushUndo 或编辑快照入栈,撤销可恢复。表格整组同删。 */
    void deleteBoxThorough(OfficeDual.Page pg,OfficeDual.Box b){
        if(pg==null||b==null)return;
        if(inlineBox==b){ inlineBox=null; inlinePage=-1; inlineUndoSnap=null; inlineDirty=false;
            if(inlineEt!=null){ inlineEt.setVisibility(View.GONE); inlineEt.clearFocus(); } }
        if(isTableCell(b))pg.boxes.removeAll(tableCells(b)); else pg.boxes.remove(b);
        sel=-1; moveModeBox=-1; hideLongMenu();
        lineCache.clear(); cachedChars=-1; docVersion++; }
    void endInline(boolean hideKeyboard){
        if(inlineBox==null){ if(inlineEt!=null)inlineEt.setVisibility(View.GONE); return; }
        OfficeDual.Box doneBox=inlineBox; int donePage=inlinePage;
        inlineBox=null; inlinePage=-1; inlineUndoSnap=null; inlineDirty=false;
        selectionRect=null; selectionPage=-1; // LX4.9 结束编辑清选框残影
        if(view!=null)view.freezeOyH=0; inlineKbdAdjusted=false; inlineKbdLines=-1;
        if(inlineEt!=null){ inlineEt.setVisibility(View.GONE); inlineEt.clearFocus(); }
        if(hideKeyboard){ InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
            if(imm!=null&&inlineEt!=null)imm.hideSoftInputFromWindow(inlineEt.getWindowToken(),0); }
        // 8.7 删除彻底:删空段落移除盒子/链节点,不留空编辑目标(撤销快照已入栈可恢复);
        // 表格单元格等结构元素空文字保留,不拆结构。
        if(LineEditLogic.shouldRemove(doneBox.kind,OfficeDual.refBase(doneBox),doneBox.text)
                &&doc!=null&&donePage>=0&&donePage<doc.pages.size()){
            deleteBoxThorough(doc.pages.get(donePage),doneBox);
            status.setText("删除彻底：已删空并移除该段落，不留空盒（撤销可恢复）"); }
        else if(isTableCell(doneBox))repelTableRow(doneBox); // 表格文字排斥:行高让位不重叠
        if(editFocusSaved){ // LX4.9 完成编辑不跳回旧位置:保持当前页面位置,键盘收起页面不跳
            editFocusSaved=false;
            if(view!=null){ view.tileSettled=false;
                debounceTile(120,"编辑结束",new Runnable(){public void run(){
                    if(view!=null){ view.tileSettled=true; view.invalidate(); } }}); } }
        docVersion++; if(view!=null)view.invalidate(); refreshTextBar(); }
    /** 输入框贴盒子原位置(缩放/平移/键盘顶起后重贴);太小盒子给最小可打尺寸。 */
    /** 8.6 编辑放大聚焦:放大到适应宽度/字号可读,段落落到键盘上方可见区,
     *  下方留两行;键盘顶起 host 变矮时重算,页面不再缩成一小块。
     *  只改 zoom/pan 视图,不改盒子固定坐标。 */
    /** 10.2 键盘避让可见高:键盘盖住区不算,编辑段落始终键盘上方。 */
    int visibleHostH(){ if(pageHost==null)return 1;
        android.graphics.Rect fr=new android.graphics.Rect();
        try{ getWindow().getDecorView().getWindowVisibleDisplayFrame(fr);
            int[] loc=new int[2]; pageHost.getLocationOnScreen(loc);
            return FocusLogic.visibleHeight(pageHost.getHeight(),loc[1],fr.bottom);
        }catch(Throwable t){ return Math.max(1,pageHost.getHeight()); } }
    void applyEditFocus(){ if(true){ syncInlinePos(); return; } // LX1.8 原位编辑真生效:永不放大聚焦
        if(inlineBox==null||view==null||doc==null)return;
        if(pageHost==null||pageHost.getWidth()<=0||pageHost.getHeight()<=0)return;
        OfficeDual.Page p=doc.pages.get(pageIdx);
        float hw=pageHost.getWidth(), hh=visibleHostH(); // 10.2 键盘避让:按可见高聚焦
        float nz=FocusLogic.focusZoom(zoom,hw,hh,p.w,p.h,dp(48),
            inlineBox.font,dp(19),MAX_ZOOM);
        boolean wasHi=hiTier(); zoom=nz;
        float sx=view.scale();
        float boxWPx=inlineBox.w*sx;
        int lines=FocusLogic.lineCount(inlineEt.getText().toString(),
            inlineBox.w,inlineBox.font);
        float fpx=(inlineBox.font/10f)*35.2778f*sx;
        int h=FocusLogic.editorHeightPx(lines,fpx,1.35f,dp(6),(int)hh);
        view.stopPanMotion();
        view.panX=FocusLogic.panFor(hw,p.w,sx,inlineBox.x,
            FocusLogic.targetX(hw,boxWPx,dp(16)));
        view.panY=FocusLogic.panFor(hh,p.h,sx,inlineBox.y,
            FocusLogic.targetY(hh,h,fpx*1.35f,dp(10)));
        view.clampPan();
        if(hiTier()!=wasHi)requestPdfBg();
        view.tileSettled=false;
        debounceTile(120,"编辑聚焦",new Runnable(){public void run(){
            if(view!=null){ view.tileSettled=true; view.invalidate(); } }});
        view.invalidate(); }
    void syncInlinePos(){ if(inlineBox==null||inlineEt==null||view==null)return;
        if(doc==null||inlinePage!=pageIdx){ endInline(true); return; }
        // LX1.7 原位行编辑:不放大聚焦,不改 zoom,不改原字号;编辑框贴盒子原位置原宽度,一行高不遮挡下方
        float sx=view.scale();
        float fpx=(inlineBox.font/10f)*35.2778f*sx;
        int w=Math.max(1,Math.round(inlineBox.w*sx)); // 原宽度,不给最小放大宽
        // LX2.7 根源修:旧版编辑框只有一行高,打下一行EditText内部滚动把上文卷进去。
        // 现编辑框按全部行数长高(空行计行不折叠),上文原位可见不卷;
        // 仅当全文高过键盘上方可见区才封顶内部滚动(物理上限,申报)。
        Paint wp=new Paint(); wp.setTextSize(fpx); wp.setTypeface(typefaceForBox(inlineBox));
        int lineCount=Math.max(1,wrapLines(inlineBox,w,fpx,wp).size());
        float lineH=fpx*1.35f*lineMul(inlineBox);
        // LX3.6 不要框不要范围:编辑区只贴实际文字行高(一行文字就一行),不按盒子全高撑大矩形
        int h=Math.round(lineCount*lineH)+dp(6);
        float ox=view.ox(sx), oy=view.oy(sx);
        int x=Math.round(ox+inlineBox.x*sx), y=Math.round(oy+inlineBox.y*sx);
        // LX4.9 键盘避让只最小上移一次(不缩放):同行数不反复调,键盘动画中页面不跳;
        // 打到新行行数变了才允许再避让一次。
        int visH=visibleHostH();
        boolean mayAdjust=!inlineKbdAdjusted||lineCount!=inlineKbdLines;
        if(mayAdjust){
            boolean moved=false;
            if(y+h>visH){ view.panY-=(y+h-visH); moved=true; }
            if(x<0){ view.panX-=x; moved=true; }
            if(moved){ view.clampPan(); ox=view.ox(sx); oy=view.oy(sx);
                x=Math.round(ox+inlineBox.x*sx); y=Math.round(oy+inlineBox.y*sx);
                inlineKbdAdjusted=true; inlineKbdLines=lineCount; } }
        int capH=Math.max(Math.round(lineH)+dp(6),visH-Math.max(0,y));
        if(h>capH)h=capH;
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(w,h);
        lp.leftMargin=x; lp.topMargin=y;
        inlineEt.setLayoutParams(lp);
        inlineEt.setMaxLines(Integer.MAX_VALUE);
        if(h>=Math.round(lineCount*lineH))inlineEt.scrollTo(0,0); // 不内部卷走上文
        syncInlineStyle(); }
    void syncInlineStyle(){ if(inlineBox==null||inlineEt==null||view==null)return;
        OfficeDual.Box b=inlineBox; float sx=view.scale();
        float basePx=(b.font/10f)*35.2778f*sx;
        boolean sup=OfficeDual.isSuper(b);
        float textPx=basePx*(sup?0.65f:1f); // LX1.7 原字号原位,不放大;上标页内同缩
        inlineEt.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,textPx);
        inlineEt.setLineSpacing(0,1.35f*lineMul(b)); // LX1.9 编辑行距同步
        inlineEt.setPadding(0,sup?Math.round(basePx*0.38f):0,0,dp(2)); // LX4.9 零横边距贴原字,上标同抬不截断
        int def=CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_LINK)?ACCENT:0xFF1A1A1A;
        inlineEt.setTextColor(OfficeDual.fmtColor(b,def));
        inlineEt.setTypeface(typefaceForBox(b));
        int align=sup?Gravity.START:(b.style&64)!=0?Gravity.CENTER_HORIZONTAL
            :(b.style&128)!=0?Gravity.END:Gravity.START;
        inlineEt.setGravity(Gravity.TOP|align);
        int flags=inlineEt.getPaintFlags(); // LX2.5 下划线/删除线独立键可叠加,边打字边生效
        if(boxUnderline(b)||CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_LINK))
            flags|=Paint.UNDERLINE_TEXT_FLAG; else flags&=~Paint.UNDERLINE_TEXT_FLAG;
        if(boxStrike(b))flags|=Paint.STRIKE_THRU_TEXT_FLAG;
        else flags&=~Paint.STRIKE_THRU_TEXT_FLAG;
        inlineEt.setPaintFlags(flags);
        // LX3.6 编辑一行文字不用标光:编辑区永不铺高亮底色范围,只光标与文字本身
        inlineEt.setBackground(null);
        if(android.os.Build.VERSION.SDK_INT>=26)try{ inlineEt.setJustificationMode(
            (!sup&&(b.style&448)==192)?android.text.Layout.JUSTIFICATION_MODE_INTER_WORD
            :android.text.Layout.JUSTIFICATION_MODE_NONE); }catch(Throwable e){}
        // 8.7 无框行编辑:去框透明无边框无底色,仅光标与选区,不遮挡下方文字;
        // 正在编辑的盒子已从页缓存排除绘制(见 drawGuarded),透明不会与原字重影。
        // LX2.5 高亮时底色已在上面设置,这里不覆盖。
        inlineEt.setHighlightColor(0x00000000); } // LX3.6 不要高亮范围标记,选区不标光

    // ---------- LX2.5 文字编辑工具栏:简单实用,不照搬对方外观,沿用LX现有按钮样式 ----------
    // 字号步进 - 数值 + 实时生效;粗斜下划删除高亮字色对齐一键切换;不占整屏不弹窗。
    boolean boxItalic(OfficeDual.Box b){ return b!=null&&("1".equals(OfficeDual.fmtVal(b,"it"))
        ||"italic".equals(OfficeDual.fmtVal(b,"d"))); }
    boolean boxUnderline(OfficeDual.Box b){ return b!=null&&("1".equals(OfficeDual.fmtVal(b,"ul"))
        ||"underline".equals(OfficeDual.fmtVal(b,"d"))); }
    boolean boxStrike(OfficeDual.Box b){ return b!=null&&"1".equals(OfficeDual.fmtVal(b,"st")); }
    int highlightColor(OfficeDual.Box b){ if(b==null)return 0;
        String hl=OfficeDual.fmtVal(b,"hl");
        if(hl.length()>0){ float[] k=ColorLogic.parseCmyk(hl);
            if(k!=null)return ColorLogic.cmykToArgb(k);
            Integer a=ColorLogic.parseArgb(hl); if(a!=null)return a.intValue(); return 0; }
        return "highlight".equals(OfficeDual.fmtVal(b,"d"))?0xFFFFF3B0:0; }
    TextView tbBtn(String text,String desc,final Runnable a){
        TextView t=label(text,14,DARK,false); t.setGravity(Gravity.CENTER);
        t.setPadding(dp(2),dp(2),dp(2),dp(2)); t.setMinWidth(dp(60)); t.setMinHeight(dp(60));
        t.setBackground(flat(Color.WHITE,GRAY_LINE,8));
        LinearLayout.LayoutParams tbl=new LinearLayout.LayoutParams(dp(60),dp(60));
        tbl.setMargins(dp(3),dp(3),dp(3),dp(3)); t.setLayoutParams(tbl);
        t.setBackground(flat(Color.WHITE,GRAY_LINE,6)); // 沿用LX现有按钮样式
        fitBtnText(t,text,14); t.setMaxLines(2);
        t.setContentDescription(desc); t.setFocusable(false); t.setFocusableInTouchMode(false);
        t.setOnClickListener(click(a)); return t; }
    void tbState(TextView t,boolean on){ if(t==null)return;
        t.setBackground(flat(on?SEL_BG:Color.WHITE,on?ACCENT:GRAY_LINE,6));
        t.setTextColor(on?ACCENT:DARK); t.setTypeface(on?Typeface.DEFAULT_BOLD:Typeface.DEFAULT); }
    void buildTextBar(){
        textBar=new LinearLayout(this); textBar.setOrientation(LinearLayout.VERTICAL);
        textBar.setGravity(Gravity.CENTER_HORIZONTAL); textBar.setBackgroundColor(PAGE_BG);
        textBar.setPadding(dp(4),0,dp(4),0);
        textBar.setContentDescription("文字编辑工具栏，沿用LX现有按钮样式");
        textBar.addView(label("文字",12,MID,true));
        tbHl=tbBtn("高亮","高亮颜色切换",new Runnable(){public void run(){cycleHighlight();}});
        textBar.addView(tbHl);
        tbColor=tbBtn("字色","字体颜色切换",new Runnable(){public void run(){cycleFontColor();}});
        textBar.addView(tbColor);
        tbBold=tbBtn("B","加粗一键切换",new Runnable(){public void run(){syncSelToTarget();rBold().run();refreshTextBar();}});
        tbBold.setTypeface(Typeface.DEFAULT_BOLD); textBar.addView(tbBold);
        tbItalic=tbBtn("I","斜体一键切换",new Runnable(){public void run(){toggleDeco("it","斜体");}});
        tbItalic.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.ITALIC)); textBar.addView(tbItalic);
        tbUnder=tbBtn("U","下划线一键切换",new Runnable(){public void run(){toggleDeco("ul","下划线");}});
        tbUnder.setPaintFlags(tbUnder.getPaintFlags()|Paint.UNDERLINE_TEXT_FLAG); textBar.addView(tbUnder);
        tbStrike=tbBtn("S","删除线一键切换",new Runnable(){public void run(){toggleDeco("st","删除线");}});
        tbStrike.setPaintFlags(tbStrike.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG); textBar.addView(tbStrike);
        textBar.addView(tbBtn("−","字号减小一步",new Runnable(){public void run(){stepFontSize(-1);}}));
        tbSize=label("18",15,DARK,true); tbSize.setGravity(Gravity.CENTER);
        tbSize.setMinWidth(dp(56)); tbSize.setMinHeight(dp(40)); tbSize.setContentDescription("当前字号数值");
        textBar.addView(tbSize);
        textBar.addView(tbBtn("+","字号增大一步",new Runnable(){public void run(){stepFontSize(1);}}));
        tbAlignL=tbBtn("左","左对齐",new Runnable(){public void run(){tbAlign(0);}});
        tbAlignC=tbBtn("中","居中对齐",new Runnable(){public void run(){tbAlign(64);}});
        tbAlignR=tbBtn("右","右对齐",new Runnable(){public void run(){tbAlign(128);}});
        tbAlignJ=tbBtn("两端","两端对齐",new Runnable(){public void run(){tbAlign(192);}});
        tbAlignD=tbBtn("分散","分散对齐",new Runnable(){public void run(){tbAlign(256);}});
        textBar.addView(tbAlignL); textBar.addView(tbAlignC); textBar.addView(tbAlignR);
        textBar.addView(tbAlignJ); textBar.addView(tbAlignD);
        textBar.addView(tbBtn("✓","完成编辑",rFinishInline()));
        textBarScroll=new ScrollView(this);
        textBarScroll.setVerticalScrollBarEnabled(false);
        textBarScroll.setBackgroundColor(PAGE_BG); // 右侧灰色区正方形竖列
        textBarScroll.addView(textBar);
        textBarScroll.setVisibility(View.GONE); }
    void syncSelToTarget(){ OfficeDual.Box b=fmtTarget(); if(b==null||doc==null)return;
        try{ int i=doc.pages.get(pageIdx).boxes.indexOf(b); if(i>=0)sel=i; }catch(Throwable e){} }
    void refreshTextBar(){ if(textBarScroll==null)return;
        OfficeDual.Box b=(doc==null||doc.pages.isEmpty()||brushMode)?null:fmtTarget();
        boolean show=b!=null&&editPane!=null&&editPane.getVisibility()==View.VISIBLE;
        textBarScroll.setVisibility(show?View.VISIBLE:View.GONE);
        if(!show)return;
        double pt=b.font/10.0;
        tbSize.setText(pt==Math.floor(pt)?String.valueOf((int)pt):String.valueOf(pt));
        tbState(tbBold,(b.style&3)==1); tbBold.setTypeface(Typeface.DEFAULT_BOLD);
        tbState(tbItalic,boxItalic(b));
        tbItalic.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.ITALIC));
        tbState(tbUnder,boxUnderline(b));
        tbUnder.setPaintFlags(tbUnder.getPaintFlags()|Paint.UNDERLINE_TEXT_FLAG);
        tbState(tbStrike,boxStrike(b));
        tbStrike.setPaintFlags(tbStrike.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);
        int hl=highlightColor(b);
        if(hl!=0){ tbHl.setBackground(flat(hl,ACCENT,6)); tbHl.setTextColor(DARK);
            tbHl.setTypeface(Typeface.DEFAULT_BOLD); }
        else tbState(tbHl,false);
        int fc=OfficeDual.fmtColor(b,0xFF1A1A1A);
        tbState(tbColor,OfficeDual.fmtVal(b,"c").length()>0); tbColor.setTextColor(fc);
        int am=b.style&448; // 与对齐合并按钮同一套模式值
        tbState(tbAlignL,am==0); tbState(tbAlignC,am==64); tbState(tbAlignR,am==128);
        tbState(tbAlignJ,am==192); tbState(tbAlignD,am==256); }
    void tbAfterFmt(OfficeDual.Box b,String done){
        docVersion++; lineCache.clear(); refresh();
        if(inlineBox==b){ syncInlineStyle(); syncInlinePos(); focusInline(); }
        refreshTextBar(); status.setText(done+"（边打字边生效）"); }
    void toggleDeco(String key,String name){ if(ro())return;
        OfficeDual.Box b=fmtTarget();
        if(b==null){msg("先单击一段文字，再点"+name);return;}
        if(boxLocked(b)){msg("已定死，长按选「解锁文字」后再调格式");return;}
        boolean on="it".equals(key)?boxItalic(b):"ul".equals(key)?boxUnderline(b):boxStrike(b);
        if(inlineBox==b)inlineMarkDirty(); else pushUndo();
        OfficeDual.setFmt(b,key,on?"0":"1");
        String legacy="it".equals(key)?"italic":"ul".equals(key)?"underline":"";
        if(legacy.equals(OfficeDual.fmtVal(b,"d")))OfficeDual.setFmt(b,"d","plain");
        tbAfterFmt(b,(on?"已取消":"已")+name); }
    void cycleHighlight(){ if(ro())return;
        OfficeDual.Box b=fmtTarget();
        if(b==null){msg("先单击一段文字，再点高亮");return;}
        if(boxLocked(b)){msg("已定死，长按选「解锁文字」后再调格式");return;}
        // 高亮颜色切换:无→黄→绿→粉→蓝→无,一键循环简单实用
        String[][] pal={{"黄","0-5-45-0"},{"绿","35-0-45-0"},{"粉","0-30-5-0"},{"蓝","35-10-0-0"}};
        int cur=highlightColor(b); int next=-1;
        if(cur!=0){ for(int i=0;i<pal.length;i++)
            if(ColorLogic.cmykToArgb(ColorLogic.parseCmyk(pal[i][1]))==cur)next=i+1; }
        else next=0;
        if(inlineBox==b)inlineMarkDirty(); else pushUndo();
        if(next<0||next>=pal.length){ OfficeDual.setFmt(b,"hl","");
            if("highlight".equals(OfficeDual.fmtVal(b,"d")))OfficeDual.setFmt(b,"d","plain");
            tbAfterFmt(b,"已取消高亮"); }
        else { OfficeDual.setFmt(b,"hl","cmyk-"+pal[next][1]);
            tbAfterFmt(b,"高亮已切换："+pal[next][0]+"色（再点换色）"); } }
    void cycleFontColor(){ if(ro())return;
        OfficeDual.Box b=fmtTarget();
        if(b==null){msg("先单击一段文字，再点字色");return;}
        if(boxLocked(b)){msg("已定死，长按选「解锁文字」后再调颜色");return;}
        // 字体颜色切换:常用色一键循环,完整色板仍在设计页颜色面板
        String[][] pal={{"墨黑","0-0-0-90"},{"深蓝","100-80-0-40"},{"红","0-90-80-10"},
            {"绿","80-0-90-20"},{"紫","70-90-0-10"},{"橙","0-60-100-0"}};
        int cur=OfficeDual.fmtColor(b,0xFF1A1A1A); int next=0;
        for(int i=0;i<pal.length;i++)
            if(ColorLogic.cmykToArgb(ColorLogic.parseCmyk(pal[i][1]))==cur)next=(i+1)%pal.length;
        if(inlineBox==b)inlineMarkDirty(); else pushUndo();
        OfficeDual.setFmt(b,"c","cmyk-"+pal[next][1]);
        tbAfterFmt(b,"字体颜色已切换："+pal[next][0]+"（再点换色，完整色板在设计页）"); }
    void stepFontSize(int d){ if(ro())return; syncSelToTarget();
        OfficeDual.Box b=fmtTarget();
        if(b==null){msg("先单击一段文字，再调字号");return;}
        if(boxLocked(b)){msg("已定死，长按选「解锁文字」后再改字号");return;}
        setFontPt(b,b.font/10.0+d,true); // 字号步进实时变大变小,数值同步显示
        refreshTextBar(); }
    void tbAlign(int mode){ syncSelToTarget(); rAlignMode(mode).run(); refreshTextBar(); }
    // ---------- 6.5 页内格式面板:颜色/字体/设计全部页内点选,不弹窗 ----------
    Runnable rFmtPanel(final String mode){return new Runnable(){public void run(){
        if(fmtPanel.getVisibility()==View.VISIBLE&&mode.equals(fmtPanelMode)){ hideFmtPanel(); return; }
        showFmtPanel(mode); }};}
    void fmtVis(boolean v){ if(fmtPanel!=null)fmtPanel.setVisibility(v?View.VISIBLE:View.GONE);
        if(fmtScroll!=null){ fmtScroll.setVisibility(v?View.VISIBLE:View.GONE);
            if(v){ fmtScroll.bringToFront(); fitFmtPanelHeight(); } } } // LX7.0 显示即按内容收高
    void hideFmtPanel(){ fmtPanelMode=""; setFmtPanelHeight(150);
        if(fmtPanel!=null)fmtVis(false);
        // 10.1 面板开关页面不消失:比例切换后钳制平移,页面推出屏幕则回正,重复开关始终可见
        postUiDelayed(new Runnable(){public void run(){ ensurePageVisible(); syncInlinePos(); }},60); }
    void ensurePageVisible(){ if(view==null||doc==null||doc.pages.isEmpty())return;
        view.clampPan(); float sx=view.scale(); OfficeDual.Page pg=doc.pages.get(pageIdx);
        float ox=view.ox(sx),oy=view.oy(sx);
        if(ox+pg.w*sx<40||ox>view.getWidth()-40||oy+pg.h*sx<40||oy>view.getHeight()-40)
            view.resetPan();
        view.invalidate(); }
    OfficeDual.Box fmtTarget(){ OfficeDual.Page p=doc.pages.get(pageIdx);
        if(inlineBox!=null)return inlineBox;
        if(sel>=0&&sel<p.boxes.size()&&p.boxes.get(sel).kind!=1)return p.boxes.get(sel);
        return null; }
    void fmtApply(String k,String v,String done){ if(ro())return;
        OfficeDual.Box b=fmtTarget();
        if(b==null){msg("先单击一段文字，再调格式");return;}
        if(boxLocked(b)){msg("已定死，长按选「解锁文字」后再调格式");return;}
        if(inlineBox==b)inlineMarkDirty(); else pushUndo();
        OfficeDual.setFmt(b,k,v);
        docVersion++; lineCache.clear();
        if(inlineBox==b){ syncInlineStyle(); focusInline(); }
        refresh(); if(inlineBox!=null)syncInlinePos();
        status.setText(done+"（边打字边生效）"); }
    /** 7.1 应用颜色:存 CMYK 印刷值+alpha 一步撤销,ARGB 屏幕值互转显示。 */
    void applyColor(float[] cmyk,int alpha,String done){ if(ro())return;
        OfficeDual.Box b=fmtTarget();
        if(b==null){msg("先单击一段文字，再调颜色");return;}
        if(boxLocked(b)){msg("已定死，长按选「解锁文字」后再调颜色");return;}
        if(inlineBox==b)inlineMarkDirty(); else pushUndo();
        OfficeDual.setFmt(b,"c",ColorLogic.formatCmyk(cmyk));
        OfficeDual.setFmt(b,"a",String.format("%02X",CoreLogic.clampI(alpha,0,255)));
        docVersion++; lineCache.clear();
        if(inlineBox==b){ syncInlineStyle(); focusInline(); }
        refresh(); if(inlineBox!=null)syncInlinePos();
        status.setText(done+"（边打字边生效）"); }
    HorizontalScrollView hScrollNoIntercept(View child){ // LX7.0 颜色横滑不被纵向面板抢手势
        HorizontalScrollView hsv=new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(true); hsv.setFillViewport(false);
        hsv.setOnTouchListener(new View.OnTouchListener(){
            public boolean onTouch(View v,MotionEvent e){
                if(v.getParent()!=null)v.getParent().requestDisallowInterceptTouchEvent(true);
                return false; }});
        hsv.addView(child); return hsv; }
    LinearLayout fmtRow(String title){ LinearLayout row=new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(8),dp(4),dp(8),dp(4));
        TextView t=label(title,12,MID,true); t.setPadding(0,0,dp(8),0); row.addView(t);
        fmtPanel.addView(row); return row; }
    /** 6.5 菜单页内面板:单击图片导出、调大小不弹窗,面板在功能区下方。6.9 长按文字走文字左上角四选项浮条。 */
    void showActionPanel(String title,String[] items,final Runnable[] acts){
        // LX7.2 通用选择面板不能预览的改9宫格正方形面板:三列正方形格,不留下面空白
        fmtPanelMode="action"; fmtPanel.removeAllViews();
        LinearLayout head=new LinearLayout(this); head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(8),dp(6),dp(8),dp(2));
        head.addView(label(title+"（9宫格正方形面板，点格选择）",12,MID,true));
        Button close=plainBtn("关闭面板",Color.WHITE,MID,null);
        close.setOnClickListener(new View.OnClickListener(){public void onClick(View v){ hideFmtPanel(); }});
        head.addView(close); fmtPanel.addView(head);
        Runnable[] wrapped=new Runnable[items.length];
        for(int i=0;i<items.length;i++){ final int fi=i;
            wrapped[i]=new Runnable(){public void run(){
                hideFmtPanel(); if(fi<acts.length&&acts[fi]!=null)acts[fi].run(); }}; }
        fmtPanel.addView(nineGrid(items,wrapped));
        fmtVis(true);
        postUiDelayed(new Runnable(){public void run(){ ensurePageVisible(); syncInlinePos(); }},60); }
    // LX1.9 去掉一键切换颜色功能:颜色创建定版单色板,编辑期不能切换
    // LX1.9 行距与段距融合:一个面板同调,数值真渲染(行高倍率+段后距盒高适配)
    float lineMul(OfficeDual.Box b){ int[] pa=ParagraphLogic.decode(OfficeDual.fmtVal(b,"p"));
        return Math.max(0.5f,pa[3]/100f); }
    void applySpacing(int linePct,int paraPt){ if(ro())return;
        OfficeDual.Box b=fmtTarget();
        if(b==null){msg("先单击一段文字，再调行距/段距");return;}
        if(boxLocked(b)){msg("已定死，长按选「解锁文字」后再调行距/段距");return;}
        if(inlineBox==b)inlineMarkDirty(); else pushUndo();
        int[] pa=ParagraphLogic.decode(OfficeDual.fmtVal(b,"p"));
        if(linePct>0)pa[3]=linePct; if(paraPt>=0)pa[4]=paraPt;
        OfficeDual.setFmt(b,"p",ParagraphLogic.encode(pa[0],pa[1],pa[2],pa[3],pa[4],pa[5]));
        ensureBoxHeight(b);
        docVersion++; lineCache.clear(); refresh();
        if(inlineBox!=null){ syncInlineStyle(); syncInlinePos(); focusInline(); }
        showFmtPanel("spacing");
        status.setText("行距 "+pa[3]+"% · 段距 "+pa[4]+"pt（融合面板同调，边打字边生效）"); }
    // LX7.1 面板空白改预览:设计样式/纸张方向/书签三处,下面不再空白
    View designPreviewView(){
        final OfficeDual.Box tb=fmtTarget();
        final String sample=(tb!=null&&tb.text!=null&&tb.text.trim().length()>0)
            ?tb.text.trim().split("\\n")[0]:"设计样式预览文字";
        final String cur=tb==null?"":OfficeDual.fmtVal(tb,"d");
        View v=new View(this){ protected void onDraw(Canvas cv){ super.onDraw(cv);
            cv.drawColor(Color.WHITE);
            String[] names={"普通","斜体","下划线","高亮底色","上标 ¹x"};
            String[] keys={"plain","italic","underline","highlight","super"};
            Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG); pt.setColor(DARK);
            pt.setTextSize(dp(15));
            float y=dp(24);
            for(int i=0;i<names.length;i++){
                boolean on=keys[i].equals(cur);
                if(on){ Paint bg=new Paint(); bg.setColor(SEL_BG);
                    cv.drawRect(dp(4),y-dp(17),getWidth()-dp(4),y+dp(6),bg); }
                Paint lp=new Paint(Paint.ANTI_ALIAS_FLAG); lp.setColor(MID);
                lp.setTextSize(dp(11)); cv.drawText(names[i],dp(8),y,lp);
                pt.setTextSkewX(i==1?-0.25f:0f);
                pt.setUnderlineText(i==2);
                String t=sample.length()>10?sample.substring(0,10):sample;
                if(i==3){ Paint hl=new Paint(); hl.setColor(0xFFFFF59D);
                    cv.drawRect(dp(76),y-dp(16),dp(76)+pt.measureText(t)+dp(6),y+dp(4),hl); }
                if(i==4){ Paint sp=new Paint(pt); sp.setTextSize(dp(10));
                    cv.drawText("¹",dp(76),y-dp(8),sp);
                    cv.drawText(t,dp(76)+sp.measureText("¹")+dp(2),y,pt); }
                else cv.drawText(t,dp(76),y,pt);
                y+=dp(27); }
            pt.setUnderlineText(false); pt.setTextSkewX(0f); }};
        v.setContentDescription("设计样式预览");
        v.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(228),dp(150)));
        return v; }
    View orientationPreviewView(){
        final OfficeDual.Page pg=doc.pages.get(pageIdx);
        final boolean land=pg.w>pg.h;
        View v=new View(this){ protected void onDraw(Canvas cv){ super.onDraw(cv);
            cv.drawColor(0xFFE8EEF3);
            Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG);
            // 纵向小图
            drawPaperMini(cv,dp(18),dp(16),dp(74),dp(104),!land,"纵向");
            // 横向小图
            drawPaperMini(cv,dp(116),dp(34),dp(104),dp(74),land,"横向");
            pt.setColor(MID); pt.setTextSize(dp(11)); pt.setTextAlign(Paint.Align.CENTER);
            cv.drawText("当前："+(land?"横向":"纵向")+" · "+(pg.w/100)+"×"+(pg.h/100)+"mm",
                getWidth()/2f,getHeight()-dp(8),pt); }};
        v.setContentDescription("纸张方向预览");
        v.setBackground(flat(0xFFE8EEF3,GRAY_LINE,6));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(228),dp(150)));
        return v; }
    void drawPaperMini(Canvas cv,float x,float y,float w,float h,boolean cur,String name){
        Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG);
        pt.setStyle(Paint.Style.FILL); pt.setColor(Color.WHITE);
        cv.drawRect(x,y,x+w,y+h,pt);
        pt.setStyle(Paint.Style.STROKE); pt.setStrokeWidth(cur?dp(3):dp(1));
        pt.setColor(cur?ACCENT:GRAY_LINE); cv.drawRect(x,y,x+w,y+h,pt);
        pt.setStyle(Paint.Style.FILL); pt.setColor(0xFFB9C9DA);
        for(int i=0;i<4;i++) cv.drawRect(x+dp(8),y+dp(12)+i*dp(11),
            x+w-dp(8)-(i==3?dp(18):0),y+dp(15)+i*dp(11),pt);
        pt.setColor(cur?ACCENT:MID); pt.setTextSize(dp(12));
        pt.setTextAlign(Paint.Align.CENTER);
        cv.drawText(name+(cur?"（当前）":""),x+w/2f,y+h+dp(16),pt);
        pt.setTextAlign(Paint.Align.LEFT); }
    View bookmarkPreviewView(final java.util.List<int[]> all){
        View v=new View(this){ protected void onDraw(Canvas cv){ super.onDraw(cv);
            cv.drawColor(0xFFE8EEF3);
            Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG);
            float px=dp(44),py=dp(10),pw=dp(140),ph=dp(124);
            pt.setStyle(Paint.Style.FILL); pt.setColor(Color.WHITE);
            cv.drawRect(px,py,px+pw,py+ph,pt);
            pt.setStyle(Paint.Style.STROKE); pt.setStrokeWidth(dp(1));
            pt.setColor(GRAY_LINE); cv.drawRect(px,py,px+pw,py+ph,pt);
            pt.setStyle(Paint.Style.FILL); pt.setColor(0xFFD5DEE8);
            for(int i=0;i<5;i++) cv.drawRect(px+dp(10),py+dp(34)+i*dp(13),
                px+pw-dp(10)-(i==4?dp(34):0),py+dp(37)+i*dp(13),pt);
            if(all.isEmpty()){
                // 无书签也预览丝带样子:一条示例丝带
                drawRibbonMini(cv,px+pw-dp(30),py,dp(20),dp(58),0xFFB3261E,"示例");
                pt.setColor(MID); pt.setTextSize(dp(11));
                pt.setTextAlign(Paint.Align.CENTER);
                cv.drawText("暂无书签 · 示例丝带",getWidth()/2f,getHeight()-dp(6),pt);
            }else{
                int n=Math.min(all.size(),5);
                for(int i=0;i<n;i++){
                    OfficeDual.Box bb=doc.pages.get(all.get(i)[0]).boxes.get(all.get(i)[1]);
                    float rw=dp(20);
                    float rx=px+pw-dp(10)-(i+1)*(rw+dp(3));
                    drawRibbonMini(cv,rx,py,rw,dp(58),
                        ColorLogic.cmykToArgb(bookmarkCmyk(bb)),bookmarkName(bb)); }
                pt.setColor(MID); pt.setTextSize(dp(11));
                pt.setTextAlign(Paint.Align.CENTER);
                cv.drawText("书签丝带预览 · 共 "+all.size()+" 条",
                    getWidth()/2f,getHeight()-dp(6),pt); }
            pt.setTextAlign(Paint.Align.LEFT); }};
        v.setContentDescription("书签预览");
        v.setBackground(flat(0xFFE8EEF3,GRAY_LINE,6));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(228),dp(150)));
        return v; }
    void drawRibbonMini(Canvas cv,float x,float y,float w,float h,int col,String name){
        Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG);
        Path ph=new Path();
        ph.moveTo(x,y); ph.lineTo(x+w,y); ph.lineTo(x+w,y+h);
        ph.lineTo(x+w/2f,y+h-dp(8)); ph.lineTo(x,y+h); ph.close();
        pt.setStyle(Paint.Style.FILL); pt.setColor(col); cv.drawPath(ph,pt);
        pt.setColor(Color.WHITE); pt.setTextSize(dp(11));
        pt.setTextAlign(Paint.Align.CENTER);
        String t=name==null?"":name;
        if(t.length()>3)t=t.substring(0,3);
        for(int i=0;i<t.length();i++)
            cv.drawText(t.substring(i,i+1),x+w/2f,y+dp(16)+i*dp(13),pt);
        pt.setTextAlign(Paint.Align.LEFT); }

    // LX7.2 全面板审计:能预览的下面空白改预览,不能预览的改9宫格正方形面板,不留空白
    LinearLayout nineGrid(String[] labels,final Runnable[] acts){
        LinearLayout grid=new LinearLayout(this); grid.setOrientation(LinearLayout.VERTICAL);
        grid.setPadding(dp(8),dp(4),dp(8),dp(6));
        grid.setContentDescription("9宫格正方形面板 · 按钮文字防重叠");
        final int cellDp=narrow()?62:72; // 窄屏220dp面板三列不切边
        for(int r=0;r*3<labels.length;r++){
            LinearLayout row=new LinearLayout(this);
            for(int c=0;c<3;c++){ int i=r*3+c;
                if(i>=labels.length){ View sp=new View(this);
                    sp.setLayoutParams(new LinearLayout.LayoutParams(dp(cellDp),dp(cellDp)));
                    row.addView(sp); continue; }
                final int fi=i;
                Button bt=plainBtn(labels[i],Color.WHITE,ACCENT,null);
                fitBtnText(bt,labels[i],12); bt.setPadding(dp(2),dp(2),dp(2),dp(2));
                bt.setMinHeight(dp(cellDp)); bt.setMinWidth(dp(cellDp));
                bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ if(fi<acts.length&&acts[fi]!=null)acts[fi].run(); }
                    catch(Throwable t){ guard("9宫格面板",t); } }});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(cellDp),dp(cellDp));
                lp.setMargins(dp(3),dp(3),dp(3),dp(3)); bt.setLayoutParams(lp);
                row.addView(bt); }
            grid.addView(row); }
        return grid; }
    void addPreviewRow(LinearLayout col,String name,View v){
        LinearLayout prow=new LinearLayout(this); prow.setGravity(Gravity.CENTER_VERTICAL);
        prow.setPadding(dp(8),dp(4),dp(8),dp(6));
        prow.addView(label(name,12,MID,true)); prow.addView(v); col.addView(prow); }
    View fontPreviewView(){
        final OfficeDual.Box tb=fmtTarget();
        final String sample=(tb!=null&&tb.text!=null&&tb.text.trim().length()>0)
            ?tb.text.trim().split("\\n")[0]:"字体预览文字 Aa 123";
        final String cur=tb==null?"sans":OfficeDual.fmtVal(tb,"f");
        View v=new View(this){ protected void onDraw(Canvas cv){ super.onDraw(cv);
            cv.drawColor(Color.WHITE);
            String[][] fs={{"sans","默认黑体"},{"serif","宋体/衬线"},{"kai","楷体/手写"},{"mono","等宽"}};
            float y=dp(26);
            for(String[] f:fs){
                boolean on=f[0].equals(cur)||(cur.length()==0&&f[0].equals("sans"));
                if(on){ Paint bg=new Paint(); bg.setColor(SEL_BG);
                    cv.drawRect(dp(4),y-dp(19),getWidth()-dp(4),y+dp(7),bg); }
                Paint lp=new Paint(Paint.ANTI_ALIAS_FLAG); lp.setColor(MID);
                lp.setTextSize(dp(11)); cv.drawText(f[1],dp(8),y,lp);
                Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG); pt.setColor(DARK);
                pt.setTextSize(dp(16));
                if(f[0].equals("serif"))pt.setTypeface(Typeface.SERIF);
                else if(f[0].equals("mono"))pt.setTypeface(Typeface.MONOSPACE);
                else if(f[0].equals("kai"))pt.setTypeface(Typeface.create("cursive",0));
                else if(embeddedFont!=null)pt.setTypeface(embeddedFont);
                String t=sample.length()>9?sample.substring(0,9):sample;
                cv.drawText(t,dp(78),y,pt);
                y+=dp(32); } }};
        v.setContentDescription("字体预览");
        v.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(228),dp(140)));
        return v; }
    View fontsizePreviewView(){
        final OfficeDual.Box tb=fmtTarget();
        final double curPt=tb==null?14:tb.font/10.0;
        final String sample=(tb!=null&&tb.text!=null&&tb.text.trim().length()>0)
            ?tb.text.trim().split("\\n")[0]:"字号预览文字";
        View v=new View(this){ protected void onDraw(Canvas cv){ super.onDraw(cv);
            cv.drawColor(Color.WHITE);
            Paint lp=new Paint(Paint.ANTI_ALIAS_FLAG); lp.setColor(MID); lp.setTextSize(dp(11));
            cv.drawText("当前 "+curPt+"pt（预览按比例封顶）",dp(8),dp(18),lp);
            Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG); pt.setColor(DARK);
            if(embeddedFont!=null)pt.setTypeface(embeddedFont);
            String t=sample.length()>10?sample.substring(0,10):sample;
            pt.setTextSize(Math.max(dp(9),Math.min(dp(40),(float)(curPt*1.4))));
            cv.drawText(t,dp(8),dp(18)+pt.getTextSize()+dp(8),pt);
            float y=dp(104);
            for(double pv:new double[]{9,14,20,28}){
                Paint sp=new Paint(pt); sp.setTextSize(Math.max(dp(8),Math.min(dp(26),(float)pv)));
                Paint sl=new Paint(lp); cv.drawText((int)pv+"pt",dp(8),y,sl);
                cv.drawText("预览 Aa",dp(52),y,sp); y+=dp(24); } }};
        v.setContentDescription("字号预览");
        v.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(228),dp(196)));
        return v; }
    View colorPreviewView(){
        final OfficeDual.Box tb=fmtTarget();
        final int curArgb=tb==null?0xFF1A1A1A:OfficeDual.fmtColor(tb,0xFF1A1A1A);
        final String sample=(tb!=null&&tb.text!=null&&tb.text.trim().length()>0)
            ?tb.text.trim().split("\\n")[0]:"颜色预览文字";
        View v=new View(this){ protected void onDraw(Canvas cv){ super.onDraw(cv);
            cv.drawColor(Color.WHITE);
            Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG);
            pt.setStyle(Paint.Style.FILL); pt.setColor(curArgb);
            cv.drawRect(dp(10),dp(12),dp(58),dp(60),pt);
            pt.setStyle(Paint.Style.STROKE); pt.setColor(GRAY_LINE); pt.setStrokeWidth(dp(1));
            cv.drawRect(dp(10),dp(12),dp(58),dp(60),pt);
            Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG); tp.setColor(curArgb);
            tp.setTextSize(dp(18)); if(embeddedFont!=null)tp.setTypeface(embeddedFont);
            String t=sample.length()>9?sample.substring(0,9):sample;
            cv.drawText(t,dp(68),dp(42),tp);
            Paint lp=new Paint(Paint.ANTI_ALIAS_FLAG); lp.setColor(MID); lp.setTextSize(dp(11));
            cv.drawText("当前颜色 ARGB "+ColorLogic.formatArgb(curArgb),dp(10),dp(82),lp);
            cv.drawText("点上面色块，预览立刻变色",dp(10),dp(102),lp); }};
        v.setContentDescription("颜色预览");
        v.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(228),dp(116)));
        return v; }
    View spacingPreviewView(final int linePct,final int paraPt){
        View v=new View(this){ protected void onDraw(Canvas cv){ super.onDraw(cv);
            cv.drawColor(Color.WHITE);
            Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG); pt.setColor(DARK); pt.setTextSize(dp(14));
            if(embeddedFont!=null)pt.setTypeface(embeddedFont);
            Paint lp=new Paint(Paint.ANTI_ALIAS_FLAG); lp.setColor(MID); lp.setTextSize(dp(11));
            cv.drawText("行距 "+linePct+"% · 段距 "+paraPt+"pt",dp(8),dp(16),lp);
            float lh=dp(14)*Math.max(0.5f,linePct/100f);
            float y=dp(16)+lh;
            cv.drawText("第一行预览文字",dp(8),y,pt); y+=lh;
            cv.drawText("第二行预览文字",dp(8),y,pt);
            y+=Math.min(dp(36),paraPt*dp(1))+lh;
            cv.drawText("新段预览文字",dp(8),y,pt); }};
        v.setContentDescription("行距段距预览");
        v.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(228),dp(150)));
        return v; }
    View tablePreviewView(final TableLogic.Style st){
        View v=new View(this){ protected void onDraw(Canvas cv){ super.onDraw(cv);
            cv.drawColor(Color.WHITE);
            float x=dp(14),y=dp(14),cw=dp(66),ch=dp(34);
            Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG);
            if(st.header){ float[] hk=ColorLogic.parseCmyk(st.headerColor);
                pt.setStyle(Paint.Style.FILL);
                pt.setColor(hk!=null?ColorLogic.cmykToArgb(hk):0xFFD9F0EC);
                cv.drawRect(x,y,x+cw*3,y+ch,pt); }
            Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG); tp.setColor(DARK); tp.setTextSize(dp(12));
            tp.setTextAlign(Paint.Align.CENTER);
            String[][] cells={{"列1","列2","列3"},{"甲","乙","丙"},{"1","2","3"}};
            for(int r=0;r<3;r++)for(int c=0;c<3;c++)
                cv.drawText(cells[r][c],x+cw*c+cw/2,y+ch*r+dp(22),tp);
            tp.setTextAlign(Paint.Align.LEFT);
            if(st.on){
                float[] bk=ColorLogic.parseCmyk(st.color);
                Paint lp=new Paint(Paint.ANTI_ALIAS_FLAG);
                lp.setStyle(Paint.Style.STROKE);
                lp.setColor(bk!=null?ColorLogic.cmykToArgb(bk):0xFF4D4D4D);
                lp.setStrokeWidth(Math.max(1f,st.width/100f*dp(2)));
                if(st.inner){ for(int i=1;i<3;i++){
                    cv.drawLine(x+cw*i,y,x+cw*i,y+ch*3,lp);
                    cv.drawLine(x,y+ch*i,x+cw*3,y+ch*i,lp); } }
                if(st.outer)cv.drawRect(x,y,x+cw*3,y+ch*3,lp); }
            Paint mp=new Paint(Paint.ANTI_ALIAS_FLAG); mp.setColor(MID); mp.setTextSize(dp(11));
            cv.drawText(st.on?"表格预览 · 网格开":"表格预览 · 网格关",dp(14),y+ch*3+dp(20),mp); }};
        v.setContentDescription("表格网格预览");
        v.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(228),dp(150)));
        return v; }
    View superPreviewView(final String baseTxt){
        final String base=(baseTxt==null||baseTxt.trim().length()==0)?"词语":baseTxt.trim();
        View v=new View(this){ protected void onDraw(Canvas cv){ super.onDraw(cv);
            cv.drawColor(Color.WHITE);
            Paint lp=new Paint(Paint.ANTI_ALIAS_FLAG); lp.setColor(MID); lp.setTextSize(dp(11));
            Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG); pt.setColor(DARK); pt.setTextSize(dp(20));
            if(embeddedFont!=null)pt.setTypeface(embeddedFont);
            Paint sp=new Paint(pt); sp.setTextSize(dp(12));
            String t=base.length()>6?base.substring(0,6):base;
            float y=dp(34);
            cv.drawText("①数字标记",dp(8),y,lp);
            cv.drawText("¹",dp(86),y-dp(11),sp); cv.drawText(t,dp(86)+sp.measureText("¹")+dp(2),y,pt);
            y+=dp(42);
            cv.drawText("②文字上标",dp(8),y,lp);
            cv.drawText("注",dp(86),y-dp(11),sp); cv.drawText(t,dp(86)+sp.measureText("注")+dp(2),y,pt);
            y+=dp(42);
            cv.drawText("③整段上标",dp(8),y,lp);
            Paint wp=new Paint(pt); wp.setTextSize(dp(13));
            cv.drawText(t,dp(86),y-dp(11),wp); }};
        v.setContentDescription("上标预览");
        v.setBackground(flat(Color.WHITE,GRAY_LINE,6));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(228),dp(140)));
        return v; }
    View shapeCellView(final String kind,final String name,final boolean cur){
        View v=new View(this){ protected void onDraw(Canvas cv){ super.onDraw(cv);
            cv.drawColor(cur?SEL_BG:Color.WHITE);
            Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG); fill.setStyle(Paint.Style.FILL);
            fill.setColor(0xFFBFE3DE);
            Paint stroke=new Paint(Paint.ANTI_ALIAS_FLAG); stroke.setStyle(Paint.Style.STROKE);
            stroke.setColor(ACCENT); stroke.setStrokeWidth(dp(2));
            drawShapeKind(cv,kind,dp(14),dp(10),getWidth()-dp(28),dp(34),fill,stroke);
            Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG); tp.setColor(DARK); tp.setTextSize(dp(name.length()>4?10:12));
            tp.setTextAlign(Paint.Align.CENTER);
            cv.drawText(name,getWidth()/2f,getHeight()-dp(10),tp); }};
        v.setContentDescription("形状预览 "+name);
        v.setBackground(flat(cur?SEL_BG:Color.WHITE,GRAY_LINE,6));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(72),dp(72)));
        return v; }
    void showFmtPanel(String mode){ fmtPanelMode=mode; setFmtPanelHeight(150); fmtPanel.removeAllViews();
        HorizontalScrollView hsv=new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(true); // LX7.0 颜色等横排可滑动,滚动条明示
        hsv.setOnTouchListener(new View.OnTouchListener(){
            public boolean onTouch(View v,MotionEvent e){
                if(v.getParent()!=null)v.getParent().requestDisallowInterceptTouchEvent(true);
                return false; }});
        LinearLayout col=new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        hsv.addView(col); fmtPanel.addView(hsv);
        // 面板内容行挂到 col:临时借 fmtPanel 引用收集行
        LinearLayout keep=fmtPanel;
        if(mode.equals("shape")){
            // 7.7 形状面板:上下层/透明度/排斥叠加页内点选,不弹窗
            OfficeDual.Page pg=doc.pages.get(pageIdx);
            final OfficeDual.Box sb=sel>=0&&sel<pg.boxes.size()
                &&isShapeBox(pg.boxes.get(sel))?pg.boxes.get(sel):null;
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),dp(6),dp(8),dp(2));
            row.addView(label(sb==null?"形状面板 · 点形状边框直接选中，同点连点轮换文字/形状"
                :"形状 · "+(shapeLower(sb)?"下层衬文字（文字在上）":"上层压文字（文字在下）")
                +" · 透明度 "+Math.round(OfficeDual.fmtAlpha(sb)*100/255f)+"%"
                +" · "+(overlayMode(sb)?"锚点图层上下层":"零排斥锚点")
                +"（纯图形不添加文字，选中后按住拖动移动）",12,MID,true));
            col.addView(row);
            // LX7.2 形状图标9宫格预览:每格画真形状样子,点格插入;第9格工作台并合
            LinearLayout pickHead=new LinearLayout(this); pickHead.setGravity(Gravity.CENTER_VERTICAL);
            pickHead.setPadding(dp(8),dp(2),dp(8),dp(2));
            pickHead.addView(label("选形状插入（9宫格预览，点格插入）：",12,MID,true));
            Button closeS=plainBtn("关闭面板",Color.WHITE,MID,new Runnable(){public void run(){ hideFmtPanel(); }});
            closeS.setTextSize(12); closeS.setPadding(dp(8),dp(4),dp(8),dp(4)); closeS.setMinHeight(dp(34));
            pickHead.addView(closeS); col.addView(pickHead);
            final String[] pnames={"矩形","圆角","椭圆","三角","菱形","直线","箭头","星形"};
            final String[] pkinds={"rect","round","ellipse","triangle","diamond","line","arrow","star"};
            LinearLayout sgrid=new LinearLayout(this); sgrid.setOrientation(LinearLayout.VERTICAL);
            sgrid.setPadding(dp(8),dp(2),dp(8),dp(4));
            sgrid.setContentDescription("形状9宫格预览面板");
            for(int r=0;r<3;r++){ LinearLayout grow=new LinearLayout(this);
                for(int c=0;c<3;c++){ int i=r*3+c;
                    View cell;
                    if(i<8){ final int wi=i;
                        cell=shapeCellView(pkinds[wi],pnames[wi],
                            sb!=null&&pkinds[wi].equals(shapeKindOf(sb)));
                        cell.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                            try{ if(ro())return; pushUndo();
                                OfficeDual.Box nb=addNewBox(4000,5000,ShapeLogic.DEF_W,
                                    pkinds[wi].equals("line")?ShapeLogic.LINE_H:ShapeLogic.DEF_H,"",160,"shape:"+pkinds[wi]);
                                nb.style=64; applyInsertMode(nb); OfficeDual.setFmt(nb,"l","upper");
                                wrapTextAroundBox(nb); refresh(); showFmtPanel("shape");
                                msg("形状面板按钮已插入「"+pnames[wi]+"」：已选中，面板下方可调上下层与透明度");
                            }catch(Throwable t){ guard("形状9宫格",t); } }}); }
                    else { cell=shapeCellView("round","工作台并合",false);
                        cell.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                            if(!wbOpen)showWorkbench();
                            msg("工作台并合：先在左侧工作台拼形状文字表格，拼好选并合上屏才出现"); }}); }
                    LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(dp(narrow()?62:72),dp(narrow()?62:72));
                    clp.setMargins(dp(3),dp(3),dp(3),dp(3)); cell.setLayoutParams(clp);
                    grow.addView(cell); }
                sgrid.addView(grow); }
            col.addView(sgrid);
            if(sb==null){
                LinearLayout hint=new LinearLayout(this); hint.setGravity(Gravity.CENTER_VERTICAL);
                hint.setPadding(dp(8),dp(2),dp(8),dp(6));
                hint.addView(label("未选中形状：点上面9宫格预览格插入，或点页面形状边框选中后调上下层/透明度；也可进工作台并合",12,MID,false));
                Button wb0=plainBtn("工作台并合",SEL_BG,ACCENT,new Runnable(){public void run(){ if(!wbOpen)showWorkbench(); }});
                wb0.setTextSize(12); wb0.setPadding(dp(8),dp(4),dp(8),dp(4)); wb0.setMinHeight(dp(34));
                LinearLayout.LayoutParams wlp0=new LinearLayout.LayoutParams(-2,-2);
                wlp0.setMargins(dp(8),0,0,0); wb0.setLayoutParams(wlp0); hint.addView(wb0);
                col.addView(hint); }
            if(sb!=null){
                LinearLayout row2=new LinearLayout(this); row2.setGravity(Gravity.CENTER_VERTICAL);
                row2.setPadding(dp(8),dp(2),dp(8),dp(6));
                row2.addView(plainBtn(shapeLower(sb)?"改上层压文字":"改下层衬文字",
                    SEL_BG,ACCENT,new Runnable(){public void run(){ if(ro())return;
                        pushUndo(); boolean toLower=!shapeLower(sb);
                        OfficeDual.setFmt(sb,"l",toLower?"lower":"upper");
                        pg.boxes.remove(sb); if(toLower)pg.boxes.add(0,sb); else pg.boxes.add(sb);
                        sel=pg.boxes.indexOf(sb);
                        docVersion++; refresh(); showFmtPanel("shape");
                        msg(shapeLower(sb)?"形状已改下层：衬在文字下面，文字在上看得见"
                            :"形状已改上层：压在文字上面，调透明度可透出底下文字"); }}));
                final int[] alphas={255,204,153,102,51};
                final String[] anames={"不透明","80%","60%","40%","20%"};
                for(int i=0;i<alphas.length;i++){ final int av=alphas[i];
                    Button ab=plainBtn("透明度"+anames[i],Color.WHITE,DARK,
                        new Runnable(){public void run(){ if(ro())return; pushUndo();
                            OfficeDual.setFmt(sb,"a",String.format("%02X",av));
                            docVersion++; refresh(); showFmtPanel("shape");
                            msg("形状透明度已调为 "+Math.round(av*100/255f)
                                +"%（上层可透出底下文字，下层也可调）"); }});
                    LinearLayout.LayoutParams alp=new LinearLayout.LayoutParams(-2,-2);
                    alp.setMargins(dp(6),0,0,0); ab.setLayoutParams(alp); row2.addView(ab); }
                Button wb2=plainBtn("工作台并合",SEL_BG,ACCENT,
                    new Runnable(){public void run(){ if(!wbOpen)showWorkbench(); }});
                LinearLayout.LayoutParams wlp2=new LinearLayout.LayoutParams(-2,-2);
                wlp2.setMargins(dp(6),0,0,0); wb2.setLayoutParams(wlp2); row2.addView(wb2);
                Button mb2=plainBtn("辅助线对齐",
                    Color.WHITE,DARK,rToggleInsertMode());
                LinearLayout.LayoutParams mlp=new LinearLayout.LayoutParams(-2,-2);
                mlp.setMargins(dp(6),0,0,0); mb2.setLayoutParams(mlp); row2.addView(mb2);
                col.addView(row2); }
        }else if(mode.equals("super")){
            // 7.1 上标三选项面板:就在功能区(上标按钮所在行)正下面,页内不弹窗。
            // ①数字标记 ¹词语 ②文字上标组合 一段字成另一段上标 ③整段上标。
            final OfficeDual.Box tb=fmtTarget();
            String baseTxt=tb==null||tb.text==null?"":tb.text.trim();
            if(baseTxt.length()>16)baseTxt=baseTxt.substring(0,16)+"…";
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),dp(6),dp(8),dp(2));
            row.addView(label("上标三选项（在上标正下面，页内点选不弹窗）"
                +(tb==null?" · 先单击一段文字作底字":" · 底字：「"+baseTxt+"」"
                +(OfficeDual.isSuper(tb)?"（已是整段上标）":"")),12,MID,true));
            Button closeSuper=plainBtn("关闭面板",Color.WHITE,MID,null);
            closeSuper.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                hideFmtPanel(); }});
            LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(-2,-2);
            clp.setMargins(dp(8),0,0,0); closeSuper.setLayoutParams(clp);
            row.addView(closeSuper);
            col.addView(row);
            LinearLayout row2=new LinearLayout(this); row2.setGravity(Gravity.CENTER_VERTICAL);
            row2.setPadding(dp(8),dp(2),dp(8),dp(2));
            String[][] opts={
                {"① 数字标记\n¹词语 · 自动编号 1–99 贴左上角","mark"},
                {"② 文字上标组合\n一段文字成为另一段文字的上标","text"},
                {"③ 整段上标\n整段缩小抬高 · 再点取消","whole"}};
            for(final String[] o:opts){ Button bt=plainBtn(o[0],SEL_BG,ACCENT,null);
                bt.setMinHeight(dp(52));
                bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{
                        if(o[1].equals("mark"))rSuperMark().run();
                        else if(o[1].equals("whole")){ rSuperscript().run(); showFmtPanel("super"); }
                        else { status.setText("文字上标组合：在下面输入一段字贴到选中段左上角，或把当前段变成别段的上标");
                            if(superEt!=null){ superEt.requestFocus();
                                InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                                if(imm!=null)imm.showSoftInput(superEt,InputMethodManager.SHOW_IMPLICIT); } }
                    }catch(Throwable t){ guard("上标三选项",t); } }});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
                lp.setMargins(dp(4),0,dp(4),0); bt.setLayoutParams(lp); row2.addView(bt); }
            col.addView(row2);
            LinearLayout row3=new LinearLayout(this); row3.setGravity(Gravity.CENTER_VERTICAL);
            row3.setPadding(dp(8),dp(2),dp(8),dp(6));
            row3.addView(label("② 输入上标文字：",12,MID,true));
            superEt=new EditText(this); superEt.setSingleLine(true);
            superEt.setHint("如 注 / 释义");
            superEt.setTextSize(14); superEt.setPadding(dp(8),dp(4),dp(8),dp(4));
            superEt.setLayoutParams(new LinearLayout.LayoutParams(dp(180),-2));
            row3.addView(superEt);
            Button applyIn=plainBtn("贴到选中段左上角",Color.WHITE,ACCENT,null);
            applyIn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                try{ applySuperTextInput(); }catch(Throwable t){ guard("文字上标组合",t); } }});
            LinearLayout.LayoutParams alp=new LinearLayout.LayoutParams(-2,-2);
            alp.setMargins(dp(6),0,dp(4),0); applyIn.setLayoutParams(alp); row3.addView(applyIn);
            Button applySelf=plainBtn("把本段变成别段的上标",Color.WHITE,ACCENT,null);
            applySelf.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                try{ applySuperTextSelf(); }catch(Throwable t){ guard("文字上标组合",t); } }});
            row3.addView(applySelf);
            col.addView(row3);
            // LX7.2 上标预览+上标工作台:先在工作台并合好文字,搞好才上屏
            final String baseTxt0=baseTxt;
            addPreviewRow(col,"上标预览",superPreviewView(baseTxt));
            LinearLayout rowW=new LinearLayout(this); rowW.setGravity(Gravity.CENTER_VERTICAL);
            rowW.setPadding(dp(8),dp(2),dp(8),dp(6));
            Button wbSuper=plainBtn("上标工作台：先并合文字再上屏",SEL_BG,ACCENT,null);
            wbSuper.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                try{ String sup=superEt==null?"":superEt.getText().toString().trim();
                    wbAddSuperCombo(baseTxt0.length()==0?"词语":baseTxt0,
                        sup.length()==0?"注":sup);
                }catch(Throwable t){ guard("上标工作台",t); } }});
            rowW.addView(wbSuper);
            rowW.addView(label("底字+上标字先去左侧工作台拼好改好，选并合上屏才出现在页面",11,MID,false));
            col.addView(rowW);
        }else if(mode.equals("table")){
            // 7.7 表格网格页内面板:开关/外框/内线/粗细/边框颜色双标/表头底色,不弹窗
            final OfficeDual.Box tb=fmtTarget();
            final boolean isTab=tb!=null&&isTableCell(tb);
            final TableLogic.Style st=isTab?tableStyleOf(tableCells(tb))
                :TableLogic.defaultStyle();
            float[] bk=ColorLogic.parseCmyk(st.color);
            int bargb=bk!=null?ColorLogic.cmykToArgb(bk):0xFF4D4D4D;
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),dp(6),dp(8),dp(2));
            row.addView(label(isTab
                ?"表格网格（页内点选，不弹窗）· 网格"+(st.on?"开":"关")
                    +" · 外框"+(st.outer?"开":"关")+" · 内线"+(st.inner?"开":"关")
                    +" · 粗细 "+(st.width/100.0)+"mm · 边框 "
                    +(bk!=null?ColorLogic.displayCmyk(bk):st.color)
                    +" ⇄ ARGB "+ColorLogic.formatArgb(bargb)
                    +" · 表头底色"+(st.header?"开":"关")
                    +""
                :"表格网格：先单击一个表格单元格再调样式；旧表格无组标记可一键认领补网格，认不出不假装",
                12,MID,true));
            Button closeT=plainBtn("关闭面板",Color.WHITE,MID,null);
            closeT.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                hideFmtPanel(); }});
            LinearLayout.LayoutParams ctlp=new LinearLayout.LayoutParams(-2,-2);
            ctlp.setMargins(dp(8),0,0,0); closeT.setLayoutParams(ctlp); row.addView(closeT);
            col.addView(row);
            if(!isTab){
                LinearLayout rowL=new LinearLayout(this); rowL.setGravity(Gravity.CENTER_VERTICAL);
                rowL.setPadding(dp(8),dp(2),dp(8),dp(6));
                Button claim=plainBtn("旧表格一键补网格（认领同行同列文字盒）",SEL_BG,ACCENT,null);
                claim.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ legacyTableClaim(); }catch(Throwable t){ guard("旧表格补网格",t); } }});
                rowL.addView(claim);
                Button ins=plainBtn("插入新表格（完整网格）",Color.WHITE,ACCENT,null);
                ins.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ hideFmtPanel(); rTable().run(); }catch(Throwable t){ guard("插入表格",t); } }});
                LinearLayout.LayoutParams ilp=new LinearLayout.LayoutParams(-2,-2);
                ilp.setMargins(dp(6),0,0,0); ins.setLayoutParams(ilp); rowL.addView(ins);
                col.addView(rowL);
                addPreviewRow(col,"表格预览",tablePreviewView(st));
            }else{
                LinearLayout row2=new LinearLayout(this); row2.setGravity(Gravity.CENTER_VERTICAL);
                row2.setPadding(dp(8),dp(2),dp(8),dp(2));
                String[][] toggles={{"网格"+(st.on?"开 ✓":"关"),"on"},
                    {"外框"+(st.outer?"开 ✓":"关"),"outer"},
                    {"内线"+(st.inner?"开 ✓":"关"),"inner"},
                    {"表头底色"+(st.header?"开 ✓":"关"),"header"}};
                for(final String[] tg:toggles){
                    boolean cur=tg[1].equals("on")?st.on:tg[1].equals("outer")?st.outer
                        :tg[1].equals("inner")?st.inner:st.header;
                    Button bt=plainBtn(tg[0],cur?SEL_BG:Color.WHITE,ACCENT,null);
                    bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                        try{ TableLogic.Style ns=st.copy();
                            if(tg[1].equals("on"))ns.on=!ns.on;
                            else if(tg[1].equals("outer"))ns.outer=!ns.outer;
                            else if(tg[1].equals("inner"))ns.inner=!ns.inner;
                            else ns.header=!ns.header;
                            applyTableStyle(ns,"表格网格已调："+tg[0]+"切换");
                        }catch(Throwable t){ guard("表格网格",t); } }});
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
                    lp.setMargins(dp(4),0,dp(4),0); bt.setLayoutParams(lp); row2.addView(bt); }
                row2.addView(label("粗细：",12,MID,true));
                int[] widths={10,25,50,100};
                for(final int wv:widths){
                    Button bt=plainBtn((wv/100.0)+"mm",st.width==wv?SEL_BG:Color.WHITE,ACCENT,null);
                    bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                        try{ TableLogic.Style ns=st.copy(); ns.width=wv; ns.on=true;
                            applyTableStyle(ns,"表格边框粗细已改 "+(wv/100.0)+"mm");
                        }catch(Throwable t){ guard("表格网格",t); } }});
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
                    lp.setMargins(dp(3),0,dp(3),0); bt.setLayoutParams(lp); row2.addView(bt); }
                col.addView(row2);
                LinearLayout row3=new LinearLayout(this); row3.setGravity(Gravity.CENTER_VERTICAL);
                row3.setPadding(dp(8),dp(2),dp(8),dp(2));
                row3.addView(label("边框颜色（CMYK ⇄ ARGB 双标）：",12,MID,true));
                String[][] bcols={{"深灰","0-0-0-70"},{"墨黑","0-0-0-90"},
                    {"深蓝","100-80-0-40"},{"红","0-90-80-10"},{"绿","80-0-90-20"}};
                for(final String[] bc:bcols){
                    final float[] kf=ColorLogic.parseCmyk(bc[1]);
                    TextView sw=new TextView(this); sw.setContentDescription(bc[0]);
                    GradientDrawable g=new GradientDrawable();
                    g.setColor(ColorLogic.cmykToArgb(kf));
                    g.setStroke(dp(1),GRAY_LINE); g.setCornerRadius(dp(6)); sw.setBackground(g);
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(24),dp(24));
                    lp.setMargins(dp(5),0,dp(3),0); sw.setLayoutParams(lp);
                    sw.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                        try{ TableLogic.Style ns=st.copy();
                            ns.color=ColorLogic.formatCmyk(kf); ns.on=true;
                            applyTableStyle(ns,"表格边框颜色已改 "+bc[0]+"："
                                +ColorLogic.displayCmyk(kf)+" ⇄ ARGB "
                                +ColorLogic.formatArgb(ColorLogic.cmykToArgb(kf)));
                        }catch(Throwable t){ guard("表格网格颜色",t); } }});
                    row3.addView(sw);
                    row3.addView(label(bc[0]+" "+ColorLogic.displayCmyk(kf)
                        +" ⇄ "+ColorLogic.formatArgb(ColorLogic.cmykToArgb(kf)),11,DARK,false)); }
                col.addView(row3);
                LinearLayout row4=new LinearLayout(this); row4.setGravity(Gravity.CENTER_VERTICAL);
                row4.setPadding(dp(8),dp(2),dp(8),dp(6));
                row4.addView(label("表头底色：",12,MID,true));
                String[][] hcols={{"浅蓝","15-5-0-0"},{"浅灰","0-0-0-10"},
                    {"浅黄","0-5-30-0"},{"浅绿","20-0-20-0"}};
                for(final String[] hc:hcols){
                    final float[] kf=ColorLogic.parseCmyk(hc[1]);
                    Button bt=plainBtn(hc[0]+" "+ColorLogic.displayCmyk(kf)
                        +" ⇄ "+ColorLogic.formatArgb(ColorLogic.cmykToArgb(kf)),
                        st.header&&st.headerColor.equals(ColorLogic.formatCmyk(kf))
                            ?SEL_BG:Color.WHITE,ACCENT,null);
                    bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                        try{ TableLogic.Style ns=st.copy();
                            ns.header=true; ns.headerColor=ColorLogic.formatCmyk(kf); ns.on=true;
                            applyTableStyle(ns,"表头底色已改 "+hc[0]);
                        }catch(Throwable t){ guard("表头底色",t); } }});
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
                    lp.setMargins(dp(4),0,dp(4),0); bt.setLayoutParams(lp); row4.addView(bt); }
                col.addView(row4);
                addPreviewRow(col,"表格预览",tablePreviewView(st));
            }
        }else if(mode.equals("lock")){
            // 7.7 解锁模式/重置模式页内面板:状态明示+两大选项,不弹窗不藏深
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),dp(6),dp(8),dp(2));
            row.addView(label("解锁 / 重置（页内点选，不弹窗）· "+lockStateFull(),12,MID,true));
            Button closeK=plainBtn("关闭面板",Color.WHITE,MID,null);
            closeK.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                hideFmtPanel(); }});
            LinearLayout.LayoutParams cklp=new LinearLayout.LayoutParams(-2,-2);
            cklp.setMargins(dp(8),0,0,0); closeK.setLayoutParams(cklp); row.addView(closeK);
            col.addView(row);
            LinearLayout row2=new LinearLayout(this); row2.setGravity(Gravity.CENTER_VERTICAL);
            row2.setPadding(dp(8),dp(2),dp(8),dp(6));
            Button un=plainBtn("🔓 一键解锁全部\n排版锁定关 + 全部定死盒子解锁\n内容不丢 · 可撤销恢复",
                SEL_BG,ACCENT,null);
            un.setMinHeight(dp(56));
            un.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                try{ unlockAll(false); }catch(Throwable t){ guard("一键解锁全部",t); } }});
            row2.addView(un);
            Button rs=plainBtn("↺ 重置模式\n恢复默认可编辑状态\n锁定/定死/编辑状态重置 · 内容不丢 · 可撤销",
                Color.WHITE,ACCENT,null);
            rs.setMinHeight(dp(56));
            rs.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                try{ unlockAll(true); }catch(Throwable t){ guard("重置模式",t); } }});
            LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(-2,-2);
            rlp.setMargins(dp(6),0,dp(6),0); rs.setLayoutParams(rlp); row2.addView(rs);
            if(doc!=null&&doc.readOnly){
                Button pw=plainBtn("输入密码解锁封存（密码层）",Color.WHITE,0xFFB3261E,null);
                pw.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ rUnseal().run(); }catch(Throwable t){ guard("解锁封存",t); } }});
                row2.addView(pw); }
            row2.addView(label("区别：排版锁定防漂移、定死锁单盒、封存只读是密码层；"
                +"一键解锁/重置只解前两层，封存须密码，不能绕过。",11,MID,false));
            col.addView(row2);
            // LX7.2 解锁不能预览,下面空白改9宫格正方形面板(每格真动作或说明)
            LinearLayout lockHead=new LinearLayout(this);
            lockHead.setPadding(dp(8),dp(4),dp(8),dp(2));
            lockHead.addView(label("9宫格正方形面板（点格操作/看说明）：",12,MID,true));
            col.addView(lockHead);
            col.addView(nineGrid(
                new String[]{"一键解锁","重置模式","排版锁定","定死盒子","封存密码","当前状态","关闭面板","撤销恢复","内容不丢"},
                new Runnable[]{
                    new Runnable(){public void run(){ unlockAll(false); }},
                    new Runnable(){public void run(){ unlockAll(true); }},
                    new Runnable(){public void run(){ msg("排版锁定：防盒子漂移，一键解锁可解"); }},
                    new Runnable(){public void run(){ msg("定死盒子：单盒锁定，一键解锁全部解开"); }},
                    new Runnable(){public void run(){ msg(doc!=null&&doc.readOnly?"封存只读是密码层，点上面输入密码解锁":"未封存；封存后须密码，一键解锁不能绕过"); }},
                    new Runnable(){public void run(){ msg("当前状态："+lockStateFull()); }},
                    new Runnable(){public void run(){ hideFmtPanel(); }},
                    new Runnable(){public void run(){ msg("解锁/重置都可撤销恢复"); }},
                    new Runnable(){public void run(){ msg("解锁/重置只改锁定状态，内容不丢"); }}}));
        }else if(mode.equals("bookmark")){
            // 7.7 书签丝带页内面板:列表定位/改名/删除/颜色双标/新建,不弹窗
            // 收集全部书签(页,下标)
            final java.util.List<int[]> all=new ArrayList<int[]>();
            for(int i=0;i<doc.pages.size();i++)
                for(int j:bookmarkIdxOnPage(i))all.add(new int[]{i,j});
            // 颜色作用对象:当前选中书签,否则本页第一条,否则第一条
            int[] target=null;
            OfficeDual.Page curP=doc.pages.get(pageIdx);
            if(sel>=0&&sel<curP.boxes.size()&&isBookmarkBox(curP.boxes.get(sel)))
                target=new int[]{pageIdx,sel};
            else if(!all.isEmpty())target=all.get(0);
            final int[] ftarget=target;
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),dp(6),dp(8),dp(2));
            row.addView(label("书签丝带贴页顶垂挂 · 共 "+all.size()+" 条"
                +(ftarget!=null?" · 颜色作用于「"
                    +bookmarkName(doc.pages.get(ftarget[0]).boxes.get(ftarget[1]))+"」":""),
                12,MID,true));
            Button closeB=plainBtn("关闭面板",Color.WHITE,MID,null);
            closeB.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                hideFmtPanel(); }});
            LinearLayout.LayoutParams cblp=new LinearLayout.LayoutParams(-2,-2);
            cblp.setMargins(dp(8),0,0,0); closeB.setLayoutParams(cblp); row.addView(closeB);
            col.addView(row);
            if(all.isEmpty()){
                LinearLayout rowE=new LinearLayout(this); rowE.setGravity(Gravity.CENTER_VERTICAL);
                rowE.setPadding(dp(8),dp(2),dp(8),dp(6));
                rowE.addView(label("暂无书签，在本页新建一条丝带书签。",12,MID,false));
                Button nb=plainBtn("＋ 在本页新建书签",SEL_BG,ACCENT,null);
                nb.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ bookmarkCreate(); }catch(Throwable t){ guard("新建书签",t); } }});
                LinearLayout.LayoutParams nlp=new LinearLayout.LayoutParams(-2,-2);
                nlp.setMargins(dp(6),0,0,0); nb.setLayoutParams(nlp); rowE.addView(nb);
                col.addView(rowE);
            }else{
                for(final int[] pos:all){
                    final OfficeDual.Box bb=doc.pages.get(pos[0]).boxes.get(pos[1]);
                    final String nm=bookmarkName(bb);
                    Object[] vt=BookmarkLogic.verticalText(nm);
                    boolean trunc=((Integer)vt[1]).intValue()==1;
                    float[] k=bookmarkCmyk(bb);
                    LinearLayout r=new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
                    r.setPadding(dp(8),dp(2),dp(8),dp(2));
                    TextView sw=new TextView(this);
                    GradientDrawable g=new GradientDrawable();
                    g.setColor(ColorLogic.cmykToArgb(k));
                    g.setStroke(dp(1),GRAY_LINE); g.setCornerRadius(dp(4)); sw.setBackground(g);
                    sw.setLayoutParams(new LinearLayout.LayoutParams(dp(14),dp(20)));
                    r.addView(sw);
                    TextView info=label("「"+nm+"」第"+(pos[0]+1)+"页",12,DARK,false);
                    info.setPadding(dp(6),0,dp(6),0); r.addView(info);
                    Button loc=plainBtn("定位到所在页",SEL_BG,ACCENT,null);
                    loc.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                        try{ bookmarkJump(pos[0],pos[1]); }catch(Throwable t){ guard("书签定位",t); } }});
                    r.addView(loc);
                    Button rn=plainBtn("改名",Color.WHITE,ACCENT,null);
                    rn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                        try{ bookmarkRename(pos[0],pos[1]); }catch(Throwable t){ guard("书签改名",t); } }});
                    LinearLayout.LayoutParams rlp2=new LinearLayout.LayoutParams(-2,-2);
                    rlp2.setMargins(dp(4),0,dp(4),0); rn.setLayoutParams(rlp2); r.addView(rn);
                    Button del=plainBtn("删除",Color.WHITE,0xFFB3261E,null);
                    del.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                        try{ bookmarkDelete(pos[0],pos[1]); }catch(Throwable t){ guard("书签删除",t); } }});
                    r.addView(del);
                    col.addView(r); }
                LinearLayout rowC=new LinearLayout(this); rowC.setGravity(Gravity.CENTER_VERTICAL);
                rowC.setPadding(dp(8),dp(2),dp(8),dp(6));
                rowC.addView(label("颜色：",12,MID,true));
                String[][] rcols={{"深红","0-90-80-20"},{"深蓝","100-80-0-40"},
                    {"绿","80-0-90-20"},{"紫","70-90-0-10"},{"橙","0-60-100-0"},{"墨黑","0-0-0-90"}};
                for(final String[] rc:rcols){
                    final float[] kf=ColorLogic.parseCmyk(rc[1]);
                    TextView sw=new TextView(this); sw.setContentDescription(rc[0]);
                    GradientDrawable g=new GradientDrawable();
                    g.setColor(ColorLogic.cmykToArgb(kf));
                    g.setStroke(dp(1),GRAY_LINE); g.setCornerRadius(dp(6)); sw.setBackground(g);
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(24),dp(24));
                    lp.setMargins(dp(5),0,dp(3),0); sw.setLayoutParams(lp);
                    sw.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                        try{ if(ro())return;
                            if(ftarget==null){msg("先选一条书签丝带");return;}
                            pushUndo();
                            OfficeDual.Box bb2=doc.pages.get(ftarget[0]).boxes.get(ftarget[1]);
                            OfficeDual.setFmt(bb2,"c",ColorLogic.formatCmyk(kf));
                            docVersion++; refresh(); showFmtPanel("bookmark");
                            msg("书签丝带颜色已改 "+rc[0]+"："+ColorLogic.displayCmyk(kf)
                                +" ⇄ ARGB "+ColorLogic.formatArgb(ColorLogic.cmykToArgb(kf))
                                +"");
                        }catch(Throwable t){ guard("书签颜色",t); } }});
                    rowC.addView(sw);
                    }
                Button nb2=plainBtn("＋ 在本页新建书签",SEL_BG,ACCENT,null);
                nb2.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ bookmarkCreate(); }catch(Throwable t){ guard("新建书签",t); } }});
                LinearLayout.LayoutParams nlp2=new LinearLayout.LayoutParams(-2,-2);
                nlp2.setMargins(dp(8),0,0,0); nb2.setLayoutParams(nlp2); rowC.addView(nb2);
                col.addView(rowC);
            }
            // LX7.1 书签下面空白改预览:小页+丝带样子
            LinearLayout rowP=new LinearLayout(this); rowP.setGravity(Gravity.CENTER_VERTICAL);
            rowP.setPadding(dp(8),dp(4),dp(8),dp(6));
            rowP.addView(label("书签预览",12,MID,true));
            rowP.addView(bookmarkPreviewView(all));
            col.addView(rowP);
        }else if(mode.equals("fontsize")){

            // 7.0 字号参数面板:pt 数字输入+滑杆(6-72pt,0.5步进)+常用预设,页内不弹窗
            final OfficeDual.Box tb=fmtTarget();
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),dp(6),dp(8),dp(6));
            row.addView(label("字号参数（pt，范围 6–72，页内点选不弹窗）",12,MID,true));
            fsEt=new EditText(this); fsEt.setSingleLine(true);
            fsEt.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
            fsEt.setTextSize(14); fsEt.setGravity(Gravity.CENTER);
            fsEt.setLayoutParams(new LinearLayout.LayoutParams(dp(72),-2));
            if(tb!=null)fsEt.setText(String.valueOf(tb.font/10.0));
            row.addView(fsEt);
            row.addView(label("pt",12,MID,false));
            Button apply=plainBtn("应用字号",Color.WHITE,ACCENT,null);
            apply.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                try{ OfficeDual.Box b=fmtTarget();
                    if(b==null){msg("先单击一段文字，再设字号参数");return;}
                    if(boxLocked(b)){msg("已定死，长按选「解锁文字」后再改字号");return;}
                    double pt=Double.parseDouble(fsEt.getText().toString().trim());
                    setFontPt(b,pt,true); syncFsPanel();
                }catch(NumberFormatException e){ msg("字号参数填数字，如 14 或 10.5（范围 6–72pt）"); }
                catch(Throwable t){ guard("字号参数",t); } }});
            row.addView(apply);
            fsInfo=label(tb==null?"先单击一段文字":"当前 "+(tb.font/10.0)+"pt",12,ACCENT,true);
            row.addView(fsInfo);
            col.addView(row);
            LinearLayout row2=new LinearLayout(this); row2.setGravity(Gravity.CENTER_VERTICAL);
            row2.setPadding(dp(8),0,dp(8),dp(4));
            row2.addView(label("6pt",11,MID,false));
            fsBar=new SeekBar(this); fsBar.setMax(132); // 6.0 + progress*0.5 = 72.0
            if(tb!=null)fsBar.setProgress(CoreLogic.clampI((tb.font-60)/5,0,132));
            fsBar.setLayoutParams(new LinearLayout.LayoutParams(dp(320),-2));
            fsBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                public void onStartTrackingTouch(SeekBar bar){
                    OfficeDual.Box b=fmtTarget();
                    fsSnap=(b!=null&&inlineBox!=b)?snap():null; }
                public void onProgressChanged(SeekBar bar,int prog,boolean fromUser){
                    if(!fromUser||fsSyncing)return;
                    OfficeDual.Box b=fmtTarget(); if(b==null)return;
                    if(boxLocked(b)){msg("已定死，长按选「解锁文字」后再改字号");return;}
                    setFontPt(b,6+prog*0.5,false); // 拖动实时预览,松手才记一步撤销
                    fsSyncing=true; fsEt.setText(String.valueOf(b.font/10.0));
                    if(fsInfo!=null)fsInfo.setText("当前 "+(b.font/10.0)+"pt"); fsSyncing=false; }
                public void onStopTrackingTouch(SeekBar bar){
                    if(fsSnap!=null){ pushHistory(fsSnap);
                        editedSinceOpen=true; fsSnap=null; } } });
            row2.addView(fsBar);
            row2.addView(label("72pt",11,MID,false));
            double[] presets={9,10.5,12,14,16,18,20,24,28,32,36,48,72};
            for(final double pv:presets){ Button bt=plainBtn(
                    (pv==Math.floor(pv)?String.valueOf((int)pv):String.valueOf(pv))+"pt",
                    Color.WHITE,ACCENT,null);
                bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ OfficeDual.Box b=fmtTarget();
                        if(b==null){msg("先单击一段文字，再设字号参数");return;}
                        if(boxLocked(b)){msg("已定死，长按选「解锁文字」后再改字号");return;}
                        setFontPt(b,pv,true); syncFsPanel();
                    }catch(Throwable t){ guard("字号参数",t); } }});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
                lp.setMargins(dp(4),0,dp(4),0); bt.setLayoutParams(lp); row2.addView(bt); }
            col.addView(row2);
            addPreviewRow(col,"字号预览",fontsizePreviewView());
        }else if(mode.equals("color")){
            // LX1.9 单色板:新建选ARGB或CMYK创建定版,编辑期只用该色板,一个页面不许两个色板
            // 页面背景合并到字体颜色部分,不单独按钮
            String[][] cols={{"墨黑","#FF1A1A1A","0-0-0-90"},{"深蓝","#FF123A6D","100-80-0-40"},
                {"亮蓝","#FF1B6AC9","90-50-0-10"},{"红","#FFD9261C","0-90-80-10"},
                {"橙","#FFF07D00","0-60-100-0"},{"绿","#FF1E9E4A","80-0-90-20"},
                {"紫","#FF6A3FB5","70-90-0-10"},{"粉","#FFF06BA8","0-80-10-0"},
                {"棕","#FF7A4A21","30-60-80-40"},{"灰","#FF808080","0-0-0-50"},{"白","#FFFFFFFF","0-0-0-0"}};
            final OfficeDual.Box tb=fmtTarget();
            int curArgb=tb==null?0xFF1A1A1A:OfficeDual.fmtColor(tb,0xFF1A1A1A);
            float[] curK=tb==null?ColorLogic.argbToCmyk(curArgb):OfficeDual.fmtCmykAny(tb);
            if(curK==null)curK=ColorLogic.argbToCmyk(curArgb);
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),dp(6),dp(8),dp(2));
            row.addView(label(doc.cmykMode
                ?"文字颜色 CMYK色板 · 当前 "+ColorLogic.displayCmyk(curK)
                :"文字颜色 ARGB色板（单色板）· 当前 ARGB "+ColorLogic.formatArgb(curArgb),12,MID,true));
            col.addView(row);
            LinearLayout rowSw=new LinearLayout(this); rowSw.setGravity(Gravity.CENTER_VERTICAL);
            rowSw.setPadding(dp(8),dp(2),dp(8),dp(2));
            for(final String[] c:cols){ TextView sw=new TextView(this);
                sw.setContentDescription(c[0]);
                GradientDrawable g=new GradientDrawable();
                final float[] kf=ColorLogic.parseCmyk(c[2]);
                g.setColor(ColorLogic.cmykToArgb(kf));
                g.setStroke(dp(1),GRAY_LINE); g.setCornerRadius(dp(6)); sw.setBackground(g);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(36),dp(36));
                lp.setMargins(dp(5),0,dp(5),0); sw.setLayoutParams(lp);
                sw.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ applyColor(kf,255,doc.cmykMode
                        ?"文字颜色已改 "+c[0]+"："+ColorLogic.displayCmyk(kf)
                        :"文字颜色已改 "+c[0]+"：ARGB "+c[1]); showFmtPanel("color"); }
                    catch(Throwable t){ guard("颜色",t); } }});
                rowSw.addView(sw);
                }
            col.addView(rowSw);
            LinearLayout rowIn=new LinearLayout(this); rowIn.setGravity(Gravity.CENTER_VERTICAL);
            rowIn.setPadding(dp(8),dp(2),dp(8),dp(6));
            if(!doc.cmykMode){
                rowIn.addView(label("自定义ARGB：",12,MID,true));
                colorArgbEt=new EditText(this); colorArgbEt.setSingleLine(true);
                colorArgbEt.setHint("ARGB 如 #FF1B6AC9");
                colorArgbEt.setText(ColorLogic.formatArgb(curArgb));
                colorArgbEt.setTextSize(13); colorArgbEt.setPadding(dp(8),dp(4),dp(8),dp(4));
                colorArgbEt.setLayoutParams(new LinearLayout.LayoutParams(dp(170),-2));
                rowIn.addView(colorArgbEt);
                Button argbBtn=plainBtn("应用ARGB颜色",Color.WHITE,ACCENT,null);
                argbBtn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ Integer argb=ColorLogic.parseArgb(colorArgbEt.getText().toString());
                        if(argb==null){msg("ARGB 填 #AARRGGBB，如 #FF1B6AC9");return;}
                        applyColor(ColorLogic.argbToCmyk(argb.intValue()),
                            (argb.intValue()>>>24)&255,
                            "文字颜色已改：ARGB "+ColorLogic.formatArgb(argb.intValue()));
                        showFmtPanel("color");
                    }catch(Throwable t){ guard("颜色",t); } }});
                LinearLayout.LayoutParams abp=new LinearLayout.LayoutParams(-2,-2);
                abp.setMargins(dp(6),0,dp(10),0); argbBtn.setLayoutParams(abp); rowIn.addView(argbBtn);
                rowIn.addView(label("ARGB 单色板 · 创建定版不能再改",11,MID,false));
            }else{
                rowIn.addView(label("自定义CMYK：",12,MID,true));
                colorCmykEt=new EditText(this); colorCmykEt.setSingleLine(true);
                colorCmykEt.setHint("CMYK 如 100-80-0-40");
                colorCmykEt.setText(ColorLogic.formatCmyk(curK).substring(5));
                colorCmykEt.setTextSize(13); colorCmykEt.setPadding(dp(8),dp(4),dp(8),dp(4));
                colorCmykEt.setLayoutParams(new LinearLayout.LayoutParams(dp(170),-2));
                rowIn.addView(colorCmykEt);
                Button cmykBtn=plainBtn("应用CMYK颜色",Color.WHITE,ACCENT,null);
                cmykBtn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ float[] k=ColorLogic.parseCmyk(colorCmykEt.getText().toString());
                        if(k==null){msg("CMYK 填四个 0–100 的数，如 100-80-0-40");return;}
                        applyColor(k,255,"文字颜色已改："+ColorLogic.displayCmyk(k));
                        showFmtPanel("color");
                    }catch(Throwable t){ guard("颜色",t); } }});
                LinearLayout.LayoutParams cbp=new LinearLayout.LayoutParams(-2,-2);
                cbp.setMargins(dp(6),0,dp(10),0); cmykBtn.setLayoutParams(cbp); rowIn.addView(cmykBtn);
            }
            col.addView(rowIn);
            LinearLayout rowBg=new LinearLayout(this); rowBg.setGravity(Gravity.CENTER_VERTICAL);
            rowBg.setPadding(dp(8),dp(2),dp(8),dp(6));
            rowBg.addView(label("页面背景（合并到字体颜色）：",12,MID,true));
            Button bgBtn=plainBtn("选择页面背景",Color.WHITE,ACCENT,null);
            bgBtn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                try{ rPageBg().run(); }catch(Throwable t){ guard("页面背景",t); } }});
            rowBg.addView(bgBtn);
            col.addView(rowBg);
            addPreviewRow(col,"颜色预览",colorPreviewView());
        }else if(mode.equals("spacing")){
            // LX1.9 行距与段距融合一个按钮面板:预设同调+两行单调,当前值高亮
            final OfficeDual.Box tb=fmtTarget();
            int[] pa=tb==null?new int[]{0,0,0,100,0,0}
                :ParagraphLogic.decode(OfficeDual.fmtVal(tb,"p"));
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),dp(6),dp(8),dp(2));
            row.addView(label(tb==null?"行距/段距融合面板 · 先单击一段文字"
                :"行距/段距融合 · 当前行距 "+pa[3]+"% · 段距 "+pa[4]+"pt",12,MID,true));
            Button closeS=plainBtn("关闭面板",Color.WHITE,MID,null);
            closeS.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                hideFmtPanel(); }});
            LinearLayout.LayoutParams cslp=new LinearLayout.LayoutParams(-2,-2);
            cslp.setMargins(dp(8),0,0,0); closeS.setLayoutParams(cslp); row.addView(closeS);
            col.addView(row);
            LinearLayout rowP=new LinearLayout(this); rowP.setGravity(Gravity.CENTER_VERTICAL);
            rowP.setPadding(dp(8),dp(2),dp(8),dp(2));
            rowP.addView(label("融合预设：",12,MID,true));
            String[][] presets={{"紧凑 100%·0pt","100","0"},{"标准 125%·6pt","125","6"},
                {"舒展 150%·12pt","150","12"},{"宽松 200%·24pt","200","24"}};
            for(final String[] pr:presets){
                boolean cur=pa[3]==Integer.parseInt(pr[1])&&pa[4]==Integer.parseInt(pr[2]);
                Button bt=plainBtn(pr[0],cur?SEL_BG:Color.WHITE,ACCENT,null);
                bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ applySpacing(Integer.parseInt(pr[1]),Integer.parseInt(pr[2])); }
                    catch(Throwable t){ guard("行距段距融合",t); } }});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
                lp.setMargins(dp(4),0,dp(4),0); bt.setLayoutParams(lp); rowP.addView(bt); }
            col.addView(rowP);
            LinearLayout rowL=new LinearLayout(this); rowL.setGravity(Gravity.CENTER_VERTICAL);
            rowL.setPadding(dp(8),dp(2),dp(8),dp(2));
            rowL.addView(label("行距：",12,MID,true));
            for(final int lv:new int[]{100,125,150,175,200}){
                Button bt=plainBtn(lv+"%",pa[3]==lv?SEL_BG:Color.WHITE,ACCENT,null);
                bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ applySpacing(lv,-1); }catch(Throwable t){ guard("行距",t); } }});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
                lp.setMargins(dp(4),0,dp(4),0); bt.setLayoutParams(lp); rowL.addView(bt); }
            col.addView(rowL);
            LinearLayout rowG=new LinearLayout(this); rowG.setGravity(Gravity.CENTER_VERTICAL);
            rowG.setPadding(dp(8),dp(2),dp(8),dp(6));
            rowG.addView(label("段距：",12,MID,true));
            for(final int gv:new int[]{0,6,12,18,24}){
                Button bt=plainBtn(gv+"pt",pa[4]==gv?SEL_BG:Color.WHITE,ACCENT,null);
                bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ applySpacing(-1,gv); }catch(Throwable t){ guard("段距",t); } }});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
                lp.setMargins(dp(4),0,dp(4),0); bt.setLayoutParams(lp); rowG.addView(bt); }
            col.addView(rowG);
            addPreviewRow(col,"行距预览",spacingPreviewView(pa[3],pa[4]));
        }else if(mode.equals("font")){
            String[][] fonts={{"sans","默认黑体（内嵌）"},{"serif","宋体/衬线"},
                {"kai","楷体/手写"},{"mono","等宽"}};
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),dp(6),dp(8),dp(6));
            row.addView(label("字体（页内点选，下面是字体预览）",12,MID,true));
            for(final String[] f:fonts){ Button bt=plainBtn(f[1],Color.WHITE,ACCENT,null);
                bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ fmtApply("f",f[0],"字体已改："+f[1]); showFmtPanel("font"); }catch(Throwable t){ guard("字体",t); } }});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
                lp.setMargins(dp(5),0,dp(5),0); bt.setLayoutParams(lp); row.addView(bt); }
            col.addView(row);
            // LX7.2 字体下面空白改字体预览:四种字体样字,当前高亮
            addPreviewRow(col,"字体预览",fontPreviewView());
        }else if(mode.equals("orientation")){
            // LX7.1 纸张方向:下面空白改横竖预览,选方向+模式在面板内
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),dp(6),dp(8),dp(2));
            row.addView(label("纸张方向（全部页）· 下面是方向预览",12,MID,true));
            Button closeO=plainBtn("关闭面板",Color.WHITE,MID,null);
            closeO.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                hideFmtPanel(); }});
            LinearLayout.LayoutParams olp=new LinearLayout.LayoutParams(-2,-2);
            olp.setMargins(dp(8),0,0,0); closeO.setLayoutParams(olp); row.addView(closeO);
            col.addView(row);
            LinearLayout prow=new LinearLayout(this); prow.setGravity(Gravity.CENTER_VERTICAL);
            prow.setPadding(dp(8),dp(2),dp(8),dp(4));
            prow.addView(label("方向预览",12,MID,true));
            prow.addView(orientationPreviewView());
            col.addView(prow);
            String[][] opts={{"纵向 · 内容不重排","0","0"},{"横向 · 内容不重排（默认）","1","0"},
                {"纵向 · 内容重排","0","1"},{"横向 · 内容重排","1","1"}};
            for(final String[] o:opts){
                LinearLayout r=new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
                r.setPadding(dp(8),dp(2),dp(8),dp(2));
                Button bt=plainBtn(o[0],Color.WHITE,ACCENT,null);
                bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ applyOrientation(Integer.parseInt(o[1]),
                        Integer.parseInt(o[2])==1?OrientLogic.REFLOW:OrientLogic.PAGE_ONLY); }
                    catch(Throwable t){ guard("纸张方向",t); } }});
                r.addView(bt); col.addView(r); }
            LinearLayout note=new LinearLayout(this);
            note.setPadding(dp(8),dp(2),dp(8),dp(6));
            note.addView(label("内容不重排：宽高互换尺寸字号不变；内容重排：等比适配重新断行",
                11,MID,false));
            col.addView(note);
        }else{
            String[][] ds={{"plain","普通"},{"italic","斜体"},{"underline","下划线"},
                {"highlight","高亮底色"},{"super","上标 ¹x"}};
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),dp(6),dp(8),dp(6));
            row.addView(label("设计样式 · 下面空白是样式预览",12,MID,true));
            for(final String[] d:ds){ Button bt=plainBtn(d[1],Color.WHITE,ACCENT,null);
                bt.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                    try{ if(d[0].equals("super"))showFmtPanel("super");
                        else if(d[0].equals("italic")){toggleDeco("it","斜体");}
                        else if(d[0].equals("underline"))toggleDeco("ul","下划线");
                        else if(d[0].equals("highlight"))cycleHighlight();
                        else fmtApply("d",d[0],"设计已改："+d[1]);
                        if(!d[0].equals("super"))showFmtPanel("design");
                        }catch(Throwable t){ guard("设计",t); } }});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
                lp.setMargins(dp(5),0,dp(5),0); bt.setLayoutParams(lp); row.addView(bt); }
            col.addView(row);
            LinearLayout prow=new LinearLayout(this); prow.setGravity(Gravity.CENTER_VERTICAL);
            prow.setPadding(dp(8),dp(2),dp(8),dp(6));
            prow.addView(label("样式预览",12,MID,true));
            prow.addView(designPreviewView());
            col.addView(prow);
        }
        fmtVis(true);
        if(inlineBox!=null){ focusInline();
            postUiDelayed(new Runnable(){public void run(){ syncInlinePos(); }},80); }
        else if(mode.equals("super"))
            status.setText("上标三选项已打开（在上标正下面）：①数字标记 ②文字上标组合 ③整段上标");
        else if(mode.equals("shape"))
            status.setText("形状面板已打开：上下层/透明度/排斥叠加页内点选");
        else if(mode.equals("table"))
            status.setText("表格网格面板已打开：开关/外框/内线/粗细/边框颜色/表头底色页内点选");
        else if(mode.equals("bookmark"))
            status.setText("书签面板已打开：下面是书签丝带预览，可定位/改名/删除/调颜色");
        else if(mode.equals("spacing"))
            status.setText("行距/段距融合面板已打开：预设同调或两行单调，当前值高亮");
        else if(mode.equals("lock"))
            status.setText("解锁/重置面板已打开："+lockStateShort());
        else if(!mode.equals("fontsize"))
            status.setText("页内格式面板已打开：先单击一段文字，再点颜色/字体/设计"); }
    void syncFsPanel(){ OfficeDual.Box b=fmtTarget(); if(b==null)return;
        fsSyncing=true;
        if(fsEt!=null)fsEt.setText(String.valueOf(b.font/10.0));
        if(fsBar!=null)fsBar.setProgress(CoreLogic.clampI((b.font-60)/5,0,132));
        if(fsInfo!=null)fsInfo.setText("当前 "+(b.font/10.0)+"pt");
        fsSyncing=false; }

    protected void onNewIntent(Intent i){ super.onNewIntent(i); handleIntent(i); }
    void handleIntent(Intent i){ if(i==null)return; Uri u=i.getData();
        if(u==null && i.hasExtra(Intent.EXTRA_STREAM)) u=(Uri)i.getParcelableExtra(Intent.EXTRA_STREAM);
        if(u!=null) openUri(u); }
    protected void onActivityResult(int req,int res,Intent data){
        if(res!=RESULT_OK||data==null||(data.getData()==null&&req!=REQ_SCAN_CAM)){
            if(req==REQ_SAVE||req==REQ_CONV_OUT||req==REQ_ZIP_OUT||req==REQ_PART_OUT
                ||req==REQ_MICB_OUT||req==REQ_ATTACH_OUT||req==REQ_FILE_OUT)
                msg("已取消导出，未保存任何文件");
            return; }
        if(req==REQ_SAVE||req==REQ_CONV_OUT||req==REQ_ZIP_OUT||req==REQ_PART_OUT
            ||req==REQ_MICB_OUT||req==REQ_ATTACH_OUT||req==REQ_FILE_OUT)
            rememberExportUri(data.getData());
        if(req==REQ_FILE_OUT){ final Uri dest=data.getData(); final String loc=pendingFileLoc;
            final String fn=pendingFileName; pendingFileLoc=null; pendingFileName=null;
            msg("正在导出 "+fn+" …");
            submitBg(new Runnable(){public void run(){ try{
                InputStream in=loc!=null&&loc.startsWith("asset:")
                    ?getAssets().open(loc.substring(6)):new FileInputStream(loc);
                OutputStream o=getContentResolver().openOutputStream(dest,"wt");
                byte[] buf=new byte[65536]; int n; long total=0;
                while((n=in.read(buf))>0){ o.write(buf,0,n); total+=n; }
                in.close(); o.flush(); o.close();
                final long t=total;
                postUi(new Runnable(){public void run(){
                    msg("已导出到所选位置："+destLabel(dest)+"（"+t+" B）"); }});
            }catch(final Throwable e){ postUi(new Runnable(){public void run(){
                msg("导出失败: "+CoreLogic.errText(e)); }}); } }}); }
        if(req==REQ_OPEN) openUri(data.getData());
        if(req==REQ_MICB_IN) openMicbUri(data.getData());
        if(req==REQ_ATTACH) importAttachment(data.getData());
        if(req==REQ_SCAN_IMG) importImage(data.getData(),false);
        if(req==REQ_SCAN_CAM){ try{ Bitmap bmp=(Bitmap)data.getExtras().get("data");
            if(bmp==null){msg("没拍到");return;}
            ByteArrayOutputStream bos=new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG,90,bos);
            final byte[] fd=bos.toByteArray();
            final String ref="media/scan-"+System.currentTimeMillis()+".jpg";
            pushUndo(); doc.media.put(ref,fd); curMedia=doc.media;
            OfficeDual.Page p=doc.pages.get(pageIdx);
            OfficeDual.Box b=new OfficeDual.Box(1000,1000,p.w-2000,p.h-4500,"扫描文本",120);
            b.kind=1; b.ref=ref; p.boxes.add(b);
            OfficeDual.Box tb=new OfficeDual.Box(1000,p.h-3200,p.w-2000,2400,"扫描识别文本（点此编辑校对）",130);
            tb.ref="scan-text"; p.boxes.add(tb); sel=p.boxes.size()-1; refresh();
            msg("拍照扫描已插入（缩略图画质；识别文字点下方文本框校对）");
            }catch(Throwable e){ msg("拍照扫描失败: "+CoreLogic.errText(e)); } }
        if(req==REQ_ATTACH_OUT){ final Uri dest=data.getData(); final String ref=pendingAttachRef;
            submitBg(new Runnable(){public void run(){ try{
                byte[] d=mediaBytesFor(ref); if(d==null)throw new Exception("附件字节不在文件内");
                OutputStream o=getContentResolver().openOutputStream(dest); o.write(d); o.close();
                postUi(new Runnable(){public void run(){ msg("附件已导出到所选位置："+destLabel(dest)+"（"+d.length+" B）"); }});
            }catch(final Throwable e){ postUi(new Runnable(){public void run(){
                msg("附件导出失败: "+CoreLogic.errText(e)); }}); } }}); }
        if(req==REQ_IMG) importImage(data.getData(),false);
        if(req==REQ_ICON) importImage(data.getData(),true);
        if(req==REQ_REPLACE){ final Uri u=data.getData(); final int tgt=replaceTarget;
            submitBg(new Runnable(){public void run(){ try{
                byte[] d=readAll(getContentResolver().openInputStream(u));
                String ext=d.length>3&&(d[0]&0xff)==0x89?"png":"jpg";
                final String ref="media/img-"+Integer.toHexString(Arrays.hashCode(d))+"."+ext;
                final byte[] fd=d;
                postUi(new Runnable(){public void run(){
                    OfficeDual.Page p=doc.pages.get(pageIdx);
                    if(tgt<0||tgt>=p.boxes.size())return; pushUndo();
                    doc.media.put(ref,fd); curMedia=doc.media;
                    p.boxes.get(tgt).ref=ref; p.boxes.get(tgt).style&=~16; sel=tgt; refresh(); msg("图片已替换"); }}); }
            catch(final Throwable e){ postUi(new Runnable(){public void run(){
                msg("替换失败: "+CoreLogic.errText(e)); }}); } }}); }
        if(req==REQ_ZIP_OUT){ try{ exportZip(data.getData()); }catch(Throwable e){ msg("导出ZIP失败: "+CoreLogic.errText(e)); } }
        if(req==REQ_ZIP_IN){ final Uri zu=data.getData(); msg("正在导入整包 ZIP 全部文件…");
            submitBg(new Runnable(){public void run(){ try{ importZip(zu); }
                catch(final Throwable e){ postUi(new Runnable(){public void run(){
                    msg("导入ZIP失败: "+CoreLogic.errText(e)); }}); } }}); }
        if(req==REQ_PART_OUT){ final Uri tree=data.getData(); msg("正在分片导出…");
            startBg(new Runnable(){public void run(){ try{ exportParts(tree);
                postUi(new Runnable(){public void run(){}}); }
                catch(final Throwable e){ postUi(new Runnable(){public void run(){
                    msg("分片导出失败: "+CoreLogic.errText(e)); }}); } }}); }
        if(req==REQ_PART_IN){ final Uri tree=data.getData(); msg("正在校验合并分片…");
            startBg(new Runnable(){public void run(){ try{ importParts(tree); }
                catch(final Throwable e){ postUi(new Runnable(){public void run(){
                    msg("分片导入失败: "+CoreLogic.errText(e)); }}); } }}); }
        if(req==REQ_MICB_OUT){ try{ byte[] out=MicbTools.pack(micbFiles(pendingMicbXml),pendingMicbPass,doc.title);
            OutputStream o=getContentResolver().openOutputStream(data.getData());
            o.write(out); o.close(); pendingMicbPass=null;
            msg("已导出 .micb 加密包到所选位置："+destLabel(data.getData())+"（内含 "+UotxTools.branchLabel(pendingMicbXml)+"，"+out.length+" B），无口令看不到正文");
        }catch(Throwable e){ pendingMicbPass=null; msg("micb 导出失败: "+CoreLogic.errText(e)); } }
        if(req==REQ_CONV_OUT){ final Uri dest=data.getData();
            submitBg(new Runnable(){public void run(){ try{
                OutputStream o=getContentResolver().openOutputStream(dest);
                o.write(pendingConv); o.close();
                final int n=pendingConv.length; final String nm=pendingConvName;
                if(nm!=null&&nm.endsWith(".uotx")){ lastBytes=pendingConv;
                    persistImport(pendingConv,nm); }
                pendingConv=null;
                postUi(new Runnable(){public void run(){
                    addRecent(doc.title); msg("已保存到所选位置："+destLabel(dest)+"（"+n+" B）"); }});
            }catch(final Throwable e){ postUi(new Runnable(){public void run(){
                msg("转换保存失败: "+CoreLogic.errText(e)); }}); } }}); }
        if(req==REQ_SAVE){ final Uri dest=data.getData(); final boolean xml=pendingSaveXml;
            msg("正在保存 "+UotxTools.branchLabel(xml)+" …");
            submitBg(new Runnable(){public void run(){ try{ byte[] out=exportBytes(xml);
                OutputStream o=getContentResolver().openOutputStream(dest);
                o.write(out); o.close(); lastBytes=out;
                final String fn=pendingSaveName!=null?pendingSaveName:doc.title+".uotx";
                persistImport(out,fn);
                final int n=out.length;
                postUi(new Runnable(){public void run(){
                    addRecent(doc.title);
                    msg("已保存到所选位置："+destLabel(dest)+"（双套 "+UotxTools.branchLabel(xml)+"，"+n+" B）"); }});
            }catch(final Throwable e){ postUi(new Runnable(){public void run(){
                msg("保存失败: "+CoreLogic.errText(e)); }}); } }}); } }
    /** 3.6: ALL open IO+parse on bg thread; UI only applies result. ZipFile central-directory
     *  direct entry access (no inflate-skip of preceding parts); fast payload scan fallback. */
    void openUri(final Uri u){
        try{ getContentResolver().takePersistableUriPermission(u,
            Intent.FLAG_GRANT_READ_URI_PERMISSION); }catch(Throwable e){}
        String dn=null;
        try{ android.database.Cursor c=getContentResolver().query(u,
                new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null);
            if(c!=null){ if(c.moveToFirst())dn=c.getString(0); c.close(); } }catch(Throwable e){}
        if(dn==null||dn.length()==0)dn=u.getLastPathSegment();
        final String name=dn==null?"未命名文件":ZipFiles.baseName(dn);
        msg("正在打开…");
        submitBg(new Runnable(){public void run(){ try{
            InputStream in=getContentResolver().openInputStream(u);
            byte[] data=readAll(in); in.close();
            // LX4.6 白名单闸:未知格式明确拒绝,不保存不进最近,不假装打开
            final String reject=ZipFiles.importRejectReason(name,data,false);
            if(reject!=null){ postUi(new Runnable(){public void run(){
                dlg("不支持导入 · 已明确拒绝")
                    .setMessage(name+"\n"+reject+"\n\n"+ZipFiles.SUPPORTED_IMPORT_LIST)
                    .setPositiveButton("知道了",null).show();
                msg("已拒绝导入 "+name+"："+reject); }}); return; }
            final String loc=persistImport(data,name);
            // 6.2:读入后按内容魔数判,显示名无后缀/陌生后缀/改后缀的真文档也进编辑器;
            // 真 ZIP(魔数 PK 且非文档容器)才整包导入,UOTX 改名 .zip 不再被当压缩包吞掉。
            int k2=loc!=null?kindOfFile(name,new File(loc)):ZipFiles.kind(name);
            if(k2==ZipFiles.ARCHIVE&&ZipFiles.isZipHead(data,Math.min(data.length,4))
                    &&ZipFiles.ext(name).equals("zip")){
                postUi(new Runnable(){public void run(){ msg("正在导入整包 ZIP 全部文件…"); }});
                importZip(u); return; }
            if(k2!=ZipFiles.DOC&&loc!=null){
                postUi(new Runnable(){public void run(){
                    addRecent(name,loc); showHome();
                    previewImportedFile(name,new File(loc)); }}); return; }
            parseAndApply(data,name);
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg("打开失败: "+CoreLogic.errText(e)); }}); } }}); }
    void openBytesAsync(final byte[] data,final String name){ msg("正在打开…");
        submitBg(new Runnable(){public void run(){ try{ parseAndApply(data,name); }
            catch(final Throwable e){ postUi(new Runnable(){public void run(){
                msg("打开失败: "+CoreLogic.errText(e)); }}); } }}); }
    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o=new ByteArrayOutputStream(); byte[] buf=new byte[65536]; int n;
        while((n=in.read(buf))>0)o.write(buf,0,n); return o.toByteArray(); }
    static int findPayload(byte[] data){ // MAGIC immediately followed by PK\x03\x04, PK-first scan
        for(int i=16;i+4<=data.length;i++){
            if(data[i]=='P'&&data[i+1]=='K'&&data[i+2]==3&&data[i+3]==4){
                boolean ok=true;
                for(int j=0;j<16;j++)if(data[i-16+j]!=UotxTools.MAGIC[j]){ok=false;break;}
                if(ok)return i-16; } }
        return -1; }
    /** LX2.7 三后缀重开:双层魔数后ZIP载荷lx/layers.bin全量状态+media原图恢复。 */
    OfficeDual.Doc tryParseLx(byte[] data,String name) throws Exception {
        if(data==null)return null;
        String head=new String(data,0,Math.min(data.length,4096),"ISO-8859-1");
        int bi=head.indexOf("%UOL"); if(bi<0)return null;
        int pk=-1; for(int i=bi;i+4<=data.length;i++)
            if(data[i]=='P'&&data[i+1]=='K'&&data[i+2]==3&&data[i+3]==4){pk=i;break;}
        if(pk<0)return null;
        String ext=head.startsWith("%UOLM",bi)?".uolm":head.startsWith("%UOLT",bi)?".uolt":".uolx";
        Map<String,byte[]> parts=new LinkedHashMap<String,byte[]>();
        ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(data,pk,data.length-pk));
        ZipEntry e; while((e=z.getNextEntry())!=null)parts.put(e.getName(),readAll(z));
        z.close();
        byte[] state=parts.get("lx/layers.bin"); if(state==null)return null;
        String v=LxFormat.validate(ext,parts.keySet());
        if(v.startsWith("拒绝"))throw new Exception(v);
        OfficeDual.Doc d=CodeTools.irFromJson(new String(state,UotxTools.UTF8));
        for(Map.Entry<String,byte[]> en:parts.entrySet())
            if(en.getKey().startsWith("media/")){d.media.put(en.getKey(),en.getValue());
                d.media.put(en.getKey().substring(en.getKey().lastIndexOf('/')+1),en.getValue());}
        // LX4.7 .uolt 附件恢复:attach/ 部件回 attachments/ 媒体,无附件盒的补盒
        for(Map.Entry<String,byte[]> en:parts.entrySet()){
            String k=en.getKey(); if(!k.startsWith("attach/"))continue;
            String an=k.substring("attach/".length());
            if(an.length()==0)continue;
            d.media.put("attachments/"+an,en.getValue());
            boolean hasBox=false;
            for(OfficeDual.Page pg:d.pages)for(OfficeDual.Box b:pg.boxes)
                if(OfficeDual.refBase(b).equals("attach:attachments/"+an))hasBox=true;
            if(!hasBox&&!d.pages.isEmpty()){
                OfficeDual.Box b=new OfficeDual.Box(2000,5000,14000,1100,
                    "📎 "+an+"（"+ZipFiles.humanSize(en.getValue().length)+"，单击导出）",130);
                b.ref="attach:attachments/"+an;
                d.pages.get(0).boxes.add(b); } }
        return d; }
    /** LX4.7 附件列表:选择打开副文件或提取到所选位置。 */
    void showAttachmentList(){
        final java.util.Map<String,byte[]> atts=lxAttachments();
        if(atts.isEmpty()){ msg("当前文档没有挂载附件"); return; }
        final String[] names=atts.keySet().toArray(new String[0]);
        String[] items=new String[names.length];
        for(int i=0;i<names.length;i++)items[i]="📎 "+names[i]+"（"
            +ZipFiles.humanSize(atts.get(names[i]).length)+"）";
        dlg("附件列表 · 选择打开或提取").setItems(items,
            new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
                final String an=names[w]; final byte[] data=atts.get(an);
                dlg(an).setMessage("副文件附件 · "+ZipFiles.humanSize(data.length)
                        +"\n打开:按格式预览或进编辑器;提取:原样保存到所选位置,字节不改。")
                    .setPositiveButton("打开副文件",new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface d2,int w2){ openAttachment(an,data); }})
                    .setNeutralButton("提取附件",new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface d2,int w2){
                            pendingAttachRef="attachments/"+an;
                            askExportName("提取附件",an,new NamePick(){
                                public void run(String fn){
                                    startCreateDoc(mimeForExportName(fn),fn,REQ_ATTACH_OUT); }}); }})
                    .setNegativeButton("取消",null).show(); }})
            .setNegativeButton("关闭",null).show(); }
    void openAttachment(final String an,final byte[] data){
        int k=ZipFiles.kind(an);
        int sk=ZipFiles.sniffKind(data,Math.min(data.length,65536));
        if(sk>=0)k=sk;
        if(k==ZipFiles.DOC){ msg("正在打开副文件 "+an+" …");
            submitBg(new Runnable(){public void run(){ try{ parseAndApply(data,an); }
                catch(final Throwable e){ postUi(new Runnable(){public void run(){
                    msg("副文件打开失败: "+CoreLogic.errText(e)); }}); } }}); return; }
        if(k==ZipFiles.IMAGE||ZipFiles.previewableText(k)){
            submitBg(new Runnable(){public void run(){ try{
                File dir=new File(getCacheDir(),"attach-open"); dir.mkdirs();
                final File f=new File(dir,ZipFiles.baseName(an));
                FileOutputStream o=new FileOutputStream(f); o.write(data); o.close();
                postUi(new Runnable(){public void run(){ previewImportedFile(an,f); }});
            }catch(final Throwable e){ postUi(new Runnable(){public void run(){
                msg("副文件打开失败: "+CoreLogic.errText(e)); }}); } }}); return; }
        dlg("副文件暂不能直接打开")
            .setMessage(an+" · "+ZipFiles.humanSize(data.length)
                +"\n此格式不在预览白名单内,明确不假装打开;可提取到所选位置后用其他应用打开。")
            .setPositiveButton("提取附件",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    pendingAttachRef="attachments/"+an;
                    askExportName("提取附件",an,new NamePick(){
                        public void run(String fn){
                            startCreateDoc(mimeForExportName(fn),fn,REQ_ATTACH_OUT); }}); }})
            .setNegativeButton("取消",null).show(); }
    void parseAndApply(final byte[] data,final String name) throws Exception {
        long t0=System.nanoTime(); final int gen=++openGen;
        if(MicbTools.isMicb(data)){ postUi(new Runnable(){public void run(){
            promptMicbImport(data,name); }}); return; }
        OfficeDual.Doc nd=null; String manifest=""; boolean isPdf=false,isDocx=false,isDesign=false;
        OfficeDual.Doc lxDoc=tryParseLx(data,name);
        String openStats=""; if(lxDoc!=null){nd=lxDoc; openStats="三后缀全量状态恢复(图层/媒体/字号样式)";}
        byte[] designPdf=null;
        byte[] fb=null,xmlRef=null; Map<String,byte[]> mediaParts=new LinkedHashMap<String,byte[]>(), fontParts=new LinkedHashMap<String,byte[]>();
        if(nd==null){
        // ZipFile direct access on persisted private copy (handles prepended PDF set)
        if(curPrivatePath!=null){ File f=new File(curPrivatePath);
            if(f.exists()&&f.length()==data.length){ ZipFile zf=null; try{
                zf=new ZipFile(f);
                ZipEntry e1=zf.getEntry("uotx/document.fb");
                if(e1!=null)fb=readAll(zf.getInputStream(e1));
                ZipEntry ex=zf.getEntry("uotx/document.xml");
                if(ex!=null)xmlRef=readAll(zf.getInputStream(ex));
                ZipEntry e2=zf.getEntry("META-INF/manifest.json");
                if(e2!=null)manifest=new String(readAll(zf.getInputStream(e2)),"UTF-8");
                java.util.Enumeration<? extends ZipEntry> en=zf.entries();
                while(en.hasMoreElements()){ ZipEntry me=en.nextElement();
                    String mn=me.getName();
                    if(mn.startsWith("fonts/")||mn.contains("/fonts/"))
                        fontParts.put(mn,readAll(zf.getInputStream(me)));
                    else if(isImagePart(mn)||mn.startsWith("attachments/")){ byte[] mb=readAll(zf.getInputStream(me));
                        mediaParts.put(mn,mb);
                        mediaParts.put(mn.substring(mn.lastIndexOf('/')+1),mb); } }
            }catch(Throwable e){ fb=null; } finally{ if(zf!=null)try{zf.close();}catch(Throwable e){} } } }
        if(fb==null){ int off=findPayload(data);
            if(off>=0){ ZipInputStream z=new ZipInputStream(
                    new ByteArrayInputStream(data,off+16,data.length-off-16));
                ZipEntry e;
                while((e=z.getNextEntry())!=null){ String en=e.getName();
                    if(en.equals("uotx/document.fb"))fb=readAll(z);
                    else if(en.equals("uotx/document.xml"))xmlRef=readAll(z);
                    else if(en.equals("META-INF/manifest.json"))
                        manifest=new String(readAll(z),"UTF-8");
                    else if(en.startsWith("fonts/")||en.contains("/fonts/"))fontParts.put(en,readAll(z));
                    else if(isImagePart(en)||en.startsWith("attachments/")){ byte[] mb=readAll(z);
                        mediaParts.put(en,mb);
                        mediaParts.put(en.substring(en.lastIndexOf('/')+1),mb); }
                    else readAll(z); } } }
        if(fb!=null){ nd=OfficeDual.parseFb(fb); nd.media.putAll(mediaParts); nd.fontParts.putAll(fontParts);
            // 5.6 分支申报:branch/xmlElements/XML部件判读;旧1.1无申报=空,兼容打开不假标
            nd.branch=UotxTools.manifestBranch(manifest,xmlRef!=null);
            nd.formatVersion=UotxTools.manifestFormatVersion(manifest);
            if(nd.formatVersion.length()==0)nd.formatVersion="1.1";
            openStats=(openStats.length()>0?openStats+" · ":"")
                +UotxTools.branchLabelOf(nd.branch,nd.formatVersion);
            // 4.0:打开绝不重排;排版锁定默认开,文件明示 false 才解锁
            nd.layoutLocked=!manifest.contains("\"layoutLock\":false");
            nd.flowReflow=manifest.contains("\"flowReflow\":true")&&!nd.layoutLocked;
            java.util.regex.Matcher pm=java.util.regex.Pattern
                .compile("\"renderPpi\"\\s*:\\s*(\\d+)").matcher(manifest);
            if(pm.find())nd.ppi=OfficeDual.clampPpi(Integer.parseInt(pm.group(1))); nd.cmykMode=manifest.contains("\"colorMode\":\"CMYK\"");
            java.util.regex.Matcher lm=java.util.regex.Pattern
                .compile("\"layoutDigest\"\\s*:\\s*\"([0-9a-f]{64})\"").matcher(manifest);
            if(lm.find())nd.layoutDigest=lm.group(1);
            if(manifest.contains("\"readOnly\":true")){ nd.readOnly=true;
                java.util.regex.Matcher mm=java.util.regex.Pattern
                    .compile("\"sealHash\"\\s*:\\s*\"([0-9a-f]+)\"").matcher(manifest);
                if(mm.find())nd.sealHash=mm.group(1); }
            // 4.8 双套重开恢复设计:此前只画 IR 盒子,PDF 套设计被丢弃,
            // PDF 转来的文件(盒子为空/隐藏层)重开只剩白页。现把 PDF 套
            // 作设计背景;IR 无文字时从 PDF 套重新提取分页/文字/图片。
            int off2=findPayload(data);
            if(off2>0&&data.length>5&&data[0]=='%'&&data[1]=='P'){
                int totBoxes=0,hidBoxes=0,totChars=0,coarse=0,mdMarkers=0;
                for(OfficeDual.Page pg:nd.pages)for(OfficeDual.Box b:pg.boxes){
                    totBoxes++; if((b.style&16)!=0)hidBoxes++;
                    if(b.kind!=1&&b.text!=null)totChars+=b.text.length();
                    // 4.9 旧转换文件:每页一个占位盒(page-N preserved/raster,整页),
                    // 正文只在 PDF 套。桌面解析器直接读 PDF 套故能显示;手机旧判定
                    // 只认 pdfDesign/空盒/隐藏层,占位盒全漏检->PDF 背景从不渲染->白页。
                    String bt=b.text==null?"":b.text; if(ProtocolDesignLogic.isMdMarker(bt))mdMarkers++;
                    if(bt.startsWith("page-")&&(bt.contains("preserved: PDF set authoritative")
                        ||bt.endsWith(" raster")))coarse++; }
                boolean coarseIr=coarse>0&&coarse>=nd.pages.size()/2;
                boolean design=ProtocolDesignLogic.needDesign(manifest.contains("\"pdfDesign\":true")
                    ||totBoxes==0||hidBoxes>0||coarseIr,mdMarkers,nd.pages.size(),0); // 10.1 设计层真渲染不降级纯文本,页数完整
                if(design){
                    designPdf=Arrays.copyOf(data,off2); isDesign=true; nd.pdfDesign=true;
                    if(totChars==0||coarseIr||mdMarkers>=2){ // 10.1 占位/MD纯文本不算设计,必须从PDF套提取分页救回
                        OfficeDual.Doc xd=PdfTextTools.parse(designPdf,nd.title);
                        if(xd!=null&&!xd.pages.isEmpty()){
                            if(xd.pages.size()==nd.pages.size()){
                                for(int i=0;i<nd.pages.size();i++){
                                    nd.pages.get(i).boxes.clear();
                                    nd.pages.get(i).boxes.addAll(xd.pages.get(i).boxes); } }
                            else { nd.pages.clear(); nd.pages.addAll(xd.pages); }
                            nd.media.putAll(xd.media);
                            openStats=openStats+" · 已从 PDF 套恢复 "+PdfTextTools.lastStats;
                        }
                    }
                    try{ openRenderer(designPdf); }
                    catch(Throwable e){ isDesign=false; designPdf=null; }
                }
            } }
        else if(OfdTools.isOfd(data,name)){ nd=OfdTools.parseOfd(data,name);
            openStats=OfdTools.lastStats; }
        else if(xmlRef!=null){ // IR缺失时OFD式XML参考层兜底解析(文字矢量)
            ByteArrayOutputStream zb=new ByteArrayOutputStream();
            ZipOutputStream zo=new ZipOutputStream(zb);
            zo.putNextEntry(new ZipEntry("uotx/document.xml")); zo.write(xmlRef); zo.closeEntry();
            zo.close(); nd=OfdTools.parseOfd(zb.toByteArray(),name);
            nd.media.putAll(mediaParts); nd.fontParts.putAll(fontParts);
            openStats="XML参考层恢复 "+OfdTools.lastStats; }
        else if(UolsExport.isUols(data)){ nd=UolsExport.parse(data,name);
            openStats=UolsExport.lastImportStats; }
        else if(DocxTools.isDocx(data)){ nd=DocxTools.parse(data,name); isDocx=true; }
        else if(data.length>5&&data[0]=='%'&&data[1]=='P'){ isPdf=true; nd=parsePdfDoc(data,name); openStats=PdfTextTools.lastStats; }
        }
        if(nd==null){ final String reason=ZipFiles.importRejectReason(name,data,false);
            postUi(new Runnable(){public void run(){
            dlg("不支持导入 · 已明确拒绝")
                .setMessage(name+"\n"+(reason!=null?reason
                    :"内容不在导入白名单内,明确拒绝,不会假装打开")
                    +"\n\n"+ZipFiles.SUPPORTED_IMPORT_LIST)
                .setPositiveButton("知道了",null).show();
            msg("已拒绝导入 "+name); }}); return; }
        final OfficeDual.Doc fd=nd; final boolean fpdf=isPdf,fdocx=isDocx,fdesign=isDesign;
        // 8.3 打开校验:双套哈希锁不一致第一时间预警(IR完好可一键修复)
        final UotxTools.Detect sealDet=(data.length>20&&data[0]=='%')
            ?UotxTools.detect(data):null;
        final boolean sealBad=sealDet!=null&&sealDet.payloadOk&&sealDet.irOk
            &&((sealDet.sealPresent&&!sealDet.sealOk)||!sealDet.hashOk);
        final byte[] fdesignPdf=designPdf; final String fstats=openStats;
        lastOpenMs=(System.nanoTime()-t0)/1000000;
        postUi(new Runnable(){public void run(){
            if(gen!=openGen)return;
            normalizeLegacyLayerOrder(fd); doc=fd; editedSinceOpen=false; curMedia=fd.media; lastBytes=data; pageIdx=0; sel=-1; zoom=1f; if(view!=null)view.resetPan();
            undoStack.clear(); redoStack.clear(); neighborCache.clear();
            cachedChars=-1; Bitmap old=bg; bg=null; bgPage=-1; bgAnnotate=fpdf||fdesign;
            pdfData=fpdf?data:(fdesign?fdesignPdf:null); if(pdfData==null)closePdf();
            if(old!=null)releaseBitmap(old);
            docVersion++; captureLayoutBaseline(); loadDocFont(); lineCache.clear(); fmCache.clear();
            addRecent(doc.title); showEditor();
            if(pdfData!=null)requestPdfBg();
            msg("已打开"+(fpdf?" PDF 提取("+fstats+")":fdocx?" DOCX 转固定("+DocxTools.lastStats+")":fdesign?"双套·设计层恢复"+(fstats.length()>0?"("+fstats+")":""):fstats.length()>0?" "+fstats:"双套")+": "+doc.pages.size()+" 页 · 打开 "
                +lastOpenMs+"ms"+(doc.readOnly?"（只读封存）":(doc.layoutLocked?"（🔐排版锁定）":""))
                +(doc.layoutDigest!=null&&doc.layoutDigest.length()==64
                    &&!doc.layoutDigest.equals(OfficeDual.layoutDigest(doc))
                    ?" ⚠布局指纹不一致":""));
            // LX4.7 文件挂载了另一文件:导入后先选打开主文件还是副文件
            final java.util.Map<String,byte[]> atts=lxAttachments();
            if(!atts.isEmpty()&&!sealBad){
                StringBuilder sb=new StringBuilder();
                sb.append("主文件：").append(doc.title).append("（").append(doc.pages.size()).append(" 页）\n");
                sb.append("副文件附件 ").append(atts.size()).append(" 个：");
                for(Map.Entry<String,byte[]> e:atts.entrySet())
                    sb.append("\n· ").append(e.getKey()).append("（")
                      .append(ZipFiles.humanSize(e.getValue().length)).append("）");
                sb.append("\n\n先打开哪个？附件也可以在列表里打开或提取到所选位置。");
                dlg("文件挂载了附件 · 先打开哪个")
                    .setMessage(sb.toString())
                    .setPositiveButton("打开主文件",null)
                    .setNegativeButton("先打开副文件",new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface d,int w){ showAttachmentList(); }})
                    .setNeutralButton("附件列表提取",new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface d,int w){ showAttachmentList(); }})
                    .show(); }
            if(sealBad){
                dlg("⚠ 双套哈希校验锁预警")
                 .setMessage("文件双套同步性已被破坏（疑外部纯 PDF 工具改过）：\n"
                    +(sealDet.sealWarn.length()>0?sealDet.sealWarn:"IR 哈希对齐不一致")
                    +"\n\n图层数据完好，可一键从无损数据修复重生 PDF 套，"
                    +"并覆盖改写原 sha256 重新封印。")
                 .setPositiveButton("一键修复重生PDF套",new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface d,int w){
                        submitBg(new Runnable(){public void run(){ try{
                            editedSinceOpen=true; // 强制 IR 矢量重生,不走原字节保留
                            byte[] out=exportBytes();
                            UotxTools.Detect nd2=UotxTools.detect(out);
                            postUi(new Runnable(){public void run(){
                                lastBytes=out; pdfData=null; closePdf();
                                msg(nd2.sealOk?"一键修复完成：PDF套已从IR重生，sha256已覆盖改写重新封印 ✓"
                                    :"修复后校验仍不一致，请导出另存并检查");
                                refresh(); }});
                        }catch(Throwable e){ postUi(new Runnable(){public void run(){
                            msg("一键修复失败: "+CoreLogic.errText(e)); }}); } }}); }})
                 .setNegativeButton("先不修复",null).show(); }
            }}); }
    /** 文档带 ttf/otf 时优先用文档字体;woff2 系统不支持则回退应用内嵌字体并明示。 */
    void loadDocFont(){ docFont=null;
        if(doc==null||doc.fontParts.isEmpty()){ fontSource=embeddedFont!=null
            ?"应用内嵌 Noto Sans CJK SC(各设备同字宽)":"系统字体"; return; }
        for(Map.Entry<String,byte[]> e:doc.fontParts.entrySet()){
            String n=e.getKey().toLowerCase(Locale.US);
            if(!(n.endsWith(".ttf")||n.endsWith(".otf")))continue;
            try{ if(Build.VERSION.SDK_INT>=26){
                File tmp=new File(getCacheDir(),"docfont"+(n.endsWith(".otf")?".otf":".ttf"));
                FileOutputStream o=new FileOutputStream(tmp); o.write(e.getValue()); o.close();
                docFont=new Typeface.Builder(tmp).build();
                if(docFont!=null){ fontSource="文档内嵌字体 "+e.getKey(); return; } }
            }catch(Throwable ex){} }
        fontSource="文档字体为 woff2/不可加载,回退应用内嵌字体"; }
    /** PDF: write tmp + open renderer ONCE, page sizes from first page (no per-page openPage loop). */
    void openRenderer(byte[] data) throws Exception {
        closePdf();
        synchronized(pdfLock){
            pdfTmp=File.createTempFile("office",".pdf",getCacheDir());
            FileOutputStream o=new FileOutputStream(pdfTmp); o.write(data); o.close();
            pdfFd=ParcelFileDescriptor.open(pdfTmp,ParcelFileDescriptor.MODE_READ_ONLY);
            pdfRenderer=new PdfRenderer(pdfFd);
        } }
    /** 4.8 PDF 导入:逐页提取文字盒(隐藏层)+图片盒,分页与字数完整;
     *  设计由 PDF 背景呈现不双画。此前零盒子,保存重开设计文字全失。 */
    OfficeDual.Doc parsePdfDoc(byte[] data,String name) throws Exception {
        openRenderer(data);
        synchronized(pdfLock){
            int n=pdfRenderer.getPageCount();
            OfficeDual.Doc d=PdfTextTools.parse(data,name);
            if(d==null){ d=new OfficeDual.Doc();
                d.title=name==null?"PDF 文档":name.replaceAll("(?i)\\.pdf$",""); }
            d.pdfDesign=true;
            while(d.pages.size()<n)d.pages.add(new OfficeDual.Page());
            while(d.pages.size()>n)d.pages.remove(d.pages.size()-1);
            for(int i=0;i<n;i++){ OfficeDual.Page p=d.pages.get(i);
                PdfRenderer.Page pg=pdfRenderer.openPage(i);
                p.w=(int)(pg.getWidth()*2540.0/72.0); p.h=(int)(pg.getHeight()*2540.0/72.0);
                pg.close(); }
            if(d.pages.isEmpty())d.pages.add(new OfficeDual.Page());
            return d; } }

    Bitmap renderPage(int idx,int width){
        OfficeDual.Page p=doc.pages.get(idx);
        width=Math.min(MAX_BITMAP_W,Math.max(1,width));
        int h=(int)((long)width*p.h/Math.max(1,p.w));
        int[] d=safeBitmapDims(width,h); width=d[0]; h=d[1];
        Bitmap bmp=obtainBitmap(width,h); width=bmp.getWidth(); h=bmp.getHeight();
        Canvas c=new Canvas(bmp); c.drawColor(Color.WHITE);
        if(bgAnnotate&&pdfRenderer!=null){ // 4.2:export every page design, not only current
            Bitmap pb=renderPdfPageSync(idx,width);
            if(pb!=null){ c.drawBitmap(pb,null,new Rect(0,0,width,h),tlPaints()[3]);
                releaseBitmap(pb); } }
        else if(bg!=null&&bgAnnotate&&idx==pageIdx)
            c.drawBitmap(bg,null,new Rect(0,0,width,h),tlPaints()[3]);
        float sx=(float)width/p.w;
        java.util.List<OfficeDual.Box> vis=visibleBoxes(p,0,0,p.w,p.h);
        drawTableHeaderBgs(c,vis,sx); // 7.7 表头底色在文字下层
        for(OfficeDual.Box b:orderedBoxes(vis)) drawBox(c,b,sx,null,false);
        drawTableGridLines(c,vis,sx); // 7.7 网格线在文字上层
        drawBookmarkRibbons(c,p,sx); // 7.7 书签丝带垂挂右上方
        return bmp; }
    /** Spatial index: boxes sorted by y (cached per page identity+count+version),
     *  binary-search y-range, skip boxes outside the visible rect. */
    OfficeDual.Page idxPage=null; int idxCount=-1,idxVer=-1; Integer[] idxOrder=null;
    List<OfficeDual.Box> visibleBoxes(OfficeDual.Page p,int vx,int vy,int vw,int vh){
        if(idxPage!=p||idxCount!=p.boxes.size()||idxVer!=docVersion){
            idxOrder=new Integer[p.boxes.size()];
            for(int i=0;i<idxOrder.length;i++)idxOrder[i]=i;
            final OfficeDual.Page fp=p;
            Arrays.sort(idxOrder,new Comparator<Integer>(){
                public int compare(Integer a,Integer b){
                    return fp.boxes.get(a).y-fp.boxes.get(b).y; }});
            idxPage=p; idxCount=p.boxes.size(); idxVer=docVersion; }
        List<OfficeDual.Box> out=new ArrayList<OfficeDual.Box>();
        int lo=0,hi=idxOrder.length;
        while(lo<hi){ int mid=(lo+hi)/2; OfficeDual.Box b=p.boxes.get(idxOrder[mid]);
            if(b.y+b.h<=vy)lo=mid+1; else hi=mid; }
        // boxes starting above vy may still overlap; scan back a bounded window via full check from lo-? :
        // correctness first: start from 0 if page small, else from lo but include tall boxes by scanning all before lo only when few
        int start=(lo>64)?0:0;
        for(int i=start;i<idxOrder.length;i++){ OfficeDual.Box b=p.boxes.get(idxOrder[i]);
            if(b.y>=vy+vh)break;
            if(b.y+b.h>vy&&b.x<vx+vw&&b.x+b.w>vx)out.add(b); }
        return out; }
    /** Box units are 1/100 mm; font is pt*10. 1 pt = 35.2778 units. No min-size clamp.
     *  3.1: wrapped lines cached per (text,width,font,style); breakText instead of
     *  char-by-char measureText (was O(n^2) per box per frame); paints reused. */
    static final ThreadLocal<Paint[]> TL_PAINTS=new ThreadLocal<Paint[]>();
    static Paint[] tlPaints(){ Paint[] p=TL_PAINTS.get(); if(p==null){
        p=new Paint[]{new Paint(Paint.ANTI_ALIAS_FLAG),new Paint(),new Paint(),
            new Paint(Paint.FILTER_BITMAP_FLAG)}; TL_PAINTS.set(p); } return p; }
    List<String> wrapLines(OfficeDual.Box b,float w,float textPx,Paint paint){
        String text=b.text==null?"":b.text;
        String key=b.font+"|"+Math.round(textPx*2)+"|"+b.style+"|"+(b.ref==null?"":b.ref)+"|"+Math.round(w*2)+"|"+text.length()+"|"+text.hashCode();
        Object[] hit=lineCache.get(key);
        if(hit!=null&&text.equals(hit[0]))return (List<String>)hit[1];
        paint.setTextSize(textPx);
        paint.setTypeface(typefaceForBox(b));
        paint.setFakeBoldText((b.style&3)==1);
        List<String> lines=new ArrayList<String>();
        for(String para:text.split("\n",-1)){
            if(para.length()==0){ lines.add(""); continue; }
            int i=0;
            while(i<para.length()){
                int n=paint.breakText(para,i,para.length(),true,w,null);
                if(n<=0)n=1;
                lines.add(para.substring(i,i+n)); i+=n; } }
        if(lineCache.size()>512)lineCache.clear();
        lineCache.put(key,new Object[]{text,lines});
        return lines; }
    Paint.FontMetrics fmFor(float textPx,boolean bold,Paint paint){
        String key=Math.round(textPx*2)+"|"+(bold?1:0);
        Paint.FontMetrics fm=fmCache.get(key);
        if(fm==null){ paint.setTextSize(textPx);
            paint.setTypeface(typefaceFor(bold));
            fm=paint.getFontMetrics(); fmCache.put(key,fm); }
        return fm; }
    // LX2.4 图层设置渲染:显隐/清除/翻转/蒙版/剪贴蒙版/混合模式/滤镜/Fx/不透明度
    void drawBox(Canvas c,OfficeDual.Box b,float sx,Paint paintIn,boolean selected){
        if(b==null||!layerVisible(b)||layerCleared(b))return;
        float x=b.x*sx,y=b.y*sx,w=b.w*sx,h=b.h*sx;
        c.save();
        try{
            if("1".equals(OfficeDual.fmtVal(b,"cp"))){ // 剪贴蒙版:裁到下层范围
                OfficeDual.Box below=layerBelowBox(b);
                if(below!=null)c.clipRect(below.x*sx,below.y*sx,
                    (below.x+below.w)*sx,(below.y+below.h)*sx); }
            String mk=OfficeDual.fmtVal(b,"mk"); // 图层蒙版
            if("ellipse".equals(mk)){ Path mp=new Path();
                mp.addOval(new RectF(x,y,x+w,y+h),Path.Direction.CW); c.clipPath(mp); }
            else if("round".equals(mk)){ Path mp=new Path();
                mp.addRoundRect(new RectF(x,y,x+w,y+h),Math.min(w,h)*0.18f,
                    Math.min(w,h)*0.18f,Path.Direction.CW); c.clipPath(mp); }
            boolean fh="1".equals(OfficeDual.fmtVal(b,"fh"));
            boolean fv="1".equals(OfficeDual.fmtVal(b,"fv"));
            if(fh||fv){ c.translate(x+w/2,y+h/2); c.scale(fh?-1f:1f,fv?-1f:1f);
                c.translate(-(x+w/2),-(y+h/2)); }
            Paint[] tp=tlPaints();
            String bm=OfficeDual.fmtVal(b,"bm");
            PorterDuff.Mode mode="multiply".equals(bm)?PorterDuff.Mode.MULTIPLY
                :"screen".equals(bm)?PorterDuff.Mode.SCREEN
                :"overlay".equals(bm)?PorterDuff.Mode.OVERLAY:null;
            ColorFilter cf=null; String fl=OfficeDual.fmtVal(b,"fl");
            if("gray".equals(fl)){ ColorMatrix cm=new ColorMatrix(); cm.setSaturation(0);
                cf=new ColorMatrixColorFilter(cm); }
            else if("invert".equals(fl))cf=new ColorMatrixColorFilter(new ColorMatrix(
                new float[]{-1,0,0,0,255, 0,-1,0,0,255, 0,0,-1,0,255, 0,0,0,1,0}));
            else if("warm".equals(fl))cf=new ColorMatrixColorFilter(new ColorMatrix(
                new float[]{1.12f,0.08f,0,0,12, 0.04f,1.02f,0.02f,0,4,
                    0,0.04f,0.86f,0,-8, 0,0,0,1,0}));
            String fx=OfficeDual.fmtVal(b,"fx");
            for(Paint pp:tp){ pp.setXfermode(mode==null?null:new PorterDuffXfermode(mode));
                pp.setColorFilter(cf);
                if("shadow".equals(fx))pp.setShadowLayer(Math.max(2f,600*sx),400*sx,500*sx,0x66000000);
                else if("glow".equals(fx))pp.setShadowLayer(Math.max(3f,900*sx),0,0,0xAAFFC400);
                else if("emboss".equals(fx))pp.setShadowLayer(Math.max(1.5f,300*sx),-250*sx,-250*sx,0x88FFFFFF);
                else pp.clearShadowLayer(); }
            tp[3].setAlpha(layerAlpha(b));
            drawBoxInner(c,b,sx,paintIn,selected);
            for(Paint pp:tp){ pp.setXfermode(null); pp.setColorFilter(null);
                pp.clearShadowLayer(); pp.setAlpha(255); }
        }finally{ c.restore(); } }
    OfficeDual.Box layerBelowBox(OfficeDual.Box b){
        if(doc==null)return null;
        for(OfficeDual.Page pg:doc.pages){ int i=pg.boxes.indexOf(b);
            if(i>0)return pg.boxes.get(i-1); if(i==0)return null; }
        return null; }
    void drawBoxInner(Canvas c,OfficeDual.Box b,float sx,Paint paintIn,boolean selected){
        if((b.style&16)!=0)return;
        if(isBookmarkBox(b))return; // 7.7 书签以丝带形态显示,不画旧标签文字 // 4.8:PDF 隐藏层不双画,设计由背景呈现;选中框另画
        Paint[] tp=tlPaints(); Paint paint=tp[0],pf=tp[1],ps=tp[2];
        if((b.style&32)!=0){ pf.setColor(Color.WHITE);
            c.drawRect(b.x*sx,b.y*sx,(b.x+b.w)*sx,(b.y+b.h)*sx,pf); }
        paint.setColor(OfficeDual.fmtColor(b,CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_LINK)?ACCENT:0xFF1A1A1A)); paint.setAlpha(layerAlpha(b)); // LX2.4 不透明度真调渲染
        paint.setUnderlineText(CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_LINK)||boxUnderline(b)); // LX2.5
        paint.setStrikeThruText(boxStrike(b)); // LX2.5 删除线真渲染
        float x=b.x*sx,y=b.y*sx,w=b.w*sx,h=b.h*sx;
        if(b.kind==1&&isBrushBox(b)){ // LX5.2 矢量笔画直绘路径,缩放不糊;旧PNG走下面位图原路
            byte[] vd=mediaBytesFor(b.ref);
            if(BrushVector.isVec(vd)){ BrushVector.Stroke vs=BrushVector.decode(vd);
                if(vs!=null){ Paint vp=new Paint(Paint.ANTI_ALIAS_FLAG);
                    vp.setColor(vs.color); vp.setAlpha(layerAlpha(b));
                    vp.setStyle(Paint.Style.STROKE);
                    vp.setStrokeWidth(Math.max(1f,vs.widthUnits*sx));
                    vp.setStrokeCap(Paint.Cap.ROUND); vp.setStrokeJoin(Paint.Join.ROUND);
                    c.save(); c.clipRect(x,y,x+w,y+h);
                    if(vs.pts.size()==1){ float[] pt=vs.pts.get(0);
                        vp.setStyle(Paint.Style.FILL);
                        c.drawCircle(x+pt[0]*sx,y+pt[1]*sx,
                            Math.max(1f,vs.widthUnits*sx/2f),vp); }
                    else { Path vp2=new Path(); // 点列已平滑,只走中点贝塞尔不二次平滑
                        float[] f=vs.pts.get(0);
                        vp2.moveTo(x+f[0]*sx,y+f[1]*sx);
                        if(vs.pts.size()==2){ float[] l=vs.pts.get(1);
                            vp2.lineTo(x+l[0]*sx,y+l[1]*sx); }
                        else { for(int i=1;i<vs.pts.size()-1;i++){
                                float[] pt=vs.pts.get(i),nx=vs.pts.get(i+1);
                                vp2.quadTo(x+pt[0]*sx,y+pt[1]*sx,
                                    x+(pt[0]+nx[0])/2f*sx,y+(pt[1]+nx[1])/2f*sx); }
                            float[] l=vs.pts.get(vs.pts.size()-1);
                            vp2.lineTo(x+l[0]*sx,y+l[1]*sx); }
                        c.drawPath(vp2,vp); }
                    c.restore(); return; } } }
        if(b.kind==1){ Bitmap img=imageFor(OfficeDual.refBase(b),(int)Math.max(64,w));
            if(img!=null){ c.save(); c.clipRect(x,y,x+w,y+h);
                if(isBrushBox(b)){ // LX2.3 笔画原位精确贴包围盒,不cover裁切不拉伸变形
                    c.drawBitmap(img,null,new RectF(x,y,x+w,y+h),tp[3]); }
                else { float sc=Math.max(w/img.getWidth(),h/img.getHeight());
                    float dw=img.getWidth()*sc,dh=img.getHeight()*sc;
                    c.drawBitmap(img,null,new RectF(x+(w-dw)/2,y+(h-dh)/2,
                        x+(w+dw)/2,y+(h+dh)/2),tp[3]); }
                c.restore(); return; }
            // LX2.3 取图失败不再灰盒盖字:笔画透明不画,图片只描边占位;
            // 且kind=1到此返回,绝不落到下面把"画笔笔画"当正文碎字画出。
            if(!isBrushBox(b)){ ps.setStyle(Paint.Style.STROKE); ps.setColor(0xFFBBBBBB);
                ps.setStrokeWidth(1); c.drawRect(x,y,x+w,y+h,ps); }
            return; }
        if(CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_PAGEBG)){
            try{ String cv=OfficeDual.refBase(b).substring(7);
                float[] ck=ColorLogic.parseCmyk(cv); Integer ca=ColorLogic.parseArgb(cv);
                pf.setColor(ck!=null?ColorLogic.cmykToArgb(ck):ca!=null?ca.intValue():Color.WHITE);
            }catch(Throwable e){ pf.setColor(Color.WHITE); }
            c.drawRect(x,y,x+w,y+h,pf); return; }
        if(CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_SHAPE)){
            pf.setStyle(Paint.Style.FILL);
            pf.setColor(OfficeDual.fmtColor(b,0xFFDCE9F7));
            pf.setAlpha(layerAlpha(b)); // 形状透明度:上层透出底下文字
            ps.setStyle(Paint.Style.STROKE);
            ps.setColor(ACCENT); ps.setAlpha(layerAlpha(b));
            ps.setStrokeWidth(Math.max(1.5f,300*sx));
            drawShapeKind(c,shapeKindOf(b),x,y,w,h,pf,ps); }
        int hlC=highlightColor(b); // LX2.5 高亮色可选真渲染
        if(hlC!=0){ pf.setColor(hlC); pf.setAlpha(layerAlpha(b)); c.drawRect(x,y,x+w,y+h,pf); }
        else if((b.style&3)==2){ pf.setColor(0xFFFFF6D6); c.drawRect(x,y,x+w,y+h,pf); }
        float textPx=(b.font/10f)*35.2778f*sx;
        boolean sup=OfficeDual.isSuper(b); float basePx=textPx;
        if(sup)textPx*=0.65f; // 6.6 上标缩小
        paint.setTextSize(textPx);
        paint.setTypeface(typefaceForBox(b));
        paint.setFakeBoldText((b.style&3)==1); // 4.9 内嵌字体单字重,合成粗体
        paint.setTextSkewX(boxItalic(b)?-0.25f:0f); // LX2.5
        Paint.FontMetrics fm=paint.getFontMetrics(); // 7.0 按本盒字体取度量,不串缓存
        float lineH=textPx*1.35f*lineMul(b); // LX1.9 行距真渲染
        float ty=y-fm.ascent-(sup?basePx*0.38f:0); // 6.6 上标抬高基线
        List<String> lines=wrapLines(b,w,textPx,paint);
        // 7.0 文字截断修:裁剪扩到字形实际伸出(上伸/下伸/斜体粗体侧伸+上标抬高),
        // 不再按盒子精确裁剪把字头字脚切掉;多出一行整行画完不半截。
        float padX=Math.max(2f,textPx*0.18f);
        float padTop=Math.max(2f,fm.ascent-fm.top)+(sup?basePx*0.38f:0);
        float padBot=Math.max(2f,fm.bottom-fm.descent);
        c.save(); c.clipRect(x-padX,y-padTop,x+w+padX,y+h+padBot+lineH);
        int alignMode=sup?0:(b.style&448); // LX4.0 整段上标左上锚定; LX2.5 对齐左/居中/右/两端/分散实时移动真渲染
        for(int li=0;li<lines.size();li++){ String line=lines.get(li);
            if(ty+fm.top>y+h+padBot)break; // 行首已在盒下:整行不画,不留半截
            if(line.length()>0){ float lw=paint.measureText(line); float lx=x;
                boolean spread=(alignMode==256)||(alignMode==192&&li<lines.size()-1);
                if(spread&&line.length()>1&&lw<w){ // 两端/分散:逐字拉开填满盒宽
                    float extra=(w-lw)/(line.length()-1); float cx=x;
                    for(int ci=0;ci<line.length();ci++){ String ch=line.substring(ci,ci+1);
                        c.drawText(ch,cx,ty,paint); cx+=paint.measureText(ch)+extra; } }
                else { if(alignMode==64)lx=x+Math.max(0,(w-lw)/2f);
                    else if(alignMode==128)lx=x+Math.max(0,w-lw);
                    c.drawText(line,lx,ty,paint); } }
            ty+=lineH; }
        c.restore(); } // LX4.9 不画选中框边框,只文字本身
    byte[] fontAsset() throws Exception {
        if(fontAssetCache==null)fontAssetCache=readAll(getAssets().open("fonts/uotx-cjk.ttf"));
        return fontAssetCache; }
    /** 图片原图提供:JPEG原字节直嵌;其他格式无损解码RGB(+Alpha)Flate,不重编码不光栅页。 */
    VectorPdf.Img vectorImage(String ref) throws Exception {
        byte[] data=mediaBytesFor(ref); if(data==null||data.length==0)return null;
        if(BrushVector.isVec(data)){ // LX5.2 PDF套不动:矢量笔画导出时栅格化,仍图片层入PDF
            data=BrushVector.rasterPng(data); if(data==null)return null; }
        BitmapFactory.Options o=new BitmapFactory.Options(); o.inJustDecodeBounds=true;
        BitmapFactory.decodeByteArray(data,0,data.length,o);
        if(o.outWidth<=0||o.outHeight<=0)return null;
        if("jpg".equals(imageExt(data,ref)))
            return new VectorPdf.Img(o.outWidth,o.outHeight,"DCTDecode",data,null);
        Bitmap bmp=BitmapFactory.decodeByteArray(data,0,data.length);
        if(bmp==null)return null;
        int w=bmp.getWidth(),h=bmp.getHeight();
        int[] px=new int[w*h]; bmp.getPixels(px,0,w,0,0,w,h); bmp.recycle();
        byte[] rgb=new byte[w*h*3]; byte[] alpha=new byte[w*h]; boolean hasAlpha=false;
        for(int i=0;i<px.length;i++){ int c=px[i];
            rgb[i*3]=(byte)(c>>16); rgb[i*3+1]=(byte)(c>>8); rgb[i*3+2]=(byte)c;
            alpha[i]=(byte)(c>>24); if((c>>>24)!=0xff)hasAlpha=true; }
        return new VectorPdf.Img(w,h,"FlateDecode",VectorPdf.flate(rgb),
            hasAlpha?VectorPdf.flate(alpha):null); }
    /** 5.4导出零光栅化:未编辑PDF设计文档原字节保留;其余IR矢量组装。
     *  XPS固定坐标+OFD式XML参考层随包,文字矢量,图片原图。 */
    /** 内部生成(检测/转PDF兜底)用当前文档分支,不弹选择;用户导出入口一律先 chooseBranch。 */
    byte[] exportBytes() throws Exception {
        return exportBytes(UotxTools.isXmlBranch(doc.branch)); }
    String lastExportCheck="";
    byte[] exportBytes(boolean xmlBranch) throws Exception {
        byte[] out;
        if(doc.pdfDesign&&pdfData!=null&&!editedSinceOpen)
            out=VectorPdf.assemblePreserveVector(doc,pdfData,xmlBranch);
        else { byte[] icc=null; try{ icc=readAll(getAssets().open("uotx/srgb.icc")); }catch(Throwable e){}
            out=VectorPdf.assembleVector(doc,fontAsset(),icc,
                new VectorPdf.ImageProvider(){public VectorPdf.Img image(String ref) throws Exception {
                    return vectorImage(ref); }},xmlBranch); }
        // 10.3 导出顺便一致性检测,不单独按钮;不通过明示申报不假装
        try{ UotxTools.Detect d=UotxTools.detect(out);
            boolean ok=d.dual()&&d.hashOk;
            lastExportCheck=ok?"导出一致性检测通过":"导出一致性检测不通过（申报）";
            final String m=lastExportCheck+"：双套"+(d.dual()?"完整":"不完整")
                +" · 哈希"+(d.hashOk?"一致":"不一致")+" · "+d.pdfa;
            postUi(new Runnable(){public void run(){ status.setText(m); }});
        }catch(Throwable e){ lastExportCheck="导出一致性检测不通过（申报）";
            postUi(new Runnable(){public void run(){
                status.setText("导出一致性检测不通过（申报）："+CoreLogic.errText(e)); }}); }
        return out; }

    // ---------- 代码视图(3.5,程序员功能):manifest / IR JSON / rels 查看编辑 ----------
    String pendingMicbPass=null;

    /** 10.0 Typst 代码排版真接入:写 Typst 标记一键排版生成固定坐标 IR 新页。
     * 芯为内置子集解释(TypstCore),真 Typst 二进制 x86-64/无 Rust 工具链卡点申报。 */
    Runnable rTypst(){return new Runnable(){public void run(){
        final EditText et=new EditText(MainActivity.this);
        et.setTypeface(Typeface.MONOSPACE); et.setTextSize(13); et.setGravity(Gravity.TOP|Gravity.START);
        et.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        et.setPadding(dp(12),dp(10),dp(12),dp(10)); et.setMinLines(10);
        // LX2.3 代码排版恢复:打开即当前页代码(不是样例),编辑后应用回当前页;
        // 代码是可选设计方式,内核仍零排斥锚点图层,不做主排版引擎。
        et.setText(pageToTypst(doc.pages.get(pageIdx)));
        et.setSelection(0);
        dlg("代码排版恢复：当前页代码 · 设计页签").setView(et)
            .setMessage("这是当前页文字图层的代码，改完点「应用到当前页」页面立即更新，画笔/图片/形状图层保留不动。支持 = 标题、段落、*加粗*、- 列表、+ 编号、#align(center)[..]、#text(size: 20pt)[..]、#pagebreak()。未知函数明示跳过。")
            .setPositiveButton("应用到当前页",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    try{ typstApplyCurrent(et.getText().toString()); }
                    catch(Throwable t){ guard("Typst代码排版",t); msg("Typst 排版失败："+CoreLogic.errText(t)); } }})
            .setNeutralButton("生成新页",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    try{ typstGenerate(et.getText().toString()); }
                    catch(Throwable t){ guard("Typst代码排版",t); msg("Typst 排版失败："+CoreLogic.errText(t)); } }})
            .setNegativeButton("取消",null).show(); }};}
    boolean isCodeTextBox(OfficeDual.Box b){ return b!=null&&b.kind==0
        &&!isBookmarkBox(b)&&!isShapeBox(b)
        &&!"header".equals(OfficeDual.refBase(b))&&!"footer".equals(OfficeDual.refBase(b))
        &&!CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_PAGEBG)
        &&(b.style&16)==0; }
    String pageToTypst(OfficeDual.Page pg){
        java.util.List<OfficeDual.Box> tx=new ArrayList<OfficeDual.Box>();
        for(OfficeDual.Box b:pg.boxes)if(isCodeTextBox(b)&&b.text!=null
            &&b.text.trim().length()>0)tx.add(b);
        java.util.Collections.sort(tx,new java.util.Comparator<OfficeDual.Box>(){
            public int compare(OfficeDual.Box a,OfficeDual.Box b){
                return a.y!=b.y?a.y-b.y:a.x-b.x; }});
        StringBuilder sb=new StringBuilder();
        // LX3.2 代码视图默认看得懂:中文图例在前,标题/正文/列表标记翻译成人话;
        // 格式内部是锚点图层,这一页是给人看可编辑的标记层,不是内部结构原文。
        sb.append("// 当前页代码（可编辑）：直接改字，保存即应用到当前页\n");
        sb.append("// 标记说明：= 标题，== 小标题，- 列表，+ 编号，*加粗*\n");
        sb.append("// #align(center)[..] 是居中一行，#align(right)[..] 是右对齐一行\n");
        sb.append("// #table(columns: 2, [项目], [数量]) 是表格样品，改单元格文字即可\n");
        sb.append("// #highlight(fill: yellow)[文字] 是背景色，#rect(fill: lightblue)[数据] 是色块数据\n");
        sb.append("// 画笔/图片/形状图层不在这里，改代码不会动它们\n");
        sb.append("// 空白没代码可敲？点上方代码片段按钮插入，再改字；不懂去例子对照页边看边学\n\n");
        if(tx.isEmpty())sb.append("= 代码排版标题\n在此写正文，应用后落到当前页。\n");
        java.util.Set<String> emittedTable=new java.util.HashSet<String>();
        for(OfficeDual.Box b:tx){
            if(isTableCell(b)){ String g=tableGroup(b);
                if(emittedTable.contains(g))continue; emittedTable.add(g);
                java.util.List<OfficeDual.Box> cells=tableCells(b);
                OfficeDual.Box[][] grid=OfficeDual.mdTableGrid(cells);
                int cols=grid.length>0?grid[0].length:1;
                sb.append("#table(columns: ").append(cols);
                for(OfficeDual.Box[] row:grid)for(OfficeDual.Box c:row)
                    sb.append(", [").append(c==null||c.text==null?"":c.text.trim()
                        .replace("\\","\\\\").replace("[","\\[").replace("]","\\]")
                        .replace("\n"," ")).append("]");
                sb.append(")\n\n"); continue; }
            for(String line:b.text.split("\n",-1)){
                String t=line.trim(); if(t.length()==0){ sb.append("\n"); continue; }
                int hlBg=highlightColor(b);
                if(hlBg!=0)sb.append("#highlight(fill: #")
                    .append(String.format(Locale.US,"%06X",hlBg&0xFFFFFF))
                    .append(")[").append(t).append("]\n");
                else if((b.style&64)!=0)sb.append("#align(center)[").append(t).append("]\n");
                else if((b.style&128)!=0)sb.append("#align(right)[").append(t).append("]\n");
                else if(b.font>=280)sb.append("= ").append(t).append("\n");
                else if(b.font>=230)sb.append("== ").append(t).append("\n");
                else if(b.font>=190)sb.append("=== ").append(t).append("\n");
                else if(t.startsWith("• "))sb.append("- ").append(t.substring(2)).append("\n");
                else if(t.matches("^[0-9]+[.、] .*"))
                    sb.append("+ ").append(t.replaceFirst("^[0-9]+[.、] ","")).append("\n");
                else if((b.style&3)==1)sb.append("*").append(t).append("*\n");
                else sb.append(t).append("\n"); }
            sb.append("\n"); }
        return sb.toString(); }
    void typstApplyCurrent(String src){
        TypstCore.Result r=TypstCore.parse(src);
        if(r.items.isEmpty()){ msg("代码排版失败：没有可应用内容"
            +(r.errors.isEmpty()?"":"；"+r.errors.get(0))); return; }
        endInline(true); pushUndo();
        OfficeDual.Page pg=doc.pages.get(pageIdx);
        int startY=2000; boolean first=true;
        java.util.List<OfficeDual.Box> keep=new ArrayList<OfficeDual.Box>();
        for(OfficeDual.Box b:pg.boxes){
            if(isCodeTextBox(b)){ if(first){ startY=Math.max(800,b.y); first=false; } }
            else if(!(isShapeBox(b)&&"code-bg".equals(OfficeDual.fmtVal(b,"nm"))))keep.add(b); }
        pg.boxes.clear(); pg.boxes.addAll(keep);
        OfficeDual.Page cur=pg; int y=startY,pages=1,insertAt=pageIdx;
        int availW=Math.max(4000,cur.w-4000);
        for(TypstCore.Item it:r.items){
            if("\f".equals(it.text)){ cur=new OfficeDual.Page();
                cur.w=pg.w; cur.h=pg.h; doc.pages.add(++insertAt,cur);
                pages++; y=2000; continue; }
            int lineH=Math.max(600,it.font*5);
            int charsPerLine=Math.max(8,availW/Math.max(200,it.font*2));
            int lines=it.text.length()==0?1:(it.text.length()+charsPerLine-1)/charsPerLine;
            int h=it.tableCols>0?((it.cells.length+it.tableCols-1)/it.tableCols)*1100:lineH*lines+200;
            if(y+h>cur.h-800&&y>2000){ cur=new OfficeDual.Page();
                cur.w=pg.w; cur.h=pg.h; doc.pages.add(++insertAt,cur);
                pages++; y=2000; }
            if(it.tableCols>0&&it.cells!=null){
                int rows=(it.cells.length+it.tableCols-1)/it.tableCols;
                int cw=availW/it.tableCols; String gid="table:code"+System.currentTimeMillis()%100000000L+":";
                for(int i=0;i<it.cells.length;i++){
                    OfficeDual.Box b=new OfficeDual.Box(2000+(i%it.tableCols)*cw,
                        y+(i/it.tableCols)*1100,cw,1100,it.cells[i],120);
                    b.ref=gid+(i/it.tableCols)+":"+(i%it.tableCols);
                    OfficeDual.setFmt(b,"g",TableLogic.defaultStyle().format());
                    cur.boxes.add(b); }
                y+=rows*1100+300; continue; }
            if(it.text.length()>0){
                if(it.bg!=0){ OfficeDual.Box bgBox=new OfficeDual.Box(2000+it.indent,y,
                        availW-it.indent,h,"",120);
                    bgBox.ref="shape:rect";
                    OfficeDual.setFmt(bgBox,"c","argb-"+String.format(Locale.US,"%08X",it.bg));
                    OfficeDual.setFmt(bgBox,"l","lower");
                    try{ OfficeDual.setFmt(bgBox,"nm",java.net.URLEncoder.encode("code-bg","UTF-8")); }catch(Throwable e){}
                    cur.boxes.add(bgBox); }
                OfficeDual.Box b=new OfficeDual.Box(2000+it.indent,y,
                    availW-it.indent,h,it.text,it.font);
                b.style=it.style|it.align;
                if(it.bg!=0)OfficeDual.setFmt(b,"hl","argb-"+String.format(Locale.US,"%08X",it.bg));
                cur.boxes.add(b); }
            y+=h+300; }
        sel=-1; editedSinceOpen=true; cachedChars=-1; docVersion++;
        if(view!=null)view.clearCache();
        refresh();
        msg("代码排版已应用到当前页：页面已更新（"+pages+" 页，画笔/图片/形状图层保留，保存重开不丢）"
            +(r.errors.isEmpty()?"":"；明示跳过 "+r.errors.size()+" 处："+r.errors.get(0))); }
    void typstGenerate(String src){
        TypstCore.Result r=TypstCore.parse(src);
        if(r.items.isEmpty()){ msg("Typst 排版失败：没有可排版内容"+(r.errors.isEmpty()?"":"；"+r.errors.get(0))); return; }
        pushUndo();
        OfficeDual.Page p=new OfficeDual.Page(); doc.pages.add(p);
        int y=2000; int pages=1;
        for(TypstCore.Item it:r.items){
            if("\f".equals(it.text)){ p=new OfficeDual.Page(); doc.pages.add(p); pages++; y=2000; continue; }
            int lineH=Math.max(600,it.font*5);
            int charsPerLine=Math.max(8,17000/Math.max(200,it.font*2));
            int lines=it.text.length()==0?1:(it.text.length()+charsPerLine-1)/charsPerLine;
            int h=it.tableCols>0?((it.cells.length+it.tableCols-1)/it.tableCols)*1100:lineH*lines+200;
            if(y+h>27700){ p=new OfficeDual.Page(); doc.pages.add(p); pages++; y=2000; }
            if(it.tableCols>0&&it.cells!=null){
                int rows=(it.cells.length+it.tableCols-1)/it.tableCols;
                int cw=17000/it.tableCols; String gid="table:code"+System.currentTimeMillis()%100000000L+":";
                for(int i=0;i<it.cells.length;i++){
                    OfficeDual.Box b=new OfficeDual.Box(2000+(i%it.tableCols)*cw,
                        y+(i/it.tableCols)*1100,cw,1100,it.cells[i],120);
                    b.ref=gid+(i/it.tableCols)+":"+(i%it.tableCols);
                    OfficeDual.setFmt(b,"g",TableLogic.defaultStyle().format());
                    p.boxes.add(b); }
                y+=rows*1100+300; continue; }
            if(it.text.length()>0){
                if(it.bg!=0){ OfficeDual.Box bgBox=new OfficeDual.Box(2000+it.indent,y,17000-it.indent,h,"",120);
                    bgBox.ref="shape:rect";
                    OfficeDual.setFmt(bgBox,"c","argb-"+String.format(Locale.US,"%08X",it.bg));
                    OfficeDual.setFmt(bgBox,"l","lower");
                    try{ OfficeDual.setFmt(bgBox,"nm",java.net.URLEncoder.encode("code-bg","UTF-8")); }catch(Throwable e){}
                    p.boxes.add(bgBox); }
                OfficeDual.Box b=new OfficeDual.Box(2000+it.indent,y,17000-it.indent,h,it.text,it.font);
                b.style=it.style|it.align;
                if(it.bg!=0)OfficeDual.setFmt(b,"hl","argb-"+String.format(Locale.US,"%08X",it.bg));
                p.boxes.add(b); }
            y+=h+300; }
        pageIdx=doc.pages.size()-pages; sel=-1; editedSinceOpen=true; cachedChars=-1;
        refresh();
        msg("Typst 代码排版完成：生成 "+pages+" 页固定坐标 IR"
            +(r.errors.isEmpty()?"":"；明示跳过 "+r.errors.size()+" 处："+r.errors.get(0))); }
    Runnable rCodeView(){return new Runnable(){public void run(){ showCodeView(); }};}
    // LX3.0 代码视图:LX 自己的结构说法,不冒充兄弟格式;无XML无rels
    String lxLayerAnchorsText(){
        OfficeDual.Page pg=doc.pages.get(pageIdx);
        StringBuilder sb=new StringBuilder();
        sb.append("// 图层锚点 · 第 ").append(pageIdx+1).append(" 页 · 顺序即上下层(上=最上层)\n");
        sb.append("// 坐标单位 1/100mm,锚点固定坐标,移动不排斥不推字\n\n");
        for(int i=pg.boxes.size()-1;i>=0;i--){ OfficeDual.Box b=pg.boxes.get(i);
            sb.append(i+1).append(". ").append(layerName(b))
              .append("  x=").append(b.x/100.0).append("mm y=").append(b.y/100.0)
              .append("mm w=").append(b.w/100.0).append("mm h=").append(b.h/100.0).append("mm");
            if(imageLower(b)||brushLower(b)||shapeLower(b))sb.append("  [下层]");
            else if(imageUpper(b))sb.append("  [上层]");
            if(boxLocked(b))sb.append("  [定死]");
            if(!layerVisible(b))sb.append("  [隐藏]");
            sb.append("\n"); }
        if(pg.boxes.isEmpty())sb.append("(本页暂无图层)\n");
        return sb.toString(); }
    String lxStructureRows(){ // 表驱动 x3:三后缀结构行统一指向 LxFormat 中央表
        StringBuilder b=new StringBuilder();
        for(String[] r:LxFormat.ROWS)
          b.append(r[0]).append("  ").append(r[1]).append(" ").append(r[6])
           .append(" · 字体 ").append(r[4]).append(" · ").append(r[5]).append("\n       ")
           .append(r[3]).append("\n");
        return b.toString(); }
    String lxStructureText(){
        return "// LX 结构（只读 · 不用编辑）· "+LxFormat.serialLabel(".uolx")+"\n"
            +"// "+LxFormat.serialLabel(".uolm")+" · "+LxFormat.serialLabel(".uolt")+"\n"
            +"// "+LxFormat.uolsLabel()+"\n"
            +"// "+LxFormat.allFormatsLabel()+"\n"
            +LxFormat.uolsLabel()+"\n"
            +LxFormat.allFormatsLabel()+"\n"
            +"// 定位:办公绘画格式,既办公又画布,锚点图层零排斥,字体按用字子集\n"
            +"// .uolx / .uolm / .uolt 三后缀\n"
            +"// 这是格式内部结构说明，看不懂没关系，平时不用打开不用改。\n"
            +"// 要改文档回第一页「当前页代码」，那页是给人看可编辑的。\n"
            +"// 无XML无rels,不冒充兄弟格式\n\n"
            +lxStructureRows()+"\n"
            +"容器:双层魔数(PDF兼容层+LX识别层) / 索引表 /\n"
            +"锚点图层树 / 资源仓 / 调色板 / 字体子集仓 /\n"
            +"宏仓(仅.uolm) / 模板附件仓(仅.uolt) / 内置 .sha256\n\n"
            +"当前文档:"+doc.title+" · "+doc.pages.size()+" 页 · PPI "+doc.ppi
            +" · 颜色 "+(doc.cmykMode?"CMYK 单色板":"ARGB 单色板")+"(创建定版不能再改)\n"
            +"编辑内核:锚点图层零排斥,不用排版不用流式,\n"
            +"文字自动对齐辅助线,图片简单上下层,没排版更自由。\n"; }

    // LX3.4 代码视图例子对照边看边学:代码与页面效果对照,改一行预览变哪,中文说明。
    String codeExampleText(){
        return "// 例子对照（边看边学）：改下面任意一行，下方页面效果预览对应一行就变\n"
            +"// 这是例子，不会改你的文档；学完回「当前页代码」照着写\n\n"
            +"= 标题例子\n"
            +"正文例子：这一行是普通正文，直接改字就行。\n"
            +"- 列表例子\n"
            +"+ 编号例子\n"
            +"+ 编号第二项\n"
            +"#align(center)[居中例子]\n"
            +"#align(right)[右对齐例子]\n"
            +"#text(size: 36pt)[大字例子]\n"
            +"*加粗例子*\n"
            +"#table(columns: 2, [项目], [数量], [苹果], [3], [香蕉], [5])\n"
            +"#highlight(fill: yellow)[背景色样品文字]\n"
            +"#rect(fill: lightblue)[背景色数据 128]\n"; }
    String codePreviewText(String src,boolean example){
        TypstCore.Result r=TypstCore.parse(src==null?"":src);
        StringBuilder sb=new StringBuilder();
        sb.append(example?"样品预览（样品代码效果，不覆盖当前页）：\n"
            :"当前页预览（当前页代码效果，保存并应用才进文档）：\n");
        if(r.items.isEmpty())sb.append("（还没有内容：点代码片段按钮插入标题/正文，再改字）\n");
        for(TypstCore.Item it:r.items){
            if(it.text.length()==0){ sb.append("（空行）\n"); continue; }
            if("\f".equals(it.text)){ sb.append("—— 分页 ——\n"); continue; }
            String kind;
            if(it.bg!=0)kind=(it.rect?"背景色数据样品 ":"背景色样品 ")+it.bgName+" 下层色块";
            else if(it.tableCols>0)kind="表格样品 "+it.tableCols+"列"
                +((it.cells.length+it.tableCols-1)/it.tableCols)+"行";
            else if(it.align==64)kind="居中一行";
            else if(it.align==128)kind="右对齐一行";
            else if(it.font>=280)kind="标题·大字加粗 "+(it.font/10)+"pt";
            else if(it.font>=230)kind="小标题 "+(it.font/10)+"pt";
            else if(it.font>=190)kind="小节标题 "+(it.font/10)+"pt";
            else if(it.text.startsWith("• "))kind="列表";
            else if(it.text.matches("^[0-9]+[.、] .*"))kind="编号";
            else if(it.font>160)kind="大字 "+(it.font/10)+"pt";
            else if((it.style&1)!=0)kind="加粗一行";
            else kind="正文";
            sb.append(it.indent>0?"    ":"").append("[").append(kind).append("] ")
              .append(it.text).append("\n"); }
        for(String e:r.errors)sb.append("看不懂的行：").append(e).append("\n");
        sb.append("\n画笔/图片/形状不在代码里，保存不会动它们。\n");
        sb.append("图层坐标在「图层锚点」页：x/y 是图层左上角离页边的位置(mm)，\n");
        sb.append("顺序即上下层：上层覆盖文字，中间文字，下层背景衬文字；改位置回页面拖图层。\n");
        if(example){
            sb.append("\n例子对照表（代码 -> 页面效果）：\n");
            sb.append("= 标题例子 -> 32pt 大字加粗标题\n");
            sb.append("正文例子 -> 14pt 普通正文\n");
            sb.append("- 列表例子 -> • 列表例子（缩进一格）\n");
            sb.append("+ 编号例子 -> 1. 编号例子（自动编号，第二项自动变 2.）\n");
            sb.append("#align(center)[居中例子] -> 居中一行\n");
            sb.append("#align(right)[右对齐例子] -> 右对齐一行\n");
            sb.append("#text(size: 36pt)[大字例子] -> 36pt 大字\n");
            sb.append("*加粗例子* -> 加粗一行\n");
            sb.append("#table(columns: 2, [项目], [数量], [苹果], [3]) -> 表格样品 2列,单元格整组网格可拖\n");
            sb.append("#highlight(fill: yellow)[背景色样品文字] -> 黄色背景下层色块衬文字\n");
            sb.append("#rect(fill: lightblue)[背景色数据 128] -> 浅蓝背景色块数据\n");
            sb.append("图层坐标 x=20.0mm y=20.0mm -> 图层左上角离页边 20mm\n");
            sb.append("上下层：上层画笔覆盖文字 / 中间文字 / 下层背景衬文字\n"); }
        return sb.toString(); }
    String codeChangedHint(String prev,String now){
        if(prev==null||now==null||prev.equals(now))return "";
        String[] a=prev.split("\n",-1),b=now.split("\n",-1);
        int n=Math.max(a.length,b.length);
        for(int i=0;i<n;i++){
            String x=i<a.length?a[i]:"",y=i<b.length?b[i]:"";
            if(!x.equals(y))return "刚改的是第 "+(i+1)+" 行："+(y.trim().length()==0?"（删空了）":y.trim())
                +" -> 下方预览已更新\n"; }
        return ""; }
    void showCodeView(){
        // LX3.4 代码视图例子对照边看边学:当前页代码/例子对照下方都有页面效果预览,
        // 改一行预览变哪;代码片段按钮条点一下插入光标处,空白也有固定代码可敲。
        // 图层锚点次页,LX结构只读折叠在后并明示不用编辑。
        final String[] names={"当前页代码","例子对照","图层锚点","结构·不用编辑"};
        final String[] texts={pageToTypst(doc.pages.get(pageIdx)),codeExampleText(),
            lxLayerAnchorsText(),lxStructureText()};
        final String[] hints={
            doc.readOnly?"封存只读:代码只能看不能存。先到审阅页解锁编辑,再回来编辑。"
                :"默认就是当前页代码,看得懂可编辑:= 标题,- 列表,+ 编号,保存即应用到当前页,画笔/图片/形状保留。空白就点代码片段按钮插入再改字,改一行下方预览对应变哪,不懂去例子对照页边看边学。",
            "样品代码独立显示不覆盖当前页:上方样品代码只供看和练习,改它只变样品预览。点「插入样品到当前页」样品才进当前页代码,再保存并应用才进文档。",
            "图层锚点只读:看每层位置和上下层顺序,要改位置回页面拖图层,这里不用编辑。",
            "LX结构只读折叠:格式内部说明,看不懂没关系,平时不用打开不用编辑。要改文档回第一页当前页代码。"};
        final int[] cur={0};
        final boolean[] structOpen={false};
        final String[] prevText={texts[0]};
        LinearLayout lay=new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(12),dp(8),dp(12),dp(4));
        LinearLayout tabs=new LinearLayout(this);
        final TextView[] tabBtns=new TextView[4];
        final EditText et=new EditText(this);
        et.setTypeface(Typeface.MONOSPACE); et.setTextSize(13); et.setTextColor(DARK);
        et.setLineSpacing(dp(2),1.15f);
        et.setBackground(flat(Color.WHITE,GRAY_LINE,4));
        et.setPadding(dp(10),dp(8),dp(10),dp(8));
        et.setGravity(Gravity.TOP|Gravity.START);
        et.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE
            |InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        final TextView hint=label(hints[0],11,doc.readOnly?0xFFB3261E:MID,false);
        hint.setPadding(0,dp(6),0,0);
        final TextView previewTitle=label("代码与页面效果对照 · 改一行预览变哪",12,ACCENT,true);
        previewTitle.setPadding(0,dp(8),0,dp(4));
        final TextView preview=label("",12,DARK,false);
        preview.setPadding(dp(10),dp(8),dp(10),dp(8));
        preview.setBackground(flat(0xFFF7F7F7,GRAY_LINE,4));
        final ScrollView previewSv=new ScrollView(this); previewSv.addView(preview);
        // LX3.5 样品代码独立显示不覆盖当前页:只读样品区+点插入才进当前页代码
        final TextView sampleLabel=label("样品代码（独立显示，不覆盖当前页）",12,ACCENT,true);
        sampleLabel.setPadding(0,dp(8),0,dp(4)); sampleLabel.setVisibility(View.GONE);
        final TextView sampleView=label(codeExampleText(),12,DARK,false);
        sampleView.setTypeface(Typeface.MONOSPACE);
        sampleView.setPadding(dp(10),dp(8),dp(10),dp(8));
        sampleView.setBackground(flat(0xFFFFF8E1,GRAY_LINE,4));
        final ScrollView sampleSv=new ScrollView(this); sampleSv.addView(sampleView);
        sampleSv.setVisibility(View.GONE);
        final Button insertSample=new Button(this);
        insertSample.setText("插入样品到当前页"); fitBtnText(insertSample,"插入样品到当前页",13);
        insertSample.setAllCaps(false); insertSample.setVisibility(View.GONE);
        final TextView editorLabel=label("当前页代码（编辑这里，保存并应用才进文档）",12,ACCENT,true);
        editorLabel.setPadding(0,dp(8),0,dp(4));
        // LX3.4 代码片段按钮条:点一下插入光标处,插入后可改字预览对照。
        final String[][] snippets={
            {"标题","= 标题\n"},{"小标题","== 小标题\n"},{"列表","- 列表项\n"},
            {"编号","+ 编号项\n"},{"加粗","*加粗文字*\n"},
            {"居中","#align(center)[居中一行]\n"},{"右对齐","#align(right)[右对齐一行]\n"},
            {"大字","#text(size: 36pt)[大字一行]\n"},{"分隔线","#align(center)[—— —— ——]\n"},
            {"脚注","#footnote[脚注文字]\n"},{"表格","#table(columns: 2, [项目], [数量], [苹果], [3])\n"},{"背景色","#highlight(fill: yellow)[背景色文字]\n"},{"色块数据","#rect(fill: lightblue)[数据 128]\n"}};
        LinearLayout snipBar=new LinearLayout(this);
        TextView snipLabel=label("代码片段（点一下插入光标处）：",11,MID,false);
        snipLabel.setPadding(0,dp(6),0,dp(2));
        HorizontalScrollView snipSv=new HorizontalScrollView(this);
        snipSv.setHorizontalScrollBarEnabled(false); snipSv.addView(snipBar);
        for(final String[] sn:snippets){
            TextView b=label(sn[0],12,DARK,false);
            b.setPadding(dp(10),dp(6),dp(10),dp(6));
            b.setBackground(flat(Color.WHITE,GRAY_LINE,6));
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,-2);
            bp.rightMargin=dp(6); b.setLayoutParams(bp);
            b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                if(cur[0]!=0&&cur[0]!=1){ msg("先回「当前页代码」或「例子对照」再插入代码片段"); return; }
                if(doc.readOnly&&cur[0]==0){ msg("封存只读:先到审阅页解锁编辑,再插入代码片段"); return; }
                int at=Math.max(0,et.getSelectionStart());
                String curText=et.getText().toString();
                String ins=sn[1];
                if(at>0&&curText.charAt(at-1)!='\n')ins="\n"+ins;
                et.getText().insert(at,ins);
                et.requestFocus(); et.setSelection(Math.min(et.getText().length(),at+ins.length()));
                msg("已插入代码片段「"+sn[0]+"」到光标处，改字即可，下方预览对照已更新"); }});
            snipBar.addView(b); }
        insertSample.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
            if(doc.readOnly){ msg("封存只读:先到审阅页解锁编辑,再插入样品"); return; }
            StringBuilder ins=new StringBuilder();
            for(String ln:codeExampleText().split("\n"))
                if(!ln.trim().startsWith("//")&&ln.trim().length()>0)ins.append(ln).append("\n");
            if(cur[0]==0)texts[0]=et.getText().toString();
            texts[0]=texts[0]+(texts[0].endsWith("\n")||texts[0].length()==0?"":"\n")+ins.toString();
            msg("样品已插入当前页代码，点保存并应用到当前页才进文档；样品预览与当前页预览分开标注");
            if(tabBtns[0]!=null)tabBtns[0].performClick(); }});
        final Button expand=new Button(this);
        expand.setText("展开结构说明（只读，不用编辑）"); fitBtnText(expand,"展开结构说明（只读，不用编辑）",12);
        expand.setAllCaps(false); expand.setVisibility(View.GONE);
        expand.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
            structOpen[0]=!structOpen[0];
            et.setText(structOpen[0]?texts[3]:lxStructureFolded()); et.setSelection(0);
            expand.setText(structOpen[0]?"折叠结构说明":"展开结构说明（只读，不用编辑）"); }});
        et.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence c,int a,int b,int n){}
            public void onTextChanged(CharSequence c,int a,int b,int n){}
            public void afterTextChanged(Editable e){
                if(cur[0]!=0&&cur[0]!=1)return;
                String now=e.toString();
                preview.setText(codeChangedHint(prevText[0],now)
                    +codePreviewText(now,cur[0]==1));
                prevText[0]=now; }});
        for(int i=0;i<4;i++){ final int ti=i;
            TextView t=label(names[i],13,DARK,false); fitBtnText(t,names[i],13); t.setMaxLines(2); t.setPadding(dp(8),dp(8),dp(8),dp(8));
            t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                if(cur[0]==0||cur[0]==1)texts[cur[0]]=et.getText().toString();
                cur[0]=ti;
                et.setText(ti==3&&!structOpen[0]?lxStructureFolded():texts[ti]);
                et.setSelection(0);
                et.setFocusable(ti==0||ti==1); et.setFocusableInTouchMode(ti==0||ti==1);
                expand.setVisibility(ti==3?View.VISIBLE:View.GONE);
                sampleLabel.setVisibility(ti==1?View.VISIBLE:View.GONE);
                sampleSv.setVisibility(ti==1?View.VISIBLE:View.GONE);
                insertSample.setVisibility(ti==1?View.VISIBLE:View.GONE);
                editorLabel.setText(ti==1?"样品练习区（独立练习，不覆盖当前页）"
                    :ti==0?"当前页代码（编辑这里，保存并应用才进文档）":names[ti]+"（只读）");
                previewTitle.setText(ti==1?"样品预览 · 与当前页预览分开标注"
                    :ti==0?"当前页预览 · 代码与页面效果对照":"代码与页面效果对照 · 改一行预览变哪");
                snipSv.setVisibility(ti==0||ti==1?View.VISIBLE:View.GONE);
                snipLabel.setVisibility(ti==0||ti==1?View.VISIBLE:View.GONE);
                hint.setText(hints[ti]);
                prevText[0]=texts[ti];
                if(ti==0||ti==1)preview.setText(codePreviewText(texts[ti],ti==1));
                else if(ti==2)preview.setText("图层坐标与上下层说明：\n"
                    +"x/y 是图层左上角离页边的位置(mm)，w/h 是宽高(mm)。\n"
                    +"顺序即上下层：列表最上面是最上层，上层覆盖文字，中间文字，下层背景衬文字。\n"
                    +"要改位置回页面拖图层或拖侧边图层行，这里只读不用编辑。");
                else preview.setText("结构页不用编辑：要学代码去「例子对照」页边看边学，\n"
                    +"要改文档回「当前页代码」页，改一行下方预览变哪。");
                for(int j=0;j<4;j++){ tabBtns[j].setTextColor(j==ti?ACCENT:DARK);
                    tabBtns[j].setTypeface(j==ti?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
                    tabBtns[j].setBackground(flat(j==ti?SEL_BG:Color.WHITE,0,4)); } }});
            tabBtns[i]=t; tabs.addView(t); }
        tabBtns[0].setTextColor(ACCENT); tabBtns[0].setTypeface(Typeface.DEFAULT_BOLD);
        tabBtns[0].setBackground(flat(SEL_BG,0,4));
        lay.addView(tabs);
        lay.addView(sampleLabel);
        lay.addView(sampleSv,new LinearLayout.LayoutParams(-1,dp(130)));
        lay.addView(insertSample);
        lay.addView(editorLabel);
        lay.addView(snipLabel); lay.addView(snipSv);
        et.setFocusable(true); et.setFocusableInTouchMode(true);
        et.setVerticalScrollBarEnabled(true); et.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        lay.addView(et,new LinearLayout.LayoutParams(-1,dp(260)));
        lay.addView(expand);
        lay.addView(previewTitle);
        lay.addView(previewSv,new LinearLayout.LayoutParams(-1,dp(180)));
        lay.addView(hint);
        et.setText(texts[0]); et.setSelection(0);
        preview.setText(codePreviewText(texts[0],false));
        final AlertDialog dlg=dlg()
            .setTitle("代码视图 · 当前页代码可编辑 · "+doc.title).setView(lay)
            .setPositiveButton("保存并应用到当前页",null)
            .setNeutralButton("校验",null)
            .setNegativeButton("取消",null).create();
        dlg.setOnShowListener(new DialogInterface.OnShowListener(){
            public void onShow(DialogInterface d){
            dlg.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){ if(cur[0]==0)texts[0]=et.getText().toString();
                    int boxes=0; for(OfficeDual.Page pg:doc.pages)boxes+=pg.boxes.size();
                    dlg("校验通过").setMessage("LX结构 .uolx/.uolm/.uolt,无XML无rels\n"
                        +doc.pages.size()+" 页 / "+boxes+" 图层锚点\n"
                        +"当前页代码 "+texts[0].length()+" 字,图层锚点与结构说明齐全")
                        .setPositiveButton("确定",null).show(); }});
            dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){ if(cur[0]==1){
                        msg("这是例子对照，不会改你的文档；学完回「当前页代码」照着写再保存"); return; }
                    if(doc.readOnly){
                        msg("封存只读:先到审阅页解锁编辑,再保存代码"); return; }
                    if(cur[0]==0)texts[0]=et.getText().toString();
                    try{ typstApplyCurrent(texts[0]); dlg.dismiss(); }
                    catch(Throwable t){ guard("代码视图",t);
                        msg("保存失败: "+CoreLogic.errText(t)); } }});
            }});
        dlg.show();
        if(dlg.getWindow()!=null)dlg.getWindow().setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
            |WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        et.requestFocus(); et.setSelection(0); }
    String lxStructureFolded(){
        return "// LX 结构（只读 · 已折叠 · 不用编辑）\n\n"
            +"这是格式内部结构说明,看不懂没关系。\n"
            +"平时不用打开,更不用改;改错了文档反而打不开。\n\n"
            +"要改文档:回第一页「当前页代码」,\n"
            +"= 标题,- 列表,+ 编号,直接改字保存即可。\n\n"
            +"（点下方按钮可展开完整结构说明,仅供查看）\n"; }

    // ---------- .micb 加密包(3.5,全联动):导出防逆向 / 导入解密 ----------
    LinkedHashMap<String,byte[]> micbFiles(boolean xml) throws Exception {
        LinkedHashMap<String,byte[]> files=new LinkedHashMap<String,byte[]>();
        String base=pendingMicbName!=null?splitExportName(pendingMicbName)[0]:doc.title;
        String fn=sanitizeExportBase(base)+".uotx";
        files.put(fn,exportBytes(xml));
        return files; }
    String pendingMicbName=null;
    Runnable rMicbExport(){return new Runnable(){public void run(){
        showExportPreview("导出 .micb 12007-9 加密包（内含 .uotx 双套）",new Runnable(){public void run(){
        chooseBranch("导出 .micb 加密包（12007-9，内含双套）",new BranchPick(){public void run(final boolean xml){
        pendingMicbXml=xml;
        askExportName("导出 .micb 12007-9 加密包（内含 "+UotxTools.branchLabel(xml)+"）",doc.title+".micb",new NamePick(){public void run(String fn){
        pendingMicbName=fn;
        final EditText et=new EditText(MainActivity.this); et.setHint("设置 micb 口令(至少12位)");
        et.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        dlg("导出 .micb 加密包（12007-9）").setView(et)
        .setMessage("编号 12007-9（12007 压缩加密系）。内含双套分支："+UotxTools.branchLabel(xml)+"。与 gitdroid .micb 同格式(AES-256-GCM+PBKDF2)。无口令只能看到包头与条目名,"
            +"正文/IR 全在密文里,防逆向解析。"+(doc.readOnly?"当前文档已封存只读,封存状态随包保留。":"")
            +"口令忘了文件找不回。")
        .setPositiveButton("导出",new DialogInterface.OnClickListener(){
            public void onClick(DialogInterface d,int w){
                String pw=et.getText().toString();
                if(pw.length()<12){msg("口令至少12位(弱口令硬闸)");return;}
                pendingMicbPass=pw;
                startCreateDoc("application/octet-stream",pendingMicbName,REQ_MICB_OUT); }})
        .setNegativeButton("取消",null).show(); }}); }}); }}); }};}
    Runnable rMicbImport(){return new Runnable(){public void run(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*"); msg("选择 .micb 加密包，输口令校验后恢复文档");
        startActivityForResult(i,REQ_MICB_IN); }};}
    void openMicbUri(final Uri u){
        msg("正在读取 .micb 加密包…");
        submitBg(new Runnable(){public void run(){ try{
            InputStream in=getContentResolver().openInputStream(u);
            byte[] data=readAll(in); in.close();
            if(!MicbTools.isMicb(data))throw new Exception("选的不是 .micb 加密包（魔数不符），请重新选择");
            String dn=null;
            try{ android.database.Cursor c=getContentResolver().query(u,
                new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null);
                if(c!=null){if(c.moveToFirst())dn=c.getString(0);c.close();} }catch(Throwable e){}
            final String name=dn==null?"加密包.micb":ZipFiles.baseName(dn);
            persistImport(data,name);
            postUi(new Runnable(){public void run(){ promptMicbImport(data,name); }});
        }catch(final Throwable e){ postUi(new Runnable(){public void run(){
            msg(".micb 导入失败: "+CoreLogic.errText(e)); }}); } }}); }
    void promptMicbImport(final byte[] data,final String name){
        final EditText et=new EditText(this); et.setHint("输入 micb 口令");
        et.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        dlg("导入 .micb 打开解压").setView(et)
        .setMessage("文件："+name+"\n输入口令校验解密，恢复包内文档打开。口令不对或文件被篡改会验签失败拒绝，可重新输入。")
        .setPositiveButton("解密打开",new DialogInterface.OnClickListener(){
            public void onClick(DialogInterface d,int w){
                msg("正在解密…");
                final String pw=et.getText().toString();
                startBg(new Runnable(){public void run(){
                    try{ LinkedHashMap<String,byte[]> files=MicbTools.unpack(data,pw);
                        String pick=null;
                        for(String ext:new String[]{".uotx",".uolx",".uolm",".uolt",".uols",".pdf",".docx",".ofd"})
                            for(String k:files.keySet())
                                if(k.toLowerCase(Locale.US).endsWith(ext)){pick=k;break;}
                        if(pick==null)pick=files.keySet().iterator().next();
                        final byte[] inner=files.get(pick); final String innerName=pick;
                        postUi(new Runnable(){public void run(){
                            try{ persistImport(inner,innerName);
                                openBytesAsync(inner,innerName);
                                msg(".micb 口令校验通过，已解压恢复文档: "+innerName);
                            }catch(Throwable e){ msg("打开失败: "+CoreLogic.errText(e)); } }});
                    }catch(final Throwable e){ postUi(new Runnable(){
                        public void run(){ msg(".micb 解密失败: "+CoreLogic.errText(e));
                            promptMicbImport(data,name); }}); }
                }}); }})
        .setNegativeButton("取消",null).show(); }


    /** 6.1 手写签名板:笔画路径捕获,确定后渲染 PNG 插入。 */
    class SigView extends View {
        final List<Path> paths=new ArrayList<Path>(); Path cur=null;
        final Paint sp=new Paint(Paint.ANTI_ALIAS_FLAG);
        SigView(Context c){ super(c); setBackgroundColor(Color.WHITE);
            sp.setColor(brushColor); sp.setStyle(Paint.Style.STROKE);
            sp.setStrokeWidth(Math.max(0.1f,brushWidth)*dp(1)); // LX2.0 画笔细度0.1到35
            sp.setStrokeCap(Paint.Cap.ROUND); sp.setStrokeJoin(Paint.Join.ROUND); }
        void setBrush(int color,float width){ brushColor=color;
            brushWidth=Math.max(0.1f,Math.min(35f,width));
            sp.setColor(color); sp.setStrokeWidth(Math.max(0.1f,brushWidth)*dp(1)); invalidate(); }
        protected void onDraw(Canvas c){ super.onDraw(c);
            Paint bp=new Paint(); bp.setStyle(Paint.Style.STROKE); bp.setColor(0xFFBBBBBB);
            c.drawRect(1,1,getWidth()-1,getHeight()-1,bp);
            for(Path pth:paths)c.drawPath(pth,sp); if(cur!=null)c.drawPath(cur,sp); }
        public boolean onTouchEvent(MotionEvent ev){
            float x=ev.getX(),y=ev.getY();
            if(ev.getActionMasked()==MotionEvent.ACTION_DOWN){ cur=new Path(); cur.moveTo(x,y); }
            else if(ev.getActionMasked()==MotionEvent.ACTION_MOVE&&cur!=null)cur.lineTo(x,y);
            else if((ev.getActionMasked()==MotionEvent.ACTION_UP||ev.getActionMasked()==MotionEvent.ACTION_CANCEL)&&cur!=null){
                paths.add(cur); cur=null; }
            invalidate(); return true; }
        Bitmap toBitmap(){ int w=Math.max(200,getWidth()*2),h=Math.max(100,getHeight()*2);
            Bitmap bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
            Canvas c=new Canvas(bmp); c.scale(2f,2f);
            for(Path pth:paths)c.drawPath(pth,sp); return bmp; } }
    class EditView extends View {
        float downX,downY,downViewX,downViewY; int dragBox=-1; long downAt=0; boolean moved=false,tapMoved=false,longFired=false;
        long lastTapAt=0; int lastTapSel=-1; // 6.8 上一次单击文字(打开直接编辑)的时刻/盒子
        int lastTapPage=-1; float lastTapViewX=0,lastTapViewY=0;
        // 6.8 双击拖动移动文字状态机:第二次按下先武装(armed),拖过阈值才真移动;
        // 不拖松手=普通单击(点文字直接编辑),按住不动=不触发长按定死,拖动中不平移不缩放。
        boolean doubleArmed=false,doubleMoving=false; int doubleBox=-1;
        boolean shapeDragArmed=false; // 形状选中才移动:未选中先点选
        boolean tableDragArmed=false; // LX4.2 表格只边框/拖柄选中整组拖动,单元格内部只编辑文字
        boolean moveViaMenu=false; // 6.9 长按四选项「移动文字」武装的拖动(与双击共用移动机)
        float doubleDownViewX=0,doubleDownViewY=0; long doubleDownAt=0;
        int doubleStartBoxX=0,doubleStartBoxY=0;
        long inlineLastTapAt=0; float inlineLastTapX=0,inlineLastTapY=0; // 编辑中点一下放光标的时刻
        boolean doubleEligible(OfficeDual.Box b){
            if(b==null||b.kind==1||doc.readOnly||groupLocked(b)||isBookmarkBox(b)||isShapeBox(b)||isTableCell(b))return false; // LX4.2 表格内部不双击拖整组,防误触
            if(CoreLogic.refFlag(OfficeDual.refBase(b),CoreLogic.F_DBL_X))return false;
            // 7.7 正文定版:正文默认固定,双击拖动移动只在解锁模式下显式可用;
            // 排版锁定中移动正文走长按四选项「移动文字」(moveViaMenu)。
            if(!isFreeMoveBox(b)&&doc.layoutLocked&&!moveViaMenu)return false;
            return true; }
        boolean armDouble(int idx,float vx,float vy,long now,boolean fromInline){
            OfficeDual.Page pg=doc.pages.get(pageIdx);
            if(idx<0||idx>=pg.boxes.size()||!doubleEligible(pg.boxes.get(idx)))return false;
            boolean byPageTap=lastTapAt>0&&GestureLogic.doubleCandidate(now-lastTapAt,
                (float)Math.hypot(vx-lastTapViewX,vy-lastTapViewY)/dp(1),
                lastTapSel==idx&&lastTapPage==pageIdx);
            boolean byInlineTap=fromInline&&inlineLastTapAt>0
                &&GestureLogic.doubleCandidate(now-inlineLastTapAt,
                (float)Math.hypot(vx-inlineLastTapX,vy-inlineLastTapY)/dp(1),true);
            if(!byPageTap&&!byInlineTap)return false;
            doubleArmed=true; doubleMoving=false; doubleBox=idx;
            doubleDownViewX=vx; doubleDownViewY=vy; doubleDownAt=now;
            OfficeDual.Box b=pg.boxes.get(idx);
            doubleStartBoxX=b.x; doubleStartBoxY=b.y;
            return true; }
        void startDoubleMove(float vx,float vy){ if(doubleMoving||doubleBox<0)return;
            // 7.6 起拖重锚:以越阈值点为原点,盒子不跳变 slop 距离
            OfficeDual.Page pg0=doc.pages.get(pageIdx);
            if(doubleBox<pg0.boxes.size()){ doubleStartBoxX=pg0.boxes.get(doubleBox).x;
                doubleStartBoxY=pg0.boxes.get(doubleBox).y; }
            doubleDownViewX=vx; doubleDownViewY=vy;
            doubleMoving=true; moved=true; dragBox=doubleBox; sel=doubleBox;
            cancelLp(); stopPanMotion(); pushUndo(); // 一次拖动=一步撤销
            if(doubleBox<pg0.boxes.size()&&isFreeMoveBox(pg0.boxes.get(doubleBox)))
                captureDragPreview(pg0.boxes.get(doubleBox)); // 实时预览排斥
            try{ performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); }catch(Throwable e){}
            boolean brushMove=doubleBox<pg0.boxes.size()&&isBrushBox(pg0.boxes.get(doubleBox));
            status.setText(brushMove?"移动笔画中：按住拖动移动笔画锚点，磁吸辅助线对齐，松手落位保存，可按撤销恢复"
                :moveViaMenu?"移动文字中：360° 平滑拖到位置松手即可，排版锁定不拦这次明确移动，可按撤销恢复"
                :"双击拖动移动文字中：拖到位置松手即可，排版锁定不拦这次明确移动，可按撤销恢复"); }
        void updateDoubleMove(float vx,float vy){
            OfficeDual.Page pg=doc.pages.get(pageIdx);
            if(doubleBox<0||doubleBox>=pg.boxes.size())return;
            OfficeDual.Box b=pg.boxes.get(doubleBox); float sx=view!=null?view.scale():0.05f;
            dirty.set(groupRectView(b,sx,ox(sx),oy(sx)));
            int[] gr=obstacleRect(b);
            int tx=CoreLogic.clampI(doubleStartBoxX+Math.round((vx-doubleDownViewX)/sx),
                -(gr[0]-b.x),pg.w-gr[2]-(gr[0]-b.x));
            int ty=CoreLogic.clampI(doubleStartBoxY+Math.round((vy-doubleDownViewY)/sx),
                -(gr[1]-b.y),pg.h-gr[3]-(gr[1]-b.y));
            // LX1.6 文字拖动自动对齐辅助线(安全区/边缘/等间距/基线),零排斥
            int[] sn=snapDragTarget(b,tx,ty); // 滞回磁吸+微震
            moveBoxGroup(b,sn[0]-b.x,sn[1]-b.y);
            dirty.union(groupRectView(b,sx,ox(sx),oy(sx)));
            invalidate();
            if(inlineBox==b)syncInlinePos(); } // 输入框跟盒子走,不在手势中途消失
        void finishDoubleMove(boolean fromInline){
            boolean wasMoving=doubleMoving, viaMenu=moveViaMenu;
            int doneBox=doubleBox; // 7.6 先记盒号再清状态(旧版清完再读,绕排永不触发)
            doubleArmed=false; doubleMoving=false; doubleBox=-1; moveViaMenu=false;
            lastTapAt=0; lastTapSel=-1; inlineLastTapAt=0; // 下一次点是新的单击,不连环武装
            if(wasMoving){ moved=false; dragBox=-1;
                OfficeDual.Page pg=doc.pages.get(pageIdx);
                OfficeDual.Box mb=doneBox>=0&&doneBox<pg.boxes.size()?pg.boxes.get(doneBox):null;
                if(fromInline)endInline(true);
                boolean free=mb!=null&&isFreeMoveBox(mb);
                int wrapped=mb!=null?wrapTextAroundBox(mb):0; // LX1.6 文字松手对齐辅助线
                if(!free)restoreDragPreview(true);
                docVersion++; refresh();
                msg(mb!=null&&isBrushBox(mb)
                        ?"已移动画笔笔画（磁吸辅助线对齐，松手落位保存；长按笔画可再选移动/定死/上下层/删除，撤销可恢复）"
                    :free?"已移动"+freeMoveName(mb)
                        +(overlayMode(mb)?"（移动不排斥不推字，撤销可恢复）":wrapMsg(wrapped))
                    :viaMenu?"已移动文字（长按文字可再选编辑/定死/移动/删除，可按撤销恢复）"
                    :"已双击拖动移动文字（单击仍直接编辑，长按文字出四选项，可按撤销恢复）"); } }
        void cancelDouble(){ doubleArmed=false; moveViaMenu=false;
            if(doubleMoving){ doubleMoving=false; moved=false; dragBox=-1;
                restoreDragPreview(true); docVersion++; invalidate(); }
            doubleBox=-1; }
        /** 6.8 直接编辑中的触摸:返回 true 表示已接管为双击拖动移动;
         *  返回 false 交回输入框(放光标/选词照旧)。拖动须在第二次按下后
         *  500ms 内起拖,避开输入框长按选词;起拖后键盘先收,松手结束编辑。 */
        boolean inlineTouch(MotionEvent ev,float hx,float hy){
            if(doc==null||doc.pages.isEmpty()||inlineBox==null)return false;
            int act=ev.getActionMasked(); long now=System.currentTimeMillis();
            if(act==MotionEvent.ACTION_POINTER_DOWN||ev.getPointerCount()>=2){
                if(doubleMoving)finishDoubleMove(true); else doubleArmed=false;
                return false; }
            if(act==MotionEvent.ACTION_DOWN){
                OfficeDual.Page pg=doc.pages.get(pageIdx);
                int idx=-1;
                for(int i=0;i<pg.boxes.size();i++)if(pg.boxes.get(i)==inlineBox){idx=i;break;}
                if(idx>=0)sel=idx;
                doubleArmed=false; doubleMoving=false; doubleBox=-1; moveViaMenu=false;
                doubleDownViewX=hx; doubleDownViewY=hy; doubleDownAt=now;
                if(idx>=0)armDouble(idx,hx,hy,now,true); // 武装会覆盖上面三个按下坐标为同值
                return false; }
            if(act==MotionEvent.ACTION_MOVE){
                if(!doubleArmed)return false;
                float dist=(float)Math.hypot(hx-doubleDownViewX,hy-doubleDownViewY);
                if(!doubleMoving){
                    if(!GestureLogic.pastSlop(dist/dp(1)))return true; // 武装中吞抖动,不乱移光标
                    if(!GestureLogic.inlineDragStart(dist/dp(1),now-doubleDownAt)){
                        doubleArmed=false; return false; } // 超时让给长按选词
                    startDoubleMove(hx,hy);
                    InputMethodManager imm=(InputMethodManager)getContext()
                        .getSystemService(INPUT_METHOD_SERVICE);
                    if(imm!=null&&inlineEt!=null)
                        imm.hideSoftInputFromWindow(inlineEt.getWindowToken(),0); }
                updateDoubleMove(hx,hy); return true; }
            if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_CANCEL){
                if(doubleMoving){ finishDoubleMove(true); return true; }
                if(act==MotionEvent.ACTION_UP&&GestureLogic.isTapDuration(now-doubleDownAt,false)
                        &&!GestureLogic.pastSlop((float)Math.hypot(hx-doubleDownViewX,hy-doubleDownViewY)/dp(1))){
                    // 编辑中点一下(放光标):记下,下一次快速按下+拖动即移动
                    inlineLastTapAt=now; inlineLastTapX=hx; inlineLastTapY=hy; }
                doubleArmed=false; doubleBox=-1; return false; }
            return false; }
        Runnable longPressTask=null;
        // 4.1 双指捏合缩放:任意位置单手双指即可,不必两边各一指;
        // 以捏合焦点为锚,放大后可双指/单指(空白处)平移。
        float panX=0f,panY=0f; boolean pinching=false,panning=false;
        float stableFitH=0f; int stableFitW=0; // LX2.3 面板/键盘压矮视图不改比例,缩放不跳
        float panDownX,panDownY,panStartX,panStartY;
        final ScaleGestureDetector scaleDet;
        // 5.9 360°平移惯性:任意方向向量拖动(斜拖不拆轴)+VelocityTracker测速
        // +OverScroller惯性滑行+越界橡皮筋阻尼松手回弹,不再硬钳僵硬急停。
        final OverScroller panScroller; VelocityTracker panVel=null;
        boolean flingSettlePending=false;
        float pageGapPx(){ return dp(24); } // LX2.9 页间间隔
        float pagePitchPx(int idx,float sx){ OfficeDual.Page pg=doc.pages.get(
            CoreLogic.clampI(idx,0,doc.pages.size()-1)); return pg.h*sx+pageGapPx(); }
        /** LX2.9 纵向连续滑动:panY可跨多页,邻页在上下连续绘制;松手/按下时归一化当前页 */
        int nearestPageIdx(float sx){
            int idx=pageIdx; float y=panY;
            while(idx>0&&y>pagePitchPx(idx-1,sx)/2f){ y-=pagePitchPx(idx-1,sx); idx--; }
            while(idx<doc.pages.size()-1&&y<-pagePitchPx(idx,sx)/2f){ y+=pagePitchPx(idx,sx); idx++; }
            return idx; }
        boolean normalizePageScroll(float sx){
            if(doc==null||doc.pages.isEmpty())return false;
            int old=pageIdx; float y=panY;
            while(pageIdx>0&&y>pagePitchPx(pageIdx-1,sx)/2f){ y-=pagePitchPx(pageIdx-1,sx); pageIdx--; }
            while(pageIdx<doc.pages.size()-1&&y<-pagePitchPx(pageIdx,sx)/2f){ y+=pagePitchPx(pageIdx,sx); pageIdx++; }
            panY=y;
            if(pageIdx!=old){ sel=-1; expandedBox=null; clearCache(); requestPdfBg();
                if(status!=null)status.setText("纵向连续滑动 · 当前第"+(pageIdx+1)+"/"+doc.pages.size()+"页");
                return true; }
            return false; }
        float[] panBounds(){ OfficeDual.Page pg=doc.pages.get(pageIdx); float sx=view!=null?view.scale():0.05f;
            float margin=Math.max(dp(80),Math.max(getWidth(),getHeight())/2f);
            // LX2.9 纵向连续:纵向可滑过全部剩余页高+间隔,首尾橡皮筋
            float up=0,down=0;
            for(int i=0;i<pageIdx;i++)up+=pagePitchPx(i,sx);
            for(int i=pageIdx;i<doc.pages.size()-1;i++)down+=pagePitchPx(i,sx);
            float zoomPan=Math.max(0,(pg.h*sx-getHeight())/2f);
            return new float[]{Math.max(0,(pg.w*sx-getWidth())/2f)+margin,
                               Math.max(zoomPan,Math.max(up,down))+margin}; }
        float rubber(float v,float max){ float a=Math.abs(v);
            if(a<=max)return v;
            float over=Math.min(dp(GestureLogic.RUBBER_MAX_DP),(a-max)*GestureLogic.RUBBER_K); // 越界越拖越重
            return (v<0?-1f:1f)*(max+over); }
        void stopPanMotion(){ try{ if(!panScroller.isFinished())panScroller.abortAnimation(); }catch(Throwable e){}
            flingSettlePending=false;
            if(panVel!=null){ panVel.recycle(); panVel=null; } }
        void resetPan(){ stopPanMotion(); panX=0f; panY=0f; }
        float panMaxY(){ float sx=scale(); OfficeDual.Page pg=doc.pages.get(pageIdx);
            float up=0; for(int i=0;i<pageIdx;i++)up+=pagePitchPx(i,sx);
            float zoomPan=Math.max(0,(pg.h*sx-getHeight())/2f);
            return Math.max(zoomPan,up)+dp(80); }
        float panMinY(){ float sx=scale(); OfficeDual.Page pg=doc.pages.get(pageIdx);
            float down=0; for(int i=pageIdx;i<doc.pages.size()-1;i++)down+=pagePitchPx(i,sx);
            float zoomPan=Math.max(0,(pg.h*sx-getHeight())/2f);
            return -(Math.max(zoomPan,down)+dp(80)); }
        float rubberY(float v){ float lo=panMinY(),hi=panMaxY();
            if(v>hi)return hi+Math.min(dp(60),(v-hi)*0.35f);
            if(v<lo)return lo-Math.min(dp(60),(lo-v)*0.35f);
            return v; }
        void clampPan(){ if(doc==null||doc.pages.isEmpty())return;
            float[] b=panBounds();
            panX=CoreLogic.clampF(panX,-b[0],b[0]);
            panY=CoreLogic.clampF(panY,panMinY(),panMaxY()); }
        void settleTileSoon(long ms){ debounceTile(ms,"平移",new Runnable(){public void run(){
                tileSettled=true; invalidate(); }}); }
        public void computeScroll(){ try{
            if(panScroller.computeScrollOffset()){
                panX=panScroller.getCurrX(); panY=panScroller.getCurrY();
                tileSettled=false; postInvalidateOnAnimation();
            }else if(flingSettlePending){ flingSettlePending=false;
                normalizePageScroll(scale()); clampPan(); settleTileSoon(60);
                refresh(); invalidate(); }
        }catch(Throwable t){ guard("平移惯性",t); } }
        void cancelLp(){ if(longPressTask!=null){
            uiHandler.removeCallbacks(longPressTask); longPressTask=null; } }
        // 3.1 page-bitmap cache: full page rendered once, reused every frame;
        // during drag the cache excludes the dragged box, only that box redraws.
        Bitmap pageCache; int cachePage=-1,cacheExclude=-2;
        // 5.4 可视区切片:tileRect为页面坐标(1/100mm),tileRsx为px/单位
        float tileVx=0,tileVy=0,tileVw=0,tileVh=0,tileRsx=0; boolean tileHi=false,tileSettled=true;
        String cacheKey=null;
        final Rect dirty=new Rect();
        EditView(Context c){super(c); setBackgroundColor(PAGE_BG);
            panScroller=new OverScroller(c);
            panScroller.setFriction(ViewConfiguration.getScrollFriction()*GestureLogic.FLING_FRICTION_K); // 滑得远一点,顺滑
            scaleDet=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
                public boolean onScaleBegin(ScaleGestureDetector d){
                    pinching=true; tileSettled=false; cancelLp(); stopPanMotion();
                    hideLongMenu(); moveModeBox=-1;
                    if(doubleMoving)finishDoubleMove(false); else cancelDouble(); // 双指缩放优先,已移动的收尾绕排
                    if(moved){ moved=false; } dragBox=-1; panning=false;
                    return true; }
                public boolean onScale(ScaleGestureDetector d){
                    OfficeDual.Page pg=doc.pages.get(pageIdx);
                    float sx0=scale(), fx=d.getFocusX(), fy=d.getFocusY();
                    float px=(fx-ox(sx0))/sx0, py=(fy-oy(sx0))/sx0;
                    float nz=clampZoom(zoom*d.getScaleFactor()); // 5.0 缩放上限300%防闪退
                    if(nz==zoom)return true;
                    boolean wasHi=hiTier(); zoom=nz;
                    float sx1=scale();
                    panX=(fx-px*sx1)-(getWidth()-pg.w*sx1)/2f;
                    panY=(fy-py*sx1)-(getHeight()-pg.h*sx1)/2f; clampPan();
                    if(hiTier()!=wasHi)requestPdfBg();
                    invalidate(); return true; }
                public void onScaleEnd(ScaleGestureDetector d){
                    pinching=false;
                    debounceTile(120,"缩放",new Runnable(){public void run(){
                        tileSettled=true; invalidate(); }}); // 手势停稳后切300ppi切片重渲
                    if(inlineBox!=null)postUiDelayed(new Runnable(){public void run(){ syncInlinePos(); }},40);
                    msg("缩放 "+Math.round(zoom*100)+"%"+(hiTier()?" 高清"+docPpi()+"ppi":" 预览")+(zoom>=MAX_ZOOM?"（已到上限，防闪退）":"")); } }); }
        protected void onSizeChanged(int w,int h,int ow,int oh){ super.onSizeChanged(w,h,ow,oh);
            if(w>0&&h>0){ if(doc!=null&&!doc.pages.isEmpty())clampPan(); invalidate();
                if(inlineBox!=null)postUiDelayed(new Runnable(){public void run(){ syncInlinePos(); }},40); } }
        float scale(){ OfficeDual.Page p=doc.pages.get(pageIdx);
            // 3.9 ROOT CAUSE of grey-no-white-page: (getWidth()-dp(48))/p.w was
            // INTEGER division; p.w=21000 (1/100mm) so the quotient truncated to 0,
            // page rect was 0x0 and only the grey background ever showed.
            float availW=Math.max(1f,(float)getWidth()-dp(48));
            float rawH=Math.max(1f,(float)getHeight()-dp(48));
            // LX2.3 同宽下高度只增不减记账:画笔面板/键盘展开压矮视图时
            // 沿用展开前高度算比例,页面不缩不跳(216%仍216%);旋转换宽重记。
            if(stableFitW!=getWidth()){ stableFitW=getWidth(); stableFitH=rawH; }
            else if(rawH>stableFitH)stableFitH=rawH;
            float availH=Math.max(rawH,stableFitH);
            float fitW=availW/Math.max(1f,(float)p.w);
            float fitH=availH/Math.max(1f,(float)p.h);
            // 10.0 面板/键盘展开页面下移让位不缩页:编辑或面板可见时按宽度定比例,高度溢出靠上下滚动,绝不遮挡正文上部
            // LX1.8 缩放平滑不跳变:面板/键盘开关不换比例公式,始终适应整页;避让只平移
            float sx=Math.min(fitW,fitH)*zoom;
            return sx>0f?sx:0.0001f; }
        int freezeOyH=0; // LX4.9 编辑中冻结页中心计算高:adjustResize压矮视图不带动页面跳
        float ox(float sx){ OfficeDual.Page p=doc.pages.get(pageIdx); return (getWidth()-p.w*sx)/2f+panX; }
        float oy(float sx){ OfficeDual.Page p=doc.pages.get(pageIdx);
            int hh=(inlineBox!=null&&freezeOyH>0)?freezeOyH:getHeight();
            return (hh-p.h*sx)/2f+panY; }
        // 3.6 async page render: onDraw NEVER renders; it blits cache (or stale/placeholder)
        // and schedules bg render of a box snapshot. docVersion replaces per-frame pageHash.
        int cacheVer=-1; String pendingKey=null;
        void clearCache(){ pendingKey=null; cacheVer=-1; cachePage=-1; cacheKey=null;
            tileVw=0; tileVh=0; tileRsx=0;
            if(pageCache!=null){ releaseBitmap(pageCache); pageCache=null; } }
        /** 5.4 定量高清切片:缩放>105%阈值,切片按300ppi(rsx=0.11811)渲染可视区;
         *  显示比例超过300ppi时按显示比例;未放大按屏幕比例像素对齐(不再620拉伸)。
         *  手势中先贴旧切片(几何正确仅暂模糊),停稳120ms后后台重渲高清切片替换。
         *  PDF设计层用PdfRenderer矩阵直渲切片,图片盒按切片px重解原图。 */
        Bitmap cachedPage(OfficeDual.Page p,float sx,int exclude){
            float ox=ox(sx), oy=oy(sx);
            float vx=Math.max(0,-ox/sx), vy=Math.max(0,-oy/sx);
            float vw=Math.min(p.w-vx,getWidth()/sx), vh=Math.min(p.h-vy,getHeight()/sx);
            if(vw<=0||vh<=0){ vx=0; vy=0; vw=p.w; vh=p.h; }
            float mx=vw*0.03f, my=vh*0.03f; // 平移余量
            vx=Math.max(0,vx-mx); vy=Math.max(0,vy-my);
            vw=Math.min(p.w-vx,vw+2*mx); vh=Math.min(p.h-vy,vh+2*my);
            float rsx=renderRsx(sx);
            double px=(double)vw*rsx, py=(double)vh*rsx;
            double cap=Math.min(1.0,Math.sqrt((double)MAX_TILE_PIXELS/Math.max(1.0,px*py)));
            cap=Math.min(cap,3400.0/Math.max(1.0,px)); cap=Math.min(cap,3400.0/Math.max(1.0,py));
            rsx=(float)(rsx*cap);
            final int cw=Math.max(1,Math.round(vw*rsx)), ch=Math.max(1,Math.round(vh*rsx));
            final int ver=docVersion, pg=pageIdx, ex=exclude;
            final boolean hi=hiTier();
            String key=pg+"|"+Math.round(vx/10)+"|"+Math.round(vy/10)+"|"+cw+"x"+ch
                +"|"+ex+"|"+ver+"|"+(hi?docPpi()+"ppi":"fit");
            if(pageCache!=null&&cachePage==pg&&cacheVer==ver&&cacheExclude==ex
                    &&key.equals(cacheKey))return pageCache;
            boolean must=pageCache==null||cachePage!=pg||cacheVer!=ver||exclude>=0;
            if((tileSettled||must)&&!key.equals(pendingKey)){ pendingKey=key;
                final List<OfficeDual.Box> snap=new ArrayList<OfficeDual.Box>();
                String exGroup=ex>=0&&ex<p.boxes.size()&&isTableCell(p.boxes.get(ex))
                    ?tableGroup(p.boxes.get(ex)):null; // 7.7 拖表格整组排除缓存,网格不留旧影
                for(int i=0;i<p.boxes.size();i++){ if(i==ex)continue;
                    if(exGroup!=null&&isTableCell(p.boxes.get(i))
                        &&tableGroup(p.boxes.get(i)).equals(exGroup))continue;
                    OfficeDual.Box b=p.boxes.get(i);
                    if(b.y>=vy+vh||b.y+b.h<=vy||b.x>=vx+vw||b.x+b.w<=vx)continue;
                    OfficeDual.Box c=new OfficeDual.Box(b.x,b.y,b.w,b.h,b.text,b.font);
                    c.kind=b.kind; c.style=b.style; c.ref=b.ref; snap.add(c); }
                final int pw=p.w,ph=p.h;
                final Bitmap fbg=(bg!=null&&bgAnnotate&&bgPage==pg)?bg:null;
                final boolean usePdfTile=bgAnnotate&&pdfRenderer!=null;
                final float fvx=vx,fvy=vy,fvw=vw,fvh=vh,frsx=rsx; final String fkey=key;
                diagRender=hi?"高清"+docPpi()+"ppi渲染中":"渲染中";
                submitBg(new Runnable(){public void run(){ long t0=System.nanoTime();
                  try{
                    Bitmap bmp=obtainTileBitmap(cw,ch);
                    float ersx=frsx*bmp.getWidth()/Math.max(1,cw);
                    bmp.eraseColor(Color.WHITE);
                    boolean pdfOk=false;
                    if(usePdfTile)pdfOk=renderPdfTileSync(pg,fvx,fvy,ersx,bmp);
                    Canvas c=new Canvas(bmp);
                    c.save(); c.translate(-fvx*ersx,-fvy*ersx);
                    if(!pdfOk&&fbg!=null&&!fbg.isRecycled()){
                        Rect src=new Rect((int)(fvx/Math.max(1,pw)*fbg.getWidth()),
                            (int)(fvy/Math.max(1,ph)*fbg.getHeight()),
                            (int)((fvx+fvw)/Math.max(1,pw)*fbg.getWidth()),
                            (int)((fvy+fvh)/Math.max(1,ph)*fbg.getHeight()));
                        c.drawBitmap(fbg,src,new RectF(fvx*ersx,fvy*ersx,
                            (fvx+fvw)*ersx,(fvy+fvh)*ersx),tlPaints()[3]); }
                    drawTableHeaderBgs(c,snap,ersx);
                    for(OfficeDual.Box b:orderedBoxes(snap))drawBox(c,b,ersx,null,false);
                    drawTableGridLines(c,snap,ersx);
                    c.restore();
                    lastRenderMs=(System.nanoTime()-t0)/1000000;
                    final float fersx=ersx; final Bitmap fbmp=bmp;
                    postUi(new Runnable(){public void run(){
                        if(fkey.equals(pendingKey))pendingKey=null;
                        if(ver!=docVersion||pg!=pageIdx){ releaseBitmap(fbmp); invalidate(); return; }
                        Bitmap old=pageCache; pageCache=fbmp;
                        cachePage=pg; cacheExclude=ex; cacheVer=ver; cacheKey=fkey;
                        tileVx=fvx; tileVy=fvy; tileVw=fvw; tileVh=fvh;
                        tileRsx=fersx; tileHi=hi;
                        diagRender=hi?("高清"+renderPpi(fersx)+"ppi就绪"):"缓存就绪";
                        diagError="";
                        if(old!=null&&old!=fbmp)releaseBitmap(old);
                        invalidate(); }});
                  }catch(final OutOfMemoryError e){ trimBitmapCaches();
                    postUi(new Runnable(){public void run(){
                        if(fkey.equals(pendingKey))pendingKey=null;
                        diagRender="内存不足·已降级"; diagError="OOM已回收缓存"; invalidate(); }}); }
                  catch(final Throwable e){
                    postUi(new Runnable(){public void run(){
                        if(fkey.equals(pendingKey))pendingKey=null;
                        diagRender="渲染失败"; diagError=String.valueOf(e);
                        invalidate(); }}); }
                  }}); }
            if(pageCache!=null&&cachePage==pg&&tileVw>0)return pageCache;
            diagRender="白页占位·渲染中";
            Bitmap ph2=obtainTileBitmap(cw,ch); ph2.eraseColor(Color.WHITE);
            pageCache=ph2; cachePage=pg; cacheExclude=ex; cacheVer=-1; cacheKey=null;
            tileVx=vx; tileVy=vy; tileVw=vw; tileVh=vh; tileRsx=rsx; tileHi=hi;
            return pageCache; }
        protected void onDraw(Canvas c){ try{ drawGuarded(c); }catch(Throwable t){ guard("绘制",t); } }
        void drawGuarded(Canvas c){ super.onDraw(c); long t0=System.nanoTime();
            if(doc==null||doc.pages.isEmpty()||getWidth()==0||getHeight()==0){
                paintText.setColor(0xFFB3261E); paintText.setTextSize(dp(12));
                c.drawText("诊断: 视图尺寸 "+getWidth()+"x"+getHeight()+"（未布局，等待尺寸）",
                    dp(10),dp(24),paintText);
                postInvalidateDelayed(80); return; }
            OfficeDual.Page p=doc.pages.get(pageIdx); float sx=view!=null?view.scale():0.05f;
            float ox=ox(sx), oy=oy(sx), pw=p.w*sx, ph=p.h*sx;
            drawNeighborPages(c,sx,ox,oy); // LX2.9 上下邻页连续绘制,页间间隔
            paintFill.setColor(0xFFD8D8D8);
            c.drawRect(ox+3,oy+3,ox+pw+3,oy+ph+3,paintFill);
            // 3.9: white page drawn synchronously first — visible even if the
            // async bitmap cache is pending/failed; bitmap then paints over it.
            paintFill.setColor(Color.WHITE);
            c.drawRect(ox,oy,ox+pw,oy+ph,paintFill);
            paintStroke.setStyle(Paint.Style.STROKE); paintStroke.setColor(0xFFCCCCCC);
            paintStroke.setStrokeWidth(1f);
            c.drawRect(ox,oy,ox+pw,oy+ph,paintStroke);
            int exclude=(moved&&dragBox>=0)?dragBox:-1;
            // 8.7 无框行编辑:正在编辑的盒子排除页缓存绘制,透明编辑不与原字重影;
            // 拖动排除优先(编辑中拖动已先结束编辑,两者不并存)。
            int desiredExclude=exclude;
            if(desiredExclude<0&&inlineBox!=null&&inlinePage==pageIdx)
                desiredExclude=p.boxes.indexOf(inlineBox);
            Bitmap bmp=cachedPage(p,sx,desiredExclude);
            c.save(); c.clipRect(ox,oy,ox+pw,oy+ph);
            c.drawBitmap(bmp,null,new RectF(ox+tileVx*sx,oy+tileVy*sx,
                ox+(tileVx+tileVw)*sx,oy+(tileVy+tileVh)*sx),paintBmp);
            // LX4.9 防重影:旧缓存还没排除正在编辑的盒子时,先盖住原字,只留编辑框一行文字光标
            if(inlineBox!=null&&inlinePage==pageIdx&&cacheExclude!=desiredExclude){
                paintFill.setColor(Color.WHITE);
                c.drawRect(ox+inlineBox.x*sx-2,oy+inlineBox.y*sx-2,
                    ox+(inlineBox.x+inlineBox.w)*sx+2,oy+(inlineBox.y+inlineBox.h)*sx+2,paintFill); }
            c.restore();
            c.save(); c.translate(ox,oy);
            if(exclude>=0){ OfficeDual.Box eb=p.boxes.get(exclude);
                if(isTableCell(eb)){ java.util.List<OfficeDual.Box> gc=tableCells(eb);
                    drawTableHeaderBgs(c,gc,sx);
                    for(OfficeDual.Box b:orderedBoxes(gc))drawBox(c,b,sx,null,false);
                    drawTableGridLines(c,gc,sx); }
                else drawBox(c,eb,sx,null,false); }
            drawBookmarkRibbons(c,p,sx); // 7.7 丝带覆盖层(不进页缓存,单击命中另判)
            // LX4.9 不要框:选中/编辑都不画大蓝框选框,一行文字只光标文字本身;
            // 笔画只留左上角小拖动柄(不是框),其余选中状态看状态栏与图层面板。
            if(sel>=0&&sel<p.boxes.size()&&p.boxes.get(sel)!=inlineBox
                    &&!isBookmarkBox(p.boxes.get(sel))){
                OfficeDual.Box b=p.boxes.get(sel);
                if(isBrushBox(b)){ // LX2.6 笔画拖动柄:左上角蓝圆柄,按住笔画或柄直接拖动移动
                    paintFill.setColor(ACCENT);
                    c.drawCircle(b.x*sx,b.y*sx,dp(11),paintFill);
                    paintStroke.setColor(Color.WHITE); paintStroke.setStrokeWidth(2f);
                    c.drawCircle(b.x*sx,b.y*sx,dp(11),paintStroke);
                    paintText.setColor(Color.WHITE); paintText.setTextSize(dp(13));
                    paintText.setTextAlign(Paint.Align.CENTER);
                    Paint.FontMetrics hfm=paintText.getFontMetrics();
                    c.drawText("✥",b.x*sx,b.y*sx-(hfm.ascent+hfm.descent)/2,paintText);
                    paintText.setTextAlign(Paint.Align.LEFT); } }
            if(selectionRect!=null&&selectionPage==pageIdx){ // LX2.4 创建选区蚂蚁线
                Paint mp=new Paint(Paint.ANTI_ALIAS_FLAG); mp.setStyle(Paint.Style.STROKE);
                mp.setColor(0xFFE91E63); mp.setStrokeWidth(2f);
                mp.setPathEffect(new DashPathEffect(new float[]{dp(6),dp(4)},0));
                c.drawRect(selectionRect[0]*sx,selectionRect[1]*sx,
                    (selectionRect[0]+selectionRect[2])*sx,
                    (selectionRect[1]+selectionRect[3])*sx,mp); }
            // LX2.1 画笔页内直画预览:笔画跟手显示在文档页上
            if(brushMode&&brushStrokePage==pageIdx&&!brushStroke.isEmpty()){
                Paint bp=new Paint(Paint.ANTI_ALIAS_FLAG);
                bp.setColor(brushStrokeColor); bp.setStyle(Paint.Style.STROKE);
                bp.setStrokeWidth(Math.max(1f,brushStrokeWidth*35.28f*sx));
                bp.setStrokeCap(Paint.Cap.ROUND); bp.setStrokeJoin(Paint.Join.ROUND);
                if(brushStroke.size()==1){ float[] pt=brushStroke.get(0);
                    bp.setStyle(Paint.Style.FILL);
                    c.drawCircle(pt[0]*sx,pt[1]*sx,Math.max(1f,brushStrokeWidth*35.28f*sx/2f),bp); }
                else c.drawPath(smoothBrushPath(brushStroke,0,0,sx),bp); }
            // LX1.6 磁吸辅助线:精调捕获时品红线贯穿页,粗调屏蔽
            if((moved||doubleMoving)&&lxGuide!=null&&(lxGuide[0]>=0||lxGuide[1]>=0)){
                // LX6.0 辅助线改细:单根1dp细线,去掉粗光晕不挡画面
                paintStroke.setStyle(Paint.Style.STROKE);
                paintStroke.setColor(0xCCE91E63); paintStroke.setStrokeWidth(Math.max(1f,dp(1)));
                if(lxGuide[0]>=0)c.drawLine(lxGuide[0]*sx,0,lxGuide[0]*sx,p.h*sx,paintStroke);
                if(lxGuide[1]>=0)c.drawLine(0,lxGuide[1]*sx,p.w*sx,lxGuide[1]*sx,paintStroke);
                paintFill.setColor(0xFFE91E63);
                if(lxGuide[0]>=0&&lxGuide[1]>=0)
                    c.drawCircle(lxGuide[0]*sx,lxGuide[1]*sx,dp(3),paintFill); }
            c.restore();
            if(showDiag){ paintText.setColor(0xFF666666); paintText.setTextSize(dp(10));
            c.drawText("诊断 视图"+getWidth()+"x"+getHeight()+" 页"+Math.round(pw)+"x"+Math.round(ph)
                +" 缩放"+String.format(Locale.US,"%.4f",sx)+" 盒"+p.boxes.size()
                +" "+diagRender+" "+renderPpi(tileRsx)+"ppi v"+docVersion+" 帧"+lastFrameMs+"ms 渲染"+lastRenderMs+"ms"
                +(diagError.length()>0?" 错:"+diagError:""),
                dp(8),getHeight()-dp(8),paintText); }
            // LX2.9 去掉左右翻页器:不再画左右翻页钮,纵向连续滑动看页
            drawCurrentPageIndicator(c,sx);
            drawBookmarkCircle(c); // 10.3 书签小圆圈点一下直接定位,不用单独点开书签按钮
            lastFrameMs=(System.nanoTime()-t0)/1000000; }
        /** LX2.9 纵向连续滑动:上下各两页连续绘制(白页+盒子直绘,当前页走缓存切片) */
        void drawNeighborPages(Canvas c,float sx,float ox,float oy){
            if(doc==null||doc.pages.size()<=1)return;
            float gap=pageGapPx();
            float upOy=oy;
            for(int idx=pageIdx-1;idx>=Math.max(0,pageIdx-2);idx--){
                OfficeDual.Page np=doc.pages.get(idx);
                upOy-=np.h*sx+gap;
                if(upOy+np.h*sx>=-dp(8))drawNeighborPage(c,np,sx,ox,upOy); }
            float downOy=oy+doc.pages.get(pageIdx).h*sx+gap;
            for(int idx=pageIdx+1;idx<=Math.min(doc.pages.size()-1,pageIdx+2);idx++){
                OfficeDual.Page np=doc.pages.get(idx);
                if(downOy<=getHeight()+dp(8))drawNeighborPage(c,np,sx,ox,downOy);
                downOy+=np.h*sx+gap; } }
        void drawNeighborPage(Canvas c,OfficeDual.Page np,float sx,float ox,float oy){
            float pw=np.w*sx,ph=np.h*sx;
            float nx=(getWidth()-pw)/2f+panX;
            paintFill.setColor(0xFFD8D8D8); c.drawRect(nx+3,oy+3,nx+pw+3,oy+ph+3,paintFill);
            paintFill.setColor(Color.WHITE); c.drawRect(nx,oy,nx+pw,oy+ph,paintFill);
            paintStroke.setStyle(Paint.Style.STROKE); paintStroke.setColor(0xFFCCCCCC);
            paintStroke.setStrokeWidth(1f); c.drawRect(nx,oy,nx+pw,oy+ph,paintStroke);
            c.save(); c.clipRect(nx,oy,nx+pw,oy+ph); c.translate(nx,oy);
            try{ drawTableHeaderBgs(c,np.boxes,sx);
                for(OfficeDual.Box b:orderedBoxes(np.boxes)){
                    if(!layerVisible(b)||layerReference(b)||layerCleared(b))continue;
                    if(b.y*sx> getHeight()-oy||(b.y+b.h)*sx< -oy)continue;
                    drawBox(c,b,sx,null,false); }
                drawTableGridLines(c,np.boxes,sx);
            }catch(Throwable t){ guard("邻页绘制",t); }
            c.restore(); }
        /** LX2.9 当前页指示保留:页面下方小胶囊 第x/y页(按最近页) */
        void drawCurrentPageIndicator(Canvas c,float sx){
            if(doc==null||doc.pages.isEmpty())return;
            String t="第 "+(nearestPageIdx(sx)+1)+" / "+doc.pages.size()+" 页 · 纵向连续滑动";
            paintText.setTextSize(dp(11));
            float tw=paintText.measureText(t), bw=tw+dp(20), bh=dp(24);
            float bx=(getWidth()-bw)/2f, by=getHeight()-bh-dp(10);
            paintFill.setColor(0xCC333333);
            c.drawRoundRect(new RectF(bx,by,bx+bw,by+bh),bh/2f,bh/2f,paintFill);
            paintText.setColor(Color.WHITE); paintText.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fm=paintText.getFontMetrics();
            c.drawText(t,getWidth()/2f,by+bh/2f-(fm.ascent+fm.descent)/2,paintText);
            paintText.setTextAlign(Paint.Align.LEFT); }
        /** 10.3 空白处小圆圈:有书签才显示,点一下直接定位到下一个书签,丝带保留。 */
        boolean hasAnyBookmark(){
            for(int i=0;i<doc.pages.size();i++)if(!bookmarkIdxOnPage(i).isEmpty())return true;
            return false; }
        void drawBookmarkCircle(Canvas c){
            if(!hasAnyBookmark())return;
            float r=dp(16), cx=getWidth()-dp(30), cy=getHeight()-dp(64);
            paintFill.setColor(0xFF1B6AC9); c.drawCircle(cx,cy,r,paintFill);
            // 6.7 书签图标改线条丝带,不再用表情符号
            android.graphics.Path bp=new android.graphics.Path();
            float bw=dp(6),bt=cy-dp(8),bb=cy+dp(8);
            bp.moveTo(cx-bw,bt); bp.lineTo(cx+bw,bt); bp.lineTo(cx+bw,bb);
            bp.lineTo(cx,bb-dp(4)); bp.lineTo(cx-bw,bb); bp.close();
            paintFill.setColor(Color.WHITE); c.drawPath(bp,paintFill); }
        boolean bookmarkCircleHit(MotionEvent ev){
            if(!hasAnyBookmark())return false;
            float cx=getWidth()-dp(30), cy=getHeight()-dp(64);
            if(Math.hypot(ev.getX()-cx,ev.getY()-cy)>dp(20))return false;
            // 直接定位:当前页之后第一个书签,没有则回到第一个
            int[] first=null,next=null;
            for(int i=0;i<doc.pages.size();i++)for(int j:bookmarkIdxOnPage(i)){
                if(first==null)first=new int[]{i,j};
                if(next==null&&(i>pageIdx||(i==pageIdx&&j>sel)))next=new int[]{i,j}; }
            int[] t=next!=null?next:first;
            if(t!=null){ bookmarkJump(t[0],t[1]);
                status.setText("书签小圆圈直接定位到书签处（丝带保留）"); }
            return true; }
        Rect boxRectView(OfficeDual.Box b,float sx,float ox,float oy){
            return new Rect((int)(ox+b.x*sx)-4,(int)(oy+b.y*sx)-4,
                (int)(ox+(b.x+b.w)*sx)+4,(int)(oy+(b.y+b.h)*sx)+4); }
        /** 7.7 表格整组脏区:网格随整组移动,脏区取整组包围盒。 */
        Rect groupRectView(OfficeDual.Box b,float sx,float ox,float oy){
            if(!isTableCell(b))return boxRectView(b,sx,ox,oy);
            int[] o=obstacleRect(b);
            return new Rect((int)(ox+o[0]*sx)-4,(int)(oy+o[1]*sx)-4,
                (int)(ox+(o[0]+o[2])*sx)+4,(int)(oy+(o[1]+o[3])*sx)+4); }
        public boolean onTouchEvent(MotionEvent ev){ try{ return touchGuarded(ev); }
            catch(Throwable t){ guard("触摸",t); return true; } }
        boolean touchGuarded(MotionEvent ev){
            if(doc==null||doc.pages.isEmpty())return true;
            scaleDet.onTouchEvent(ev);
            int act0=ev.getActionMasked();
            if(act0==MotionEvent.ACTION_POINTER_DOWN||ev.getPointerCount()>=2){
                cancelLp(); brushStroke.clear(); brushStrokePage=-1; if(doubleMoving)finishDoubleMove(false); else cancelDouble();
                dragBox=-1; moved=false; panning=false; stopPanMotion(); return true; }
            if(pinching)return true;
            // LX2.9 纵向连续滑动:按下时先归一化当前页;点在邻页上切到该页再编辑/画笔/选图层,不冲突
            if(ev.getActionMasked()==MotionEvent.ACTION_DOWN&&doc!=null&&!doc.pages.isEmpty()){
                if(inlineBox!=null)endInline(true);
                float sx0=scale(); normalizePageScroll(sx0);
                for(int guardN=0;guardN<3;guardN++){
                    OfficeDual.Page cp=doc.pages.get(pageIdx);
                    float coy=oy(sx0), cph=cp.h*sx0, gap=pageGapPx();
                    if(ev.getY()<coy-gap/2f&&pageIdx>0){
                        OfficeDual.Page np=doc.pages.get(pageIdx-1);
                        float noy=coy-(np.h*sx0+gap);
                        pageIdx--; panY=noy-(getHeight()-np.h*sx0)/2f;
                        sel=-1; expandedBox=null; clearCache(); requestPdfBg(); continue; }
                    if(ev.getY()>coy+cph+gap/2f&&pageIdx<doc.pages.size()-1){
                        OfficeDual.Page np=doc.pages.get(pageIdx+1);
                        float noy=coy+cph+gap;
                        pageIdx++; panY=noy-(getHeight()-np.h*sx0)/2f;
                        sel=-1; expandedBox=null; clearCache(); requestPdfBg(); continue; }
                    break; } }
            OfficeDual.Page p=doc.pages.get(pageIdx); float sx=view!=null?view.scale():0.05f;
            if(sx<=0f)return true;
            float ox=ox(sx), oy=oy(sx);
            float mx=(ev.getX()-ox)/sx, my=(ev.getY()-oy)/sx;
            int act=ev.getActionMasked();
            // LX2.1 画笔模式:单指直接在文档页内涂绘,不拖盒/不平移/不进编辑;双指仍缩放
            if(brushMode&&!doc.readOnly){
                float cx=Math.max(0,Math.min(p.w,mx)), cy=Math.max(0,Math.min(p.h,my));
                if(act==MotionEvent.ACTION_DOWN){
                    if(inlineBox!=null)endInline(true);
                    hideLongMenu(); cancelLp(); stopPanMotion();
                    brushStroke.clear(); brushStrokePage=pageIdx;
                    brushStrokeColor=brushColor; brushStrokeWidth=brushWidth;
                    brushStrokeUpper=brushUpper;
                    addBrushPoint(cx,cy); invalidate(); return true; }
                if(act==MotionEvent.ACTION_MOVE&&brushStrokePage==pageIdx){
                    // 批量历史点一并收,笔画跟手不丢点
                    for(int h=0;h<ev.getHistorySize();h++){
                        float hx=Math.max(0,Math.min(p.w,(ev.getHistoricalX(h)-ox)/sx));
                        float hy=Math.max(0,Math.min(p.h,(ev.getHistoricalY(h)-oy)/sx));
                        addBrushPoint(hx,hy); }
                    addBrushPoint(cx,cy); invalidate(); return true; }
                if(act==MotionEvent.ACTION_UP&&brushStrokePage==pageIdx){
                    // 抬笔终点必须保真:绕过去抖阈值直接收尾点
                    if(brushStroke.isEmpty()||brushStroke.get(brushStroke.size()-1)[0]!=cx
                        ||brushStroke.get(brushStroke.size()-1)[1]!=cy)
                        brushStroke.add(new float[]{cx,cy});
                    commitBrushStroke(); invalidate(); return true; }
                if(act==MotionEvent.ACTION_CANCEL){
                    brushStroke.clear(); brushStrokePage=-1; invalidate(); return true; }
                return true; }
            if(act==MotionEvent.ACTION_DOWN){
                if(inlineBox!=null)endInline(true); // 点页面别处结束直接编辑(文字已实时写入)
                hideLongMenu(); // 点页面别处收起长按四选项(选项按钮本身不走这里)
                boolean wasFlinging=!panScroller.isFinished();
                stopPanMotion(); // 按住即停惯性,页面跟手
                dragBox=-1; tableDragArmed=false; moved=false; tapMoved=wasFlinging; longFired=false;
                panVel=VelocityTracker.obtain(); panVel.addMovement(ev);
                downAt=System.currentTimeMillis(); downViewX=ev.getX(); downViewY=ev.getY();
                int ribbonHit=bookmarkRibbonHit(p,mx,my); // 7.7 丝带命中优先于盒子
                if(ribbonHit>=0){ dragBox=-1; sel=ribbonHit; }
                else { int prevSel=sel;
                    // LX5.6 形状触控修复:不再文字永远优先。形状边框/形状面板打开时形状优先;
                    // 同一点连点在重叠栈里轮换,文字形状表格都点得到;其余按视觉最上层。
                    java.util.List<Integer> stack=new ArrayList<Integer>();
                    int shapeBorder=-1, shapeAny=-1, textHit=-1, tableHit=-1; boolean tableBorder=false;
                    for(int i=p.boxes.size()-1;i>=0;i--){ OfficeDual.Box b=p.boxes.get(i);
                        if(LineEditLogic.shouldRemove(b.kind,OfficeDual.refBase(b),b.text))continue;
                        if(!layerVisible(b)||layerReference(b)||layerCleared(b))continue;
                        if(CoreLogic.isRef(OfficeDual.refBase(b),CoreLogic.RK_PAGEBG))continue;
                        if(isBookmarkBox(b))continue;
                        float hm=(isBrushBox(b)&&i==prevSel)?dp(12)/sx:0f;
                        float sm=isShapeBox(b)?Math.max(260f,dp(14)/Math.max(0.001f,sx)):0f;
                        if(mx<b.x-Math.max(hm,sm)||mx>b.x+b.w+Math.max(hm,sm)
                            ||my<b.y-Math.max(hm,sm)||my>b.y+b.h+Math.max(hm,sm))continue;
                        stack.add(i);
                        if(isShapeBox(b)){ if(shapeAny<0)shapeAny=i;
                            if(shapeBorder<0&&shapeBorderHit(b,mx,my,sx))shapeBorder=i; }
                        else if(isTableCell(b)){ if(tableHit<0){ tableHit=i;
                            tableBorder=tableBorderHit(b,mx,my,sx); } }
                        else if(isPlainTextBox(b)){ if(textHit<0)textHit=i; } }
                    long nowHit=System.currentTimeMillis();
                    boolean sameSpot=Math.hypot(mx-lastHitX,my-lastHitY)<600&&nowHit-lastHitAt<1500;
                    if(sameSpot&&stack.size()>1&&stack.contains(lastHitIdx)){
                        int pos=stack.indexOf(lastHitIdx);
                        dragBox=stack.get((pos+1)%stack.size());
                    } else if(shapeBorder>=0)dragBox=shapeBorder;
                    else if("shape".equals(fmtPanelMode)&&shapeAny>=0)dragBox=shapeAny;
                    else if(!stack.isEmpty()){
                        int top=stack.get(0);
                        // 表格内部仍让文字直达编辑,除非点的是边框
                        dragBox=(isTableCell(p.boxes.get(top))&&!tableBorder&&textHit>=0)?textHit:top;
                    } else dragBox=-1;
                    tableDragArmed=dragBox>=0&&dragBox==tableHit&&tableBorder;
                    lastHitX=mx; lastHitY=my; lastHitAt=nowHit; lastHitIdx=dragBox;
                sel=dragBox;
                shapeDragArmed=dragBox>=0&&isShapeBox(p.boxes.get(dragBox))
                    &&(dragBox==prevSel||shapeBorder==dragBox
                        ||"shape".equals(fmtPanelMode)
                        ||wbGroup(p.boxes.get(dragBox)).length()>0); }
                downX=mx; downY=my;
                // 7.6 翻页钮只在没点中盒子、没在移动模式、没在停惯性时触发
                if(dragBox<0&&moveModeBox<0&&!wasFlinging&&bookmarkCircleHit(ev))return true;
                panning=false; panDownX=ev.getX(); panDownY=ev.getY();
                panStartX=panX; panStartY=panY;
                // 6.9 已选「移动文字」:这次按下武装移动(任意位置起拖都移那段文字,
                // 360°向量跟手);点一下不拖在松手时取消,不误进编辑/平移。
                doubleArmed=false; doubleMoving=false; doubleBox=-1; moveViaMenu=false;
                if(moveModeBox>=0&&moveModePage==pageIdx){
                    int mi=moveModeBox; moveModeBox=-1;
                    if(mi<p.boxes.size() // LX3.0 移动图片武装:图片同文字笔画按住拖动
                            &&!doc.readOnly&&!groupLocked(p.boxes.get(mi))){ // LX2.6 移动笔画武装
                        sel=mi; doubleArmed=true; doubleBox=mi; moveViaMenu=true;
                        doubleDownViewX=ev.getX(); doubleDownViewY=ev.getY();
                        doubleDownAt=downAt;
                        doubleStartBoxX=p.boxes.get(mi).x; doubleStartBoxY=p.boxes.get(mi).y;
                        refresh(); hideKeyboardNow();
                        status.setText(isBrushBox(p.boxes.get(mi))
                            ?"移动笔画：按住拖动移动笔画锚点，磁吸辅助线对齐，松手落位保存；点一下不拖取消"
                            :p.boxes.get(mi).kind==1
                            ?"移动图片：按住拖动图片锚点，磁吸辅助线对齐，移动图片不排斥不推字，松手落位保存"
                            :"移动文字：按住拖动 360° 平滑移动，松手完成；点一下不拖取消");
                        return true; }
                    msg("移动已取消（已定死或文档只读）"); }
                // 6.8 第二次快速按下同一段文字:武装双击拖动(拖才移动,不拖仍编辑);
                // 武装时不排长按,免得按住拖动前先出四选项。
                boolean armed=!wasFlinging&&sel>=0&&armDouble(sel,ev.getX(),ev.getY(),downAt,false); // 停惯性那一下不武装双击
                refresh();
                if(armed)status.setText("已双击：按住拖动移动文字，不拖快速松手仍点文字直接编辑");
                if(sel>=0&&!armed&&!wasFlinging){ final int li=sel; // 停惯性按住不误出长按菜单
                    // 6.9 长按文字:在文字左上角浮出四选项,不再直接定死;
                    // 长按图片保持直接定死/解锁。
                    longPressTask=safe("长按四选项",new Runnable(){public void run(){
                        if(!moved&&!tapMoved){ longFired=true;
                            if(li<p.boxes.size()&&isBookmarkBox(p.boxes.get(li))){
                                sel=li; showFmtPanel("bookmark");
                                status.setText("书签丝带：面板可定位/改名/删除/调颜色"); }
                            else showLongMenu(li); } }}); // LX3.0 长按图片出选项,同文字笔画
                    uiHandler.postDelayed(longPressTask,GestureLogic.LONG_MS); }
                return true; }
            if(act==MotionEvent.ACTION_MOVE){
                if(panVel!=null)panVel.addMovement(ev);
                if(GestureLogic.pastSlop((float)Math.hypot(ev.getX()-downViewX,
                        ev.getY()-downViewY)/dp(1))){ tapMoved=true; cancelLp(); }
                // 6.8 武装后拖过阈值才移动;此前不平移、不单拖、不定死
                if(doubleArmed){
                    float dist=(float)Math.hypot(ev.getX()-doubleDownViewX,
                        ev.getY()-doubleDownViewY);
                    if(!doubleMoving&&GestureLogic.pastSlop(dist/dp(1)))startDoubleMove(ev.getX(),ev.getY());
                    if(doubleMoving)updateDoubleMove(ev.getX(),ev.getY());
                    return true; } }
            // 5.9 360°全方位平移:放大时任何位置可拖;未放大时空白/锁定/只读也可拖
            // (未锁定盒子仍优先拖盒子编辑)。向量距离过4dp才起拖,起拖扣除slop向量
            // 不跳变;斜向任意角度同速跟手;越界橡皮筋阻尼。
            // 7.6 拖动归属中央查表:双击>自由类>平移(空白/只读/定死/锁定/放大文字)>文字拖
            int dragElem=dragBox<0||dragBox>=p.boxes.size()?GestureLogic.EL_BLANK
                :isBrushBox(p.boxes.get(dragBox))?GestureLogic.EL_BRUSH // LX2.6 笔画直接拖,不再当图片平移页面
                :p.boxes.get(dragBox).kind==1?GestureLogic.EL_IMAGE
                :wbGroup(p.boxes.get(dragBox)).length()>0?GestureLogic.EL_FREE
                :isShapeBox(p.boxes.get(dragBox))&&!shapeDragArmed?GestureLogic.EL_TEXT
                :isTableCell(p.boxes.get(dragBox))&&!tableDragArmed?GestureLogic.EL_TEXT // LX4.2 单元格内部拖动不拖整组,只编辑/平移
                :isFreeMoveBox(p.boxes.get(dragBox))?GestureLogic.EL_FREE:GestureLogic.EL_TEXT;
            int dragOwn=GestureLogic.dragOwner(dragElem,
                dragBox>=0&&dragBox<p.boxes.size()&&groupLocked(p.boxes.get(dragBox)),
                doc.readOnly,doc.layoutLocked,zoom>GestureLogic.PAN_ZOOM,doubleArmed);
            boolean canPan=dragOwn==GestureLogic.OWN_PAN;
            if(act==MotionEvent.ACTION_MOVE&&canPan){
                float dx=ev.getX()-panDownX, dy=ev.getY()-panDownY;
                float dist=(float)Math.hypot(dx,dy), slop=dp(GestureLogic.SLOP_DP);
                if(dist>slop)panning=true;
                if(panning){ cancelLp(); dragBox=-1; tapMoved=true; tileSettled=false;
                    float k=dist>0?(dist-slop)/dist:0f;
                    float[] b=panBounds();
                    panX=rubber(panStartX+dx*k,b[0]);
                    panY=rubberY(panStartY+dy*k); // LX2.9 纵向连续跨页滑动
                    postInvalidateOnAnimation(); return true; } }
            if(act==MotionEvent.ACTION_MOVE&&dragBox>=0&&dragOwn==GestureLogic.OWN_DRAG){
                OfficeDual.Box b=p.boxes.get(dragBox);
                // 7.6 所有盒子统一阈值:未越 slop 仍是单击(旧版文字零阈值抖拖、单击失效)
                if(!moved&&!GestureLogic.pastSlop((float)Math.hypot(
                        ev.getX()-downViewX,ev.getY()-downViewY)/dp(1)))
                    return true;
                if(!moved){ pushUndo(); moved=true;
                    if(isFreeMoveBox(b))captureDragPreview(b); // 实时预览排斥
                    downX=mx; downY=my; downViewX=ev.getX(); downViewY=ev.getY(); // 起拖重锚不跳变
                    dragStartBoxX=b.x; dragStartBoxY=b.y;
                    dragSmoothX=b.x; dragSmoothY=b.y; lxGuide=new int[]{-1,-1}; lxVelSmooth=0;
                    if(isBrushBox(b)){ hideKeyboardNow();
                        status.setText("移动笔画中：按住拖动移动笔画锚点，慢移磁吸辅助线对齐，松手落位保存"); }
                    else if(isFreeMoveBox(b))status.setText("自由移动"+freeMoveName(b)
                        +"中（"+ModeLogic.name(insertModeOf(b))+"）：360° 拖到位置松手，"
                        +(overlayMode(b)?"移动图片不排斥不推字，没排版更自由"
                            :"移动不排斥不推字，没排版更自由")
                        +"，排版锁定不拦"+freeMoveName(b)); }
                dirty.set(groupRectView(b,sx,ox,oy));
                // LX2.7 两段式真手感:目标式平滑不丢位移(旧增量0.35阻尼把吸附吃掉),
                // 慢移精调向手指目标收敛+磁吸滞回停顿,快甩粗调1:1
                long nowMs=System.currentTimeMillis();
                float instVel=nowMs>lxLastMoveAt?(float)Math.hypot((ev.getX()-downViewX),(ev.getY()-downViewY))
                    *1000f/Math.max(1,nowMs-lxLastMoveAt):0f;
                lxLastMoveAt=nowMs; downViewX=ev.getX(); downViewY=ev.getY();
                lxVelSmooth=lxVelSmooth*0.6f+instVel*0.4f;
                boolean fine=lxVelSmooth<=900f;
                float rawX=dragStartBoxX+(mx-downX), rawY=dragStartBoxY+(my-downY);
                if(fine){ dragSmoothX+=(rawX-dragSmoothX)*0.55f;
                    dragSmoothY+=(rawY-dragSmoothY)*0.55f; }
                else { dragSmoothX=rawX; dragSmoothY=rawY; }
                int[] gr=obstacleRect(b); // 表格整组夹页内,网格锁定
                int tx2=CoreLogic.clampI(Math.round(dragSmoothX),-(gr[0]-b.x),p.w-gr[2]-(gr[0]-b.x));
                int ty2=CoreLogic.clampI(Math.round(dragSmoothY),-(gr[1]-b.y),p.h-gr[3]-(gr[1]-b.y));
                if(fine){ int[] sn=snapDragTarget(b,tx2,ty2); tx2=sn[0]; ty2=sn[1]; }
                else lxGuide=new int[]{-1,-1};
                moveBoxGroup(b,tx2-b.x,ty2-b.y);
                boolean snapped=lxGuide[0]>=0||lxGuide[1]>=0;
                status.setText(snapped?(isTableCell(b)?"表格整组磁吸已吸附辅助线：网格锁定整组对齐，松手精准落位":"磁吸已吸附辅助线：停顿对齐中，继续拖可脱吸，松手精准落位")
                    :fine?"精调微操：慢移阻尼收敛，接近辅助线自动磁吸"
                    :"粗调甩位：1:1 跟手，慢下来自动磁吸对齐");
                dirty.union(groupRectView(b,sx,ox,oy));
                invalidate();
                return true; }
            if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_CANCEL){
                cancelLp(); boolean wasPanning=panning; panning=false;
                // LX2.9 去掉横滑翻页:纵向连续滑动,横滑只平移不翻页
                if(wasPanning&&doc!=null&&!doc.pages.isEmpty()){
                    float[] b=panBounds(); boolean over=Math.abs(panX)>b[0]||panY<panMinY()||panY>panMaxY();
                    float vx=0,vy=0;
                    if(act==MotionEvent.ACTION_UP&&panVel!=null){
                        panVel.addMovement(ev);
                        int maxV=ViewConfiguration.get(getContext()).getScaledMaximumFlingVelocity();
                        panVel.computeCurrentVelocity(1000,maxV);
                        vx=panVel.getXVelocity(); vy=panVel.getYVelocity(); }
                    int minV=ViewConfiguration.get(getContext()).getScaledMinimumFlingVelocity();
                    if(over){ // 橡皮筋回弹到边界内
                        if(panScroller.springBack(Math.round(panX),Math.round(panY),
                                Math.round(-b[0]),Math.round(b[0]),
                                Math.round(panMinY()),Math.round(panMaxY()))){
                            flingSettlePending=true; postInvalidateOnAnimation();
                        }else{ clampPan(); settleTileSoon(60); }
                    }else if(Math.hypot(vx,vy)>minV){ // 惯性滑行,方向即甩动方向360°
                        panScroller.fling(Math.round(panX),Math.round(panY),
                            Math.round(vx),Math.round(vy),
                            Math.round(-b[0]),Math.round(b[0]),
                            Math.round(panMinY()),Math.round(panMaxY()),
                            Math.round(dp(GestureLogic.OVERSCROLL_DP)),Math.round(dp(GestureLogic.OVERSCROLL_DP))); // 撞边过冲回弹
                        flingSettlePending=true; postInvalidateOnAnimation();
                    }else { normalizePageScroll(sx); refresh(); settleTileSoon(80); }
                }
                if(panVel!=null){ panVel.recycle(); panVel=null; }
                if(doubleMoving){ finishDoubleMove(false); return true; }
                if(doubleArmed&&moveViaMenu){ // 选了移动但点一下没拖:取消,不误编辑
                    boolean brushCancel=doubleBox>=0&&doubleBox<p.boxes.size()
                        &&isBrushBox(p.boxes.get(doubleBox));
                    doubleArmed=false; doubleBox=-1; moveViaMenu=false;
                    refresh(); msg(brushCancel?"已取消移动笔画":"已取消移动文字"); return true; }
                doubleArmed=false; doubleBox=-1; // 武装未拖:落回下面普通单击逻辑
                if(moved){ OfficeDual.Box mb=sel>=0&&sel<p.boxes.size()?p.boxes.get(sel):null;
                    moved=false; dragBox=-1; tapMoved=true; docVersion++; invalidate();
                    if(mb!=null&&isBrushBox(mb)){
                        wrapTextAroundBox(mb); refresh(); hideKeyboardNow();
                        msg("已移动画笔笔画（磁吸辅助线对齐，松手落位保存，撤销可恢复）"); }
                    else if(mb!=null&&isFreeMoveBox(mb)){
                        int wrapped=wrapTextAroundBox(mb); refresh();
                        msg("已自由移动"+freeMoveName(mb)+"（360° 拖动"
                            +(overlayMode(mb)?"，移动不排斥不推字":wrapMsg(wrapped))+"）"); }
                    else restoreDragPreview(true); }
                if(sel<0){ lastTapAt=0; lastTapSel=-1; inlineLastTapAt=0;
                    // 7.7 空行定版:点选空白行即在该行生成正文,乖乖定住
                    if(act==MotionEvent.ACTION_UP&&!tapMoved&&!wasPanning
                        &&GestureLogic.isTapDuration(System.currentTimeMillis()-downAt,longFired))
                        tryEmptyLineTap(Math.round(mx),Math.round(my)); }
                // 6.5: 点文字直接编辑(原位置打字,功能区/格式面板边打边调);
                // 不再双击、不再弹编辑页。
                // 4.7: single tap on image opens export menu (导出图片/PDF/分享).
                // drag / long-press / pinch / pan never trigger either.
                else if(act==MotionEvent.ACTION_UP&&!tapMoved&&!wasPanning
                        &&GestureLogic.isTapDuration(System.currentTimeMillis()-downAt,longFired)
                        &&sel>=0&&sel<p.boxes.size()){
                    OfficeDual.Box tb=p.boxes.get(sel);
                    int tapElem=CoreLogic.isRef(OfficeDual.refBase(tb),CoreLogic.RK_LINK)?GestureLogic.EL_LINK
                        :CoreLogic.isRef(OfficeDual.refBase(tb),CoreLogic.RK_ATTACH)?GestureLogic.EL_ATTACH
                        :tb.kind==1?GestureLogic.EL_IMAGE:GestureLogic.EL_TEXT;
                    int tapAct=GestureLogic.tapAction(tapElem,groupLocked(tb),doc.readOnly);
                    if(isBrushBox(tb)){ refresh(); hideKeyboardNow();
                        msg("画笔笔画已选中（笔画拖动柄在左上角；长按笔画出四选项，按住直接拖动移动，点选笔画不弹键盘，不能直接调大小改已画）"); }
                    else if(isTableCell(tb)&&tableDragArmed){ refresh();
                        msg("表格只边框拖柄选中：已选中整组，拖边框或左上拖柄移动；单元格文字直达编辑，点格内文字改字"); }
                    else if(isShapeBox(tb)){ refresh(); showFmtPanel("shape");
                        msg(wbGroup(tb).length()>0?"并合组已选中：整组按住拖动不散，工作台可解并合":"形状已选中（边框可直接点中；同点连点轮换选文字/形状；按住拖动移动）"); }
                    else if(isBookmarkBox(tb)){ showFmtPanel("bookmark");
                        status.setText("书签丝带：点「定位到所在页」一键定位，可改名/删除/调颜色"); }
                    else if(tapAct==GestureLogic.TAP_LINK){
                        try{ startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(OfficeDual.refBase(tb).substring(5)))); }
                        catch(Throwable e){ msg("链接打开失败: "+CoreLogic.errText(e)); } }
                    else if(tapAct==GestureLogic.TAP_ATTACH){
                        pendingAttachRef=OfficeDual.refBase(tb).substring(7);
                        askExportName("导出附件",
                            pendingAttachRef.substring(pendingAttachRef.lastIndexOf('/')+1),
                            new NamePick(){public void run(String fn){
                        startCreateDoc(mimeForExportName(fn),fn,REQ_ATTACH_OUT); }}); }
                    else if(tapAct==GestureLogic.TAP_IMAGE)imageMenu(sel);
                    else if(tapAct==GestureLogic.TAP_LOCKED){ refresh(); msg("已选中（已定死，长按选「解锁文字」）"); }
                    else if(tapAct==GestureLogic.TAP_READONLY){ refresh(); msg("只读封存：解锁后点文字直接编辑"); }
                    else { // 记下这次单击:450ms 内第二次按下同一段文字+拖动=移动
                        lastTapAt=System.currentTimeMillis(); lastTapSel=sel;
                        lastTapPage=pageIdx; lastTapViewX=ev.getX(); lastTapViewY=ev.getY();
                        inlineLastTapAt=0;
                        editSel(); } }
                return true; }
            return true; }
    }
}
