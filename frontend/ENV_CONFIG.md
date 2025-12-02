# 环境配置说明

## 📋 配置概览

本项目使用环境变量统一管理配置，所有端口和地址配置都在环境变量文件中。

### 端口配置说明

| 服务 | 端口 | 配置文件 | 说明 |
|------|------|----------|------|
| 后端服务 | 8080 | `backend/ruoyi-admin/src/main/resources/application.yml` | Spring Boot 服务端口 |
| 前端开发服务器 | 8081 | `fronted/.env.development` | Vue 开发服务器端口 |
| 预览服务器 | 9526 | `fronted/build/index.js` | 打包后预览端口（固定） |

### 后端接口地址

- **开发环境**: `http://localhost:8080`
- **生产环境**: 根据实际部署情况修改 `.env.production`

## 🔧 环境变量文件

### `.env.development` (开发环境)

```env
# 应用标题
VUE_APP_TITLE=数据预处理系统

# API 基础路径
VUE_APP_BASE_API=/dev-api

# 后端服务地址（必须与后端 application.yml 中的 server.port 一致）
VUE_APP_BACKEND_URL=http://localhost:8080

# 前端开发服务器端口
VUE_APP_DEV_PORT=8081
```

### `.env.production` (生产环境)

```env
# 应用标题
VUE_APP_TITLE=数据预处理系统

# API 基础路径
VUE_APP_BASE_API=/prod-api

# 后端服务地址（生产环境请根据实际情况修改）
VUE_APP_BACKEND_URL=http://localhost:8080
```

## 📝 配置文件位置

### 前端配置

1. **环境变量**: `fronted/.env.development` 和 `fronted/.env.production`
2. **Vue 配置**: `fronted/vue.config.js`（从环境变量读取）
3. **请求配置**: `fronted/src/utils/request.js`（使用 `/dev-api` 作为 baseURL）

### 后端配置

1. **应用配置**: `backend/ruoyi-admin/src/main/resources/application.yml`
   - 服务器端口: `server.port: 8080`

## 🚀 启动说明

### 开发环境

1. **启动后端**:
   ```bash
   cd backend
   .\bin\start-backend.bat
   ```
   后端将在 `http://localhost:8080` 启动

2. **启动前端**:
   ```bash
   cd fronted
   npm run dev
   ```
   前端将在 `http://localhost:8081` 启动

### 修改配置

如果需要修改端口或地址：

1. **修改后端端口**: 编辑 `backend/ruoyi-admin/src/main/resources/application.yml`
   ```yaml
   server:
     port: 8080  # 修改为你需要的端口
   ```

2. **修改前端开发端口**: 编辑 `fronted/.env.development`
   ```env
   VUE_APP_DEV_PORT=8081  # 修改为你需要的端口
   ```

3. **修改后端地址**: 编辑 `fronted/.env.development`
   ```env
   VUE_APP_BACKEND_URL=http://localhost:8080  # 修改为实际后端地址
   ```

4. **重启服务**: 修改配置后需要重启对应的服务才能生效

## ⚠️ 注意事项

1. **端口冲突**: 确保所有端口未被占用
2. **配置一致性**: 前端 `.env.development` 中的 `VUE_APP_BACKEND_URL` 必须与后端 `application.yml` 中的 `server.port` 一致
3. **环境变量优先级**: 
   - 命令行参数 > 环境变量文件 > 代码默认值
4. **代理配置**: 前端通过 `/dev-api` 代理到后端，无需手动拼接完整 URL

## 🔍 验证配置

启动服务后，检查：

1. 后端服务: 访问 `http://localhost:8080` 应该能看到后端响应
2. 前端服务: 访问 `http://localhost:8081` 应该能看到前端页面
3. API 请求: 打开浏览器开发者工具，Network 标签中应该能看到请求被正确代理
