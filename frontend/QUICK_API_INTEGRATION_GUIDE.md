# 数据检索界面 - 快速API集成指南

## 📋 检查结果总结

### ✅ 已完成部分
- 界面布局完整
- 查询条件表单完整
- 统计结果展示
- 地图基础集成
- 图片加载逻辑

### ❌ 缺失部分
1. **后端API调用被注释**（最重要）
2. **地图数据显示功能未实现**
3. **地图绘制工具未完成**
4. **详情查看功能未触发**
5. **SHP文件上传未实现**

## 🚀 快速修复步骤（5步完成）

### 步骤1：添加缺失的data属性

在 `DataSearch.vue` 的 `data()` 中添加：

```javascript
data() {
  return {
    // ... 现有属性保持不变
    
    // 新增以下属性
    loading: false,           // 加载状态
    mouseTool: null,          // 地图绘制工具
    dataOverlays: [],         // 数据轮廓覆盖物数组
    drawOverlays: [],         // 用户绘制的覆盖物数组
  }
}
```

### 步骤2：添加地图数据显示方法

在 `methods` 中添加（复制自 `DATA_SEARCH_MISSING_FUNCTIONS.js`）：

```javascript
// 在地图上显示数据轮廓
showDataOnMap(dataList) {
  if (!this.map) return
  
  const AMap = window.AMap
  if (!AMap) return
  
  // 清除之前的数据覆盖物
  if (this.dataOverlays && this.dataOverlays.length > 0) {
    this.dataOverlays.forEach(overlay => {
      this.map.remove(overlay)
    })
  }
  this.dataOverlays = []
  
  // 添加数据轮廓
  dataList.forEach(item => {
    if (item.geometry && item.geometry.coordinates && item.geometry.coordinates.length > 0) {
      const path = item.geometry.coordinates[0].map(coord => [coord[0], coord[1]])
      
      const polygon = new AMap.Polygon({
        path: path,
        fillColor: '#3b82f6',
        fillOpacity: 0.25,
        strokeColor: '#2563eb',
        strokeWeight: 2,
        cursor: 'pointer',
        extData: item
      })
      
      polygon.on('click', (e) => {
        this.viewDataDetails(e.target.getExtData())
      })
      
      this.map.add(polygon)
      this.dataOverlays.push(polygon)
    }
  })
  
  if (this.dataOverlays.length > 0) {
    this.map.setFitView(this.dataOverlays)
  }
},

// 查看数据详情
viewDataDetails(item) {
  this.selectedDataItem = item
  this.resultTab = 'details'
},
```

### 步骤3：修复地图绘制工具

**替换** 现有的 `activateDrawTool` 方法：

```javascript
activateDrawTool(tool) {
  if (!this.map) return
  
  const AMap = window.AMap
  if (!AMap || !AMap.MouseTool) return
  
  this.clearActiveState()
  
  if (!this.mouseTool) {
    this.mouseTool = new AMap.MouseTool(this.map)
  }
  
  this.currentTool = tool
  
  if (tool === 'rectangle') {
    this.mouseTool.rectangle({
      fillColor: '#3b82f6',
      fillOpacity: 0.3,
      strokeColor: '#2563eb',
      strokeWeight: 2
    })
  } else if (tool === 'polygon') {
    this.mouseTool.polygon({
      fillColor: '#3b82f6',
      fillOpacity: 0.3,
      strokeColor: '#2563eb',
      strokeWeight: 2
    })
  }
  
  this.mouseTool.on('draw', (event) => {
    const path = event.obj.getPath()
    const coordinates = path.map(lngLat => [lngLat.getLng(), lngLat.getLat()])
    
    this.searchParams.drawArea = {
      type: 'Polygon',
      coordinates: [coordinates]
    }
    
    if (!this.drawOverlays) this.drawOverlays = []
    this.drawOverlays.push(event.obj)
    
    this.$message.success('绘制完成！可以开始检索了')
    this.mouseTool.close()
    this.currentTool = null
  })
},

// 清除绘制
clearDrawnShapes() {
  if (this.drawOverlays && this.drawOverlays.length > 0) {
    this.drawOverlays.forEach(overlay => {
      this.map.remove(overlay)
    })
    this.drawOverlays = []
  }
  this.searchParams.drawArea = null
  this.$message.info('已清除绘制的形状')
},
```

### 步骤4：启用API调用

**替换** 现有的 `performSearch` 方法：

```javascript
performSearch() {
  console.log('执行检索，参数:', this.searchParams)
  
  // 构建查询参数
  const params = { ...this.searchParams }
  
  // 添加选中的接收站
  if (!this.allStationsSelected) {
    params.stations = this.stations
      .filter(s => s.checked)
      .map(s => s.id)
  }
  
  // 显示加载状态
  this.loading = true
  
  // 调用后端API
  this.$http.post('/api/data/search', params)
    .then(response => {
      if (response.data.code === 200) {
        this.statisticsData = response.data.data || []
        const total = response.data.total || this.statisticsData.length
        
        this.$message.success(`检索完成！找到${total}条数据记录`)
        
        // 在地图上显示数据轮廓
        this.showDataOnMap(this.statisticsData)
        
        // 切换到结果视图
        this.activeTab = 'result'
        this.resultTab = 'statistics'
        this.selectedDataItem = null
      } else {
        this.$message.error(response.data.message || '检索失败')
      }
    })
    .catch(error => {
      console.error('检索失败:', error)
      this.$message.error('检索失败：' + (error.message || '网络错误'))
      
      // 开发阶段：使用模拟数据
      if (process.env.NODE_ENV === 'development') {
        this.$message.info('使用模拟数据')
        this.statisticsData = [
          { 
            id: 1, 
            satellite: 'GF06', 
            attribute: 'L2a', 
            count: 2345, 
            fileSize: 1784.23, 
            orbits: 67, 
            timeRange: '2020-07-25~2020-07-26',
            geometry: {
              type: 'Polygon',
              coordinates: [[[100, 30], [110, 30], [110, 40], [100, 40], [100, 30]]]
            }
          }
        ]
        this.showDataOnMap(this.statisticsData)
        this.activeTab = 'result'
      }
    })
    .finally(() => {
      this.loading = false
    })
},
```

### 步骤5：添加表格行点击事件

在 `<el-table>` 标签中添加 `@row-click` 事件：

找到这行：
```vue
<el-table :data="paginatedStatistics" style="width: 100%;">
```

改为：
```vue
<el-table 
  :data="paginatedStatistics" 
  style="width: 100%;"
  @row-click="viewDataDetails"
  highlight-current-row
>
```

## 🔧 配置HTTP请求库

### 方式1：使用 axios（推荐）

1. 安装 axios：
```bash
npm install axios
```

2. 创建 `src/utils/request.js`：
```javascript
import axios from 'axios'
import { Message } from 'element-ui'

const service = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080',
  timeout: 30000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 可以在这里添加token
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    return response
  },
  error => {
    Message.error(error.message)
    return Promise.reject(error)
  }
)

export default service
```

3. 在 `main.js` 中引入：
```javascript
import request from '@/utils/request'
Vue.prototype.$http = request
```

4. 创建 `.env.development`：
```
VUE_APP_API_BASE_URL=http://localhost:8080
```

5. 创建 `.env.production`：
```
VUE_APP_API_BASE_URL=https://your-production-domain.com
```

### 方式2：使用现有的 request.js

如果项目中已有 `src/utils/request.js`，直接使用即可。

## ✅ 验证清单

完成上述步骤后，验证以下功能：

- [ ] 点击"检索"按钮能看到加载状态
- [ ] 检索完成后统计表格显示数据
- [ ] 地图上显示蓝色数据轮廓
- [ ] 点击地图轮廓能查看详情
- [ ] 点击统计表格行能查看详情
- [ ] 矩形绘制工具能正常绘制
- [ ] 多边形绘制工具能正常绘制
- [ ] 清除按钮能清除绘制的形状
- [ ] API错误时显示错误提示

## 🐛 常见问题

### 1. API调用失败
- 检查后端服务是否启动
- 检查 API 地址配置是否正确
- 检查浏览器控制台的网络请求
- 检查是否有跨域问题（CORS）

### 2. 地图不显示数据轮廓
- 检查返回的数据是否包含 geometry 字段
- 检查 coordinates 格式是否正确
- 检查浏览器控制台是否有错误
- 确认 showDataOnMap 方法被正确调用

### 3. 绘制工具不工作
- 检查高德地图的 MouseTool 插件是否加载
- 检查浏览器控制台错误信息
- 确认地图已完全初始化

### 4. 图片不显示
- 检查图片路径是否正确
- 检查 VUE_APP_API_BASE_URL 配置
- 检查服务器是否正确提供图片文件
- 确认图片格式和权限

## 📚 进一步优化

完成基础集成后，可以考虑：

1. **添加 SHP 文件上传功能**
   - 安装 shapefile 库：`npm install shapefile`
   - 参考 `DATA_SEARCH_MISSING_FUNCTIONS.js` 中的实现

2. **优化用户体验**
   - 添加骨架屏
   - 优化加载动画
   - 添加空状态提示
   - 优化错误提示

3. **性能优化**
   - 大数据量时使用聚合显示
   - 实现虚拟滚动
   - 优化地图渲染性能

## 📞 需要帮助？

- 查看完整功能代码：`DATA_SEARCH_MISSING_FUNCTIONS.js`
- 查看功能检查清单：`DATA_SEARCH_CHECKLIST.md`
- 查看API文档：`API_INTEGRATION.md`





















