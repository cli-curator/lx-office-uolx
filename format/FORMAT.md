# .uolx 家族格式结构 / .uolx Family Format Structure

## 编号与定位 / Serials and role
上位协议 WEIF 自有编号 **19003-1**（版本 1.5），与格式编号分开；10031-1 只表示 `.uotx` 格式。 / Umbrella protocol WEIF own serial **19003-1** (v1.5), separate from format serials; 10031-1 denotes the `.uotx` format only.
全部自有格式：10文档系 `.uotx` 10031-1 版本1.5、UOTX/X 10031-3 版本1.5、`.uols` 10034-8 版本1.0定版；11办公绘画系 `.uolx` 11031-7、`.uolm` 11032-8、`.uolt` 11036-4，版本1.7；12压缩加密系 `.part` 12007-3、`.micb` 12007-9，现行。外部格式 `.pdf`/`.docx`/`.xlsx`/`.ofd`/`.md`/`.txt`/`.png`/`.jpeg` 无自有编号。  
All in-house formats: 10-series `.uotx` 10031-1 v1.5, UOTX/X 10031-3 v1.5, `.uols` 10034-8 v1.0 finalized; 11-series `.uolx` 11031-7, `.uolm` 11032-8, `.uolt` 11036-4 at v1.7; 12-series `.part` 12007-3, `.micb` 12007-9 current. External formats carry no in-house serial.

## 双套并列 / Dual-suite layout
文件 = PDF 套 + 双层魔数信标 + ZIP 载荷。PDF 软件读 PDF 套，LX 解析器扫信标读载荷。改后缀当 ZIP 查看不了，必须用解析器。  
File = PDF suite + dual-magic beacon + ZIP payload. PDF software reads the PDF suite; LX parsers scan for the beacon and read the payload. Renaming to `.zip` does not expose it; use a parser.

信标示例 / Beacon example:
```text
%UOLX-LX1.7-WEIF-OXPS application/vnd.uol.document+oxps RGB/ARGB 11031-7
```

## 载荷部件 / Payload parts
| 部件 / Part | 说明 / Description |
|---|---|
| `lx/index.bin` | 索引：后缀、编号、MIME、基座 / Index: extension, serial, MIME, base |
| `lx/layers.bin` | 图层状态：锚点坐标、上下层、文字与媒体引用 / Layer state: anchors, stacking, text and media references |
| `lx/palette.bin` | 调色板与颜色空间 / Palette and color spaces |
| `fonts/deep-subset.otf` 或 `.ttf` / `fonts/deep-subset.otf` or `.ttf` | 按用字子集字体，源轮廓不强转 / Used-glyph subset font; source outlines are not force-converted |
| `color/srgb.icc` | 仅 .uolm/.uolt / .uolm/.uolt only |
| `macro/batch.uolmacro` | 仅 .uolm，绝不自动执行 / .uolm only; never auto-executed |
| `attach/*` | 仅 .uolt / .uolt only |
| `media/*` | 图片原图与画笔笔画：新笔画 `media/brush-*.lxvec` 矢量点列（LXV1），旧 `brush-*.png` 原路可读 / Original images and brush strokes: new strokes are vector paths `media/brush-*.lxvec` (LXV1), legacy `brush-*.png` remains readable |
| `.sha256` | 各部件 SHA-256 清单 / SHA-256 manifest of parts |

## 家族版本 1.7 / Family version 1.7
`.uolx`/`.uolm`/`.uolt` 三后缀统一升格式 1.7 矢量画笔（向 2.0 迭代）：信标 `LX1.7`、载荷 `lx/index.bin` 标「格式1.7矢量画笔」，新笔画存点列+颜色+粗细不再存 PNG 位图，PDF 套不动。能力边界不变：.uolx 无宏无附件、.uolm 只宏、.uolt 只附件。旧文件（LX1.5 信标、旧 PNG 笔画）原路可读不转换。`.uols` 10034-8 版本1.0 是独立 DOCX 家族分支，结构与画笔不随编号定版而改。
All three extensions move together to format 1.7 vector brush strokes (stepping toward 2.0): `LX1.7` beacon and payload index marking; new strokes store point paths instead of PNG bitmaps; the PDF suite is unchanged. Capability boundaries are unchanged. Legacy files (LX1.5 beacon, PNG strokes) remain readable without conversion. `.uols` 10034-8 v1.0 is a separate DOCX-family branch; serial finalization changes no structure or brush behavior.

## 无 XML 无 rels / No XML, no rels
基座借 OXPS 固定坐标思想，但载荷无 XML、无 `.rels`、无 `[Content_Types].xml`。  
The base borrows OXPS fixed-coordinate ideas, but the payload has no XML, no `.rels`, and no `[Content_Types].xml`.

## 强校验 / Strict validation
后缀与内容必须一致：.uolx 出现宏或附件拒绝；.uolm 出现附件拒绝；.uolt 出现宏拒绝；字体后缀、ICC 与 `.sha256` 按后缀校验，防改名绕过。  
Extension and content must agree: macros/attachments in .uolx are rejected; attachments in .uolm are rejected; macros in .uolt are rejected; font suffix, ICC and `.sha256` are checked per extension to prevent rename bypass.

## 图层模型 / Layer model
每层有固定坐标锚点与上下顺序；顺序即遮挡。文字自由移动可重叠，零排斥不用排版。画笔每笔画独立图层，细度只影响新笔画。  
Each layer has a fixed anchor and stacking order; order is occlusion. Text moves freely and may overlap; zero repulsion, no typesetting. Each brush stroke is its own layer; brush width affects new strokes only.

## 代码视图标记 / Code-view markup
`= 标题`、`- 列表`、`+ 编号`、`*加粗*`、`#align(center)[居中]`、`#table(columns: 2, [项目], [数量])`、`#highlight(fill: yellow)[重点]`、`#rect(fill: lightblue)[数据]`。  
`= Title`, `- list`, `+ numbering`, `*bold*`, `#align(center)[Centered]`, `#table(columns: 2, [Item], [Count])`, `#highlight(fill: yellow)[Key]`, `#rect(fill: lightblue)[Data]`.

## 解析器 / Parser
`parser/uolx_parse.py` 只读列出信标、部件、哈希与图层状态键，不执行宏。  
`parser/uolx_parse.py` read-only lists the beacon, parts, hashes and layer-state keys; it never executes macros.

## 体积说明 / Size notes
普通文档 .uolx 与同级双套格式同量级，仍大于单独 PDF，因为含 PDF 套加可编辑载荷。  
Ordinary .uolx files are comparable to sibling dual-suite files and larger than a lone PDF because they contain a PDF suite plus editable payload.

## 预览引擎与构建引擎 / Preview and build engines
`sdk/uolx_preview.py` 独立预览引擎：解析载荷图层按上下层渲染 HTML/PNG，校验哈希与能力边界，宏不执行。`sdk/uolx_build.py` 构建脚本引擎：代码标记或图层 JSON 构建 .uolx/.uolm/.uolt，能力强校验。说明见 `sdk/README.md`，样品往返见 `samples/sdk-demo/`。  
`sdk/uolx_preview.py` is the standalone preview engine: it parses payload layers and renders HTML/PNG in stacking order, checking hashes and capability boundaries without executing macros. `sdk/uolx_build.py` is the build-script engine: code markup or layer JSON builds .uolx/.uolm/.uolt with strict capability checks. See `sdk/README.md`; round-trip sample in `samples/sdk-demo/`.
