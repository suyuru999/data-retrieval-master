<template>
  <div class="data-search-container">
    <!-- 顶部导航栏 -->
    <nav class="top-navbar">
      <div class="nav-container">
        <div class="nav-left">
          <div class="system-title">
            <i class="fas fa-satellite"></i>
            <span>数据预处理系统</span>
          </div>
          <div class="nav-links">
            <router-link to="/data-search" class="nav-link" :class="{ active: $route.path === '/data-search' }">
              数据检索
            </router-link>
            <router-link to="/task-management" class="nav-link" :class="{ active: $route.path === '/task-management' }">
              任务管理
            </router-link>
            <router-link to="/module-registration" class="nav-link" :class="{ active: $route.path === '/module-registration' }">
              模块管理
            </router-link>
            <router-link to="/workflow-management" class="nav-link" :class="{ active: $route.path === '/workflow-management' }">
              工作流管理
            </router-link>
            <router-link to="/satellite-management" class="nav-link" :class="{ active: $route.path === '/satellite-management' }">
              卫星管理
            </router-link>
            <router-link to="/statistics" class="nav-link" :class="{ active: $route.path === '/statistics' }">
              数据统计
            </router-link>
          </div>
        </div>
        
        <div class="nav-right">
          <el-dropdown @command="handleUserCommand" class="user-dropdown">
            <div class="user-info">
              <i class="fas fa-user-circle"></i>
              <span>管理员</span>
              <i class="el-icon-arrow-down"></i>
            </div>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="home">
                <i class="fas fa-home"></i> 回到主界面
              </el-dropdown-item>
              <el-dropdown-item command="profile" divided>
                <i class="fas fa-user"></i> 个人信息
              </el-dropdown-item>
              <el-dropdown-item command="settings">
                <i class="fas fa-cog"></i> 系统设置
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <i class="fas fa-sign-out-alt"></i> 退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </nav>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 左侧面板 -->
      <div class="left-panel">
        <!-- 检索控制选项卡 -->
        <div class="tabs-header">
          <div 
            :class="['tab-item', { 'tab-active': activeTab === 'query' }]"
            @click="switchTab('query')"
          >
            查询条件
          </div>
          <div 
            :class="['tab-item', { 'tab-active': activeTab === 'result' }]"
            @click="switchTab('result')"
          >
            查询结果
          </div>
        </div>

        <!-- 查询条件视图 -->
        <div v-show="activeTab === 'query'" class="query-view">
          <div class="query-form">
            <!-- JobID检索 -->
            <div class="form-group">
              <label>JobID检索</label>
              <el-input 
                v-model="searchParams.jobId" 
                placeholder="输入JobID后将忽略其他筛选条件"
                @input="handleJobIdInput"
                clearable
              >
                <template slot="prepend">
                  <i class="el-icon-search"></i>
                </template>
              </el-input>
              <div v-if="searchParams.jobId" class="field-tip warning">
                <i class="el-icon-warning"></i>
                已启用JobID检索，其他筛选条件已禁用
              </div>
            </div>
            
            <!-- 卫星、载荷、级别选择 -->
            <div class="form-group">
              <div class="form-row">
                <div class="form-col">
                  <label>卫星</label>
                  <el-select 
                    v-model="searchParams.satellite" 
                    :disabled="!isOtherFiltersEnabled" 
                    placeholder="请选择卫星"
                    clearable
                    filterable
                    @visible-change="handleSatelliteSelectChange"
                  >
                    <el-option 
                      v-for="item in satelliteOptions.filter(item => item.status === '0')" 
                      :key="item.dictValue" 
                      :label="item.dictLabel" 
                      :value="item.dictValue"
                    />
                  </el-select>
                </div>
                
                <div class="form-col">
                  <label>载荷</label>
                  <el-select 
                    v-model="searchParams.payload" 
                    :disabled="!isOtherFiltersEnabled" 
                    placeholder="请选择载荷"
                    clearable
                    filterable
                  >
                    <el-option 
                      v-for="item in payloadOptions.filter(item => item.status === '0')" 
                      :key="item.dictValue" 
                      :label="item.dictLabel" 
                      :value="item.dictValue"
                    />
                  </el-select>
                </div>
                
                <div class="form-col">
                  <label>级别</label>
                  <el-select 
                    v-model="searchParams.level" 
                    :disabled="!isOtherFiltersEnabled" 
                    placeholder="请选择级别"
                    clearable
                    filterable
                  >
                    <el-option 
                      v-for="item in levelOptions.filter(item => item.status === '0')" 
                      :key="item.dictValue" 
                      :label="item.dictLabel" 
                      :value="item.dictValue"
                    />
                  </el-select>
                </div>
              </div>
            </div>
            
            <!-- 行政区选择 -->
            <div class="form-group">
              <h4 class="section-title">行政区选择</h4>
              <div class="form-col">
                <label>国家/地区</label>
                <el-select 
                  v-model="regionForm.country" 
                  :disabled="!isOtherFiltersEnabled"
                  placeholder="请选择国家/地区"
                  @change="(value) => handleRegionChangeWrapper('country', value)"
                >
                  <el-option 
                    v-for="item in countryOptions" 
                    :key="item.value" 
                    :label="item.label"
                    :value="item.value" 
                  />
                </el-select>
              </div>
              <div class="form-col">
                <label>省市/自治区</label>
                <el-select 
                  v-model="regionForm.province" 
                  :disabled="!isOtherFiltersEnabled || !regionForm.country || loading.province"
                  :loading="loading.province"
                  clearable
                  placeholder="请选择省市/自治区"
                  @change="(value) => handleRegionChangeWrapper('province', value)"
                >
                  <el-option 
                    v-for="item in provinceOptions" 
                    :key="item.value" 
                    :label="item.label"
                    :value="item.value" 
                  />
                </el-select>
              </div>
              <div class="form-col">
                <label>地级市/州/盟</label>
                <el-select 
                  v-model="regionForm.city" 
                  :disabled="!isOtherFiltersEnabled || !regionForm.province || loading.city"
                  :loading="loading.city"
                  clearable
                  placeholder="请选择地级市/州/盟"
                  @change="(value) => handleRegionChangeWrapper('city', value)"
                >
                  <el-option 
                    v-for="item in cityOptions" 
                    :key="item.value" 
                    :label="item.label"
                    :value="item.value" 
                  />
                </el-select>
              </div>
              <div class="form-col">
                <label>区/县级市/县</label>
                <el-select 
                  v-model="regionForm.district" 
                  :disabled="!isOtherFiltersEnabled || !regionForm.city || loading.district"
                  :loading="loading.district"
                  clearable
                  placeholder="请选择区/县级市/县"
                  @change="(value) => handleRegionChangeWrapper('district', value)"
                >
                  <el-option 
                    v-for="item in districtOptions" 
                    :key="item.value" 
                    :label="item.label"
                    :value="item.value" 
                  />
                </el-select>
              </div>
            </div>
            
            <!-- 经度范围 -->
            <div class="form-group">
              <div class="range-input">
                <label>经度</label>
                <el-input-number 
                  v-model="searchParams.minLongitude" 
                  :min="-180" 
                  :max="180" 
                  :disabled="!isOtherFiltersEnabled"
                  controls-position="right"
                />
                <span class="range-separator">至</span>
                <el-input-number 
                  v-model="searchParams.maxLongitude" 
                  :min="-180" 
                  :max="180" 
                  :disabled="!isOtherFiltersEnabled"
                  controls-position="right"
                />
              </div>
            </div>
            
            <!-- 纬度范围 -->
            <div class="form-group">
              <div class="range-input">
                <label>纬度</label>
                <el-input-number 
                  v-model="searchParams.minLatitude" 
                  :min="-90" 
                  :max="90" 
                  :disabled="!isOtherFiltersEnabled"
                  controls-position="right"
                />
                <span class="range-separator">至</span>
                <el-input-number 
                  v-model="searchParams.maxLatitude" 
                  :min="-90" 
                  :max="90" 
                  :disabled="!isOtherFiltersEnabled"
                  controls-position="right"
                />
              </div>
            </div>
            
            <!-- 时间范围 -->
            <div class="form-group">
              <label>时间范围</label>
              <div class="time-range-container">
                <el-date-picker 
                  v-model="timeRange.dateRange" 
                  type="daterange" 
                  range-separator="至"
                  start-placeholder="开始日期" 
                  end-placeholder="结束日期" 
                  format="yyyy-MM-dd" 
                  value-format="yyyy-MM-dd"
                  style="width: 100%"
                  :disabled="!isOtherFiltersEnabled"
                  @change="handleDateRangeChange"
                />
                <div class="quick-buttons" style="margin-top: 10px; display: flex; gap: 8px;">
                  <el-button size="small" @click="setQuickRange('3days')" :disabled="!isOtherFiltersEnabled">近3天</el-button>
                  <el-button size="small" @click="setQuickRange('1week')" :disabled="!isOtherFiltersEnabled">近1周</el-button>
                  <el-button size="small" @click="setQuickRange('1month')" :disabled="!isOtherFiltersEnabled">近1月</el-button>
                  <el-button size="small" @click="setQuickRange('6months')" :disabled="!isOtherFiltersEnabled">近6月</el-button>
                </div>
              </div>
            </div>
            
            <!-- 接收站筛选 -->
            <div class="form-group">
              <label>接收站</label>
              <div class="station-grid">
                <el-checkbox 
                  v-model="allStationsSelected" 
                  :disabled="!isOtherFiltersEnabled"
                  @change="handleAllStationsChange"
                >
                  全部接收站
                </el-checkbox>
                <el-checkbox 
                  v-for="station in stations" 
                  :key="station.value"
                  v-model="station.checked"
                  :disabled="!isOtherFiltersEnabled"
                  @change="handleStationChange"
                >
                  {{ station.label }}
                </el-checkbox>
              </div>
            </div>
            
            <!-- 操作按钮 -->
            <div class="action-buttons">
              <el-button @click="resetFilters">重置</el-button>
              <el-button type="primary" @click="performSearch()">检索</el-button>
            </div>
          </div>
        </div>

        <!-- 查询结果视图 -->
        <div v-show="activeTab === 'result'" class="result-view">
          <!-- 结果子选项卡 -->
          <div class="result-tabs">
            <button 
              :class="['result-tab-btn', { 'active': resultTab === 'statistics' }]"
              @click="resultTab = 'statistics'"
            >
              统计信息
            </button>
            <button 
              :class="['result-tab-btn', { 'active': resultTab === 'details' }]"
              @click="resultTab = 'details'"
            >
              详细
            </button>
            
          </div>

          <!-- 统计信息内容 -->
          <div v-show="resultTab === 'statistics'" class="statistics-content">
            <el-table 
              :data="paginatedStatistics" 
              class="statistics-table"
              @row-click="viewDataDetails"
              highlight-current-row
            >
              <el-table-column prop="satellite" label="卫星" width="80" />
              <el-table-column prop="attribute" label="级别" width="80" />
              <el-table-column prop="filename" label="文件名" min-width="200" show-overflow-tooltip />
              <el-table-column prop="timeRange" label="时间范围" />
                      </el-table>
                      
                      <!-- 分页控件 -->
            <div class="pagination-controls">
              <el-select
                v-model="pageSize"
                class="page-size-select"
                @change="handlePageSizeChange"
              >
                <el-option :value="10" label="10" />
                <el-option :value="20" label="20" />
                <el-option :value="50" label="50" />
                <el-option :value="100" label="100" />
              </el-select>
              
              <div class="pagination-buttons">
                <button 
                  class="pagination-btn" 
                  :disabled="currentPage === 1"
                  @click="goToPage(currentPage - 1)"
                >
                  ‹
                </button>
                
                <div class="page-input-group">
                  <span>第</span>
                  <input 
                    type="number" 
                    v-model.number="pageInput"
                    @keyup.enter="jumpToPage"
                    :min="1" 
                    :max="totalPages"
                    class="page-input"
                  >
                  <span>页</span>
                      </div>
                
                <span class="page-info">共 {{ totalPages }} 页</span>
                
                <button 
                  class="pagination-btn" 
                  :disabled="currentPage === totalPages"
                  @click="goToPage(currentPage + 1)"
                >
                  ›
                </button>
                    </div>
              
              <button class="refresh-btn" @click="refreshData" title="刷新">
                <i class="fas fa-sync-alt"></i>
              </button>
                    </div>
              </div>

          <!-- 详细信息内容 -->
          <div v-show="resultTab === 'details'" class="details-content">
            <div v-if="selectedDataItem" class="detail-card">
              <div class="detail-image">
                <img :src="getPreviewImage(selectedDataItem)" alt="数据预览" />
        </div>
              <div class="detail-info">
                <div 
                  v-for="(value, key) in selectedDataItem" 
                  :key="key"
                  class="detail-row"
                >
                  <span class="detail-label">{{ formatFieldLabel(key) }}:</span>
                  <span class="detail-value">{{ formatFieldValue(value) }}</span>
                </div>
              </div>
            </div>
            <p v-else class="no-selection">请点击列表中的数据查看详情</p>
          </div>
        </div>
      </div>

      <!-- 右侧地图面板 -->
      <div class="right-panel">
        <div 
          id="mapContainer" 
          class="map-container"
        ></div>
        
        <!-- 地图绘制工具悬浮按钮 -->
        <div class="map-tools-overlay">
          <div 
            class="map-tool-btn" 
            :class="{ 'active': selectionMode === 'rectangle' || selectionMode === 'box' }"
            @click="activateTool('rectangle')"
            title="绘制矩形"
          >
            <i class="fas fa-square"></i>
          </div>
          <div 
            class="map-tool-btn" 
            :class="{ 'active': selectionMode === 'polygon' }"
            @click="activateTool('polygon')"
            title="绘制多边形"
          >
            <i class="fas fa-draw-polygon"></i>
          </div>
          <div 
            class="map-tool-btn"
            @click="uploadShpFile"
            title="上传SHP文件"
          >
            <i class="fas fa-upload"></i>
          </div>
          <div 
            class="map-tool-btn"
            @click="clearDrawing"
            title="清除绘制"
          >
            <i class="fas fa-trash"></i>
          </div>
        </div>
        
        <!-- 隐藏的SHP文件输入框 -->
        <input 
          ref="shpFileInput" 
          type="file" 
          accept=".shp,.zip" 
          style="display: none;"
          @change="handleShpFileUpload"
        >
      </div>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request'
import { 
  initMap, 
  loadProvincesForPage,
  loadCitiesForPage,
  loadDistrictsForPage,
  handleRegionChange,
  handleRegionChangeWithMap,
  clearAllBoundaries,
  clearAllResultBoundaries,
  setSelectionMode,
  clearSelection,
  displayAllResultBoundaries,
  createDrawingHandlers,
  setupCubeBoundaryClickHandler,
  buildSearchParams,
  validateSearchParams
} from '@/utils/mapUtils'
import { 
  getProvincesByCountry, 
  getCitiesByProvince, 
  getDistrictsByCity,
  getGeometryByType,
  searchData,
  saveSearchLog,
  getDatabaseInfo,
  getDataDetail
} from '@/api/cube/data'

const formatDateString = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const createDefaultWeekRange = () => {
  const end = new Date()
  const start = new Date()
  start.setDate(end.getDate() - 7)
  return [formatDateString(start), formatDateString(end)]
}

export default {
  name: 'DataSearch',
  data() {
    const defaultWeekRange = createDefaultWeekRange()
    return {
      activeTab: 'query',
      resultTab: 'statistics',
      selectionMode: '', // 地图选择模式：'box', 'polygon', ''
      map: null,
      
      // 行政区表单数据
      regionForm: {
        regionName: '',
        country: '100000', // 默认中国
        province: '',
        city: '',
        district: '',
        currentLevel: null,
        currentCode: null,
        currentName: null,
        currentType: null
      },
      
      // 行政区选项
      countryOptions: [
        { value: '100000', label: '中华人民共和国' }
      ],
      provinceOptions: [],
      cityOptions: [],
      districtOptions: [],
      
      // 加载状态
      loading: {
        province: false,
        city: false,
        district: false,
        search: false
      },
      
      // 时间范围
      timeRange: {
        dateRange: [...defaultWeekRange]
      },
      
      searchParams: {
        jobId: '', // JobID检索
        satellite: 'GF01',
        payload: 'PAN',
        level: 'L2a',
        country: '',
        province: '',
        city: '',
        district: '',
        minLongitude: -180,
        maxLongitude: 180,
        minLatitude: -90,
        maxLatitude: 90,
        startDate: defaultWeekRange[0],
        endDate: defaultWeekRange[1],
      },
      
      timePreset: '',
      allStationsSelected: true,
      
      stations: [
        { label: '接收站1', value: 'station1', checked: false },
        { label: '接收站2', value: 'station2', checked: false },
        { label: '接收站3', value: 'station3', checked: false },
        { label: '接收站4', value: 'station4', checked: false },
        { label: '接收站5', value: 'station5', checked: false },
      ],
      
      statisticsData: [], // 所有数据都从后端获取，初始化为空数组
      
      selectedDataItem: null,
      currentPage: 1,
      pageSize: 10,
      pageInput: 1,
      totalRecords: 0, // 总记录数，从后端获取
      defaultPreviewImage: require('@/assets/logo/logo.png'), // 默认图片
      
      // 边界相关
      Boundary: null, // 存储自定义绘制的边界信息
      regionBoundary: null, // 存储行政区边界信息
      resultBoundaries: new Map(), // 结果边界管理Map
      
      // 字典选项（从后端加载）
      satelliteOptions: [],
      payloadOptions: [],
      levelOptions: [],
      stationOptions: [],
      defaultWeekRange
    }
  },
  created() {
    if (this.timeRange.dateRange && this.timeRange.dateRange.length === 2) {
      this.handleDateRangeChange(this.timeRange.dateRange)
    }
    this.initializeDefaultSelections()
  },
  computed: {
      isOtherFiltersEnabled() {
        // 当有 jobId 时，禁用其他所有筛选条件
        return !this.searchParams.jobId || this.searchParams.jobId.trim() === ''
      },
      
      totalPages() {
        return Math.ceil(this.totalRecords / this.pageSize)
      },
      
      // 不再需要前端分页，直接使用后端返回的数据
      paginatedStatistics() {
        return this.statisticsData
      }
    },
  
  async mounted() {
    // 初始化地图
    this.map = initMap('mapContainer')
    
    // 加载字典数据
    await this.loadDictData()
    
    // 页面加载后自动请求全部省份数据
    console.log('页面加载，开始加载省份数据...')
    if (this.regionForm.country) {
      await handleRegionChange('country', this.regionForm.country, this.regionForm, {
        provinceOptions: this.provinceOptions,
        cityOptions: this.cityOptions,
        districtOptions: this.districtOptions
      }, this.loading)
      console.log('省份数据加载完成，共', this.provinceOptions.length, '个省份')
    }
    
    // 创建绘制处理器
    // 注意：createDrawingHandlers 期望接收一个包含 value 属性的对象
    // 我们创建一个包装对象，绘制完成时会更新其 value 属性
    // 为了确保 Vue 2 的响应式更新，我们在 mounted 中保存包装对象的引用
    this.boundaryRef = { value: this.Boundary }
    const drawingHandlers = createDrawingHandlers(
      { value: this.map },
      { value: this.selectionMode },
      this.boundaryRef, // 使用保存的引用，绘制完成时会更新 boundaryRef.value
      this.regionForm,
      { value: this.resultBoundaries },
      { value: {} },
      { value: this.statisticsData }
    )
    this.setSelectionModeHandler = drawingHandlers.setSelectionModeHandler
    this.clearSelectionHandler = drawingHandlers.clearSelectionHandler
  },
  
  methods: {
    // 加载字典数据
    async loadDictData() {
      try {
        console.log('开始加载字典数据...')
        const response = await request.get('/dps/dict/all')
        
        if (response && response.data && response.data.code === 200) {
          const data = response.data.data || {}
          
          // 加载字典数据
          this.satelliteOptions = Array.isArray(data.satellite) ? data.satellite : []
          this.payloadOptions = Array.isArray(data.payload) ? data.payload : []
          this.levelOptions = Array.isArray(data.level) ? data.level : []
          this.stationOptions = Array.isArray(data.station) ? data.station : []
          
          console.log('字典数据加载成功:', {
            satellite: this.satelliteOptions.length,
            payload: this.payloadOptions.length,
            level: this.levelOptions.length,
            station: this.stationOptions.length
          })
          
          // 初始化接收站列表
          if (this.stationOptions.length > 0) {
            this.stations = this.stationOptions
              .filter(item => item && item.dictValue)
              .map(item => ({
                label: item.dictLabel || item.dictValue,
                value: item.dictValue,
                checked: false
              }))
          }
          
          // 设置默认选中值
          this.initializeDefaultSelections()
          
        } else {
          console.error('加载字典数据失败:', response.data?.msg || '未知错误')
          this.$message.error('加载字典数据失败: ' + (response.data?.msg || '未知错误'))
          this.initDefaultOptions()
        }
      } catch (error) {
        console.error('加载字典数据失败:', error)
        this.$message.error('加载字典数据失败，请检查网络连接')
        this.initDefaultOptions()
      }
    },
    
    // 刷新字典数据（供外部调用）
    async refreshDictData() {
      console.log('刷新字典数据...')
      await this.loadDictData()
    },
        
    // 处理卫星选择变化（下拉框打开时）
    handleSatelliteSelectChange(visible) {
      if (visible) {
        // 字典选项已硬编码，无需刷新
        console.log('卫星选择下拉框打开，当前可用卫星数量:', this.satelliteOptions.filter(item => item.status === '0').length)
      }
    },

    // 初始化默认选项（当字典加载失败时使用）
    initDefaultOptions() {
      this.satelliteOptions = [
        { dictLabel: '高分一号', dictValue: 'GF01', status: '0' },
        { dictLabel: '高分二号', dictValue: 'GF02', status: '0' },
        { dictLabel: '高分三号', dictValue: 'GF03', status: '0' },
        { dictLabel: '高分四号', dictValue: 'GF04', status: '0' }
      ]
      this.payloadOptions = [
        { dictLabel: '全色', dictValue: 'PAN', status: '0' },
        { dictLabel: '多光谱', dictValue: 'MS', status: '0' },
        { dictLabel: '高光谱', dictValue: 'HS', status: '0' }
      ]
      this.levelOptions = [
        { dictLabel: 'L2a', dictValue: 'L2a', status: '0' },
        { dictLabel: 'L1a', dictValue: 'L1a', status: '0' },
        { dictLabel: 'L1b', dictValue: 'L1b', status: '0' },
        { dictLabel: 'L2b', dictValue: 'L2b', status: '0' }
      ]
      this.initializeDefaultSelections()
    },
    
    // 处理行政区变化
    async handleRegionChangeWrapper(level, code) {
      console.log(`行政区选择变化: level=${level}, code=${code}`)
      
      // 使用 handleRegionChangeWithMap 来处理行政区变化，并在地图上显示边界
      await handleRegionChangeWithMap(
        level, 
        code, 
        this.regionForm, 
        {
          provinceOptions: this.provinceOptions,
          cityOptions: this.cityOptions,
          districtOptions: this.districtOptions
        }, 
        this.loading, 
        this.map
      )
      
      // 更新 searchParams 中的行政区信息
      if (level === 'country') {
        this.searchParams.country = code || ''
        this.searchParams.province = ''
        this.searchParams.city = ''
        this.searchParams.district = ''
        // 清空行政区边界（国家级别通常不需要边界）
        this.regionBoundary = null
      } else if (level === 'province') {
        this.searchParams.province = code || ''
        this.searchParams.city = ''
        this.searchParams.district = ''
        // 选择省份后，加载并保存行政区边界
        await this.loadAndSaveRegionBoundary(2, code, level)
        console.log(`已选择省份 ${code}，城市数据已加载，边界已显示`)
      } else if (level === 'city') {
        this.searchParams.city = code || ''
        this.searchParams.district = ''
        // 选择城市后，加载并保存行政区边界
        await this.loadAndSaveRegionBoundary(3, code, level)
        console.log(`已选择城市 ${code}，区县数据已加载，边界已显示`)
      } else if (level === 'district') {
        this.searchParams.district = code || ''
        // 选择区县后，加载并保存行政区边界
        await this.loadAndSaveRegionBoundary(4, code, level)
        console.log(`已选择区县 ${code}，边界已显示`)
      }
    },
    
    // 加载并保存行政区边界数据
    async loadAndSaveRegionBoundary(regionType, regionCode, level) {
      try {
        // 获取行政区名称
        let regionName = ''
        if (level === 'province') {
          const province = this.provinceOptions.find(item => item.value === regionCode)
          regionName = province?.label || regionCode
        } else if (level === 'city') {
          const city = this.cityOptions.find(item => item.value === regionCode)
          regionName = city?.label || regionCode
        } else if (level === 'district') {
          const district = this.districtOptions.find(item => item.value === regionCode)
          regionName = district?.label || regionCode
        }
        
        console.log(`正在加载行政区边界数据: type=${regionType}, code=${regionCode}, name=${regionName}`)
        
        // 调用API获取边界数据
        const response = await getGeometryByType({ 
          type: regionType, 
          name: regionName,
          code: regionCode
        })
        
        if (!response || !response.data) {
          console.warn('获取行政区边界数据失败：服务器无响应')
          this.regionBoundary = null
          return
        }
        
        // 处理后端返回的数据结构
        let geoJsonData = null
        if (response.data.code === 200) {
          geoJsonData = response.data.data
        } else {
          geoJsonData = response.data
        }
        
        if (!geoJsonData) {
          console.warn('获取到的行政区边界数据为空')
          this.regionBoundary = null
          return
        }
        
        // 处理GeoJSON数据格式
        let actualGeoJsonData = geoJsonData
        if (geoJsonData.geom && typeof geoJsonData.geom === 'string') {
          try {
            actualGeoJsonData = JSON.parse(geoJsonData.geom)
          } catch (parseError) {
            console.error('解析 geom 字段失败', parseError)
            this.regionBoundary = null
            return
          }
        }
        
        // 保存行政区边界数据
        this.regionBoundary = {
          type: 'region_boundary',
          regionType: regionType,
          regionCode: regionCode,
          regionName: regionName,
          geometry: actualGeoJsonData,
          source: 'region_selection'
        }
        
        // 更新 regionForm 中的当前边界信息
        this.regionForm.currentLevel = level
        this.regionForm.currentCode = regionCode
        this.regionForm.currentName = regionName
        this.regionForm.currentType = regionType
        
        console.log('行政区边界数据已保存:', this.regionBoundary)
      } catch (error) {
        console.error('加载行政区边界数据失败:', error)
        this.regionBoundary = null
      }
    },
    
    // 激活绘制工具（使用 mapUtils 的 setSelectionMode）
    activateTool(tool) {
      if (!this.map) {
        this.$message.warning('地图尚未初始化，请稍候重试')
        return
      }
      
      const mode = tool === 'rectangle' ? 'box' : 'polygon'
      
      // 如果点击的是当前工具，则关闭
      if (this.selectionMode === mode || (tool === 'rectangle' && this.selectionMode === 'box')) {
        this.selectionMode = ''
        if (this.clearSelectionHandler) {
          this.clearSelectionHandler()
        }
        return
      }
      
      // 更新选择模式状态
      this.selectionMode = mode
      
      // 使用 mapUtils 的设置选择模式函数
      if (this.setSelectionModeHandler) {
        this.setSelectionModeHandler(mode)
        // 由于 createDrawingHandlers 内部会更新 boundaryRef.value，
        // 我们需要监听边界的变化或者在使用时同步
        // 这里我们使用一个定时器来检查边界是否已更新（临时方案）
        // 更好的方案是修改 createDrawingHandlers 使其支持回调
        const checkInterval = setInterval(() => {
          // 这个检查会在 performSearch 中进行，这里不需要额外处理
          clearInterval(checkInterval)
        }, 100)
      } else {
        // 备用方案：直接调用 setSelectionMode
        setSelectionMode(
          this.map,
          mode,
          (boundary) => {
            // 使用 Vue.set 确保响应式更新
            this.$set(this, 'Boundary', boundary)
            this.selectionMode = ''
            console.log('绘制完成，边界已更新:', boundary)
          },
          { value: this.Boundary }
        )
      }
    },
    
    // 清除绘制
    clearDrawing() {
      if (this.clearSelectionHandler) {
        this.clearSelectionHandler()
      } else {
        clearSelection(this.map, { value: this.Boundary }, null, this.regionForm)
      }
      this.selectionMode = ''
      // 同步清除 boundaryRef 和 this.Boundary
      if (this.boundaryRef) {
        this.boundaryRef.value = null
      }
      this.$set(this, 'Boundary', null)
      // 清除自定义边界后，如果有行政区边界，可以恢复使用
      console.log('已清除自定义绘制边界', this.regionBoundary ? '，将使用行政区边界' : '')
    },
    
    // 上传SHP文件
    uploadShpFile() {
      this.$refs.shpFileInput.click()
    },
    
    // 处理SHP文件上传
    handleShpFileUpload(event) {
      const file = event.target.files[0]
      if (file) {
        console.log('选择的SHP文件:', file.name)
        this.$message.info(`已选择SHP文件: ${file.name}，解析功能需要服务器端支持`)
        event.target.value = ''
      }
    },
    
    // 切换选项卡
    switchTab(tab) {
      this.activeTab = tab
    },
    
    // 处理JobID输入
    handleJobIdInput() {
      // 当清空 jobId 时，恢复其他筛选条件的可用性
      if (!this.searchParams.jobId || this.searchParams.jobId.trim() === '') {
        console.log('JobID已清空，其他筛选条件已启用')
      } else {
        console.log('JobID检索已启用，其他筛选条件已禁用')
      }
    },
    
    // 处理时间范围变化
    handleDateRangeChange(value) {
      if (value && value.length === 2) {
        this.searchParams.startDate = value[0]
        this.searchParams.endDate = value[1]
      } else {
        this.searchParams.startDate = ''
        this.searchParams.endDate = ''
      }
    },
    
    // 设置快速时间范围
    setQuickRange(range) {
      const now = new Date()
      let startDate = new Date()
      
      switch(range) {
        case '3days':
          startDate.setDate(now.getDate() - 3)
          break
        case '1week':
          startDate.setDate(now.getDate() - 7)
          break
        case '1month':
          startDate.setMonth(now.getMonth() - 1)
          break
        case '6months':
          startDate.setMonth(now.getMonth() - 6)
          break
        default:
          return
      }
      
      const startStr = this.formatDate(startDate)
      const endStr = this.formatDate(now)
      this.timeRange.dateRange = [startStr, endStr]
      this.searchParams.startDate = startStr
      this.searchParams.endDate = endStr
      this.handleDateRangeChange(this.timeRange.dateRange)
    },
    
    // 格式化日期
    formatDate(date) {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    
    // 处理全部接收站更改
    handleAllStationsChange(checked) {
      if (checked) {
        this.stations.forEach(station => {
          station.checked = false
        })
      }
    },
    
    // 处理单个接收站更改
    handleStationChange() {
      const anyStationChecked = this.stations.some(s => s.checked)
      if (anyStationChecked) {
        this.allStationsSelected = false
      }
    },
    
    // 执行检索
    async performSearch(options = {}) {
      console.log('==================== 开始执行检索 ====================')

      let resetPage = true
      if (options && typeof options === 'object' && !Array.isArray(options)) {
        if (Object.prototype.hasOwnProperty.call(options, 'resetPage')) {
          resetPage = options.resetPage
        }
      }
      if (resetPage) {
        this.currentPage = 1
        this.pageInput = 1
      }
      
      // 同步 boundaryRef 中的边界数据到 this.Boundary（确保绘制完成的边界被正确读取）
      if (this.boundaryRef && this.boundaryRef.value !== this.Boundary) {
        this.$set(this, 'Boundary', this.boundaryRef.value)
      }
      
      // 确定使用的边界：优先使用自定义绘制的边界，如果没有则使用行政区边界
      let queryBoundary = null
      
      // 检查是否有自定义绘制的边界
      // 优先从 boundaryRef 读取（因为绘制完成时边界保存在这里）
      const currentBoundary = this.boundaryRef?.value || this.Boundary
      const hasCustomBoundary = currentBoundary && 
        (currentBoundary.source === 'box_draw' || 
         currentBoundary.source === 'polygon_draw' || 
         currentBoundary.type === 'drawn_box' || 
         currentBoundary.type === 'drawn_polygon')
      
      if (hasCustomBoundary && currentBoundary) {
        // 使用自定义绘制的边界（矩形或多边形）
        // 构建标准的 GeoJSON Polygon 格式
        let polygonGeometry = null
        
        // 尝试从 geometry.geom 中解析（如果是字符串）
        if (currentBoundary.geometry && currentBoundary.geometry.geom) {
          try {
            if (typeof currentBoundary.geometry.geom === 'string') {
              polygonGeometry = JSON.parse(currentBoundary.geometry.geom)
            } else {
              polygonGeometry = currentBoundary.geometry.geom
            }
          } catch (e) {
            console.error('解析 geometry.geom 失败:', e)
          }
        }
        
        // 如果 geometry.geom 解析失败，尝试从 coordinates 中构建
        if (!polygonGeometry && currentBoundary.coordinates) {
          try {
            let coords = currentBoundary.coordinates
            if (typeof coords === 'string') {
              coords = JSON.parse(coords)
            }
            polygonGeometry = {
              type: 'Polygon',
              coordinates: coords
            }
          } catch (e) {
            console.error('解析 coordinates 失败:', e)
          }
        }
        
        // 如果仍然没有有效的 polygon 数据，记录警告
        if (!polygonGeometry) {
          console.warn('无法从边界数据中提取 Polygon 格式:', currentBoundary)
        }
        
        // queryBoundary 应该是标准的 GeoJSON Polygon 格式
        queryBoundary = polygonGeometry || null
        
        console.log('使用自定义绘制的边界 (Polygon格式):', queryBoundary)
      } else if (this.regionBoundary) {
        // 使用行政区边界
        // 确保行政区边界也是标准的 GeoJSON Polygon 格式
        let polygonGeometry = null
        
        if (this.regionBoundary.geometry) {
          // 如果 geometry 是字符串，尝试解析
          if (typeof this.regionBoundary.geometry === 'string') {
            try {
              polygonGeometry = JSON.parse(this.regionBoundary.geometry)
            } catch (e) {
              console.error('解析行政区边界 geometry 失败:', e)
            }
          } else if (this.regionBoundary.geometry.type) {
            // 如果已经是对象，直接使用
            polygonGeometry = this.regionBoundary.geometry
          }
          
          // 如果 geometry 是 FeatureCollection，提取第一个 Feature 的 geometry
          if (polygonGeometry && polygonGeometry.type === 'FeatureCollection') {
            if (polygonGeometry.features && polygonGeometry.features.length > 0) {
              polygonGeometry = polygonGeometry.features[0].geometry
            }
          }
          
          // 如果 geometry 是 MultiPolygon，转换为 Polygon（取第一个）
          if (polygonGeometry && polygonGeometry.type === 'MultiPolygon') {
            if (polygonGeometry.coordinates && polygonGeometry.coordinates.length > 0) {
              polygonGeometry = {
                type: 'Polygon',
                coordinates: polygonGeometry.coordinates[0]
              }
            }
          }
        }
        
        // queryBoundary 应该是标准的 GeoJSON Polygon 格式
        queryBoundary = polygonGeometry || null
        
        console.log('使用行政区边界 (Polygon格式):', queryBoundary)
      } else {
        console.log('未选择边界（将使用其他查询条件）')
        queryBoundary = null
      }
      
      // 验证查询参数（传入实际使用的边界）
      const validation = validateSearchParams(
        this.timeRange, 
        queryBoundary || this.Boundary || this.regionBoundary
      )
      if (!validation.isValid) {
        validation.errors.forEach(error => {
          this.$message.warning(error)
        })
        return
      }
      
      // 构建查询参数（使用 mapUtils 的 buildSearchParams，传入实际使用的边界）
      // 返回 GeoJSON Feature 格式
      
      // 如果有 jobId，清空其他筛选条件，只用 jobId 查询
      const hasJobId = this.searchParams.jobId && this.searchParams.jobId.trim() !== ''
      
      const params = buildSearchParams(
        hasJobId ? { dateRange: [] } : this.timeRange, // 有 jobId 时清空时间范围
        {
          jobId: hasJobId ? this.searchParams.jobId : undefined, // 传递 jobId
          satellite: hasJobId ? undefined : this.searchParams.satellite, // 有 jobId 时清空卫星
          payload: hasJobId ? undefined : this.searchParams.payload, // 有 jobId 时清空载荷
          level: hasJobId ? undefined : this.searchParams.level, // 有 jobId 时清空级别
          minLongitude: hasJobId ? undefined : this.searchParams.minLongitude,
          maxLongitude: hasJobId ? undefined : this.searchParams.maxLongitude,
          minLatitude: hasJobId ? undefined : this.searchParams.minLatitude,
          maxLatitude: hasJobId ? undefined : this.searchParams.maxLatitude
        },
        hasJobId ? null : queryBoundary, // 有 jobId 时清空边界
        {
          current: this.currentPage,
          size: this.pageSize
        }
      )
      params.currentPage = this.currentPage
      params.pageSize = this.pageSize
      if (params.properties) {
        params.properties.currentPage = this.currentPage
        params.properties.pageSize = this.pageSize
      }
      
      // 添加选中的接收站（添加到 properties 中）
      if (!this.allStationsSelected) {
        params.properties.stations = this.stations
          .filter(s => s.checked)
          .map(s => s.value)
      }
      
      console.log('查询参数:', params)
      // 启用快速模式，后端可减少全表遍历和总数统计
      params.fastMode = true
     
      // 显示加载状态
      this.loading.search = true
      
      try {
        // 调用后端API
        const response = await searchData(params)
        
        console.log('==================== API响应 ====================')
        console.log('完整响应:', response)
        console.log('响应数据:', response.data)
        
        if (response.data.code === 200) {
          // 修复数据结构：后端返回的是 {data: {records: [...], total: 10}}
          const responseData = response.data.data || {}
          console.log('响应数据结构:', responseData)
          
          // 适配后端返回的分页数据结构
          const records = Array.isArray(responseData.records)
            ? responseData.records
            : (Array.isArray(responseData.data) ? responseData.data : [])
          this.statisticsData = records
          const totalVal = responseData.total !== undefined && responseData.total !== null
            ? Number(responseData.total)
            : records.length
          this.totalRecords = Number.isNaN(totalVal) ? records.length : totalVal
          this.pageInput = this.currentPage
          
          console.log('处理后的统计数据:', this.statisticsData)
          console.log('数据总数:', this.totalRecords)
          
          // 输出前3条记录的详细信息，用于调试
          if (this.statisticsData && this.statisticsData.length > 0) {
            console.log('========== 前3条记录详情 ==========')
            for (let i = 0; i < Math.min(3, this.statisticsData.length); i++) {
              const item = this.statisticsData[i]
              console.log(`记录 ${i + 1}:`, {
                satellite: item.satellite,
                attribute: item.attribute,
                filename: item.filename,
                fileSize: item.fileSize,
                timeRange: item.timeRange
              })
            }
            console.log('====================================')
          }
          
          // 在地图上显示数据轮廓（使用 mapUtils 的 displayAllResultBoundaries）
          if (this.statisticsData && this.statisticsData.length > 0) {
            displayAllResultBoundaries(
              this.map,
              this.statisticsData,
              this.resultBoundaries,
              (resultId, cubeData) => {
                // 立方体选择回调
                this.selectedDataItem = cubeData
                this.resultTab = 'details'
              }
            )
          }
          
          // 仅在重新检索时提示，翻页不重复提示
          if (resetPage) {
            if (this.totalRecords > 0) {
              this.$message.success(`查询成功，共找到 ${this.totalRecords} 条记录`)
              // 延迟切换视图，避免消息被遮挡
              setTimeout(() => {
                this.activeTab = 'result'
                this.resultTab = 'statistics'
                this.selectedDataItem = null
              }, 1500)
            } else {
              this.$message.warning('未找到符合条件的数据')
              // 无数据时不切换视图
            }
          } else {
            // 翻页时：不显示消息，直接切换到结果视图
            this.activeTab = 'result'
            this.resultTab = 'statistics'
          }
        } else {
          this.$message.error(response.data.message || '检索失败')
        }
      } catch (error) {
        console.error('检索失败:', error)
        this.$message.error('检索失败：' + (error.message || '网络错误'))
        
        // 清空统计数据
        this.statisticsData = []
        
        // 清除结果边界
        clearAllResultBoundaries(this.map, this.resultBoundaries)
      } finally {
        this.loading.search = false
      }
    },
    
    // 重置筛选条件
    resetFilters() {
      const weekRange = createDefaultWeekRange()
      this.defaultWeekRange = weekRange
      this.searchParams = {
        // jobId: '', // JobID功能已取消
        satellite: 'GF01',
        payload: 'PAN',
        level: 'L2a',
        country: '',
        province: '',
        city: '',
        district: '',
        minLongitude: -180,
        maxLongitude: 180,
        minLatitude: -90,
        maxLatitude: 90,
        startDate: weekRange[0],
        endDate: weekRange[1],
      }
      this.regionForm = {
        regionName: '',
        country: '100000',
        province: '',
        city: '',
        district: '',
        currentLevel: null,
        currentCode: null,
        currentName: null,
        currentType: null
      }
      this.timeRange.dateRange = [...weekRange]
      this.timePreset = ''
      this.handleDateRangeChange(this.timeRange.dateRange)
      this.allStationsSelected = true
      this.stations.forEach(station => {
        station.checked = false
      })
      
      // 清除边界和结果
      if (this.clearSelectionHandler) {
        this.clearSelectionHandler()
      }
      clearAllResultBoundaries(this.map, this.resultBoundaries)
      
      // 清空边界数据
      if (this.boundaryRef) {
        this.boundaryRef.value = null
      }
      this.$set(this, 'Boundary', null)
      this.regionBoundary = null
      
      // 清空结果数据
      this.statisticsData = []
      
      this.$message.info('已重置所有筛选条件')
    },
    
    // 跳转到指定页
    goToPage(page) {
      if (this.totalPages === 0) {
        return
      }
      if (page >= 1 && page <= this.totalPages && page !== this.currentPage) {
        this.currentPage = page
        this.pageInput = page
        this.performSearch({ resetPage: false })
      }
    },
    
    // 跳转页面
    jumpToPage() {
      if (this.pageInput >= 1 && this.pageInput <= this.totalPages) {
        if (this.pageInput !== this.currentPage) {
          this.currentPage = this.pageInput
          this.performSearch({ resetPage: false })
        }
      } else {
        this.$message.warning(`请输入有效的页码（1-${this.totalPages}）`)
        this.pageInput = this.currentPage
      }
    },
    
    // 刷新数据
    async refreshData() {
      if (this.statisticsData.length === 0 && this.totalRecords === 0) {
        this.$message.info('暂无检索结果可刷新，请先执行检索')
        return
      }
      console.log('刷新数据...')
      await this.performSearch({ resetPage: false })
      // performSearch内部会更新totalRecords
      this.$message.success(`刷新完成，共 ${this.totalRecords} 条记录`)
    },
    
    // 保存日志 - 通过后端API保存
    saveLog() {
      if (!this.statisticsData || this.statisticsData.length === 0) {
        this.$message.warning('没有检索结果，无法保存日志')
        return
      }
      
      const logData = {
        searchParams: this.searchParams,
        resultCount: this.statisticsData.length,
        timestamp: new Date().toISOString(),
        statistics: {
          totalCount: this.statisticsData.length,
          satellites: [...new Set(this.statisticsData.map(item => item.satellite))],
          levels: [...new Set(this.statisticsData.map(item => item.attribute))]
        }
      }
      
      console.log('保存检索日志:', logData)
      
      saveSearchLog(logData)
        .then(response => {
          if (response.data.code === 200) {
            this.$message.success('日志已保存')
          } else {
            this.$message.error(response.data.message || '保存日志失败')
          }
        })
        .catch(error => {
          console.error('保存日志失败:', error)
          this.$message.error('保存日志失败：' + (error.message || '网络错误'))
        })
    },
    
    // 获取预览图片
    getPreviewImage(item) {
      if (!item) {
        return this.defaultPreviewImage
      }
      
      // 优先级: browse.jpg > thumb.jpg（从filepath生成）> 默认图片
      if (item.browseImage) {
        return item.browseImage
      } else if (item.thumbImage) {
        return item.thumbImage
      } else if (item.filepath) {
        // 从filepath生成thumb.jpg的URL
        try {
          const thumbUrl = window.gobalUrl?.thumb_url || ''
          if (thumbUrl) {
            // 将filepath的后缀替换成thumb.jpg
            // 例如: xxxx.tif -> xxx.thumb.jpg
            let filepath = item.filepath
            // 获取文件扩展名的位置
            const lastDotIndex = filepath.lastIndexOf('.')
            if (lastDotIndex > 0) {
              // 替换后缀为 .thumb.jpg
              filepath = filepath.substring(0, lastDotIndex) + '.thumb.jpg'
            } else {
              // 如果没有扩展名，直接添加 .thumb.jpg
              filepath = filepath + '.thumb.jpg'
            }
            // 拼接完整URL，确保路径分隔符正确
            // 如果filepath不是以/开头，需要添加/
            const separator = filepath.startsWith('/') ? '' : '/'
            const fullUrl = thumbUrl + separator + filepath
            console.log('【预览图片URL拼接】', {
              '原始filepath': item.filepath,
              '替换后的filepath': filepath,
              'thumb_url': thumbUrl,
              '路径分隔符': separator,
              '最终完整URL': fullUrl
            })
            return fullUrl
          }
        } catch (error) {
          console.error('生成thumb.jpg URL失败:', error)
        }
      }
      
      return this.defaultPreviewImage
    },
    
    // 处理用户命令
    handleUserCommand(command) {
      switch(command) {
        case 'home':
          this.$router.push('/home')
          break
        case 'profile':
          this.$message.info('个人信息功能开发中...')
          break
        case 'settings':
          this.$message.info('系统设置功能开发中...')
          break
        case 'logout':
          this.$confirm('确定要退出登录吗？', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {
            // 清除token和用户信息
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            this.$message.success('已退出登录')
            this.$router.push('/login')
          })
          break
      }
    },
    
    
    // 查看数据详情 - 从后端获取完整详情
    viewDataDetails(item) {
      console.log('========== 查看数据详情 ==========')
      console.log('完整数据项:', JSON.parse(JSON.stringify(item)))
      console.log('filepath字段:', item.filepath)
      console.log('filename字段:', item.filename)
      console.log('browseImage字段:', item.browseImage)
      console.log('thumbImage字段:', item.thumbImage)
      
      // 先使用当前数据项（快速显示）
      this.selectedDataItem = item
      
      // 切换到详细选项卡
      this.resultTab = 'details'
      
      // 如果存在filepath，立即生成并打印预览URL
      if (item && item.filepath) {
        const thumbUrl = window.gobalUrl?.thumb_url || ''
        if (thumbUrl) {
          let filepath = item.filepath
          const lastDotIndex = filepath.lastIndexOf('.')
          if (lastDotIndex > 0) {
            filepath = filepath.substring(0, lastDotIndex) + '.thumb.jpg'
          } else {
            filepath = filepath + '.thumb.jpg'
          }
          const separator = filepath.startsWith('/') ? '' : '/'
          const fullUrl = thumbUrl + separator + filepath
          console.log('生成的预览图片URL:', fullUrl)
        }
      }
      console.log('================================')
      
      // 从后端API获取完整的详情数据
    //   if (item && item.jobid) {
    //     request.get(`/data/detail/${item.jobid}`)
    //       .then(response => {
    //         if (response.data.code === 200 && response.data.data) {
    //           // 合并后端返回的完整详情数据
    //           this.selectedDataItem = {
    //             ...item,
    //             ...response.data.data
    //           }
    //           console.log('详情数据已从后端加载:', this.selectedDataItem)
    //         }
    //       })
    //       .catch(error => {
    //         console.error('获取详情失败:', error)
    //         // 如果后端详情获取失败，仍使用当前项（不显示错误，避免干扰用户体验）
    //       })
    //   }
    },

    handlePageSizeChange(value) {
      const newSize = Number(value)
      if (!value || Number.isNaN(newSize) || newSize <= 0) {
        return
      }
      if (this.pageSize !== newSize) {
        this.pageSize = newSize
      }
      this.currentPage = 1
      this.pageInput = 1
      if (this.statisticsData.length === 0 && this.totalRecords === 0) {
        return
      }
      this.performSearch({ resetPage: false })
    },

    initializeDefaultSelections() {
      if (this.satelliteOptions.length > 0) {
        this.searchParams.satellite = this.satelliteOptions[0].dictValue
      }
      if (this.payloadOptions.length > 0) {
        this.searchParams.payload = this.payloadOptions[0].dictValue
      }
      if (this.levelOptions.length > 0) {
        this.searchParams.level = this.levelOptions[0].dictValue
      }
    },

    // 格式化字段标签（将下划线命名转换为中文）
    formatFieldLabel(key) {
      const labelMap = {
        'dataid': '数据ID',
        'jobid': '任务ID',
        'taskid': '任务编号',
        'filename': '文件名',
        'filepath': '文件路径',
        'filesize': '文件大小(字节)',
        'satellite': '卫星',
        'attribute': '属性',
        'level': '级别',
        'payload': '载荷',
        'orbits': '轨道数',
        'timeRange': '时间范围',
        'timerange': '时间范围',
        'submitdate': '提交时间',
        'finishdate': '完成时间',
        'imagebegintime': '影像开始时间',
        'imageendtime': '影像结束时间',
        'archivetime': '归档时间',
        'scenecenterlat': '场景中心纬度',
        'scenecenterlong': '场景中心经度',
        'upperleftlat': '左上角纬度',
        'upperleftlong': '左上角经度',
        'upperrightlat': '右上角纬度',
        'upperrightlong': '右上角经度',
        'lowerleftlat': '左下角纬度',
        'lowerleftlong': '左下角经度',
        'lowerrightlat': '右下角纬度',
        'lowerrightlong': '右下角经度',
        'orgid': '组织ID',
        'jobdescription': '任务描述',
        'processtype': '处理类型',
        'status': '状态',
        'tablename': '表名',
        'boundary_geojson': '边界GeoJSON',
        'browseImage': '浏览图片',
        'thumbImage': '缩略图',
        'defaultImage': '默认图片',
        'geometry': '几何信息',
        'count': '计数',
        'fileSize': '文件大小(GB)'
      }
      return labelMap[key] || key
    },

    // 格式化字段值
    formatFieldValue(value) {
      if (value === null || value === undefined) {
        return '无'
      }
      if (typeof value === 'object') {
        // 如果是对象，转换为JSON字符串（但限制长度）
        try {
          const jsonStr = JSON.stringify(value)
          if (jsonStr.length > 200) {
            return jsonStr.substring(0, 200) + '...'
          }
          return jsonStr
        } catch (e) {
          return String(value)
        }
      }
      if (typeof value === 'boolean') {
        return value ? '是' : '否'
      }
      return String(value)
    }
  },
  
  watch: {
    currentPage(newVal) {
      this.pageInput = newVal
    }
  },
  
  beforeDestroy() {
    // 清理地图和边界
    if (this.map) {
      clearAllBoundaries(this.map, this.regionForm)
      clearAllResultBoundaries(this.map, this.resultBoundaries)
    }
  }
}
</script>

<style scoped>
/* 整体容器 */
.data-search-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f3f4f6;
}

/* 顶部导航栏 */
.top-navbar {
  background: linear-gradient(135deg, #1e40af 0%, #1e3a8a 100%);
  height: 68px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  position: relative;
  z-index: 100;
}

.nav-container {
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 56px;
}

.system-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 19px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 0.5px;
}

.system-title i {
  font-size: 24px;
  color: #60a5fa;
}

.nav-links {
  display: flex;
  gap: 6px;
}

.nav-link {
  padding: 10px 24px;
  color: rgba(255, 255, 255, 0.85);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.nav-link:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #ffffff;
}

.nav-link.active {
  background: rgba(255, 255, 255, 0.25);
  color: #ffffff;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-dropdown {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.25);
  border-radius: 8px;
  color: #ffffff;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.4);
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.user-info i.fas {
  font-size: 18px;
}

.user-info i.el-icon-arrow-down {
  font-size: 12px;
  margin-left: 2px;
}

/* 主内容区 */
.main-content {
  display: flex;
  height: calc(100vh - 68px);
  overflow: hidden;
}

/* 左侧面板 */
.left-panel {
  width: 30%;
  background: white;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #e5e7eb;
}

.tabs-header {
  display: flex;
  border-bottom: 2px solid #e5e7eb;
  background: white;
}

.tab-item {
  flex: 1;
  padding: 14px 20px;
  text-align: center;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: #6b7280;
  transition: all 0.2s;
  border-bottom: 3px solid transparent;
}

.tab-item:hover {
  background: #f9fafb;
  color: #374151;
}

.tab-item.tab-active {
  color: #2563eb;
  border-bottom-color: #2563eb;
  background: white;
}

/* 查询视图 */
.query-view {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.query-form {
  max-width: 100%;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 8px;
}

.field-tip {
  margin-top: 8px;
  padding: 8px 12px;
  border-radius: 4px;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.field-tip.warning {
  background-color: #fef3c7;
  border: 1px solid #fbbf24;
  color: #92400e;
}

.field-tip.warning i {
  color: #f59e0b;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 12px;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.form-col {
  margin-bottom: 12px;
}

.range-input {
  display: flex;
  align-items: center;
  gap: 8px;
}

.range-input label {
  min-width: 40px;
  margin-bottom: 0;
}

.range-separator {
  font-size: 13px;
  color: #6b7280;
  padding: 0 4px;
}

.time-range-container {
  width: 100%;
}

.date-range {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 10px;
}

.time-presets {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 10px;
}

.station-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 24px;
}

.action-buttons .el-button {
  min-width: 100px;
}

/* 结果视图 */
.result-view {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.result-tabs {
  display: flex;
  align-items: center;
  border-bottom: 1px solid #e5e7eb;
  padding: 12px 20px;
  background: white;
}

.result-tab-btn {
  padding: 8px 16px;
  background: none;
  border: none;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  color: #6b7280;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
}

.result-tab-btn:hover {
  color: #374151;
}

.result-tab-btn.active {
  color: #2563eb;
  border-bottom-color: #2563eb;
}

.save-log-btn {
  margin-left: auto;
  background: #2563eb;
  color: white;
  border: none;
  padding: 6px 14px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.2s;
}

.save-log-btn:hover {
  background: #1d4ed8;
}

.statistics-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

.statistics-table {
  font-size: 13px;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #e5e7eb;
}

.page-size-select {
  width: 80px;
}

.pagination-buttons {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.pagination-btn {
  padding: 6px 12px;
  border: 1px solid #d1d5db;
  background: white;
  color: #374151;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
}

.pagination-btn:hover:not(:disabled) {
  background: #f3f4f6;
  border-color: #9ca3af;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-input-group {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #6b7280;
}

.page-input {
  width: 50px;
  padding: 4px 8px;
  border: 1px solid #d1d5db;
  border-radius: 4px;
  text-align: center;
  font-size: 13px;
}

.page-info {
  font-size: 13px;
  color: #6b7280;
}

.refresh-btn {
  padding: 6px 10px;
  border: 1px solid #d1d5db;
  background: white;
  color: #374151;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.refresh-btn:hover {
  background: #f3f4f6;
  border-color: #9ca3af;
}

.details-content {
  padding: 20px;
}

.detail-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.detail-image {
  width: 100%;
  margin-bottom: 16px;
}

.detail-image img {
  width: 100%;
  height: auto;
  border-radius: 6px;
}

.detail-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-row {
  display: flex;
  gap: 12px;
  font-size: 14px;
}

.detail-label {
  font-weight: 500;
  color: #6b7280;
  min-width: 60px;
}

.detail-value {
  color: #1f2937;
}

.no-selection {
  text-align: center;
  color: #9ca3af;
  font-size: 14px;
  padding: 40px 20px;
}

/* 右侧地图面板 */
.right-panel {
  width: 70%;
  position: relative;
  background: #f3f4f6;
}

.map-container {
  width: 100%;
  height: 100%;
  cursor: default;
  transition: cursor 0.2s;
}

/* 绘制模式下的鼠标样式 */
.map-container.drawing-rectangle {
  /* 使用自定义的蓝色圆点光标 */
  cursor: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"><circle cx="12" cy="12" r="6" fill="%233b82f6" stroke="white" stroke-width="2"/><line x1="12" y1="4" x2="12" y2="20" stroke="%233b82f6" stroke-width="1"/><line x1="4" y1="12" x2="20" y2="12" stroke="%233b82f6" stroke-width="1"/></svg>') 12 12, crosshair;
}

.map-container.drawing-polygon {
  /* 使用自定义的蓝色圆点光标 */
  cursor: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"><circle cx="12" cy="12" r="6" fill="%233b82f6" stroke="white" stroke-width="2"/><line x1="12" y1="4" x2="12" y2="20" stroke="%233b82f6" stroke-width="1"/><line x1="4" y1="12" x2="20" y2="12" stroke="%233b82f6" stroke-width="1"/></svg>') 12 12, crosshair;
}

/* 其他可选的光标样式（取消注释使用）：

1. 标准十字光标：
   cursor: crosshair;

2. 简单圆点：
   cursor: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16"><circle cx="8" cy="8" r="5" fill="%233b82f6" stroke="white" stroke-width="2"/></svg>') 8 8, crosshair;

3. 加号光标：
   cursor: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20"><line x1="10" y1="2" x2="10" y2="18" stroke="%233b82f6" stroke-width="2"/><line x1="2" y1="10" x2="18" y2="10" stroke="%233b82f6" stroke-width="2"/></svg>') 10 10, crosshair;

4. 方框光标：
   cursor: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20"><rect x="5" y="5" width="10" height="10" fill="none" stroke="%233b82f6" stroke-width="2"/></svg>') 10 10, crosshair;

5. 带中心点的十字：
   cursor: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24"><line x1="12" y1="0" x2="12" y2="24" stroke="%23999" stroke-width="1"/><line x1="0" y1="12" x2="24" y2="12" stroke="%23999" stroke-width="1"/><circle cx="12" cy="12" r="3" fill="%233b82f6"/></svg>') 12 12, crosshair;
*/

/* 地图绘制工具 */
.map-tools-overlay {
  position: absolute;
  top: 20px;
  left: 20px;
  display: flex;
  gap: 10px;
  z-index: 1000;
}

.map-tool-btn {
  width: 40px;
  height: 40px;
  background: white;
  border: 2px solid #2563eb;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  color: #2563eb;
}

.map-tool-btn:hover {
  background: #2563eb;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.map-tool-btn.active {
  background: #2563eb;
  color: white;
  border-color: #1d4ed8;
}

.map-tool-btn i {
  font-size: 16px;
}

/* Element UI 样式覆盖 */
.el-input,
.el-select,
.el-input-number,
.el-date-picker {
  width: 100%;
}

.el-input-number {
  width: 100%;
}

.el-checkbox {
  font-size: 13px;
}

.el-radio {
  font-size: 13px;
}

/* 滚动条样式 */
.query-view::-webkit-scrollbar,
.result-view::-webkit-scrollbar {
  width: 6px;
}

.query-view::-webkit-scrollbar-thumb,
.result-view::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 3px;
}

.query-view::-webkit-scrollbar-thumb:hover,
.result-view::-webkit-scrollbar-thumb:hover {
  background: #9ca3af;
}
</style>
