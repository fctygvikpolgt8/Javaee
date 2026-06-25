# -*- coding: utf-8 -*-
"""
竞赛管理系统 - 竞赛负责人模块 答辩PPT生成脚本
"""

from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE
import os

# 颜色常量
PRIMARY_BLUE = RGBColor(0x40, 0x9E, 0xFF)
DARK_BLUE = RGBColor(0x30, 0x41, 0x56)
LIGHT_GRAY = RGBColor(0xF5, 0xF7, 0xFA)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)
BLACK = RGBColor(0x33, 0x33, 0x33)
GREEN = RGBColor(0x67, 0xC2, 0x3A)
RED = RGBColor(0xF5, 0x6C, 0x6C)

def add_title_slide(prs, title, subtitle, author, date):
    """添加封面页"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])  # 空白布局

    # 背景色
    background = slide.background
    fill = background.fill
    fill.solid()
    fill.fore_color.rgb = DARK_BLUE

    # 标题
    left = Inches(1)
    top = Inches(2)
    width = Inches(8)
    height = Inches(1.5)
    textbox = slide.shapes.add_textbox(left, top, width, height)
    tf = textbox.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = title
    p.font.size = Pt(36)
    p.font.color.rgb = WHITE
    p.font.bold = True
    p.alignment = PP_ALIGN.CENTER

    # 副标题
    left = Inches(1)
    top = Inches(3.5)
    width = Inches(8)
    height = Inches(1)
    textbox = slide.shapes.add_textbox(left, top, width, height)
    tf = textbox.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = subtitle
    p.font.size = Pt(24)
    p.font.color.rgb = WHITE
    p.alignment = PP_ALIGN.CENTER

    # 信息
    left = Inches(1)
    top = Inches(5)
    width = Inches(8)
    height = Inches(1.5)
    textbox = slide.shapes.add_textbox(left, top, width, height)
    tf = textbox.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = f"答辩人：{author}\n日期：{date}"
    p.font.size = Pt(18)
    p.font.color.rgb = WHITE
    p.alignment = PP_ALIGN.CENTER
    p.line_spacing = Pt(30)

    return slide

def add_content_slide(prs, title, content, has_subtitle=False):
    """添加内容页"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])  # 空白布局

    # 标题背景
    left = Inches(0)
    top = Inches(0)
    width = Inches(10)
    height = Inches(1.2)
    shape = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, left, top, width, height)
    shape.fill.solid()
    shape.fill.fore_color.rgb = PRIMARY_BLUE
    shape.line.fill.background()

    # 标题文字
    left = Inches(0.5)
    top = Inches(0.2)
    width = Inches(9)
    height = Inches(0.8)
    textbox = slide.shapes.add_textbox(left, top, width, height)
    tf = textbox.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = title
    p.font.size = Pt(28)
    p.font.color.rgb = WHITE
    p.font.bold = True

    # 内容
    left = Inches(0.5)
    top = Inches(1.5)
    width = Inches(9)
    height = Inches(5.5)
    textbox = slide.shapes.add_textbox(left, top, width, height)
    tf = textbox.text_frame
    tf.word_wrap = True

    # 处理内容
    lines = content.split('\n')
    for i, line in enumerate(lines):
        if i == 0:
            p = tf.paragraphs[0]
        else:
            p = tf.add_paragraph()

        # 判断是否是标题行
        if line.startswith('### '):
            p.text = line[4:]
            p.font.size = Pt(20)
            p.font.bold = True
            p.font.color.rgb = DARK_BLUE
        elif line.startswith('## '):
            p.text = line[3:]
            p.font.size = Pt(22)
            p.font.bold = True
            p.font.color.rgb = PRIMARY_BLUE
        elif line.startswith('- '):
            p.text = line
            p.font.size = Pt(16)
            p.font.color.rgb = BLACK
            p.level = 1
        elif line.startswith('• '):
            p.text = line
            p.font.size = Pt(16)
            p.font.color.rgb = BLACK
            p.level = 1
        elif line.strip() == '':
            p.text = ''
            p.font.size = Pt(8)
        else:
            p.text = line
            p.font.size = Pt(16)
            p.font.color.rgb = BLACK

        p.line_spacing = Pt(24)

    return slide

def add_table_slide(prs, title, headers, rows):
    """添加表格页"""
    slide = prs.slides.add_slide(prs.slide_layouts[6])  # 空白布局

    # 标题背景
    left = Inches(0)
    top = Inches(0)
    width = Inches(10)
    height = Inches(1.2)
    shape = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, left, top, width, height)
    shape.fill.solid()
    shape.fill.fore_color.rgb = PRIMARY_BLUE
    shape.line.fill.background()

    # 标题文字
    left = Inches(0.5)
    top = Inches(0.2)
    width = Inches(9)
    height = Inches(0.8)
    textbox = slide.shapes.add_textbox(left, top, width, height)
    tf = textbox.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = title
    p.font.size = Pt(28)
    p.font.color.rgb = WHITE
    p.font.bold = True

    # 表格
    rows_count = len(rows) + 1
    cols_count = len(headers)
    left = Inches(0.5)
    top = Inches(1.5)
    width = Inches(9)
    height = Inches(0.4 * rows_count)
    table = slide.shapes.add_table(rows_count, cols_count, left, top, width, height).table

    # 设置表头
    for i, header in enumerate(headers):
        cell = table.cell(0, i)
        cell.text = header
        cell.fill.solid()
        cell.fill.fore_color.rgb = PRIMARY_BLUE
        p = cell.text_frame.paragraphs[0]
        p.font.size = Pt(14)
        p.font.color.rgb = WHITE
        p.font.bold = True
        p.alignment = PP_ALIGN.CENTER

    # 设置数据行
    for i, row in enumerate(rows):
        for j, cell_text in enumerate(row):
            cell = table.cell(i + 1, j)
            cell.text = str(cell_text)
            p = cell.text_frame.paragraphs[0]
            p.font.size = Pt(12)
            p.font.color.rgb = BLACK
            p.alignment = PP_ALIGN.CENTER

            # 交替行颜色
            if i % 2 == 0:
                cell.fill.solid()
                cell.fill.fore_color.rgb = LIGHT_GRAY

    return slide

def main():
    # 创建PPT
    prs = Presentation()
    prs.slide_width = Inches(10)
    prs.slide_height = Inches(7.5)

    # 第1页：封面
    add_title_slide(
        prs,
        title="竞赛管理系统",
        subtitle="—— 竞赛负责人模块设计与实现",
        author="陈科雄",
        date="2026年6月"
    )

    # 第2页：目录
    add_content_slide(prs, "目录", """
## 答辩内容

1. 项目背景与需求分析
2. 系统架构设计
3. 数据库设计
4. 团队分工与角色定位
5. 竞赛负责人功能模块详解
6. 核心功能展示
7. 技术实现亮点
8. 项目总结与展望""")

    # 第3页：项目背景
    add_content_slide(prs, "一、项目背景与需求分析", """
### 背景与痛点

- 高校竞赛数量逐年增加，管理难度加大
- 传统线下管理模式效率低下、易出错
- 缺乏统一的信息管理平台

### 解决方案

- 开发B/S架构的竞赛管理系统
- 覆盖学生、教师、管理员、竞赛负责人四种角色
- 实现竞赛全生命周期管理

### 核心价值

- ✅ 信息集中管理
- ✅ 流程线上化
- ✅ 数据可视化分析""")

    # 第4页：系统架构
    add_table_slide(
        prs,
        "二、系统架构设计 - 技术栈",
        ["层次", "技术", "版本", "用途"],
        [
            ["前端", "Vue 3", "3.5.x", "前端框架"],
            ["构建", "Vite", "8.x", "构建工具"],
            ["UI", "Element Plus", "2.14.x", "组件库"],
            ["状态", "Pinia", "3.x", "状态管理"],
            ["HTTP", "Axios", "1.x", "请求库"],
            ["后端", "Spring Boot", "3.2.5", "Web框架"],
            ["ORM", "MyBatis-Plus", "3.5.5", "持久层"],
            ["数据库", "MySQL", "8.x", "数据存储"],
            ["认证", "JJWT", "0.12.5", "JWT认证"],
        ]
    )

    # 第5页：数据库设计
    add_table_slide(
        prs,
        "三、数据库设计 - 核心表结构",
        ["表名", "说明", "关键字段"],
        [
            ["sys_user", "用户表", "username, password, real_name, role"],
            ["competition", "竞赛表", "title, category, level, status, manager_id"],
            ["registration", "报名表", "competition_id, user_id, status"],
            ["score", "成绩表", "competition_id, user_id, score_value, award"],
            ["notification", "通知表", "title, content, type, target_role"],
        ]
    )

    # 第6页：团队分工
    add_table_slide(
        prs,
        "四、团队分工与角色定位",
        ["成员", "负责模块", "主要职责"],
        [
            ["陈科雄", "竞赛负责人模块", "竞赛全生命周期管理"],
            ["黄日旭", "学生模块", "报名、查看成绩"],
            ["宁毅", "管理员模块", "用户管理、公告发布"],
            ["徐德泽", "教师模块", "成绩管理、作品评审"],
        ]
    )

    # 第7页：竞赛管理
    add_content_slide(prs, "五、功能模块详解 - 竞赛管理", """
### 功能列表

- 创建竞赛：填写名称、类别、级别、地点、时间等信息
- 编辑竞赛：修改竞赛详细信息
- 删除竞赛：删除竞赛记录
- 发布竞赛：将草稿状态转为发布中
- 下架竞赛：将竞赛下架
- 开放报名：开放竞赛报名通道
- 开始竞赛：将竞赛状态切换为进行中

### 竞赛状态流转

草稿(0) → 发布中(1) → 报名中(2) → 进行中(3) → 已结束(4)

### 技术实现

- 前端：CompetitionList.vue + CompetitionForm.vue
- 后端：CompetitionController → CompetitionService → CompetitionMapper
- 接口：/api/competition RESTful风格""")

    # 第8页：报名查看
    add_content_slide(prs, "五、功能模块详解 - 报名查看", """
### 功能列表

- 报名列表：查看所有竞赛报名记录
- 条件筛选：按竞赛、状态、学生姓名筛选
- 导出名单：导出报名名单

### 报名状态

- 待审核(0) → 已通过(1)
- 待审核(0) → 已拒绝(2)
- 待审核(0) → 已取消(3)

### 技术实现

- 前端：RegistrationList.vue
- 后端：RegistrationController → RegistrationService
- 权限：只读查看，不可审核（审核由教师负责）""")

    # 第9页：成绩与获奖
    add_content_slide(prs, "五、功能模块详解 - 成绩与获奖", """
### 成绩查看（只读）

- 成绩列表：只读查看所有竞赛成绩
- 成绩筛选：按竞赛、学生筛选
- 发布通知：通知参赛学生成绩已发布

### 获奖管理

- 获奖列表：查看有获奖记录的成绩
- 发布获奖名单：通知获奖学生

### 权限边界

- 教师：录入/修改/删除成绩、批量导入
- 竞赛负责人：查看成绩（只读）、发布通知

### 技术实现

- 前端：ScoreList.vue + AwardList.vue
- 常量：src/constants/score.js（获奖等级选项）
- 后端：ScoreController → ScoreService""")

    # 第10页：公告与统计
    add_content_slide(prs, "五、功能模块详解 - 公告与统计", """
### 公告查看（只读）

- 公告列表：查看所有公告
- 类型筛选：SYSTEM / COMPETITION / REGISTRATION
- 公告详情：查看完整内容

### 权限说明

- 管理员：创建/编辑/删除公告
- 竞赛负责人：查看公告（只读）

### 数据统计

- 竞赛概览：竞赛总数、报名人数、通过率、获奖人数
- 获奖统计：按奖项分组展示
- 类别分布：学科竞赛、科创竞赛、文体竞赛
- 级别分布：国家级、省级、校级
- 热门竞赛：按报名人数排序""")

    # 第11页：权限边界
    add_table_slide(
        prs,
        "六、权限边界总览",
        ["操作", "权限", "说明"],
        [
            ["创建/编辑/删除竞赛", "✅", "核心职责"],
            ["发布/下架竞赛", "✅", "状态流转管理"],
            ["查看报名信息", "✅", "只读，支持导出"],
            ["录入/修改/删除成绩", "❌", "由教师负责"],
            ["批量导入成绩", "❌", "由教师负责"],
            ["发布成绩通知", "✅", "通知参赛学生"],
            ["发布获奖名单", "✅", "通知获奖学生"],
            ["创建/编辑/删除公告", "❌", "由管理员负责"],
            ["查看公告", "✅", "只读"],
            ["查看数据统计", "✅", "只读分析"],
        ]
    )

    # 第12页：技术亮点
    add_content_slide(prs, "七、技术实现亮点", """
### 1. 分层架构设计

- Controller层：接收请求、参数校验
- Service层：业务逻辑处理
- Mapper层：数据库操作

### 2. 统一响应格式

- R.java 统一响应：{ code: 200, message: "操作成功", data: {...} }

### 3. JWT认证机制

- Token有效期24小时
- 包含：userId、username、role
- 通过 Authorization: Bearer <token> 传递

### 4. 前后端双重校验

- 前端：Element Plus表单校验
- 后端：Jakarta Validation注解

### 5. 状态机设计

- 竞赛状态：草稿→发布中→报名中→进行中→已结束
- 报名状态：待审核→已通过/已拒绝/已取消""")

    # 第13页：功能展示 - 竞赛列表
    add_content_slide(prs, "八、功能模块展示 - 竞赛列表页", """
### CompetitionList.vue

┌─────────────────────────────────────────────────────────┐
│  竞赛管理                                    [+ 新增]   │
├─────────────────────────────────────────────────────────┤
│  搜索：[________________] [类别▼] [级别▼] [状态▼] [查询] │
├─────────────────────────────────────────────────────────┤
│  ┌─────┬──────────┬──────┬──────┬──────┬──────┐        │
│  │ ID  │ 竞赛名称  │ 类别 │ 级别 │ 状态 │ 操作 │        │
│  ├─────┼──────────┼──────┼──────┼──────┼──────┤        │
│  │  1  │ 数学建模  │ 学科 │ 国家 │ 报名中│编辑删除│       │
│  │  2  │ 程序设计  │ 学科 │ 校级 │ 报名中│编辑删除│       │
│  │  3  │ 互联网+   │ 科创 │ 校级 │发布中│编辑删除│       │
│  └─────┴──────────┴──────┴──────┴──────┴──────┘        │
└─────────────────────────────────────────────────────────┘

### 功能特点

- 表格展示所有竞赛信息
- 支持多条件筛选搜索
- 分页显示，支持翻页
- 操作按钮：编辑、删除""")

    # 第14页：功能展示 - 统计页
    add_content_slide(prs, "八、功能模块展示 - 数据统计页", """
### Statistics.vue

┌─────────────────────────────────────────────────────────┐
│  数据统计                                               │
├─────────────────────────────────────────────────────────┤
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐      │
│  │竞赛总数 │ │报名人数 │ │ 通过率  │ │获奖人数 │      │
│  │   10    │ │   56    │ │  78%    │ │   23    │      │
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘      │
├─────────────────────────────────────────────────────────┤
│  ┌─────────────────────┐ ┌─────────────────────┐       │
│  │    类别分布饼图      │ │    级别分布饼图      │       │
│  │   学科/科创/文体     │ │   国家/省级/校级     │       │
│  └─────────────────────┘ └─────────────────────┘       │
├─────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────┐       │
│  │            热门竞赛排名柱状图                │       │
│  └─────────────────────────────────────────────┘       │
└─────────────────────────────────────────────────────────┘

### 功能特点

- 统计卡片展示关键指标
- ECharts图表可视化
- 支持多维度数据分析""")

    # 第15页：项目总结
    add_content_slide(prs, "九、项目总结与收获", """
### 完成工作

✅ 实现竞赛负责人全部6大功能模块
   - 竞赛管理（CRUD + 状态流转）
   - 报名查看（列表 + 筛选）
   - 成绩查看（只读）
   - 获奖管理（发布通知）
   - 公告查看（只读）
   - 数据统计（可视化）

✅ 完成前后端联调
✅ 实现JWT认证与权限控制
✅ 实现数据统计与可视化分析

### 项目收获

- 掌握Vue3 + Spring Boot全栈开发
- 理解RESTful API设计规范
- 学会分层架构设计思想
- 提升团队协作能力""")

    # 第16页：未来展望
    add_content_slide(prs, "十、未来展望", """
### 功能优化

- 📊 增加更多统计维度（时间趋势、院系分布）
- 📤 完善导出功能（Excel报表、PDF证书）
- 🔔 增强消息推送（站内信、邮件通知）
- 📱 移动端适配（响应式设计）

### 技术提升

- 🚀 引入Redis缓存，提升查询性能
- 🔒 完善权限系统，支持更细粒度控制
- 📝 增加操作日志，便于审计追踪
- 🧪 编写单元测试，保证代码质量""")

    # 第17页：致谢
    add_content_slide(prs, "致谢", """


感谢指导老师的悉心指导


感谢团队成员的协作配合


感谢答辩老师的宝贵意见








谢谢大家！""")

    # 保存PPT
    output_path = r"C:\Users\陈科雄\Desktop\竞赛管理系统-答辩PPT-陈科雄.pptx"
    prs.save(output_path)
    print(f"PPT已生成：{output_path}")

if __name__ == "__main__":
    main()
