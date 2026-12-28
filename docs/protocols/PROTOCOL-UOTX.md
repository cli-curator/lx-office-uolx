# .uotx 正式协议 / .uotx Formal Protocol

## 1. 编号与版本 / Serial and version

| 项 / Item | 值 / Value |
|---|---|
| 后缀 / Extension | `.uotx` |
| 编号 / Serial | UOTX 10031-1；UOTX/X 10031-3（格式编号 / format serials） |
| 上位协议 / Umbrella protocol | WEIF 19003-1（协议自有编号，与格式编号分开 / protocol's own serial, separate from format serials） |
| 版本 / Version | 1.5 |
| 归属 / Family | 10 文档系 / 10-series documents |
| 全称 / Full name | Universal Open Typesetting eXtension |
| 定位 / Role | 双套并列文档：PDF 套供通用软件阅读，UOTX 套供可编辑重开 / Dual-suite document: PDF suite for universal reading, UOTX suite for editable reopening |

10031-1 是 `.uotx` 格式编号，不是 WEIF 协议编号；WEIF 自有编号 19003-1，见 [PROTOCOL-WEIF.md](PROTOCOL-WEIF.md)。 / 10031-1 is the `.uotx` format serial, not the WEIF protocol serial; WEIF's own serial is 19003-1, see [PROTOCOL-WEIF.md](PROTOCOL-WEIF.md).

旧编号 10003 系（UOTX 1.3、UOTX/X 旧号）只作沿革，现行以 10031-1 / 10031-3 为准。 / Legacy 10003-series serials are historical only; 10031-1 / 10031-3 are current.

## 2. 设计定位 / Design positioning

`.uotx` 是 11 系办公绘画格式的兄弟格式：同一份文档两套并列、非外壳内壳。PDF 软件读 PDF 套即可看版式；WEIF/LX 查看器扫信标读 UOTX 套，可继续编辑。两套共用固定坐标中间表示（IR），改一处同步另一套。格式本体不走 CSS 盒模型流式层叠；界面 CSS 只管长相，不进格式。

`.uotx` is the sibling of the 11-series office-drawing formats: one document, two suites side by side, neither wrapping the other. PDF software reads the PDF suite for layout; WEIF/LX viewers scan the beacon and read the UOTX suite for continued editing. Both suites share a fixed-coordinate intermediate representation (IR); editing one syncs the other. The format itself does not use CSS box-model flow layout; UI CSS is presentation only and never enters the format.

## 3. 结构 / Structure

```text
PDF 套（在前） / PDF suite (first)
  %PDF-...            PDF 魔数与正文 / PDF magic and body
  信标魔数 / Beacon magic（紧跟 PDF 魔数二进制标记行，offset 14 起）
UOTX 套（在后） / UOTX suite (after)
  PK...               ZIP/OPC 载荷 / ZIP/OPC payload
    [Content_Types].xml   内容类型声明 / Content type declarations
    _rels/.rels           包关系 / Package relationships
    uotx/document.fb      主部件：固定坐标 IR / Main part: fixed-coordinate IR
    uotx/document.xml     仅 UOTX/X：XML 元素层 / UOTX/X only: XML element layer
    uotx/PublicRes.xml    仅 UOTX/X：公共资源说明 / UOTX/X only: public resources
    manifest              分支、版本、哈希登记 / Branch, version and hash registry
    media/*               图片等媒体原图 / Original media
    fonts/*               内嵌子集字体 / Embedded subset fonts
```

- **双套并列 / Dual-suite**：PDF 套在前、UOTX 套在后，同字节两名；PDF 软件按后缀看不到 UOTX 套，改后缀的 PDF 浏览器可开。 / PDF suite first, UOTX suite after, one byte stream with two readings; PDF software does not see the UOTX suite by extension, and a renamed copy opens in browsers as PDF.
- **信标 / Beacon**：魔数信标标识 UOTX 套起点与分支，查看器扫描定位，不依赖文件尾索引。 / The magic beacon marks the UOTX suite start and branch; viewers locate it by scanning, not by a tail index.
- **零光栅 / Zero rasterization**：转换只改容器结构，源性质不变——文字保持矢量、原光栅保持原样、表格保持构成元素，不光栅化。 / Conversion changes container structure only; source nature is preserved — text stays vector, original rasters stay original, tables stay structural.
- **PPI 创建定参 / PPI fixed at creation**：创建时选定 PPI 后定版，不随打开设备漂移；显示切片不改变文档参数。 / PPI is chosen and fixed at creation and does not drift per device; display slicing never changes document parameters.

## 4. 两分支 / The two branches

| 分支 / Branch | 编号 / Serial | XML | 定位 / Role |
|---|---|---|---|
| UOTX | 10031-1 (1.5) | 无 XML / No XML | 体积小，自己用、传文件 / Smaller; personal use and file transfer |
| UOTX/X | 10031-3 | XML 元素层完整说明 / Full XML element layer | 推荐，结构透明可读 / Recommended; transparent, readable structure |

- manifest 的 `branch`、`branchDesignation` 与 `xmlElements` 必须对应；无 XML 分支不写 `document.xml`/`PublicRes.xml`，且 `_rels/.rels` 与 `[Content_Types].xml` 不登记 XML 部件；XML 分支写全并登记。 / The manifest `branch`, `branchDesignation` and `xmlElements` must agree; the no-XML branch writes no XML parts and registers none, the XML branch writes and registers them all.
- 分支判定顺序：manifest `branch` 字段优先，其次 `xmlElements`，再其次 XML 部件存在性；全无为旧版未申报分支，明示不冒充。 / Branch detection order: manifest `branch` first, then `xmlElements`, then XML part presence; none present means a legacy undeclared branch, stated plainly.
- 导出时两分支明示后缀、编号与能力，用户自选，不默认冒充。 / Export labels both branches with extension, serial and capability for explicit user choice.

## 5. 能力与校验 / Capabilities and validation

- **完整性 / Integrity**：编辑保存覆盖改写原 SHA-256 摘要，不留旧哈希；打开不一致预警，可一键从 IR 修复重封印。 / Saving overwrites the original SHA-256 digests, leaving no stale hashes; mismatch on open warns and can be repaired and resealed from the IR in one action.
- **结构级自检 / Structural self-check**：检测器核魔数信标、载荷、OPC 部件、IR 盒数与哈希对齐；不冒充全量标准验证。 / The detector checks beacon, payload, OPC parts, IR box count and hash alignment; it does not claim full standards validation.
- **导入白名单 / Import whitelist**：未知或不支持格式明确拒绝，不保存、不进最近，不假装能打开。 / Unknown or unsupported formats are explicitly rejected, never saved or listed as recent, never pretended openable.
- **合规申报 / Compliance notes**：PDF 套等级矩阵与结构级申报按导出选项明示；非标准处如实申报，降级必申报。 / PDF-suite grade matrix and structural declarations are stated per export option; non-standard points are declared honestly and downgrades are always announced.

## 6. 兼容 / Compatibility

- 旧版 `.uotx`（含未申报分支的旧文件）原路可读，界面明示旧版身份。 / Legacy `.uotx` files, including undeclared-branch ones, remain readable with their legacy identity shown.
- 11 系 `.uolx` 家族与 `.uotx` 为真兄弟：可互相检测与预览，导出互通，排版坐标不乱。 / The 11-series `.uolx` family and `.uotx` are true siblings: mutually detectable and previewable, export-interoperable, coordinates preserved.
- 打开旧版保存默认仍旧版分支，用户显式选择才转换分支或升级。 / Saving a legacy file keeps its branch by default; conversion happens only on explicit user choice.

## 7. 实现参考 / Reference implementation

LX Office 内置 `.uotx` 检测、导入、导出与双分支标注；格式核心源码随仓库开源（MIT）。 / LX Office ships `.uotx` detection, import, export and dual-branch labelling; format core source is open with the repository (MIT).
