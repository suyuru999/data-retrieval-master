/**
 * 数据检索界面缺失功能补充
 * 将以下方法添加到 DataSearch.vue 的 methods 中
 */

// ==================== 1. 地图数据显示功能 ====================

/**
 * 在地图上显示数据轮廓
 * @param {Array} dataList - 数据列表
 */
showDataOnMap(dataList) {
  if (!this.map) return
  
  const AMap = window.AMap
  if (!AMap) return
  
  // 清除之前的数据覆盖物（但保留绘制的形状）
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
        strokeOpacity: 0.8,
        cursor: 'pointer',
        extData: item  // 存储数据项
      })
      
      // 添加点击事件
      polygon.on('click', (e) => {
        const data = e.target.getExtData()
        this.viewDataDetails(data)
      })
      
      // 鼠标移入高亮
      polygon.on('mouseover', () => {
        polygon.setOptions({
          fillOpacity: 0.5,
          strokeWeight: 3
        })
      })
      
      // 鼠标移出恢复
      polygon.on('mouseout', () => {
        polygon.setOptions({
          fillOpacity: 0.25,
          strokeWeight: 2
        })
      })
      
      this.map.add(polygon)
      this.dataOverlays.push(polygon)
    }
  })
  
  // 调整地图视野以显示所有数据
  if (this.dataOverlays.length > 0) {
    this.map.setFitView(this.dataOverlays)
  }
}

/**
 * 查看数据详情
 * @param {Object} item - 数据项
 */
viewDataDetails(item) {
  console.log('查看数据详情:', item)
  
  // 设置选中的数据项
  this.selectedDataItem = item
  
  // 切换到详细选项卡
  this.resultTab = 'details'
  
  // 如果需要从后端获取完整详情，取消下面的注释
  /*
  this.$http.get(`/api/data/detail/${item.id}`).then(response => {
    this.selectedDataItem = response.data.data
    this.$message.success('详情加载成功')
  }).catch(error => {
    this.$message.error('详情加载失败：' + error.message)
  })
  */
}

// ==================== 2. 地图绘制工具修复 ====================

/**
 * 激活绘制工具（修复版）
 * @param {String} tool - 工具类型 ('rectangle' 或 'polygon')
 */
activateDrawToolFixed(tool) {
  if (!this.map) return
  
  const AMap = window.AMap
  if (!AMap || !AMap.MouseTool) return
  
  // 清除之前的工具状态
  this.clearActiveState()
  
  // 如果 MouseTool 还没初始化，先初始化
  if (!this.mouseTool) {
    this.mouseTool = new AMap.MouseTool(this.map)
  }
  
  this.currentTool = tool
  
  // 根据工具类型激活绘制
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
  
  // 监听绘制完成事件
  this.mouseTool.on('draw', (event) => {
    this.handleDrawComplete(event.obj)
  })
}

/**
 * 处理绘制完成
 * @param {Object} overlay - 绘制的覆盖物
 */
handleDrawComplete(overlay) {
  // 保存绘制的覆盖物
  if (!this.drawOverlays) {
    this.drawOverlays = []
  }
  this.drawOverlays.push(overlay)
  
  // 提取坐标
  const path = overlay.getPath()
  const coordinates = path.map(lngLat => [lngLat.getLng(), lngLat.getLat()])
  
  console.log('绘制完成，坐标:', coordinates)
  
  // 将绘制区域保存到查询参数
  this.searchParams.drawArea = {
    type: 'Polygon',
    coordinates: [coordinates]
  }
  
  // 提示用户
  this.$message.success('绘制完成！可以开始检索了')
  
  // 关闭绘制工具
  if (this.mouseTool) {
    this.mouseTool.close()
  }
  this.currentTool = null
}

/**
 * 清除绘制的形状
 */
clearDrawnShapes() {
  if (this.drawOverlays && this.drawOverlays.length > 0) {
    this.drawOverlays.forEach(overlay => {
      this.map.remove(overlay)
    })
    this.drawOverlays = []
  }
  
  // 清除查询参数中的绘制区域
  this.searchParams.drawArea = null
  
  this.$message.info('已清除绘制的形状')
}

// ==================== 3. 统计表格交互 ====================

/**
 * 点击统计表格行查看详情
 * @param {Object} row - 表格行数据
 */
handleStatisticsRowClick(row) {
  this.viewDataDetails(row)
}

// ==================== 4. API集成（完整版） ====================

/**
 * 执行检索（完整API版本）
 */
performSearchWithAPI() {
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
        
        // 重置选中项
        this.selectedDataItem = null
      } else {
        this.$message.error(response.data.message || '检索失败')
      }
    })
    .catch(error => {
      console.error('检索失败:', error)
      this.$message.error('检索失败：' + (error.message || '网络错误'))
    })
    .finally(() => {
      this.loading = false
    })
}

/**
 * 保存日志（完整API版本）
 */
saveLogWithAPI() {
  const logData = {
    searchParams: this.searchParams,
    resultCount: this.statisticsData.length,
    timestamp: new Date().toISOString()
  }
  
  this.$http.post('/api/data/save-log', logData)
    .then(response => {
      if (response.data.code === 200) {
        this.$message.success('日志已保存')
      } else {
        this.$message.error('日志保存失败')
      }
    })
    .catch(error => {
      console.error('日志保存失败:', error)
      this.$message.error('日志保存失败：' + (error.message || '网络错误'))
    })
}

// ==================== 5. 图片路径处理 ====================

/**
 * 获取预览图片（完整版，处理路径拼接）
 * @param {Object} item - 数据项
 * @returns {String} 图片URL
 */
getPreviewImageWithPath(item) {
  const baseURL = process.env.VUE_APP_API_BASE_URL || ''
  
  // 优先级: browse.jpg > thumb.jpg > 默认图片
  if (item.browseImage) {
    return item.browseImage.startsWith('http') 
      ? item.browseImage 
      : `${baseURL}${item.browseImage}`
  } else if (item.thumbImage) {
    return item.thumbImage.startsWith('http') 
      ? item.thumbImage 
      : `${baseURL}${item.thumbImage}`
  } else {
    return this.defaultPreviewImage
  }
}

// ==================== 6. Data 中需要添加的属性 ====================

/**
 * 在 data() 中添加以下属性：
 * 
 * data() {
 *   return {
 *     // ... 现有属性
 *     
 *     // 新增属性
 *     loading: false,           // 加载状态
 *     mouseTool: null,          // 地图绘制工具
 *     dataOverlays: [],         // 数据轮廓覆盖物数组
 *     drawOverlays: [],         // 用户绘制的覆盖物数组
 *   }
 * }
 */

// ==================== 7. 使用说明 ====================

/**
 * 集成步骤：
 * 
 * 1. 将上述方法复制到 DataSearch.vue 的 methods 中
 * 
 * 2. 在 data() 中添加新属性（见上面的注释）
 * 
 * 3. 替换原有的方法：
 *    - 用 activateDrawToolFixed 替换 activateDrawTool
 *    - 用 performSearchWithAPI 替换 performSearch
 *    - 用 saveLogWithAPI 替换 saveLog
 *    - 用 getPreviewImageWithPath 替换 getPreviewImage
 * 
 * 4. 在统计表格中添加行点击事件：
 *    <el-table :data="paginatedStatistics" @row-click="handleStatisticsRowClick">
 * 
 * 5. 在清除按钮的点击事件中调用：
 *    @click="clearDrawnShapes"
 * 
 * 6. 配置环境变量（创建 .env.development）：
 *    VUE_APP_API_BASE_URL=http://localhost:8080
 */

// ==================== 8. SHP 文件上传（进阶功能） ====================

/**
 * SHP文件上传处理（需要安装 shapefile 库）
 * npm install shapefile
 * 
 * 然后在文件顶部导入：
 * import * as shapefile from 'shapefile'
 */

/**
 * 处理SHP文件上传（完整版）
 * @param {Event} event - 文件上传事件
 */
async handleShpFileUploadComplete(event) {
  const file = event.target.files[0]
  if (!file) return
  
  // 检查文件扩展名
  if (!file.name.endsWith('.shp')) {
    this.$message.error('请上传 .shp 文件')
    return
  }
  
  try {
    // 读取文件
    const arrayBuffer = await file.arrayBuffer()
    
    // 解析 shapefile（需要 shapefile 库）
    const geojson = await shapefile.read(arrayBuffer)
    
    console.log('SHP文件解析结果:', geojson)
    
    // 提取边界坐标
    if (geojson.features && geojson.features.length > 0) {
      const feature = geojson.features[0]
      const coordinates = feature.geometry.coordinates
      
      // 保存到查询参数
      this.searchParams.drawArea = {
        type: feature.geometry.type,
        coordinates: coordinates
      }
      
      // 在地图上显示（需要根据 geometry 类型处理）
      this.displayShpOnMap(feature.geometry)
      
      this.$message.success('SHP文件加载成功')
    } else {
      this.$message.warning('SHP文件中没有找到有效的几何数据')
    }
  } catch (error) {
    console.error('SHP文件解析失败:', error)
    this.$message.error('SHP文件解析失败：' + error.message)
  }
  
  // 清空input，允许重复上传同一文件
  event.target.value = ''
}

/**
 * 在地图上显示SHP范围
 * @param {Object} geometry - GeoJSON几何对象
 */
displayShpOnMap(geometry) {
  if (!this.map || !window.AMap) return
  
  const AMap = window.AMap
  let overlay = null
  
  if (geometry.type === 'Polygon') {
    const path = geometry.coordinates[0].map(coord => [coord[0], coord[1]])
    overlay = new AMap.Polygon({
      path: path,
      fillColor: '#10b981',
      fillOpacity: 0.3,
      strokeColor: '#059669',
      strokeWeight: 2
    })
  } else if (geometry.type === 'MultiPolygon') {
    // 处理多个多边形
    geometry.coordinates.forEach(polygonCoords => {
      const path = polygonCoords[0].map(coord => [coord[0], coord[1]])
      overlay = new AMap.Polygon({
        path: path,
        fillColor: '#10b981',
        fillOpacity: 0.3,
        strokeColor: '#059669',
        strokeWeight: 2
      })
      this.map.add(overlay)
      if (!this.drawOverlays) this.drawOverlays = []
      this.drawOverlays.push(overlay)
    })
    return
  }
  
  if (overlay) {
    this.map.add(overlay)
    if (!this.drawOverlays) this.drawOverlays = []
    this.drawOverlays.push(overlay)
    this.map.setFitView([overlay])
  }
}

/**
 * 导出所有方法供参考
 */
export default {
  // 核心方法
  showDataOnMap,
  viewDataDetails,
  activateDrawToolFixed,
  handleDrawComplete,
  clearDrawnShapes,
  handleStatisticsRowClick,
  
  // API集成
  performSearchWithAPI,
  saveLogWithAPI,
  getPreviewImageWithPath,
  
  // 进阶功能
  handleShpFileUploadComplete,
  displayShpOnMap
}











