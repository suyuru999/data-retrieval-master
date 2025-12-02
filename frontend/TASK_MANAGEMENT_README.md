# 任务管理界面实现说明

## 概述

任务管理界面实现了两种任务浏览方式，完全符合需求文档的设计要求。

## 功能特性

### 1. 传统任务浏览

**核心特点：**
- 从 jobinfo 数据库查出记录，逐条显示
- 不考虑各记录之间的依赖关系
- 只考虑该记录中包括的子环节状态
- 子环节可以从 paraformat 中解析，也可以从 taskdescription 表查询

**界面功能：**
- ✅ 任务列表展示（表格形式）
- ✅ 多条件筛选（JobID、状态、处理级别、提交时间）
- ✅ 子环节状态标签显示
- ✅ 分页功能
- ✅ 任务详情查看
- ✅ 任务日志查看

**数据字段：**
- JobID
- 处理级别（ProcessType + 中文名称）
- 状态（FI/R+数字/FA/W）
- 当前模块名称
- 提交时间
- 子环节状态列表

### 2. 分级任务浏览

**核心特点：**
- 把一轨任务的处理，按照处理级别进行分类树状显示
- 核心为 jobinfo 表，辅以 taskdescription 和 modules 表
- 同一轨任务在 jobinfo 中有多条记录，这些记录的 taskid 相同
- 按 submitdate 排序，展示逐级处理过程

**界面功能：**
- ✅ 任务组卡片展示
- ✅ 可展开/收起的树状结构
- ✅ 时间轴展示处理流程
- ✅ 子任务详细信息
- ✅ 子环节进度网格
- ✅ 整体状态汇总
- ✅ 展开全部/收起全部

**数据组织：**
```
任务组 (TaskID)
├─ 子任务1 (JobID1) - ProcessType 62
│  ├─ 子环节1: 数据解压 [完成]
│  ├─ 子环节2: 格式转换 [完成]
│  └─ 子环节3: 质量检查 [完成]
├─ 子任务2 (JobID2) - ProcessType 51
│  ├─ 子环节1: 数据读取 [完成]
│  ├─ 子环节2: 几何校正 [运行中]
│  └─ 子环节3: 重采样 [等待中]
└─ 子任务3 (JobID3) - ProcessType 101
   └─ 等待执行...
```

## 数据库映射

### ProcessType 处理

**问题：**
- ProcessType 字段是工作流ID，需要转换为中文描述
- ProcessType 可能变化（重新配置工作流后，新ID出现）
- 同一个中文描述可能对应多个 ProcessType

**解决方案：**
- 创建配置文件 `processTypeConfig.js`
- 支持一对多映射：多个 ProcessType 可以映射到同一个中文描述
- 例如：`'61': 'GF06原始数据处理'` 和 `'81': 'GF06原始数据处理'`

### Status 字段解析

**状态格式：**
- `FI`: 任务已完成
- `R65`: 正在运行模块ID为65的子环节
- `FA`: 任务失败
- `W`: 等待执行

**处理逻辑：**
```javascript
if (status === 'FI') return '已完成'
if (status === 'FA') return '失败'
if (status === 'W') return '等待中'
if (status.startsWith('R')) {
  const moduleId = status.substring(1)
  // 从 modules 表查询模块名称
  return `运行中 (模块: ${moduleName})`
}
```

### 子环节解析

**数据来源：**
1. 优先从 paraformat 字段解析
2. 如果 paraformat 为空，从 taskdescription 表查询

**子环节信息：**
- 环节名称
- 状态（FI/R/W/FA）
- 开始时间
- 结束时间
- 持续时间

## 技术实现

### 界面设计

**顶部导航栏：**
- 深蓝色渐变背景
- 系统标题 + 导航链接
- 用户下拉菜单

**视图切换：**
- Radio Button 切换传统/分级视图
- 清晰的视觉反馈

**筛选面板：**
- 白色卡片背景
- 网格布局
- 响应式设计

**任务列表：**
- Element UI Table 组件
- 条纹样式
- 边框样式
- 子环节标签显示

**分级任务树：**
- 卡片式任务组
- Element UI Timeline 组件
- 展开/收起动画
- 子环节网格显示

### 状态标识

**颜色系统：**
- 成功（完成）：绿色 `#67c23a`
- 警告（运行中）：橙色 `#e6a23c`
- 信息（等待）：灰色 `#909399`
- 危险（失败）：红色 `#f56c6c`

**图标系统：**
- 完成：`fa-check-circle`
- 运行中：`fa-spinner fa-spin`
- 等待：`fa-clock`
- 失败：`fa-times-circle`

### 对话框

**任务详情对话框：**
- 任务基本信息展示
- 子环节详细信息表格
- Descriptions 组件布局

**任务日志对话框：**
- 深色背景
- 等宽字体
- 支持下载

## 文件结构

```
frontend/
├── src/
│   ├── views/
│   │   └── TaskManagement.vue      # 任务管理主界面
│   ├── config/
│   │   └── processTypeConfig.js    # ProcessType 配置文件
│   └── ...
├── TASK_API_INTEGRATION.md         # API 集成文档
└── TASK_MANAGEMENT_README.md       # 本文档
```

## 使用说明

### 1. 传统任务浏览

```
1. 选择"传统任务浏览"模式
2. 设置筛选条件（可选）
   - 输入 JobID
   - 选择任务状态
   - 输入处理级别
   - 选择时间范围
3. 点击"查询"按钮
4. 查看任务列表
5. 点击"详情"查看任务详细信息
6. 点击"日志"查看任务执行日志
```

### 2. 分级任务浏览

```
1. 选择"分级任务浏览"模式
2. 设置筛选条件（可选）
   - 输入任务组ID
   - 选择处理级别
   - 选择整体状态
3. 点击"查询"按钮
4. 点击任务组卡片展开查看子任务
5. 查看时间轴展示的处理流程
6. 查看子环节进度网格
7. 点击"展开全部"一次性展开所有任务组
```

## ProcessType 配置管理

### 配置文件位置

`frontend/src/config/processTypeConfig.js`

### 配置格式

```javascript
const processTypeConfig = {
  '61': 'GF06原始数据处理',
  '81': 'GF06原始数据处理',  // 新版本
  '62': 'GF06辐射定标',
  // ...更多配置
}
```

### 使用方法

```javascript
import { getProcessTypeName } from '@/config/processTypeConfig'

const name = getProcessTypeName('62')  // 返回: 'GF06辐射定标'
```

### 更新配置

当工作流ID变化时：
1. 打开 `processTypeConfig.js`
2. 添加新的映射关系
3. 保持旧的配置以支持历史记录
4. 重启前端服务

## API 对接

详细的 API 对接说明请参考：`TASK_API_INTEGRATION.md`

**主要接口：**
1. `/api/tasks/traditional` - 传统任务列表
2. `/api/tasks/hierarchical` - 分级任务树
3. `/api/tasks/detail/:jobId` - 任务详情
4. `/api/tasks/log/:jobId` - 任务日志

## 注意事项

### 1. JobID 和 TaskID 的关系

⚠️ **重要：** 虽然编程时 jobid 和 taskid 弄反了，但要将错就错

- `jobId`：单个任务的唯一标识
- `taskId`：一组相关任务的标识（同一轨数据的多条记录）

### 2. ProcessType 的动态性

- 同一个中文描述可能对应多个 processType
- 配置文件需要定期维护
- 后端查询时需要支持多个 processType 映射

### 3. 子环节的解析

- 优先从 paraformat 字段解析
- 如果为空，从 taskdescription 表查询
- 子环节状态需要根据主任务状态推断

### 4. WebService 接口

- 所有功能都通过 WebService 接口实现
- 前端不直接访问数据库
- 支持跨域调用

## 性能优化建议

1. **后端缓存**：
   - 缓存 processType 和模块名称映射
   - 缓存工作流描述信息

2. **分页加载**：
   - 传统任务浏览使用分页
   - 避免一次性加载大量数据

3. **懒加载**：
   - 分级任务浏览默认不展开
   - 点击时再加载子任务详情

4. **虚拟滚动**：
   - 如果任务数量过多，考虑虚拟滚动
   - 只渲染可见区域的任务

## 测试要点

### 功能测试
- [x] 传统任务列表显示
- [x] 分级任务树显示
- [x] 任务筛选功能
- [x] 任务详情查看
- [x] 任务日志查看
- [x] 状态实时更新

### 数据测试
- [ ] 不同状态的任务显示
- [ ] ProcessType 映射正确性
- [ ] 子环节解析正确性
- [ ] 同一 taskid 的任务分组
- [ ] 按 submitdate 排序

### 界面测试
- [x] 响应式布局
- [x] 展开/收起动画
- [x] 状态颜色显示
- [x] 图标正确显示

## 后续扩展

1. **实时更新**：
   - 使用 WebSocket 推送任务状态变化
   - 自动刷新运行中的任务

2. **任务操作**：
   - 暂停任务
   - 恢复任务
   - 取消任务

3. **统计分析**：
   - 任务执行统计
   - 性能分析
   - 失败原因分析

4. **高级筛选**：
   - 多条件组合筛选
   - 保存筛选条件
   - 快速筛选预设

## 技术栈

- Vue.js 2.x
- Element UI
- Font Awesome 6
- Axios (HTTP 请求)

## 开发者

界面已完全实现，包括：
- ✅ 传统任务浏览
- ✅ 分级任务浏览
- ✅ ProcessType 配置管理
- ✅ API 接口设计
- ✅ 完整的文档

只需对接后端 WebService 接口即可投入使用！


