#!/bin/sh
set -e
cd "$(dirname "$0")"
ROOT=$HOME/workspace/android-cloud
SDK=$HOME/workspace/apk-toolchain/pack-b/android-sdk
export JAVA_HOME=$HOME/workspace/apk-toolchain/pack-b/jdk17
export PATH=$JAVA_HOME/bin:$PATH
BT=$SDK/build-tools/35.0.1
AJAR=$SDK/platforms/android-35/android.jar
APKTOOL=$HOME/workspace/apk-toolchain/pack-b/tools/apktool_3.0.3.jar
OUT=$ROOT/LX-Office.apk
echo "== javac + d8 =="
rm -rf classes dex && mkdir -p classes dex
find src -name '*.java' > /tmp/lx-srcs.txt
$JAVA_HOME/bin/javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$AJAR" -d classes @/tmp/lx-srcs.txt
$BT/d8 --lib "$AJAR" --min-api 24 --output dex $(find classes -name '*.class')
mv dex/classes.dex dex/classes2.dex
echo "== apktool =="
$JAVA_HOME/bin/java -jar "$APKTOOL" b decoded -f -o unsigned.apk
python3 - <<'PY'
import zipfile, shutil
shutil.copy("unsigned.apk","injected.apk")
with zipfile.ZipFile("injected.apk","a",zipfile.ZIP_DEFLATED) as z:
    z.write("dex/classes2.dex","classes2.dex")
PY
$BT/zipalign -f -p 4 injected.apk aligned.apk
KS_PASS=$(head -n1 "$ROOT/build/.ks-pass")
$BT/apksigner sign --ks "$ROOT/build/gitdroid2.keystore" --ks-key-alias gitdroid --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" --out "$OUT" aligned.apk
unset KS_PASS
$BT/apksigner verify --verbose --print-certs "$OUT" | head -5
$BT/zipalign -c -p 4 "$OUT" && echo "zipalign OK"
$BT/aapt dump badging "$OUT" | head -5
python3 - <<'PYEOF'
d=open("dex/classes2.dex","rb").read()
for kw in ["书签丝带贴页顶垂挂","书签丝带：单击展开列表","顶部固定栏恢复上面显示","弹出面板放侧边灰色区","选形状插入（9宫格预览，点格插入）：","未选中形状：点上面9宫格预览格插入","形状面板按钮已插入","空文字已放进工作台","灰色提示不会上屏不会导出","已删掉 ","处旧占位文字","工作台文字已删除删空","⌫ 删一字","删后一字 ⌦","已经删到开头，没有字可删","退格删字，删空就是空","没有可上屏的件","表格几行（先选行，再选列，最小1×2）","预览空白处拖动左右上下360度无死角移动","双指缩放平移","双击回正","适屏回正","工作台预览已适屏回正","已放进工作台整组不分散","整组不分散","文字大小（选了立刻变）","文字颜色（选了立刻变）","文字大小已选 ","文字颜色已选","拖任意格整表一起动","工作台已删整张表格","工作台已打开（左侧灰区，图层在右侧对面）","预览与上屏同画法所见即所得","工作台辅助线只提示松手轻吸不固定","已并合上屏（预览与上屏同画法，样子不变）","形状「","已放进工作台预览","预览放大 +","预览缩小 −","大画面","删除文字","删除选中件","字号 +","件放大","工作台文字已删除","并合上屏","整组拖动永远不散","形状边框可直接点中","同点连点轮换","样品全部真图层可编辑","蓝绿配色层次留白","点格内改字","样品已打开","文字编辑无框一行","去掉大蓝框选框残影重影","只一行文字光标","键盘页面不跳","手机端自适应画面","手机与平板宽度三档布局","顶栏、页签、面板、图层、工具栏不挤不溢出","小屏折叠横滑","图层面板手机上是右侧覆盖抽屉不挤页面","旋转自动重排","手机平板自适应档位","图片预览 · ","图片预览解不了","查看 SVG 源码","SVG 矢量渲染","TIFF ","已挂载附件 ","附件挂载","选择附件文件挂载","文件挂载了附件 · 先打开哪个","打开主文件","先打开副文件","附件列表 · 选择打开或提取","提取附件","打开副文件","批量选择","批量选择模式","已选 ","全选","反选","批量移除","批量彻底删除","再次确认批量彻底删除","已批量移除 ","已批量彻底删除 ","移除不是删除，全部进移除站","彻底删除不进移除站","DOCX 导出：能导入就能导出","导出 .docx","Word锚定保留画作","画笔笔画 ","DOCX锚定导出","导入白名单","不支持导入 · 已明确拒绝","支持导入(白名单)","未知格式明确拒绝","不会假装打开","只支持导出,不支持导入",".uols 模板加宏","宏未执行","白名单外未知文件跳过","LX Office 7.3","9宫格正方形面板，点格选择","9宫格正方形面板","形状9宫格预览面板","字体预览","字号预览","颜色预览","行距段距预览","表格网格预览","上标预览","上标工作台：先并合文字再上屏","上标工作台：底字","先并合文字再上屏","输入预览","+ 上标组合（底字+上标字先并合，拼好才上屏）","画笔预览大小","预览即实际粗细","画笔颜色 · 左右滑动选色","设计样式 · 下面空白是样式预览","样式预览","设计样式预览","纸张方向（全部页）· 下面是方向预览","方向预览","纸张方向预览","书签预览","书签丝带预览","家族格式统一升级",".uolx/.uolm/.uolt 同升格式1.7矢量画笔向2.0","能力边界不变","旧文件与旧PNG笔画原路可读",".uols结构画笔不动","格式1.7矢量画笔","图片格式用户自选","透明默认 PNG","JPEG（丢透明","画笔矢量路径","新笔画存点列不再存PNG","载荷瘦身可缩放不糊","旧PNG笔画","PDF套不动","搜索栏完整可见按钮横滑不挤","保存最近登记持久自愈","重启最近不丢","搜索文件","保存并退出进最近文件可见","已进最近文件，点开可继续编辑","移除站弹窗单层不叠影","批量清空移除站","画笔删除彻底删除","画笔笔画已彻底删除，不进移除站","删除笔画（彻底）","已清理旧画笔条目","移除站 / 回收站","移除不是删除","已移除到移除站","可恢复","彻底删除","清空移除站","已从移除站恢复","画笔顺畅平滑","历史采样点去抖","保角弧长加权平滑","中点二次贝塞尔","直线不凹凸曲扭","尖角细节保留","保存按钮合并","保存并退出","保存当前页面并退出","已保存并退出：","开始页签不再重复保存","添加表格防重叠","连续点不堆叠","表格数量已达上限","单页最多 ","防重叠落位","已找空位不堆叠","本页已满，已开新页","书签丝带贴页顶垂挂","误触表格大范围修复","文字命中优先于表格","表格只边框拖柄选中","单元格文字直达编辑","上标贴文字左上角","左上角","整段左上锚定缩小抬高，不压字","✕ 关闭面板","面板已关闭，文档还在编辑中","保存当前页面，退出该页面回首页","图片简单上下层","长按图片出选项","移动图片","定死图片","移除图片","移动图片不排斥不推字","没排版更自由","图片已移到下层","图片已移到上层","当前页代码","图层锚点","LX结构","无XML无rels,不冒充兄弟格式","点文字直接编辑","原位原字号","com.lx.office","锚点图层内核","原位行编辑","项目符号/编号已取消","再点转编号","重复点取消,不累加","书签小圆圈","下面是书签丝带预览","编辑文字不放大聚焦","原缩放原字号原位置一行编辑","不用排版不用流式","文字自动对齐辅助线","零排斥","四维磁吸","两段式粗调精调","单画笔涂绘","调色板","画家算法","粗调甩位","精调微操","图层侧边拖动重排","按住行上下拖动重排","行跟手其他行让位","松手落位","选中蓝底","背景","页面底 · 最底层","混合模式：","Fx效果：","不透明度 ","复制图层","清除图层","重命名","移除图层","水平翻转","垂直翻转","向下合并图层","统一图层可见性","添加图层蒙版","创建选区","锁定透明度","创建剪贴蒙版","滤镜：","创建时间","画布尺寸","一共画了几笔","作画耗时","颜色模式","文件大小","另存为","修复草稿","画布调整","图像调整","翻转画布水平","翻转画布垂直","画布盖印","颜色配置","本地离线","导出为图片","导出 .pdf","导出 .png 长图","导出自动检测","导出 ","空白文档","渲染 PPI","样板模板","在线简历样板","版本号 7.3","创建时定版，之后不能再改","页边距","字数","导出自动检测",".uolx 无宏无附件",".uolm 只支持宏不支持附件",".uolt 只附件不支持宏","双层魔数","内置 .sha256","无 XML 无 rels","application/vnd.uol.document+oxps","RGB/ARGB","sRGB","强校验","批量脚本","最近","星标","样本","行距/段距融合","融合预设","行距 ","段距 ","颜色模式（创建时定版","ARGB 单色板","CMYK 单色板","创建定版不能再改","画笔颜色","设计样式","画笔细度","0.1到35可调","上层覆盖文字","下层背景衬文字","画笔直接画在文档页内","在页面上直接划动涂绘，不弹窗画板","笔画已直接画在文档页内，独立锚点图层","细度只影响新笔画","不能直接调大小改已画","完成画笔","对齐（统一合并一个按钮）","锚点对齐全部图层","笔画原位精确贴包围盒","松手不自动选中","画笔模式不误弹键盘","面板展开缩放不跳","旧文件笔画一并恢复显示","代码排版恢复：当前页代码","应用到当前页","代码排版已应用到当前页","文字编辑工具栏已出现","字号步进实时生效","粗斜下划删除高亮字色对齐一键切换","沿用LX现有按钮样式","高亮已切换","字体颜色已切换","删除线","两端对齐","分散对齐","当前字号数值","长按笔画出四选项","移动笔画","按住拖动移动笔画锚点","磁吸辅助线对齐，松手落位保存","点选笔画不弹键盘","笔画拖动柄","移到上层","移到下层","删除笔画（彻底）","笔画已定死","导出前预览核对","预览核对:","坐标检测通过","文字重叠","缺媒体","位置没问题,继续导出","先不导出,回去改","OFD矢量:固定坐标","三后缀全量状态恢复","lx/layers.bin","唯一ID/DeltaX/对齐换行","磁吸已吸附辅助线","接近辅助线自动磁吸","松手精准落位","打下一行上文原位可见不卷","表格整组磁吸已吸附辅助线","图层拖动1:1跟手","草稿已自动保存","纵向连续滑动看页","纵向连续滑动 · 当前第","页 · 纵向连续滑动","文档纵向连续滑动看页","已完成编辑","工具栏已收起：点文字直接编辑","代码视图 · 当前页代码可编辑","当前页代码（可编辑）","标记说明：= 标题","- 列表，+ 编号","结构·不用编辑","LX结构只读折叠","看不懂没关系","展开结构说明（只读，不用编辑）","保存并应用到当前页","默认就是当前页代码","11 开头","定位办公绘画格式","字体按用字子集","字体按用字子集瘦身","例子对照","边看边学","代码与页面效果对照","改一行预览变哪","页面效果预览","例子对照表","标题例子","居中例子","大字例子","加粗例子","图层坐标","这是例子对照，不会改你的文档","代码片段","点一下插入光标处","已插入代码片段","改字即可，下方预览对照已更新","样品代码（独立显示，不覆盖当前页）","插入样品到当前页","样品已插入当前页代码","样品预览（样品代码效果，不覆盖当前页）","当前页预览（当前页代码效果","样品预览 · 与当前页预览分开标注","样品练习区（独立练习，不覆盖当前页）","表格样品","#table(columns: 2, [项目], [数量], [苹果], [3], [香蕉], [5])","表格样品 2列,单元格整组网格可拖","#highlight(fill: yellow)[背景色样品文字]","#rect(fill: lightblue)[背景色数据 128]","背景色样品","下层色块","黄色背景下层色块衬文字","代码简化大法","统一指向中央","表驱动","UOTX/X","导出 .uols","模板加宏","兄弟格式双套","强校验通过 宏绝不自动执行","表格导出 MD 真表格","表头、分隔行、竖线转义","导入.micb","导入 .micb 打开解压","口令校验通过，已解压恢复文档","导出分支格式标注",".uotx · UOTX/X 10031-3（推荐 · 完整说明）",".uotx · UOTX 10031-1 (1.5)（体积小）","后缀 .uotx · 编号 10031-3","后缀 .uotx · 编号 10031-1 (1.5)","这是兄弟格式 .uotx 双套，不是 .uolx 11031-7","11031-7","11032-8","11036-4","导出 .uols · 编号10034-8 · 版本1.0 · 模板加宏","10034-8","全部格式版本编号同步",".uols 序列编号 10034-8","调整面板紧凑覆盖不挤页面","面板紧凑覆盖不挤页面，页面保持可见位置"]:
    assert kw.encode() in d, "CHECK FAIL missing "+kw
assert b"select-all" not in d, "CHECK FAIL select-all still in dex"
assert "全选全文".encode() not in d and "已全选".encode() not in d, "CHECK FAIL select-all text still in dex"
w=open("decoded/assets/webui/index.html",encoding="utf-8").read()
assert "select-all" not in w and '"全选"' not in w, "CHECK FAIL select-all button still in WebUI"
assert "编号预留".encode() not in d, "CHECK FAIL reserved serial still in dex"
assert "页内编辑".encode() not in d, "CHECK FAIL old edit-entry text still in dex"
assert "还没在编辑".encode() not in d, "CHECK FAIL finish-check prompt still in dex"
assert "页内编辑" not in w and ',"edit"]' not in w, "CHECK FAIL old edit button still in WebUI"
for bad in ["排斥模式","叠加模式","重叠模式","图片绕排","系统打印服务","UOTP ·","WEIF 协议","PDF 转 UOTX","UOTX 转 PDF","分享文件","云盘","云同步","云端"]:
    assert bad.encode() not in d, "CHECK FAIL "+bad+" still in dex"
    assert bad not in w, "CHECK FAIL "+bad+" still in WebUI"
assert b"image-wrap" not in d and "image-wrap" not in w and "modebar" not in w and "m-repel" not in w, "CHECK FAIL image wrap/modebar still present"
assert "LX 文档（推荐）".encode() not in d and "LX 文档（体积小）".encode() not in d, "CHECK FAIL generic branch cards still in dex"
assert "面板展开页面下移让位".encode() not in d, "CHECK FAIL panel-pushes-page text still in dex"
assert "关闭文档并自动保存".encode() not in d, "CHECK FAIL bare X close-doc still in dex"
assert '"save"' not in w and '"保存","save"' not in w, "CHECK FAIL duplicate save button still in WebUI start tab"
assert "版本号 5.8".encode() not in d, "CHECK FAIL stale version 5.8 still in dex"
assert "版本号 7.2".encode() not in d and "LX Office 7.2".encode() not in d, "CHECK FAIL stale 7.2 display still in dex"
assert "按钮文字防重叠".encode() in d, "CHECK FAIL button overlap fix missing"
print("CHECK PASS LX Office 7.3")
PYEOF
ls -l "$OUT"; sha256sum "$OUT"
