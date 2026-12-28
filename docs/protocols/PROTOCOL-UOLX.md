# .uolx 正式协议 / .uolx Formal Protocol

## 1. 编号与版本 / Serial and version

| 项 / Item | 值 / Value |
|---|---|
| 后缀 / Extension | `.uolx` |
| 编号 / Serial | 11031-7 |
| 版本 / Version | 1.7（矢量画笔，向 2.0 迭代 / vector brush, stepping toward 2.0） |
| 归属 / Family | 11 办公绘画系 / 11-series office-drawing |
| 定位 / Role | 纯画画办公文档：无宏、无附件 / Pure painting-office document: no macros, no attachments |
| MIME | `application/vnd.uol.document+oxps` |
| 字体 / Font | `.otf`，按用字深度子集 / `.otf`, deep used-glyph subset |
| 颜色 / Color | RGB/ARGB 内置，无 sRGB ICC 配置 / Built-in RGB/ARGB, no sRGB ICC profile |

## 2. 设计定位 / Design positioning

`.uolx` 是纯画画办公格式：不用流式排版，文字、图片、表格、形状与画笔笔画全是锚点图层，固定坐标、上下层、磁吸辅助线对齐，零排斥、文字可重叠可随便移动。基座借 OXPS 固定坐标思想，载荷无 XML、无 rels、无 `[Content_Types].xml`——去掉 XML 骨架正是它与 `.uols`（DOCX 家族）的分工。双层魔数使文件边界清楚，改后缀当 ZIP 查看不了，必须用解析器，这反而是好事。

`.uolx` is a pure painting-office format: no flow typesetting; text, images, tables, shapes and brush strokes are all anchor layers with fixed coordinates, stacking order and magnetic guides — zero repulsion, text may overlap and move anywhere. The base borrows OXPS fixed-coordinate ideas, but the payload has no XML, no rels and no `[Content_Types].xml` — dropping the XML skeleton is exactly its division of labour with `.uols` (DOCX family). Dual magic keeps the file boundary clear; renaming to `.zip` does not expose it and a parser is required, which is a feature.

## 3. 结构 / Structure

```text
PDF 套（在前） / PDF suite (first)
信标 / Beacon:
  %UOLX-LX1.7-WEIF-OXPS application/vnd.uol.document+oxps RGB/ARGB 11031-7
ZIP 载荷 / ZIP payload:
  lx/index.bin            索引：后缀、编号、MIME、基座、格式版本
                          Index: extension, serial, MIME, base, format version
  lx/layers.bin           图层状态：锚点坐标、上下层、文字与媒体引用
                          Layer state: anchors, stacking, text and media references
  lx/palette.bin          调色板与颜色空间 / Palette and color spaces
  fonts/deep-subset.otf   按用字子集字体，源轮廓不强转
                          Used-glyph subset font; source outlines never force-converted
  media/*                 图片原图；画笔新笔画 media/brush-*.lxvec 矢量点列（LXV1），
                          旧 brush-*.png 原路可读
                          Original images; new brush strokes as vector paths
                          media/brush-*.lxvec (LXV1), legacy brush-*.png readable
  .sha256                 各部件 SHA-256 清单 / SHA-256 manifest of parts
```

- **双套并列 / Dual-suite**：PDF 软件读 PDF 套看版式与画作；LX 解析器扫信标读载荷继续编辑。PDF 套不动，导出 PDF/DOCX/OFD 时画笔才栅格化入原结构，画作保留。 / PDF software reads the PDF suite for layout and artwork; LX parsers scan the beacon and read the payload for editing. The PDF suite is unchanged; brush strokes rasterize only on PDF/DOCX/OFD export, preserving artwork.
- **矢量画笔 / Vector brush**：新笔画存平滑点列加颜色粗细（相对盒坐标、zigzag varint），不再存透明 PNG 位图，载荷大幅瘦身、缩放不糊；每笔画独立图层，细度只影响新笔画，已画笔画不随细度改变。 / New strokes store smoothed point paths with color and width (box-relative coordinates, zigzag varint) instead of transparent PNG bitmaps — far smaller payload, no blur on scaling; each stroke is its own layer and brush width affects new strokes only.
- **图片原样 / Images untouched**：图片保留原图不转码保真，不主动转 WebP/JPEG；导出图片时 PNG/JPEG 由用户自选，透明默认 PNG，转 JPEG 明示丢透明。 / Images keep their original bytes; no forced WebP/JPEG transcoding. Image export format (PNG/JPEG) is user-chosen, PNG by default for transparency, JPEG with an explicit transparency-loss warning.
- **字体 / Font**：`.otf` 按实际用字子集，源轮廓类型不强行互转，冲突申报；OTF 兼容优先于 woff2，不拿兼容换体积。 / `.otf` subset by actually used glyphs; source outline type is never force-converted and conflicts are declared; OTF compatibility outranks woff2 size savings.

## 4. 能力边界 / Capability boundaries

- 宏：禁止。出现宏部件直接拒绝。 / Macros: forbidden; any macro part is rejected.
- 附件：禁止。出现附件部件直接拒绝。 / Attachments: forbidden; any attachment part is rejected.
- 颜色：仅 RGB/ARGB，出现 sRGB `.icc` 配置拒绝（那是 `.uolm`/`.uolt` 的能力）。 / Color: RGB/ARGB only; an sRGB `.icc` profile is rejected (that capability belongs to `.uolm`/`.uolt`).
- 命名空间隔离：私有属性挂 `xmlns:uol="http://uol.org"`，标准节点不变，校验器跳过私有属性。 / Namespace isolation: private attributes live under `xmlns:uol="http://uol.org"`; standard nodes are unchanged and validators skip private attributes.

## 5. 强校验 / Strict validation

后缀与内容必须一致，防改名绕过：发现宏/附件部件、XML/rels/`[Content_Types]` 部件、非 `.otf` 字体、sRGB ICC，或缺内置 `.sha256`，一律拒绝加载并明示原因，不假装能打开。

Extension and content must agree, preventing rename bypass: macro/attachment parts, XML/rels/`[Content_Types]` parts, non-`.otf` fonts, sRGB ICC, or a missing built-in `.sha256` are all rejected with a stated reason — never pretended openable.

## 6. 图层模型与代码视图 / Layer model and code view

每层有固定坐标锚点与上下顺序，顺序即遮挡；图片简单上下层，无排斥模式。代码视图与页面拖画是同一文档两个入口：页面自由、代码精准，改一行预览立即更新。标记示例：`= 标题`、`- 列表`、`+ 编号`、`*加粗*`、`#align(center)[居中]`、`#table(columns: 2, [项目], [数量])`、`#highlight(fill: yellow)[重点]`、`#rect(fill: lightblue)[数据]`。

Each layer has a fixed anchor and stacking order; order is occlusion; images use simple stacking with no repulsion mode. Code view and page dragging are two entrances to one document: free on the page, precise in code, with live preview per line. Markup examples: `= Title`, `- list`, `+ numbering`, `*bold*`, `#align(center)[Centered]`, `#table(columns: 2, [Item], [Count])`, `#highlight(fill: yellow)[Key]`, `#rect(fill: lightblue)[Data]`.

## 7. 兼容 / Compatibility

- 旧文件（LX1.5 信标、旧 PNG 笔画）原路可读不转换；新版阅读器读 1.7 与旧版，旧版阅读器遇 1.7 矢量笔画载荷层看不见该笔，PDF 套仍可看画作，明示不假装可编辑。 / Legacy files (LX1.5 beacon, PNG strokes) remain readable without conversion; new readers read 1.7 and legacy, old readers miss vector strokes in the payload layer but still see the artwork in the PDF suite — stated plainly, never faked as editable.
- 打开旧版保存默认仍旧版，用户显式选择才升级；不自动升级。 / Saving a legacy file keeps its version by default; upgrade only on explicit user choice.
- 兄弟格式 `.uotx` 可检测可预览 `.uolx`，导出互通坐标不乱。 / Sibling `.uotx` tooling can detect and preview `.uolx`; exports interoperate with coordinates preserved.
- 体积：普通文档与同级双套格式同量级，大于单独 PDF（PDF 套加可编辑载荷）；画笔矢量化后带画作文档载荷大幅瘦身。 / Size: ordinary documents match sibling dual-suite formats and exceed a lone PDF (PDF suite plus editable payload); vector strokes shrink drawing documents substantially.

## 8. 实现参考 / Reference implementation

```bash
python3 format/parser/uolx_parse.py format/samples/sample.uolx
python3 format/sdk/uolx_build.py format/samples/sdk-demo/demo.uolx-code -o demo.uolx
python3 format/sdk/uolx_preview.py demo.uolx -o demo.html --png demo.png
```

解析器只读列出信标、部件、哈希与图层，不执行宏；预览引擎按上下层渲染 HTML/PNG；构建引擎以代码标记或图层 JSON 构建并强校验能力边界。结构总览见 `format/FORMAT.md`，内核见 `kernel/`。

The parser read-only lists beacon, parts, hashes and layers without executing macros; the preview engine renders HTML/PNG in stacking order; the build engine builds from code markup or layer JSON with strict capability checks. See `format/FORMAT.md` for the family overview and `kernel/` for the kernel.
