# 模块与工作流管理 API 集成说明

## 概述

模块与工作流管理系统用于注册处理算法模块和组合工作流程。系统通过调用JAR包中的接口实现模块功能。

## 模块管理 API

### 1. 注册模块

**接口路径:** `/api/modules/register`  
**请求方法:** POST  
**Content-Type:** application/json

**请求参数:**
```json
{
  "moduleId": "GF06_RADIO_CAL",
  "moduleName": "GF06辐射定标",
  "version": "1.0.0",
  "moduleType": "radiometric_calibration",
  "processLevel": "L0-L1A",
  "executionMode": "single",
  "description": "GF06卫星辐射定标模块",
  "mainClass": "com.satellite.gf06.RadiometricCalibration",
  "jarPath": "/modules/gf06_radiometric.jar",
  "configPath": "/config/gf06_radio.xml",
  "dependencies": "gdal-3.0.jar,opencv-4.5.jar",
  "inputParams": [
    {
      "name": "inputPath",
      "type": "file",
      "defaultValue": "",
      "required": true
    }
  ],
  "outputParams": [
    {
      "name": "outputFile",
      "type": "file",
      "description": "定标后的文件"
    }
  ],
  "supportedSatellites": ["GF06"],
  "supportedSensors": ["PAN", "MS"]
}
```

**响应数据:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "moduleId": "GF06_RADIO_CAL",
    "status": "active",
    "registerDate": "2025-07-26 10:00:00"
  }
}
```

### 2. JAR包上传

**接口路径:** `/api/modules/upload-jar`  
**请求方法:** POST  
**Content-Type:** multipart/form-data

**请求参数:**
- `file`: JAR文件（必填）
- `moduleId`: 模块ID（可选）

**响应数据:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "path": "/upload/modules/gf06_radiometric_20250726100000.jar",
    "size": 15728640,
    "uploadTime": "2025-07-26 10:00:00"
  }
}
```

### 3. 模块列表查询

**接口路径:** `/api/modules/list`  
**请求方法:** GET

**请求参数:**
```
name: 模块名称（可选）
type: 模块类型（可选）
status: 状态（可选）
page: 页码
pageSize: 每页条数
```

**响应数据:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 50,
    "list": [
      {
        "id": 1,
        "moduleId": "GF06_RADIO_CAL",
        "moduleName": "GF06辐射定标",
        "version": "1.0.0",
        "moduleType": "radiometric_calibration",
        "status": "active",
        "registerDate": "2025-07-26 10:00:00"
      }
    ]
  }
}
```

### 4. 模块测试

**接口路径:** `/api/modules/test`  
**请求方法:** POST

**请求参数:**
```json
{
  "moduleId": "GF06_RADIO_CAL",
  "testParams": {
    "inputPath": "/test/data/input.tif",
    "outputPath": "/test/data/output.tif"
  }
}
```

**响应数据:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "status": "success",
    "executionTime": 1234,
    "log": "模块测试日志..."
  }
}
```

### 5. 模块启用/停用

**接口路径:** `/api/modules/status`  
**请求方法:** POST

**请求参数:**
```json
{
  "id": 1,
  "status": "active" // active 或 inactive
}
```

### 6. 删除模块

**接口路径:** `/api/modules/{id}`  
**请求方法:** DELETE

## 工作流管理 API

### 1. 注册工作流

**接口路径:** `/api/workflows/register`  
**请求方法:** POST

**请求参数:**
```json
{
  "workflowId": "GF06_STANDARD_PROCESS",
  "workflowName": "GF06标准处理流程",
  "version": "1.0.0",
  "workflowType": "standard",
  "processLevel": "L0-L2A",
  "description": "GF06卫星标准数据处理流程",
  "supportedSatellites": ["GF06"],
  "priority": "high",
  "steps": [
    {
      "stepId": 1,
      "stepName": "原始数据处理",
      "moduleId": "GF06_PREPROCESSING",
      "parameters": {
        "param1": "value1"
      },
      "condition": "always",
      "nextStep": 2,
      "errorHandling": "stop"
    },
    {
      "stepId": 2,
      "stepName": "辐射定标",
      "moduleId": "GF06_RADIO_CAL",
      "parameters": {},
      "condition": "success",
      "nextStep": 3,
      "errorHandling": "retry"
    }
  ]
}
```

**响应数据:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "workflowId": "GF06_STANDARD_PROCESS",
    "processType": "120",
    "registerDate": "2025-07-26 10:00:00"
  }
}
```

### 2. 工作流列表查询

**接口路径:** `/api/workflows/list`  
**请求方法:** GET

### 3. 执行工作流

**接口路径:** `/api/workflows/execute`  
**请求方法:** POST

**请求参数:**
```json
{
  "workflowId": "GF06_STANDARD_PROCESS",
  "inputData": {
    "dataPath": "/data/raw/GF06_20250726.raw",
    "satellite": "GF06",
    "sensor": "PAN"
  },
  "parameters": {
    "outputPath": "/data/processed/"
  }
}
```

**响应数据:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "jobId": "JOB202507260367800",
    "taskId": "gf06-JOB202507260367800",
    "status": "running",
    "startTime": "2025-07-26 10:00:00"
  }
}
```

### 4. 工作流验证

**接口路径:** `/api/workflows/validate`  
**请求方法:** POST

**请求参数:** 与注册工作流相同的结构

**响应数据:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "valid": true,
    "errors": [],
    "warnings": ["步骤3可能耗时较长"]
  }
}
```

## JAR包接口规范

### 模块主类接口

每个处理模块的主类必须实现以下接口：

```java
package com.satellite.processing;

public interface IProcessingModule {
    /**
     * 初始化模块
     * @param configPath 配置文件路径
     * @return 是否成功
     */
    boolean initialize(String configPath);
    
    /**
     * 执行处理
     * @param inputParams 输入参数Map
     * @return 处理结果
     */
    ProcessingResult execute(Map<String, Object> inputParams);
    
    /**
     * 获取模块信息
     * @return 模块元数据
     */
    ModuleMetadata getMetadata();
    
    /**
     * 清理资源
     */
    void cleanup();
}
```

### ProcessingResult 结构

```java
public class ProcessingResult {
    private boolean success;
    private String message;
    private Map<String, Object> outputParams;
    private List<String> logs;
    private long executionTime;
    
    // getters and setters
}
```

### ModuleMetadata 结构

```java
public class ModuleMetadata {
    private String moduleId;
    private String moduleName;
    private String version;
    private List<Parameter> inputParams;
    private List<Parameter> outputParams;
    
    // getters and setters
}
```

## 调用流程

### 1. 模块注册流程

```
1. 用户上传JAR包 → 系统存储JAR包
2. 用户填写模块信息 → 系统验证
3. 系统尝试加载JAR包 → 验证主类是否存在
4. 系统调用getMetadata() → 获取模块元数据
5. 保存模块信息到数据库 → 注册完成
```

### 2. 模块测试流程

```
1. 系统加载模块JAR包
2. 实例化主类 → 调用initialize()
3. 准备测试数据 → 调用execute()
4. 获取执行结果 → 调用cleanup()
5. 返回测试报告
```

### 3. 工作流执行流程

```
1. 接收工作流执行请求
2. 创建任务记录（jobinfo表）
3. 按顺序执行各步骤：
   a. 加载步骤对应的模块
   b. 准备输入参数
   c. 调用模块execute()
   d. 处理输出结果
   e. 更新任务状态
4. 全部步骤完成 → 标记任务为FI
5. 步骤失败 → 根据错误处理策略
```

## 数据库表结构

### modules 表

```sql
CREATE TABLE modules (
  id INT PRIMARY KEY AUTO_INCREMENT,
  module_id VARCHAR(100) UNIQUE NOT NULL,
  module_name VARCHAR(200) NOT NULL,
  version VARCHAR(50) NOT NULL,
  module_type VARCHAR(50) NOT NULL,
  process_level VARCHAR(50),
  execution_mode VARCHAR(20),
  main_class VARCHAR(255) NOT NULL,
  jar_path VARCHAR(500) NOT NULL,
  config_path VARCHAR(500),
  dependencies TEXT,
  description TEXT,
  input_params JSON,
  output_params JSON,
  supported_satellites JSON,
  supported_sensors JSON,
  status VARCHAR(20) DEFAULT 'active',
  register_date DATETIME,
  update_date DATETIME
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
  process_level VARCHAR(50),
  process_type VARCHAR(50) COMMENT '对应jobinfo的processtype',
  description TEXT,
  steps JSON NOT NULL,
  supported_satellites JSON,
  priority VARCHAR(20),
  status VARCHAR(20) DEFAULT 'active',
  register_date DATETIME,
  update_date DATETIME
);
```

## 注意事项

1. **JAR包加载**
   - 使用独立的ClassLoader加载每个模块
   - 避免类冲突
   - 支持热更新

2. **参数传递**
   - 统一使用Map<String, Object>
   - 文件路径使用绝对路径
   - 支持参数类型转换

3. **错误处理**
   - 模块异常需要捕获并返回
   - 提供详细的错误日志
   - 支持重试机制

4. **性能考虑**
   - 模块实例可以复用
   - 大文件处理使用流式处理
   - 支持并行执行

5. **安全性**
   - JAR包需要签名验证
   - 限制模块可访问的资源
   - 记录所有操作日志

## 测试建议

1. 单元测试每个模块
2. 集成测试工作流
3. 性能测试大数据处理
4. 异常情况测试
5. 并发执行测试


