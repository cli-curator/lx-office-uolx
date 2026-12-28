# 绘画办公内核 / Painting-Office Kernel

中文：LX 绘画办公内核独立可复刻模块，一切开源，谁都能复刻。锚点图层、上下层、磁吸辅助线、两段式移动、代码视图标记、画家渲染，单文件零依赖 Python 参考实现，算法与 LX Office 本体一致（坐标 1/100mm、安全区 15mm、捕获 3.2mm、释放 5.6mm 滞回、精调阻尼 0.35）。
English: The standalone, replicable LX painting-office kernel, fully open source. Anchor layers, stacking, magnetic guides, two-stage move, code-view markup and painter rendering in one dependency-free Python reference module, same algorithms as LX Office (units 1/100 mm, 15 mm safe margin, 3.2 mm capture, 5.6 mm hysteresis release, 0.35 fine damping).

## 核心思想 / Core idea
- 没排版更自由：零排斥，文字自由移动、重叠正常，Z 轴只管遮挡。/ No typesetting: zero repulsion, free movement, overlap is normal, Z only occludes.
- 固定坐标锚点：每层 x/y/w/h + z，编辑页、导出、外部打开同一坐标树。/ Fixed anchors: x/y/w/h + z per layer, one coordinate tree for edit/export/external view.
- 画家算法：自底向上合成，所见即导出。/ Painter's algorithm: bottom-up compositing, what you see is what exports.

## API
| 函数 / Function | 说明 / Description |
|---|---|
| `Layer(id,kind,text,x,y,w,h,z,size,bold,align,fill,color,hidden,locked,ref)` | 锚点图层 / anchor layer |
| `Page(w,h,layers)` `.add() .sorted() .move_z() .hit() .overlaps() .to_json()` | 页面与上下层 / page & stacking |
| `guides(page,others,bw,bh)` | 四维辅助线 / four guide families |
| `snap_box(page,x,y,w,h,others,capture,held_x,held_y,release,fx_off,fy_off)` | 磁吸滞回，表格整组 / sticky snap, table groups |
| `two_stage_delta(delta,velocity)` | 两段式粗精调 / two-stage move |
| `parse_code(src)` | 代码标记 -> 图层 / markup -> layers |
| `render_html(page)` / `render_svg(page)` / `render_png(page,path)` | 画家渲染 / painter rendering |

## 算法 / Algorithms
1. 辅助线：安全区/页边/中线 + 静止图层左中右上中下边缘、基线（h*4/5）、等间距 5mm 候选。/ Guides: safe margin, edges, centre + other layers' edges, baseline (h*4/5), 5 mm equal-spacing candidates.
2. 磁吸：特征点（左/中/右、上/中/下/基线，表格加内部网格线）找阈值内最近线捕获；已吸线用更大释放阈值滞回保持。/ Snap: feature points find nearest guide within capture; held guide uses larger release threshold.
3. 两段式：速度 >600px/s 粗调 1:1，慢移精调 ×0.35。/ Two-stage: fast 1:1, slow ×0.35.
4. 代码标记：`= 标题`、`- 列表`、`+ 编号`、`#align`、`#text(size:)`、`#highlight/#rect(fill:)`、`#table(columns:)`、`#footnote`，未知函数明示报错。/ Markup as listed; unknown functions reported.
5. 画家渲染：按 z 升序跳隐藏层合成 HTML/SVG/PNG。/ Render z-ascending, skipping hidden layers.

## 样品 / Sample
```bash
python3 lx_kernel.py            # 自检 / self-test
python3 samples/demo_kernel.py  # 生成 demo.html/svg/json / generate outputs
```
许可 MIT。/ MIT License.
