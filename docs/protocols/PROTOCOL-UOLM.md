# .uolm 正式协议 / .uolm Formal Protocol

## 1. 编号与版本 / Serial and version

| 项 / Item | 值 / Value |
|---|---|
| 后缀 / Extension | `.uolm` |
| 编号 / Serial | 11032-8 |
| 版本 / Version | 1.7（矢量画笔，向 2.0 迭代 / vector brush, stepping toward 2.0） |
| 归属 / Family | 11 办公绘画系 / 11-series office-drawing |
| 定位 / Role | 宏文档：只支持宏，不支持附件 / Macro-enabled document: macros only, no attachments |
| MIME | `application/vnd.uol.macro-enabled+oxps` |
| 字体 / Font | `.ttf`，按用字深度子集 / `.ttf`, deep used-glyph subset |
| 颜色 / Color | RGB/ARGB 基础上添加 sRGB，内置 `.icc` 配置 / RGB/ARGB plus sRGB with built-in `.icc` profile |

## 2. 设计定位 / Design positioning

`.uolm` 是 11 系家族的宏分支，与 `.uolx` 同一锚点图层内核、同一双层魔数双套结构，只多一项能力：声明式批量宏脚本。能力边界写死在后缀里——只宏、无附件，改名塞附件直接拒绝。宏绝不自动执行，解析、预览、导入永不运行宏，只能由用户手动运行，这是宏格式的安全底线。

`.uolm` is the macro branch of the 11-series family: same anchor-layer core and dual-magic dual-suite structure as `.uolx`, with exactly one added capability — declarative batch macro scripts. The capability boundary is written into the extension itself: macros only, no attachments; smuggling attachments by rename is rejected. Macros never auto-execute; parsing, preview and import never run them, only explicit user invocation does — the safety floor for a macro format.

## 3. 结构 / Structure

```text
PDF 套（在前） / PDF suite (first)
信标 / Beacon:
  %UOLM-LX1.7-WEIF-OXPS application/vnd.uol.macro-enabled+oxps RGB/ARGB+sRGB 11032-8
ZIP 载荷 / ZIP payload:
  lx/index.bin            索引：后缀、编号、MIME、基座、格式版本
                          Index: extension, serial, MIME, base, format version
  lx/layers.bin           图层状态：锚点坐标、上下层、文字与媒体引用
                          Layer state: anchors, stacking, text and media references
  lx/palette.bin          调色板与颜色空间 / Palette and color spaces
  fonts/deep-subset.ttf   按用字子集字体，源轮廓不强转
                          Used-glyph subset font; source outlines never force-converted
  color/srgb.icc          sRGB 配置（.uolm 必备）/ sRGB profile (required for .uolm)
  macro/batch.uolmacro    宏脚本（手动运行，绝不自动执行）
                          Macro script (manual run only, never auto-executed)
  media/*                 图片原图；画笔新笔画 media/brush-*.lxvec 矢量点列（LXV1），
                          旧 brush-*.png 原路可读
                          Original images; new brush strokes as vector paths
                          media/brush-*.lxvec (LXV1), legacy brush-*.png readable
  .sha256                 各部件 SHA-256 清单 / SHA-256 manifest of parts
```

载荷无 XML、无 rels、无 `[Content_Types].xml`；基座借 OXPS 固定坐标思想。PDF 套不动，导出 PDF/DOCX/OFD 时画笔才栅格化，画作保留；宏不随导出格式冒充执行。

The payload has no XML, no rels and no `[Content_Types].xml`; the base borrows OXPS fixed-coordinate ideas. The PDF suite is unchanged; brush strokes rasterize only on PDF/DOCX/OFD export with artwork preserved; macros never pretend to execute through export formats.

## 4. 能力边界 / Capability boundaries

- 宏：允许，仅 `macro/batch.uolmacro` 声明式批量脚本，手动运行。 / Macros: allowed, only the declarative `macro/batch.uolmacro` batch script, manual run.
- 附件：禁止。出现附件部件直接拒绝（附件是 `.uolt` 的能力）。 / Attachments: forbidden; any attachment part is rejected (attachments belong to `.uolt`).
- 字体：`.ttf`，出现非 `.ttf` 字体拒绝，源轮廓不强转、冲突申报。 / Font: `.ttf`; non-`.ttf` fonts are rejected, source outlines never force-converted, conflicts declared.
- 颜色：RGB/ARGB + sRGB，缺 `color/srgb.icc` 拒绝。 / Color: RGB/ARGB + sRGB; missing `color/srgb.icc` is rejected.
- 导出带宏文档到无宏格式（如 `.uolx`）必须明示拒绝或申报剥离，不静默丢宏。 / Exporting a macro document to a macro-less format (e.g. `.uolx`) must explicitly reject or declare stripping — never silently drop macros.

## 5. 强校验 / Strict validation

后缀与内容必须一致，防改名绕过：发现附件部件、XML/rels/`[Content_Types]` 部件、非 `.ttf` 字体、缺 sRGB ICC 或缺内置 `.sha256`，一律拒绝加载并明示原因。宏含自动执行入口拒绝；解析与预览永不执行宏。

Extension and content must agree, preventing rename bypass: attachment parts, XML/rels/`[Content_Types]` parts, non-`.ttf` fonts, missing sRGB ICC or missing built-in `.sha256` are all rejected with a stated reason. Auto-exec macro entries are rejected; parsing and preview never execute macros.

## 6. 图层模型与代码视图 / Layer model and code view

与 `.uolx` 相同：锚点图层固定坐标、上下层即遮挡、零排斥不用排版、图片简单上下层、每笔画独立图层且细度只影响新笔画；代码视图与页面拖画同一文档两个入口，标记语法与家族一致（标题、列表、编号、加粗、对齐、表格、背景色）。

Same as `.uolx`: anchor layers with fixed coordinates, stacking order as occlusion, zero repulsion without typesetting, simple image stacking, one layer per brush stroke with width affecting new strokes only; code view and page dragging are two entrances to one document with family-consistent markup (titles, lists, numbering, bold, alignment, tables, background color).

## 7. 兼容 / Compatibility

- 旧文件（LX1.5 信标、旧 PNG 笔画）原路可读不转换；旧版阅读器遇 1.7 矢量笔画载荷层看不见该笔，PDF 套仍可看画作。 / Legacy files (LX1.5 beacon, PNG strokes) remain readable without conversion; old readers miss vector strokes in the payload layer but still see artwork in the PDF suite.
- 打开旧版保存默认仍旧版，用户显式选择才升级；不自动升级。 / Saving a legacy file keeps its version by default; upgrade only on explicit user choice.
- 与 `.uolx`/`.uolt` 同升格式 1.7，信标与载荷索引中央登记一处，能力边界不变。 / Moves to format 1.7 together with `.uolx`/`.uolt`, beacon and payload index centrally registered, capability boundaries unchanged.

## 8. 实现参考 / Reference implementation

```bash
python3 format/parser/uolx_parse.py format/samples/sample.uolm
python3 format/sdk/uolx_preview.py format/samples/sample.uolm -o preview.html
```

解析与预览校验哈希与能力边界、永不执行宏；构建引擎强校验越界拒绝。结构总览见 `format/FORMAT.md`。

Parsing and preview check hashes and capability boundaries and never execute macros; the build engine strictly rejects out-of-boundary content. See `format/FORMAT.md` for the family overview.
