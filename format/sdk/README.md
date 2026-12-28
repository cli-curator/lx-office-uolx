# LX 预览引擎与构建脚本引擎 SDK / LX Preview Engine and Build-Script Engine SDK

给程序员的独立引擎，不依赖 LX Office 软件。复杂留给软件，简单留给人。  
Standalone engines for programmers, independent of the LX Office app. Complexity stays in the software; simplicity stays with people.

## 构建引擎 / Build engine
把代码视图标记或图层 JSON 构建为双套文件，能力强校验，宏绝不自动执行。  
Build code-view markup or layer JSON into dual-suite files, with strict capability checks. Macros are never executed.

```bash
上位协议 WEIF 自有编号 19003-1（版本1.5），与格式编号分开。全部格式版本编号：.uotx 10031-1/UOTX-X 10031-3 版本1.5、.uols 10034-8 版本1.0、.uolx 11031-7/.uolm 11032-8/.uolt 11036-4 版本1.7、.part 12007-3/.micb 12007-9 现行；外部格式无自有编号。 / All format versions/serials as listed.

# 代码 -> .uolx（11031-7 版本1.7，无宏无附件）/ Code -> .uolx
python3 uolx_build.py ../samples/sdk-demo/demo.uolx-code -o demo.uolx
# 图层 JSON -> .uolm（11032-8 版本1.7，只宏）/ Layer JSON -> .uolm
python3 uolx_build.py layers.json -o demo.uolm --macro batch.uolmacro
# 图层 JSON -> .uolt（11036-4 版本1.7，只附件）/ Layer JSON -> .uolt
python3 uolx_build.py layers.json -o demo.uolt --attach readme.txt
```

代码标记 / Code markup: `= 标题 / Title`、`== 小标题 / Subtitle`、`- 列表 / List`、`+ 编号 / Numbering`、`*加粗* / *Bold*`、`#align(center)[居中 / Centered]`、`#text(size: 36pt)[大字 / Large]`、`#table(columns: 2, [项目 / Item], [数量 / Count])`、`#highlight(fill: yellow)[重点 / Key]`、`#rect(fill: lightblue)[数据 / Data]`、`#footnote[脚注 / Footnote]`。

## 预览引擎 / Preview engine
解析载荷图层，按上下层顺序渲染 HTML 预览；装有 Pillow 时同时渲染 PNG。哈希与能力边界先校验，宏不执行、附件只列名。  
Parse payload layers and render an HTML preview in stacking order; render PNG too when Pillow is available. Hashes and capability boundaries are checked first; macros are not executed and attachments are only listed.

```bash
python3 uolx_preview.py demo.uolx -o demo.html --png demo.png
python3 ../parser/uolx_parse.py demo.uolx
```

## 往返实测 / Round-trip test
```bash
cd ../samples/sdk-demo
python3 ../../sdk/uolx_build.py demo.uolx-code -o demo.uolx
python3 ../../sdk/uolx_preview.py demo.uolx -o demo.html --png demo.png
python3 ../../parser/uolx_parse.py demo.uolx
```
样品目录内已有构建好的 `demo.uolx`、`demo.html`、`demo.png` 可直接对照。  
The sample folder already contains built `demo.uolx`, `demo.html` and `demo.png` for direct comparison.

## 申报 / Notes
- SDK 样品字体与 ICC 为占位，正式文件用 `--font` 传入按用字子集字体。 / SDK sample font and ICC are placeholders; pass a used-glyph subset font with `--font` for production files.
- PDF 套为最小可读套，完整设计渲染以 LX Office 导出为准。 / The PDF suite is minimal and readable; full design rendering follows LX Office export.
- 预览 PNG 中文字体取决于本机字体，HTML 预览用浏览器字体。 / PNG preview CJK glyphs depend on local fonts; HTML preview uses browser fonts.
