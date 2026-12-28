# LX Office 与 .uolx 办公绘画格式 / LX Office and the .uolx Office-Drawing Format

## 这是什么 / What this is
LX Office 是安卓本地办公绘画软件：不用流式排版，文字、图片、表格、形状与画笔笔画都是锚点图层，固定坐标、上下层、磁吸辅助线对齐。  
LX Office is a local Android office-drawing app: no flow typesetting; text, images, tables, shapes and brush strokes are anchored layers with fixed coordinates, stacking order and magnetic guides.

## 格式编号 / Format serials
| 后缀 / Extension | 编号 / Serial | 定位 / Role | 能力 / Capabilities |
|---|---|---|---|
| `.uolx` | 11031-7 | 办公绘画文档 / Office-drawing document | 无宏无附件，.otf，RGB/ARGB / No macros or attachments, .otf, RGB/ARGB |
| `.uolm` | 11032-8 | 宏文档 / Macro-enabled document | 只宏无附件，.ttf，RGB/ARGB+sRGB/ICC / Macros only, .ttf, RGB/ARGB+sRGB/ICC |
| `.uolt` | 11036-4 | 模板文档 / Template document | 只附件无宏，.otf，RGB/ARGB+sRGB/ICC / Attachments only, .otf, RGB/ARGB+sRGB/ICC |
| `.uols` | 编号预留 / Serial reserved | 模板加宏（对标 .dotm，分支）/ Template + macro (mirrors .dotm, branch) | DOCX 家族 OPC/ZIP+XML，半流半声明 / DOCX-family OPC/ZIP+XML, half-flow half-declarative |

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
5.1（versionCode 42）初具成型，真机持续打磨：首页搜索栏完整可见独占一行、按钮横滑不挤，保存最近登记同步落盘并自愈扫描应用内文档、重启最近不丢；保存并退出真写 .uolx 进最近文件可见、移除站弹窗单层不叠影可批量清空、画笔删除彻底删除不进移除站堆积、文字编辑无框一行（去编辑框/选框/重影、只一行文字与光标、键盘页面不跳）、五份样品全部真图层蓝绿设计感可编辑（文字表格点格改字）、手机/小平板/平板三档自适应画面（小屏折叠横滑、图层覆盖抽屉、旋转重排）、编辑不要框不要范围、导出兄弟格式齐全逐格式核对、MD 真表格、.micb 导入解压、导出分支格式标注、面板不挤页面、上标左上角、书签小圆点、误触表格文字优先、添加表格防重叠、保存按钮合并为保存并退出、画笔平滑、移除站可恢复、DOCX 导入导出画作保留、导入白名单严谨拒绝未知格式、批量选择移除删除、常用与稀有图片（SVG/TIFF 等）预览、.uolt 附件挂载与主副文件选择。格式样品为最小结构样品。 / Version 5.1 (versionCode 42) is usable and being polished on real devices: the home search bar stays fully visible on its own row with buttons scrolling horizontally instead of squeezing it, and Recent registration is committed synchronously with a self-healing scan of in-app documents so Recent survives restarts; Save-and-exit writes a real .uolx into Recent, single-layer removal-station dialog with batch clear, brush strokes delete permanently without piling into the removal station, frameless one-line text editing (no edit box, selection frame or ghosting; just the line and cursor, keyboard does not make the page jump), five fully editable blue-green samples built from real layers (text and table cells editable in place), three-tier adaptive layout for phone / small tablet / tablet (small-screen folding and horizontal scrolling, layer drawer overlay, rotation re-layout), complete brother-format export with per-format checks, real Markdown tables, .micb import/unpack, labelled export branches, panels that do not push the page, top-left superscript, small bookmark dots, text-first hit priority over tables, overlap-proof table insertion, a single Save-and-exit button, smooth brush strokes, a recoverable removal station, DOCX import/export preserving drawings, a strict import whitelist rejecting unknown formats, batch select/remove/delete, preview of common and rare images (SVG/TIFF etc.), and .uolt attachment mounting with main/attachment choice. Samples are minimal structural samples.
