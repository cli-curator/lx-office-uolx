# .uols 分支准备包 / .uols Branch Preparation Package

中文：.uols 对标 .dotm 模板加宏，绘画办公格式，结构套 DOCX 家族 OPC/ZIP+XML+rels，与 .uolx 双层魔数区分。含结构说明、解析器、构建脚本、预览、样品往返。编号定版10034-8，版本1.0，归10文档系。
English: .uols mirrors .dotm (template + macro), a painting-office format using DOCX-family OPC/ZIP+XML+rels, distinct from dual-magic .uolx. Includes structure spec, parser, builder, preview and round-trip samples. Serial finalized as 10034-8, version 1.0, 10-series document family.

- 结构 / Structure: `docs/FORMAT-UOLS.md`
- 工具 / Tool: `sdk/uols.py`（build / parse / preview）
- 样品 / Samples: `samples/demo.uols-code`、`demo.uols`、`demo.html`、`demo.png`、`batch.uolmacro`

- 内核 / Kernel: `kernel/lx_kernel.py` + `kernel/README.md`（绘画办公内核开源可复刻 / open painting-office kernel）
