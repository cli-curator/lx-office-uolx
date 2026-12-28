# .uols 正式协议 / .uols Formal Protocol

## 1. 编号与版本 / Serial and version

| 项 / Item | 值 / Value |
|---|---|
| 后缀 / Extension | `.uols` |
| 编号 / Serial | 10034-8 |
| 版本 / Version | 1.0（定版 / finalized） |
| 归属 / Family | 10 文档系 / 10-series documents |
| 定位 / Role | 模板加宏，对标 DOCX 家族 `.dotm`；半流半声明 / Template + macro, mirroring `.dotm`; half-flow, half-declarative |
| MIME（建议）/ Suggested MIME | `application/vnd.uol.template-macro+xml+zip` |

`.uols` 无画笔，不随 11 系矢量画笔升级；编号定版只标明身份，不改结构。 / `.uols` has no brush and does not follow the 11-series vector-brush upgrade; serial finalization labels identity only and changes no structure.

## 2. 设计定位 / Design positioning

`.uols` 借 DOCX 家族 OPC 骨架（ZIP + XML + rels + `[Content_Types].xml`），内核仍是锚点图层：固定坐标、上下层、磁吸辅助线、代码视图标记。模板字段 `{{字段}}` 加可编辑区，支持批量填充生成文档；宏为声明式批量脚本。半流半声明：模板字段与可编辑区按声明填充，图层坐标钉死不漂移。去掉 XML 就不再是 DOCX 家族——那是 `.uolx` 的地盘，两者分工不混。

`.uols` borrows the DOCX-family OPC skeleton (ZIP + XML + rels + `[Content_Types].xml`) while its core remains anchor layers: fixed coordinates, stacking order, magnetic guides, code-view markup. Template fields `{{field}}` plus editable regions support batch document generation; macros are declarative batch scripts. Half-flow, half-declarative: fields and regions fill by declaration while layer coordinates stay pinned. Removing the XML would leave the DOCX family — that is `.uolx` territory; the two do not mix.

## 3. 结构 / Structure

```text
[Content_Types].xml               内容类型声明 / Content type declarations
_rels/.rels                       包关系 / Package relationships
uol/document.xml                  主部件：页与锚点图层（x/y/w/h mm、z 上下层、fill 背景色）
                                  Main part: pages and anchor layers (x/y/w/h mm, z-order, fill)
uol/template.xml                  模板字段 {{字段}} 与可编辑区 / Template fields and editable regions
uol/styles.xml                    样式 / Styles
uol/theme.xml                     主题色 / Theme colors
uol/macros/macroProject.uolmacro  宏脚本（手动运行）/ Macro script (manual run only)
uol/embeddings/*                  附件 / Attachments
uol/hashes.xml                    部件 SHA-256 清单 / Per-part SHA-256 manifest
docProps/core.xml                 核心属性（标注编号 10034-8、版本 1.0）/ Core properties (serial 10034-8, version 1.0)
```

与 `.dotm` 对照：骨架同源（OPC、rels、Content_Types），内核不同——`.dotm` 主部件是流式段落加 VBA 二进制宏，`.uols` 主部件是锚点图层坐标加声明式脚本，另有独立模板部件与哈希清单。改后缀为 `.zip` 可查看部件（与 `.uolx` 双层魔数不可直接查看相对）。

Versus `.dotm`: same skeleton (OPC, rels, Content_Types), different core — `.dotm` carries flow paragraphs and binary VBA macros; `.uols` carries anchor-layer coordinates and declarative scripts, plus a dedicated template part and hash manifest. Renaming to `.zip` exposes the parts (unlike `.uolx` dual-magic, which is not directly viewable).

## 4. 能力边界 / Capability boundaries

- 模板：允许，字段加可编辑区，批量填充。 / Template: allowed; fields plus editable regions, batch filling.
- 宏：允许，声明式批量脚本，绝不自动执行。 / Macros: allowed; declarative batch scripts, never auto-executed.
- 附件：允许，须在 rels 与 Content_Types 双声明。 / Attachments: allowed; must be declared in both rels and Content_Types.
- 画笔：无。绘画交给 11 系 `.uolx` 家族。 / Brush: none. Painting belongs to the 11-series `.uolx` family.

## 5. 强校验 / Strict validation

- 缺 `[Content_Types].xml`、`_rels/.rels`、`uol/document.xml`、`uol/template.xml`、`uol/hashes.xml` 任一必需部件：拒绝。 / Missing any required part: reject.
- 主部件或模板部件 ContentType 不符：拒绝。 / Main/template content-type mismatch: reject.
- 宏或附件部件未在 `_rels/.rels` 声明：拒绝，防改名塞入。 / Undeclared macro/attachment parts: reject.
- 附件未在 `[Content_Types].xml` 声明 embedding 类型：拒绝。 / Attachment without embedding content type: reject.
- 任一部件 SHA-256 与 `uol/hashes.xml` 不符：拒绝。 / Any SHA-256 mismatch: reject.
- 宏含 `autoexec`/`onopen`/`autorun` 自动执行入口：拒绝；解析与预览永不执行宏。 / Auto-exec macro entries: reject; parsing and preview never execute macros.
- 双层魔数 PDF 开头文件冒充 `.uols`：拒绝并明示属 `.uolx` 家族。 / Dual-magic PDF-headed files posing as `.uols`: reject with a pointer to the `.uolx` family.

## 6. 图层模型 / Layer model

`uol/document.xml` 中每层含 id、kind、x/y/w/h（mm）、z 上下层、size、bold、fill 背景色、locked、placeholder 与文本。文字自由移动、重叠正常，零排斥不用排版引擎。

Each layer in `uol/document.xml` carries id, kind, x/y/w/h in mm, z-order, size, bold, fill, locked, placeholder and text. Text moves freely; overlap is normal; zero repulsion, no typesetting engine.

## 7. 兼容 / Compatibility

- 旧样品（编号定版前生成）解析照常，新样品带 10034-8 / 版本 1.0 标注。 / Pre-finalization samples still parse; new samples carry the 10034-8 / v1.0 marking.
- LX Office 可导出与导入 `.uols`（哈希校验、宏不执行）；外部阅读器一致性未验，不称保真。 / LX Office exports and imports `.uols` (hash-checked, macros never run); external-reader consistency is unverified and not claimed as fidelity.
- `.uols` 位于仓库分支结构（`uols-branch/`），未合并主分支三格式；正式编号已定版 10034-8。 / `.uols` lives in the repository branch structure (`uols-branch/`), not merged into the main three formats; its serial is finalized as 10034-8.

## 8. 实现参考 / Reference implementation

```bash
python3 uols-branch/sdk/uols.py build uols-branch/samples/demo.uols-code -o demo.uols --macro uols-branch/samples/batch.uolmacro --attach uols-branch/samples/readme.txt
python3 uols-branch/sdk/uols.py parse demo.uols
python3 uols-branch/sdk/uols.py preview demo.uols -o demo.html --png demo.png
```

结构说明另见 `uols-branch/docs/FORMAT-UOLS.md`。 / See also `uols-branch/docs/FORMAT-UOLS.md`.
