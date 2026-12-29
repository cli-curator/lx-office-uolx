# LX Office 与 .uolx 办公绘画格式 / LX Office and the .uolx Office-Drawing Format

LX Office 7.3：按钮文字全面防重叠审计（中央 fitBtnText 一处：长字自动小一号、多行行距、去默认最小宽硬挤；顶栏/功能区/9宫格/工作台/图层/文字工具栏/长按浮条/代码视图/WebUI 全走中央），含 7.2 全面板审计，下面空白能预览的改预览（形状9宫格/字体/字号/颜色/行距/表格/上标/输入），不能预览的改9宫格正方形面板；上标工作台先并合文字再上屏。/ LX Office 7.3 audits button-text overlap everywhere (one central fitBtnText: long labels shrink a step, multi-line spacing, no default minimum-width squeezing; top bars, ribbon, 9-grids, workbench, layers, text toolbar, long-press menu, code view and WebUI all share it), including the 7.2 all-panel audit every pop-up panel: blank areas become previews where possible (shape 9-grid, font, size, color, spacing, table, superscript, input) and 9-grid square panels where not; the superscript workbench merges text first, then places it.

## 这是什么 / What this is
LX Office 是安卓本地办公绘画软件：不用流式排版，文字、图片、表格、形状与画笔笔画都是锚点图层，固定坐标、上下层、磁吸辅助线对齐。  
LX Office is a local Android office-drawing app: no flow typesetting; text, images, tables, shapes and brush strokes are anchored layers with fixed coordinates, stacking order and magnetic guides.

## 上位协议 / Umbrella protocol
WEIF 协议自有编号 **19003-1**（版本 1.5），与各格式编号分开；10031-1 只表示 `.uotx` 格式。见 `docs/protocols/PROTOCOL-WEIF.md`。  
The WEIF protocol's own serial is **19003-1** (v1.5), separate from all format serials; 10031-1 denotes the `.uotx` format only. See `docs/protocols/PROTOCOL-WEIF.md`.

## 全部格式版本编号 / All format versions and serials
| 后缀 / Extension | 编号 / Serial | 版本 / Version | 定位 / Role | 能力 / Capabilities |
|---|---|---|---|---|
| `.uotx` | 10031-1 | 1.5 | 10文档系 UOTX双套无XML / 10-series UOTX dual-suite, no XML | 双套并列 / Dual-suite |
| `.uotx` (UOTX/X) | 10031-3 | 1.5 | 10文档系 UOTX/X双套XML / 10-series UOTX/X dual-suite XML | XML完整说明 / Full XML spec |
| `.uols` | 10034-8 | 1.0 | 10文档系 模板加宏（对标 .dotm）/ 10-series template + macro (mirrors .dotm) | DOCX 家族 OPC/ZIP+XML，半流半声明 / DOCX-family OPC/ZIP+XML, half-flow half-declarative |
| `.uolx` | 11031-7 | 1.7 | 办公绘画文档 / Office-drawing document | 无宏无附件，.otf，RGB/ARGB / No macros or attachments, .otf, RGB/ARGB |
| `.uolm` | 11032-8 | 1.7 | 宏文档 / Macro-enabled document | 只宏无附件，.ttf，RGB/ARGB+sRGB/ICC / Macros only, .ttf, RGB/ARGB+sRGB/ICC |
| `.uolt` | 11036-4 | 1.7 | 模板文档 / Template document | 只附件无宏，.otf，RGB/ARGB+sRGB/ICC / Attachments only, .otf, RGB/ARGB+sRGB/ICC |
| `.part` | 12007-3 | 现行 / Current | 12压缩加密系 分卷 / 12-series split volumes | 分卷合并校验 / Split, merge, verify |
| `.micb` | 12007-9 | 现行 / Current | 12压缩加密系 加密封装 / 12-series encrypted package | 口令加密封装 / Password-encrypted package |

外部格式 `.pdf`/`.docx`/`.xlsx`/`.ofd`/`.md`/`.txt`/`.png`/`.jpeg` 为外部标准，无自有编号。 / External formats are external standards with no in-house serial.

## 仓库结构 / Repository layout
- `app/src/` 软件全部 Java 源码 / Complete Java app source
- `app/decoded/` Android 清单、资源与资产 / Android manifest, resources and assets
- `app/build-lx-apk.sh` 构建脚本 / Build script
- `format/FORMAT.md` 格式结构说明 / Format structure specification
- `format/src/` 格式核心源码 / Format core source
- `format/parser/uolx_parse.py` 只读解析器 / Read-only parser
- `format/samples/` 样品与生成脚本 / Samples and generator
- `format/sdk/uolx_preview.py` 独立预览引擎（HTML/PNG）/ Standalone preview engine (HTML/PNG)
- `format/sdk/uolx_build.py` 构建脚本引擎 SDK / Build-script engine SDK
- `format/sdk/README.md` SDK 中英双语说明 / Bilingual SDK guide
- `docs/BUILD.md` 构建说明 / Build guide
- `docs/protocols/` 10/11/12 三系正式协议（中英双语；12系只列编号）/ Formal 10/11/12 family protocols, bilingual (12-series serials only)
- `kernel/lx_kernel.py` 绘画办公内核独立可复刻模块（锚点图层/上下层/磁吸/两段式/代码标记/画家渲染）/ Standalone replicable painting-office kernel
- `kernel/README.md` 内核 API 与算法中英双语 / Kernel API & algorithms, bilingual
- `uols-branch/` .uols 模板加宏分支结构、SDK 与内核 / .uols template+macro branch structure, SDK and kernel

## 快速开始 / Quick start
解析样品 / Parse a sample:
```bash
python3 format/parser/uolx_parse.py format/samples/sample.uolx
```
构建软件 / Build the app: 见 `docs/BUILD.md` / See `docs/BUILD.md`.

构建样品并预览 / Build a sample and preview it:
```bash
python3 format/sdk/uolx_build.py format/samples/sdk-demo/demo.uolx-code -o demo.uolx
python3 format/sdk/uolx_preview.py demo.uolx -o demo.html --png demo.png
```

## 设计原则 / Design principles
- 没排版，更自由：零排斥，文字可重叠、可随便移动 / No typesetting, more freedom: zero repulsion; text may overlap and move anywhere.
- 所见即导出：导出前预览核对 / What you see is what exports: preview before export.
- 本地离线，无云端 / Local and offline, no cloud.
- 一切开源，造福使用者与程序员 / Everything open source, for users and programmers.

## 许可 / License
MIT，见 `LICENSE`。字体与第三方说明保留各自许可。 / MIT; see `LICENSE`. Fonts and third-party notices keep their own licenses.

## 状态 / Status
7.3（versionCode 64）按钮文字防重叠全面审计；7.2（versionCode 63）全面板预览/9宫格与上标工作台；7.1（versionCode 62）设计样式/纸张方向/书签预览；7.0（versionCode 61）画笔预览大小恢复（实时样线+圆点）、画笔颜色完整列出左右滑动选色、弹出面板按内容收高（设计样式一行按钮就一行高，不再全高占位）。6.9 版本号统一指向中央 APP_VERSION 一处，修复关于面板残留显示 5.8，首页/关于/页脚/WebUI/manifest 全部 6.9。6.8 顶部固定栏恢复上面显示（顶栏/页签/功能区固定不弹），只有弹出面板在右侧灰色区；6.7 书签修复：贴页顶垂挂燕尾丝带+竖排书签名，线条图标不用表情，预览与导出同尺寸；6.5 形状面板按钮常显不空白；6.4 工作台编辑文字可删字；6.3 工作台辅助线只提示松手轻吸；6.2 占位字不上屏；6.1 工作台预览无死角平移、表格最小1×2；6.0 工作台预览与上屏同画法、细辅助线；5.9 表格选行列整组不分散、文字大小颜色；5.8 形状选什么出什么；5.7 工作台预览不被按钮挤没；5.6 工作台在图层对侧灰区、预览放大；5.5 工作台并合上屏、形状触控不被文字抢。 / Version 7.3 (versionCode 64) fixes button-text overlap everywhere; version 7.2 (versionCode 63) adds all-panel previews/9-grids and the superscript workbench; 7.1 (versionCode 62) adds design/orientation/bookmark previews; 7.0 (versionCode 61) restores the brush-size preview (live sample stroke and dot), lists all brush colors in a horizontally scrollable strip, and sizes pop-up panels to their content (the one-row Design styles panel is one row tall, no longer full-height). Version 6.9 centralized the app version in one APP_VERSION constant, fixing a stale 5.8 shown in the About panel; home, About, footer, WebUI and manifest all show 6.9. 6.8 restores the fixed top bars (title bar, tabs, ribbon) at the top, with only pop-up panels in the right grey area; 6.7 fixes bookmarks as a swallowtail ribbon hanging from the page top with vertical name, line icons instead of emoji, preview and export at one size; 6.5 shape-panel buttons always visible; 6.4 workbench text deletable; 6.3 workbench guides only hint and lightly snap on release; 6.2 placeholder never reaches the page; 6.1 workbench preview pans without dead corners, minimum table 1x2; 6.0 workbench preview uses the same drawing as the page, thin guides; 5.9 table row/column choice as one group, text size and color; 5.8 shapes render as chosen; 5.7 preview not squeezed away; 5.6 workbench opposite layers with zoomable preview; 5.5 workbench merge-and-place, shape touch not stolen by text.

5.4 协议文档补齐：docs/protocols/ 现场补造 10/11 系五份正式协议（.uotx 10031-1/10031-3、.uols 10034-8、.uolx 11031-7、.uolm 11032-8、.uolt 11036-4）中英双语，12系 .part 12007-3/.micb 12007-9 只列编号不展开。 / Protocol docs completed: five formal 10/11-series specifications added under docs/protocols/, bilingual; 12-series listed by serial only. 5.4（versionCode 45）全部格式版本编号同步：.uols编号定版10034-8版本1.0归10文档系，全部自有格式版本编号中央登记同步界面/文档/SDK，结构与画笔不动。5.3（versionCode 44）家族格式统一升级：.uolx/.uolm/.uolt 三后缀同升格式1.7矢量画笔向2.0，信标LX1.7与载荷索引统一登记，能力边界不变（.uolx无宏无附件/.uolm只宏/.uolt只附件），旧文件（LX1.5信标/旧PNG笔画）原路可读，.uols独立分支不动；样品三后缀各含矢量笔画层。5.2（versionCode 43）画笔矢量路径+图片格式用户自选PNG/JPEG（透明默认PNG，转JPEG明示丢透明）：新笔画存点列颜色粗细不再存PNG位图，载荷大幅瘦身可缩放不糊，旧PNG笔画原样可读，PDF套不动导出时才栅格化，OTF图片容器不动（格式1.6向2.0迭代一步）；5.1搜索栏完整可见独占一行、按钮横滑不挤，保存最近登记同步落盘并自愈扫描应用内文档、重启最近不丢；首页搜索栏完整可见独占一行、按钮横滑不挤，保存最近登记同步落盘并自愈扫描应用内文档、重启最近不丢；保存并退出真写 .uolx 进最近文件可见、移除站弹窗单层不叠影可批量清空、画笔删除彻底删除不进移除站堆积、文字编辑无框一行（去编辑框/选框/重影、只一行文字与光标、键盘页面不跳）、五份样品全部真图层蓝绿设计感可编辑（文字表格点格改字）、手机/小平板/平板三档自适应画面（小屏折叠横滑、图层覆盖抽屉、旋转重排）、编辑不要框不要范围、导出兄弟格式齐全逐格式核对、MD 真表格、.micb 导入解压、导出分支格式标注、面板不挤页面、上标左上角、书签小圆点、误触表格文字优先、添加表格防重叠、保存按钮合并为保存并退出、画笔平滑、移除站可恢复、DOCX 导入导出画作保留、导入白名单严谨拒绝未知格式、批量选择移除删除、常用与稀有图片（SVG/TIFF 等）预览、.uolt 附件挂载与主副文件选择。格式样品为最小结构样品。 / Version 5.4 (versionCode 45) syncs all format versions and serials: .uols is finalized as serial 10034-8, version 1.0, in the 10-series document family; all in-house format versions/serials are centrally registered across UI, docs and SDK, with structure and brush unchanged. Version 5.3 (versionCode 44) unifies the family format: .uolx/.uolm/.uolt all move to format 1.7 vector brush strokes stepping toward 2.0, with LX1.7 beacon and payload index registered centrally; capability boundaries unchanged (.uolx no macros/attachments, .uolm macros only, .uolt attachments only); legacy files (LX1.5 beacon / PNG strokes) remain readable; the .uols branch is untouched; all three samples carry a vector stroke layer. Version 5.2 (versionCode 43) adds vector brush strokes and user-chosen PNG/JPEG image export (PNG default keeps transparency, JPEG warns transparency is lost): new strokes store point paths, color and width instead of PNG bitmaps, shrinking the payload and scaling without blur; old PNG strokes remain readable, the PDF suite is unchanged (rasterized only on export), and OTF/images/container are untouched (format 1.6 stepping toward 2.0). Version 5.1 kept the home search bar fully visible on its own row with buttons scrolling horizontally instead of squeezing it, and Recent registration committed synchronously with a self-healing scan so Recent survives restarts; the home search bar stays fully visible on its own row with buttons scrolling horizontally instead of squeezing it, and Recent registration is committed synchronously with a self-healing scan of in-app documents so Recent survives restarts; Save-and-exit writes a real .uolx into Recent, single-layer removal-station dialog with batch clear, brush strokes delete permanently without piling into the removal station, frameless one-line text editing (no edit box, selection frame or ghosting; just the line and cursor, keyboard does not make the page jump), five fully editable blue-green samples built from real layers (text and table cells editable in place), three-tier adaptive layout for phone / small tablet / tablet (small-screen folding and horizontal scrolling, layer drawer overlay, rotation re-layout), complete brother-format export with per-format checks, real Markdown tables, .micb import/unpack, labelled export branches, panels that do not push the page, top-left superscript, small bookmark dots, text-first hit priority over tables, overlap-proof table insertion, a single Save-and-exit button, smooth brush strokes, a recoverable removal station, DOCX import/export preserving drawings, a strict import whitelist rejecting unknown formats, batch select/remove/delete, preview of common and rare images (SVG/TIFF etc.), and .uolt attachment mounting with main/attachment choice. Samples are minimal structural samples.
