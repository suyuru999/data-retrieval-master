<template>
  <div class="workflow-management-container">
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
      <!-- 选项卡 -->
      <el-tabs v-model="activeTab" class="workflow-tabs">
        <!-- 创建工作流 -->
        <el-tab-pane label="创建工作流" name="create">
          <div class="create-panel">
              <el-row :gutter="20">
              <!-- 左侧：基本信息和模块库 -->
              <el-col :span="6">
                <el-card class="info-card">
                  <div slot="header" class="card-header">
                    <i class="fas fa-info-circle"></i>
                    <span>基本信息</span>
                  </div>
                  
                  <el-form :model="workflowForm" label-width="100px" size="small">
                    <el-form-item label="工作流名称">
                      <el-input v-model="workflowForm.workflowName" placeholder="请输入" />
                  </el-form-item>
                    <el-form-item label="工作流标识">
                      <el-input v-model="workflowForm.workflowId" placeholder="如：GF06_STANDARD" />
                  </el-form-item>
                    <el-form-item label="工作流ID(processtype)">
                      <el-input v-model="workflowForm.processtype" placeholder="数字ID，对应jobinfo.processtype（可选，会自动生成）" />
                  </el-form-item>
                    <el-form-item label="版本号">
                      <el-input v-model="workflowForm.version" placeholder="如：1.0.0" />
                    </el-form-item>
                    <el-form-item label="工作流类型">
                      <el-select v-model="workflowForm.workflowType" placeholder="请选择">
                        <el-option label="标准流程" value="standard" />
                        <el-option label="定制流程" value="custom" />
                        <el-option label="批量流程" value="batch" />
                    </el-select>
                  </el-form-item>
                    <el-form-item label="处理级别">
                      <el-select v-model="workflowForm.processLevel" placeholder="请选择">
                        <el-option label="L0→L1A" value="L0-L1A" />
                        <el-option label="L1A→L1B" value="L1A-L1B" />
                        <el-option label="L1B→L2A" value="L1B-L2A" />
                      <el-option label="完整流程" value="full" />
                    </el-select>
                  </el-form-item>
                    <el-form-item label="支持卫星">
                      <el-select v-model="workflowForm.supportedSatellites" multiple placeholder="请选择">
                        <el-option label="GF-1" value="GF01" />
                        <el-option label="GF-2" value="GF02" />
                        <el-option label="GF-5" value="GF05" />
                        <el-option label="GF-6" value="GF06" />
                    </el-select>
                  </el-form-item>
                    <el-form-item label="优先级">
                      <el-select v-model="workflowForm.priority" placeholder="请选择">
                      <el-option label="高" value="high" />
                      <el-option label="中" value="medium" />
                      <el-option label="低" value="low" />
                    </el-select>
                  </el-form-item>
                    <el-form-item label="描述">
                <el-input 
                  v-model="workflowForm.description" 
                  type="textarea" 
                  :rows="3" 
                        placeholder="工作流描述"
                />
              </el-form-item>
                  </el-form>
                </el-card>

                <el-card class="module-library-card">
                  <div slot="header" class="card-header">
                    <i class="fas fa-cubes"></i>
                    <span>模块库</span>
                  </div>
                  
                  <el-input 
                    v-model="moduleSearch" 
                    placeholder="搜索模块"
                    prefix-icon="el-icon-search"
                    size="small"
                    class="module-search"
                  />
                  
                  <div class="module-list">
                    <div 
                      v-for="module in filteredModules"
                      :key="module.id"
                      class="module-item"
                      draggable="true"
                      @dragstart="handleModuleDragStart(module)"
                    >
                      <div class="module-icon">
                        <i class="fas fa-puzzle-piece"></i>
                      </div>
                      <div class="module-info">
                        <div class="module-name">{{ module.moduleName }}</div>
                        <div class="module-type">{{ getModuleTypeText(module.moduleType) }}</div>
                      </div>
                    </div>
                  </div>
                </el-card>
                      </el-col>

              <!-- 中间：可视化画布 -->
              <el-col :span="12">
                <el-card class="canvas-card">
                  <div slot="header" class="card-header">
                    <i class="fas fa-sitemap"></i>
                    <span>工作流设计</span>
                    <div class="canvas-tools">
                      <el-button size="mini" @click="zoomIn" icon="el-icon-zoom-in" circle />
                      <el-button size="mini" @click="zoomOut" icon="el-icon-zoom-out" circle />
                      <el-button size="mini" @click="resetZoom" icon="el-icon-refresh" circle />
                      <el-button size="mini" @click="clearCanvas" icon="el-icon-delete" circle />
                    </div>
                  </div>
                  
                  <div 
                    class="workflow-canvas"
                    @drop="handleCanvasDrop"
                    @dragover.prevent
                  >
                    <!-- 工作流步骤节点 -->
                    <div 
                      v-for="step in workflowForm.steps"
                      :key="step.id"
                      class="workflow-step-node"
                      :style="{
                        left: step.position.x + 'px',
                        top: step.position.y + 'px'
                      }"
                      @click="selectStep(step)"
                      :class="{ 'selected': selectedStep && selectedStep.id === step.id }"
                    >
                      <div class="step-header">
                        <span class="step-number">{{ step.stepId }}</span>
                        <el-button 
                          type="danger" 
                          icon="el-icon-close" 
                          size="mini" 
                          circle 
                          class="delete-btn"
                          @click.stop="deleteStep(step.id)"
                        />
                      </div>
                      <div class="step-icon">
                        <i class="fas fa-cog"></i>
                      </div>
                      <div class="step-name">{{ step.stepName }}</div>
                      <div class="step-module">{{ step.moduleName }}</div>
                      <div class="step-connectors">
                        <div class="connector-input" :data-step-id="step.id"></div>
                        <div class="connector-output" :data-step-id="step.id"></div>
                      </div>
                    </div>

                    <!-- 连接线 -->
                    <svg class="workflow-connections" width="100%" height="100%">
                      <defs>
                        <marker id="arrowhead" markerWidth="10" markerHeight="7" 
                                refX="9" refY="3.5" orient="auto">
                          <polygon points="0 0, 10 3.5, 0 7" fill="#2563eb" />
                        </marker>
                      </defs>
                      <line 
                        v-for="(conn, index) in connections"
                        :key="'conn-' + index"
                        :x1="conn.x1" 
                        :y1="conn.y1" 
                        :x2="conn.x2" 
                        :y2="conn.y2"
                        stroke="#2563eb"
                        stroke-width="2"
                        marker-end="url(#arrowhead)"
                      />
                    </svg>

                    <!-- 空状态提示 -->
                    <div v-if="workflowForm.steps.length === 0" class="empty-canvas">
                      <i class="fas fa-hand-pointer"></i>
                      <p>从左侧拖拽模块到此处开始设计工作流</p>
                    </div>
                  </div>
                </el-card>
              </el-col>

              <!-- 右侧：步骤配置 -->
              <el-col :span="6">
                <el-card class="config-card">
                  <div slot="header" class="card-header">
                    <i class="fas fa-sliders-h"></i>
                    <span>步骤配置</span>
                  </div>
                  
                  <div v-if="selectedStep" class="step-config">
                    <el-form :model="selectedStep" label-width="90px" size="small">
                      <el-form-item label="步骤序号">
                        <el-input-number v-model="selectedStep.stepId" :min="1" :max="99" />
                      </el-form-item>
                      <el-form-item label="步骤名称">
                        <el-input v-model="selectedStep.stepName" placeholder="请输入" />
                      </el-form-item>
                      <el-form-item label="模块">
                        <el-select v-model="selectedStep.moduleId" placeholder="选择模块" @change="handleModuleChange">
                          <el-option 
                            v-for="module in availableModules" 
                            :key="module.moduleId || module.id" 
                            :label="module.moduleName" 
                            :value="module.moduleId || module.id" 
                          />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="执行条件">
                        <el-select v-model="selectedStep.condition" placeholder="请选择">
                          <el-option label="总是执行" value="always" />
                          <el-option label="前置成功" value="success" />
                          <el-option label="前置失败" value="failure" />
                          <el-option label="自定义" value="custom" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="下一步骤">
                        <el-select v-model="selectedStep.nextStep" placeholder="请选择" clearable>
                          <el-option 
                            v-for="step in workflowForm.steps.filter(s => s.id !== selectedStep.id)"
                            :key="step.id"
                            :label="`步骤${step.stepId}: ${step.stepName}`"
                            :value="step.stepId"
                          />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="错误处理">
                        <el-select v-model="selectedStep.errorHandling" placeholder="请选择">
                          <el-option label="停止流程" value="stop" />
                          <el-option label="继续执行" value="continue" />
                          <el-option label="重试" value="retry" />
                          <el-option label="跳过" value="skip" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="超时时间">
                        <el-input-number v-model="selectedStep.timeout" :min="0" :step="60" />
                        <span style="margin-left: 5px; font-size: 12px;">秒</span>
              </el-form-item>
              
                      <el-divider>参数配置</el-divider>
                      
                      <div class="param-config">
                        <div v-for="(param, key) in selectedStep.parameters" :key="key" class="param-item">
                          <el-form-item :label="key">
                            <el-input v-model="selectedStep.parameters[key]" size="mini" />
              </el-form-item>
          </div>
                        <el-button size="mini" type="primary" @click="addParameter">
                          <i class="el-icon-plus"></i> 添加参数
                        </el-button>
                      </div>
                    </el-form>
        </div>
        
                  <div v-else class="no-selection">
                    <i class="fas fa-mouse-pointer"></i>
                    <p>请选择一个步骤进行配置</p>
          </div>
                </el-card>

                <div class="action-buttons">
                  <el-button type="primary" @click="validateWorkflow" size="medium" style="width: 100%;">
                    <i class="fas fa-check-circle"></i> 验证工作流
                  </el-button>
                  <el-button type="success" @click="saveWorkflow" size="medium" style="width: 100%;">
                    <i class="fas fa-save"></i> {{ isEditMode ? '更新工作流' : '保存工作流' }}
                  </el-button>
                  <el-button @click="resetWorkflow" size="medium" style="width: 100%;">
                    <i class="fas fa-undo"></i> 重置
                  </el-button>
                </div>
                </el-col>
              </el-row>
            </div>
        </el-tab-pane>
            
            <!-- 工作流列表 -->
        <el-tab-pane label="工作流列表" name="list">
          <div class="list-panel">
            <!-- 筛选 -->
            <el-card class="filter-card">
              <el-form :inline="true" :model="filterForm" class="filter-form">
                <el-form-item label="工作流名称">
                  <el-input v-model="filterForm.name" placeholder="请输入" clearable />
                </el-form-item>
                <el-form-item label="类型">
                  <el-select v-model="filterForm.type" placeholder="请选择" clearable>
                    <el-option label="全部" value="" />
                    <el-option label="标准流程" value="standard" />
                    <el-option label="定制流程" value="custom" />
                    <el-option label="批量流程" value="batch" />
                  </el-select>
                </el-form-item>
                <el-form-item label="状态">
                  <el-select v-model="filterForm.status" placeholder="请选择" clearable>
                    <el-option label="全部" value="" />
                    <el-option label="已启用" value="active" />
                    <el-option label="已停用" value="inactive" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="loadWorkflows">
                    <i class="fas fa-search"></i> 查询
                  </el-button>
                  <el-button @click="resetFilter">
                    <i class="fas fa-redo"></i> 重置
                  </el-button>
                </el-form-item>
              </el-form>
            </el-card>

            <!-- 工作流表格 -->
            <el-card class="table-card">
              <el-table 
                :data="filteredWorkflows" 
                v-loading="loading"
                stripe
                border
              >
                <el-table-column type="index" label="序号" width="60" align="center" />
                <el-table-column prop="processtype" label="工作流ID(processtype)" width="180" />
                <el-table-column prop="workflowId" label="工作流标识" width="150" />
                <el-table-column prop="workflowName" label="工作流名称" width="150" />
                <el-table-column prop="version" label="版本" width="100" />
                <el-table-column prop="workflowType" label="类型" width="120">
                  <template slot-scope="scope">
                    <el-tag :type="getWorkflowTypeColor(scope.row.workflowType)" size="small">
                      {{ getWorkflowTypeText(scope.row.workflowType) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="processLevel" label="处理级别" width="120" />
                <el-table-column prop="stepCount" label="步骤数" width="80" align="center" />
                <el-table-column prop="priority" label="优先级" width="80" align="center">
                  <template slot-scope="scope">
                    <el-tag :type="getPriorityColor(scope.row.priority)" size="mini">
                      {{ getPriorityText(scope.row.priority) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100" align="center">
                  <template slot-scope="scope">
                    <el-switch
                      v-model="scope.row.status"
                      active-value="active"
                      inactive-value="inactive"
                      active-color="#13ce66"
                      @change="handleWorkflowStatusChange(scope.row)"
                    />
                  </template>
                </el-table-column>
                <el-table-column prop="registerDate" label="注册时间" width="160" />
                <el-table-column label="操作" width="320" fixed="right" align="center">
                  <template slot-scope="scope">
                    <el-button size="mini" type="primary" @click="viewWorkflow(scope.row)">
                      详情
                    </el-button>
                    <el-button size="mini" type="success" @click="editWorkflow(scope.row)">
                      编辑
                    </el-button>
                    <el-button size="mini" type="warning" @click="executeWorkflow(scope.row)">
                      执行
                    </el-button>
                    <el-button size="mini" type="danger" @click="deleteWorkflow(scope.row)">
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>

              <!-- 分页 -->
              <div class="pagination-wrapper">
                <el-pagination
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                  :current-page="currentPage"
                  :page-sizes="[10, 20, 50, 100]"
                  :page-size="pageSize"
                  :total="totalWorkflows"
                  layout="total, sizes, prev, pager, next, jumper"
                />
            </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
        </div>

    <!-- 工作流详情对话框 -->
    <el-dialog
      title="工作流详情"
      :visible.sync="detailDialogVisible"
      width="80%"
      :before-close="handleDetailClose"
    >
      <div v-if="selectedWorkflow" class="workflow-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="工作流ID(processtype)">{{ selectedWorkflow.processtype }}</el-descriptions-item>
          <el-descriptions-item label="工作流标识">{{ selectedWorkflow.workflowId }}</el-descriptions-item>
          <el-descriptions-item label="工作流名称">{{ selectedWorkflow.workflowName }}</el-descriptions-item>
          <el-descriptions-item label="版本">{{ selectedWorkflow.version }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ getWorkflowTypeText(selectedWorkflow.workflowType) }}</el-descriptions-item>
          <el-descriptions-item label="处理级别">{{ selectedWorkflow.processLevel }}</el-descriptions-item>
          <el-descriptions-item label="优先级">{{ getPriorityText(selectedWorkflow.priority) }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ selectedWorkflow.description }}</el-descriptions-item>
        </el-descriptions>

        <h3 style="margin-top: 20px;">工作流步骤</h3>
        <el-table :data="selectedWorkflow.steps" border size="small">
          <el-table-column prop="stepId" label="步骤序号" width="100" align="center" />
          <el-table-column prop="stepName" label="步骤名称" width="150" />
          <el-table-column prop="moduleName" label="模块" width="150" />
          <el-table-column prop="condition" label="执行条件" width="120" />
          <el-table-column prop="errorHandling" label="错误处理" width="120" />
          <el-table-column prop="nextStep" label="下一步骤" width="100" align="center" />
        </el-table>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="detailDialogVisible = false">关 闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'WorkflowRegistration',
  data() {
    return {
      activeTab: 'create',
      loading: false,
      
      workflowForm: {
        workflowId: '',
        processtype: '', // 工作流ID（对应数据库processtype字段）
        workflowName: '',
        version: '',
        workflowType: '',
        processLevel: '',
        supportedSatellites: [],
        priority: 'medium',
        description: '',
        steps: []
      },
      
      selectedStep: null,
      moduleSearch: '',
      draggedModule: null,
      connections: [],
      
      availableModules: [
        { id: 1, moduleId: 'GF06_PREPROCESSING', moduleName: 'GF06原始数据处理', moduleType: 'preprocessing' },
        { id: 2, moduleId: 'GF06_RADIO_CAL', moduleName: 'GF06辐射定标', moduleType: 'radiometric_calibration' },
        { id: 3, moduleId: 'GF06_GEO_CORRECT', moduleName: 'GF06几何校正', moduleType: 'geometric_correction' },
        { id: 4, moduleId: 'GF06_PRODUCT_GEN', moduleName: 'GF06产品生成', moduleType: 'product_generation' }
      ],
      
      filterForm: {
        name: '',
        type: '',
        status: ''
      },
      
      workflows: [],
      currentPage: 1,
      pageSize: 20,
      totalWorkflows: 0,
      
      detailDialogVisible: false,
      selectedWorkflow: null,
      
      stepIdCounter: 1,
      isEditMode: false // 标记是否为编辑模式
    }
  },
  
  computed: {
    filteredModules() {
      if (!this.moduleSearch) return this.availableModules
      const search = this.moduleSearch.toLowerCase()
      return this.availableModules.filter(m => 
        m.moduleName.toLowerCase().includes(search) ||
        m.moduleId.toLowerCase().includes(search)
      )
    },
    
    filteredWorkflows() {
      return this.workflows
    }
  },
  
  mounted() {
    this.loadWorkflows()
    this.loadAvailableModules()
  },
  
  methods: {
    // 加载可用模块列表 - 从后端获取
    async loadAvailableModules() {
      try {
        const response = await request.get('/workflows/available-modules')
        
        if (response.data.code === 200) {
          this.availableModules = response.data.data || []
          console.log('加载了', this.availableModules.length, '个可用模块')
        } else {
          this.$message.warning('加载模块列表失败，使用默认模块')
        }
      } catch (error) {
        console.error('加载可用模块列表失败:', error)
        this.$message.warning('加载模块列表失败，使用默认模块')
      }
    },
    
    // 模块拖拽
    handleModuleDragStart(module) {
      this.draggedModule = module
    },
    
    handleCanvasDrop(e) {
      if (!this.draggedModule) return
      
      const rect = e.currentTarget.getBoundingClientRect()
      const x = e.clientX - rect.left - 75
      const y = e.clientY - rect.top - 60
      
      const newStep = {
        id: Date.now(),
        stepId: this.stepIdCounter++,
        stepName: this.draggedModule.moduleName,
        moduleId: this.draggedModule.moduleId || this.draggedModule.id,
        moduleName: this.draggedModule.moduleName,
        condition: 'always',
        errorHandling: 'stop',
        nextStep: null,
        timeout: 300,
        parameters: {},
        position: { x, y }
      }
      
      this.workflowForm.steps.push(newStep)
      this.updateConnections()
      this.draggedModule = null
    },
    
    // 步骤操作
    selectStep(step) {
      this.selectedStep = step
    },
    
    deleteStep(stepId) {
      const index = this.workflowForm.steps.findIndex(s => s.id === stepId)
      if (index > -1) {
        this.workflowForm.steps.splice(index, 1)
        if (this.selectedStep && this.selectedStep.id === stepId) {
          this.selectedStep = null
        }
        this.updateConnections()
      }
    },
    
    handleModuleChange(moduleId) {
      const module = this.availableModules.find(m => (m.moduleId || m.id) === moduleId)
      if (module && this.selectedStep) {
        this.selectedStep.moduleName = module.moduleName
        this.selectedStep.moduleId = module.moduleId || module.id
      }
    },
    
    addParameter() {
      this.$prompt('请输入参数名', '添加参数', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
      }).then(({ value }) => {
        if (value && this.selectedStep) {
          this.$set(this.selectedStep.parameters, value, '')
        }
      })
    },
    
    // 连接线更新
    updateConnections() {
      this.connections = []
      this.workflowForm.steps.forEach(step => {
        if (step.nextStep) {
          const nextStep = this.workflowForm.steps.find(s => s.stepId === step.nextStep)
          if (nextStep) {
            this.connections.push({
              x1: step.position.x + 150,
              y1: step.position.y + 60,
              x2: nextStep.position.x,
              y2: nextStep.position.y + 60
            })
          }
        }
      })
    },
    
    // 画布操作
    zoomIn() {
      this.$message.info('放大画布')
    },
    
    zoomOut() {
      this.$message.info('缩小画布')
    },
    
    resetZoom() {
      this.$message.info('重置缩放')
    },
    
    clearCanvas() {
      this.$confirm('确定要清空画布吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.workflowForm.steps = []
        this.connections = []
        this.selectedStep = null
        this.stepIdCounter = 1
      })
    },
    
    // 工作流操作 - 验证工作流
    async validateWorkflow() {
      if (!this.workflowForm.workflowName) {
        this.$message.error('请输入工作流名称')
        return false
      }
      if (this.workflowForm.steps.length === 0) {
        this.$message.error('请至少添加一个处理步骤')
        return false
      }
      
      try {
        const response = await request.post('/workflows/validate', this.workflowForm)
        
        if (response.data.code === 200) {
          this.$message.success('工作流验证通过')
          return true
        } else {
          this.$message.error(response.data.message || '工作流验证失败')
          return false
        }
      } catch (error) {
        console.error('验证工作流失败:', error)
        this.$message.error('验证工作流失败：' + (error.message || '网络错误'))
        return false
      }
    },
    
    // 保存工作流 - 连接真实API
    async saveWorkflow() {
      // 先验证
      const isValid = await this.validateWorkflow()
      if (!isValid) {
        return
      }

      try {
        // 生成processtype（如果没有提供，使用workflowId的hash或序号）
        let processtype = this.workflowForm.processtype
        if (!processtype) {
          if (this.workflowForm.workflowId) {
            // 尝试从workflowId提取数字，或使用hash
            const match = this.workflowForm.workflowId.match(/\d+/)
            if (match) {
              processtype = match[0]
            } else {
              // 使用hash计算（JavaScript字符串没有hashCode属性）
              const hash = this.workflowForm.workflowId.split('').reduce((a, b) => {
                a = ((a << 5) - a) + b.charCodeAt(0)
                return a & a
              }, 0)
              // 确保是有效的数字字符串（100-99999范围）
              processtype = String(100 + (Math.abs(hash) % 99900))
            }
            
            // 验证processtype是否为有效数字
            if (isNaN(parseInt(processtype))) {
              this.$message.error('生成的工作流ID无效，请手动指定processtype')
              return
            }
          } else {
            // 使用当前时间戳
            processtype = String(Date.now() % 100000)
          }
        }

        const workflowData = {
          ...this.workflowForm,
          processtype: processtype
        }

        let response
        if (this.isEditMode) {
          // 编辑模式：调用更新API
          response = await request.put(`/workflows/${processtype}`, workflowData)
          if (response.data.code === 200) {
            this.$message.success('工作流更新成功')
          }
        } else {
          // 新增模式：调用注册API
          response = await request.post('/workflows/register', workflowData)
          if (response.data.code === 200) {
            this.$message.success('工作流保存成功')
          }
        }

        if (response.data.code === 200) {
          this.resetWorkflow()
          this.activeTab = 'list'
          await this.loadWorkflows()
        } else {
          this.$message.error(response.data.message || (this.isEditMode ? '工作流更新失败' : '工作流保存失败'))
        }
      } catch (error) {
        console.error('保存工作流失败:', error)
        this.$message.error((this.isEditMode ? '工作流更新' : '工作流保存') + '失败：' + (error.message || '网络错误'))
      }
    },
    
    resetWorkflow() {
      this.workflowForm = {
        workflowId: '',
        processtype: '',
        workflowName: '',
        version: '',
        workflowType: '',
        processLevel: '',
        supportedSatellites: [],
        priority: 'medium',
        description: '',
        steps: []
      }
      this.selectedStep = null
      this.connections = []
      this.stepIdCounter = 1
      this.isEditMode = false
    },
    
    // 列表操作 - 加载工作流列表（连接真实API）
    async loadWorkflows() {
      this.loading = true
      try {
        const params = {
          name: this.filterForm.name || undefined,
          type: this.filterForm.type || undefined,
          status: this.filterForm.status || undefined,
          page: this.currentPage,
          pageSize: this.pageSize
        }

        // 移除undefined参数
        Object.keys(params).forEach(key => params[key] === undefined && delete params[key])

        console.log('请求工作流列表，参数:', params)
        const response = await request.get('/workflows/list', { params })
        console.log('工作流列表响应:', response.data)

        if (response.data && response.data.code === 200) {
          const result = response.data.data || {}
          this.workflows = result.data || []
          this.totalWorkflows = result.total || 0
          if (this.workflows.length === 0) {
            this.$message.info('暂无工作流数据')
          }
        } else {
          const errorMsg = response.data?.message || response.data?.msg || '加载工作流列表失败'
          this.$message.error(errorMsg)
          this.workflows = []
          this.totalWorkflows = 0
        }
      } catch (error) {
        console.error('加载工作流列表失败:', error)
        console.error('错误详情:', {
          message: error.message,
          response: error.response?.data,
          status: error.response?.status,
          config: error.config
        })
        const errorMsg = error.response?.data?.message || error.message || '网络错误，请检查后端服务是否启动'
        this.$message.error('加载工作流列表失败：' + errorMsg)
        this.workflows = []
        this.totalWorkflows = 0
      } finally {
        this.loading = false
      }
    },
    
    resetFilter() {
      this.filterForm = { name: '', type: '', status: '' }
      this.loadWorkflows()
    },
    
    // 状态切换 - 连接真实API
    async handleWorkflowStatusChange(row) {
      try {
        const response = await request.post('/workflows/status', {
          processtype: row.processtype,
          status: row.status
        })

        if (response.data.code === 200) {
          this.$message.success(`工作流${row.status === 'active' ? '启用' : '停用'}成功`)
        } else {
          // 如果失败，恢复原状态
          row.status = row.status === 'active' ? 'inactive' : 'active'
          this.$message.error(response.data.message || '状态更新失败')
        }
      } catch (error) {
        // 如果失败，恢复原状态
        row.status = row.status === 'active' ? 'inactive' : 'active'
        console.error('更新工作流状态失败:', error)
        this.$message.error('更新工作流状态失败：' + (error.message || '网络错误'))
      }
    },
    
    // 查看详情 - 从后端获取完整详情
    async viewWorkflow(row) {
      try {
        const response = await request.get(`/workflows/${row.processtype}`)

        if (response.data.code === 200) {
          this.selectedWorkflow = response.data.data
          this.detailDialogVisible = true
        } else {
          // 如果获取失败，使用列表中的数据
          this.selectedWorkflow = row
          this.detailDialogVisible = true
          this.$message.warning('获取完整详情失败，显示基本信息')
        }
      } catch (error) {
        console.error('获取工作流详情失败:', error)
        // 如果获取失败，使用列表中的数据
        this.selectedWorkflow = row
        this.detailDialogVisible = true
      }
    },
    
    // 编辑工作流 - 从后端获取完整数据
    async editWorkflow(row) {
      try {
        const response = await request.get(`/workflows/${row.processtype}`)

        if (response.data.code === 200) {
          const workflowData = response.data.data
          
          // 处理步骤数据，确保包含position等UI需要的字段
          const steps = Array.isArray(workflowData.steps) ? workflowData.steps.map((step, index) => ({
            ...step,
            id: step.id || Date.now() + index,
            position: step.position || { x: 100 + index * 200, y: 100 + (index % 3) * 150 }
          })) : []

          this.workflowForm = {
            workflowId: workflowData.workflowId || workflowData.processtype,
            processtype: workflowData.processtype,
            workflowName: workflowData.workflowName || '',
            version: workflowData.version || '',
            workflowType: workflowData.workflowType || '',
            processLevel: workflowData.processLevel || '',
            supportedSatellites: Array.isArray(workflowData.supportedSatellites) ? workflowData.supportedSatellites : [],
            priority: workflowData.priority || 'medium',
            description: workflowData.description || '',
            steps: steps
          }
          
          // 更新stepIdCounter和connections
          if (steps.length > 0) {
            this.stepIdCounter = Math.max(...steps.map(s => s.stepId || 0)) + 1
          }
          this.updateConnections()
          this.isEditMode = true
          this.activeTab = 'create'
        } else {
          this.$message.error('获取工作流数据失败')
        }
      } catch (error) {
        console.error('获取工作流数据失败:', error)
        this.$message.error('获取工作流数据失败：' + (error.message || '网络错误'))
      }
    },
    
    // 执行工作流 - 连接真实API
    async executeWorkflow(row) {
      this.$confirm(`确定要执行工作流"${row.workflowName}"吗？`, '确认执行', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          this.$message.info(`正在执行工作流: ${row.workflowName}`)
          
          const response = await request.post('/workflows/execute', {
            processtype: row.processtype
          })

          if (response.data.code === 200) {
            const result = response.data.data
            this.$message.success(`工作流执行已启动！任务ID: ${result.jobId || 'N/A'}`)
          } else {
            this.$message.error(response.data.message || '工作流执行失败')
          }
        } catch (error) {
          console.error('执行工作流失败:', error)
          this.$message.error('执行工作流失败：' + (error.message || '网络错误'))
        }
      }).catch(() => {
        // 用户取消执行
      })
    },
    
    // 删除工作流 - 连接真实API
    deleteWorkflow(row) {
      this.$confirm(`确定要删除工作流"${row.workflowName}"吗？`, '确认删除', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await request.delete(`/workflows/${row.processtype}`)

          if (response.data.code === 200) {
            this.$message.success('删除成功')
            await this.loadWorkflows()
          } else {
            this.$message.error(response.data.message || '删除失败')
          }
        } catch (error) {
          console.error('删除工作流失败:', error)
          this.$message.error('删除工作流失败：' + (error.message || '网络错误'))
        }
      }).catch(() => {
        // 用户取消删除
      })
    },
    
    // 分页
    handleSizeChange(val) {
      this.pageSize = val
      this.loadWorkflows()
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadWorkflows()
    },
    
    handleDetailClose(done) {
      done()
    },
    
    // 工具方法
    getModuleTypeText(type) {
      const map = {
        'preprocessing': '预处理',
        'radiometric_calibration': '辐射定标',
        'geometric_correction': '几何校正',
        'product_generation': '产品生成'
      }
      return map[type] || type
    },
    
    getWorkflowTypeText(type) {
      const map = {
        'standard': '标准流程',
        'custom': '定制流程',
        'batch': '批量流程'
      }
      return map[type] || type
    },
    
    getWorkflowTypeColor(type) {
      const map = {
        'standard': 'primary',
        'custom': 'success',
        'batch': 'warning'
      }
      return map[type] || 'info'
    },
    
    getPriorityText(priority) {
      const map = {
        'high': '高',
        'medium': '中',
        'low': '低'
      }
      return map[priority] || priority
    },
    
    getPriorityColor(priority) {
      const map = {
        'high': 'danger',
        'medium': 'warning',
        'low': 'info'
      }
      return map[priority] || 'info'
    },
    
    // 用户命令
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
  }
}
</script>

<style scoped>
/* 复用顶部导航栏样式 */
.workflow-management-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f3f4f6;
}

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
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}

/* 主内容区 */
.main-content {
  flex: 1;
  overflow: auto;
  padding: 24px;
}

/* 选项卡 */
.workflow-tabs {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

/* 卡片样式 */
.info-card, .module-library-card, .canvas-card, .config-card {
  margin-bottom: 16px;
  height: calc(100vh - 300px);
  overflow-y: auto;
}

.canvas-card {
  height: calc(100vh - 240px);
}

.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-header i {
  margin-right: 8px;
  color: #2563eb;
}

.canvas-tools {
  display: flex;
  gap: 8px;
}

/* 模块库 */
.module-search {
  margin-bottom: 12px;
}

.module-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.module-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  cursor: move;
  transition: all 0.2s;
}

.module-item:hover {
  background: #eff6ff;
  border-color: #3b82f6;
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.2);
}

.module-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
  margin-right: 12px;
}

.module-info {
  flex: 1;
}

.module-name {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.module-type {
  font-size: 12px;
  color: #6b7280;
}

/* 画布 */
.workflow-canvas {
  position: relative;
  width: 100%;
  height: calc(100vh - 340px);
  background: 
    linear-gradient(90deg, #f3f4f6 1px, transparent 1px),
    linear-gradient(180deg, #f3f4f6 1px, transparent 1px);
  background-size: 20px 20px;
  border: 2px dashed #d1d5db;
  border-radius: 8px;
  overflow: hidden;
}

.empty-canvas {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: #9ca3af;
}

.empty-canvas i {
  font-size: 48px;
  margin-bottom: 16px;
  display: block;
}

.empty-canvas p {
  font-size: 14px;
  margin: 0;
}

/* 工作流步骤节点 */
.workflow-step-node {
  position: absolute;
  width: 150px;
  background: white;
  border: 2px solid #d1d5db;
  border-radius: 12px;
  padding: 12px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.workflow-step-node:hover {
  border-color: #3b82f6;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
  transform: translateY(-2px);
}

.workflow-step-node.selected {
  border-color: #2563eb;
  border-width: 3px;
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.4);
}

.step-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.step-number {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: white;
  border-radius: 50%;
  font-size: 12px;
  font-weight: 600;
}

.delete-btn {
  padding: 4px;
}

.step-icon {
  text-align: center;
  font-size: 28px;
  color: #3b82f6;
  margin: 8px 0;
}

.step-name {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
  text-align: center;
  margin-bottom: 4px;
}

.step-module {
  font-size: 12px;
  color: #6b7280;
  text-align: center;
}

/* 连接器 */
.step-connectors {
  position: relative;
}

.connector-input,
.connector-output {
  position: absolute;
  width: 12px;
  height: 12px;
  background: #3b82f6;
  border: 2px solid white;
  border-radius: 50%;
  cursor: pointer;
}

.connector-input {
  left: -18px;
  top: 50px;
}

.connector-output {
  right: -18px;
  top: 50px;
}

/* SVG连接线 */
.workflow-connections {
  position: absolute;
  top: 0;
  left: 0;
  pointer-events: none;
  z-index: 1;
}

/* 步骤配置 */
.step-config {
  padding: 12px 0;
}

.param-config {
  margin-top: 16px;
}

.param-item {
  margin-bottom: 12px;
}

.no-selection {
  text-align: center;
  padding: 40px 20px;
  color: #9ca3af;
}

.no-selection i {
  font-size: 48px;
  margin-bottom: 16px;
  display: block;
}

.no-selection p {
  font-size: 14px;
  margin: 0;
}

/* 操作按钮 */
.action-buttons {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 筛选和表格 */
.filter-card {
  margin-bottom: 20px;
}

.table-card {
  margin-top: 20px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 工作流详情 */
.workflow-detail h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 12px;
}
</style>
