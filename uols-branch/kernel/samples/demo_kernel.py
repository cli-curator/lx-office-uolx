#!/usr/bin/env python3
"""样品：代码标记 -> 锚点图层 -> 磁吸移动 -> 画家渲染 HTML/SVG/JSON。
Sample: markup -> anchor layers -> magnetic move -> painter HTML/SVG/JSON."""
import pathlib,sys
sys.path.insert(0,str(pathlib.Path(__file__).parent.parent))
from lx_kernel import Page,parse_code,snap_box,render_html,render_svg
CODE="""= 季度数据汇报 Quarterly Report
#align(center)[办公绘画内核样品 / Painting-office kernel sample]
#highlight(fill: yellow)[重点数据 1280，背景黄色]
#rect(fill: lightblue)[本月收入 9.6万，增长 15%]
- 新增用户 1280
+ 整理数据
#table(columns: 3, [项目], [数量], [变化], [用户], [1280], [+12%])
#footnote[样品数据 / Sample data]"""
layers,errors=parse_code(CODE); page=Page(); page.layers=layers
print("layers",len(layers),"errors",errors)
# 磁吸演示：把标题左缘拖到安全区附近自动吸正 / snap demo
t=layers[0]; nx,ny,gx,gy=snap_box(page,1750,t.y,t.w,t.h,layers[1:])
print(f"snap title x {t.x}->{nx} guide_x={gx}"); t.x=nx
here=pathlib.Path(__file__).parent
(here/"demo.html").write_text(render_html(page),encoding="utf-8")
(here/"demo.svg").write_text(render_svg(page),encoding="utf-8")
(here/"demo.json").write_text(page.to_json(),encoding="utf-8")
print("wrote demo.html demo.svg demo.json overlaps",page.overlaps())
