# .uols 格式结构 / .uols Format Structure

## 定位 / Positioning
- 中文：.uols 对标 DOCX 家族 .dotm（模板加宏），是绘画办公格式：锚点图层、上下层、磁吸辅助线、代码视图标记，模板字段 `{{字段}}` 可批量填充。
- English: .uols mirrors .dotm (template + macro) in the DOCX family. It is a painting-office format: anchor layers, stacking order, magnetic guides, code-view markup, and `{{field}}` template fields for batch filling.
- 编号定版：10034-8，版本1.0，归10开头文档系（与 .uotx 10031-1/UOTX/X 10031-3 同系；11办公绘画系为 .uolx/.uolm/.uolt 版本1.7，12压缩加密系为 .part 12007-3/.micb 12007-9）。结构与画笔不因编号定版而改。 / Serial finalized: 10034-8, version 1.0, 10-series document family. Structure and brush behavior are unchanged.
- MIME（建议）/ Suggested MIME: `application/vnd.uol.template-macro+xml+zip`

## 与 .uolx 区分 / Difference from .uolx
| 项 / Item | .uolx 11031-7 版本1.7 | .uols 10034-8 版本1.0 |
|---|---|---|
| 容器 / Container | 双层魔数 PDF 套+载荷 / Dual-magic PDF suite + payload | OPC/ZIP+XML+rels，套 DOCX 家族 / OPC/ZIP+XML+rels, DOCX-family structure |
| 改后缀 zip / Rename to zip | 不能直接查看 / Not directly viewable | 能查看部件 / Parts are viewable |
| 宏 / Macro | 禁止 / Forbidden | 允许，绝不自动执行 / Allowed, never auto-executed |
| 附件 / Attachments | 禁止 / Forbidden | 允许，须声明 / Allowed, must be declared |
| 模板 / Template | 非模板 / Not a template | 模板字段+可编辑区 / Fields + editable regions |

## OPC 部件 / OPC Parts
```text
[Content_Types].xml          内容类型声明 / Content type declarations
_rels/.rels                  包关系 / Package relationships
uol/document.xml             主部件：页与锚点图层 / Main part: page and anchor layers
uol/template.xml             模板字段与可编辑区 / Template fields and editable regions
uol/styles.xml               样式 / Styles
uol/theme.xml                主题色 / Theme colors
uol/macros/macroProject.uolmacro  宏脚本（手动运行）/ Macro script (manual run only)
uol/embeddings/*             附件 / Attachments
uol/hashes.xml               部件 sha256 清单 / Per-part sha256 manifest
docProps/core.xml            核心属性 / Core properties
```

## 能力边界强校验 / Capability Enforcement
- 缺 `[Content_Types].xml`、`_rels/.rels`、`uol/document.xml`、`uol/template.xml`、`uol/hashes.xml` 任一必需部件：拒绝。 / Missing any required part: reject.
- 主部件或模板部件 ContentType 不符：拒绝。 / Main/template content type mismatch: reject.
- 宏或附件部件未在 `_rels/.rels` 声明：拒绝，防改名塞入。 / Undeclared macro/attachment parts: reject.
- 附件未在 `[Content_Types].xml` 声明 embedding 类型：拒绝。 / Attachment without embedding content type: reject.
- 任一部件 sha256 与 `uol/hashes.xml` 不符：拒绝。 / Any sha256 mismatch: reject.
- 宏含 `autoexec`/`onopen`/`autorun` 自动执行入口：拒绝；解析与预览永不执行宏。 / Auto-exec macro entries: reject; parsing/preview never execute macros.
- 双层魔数 PDF 开头文件冒充 .uols：拒绝并明示属 .uolx 家族。 / Dual-magic PDF-headed files posing as .uols: reject.

## 图层模型 / Layer Model
`uol/document.xml` 中每层含 id、kind、x/y/w/h（mm）、z 上下层、size、bold、fill 背景色、locked、placeholder 与文本。文字自由移动、重叠正常，零排斥不用排版。 / Each layer carries id, kind, x/y/w/h in mm, z-order, size, bold, fill, locked, placeholder and text. Text moves freely; overlap is normal; zero repulsion, no typesetting engine.

## 工具 / Tools
- 构建 / Build: `python3 sdk/uols.py build samples/demo.uols-code -o demo.uols --macro samples/batch.uolmacro --attach samples/readme.txt`
- 解析 / Parse: `python3 sdk/uols.py parse samples/demo.uols`
- 预览 / Preview: `python3 sdk/uols.py preview samples/demo.uols -o demo.html --png demo.png`
