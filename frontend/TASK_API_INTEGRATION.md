# 任务管理界面 API 集成说明

## 概述

任务管理界面包含两种浏览方式：
1. **传统任务浏览**：从jobinfo数据库查询记录，逐条显示
2. **分级任务浏览**：按照处理级别进行分类树状显示

## 数据库表结构

### 1. jobinfo 表（核心表）

| 字段名 | 类型 | 说明 |
|-------|------|------|
| jobid | varchar | 任务ID（注意：实际应该是jobid，但编程时与taskid弄反了） |
| taskid | varchar | 任务组ID（同一轨任务的多条记录有相同的taskid） |
| processtype | varchar | 处理级别/工作流ID |
| status | varchar | 处理状态：FI(完成)、R+数字(运行中)、FA(失败)、W(等待) |
| submitdate | datetime | 提交时间 |
| paraformat | text | 参数格式（可以解析出子环节信息） |

**状态说明：**
- `FI`: 任务已完成
- `R65`: 正在运行模块ID为65的子环节
- `FA`: 任务失败
- `W`: 等待执行

### 2. taskdescription 表（工作流描述表）

| 字段名 | 类型 | 说明 |
|-------|------|------|
| id | int | 主键 |
| processtype | varchar | 处理级别/工作流ID |
| name | varchar | 工作流中文名称 |
| description | text | 工作流描述 |
| steps | text | 工作流包含的处理步骤（JSON格式） |

### 3. modules 表（模块表）

| 字段名 | 类型 | 说明 |
|-------|------|------|
| id | int | 模块ID |
| name | varchar | 模块名称 |
| type | varchar | 模块类型 |
| description | text | 模块描述 |

## WebService 接口设计

### 1. 传统任务浏览接口

**接口路径:** `/api/tasks/traditional`  
**请求方法:** GET  
**请求参数:**

```javascript
{
  "jobId": "",          // JobID 过滤（可选）
  "status": "",         // 状态过滤：FI/R/FA/W（可选）
  "processType": "",    // 处理级别过滤（可选）
  "startDate": "",      // 开始日期（可选）
  "endDate": "",        // 结束日期（可选）
  "page": 1,           // 页码
  "pageSize": 20       // 每页条数
}
```

**响应数据:**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 150,
    "list": [
      {
        "jobId": "JOB202507260367800",
        "taskId": "gf06-JOB202507260367800",
        "processType": "62",
        "processTypeName": "GF06原始数据处理",
        "status": "FI",
        "currentModule": null,
        "moduleId": null,
        "submitDate": "2025-07-26 10:00:00",
        "endDate": "2025-07-26 10:05:00",
        "subSteps": [
          {
            "id": 1,
            "name": "数据解压",
            "status": "FI",
            "startTime": "2025-07-26 10:00:00",
            "endTime": "2025-07-26 10:01:00",
            "duration": "1分钟"
          },
          {
            "id": 2,
            "name": "格式转换",
            "status": "FI",
            "startTime": "2025-07-26 10:01:00",
            "endTime": "2025-07-26 10:03:00",
            "duration": "2分钟"
          }
        ]
      }
    ]
  }
}
```

**处理逻辑:**

1. 从 jobinfo 表查询记录
2. 根据 processType 从配置文件或 taskdescription 表获取中文名称
3. 如果 status 为 R+数字，从 modules 表查询当前运行的模块名称
4. 从 paraformat 字段或 taskdescription 表解析子环节信息
5. 不考虑记录间的依赖关系，只返回符合条件的记录

### 2. 分级任务浏览接口

**接口路径:** `/api/tasks/hierarchical`  
**请求方法:** GET  
**请求参数:**

```javascript
{
  "taskId": "",         // 任务组ID过滤（可选）
  "processType": "",    // 处理级别过滤（可选）
  "status": ""          // 整体状态过滤：FI/RUNNING/FAILED（可选）
}
```

**响应数据:**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "taskId": "gf06-JOB202507260367800",
      "description": "GF06一轨数据完整处理过程",
      "overallStatus": "RUNNING",
      "startTime": "2025-07-26 10:00:00",
      "endTime": null,
      "subTasks": [
        {
          "jobId": "JOB202507260367800",
          "processType": "62",
          "processTypeName": "GF06原始数据处理",
          "status": "FI",
          "currentModule": null,
          "moduleId": null,
          "submitDate": "2025-07-26 10:00:00",
          "endDate": "2025-07-26 10:05:00",
          "subSteps": [
            {
              "id": 1,
              "name": "数据解压",
              "status": "FI"
            }
          ]
        },
        {
          "jobId": "JOB202507260367801",
          "processType": "51",
          "processTypeName": "GF06几何校正",
          "status": "R65",
          "currentModule": "GF5A辐射处理",
          "moduleId": "65",
          "submitDate": "2025-07-26 10:05:00",
          "endDate": null,
          "subSteps": [
            {
              "id": 1,
              "name": "数据读取",
              "status": "FI"
            },
            {
              "id": 2,
              "name": "几何校正",
              "status": "R"
            },
            {
              "id": 3,
              "name": "重采样",
              "status": "W"
            }
          ]
        }
      ]
    }
  ]
}
```

**处理逻辑:**

1. 从 jobinfo 表按 taskid 分组查询记录
2. 同一个 taskid 的所有记录归为一组
3. 按 submitdate 排序，展示逐级处理过程
4. 计算整体状态：
   - 全部 FI → overallStatus = "FI"
   - 有 R 开头的状态 → overallStatus = "RUNNING"
   - 有 FA 状态 → overallStatus = "FAILED"
5. 获取每条记录的详细信息（同传统任务浏览）

### 3. 任务详情接口

**接口路径:** `/api/tasks/detail/:jobId`  
**请求方法:** GET  
**响应数据:**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "jobId": "JOB202507260367800",
    "taskId": "gf06-JOB202507260367800",
    "processType": "62",
    "processTypeName": "GF06原始数据处理",
    "status": "FI",
    "currentModule": null,
    "moduleId": null,
    "submitDate": "2025-07-26 10:00:00",
    "startDate": "2025-07-26 10:00:00",
    "endDate": "2025-07-26 10:05:00",
    "duration": "5分钟",
    "paraformat": "...",
    "subSteps": [
      {
        "id": 1,
        "name": "数据解压",
        "moduleName": "Unzip Module",
        "status": "FI",
        "startTime": "2025-07-26 10:00:00",
        "endTime": "2025-07-26 10:01:00",
        "duration": "1分钟",
        "log": "执行成功"
      }
    ]
  }
}
```

### 4. 任务日志接口

**接口路径:** `/api/tasks/log/:jobId`  
**请求方法:** GET  
**响应数据:**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "jobId": "JOB202507260367800",
    "log": "[2025-07-26 10:00:00] 任务开始执行\n[2025-07-26 10:00:01] 加载模块...\n[2025-07-26 10:00:02] 数据处理中...\n..."
  }
}
```

## ProcessType 配置

配置文件位置：`frontend/src/config/processTypeConfig.js`

**配置格式:**

```javascript
{
  '61': 'GF06原始数据处理',
  '81': 'GF06原始数据处理',  // 新版本，但功能相同
  '62': 'GF06辐射定标',
  '51': 'GF06几何校正',
  // ...更多配置
}
```

**使用方式:**

```javascript
import { getProcessTypeName } from '@/config/processTypeConfig'

const name = getProcessTypeName('62') // 返回: 'GF06辐射定标'
```

## 前端集成步骤

### 1. 在 TaskManagement.vue 中集成API

找到 `loadTraditionalTasks()` 方法，修改为：

```javascript
loadTraditionalTasks() {
  this.loading = true
  this.$http.get('/api/tasks/traditional', {
    params: {
      jobId: this.traditionalFilter.jobId,
      status: this.traditionalFilter.status,
      processType: this.traditionalFilter.processType,
      startDate: this.traditionalFilter.dateRange ? this.traditionalFilter.dateRange[0] : null,
      endDate: this.traditionalFilter.dateRange ? this.traditionalFilter.dateRange[1] : null,
      page: this.currentPage,
      pageSize: this.pageSize
    }
  }).then(response => {
    this.traditionalTasks = response.data.data.list
    this.totalTasks = response.data.data.total
    this.loading = false
    this.$message.success('任务加载成功')
  }).catch(error => {
    this.loading = false
    this.$message.error('任务加载失败：' + error.message)
  })
}
```

### 2. 集成分级任务接口

```javascript
loadHierarchicalTasks() {
  this.loading = true
  this.$http.get('/api/tasks/hierarchical', {
    params: this.hierarchicalFilter
  }).then(response => {
    this.hierarchicalTasks = response.data.data
    this.loading = false
    this.$message.success('任务加载成功')
  }).catch(error => {
    this.loading = false
    this.$message.error('任务加载失败：' + error.message)
  })
}
```

## 数据示例

参考文件：
- `jobid-gf06-JOB202507260367800.csv` - 一轨数据完整处理过程示例
- `Taskdescription-data.csv` - 工作流记录示例

**处理流程示例:**

```
任务组: gf06-JOB202507260367800
├─ JOB202507260367800 (ProcessType: 62) - GF06原始数据处理 [完成]
├─ JOB202507260367801 (ProcessType: 51) - GF06几何校正 [运行中]
└─ JOB202507260367802 (ProcessType: 101) - GF06产品生成 [等待中]
```

按 submitdate 排序，可以看出这轨数据从 ProcessType 62 → 51 → 101 的逐级处理过程。

## 注意事项

1. **JobID 和 TaskID 的区别**
   - 虽然编程时弄反了，但要将错就错
   - `jobId` 是单个任务的唯一标识
   - `taskId` 是一组相关任务的标识（同一轨数据）

2. **ProcessType 的动态性**
   - 同一个中文描述可能对应多个 processType
   - 后端查询时需要支持多个 processType 映射到同一功能
   - 前端配置文件需要定期更新

3. **子环节的解析**
   - 优先从 paraformat 字段解析
   - 如果 paraformat 为空，从 taskdescription 表查询
   - 子环节状态根据主任务状态和当前运行模块推断

4. **状态的实时性**
   - 运行中的任务需要定期刷新状态
   - 可以考虑使用 WebSocket 推送实时状态更新

5. **性能优化**
   - 分级任务浏览可能涉及大量关联查询
   - 建议后端实现缓存机制
   - 前端实现虚拟滚动以处理大量数据

## 测试建议

1. 测试传统任务浏览的各种筛选条件
2. 测试分级任务的展开/收起功能
3. 测试任务详情和日志的加载
4. 测试不同状态的任务显示效果
5. 测试大量任务的分页性能
6. 测试 processType 配置的正确映射


