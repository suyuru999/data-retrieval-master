# 工作流与模块管理系统 - 实现说明

## 概述

本系统提供了完整的算法模块注册和工作流管理功能，支持通过上传JAR包的方式集成处理模块，并通过可视化方式编排工作流程。

## 功能特性

### 1. 模块管理（ModuleRegistration.vue）

#### 1.1 注册新模块
- **基本信息配置**
  - 模块名称、模块ID、版本号
  - 模块类型：预处理、辐射定标、几何校正、大气校正、图像融合、产品生成、质量检查、数据转换
  - 处理级别：L0→L1A, L1A→L1B, L1B→L2A, L2A→L2B, L2B→L3
  - 执行模式：单线程、多线程、分布式
  
- **JAR包管理**
  - 支持JAR文件上传（最大100MB）
  - 主类名配置（必填）
  - 配置文件路径（可选）
  - 依赖库管理（可选）
  
- **参数配置**
  - 动态添加输入参数（参数名、类型、默认值）
  - 动态添加输出参数（参数名、类型、描述）
  - 支持的参数类型：String, Integer, Float, Boolean, File, Directory
  
- **支持范围**
  - 支持卫星：GF-1 至 GF-7
  - 支持传感器：全色相机、多光谱相机、高光谱相机、红外相机、SAR

#### 1.2 模块列表管理
- 模块列表展示（带分页）
- 筛选功能（按名称、类型、状态）
- 启用/停用开关
- 查看详情、编辑、测试、删除操作
- 实时状态显示

### 2. 工作流管理（WorkflowRegistration.vue）

#### 2.1 可视化工作流编辑器
- **拖拽式界面**
  - 从左侧模块库拖拽模块到画布
  - 自动生成工作流步骤节点
  - 可视化连接线显示步骤依赖关系
  
- **画布操作**
  - 放大/缩小/重置缩放
  - 清空画布
  - 网格背景辅助定位
  
- **步骤节点**
  - 步骤序号标识
  - 模块图标和名称
  - 删除按钮
  - 输入/输出连接器

#### 2.2 步骤配置
- 步骤序号（1-99）
- 步骤名称
- 选择模块
- 执行条件：总是执行、前置成功、前置失败、自定义
- 下一步骤选择
- 错误处理：停止流程、继续执行、重试、跳过
- 超时时间设置（秒）
- 自定义参数配置

#### 2.3 工作流基本信息
- 工作流名称、工作流ID、版本号
- 工作流类型：标准流程、定制流程、批量流程
- 处理级别：L0→L1A, L1A→L1B, L1B→L2A, 完整流程
- 支持卫星（多选）
- 优先级：高、中、低
- 工作流描述

#### 2.4 工作流列表管理
- 工作流列表展示（带分页）
- 筛选功能（按名称、类型、状态）
- 启用/停用开关
- 查看详情、编辑、执行、删除操作
- 步骤数量和优先级显示

## 技术实现

### 前端技术栈
- **Vue.js 2.x** - 核心框架
- **Element UI** - UI组件库
- **FontAwesome** - 图标库
- **Vue Router** - 路由管理

### 核心组件

#### 模块注册组件
```
ModuleRegistration.vue
├─ 顶部导航栏
├─ 选项卡（注册新模块、已注册模块）
├─ 注册表单
│  ├─ 基本信息
│  ├─ JAR包配置
│  ├─ 参数配置
│  └─ 支持范围
├─ 模块列表（表格+筛选+分页）
└─ 模块详情对话框
```

#### 工作流管理组件
```
WorkflowRegistration.vue
├─ 顶部导航栏
├─ 选项卡（创建工作流、工作流列表）
├─ 三栏布局
│  ├─ 左侧：基本信息 + 模块库
│  ├─ 中间：可视化画布
│  └─ 右侧：步骤配置 + 操作按钮
├─ 工作流列表（表格+筛选+分页）
└─ 工作流详情对话框
```

### 数据结构

#### 模块数据结构
```javascript
{
  id: Number,
  moduleId: String,       // 唯一标识
  moduleName: String,     // 模块名称
  version: String,        // 版本号
  moduleType: String,     // 模块类型
  processLevel: String,   // 处理级别
  executionMode: String,  // 执行模式
  mainClass: String,      // 主类名
  jarPath: String,        // JAR包路径
  configPath: String,     // 配置文件路径
  dependencies: String,   // 依赖库
  description: String,    // 描述
  inputParams: Array,     // 输入参数
  outputParams: Array,    // 输出参数
  supportedSatellites: Array,  // 支持卫星
  supportedSensors: Array,     // 支持传感器
  status: String,         // 状态（active/inactive）
  registerDate: String    // 注册时间
}
```

#### 工作流数据结构
```javascript
{
  id: Number,
  workflowId: String,          // 唯一标识
  workflowName: String,        // 工作流名称
  version: String,             // 版本号
  workflowType: String,        // 工作流类型
  processLevel: String,        // 处理级别
  supportedSatellites: Array,  // 支持卫星
  priority: String,            // 优先级
  description: String,         // 描述
  steps: Array,                // 步骤列表
  status: String,              // 状态
  registerDate: String         // 注册时间
}
```

#### 工作流步骤数据结构
```javascript
{
  id: Number,              // 内部ID
  stepId: Number,          // 步骤序号
  stepName: String,        // 步骤名称
  moduleId: Number,        // 模块ID
  moduleName: String,      // 模块名称
  condition: String,       // 执行条件
  errorHandling: String,   // 错误处理
  nextStep: Number,        // 下一步骤序号
  timeout: Number,         // 超时时间（秒）
  parameters: Object,      // 参数Map
  position: Object         // 画布位置 {x, y}
}
```

## API集成

详细的API接口文档请参考：`MODULE_WORKFLOW_API.md`

### 关键接口

1. **模块注册** - `POST /api/modules/register`
2. **JAR包上传** - `POST /api/modules/upload-jar`
3. **模块列表** - `GET /api/modules/list`
4. **模块测试** - `POST /api/modules/test`
5. **工作流注册** - `POST /api/workflows/register`
6. **工作流列表** - `GET /api/workflows/list`
7. **工作流执行** - `POST /api/workflows/execute`
8. **工作流验证** - `POST /api/workflows/validate`

## JAR包接口规范

### 主类接口
每个处理模块的主类必须实现 `IProcessingModule` 接口：

```java
public interface IProcessingModule {
    boolean initialize(String configPath);
    ProcessingResult execute(Map<String, Object> inputParams);
    ModuleMetadata getMetadata();
    void cleanup();
}
```

### 调用流程

```
1. 模块注册
   用户上传JAR → 填写信息 → 系统验证 → 加载JAR → 获取元数据 → 注册成功

2. 模块测试
   加载JAR → 实例化 → initialize() → execute() → cleanup() → 返回结果

3. 工作流执行
   创建任务 → 按步骤执行 → 加载模块 → prepare() → execute() → 处理结果 → 更新状态
```

## 数据库设计

### modules 表
```sql
CREATE TABLE modules (
  id INT PRIMARY KEY AUTO_INCREMENT,
  module_id VARCHAR(100) UNIQUE NOT NULL,
  module_name VARCHAR(200) NOT NULL,
  version VARCHAR(50) NOT NULL,
  module_type VARCHAR(50) NOT NULL,
  main_class VARCHAR(255) NOT NULL,
  jar_path VARCHAR(500) NOT NULL,
  status VARCHAR(20) DEFAULT 'active',
  -- 其他字段...
);
```

### workflows 表
```sql
CREATE TABLE workflows (
  id INT PRIMARY KEY AUTO_INCREMENT,
  workflow_id VARCHAR(100) UNIQUE NOT NULL,
  workflow_name VARCHAR(200) NOT NULL,
  version VARCHAR(50) NOT NULL,
  workflow_type VARCHAR(50) NOT NULL,
  process_type VARCHAR(50),  -- 对应jobinfo的processtype
  steps JSON NOT NULL,
  status VARCHAR(20) DEFAULT 'active',
  -- 其他字段...
);
```

## 使用指南

### 注册模块

1. 进入"模块管理"页面
2. 点击"注册新模块"选项卡
3. 填写基本信息
4. 上传JAR包文件
5. 配置输入输出参数
6. 选择支持的卫星和传感器
7. 点击"注册模块"按钮
8. （可选）点击"测试模块"验证功能

### 创建工作流

1. 进入"工作流管理"页面
2. 点击"创建工作流"选项卡
3. 在左侧填写工作流基本信息
4. 从模块库拖拽模块到中间画布
5. 点击步骤节点，在右侧配置步骤详情
6. 设置步骤之间的依赖关系（下一步骤）
7. 配置每个步骤的参数
8. 点击"验证工作流"检查配置
9. 点击"保存工作流"完成创建

### 执行工作流

1. 在"工作流列表"中找到目标工作流
2. 点击"执行"按钮
3. 系统创建任务并按步骤执行
4. 在"任务管理"页面查看执行状态

## 界面特点

### 统一的UI设计
- 蓝白灰配色方案
- 一致的顶部导航栏
- 卡片式布局
- 响应式设计

### 交互体验
- 拖拽式操作
- 实时验证
- 即时反馈
- 友好的错误提示

### 可视化功能
- 工作流图形化编辑
- 步骤连接线显示
- 节点状态标识
- 画布缩放和操作

## 注意事项

### 安全性
1. JAR包需要进行安全扫描
2. 限制模块可访问的系统资源
3. 记录所有模块操作日志
4. 实现权限控制

### 性能优化
1. 模块实例池复用
2. 大文件流式处理
3. 异步任务执行
4. 结果缓存机制

### 错误处理
1. 完善的异常捕获
2. 详细的错误日志
3. 重试机制
4. 回滚策略

## 未来扩展

### 短期计划
- [ ] 模块版本管理
- [ ] 工作流模板库
- [ ] 批量导入导出
- [ ] 执行历史记录

### 长期计划
- [ ] 分布式执行引擎
- [ ] 实时监控看板
- [ ] 智能推荐算法
- [ ] 可视化调试工具

## 开发团队

本系统由数据预处理平台团队开发维护。

## 技术支持

如有问题，请联系：
- 邮箱：support@satellite-dps.com
- 文档：http://docs.satellite-dps.com


