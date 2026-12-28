# .uolt 正式协议 / .uolt Formal Protocol

## 1. 编号与版本 / Serial and version

| 项 / Item | 值 / Value |
|---|---|
| 后缀 / Extension | `.uolt` |
| 编号 / Serial | 11036-4 |
| 版本 / Version | 1.7（矢量画笔，向 2.0 迭代 / vector brush, stepping toward 2.0） |
| 归属 / Family | 11 办公绘画系 / 11-series office-drawing |
| 定位 / Role | 模板文档：只支持附件，不支持宏 / Template document: attachments only, no macros |
| MIME | `application/vnd.uol.template+oxps` |
| 字体 / Font | `.otf`，按用字深度子集 / `.otf`, deep used-glyph subset |
| 颜色 / Color | RGB/ARGB 基础上添加 sRGB，内置 `.icc` 配置 / RGB/ARGB plus sRGB with built-in `.icc` profile |

## 2. 设计定位 / Design positioning

`.uolt` 是 11 系家族的模板分支，与 `.uolx` 同一锚点图层内核、同一双层魔数双套结构，只多一项能力：挂载附件文件。主文件是办公绘画文档，副文件是随包附件；导入时明示两个选项——先打开主文件还是副文件，附件列表可打开可提取，逐字节一致。能力边界写死在后缀里：只附件、无宏，改名塞宏直接拒绝。

`.uolt` is the template branch of the 11-series family: same anchor-layer core and dual-magic dual-suite structure as `.uolx`, with exactly one added capability — mounted attachment files. The main file is the office-drawing document, the companion is the bundled attachment; import explicitly offers both choices — open the main file or the attachment first — and attachments can be opened or extracted byte-for-byte. The boundary is written into the extension: attachments only, no macros; smuggling macros by rename is rejected.

## 3. 结构 / Structure

```text
PDF 套（在前） / PDF suite (first)
信标 / Beacon:
  %UOLT-LX1.7-WEIF-OXPS application/vnd.uol.template+oxps RGB/ARGB+sRGB 11036-4
ZIP 载荷 / ZIP payload:
  lx/index.bin            索引：后缀、编号、MIME、基座、格式版本
                          Index: extension, serial, MIME, base, format version
  lx/layers.bin           图层状态：锚点坐标、上下层、文字与媒体引用
                          Layer state: anchors, stacking, text and media references
  lx/palette.bin          调色板与颜色空间 / Palette and color spaces
  fonts/deep-subset.otf   按用字子集字体，源轮廓不强转
                          Used-glyph subset font; source outlines never force-converted
  color/srgb.icc          sRGB 配置（.uolt 必备）/ sRGB profile (required for .uolt)
  attach/*                附件文件（仅 .uolt）/ Attachment files (.uolt only)
  media/*                 图片原图；画笔新笔画 media/brush-*.lxvec 矢量点列（LXV1），
                          旧 brush-*.png 原路可读
                          Original images; new brush strokes as vector paths
                          media/brush-*.lxvec (LXV1), legacy brush-*.png readable
  .sha256                 各部件 SHA-256 清单 / SHA-256 manifest of parts
```

载荷无 XML、无 rels、无 `[Content_Types].xml`；基座借 OXPS 固定坐标思想。PDF 套不动，导出 PDF/DOCX/OFD 时画笔才栅格化，画作保留；附件在无附件能力的导出格式中只作标签申报，不静默丢失。

The payload has no XML, no rels and no `[Content_Types].xml`; the base borrows OXPS fixed-coordinate ideas. The PDF suite is unchanged; brush strokes rasterize only on PDF/DOCX/OFD export with artwork preserved; attachments are declared as labels in export formats without attachment capability, never silently lost.

## 4. 能力边界 / Capability boundaries

- 附件：允许，`attach/*` 真写入载荷，重开恢复，导入弹窗选主文件还是副文件，附件可打开可提取。 / Attachments: allowed; `attach/*` is really written into the payload and restored on reopen, import offers main-vs-attachment choice, attachments open and extract.
- 导出时没挂附件先选附件或明示无附件导出，不传空参数假装挂载。 / Exporting without an attachment prompts to pick one or explicitly exports without — never passes an empty parameter pretending to mount.
- 宏：禁止。出现宏部件直接拒绝（宏是 `.uolm` 的能力）。 / Macros: forbidden; any macro part is rejected (macros belong to `.uolm`).
- 字体：`.otf`，出现非 `.otf` 字体拒绝，源轮廓不强转、冲突申报。 / Font: `.otf`; non-`.otf` fonts are rejected, source outlines never force-converted, conflicts declared.
- 颜色：RGB/ARGB + sRGB，缺 `color/srgb.icc` 拒绝。 / Color: RGB/ARGB + sRGB; missing `color/srgb.icc` is rejected.

## 5. 强校验 / Strict validation

后缀与内容必须一致，防改名绕过：发现宏部件、XML/rels/`[Content_Types]` 部件、非 `.otf` 字体、缺 sRGB ICC 或缺内置 `.sha256`，一律拒绝加载并明示原因。附件部件纳入 `.sha256` 清单校验，提取逐字节核对。

Extension and content must agree, preventing rename bypass: macro parts, XML/rels/`[Content_Types]` parts, non-`.otf` fonts, missing sRGB ICC or missing built-in `.sha256` are all rejected with a stated reason. Attachment parts are covered by the `.sha256` manifest and verified byte-for-byte on extraction.

## 6. 图层模型与代码视图 / Layer model and code view

与 `.uolx` 相同：锚点图层固定坐标、上下层即遮挡、零排斥不用排版、图片简单上下层、每笔画独立图层且细度只影响新笔画；代码视图与页面拖画同一文档两个入口，标记语法与家族一致（标题、列表、编号、加粗、对齐、表格、背景色）。页脚页码由用户自己编辑文字创建，不固定内置。

Same as `.uolx`: anchor layers with fixed coordinates, stacking order as occlusion, zero repulsion without typesetting, simple image stacking, one layer per brush stroke with width affecting new strokes only; code view and page dragging are two entrances to one document with family-consistent markup (titles, lists, numbering, bold, alignment, tables, background color). Footers and page numbers are user-authored text layers, not fixed built-ins.

## 7. 兼容 / Compatibility

- 旧文件（LX1.5 信标、旧 PNG 笔画）原路可读不转换；旧版阅读器遇 1.7 矢量笔画载荷层看不见该笔，PDF 套仍可看画作。 / Legacy files (LX1.5 beacon, PNG strokes) remain readable without conversion; old readers miss vector strokes in the payload layer but still see artwork in the PDF suite.
- 打开旧版保存默认仍旧版，用户显式选择才升级；不自动升级。 / Saving a legacy file keeps its version by default; upgrade only on explicit user choice.
- 与 `.uolx`/`.uolm` 同升格式 1.7，信标与载荷索引中央登记一处，能力边界不变。 / Moves to format 1.7 together with `.uolx`/`.uolm`, beacon and payload index centrally registered, capability boundaries unchanged.

## 8. 实现参考 / Reference implementation

```bash
python3 format/parser/uolx_parse.py format/samples/sample.uolt
python3 format/sdk/uolx_preview.py format/samples/sample.uolt -o preview.html
```

解析与预览校验哈希与能力边界，附件只列名不自动打开执行；构建引擎强校验越界拒绝。结构总览见 `format/FORMAT.md`。

Parsing and preview check hashes and capability boundaries; attachments are listed only, never auto-opened or executed; the build engine strictly rejects out-of-boundary content. See `format/FORMAT.md` for the family overview.
