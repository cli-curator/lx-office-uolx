# 10/11/12 系格式总览 / The 10/11/12 Format Families

本目录是 10/11/12 三系自有格式的正式协议说明，中英双语，现场补造缺失文档后与仓库一同发布。编号、版本与能力以中央登记表为准（`format/src/LxFormat.java` 的 `ALL_FORMATS` 与 `kernel/lx_kernel.py` 的 `ALL_FORMATS`，只登记一处，表驱动同步界面与文档）。

This directory holds the formal protocol specifications of the in-house 10/11/12 format families, bilingual (Chinese/English), published with the repository. Serials, versions and capabilities follow the central registry (`ALL_FORMATS` in `format/src/LxFormat.java` and `kernel/lx_kernel.py`, registered in one place only and table-driven into UI and docs).

## 上位协议 / Umbrella protocol

**WEIF 协议自有编号 19003-1（版本 1.5）**，是协议本体的编号，与下表各格式编号分开：10031-1 只表示 `.uotx` 格式，不表示 WEIF。详见 [PROTOCOL-WEIF.md](PROTOCOL-WEIF.md)。

**The WEIF protocol's own serial is 19003-1 (v1.5)**, the serial of the protocol itself, separate from every format serial below: 10031-1 denotes the `.uotx` format only, not WEIF. See [PROTOCOL-WEIF.md](PROTOCOL-WEIF.md).

## 三系划分 / The three families

| 系 / Family | 定位 / Role | 成员 / Members |
|---|---|---|
| 10 文档系 / 10-series documents | 文档与模板：双套并列、固定坐标、模板加宏 / Documents and templates: dual-suite, fixed coordinates, template + macro | `.uotx`、`.uols` |
| 11 办公绘画系 / 11-series office-drawing | 纯画画办公：锚点图层、零排斥、矢量画笔 / Painting-style office work: anchor layers, zero repulsion, vector brush | `.uolx`、`.uolm`、`.uolt` |
| 12 压缩加密系 / 12-series compression & encryption | 只列编号，不在本目录展开 / Listed by serial only; not expanded here | `.part`、`.micb` |

## 全部格式版本编号 / All format versions and serials

| 后缀 / Extension | 编号 / Serial | 版本 / Version | 定位 / Role | 协议文档 / Specification |
|---|---|---|---|---|
| `.uotx` | 10031-1 | 1.5 | 10 文档系 UOTX 双套无 XML / 10-series UOTX dual-suite, no XML | [PROTOCOL-UOTX.md](PROTOCOL-UOTX.md) |
| `.uotx` (UOTX/X) | 10031-3 | 1.5 | 10 文档系 UOTX/X 双套 XML 完整说明 / 10-series UOTX/X dual-suite, full XML spec | [PROTOCOL-UOTX.md](PROTOCOL-UOTX.md) |
| `.uols` | 10034-8 | 1.0 | 10 文档系 模板加宏（对标 .dotm），半流半声明 / 10-series template + macro (mirrors .dotm), half-flow half-declarative | [PROTOCOL-UOLS.md](PROTOCOL-UOLS.md) |
| `.uolx` | 11031-7 | 1.7 | 11 办公绘画 无宏无附件 / 11-series office-drawing, no macros or attachments | [PROTOCOL-UOLX.md](PROTOCOL-UOLX.md) |
| `.uolm` | 11032-8 | 1.7 | 11 办公绘画 只宏 / 11-series office-drawing, macros only | [PROTOCOL-UOLM.md](PROTOCOL-UOLM.md) |
| `.uolt` | 11036-4 | 1.7 | 11 办公绘画 只附件 / 11-series office-drawing, attachments only | [PROTOCOL-UOLT.md](PROTOCOL-UOLT.md) |
| `.part` | 12007-3 | 现行 / Current | 12 压缩加密系 / 12-series compression & encryption | 只列编号 / Serial only |
| `.micb` | 12007-9 | 现行 / Current | 12 压缩加密系 / 12-series compression & encryption | 只列编号 / Serial only |

外部格式 `.pdf`/`.docx`/`.xlsx`/`.ofd`/`.md`/`.txt`/`.png`/`.jpeg` 为外部标准，无自有编号，不在本目录立协议。 / External formats are external standards with no in-house serial and no specification in this directory.

## 共同原则 / Shared principles

- **编号体系 / Serial system**：10 文档系、11 办公绘画系、12 压缩加密系，编号一看便知归属。 / 10 = documents, 11 = office-drawing, 12 = compression & encryption; the serial shows the family at a glance.
- **能力边界强校验 / Strict capability enforcement**：后缀与内容必须一致，越界部件（宏、附件、字体后缀、ICC、哈希）一律拒绝，防改名绕过。 / Extension and content must agree; out-of-boundary parts (macros, attachments, font suffix, ICC, hashes) are rejected to prevent rename bypass.
- **宏绝不自动执行 / Macros never auto-execute**：解析、预览、导入永不运行宏，宏只能由用户手动运行。 / Parsing, preview and import never run macros; macros run only when the user explicitly invokes them.
- **完整性校验 / Integrity**：载荷部件带 SHA-256 清单，校验不符拒绝加载，不产半成品。 / Payload parts carry a SHA-256 manifest; mismatches are rejected, never half-loaded.
- **兼容不自动升级 / Compatibility without forced upgrade**：旧文件原路可读；打开旧版保存默认仍旧版，用户显式选择才转换到新版。 / Legacy files remain readable; saving a legacy file keeps its version unless the user explicitly converts.
- **一切开源 / Everything open source**：协议、解析器、预览与构建引擎、内核与样品全部开源（MIT），任何人可复刻实现。 / Protocols, parsers, preview/build engines, kernel and samples are all open source (MIT); anyone may reimplement them.

## 文档清单 / Documents in this directory

- [PROTOCOL-WEIF.md](PROTOCOL-WEIF.md) — WEIF 协议自有编号 19003-1，版本 1.5 / WEIF protocol own serial 19003-1, v1.5
- [PROTOCOL-UOTX.md](PROTOCOL-UOTX.md) — `.uotx` 10031-1 / UOTX/X 10031-3，版本 1.5 / v1.5
- [PROTOCOL-UOLS.md](PROTOCOL-UOLS.md) — `.uols` 10034-8，版本 1.0 / v1.0
- [PROTOCOL-UOLX.md](PROTOCOL-UOLX.md) — `.uolx` 11031-7，版本 1.7 / v1.7
- [PROTOCOL-UOLM.md](PROTOCOL-UOLM.md) — `.uolm` 11032-8，版本 1.7 / v1.7
- [PROTOCOL-UOLT.md](PROTOCOL-UOLT.md) — `.uolt` 11036-4，版本 1.7 / v1.7
- 12 系 `.part` 12007-3、`.micb` 12007-9：只列编号，不展开。 / 12-series `.part` 12007-3 and `.micb` 12007-9: serials only, not expanded.
