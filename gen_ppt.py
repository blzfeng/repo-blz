# -*- coding: utf-8 -*-
"""
基于李朝阳述职报告模板，生成鲍刘柱述职报告
"""
import copy
import shutil
from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN
import lxml.etree as etree

SRC = r'F:\BLZ-金牌工作\述职报告\述职报告-李朝阳.pptx'
DST = r'F:\BLZ-金牌工作\述职报告\述职报告-鲍刘柱.pptx'

shutil.copy2(SRC, DST)
prs = Presentation(DST)


# ─────────────────────────────────────────────
# 工具函数
# ─────────────────────────────────────────────
def replace_text_in_shape(shape, old, new):
    """替换 shape 中的文字，保留原有格式"""
    if not shape.has_text_frame:
        return
    for para in shape.text_frame.paragraphs:
        for run in para.runs:
            if old in run.text:
                run.text = run.text.replace(old, new)


def set_textbox_content(shape, lines, font_size=None, bold=None, color=None):
    """清空并重新写入文本框内容（lines: list of str）"""
    if not shape.has_text_frame:
        return
    tf = shape.text_frame
    tf.clear()
    for i, line in enumerate(lines):
        if i == 0:
            para = tf.paragraphs[0]
        else:
            para = tf.add_paragraph()
        run = para.add_run()
        run.text = line
        if font_size:
            run.font.size = Pt(font_size)
        if bold is not None:
            run.font.bold = bold
        if color:
            run.font.color.rgb = RGBColor(*color)


def find_shape_by_name(slide, name):
    for shape in slide.shapes:
        if shape.name == name:
            return shape
    return None


def find_textbox_containing(slide, keyword):
    for shape in slide.shapes:
        if shape.has_text_frame and keyword in shape.text_frame.text:
            return shape
    return None


# ─────────────────────────────────────────────
# 第1页：封面 - 替换姓名
# ─────────────────────────────────────────────
slide1 = prs.slides[0]
for shape in slide1.shapes:
    if shape.has_text_frame:
        replace_text_in_shape(shape, '李朝阳', '鲍刘柱')

# ─────────────────────────────────────────────
# 第4页：个人介绍
# ─────────────────────────────────────────────
slide4 = prs.slides[3]
for shape in slide4.shapes:
    if shape.has_text_frame:
        txt = shape.text_frame.text
        if '李朝阳' in txt or '姓名' in txt or 'MES' in txt or '岗位' in txt:
            # 找主要内容文本框
            if len(txt) > 20:
                set_textbox_content(shape, [
                    '姓名：鲍刘柱',
                    '',
                    '岗位：MES系统开发工程师',
                    '',
                    '主要职责：',
                    '1. MES系统异常处理与维护',
                    '2. XML审单检测系统开发',
                    '3. 数据报表开发与优化',
                    '4. OpenClaw智能体技能开发',
                    '5. 自动计划系统开发',
                ], font_size=14)

# ─────────────────────────────────────────────
# 第6页：工作总结表格（阶段性工作总结）
# ─────────────────────────────────────────────
slide6 = prs.slides[5]
for shape in slide6.shapes:
    if shape.has_text_frame:
        replace_text_in_shape(shape, '阶段性工作总结', '阶段性工作总结')
    if shape.shape_type == 19:  # TABLE
        tbl = shape.table
        # 清空并重写表格内容
        try:
            headers = ['工作分类', '工作内容']
            rows_data = [
                ('异常处理', 'MES系统异常问题日常处理'),
                ('审单开发', '新增多项XML审单检测逻辑：\n• 检查异形板件封边\n• 检查灯槽走线是否外露\n• XML孔位朝向检测\n• XML侧板开槽\n• C型拉手下柜\n• 衣柜薄背板\n• 检查是否带出短柄铰链'),
                ('MES开发', '• 衣柜3课自动计划上线\n• 七课工艺删除和类别修改\n• 设备分配类型批次数据存储\n• 八课根据位置是否为空派工开发'),
                ('数据分析系统', '• 技术部月报（多表）\n• 板材利用率数据（多表）\n• 基地品质周例会（多表）\n• 制造二厂月数据（多表）\n• 2026基地运营指标\n• MES试组装需求'),
                ('报表', '• 生管课报表修改\n• 格栅数据报表调整\n• 自动计划报表调整'),
                ('OpenClaw智能体', '• 一对一培训数据获取修复\n• skill呆滞流程技能开发'),
            ]
            for r_idx, (cat, content) in enumerate(rows_data):
                if r_idx + 1 < len(tbl.rows):
                    cell0 = tbl.cell(r_idx + 1, 0)
                    cell1 = tbl.cell(r_idx + 1, 1)
                    cell0.text = cat
                    cell1.text = content
        except Exception:
            pass

# ─────────────────────────────────────────────
# 第7页：工作亮点1 - XML审单检测
# ─────────────────────────────────────────────
slide7 = prs.slides[6]
for shape in slide7.shapes:
    if shape.has_text_frame:
        txt = shape.text_frame.text
        if '标准操作流程' in txt or '零售' in txt or '工程模块' in txt:
            set_textbox_content(shape, [
                'XML审单系统学习与开发',
                '1. 掌握XML审单各类检测逻辑',
                '2. 新增孔位冲突、铰链冲突等检测项',
            ], font_size=13)
        elif 'MES异常学习' in txt or '群里' in txt:
            set_textbox_content(shape, [
                'MES异常处理',
                '1. 每日处理群里MES异常问题',
                '2. 积累异常处理经验',
            ], font_size=13)

# ─────────────────────────────────────────────
# 第10页：工作能力介绍
# ─────────────────────────────────────────────
slide10 = prs.slides[9]
for shape in slide10.shapes:
    if shape.has_text_frame:
        txt = shape.text_frame.text
        if 'MES管控操作能力' in txt:
            replace_text_in_shape(shape, 'MES管控操作能力', 'MES系统开发能力')
        elif '报表开发' in txt and 'ERP' in txt:
            set_textbox_content(shape, [
                '报表开发能力',
                'MES与ERP中间层业务开发',
                'XXL业务开发',
            ], font_size=12)
        elif 'MES系统异常处理' in txt:
            replace_text_in_shape(shape, 'MES系统异常处理', 'MES系统异常处理与维护')

# ─────────────────────────────────────────────
# 第12页：报表开发成果
# ─────────────────────────────────────────────
slide12 = prs.slides[11]
for shape in slide12.shapes:
    if shape.shape_type == 19:  # TABLE
        tbl = shape.table
        try:
            reports = [
                ('全员培训目标报表', '开发完成'),
                ('精益生产专项报表', '新增子报表'),
                ('精益办报表', '开发完成'),
                ('自动计划占比报表', '开发完成'),
                ('周度指标达成报表', '开发完成'),
                ('月现状报表', '开发完成'),
                ('员工动作执行率报表', '开发完成'),
                ('稽核教练执行情况报表', '开发完成'),
                ('一对一培训教练执行报表', '开发完成'),
                ('班组长培训报表', '开发完成'),
                ('多能工达成报表', '开发完成'),
                ('采购课周报报表', '开发完成'),
                ('设备产能报表', '开发完成'),
                ('工时产能达成率报表', '开发完成'),
            ]
            for r_idx, (name, status) in enumerate(reports):
                if r_idx < len(tbl.rows):
                    try:
                        tbl.cell(r_idx, 0).text = name
                        if tbl.columns.__len__() > 1:
                            tbl.cell(r_idx, 1).text = status
                    except Exception:
                        pass
        except Exception:
            pass

# ─────────────────────────────────────────────
# 第14页：自动计划开发成果
# ─────────────────────────────────────────────
slide14 = prs.slides[13]
for shape in slide14.shapes:
    if shape.has_text_frame:
        txt = shape.text_frame.text
        if '板材综合利用率' in txt or '利用率' in txt:
            set_textbox_content(shape, [
                '衣柜3课自动计划系统开发',
                '',
                '• 衣柜3课自动计划逻辑设计与开发',
                '• 七课工艺删除和类别修改',
                '• 设备分配类型批次数据存储',
                '• 八课根据位置派工逻辑开发',
                '• 自动计划断点续传功能实现',
                '• 衣柜二课105零售自动计划上线',
            ], font_size=13)
        elif '通过统一' in txt or '调度' in txt:
            set_textbox_content(shape, [
                '通过多轮测试和逻辑完善，衣柜3课自动计划',
                '已正式上线，提升排产效率。',
            ], font_size=12)

# ─────────────────────────────────────────────
# 第15页：预制表/报表上报
# ─────────────────────────────────────────────
slide15 = prs.slides[14]
for shape in slide15.shapes:
    if shape.has_text_frame:
        txt = shape.text_frame.text
        if 'MES与ERP' in txt or '上报' in txt or '预制' in txt:
            set_textbox_content(shape, [
                'OpenClaw智能体技能开发',
                '',
                '完成多个OpenClaw技能开发：',
                '• 一对一培训数据获取修复',
                '• 呆滞流程技能开发',
                '• 一对一培训技能开发',
                '• 物料查询技能开发',
                '• 驳回流程技能开发',
                '• 加急流程自动处理技能',
                '• 查询交付预警清单开发',
                '• 数据推送skill技能',
            ], font_size=12)

# ─────────────────────────────────────────────
# 第16页：消息推送 → 全员数据钉钉推送
# ─────────────────────────────────────────────
slide16 = prs.slides[15]
for shape in slide16.shapes:
    if shape.has_text_frame:
        txt = shape.text_frame.text
        if '消息推送' in txt or '改善' in txt:
            set_textbox_content(shape, [
                'XML审单检测系统持续优化',
            ], font_size=14, bold=True)
        elif '通过' in txt and '利率' in txt:
            set_textbox_content(shape, [
                '累计完成30+项XML审单检测逻辑开发与优化，',
                '涵盖孔位冲突、铰链冲突、板件多孔、',
                '灯槽走线、异形板件等多个检测维度。',
            ], font_size=12)

# ─────────────────────────────────────────────
# 第26页：个人不足
# ─────────────────────────────────────────────
slide26 = prs.slides[25]
for shape in slide26.shapes:
    if shape.has_text_frame:
        txt = shape.text_frame.text
        if '快速应变' in txt or '业务能力' in txt or 'C#' in txt or '异常应变' in txt:
            replace_text_in_shape(shape, '快速应变能力的考验', 'MES业务深度理解需加强')
            replace_text_in_shape(shape, 'MES业务能力有待增强', '业务知识系统化需加强')
            replace_text_in_shape(shape, 'MES异常处理应变能力需提升', '代码质量和规范性需提升')
            replace_text_in_shape(shape, 'C#专业知识需增强', '技术架构能力需提升')
            replace_text_in_shape(shape, '超强的学习能力', '持续学习能力强')
            replace_text_in_shape(shape, '快速应变能力强', '解决问题能力较强')

# ─────────────────────────────────────────────
# 第28-29页：近期规划/职业锚定位
# ─────────────────────────────────────────────
slide28 = prs.slides[27]
for shape in slide28.shapes:
    if shape.shape_type == 19:  # TABLE
        tbl = shape.table
        plans = [
            ('短期（3个月）', '• 深入学习MES系统业务逻辑\n• 提升C#开发技能\n• 完善现有报表和自动计划功能'),
            ('中期（6个月）', '• 主导新模块开发\n• 提升XML审单检测准确率\n• 扩展OpenClaw智能体能力'),
            ('长期（1年）', '• 成为MES开发核心成员\n• 推进智能化审单系统建设\n• 持续提升技术架构能力'),
        ]
        for r_idx, (period, plan) in enumerate(plans):
            if r_idx < len(tbl.rows):
                try:
                    tbl.cell(r_idx, 0).text = period
                    if tbl.columns.__len__() > 1:
                        tbl.cell(r_idx, 1).text = plan
                except Exception:
                    pass

# ─────────────────────────────────────────────
# 第31页：学习读书动态
# ─────────────────────────────────────────────
slide31 = prs.slides[30]
for shape in slide31.shapes:
    if shape.has_text_frame:
        txt = shape.text_frame.text
        if 'C#' in txt or '学习' in txt and len(txt) > 20:
            set_textbox_content(shape, [
                '个人成长与收获',
                '',
                '1. 深入学习MES系统业务流程，掌握零售和工程模块操作',
                '',
                '2. 系统学习C#开发技能，完成多个功能模块的独立开发',
                '',
                '3. 掌握XML审单检测逻辑，积累30+项检测规则开发经验',
                '',
                '4. 学习并实践OpenClaw智能体技能开发，拓展AI应用能力',
                '',
                '5. 通过帆软报表工具学习，开发完成14+张业务报表',
            ], font_size=13)

# ─────────────────────────────────────────────
# 第33页：结语 - 替换姓名
# ─────────────────────────────────────────────
slide33 = prs.slides[32]
for shape in slide33.shapes:
    if shape.has_text_frame:
        replace_text_in_shape(shape, '李朝阳', '鲍刘柱')

# ─────────────────────────────────────────────
# 全局替换姓名
# ─────────────────────────────────────────────
for slide in prs.slides:
    for shape in slide.shapes:
        if shape.has_text_frame:
            replace_text_in_shape(shape, '李朝阳', '鲍刘柱')

prs.save(DST)
print(f'[OK] 述职报告已生成：{DST}')
