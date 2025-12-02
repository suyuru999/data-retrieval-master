<template>
  <div class="statistics-container">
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
      <!-- 顶部统计概览 - 三部分在一行 -->
      <el-row :gutter="20" class="overview-row">
        <!-- 任务统计概览柱状图 -->
        <el-col :xs="24" :sm="24" :md="8" :lg="8">
          <div class="stat-card task-card">
            <div class="card-header">
              <div class="card-icon task-icon">
                <i class="fas fa-tasks"></i>
              </div>
              <div class="card-title">
                <h3>任务统计概览</h3>
                <p>实时任务状态监控</p>
              </div>
            </div>
            <div class="chart-container">
              <div ref="taskOverviewChart" class="chart"></div>
            </div>
          </div>
        </el-col>

        <!-- 数据量统计柱状图 -->
        <el-col :xs="24" :sm="24" :md="8" :lg="8">
          <div class="stat-card data-card">
            <div class="card-header">
              <div class="card-icon data-icon">
                <i class="fas fa-database"></i>
              </div>
              <div class="card-title">
                <h3>数据量统计</h3>
                <p>多维度数据监控</p>
              </div>
            </div>
            <div class="chart-container">
              <div ref="dataOverviewChart" class="chart"></div>
            </div>
          </div>
        </el-col>

        <!-- 传感器类型分类展示 -->
        <el-col :xs="24" :sm="24" :md="8" :lg="8">
          <div class="stat-card sensor-card">
            <div class="card-header">
              <div class="card-icon sensor-icon">
                <i class="fas fa-satellite"></i>
              </div>
              <div class="card-title">
                <h3>传感器类型</h3>
                <p>多源数据分类</p>
              </div>
            </div>
            <div class="sensor-grid">
              <!-- 可见光 -->
              <div
                class="sensor-item visible"
                :class="{ 'no-data': !sensorTypes.visible || !sensorTypes.visible.items || !sensorTypes.visible.items.length }"
              >
                <div class="sensor-header">
                  <i class="fas fa-eye"></i>
                  <span>可见光</span>
                  <span class="sensor-percent" v-if="sensorTypes.visible">
                    {{ formatPercent(sensorTypes.visible.percent) }}
                  </span>
                </div>
                <div class="sensor-value-list">
                  <el-select
                    v-if="sensorTypes.visible && sensorTypes.visible.items && sensorTypes.visible.items.length"
                    v-model="visibleSensorSelected"
                    size="mini"
                    style="width: 100%;"
                    placeholder="选择传感器类型"
                  >
                    <el-option
                      v-for="item in sensorTypes.visible.items"
                      :key="item.sensor"
                      :label="`${item.sensor}（${formatPercent(item.percent)}）`"
                      :value="item.sensor"
                    />
                  </el-select>
                  <div v-else class="sensor-empty">暂无数据</div>
                </div>
              </div>

              <!-- 高光谱 -->
              <div
                class="sensor-item hyperspectral"
                :class="{ 'no-data': !sensorTypes.hyperspectral || !sensorTypes.hyperspectral.items || !sensorTypes.hyperspectral.items.length }"
              >
                <div class="sensor-header">
                  <i class="fas fa-chart-line"></i>
                  <span>高光谱</span>
                  <span class="sensor-percent" v-if="sensorTypes.hyperspectral">
                    {{ formatPercent(sensorTypes.hyperspectral.percent) }}
                  </span>
                </div>
                <div class="sensor-value-list">
                  <el-select
                    v-if="sensorTypes.hyperspectral && sensorTypes.hyperspectral.items && sensorTypes.hyperspectral.items.length"
                    v-model="hyperspectralSensorSelected"
                    size="mini"
                    style="width: 100%;"
                    placeholder="选择传感器类型"
                  >
                    <el-option
                      v-for="item in sensorTypes.hyperspectral.items"
                      :key="item.sensor"
                      :label="`${item.sensor}（${formatPercent(item.percent)}）`"
                      :value="item.sensor"
                    />
                  </el-select>
                  <div v-else class="sensor-empty">暂无数据</div>
                </div>
              </div>

              <!-- 雷达 -->
              <div
                class="sensor-item radar"
                :class="{ 'no-data': !sensorTypes.radar || !sensorTypes.radar.items || !sensorTypes.radar.items.length }"
              >
                <div class="sensor-header">
                  <i class="fas fa-broadcast-tower"></i>
                  <span>雷达</span>
                  <span class="sensor-percent" v-if="sensorTypes.radar">
                    {{ formatPercent(sensorTypes.radar.percent) }}
                  </span>
                </div>
                <div class="sensor-value-list">
                  <el-select
                    v-if="sensorTypes.radar && sensorTypes.radar.items && sensorTypes.radar.items.length"
                    v-model="radarSensorSelected"
                    size="mini"
                    style="width: 100%;"
                    placeholder="选择传感器类型"
                  >
                    <el-option
                      v-for="item in sensorTypes.radar.items"
                      :key="item.sensor"
                      :label="`${item.sensor}（${formatPercent(item.percent)}）`"
                      :value="item.sensor"
                    />
                  </el-select>
                  <div v-else class="sensor-empty">暂无数据</div>
                </div>
              </div>

              <!-- 其他 -->
              <div
                class="sensor-item other"
                :class="{ 'no-data': !sensorTypes.other || !sensorTypes.other.items || !sensorTypes.other.items.length }"
              >
                <div class="sensor-header">
                  <i class="fas fa-cogs"></i>
                  <span>其他</span>
                  <span class="sensor-percent" v-if="sensorTypes.other">
                    {{ formatPercent(sensorTypes.other.percent) }}
                  </span>
                </div>
                <div class="sensor-value-list">
                  <!-- 其他类型较多时使用下拉框，避免占用过多空间 -->
                  <el-select
                    v-if="sensorTypes.other && sensorTypes.other.items && sensorTypes.other.items.length"
                    v-model="otherSensorSelected"
                    size="mini"
                    style="width: 100%;"
                    placeholder="选择传感器类型"
                  >
                    <el-option
                      v-for="item in sensorTypes.other.items"
                      :key="item.sensor"
                      :label="`${item.sensor}（${formatPercent(item.percent)}）`"
                      :value="item.sensor"
                    />
                  </el-select>
                  <div v-else class="sensor-empty">暂无数据</div>
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 趋势图表区域 - 左右布局 -->
      <el-row :gutter="20" class="trend-row">
        <!-- 左侧：数据变化趋势图表 -->
        <el-col :xs="24" :sm="24" :md="12" :lg="12">
          <el-card class="trend-card">
            <div slot="header" class="card-header-inline">
              <span>数据变化趋势</span>
              <div class="header-controls">
                <el-select v-model="dataType" size="small" style="width: 150px; margin-right: 10px;">
                  <el-option label="原始数据变化" value="raw"></el-option>
                  <el-option label="解压缩数据变化" value="decompressed"></el-option>
                  <el-option label="条带数据变化" value="strip"></el-option>
                  <el-option label="L1数据变化" value="l1"></el-option>
                  <el-option label="L2数据变化" value="l2"></el-option>
                </el-select>
                <el-radio-group v-model="dataInterval" size="small" @change="handleDataIntervalChange">
                  <el-radio-button label="monthly">按月</el-radio-button>
                  <el-radio-button label="yearly">按年</el-radio-button>
                </el-radio-group>
              </div>
            </div>
            <div class="year-selector" v-if="dataInterval === 'monthly'">
              <el-select v-model="dataYear" size="small" style="width: 120px;" @change="loadDataTrend">
                <el-option v-for="y in years" :key="y" :label="y + '年'" :value="y"></el-option>
              </el-select>
            </div>
            <div class="year-range-selector" v-else>
              <el-select v-model="dataStartYear" size="small" style="width: 120px;" @change="loadDataTrend">
                <el-option v-for="y in years" :key="y" :label="y + '年'" :value="y"></el-option>
              </el-select>
              <span style="margin: 0 10px;">至</span>
              <el-select v-model="dataEndYear" size="small" style="width: 120px;" @change="loadDataTrend">
                <el-option v-for="y in years" :key="y" :label="y + '年'" :value="y"></el-option>
              </el-select>
            </div>
            <div class="chart-container">
              <div ref="dataTrendChart" class="chart"></div>
            </div>
            <div class="today-change">
              <div class="change-info">
                <h4>今日变化量</h4>
                <p>{{ todayChangeDesc }}</p>
              </div>
              <div class="change-value">
                <div class="value">{{ todayChangeValue }}</div>
                <div class="percent">{{ todayChangePercent }}</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧：任务变化趋势图表 -->
        <el-col :xs="24" :sm="24" :md="12" :lg="12">
          <el-card class="trend-card">
            <div slot="header" class="card-header-inline">
              <span>任务变化趋势</span>
              <el-radio-group v-model="taskInterval" size="small" @change="handleTaskIntervalChange">
                <el-radio-button label="monthly">按月</el-radio-button>
                <el-radio-button label="yearly">按年</el-radio-button>
              </el-radio-group>
            </div>
            <div class="year-selector" v-if="taskInterval === 'monthly'">
              <el-select v-model="taskYear" size="small" style="width: 120px;" @change="loadTaskTrend">
                <el-option v-for="y in years" :key="y" :label="y + '年'" :value="y"></el-option>
              </el-select>
            </div>
            <div class="year-range-selector" v-else>
              <el-select v-model="taskStartYear" size="small" style="width: 120px;" @change="loadTaskTrend">
                <el-option v-for="y in years" :key="y" :label="y + '年'" :value="y"></el-option>
              </el-select>
              <span style="margin: 0 10px;">至</span>
              <el-select v-model="taskEndYear" size="small" style="width: 120px;" @change="loadTaskTrend">
                <el-option v-for="y in years" :key="y" :label="y + '年'" :value="y"></el-option>
              </el-select>
            </div>
            <div class="chart-container">
              <div ref="taskTrendChart" class="chart"></div>
            </div>
            <div class="today-change">
              <div class="change-info">
                <h4>今日变化量</h4>
                <p>{{ taskTodayChangeDesc }}</p>
              </div>
              <div class="change-value">
                <div class="value">{{ taskTodayChangeValue }}</div>
                <div class="percent">{{ taskTodayChangePercent }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'Statistics',
  data() {
    const currentYear = new Date().getFullYear()
    const years = []
    for (let i = currentYear; i >= 2019; i--) {
      years.push(i)
    }

    return {
      // 图表实例
      taskOverviewChart: null,
      dataOverviewChart: null,
      dataTrendChart: null,
      taskTrendChart: null,

      // 任务统计
      taskOverview: {
        total: 0,
        completed: 0,
        inProgress: 0,
        failed: 0
      },

      // 数据量统计
      dataOverview: {
        totalFiles: 0,        // 文件总数
        satelliteCount: 0,    // 卫星类型数
        sensorCount: 0,       // 传感器类型数（由 filename 中的产品级别段统计，如 L1A）
        dataSize: 0,          // 文件总大小（GB），由 filesize 汇总并换算
        satellites: [],       // 按卫星统计明细
        levels: []            // 按级别统计明细
      },

      // 传感器类型
      sensorTypes: {
        visible: { percent: 0, items: [] },
        hyperspectral: { percent: 0, items: [] },
        radar: { percent: 0, items: [] },
        other: { percent: 0, items: [] }
      },

      // 传感器类型下拉选中值
      visibleSensorSelected: '',
      hyperspectralSensorSelected: '',
      radarSensorSelected: '',
      otherSensorSelected: '',

      // 数据趋势
      dataType: 'raw',
      dataInterval: 'monthly',
      dataYear: currentYear,
      dataStartYear: 2019,
      dataEndYear: currentYear,
      years: years,

      // 任务趋势
      taskInterval: 'monthly',
      taskYear: currentYear,
      taskStartYear: 2019,
      taskEndYear: currentYear,

      // 今日变化量
      todayChangeDesc: '文件数较昨日变化 0 个',
      todayChangeValue: '+0',
      todayChangePercent: '+0%',
      taskTodayChangeDesc: '任务总量较昨日增长 0 个',
      taskTodayChangeValue: '+0',
      taskTodayChangePercent: '+0%',

      // 传感器类型 - “其他”分类当前选中的传感器（用于下拉框）
      otherSensorSelected: ''
    }
  },
  async mounted() {
    // 先保证图表实例初始化完成，再加载数据并渲染
    await this.initCharts()
    this.loadAllData()
  },
  beforeDestroy() {
    // 销毁图表实例
    if (this.taskOverviewChart) {
      this.taskOverviewChart.dispose()
    }
    if (this.dataOverviewChart) {
      this.dataOverviewChart.dispose()
    }
    if (this.dataTrendChart) {
      this.dataTrendChart.dispose()
    }
    if (this.taskTrendChart) {
      this.taskTrendChart.dispose()
    }
  },
  methods: {
    formatPercent(value) {
      if (value === null || value === undefined) return '0%'
      const num = Number(value)
      if (Number.isNaN(num)) return '0%'
      return num.toFixed(1).replace(/\.0$/, '') + '%'
    },
    initCharts() {
      // 初始化所有图表容器，返回 Promise，确保 mounted 中可以等待完成
      return new Promise(resolve => {
        this.$nextTick(() => {
          if (this.$refs.taskOverviewChart) {
            this.taskOverviewChart = echarts.init(this.$refs.taskOverviewChart)
          }
          if (this.$refs.dataOverviewChart) {
            this.dataOverviewChart = echarts.init(this.$refs.dataOverviewChart)
          }
          if (this.$refs.dataTrendChart) {
            this.dataTrendChart = echarts.init(this.$refs.dataTrendChart)
          }
          if (this.$refs.taskTrendChart) {
            this.taskTrendChart = echarts.init(this.$refs.taskTrendChart)
          }
          resolve()
        })
      })
    },
    async loadAllData() {
      await Promise.all([
        this.loadTaskOverview(),
        this.loadDataOverview(),
        this.loadSensorTypes(),
        this.loadDataTrend(),
        this.loadTaskTrend()
      ])
    },
    async loadTaskOverview() {
      try {
        const response = await this.$http.get('/ard/statistics/task-overview')
        const res = response.data || {}
        if (res.code === 200) {
          this.taskOverview = res.data || this.taskOverview
          this.updateTaskOverviewChart()
        }
      } catch (error) {
        console.error('加载任务统计概览失败', error)
      }
    },
    async loadDataOverview() {
      try {
        const response = await this.$http.get('/ard/statistics/data-overview')
        const res = response.data || {}
        if (res.code === 200) {
          this.dataOverview = res.data || this.dataOverview
          this.updateDataOverviewChart()
        }
      } catch (error) {
        console.error('加载数据量统计概览失败', error)
      }
    },
    async loadSensorTypes() {
      try {
        const response = await this.$http.get('/ard/statistics/sensor-types')
        const res = response.data || {}
        if (res.code === 200) {
          this.sensorTypes = res.data || this.sensorTypes
        }
      } catch (error) {
        console.error('加载传感器类型统计失败', error)
      }
    },
    async loadDataTrend() {
      try {
        const params = {
          dataType: this.dataType,
          interval: this.dataInterval
        }
        if (this.dataInterval === 'monthly') {
          params.year = this.dataYear
        } else {
          params.startYear = this.dataStartYear
          params.endYear = this.dataEndYear
        }

        const response = await this.$http.get('/ard/statistics/data-trend', { params })
        const res = response.data || {}
        if (res.code === 200) {
          this.updateDataTrendChart(res.data)
        }
      } catch (error) {
        console.error('加载数据变化趋势失败', error)
      }
    },
    async loadTaskTrend() {
      try {
        const params = {
          interval: this.taskInterval
        }
        if (this.taskInterval === 'monthly') {
          params.year = this.taskYear
        } else {
          params.startYear = this.taskStartYear
          params.endYear = this.taskEndYear
        }

        const response = await this.$http.get('/ard/statistics/task-trend', { params })
        const res = response.data || {}
        if (res.code === 200) {
          this.updateTaskTrendChart(res.data)
        }
      } catch (error) {
        console.error('加载任务变化趋势失败', error)
      }
    },
    updateTaskOverviewChart() {
      if (!this.taskOverviewChart) return

      const option = {
        grid: {
          left: '3%',
          right: '15%',
          top: '5%',
          bottom: '5%',
          containLabel: true
        },
        xAxis: {
          type: 'value',
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { show: false },
          splitLine: { show: false }
        },
        yAxis: {
          type: 'category',
          data: ['总任务', '已完成', '进行中', '失败'],
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: {
            color: '#1F2329',
            fontSize: 13,
            fontWeight: 'bold'
          }
        },
        series: [{
          name: '任务数量',
          type: 'bar',
          data: [
            { value: this.taskOverview.total, itemStyle: { color: '#165DFF' } },
            { value: this.taskOverview.completed, itemStyle: { color: '#52C41A' } },
            { value: this.taskOverview.inProgress, itemStyle: { color: '#36CFC9' } },
            { value: this.taskOverview.failed, itemStyle: { color: '#FAAD14' } }
          ],
          barWidth: '70%',
          itemStyle: {
            borderRadius: [0, 4, 4, 0]
          },
          label: {
            show: true,
            position: 'right',
            formatter: (params) => params.value + '个',
            fontSize: 12,
            fontWeight: 'bold',
            color: '#1F2329'
          }
        }],
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          formatter: (params) => {
            const data = params[0]
            return data.name + ': ' + data.value + ' 个'
          }
        }
      }

      this.taskOverviewChart.setOption(option)
    },
    updateDataOverviewChart() {
      if (!this.dataOverviewChart) return

      const option = {
        grid: {
          left: '3%',
          right: '15%',
          top: '5%',
          bottom: '5%',
          containLabel: true
        },
        xAxis: {
          type: 'value',
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { show: false },
          splitLine: { show: false }
        },
        yAxis: {
          type: 'category',
          // 指标：文件大小(GB) / 传感器类型数 / 卫星类型数 / 文件总数
          data: ['文件大小', '传感器类型数', '卫星类型数', '文件总数'],
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: {
            color: '#1F2329',
            fontSize: 13,
            fontWeight: 'bold'
          }
        },
        series: [{
          name: '数量',
          type: 'bar',
          data: [
            // 文件大小(GB)
            { value: this.dataOverview.dataSize, itemStyle: { color: '#6366F1' } },
            { value: this.dataOverview.sensorCount, itemStyle: { color: '#FF4D4F' } },
            { value: this.dataOverview.satelliteCount, itemStyle: { color: '#10B981' } },
            { value: this.dataOverview.totalFiles, itemStyle: { color: '#165DFF' } }
          ],
          barWidth: '70%',
          itemStyle: {
            borderRadius: [0, 4, 4, 0]
          },
          label: {
            show: true,
            position: 'right',
            formatter: (params) => params.value.toLocaleString(),
            fontSize: 12,
            fontWeight: 'bold',
            color: '#1F2329'
          }
        }],
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          formatter: (params) => {
            const data = params[0]
            // 文件大小使用 GB，其余为“个”
            if (data.name === '文件大小') {
              return data.name + ': ' + data.value.toLocaleString() + ' GB'
            }
            return data.name + ': ' + data.value.toLocaleString() + ' 个'
          }
        }
      }

      this.dataOverviewChart.setOption(option)
    },
    updateDataTrendChart(data) {
      if (!this.dataTrendChart || !data) return

      const option = {
        tooltip: {
          trigger: 'axis',
          backgroundColor: 'rgba(255, 255, 255, 0.95)',
          borderColor: '#E5E6EB',
          borderWidth: 1
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: data.labels || [],
          axisLine: { lineStyle: { color: '#E5E6EB' } }
        },
        yAxis: {
          type: 'value',
          axisLine: { lineStyle: { color: '#E5E6EB' } },
          splitLine: { lineStyle: { color: '#F5F5F5' } }
        },
        series: [{
          name: '文件数',
          type: 'line',
          data: data.data || [],
          smooth: true,
          lineStyle: { width: 3 },
          itemStyle: { borderWidth: 2 },
          areaStyle: {
            opacity: 0.1
          }
        }]
      }

      this.dataTrendChart.setOption(option)
    },
    updateTaskTrendChart(data) {
      if (!this.taskTrendChart || !data) return

      const datasets = data.datasets || {}
      const option = {
        tooltip: {
          trigger: 'axis',
          backgroundColor: 'rgba(255, 255, 255, 0.95)',
          borderColor: '#E5E6EB',
          borderWidth: 1
        },
        legend: {
          data: ['总任务数', '已完成', '进行中', '失败'],
          top: 10
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: data.labels || [],
          axisLine: { lineStyle: { color: '#E5E6EB' } }
        },
        yAxis: {
          type: 'value',
          axisLine: { lineStyle: { color: '#E5E6EB' } },
          splitLine: { lineStyle: { color: '#F5F5F5' } }
        },
        series: [
          {
            name: '总任务数',
            type: 'line',
            data: datasets.total || [],
            smooth: true,
            lineStyle: { width: 3, color: '#165DFF' },
            itemStyle: { color: '#165DFF' }
          },
          {
            name: '已完成',
            type: 'line',
            data: datasets.completed || [],
            smooth: true,
            lineStyle: { width: 3, color: '#52C41A' },
            itemStyle: { color: '#52C41A' }
          },
          {
            name: '进行中',
            type: 'line',
            data: datasets.inProgress || [],
            smooth: true,
            lineStyle: { width: 3, color: '#36CFC9' },
            itemStyle: { color: '#36CFC9' }
          },
          {
            name: '失败',
            type: 'line',
            data: datasets.failed || [],
            smooth: true,
            lineStyle: { width: 3, color: '#FAAD14' },
            itemStyle: { color: '#FAAD14' }
          }
        ]
      }

      this.taskTrendChart.setOption(option)
    },
    handleDataIntervalChange() {
      this.loadDataTrend()
    },
    handleTaskIntervalChange() {
      this.loadTaskTrend()
    },
    // 用户命令处理
    handleUserCommand(command) {
      switch(command) {
        case 'home':
          this.$router.push('/')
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
            this.$message.success('已退出登录')
            this.$router.push('/')
          })
          break
      }
    }
  },
  watch: {
    dataType() {
      this.loadDataTrend()
    }
  }
}
</script>

<style scoped lang="scss">
.statistics-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f3f4f6;

  .top-navbar {
    background: linear-gradient(135deg, #1e40af 0%, #1e3a8a 100%);
    height: 68px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    display: flex;
    align-items: center;
    position: relative;
    z-index: 100;

    .nav-container {
      width: 100%;
      max-width: 1400px;
      margin: 0 auto;
      padding: 0 32px;
      display: flex;
      justify-content: space-between;
      align-items: center;

      .nav-left {
        display: flex;
        align-items: center;
        gap: 56px;

        .system-title {
          display: flex;
          align-items: center;
          gap: 12px;
          font-size: 19px;
          font-weight: 700;
          color: #ffffff;
          letter-spacing: 0.5px;

          i {
            font-size: 24px;
            color: #60a5fa;
          }
        }

        .nav-links {
          display: flex;
          gap: 6px;

          .nav-link {
            padding: 10px 24px;
            color: rgba(255, 255, 255, 0.85);
            text-decoration: none;
            font-size: 14px;
            font-weight: 500;
            border-radius: 8px;
            transition: all 0.3s ease;

            &:hover {
              background: rgba(255, 255, 255, 0.15);
              color: #ffffff;
            }

            &.active {
              background: rgba(255, 255, 255, 0.25);
              color: #ffffff;
              font-weight: 600;
              box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
            }
          }
        }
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

        &:hover {
          background: rgba(255, 255, 255, 0.2);
          border-color: rgba(255, 255, 255, 0.4);
          transform: translateY(-1px);
          box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
        }

        i.fas {
          font-size: 18px;
        }

        i.el-icon-arrow-down {
          font-size: 12px;
          margin-left: 2px;
        }
      }
    }
  }

  .main-content {
    flex: 1;
    /* 尽量一屏展示完所有模块 */
    overflow: hidden;
    padding: 12px 20px;
    background: #f3f4f6;
  }

  .overview-row {
    margin-bottom: 12px;
  }

  .stat-card {
    background: white;
    border-radius: 12px;
    padding: 16px 18px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    transition: all 0.3s;
    height: 100%;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    &.task-card {
      border-left: 4px solid #3b82f6;
    }

    &.data-card {
      border-left: 4px solid #10b981;
    }

    &.sensor-card {
      border-left: 4px solid #8b5cf6;
    }

    .card-header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 20px;

      .card-icon {
        width: 40px;
        height: 40px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);

        i {
          color: white;
          font-size: 18px;
        }

        &.task-icon {
          background: linear-gradient(to bottom right, #3b82f6, #2563eb);
        }

        &.data-icon {
          background: linear-gradient(to bottom right, #10b981, #059669);
        }

        &.sensor-icon {
          background: linear-gradient(to bottom right, #8b5cf6, #7c3aed);
        }
      }

      .card-title {
        h3 {
          font-size: 18px;
          font-weight: bold;
          color: #1f2937;
          margin: 0 0 4px 0;
        }

        p {
          font-size: 12px;
          color: #6b7280;
          margin: 0;
        }
      }
    }

    .chart-container {
      /* 顶部三个卡片的图表高度适中，兼顾可读性和整体高度 */
      height: 190px;

      .chart {
        width: 100%;
        height: 100%;
      }
    }

    .sensor-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 12px;

      .sensor-item {
        background: white;
        border-radius: 12px;
          padding: 12px;
        border: 1px solid #e5e7eb;
        transition: all 0.3s;

          &.no-data {
            padding: 8px 10px;
          }

        &:hover {
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        }

        .sensor-header {
          display: flex;
          align-items: center;
            gap: 8px;
            justify-content: space-between;
          margin-bottom: 8px;
          font-size: 14px;
          font-weight: bold;

          i {
            width: 24px;
            height: 24px;
            border-radius: 6px;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-size: 12px;
          }
        }
          
          .sensor-percent {
            font-size: 13px;
            font-weight: bold;
            color: #4b5563;
          }

          .sensor-value-list {
            display: flex;
            flex-direction: column;
            gap: 4px;

            .sensor-row {
              display: flex;
              justify-content: space-between;
              font-size: 12px;
              color: #4b5563;

              .sensor-name {
                max-width: 70%;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
              }

              .sensor-sub-percent {
                font-weight: 500;
              }
            }
          }

          .sensor-empty {
            font-size: 12px;
            color: #9ca3af;
            padding: 2px 0;
          }

        &.visible {
          .sensor-header {
            color: #1e40af;

            i {
              background: #3b82f6;
            }
          }

          .sensor-value {
            color: #2563eb;
          }
        }

        &.hyperspectral {
          .sensor-header {
            color: #065f46;

            i {
              background: #10b981;
            }
          }

          .sensor-value {
            color: #059669;
          }
        }

        &.radar {
          .sensor-header {
            color: #92400e;

            i {
              background: #f59e0b;
            }
          }

          .sensor-value {
            color: #d97706;
          }
        }

        &.other {
          .sensor-header {
            color: #6b21a8;

            i {
              background: #8b5cf6;
            }
          }

          .sensor-value {
            color: #7c3aed;
          }
        }
      }
    }
  }

  .trend-row {
    margin-top: 6px;
  }

  .trend-card {
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    border-radius: 12px;

    .card-header-inline {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .header-controls {
      display: flex;
      align-items: center;
    }

    .year-selector,
    .year-range-selector {
      margin: 15px 0;
      display: flex;
      align-items: center;
      justify-content: flex-end;
    }

    .chart-container {
      /* 底部趋势图高度略高，保证曲线可读 */
      height: 210px;
      margin-top: 6px;

      .chart {
        width: 100%;
        height: 100%;
      }
    }

    .today-change {
      /* 重新显示“今日变化量”，同时压缩高度和间距以适配一屏展示 */
      margin-top: 8px;
      padding: 10px 12px;
      background: #f9fafb;
      border-radius: 8px;
      border: 1px solid #e5e7eb;
      display: flex;
      justify-content: space-between;
      align-items: center;

      .change-info {
        h4 {
          font-size: 14px;
          font-weight: 600;
          color: #374151;
          margin: 0 0 4px 0;
        }

        p {
          font-size: 12px;
          color: #6b7280;
          margin: 0;
        }
      }

      .change-value {
        text-align: right;

        .value {
          font-size: 24px;
          font-weight: bold;
          color: #1f2937;
        }

        .percent {
          font-size: 12px;
          color: #6b7280;
        }
      }
    }
  }

  /* 滚动条样式 */
  .main-content::-webkit-scrollbar {
    width: 6px;
  }

  .main-content::-webkit-scrollbar-thumb {
    background: #d1d5db;
    border-radius: 3px;
  }

  .main-content::-webkit-scrollbar-thumb:hover {
    background: #9ca3af;
  }
}
</style>



