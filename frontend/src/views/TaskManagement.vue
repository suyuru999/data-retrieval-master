<template>
  <div class="task-management-container">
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
      <!-- 视图模式选择 -->
      <div class="mode-selector">
        <el-radio-group v-model="viewMode" size="medium">
          <el-radio-button label="traditional">
            <i class="fas fa-list"></i> 传统任务浏览
          </el-radio-button>
          <el-radio-button label="hierarchical">
            <i class="fas fa-sitemap"></i> 分级任务浏览
          </el-radio-button>
        </el-radio-group>
      </div>

      <!-- 传统任务浏览 -->
      <div v-show="viewMode === 'traditional'" class="traditional-view">
        <!-- 筛选条件 -->
        <div class="filter-panel">
          <div class="filter-row">
            <div class="filter-item">
              <label>JobID</label>
              <el-input 
                v-model="traditionalFilter.jobId" 
                placeholder="请输入JobID"
                clearable
              />
            </div>
            <div class="filter-item">
              <label>任务状态</label>
              <el-select v-model="traditionalFilter.status" placeholder="请选择" clearable>
                <el-option label="全部" value="" />
                <el-option label="已完成" value="FI" />
                <el-option label="运行中" value="R" />
                <el-option label="失败" value="ER" />
                <el-option label="等待中" value="W" />
              </el-select>
            </div>
            <div class="filter-item">
              <label>处理级别</label>
              <el-input 
                v-model="traditionalFilter.processType" 
                placeholder="处理级别"
                clearable
              />
            </div>
            <div class="filter-item">
              <label>提交时间</label>
              <el-date-picker
                v-model="traditionalFilter.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="yyyy-MM-dd"
              />
            </div>
          </div>
          <div class="filter-actions">
            <el-button type="primary" @click="searchTraditionalTasks">
              <i class="fas fa-search"></i> 查询
            </el-button>
            <el-button @click="resetTraditionalFilter">
              <i class="fas fa-undo"></i> 重置
            </el-button>
            <el-button @click="refreshTraditionalTasks">
              <i class="fas fa-sync-alt"></i> 刷新
            </el-button>
          </div>
        </div>

        <!-- 任务列表 -->
        <div class="task-list-panel">
          <el-table 
            :data="paginatedTraditionalTasks" 
            v-loading="loading"
            stripe
            border
            style="width: 100%"
            @row-click="handleTaskRowClick"
          >
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="jobId" label="JobID" width="180" />
            <el-table-column prop="processTypeName" label="处理级别" width="180">
              <template slot-scope="scope">
                <el-tag size="small">{{ scope.row.processTypeName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="160" align="center">
              <template slot-scope="scope">
                <el-tag :type="getStatusType(scope.row.status)" size="medium">
                  {{ getStatusText(scope.row.status, scope.row.currentModule) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="currentModule" label="当前模块" width="150" />
            <el-table-column prop="submitDate" label="提交时间" width="160" />
            <el-table-column label="子环节状态" min-width="200">
              <template slot-scope="scope">
                <div class="sub-steps">
                  <el-tag 
                    v-for="(step, index) in scope.row.subSteps" 
                    :key="index"
                    :type="getStepStatusType(step.status)"
                    size="mini"
                    class="step-tag"
                  >
                    {{ step.name }}
                  </el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160" fixed="right" align="center">
              <template slot-scope="scope">
                <el-button size="mini" type="primary" @click.stop="viewTaskDetail(scope.row)">
                  详情
                </el-button>
                <el-button size="mini" type="info" @click.stop="viewTaskLog(scope.row)">
                  日志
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
              :total="totalTasks"
              layout="total, sizes, prev, pager, next, jumper"
            />
          </div>
        </div>
      </div>

      <!-- 分级任务浏览 -->
      <div v-show="viewMode === 'hierarchical'" class="hierarchical-view">
        <!-- 筛选条件 -->
        <div class="hierarchical-filter-panel">
          <div class="filter-section">
            <div class="filter-group">
              <label class="filter-label">状态筛选</label>
              <el-select v-model="hierarchicalFilter.status" placeholder="全部状态" clearable class="filter-select">
                <el-option label="全部状态" value="" />
                <el-option label="已完成" value="FI" />
                <el-option label="运行中" value="R" />
                <el-option label="失败" value="ER" />
              </el-select>
            </div>
            
            <div class="filter-group">
              <label class="filter-label">时间范围</label>
              <div class="date-filter-wrapper">
                <el-date-picker
                  v-model="hierarchicalFilter.dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  value-format="yyyy-MM-dd"
                  class="date-picker"
                />
              </div>
            </div>
            
            <div class="filter-group">
              <label class="filter-label">快捷选择</label>
              <div class="quick-date-buttons">
                <el-button size="small" :type="!hierarchicalFilter.dateRange ? 'primary' : ''" @click="setQuickDate('all')">
                  全部时间
                </el-button>
                <el-button size="small" @click="setQuickDate('today')">今天</el-button>
                <el-button size="small" @click="setQuickDate('week')">本周</el-button>
                <el-button size="small" @click="setQuickDate('month')">本月</el-button>
              </div>
            </div>
            
            <div class="filter-group">
              <label class="filter-label">任务ID</label>
              <el-input 
                v-model="hierarchicalFilter.taskId" 
                placeholder="请输入任务ID进行搜索"
                clearable
                prefix-icon="el-icon-search"
                class="task-id-input"
              />
            </div>
          </div>
          
          <div class="filter-actions">
            <el-button type="primary" icon="el-icon-search" @click="searchHierarchicalTasks">
              查询
            </el-button>
            <el-button icon="el-icon-refresh" @click="resetHierarchicalFilter">
              重置
            </el-button>
            <el-button icon="el-icon-refresh-right" @click="refreshHierarchicalTasks">
              刷新
            </el-button>
          </div>
        </div>

        <!-- 任务列表表格 -->
        <div class="task-table-panel" v-loading="loading">
          <div class="table-header">
            <h3 class="table-title">
              <i class="el-icon-s-operation"></i>
              任务列表
              <span class="task-count" v-if="hierarchicalTotalComputed > 0">(共 {{ hierarchicalTotalComputed }} 个任务组)</span>
            </h3>
          </div>
          
          <el-table
            :data="hierarchicalTableData"
            class="hierarchical-task-table"
            row-key="taskId"
            border
            stripe
            @expand-change="handleTaskExpand"
            :header-cell-style="{background: '#f5f7fa', color: '#606266', fontWeight: '600'}"
          >
            <el-table-column type="expand" width="65">
              <template #default="{ row }">
                <div 
                  class="hierarchical-expand-content"
                  v-loading="isTaskProcessLoading(row.taskId)"
                >
                  <div 
                    v-if="row.processList && row.processList.length"
                    class="process-list-wrapper"
                  >
                    <el-collapse
                      accordion
                      class="process-collapse"
                      @change="value => handleProcessCollapseChange(row, value)"
                    >
                      <el-collapse-item
                        v-for="(process, index) in row.processList"
                        :key="process.processKey || process.processType || index"
                        :name="process.processKey || process.processType || index"
                        class="process-collapse-item"
                      >
                        <template #title>
                          <div class="process-collapse-title">
                            <div class="process-title-left">
                              <i class="el-icon-s-operation process-icon"></i>
                              <span class="process-name">{{ process.processTypeName }}</span>
                              <el-tag size="mini" effect="plain">
                                {{ (process.workflowCount != null ? process.workflowCount : (process.workflows || []).length) }} 条工作流
                              </el-tag>
                            </div>
                            <div class="process-title-meta">
                              <span>{{ process.timeRangeText || buildTimeRangeTextFromWorkflows(process.workflows) }}</span>
                              <span
                                v-if="process.statusSummary"
                                class="status-summary"
                              >
                                {{ process.statusSummary }}
                              </span>
                            </div>
                          </div>
                        </template>
                        
                       
                        
                        <el-table
                          :data="process.workflows || []"
                          size="small"
                          border
                          class="workflow-inner-table"
                          :header-cell-style="{background: '#fafafa', color: '#606266'}"
                          :empty-text="process.processLoaded && (process.workflows || []).length === 0 ? '暂无工作流数据' : ' '"
                          v-loading="process.loading"
                        >
                          <el-table-column type="index" width="60" />
                          <el-table-column prop="jobId" label="JobID" min-width="180" show-overflow-tooltip>
                            <template #default="{ row: workflow }">
                              <div class="workflow-id">
                                <i class="el-icon-document workflow-icon"></i>
                                <span>{{ workflow.jobId || '-' }}</span>
                              </div>
                            </template>
                          </el-table-column>
                          <el-table-column prop="processTypeName" label="处理级别" width="160">
                            <template #default="{ row: workflow }">
                              <el-tag size="small">{{ workflow.processTypeName || '任务组' }}</el-tag>
                            </template>
                          </el-table-column>
                          <el-table-column label="状态" width="150" align="center">
                            <template #default="{ row: workflow }">
                              <el-tag 
                                :type="getStatusType(workflow.status)" 
                                size="small"
                                :class="getStatusTagClass(workflow.status)"
                                effect="dark"
                              >
                                <i :class="getStatusIcon(workflow.status)" class="status-icon"></i>
                                {{ getStatusText(workflow.status, workflow.currentModule) }}
                              </el-tag>
                            </template>
                          </el-table-column>
                          <el-table-column prop="currentModule" label="当前模块" width="150" show-overflow-tooltip>
                            <template #default="{ row: workflow }">
                              {{ workflow.currentModule || '-' }}
                            </template>
                          </el-table-column>
                          <el-table-column prop="submitDate" label="提交时间" width="170" />
                          <el-table-column prop="finishDate" label="结束时间" width="170" />
                          <el-table-column label="运行时长" width="140" align="center">
                            <template #default="{ row: workflow }">
                              {{ calculateDuration(workflow.startTime, workflow.endTime) }}
                            </template>
                          </el-table-column>
                          <el-table-column label="操作" width="120" align="center" fixed="right">
                            <template #default="{ row: workflow }">
                              <el-button 
                                size="mini" 
                                type="primary" 
                                icon="el-icon-view"
                                @click="viewWorkflowDetail(workflow)"
                              >
                                详情
                              </el-button>
                            </template>
                          </el-table-column>
                        </el-table>
                        <div 
                          class="process-pagination"
                          v-if="(process.total || 0) > (process.pageSize || 10)"
                        >
                          <el-pagination
                            small
                            layout="prev, pager, next"
                            :page-size="process.pageSize || 10"
                            :current-page="process.pageNum || 1"
                            :total="process.total || 0"
                            @current-change="page => handleProcessPageChange(row, process, page)"
                          />
                        </div>
                      </el-collapse-item>
                    </el-collapse>
                  </div>
                  <el-empty 
                    v-else-if="!isTaskProcessLoading(row.taskId)" 
                    description="暂无工作流数据" 
                    :image-size="120" 
                  />
                </div>
              </template>
            </el-table-column>

            <el-table-column prop="taskId" label="任务ID" min-width="240" show-overflow-tooltip>
              <template #default="{ row }">
                <div class="task-summary-cell">
                  <i class="el-icon-folder task-icon"></i>
                  <div class="task-summary-text">
                    <div class="task-id">{{ row.taskId }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="jobId" label="最新JobID" min-width="200" show-overflow-tooltip>
              <template #default="{ row }">
                <span class="job-id-text">{{ row.jobId || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="详细信息" width="180" align="center">
              <template #default="{ row }">
                <el-tag size="small" type="info" v-if="row.processLoaded">
                  {{ row.processTypeCount || 0 }} 类型 / {{ row.workflowCount || 0 }} 工作流
                </el-tag>
                <el-tag size="small" type="info" v-else>
                  点击展开查看
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态概览" min-width="220">
              <template #default="{ row }">
                <span class="status-summary" v-if="row.processLoaded && row.statusSummary">{{ row.statusSummary }}</span>
                <span v-else-if="row.processLoaded">-</span>
                <span v-else class="placeholder-text">展开后显示</span>
              </template>
            </el-table-column>
          </el-table>

          <!-- 空状态 -->
          <div v-if="hierarchicalTableData.length === 0" class="empty-state">
            <i class="fas fa-inbox"></i>
            <p>暂无分级任务数据</p>
          </div>
          
          <!-- 分页组件 -->
          <div class="pagination-wrapper" v-if="hierarchicalTotal > 0">
            <el-pagination
              @size-change="handleHierarchicalSizeChange"
              @current-change="handleHierarchicalPageChange"
              :current-page="hierarchicalPageNum"
              :page-sizes="[10, 20, 50, 100]"
              :page-size="hierarchicalPageSize"
              :total="hierarchicalTotal"
              layout="total, sizes, prev, pager, next, jumper"
            />
          </div>
        </div>

        <!-- 工作流步骤详情面板（底部展开） -->
        <transition name="slide-up">
          <div v-if="workflowDetailVisible" class="workflow-detail-panel">
            <div class="detail-panel-header">
              <h3>工作流步骤详情 - {{ getTaskDetailId() }}</h3>
              <el-button 
                type="text" 
                icon="el-icon-close" 
                @click="closeWorkflowDetail"
                class="close-btn"
              ></el-button>
            </div>
            
            <!-- 流程图 -->
            <div class="workflow-steps-flow">
              <div 
                v-for="(step, index) in workflowSteps"
                :key="index"
                class="flow-step"
                :class="{ 'completed': step.status === 'completed' }"
              >
                <div class="step-circle">
                  <i v-if="step.status === 'completed'" class="fas fa-check"></i>
                </div>
                <div class="step-label">{{ step.name }}</div>
                <div class="step-line" v-if="index < workflowSteps.length - 1"></div>
              </div>
            </div>
            
            <!-- 步骤详情列表 -->
            <div class="workflow-steps-detail">
              <div 
                v-for="(step, index) in workflowSteps"
                :key="index"
                class="step-detail-item"
              >
                <div class="step-detail-header">
                  <span class="step-name">{{ step.name }}</span>
                  <el-tag 
                    :type="step.status === 'completed' ? 'success' : 'info'" 
                    size="small"
                  >
                    {{ step.status === 'completed' ? '已完成' : '进行中' }}
                  </el-tag>
                </div>
                <div class="step-detail-content">
                  <div class="detail-row" v-if="step.completeTime">
                    <span class="detail-label">完成时间:</span>
                    <span class="detail-value">{{ step.completeTime }}</span>
                  </div>
                  <div class="detail-row" v-if="step.inputData">
                    <span class="detail-label">输入数据:</span>
                    <span class="detail-value">{{ step.inputData }}</span>
                  </div>
                  <div class="detail-row" v-if="step.archivePath">
                    <span class="detail-label">归档路径:</span>
                    <span class="detail-value">{{ step.archivePath }}</span>
                  </div>
                  <div class="detail-row" v-if="step.pairResult">
                    <span class="detail-label">配对结果:</span>
                    <span class="detail-value">{{ step.pairResult }}</span>
                  </div>
                  <div class="detail-row" v-if="step.uploadTarget">
                    <span class="detail-label">上传目标:</span>
                    <span class="detail-value">{{ step.uploadTarget }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </transition>
      </div>
    </div>

    <!-- 任务详情对话框 -->
    <el-dialog
      title="任务详情"
      :visible.sync="detailDialogVisible"
      width="70%"
      :before-close="handleDetailClose"
    >
      <div v-if="selectedTask" class="task-detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="JobID">{{ selectedTask.jobId }}</el-descriptions-item>
          <el-descriptions-item label="处理级别">{{ selectedTask.processTypeName }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(selectedTask.status)">
              {{ getStatusText(selectedTask.status, selectedTask.currentModule) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ selectedTask.submitDate }}</el-descriptions-item>
          <el-descriptions-item label="当前模块">{{ selectedTask.currentModule || '-' }}</el-descriptions-item>
          <el-descriptions-item label="模块ID">{{ selectedTask.moduleId || '-' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 子环节详情 -->
        <div v-if="selectedTask.subSteps && selectedTask.subSteps.length > 0" class="sub-steps-detail">
          <h3>子环节详情</h3>
          <el-table :data="selectedTask.subSteps" border>
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="name" label="环节名称" />
            <el-table-column prop="status" label="状态" width="120" align="center">
              <template slot-scope="scope">
                <el-tag :type="getStepStatusType(scope.row.status)" size="small">
                  {{ getStepStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="160" />
            <el-table-column prop="endTime" label="结束时间" width="160" />
            <el-table-column prop="duration" label="耗时" width="100" />
          </el-table>
        </div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="detailDialogVisible = false">关 闭</el-button>
      </span>
    </el-dialog>

    <!-- 任务日志对话框 -->
    <el-dialog
      title="任务日志"
      :visible.sync="logDialogVisible"
      width="80%"
      :before-close="handleLogClose"
    >
      <div v-if="selectedTask" class="task-log-content">
        <div class="log-header">
          <span>JobID: {{ selectedTask.jobId }}</span>
          <el-button size="small" @click="downloadLog">
            <i class="fas fa-download"></i> 下载日志
          </el-button>
        </div>
        <div class="log-viewer">
          <pre>{{ taskLog }}</pre>
        </div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="logDialogVisible = false">关 闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
// 导入processType配置和request工具
import processTypeConfig from '@/config/processTypeConfig.js'
import request from '@/utils/request'

const formatDateString = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const createDefaultDateRange = () => {
  const today = new Date()
  const tomorrow = new Date(today)
  tomorrow.setDate(today.getDate() + 1)
  return [formatDateString(today), formatDateString(tomorrow)]
}

const toJobIdLowerBound = (dateStr) => {
  if (!dateStr) return null
  const compact = dateStr.replace(/-/g, '')
  if (compact.length !== 8) return null
  return `vrs${compact}000000`
}

const toJobIdUpperBound = (dateStr) => {
  if (!dateStr) return null
  const date = new Date(dateStr)
  if (Number.isNaN(date.getTime())) return null
  const nextDay = new Date(date)
  nextDay.setDate(date.getDate() + 1)
  const compact = formatDateString(nextDay).replace(/-/g, '')
  return `vrs${compact}000000`
}

export default {
  name: 'TaskManagement',
  data() {
    const defaultDateRange = createDefaultDateRange()
    return {
      viewMode: 'traditional',
      loading: false,
      
      // 传统任务视图
      traditionalTasks: [],
      traditionalFilter: {
        jobId: '',
        status: '',
        processType: '',
        dateRange: null  // 默认不限制日期（全部时间）
      },
      currentPage: 1,
      pageSize: 20,
      totalTasks: 0,
      hasQueried: false,  // 标记是否已查询过
      
      // 分级任务视图
      hierarchicalTasks: [],
      hierarchicalTaskIds: [], // 存储从传统任务接口返回的去重后的 taskid 列表
      hierarchicalFilter: {
        taskId: '',
        processType: '',
        status: '',
        dateRange: null  // 默认不限制日期（全部时间）
      },
      hierarchicalPageNum: 1,
      hierarchicalPageSize: 20,
      hierarchicalTotal: 0,
      hierarchicalHasQueried: false,  // 标记是否已查询过
      workflowDetailVisible: false,
      selectedTaskDetail: null,
      workflowSteps: [],
      processLoadingMap: {},
      
      // 处理级别选项
      processTypeOptions: [],
      
      // 对话框
      detailDialogVisible: false,
      logDialogVisible: false,
      selectedTask: null,
      taskLog: '',
      defaultDateRange
    }
  },
  
  computed: {
    paginatedTraditionalTasks() {
      return this.traditionalTasks
    },
    
    filteredHierarchicalTasks() {
      const keyword = (this.hierarchicalFilter.taskId || '').trim()
      if (!keyword) {
        return this.hierarchicalTasks
      }
      return this.hierarchicalTasks.filter(group => group.taskId && group.taskId.includes(keyword))
    },
    
    // 计算分级任务总数（用于分页）- 使用后端返回的总数
    hierarchicalTotalComputed() {
      return this.hierarchicalTotal || 0
    },
    
    hierarchicalTableData() {
      return this.filteredHierarchicalTasks
    }
  },
  
  watch: {
    // 视图切换不再自动加载数据，用户需要点击查询按钮
    viewMode(newVal) {
      // 切换视图时不自动查询，等待用户点击查询按钮
    }
  },
  
  mounted() {
    this.initProcessTypeOptions()
    // 初始页面加载不查询，用户点击查询按钮时才查询
  },
  
  methods: {
    // 初始化处理级别选项
    initProcessTypeOptions() {
      this.processTypeOptions = Object.keys(processTypeConfig).map(key => ({
        value: key,
        label: processTypeConfig[key]
      }))
    },
    
    // 已移除自动加载，改为用户点击查询按钮时才查询
    
    // 加载传统任务 - 从后端API获取真实数据
    async loadTraditionalTasks(options = {}) {
      const resetPage = options.resetPage === true
      const showMessage = options.showMessage === true
      if (resetPage) {
        this.currentPage = 1
      }
      this.loading = true
      try {
        const params = {
          pageNum: this.currentPage,
          pageSize: this.pageSize
        }
        if (this.traditionalFilter.jobId) {
          params.jobId = this.traditionalFilter.jobId
        }
        if (this.traditionalFilter.status) {
          params.status = this.traditionalFilter.status
        }
        if (this.traditionalFilter.processType !== undefined && this.traditionalFilter.processType !== '') {
          params.processType = String(this.traditionalFilter.processType)
        }
        // 添加日期范围条件（如果选择了日期）
        if (this.traditionalFilter.dateRange && this.traditionalFilter.dateRange.length === 2) {
          params.startDate = this.traditionalFilter.dateRange[0]
          params.endDate = this.traditionalFilter.dateRange[1]
          
          const jobIdStartVal = toJobIdLowerBound(this.traditionalFilter.dateRange[0])
          const jobIdEndVal = toJobIdUpperBound(this.traditionalFilter.dateRange[1])
          if (jobIdStartVal) {
            params.jobIdStart = jobIdStartVal
          }
          if (jobIdEndVal) {
            params.jobIdEnd = jobIdEndVal
          }
        }
         
        const response = await request.get('/tasks/traditional', { params })
        
        if (response.data.code === 200) {
          const result = response.data.data || {}
          this.traditionalTasks = result.data || []
          this.totalTasks = result.total || this.traditionalTasks.length
          this.hasQueried = true  // 标记已查询
          // 接收分级任务数据（去重后的 taskid 列表）
          if (result.hierarchicalData && Array.isArray(result.hierarchicalData)) {
            this.hierarchicalTaskIds = result.hierarchicalData
            // 如果当前在分级任务视图，更新分级任务显示
            if (this.viewMode === 'hierarchical') {
              this.updateHierarchicalTasksFromIds()
            }
          }
          // 只在查询时显示消息，分页切换时不显示
          if (showMessage) {
            this.$message.success(`查询成功，共 ${this.totalTasks} 条记录`)
          }
        } else {
          this.$message.error(response.data.message || '加载任务失败')
          this.traditionalTasks = []
          this.totalTasks = 0
        }
      } catch (error) {
        console.error('加载传统任务失败:', error)
        this.$message.error('加载任务失败：' + (error.message || '网络错误'))
        this.traditionalTasks = []
        this.totalTasks = 0
      } finally {
        this.loading = false
      }
    },
    
    // 加载分级任务 - 调用分级任务接口
    async loadHierarchicalTasks(options = {}) {
      const resetPage = options.resetPage === true
      const showMessage = options.showMessage !== false
      if (resetPage) {
        this.hierarchicalPageNum = 1
      }
      this.loading = true
      try {
        const params = {
          pageNum: this.hierarchicalPageNum,
          pageSize: this.hierarchicalPageSize
        }
        
        // 添加筛选条件
        if (this.hierarchicalFilter.taskId) {
          params.taskId = this.hierarchicalFilter.taskId
        }
        if (this.hierarchicalFilter.processType) {
          params.processType = this.hierarchicalFilter.processType
        }
        if (this.hierarchicalFilter.status) {
          params.status = this.hierarchicalFilter.status
        }
        
        // 添加日期范围条件
        // 注意：当 dateRange 为 null 时，表示"全部时间"，不添加日期限制
        if (this.hierarchicalFilter.dateRange && this.hierarchicalFilter.dateRange.length === 2) {
          const jobIdStartVal = toJobIdLowerBound(this.hierarchicalFilter.dateRange[0])
          const jobIdEndVal = toJobIdUpperBound(this.hierarchicalFilter.dateRange[1])
          if (jobIdStartVal) {
            params.jobIdStart = jobIdStartVal
          }
          if (jobIdEndVal) {
            params.jobIdEnd = jobIdEndVal
          }
        }
         
        // 调用分级任务接口
        const response = await request.get('/tasks/hierarchical', { params })
        
        if (response.data.code === 200) {
          const result = response.data.data || {}
          const data = result.data || []
          
          // 后端返回轻量级taskId列表，点击时再加载详细数据
          this.hierarchicalTasks = data.map(taskGroup => ({
            taskId: taskGroup.taskId,
            jobId: taskGroup.jobId,
            // 不再从后端获取这些字段，展开时才加载
            workflowCount: null,
            processTypeCount: null,
            timeRangeText: null,
            statusSummary: null,
            processList: null,
            processLoaded: false,  // 标记为未加载
            expanded: false
          }))
          
          this.hierarchicalTotal = result.total || 0
          this.hierarchicalHasQueried = true  // 标记已查询
          
          if (showMessage) {
            this.$message.success(`查询成功，共 ${this.hierarchicalTotal} 个任务`)
          }
        } else {
          this.$message.error(response.data.message || '加载任务失败')
          this.hierarchicalTasks = []
          this.hierarchicalTotal = 0
        }
      } catch (error) {
        console.error('加载分级任务失败:', error)
        this.$message.error('加载任务失败：' + (error.message || '网络错误'))
        this.hierarchicalTasks = []
        this.hierarchicalTotal = 0
      } finally {
        this.loading = false
      }
    },
    
    // 将 taskid 列表转换为分级任务显示格式
    updateHierarchicalTasksFromIds() {
      this.hierarchicalTasks = this.hierarchicalTaskIds.map(item => ({
        taskId: item.taskid || item.taskId,
        jobId: item.jobid || item.jobId,
        processTypeCount: null,
        workflowCount: null,
        timeRangeText: '-',
        statusSummary: '',
        processList: null,
        processLoaded: false
      }))
      this.processLoadingMap = {}
      // 更新总数，用于分页显示
      this.hierarchicalTotal = this.hierarchicalTasks.length
    },
    
    handleTaskExpand(row, expanded) {
      if (!expanded || !row) {
        return
      }
      // 如果已加载过，不重复请求
      if (row.processLoaded) {
        return
      }
      // 加载该taskId的详细数据（带筛选条件）
      this.loadTaskProcesses(row)
    },
    
    isTaskProcessLoading(taskId) {
      return !!this.processLoadingMap[taskId]
    },
    
    async loadTaskProcesses(row) {
      const taskId = row?.taskId
      if (!taskId || this.isTaskProcessLoading(taskId)) {
        return
      }
      this.$set(this.processLoadingMap, taskId, true)
      try {
        // 传递筛选条件：继承查询时的筛选条件
        const params = {}
        if (this.hierarchicalFilter.processType) {
          params.processType = this.hierarchicalFilter.processType
        }
        if (this.hierarchicalFilter.status) {
          params.status = this.hierarchicalFilter.status
        }
        
        const response = await request.get(`/tasks/hierarchical/${encodeURIComponent(taskId)}/processes`, { params })
        if (response.data.code === 200) {
          this.applyTaskProcessData(row, response.data.data || {})
        } else {
          this.$message.error(response.data.message || '加载处理类别失败')
        }
      } catch (error) {
        console.error('加载处理类别失败:', error)
        this.$message.error('加载处理类别失败：' + (error.message || '网络错误'))
      } finally {
        this.$delete(this.processLoadingMap, taskId)
      }
    },
    
    applyTaskProcessData(row, payload) {
      const rawProcessList = payload.processList || []
      const normalizedList = rawProcessList.map((process, index) => {
        const processType = process.processType || process.processTypeKey || ''
        const workflows = Array.isArray(process.workflows) ? process.workflows : []
        return {
          processType,
          processTypeName: process.processTypeName || this.resolveProcessTypeName({ processTypeName: process.processTypeName, processType }),
          workflowCount: process.workflowCount != null ? process.workflowCount : workflows.length,
          timeRangeText: process.timeRangeText || this.buildTimeRangeTextFromWorkflows(workflows),
          statusSummary: process.statusSummary || this.buildStatusSummary(this.buildStatusCounterFromWorkflows(workflows)),
          processKey: process.processKey || `process-${row.taskId}-${processType || index}`,
          workflows: [],
          pageNum: 1,
          pageSize: 10,
          total: process.workflowCount != null ? process.workflowCount : workflows.length,
          processLoaded: false,
          loading: false
        }
      })
      this.$set(row, 'processList', normalizedList)
      this.$set(row, 'processTypeCount', payload.processTypeCount != null ? payload.processTypeCount : normalizedList.length)
      this.$set(row, 'workflowCount', payload.workflowCount != null ? payload.workflowCount : this.countWorkflows(normalizedList))
      this.$set(row, 'timeRangeText', payload.timeRangeText || this.buildTaskTimeRangeFromProcesses(normalizedList))
      this.$set(row, 'statusSummary', payload.statusSummary || this.buildTaskStatusSummary(normalizedList))
      this.$set(row, 'processLoaded', true)
    },
    
    countWorkflows(processList = []) {
      return processList.reduce((sum, process) => {
        if (process.workflowCount != null) {
          return sum + Number(process.workflowCount)
        }
        const workflows = process.workflows || []
        return sum + workflows.length
      }, 0)
    },
    
    handleProcessCollapseChange(taskRow, activeName) {
      if (!activeName || !taskRow || !Array.isArray(taskRow.processList)) {
        return
      }
      // 找到展开的process（activeName 可能是 processKey 或 processType）
      const process = taskRow.processList.find(p => 
        p.processKey === activeName || p.processType === activeName
      )
      if (!process) {
        console.warn('未找到匹配的process:', activeName, taskRow.processList)
        return
      }
      // 如果workflow数据未加载，则请求加载第一页
      // 使用 processLoaded 标记来判断是否已经加载过，而不是判断 workflows 是否为空
      if (!process.processLoaded) {
        this.loadProcessWorkflows(taskRow, process, { pageNum: 1 })
      }
    },
    
    handleProcessPageChange(taskRow, process, page) {
      // 发送请求加载对应页的数据
      if (!process || !taskRow) return
      this.loadProcessWorkflows(taskRow, process, { pageNum: page })
    },
    
    async loadProcessWorkflows(taskRow, process, options = {}) {
      const taskId = taskRow?.taskId
      const processType = process?.processType
      if (!taskId || !processType) {
        return
      }
      const targetPage = options.pageNum || process.pageNum || 1
      const pageSize = process.pageSize || 10
      this.$set(process, 'loading', true)
      try {
        // 构建请求参数，包含分页和筛选条件
        const params = {
          pageNum: targetPage,
          pageSize
        }
        // 继承查询时的筛选条件（注意：不传递processType，因为URL已经包含了）
        if (this.hierarchicalFilter.status) {
          params.status = this.hierarchicalFilter.status
        }
        
        const response = await request.get(
          `/tasks/hierarchical/${encodeURIComponent(taskId)}/processes/${encodeURIComponent(processType)}/workflows`,
          { params }
        )
        if (response.data.code === 200) {
          const result = response.data.data || {}
          const workflows = (result.data || []).map(item => {
            const startTime = item.startTime || item.submitDate || ''
            const endTime = item.endTime || item.finishDate || ''
            return {
              ...item,
              startTime,
              endTime,
              submitDate: item.submitDate || startTime,
              finishDate: item.finishDate || endTime,
              processTypeName: item.processTypeName || process.processTypeName
            }
          })
          this.$set(process, 'workflows', workflows)
          this.$set(process, 'pageNum', result.pageNum || targetPage)
          this.$set(process, 'pageSize', result.pageSize || pageSize)
          const total = result.total != null ? result.total : process.total || workflows.length
          this.$set(process, 'total', total)
          this.$set(process, 'workflowCount', total)
          this.$set(process, 'processLoaded', true)
          if (!process.timeRangeText || process.timeRangeText === '-') {
            this.$set(process, 'timeRangeText', this.buildTimeRangeTextFromWorkflows(workflows))
          }
          if (!process.statusSummary) {
            this.$set(process, 'statusSummary', this.buildStatusSummary(this.buildStatusCounterFromWorkflows(workflows)))
          }
        } else {
          this.$message.error(response.data.message || '加载工作流失败')
        }
      } catch (error) {
        console.error('加载工作流失败:', error)
        this.$message.error('加载工作流失败：' + (error.message || '网络错误'))
      } finally {
        this.$set(process, 'loading', false)
      }
    },
    
    // 重置传统任务筛选
    async searchTraditionalTasks() {
      // 检查是否选择了时间范围
      if (!this.traditionalFilter.dateRange || this.traditionalFilter.dateRange.length === 0) {
        try {
          await this.$confirm(
            '未设置时间范围，系统共有过多多万条任务数据，查询可能较慢。是否继续查询？',
            '数据量提示',
            {
              confirmButtonText: '继续查询',
              cancelButtonText: '取消',
              type: 'warning'
            }
          )
          // 用户确认，继续查询
          this.loadTraditionalTasks({ resetPage: true, showMessage: true })
        } catch {
          // 用户取消，不执行查询
          this.$message.info('已取消查询，建议设置时间范围以提高查询速度')
        }
      } else {
        // 有时间范围，直接查询
        this.loadTraditionalTasks({ resetPage: true, showMessage: true })
      }
    },
    
    resetTraditionalFilter() {
      this.traditionalFilter = {
        jobId: '',
        status: '',
        processType: '',
        dateRange: null
      }
      this.pageSize = 20
      this.currentPage = 1
      this.traditionalTasks = []
      this.totalTasks = 0
      this.hasQueried = false
      this.$message.info('已重置筛选条件，请点击查询按钮')
    },
    
    // 查询分级任务（重置页码）
    async searchHierarchicalTasks() {
      // 检查是否选择了时间范围
      if (!this.hierarchicalFilter.dateRange || this.hierarchicalFilter.dateRange.length === 0) {
        try {
          await this.$confirm(
            '未设置时间范围，系统共有过多条任务数据，查询可能较慢。是否继续查询？',
            '数据量提示',
            {
              confirmButtonText: '继续查询',
              cancelButtonText: '取消',
              type: 'warning'
            }
          )
          // 用户确认，继续查询
          this.loadHierarchicalTasks({ resetPage: true, showMessage: true })
        } catch {
          // 用户取消，不执行查询
          this.$message.info('已取消查询，建议设置时间范围以提高查询速度')
        }
      } else {
        // 有时间范围，直接查询
        this.loadHierarchicalTasks({ resetPage: true, showMessage: true })
      }
    },
    
    // 重置分级任务筛选
    resetHierarchicalFilter() {
      this.hierarchicalFilter = {
        taskId: '',
        processType: '',
        status: '',
        dateRange: null
      }
      this.hierarchicalTasks = []
      this.hierarchicalTotal = 0
      this.hierarchicalHasQueried = false
      this.$message.info('已重置筛选条件，请点击查询按钮')
    },
    
    // 应用日期筛选
    applyDateFilter() {
      this.loadHierarchicalTasks()
    },
    
    // 快捷日期选择
    setQuickDate(type) {
      const today = new Date()
      let startDate, endDate
      
      switch(type) {
        case 'all':
          this.hierarchicalFilter.dateRange = null
          break
        case 'today':
          startDate = endDate = this.formatDate(today)
          this.hierarchicalFilter.dateRange = [startDate, endDate]
          break
        case 'week':
          const weekStart = new Date(today)
          weekStart.setDate(today.getDate() - today.getDay())
          startDate = this.formatDate(weekStart)
          endDate = this.formatDate(today)
          this.hierarchicalFilter.dateRange = [startDate, endDate]
          break
        case 'month':
          startDate = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-01`
          endDate = this.formatDate(today)
          this.hierarchicalFilter.dateRange = [startDate, endDate]
          break
      }
      
      // 快捷日期选择不自动查询，用户需点击查询按钮
      // this.applyDateFilter()
    },
    
    // 格式化日期
    formatDate(date) {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    
    // 计算运行时长
    calculateDuration(startTime, endTime) {
      if (!startTime) return '-'
      if (!endTime || endTime === '-') {
        const start = new Date(startTime.replace(' ', 'T'))
        const now = new Date()
        const diff = Math.floor((now - start) / 1000)
        return this.formatDuration(diff)
      }
      
      const start = new Date(startTime.replace(' ', 'T'))
      const end = new Date(endTime.replace(' ', 'T'))
      const diff = Math.floor((end - start) / 1000)
      return this.formatDuration(diff)
    },
    
    // 格式化时长
    formatDuration(seconds) {
      if (seconds < 60) return `${seconds}秒`
      const minutes = Math.floor(seconds / 60)
      const secs = seconds % 60
      if (minutes < 60) return `${minutes}分${secs}秒`
      const hours = Math.floor(minutes / 60)
      const mins = minutes % 60
      return `${hours}小时${mins}分`
    },
    
    formatTaskSummaryMeta(row) {
      const processCount = row.processTypeCount != null ? row.processTypeCount : '--'
      const workflowCount = row.workflowCount != null ? row.workflowCount : '--'
      return `${processCount} 个处理类型 · ${workflowCount} 条工作流`
    },
    
    buildTaskTimeRangeFromProcesses(processList = []) {
      let start = null
      let end = null
      processList.forEach(process => {
        const textRange = this.extractRangeFromText(process.timeRangeText)
        start = this.pickEarlierTime(start, textRange.start)
        end = this.pickLaterTime(end, textRange.end)
        if ((!textRange.start || !textRange.end) && process.workflows && process.workflows.length) {
          const computed = this.computeWorkflowTimeRange(process.workflows)
          start = this.pickEarlierTime(start, computed.start)
          end = this.pickLaterTime(end, computed.end)
        }
      })
      return this.buildTimeRangeText(start, end)
    },
    
    buildTaskStatusSummary(processList = []) {
      const counter = {}
      processList.forEach(process => {
        (process.workflows || []).forEach(workflow => {
          const status = workflow.status || 'UNKNOWN'
          counter[status] = (counter[status] || 0) + 1
        })
      })
      return this.buildStatusSummary(counter)
    },
    
    buildTimeRangeTextFromWorkflows(workflows = []) {
      const range = this.computeWorkflowTimeRange(workflows)
      return this.buildTimeRangeText(range.start, range.end)
    },
    
    computeWorkflowTimeRange(workflows = []) {
      let start = null
      let end = null
      workflows.forEach(item => {
        start = this.pickEarlierTime(start, item.startTime || item.submitDate || '')
        end = this.pickLaterTime(end, item.endTime || item.finishDate || '')
      })
      return { start, end }
    },
    
    resolveProcessTypeName(item) {
      if (item.processTypeName) {
        return item.processTypeName
      }
      const processTypeKey = item.processType || item.processtype
      if (processTypeKey && processTypeConfig[processTypeKey]) {
        return processTypeConfig[processTypeKey]
      }
      if (processTypeKey) {
        return `处理类型-${processTypeKey}`
      }
      return '未分类处理类型'
    },
    
    extractRangeFromText(text) {
      if (!text || text === '-' || !text.includes('~')) {
        return { start: null, end: null }
      }
      const [startRaw, endRaw] = text.split('~').map(part => part.trim())
      const start = startRaw === '-' ? null : startRaw
      const end = endRaw === '-' ? null : endRaw
      return { start, end }
    },
    
    generateWorkflowKey(taskId, processTypeName, jobId) {
      const safeTaskId = taskId || 'unknown-task'
      const safeProcess = processTypeName || 'unknown-process'
      const safeJobId = jobId || `${Date.now()}-${Math.random()}`
      return `workflow-${safeTaskId}-${safeProcess}-${safeJobId}`
    },
    
    pickEarlierTime(current, candidate) {
      if (!candidate) return current
      if (!current) return candidate
      const currentTs = this.timeToTimestamp(current)
      const candidateTs = this.timeToTimestamp(candidate)
      if (candidateTs === null) return current
      if (currentTs === null) return candidate
      return candidateTs < currentTs ? candidate : current
    },
    
    pickLaterTime(current, candidate) {
      if (!candidate) return current
      if (!current) return candidate
      const currentTs = this.timeToTimestamp(current)
      const candidateTs = this.timeToTimestamp(candidate)
      if (candidateTs === null) return current
      if (currentTs === null) return candidate
      return candidateTs > currentTs ? candidate : current
    },
    
    timeToTimestamp(value) {
      if (!value) return null
      const normalized = value.includes('T') ? value : value.replace(' ', 'T')
      const date = new Date(normalized)
      const ts = date.getTime()
      return Number.isNaN(ts) ? null : ts
    },
    
    buildStatusCounterFromWorkflows(workflows = []) {
      return workflows.reduce((acc, wf) => {
        const status = wf.status || 'UNKNOWN'
        acc[status] = (acc[status] || 0) + 1
        return acc
      }, {})
    },
    
    buildStatusSummary(counter = {}) {
      const entries = Object.entries(counter).filter(([, count]) => count > 0)
      if (!entries.length) return ''
      return entries
        .sort((a, b) => b[1] - a[1])
        .map(([status, count]) => `${this.formatStatusLabel(status)} × ${count}`)
        .join(' | ')
    },
    
    formatStatusSummary(summary = '') {
      if (!summary) return []
      return summary
        .split('|')
        .map(item => item.trim())
        .filter(Boolean)
    },
    
    formatProcessUpdateTime(process) {
      if (!process) return '—'
      const workflows = process.workflows || []
      let latest = null
      if (workflows.length) {
        workflows.forEach(workflow => {
          const finish = workflow.finishDate || workflow.endTime || ''
          const submit = workflow.submitDate || workflow.startTime || ''
          latest = this.pickLaterTime(latest, finish || submit)
        })
      }
      if (!latest && process.timeRangeText) {
        const range = this.extractRangeFromText(process.timeRangeText)
        latest = range.end || range.start || null
      }
      return latest || '—'
    },
    
    formatStatusLabel(status) {
      if (!status || status === 'UNKNOWN') return '未知'
      return this.getStatusText(status, null) || status
    },
    
    buildTimeRangeText(startTime, endTime) {
      if (startTime && endTime) {
        return `${startTime} ~ ${endTime}`
      }
      if (startTime) {
        return `${startTime} ~ -`
      }
      if (endTime) {
        return `- ~ ${endTime}`
      }
      return '-'
    },
    
    // 获取状态样式
    getStatusStyle(status) {
      if (status === 'FI' || status === '已完成') {
        return { color: '#52c41a' }
      } else if (status === 'RUNNING' || (status && status.startsWith('R'))) {
        return { color: '#faad14' }
      }
      return {}
    },
    
    // 获取状态标签样式类
    getStatusTagClass(status) {
      if (!status) return 'status-default'
      if (status === 'FI' || status === '已完成') {
        return 'status-success'
      }
      // R开头表示运行中（R1, R2等）
      if (status === 'RUNNING' || status.startsWith('R')) {
        return 'status-running'
      }
      if (status === 'FA' || status === 'ER' || status === 'FAILED') {
        return 'status-failed'
      }
      if (status === 'W' || status === '等待中') {
        return 'status-default'
      }
      return 'status-default'
    },
    
    // 获取状态图标
    getStatusIcon(status) {
      if (!status) return 'el-icon-time'
      if (status === 'FI' || status === '已完成') {
        return 'el-icon-success'
      }
      // R开头表示运行中（R1, R2等）
      if (status === 'RUNNING' || status.startsWith('R')) {
        return 'el-icon-loading'
      }
      if (status === 'FA' || status === 'ER' || status === 'FAILED') {
        return 'el-icon-error'
      }
      if (status === 'W' || status === '等待中') {
        return 'el-icon-time'
      }
      return 'el-icon-time'
    },
    
    // 查看工作流详情
    viewWorkflowDetail(task) {
      this.selectedTaskDetail = task
      this.workflowDetailVisible = true
      
      // 根据任务数据生成工作流步骤
      // 这里可以根据实际数据调整步骤信息
      this.workflowSteps = this.generateWorkflowSteps(task)
    },
    
    // 关闭工作流详情
    closeWorkflowDetail() {
      this.workflowDetailVisible = false
      this.selectedTaskDetail = null
      this.workflowSteps = []
    },
    
    // 生成工作流步骤（根据实际数据调整）
    generateWorkflowSteps(task) {
      // 默认工作流步骤
      const defaultSteps = [
        { name: '辐射校正', status: 'completed', completeTime: task.submitDate },
        { name: '归档', status: 'completed', archivePath: '-' },
        { name: '虚拟载荷配对', status: 'completed', pairResult: '-' },
        { name: '上传', status: 'completed', uploadTarget: '-' }
      ]
      
      // 如果有子环节数据，使用子环节数据
      if (task.rawData && task.rawData.subSteps && task.rawData.subSteps.length > 0) {
        return task.rawData.subSteps.map((step, index) => {
          const stepNames = ['辐射校正', '归档', '虚拟载荷配对', '上传']
          return {
            name: step.name || stepNames[index] || `步骤${index + 1}`,
            status: step.status === 'FI' ? 'completed' : 'running',
            completeTime: task.finishDate,
            inputData: step.inputData,
            archivePath: step.archivePath,
            pairResult: step.pairResult,
            uploadTarget: step.uploadTarget
          }
        })
      }
      
      // 根据任务状态调整步骤状态
      if (task.status === 'FI') {
        defaultSteps.forEach(step => {
          step.status = 'completed'
          step.completeTime = task.finishDate || task.submitDate
        })
      } else if (task.status && task.status.startsWith('R')) {
        // 运行中，根据当前模块判断哪个步骤在运行
        const runningIndex = this.getRunningStepIndex(task.currentModule)
        defaultSteps.forEach((step, index) => {
          step.status = index <= runningIndex ? 'completed' : 'running'
          if (index < runningIndex) {
            step.completeTime = task.submitDate
          }
        })
      }
      
      return defaultSteps
    },
    
    // 获取当前运行的步骤索引
    getRunningStepIndex(moduleName) {
      if (!moduleName) return 0
      const stepMap = {
        '辐射': 0,
        '归档': 1,
        '配对': 2,
        '上传': 3
      }
      for (const [key, index] of Object.entries(stepMap)) {
        if (moduleName.includes(key)) {
          return index
        }
      }
      return 0
    },
    
    // 获取任务详情ID
    getTaskDetailId() {
      if (!this.selectedTaskDetail) return ''
      return this.selectedTaskDetail.jobId || this.selectedTaskDetail.taskId || ''
    },
    
    // 刷新任务
    async refreshTraditionalTasks() {
      // 检查是否选择了时间范围
      if (!this.traditionalFilter.dateRange || this.traditionalFilter.dateRange.length === 0) {
        try {
          await this.$confirm(
            '未设置时间范围，系统共有过多条任务数据，查询可能较慢。是否继续刷新？',
            '数据量提示',
            {
              confirmButtonText: '继续刷新',
              cancelButtonText: '取消',
              type: 'warning'
            }
          )
          this.loadTraditionalTasks({ showMessage: true })
        } catch {
          this.$message.info('已取消刷新，建议设置时间范围以提高查询速度')
        }
      } else {
        this.loadTraditionalTasks({ showMessage: true })
      }
    },
    
    async refreshHierarchicalTasks() {
      // 检查是否选择了时间范围
      if (!this.hierarchicalFilter.dateRange || this.hierarchicalFilter.dateRange.length === 0) {
        try {
          await this.$confirm(
            '未设置时间范围，系统共有过多条任务数据，查询可能较慢。是否继续刷新？',
            '数据量提示',
            {
              confirmButtonText: '继续刷新',
              cancelButtonText: '取消',
              type: 'warning'
            }
          )
          this.loadHierarchicalTasks()
        } catch {
          this.$message.info('已取消刷新，建议设置时间范围以提高查询速度')
        }
      } else {
        this.loadHierarchicalTasks()
      }
    },
    
    // 展开/收起所有任务组
    expandAll() {
      this.hierarchicalTasks.forEach(group => {
        group.expanded = true
      })
    },
    
    collapseAll() {
      this.hierarchicalTasks.forEach(group => {
        group.expanded = false
      })
    },
    
    // 切换任务组展开状态
    toggleTaskGroup(taskGroup) {
      taskGroup.expanded = !taskGroup.expanded
      this.$forceUpdate()
    },
    
    // 查看任务详情
    viewTaskDetail(task) {
      this.selectedTask = task
      this.detailDialogVisible = true
    },
    
    // 查看任务日志 - 从后端API获取真实日志
    async viewTaskLog(task) {
      this.selectedTask = task
      this.logDialogVisible = true
      this.taskLog = '加载中...'
      
      try {
        const response = await request.get(`/tasks/log/${task.jobId}`)
        
        if (response.data.code === 200) {
          this.taskLog = response.data.data || '暂无日志信息'
        } else {
          this.taskLog = '加载日志失败：' + (response.data.message || '未知错误')
        }
      } catch (error) {
        console.error('加载任务日志失败:', error)
        this.taskLog = '加载日志失败：' + (error.message || '网络错误')
      }
    },
    
    // 下载日志
    downloadLog() {
      const blob = new Blob([this.taskLog], { type: 'text/plain' })
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `${this.selectedTask.jobId}_log.txt`
      link.click()
      URL.revokeObjectURL(url)
    },
    
    // 处理任务行点击
    handleTaskRowClick(row) {
      console.log('点击任务行:', row)
    },
    
    // 分页处理
    handleSizeChange(val) {
      this.pageSize = val
      this.currentPage = 1
      if (this.hasQueried) {
        this.loadTraditionalTasks({ resetPage: true })
      }
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
      if (this.hasQueried) {
        this.loadTraditionalTasks()
      }
    },
    
    // 分级任务分页处理
    handleHierarchicalSizeChange(val) {
      this.hierarchicalPageSize = val
      this.hierarchicalPageNum = 1
      if (this.hierarchicalHasQueried) {
        this.loadHierarchicalTasks()
      }
    },
    
    handleHierarchicalPageChange(val) {
      this.hierarchicalPageNum = val
      if (this.hierarchicalHasQueried) {
        this.loadHierarchicalTasks()
      }
    },
    
    // 关闭对话框
    handleDetailClose(done) {
      done()
    },
    
    handleLogClose(done) {
      done()
    },
    
    // 状态相关方法
    getStatusText(status, currentModule) {
      if (status === 'FI') return '已完成'
      if (status === 'FA' || status === 'ER') return '失败'
      if (status === 'W') return '等待中'
      // 处理R开头的运行中状态（如R1, R2等），只显示"运行中"
      if (status && status.startsWith('R')) {
        return '运行中'
      }
      return status || '未知'
    },
    
    getStatusType(status) {
      if (!status) return 'info'
      if (status === 'FI') return 'success'
      if (status === 'FA' || status === 'ER') return 'danger'
      if (status === 'W') return 'info'
      // R开头表示运行中，显示为橙色警告样式
      if (status.startsWith('R')) return 'warning'
      return 'info'
    },
    
    getStepStatusText(status) {
      if (status === 'FI') return '完成'
      if (status === 'R') return '运行中'
      if (status === 'W') return '等待'
      if (status === 'FA') return '失败'
      return status
    },
    
    getStepStatusType(status) {
      if (status === 'FI') return 'success'
      if (status === 'R') return 'warning'
      if (status === 'W') return 'info'
      if (status === 'FA') return 'danger'
      return 'info'
    },
    
    getStepClass(status) {
      return `step-${status.toLowerCase()}`
    },
    
    getStepIcon(status) {
      if (status === 'FI') return 'fa-check-circle'
      if (status === 'R') return 'fa-spinner fa-spin'
      if (status === 'W') return 'fa-clock'
      if (status === 'FA') return 'fa-times-circle'
      return 'fa-circle'
    },
    
    getOverallStatusText(status) {
      if (status === 'FI') return '全部完成'
      if (status === 'RUNNING') return '部分运行中'
      if (status === 'FAILED') return '有失败任务'
      return status
    },
    
    getOverallStatusType(status) {
      if (status === 'FI') return 'success'
      if (status === 'RUNNING') return 'warning'
      if (status === 'FAILED') return 'danger'
      return 'info'
    },
    
    getTimelineType(status) {
      if (status === 'FI') return 'success'
      if (status.startsWith('R')) return 'warning'
      if (status === 'FA') return 'danger'
      return 'info'
    },
    
    getTimelineIcon(status) {
      if (status === 'FI') return 'el-icon-check'
      if (status.startsWith('R')) return 'el-icon-loading'
      if (status === 'FA') return 'el-icon-close'
      return 'el-icon-time'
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
  }
}
</script>

<style scoped>
/* 整体容器 */
.task-management-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f3f4f6;
}

/* 顶部导航栏 - 复用DataSearch样式 */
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
  flex: 1;
  overflow: auto;
  padding: 24px;
}

/* 视图模式选择器 */
.mode-selector {
  text-align: center;
  margin-bottom: 24px;
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

/* 筛选面板 */
.filter-panel {
  background: white;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.filter-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-item label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.filter-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

/* 任务列表面板 */
.task-list-panel {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.sub-steps {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.step-tag {
  margin: 2px;
}

.hierarchical-total-info {
  margin-top: 16px;
  padding: 12px;
  text-align: center;
  color: #606266;
  font-size: 14px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.pagination-wrapper {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 分级任务筛选面板 */
.hierarchical-filter-panel {
  background: white;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.filter-section {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 20px;
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex: 1;
  min-width: 200px;
}

.filter-label {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 4px;
}

.filter-select {
  width: 100%;
}

.date-filter-wrapper {
  display: flex;
  gap: 8px;
  align-items: center;
}

.date-picker {
  flex: 1;
}

.apply-btn {
  white-space: nowrap;
}

.quick-date-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.quick-date-buttons .el-button {
  padding: 8px 16px;
  border-radius: 6px;
}

.task-id-input {
  width: 100%;
}

/* 分级任务表格面板 */
.task-table-panel {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  min-height: 500px;
}

.table-header {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f0f2f5;
}

.table-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.table-title i {
  color: #409eff;
  font-size: 20px;
}

.task-count {
  font-size: 14px;
  font-weight: 400;
  color: #909399;
  margin-left: 8px;
}

.hierarchical-task-table {
  width: 100%;
}

.hierarchical-task-table /deep/ .el-table__header-wrapper {
  background: #f5f7fa;
}

.hierarchical-task-table /deep/ .el-table__row {
  transition: all 0.2s;
}

.hierarchical-task-table /deep/ .el-table__row:hover {
  background-color: #f5f7fa;
}

.task-id-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.task-icon {
  font-size: 16px;
  color: #409eff;
}

.task-icon-child {
  font-size: 14px;
  color: #909399;
  margin-left: 20px;
}

.task-id-parent {
  font-weight: 600;
  color: #409eff;
  font-size: 14px;
}

.task-id-child {
  color: #606266;
  font-size: 13px;
}

.process-type-name {
  color: #303133;
  font-size: 13px;
}

.status-icon {
  margin-right: 4px;
  font-size: 12px;
}

.duration-text {
  color: #606266;
  font-size: 13px;
  font-family: 'Monaco', 'Menlo', monospace;
}

.no-action {
  color: #c0c4cc;
  font-size: 13px;
}

/* 工作流步骤详情面板 */
.workflow-detail-panel {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  border-top: 2px solid #2563eb;
  box-shadow: 0 -4px 12px rgba(0, 0, 0, 0.15);
  max-height: 60vh;
  overflow-y: auto;
  z-index: 1000;
}

.detail-panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: linear-gradient(135deg, #f9fafb 0%, #f3f4f6 100%);
  border-bottom: 1px solid #e5e7eb;
}

.detail-panel-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.close-btn {
  font-size: 20px;
  color: #6b7280;
  padding: 0;
  width: 32px;
  height: 32px;
}

.close-btn:hover {
  color: #1f2937;
}

/* 工作流步骤流程图 */
.workflow-steps-flow {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30px 24px;
  background: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
}

.flow-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  flex: 1;
}

.step-circle {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #e5e7eb;
  border: 3px solid #d1d5db;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #9ca3af;
  transition: all 0.3s;
}

.flow-step.completed .step-circle {
  background: #52c41a;
  border-color: #52c41a;
  color: white;
}

.step-label {
  margin-top: 8px;
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
}

.flow-step.completed .step-label {
  color: #1f2937;
}

.step-line {
  position: absolute;
  top: 24px;
  left: calc(50% + 24px);
  right: calc(-50% + 24px);
  height: 3px;
  background: #e5e7eb;
  z-index: -1;
}

.flow-step.completed + .flow-step .step-line,
.flow-step.completed ~ .flow-step .step-line {
  background: #52c41a;
}

/* 工作流步骤详情 */
.workflow-steps-detail {
  padding: 24px;
}

.step-detail-item {
  margin-bottom: 24px;
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
  border-left: 4px solid #e5e7eb;
}

.step-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.step-detail-header .step-name {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.step-detail-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.detail-row {
  display: flex;
  font-size: 14px;
}

.detail-label {
  color: #6b7280;
  width: 100px;
  flex-shrink: 0;
}

.detail-value {
  color: #1f2937;
  flex: 1;
}

/* 过渡动画 */
.slide-up-enter-active, .slide-up-leave-active {
  transition: transform 0.3s ease, opacity 0.3s ease;
}

.slide-up-enter, .slide-up-leave-to {
  transform: translateY(100%);
  opacity: 0;
}

.slide-up-enter-to, .slide-up-leave {
  transform: translateY(0);
  opacity: 1;
}

/* 状态标签样式 */
.status-success {
  background-color: #67c23a !important;
  border-color: #67c23a !important;
}

.status-running {
  background-color: #e6a23c !important;
  border-color: #e6a23c !important;
}

.status-failed {
  background-color: #f56c6c !important;
  border-color: #f56c6c !important;
}

.status-default {
  background-color: #909399 !important;
  border-color: #909399 !important;
}

.task-group-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  margin-bottom: 16px;
  overflow: hidden;
  transition: all 0.3s;
}

.task-group-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.task-group-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(135deg, #f9fafb 0%, #f3f4f6 100%);
  cursor: pointer;
  transition: all 0.2s;
}

.task-group-header:hover {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.expand-icon {
  color: #6b7280;
  transition: transform 0.3s;
}

.task-group-icon {
  font-size: 18px;
  color: #2563eb;
}

.task-group-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
  font-size: 13px;
  color: #6b7280;
}

.task-count {
  padding: 4px 12px;
  background: rgba(37, 99, 235, 0.1);
  border-radius: 12px;
  color: #2563eb;
  font-weight: 500;
}

.task-group-content {
  padding: 20px;
  background: white;
}

.hierarchical-expand-content {
  background: #fafafa;
  padding: 12px 8px 4px;
}

.process-list-wrapper {
  margin-left: 28px;
  padding-left: 12px;
  border-left: 2px solid rgba(37, 99, 235, 0.15);
}

.process-collapse-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  gap: 12px;
}

.process-title-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #1f2937;
}

.process-icon {
  color: #2563eb;
}

.process-title-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #6b7280;
}

.task-summary-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.task-summary-text .task-id {
  font-weight: 600;
  color: #1f2937;
}

.task-summary-meta {
  font-size: 12px;
  color: #6b7280;
}

.workflow-inner-table {
  margin-top: 12px;
}

.process-pagination {
  display: flex;
  justify-content: flex-end;
  padding: 10px 0;
}

.workflow-id {
  display: flex;
  align-items: center;
  gap: 6px;
}

.workflow-icon {
  color: #2563eb;
}

.time-range-text {
  color: #1f2937;
  font-weight: 500;
}

.status-summary {
  color: #6b7280;
  font-size: 12px;
}

/* 时间轴样式 */
.sub-task-card {
  margin-bottom: 0;
}

.sub-task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.sub-task-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.sub-task-order {
  display: inline-block;
  padding: 2px 10px;
  background: #2563eb;
  color: white;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.sub-task-name {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
}

.sub-task-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #6b7280;
}

.info-item i {
  color: #9ca3af;
  width: 16px;
}

/* 子环节列表 */
.sub-steps-list {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed #e5e7eb;
}

.sub-steps-title {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 12px;
}

.sub-steps-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 10px;
}

.sub-step-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: 6px;
  font-size: 13px;
  transition: all 0.2s;
}

.sub-step-item.step-fi {
  background: #f0fdf4;
  border: 1px solid #86efac;
}

.sub-step-item.step-r {
  background: #fef3c7;
  border: 1px solid #fcd34d;
}

.sub-step-item.step-w {
  background: #f3f4f6;
  border: 1px solid #d1d5db;
}

.sub-step-item.step-fa {
  background: #fef2f2;
  border: 1px solid #fca5a5;
}

.step-icon {
  width: 16px;
}

.step-name {
  flex: 1;
  font-weight: 500;
}

.step-status {
  font-size: 12px;
  color: #6b7280;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #909399;
}

.empty-state i {
  font-size: 64px;
  margin-bottom: 16px;
  color: #c0c4cc;
}

.empty-state p {
  font-size: 14px;
  margin: 0;
}

/* 对话框样式 */
.task-detail-content {
  padding: 20px 0;
}

.sub-steps-detail {
  margin-top: 24px;
}

.sub-steps-detail h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 16px;
}

.task-log-content {
  padding: 20px 0;
}

.log-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e5e7eb;
}

.log-viewer {
  background: #1f2937;
  color: #f3f4f6;
  padding: 20px;
  border-radius: 8px;
  max-height: 500px;
  overflow-y: auto;
}

.log-viewer pre {
  margin: 0;
  font-family: 'Courier New', Courier, monospace;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-wrap: break-word;
}

/* 过渡动画 */
.slide-enter-active, .slide-leave-active {
  transition: all 0.3s ease;
}

.slide-enter, .slide-leave-to {
  max-height: 0;
  opacity: 0;
  overflow: hidden;
}

.slide-enter-to, .slide-leave {
  max-height: 2000px;
  opacity: 1;
}

/* 滚动条样式 */
.main-content::-webkit-scrollbar,
.log-viewer::-webkit-scrollbar {
  width: 6px;
}

.main-content::-webkit-scrollbar-thumb,
.log-viewer::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 3px;
}

.main-content::-webkit-scrollbar-thumb:hover,
.log-viewer::-webkit-scrollbar-thumb:hover {
  background: #9ca3af;
}
</style>
