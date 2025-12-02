# 数据预处理系统

基于Vue.js和Element UI的卫星数据预处理管理系统。

## 功能特性

- **数据检索**：支持多条件检索卫星数据，包括空间范围、时间范围、卫星类型等
- **任务管理**：传统任务浏览和分级任务浏览，实时监控任务执行状态
- **模块注册**：注册和管理数据处理模块，支持JAR包部署和配置管理
- **工作流管理**：创建工作流，组合多个模块形成完整的数据处理流程
- **用户管理**：用户权限管理和角色控制

## 技术栈

- 前端：Vue.js 2.6 + Element UI
- 后端：Spring Boot + MyBatis
- 数据库：PostgreSQL
- 缓存：Redis
- 地图：高德地图API

## 开发

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

浏览器访问 http://localhost:80

## 发布

```bash
# 构建生产环境
npm run build:prod
```