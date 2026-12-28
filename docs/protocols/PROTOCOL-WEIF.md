# WEIF 正式协议 / WEIF Formal Protocol

## 1. 自有编号定版 / Own serial finalized

| 项 / Item | 值 / Value |
|---|---|
| 协议 / Protocol | WEIF |
| **自有编号 / Own serial** | **19003-1** |
| 版本 / Version | 1.5 |
| 定位 / Role | 上位协议：统辖 10 文档系、11 办公绘画系、12 压缩加密系自有格式的编号、能力边界与兼容原则 / Umbrella protocol governing serials, capability boundaries and compatibility of the in-house 10/11/12 format families |

WEIF 是协议本体，有自己的编号 **19003-1**，不靠任何单个格式的编号。此前以主场格式 `.uotx` 的编号 10031-1 指代 WEIF 的说法，自本定版起废止：10031-1 只表示 `.uotx` 格式本身，不再表示 WEIF 协议。

WEIF is the protocol itself and carries its own serial, **19003-1**; it does not borrow any single format's serial. The former practice of citing WEIF by its home format's serial (`.uotx` 10031-1) is retired by this finalization: 10031-1 denotes the `.uotx` format only, not the WEIF protocol.

## 2. 协议编号与格式编号的区别 / Protocol serial vs format serials

| 层级 / Level | 名称 / Name | 编号 / Serial | 版本 / Version |
|---|---|---|---|
| 协议 / Protocol | WEIF | **19003-1** | 1.5 |
| 10 文档系格式 / 10-series format | `.uotx` | 10031-1 | 1.5 |
| 10 文档系格式 / 10-series format | `.uotx` (UOTX/X) | 10031-3 | 1.5 |
| 10 文档系格式 / 10-series format | `.uols` | 10034-8 | 1.0 |
| 11 办公绘画系格式 / 11-series format | `.uolx` | 11031-7 | 1.7 |
| 11 办公绘画系格式 / 11-series format | `.uolm` | 11032-8 | 1.7 |
| 11 办公绘画系格式 / 11-series format | `.uolt` | 11036-4 | 1.7 |
| 12 压缩加密系格式 / 12-series format | `.part` | 12007-3 | 现行 / Current |
| 12 压缩加密系格式 / 12-series format | `.micb` | 12007-9 | 现行 / Current |

- 19 开头是协议本体的编号段，与 10/11/12 格式系编号段分开，一看便知是协议还是格式。 / The 19 prefix is the protocol's own serial range, separate from the 10/11/12 format-family ranges, so protocol and format are distinguishable at a glance.
- 格式升版、增删格式成员，只改格式编号表，不动 WEIF 自有编号 19003-1；WEIF 协议修订升版时，格式编号亦不随之改动。 / Format version bumps or membership changes update the format table only and never move WEIF's own serial 19003-1; WEIF revisions likewise do not renumber the formats.
- 引用写法：协议写「WEIF 19003-1（版本 1.5）」，格式写「`.uotx` 10031-1（版本 1.5）」，不得混写。 / Citation form: write the protocol as "WEIF 19003-1 (v1.5)" and a format as "`.uotx` 10031-1 (v1.5)"; never conflate them.

## 3. 沿革 / History

- 旧标准目录为 10003 系四部（framework / format / UOTP conversion / conformance）加合订流通版；1.5 主场编号 10031-1、UOTX/X 10031-3 为格式编号沿革。 / The legacy standard set was the 10003-series four parts plus a combined circulation edition; 10031-1 and UOTX/X 10031-3 are format-serial history.
- 2026-12-28 定版：WEIF 协议自有编号 19003-1，与格式编号正式分开；旧文件、旧信标、旧清单字段一律原路可读，不因编号定版改文件结构。 / Finalized 2026-12-28: WEIF's own serial is 19003-1, formally separated from format serials; legacy files, beacons and manifest fields remain readable as-is, with no file-structure change caused by this finalization.

## 4. 兼容申报 / Compatibility notes

- 本定版只改文档标注，不改任何文件格式、信标、载荷与能力边界。 / This finalization changes documentation labels only; no file format, beacon, payload or capability boundary changes.
- 存量文件清单中形如 `"weif":"10031-1(1.5)"` 的旧字段，表示主场格式分支标识（branch designation），不是 WEIF 协议编号；阅读器按旧口径兼容读取，不得据此把 10031-1 当作 WEIF 编号。后续实现版本如改该字段标注，须保留旧值可读。 / The legacy manifest field `"weif":"10031-1(1.5)"` in existing files denotes the home-format branch designation, not the WEIF protocol serial; readers keep accepting it under the old meaning, and it must not be cited as WEIF's serial. Any future relabeling of that field must keep the old value readable.
- 各格式正式协议见同目录 [README.md](README.md) 总览与各 `PROTOCOL-*.md` 分册；12 系只列编号不展开。 / Per-format specifications are in the [README.md](README.md) overview and the `PROTOCOL-*.md` documents in this directory; the 12-series is listed by serial only.
