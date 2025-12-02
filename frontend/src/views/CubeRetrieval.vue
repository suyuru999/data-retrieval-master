
<template>
  <div class="common-layout">
    <el-container class="full-container">
      <!-- <el-header height="70px">
        <CubeNav />
      </el-header> -->
      <el-container>
        <el-aside width="350px">
          <div class="sidebar">
            <!-- 查询条件和查询结果标签页 -->
            <el-tabs v-model="activeTab" class="sidebar-tabs sidebar-sticky">
              <el-tab-pane label="查询条件" name="condition" />
              <el-tab-pane label="查询结果" name="result" />
            </el-tabs>
            
            <!-- 查询条件面板 -->
            <div v-if="activeTab === 'condition'" class="condition-panel">
              <el-card class="condition-card">
                <div class="condition-card-content">
                  <!-- 立方体格网ID检索 -->
                  <div class="section-title">立方体格网ID</div>
                  <el-input
                    v-model="regionForm.regionName"
                    placeholder="请输入立方体ID或格网ID）"
                    size="default"
                    clearable
                    @clear="handleCubeIdClear"
                    @keyup.enter="doSearch"
                    style="width: 100%;"
                  >
                    <template #prefix>
                      <el-icon><Search /></el-icon>
                    </template>
                  </el-input>
                  <div class="search-hint" v-if="regionForm.regionName">
                    <span class="hint-text">将搜索：{{ regionForm.regionName }}</span>
                  </div>
                  
                  <!-- 行政区选择 -->
                  <div class="section-title">行政区选择</div>
                  <el-form :model="regionForm" label-position="top" class="region-form">
                    <el-form-item label="国家/地区">
                      <el-select v-model="regionForm.country" placeholder="请选择国家/地区" @change="(value) => handleRegionChange('country', value)">
                        <el-option v-for="item in countryOptions" :key="item.value" :label="item.label"
                          :value="item.value" />
                      </el-select>
                      <!-- 调试信息 
                      <div style="font-size: 12px; color: #999; margin-top: 4px;">
                        选项数量: {{ countryOptions.length }}
                      </div>-->
                    </el-form-item>
                    <el-form-item label="省市/自治区">
                      <el-select 
                        v-model="regionForm.province" 
                        placeholder="请选择省市/自治区" 
                        :disabled="!regionForm.country || loading.province"
                        :loading="loading.province"
                        @change="(value) => handleRegionChange('province', value)">
                        <el-option v-for="item in provinceOptions" :key="item.value" :label="item.label"
                          :value="item.value" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="地级市/州/盟">
                      <el-select 
                        v-model="regionForm.city" 
                        placeholder="请选择" 
                        :disabled="!regionForm.province || loading.city"
                        :loading="loading.city"
                        @change="(value) => handleRegionChange('city', value)">
                        <el-option v-for="item in cityOptions" :key="item.value" :label="item.label"
                          :value="item.value" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="区/县级市/县">
                      <el-select 
                        v-model="regionForm.district" 
                        placeholder="请选择" 
                        :disabled="!regionForm.city || loading.district"
                        :loading="loading.district"
                        @change="(value) => handleRegionChange('district', value)">
                        <el-option v-for="item in districtOptions" :key="item.value" :label="item.label"
                          :value="item.value" />
                      </el-select>
                    </el-form-item>
                  </el-form>
                                  
                  <!-- 采集时间 -->
                  <div class="section-title">采集时间</div>
                  <div class="date-range-container">
                    <el-date-picker v-model="timeRange.dateRange" type="daterange" range-separator="至"
                      start-placeholder="开始日期" end-placeholder="结束日期" format="YYYY/MM/DD" value-format="YYYY/MM/DD"
                      style="width: 100%" @change="handleDateRangeChange" />
                    <div class="quick-buttons">
                      <el-button size="small" @click="setQuickRange('3days')">近3天</el-button>
                      <el-button size="small" @click="setQuickRange('1week')">近1周</el-button>
                      <el-button size="small" @click="setQuickRange('1month')">近1月</el-button>
                      <el-button size="small" @click="setQuickRange('6months')">近6月</el-button>
                    </div>
                  </div>
                </div>

                <!-- 操作按钮 -->
                <div class="action-row">
                  <el-button @click="resetConditions">重置</el-button>
                  <el-button type="primary" @click="doSearch">查询</el-button>
                </div>
              </el-card>
            </div>

            <!-- 查询结果面板 -->
            <div v-else class="result-panel">
              <!-- 结果工具栏 -->
              <div class="result-toolbar sticky-toolbar">
                <el-button type="primary" size="small" @click="showExportDialog">
                  导出<el-icon class="el-icon--right"><arrow-down /></el-icon>
                </el-button>
                <el-button type="success" size="small" @click="openTimeSeriesFromMultipleSelection">任务处理</el-button>

          
                <span class="result-summary">查询结果 {{ results.length }} 景，已选择 {{ selectedResults.length }} 景</span>
                <el-checkbox v-model="selectAllResults" @change="toggleSelectAllResults">全选</el-checkbox>
              </div>

              <!-- 表格和分页容器 -->
              <div class="table-wrapper">
                <!-- 查询结果表格 -->
                <div class="table-container">
                  <el-table 
                    ref="tableRef" 
                    :data="pagedResults" 
                    size="small" 
                    border 
                    @selection-change="onSelectionChange"
                    :row-class-name="getRowClassName"
                    :row-style="getRowStyle"
                    class="result-table"
                  >
                    <!-- 选择列 -->
                      <el-table-column type="selection" min-width="20" align="center" :selectable="isRowSelectable" />
                    
                    <!-- 立方体ID列 -->
                    <el-table-column prop="cubeId" label="立方体ID" min-width="150" show-overflow-tooltip>
                      <template #default="scope">
                        <span>{{ scope.row.cubeId || '-' }}</span>
                      </template>
                    </el-table-column>
                    
                    <!-- 格网ID列 -->
               
                    
                    <!-- 省份列 -->
                   
                   
                    
                    <!-- 操作列 -->
                    <el-table-column label="操作" min-width="60" align="center" class-name="operation-column">
                      <template #default="scope">
                        <div class="operation-buttons">
                          <el-button 
                            size="small" 
                            link 
                            @click="handleLifecycleView(scope.row)"
                            title="查看详情"
                            class="operation-btn"
                          >
                            <el-icon><ViewIcon /></el-icon>
                          </el-button>
                          <!--<el-button 
                            size="small" 
                            link 
                            @click="handleDownload(scope.row)"
                            title="下载"
                            class="operation-btn"
                          >
                            <el-icon><Download /></el-icon>
                          </el-button>-->
                          <el-button 
                            size="small" 
                            link 
                            @click="handleTimeSeriesAnalysis(scope.row)"
                            title="任务处理"
                            class="operation-btn"
                          >
                            <el-icon><Refresh /></el-icon>
                          </el-button>
                        </div>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>

                <!-- 分页器 -->
                <div class="pager">
                  <div class="pager-content">
                    <el-button 
                      size="small" 
                      @click="goToPreviousPage"
                      :disabled="page.current <= 1"
                    >
                      <el-icon><ArrowLeft /></el-icon>
                    </el-button>
                    <span class="page-info">第 {{ page.current }} / {{ totalPages }} 页</span>
                    <el-button 
                      size="small" 
                      @click="goToNextPage"
                      :disabled="page.current >= totalPages"
                    >
                      <el-icon><ArrowRight /></el-icon>
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-aside>

        <!-- 主内容区域 - 地图 -->
        <el-main>
          <!-- 地图选择工具按钮 -->
        
          <div id="map" class="map-container">
            <div class="map-toolbar">
              <!-- 边界状态指示器 -->
            <el-button-group>
              <el-button :type="selectionMode === 'box' ? 'primary' : 'default'" size="small"
                @click="setSelectionModeHandler('box')" title="方框选择">
                <el-icon>
                  <Crop />
                </el-icon>
                方框
              </el-button>
              <el-button :type="selectionMode === 'polygon' ? 'primary' : 'default'" size="small"
                @click="setSelectionModeHandler('polygon')" title="多边形选择">
                <el-icon>
                  <Position />
                </el-icon>
                多边形
              </el-button>
              <!-- <el-button type="default" size="small" @click="showUploadDialog" title="上传SHP文件">
                <el-icon>
                  <Upload />
                </el-icon>
                上传
              </el-button> -->
                            <el-button type="default" size="small" @click="clearSelectionHandler" title="清除选择">
                <el-icon>
                <Close />
                </el-icon>
                清除
              </el-button>
            </el-button-group>
          </div>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <!-- 上传SHP文件弹窗 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传SHP边界文件"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="选择文件">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :on-change="handleFileChange"
            :before-upload="beforeUpload"
            :file-list="uploadForm.fileList"
            :limit="1"
            accept=".shp,.zip"
            drag
          >
            <el-icon class="el-icon--upload"><Upload /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 .shp 文件或包含 .shp 的 .zip 压缩包
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="uploadDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleUpload" :loading="uploading">
            {{ uploading ? '上传中...' : '确定上传' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

  <!-- 切片图片预览弹窗 -->
  <el-dialog
    v-model="slicePreview.visible"
    title="切片预览"
    width="70vw"
    top="5vh"
    class="slice-preview-dialog"
  >
    <div class="slice-preview-body">
      <div class="slice-preview-img-wrapper">
        <img :src="slicePreview.src" alt="slice preview" />
      </div>
      <div class="slice-preview-meta">
        <div class="meta-section">
          <h4>基本信息</h4>
          <div class="meta-item"><strong>文件名：</strong>{{ slicePreview.filename }}</div>
          <div class="meta-item"><strong>数据类型：</strong>{{ slicePreview.dataType }}</div>
          <div class="meta-item"><strong>产品类型：</strong>{{ slicePreview.productType }}</div>
          <div class="meta-item"><strong>季节：</strong>{{ slicePreview.season }}</div>
        </div>
        
        <div class="meta-section">
          <h4>技术参数</h4>
          <div class="meta-item"><strong>分辨率：</strong>{{ slicePreview.resolution }}</div>
          <div class="meta-item"><strong>文件大小：</strong>{{ slicePreview.size }}</div>
          <div class="meta-item"><strong>文件格式：</strong>{{ slicePreview.format }}</div>
        </div>
        
        <div class="meta-section">
          <h4>时空信息</h4>
          <div class="meta-item"><strong>成像时间：</strong>{{ slicePreview.time }}</div>
          <div class="meta-item"><strong>存储时间：</strong>{{ slicePreview.storageTime }}</div>
          <div class="meta-item"><strong>数据中心：</strong>{{ slicePreview.center }}</div>
        </div>
        
        <div class="meta-section" v-if="slicePreview.description">
          <h4>描述信息</h4>
          <div class="meta-item description-text">{{ slicePreview.description }}</div>
        </div>
      </div>
    </div>
    <template #footer>
      <span class="dialog-footer">
        <el-button size="small" @click="slicePreview.visible = false">关 闭</el-button>
      </span>
    </template>
  </el-dialog>

    <!-- 时序分析任务创建弹窗 -->
    <el-dialog
      v-model="timeSeriesModalVisible"
      title="应用产品任务创建"
      width="1200px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      class="time-series-modal"
    > 
      <div class="task-creation-container">
        <!-- 两栏布局 -->
        <el-row :gutter="20">
          <!-- 左侧：任务参数 -->
          <el-col :span="12">
            <div class="parameter-section">
              <h3 class="section-title">任务参数</h3>
              <el-form :model="timeSeriesForm" label-width="100px" class="task-form">
                <el-form-item label="任务名称" required>
                  <el-input
                    v-model="timeSeriesForm.taskName"
                    placeholder="请输入任务名称"
                    clearable
                  />
                </el-form-item>
                
                <el-form-item label="任务描述">
                  <el-input
                    v-model="timeSeriesForm.description"
                    type="textarea"
                    placeholder="请输入任务描述"
                    :rows="5"
                    clearable
                  />
                </el-form-item>

                <!-- 工作流选择 -->
                <el-form-item label="工作流" required>
                  <el-select 
                    v-model="taskForm.workflow" 
                    placeholder="请选择工作流" 
                    style="width: 100%"
                    :loading="workflowLoading"
                    @change="onWorkflowChange"
                  >
                    <el-option 
                      v-for="workflow in workflowOptions" 
                      :key="workflow.value" 
                      :label="workflow.label" 
                      :value="workflow.value"
                    >
                      <div>
                        <div>{{ workflow.label }}</div>
                        <div style="font-size: 12px; color: #999;">{{ workflow.description }}</div>
                      </div>
                    </el-option>
                  </el-select>
                </el-form-item>

                <!-- 任务类型设置 -->
                <el-form-item label="任务类型">
                  <div class="task-type-section">
                    <el-radio-group v-model="taskForm.taskType" @change="onTaskTypeChange">
                      <el-radio value="immediate">立即执行</el-radio>
                      <el-radio value="scheduled">定时任务</el-radio>
                    </el-radio-group>
                  </div>
                </el-form-item>

                <!-- 定时任务参数设置 -->
                <div v-if="taskForm.isScheduled" class="scheduled-params-section">
                  <el-form-item label="执行时间" required>
                    <el-date-picker
                      v-model="taskForm.scheduledParams.executionTime"
                      type="datetime"
                      placeholder="选择执行时间"
                      format="YYYY-MM-DD HH:mm:ss"
                      value-format="YYYY-MM-DD HH:mm:ss"
                      style="width: 100%"
                    />
                  </el-form-item>

                  <el-form-item label="重复类型">
                    <el-select 
                      v-model="taskForm.scheduledParams.repeatType" 
                      placeholder="选择重复类型" 
                      style="width: 100%"
                      @change="onRepeatTypeChange"
                    >
                      <el-option label="执行一次" value="once" />
                      <el-option label="每日重复" value="daily" />
                      <el-option label="每周重复" value="weekly" />
                      <el-option label="每月重复" value="monthly" />
                    </el-select>
                  </el-form-item>

                  <el-form-item v-if="taskForm.scheduledParams.repeatType !== 'once'" label="重复间隔">
                    <el-input-number
                      v-model="taskForm.scheduledParams.repeatInterval"
                      :min="1"
                      :max="365"
                      style="width: 100%"
                    />
                    <span class="interval-unit">
                      {{ getRepeatIntervalUnit() }}
                    </span>
                  </el-form-item>

                  <el-form-item v-if="taskForm.scheduledParams.repeatType !== 'once'" label="结束时间">
                    <el-date-picker
                      v-model="taskForm.scheduledParams.endTime"
                      type="datetime"
                      placeholder="选择结束时间（可选）"
                      format="YYYY-MM-DD HH:mm:ss"
                      value-format="YYYY-MM-DD HH:mm:ss"
                      style="width: 100%"
                    />
                  </el-form-item>

                  <el-form-item label="时区">
                    <el-select 
                      v-model="taskForm.scheduledParams.timezone" 
                      placeholder="选择时区" 
                      style="width: 100%"
                    >
                      <el-option label="北京时间 (UTC+8)" value="Asia/Shanghai" />
                      <el-option label="协调世界时 (UTC+0)" value="UTC" />
                      <el-option label="纽约时间 (UTC-5)" value="America/New_York" />
                      <el-option label="伦敦时间 (UTC+0)" value="Europe/London" />
                    </el-select>
                  </el-form-item>
                </div>

                <!-- 任务分级 -->
            
              </el-form>
            </div>
          </el-col>

          <!-- 右侧：数据参数 -->
          <el-col :span="12">
            <div class="parameter-section">
              <h3 class="section-title">数据参数</h3>
              <div class="data-selection-section">

                <!-- 立方体网格显示 -->
                <div class="cube-grid-section" v-if="selectedCubesForTask.length > 0">
                  <div class="cube-grid-header">
                    <!-- 筛选面板 -->
                    <div class="filter-panel">
                      <div class="filter-title">
                        <el-icon><Filter /></el-icon>
                        <span>切片筛选</span>
                        <span class="filter-count">(季度: {{ availableQuarters.length }}, 类型: {{ availableSliceTypes.length }})</span>
                        <el-icon v-if="isLoadingSlices" class="is-loading"><Loading /></el-icon>
                        <span v-if="isLoadingSlices" class="loading-text">正在加载切片数据...</span>
                      </div>
                      <el-form :model="sliceFilter" size="small" inline class="filter-form">
                        <el-form-item label="时间范围">
                          <el-date-picker
                            v-model="sliceFilter.dateRange"
                            type="daterange"
                            range-separator="至"
                            start-placeholder="开始日期"
                            end-placeholder="结束日期"
                            format="YYYY-MM-DD"
                            value-format="YYYY-MM-DD"
                            clearable
                            @change="onFilterChange"
                            style="width: 240px"
                          />
                        </el-form-item>
                        <el-form-item label="季度">
                          <el-select v-model="sliceFilter.quarter" placeholder="全部" clearable @change="onFilterChange">
                            <el-option label="全部" value="" />
                            <el-option 
                              v-for="quarter in availableQuarters" 
                              :key="quarter" 
                              :label="quarter" 
                              :value="quarter" 
                            />
                          </el-select>
                        </el-form-item>
                        <el-form-item label="切片类型">
                          <el-select v-model="sliceFilter.sliceType" placeholder="全部" clearable @change="onFilterChange">
                            <el-option label="全部" value="" />
                            <el-option 
                              v-for="type in availableSliceTypes" 
                              :key="type" 
                              :label="type" 
                              :value="type" 
                            />
                          </el-select>
                        </el-form-item>
                        <el-form-item label="描述搜索">
                          <el-input
                            v-model="sliceFilter.description"
                            placeholder="搜索描述信息"
                            clearable
                            @input="onFilterChange"
                            style="width: 160px"
                          >
                            <template #prefix>
                              <el-icon><Search /></el-icon>
                            </template>
                          </el-input>
                        </el-form-item>
                        <el-form-item>
                          <el-button type="primary" size="small" @click="selectAllFilteredSlices" :disabled="!hasActiveFilters">
                            <el-icon><Check /></el-icon>
                            全选筛选结果
                          </el-button>
                        </el-form-item>
                        <el-form-item>
                          <el-button type="info" size="small" @click="printFilterOptions">
                            <el-icon><ViewIcon /></el-icon>
                            打印筛选选项
                          </el-button>
                        </el-form-item>
                        <el-form-item>
                          <el-button type="warning" size="small" @click="resetFilterOptions" :disabled="!hasActiveFilters">
                            <el-icon><Refresh /></el-icon>
                            重置筛选
                          </el-button>
                        </el-form-item>
                      </el-form>
                    </div>
                  </div>
                  <div class="cube-grid-container">
                    <div 
                      v-for="cube in selectedCubesForTask" 
                      :key="cube.id"
                      class="cube-grid-item"
                    >
                      <!-- 立方体卡片 -->
                      <div class="cube-card" @click="toggleCubeExpansion(cube.id)">
                        <div class="cube-card-header">
                          <div class="cube-info">
                            <span class="cube-name">{{ cube.cubeName }}</span>
                            <span class="cube-id">{{ cube.cubeId }}</span>
                  
                          </div>
                          <div class="cube-actions">
                            <el-icon class="expand-icon" :class="{ 'expanded': cubeExpansionState[cube.id]?.expanded || expandedCubes[cube.id] }">
                              <ArrowDown />
                            </el-icon>
                          </div>
                        </div>
                        <div class="cube-stats">
                          <span class="slice-count">{{ getSlicesForCubeSync(cube.cubeId).length }} 个切片</span>
                          <span class="cube-location">{{ cube.location  }}</span>
                        </div>
                      </div>
                      
                      <!-- 切片列表（可展开） -->
                      <div class="slice-list" v-show="cubeExpansionState[cube.id]?.expanded || expandedCubes[cube.id]">
                        <div class="slice-list-header">
                          <span>切片列表 ({{ getFilteredSlicesForCube(cube.cubeId).length }}/{{ getSlicesForCubeSync(cube.cubeId).length }})</span>
                          <div class="slice-actions">
                          <el-button 
                            size="small" 
                            type="primary"
                            @click.stop="selectAllSlicesForCube(cube.cubeId)"
                          >
                            全选
                          </el-button>
                            <el-button 
                              size="small" 
                              type="success"
                              @click.stop="selectAllFilteredSlicesForCube(cube.cubeId)"
                              v-if="hasActiveFilters"
                            >
                              全选筛选结果
                            </el-button>
                          </div>
                        </div>
                        <div class="slice-items">
                          <!-- 加载状态 -->
                          <div v-if="cubeSlicesLoading[cube.cubeId]" class="slice-loading">
                            <el-icon class="is-loading"><Loading /></el-icon>
                            <span>正在加载切片数据...</span>
                          </div>
                          
                          <!-- 错误状态 -->
                          <div v-else-if="cubeSlicesError[cube.cubeId]" class="slice-error">
                            <el-icon color="#F56C6C"><WarningFilled /></el-icon>
                            <span>{{ cubeSlicesError[cube.cubeId] }}</span>
                            <el-button size="small" type="primary" @click="loadCubeSlices(cube.cubeId, true)">
                              重试
                            </el-button>
                          </div>
                          
                          <!-- 空数据状态 -->
                          <div v-else-if="getSlicesForCubeSync(cube.cubeId).length === 0" class="slice-empty">
                            <el-icon color="#909399"><DocumentRemove /></el-icon>
                            <span>暂无切片数据</span>
                          </div>
                          
                          <!-- 切片列表 -->
                          <div v-else>
                            <div 
                              v-for="slice in getFilteredSlicesForCube(cube.cubeId)" 
                              :key="slice.id"
                              class="slice-item"
                            >
                              <el-checkbox 
                                :model-value="selectedSlicesForCube[cube.cubeId] && selectedSlicesForCube[cube.cubeId].includes(slice.id)"
                                @update:model-value="(checked) => toggleSliceSelection(cube.cubeId, slice.id, checked)"
                                class="slice-checkbox"
                              >
                                <div class="slice-info">
                                  <!-- <span class="slice-name">{{ slice.fileName || slice.file_name || slice.filename || slice.name || '未知文件名' }}</span> -->
                                  <div class="slice-time">{{ slice.fileName}}</div>
                                </div>
                              </el-checkbox>
                              <el-button 
                                size="small" 
                                type="primary" 
                                link
                                @click.stop="previewSlice(slice)"
                                class="preview-btn"
                              >
                                <el-icon><ViewIcon /></el-icon>
                                预览
                              </el-button>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- 选择统计 -->
                <div class="selection-summary">
                  <div class="summary-item">
                    <span>已选择立方体：</span>
                    <span class="count">{{ selectedCubesForTask.length }}</span>
                  </div>
                  <div class="summary-item">
                    <span>已选择切片：</span>
                    <span class="count">{{ getTotalSelectedSlices() }}</span>
                  </div>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeTimeSeriesModal">取消</el-button>
          <el-button type="primary" @click="createTimeSeriesTask" :loading="timeSeriesLoading">
            {{ timeSeriesLoading ? '创建中...' : '创建任务' }}
          </el-button>
        </span>
      </template>
    </el-dialog>


    <!-- 任务创建进度弹窗 -->
    <el-dialog
      v-model="taskProgressVisible"
      title="任务创建中"
      width="400px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div class="task-progress-content">
        <!-- 进度条 -->
        <el-progress 
          :percentage="taskProgress.percentage" 
          :status="taskProgress.status"
          :stroke-width="8"
        />
        <!-- 步骤描述 -->
        <div class="progress-description">
          {{ taskProgress.description }}
        </div>
        <!-- 加载动画 -->
        <div v-if="taskProgress.loading" class="loading-spinner">
          <el-icon class="is-loading"><Loading /></el-icon>
        </div>
      </div>
    </el-dialog>

    <!-- 任务创建成功弹窗 -->
    <el-dialog
      v-model="taskSuccessVisible"
      title="任务创建成功"
      width="400px"
      :close-on-click-modal="false"
    >
      <div class="task-success-content">
        <div class="success-icon">
          <el-icon size="48" color="#67C23A"><SuccessFilled /></el-icon>
        </div>
        <h3>任务创建成功</h3>
        <p>任务 <strong>{{ taskForm.taskName }}</strong> 已成功创建。</p>
        <p class="task-id">任务ID: {{ createdTaskId }}</p>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="closeTaskSuccess">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 导出弹窗 -->
    <el-dialog
      v-model="exportDialogVisible"
      title="导出立方体数据"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <el-form :model="exportForm" label-width="120px" class="export-form">
        <el-form-item label="导出格式">
          <el-radio-group v-model="exportForm.format" @change="handleFormatChange">
            <el-radio value="hdf5">
              <el-icon><folder /></el-icon>
              HDF5
            </el-radio>
            <el-radio value="cub">
              <el-icon><document /></el-icon>
              CUB
            </el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item v-if="exportForm.format === 'cub'" label="内部影像格式">
          <el-radio-group v-model="exportForm.imageFormat">
            <el-radio value="tif">
              <el-icon><document /></el-icon>
              TIF
            </el-radio>
            <el-radio value="cog">
              <el-icon><folder /></el-icon>
              COG
            </el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="导出说明">
          <div class="export-description">
            <p v-if="exportForm.format === 'hdf5'">
              HDF5格式：适用于科学计算和数据分析，支持多维度数据存储
            </p>
            <p v-else-if="exportForm.format === 'cub'">
              CUB格式：立方体专用格式，内部影像格式为{{ exportForm.imageFormat === 'tif' ? 'TIF' : 'COG' }}
            </p>
          </div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeExportDialog">取消</el-button>
          <el-button type="primary" @click="handleExport" :loading="exportLoading">
            {{ exportLoading ? '导出中...' : '导出' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 生命周期弹窗 -->
    <el-dialog
      v-model="lifecycleModalVisible"
      title=""
      width="1100px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      class="lifecycle-modal"
    >
      <div class="lifecycle-content">
        <!-- 参数和历史记录的并列容器 -->
        <div class="modal-top-section">
          <!-- 左侧：参数信息 -->
          <div class="parameters-section">
            <div class="slice-info-section">
              <h4>切片基本信息</h4>
              <div class="slice-details-table">
                <table class="slice-info-table">
                  <tbody>
                    <tr>
                      <td class="label">立方体ID:</td>
                      <td class="value">{{ lifecycleData.cube_id || '未知' }}</td>
                    </tr>
                    <tr>
                      <td class="label">格网ID:</td>
                      <td class="value">{{ lifecycleData.grid_id || '未知' }}</td>
                    </tr>
                    <tr>
                      <td class="label">创建时间:</td>
                      <td class="value">{{ lifecycleData.created ? new Date(lifecycleData.created).toLocaleString('zh-CN') : '未知' }}</td>
                    </tr>
                    <tr>
                      <td class="label">更新时间:</td>
                      <td class="value">{{ lifecycleData.updated ? new Date(lifecycleData.updated).toLocaleString('zh-CN') : '未知' }}</td>
                    </tr>
                    <tr>
                      <td class="label">生命周期</td>
                      <td class="value">
                        <el-button 
                          type="primary" 
                          size="small" 
                          @click="handleLifecycleViewFromDetail"
                        >
                          <el-icon><ViewIcon /></el-icon>
                          查看生命周期
                        </el-button>
                      </td>
                    </tr>
                    <tr>
                      <td class="label">位置:</td>
                      <td class="value">
                        <div class="location-list">
                          <div v-for="(location, index) in getAllSliceLocations()" :key="index" class="location-item">
                            <span>{{ location }}</span>
                          </div>
                        </div>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
          
          <!-- 右侧：切片信息 -->
          <div class="history-section">
            <!-- 选中切片信息 -->
            <div v-if="selectedSliceInfo" class="slice-info-section">
              <h4>切片详细信息</h4>
              <div class="slice-details-table">
                <table class="slice-info-table">
                  <tbody>
                    <tr>
                      <td class="label">文件名:</td>
                      <td class="value">{{ selectedSliceInfo.fileName || selectedSliceInfo.filename || '未知' }}</td>
                    </tr>
                    <tr>
                      <td class="label">文件类型:</td>
                      <td class="value">{{ selectedSliceInfo.fileFormat || '原始数据' }}</td>
                    </tr>
                    <tr>
                      <td class="label">成像时间:</td>
                      <td class="value">{{ selectedSliceInfo.imagingTime ? new Date(selectedSliceInfo.imagingTime).toLocaleString('zh-CN') : '未知' }}</td>
                    </tr>
                    <tr>
                      <td class="label">存储时间:</td>
                      <td class="value">{{ selectedSliceInfo.created ? new Date(selectedSliceInfo.created).toLocaleString('zh-CN') : '未知' }}</td>
                    </tr>
                    <tr>
                      <td class="label">产品类型:</td>
                      <td class="value">{{ selectedSliceInfo.quarter || '01' }}</td>
                    </tr>
                    <tr>
                      <td class="label">描述:</td>
                      <td class="value">{{ selectedSliceInfo.sliceDesc || selectedSliceInfo.description || '无描述' }}</td>
                    </tr>
                    <tr>
                      <td class="label">分辨率:</td>
                      <td class="value">{{ selectedSliceInfo.resolution || '未知' }}</td>
                    </tr>
                    <tr>
                      <td class="label">位置:</td>
                      <td class="value">{{ selectedSliceInfo.location || '未知' }}</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
            <div v-else class="slice-info-placeholder">
              <p>请点击左侧立方体中的切片查看详细信息</p>
            </div>
          </div>
        </div>
        
        <!-- 影像旋转和选中显示区域 -->
        <div class="image-rotation-section">
          
          <div class="image-rotation-container">
            <!-- 左侧：3D立方体展示 -->
            <div class="rotation-area">
              <!-- 调试信息 -->
              <div v-if="temporalLayers.length === 0" class="debug-info">
                没有时空层数据 ({{ temporalLayers.length }})
              </div>
              <!-- <div v-else class="debug-info">
                时空层数量: {{ temporalLayers.length }}
              </div> -->
              
              <div ref="cubeContainerRef" class="cube-container" :class="{ 'mosaic-overlay': shouldShowMosaic }">
                <div ref="cube3DRef" class="temporal-cube" :class="{ 'tile-mode': isTileMode }">
                  <!-- 时空立方体的分层结构 -->
                  <div 
                    v-for="(layer, index) in temporalLayers" 
                    :key="index"
                    class="temporal-layer"
                    :style="isTileMode ? {} : { 
                      transform: `translateZ(${index * 15 - (temporalLayers.length - 1) * 7.5}px)`,
                      opacity: 0.7 + (index / temporalLayers.length) * 0.3
                    }"
                    @click="selectTemporalLayer(index)"
                  >
                    <div class="layer-image" :style="{ backgroundImage: `url(${layer.image})` }"></div>
                    <div class="layer-info">
                      <div class="layer-time">{{ layer.time }}</div>
                      <div class="layer-label">{{ layer.label }}</div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="controls" :class="{ 'tile-controls': isTileMode }">
                <el-button size="small" @click="goToPreviousLayer" :disabled="temporalLayers.length === 0">
                  <el-icon><ArrowUp /></el-icon>
                  上一层
                </el-button>
                
                <div class="layer-indicator">
                  <span class="current-layer">{{ currentLayerIndex + 1 }}</span>
                  <span class="layer-separator">/</span>
                  <span class="total-layers">{{ temporalLayers.length }}</span>
                </div>
                
                <el-button size="small" @click="resetCubeView">重置视角</el-button>
                <el-button size="small" @click="toggleTileMode">{{ isTileMode ? '立体模式' : '平铺模式' }}</el-button>
                
                <el-button size="small" @click="goToNextLayer" :disabled="temporalLayers.length === 0">
                  下一层
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
              </div>
            </div>
            
            <!-- 右侧：选中的影像显示 -->
            <div class="selected-image-area" :class="{ 'mosaic-overlay': shouldShowMosaic }">
              <div class="selected-image-display" :style="{ backgroundImage: selectedImageUrl ? `url(${selectedImageUrl})` : 'none' }">
                <div v-if="!selectedImageUrl" class="no-image-selected">
                  <el-icon size="48"><Picture /></el-icon>
                  <p>请从左侧旋转区域选择一张影像</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
   
    </el-dialog>

    <!-- 切片详情弹窗 -->
    <el-dialog
      v-model="sliceDetailModalVisible"
      title="切片详情"
      width="1000px"
      :close-on-click-modal="false"
    >
      <div v-if="sliceDetailData" class="slice-detail-content">
        <!-- 标签页切换 -->
        <el-tabs v-model="sliceDetailActiveTab" type="card">
          <!-- 立方体切片信息 -->
          <el-tab-pane label="立方体切片" name="cube-slice">
            <div v-if="sliceDetailData.cubeSliceInfo" class="slice-info-section">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="切片ID">
                  {{ sliceDetailData.cubeSliceInfo.sliceId }}
          </el-descriptions-item>
          <el-descriptions-item label="立方体ID">
                  {{ sliceDetailData.cubeSliceInfo.cubeId }}
          </el-descriptions-item>
          <el-descriptions-item label="季度">
                  {{ sliceDetailData.cubeSliceInfo.quarter }}
          </el-descriptions-item>
          <el-descriptions-item label="文件名">
                  {{ sliceDetailData.cubeSliceInfo.fileName }}
          </el-descriptions-item>
          <el-descriptions-item label="文件格式">
                  {{ sliceDetailData.cubeSliceInfo.fileFormat }}
          </el-descriptions-item>
          <el-descriptions-item label="成像时间">
                  {{ formatTime(sliceDetailData.cubeSliceInfo.imagingTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="地理位置">
                  {{ sliceDetailData.cubeSliceInfo.location }}
          </el-descriptions-item>
          <el-descriptions-item label="分辨率">
                  {{ sliceDetailData.cubeSliceInfo.resolution || '未知' }}
          </el-descriptions-item>
          <el-descriptions-item label="切片路径" :span="2">
                  {{ sliceDetailData.cubeSliceInfo.slicePath }}
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">
                  {{ sliceDetailData.cubeSliceInfo.sliceDesc || '无' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <!-- 浏览图信息 -->
              <div v-if="sliceDetailData.cubeSliceInfo.browseImagePath" class="browse-image-section">
          <h4>浏览图信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="浏览图路径">
                    {{ sliceDetailData.cubeSliceInfo.browseImagePath }}
            </el-descriptions-item>
            <el-descriptions-item label="浏览图文件名">
                    {{ sliceDetailData.cubeSliceInfo.browseFileName }}
            </el-descriptions-item>
            <el-descriptions-item label="浏览图格式">
                    {{ sliceDetailData.cubeSliceInfo.browseFormat }}
            </el-descriptions-item>
            <el-descriptions-item label="操作">
                    <el-button type="primary" @click="viewSliceBrowseImage(sliceDetailData.cubeSliceInfo)">
                查看浏览图
              </el-button>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <!-- 创建信息 -->
        <div class="create-info-section">
          <h4>创建信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="创建时间">
                    {{ formatTime(sliceDetailData.cubeSliceInfo.created) }}
            </el-descriptions-item>
            <el-descriptions-item label="更新时间">
                    {{ formatTime(sliceDetailData.cubeSliceInfo.updated) }}
            </el-descriptions-item>
            <el-descriptions-item label="创建人">
                    {{ sliceDetailData.cubeSliceInfo.createdBy }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
            </div>
            <div v-else class="no-data">
              <el-empty description="暂无立方体切片数据" />
            </div>
          </el-tab-pane>
          
          <!-- 用户结果切片信息 -->
          <el-tab-pane label="用户结果切片" name="result-slice">
            <div v-if="sliceDetailData.resultSliceInfo && sliceDetailData.resultSliceInfo.length > 0" class="result-slice-section">
              <div v-for="(resultSlice, index) in sliceDetailData.resultSliceInfo" :key="index" class="result-slice-item">
                <h4>结果切片 {{ index + 1 }}</h4>
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="立方体ID">
                    {{ resultSlice.cubeId }}
                  </el-descriptions-item>
                  <el-descriptions-item label="用户ID">
                    {{ resultSlice.userId }}
                  </el-descriptions-item>
                  <el-descriptions-item label="原始切片ID">
                    {{ resultSlice.rawSliceId }}
                  </el-descriptions-item>
                  <el-descriptions-item label="分析类型">
                    {{ resultSlice.analysisType }}
                  </el-descriptions-item>
                  <el-descriptions-item label="结果切片路径">
                    {{ resultSlice.resultSlicePath }}
                  </el-descriptions-item>
                  <el-descriptions-item label="文件名">
                    {{ resultSlice.fileName }}
                  </el-descriptions-item>
                  <el-descriptions-item label="文件格式">
                    {{ resultSlice.fileFormat }}
                  </el-descriptions-item>
                  <el-descriptions-item label="分析时间">
                    {{ formatTime(resultSlice.analysisTime) }}
                  </el-descriptions-item>
                  <el-descriptions-item label="地理位置">
                    {{ resultSlice.location }}
                  </el-descriptions-item>
                  <el-descriptions-item label="结果描述">
                    {{ resultSlice.resultDesc }}
                  </el-descriptions-item>
                  <el-descriptions-item label="分辨率">
                    {{ resultSlice.resolution }}
                  </el-descriptions-item>
                  <el-descriptions-item label="任务ID">
                    {{ resultSlice.taskId }}
                  </el-descriptions-item>
                </el-descriptions>
                
                <!-- 浏览图信息 -->
                <div v-if="resultSlice.browse_image_path || resultSlice.browseImagePath" class="browse-image-section">
                  <h5>浏览图信息</h5>
                  <el-descriptions :column="2" border>
                    <el-descriptions-item label="浏览图路径">
                      {{ resultSlice.browse_image_path || resultSlice.browseImagePath }}
                    </el-descriptions-item>
                    <el-descriptions-item label="操作">
                      <el-button type="primary" @click="viewResultSliceBrowseImage(resultSlice)">
                        查看浏览图
                      </el-button>
                    </el-descriptions-item>
                  </el-descriptions>
                </div>
                
                <!-- 创建信息 -->
                <div class="create-info-section">
                  <h5>创建信息</h5>
                  <el-descriptions :column="2" border>
                    <el-descriptions-item label="创建时间">
                      {{ formatTime(resultSlice.created) }}
                    </el-descriptions-item>
                    <el-descriptions-item label="更新时间">
                      {{ formatTime(resultSlice.updated) }}
                    </el-descriptions-item>
                    <el-descriptions-item label="创建人">
                      {{ resultSlice.createdBy }}
                    </el-descriptions-item>
                  </el-descriptions>
                </div>
                
                <el-divider v-if="index < sliceDetailData.resultSliceInfo.length - 1" />
              </div>
            </div>
            <div v-else class="no-data">
              <el-empty description="暂无用户结果切片数据" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      
      <template #footer>
        <el-button @click="sliceDetailModalVisible = false">关闭</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed, nextTick, markRaw } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download, Edit, Crop, Position, Close, Upload, View as ViewIcon, ArrowRight, ArrowLeft, Picture, Delete, Plus, Loading, SuccessFilled, ArrowUp, ArrowDown, WarningFilled, DocumentRemove, Filter, Check } from '@element-plus/icons-vue'
import CubeNav from '@/components/Cube/Nav.vue'



// OpenLayers 地图相关导入
import 'ol/ol.css'
import Map from 'ol/Map'
import View from 'ol/View'
import TileLayer from 'ol/layer/Tile'
import ImageLayer from 'ol/layer/Image'
import XYZ from 'ol/source/XYZ'
import WMTS from 'ol/source/WMTS'
import WMTSTileGrid from 'ol/tilegrid/WMTS'
import TileWMS from 'ol/source/TileWMS'
import ImageStatic from 'ol/source/ImageStatic'
import { fromLonLat, toLonLat } from 'ol/proj'
import { Select } from 'ol/interaction'
import Draw from 'ol/interaction/Draw'
import VectorSource from 'ol/source/Vector'
import VectorLayer from 'ol/layer/Vector'
import Style from 'ol/style/Style'
import Fill from 'ol/style/Fill'
import Stroke from 'ol/style/Stroke'
import Feature from 'ol/Feature'
import Polygon from 'ol/geom/Polygon'
import GeoJSON from 'ol/format/GeoJSON'
import { 
  queryCubeData, 
  getProvincesByCountry, 
  getCitiesByProvince, 
  getDistrictsByCity,
  getGeometryByType,
  getWorkflowOptions,
  exportCubeData
} from '@/api/cube/data'
import { getCubeDetail, getSliceDetail, getCubeSlices, createTask, getCubeSliceInfo, getUserResultSliceInfo } from '@/api/cubeDetail'
import { 
  clearAllBoundaries, 
  clearAllResultBoundaries, 
  setSelectionMode, 
  clearSelection,
  displayAllResultBoundaries,
  processBoundaryData,
  createDrawingHandlers,
  setupCubeBoundaryClickHandler
} from '@/utils/mapUtils'
// 响应式数据定义
const activeTab = ref('condition')

// 侧边栏宽度计算（30%浏览器宽度）
const sidebarWidth = ref(0)

// 计算侧边栏宽度
const calculateSidebarWidth = () => {
  const windowWidth = window.innerWidth
  sidebarWidth.value = Math.floor(windowWidth * 0.3)
}

// 监听窗口大小变化
const handleResize = () => {
  calculateSidebarWidth()
}

// 行政区表单数据
const regionForm = reactive({
  regionName: '',
  country: '',
  province: '',
  city: '',
  district: '',
  // 添加当前选择的级别信息
  currentLevel: null, // 当前选择的级别：'country', 'province', 'city', 'district'
  currentCode: null,  // 当前选择的代码
  currentName: null,  // 当前选择的名称
  currentType: null   // 当前选择的类型：1-国家，2-省，3-市，4-区县
})

// 时间范围数据
const timeRange = reactive({
  dateRange: [],
  quickRange: ''
})

// 查询条件
const filters = reactive({ 
})

// 云量数据
const cloudAmount = reactive({
  range: [2, 20],
  min: '2',
  max: '20'
})

// 选项数据
const countryOptions = ref([
  { value: '100000', label: '中华人民共和国' },
  { value: '200000', label: '美国' }
])

const provinceOptions = ref([])
const cityOptions = ref([])
const districtOptions = ref([])

// 加载状态
const loading = reactive({
  province: false,
  city: false,
  district: false
})

// API请求函数
const loadProvinces = async (countryCode) => {
  try {
    
    loading.province = true
    const response = await getProvincesByCountry(countryCode)
    provinceOptions.value = (response.data || []).map(item => ({ value: item.regionId, label: item.regionName, code: item.regionId }))
    console.log('省份选项:', provinceOptions.value)
  } catch (error) {
    console.error('加载省份失败:', error)
    // ElMessage.error('加载省份数据失败')
  } finally {
    loading.province = false
  }
}

const loadCities = async (provinceCode) => {
  try {
    loading.city = true
    const response = await getCitiesByProvince(provinceCode)
    cityOptions.value = (response.data || []).map(item => ({ value: item.regionId, label: item.regionName, code: item.regionId }))
  } catch (error) {
    console.error('加载城市失败:', error)
    ElMessage.error('加载城市数据失败')
  } finally {
    loading.city = false
  }
}

const loadDistricts = async (cityCode) => {
  try {
    loading.district = true
    const response = await getDistrictsByCity(cityCode)
    districtOptions.value = (response.data || []).map(item => ({ value: item.regionId, label: item.regionName, code: item.regionId }))
  } catch (error) {
    console.error('加载区县失败:', error)
    ElMessage.error('加载区县数据失败')
  } finally {
    loading.district = false
  }
}


// 表格配置已重构为直接在模板中定义，提高可读性和维护性

// 查询结果数据
const results = ref([])
const totalResults = ref(0) // 总结果数

// 表格相关状态
const selectedResults = ref([])
const selectAllResults = ref(false)
const tableRef = ref()

// 分页配置
const page = reactive({
  current: 1,
  size: 20 // 固定每页显示20条
  // maxPages: 20 // 移除最大页数限制，让分页功能正常工作
})

// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(totalResults / page.size)
})

// 上一页
const goToPreviousPage = () => {
  if (page.current > 1) {
    page.current--
    doSearch()
  }
}

// 下一页
const goToNextPage = () => {
  if (page.current < totalPages.value) {
    page.current++
    doSearch()
  }
}

// 地图实例
const map = ref(null)

// 地图选择模式
const selectionMode = ref('')

// 边界相关变量
const Boundary = ref(null) // 存储边界信息（SHP上传或绘制）
const uploadDialogVisible = ref(false) // 上传弹窗显示状态
const uploading = ref(false) // 上传状态

// 时序分析相关变量
const timeSeriesModalVisible = ref(false) // 时序分析弹窗显示状态
const timeSeriesLoading = ref(false) // 时序分析加载状态
const selectedCubeId = ref('') // 选中的cube ID

// 生命周期相关变量
const lifecycleModalVisible = ref(false) // 生命周期弹窗显示状态
const lifecycleClickCount = ref(0) // 生命周期查看点击次数

// 计算属性：判断是否应该显示马赛克效果（奇数点击时）
const shouldShowMosaic = computed(() => {
  return lifecycleClickCount.value % 2 === 1
})
const lifecycleData = reactive({
  cube_id: '',
  grid_id: '',
  description: '',
  created: '',
  updated: '',
  imaging_time: '',
  storage_time: '',
  product_type: '',
  security_level: '',
  season: '',
  resolution: '',
  location: '',
  status: '',
  history: [],
  images: [],
  slices: [] // 立方体切片数据
})

// 选中的切片信息
const selectedSliceInfo = ref(null)
const selectedImageUrl = ref('') // 选中的影像URL

  // 切片相关数据
  const cubeSlices = ref([]) // 当前立方体的所有切片
  const userResultSlices = ref([]) // 当前用户的结果切片
  const sliceLoading = ref(false) // 切片加载状态
const sliceDetailModalVisible = ref(false) // 切片详情弹窗显示状态
const sliceDetailData = ref(null) // 切片详情数据（包含两个表的数据）
const sliceDetailActiveTab = ref('cube-slice') // 切片详情弹窗当前激活的标签页
const cubeContainerRef = ref(null) // 立方体容器引用
const cube3DRef = ref(null) // 3D立方体引用
const currentCubeRotation = ref({ x: 0, y: 0, z: 0 }) // 当前立方体旋转角度
const isTileMode = ref(false) // 是否显示平铺模式
const temporalLayers = ref([]) // 时空分层数据
const selectedLayerIndex = ref(0) // 选中的层索引
const currentLayerIndex = ref(0) // 当前显示的层索引

// 将后端返回的图片路径（绝对/相对/Windows盘符）转换为可访问URL
const resolveImageUrl = (path) => {
  try {
    if (!path) {
      console.warn('resolveImageUrl: 路径为空')
      return ''
    }
    
    const baseApi = import.meta.env.VITE_APP_BASE_API || '/dev-api'
    
    // 获取完整的base URL（包含协议、主机、端口）
    const getFullBaseUrl = () => {
      try {
        // 尝试从 window.location 获取完整的base URL
        if (typeof window !== 'undefined' && window.location) {
          const protocol = window.location.protocol // http: 或 https:
          const host = window.location.host // localhost:8081 或 domain.com
          return `${protocol}//${host}${baseApi}`
        }
      } catch (e) {
        // 如果获取失败，只返回baseApi
      }
      return baseApi
    }
    
    const fullBaseUrl = getFullBaseUrl()
    console.log('🔍 resolveImageUrl - 原始路径:', path)
    console.log('   基础API前缀:', baseApi)
    console.log('   完整基础URL:', fullBaseUrl)
    
    let finalUrl = ''
    let finalFullUrl = '' // 完整的URL（包含协议和端口）
    let urlType = ''
    
    // 直接可用的URL
    if (typeof path === 'string' && (path.startsWith('http://') || path.startsWith('https://') || path.startsWith('data:'))) {
      console.log('✅ resolveImageUrl - 识别为完整URL，直接使用')
      finalUrl = path
      finalFullUrl = path
      urlType = '完整URL'
    }
    // Windows 文件路径 D:/ 或 D:\
    else if (/^[A-Za-z]:[\\\/]/.test(path)) {
      console.log('✅ resolveImageUrl - 识别为Windows绝对路径')
      finalUrl = `${baseApi}/common/view/resource?resource=${encodeURIComponent(path)}`
      finalFullUrl = `${fullBaseUrl}/common/view/resource?resource=${encodeURIComponent(path)}`
      urlType = 'Windows绝对路径'
    }
    // 原始切片预览图路径识别（优先级最高）
    // 包括两种格式：
    // 1. GRID_CUBE_xxx/文件名.jpg（直接在VIZ根目录下，走/viz接口）
    // 2. /default_user/ARD_CUB_GRIDT0_default_user_VIZ/...（用户VIZ目录下，走/common/view/resource接口）
    // 3. 包含 ARD_CUB_GRIDT0_USR 的用户数据路径（走/common/view/resource接口）
    else {
      // 判断是否为用户数据路径（结果切片在用户文件夹下，应该走/common/view/resource接口）
      const isUserDataPath = () => {
        // 格式1: 以 /default_user/ 或 default_user/ 开头（最高优先级）
        if (path.startsWith('/default_user/') || path.startsWith('default_user/')) {
          console.log('✅ isUserDataPath - 匹配格式1: 以default_user开头')
          return true
        }
        
        // 格式2: 包含 ARD_CUB_GRIDT0_USR（用户数据根目录标识）
        if (path.includes('ARD_CUB_GRIDT0_USR')) {
          console.log('✅ isUserDataPath - 匹配格式2: 包含ARD_CUB_GRIDT0_USR')
          return true
        }
        
        // 格式3: 包含 ARD_CUB_GRIDT0_xxx_VIZ 且路径包含 default_user（用户VIZ目录）
        if (path.includes('default_user') && /ARD_CUB_GRIDT0_[^/]+_VIZ/.test(path)) {
          console.log('✅ isUserDataPath - 匹配格式3: 包含default_user和ARD_CUB_GRIDT0_xxx_VIZ')
          return true
        }
        
        console.log('❌ isUserDataPath - 未匹配任何格式')
        return false
      }
      
      // 判断是否为原始切片预览图路径（在OFF_VIZ根目录下，走/viz接口）
      const isOriginalSliceVizImage = () => {
        // 格式: GRID_CUBE_xxx/文件名.jpg/png（直接在VIZ根目录下，不包含default_user）
        const pattern = /^\/?GRID_CUBE_[^/]+\/.*\.(jpg|jpeg|png|JPG|JPEG|PNG)$/
        // 确保不是用户数据路径
        if (pattern.test(path) && !path.includes('default_user') && !path.includes('ARD_CUB_GRIDT0_USR')) {
          return true
        }
        return false
      }
      
      // 优先判断用户数据路径（结果切片使用）
      if (isUserDataPath()) {
        // 用户数据路径走 /common/view/resource 接口（和原始切片的浏览图接口一样）
        console.log('✅ resolveImageUrl - 识别为用户数据路径（走/common/view/resource接口）')
        console.log('   原始路径:', path)
        console.log('   路径类型检查:', {
          startsWithDefaultUser: path.startsWith('/default_user/') || path.startsWith('default_user/'),
          containsUSR: path.includes('ARD_CUB_GRIDT0_USR'),
          containsVIZ: /ARD_CUB_GRIDT0_[^/]+_VIZ/.test(path)
        })
        finalUrl = `${baseApi}/common/view/resource?resource=${encodeURIComponent(path)}`
        finalFullUrl = `${fullBaseUrl}/common/view/resource?resource=${encodeURIComponent(path)}`
        urlType = '用户数据路径（结果切片）'
        console.log('   📌 相对URL（用于img src）:', finalUrl)
        console.log('   📌 完整URL（含协议端口）:', finalFullUrl)
        console.log('   📌 编码后的路径参数:', encodeURIComponent(path))
      }
      // 原始切片预览图路径（在OFF_VIZ根目录下）
      else if (isOriginalSliceVizImage()) {
        // 原始切片预览图路径走 /viz 接口
        const cleanPath = path.startsWith('/') ? path.substring(1) : path
        finalUrl = `${baseApi}/ard/dataretrieval/cube/viz?imagePath=${encodeURIComponent(cleanPath)}`
        finalFullUrl = `${fullBaseUrl}/ard/dataretrieval/cube/viz?imagePath=${encodeURIComponent(cleanPath)}`
        urlType = '原始切片预览图路径（VIZ）'
        console.log('✅ resolveImageUrl - 识别为原始切片预览图路径（走/viz接口）')
        console.log('   原始路径:', path)
        console.log('   清理后路径:', cleanPath)
        console.log('   📌 相对URL（用于img src）:', finalUrl)
        console.log('   📌 完整URL（含协议端口）:', finalFullUrl)
      }
      // 以 / 开头的相对用户数据路径（其他用户数据，非预览图）
      else if (path.startsWith('/')) {
        console.log('✅ resolveImageUrl - 识别为以/开头的用户数据路径（非预览图）')
        // 显示未编码的路径参数
        const resourceParam = path
        finalUrl = `${baseApi}/common/view/resource?resource=${encodeURIComponent(path)}`
        finalFullUrl = `${fullBaseUrl}/common/view/resource?resource=${encodeURIComponent(path)}`
        urlType = '用户数据路径'
        console.log('   路径参数（未编码）:', resourceParam)
        console.log('   📌 相对URL（用于img src）:', finalUrl)
        console.log('   📌 完整URL（含协议端口）:', finalFullUrl)
      }
      // 其他相对路径，补一个 /
      else {
        const resourcePath = '/' + path.replace(/^\//, '')
        finalUrl = `${baseApi}/common/view/resource?resource=${encodeURIComponent(resourcePath)}`
        finalFullUrl = `${fullBaseUrl}/common/view/resource?resource=${encodeURIComponent(resourcePath)}`
        urlType = '默认相对路径'
        console.log('✅ resolveImageUrl - 使用默认路径处理')
        console.log('   路径参数（未编码）:', resourcePath)
        console.log('   📌 相对URL（用于img src）:', finalUrl)
        console.log('   📌 完整URL（含协议端口）:', finalFullUrl)
      }
    }
    
    // 统一打印最终URL（包含未编码的路径参数和完整URL）
    console.log('━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━')
    console.log('📸 图片URL拼接完成')
    console.log('   输入路径:', path)
    console.log('   识别类型:', urlType)
    console.log('   相对URL（用于img src）:', finalUrl)
    console.log('   完整URL（含协议端口）:', finalFullUrl)
    if (finalUrl.includes('?') && finalUrl.includes('=')) {
      // 尝试解析并显示未编码的参数
      const urlObj = new URL(finalFullUrl.startsWith('http') ? finalFullUrl : `http://localhost${finalFullUrl}`)
      const params = new URLSearchParams(urlObj.search)
      console.log('   URL参数（未编码）:')
      params.forEach((value, key) => {
        console.log(`     ${key}:`, decodeURIComponent(value))
      })
    }
    console.log('━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━')
    
    // 如果最终URL为空，说明路径没有被正确识别，使用默认处理
    if (!finalUrl || finalUrl === '') {
      console.error('❌ resolveImageUrl - URL为空，路径可能未被正确识别:', path)
      console.error('   路径类型检查:', {
        isString: typeof path === 'string',
        pathLength: path?.length,
        startsWithSlash: path?.startsWith('/'),
        startsWithDefaultUser: path?.startsWith('/default_user/'),
        containsUSR: path?.includes('ARD_CUB_GRIDT0_USR'),
        containsVIZ: /ARD_CUB_GRIDT0_[^/]+_VIZ/.test(path || '')
      })
      // 即使无法识别，也尝试使用默认路径处理
      const resourcePath = path.startsWith('/') ? path : '/' + path
      finalUrl = `${baseApi}/common/view/resource?resource=${encodeURIComponent(resourcePath)}`
      console.warn('⚠️ resolveImageUrl - 使用默认路径处理:', finalUrl)
    }
    
    return finalUrl
  } catch (e) {
    console.error('❌ resolveImageUrl - 处理失败:', e, '路径:', path)
    // 即使出错，也尝试返回一个URL
    if (path) {
      const baseApi = import.meta.env.VITE_APP_BASE_API || '/dev-api'
      return `${baseApi}/common/view/resource?resource=${encodeURIComponent(path)}`
    }
    return ''
  }
}

// 时序分析表单数据
const timeSeriesForm = reactive({
  taskName: '',
  description: '',
  timeStart: '',
  timeEnd: '',
  timeInterval: 'week',
  analysisType: 'none',
  interpolationMethod: 'linear',
  outputResolution: '20m'
})

// 任务配置表单数据
const taskForm = reactive({
  selectedData: [],
  processingCenter: '',
  autoAssigned: false,
  taskLevel: 'public',
  workflow: '',
  workflowDescription: '',
  // 任务类型设置
  taskType: 'immediate', // 'immediate' 立即执行, 'scheduled' 定时任务
  isScheduled: false, // 是否为定时任务
  // 定时任务参数
  scheduledParams: {
    executionTime: '', // 执行时间
    repeatType: 'once', // 重复类型: 'once' 一次, 'daily' 每日, 'weekly' 每周, 'monthly' 每月
    repeatInterval: 1, // 重复间隔
    endTime: '', // 结束时间
    timezone: 'Asia/Shanghai' // 时区
  }
})

// 任务相关状态
const activeTaskTab = ref('basic')
const taskProgressVisible = ref(false)
const taskSuccessVisible = ref(false)
const createdTaskId = ref('')

// 数据选择相关状态
const taskDataTable = ref(null)

// 立方体和切片选择相关状态
const selectedCubesForTask = ref([]) // 选中的立方体
const expandedCubes = ref({}) // 展开的立方体状态 {cubeId: true/false}
const selectedSlicesForCube = ref({}) // 每个立方体选中的切片 {cubeId: [sliceId1, sliceId2, ...]}

// 立方体展开状态管理 - 使用更严格的状态管理
const cubeExpansionState = ref({}) // 立方体展开状态 {cubeId: {expanded: boolean, loading: boolean, error: string}}

// 切片筛选相关状态
const sliceFilter = ref({
  dateRange: [], // 时间范围筛选 [startDate, endDate]
  quarter: '', // 季度筛选
  sliceType: '', // 切片类型筛选
  description: '' // 描述信息模糊匹配
})

// 可用的筛选选项
const availableYears = ref([]) // 可用年份列表
const availableQuarters = ref([]) // 可用季度列表
const availableSliceTypes = ref([]) // 可用切片类型列表

// 切片加载状态
const isLoadingSlices = ref(false) // 是否正在加载切片数据

// 调试函数 - 打印当前所有立方体的展开状态
const debugExpansionStates = () => {
  console.log('=== 立方体展开状态调试 ===')
  console.log('expandedCubes:', expandedCubes.value)
  console.log('cubeExpansionState:', cubeExpansionState.value)
  console.log('selectedCubesForTask:', selectedCubesForTask.value.map(c => ({ id: c.id, cubeId: c.cubeId })))
  console.log('========================')
}

// 切片数据加载状态
const cubeSlicesLoading = ref({}) // 每个立方体的切片加载状态 {cubeId: true/false}
const cubeSlicesError = ref({}) // 每个立方体的切片加载错误 {cubeId: errorMessage}
const cubeSlicesCache = ref({}) // 每个立方体的切片数据缓存 {cubeId: slices[]}

// 任务进度数据
const taskProgress = reactive({
  percentage: 0,
  description: '',
  status: '',
  loading: true
})

// 工作流选项数据
const workflowOptions = ref([])
const workflowLoading = ref(false)

// 工作流描述映射（保留作为备用）
const workflowDescriptions = {
  'workflow_20231026_101522': '用于处理卫星遥感原始数据',
  'workflow_20231027_143045': '训练土地覆盖分类的机器学习模型',
  'workflow_20241119_160000': '完整的遥感影像变化检测工作流，包含数据读取、预处理、算法执行和结果输出。',
  'workflow_20250820_110000': '专门用于从高分辨率卫星影像中识别和提取舰船等水上目标。'
}

// 加载工作流选项
const loadWorkflowOptions = async () => {
  try {
    workflowLoading.value = true
    const response = await getWorkflowOptions()
    if (response && response.data) {
      workflowOptions.value = response.data.map(workflow => ({
        value: workflow.workflowId.toString(), // 使用工作流ID作为value
        label: workflow.workflowName,
        description: workflow.description,
        category: workflow.category,
        architecture: workflow.architecture,
        version: workflow.version,
        algorithmCode: workflow.algorithmCode // 保存算法代码用于后端匹配
      }))
      console.log('工作流选项加载成功:', workflowOptions.value)
    }
  } catch (error) {
    console.error('加载工作流选项失败:', error)
    ElMessage.warning('加载工作流选项失败，将使用默认选项')
    // 使用默认选项作为备用
    workflowOptions.value = [
      { value: 'workflow_20231026_101522', label: '植被指数计算', description: '用于处理卫星遥感原始数据' },
      { value: 'workflow_20231027_143045', label: '土地覆盖分类模型训练', description: '训练土地覆盖分类的机器学习模型' },
      { value: 'workflow_20241119_160000', label: '遥感影像变化检测分析流程', description: '完整的遥感影像变化检测工作流，包含数据读取、预处理、算法执行和结果输出。' },
      { value: 'workflow_20250820_110000', label: '目标识别与提取流程', description: '专门用于从高分辨率卫星影像中识别和提取舰船等水上目标。' }
    ]
  } finally {
    workflowLoading.value = false
  }
}

// 导出相关变量
const exportDialogVisible = ref(false) // 导出弹窗显示状态
const exportLoading = ref(false) // 导出加载状态
const exportForm = reactive({
  format: 'hdf5', // 导出格式：hdf5 或 cub
  imageFormat: 'tif' // 内部影像格式：tif 或 cog（仅当format为cub时有效）
})

// 略缩图相关变量
const thumbnailLayers = ref({}) // 存储略缩图图层，key为结果ID

// 结果边界管理
const resultBoundaries = ref(new Map()) // 存储检索结果的边界图层，key为结果ID

const uploadForm = reactive({
  fileList: []
})
const uploadRef = ref()

// 计算属性 - 现在分页由后端处理，直接返回results
const pagedResults = computed(() => {
  return results.value
})

// 随机生成数据源
const generateRandomDataSource = () => {
  const dataSources = ['北京中心', '上海中心', '黑龙江中心', '广东中心', '四川中心']
  return dataSources[Math.floor(Math.random() * dataSources.length)]
}

// 随机生成数据大小（几百MB到1GB左右）
const generateRandomDataSize = () => {
  const minMB = 200
  const maxMB = 1200
  const sizeMB = Math.floor(Math.random() * (maxMB - minMB + 1)) + minMB
  
  if (sizeMB >= 1024) {
    return `${(sizeMB / 1024).toFixed(1)}GB`
  } else {
    return `${sizeMB}MB`
  }
}

// 可用于选择的数据列表
const availableDataForSelection = computed(() => {
  return results.value.map(item => ({
    id: item.id,
    name: item.fileName || item.name || `数据-${item.id}`,
    source: generateRandomDataSource(),
    size: generateRandomDataSize(),
    createTime: item.createTime || item.time || '未知时间',
    selected: false
  }))
})

// 时间格式化函数
const formatTime = (timestamp) => {
  if (!timestamp) return '-'
  const date = new Date(timestamp)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
   
  })
}


const handleFileChange = (file) => {
  console.log('文件选择事件触发:', file)
  console.log('文件对象:', file)
  console.log('文件raw属性:', file.raw)
  
  // 将文件添加到文件列表中
  if (file && file.raw) {
    uploadForm.fileList = [file]
    console.log('文件已添加到列表:', uploadForm.fileList)
  } else {
    console.warn('文件对象无效或缺少raw属性')
  }
}

const beforeUpload = (file) => {
  const isValidType = file.type === 'application/octet-stream' || 
                     file.name.endsWith('.shp') || 
                     file.name.endsWith('.zip')
  if (!isValidType) {
    ElMessage.error('请选择有效的SHP文件或ZIP压缩包')
    return false
  }
  // 允许文件被添加到列表中，但不自动上传
  return true
}

const handleUpload = async () => {
  console.log('当前文件列表:', uploadForm.fileList)
  console.log('文件列表长度:', uploadForm.fileList.length)
  
  if (uploadForm.fileList.length === 0) {
    ElMessage.warning('请先选择文件')
    return
  }

  uploading.value = true
  try {
    const file = uploadForm.fileList[0].raw
    console.log('准备处理的文件:', file)
    await processShpFile(file)
    uploadDialogVisible.value = false
    ElMessage.success('SHP边界文件上传成功，已加载到地图中')
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error('上传失败：' + error.message)
  } finally {
    uploading.value = false
  }
}

const processShpFile = async (file) => {
  // 这里需要根据实际情况处理SHP文件
  // 可能需要调用后端API来解析SHP文件
  // 或者使用前端库如shpjs来解析
  
  // 处理SHP文件
  // TODO: 实现真实的SHP文件解析逻辑
  
  // 创建示例多边形作为SHP边界
  createShpBoundary()
}

const createShpBoundary = () => {
  // 清除之前的SHP边界图层
  if (map.value) {
    const layers = map.value.getLayers()
    layers.forEach(layer => {
      if (layer.get('name') === 'shpBoundary') {
        map.value.removeLayer(layer)
      }
    })
  }

  // 创建示例多边形（这里应该根据实际SHP数据创建）
  const coordinates = [
    [114.0, 22.5],
    [114.2, 22.5],
    [114.2, 22.7],
    [114.0, 22.7],
    [114.0, 22.5]
  ].map(coord => fromLonLat(coord))

  const polygon = new Polygon([coordinates])
  const feature = new Feature(polygon)
  
  const vectorSource = new VectorSource({
    features: [feature]
  })
  
  const vectorLayer = new VectorLayer({
    source: vectorSource,
    name: 'shpBoundary',
    style: new Style({
      fill: new Fill({
        color: 'rgba(0, 0, 255, 0.1)'
      }),
      stroke: new Stroke({
        color: 'blue',
        width: 2
      })
    })
  })

  map.value.addLayer(vectorLayer)
  
  // 保存边界信息到Boundary变量中
  Boundary.value = {
    type: 'shp_upload',
    geometry: feature.getGeometry(),
    coordinates: coordinates,
    source: 'shp_file',
    extent: vectorSource.getExtent(),
    feature: feature
  }
  
  // 缩放到SHP边界范围
  const extent = vectorSource.getExtent()
  map.value.getView().fit(extent, {
    padding: [50, 50, 50, 50],
    duration: 1000
  })
}

// 通用行政区变化处理函数

//   const config = levelConfig[level]
//   if (!config) return

//   // 清空下级选择
//   config.clearFields.forEach(field => {
//     regionForm[field] = ''
//   })
//   config.clearOptions.forEach(optionKey => {
//     eval(`${optionKey}.value = []`)
//   })

//   // 加载下级数据
//   if (code && config.loadData) {
//     console.log(`请求该行政区的GeoJSON（type=${config.type}）`)
//     await config.loadData(code)
//   }

//   // 获取选中信息并请求GeoJSON
//   if (code) {
//     const options = eval(`${config.optionsKey}.value`)
//     const selected = options.find(o => o.value === code)
    
//     if (selected) {
//       // 更新当前选择的级别信息
//       regionForm.currentLevel = level
//       regionForm.currentCode = code
//       regionForm.currentName = selected.label
//       regionForm.currentType = config.type
      
//       console.log(`选中的${level}信息:`, selected)
//       console.log('请求参数:', { type: config.type, name: selected.label, code: code })
      
      
//       try {
//         const response = await getGeometryByType({ 
//           type: config.type, 
//           name: selected.label,
//           code: code
//         })
//         console.log(`请求该行政区的GeoJSON（type=${config.type}）完整响应:`, response)
//         if (response.data) {
//           console.log('找到GeoJSON数据')
//           addGeoJSONToMap(response.data)
          
//           // 将行政区边界信息保存到Boundary变量中
//           Boundary.value = {
//             type: 'region_boundary',
//             geometry: response.data,
//             regionType: config.type,
//             regionCode: code,
//             regionName: selected.label,
//             source: 'region_selection'
//           }
//         } else {
//           console.log('未找到GeoJSON数据，可能数据库中不存在该行政区的几何数据')
//         }
//       } catch (error) {
//         console.error('获取行政区GeoJSON失败:', error)
//       }
//     } else {
//       console.error(`未找到选中的${level}信息`)
//     }
//   } else {
//     // 如果code为空，清空当前选择信息
//     regionForm.currentLevel = null
//     regionForm.currentCode = null
//     regionForm.currentName = null
//     regionForm.currentType = null
    
//     // 清空行政区边界
//     if (Boundary.value && Boundary.value.source === 'region_selection') {
//       clearBoundary()
//     }
    
//     // 清除地图上的GeoJSON数据
//     if (map.value) {
//       const administrativeLayer = map.value.getLayers().getArray().find(layer => layer.get('name') === 'administrativeLayer')
//       if (administrativeLayer) {
//         const source = administrativeLayer.getSource()
//         source.clear()
//         console.log('已清除行政区GeoJSON数据')
//       }
//     }
//   }
// }

// 事件处理方法 - 使用通用函数
const handleCountryChange = (countryCode) => handleRegionChange('country', countryCode)
const handleProvinceChange = (provinceCode) => handleRegionChange('province', provinceCode)
const handleCityChange = (cityCode) => handleRegionChange('city', cityCode)
const handleDistrictChange = (districtCode) => handleRegionChange('district', districtCode)

const handleDateRangeChange = (val) => {
  if (val) timeRange.quickRange = ''
}

const setQuickRange = (range) => {
  timeRange.quickRange = range
  const end = new Date()
  const start = new Date()

  switch (range) {
    case '3days':
      start.setDate(end.getDate() - 3)
      break
    case '1week':
      start.setDate(end.getDate() - 7)
      break
    case '1month':
      start.setMonth(end.getMonth() - 1)
      break
    case '6months':
      start.setMonth(end.getMonth() - 6)
      break
    case '1year':
      start.setFullYear(end.getFullYear() - 1)
      break
  }

  const fmt = (d) => `${d.getFullYear()}/${String(d.getMonth() + 1).padStart(2, '0')}/${String(d.getDate()).padStart(2, '0')}`
  timeRange.dateRange = [fmt(start), fmt(end)]
}

const handleCloudAmountChange = (v) => {
  cloudAmount.min = String(v[0])
  cloudAmount.max = String(v[1])
}

const handleMinInput = (v) => {
  const n = parseInt(v) || 0
  if (n >= 0 && n <= 100) {
    cloudAmount.range[0] = n
    if (n > cloudAmount.range[1]) cloudAmount.range[1] = n
  }
}

const handleMaxInput = (v) => {
  const n = parseInt(v) || 0
  if (n >= 0 && n <= 100) {
    cloudAmount.range[1] = n
    if (n < cloudAmount.range[0]) cloudAmount.range[0] = n
  }
}



// 切换分组展开状态
const toggleGroupExpanded = (group) => {
  group.expanded = !group.expanded
}

// 切换分组全选状态
const toggleGroupSelectAll = (group) => {
  group.items.forEach(item => {
    item.selected = group.selectAll ? [...item.sensors] : []
  })
}

// 更新分组全选状态
const updateGroupSelectAll = () => {
  if (dataType.active === 'visible') {
    // 更新每个分组的全选状态
    dataType.visible.groups.forEach(group => {
      const groupAllSelected = group.items.every(item => item.selected.length === item.sensors.length)
      group.selectAll = groupAllSelected
    })
  }
}

// 处理传感器选择变化
const handleSensorChange = () => {
  updateGroupSelectAll()
}

// 获取最低非空的行政区级别 - 优化版本，直接使用当前选择信息
const getLowestNonEmptyRegion = () => {
  // 直接使用当前选择的信息，避免重复查找
  if (regionForm.currentLevel && regionForm.currentCode && regionForm.currentName && regionForm.currentType) {
    return {
      type: regionForm.currentType,
      name: regionForm.currentName,
      code: regionForm.currentCode,
      level: regionForm.currentLevel
    }
  }
  return null
}

// 构建数据类型查询参数

// 处理表格选择变化
// 防止选择变化的递归调用
const isUpdatingSelection = ref(false)

const onSelectionChange = (rows) => {
  console.log('=== 表格选择变化 ===')
  console.log('事件传入的行数:', rows.length)
  console.log('事件传入的行:', rows.map(row => ({ 
    id: row.id, 
    cubeId: row.cubeId, 
    gridId: row.gridId,
    name: row.cubeName 
  })))
  
  // 如果正在更新选择状态，跳过处理（防止递归调用）
  if (isUpdatingSelection.value) {
    console.log('正在更新选择状态，跳过本次事件处理')
    return
  }
  
  // 重要：rows 参数应该包含所有当前选中的行（包括之前选中的）
  // 但是 Element Plus 的 toggleRowSelection 可能在多次调用时导致 rows 参数不正确
  // 因此，我们总是使用 getSelectionRows() 获取表格的实际选中状态
  let actualSelectedRows = rows
  
  // 始终使用 getSelectionRows() 获取最准确的选中行（优先于事件参数）
  if (tableRef.value) {
    const tableSelectedRows = tableRef.value.getSelectionRows() || []
    console.log('表格实际选中的行数:', tableSelectedRows.length)
    console.log('表格实际选中的行:', tableSelectedRows.map(r => ({ 
      cubeId: r.cubeId, 
      gridId: r.gridId 
    })))
    
    // 如果表格实际选中的行数与事件参数不一致，使用表格的实际状态
    if (tableSelectedRows.length !== rows.length) {
      console.warn('表格选择状态不一致！事件参数:', rows.length, '行，表格实际:', tableSelectedRows.length, '行')
      actualSelectedRows = tableSelectedRows
    } else {
      // 即使数量一致，也验证每行是否匹配（因为可能存在ID不匹配的情况）
      const rowsMatch = rows.every(row => {
        const rowId = row.cubeId || row.gridId || row.id
        return tableSelectedRows.some(tsr => {
          const tsrId = tsr.cubeId || tsr.gridId || tsr.id
          return tsrId === rowId
        })
      })
      
      if (!rowsMatch) {
        console.warn('行数据不匹配，使用表格实际状态')
        actualSelectedRows = tableSelectedRows
      }
    }
  }
  
  console.log('最终使用的选中行数:', actualSelectedRows.length)
  console.log('最终使用的选中行:', actualSelectedRows.map(r => ({ 
    cubeId: r.cubeId, 
    gridId: r.gridId 
  })))
  
  // 更新选中的结果
  selectedResults.value = actualSelectedRows
  
  // 确保边界数据管理器是有效的Map对象
  if (!(resultBoundaries.value instanceof Map)) {
    console.warn('resultBoundaries不是Map对象，重新初始化')
    resultBoundaries.value = new Map()
  }
  
  // 立即更新边界颜色（列表勾选/取消勾选时，地图颜色同步变化）
  nextTick(() => {
    updateBoundaryColors()
  })
}  

const toggleSelectAllResults = (checked) => {
  selectAllResults.value = checked
  if (tableRef.value) {
    if (checked) {
      results.value.forEach(r => tableRef.value.toggleRowSelection(r, true))
    } else {
      tableRef.value.clearSelection()
    }
  }
}

// 高光谱数据全选
const toggleSelectAllHyperspectral = (checked) => {
  dataType.hyperspectral.selectAll = checked
  dataType.hyperspectral.items.forEach(item => {
    if (checked) {
      item.selected = [...item.sensors]
    } else {
      item.selected = []
    }
  })
}

// 雷达数据全选
const toggleSelectAllRadar = (checked) => {
  dataType.radar.selectAll = checked
  dataType.radar.items.forEach(item => {
    if (checked) {
      item.selected = [...item.sensors]
    } else {
      item.selected = []
    }
  })
}

// 其他数据全选
const toggleSelectAllOther = (checked) => {
  dataType.other.selectAll = checked
  dataType.other.items.forEach(item => {
    if (checked) {
      item.selected = [...item.sensors]
    } else {
      item.selected = []
    }
  })
}

const onPageChange = (p) => {
  // 移除页数限制，让分页功能正常工作
  // if (p > page.maxPages) {
  //   ElMessage.warning(`最多只能查看前${page.maxPages}页数据`)
  //   return
  // }
  page.current = p
  // 重新查询数据
  doSearch()
}


// 操作按钮处理方法
const preview = (row) => {
  // 切换显示状态
  if (row.isVisible !== undefined) {
    row.isVisible = !row.isVisible
  } else {
    row.isVisible = true
  }
  
  // 打印该行的完整数据
  console.log('点击行的完整数据:', row)
  
  // 切换略缩图显示
  toggleThumbnailOnMap(row)
  
  // 显示状态切换提示
  const status = row.isVisible ? '显示' : '隐藏'
  ElMessage.success(`${status}数据: ${row.satelliteId} - ${row.sensorId}`)
}

// 导出相关方法
const showExportDialog = () => {
  if (selectedResults.value.length === 0) {
    ElMessage.warning('请先选择要导出的立方体数据')
    return
  }
  exportDialogVisible.value = true
}

const closeExportDialog = () => {
  exportDialogVisible.value = false
  // 重置表单
  exportForm.format = 'hdf5'
  exportForm.imageFormat = 'tif'
}

const handleFormatChange = (value) => {
  // 当格式改变时，重置内部影像格式为默认值
  if (value === 'cub') {
    exportForm.imageFormat = 'tif'
  }
}

const handleExport = async () => {
  try {
    exportLoading.value = true
    
    // 构建导出参数
    const exportParams = {
      format: exportForm.format,
      imageFormat: exportForm.format === 'cub' ? exportForm.imageFormat : null,
      selectedResults: selectedResults.value.map(item => item.id || item.cubeId || item.gridId)
    }
    
    console.log('导出参数:', exportParams)
    
    // 调用导出API
    const response = await exportCubeData(exportParams)
    
    // 创建Blob对象
    const blob = new Blob([response], { type: 'application/zip' })
    
    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    
    // 生成文件名
    const timestamp = new Date().getTime()
    const fileExtension = exportForm.format === 'hdf5' ? 'hdf5' : 'cub'
    const zipFileName = `cube_export_${timestamp}.zip`
    link.download = zipFileName
    
    // 触发下载
    document.body.appendChild(link)
    link.click()
    
    // 清理
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success(`导出成功！格式：${exportForm.format.toUpperCase()}${exportForm.format === 'cub' ? `，内部影像格式：${exportForm.imageFormat.toUpperCase()}` : ''}，共导出 ${selectedResults.value.length} 个文件`)
    
    closeExportDialog()
    
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败: ' + (error.message || '请重试'))
  } finally {
    exportLoading.value = false
  }
}

// 加载用户结果切片数据
const loadUserResultSlices = async (cubeId) => {
  try {
    console.log('=== 开始加载用户结果切片数据 ===')
    console.log('立方体ID:', cubeId)
    
    console.log('开始获取用户结果切片信息...')
    const resultSliceResponse = await getUserResultSliceInfo(cubeId)
    console.log('用户结果切片API响应:', resultSliceResponse)
    console.log('API响应状态:', resultSliceResponse?.status)
    console.log('API响应数据类型:', typeof resultSliceResponse)
    console.log('API响应是否为数组:', Array.isArray(resultSliceResponse))
    
    // 处理API响应数据
    let resultSlicesData = []
    if (Array.isArray(resultSliceResponse)) {
      // 如果响应直接是数组
      resultSlicesData = resultSliceResponse
      console.log('API响应直接是数组，长度:', resultSlicesData.length)
    } else if (resultSliceResponse && resultSliceResponse.data) {
      // 如果响应是包装在data字段中的数组
      resultSlicesData = resultSliceResponse.data
      console.log('API响应在data字段中，长度:', resultSlicesData.length)
    } else {
      console.warn('用户结果切片API返回数据格式不正确')
    }
    
    if (resultSlicesData && resultSlicesData.length > 0) {
      console.log('用户结果切片数据:', resultSlicesData)
      console.log('数据长度:', resultSlicesData.length)
      
      // 将用户结果切片数据存储到响应式变量中
      userResultSlices.value = resultSlicesData
      console.log('设置的用户结果切片信息:', userResultSlices.value)
      console.log('userResultSlices.value长度:', userResultSlices.value.length)
      
      console.log('成功获取到', resultSlicesData.length, '条用户结果切片数据')
    } else {
      console.warn('该用户对该立方体没有结果切片数据')
      userResultSlices.value = []
    }
  } catch (error) {
    console.error('获取用户结果切片信息失败:', error)
    console.error('错误详情:', error.message)
    userResultSlices.value = []
  }
}

// 从详情页面查看生命周期
const handleLifecycleViewFromDetail = () => {
  alert('从详情页面查看生命周期')
}

// 生命周期查看处理
const handleLifecycleView = async (row) => {
  console.log('查看生命周期:', row)
  
  try {
    // 显示加载状态
    lifecycleModalVisible.value = true
    
    // 调用API获取立方体详情
    const response = await getCubeDetail(row.cubeId)
    console.log('立方体详情响应:', response)
    console.log('响应状态:', response ? '成功' : '失败')
    console.log('响应数据:', response?.data)
    
    // 加载立方体的切片数据（原始数据切片）
    await loadCubeSlices(row.cubeId)
    console.log('原始切片加载完成，开始加载用户结果切片...')
    
    // 加载用户结果切片数据
    await loadUserResultSlices(row.cubeId)
    console.log('用户结果切片加载完成')
    
    if (response && response.data) {
      const cubeDetail = response.data
      
      // 根据传入的立方体数据映射生命周期参数
      const cubeInfo = {
        // 基本参数 - 使用API返回的真实数据
        cube_id: cubeDetail.cubeId,
        grid_id: cubeDetail.gridId,
        created: cubeDetail.created,
        updated: cubeDetail.updated,
        imaging_time: cubeDetail.created, // 使用创建时间作为成像时间
        storage_time: cubeDetail.created, // 使用创建时间作为存储时间
        product_type: cubeDetail.gridType || "ZZ",
        security_level: cubeDetail.secretLevel || "公开",
        resolution: cubeDetail.resolutionLevel || "未知",
        location: cubeDetail.organization ? `${cubeDetail.organization}数据中心` : "默认数据中心",
        
        // 行政区划信息
        province: cubeDetail.province,
        city: cubeDetail.city,
        county: cubeDetail.county,
        
        // 文件统计信息
        total_files: cubeDetail.totalFiles,
        original_files: cubeDetail.originalFiles,
        derived_files: cubeDetail.derivedFiles,
        
        // 状态和历史记录
        status: '已完成',
        history: generateHistoryFromRow(row),
        
        // 影像数据 - 从切片数据中提取图片，如果没有则使用占位图
        images: (() => {
          const placeholderImg = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSIjZGRkIi8+PHRleHQgeD0iNTAlIiB5PSI1MCUiIGZvbnQtZmFtaWx5PSJBcmlhbCIgZm9udC1zaXplPSIxNCIgZmlsbD0iIzk5OSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZHk9Ii4zZW0iPuaXoOazleiDveWbvueJhzwvdGV4dD48L3N2Zz4='
          // 从切片数据中提取前6张图片
          if (cubeSlices.value && cubeSlices.value.length > 0) {
            return cubeSlices.value.slice(0, 6).map(slice => {
              return slice.browseImagePath ? resolveImageUrl(slice.browseImagePath) : placeholderImg
            })
          }
          // 如果没有切片数据，返回6个占位图
          return Array(6).fill(placeholderImg)
        })(),
        
        // 切片数据 - 使用加载的切片数据
        slices: cubeSlices.value || []
      }
      
      // 填充生命周期数据
      Object.assign(lifecycleData, cubeInfo)
      
      // 确保切片数据被正确设置（直接赋值确保覆盖）
      lifecycleData.slices = [...(cubeSlices.value || [])]
      console.log('直接设置lifecycleData.slices:', lifecycleData.slices)
      
      // 重新生成时空层数据（因为现在有了真实的切片数据和用户结果切片数据）
      temporalLayers.value = generateTemporalLayersFromRow(row)
      
      console.log('设置时空层数据:', temporalLayers.value)
      console.log('设置切片数据:', cubeInfo.slices)
      console.log('lifecycleData.slices:', lifecycleData.slices)
      console.log('cubeSlices.value:', cubeSlices.value)
      
      // 重置选中影像
      selectedImageUrl.value = ''
      selectedLayerIndex.value = 0
      currentLayerIndex.value = 0
      
      // 初始化时空立方体
      nextTick(() => {
        initTemporalCube()
      })
      
    } else {
      console.warn('未获取到立方体详情数据，但切片数据已加载')
      // 即使没有立方体详情，也使用已加载的切片数据
      const defaultCubeInfo = {
        cube_id: row.cubeId || "未知",
        grid_id: row.gridId || "未知",
        created: new Date().toISOString(),
        updated: new Date().toISOString(),
        security_level: "公开",
        location: "默认数据中心",
        slices: cubeSlices.value || [] // 使用已加载的切片数据
      }
      Object.assign(lifecycleData, defaultCubeInfo)
      
      // 确保切片数据被正确设置（直接赋值确保覆盖）
      lifecycleData.slices = [...(cubeSlices.value || [])]
      console.log('默认分支设置lifecycleData.slices:', lifecycleData.slices)
      
      // 即使没有立方体详情，也要生成时空层数据（包含用户结果切片）
      temporalLayers.value = generateTemporalLayersFromRow(row)
      console.log('使用默认数据生成的时空层:', temporalLayers.value)
      
      // 重置选中影像
      selectedImageUrl.value = ''
      selectedLayerIndex.value = 0
      currentLayerIndex.value = 0
      
      // 初始化时空立方体
      nextTick(() => {
        initTemporalCube()
      })
    }
    
  } catch (error) {
    console.error('获取立方体详情失败:', error)
    
    // 错误时也使用已加载的切片数据
    const errorCubeInfo = {
      cube_id: row.cubeId || "未知",
      grid_id: row.gridId || "未知", 
      created: new Date().toISOString(),
      updated: new Date().toISOString(),
      security_level: "公开",
      location: "默认数据中心",
      slices: cubeSlices.value || [] // 使用已加载的切片数据
    }
    Object.assign(lifecycleData, errorCubeInfo)
    
    // 确保切片数据被正确设置（直接赋值确保覆盖）
    lifecycleData.slices = [...(cubeSlices.value || [])]
    console.log('错误分支设置lifecycleData.slices:', lifecycleData.slices)
    
    // 即使出错也要生成时空层数据
    temporalLayers.value = generateTemporalLayersFromRow(row)
    console.log('错误情况下生成的时空层:', temporalLayers.value)
    
    // 重置选中影像
    selectedImageUrl.value = ''
    selectedLayerIndex.value = 0
    currentLayerIndex.value = 0
    
    // 初始化时空立方体
    nextTick(() => {
      initTemporalCube()
    })
    
    // 显示错误提示
    ElMessage.error('获取立方体详情失败，但切片数据已加载')
  }
}

// 获取所有切片的位置信息
const getAllSliceLocations = () => {
  // 写死多个数据中心位置
  return [
    '黑龙江数据中心',
    '北京数据中心', 
    '上海数据中心'
  ]
}

// 根据日期获取季度
const getSeasonFromDate = (dateString) => {
  if (!dateString) return "未知"
  
  const date = new Date(dateString)
  const month = date.getMonth() + 1 // getMonth() 返回 0-11
  
  if (month >= 1 && month <= 3) return "Q1"
  if (month >= 4 && month <= 6) return "Q2"
  if (month >= 7 && month <= 9) return "Q3"
  if (month >= 10 && month <= 12) return "Q4"
  
  return "未知"
}

// 获取立方体的所有切片
const loadCubeSlices = async (cubeId, forTaskCreation = false) => {
  const cubeIdStr = String(cubeId || '')
  
  try {
    if (forTaskCreation) {
      // 任务创建弹窗模式：使用缓存和加载状态管理
      if (cubeSlicesLoading.value[cubeIdStr]) {
        return // 已经在加载中
      }
      
      if (cubeSlicesCache.value[cubeIdStr]) {
        return cubeSlicesCache.value[cubeIdStr] // 返回缓存数据
      }
      
      // 设置加载状态
      cubeSlicesLoading.value[cubeIdStr] = true
      cubeSlicesError.value[cubeIdStr] = null
    } else {
      // 立方体详情页面模式：使用原有的加载状态
      sliceLoading.value = true
    }
    
    console.log('加载立方体切片:', cubeId, 'forTaskCreation:', forTaskCreation)
    
    const response = await getCubeSlices(cubeId)
    console.log('切片数据响应:', response)
    console.log('第一个切片的原始字段:', response?.data?.[0])
    console.log('第一个切片的所有字段名:', response?.data?.[0] ? Object.keys(response?.data?.[0]) : [])
    
    if (response && response.data) {
      if (forTaskCreation) {
        // 任务创建模式：处理数据并缓存
        const slices = response.data.map((slice, index) => ({
          ...slice, // 直接使用原始字段，不进行转换
          id: slice.slice_id || slice.id || `${cubeIdStr}_slice_${index + 1}`
        }))
        
        // 缓存数据
        cubeSlicesCache.value[cubeIdStr] = slices
        console.log('任务创建模式 - 加载的切片数量:', slices.length)
        
        // 提取筛选选项
        extractFilterOptions()
        
        return slices
      } else {
        // 立方体详情模式：使用原有逻辑
        cubeSlices.value = response.data
        console.log('立方体详情模式 - 加载的切片数量:', cubeSlices.value.length)
      }
    } else if (response && Array.isArray(response)) {
      // 如果响应直接是数组
      if (forTaskCreation) {
        const slices = response.map((slice, index) => ({
          ...slice, // 直接使用原始字段，不进行转换
          id: slice.slice_id || slice.id || `${cubeIdStr}_slice_${index + 1}`
        }))
        
        cubeSlicesCache.value[cubeIdStr] = slices
        console.log('任务创建模式 - 直接数组响应，切片数量:', slices.length)
        return slices
      } else {
        cubeSlices.value = response
        console.log('立方体详情模式 - 直接数组响应，切片数量:', cubeSlices.value.length)
      }
    } else {
      if (forTaskCreation) {
        cubeSlicesCache.value[cubeIdStr] = []
        console.warn('任务创建模式 - 未获取到切片数据')
        return []
      } else {
        cubeSlices.value = []
        console.warn('立方体详情模式 - 未获取到切片数据')
      }
    }
  } catch (error) {
    console.error('加载切片失败:', error)
    
    if (forTaskCreation) {
      // 任务创建模式：设置错误状态并使用模拟数据
      cubeSlicesError.value[cubeIdStr] = error.message || '获取切片数据失败'
      const mockSlices = generateMockSlices(cubeIdStr)
      cubeSlicesCache.value[cubeIdStr] = mockSlices
      
      // 提取筛选选项
      extractFilterOptions()
      
      return mockSlices
    } else {
      // 立方体详情模式：使用原有错误处理
      cubeSlices.value = []
      ElMessage.error('加载切片数据失败')
    }
  } finally {
    if (forTaskCreation) {
      // 任务创建模式：清除加载状态
      cubeSlicesLoading.value[cubeIdStr] = false
    } else {
      // 立方体详情模式：使用原有逻辑
      sliceLoading.value = false
    }
  }
}

// 手动测试函数 - 在控制台调用
window.testSliceDetail = () => {
  console.log('=== 手动测试切片详情API ===')
  const testSlice = {
    cubeId: 'GRID_CUBE_T0_N51E016010',
    sliceId: 1
  }
  handleSliceDetail(testSlice)
}

console.log('测试函数已添加到window对象，请在控制台输入: testSliceDetail()')

// 查看切片详情
const handleSliceDetail = async (slice) => {
  try {
    console.log('查看切片详情:', slice)
    
    // 重置标签页
    sliceDetailActiveTab.value = 'cube-slice'
    
    // 初始化详情数据结构
    sliceDetailData.value = {
      cubeSliceInfo: null,
      resultSliceInfo: []
    }
    
    console.log('=== 开始获取立方体切片信息 ===')
    // 获取立方体切片信息（来自cube_slice_info表）
    try {
      console.log('调用getCubeSliceInfo API，立方体ID:', slice.cubeId)
      const cubeSliceResponse = await getCubeSliceInfo(slice.cubeId)
      console.log('立方体切片API响应:', cubeSliceResponse)
      console.log('立方体切片API响应状态:', cubeSliceResponse?.status)
      console.log('立方体切片API响应数据:', cubeSliceResponse?.data)
      
      if (cubeSliceResponse && cubeSliceResponse.data) {
        sliceDetailData.value.cubeSliceInfo = cubeSliceResponse.data
        console.log('立方体切片信息设置成功:', cubeSliceResponse.data)
    } else {
        console.warn('立方体切片API返回数据为空')
      }
    } catch (error) {
      console.error('获取立方体切片信息失败:', error)
      console.error('立方体切片错误详情:', error.message)
    }
    
    // 获取用户结果切片信息（来自cube_result_slice_info表）
    console.log('=== 开始调试用户结果切片API ===')
    try {
      const currentUserId = getCurrentUserId()
      console.log('当前用户ID:', currentUserId)
      
      // 测试API调用（使用固定参数）
      console.log('=== 测试API调用 ===')
      console.log('测试调用getUserResultSliceInfo(1, GRID_CUBE_T0_N51E016010)...')
      try {
        const testResponse = await getUserResultSliceInfo(1, 'GRID_CUBE_T0_N51E016010')
        console.log('测试API响应:', testResponse)
        console.log('测试API响应状态:', testResponse?.status)
        console.log('测试API响应数据:', testResponse?.data)
        console.log('测试API响应数据类型:', typeof testResponse)
      } catch (testError) {
        console.error('测试API调用失败:', testError)
        console.error('测试错误详情:', testError.message)
        console.error('测试错误状态:', testError.response?.status)
        console.error('测试错误数据:', testError.response?.data)
        console.error('测试错误堆栈:', testError.stack)
      }
      
      if (currentUserId) {
        console.log('开始获取用户结果切片信息...')
        console.log('用户ID:', currentUserId)
        console.log('立方体ID:', slice.cubeId)
        
        // 同时传递用户ID和立方体ID
        console.log('准备调用API: getUserResultSliceInfo(', currentUserId, ',', slice.cubeId, ')')
        try {
          const resultSliceResponse = await getUserResultSliceInfo(currentUserId, slice.cubeId)
          console.log('用户结果切片API响应:', resultSliceResponse)
          console.log('API响应状态:', resultSliceResponse?.status)
          console.log('API响应数据:', resultSliceResponse?.data)
          console.log('API响应数据类型:', typeof resultSliceResponse)
          
          if (resultSliceResponse && resultSliceResponse.data) {
          console.log('用户结果切片数据:', resultSliceResponse.data)
          console.log('数据长度:', resultSliceResponse.data.length)
          
          // 直接使用API返回的数据，不需要再过滤
          sliceDetailData.value.resultSliceInfo = resultSliceResponse.data
          console.log('设置的用户结果切片信息:', sliceDetailData.value.resultSliceInfo)
          console.log('设置后的数据长度:', sliceDetailData.value.resultSliceInfo.length)
          
          if (resultSliceResponse.data.length === 0) {
            console.warn('该用户对该立方体没有结果切片数据')
          } else {
            console.log('成功获取到', resultSliceResponse.data.length, '条结果切片数据')
          }
          } else {
            console.warn('用户结果切片API返回数据为空')
            console.warn('resultSliceResponse:', resultSliceResponse)
          }
        } catch (apiError) {
          console.error('API调用失败:', apiError)
          console.error('API错误详情:', apiError.message)
          console.error('API错误状态:', apiError.response?.status)
          console.error('API错误数据:', apiError.response?.data)
          console.error('API错误堆栈:', apiError.stack)
        }
      } else {
        console.warn('无法获取当前用户ID，跳过用户结果切片查询')
        ElMessage.warning('无法获取用户信息，请重新登录')
      }
    } catch (error) {
      console.error('获取用户结果切片信息失败:', error)
      ElMessage.error('获取用户结果切片信息失败: ' + error.message)
    }
    console.log('=== 调试结束 ===')
    
    // 显示弹窗
    sliceDetailModalVisible.value = true
    
  } catch (error) {
    console.error('获取切片详情失败:', error)
    ElMessage.error('获取切片详情失败')
  }
}

// 获取当前用户ID
const getCurrentUserId = () => {
  console.log('开始获取当前用户ID...')
  
  // 从localStorage或用户状态中获取当前用户ID
  const userInfo = localStorage.getItem('userInfo')
  console.log('localStorage中的userInfo:', userInfo)
  
  if (userInfo) {
    try {
      const user = JSON.parse(userInfo)
      console.log('解析后的用户信息:', user)
      
      const userId = user.userId || user.id
      console.log('提取的用户ID:', userId)
      
      if (userId) {
        return userId
      } else {
        console.warn('用户信息中没有找到userId或id字段')
        return null
      }
    } catch (error) {
      console.error('解析用户信息失败:', error)
      return null
    }
  } else {
    console.warn('localStorage中没有找到userInfo')
    return null
  }
}

// 查看切片浏览图（统一使用结果切片的路径格式，前端拼接端口前缀）
const viewSliceBrowseImage = async (slice) => {
  try {
    console.log('查看切片浏览图:', slice)
    
    if (!slice.browseImagePath) {
      ElMessage.warning('该切片暂无浏览图')
      return
    }
    
    // 统一使用browseImagePath，通过resolveImageUrl拼接端口前缀
    const imageUrl = resolveImageUrl(slice.browseImagePath)
    console.log('原始路径:', slice.browseImagePath)
    console.log('转换后URL:', imageUrl)
    
    if (imageUrl) {
      // 在新窗口中打开浏览图
      window.open(imageUrl, '_blank')
    } else {
      ElMessage.warning('浏览图URL转换失败')
    }
  } catch (error) {
    console.error('获取浏览图失败:', error)
    ElMessage.error('获取浏览图失败')
  }
}

// 查看结果切片浏览图（统一路径格式，前端拼接端口前缀）
const viewResultSliceBrowseImage = async (resultSlice) => {
  try {
    console.log('查看结果切片浏览图:', resultSlice)
    
    // 兼容两种字段名：browse_image_path（后端返回）和 browseImagePath
    const browseImagePath = resultSlice.browse_image_path || resultSlice.browseImagePath
    
    if (!browseImagePath) {
      ElMessage.warning('该结果切片暂无浏览图')
      return
    }
    
    // 通过resolveImageUrl拼接端口前缀
    const imageUrl = resolveImageUrl(browseImagePath)
    console.log('原始路径:', browseImagePath)
    console.log('转换后URL:', imageUrl)
    
    if (imageUrl) {
      // 在新窗口中打开浏览图
      window.open(imageUrl, '_blank')
    } else {
      ElMessage.warning('浏览图URL转换失败')
    }
    
  } catch (error) {
    console.error('查看结果切片浏览图失败:', error)
    ElMessage.error('查看结果切片浏览图失败')
  }
}

// 根据立方体数据生成历史记录
const generateHistoryFromRow = (row) => {
  // 返回空的历史记录数组
  return []
}

// 根据立方体数据生成时空层和切片数据（包含原始切片和用户结果切片）
const generateTemporalLayersFromRow = (row) => {
  console.log('=== generateTemporalLayersFromRow 开始 ===')
  console.log('lifecycleData.slices 长度:', lifecycleData.slices?.length || 0)
  console.log('lifecycleData.slices 内容:', lifecycleData.slices)
  console.log('cubeSlices.value 长度:', cubeSlices.value?.length || 0)
  console.log('cubeSlices.value 内容:', cubeSlices.value)
  console.log('userResultSlices.value 长度:', userResultSlices.value?.length || 0)
  console.log('userResultSlices.value 内容:', userResultSlices.value)
  
  const allLayers = []
  
  // 处理原始数据切片（cube_slice_info表）
  if (lifecycleData.slices && lifecycleData.slices.length > 0) {
    console.log('处理原始数据切片:', lifecycleData.slices)
    
    const originalLayers = lifecycleData.slices.map((slice, index) => {
      console.log('处理原始切片数据:', index, slice)
      
      // 使用真实的浏览图路径（规范化为可访问URL），如果没有路径则返回空字符串
      let imageUrl = slice.browseImagePath ? resolveImageUrl(slice.browseImagePath) : ''
      
      return {
        time: slice.imagingTime ? new Date(slice.imagingTime).toLocaleDateString('zh-CN') : '未知时间',
        label: `[原始] ${slice.fileName || slice.sliceDesc || `切片${index + 1}`}`,
        image: imageUrl,
        sliceData: slice, // 保存完整的切片数据
        sliceIndex: index,
        sliceType: 'original' // 标记为原始切片
      }
    })
    
    allLayers.push(...originalLayers)
  }
  
  // 处理用户结果切片（cube_result_slice_info表）
  if (userResultSlices.value && userResultSlices.value.length > 0) {
    console.log('处理用户结果切片:', userResultSlices.value)
    
    const resultLayers = userResultSlices.value.map((slice, index) => {
      console.log('处理用户结果切片数据:', index, slice)
      console.log('  slice的所有字段:', Object.keys(slice))
      
      // 兼容两种字段名：browse_image_path（后端返回）和 browseImagePath
      const browseImagePath = slice.browse_image_path || slice.browseImagePath
      console.log('  slice.browse_image_path:', slice.browse_image_path)
      console.log('  slice.browseImagePath:', slice.browseImagePath)
      console.log('  最终使用的browseImagePath:', browseImagePath)
      
      // 使用真实的浏览图路径（规范化为可访问URL），如果没有路径则返回空字符串
      let imageUrl = ''
      if (browseImagePath) {
        imageUrl = resolveImageUrl(browseImagePath)
        console.log('  调用resolveImageUrl后的imageUrl:', imageUrl)
        if (!imageUrl || imageUrl === '') {
          console.error('❌ 结果切片图片URL为空！')
          console.error('    sliceId:', slice.resultSliceId || slice.resultSliceId)
          console.error('    browseImagePath:', browseImagePath)
          console.error('    resolveImageUrl返回:', imageUrl)
        }
      } else {
        console.warn('⚠️ 结果切片没有browseImagePath - sliceId:', slice.resultSliceId || slice.resultSliceId)
      }
      
      // 根据用户结果切片的字段映射关系构建数据
      const resultLayer = {
        time: slice.created ? new Date(slice.created).toLocaleDateString('zh-CN') : '未知时间',
        label: `[分析] ${slice.fileName || slice.resultDesc || `结果切片${index + 1}`}`,
        image: imageUrl,
        sliceData: {
          // 映射用户结果切片字段到标准格式
          sliceId: slice.resultSliceId,
          cubeId: slice.cubeId,
          quarter: slice.created ? new Date(slice.created).getFullYear() + 'q' + Math.ceil((new Date(slice.created).getMonth() + 1) / 3) : '未知',
          slicePath: slice.resultSlicePath,
          fileName: slice.fileName,
          fileFormat: slice.fileFormat,
          browseImagePath: slice.browse_image_path || slice.browseImagePath,
          browseFileName: slice.browseFileName,
          browseFormat: slice.browseFormat,
          imagingTime: slice.created, // 使用created作为成像时间
          location: slice.location,
          sliceDesc: slice.resultDesc,
          resolution: slice.resolution,
          created: slice.created,
          updated: slice.updated,
          createdBy: slice.createdBy,
          // 用户结果切片特有字段
          analysisType: slice.analysisType,
          analysisTime: slice.analysisTime,
          userId: slice.userId,
          rawSliceId: slice.rawSliceId,
          taskId: slice.taskId
        },
        sliceIndex: allLayers.length + index,
        sliceType: 'result' // 标记为用户结果切片
      }
      
      console.log('构建的用户结果切片层:', resultLayer)
      return resultLayer
    })
    
    allLayers.push(...resultLayers)
    console.log('添加用户结果切片后的总层数:', allLayers.length)
  }
  
  // 按时间排序
  allLayers.sort((a, b) => {
    const timeA = new Date(a.time)
    const timeB = new Date(b.time)
    return timeA - timeB
  })
  
  console.log('生成的时空层数据:', allLayers)
  console.log('总层数:', allLayers.length)
  
  return allLayers
}

// 下载处理
const handleDownload = (row) => {
  console.log('下载数据:', row)
  ElMessage.info(`开始下载 ${row.name} 数据`)
  // TODO: 实现下载逻辑
}

// 时序分析处理
const handleTimeSeriesAnalysis = async (row) => {
  console.log('时序分析:', row)
  
  // 设置选中的cube ID
  selectedCubeId.value = row.id
  
  // 设置默认值
  timeSeriesForm.taskName = `${row.region || '某区域'}时序分析`
  
  // 设置默认时间范围（当前日期前后一年）
  const today = new Date()
  const oneYearAgo = new Date(today.getFullYear() - 1, today.getMonth(), today.getDate())
  const oneYearLater = new Date(today.getFullYear() + 1, today.getMonth(), today.getDate())
  
  timeSeriesForm.timeStart = oneYearAgo.toISOString().split('T')[0].replace(/-/g, '/')
  timeSeriesForm.timeEnd = oneYearLater.toISOString().split('T')[0].replace(/-/g, '/')
  
  // 初始化任务配置
  initTaskForm(row)
  
  // 设置选中的立方体（单个立方体）
  selectedCubesForTask.value = [row]
  selectedSlicesForCube.value = {}
  
  // 显示弹窗
  timeSeriesModalVisible.value = true
  
  // 自动加载切片数据
  if (row.cubeId) {
    isLoadingSlices.value = true
    try {
      await loadCubeSlices(row.cubeId, true)
      // 提取筛选选项
      extractFilterOptions()
    } catch (error) {
      console.error('加载切片数据失败:', error)
      ElMessage.warning('切片数据加载失败，但可以继续创建任务')
    } finally {
      isLoadingSlices.value = false
    }
  }
}

// 从多选结果打开时序分析弹窗
const openTimeSeriesFromMultipleSelection = async () => {
  console.log('openTimeSeriesFromMultipleSelection 被调用')
  console.log('selectedResults.value:', selectedResults.value)
  
  if (!selectedResults.value || selectedResults.value.length === 0) {
    ElMessage.warning('请先在表格中选择至少一个立方体')
    return
  }
  
  // 设置默认任务名称
  const regionNames = [...new Set(selectedResults.value.map(item => item.region).filter(Boolean))]
  const regionText = regionNames.length > 0 ? regionNames.join('、') : '多区域'
  timeSeriesForm.taskName = `${regionText}时序分析`
  
  // 设置默认时间范围
  const today = new Date()
  const oneYearAgo = new Date(today.getFullYear() - 1, today.getMonth(), today.getDate())
  const oneYearLater = new Date(today.getFullYear() + 1, today.getMonth(), today.getDate())
  
  timeSeriesForm.timeStart = oneYearAgo.toISOString().split('T')[0].replace(/-/g, '/')
  timeSeriesForm.timeEnd = oneYearLater.toISOString().split('T')[0].replace(/-/g, '/')
  
  // 初始化任务配置
  initTaskForm(selectedResults.value[0])
  
  // 设置选中的立方体（多个立方体）
  selectedCubesForTask.value = [...selectedResults.value]
  selectedSlicesForCube.value = {}
  
  // 显示弹窗
  timeSeriesModalVisible.value = true
  
  // 自动加载所有勾选立方体的切片数据
  console.log('开始加载所有勾选立方体的切片数据...')
  isLoadingSlices.value = true
  
  const loadPromises = []
  for (const cube of selectedResults.value) {
    if (cube.cubeId) {
      console.log('加载立方体切片:', cube.cubeId)
      loadPromises.push(loadCubeSlices(cube.cubeId, true))
    }
  }
  
  // 等待所有切片数据加载完成
  try {
    await Promise.all(loadPromises)
    console.log('所有立方体切片数据加载完成')
    
    // 提取筛选选项
    extractFilterOptions()
  } catch (error) {
    console.error('加载切片数据时出错:', error)
    ElMessage.warning('部分立方体切片数据加载失败，但可以继续创建任务')
    
    // 即使有错误，也尝试提取筛选选项
    extractFilterOptions()
  } finally {
    isLoadingSlices.value = false
  }
  
  console.log('openTimeSeriesFromMultipleSelection 执行完成')
  console.log('timeSeriesModalVisible.value:', timeSeriesModalVisible.value)
  console.log('selectedCubesForTask.value:', selectedCubesForTask.value)
}

// 初始化任务表单
const initTaskForm = (row) => {
  // 清空之前的数据
  taskForm.selectedData = []
  taskForm.processingCenter = ''
  taskForm.autoAssigned = false
  taskForm.workflow = ''
  taskForm.workflowDescription = ''
  
  // 重置展开状态
  expandedCubes.value = {}
  cubeExpansionState.value = {}
  
  // 重置筛选状态
  sliceFilter.value = {
    dateRange: [],
    quarter: '',
    sliceType: '',
    description: ''
  }
  availableQuarters.value = []
  availableSliceTypes.value = []
  isLoadingSlices.value = false
  
  // 添加当前选中的数据
  if (row) {
    taskForm.selectedData.push({
      id: row.id,
      name: row.fileName || row.name || `数据-${row.id}`,
      source: row.region || '未知来源'
    })
    
    // 根据数据来源自动分配处理中心
    updateTaskDataListUI()
  }
}

// 自动分配处理中心
const autoAssignProcessingCenter = (row) => {
  // 定义来源到处理中心value的映射关系
  // 支持城市名称和数据中心名称两种格式
  const sourceToCenterMap = {
    // 数据中心名称格式
    '北京中心': 'beijing',
    '黑龙江中心': 'heilongjiang', 
    '上海中心': 'shanghai',
    '广东中心': 'guangdong',
    // 城市名称格式（根据实际数据）
    '北京市': 'beijing',
    '上海市': 'shanghai',
    '广州市': 'guangdong',
    '深圳市': 'guangdong',
    '杭州市': 'shanghai',
    '武汉市': 'shanghai',
    '成都市': 'shanghai',
    '西安市': 'shanghai',
    '南京市': 'shanghai',
    '青岛市': 'shanghai'
  }
  
  const autoSelectedCenter = sourceToCenterMap[row.region]
  if (autoSelectedCenter) {
    taskForm.processingCenter = autoSelectedCenter
    taskForm.autoAssigned = true
  }
}

// 更新任务数据列表UI并自动分配处理中心
const updateTaskDataListUI = () => {
  if (taskForm.selectedData.length === 0) {
    taskForm.processingCenter = ''
    taskForm.autoAssigned = false
    return
  }
  
  // 获取第一条选中数据的来源
  const firstDataItem = taskForm.selectedData[0]
  if (firstDataItem) {
    // 定义来源到处理中心value的映射关系
    // 支持城市名称和数据中心名称两种格式
    const sourceToCenterMap = {
      // 数据中心名称格式
      '北京中心': 'beijing',
      '黑龙江中心': 'heilongjiang',
      '上海中心': 'shanghai',
      '广东中心': 'guangdong',
      // 城市名称格式（根据实际数据）
      '北京市': 'beijing',
      '上海市': 'shanghai',
      '广州市': 'guangdong',
      '深圳市': 'guangdong',
      '杭州市': 'shanghai',
      '武汉市': 'shanghai',
      '成都市': 'shanghai',
      '西安市': 'shanghai',
      '南京市': 'shanghai',
      '青岛市': 'shanghai'
    }
    
    // 根据第一条数据的来源获取对应的处理中心value
    const autoSelectedCenterValue = sourceToCenterMap[firstDataItem.source]
    if (autoSelectedCenterValue) {
      taskForm.processingCenter = autoSelectedCenterValue
      taskForm.autoAssigned = true
    } else {
      // 如果来源不匹配任何预设，清空选择
      taskForm.processingCenter = ''
      taskForm.autoAssigned = false
    }
  }
}

// 从多选结果打开时序分析弹窗
const openTimeSeriesFromSelection = () => {
  if (!selectedResults.value || selectedResults.value.length === 0) {
    ElMessage.warning('请先在表格中选择至少一个立方体')
    return
  }
  // 这里先取第一个选中的作为分析对象；如需批量可扩展
  const first = selectedResults.value[0]
  handleTimeSeriesAnalysis(first)
}

// 关闭时序分析弹窗
const closeTimeSeriesModal = () => {
  timeSeriesModalVisible.value = false
  // 重置表单
  timeSeriesForm.taskName = ''
  timeSeriesForm.description = ''
  timeSeriesForm.timeStart = ''
  timeSeriesForm.timeEnd = ''
  timeSeriesForm.timeInterval = 'week'
  timeSeriesForm.analysisType = 'none'
  timeSeriesForm.interpolationMethod = 'linear'
  timeSeriesForm.outputResolution = '20m'
  selectedCubeId.value = ''
  
  // 重置任务配置
  taskForm.selectedData = []
  taskForm.processingCenter = ''
  taskForm.autoAssigned = false
  taskForm.workflow = ''
  taskForm.workflowDescription = ''
  // 重置任务类型设置
  taskForm.taskType = 'immediate'
  taskForm.isScheduled = false
  taskForm.scheduledParams = {
    executionTime: '',
    repeatType: 'once',
    repeatInterval: 1,
    endTime: '',
    timezone: 'Asia/Shanghai'
  }
  
  // 重置表单状态
  
  // 重置立方体和切片选择
  selectedCubesForTask.value = []
  selectedSlicesForCube.value = {}
  expandedCubes.value = {}
  cubeExpansionState.value = {}
  
  // 重置筛选状态
  sliceFilter.value = {
    dateRange: [],
    quarter: '',
    sliceType: '',
    description: ''
  }
  availableQuarters.value = []
  availableSliceTypes.value = []
  isLoadingSlices.value = false
}

// 立方体和切片选择相关函数
// 移除立方体
const removeCubeFromTask = (cubeId) => {
  selectedCubesForTask.value = selectedCubesForTask.value.filter(cube => cube.id !== cubeId)
  delete selectedSlicesForCube.value[cubeId]
}

// 获取立方体的切片数据（同步版本，用于模板）
const getSlicesForCubeSync = (cubeId) => {
  // 使用cubeId作为缓存键，确保每个立方体都有独立的缓存
  const cubeIdStr = String(cubeId || '')
  const slices = cubeSlicesCache.value[cubeIdStr] || []
  console.log('getSlicesForCubeSync - cubeId:', cubeId, 'slices count:', slices.length)
  if (slices.length > 0) {
    console.log('getSlicesForCubeSync - first slice:', slices[0])
  }
  return slices
}

// 获取筛选后的切片数据
const getFilteredSlicesForCube = (cubeId) => {
  const allSlices = getSlicesForCubeSync(cubeId)
  if (!hasActiveFilters.value) {
    return allSlices
  }
  
  return allSlices.filter(slice => {
    // 时间范围筛选
    if (sliceFilter.value.dateRange && sliceFilter.value.dateRange.length === 2 && slice.imagingTime) {
      const sliceDate = slice.imagingTime.toString().substring(0, 10) // YYYY-MM-DD
      const startDate = sliceFilter.value.dateRange[0]
      const endDate = sliceFilter.value.dateRange[1]
      
      if (sliceDate < startDate || sliceDate > endDate) {
        return false
      }
    }
    
    // 季度筛选
    if (sliceFilter.value.quarter && slice.quarter) {
      if (slice.quarter !== sliceFilter.value.quarter) {
        return false
      }
    }
    
    // 切片类型筛选（基于fileFormat字段）
    if (sliceFilter.value.sliceType && slice.fileFormat) {
      if (slice.fileFormat !== sliceFilter.value.sliceType) {
        return false
      }
    }
    
    // 描述信息模糊匹配
    if (sliceFilter.value.description && slice.sliceDesc) {
      const searchText = sliceFilter.value.description.toLowerCase()
      const descText = slice.sliceDesc.toLowerCase()
      if (!descText.includes(searchText)) {
        return false
      }
    }
    
    return true
  })
}

// 检查是否有活跃的筛选条件
const hasActiveFilters = computed(() => {
  return !!(sliceFilter.value.dateRange?.length === 2 || sliceFilter.value.quarter || sliceFilter.value.sliceType || sliceFilter.value.description)
})

// 筛选条件变化时的处理
const onFilterChange = () => {
  console.log('筛选条件变化:', sliceFilter.value)
  // 筛选条件变化时，可以在这里添加额外的逻辑
}

// 打印各个筛选框的列表内容
const printFilterOptions = () => {
  console.log('=== 筛选选项调试信息 ===')
  console.log('当前筛选状态:', sliceFilter.value)
  console.log('可用季度列表:', availableQuarters.value)
  console.log('可用切片类型列表:', availableSliceTypes.value)
  console.log('缓存中的切片数据:', cubeSlicesCache.value)
  
  // 统计每个立方体的切片数量
  Object.entries(cubeSlicesCache.value).forEach(([cubeId, slices]) => {
    console.log(`立方体 ${cubeId} 的切片数量:`, slices.length)
    if (slices.length > 0) {
      console.log(`立方体 ${cubeId} 的季度列表:`, [...new Set(slices.map(s => s.quarter))])
      console.log(`立方体 ${cubeId} 的类型列表:`, [...new Set(slices.map(s => s.fileFormat))])
    }
  })
  
  // 统计所有切片的季度和类型
  const allQuarters = new Set()
  const allTypes = new Set()
  const allDates = new Set()
  
  Object.values(cubeSlicesCache.value).forEach(slices => {
    slices.forEach(slice => {
      if (slice.quarter) allQuarters.add(slice.quarter)
      if (slice.fileFormat) allTypes.add(slice.fileFormat)
      if (slice.imagingTime) {
        const date = slice.imagingTime.toString().substring(0, 10)
        allDates.add(date)
      }
    })
  })
  
  console.log('所有切片的季度:', Array.from(allQuarters).sort())
  console.log('所有切片的类型:', Array.from(allTypes).sort())
  console.log('所有切片的日期:', Array.from(allDates).sort())
  console.log('========================')
  
  // 显示在页面上
  ElMessage.info(`筛选选项已打印到控制台。季度: ${availableQuarters.value.length}个, 类型: ${availableSliceTypes.value.length}个`)
}

// 重置筛选条件
const resetFilterOptions = () => {
  console.log('重置筛选条件')
  
  // 重置筛选状态
  sliceFilter.value = {
    dateRange: [],
    quarter: '',
    sliceType: '',
    description: ''
  }
  
  // 清空所有立方体的切片选择
  selectedSlicesForCube.value = {}
  
  console.log('筛选条件已重置')
  ElMessage.success('筛选条件已重置')
}

// 提取所有切片的季度和类型，用于生成筛选选项
const extractFilterOptions = () => {
  const quarters = new Set()
  const sliceTypes = new Set()
  
  console.log('开始提取筛选选项，缓存数据:', cubeSlicesCache.value)
  
  // 遍历所有立方体的切片数据
  Object.values(cubeSlicesCache.value).forEach((slices, index) => {
    console.log(`立方体 ${index} 的切片数据:`, slices)
    slices.forEach((slice, sliceIndex) => {
      console.log(`切片 ${sliceIndex}:`, slice)
      
      // 提取季度
      if (slice.quarter) {
        quarters.add(slice.quarter)
        console.log('添加季度:', slice.quarter)
      }
      
      // 提取切片类型（基于fileFormat字段）
      if (slice.fileFormat) {
        sliceTypes.add(slice.fileFormat)
        console.log('添加类型:', slice.fileFormat)
      }
    })
  })
  
  availableQuarters.value = Array.from(quarters).sort()
  availableSliceTypes.value = Array.from(sliceTypes).sort()
  
  console.log('=== 提取筛选选项完成 ===')
  console.log('提取的季度选项:', availableQuarters.value)
  console.log('提取的类型选项:', availableSliceTypes.value)
  console.log('季度数量:', availableQuarters.value.length)
  console.log('类型数量:', availableSliceTypes.value.length)
  console.log('========================')
}

// 生成模拟切片数据（作为API失败时的备选方案）
const generateMockSlices = (cubeIdStr) => {
  // 根据立方体ID生成不同的切片数据
  let gridId = cubeIdStr.replace('GRID_CUBE_', '')
  
  // 如果替换后为空或者cubeIdStr本身就不包含GRID_CUBE_前缀，则使用cubeIdStr作为gridId
  if (!gridId || gridId === cubeIdStr) {
    // 如果cubeIdStr看起来像是一个网格ID（包含T0_J50E等格式），直接使用
    if (cubeIdStr.includes('T0_J50E') || cubeIdStr.includes('_')) {
      gridId = cubeIdStr
    } else {
      // 否则使用默认的网格ID
      gridId = 'T0_J50E012016'
    }
  }
  
  // 使用立方体ID的哈希值作为种子，确保相同立方体总是返回相同的数据
  const seed = cubeIdStr.split('').reduce((acc, char) => acc + char.charCodeAt(0), 0)
  const cubeIndex = seed % 5
  
  // 预定义的固定切片数据，确保每次调用都返回相同的结果
  const fixedSlicesData = [
   
  ]
  
  const slicesConfig = fixedSlicesData[cubeIndex] || fixedSlicesData[0]
  const mockSlices = []
  
  // 根据配置生成固定的切片数据
  slicesConfig.forEach((config, index) => {
    const filename = `${gridId}_${config.imagingTime}_${config.storageTime}_${config.productType}_${config.season}${config.dataType}.tif`
    
    mockSlices.push({
      id: `${cubeIdStr}_slice_${index + 1}`,
      name: `${config.season}${config.dataType}`,
      time: `${config.imagingTime.substring(0, 4)}-${config.imagingTime.substring(4, 6)}-${config.imagingTime.substring(6, 8)}`,
      filename: filename,
      dataType: config.dataType,
      season: config.season,
      location: '黑龙江数据中心', // 可以后续扩展为不同的数据中心
      productType: config.productType,
      imagingTime: config.imagingTime,
      storageTime: config.storageTime,
      description: `${config.season}${config.dataType}数据`,
      resolution: '30m',
      size: '50MB',
      format: 'tif'
    })
  })
  
  return mockSlices
}

// 获取切片缩略图URL
const getSliceThumb = (slice) => {
  if (!slice) {
    console.warn('🖼️ getSliceThumb - slice为空')
    return ''
  }
  
  // 兼容两种字段名：browse_image_path（后端返回）和 browseImagePath
  const browseImagePath = slice.browse_image_path || slice.browseImagePath
  
  // 优先使用浏览图路径（因为这是数据库中的真实路径）
  if (browseImagePath) {
    console.log('🖼️ getSliceThumb - 使用browseImagePath:', browseImagePath)
    const url = resolveImageUrl(browseImagePath)
    console.log('🖼️ getSliceThumb - 转换后URL:', url)
    if (!url || url === '') {
      console.error('❌ getSliceThumb - resolveImageUrl返回空URL，路径:', browseImagePath)
    }
    return url
  }
  // 如果切片有image字段且不是占位图（不是data:image/svg+xml），使用image字段
  if (slice.image && !slice.image.startsWith('data:image/svg+xml')) {
    console.log('🖼️ getSliceThumb - 使用切片image字段（非占位图）:', slice.image)
    return slice.image
  }
  // 如果没有图片路径，返回空字符串（不使用占位图）
  console.warn('🖼️ getSliceThumb - 切片没有图片路径，返回空字符串')
  console.warn('  slice字段:', Object.keys(slice))
  console.warn('  slice.browse_image_path:', slice.browse_image_path)
  console.warn('  slice.browseImagePath:', slice.browseImagePath)
  return ''
}

// 预览弹窗状态
const slicePreview = reactive({ 
  visible: false, 
  src: '', 
  filename: '', 
  center: '', 
  time: '',
  dataType: '',
  season: '',
  resolution: '',
  size: '',
  format: '',
  description: '',
  productType: '',
  storageTime: ''
})

// 预览切片
const previewSlice = async (slice) => {
  try {
    console.log('预览切片:', slice)
    
    // 设置预览数据
    slicePreview.filename = slice.fileName || slice.file_name || slice.filename || slice.name || '未知文件名'
    slicePreview.center = slice.location || slice.center || slice.dataCenter || '未知位置'
    slicePreview.time = slice.imagingTime || slice.imaging_time || slice.time || '未知时间'
    slicePreview.dataType = slice.data_type || slice.dataType || '未知类型'
    slicePreview.season = slice.quarter || slice.season || '未知季节'
    slicePreview.resolution = slice.resolution || '未知'
    slicePreview.size = slice.file_size || slice.size || '未知'
    slicePreview.format = slice.fileFormat || slice.file_format || slice.format || '未知'
    slicePreview.description = slice.sliceDesc || slice.slice_desc || slice.description || '无描述'
    slicePreview.productType = slice.quarter || slice.productType || '未知'
    slicePreview.storageTime = slice.created || slice.storageTime || '未知'
    
    // 统一使用browseImagePath，通过resolveImageUrl拼接端口前缀
    if (slice.browseImagePath || slice.browse_image_path) {
      // 使用切片数据中的浏览图路径并规范化为可访问URL
      const imagePath = slice.browseImagePath || slice.browse_image_path
      console.log('🔍 previewSlice - 开始处理预览图路径:', imagePath)
      slicePreview.src = resolveImageUrl(imagePath)
      console.log('✅ previewSlice - 最终预览图URL:', slicePreview.src)
      slicePreview.visible = true
    } else {
      ElMessage.warning('该切片暂无浏览图')
    }
  } catch (error) {
    console.error('获取切片浏览图失败:', error)
    ElMessage.error('获取切片浏览图失败')
  }
}

// 切换立方体展开/收起状态 - 重构版本
const toggleCubeExpansion = async (cubeId) => {
  console.log('toggleCubeExpansion called with cubeId:', cubeId)
  console.log('current expandedCubes:', expandedCubes.value)
  console.log('selectedCubesForTask:', selectedCubesForTask.value.map(c => ({ id: c.id, cubeId: c.cubeId })))
  
  // 确保cubeId是字符串类型
  const cubeIdStr = String(cubeId)
  
  // 初始化立方体状态（如果不存在）
  if (!cubeExpansionState.value[cubeIdStr]) {
    cubeExpansionState.value[cubeIdStr] = {
      expanded: false,
      loading: false,
      error: null
    }
  }
  
  // 获取当前立方体状态
  const currentState = cubeExpansionState.value[cubeIdStr]
  
  // 如果当前立方体是展开的，则收起它
  if (currentState.expanded) {
    currentState.expanded = false
    expandedCubes.value[cubeId] = false
  } else {
    // 如果当前立方体是收起的，则先收起所有其他立方体，然后展开当前立方体
    // 确保同时只有一个立方体展开
    Object.keys(cubeExpansionState.value).forEach(key => {
      if (key !== cubeIdStr) {
        cubeExpansionState.value[key].expanded = false
        expandedCubes.value[key] = false
      }
    })
    
    // 展开当前立方体
    currentState.expanded = true
    expandedCubes.value[cubeId] = true
  }
  
  console.log('after toggle - cubeId:', cubeIdStr, 'expanded:', currentState.expanded)
  console.log('all expansion states:', cubeExpansionState.value)
  
  // 调用调试函数
  debugExpansionStates()
  
  // 如果展开，则加载切片数据
  if (currentState.expanded) {
    const cube = selectedCubesForTask.value.find(c => c.id === cubeId)
    console.log('found cube:', cube)
    if (cube && cube.cubeId) {
      const cubeIdStrForSlices = String(cube.cubeId)
      
      // 如果还没有加载过切片数据，则异步加载
      if (!cubeSlicesCache.value[cubeIdStrForSlices] && !cubeSlicesLoading.value[cubeIdStrForSlices]) {
        console.log('loading slices for:', cube.cubeId)
        currentState.loading = true
        try {
        await loadCubeSlices(cube.cubeId, true)
          currentState.error = null
        } catch (error) {
          currentState.error = error.message || '加载切片数据失败'
          console.error('加载切片数据失败:', error)
        } finally {
          currentState.loading = false
        }
      }
    }
  }
}

// 选择立方体的所有切片
const selectAllSlicesForCube = (cubeId) => {
  // 直接使用传入的cubeId（应该是cube.cubeId）
  const slices = getSlicesForCubeSync(cubeId)
  selectedSlicesForCube.value[cubeId] = slices.map(slice => slice.id)
}

// 选择立方体的筛选后切片
const selectAllFilteredSlicesForCube = (cubeId) => {
  // 直接使用传入的cubeId（应该是cube.cubeId）
  const filteredSlices = getFilteredSlicesForCube(cubeId)
  const currentSelected = selectedSlicesForCube.value[cubeId] || []
  
  // 合并当前已选中的切片和筛选后的切片
  const newSelected = [...new Set([...currentSelected, ...filteredSlices.map(slice => slice.id)])]
  selectedSlicesForCube.value[cubeId] = newSelected
}

// 全选所有立方体的筛选后切片
const selectAllFilteredSlices = () => {
  selectedCubesForTask.value.forEach(cube => {
    if (cube.cubeId) {
      selectAllFilteredSlicesForCube(cube.cubeId)
    }
  })
}

// 切换单个切片的选中状态
const toggleSliceSelection = (cubeId, sliceId, checked) => {
  if (!selectedSlicesForCube.value[cubeId]) {
    selectedSlicesForCube.value[cubeId] = []
  }
  
  if (checked) {
    // 添加到选中列表
    if (!selectedSlicesForCube.value[cubeId].includes(sliceId)) {
      selectedSlicesForCube.value[cubeId].push(sliceId)
    }
  } else {
    // 从选中列表中移除
    selectedSlicesForCube.value[cubeId] = selectedSlicesForCube.value[cubeId].filter(id => id !== sliceId)
  }
}

// 获取总选中的切片数量
const getTotalSelectedSlices = () => {
  let total = 0
  Object.values(selectedSlicesForCube.value).forEach(sliceIds => {
    total += sliceIds.length
  })
  return total
}

// 创建时序分析任务
const createTimeSeriesTask = async () => {
  // 验证必填字段
  if (!timeSeriesForm.taskName.trim()) {
    ElMessage.warning('请输入任务名称')
    return
  }
  
  if (!timeSeriesForm.timeStart || !timeSeriesForm.timeEnd) {
    ElMessage.warning('请选择时间范围')
    return
  }
  
  if (new Date(timeSeriesForm.timeStart) >= new Date(timeSeriesForm.timeEnd)) {
    ElMessage.warning('开始时间必须早于结束时间')
    return
  }
  
  if (taskForm.selectedData.length === 0) {
    ElMessage.warning('请至少选择一条数据')
    return
  }
    
  // 验证定时任务参数
  if (taskForm.isScheduled) {
    if (!taskForm.scheduledParams.executionTime) {
      ElMessage.warning('请设置执行时间')
      return
    }
    
    // 验证执行时间不能早于当前时间
    const now = new Date()
    const executionTime = new Date(taskForm.scheduledParams.executionTime)
    if (executionTime <= now) {
      ElMessage.warning('执行时间必须晚于当前时间')
      return
    }
    
    // 如果设置了结束时间，验证结束时间必须晚于执行时间
    if (taskForm.scheduledParams.endTime) {
      const endTime = new Date(taskForm.scheduledParams.endTime)
      if (endTime <= executionTime) {
        ElMessage.warning('结束时间必须晚于执行时间')
        return
      }
    }
  }
  
  // if (!taskForm.processingCenter) {
  //   ElMessage.warning('请选择处理中心')
  //   return
  // }
  
  timeSeriesLoading.value = true
  
  try {
    // 构建立方体信息（使用Map结构）
    const selectedCubes = selectedCubesForTask.value.map(cube => ({
      id: cube.id,
      cubeName: cube.cubeName || cube.name,
      cubeId: cube.cubeId,
      location: cube.location,
      region: cube.region
    }))
    
    // 构建切片信息（使用Map结构）
    const selectedSlices = []
    Object.entries(selectedSlicesForCube.value).forEach(([cubeId, sliceIds]) => {
      if (sliceIds && sliceIds.length > 0) {
        const cubeSlices = cubeSlicesCache.value[cubeId] || []
        sliceIds.forEach(sliceId => {
          const slice = cubeSlices.find(s => s.id === sliceId)
          if (slice) {
            selectedSlices.push({
              id: slice.id,
              sliceId: slice.sliceId,
              cubeId: slice.cubeId,
              fileName: slice.fileName,
              fileFormat: slice.fileFormat,
              imagingTime: slice.imagingTime,
              quarter: slice.quarter,
              sliceDesc: slice.sliceDesc,
              slicePath: slice.slicePath,
              resolution: slice.resolution,
              location: slice.location
            })
          }
        })
      }
    })
    
    // 构建任务参数
    const taskParams = {
      taskName: timeSeriesForm.taskName,
      description: timeSeriesForm.description,
      timeStart: timeSeriesForm.timeStart,
      timeEnd: timeSeriesForm.timeEnd,
      timeInterval: timeSeriesForm.timeInterval,
      analysisType: timeSeriesForm.analysisType,
      selectedData: taskForm.selectedData,
      processingCenter: taskForm.processingCenter,
      taskLevel: taskForm.taskLevel,
      workflow: taskForm.workflow,
      // 任务类型参数
      taskType: taskForm.taskType,
      isScheduled: taskForm.isScheduled,
      scheduledParams: taskForm.isScheduled ? taskForm.scheduledParams : null,
      // 立方体和切片信息
      selectedCubes: selectedCubes,
      selectedSlices: selectedSlices
    }
    
    console.log('任务创建参数:', taskParams)
    console.log('selectedSlicesForCube:', selectedSlicesForCube.value)
    console.log('cubeSlicesCache:', cubeSlicesCache.value)
    console.log('selectedCubesForTask:', selectedCubesForTask.value)
    
    // 调用后端API创建任务
    const response = await createTask(taskParams)
    console.log('任务创建响应:', response)
    
    if (response.code === 200) {
      ElMessage.success('任务创建成功！任务ID: ' + response.data.taskId)
      
      // 关闭创建弹窗
      timeSeriesModalVisible.value = false
      
      // 清空选择状态
      selectedCubesForTask.value = []
      selectedSlicesForCube.value = {}
      cubeSlicesCache.value = {}
      
      // 重置筛选状态
      sliceFilter.value = {
        dateRange: [],
        quarter: '',
        sliceType: '',
        description: ''
      }
      availableQuarters.value = []
      availableSliceTypes.value = []
    } else {
      ElMessage.error('任务创建失败：' + (response.msg || '未知错误'))
    }
    
  } catch (error) {
    console.error('任务创建失败:', error)
    ElMessage.error('任务创建失败：' + (error.message || '网络错误'))
  } finally {
    timeSeriesLoading.value = false
  }
}

// 直接创建任务（不显示进度弹窗）
const createTaskDirectly = async (taskParams) => {
  try {
    // 生成任务ID
    createdTaskId.value = 'TASK-' + new Date().getTime()
    
    // 保存任务到localStorage
    saveTaskToLocalStorage(taskParams, createdTaskId.value)
    
    // 生成产品数据集
    generateProductDataset(taskParams, createdTaskId.value)
    
    // 直接显示成功弹窗
    taskSuccessVisible.value = true
    
  } catch (error) {
    console.error('任务创建流程出错:', error)
    ElMessage.error('任务创建失败：' + (error.message || '未知错误'))
  }
}

// 任务创建流程（保留原函数，以防其他地方使用）
const simulateTaskCreationProcess = async (taskParams) => {
  const centerNames = {
    'beijing': '北京中心',
    'heilongjiang': '黑龙江中心',
    'shanghai': '上海中心',
    'guangdong': '广东中心'
  }
  
  const workflowNames = {
    'workflow_20231026_101522': '遥感数据预处理流程',
    'workflow_20231027_143045': '土地覆盖分类模型训练',
    'workflow_20241119_160000': '遥感影像变化检测分析流程',
    'workflow_20250820_110000': '目标识别与提取流程'
  }
  
  // 更新进度步骤
  const updateProgress = async (percentage, description, delay = 1500) => {
    taskProgress.percentage = percentage
    taskProgress.description = description
    taskProgress.loading = true
    await new Promise(resolve => setTimeout(resolve, delay))
  }
  
  try {
    // Step 1: 读取工作流
    await updateProgress(20, '正在读取工作流...')
    
    const workflowDisplayName = workflowNames[taskParams.workflow] || taskParams.workflow || '未指定工作流'
    
    // Step 2: 分析工作流算法位置
    await updateProgress(40, `分析工作流 "${workflowDisplayName}" 中的算法位置...`)
    
    // 算法位置检查
    let isAlgorithmLocal = true
    let algorithmSourceCenter = null
    if (taskParams.workflow === 'workflow_20250820_110000' && taskParams.processingCenter === 'shanghai') {
      isAlgorithmLocal = false
      algorithmSourceCenter = 'guangdong'
    }
    
    // Step 3: 判断是否需要部署
    if (!isAlgorithmLocal) {
      const sourceCenterName = centerNames[algorithmSourceCenter]
      const targetCenterName = centerNames[taskParams.processingCenter]
      await updateProgress(60, `检测到算法位于 ${sourceCenterName}，当前任务分配至 ${targetCenterName}，准备部署...`)
      
      // Step 4: 部署算法
      await updateProgress(80, `正在将算法从 ${sourceCenterName} 部署到 ${targetCenterName}...`, 2500)
      
      // Step 5: 部署完成，准备创建任务
      await updateProgress(90, `算法部署完成，正在 ${targetCenterName} 创建任务...`)
    } else {
      const targetCenterName = centerNames[taskParams.processingCenter]
      await updateProgress(80, `算法已在 ${targetCenterName} 就绪，正在创建任务...`)
      await updateProgress(90, `正在 ${targetCenterName} 创建任务...`)
    }
    
    // Step 6: 任务创建成功
    await updateProgress(100, '任务创建成功！')
    
    // 生成任务ID
    createdTaskId.value = 'TASK-' + new Date().getTime()
    
    // 保存任务到localStorage
    saveTaskToLocalStorage(taskParams, createdTaskId.value)
    
    // 生成产品数据集
    generateProductDataset(taskParams, createdTaskId.value)
    
    // 关闭进度弹窗，显示成功弹窗
    setTimeout(() => {
      taskProgressVisible.value = false
      taskSuccessVisible.value = true
    }, 800)
    
  } catch (error) {
    console.error('任务创建流程出错:', error)
    taskProgress.description = '创建过程中发生错误。'
    taskProgress.loading = false
    taskProgress.status = 'exception'
  }
}

// 任务管理相关方法
// 移除任务数据
const removeTaskData = (index) => {
  taskForm.selectedData.splice(index, 1)
  // 更新UI并重新分配处理中心
  updateTaskDataListUI()
}

// 处理中心变化
const onCenterChange = () => {
  taskForm.autoAssigned = false
}

// 工作流变化
const onWorkflowChange = (workflowValue) => {
  // 根据选择的工作流更新描述
  const selectedWorkflow = workflowOptions.value.find(w => w.value === workflowValue)
  taskForm.workflowDescription = selectedWorkflow?.description || workflowDescriptions[workflowValue] || ''
  console.log('选择的工作流:', workflowValue, '描述:', taskForm.workflowDescription)
}

// 任务类型变化处理
const onTaskTypeChange = (value) => {
  taskForm.isScheduled = value === 'scheduled'
  
  // 如果是定时任务，设置默认执行时间为1小时后
  if (taskForm.isScheduled && !taskForm.scheduledParams.executionTime) {
    const now = new Date()
    const oneHourLater = new Date(now.getTime() + 60 * 60 * 1000)
    taskForm.scheduledParams.executionTime = oneHourLater.toISOString().slice(0, 19).replace('T', ' ')
  }
}

// 重复类型变化处理
const onRepeatTypeChange = (value) => {
  // 重置重复间隔
  taskForm.scheduledParams.repeatInterval = 1
  
  // 如果是执行一次，清空结束时间
  if (value === 'once') {
    taskForm.scheduledParams.endTime = ''
  }
}

// 获取重复间隔单位
const getRepeatIntervalUnit = () => {
  const units = {
    'daily': '天',
    'weekly': '周',
    'monthly': '月'
  }
  return units[taskForm.scheduledParams.repeatType] || ''
}

// 根据选择的数据自动设置时间范围
const autoSetTimeRangeFromSelectedData = (selectedData) => {
  if (!selectedData || selectedData.length === 0) {
    return
  }
  
  // 从选择的数据中提取时间信息
  const dates = []
  selectedData.forEach(item => {
    // 假设数据项有createTime字段，如果没有则使用默认值
    if (item.createTime) {
      const date = new Date(item.createTime)
      if (!isNaN(date.getTime())) {
        dates.push(date)
      }
    }
  })
  
  if (dates.length > 0) {
    // 找到最早和最晚的日期
    const sortedDates = dates.sort((a, b) => a - b)
    const earliestDate = sortedDates[0]
    const latestDate = sortedDates[sortedDates.length - 1]
    
    // 设置时间范围（开始时间提前30天，结束时间延后30天）
    const startDate = new Date(earliestDate)
    startDate.setDate(startDate.getDate() - 30)
    
    const endDate = new Date(latestDate)
    endDate.setDate(endDate.getDate() + 30)
    
    // 格式化日期为 YYYY/MM/DD 格式
    timeSeriesForm.timeStart = startDate.toISOString().split('T')[0].replace(/-/g, '/')
    timeSeriesForm.timeEnd = endDate.toISOString().split('T')[0].replace(/-/g, '/')
    
    console.log('自动设置时间范围:', timeSeriesForm.timeStart, '~', timeSeriesForm.timeEnd)
  } else {
    // 如果没有找到有效日期，使用默认时间范围
    const today = new Date()
    const oneYearAgo = new Date(today.getFullYear() - 1, today.getMonth(), today.getDate())
    const oneYearLater = new Date(today.getFullYear() + 1, today.getMonth(), today.getDate())
    
    timeSeriesForm.timeStart = oneYearAgo.toISOString().split('T')[0].replace(/-/g, '/')
    timeSeriesForm.timeEnd = oneYearLater.toISOString().split('T')[0].replace(/-/g, '/')
    
    console.log('使用默认时间范围:', timeSeriesForm.timeStart, '~', timeSeriesForm.timeEnd)
  }
}

// 任务配置中的数据选择处理
const handleTaskDataSelectionChange = (selection) => {
  // 清空当前选择的数据，然后重新添加所有选择的数据
  taskForm.selectedData = []
  
  // 将选择的数据添加到任务数据列表
  selection.forEach(item => {
    taskForm.selectedData.push({
      id: item.id,
      name: item.name,
      source: item.source
    })
  })
  
  // 当用户选择数据后自动设置时间范围
  if (selection.length > 0) {
    autoSetTimeRangeFromSelectedData(selection)
  }
  
  // 更新UI
  updateTaskDataListUI()
}

// 检查任务数据是否可选择
const checkTaskDataSelectable = (row) => {
  // 所有数据都可以选择，不进行限制
  return true
}

// 全选可用数据
const selectAllAvailableData = () => {
  const table = taskDataTable.value
  if (table) {
    // 获取所有可选择的数据
    const selectableData = availableDataForSelection.value.filter(item => 
      checkTaskDataSelectable(item)
    )
    
    // 添加到任务数据列表
    selectableData.forEach(item => {
      const exists = taskForm.selectedData.some(data => data.id === item.id)
      if (!exists) {
        taskForm.selectedData.push({
          id: item.id,
          name: item.name,
          source: item.source
        })
      }
    })
    
    // 更新UI
    updateTaskDataListUI()
    ElMessage.success(`已添加 ${selectableData.length} 条数据`)
  }
}

// 清空所有任务数据
const clearAllTaskData = () => {
  taskForm.selectedData = []
  updateTaskDataListUI()
  ElMessage.success('已清空所有选择的数据')
}


// 打开工作流构建器
const openWorkflowBuilder = () => {
  ElMessage.info('工作流构建器功能开发中...')
  // TODO: 打开工作流构建器页面
}

// 关闭任务成功弹窗
const closeTaskSuccess = () => {
  taskSuccessVisible.value = false
  closeTimeSeriesModal()
}

// 清除地图上所有边界要素的函数（包括行政区边界和自定义绘制的）
const clearAllBoundariesHandler = () => {
  clearAllBoundaries(map.value, regionForm)
}

// 在地图上切换略缩图显示
const toggleThumbnailOnMap = (rowData) => {
  if (!map.value || !rowData.quickViewUri || !rowData.boundary) {
    ElMessage.warning('缺少略缩图URL或边界数据')
    return
  }
  
  const resultId = rowData.id || `${rowData.satelliteId}_${rowData.sensorId}_${rowData.acquisitionTime}`
  
  // 检查是否已经存在略缩图图层
  if (thumbnailLayers.value[resultId]) {
    // 如果存在，则移除
    removeThumbnailFromMap(resultId)
    ElMessage.success('已隐藏略缩图')
  } else {
    // 如果不存在，则添加
    addThumbnailToMap(rowData, resultId)
    ElMessage.success('已显示略缩图')
  }
}

// 在地图上添加略缩图
const addThumbnailToMap = (rowData, resultId) => {
  try {
    // 解析边界数据获取范围
    const boundaryData = processBoundaryDataHandler(rowData.boundary)
    if (!boundaryData) {
      ElMessage.error('边界数据解析失败')
      return
    }
    
    // 计算图片的显示范围
    const extent = calculateImageExtent(boundaryData)
    if (!extent) {
      ElMessage.error('无法计算图片显示范围')
      return
    }
    
    // 创建ImageStatic源
    const imageSource = new ImageStatic({
      url: rowData.quickViewUri,
      imageExtent: extent,
      projection: 'EPSG:3857'
    })
    
    // 创建ImageLayer
    const imageLayer = new ImageLayer({
      source: imageSource,
      name: `thumbnail_${resultId}`,
      opacity: 0.8,
      zIndex: 1000 // 确保略缩图在其他图层之上
    })
    
    // 添加到地图
    map.value.addLayer(imageLayer)
    
    // 存储到管理对象中
    thumbnailLayers.value[resultId] = {
      layer: imageLayer,
      data: rowData
    }
    
    // 缩放到略缩图范围
    // map.value.getView().fit(extent, {
    //   padding: [50, 50, 50, 50],
    //   duration: 1000
    // })
    
    console.log(`已添加略缩图: ${resultId}`)
    
  } catch (error) {
    console.error('添加略缩图到地图失败:', error)
    ElMessage.error('添加略缩图失败: ' + error.message)
  }
}

// 从地图移除略缩图
const removeThumbnailFromMap = (resultId) => {
  if (!map.value) return
  
  const thumbnailInfo = thumbnailLayers.value[resultId]
  if (thumbnailInfo && thumbnailInfo.layer) {
    map.value.removeLayer(thumbnailInfo.layer)
    delete thumbnailLayers.value[resultId]
    console.log(`已移除略缩图: ${resultId}`)
  }
}

// 计算图片显示范围
const calculateImageExtent = (boundaryData) => {
  try {
    let coordinates = null
    
    if (boundaryData.type === 'Polygon' && boundaryData.coordinates) {
      coordinates = boundaryData.coordinates[0] // 取外环坐标
    } else if (boundaryData.type === 'MultiPolygon' && boundaryData.coordinates) {
      coordinates = boundaryData.coordinates[0][0] // 取第一个多边形的外环坐标
    } else if (boundaryData.geom && boundaryData.geom.type === 'Polygon') {
      coordinates = boundaryData.geom.coordinates[0]
    } else if (boundaryData.geom && boundaryData.geom.type === 'MultiPolygon') {
      coordinates = boundaryData.geom.coordinates[0][0]
    }
    
    if (!coordinates || coordinates.length < 3) {
      console.error('无效的边界坐标数据')
      return null
    }
    
    // 计算边界范围
    let minLon = Infinity, maxLon = -Infinity
    let minLat = Infinity, maxLat = -Infinity
    
    coordinates.forEach(coord => {
      const [lon, lat] = coord
      minLon = Math.min(minLon, lon)
      maxLon = Math.max(maxLon, lon)
      minLat = Math.min(minLat, lat)
      maxLat = Math.max(maxLat, lat)
    })
    
    // 转换为Web墨卡托投影
    const extent = [
      fromLonLat([minLon, minLat])[0], // minX
      fromLonLat([minLon, minLat])[1], // minY
      fromLonLat([maxLon, maxLat])[0], // maxX
      fromLonLat([maxLon, maxLat])[1]  // maxY
    ]
    
    return extent
    
  } catch (error) {
    console.error('计算图片范围失败:', error)
    return null
  }
}

// 清除所有略缩图
const clearAllThumbnails = () => {
  if (!map.value) return
  
  // 清除地图上的所有略缩图图层
  const layers = map.value.getLayers()
  layers.forEach(layer => {
    if (layer && typeof layer.get === 'function') {
      const layerName = layer.get('name')
      if (layerName && layerName.startsWith('thumbnail_')) {
        map.value.removeLayer(layer)
      }
    }
  })
  
  // 清除略缩图管理对象
  thumbnailLayers.value = {}
  
  console.log('已清除所有略缩图')
}





// 直接使用后端返回的GeoJSON格式boundary字段
const processBoundaryDataHandler = (boundaryData) => {
  return processBoundaryData(boundaryData)
}

// 自动显示所有检索结果的边界
// 立方体选择回调函数
const handleCubeSelect = (resultId, cubeData) => {
  console.log('=== handleCubeSelect 被调用 ===')
  console.log('resultId:', resultId)
  console.log('cubeData:', cubeData)
  console.log('results.value:', results.value.map(r => ({ id: r.id, cubeId: r.cubeId })))
  
  if (!cubeData) {
    console.warn('handleCubeSelect: cubeData 为空')
    return
  }
  
  // 尝试从 cubeData 中获取 ID，优先使用 cubeId（因为 id 可能是 undefined）
  const actualId = resultId || cubeData.cubeId || cubeData.gridId || cubeData.id
  console.log('实际使用的ID:', actualId)
  console.log('resultId:', resultId)
  console.log('cubeData中的字段:', { id: cubeData.id, cubeId: cubeData.cubeId, gridId: cubeData.gridId })
  
  if (!actualId) {
    console.warn('handleCubeSelect: 无法确定数据ID')
    ElMessage.warning('无法识别该数据项')
    return
  }
  
  // 设置当前选中的立方体ID（使用 cubeId 或 gridId）
  selectedCubeId.value = actualId
  
  // 找到对应的数据行 - 使用 cubeId 或 gridId 匹配（因为 id 是 undefined）
  const matchId = cubeData.cubeId || cubeData.gridId || cubeData.id || actualId
  console.log('尝试匹配的ID:', matchId)
  
  // 打印所有results的ID信息，用于调试
  console.log('所有results的ID信息:')
  results.value.forEach((item, index) => {
    console.log(`  [${index}]: id=${item.id}, cubeId=${item.cubeId}, gridId=${item.gridId}`)
  })
  
  const row = results.value.find((item, index) => {
    // 使用 cubeId 或 gridId 匹配（因为 id 是 undefined）
    const matches = item.cubeId === matchId || 
           item.gridId === matchId ||
           item.cubeId === cubeData.cubeId ||
           item.gridId === cubeData.gridId ||
           item.cubeId === actualId ||
           item.gridId === actualId ||
           item.id === actualId
    
    if (matches) {
      console.log(`找到匹配项 [${index}]: cubeId=${item.cubeId}, gridId=${item.gridId}`)
    }
    
    return matches
  })
  
  console.log('找到的数据行:', row)
  console.log('数据行ID信息:', row ? { id: row.id, cubeId: row.cubeId, gridId: row.gridId } : null)
  
  if (row) {
    // 检查该行是否可选中
    if (!isRowSelectable(row, -1)) {
      ElMessage.warning('该数据项不可选中')
      highlightTableRow(actualId)
      return
    }
    
    // 判断当前行是否已选中 - 使用 cubeId 或 gridId（因为 id 是 undefined）
    const rowId = row.cubeId || row.gridId || row.id
    const isCurrentlySelected = selectedResults.value.some(item => {
      // 使用 cubeId 或 gridId 比较（因为 id 是 undefined）
      return (item.cubeId && row.cubeId && item.cubeId === row.cubeId) ||
             (item.gridId && row.gridId && item.gridId === row.gridId) ||
             (item.id && row.id && item.id === row.id)
    })
    console.log('当前是否已选中:', isCurrentlySelected, 'rowId:', rowId)
    
    // 切换勾选状态
    // 地图点击格网 → 切换列表勾选状态 → onSelectionChange 触发 → 更新地图颜色
    if (tableRef.value) {
      // 标记正在更新选择状态，防止 onSelectionChange 递归处理
      isUpdatingSelection.value = true
      
      if (isCurrentlySelected) {
        // 地图点击已勾选的格网 → 取消勾选 → 地图颜色恢复为蓝色
        console.log('地图点击已勾选的格网，取消勾选:', rowId)
        tableRef.value.toggleRowSelection(row, false)
      } else {
        // 地图点击未勾选的格网 → 勾选 → 地图颜色变为红色
        console.log('地图点击未勾选的格网，勾选:', rowId)
        
        // 先获取当前所有选中的行，确保保留之前的选择
        const currentSelected = tableRef.value.getSelectionRows() || []
        console.log('当前已选中的行数:', currentSelected.length)
        console.log('当前已选中的行:', currentSelected.map(r => ({ cubeId: r.cubeId, gridId: r.gridId })))
        
        // 检查当前行是否已经在选中列表中
        const alreadyInSelected = currentSelected.some(item => {
          const itemId = item.cubeId || item.gridId || item.id
          const rowId = row.cubeId || row.gridId || row.id
          return itemId === rowId
        })
        
        if (!alreadyInSelected) {
          // 使用 toggleRowSelection 添加新行（应该保留之前的选择）
          tableRef.value.toggleRowSelection(row, true)
          
          // 验证选择是否正确（延迟检查，因为 toggleRowSelection 是异步的）
          nextTick(() => {
            const newSelected = tableRef.value.getSelectionRows() || []
            console.log('切换后的已选中的行数:', newSelected.length)
            console.log('切换后的已选中的行:', newSelected.map(r => ({ cubeId: r.cubeId, gridId: r.gridId })))
            
            // 如果新选中行数少于预期，说明之前的选择丢失了，需要手动修复
            if (newSelected.length < currentSelected.length + 1) {
              console.warn('选择状态异常！预期:', currentSelected.length + 1, '行，实际:', newSelected.length, '行')
              console.warn('开始手动修复选择状态...')
              
              // 手动重新选择所有应该选中的行
              // 先清空选择（但不触发 onSelectionChange，因为 isUpdatingSelection = true）
              tableRef.value.clearSelection()
              
              // 重新选择之前选中的行
              currentSelected.forEach(selectedRow => {
                tableRef.value.toggleRowSelection(selectedRow, true)
              })
              
              // 选择当前行
              tableRef.value.toggleRowSelection(row, true)
              
              // 再次验证
              nextTick(() => {
                const finalSelected = tableRef.value.getSelectionRows() || []
                console.log('修复后的已选中的行数:', finalSelected.length)
                console.log('修复后的已选中的行:', finalSelected.map(r => ({ cubeId: r.cubeId, gridId: r.gridId })))
                
                // 重置标志，允许 onSelectionChange 处理
                isUpdatingSelection.value = false
                
                // 手动触发更新（因为 clearSelection 和多次 toggleRowSelection 可能不触发 onSelectionChange）
                onSelectionChange(finalSelected)
              })
              return
            }
            
            // 选择状态正常，重置标志
            isUpdatingSelection.value = false
          })
        } else {
          console.log('当前行已在选中列表中，无需操作')
          isUpdatingSelection.value = false
        }
      }
      
      // 如果是取消勾选操作，立即重置标志（因为 toggleRowSelection(false) 会立即触发 @selection-change）
      if (isCurrentlySelected) {
        // 使用 nextTick 确保 @selection-change 事件已经触发后再重置标志
        nextTick(() => {
          isUpdatingSelection.value = false
        })
      }
    }
    
    // 高亮对应的表格行
    highlightTableRow(rowId)
    
    // 注意：toggleRowSelection 会自动触发 @selection-change 事件
    // @selection-change 事件会调用 onSelectionChange，onSelectionChange 会调用 updateBoundaryColors
    // 所以不需要在这里手动调用 updateBoundaryColors
    
    // 显示操作提示
    const action = isCurrentlySelected ? '取消勾选' : '勾选'
    ElMessage.success(`${action}: ${cubeData.cubeName || cubeData.cubeId || actualId}`)
  } else {
    console.warn('handleCubeSelect: 找不到对应的数据行', { actualId, cubeData })
    console.log('尝试匹配的ID列表:', results.value.map(r => ({ id: r.id, cubeId: r.cubeId })))
    // 如果找不到对应行，只高亮
    highlightTableRow(actualId)
    ElMessage.info(`点击了立方体: ${cubeData.cubeName || cubeData.cubeId || actualId}`)
  }
  
  console.log('=== handleCubeSelect 结束 ===')
}

const displayAllResultBoundariesHandler = () => {
  displayAllResultBoundaries(map.value, results.value, resultBoundaries.value, handleCubeSelect)
}

// 地图聚焦到指定坐标点
const focusMapToCoordinate = (longitude, latitude) => {
  console.log('=== focusMapToCoordinate 开始 ===')
  console.log('目标坐标:', { longitude, latitude })
  
  if (!map.value) {
    console.warn('地图实例不存在')
    return
  }
  
  try {
    // 将经纬度坐标转换为Web Mercator投影坐标
    const coordinate = fromLonLat([longitude, latitude])
    console.log('转换后的坐标:', coordinate)
    
    // 获取地图视图
    const view = map.value.getView()
    if (view) {
      // 设置地图中心到指定坐标，并设置合适的缩放级别
      view.animate({
        center: coordinate,
        zoom: 10, // 设置缩放级别为10，可以根据需要调整
        duration: 1000 // 1秒动画
      })
      
      console.log('地图已聚焦到指定坐标点')
    }
  } catch (error) {
    console.error('聚焦到坐标点时出错:', error)
  }
  
  console.log('=== focusMapToCoordinate 结束 ===')
}

// 地图聚焦到检索结果的立方体包围框
const focusMapToCubesBounds = () => {
  console.log('=== focusMapToCubesBounds 开始 ===')
  
  if (!map.value || !results.value || results.value.length === 0) {
    console.warn('地图实例不存在或没有检索结果')
    return
  }
  
  try {
    // 计算所有检索结果的包围框
    const bounds = calculateCubesBounds(results.value)
    
    if (bounds) {
      // 获取地图视图
      const view = map.value.getView()
      if (view) {
        // 将包围框转换为地图投影坐标
        const extent = [
          fromLonLat([bounds.minLon, bounds.minLat]),
          fromLonLat([bounds.maxLon, bounds.maxLat])
        ].flat()
        
        // 使用 fit 方法让地图视图适应包围框
        view.fit(extent, {
          padding: [50, 50, 50, 50], // 添加边距
          duration: 1000, // 1秒动画
          maxZoom: 15 // 最大缩放级别
        })
        
        console.log('地图已聚焦到立方体包围框:', bounds)
      }
    } else {
      console.warn('无法计算立方体包围框')
    }
  } catch (error) {
    console.error('聚焦到立方体包围框时出错:', error)
  }
  
  console.log('=== focusMapToCubesBounds 结束 ===')
}

// 计算所有检索结果的立方体包围框
const calculateCubesBounds = (results) => {
  console.log('=== calculateCubesBounds 开始 ===')
  console.log('结果数量:', results.length)
  
  if (!results || results.length === 0) {
    return null
  }
  
  let minLon = Infinity
  let maxLon = -Infinity
  let minLat = Infinity
  let maxLat = -Infinity
  let validBoundsCount = 0
  
  results.forEach((result, index) => {
    console.log(`处理结果 ${index + 1}:`, {
      id: result.id,
      name: result.cubeName || result.fileName,
      hasBoundary: !!result.boundary
    })
    
    // 尝试从边界数据中提取坐标
    if (result.boundary) {
      try {
        let coordinates = null
        
        // 处理不同类型的边界数据
        if (typeof result.boundary === 'string') {
          // 如果是字符串，尝试解析为JSON
          const boundaryData = JSON.parse(result.boundary)
          coordinates = extractCoordinatesFromGeoJSON(boundaryData)
        } else if (typeof result.boundary === 'object') {
          // 如果是对象，直接处理
          coordinates = extractCoordinatesFromGeoJSON(result.boundary)
        }
        
        if (coordinates && coordinates.length > 0) {
          // 计算当前结果的边界
          const resultBounds = calculateBoundsFromCoordinates(coordinates)
          if (resultBounds) {
            minLon = Math.min(minLon, resultBounds.minLon)
            maxLon = Math.max(maxLon, resultBounds.maxLon)
            minLat = Math.min(minLat, resultBounds.minLat)
            maxLat = Math.max(maxLat, resultBounds.maxLat)
            validBoundsCount++
            
            console.log(`结果 ${index + 1} 边界:`, resultBounds)
          }
        }
      } catch (error) {
        console.warn(`处理结果 ${index + 1} 边界数据时出错:`, error)
      }
    }
  })
  
  if (validBoundsCount === 0) {
    console.warn('没有找到有效的边界数据')
    return null
  }
  
  const bounds = {
    minLon,
    maxLon,
    minLat,
    maxLat,
    centerLon: (minLon + maxLon) / 2,
    centerLat: (minLat + maxLat) / 2,
    width: maxLon - minLon,
    height: maxLat - minLat
  }
  
  console.log('计算得到的包围框:', bounds)
  console.log('=== calculateCubesBounds 结束 ===')
  
  return bounds
}

// 从GeoJSON数据中提取坐标
const extractCoordinatesFromGeoJSON = (geoJson) => {
  if (!geoJson) return null
  
  try {
    // 处理不同的GeoJSON结构
    if (geoJson.type === 'FeatureCollection' && geoJson.features) {
      // 处理FeatureCollection
      const coordinates = []
      geoJson.features.forEach(feature => {
        if (feature.geometry && feature.geometry.coordinates) {
          coordinates.push(...feature.geometry.coordinates)
        }
      })
      return coordinates
    } else if (geoJson.type === 'Feature' && geoJson.geometry) {
      // 处理单个Feature
      return geoJson.geometry.coordinates
    } else if (geoJson.type && geoJson.coordinates) {
      // 处理Geometry对象
      return geoJson.coordinates
    }
  } catch (error) {
    console.warn('提取GeoJSON坐标时出错:', error)
  }
  
  return null
}

// 从坐标数组计算边界
const calculateBoundsFromCoordinates = (coordinates) => {
  if (!coordinates || coordinates.length === 0) return null
  
  let minLon = Infinity
  let maxLon = -Infinity
  let minLat = Infinity
  let maxLat = -Infinity
  
  // 递归处理嵌套的坐标数组
  const processCoordinates = (coords) => {
    if (Array.isArray(coords)) {
      if (coords.length >= 2 && typeof coords[0] === 'number') {
        // 这是一个坐标点 [lon, lat]
        const [lon, lat] = coords
        minLon = Math.min(minLon, lon)
        maxLon = Math.max(maxLon, lon)
        minLat = Math.min(minLat, lat)
        maxLat = Math.max(maxLat, lat)
      } else {
        // 这是坐标数组，递归处理
        coords.forEach(processCoordinates)
      }
    }
  }
  
  processCoordinates(coordinates)
  
  if (minLon === Infinity) return null
  
  return {
    minLon,
    maxLon,
    minLat,
    maxLat
  }
}

// 添加检索结果边界到地图
const addResultBoundaryToMap = (resultId, geoJson, rowData) => {
  if (!map.value || !geoJson) return
  
  try {
    // 创建向量源，使用与行政区边界相同的坐标投影
    const vectorSource = new VectorSource({
      features: new GeoJSON().readFeatures(geoJson, {
        dataProjection: 'EPSG:4326',
        featureProjection: 'EPSG:3857'
      })
    })
    
    // 为每个feature添加数据ID，用于点击识别
    vectorSource.getFeatures().forEach(feature => {
      feature.set('resultId', resultId)
      feature.set('rowData', rowData)
    })
    
    // 创建向量图层
    const vectorLayer = new VectorLayer({
      source: vectorSource,
      name: `resultBoundary_${resultId}`,
      style: new Style({
        fill: new Fill({
          color: 'rgba(0, 0, 255, 0.2)'
        }),
        stroke: new Stroke({
          color: 'blue',
          width: 2
        })
      })
    })
    
    // 添加到地图
    map.value.addLayer(vectorLayer)
    
    // 存储到结果边界管理Map中
    resultBoundaries.value.set(resultId, {
      layer: vectorLayer,
      data: rowData,
      source: vectorSource
    })
    
    console.log(`已添加结果边界: ${resultId}`)
    
  } catch (error) {
    console.error('添加结果边界到地图失败:', error)
    throw error
  }
}

// 从地图移除检索结果边界
const removeResultBoundaryFromMap = (resultId) => {
  if (!map.value || !resultBoundaries.value) return
  
  const boundaryInfo = resultBoundaries.value.get(resultId)
  if (boundaryInfo && boundaryInfo.layer) {
    map.value.removeLayer(boundaryInfo.layer)
    resultBoundaries.value.delete(resultId)
    console.log(`已移除结果边界: ${resultId}`)
  }
}

// 清除所有检索结果的边界
const clearAllResultBoundariesHandler = () => {
  clearAllResultBoundaries(map.value, resultBoundaries.value)
}

// 边界样式配置
const BOUNDARY_STYLES = {
  selected: {
    fill: new Fill({
      color: 'rgba(255, 0, 0, 0.3)'
    }),
    stroke: new Stroke({
      color: '#ff0000',
      width: 3
    })
  },
  unselected: {
    fill: new Fill({
      color: 'rgba(0, 123, 255, 0.2)'
    }),
    stroke: new Stroke({
      color: '#007bff',
      width: 2
    })
  }
}

// 创建边界样式
const createBoundaryStyle = (isSelected) => {
  const styleConfig = isSelected ? BOUNDARY_STYLES.selected : BOUNDARY_STYLES.unselected
  return new Style(styleConfig)
}

// 更新单个边界颜色
const updateSingleBoundaryColor = (boundaryInfo, resultId, isSelected) => {
  try {
    const layer = boundaryInfo?.layer
    
    if (!layer || typeof layer.setStyle !== 'function') {
      console.warn(`Invalid layer for boundary ${resultId}`)
      return false
    }
    
    // 直接设置样式（因为每个边界都是独立的图层）
    const newStyle = createBoundaryStyle(isSelected)
    layer.setStyle(newStyle)
    
    // 同时更新图层中的所有 feature 的样式（确保一致性）
    const source = boundaryInfo?.source
    if (source) {
      source.getFeatures().forEach(feature => {
        const featureResultId = feature.get('resultId')
        if (featureResultId === resultId) {
          feature.setStyle(newStyle)
        }
      })
    }
    
    console.log(`Updated boundary ${resultId}: ${isSelected ? 'selected (red)' : 'unselected (blue)'}`)
    return true
  } catch (error) {
    console.error(`Error updating boundary style for ${resultId}:`, error)
    return false
  }
}

// 验证边界数据状态
const validateBoundaryData = () => {
  const status = {
    mapInitialized: !!map.value,
    boundariesInitialized: !!resultBoundaries.value,
    boundariesIsMap: resultBoundaries.value instanceof Map,
    boundariesCount: resultBoundaries.value?.size || 0,
    selectedCount: selectedResults.value?.length || 0
  }
  
  console.log('边界数据状态:', status)
  return status
}

// 更新边界颜色 - 根据表格选择状态
const updateBoundaryColors = () => {
  console.log('=== 更新边界颜色开始 ===')
  
  // 1. 验证边界数据状态
  const status = validateBoundaryData()
  
  // 2. 基础条件检查
  if (!status.mapInitialized) {
    console.warn('地图未初始化，跳过边界颜色更新')
    return
  }
  
  if (!status.boundariesInitialized) {
    console.warn('边界数据未初始化，跳过边界颜色更新')
    return
  }
  
  // 3. 确保resultBoundaries是Map对象
  if (!status.boundariesIsMap) {
    console.warn('resultBoundaries不是Map对象，重新初始化')
    resultBoundaries.value = new Map()
    return
  }
  
  // 4. 检查是否有边界数据
  if (status.boundariesCount === 0) {
    console.log('没有边界数据需要更新')
    return
  }
  
  // 5. 获取选中的立方体ID集合（使用 cubeId 或 gridId，因为 id 是 undefined）
  const selectedCubeIds = new Set(selectedResults.value.map(item => item.cubeId).filter(Boolean))
  const selectedGridIds = new Set(selectedResults.value.map(item => item.gridId).filter(Boolean))
  const selectedIds = new Set(selectedResults.value.map(item => item.id).filter(Boolean))
  
  // 详细日志：打印选中的行信息
  console.log('=== 选中状态详情 ===')
  console.log('选中的行数:', selectedResults.value.length)
  selectedResults.value.forEach((item, index) => {
    console.log(`  行[${index}]: id=${item.id}, cubeId=${item.cubeId}, gridId=${item.gridId}`)
  })
  console.log('选中的立方体 cubeId Set:', Array.from(selectedCubeIds))
  console.log('选中的立方体 gridId Set:', Array.from(selectedGridIds))
  console.log('选中的立方体 id Set:', Array.from(selectedIds))
  console.log('总边界数量:', status.boundariesCount)
  console.log('边界ID列表:', Array.from(resultBoundaries.value.keys()))
  console.log('==================')
  
  // 6. 更新每个边界的颜色
  let successCount = 0
  let failCount = 0
  
  resultBoundaries.value.forEach((boundaryInfo, resultId) => {
    // 检查是否选中：使用 cubeId 或 gridId 匹配（因为 id 是 undefined）
    let isSelected = false
    
    // 详细日志：打印当前边界的匹配过程
    console.log(`--- 检查边界 ${resultId} ---`)
    console.log(`  resultId = ${resultId}`)
    console.log(`  boundaryInfo.data.cubeId = ${boundaryInfo.data?.cubeId}`)
    console.log(`  boundaryInfo.data.gridId = ${boundaryInfo.data?.gridId}`)
    console.log(`  boundaryInfo.data.id = ${boundaryInfo.data?.id}`)
    
    // 方法1：直接匹配 resultId（resultId 现在是 cubeId 或 gridId）
    const directMatch = selectedCubeIds.has(resultId) || 
                        selectedGridIds.has(resultId) ||
                        selectedIds.has(resultId)
    console.log(`  直接匹配 resultId: ${directMatch}`)
    
    if (directMatch) {
      isSelected = true
    } else if (boundaryInfo.data) {
      // 方法2：通过 boundaryInfo.data 匹配
      const data = boundaryInfo.data
      
      // 匹配 data.cubeId
      const matchCubeId = selectedCubeIds.has(data.cubeId) ||
                          selectedResults.value.some(item => item.cubeId === data.cubeId)
      console.log(`  匹配 data.cubeId (${data.cubeId}): ${matchCubeId}`)
      
      // 匹配 data.gridId
      const matchGridId = selectedGridIds.has(data.gridId) ||
                          selectedResults.value.some(item => item.gridId === data.gridId)
      console.log(`  匹配 data.gridId (${data.gridId}): ${matchGridId}`)
      
      // 匹配 data.id
      const matchId = selectedIds.has(data.id) ||
                     selectedResults.value.some(item => item.id === data.id)
      console.log(`  匹配 data.id (${data.id}): ${matchId}`)
      
      // 匹配 resultId 与 selectedResults 中的任何字段
      const matchResultId = selectedResults.value.some(item => {
        return (item.cubeId && item.cubeId === resultId) ||
               (item.gridId && item.gridId === resultId) ||
               (item.id && item.id === resultId)
      })
      console.log(`  匹配 resultId 与 selectedResults: ${matchResultId}`)
      
      isSelected = matchCubeId || matchGridId || matchId || matchResultId
    }
    
    console.log(`  最终判断: isSelected=${isSelected}`)
    console.log(`--- 边界 ${resultId} 检查结束 ---`)
    
    const success = updateSingleBoundaryColor(boundaryInfo, resultId, isSelected)
    
    if (success) {
      successCount++
    } else {
      failCount++
    }
  })
  
  console.log(`边界颜色更新完成: 成功 ${successCount} 个, 失败 ${failCount} 个`)
  console.log('=== 更新边界颜色结束 ===')
}

// 手动触发边界颜色更新（用于调试和测试）
const refreshBoundaryColors = () => {
  console.log('手动刷新边界颜色')
  updateBoundaryColors()
}

// 获取边界状态信息（用于调试）
const getBoundaryStatus = () => {
  const status = validateBoundaryData()
  const boundaryIds = resultBoundaries.value instanceof Map ? 
    Array.from(resultBoundaries.value.keys()) : []
  const selectedIds = selectedResults.value.map(item => item.id)
  
  return {
    ...status,
    boundaryIds,
    selectedIds,
    unselectedIds: boundaryIds.filter(id => !selectedIds.includes(id))
  }
}

// 注意：地图边界点击事件现在由 mapUtils.js 中的 setupCubeBoundaryClickHandler 处理
// 通过 handleCubeSelect 回调函数来处理勾选逻辑，不需要这个函数了

// 高亮表格行
const highlightTableRow = (resultId) => {
  // 设置当前选中的立方体ID
  selectedCubeId.value = resultId
  
  // 滚动到对应行
  nextTick(() => {
    if (tableRef.value) {
      const rowIndex = results.value.findIndex(item => item.id === resultId)
      if (rowIndex !== -1) {
        // 滚动到对应行
        const tableBody = tableRef.value.$el.querySelector('.el-table__body-wrapper')
        if (tableBody) {
          const rowHeight = 40 // 估算行高
          const scrollTop = rowIndex * rowHeight
          tableBody.scrollTop = scrollTop
        }
      }
    }
  })
}

// 清空行政区选择的函数
const clearRegionSelection = () => {
  // 重置行政区表单
  regionForm.country = ''
  regionForm.province = ''
  regionForm.city = ''
  regionForm.district = ''
  
  // 重置当前选择信息
  regionForm.currentLevel = null
  regionForm.currentCode = null
  regionForm.currentName = null
  regionForm.currentType = null
  
  // 清空选项
  provinceOptions.value = []
  cityOptions.value = []
  districtOptions.value = []
  
  // 清除地图上的行政区图层和GeoJSON数据
  if (map.value) {
    // 清除行政区图层
    const layers = map.value.getLayers()
    layers.forEach(layer => {
      const layerName = layer.get('name')
      if (layerName && layerName.startsWith('region_')) {
        map.value.removeLayer(layer)
      }
    })
    
    // 清除administrativeLayer中的GeoJSON数据
    const administrativeLayer = map.value.getLayers().getArray().find(layer => layer.get('name') === 'administrativeLayer')
    if (administrativeLayer) {
      const source = administrativeLayer.getSource()
      source.clear()
      console.log('已清除行政区GeoJSON数据')
    }
  }
}

// 行政区选择变化处理函数
const handleRegionChange = async (level, code) => {
  console.log(`行政区选择变化: ${level} = ${code}`)
  
  // 如果选择了行政区，清除自定义绘制的边界
  if (code && Boundary.value && (Boundary.value.source === 'box_draw' || Boundary.value.source === 'polygon_draw' || Boundary.value.source === 'shp_file')) {
    console.log('检测到行政区选择，清除自定义绘制边界')
    clearCustomDrawnBoundaries()
  }
  
  const levelConfig = {
    country: {
      type: 1,
      loadData: (code) => loadProvinces(code),
      clearFields: ['province', 'city', 'district'],
      clearOptions: () => {
        provinceOptions.value = []
        cityOptions.value = []
        districtOptions.value = []
      }
    },
    province: {
      type: 2,
      loadData: (code) => loadCities(code),
      clearFields: ['city', 'district'],
      clearOptions: () => {
        cityOptions.value = []
        districtOptions.value = []
      }
    },
    city: {
      type: 3,
      loadData: (code) => loadDistricts(code),
      clearFields: ['district'],
      clearOptions: () => {
        districtOptions.value = []
      }
    },
    district: {
      type: 4,
      loadData: null,
      clearFields: [],
      clearOptions: () => {}
    }
  }

  const config = levelConfig[level]
  if (!config) return

  // 清空下级选择
  config.clearFields.forEach(field => {
    regionForm[field] = ''
  })
  config.clearOptions()

  // 加载下级数据
  if (code && config.loadData) {
    await config.loadData(code)
  }

  // 获取选中信息并请求GeoJSON
  if (code) {
    try {
      const response = await getGeometryByType({ 
        type: config.type, 
        code: code
      })
      
      if (response.data) {
        console.log('获取到行政区GeoJSON数据，添加到地图')
        addGeoJSONToMap(response.data)
        
        // 将行政区边界信息保存到Boundary变量中
        Boundary.value = {
          type: 'region_boundary',
          geometry: response.data,
          regionType: config.type,
          regionCode: code,
          source: 'region_selection'
        }
      }
    } catch (error) {
      console.error('获取行政区GeoJSON失败:', error)
    }
  } else {
    // 如果code为空，清空行政区边界
    if (Boundary.value && Boundary.value.source === 'region_selection') {
      clearBoundary()
    }
  }
}

// 清除自定义绘制的边界（保留行政区边界）
const clearCustomDrawnBoundaries = () => {
  if (map.value) {
    // 清除自定义绘制相关的图层
    const layers = map.value.getLayers()
    layers.forEach(layer => {
      const layerName = layer.get('name')
      if (layerName === 'shpBoundary' || layerName === 'drawnBoundary') {
        map.value.removeLayer(layer)
      }
    })
    
    // 如果当前边界是自定义绘制的，清除边界变量
    if (Boundary.value && (Boundary.value.source === 'box_draw' || Boundary.value.source === 'polygon_draw' || Boundary.value.source === 'shp_file')) {
      Boundary.value = null
    }
    
    console.log('已清除自定义绘制的边界')
  }
}


// 创建自定义绘制处理器
const { setSelectionModeHandler, clearSelectionHandler } = createDrawingHandlers(
  map, selectionMode, Boundary, regionForm, resultBoundaries, thumbnailLayers, results
)

// 显示上传弹窗
const showUploadDialog = () => {
  // 如果开始上传SHP文件，清除行政区选择
  if (Boundary.value && Boundary.value.source === 'region_selection') {
    console.log('检测到SHP文件上传，清除行政区选择')
    clearRegionSelection()
  }
  
  uploadDialogVisible.value = true
  uploadForm.fileList = []
}

// 重置查询条件
const resetConditions = () => {
  // 重置立方体名称
  regionForm.regionName = ''
  
  // 重置行政区选择
  regionForm.country = ''
  regionForm.province = ''
  regionForm.city = ''
  regionForm.district = ''
  regionForm.currentLevel = null
  regionForm.currentCode = null
  regionForm.currentName = null
  regionForm.currentType = null
  
  // 重置时间范围
  timeRange.dateRange = []
  timeRange.quickRange = ''


  // 重置云量
  cloudAmount.range = [2, 20]
  cloudAmount.min = '2'
  cloudAmount.max = '20'

    // 重置分页
  page.current = 1
  totalResults.value = 0

  // 重置边界
  Boundary.value = null
  
  // 清除地图上的所有边界
  clearAllBoundariesHandler()
  
  ElMessage.success('已重置所有查询条件')
}

// 处理立方体ID输入框清除
const handleCubeIdClear = () => {
  regionForm.regionName = ''
  console.log('已清除立方体ID输入')
}

const doSearch = async () => {
  
  // 验证：如果只输入了立方体ID，其他条件为空，则只按ID搜索
  if (regionForm.regionName && regionForm.regionName.trim()) {
    console.log('搜索立方体ID/格网ID:', regionForm.regionName.trim())
  }
  
  // 获取最低非空的行政区级别
  const lowestRegion = getLowestNonEmptyRegion()
  
  // 构建边界参数 - 优先使用行政区边界
  let boundaryParam = null
  if (Boundary.value) {
    if (Boundary.value.source === 'region_selection') {
      // 行政区边界优先
      boundaryParam = {
        type: 'region_boundary',
        regionType: Boundary.value.regionType,
        regionCode: Boundary.value.regionCode,
        regionName: Boundary.value.regionName,
        geometry: Boundary.value.geometry,
        source: Boundary.value.source
      }
    } else if (Boundary.value.source === 'box_draw' || Boundary.value.source === 'polygon_draw') {
      // 自定义绘制边界
      boundaryParam = {
        type: Boundary.value.type,
        geometry: Boundary.value.geometry,
        coordinates: Boundary.value.coordinates || null,
        extent: Boundary.value.extent || null,
        source: Boundary.value.source
      }
    }
  }
  
  // 构建查询参数 - 使用与后端期望的嵌套对象结构
  // 如果输入了立方体ID，优先使用立方体ID进行精确搜索
  const cubeSearchKeyword = regionForm.regionName ? regionForm.regionName.trim() : ''
  
  const params = {
    region: {
      country: regionForm.country || '100000',
      province: regionForm.province || '',
      city: regionForm.city || '',
      district: regionForm.district || ''
    },
    timeRange: { 
      dateRange: timeRange.dateRange || [],
      quickRange: timeRange.quickRange || ''
    },
    boundary: boundaryParam, // 边界信息（行政区或自定义绘制）
    cubeName: cubeSearchKeyword, // 立方体ID或格网ID（后端会同时搜索cube_id和grid_id）
    page: {
      current: page.current,
      size: page.size
    }
  }
  try {
    console.log('查询参数:', params)
    
    // 调用后端API
    const response = await queryCubeData(params)
    
    if (response && response.rows) {
      results.value = response.rows
      totalResults.value = response.total || response.rows.length
      
      // 移除总页数限制，让分页功能正常工作
      // const maxTotalResults = page.maxPages * page.size
      // if (totalResults.value > maxTotalResults) {
      //   totalResults.value = maxTotalResults
      // }
      
      activeTab.value = 'result'
      
      // 自动显示所有检索结果的边界
      console.log('=== 搜索结果边界数据检查 ===')
      console.log('搜索结果数量:', results.value.length)
      results.value.forEach((result, index) => {
        console.log(`结果 ${index + 1}:`, {
          id: result.id,
          name: result.cubeName || result.fileName,
          hasBoundary: !!result.boundary,
          boundaryType: typeof result.boundary,
          boundaryData: result.boundary
        })
      })
      console.log('========================')
      
      displayAllResultBoundariesHandler()
      
      // 地图聚焦到检索结果的立方体包围框
      focusMapToCubesBounds()
      
      ElMessage.success(`查询成功，共找到 ${totalResults.value} 条数据`)
    } else {
      results.value = []
      totalResults.value = 0
      ElMessage.warning('未找到匹配的数据')
    }
    
  } catch (error) {
    console.error('查询失败:', error)
    ElMessage.error('查询失败：' + (error.message || '网络错误'))
  }
}

// 格式化时间范围显示
const formatTimeRange = (timeRange) => {
  if (!timeRange) {
    return '-'
  }
  console.log('timeRange', timeRange)
  try {
    // PostgreSQL tstzrange 格式: [2023-01-01 00:00:00+08,2023-12-31 23:59:59+08)
    // 移除方括号和圆括号
    const cleanRange = timeRange.replace(/[\[\]()]/g, '')
    const parts = cleanRange.split(',')
    
    if (parts.length === 2) {
      const startTime = parts[0].trim()
      const endTime = parts[1].trim()
      
      // 提取日期部分（去掉时区信息）
      const startDate = startTime.split(' ')[0]
      const endDate = endTime.split(' ')[0]
      
      return `${startDate} ~ ${endDate}`
    }
    
    return timeRange
  } catch (error) {
    console.warn('时间范围格式化失败:', error)
    return timeRange || '-'
  }
}

// 判断表格行是否可以被选择（索引是奇数的不能勾选）
const isRowSelectable = (row, index) => {
  // 获取当前行在原始结果数组中的索引
  const originalIndex = pagedResults.value.findIndex(item => item.id === row.id)
  // 索引是奇数的不能勾选：索引1,3,5...不能选择，索引0,2,4...可以选择
  return originalIndex % 2 === 0
}

// 获取表格行的CSS类
const getRowClassName = ({ row }) => {
  if (selectedCubeId.value && row.id === selectedCubeId.value) {
    return 'selected-cube-row'
  }
  
  // 为不能勾选的行添加特殊样式
  const originalIndex = pagedResults.value.findIndex(item => item.id === row.id)
  if (originalIndex % 2 === 1) {
    return 'disabled-selection-row'
  }
  
  return ''
}

// 获取表格行的内联样式
const getRowStyle = ({ row }) => {
  if (selectedCubeId.value && row.id === selectedCubeId.value) {
    return {
      backgroundColor: '#e6f7ff',
      borderLeft: '4px solid #1890ff'
    }
  }
  return {}
}

// 地图初始化
const initMap = () => {
  try {
    // 天地图密钥
    const TIANDITU_KEY = 'd0410f75d9003668eb2302fda0450f6b';
    
    const center = fromLonLat([108.850275,34.002356])

    // 天地图影像底图
    map.value = new Map({
      target: 'map',
      layers: [
        // 天地图影像底图
        // new TileLayer({
        //       name: 'ardLayer01',
        //       visible: true,
        //       source: new TileWMS({
        //         url: '/geoserver/gwc/service/wms',
        //         params: {
        //           'FORMAT': 'image/png',
        //           'VERSION': '1.1.0',
        //           'tiled': true,
        //           'GRIDSET': 'ard_grid',
        //           'STYLES': '',
        //           'LAYERS': 'ard:layer01',
        //           'TRANSPARENT': 'true'
        //         },
        //         crossOrigin: 'anonymous'
        //       })
        //     }),
      
        new TileLayer({
          name: 'tiandituImageLayer',
          visible: true,
          source: new XYZ({
            url: `http://t0.tianditu.gov.cn/img_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=img&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${TIANDITU_KEY}`,
            crossOrigin: 'anonymous'
          })
        }),
        new TileLayer({
              name: 'Export_Output_4',
              visible: true,
              source: new TileWMS({
                url: '/geoserver/gwc/service/wms',
                params: {
                 'FORMAT': 'image/png',
                  'VERSION': '1.1.0',
                  'tiled': true,
                  'GRIDSET': 'ard_grid2',
                  'STYLES': '',
                  'LAYERS': 'ard:grid52',
                  'TRANSPARENT': 'true',
                  'TILED': 'true'
                },
                crossOrigin: 'anonymous'
              })
            }),
        // 天地图影像注记层
        new TileLayer({
          name: 'tiandituImageLabelLayer',
          visible: true,
          source: new XYZ({
            url: `http://t0.tianditu.gov.cn/cia_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=cia&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${TIANDITU_KEY}`,
            crossOrigin: 'anonymous'
          })
        }),
        // 行政区边界图层
        new VectorLayer({
          name: 'administrativeLayer',
          source: new VectorSource(),
          style: new Style({
            fill: new Fill({
              color: 'transparent'
            }),
            stroke: new Stroke({
              color: '#ff0000',
              width: 2
            })
          })
        })
      ],
      
      view: new View({
        projection: 'EPSG:3857',
        center: center,
        minZoom: 1,
        zoom: 4,
      }),
      controls: [] // 隐藏所有默认控件，包括缩放按钮
    })

    // 地图点击事件已由 setupCubeBoundaryClickHandler 在 displayAllResultBoundaries 中设置
    // 通过 handleCubeSelect 回调函数处理勾选逻辑，不需要额外的点击监听器
  
  } catch (error) {
    console.error('地图初始化失败:', error)
    ElMessage.error('地图初始化失败，请检查配置')
  }
}

// 添加 GeoJSON 数据到地图
const addGeoJSONToMap = (geoJSONData) => {
  console.log('addGeoJSONToMap')
  try {
    if (!map.value) {
      console.error('地图未初始化')
      return
    }

    // 获取行政区图层
    const administrativeLayer = map.value.getLayers().getArray().find(layer => layer.get('name') === 'administrativeLayer')
    
    if (!administrativeLayer) {
      console.error('未找到行政区图层')
      return
    }
      
    const source = administrativeLayer.getSource()

    // 清空之前的要素
    source.clear()
    console.log('geoJSONData', geoJSONData)
    if (geoJSONData && geoJSONData.geom) {
      // 创建 GeoJSON 格式器
      const geoJSONFormat = new GeoJSON()
      
      // 解析 GeoJSON 数据
      const features = geoJSONFormat.readFeatures(geoJSONData.geom, {
        dataProjection: 'EPSG:4326',
        featureProjection: 'EPSG:3857'
      })

      // 添加要素到图层
      source.addFeatures(features)

      // 缩放到要素范围
      if (features.length > 0) {
        const extent = source.getExtent()
        map.value.getView().fit(extent, {
          padding: [50, 50, 50, 50],
          duration: 1000
        })
      }
      
      console.log('GeoJSON 数据已添加到地图')
    } else {
      console.log('GeoJSON 数据为空或格式不正确')
    }
  } catch (error) {
    console.error('添加 GeoJSON 到地图失败:', error)
  }
}

// 生命周期钩子
onMounted(async () => {
  // 初始化侧边栏宽度
  calculateSidebarWidth()
  
  // 添加窗口大小变化监听
  window.addEventListener('resize', handleResize)
  
  // 初始化时加载中国省份数据
  await loadProvinces('100000')
  
  // 加载工作流选项
  await loadWorkflowOptions()
  
  nextTick(() => {
    initMap()
  })
})

// 生命周期弹窗相关函数
const closeLifecycleModal = () => {
  try {
    lifecycleModalVisible.value = false
    selectedImageUrl.value = ''
    selectedSliceInfo.value = null
    
    // 重置立方体状态
    currentCubeRotation.value = { x: 0, y: 0, z: 0 }
    isTileMode.value = false
    selectedLayerIndex.value = 0
    temporalLayers.value = []
  } catch (error) {
    console.warn('关闭生命周期弹窗失败:', error)
  }
}

// 初始化时空立方体
const initTemporalCube = () => {
  try {
    console.log('初始化时空立方体，temporalLayers:', temporalLayers.value)
    console.log('容器引用:', cubeContainerRef.value, cube3DRef.value)
    
    if (!cubeContainerRef.value || !cube3DRef.value) {
      console.warn('容器引用不存在')
      return
    }
    
    // 重置立方体状态
    currentCubeRotation.value = { x: 0, y: 0, z: 0 }
    isTileMode.value = false
    selectedLayerIndex.value = 0
    
    // 添加鼠标交互事件
    addCubeInteraction()
    
    // 默认选中第一层
    if (temporalLayers.value.length > 0) {
      currentLayerIndex.value = 0
      selectedImageUrl.value = temporalLayers.value[0].image
      selectedLayerIndex.value = 0
      
      // 设置选中的切片信息
      if (temporalLayers.value[0].sliceData) {
        selectedSliceInfo.value = temporalLayers.value[0].sliceData
      }
      
      console.log('默认选中第一层:', temporalLayers.value[0])
      console.log('第一层图片URL:', temporalLayers.value[0].image)
    } else {
      console.warn('没有时空层数据')
    }
  } catch (error) {
    console.warn('初始化时空立方体失败:', error)
  }
}

// 添加立方体交互事件
const addCubeInteraction = () => {
  if (!cube3DRef.value) return
  
  let isDragging = false
  let lastMouseX = 0
  let lastMouseY = 0
  
  // 鼠标按下事件
  cube3DRef.value.addEventListener('mousedown', (e) => {
    isDragging = true
    lastMouseX = e.clientX
    lastMouseY = e.clientY
  })
  
  // 鼠标移动事件
  document.addEventListener('mousemove', (e) => {
    if (!isDragging) return
    
    const deltaX = e.clientX - lastMouseX
    const deltaY = e.clientY - lastMouseY
    
    currentCubeRotation.value.y += deltaX * 0.5
    currentCubeRotation.value.x -= deltaY * 0.5
    
    updateCubeTransform()
    
    lastMouseX = e.clientX
    lastMouseY = e.clientY
  })
  
  // 鼠标释放事件
  document.addEventListener('mouseup', () => {
    isDragging = false
  })
  
  // 鼠标滚轮缩放事件
  cube3DRef.value.addEventListener('wheel', (e) => {
    e.preventDefault()
    const scale = e.deltaY > 0 ? 0.9 : 1.1
    const currentScale = parseFloat(cube3DRef.value.style.transform.match(/scale\(([^)]+)\)/) || ['scale(1)', '1'])[1]
    const newScale = Math.max(0.5, Math.min(2, currentScale * scale))
    cube3DRef.value.style.transform = cube3DRef.value.style.transform.replace(/scale\([^)]+\)/, `scale(${newScale})`)
  })
}

// 更新立方体变换
const updateCubeTransform = () => {
  if (!cube3DRef.value) return
  
  const { x, y, z } = currentCubeRotation.value
  cube3DRef.value.style.transform = `rotateX(${x}deg) rotateY(${y}deg) rotateZ(${z}deg)`
}

// 选择时空层
const selectTemporalLayer = async (index) => {
  try {
    if (index < 0 || index >= temporalLayers.value.length) return
    
    currentLayerIndex.value = index
    selectedLayerIndex.value = index
    selectedImageUrl.value = temporalLayers.value[index].image
    
    // 设置选中的切片信息
    const selectedLayer = temporalLayers.value[index]
    if (selectedLayer.sliceData) {
      // 如果有切片ID，调用API获取详细信息
      if (selectedLayer.sliceData.id) {
        try {
          const response = await getSliceDetail(selectedLayer.sliceData.id)
          if (response && response.data) {
            selectedSliceInfo.value = response.data
            console.log('获取切片详情成功:', selectedSliceInfo.value)
          } else {
            // 如果API调用失败，使用本地数据
            selectedSliceInfo.value = selectedLayer.sliceData
            console.log('使用本地切片数据:', selectedSliceInfo.value)
          }
        } catch (error) {
          console.error('获取切片详情失败:', error)
          // 错误时使用本地数据
          selectedSliceInfo.value = selectedLayer.sliceData
          ElMessage.warning('获取切片详情失败，显示基本信息')
        }
      } else {
        // 没有切片ID，直接使用本地数据
        selectedSliceInfo.value = selectedLayer.sliceData
        console.log('使用本地切片数据:', selectedSliceInfo.value)
      }
    }
    
    // 添加选中效果
    const layers = cube3DRef.value?.querySelectorAll('.temporal-layer')
    layers?.forEach((layer, i) => {
      layer.classList.toggle('selected', i === index)
      layer.classList.toggle('current', i === index)
    })
  } catch (error) {
    console.warn('选择时空层失败:', error)
  }
}

// 重置立方体视角
const resetCubeView = () => {
  try {
    if (!cube3DRef.value) return
    
    currentCubeRotation.value = { x: 0, y: 0, z: 0 }
    cube3DRef.value.style.transform = 'rotateX(0deg) rotateY(0deg) rotateZ(0deg) scale(1)'
    currentLayerIndex.value = 0
    selectedLayerIndex.value = 0
    if (temporalLayers.value.length > 0) {
      selectedImageUrl.value = temporalLayers.value[0].image
      
      // 设置选中的切片信息
      if (temporalLayers.value[0].sliceData) {
        selectedSliceInfo.value = temporalLayers.value[0].sliceData
      }
      
      // 更新立方体层的选中状态
      const layers = cube3DRef.value?.querySelectorAll('.temporal-layer')
      layers?.forEach((layer, i) => {
        layer.classList.toggle('selected', i === 0)
        layer.classList.toggle('current', i === 0)
      })
    }
  } catch (error) {
    console.warn('重置立方体视角失败:', error)
  }
}

// 切换平铺模式
const toggleTileMode = () => {
  try {
    if (!cube3DRef.value) return
    
    isTileMode.value = !isTileMode.value
    cube3DRef.value.classList.toggle('tile-mode', isTileMode.value)
    
    console.log('切换到', isTileMode.value ? '平铺模式' : '立体模式')
  } catch (error) {
    console.warn('切换平铺模式失败:', error)
  }
}

// 切换到上一层
const goToPreviousLayer = () => {
  try {
    if (temporalLayers.value.length === 0) return
    
    currentLayerIndex.value = currentLayerIndex.value > 0 
      ? currentLayerIndex.value - 1 
      : temporalLayers.value.length - 1
    
    updateCurrentLayerDisplay()
    console.log('切换到上一层:', currentLayerIndex.value)
  } catch (error) {
    console.warn('切换到上一层失败:', error)
  }
}

// 切换到下一层
const goToNextLayer = () => {
  try {
    if (temporalLayers.value.length === 0) return
    
    currentLayerIndex.value = currentLayerIndex.value < temporalLayers.value.length - 1 
      ? currentLayerIndex.value + 1 
      : 0
    
    updateCurrentLayerDisplay()
    console.log('切换到下一层:', currentLayerIndex.value)
  } catch (error) {
    console.warn('切换到下一层失败:', error)
  }
}

// 更新当前层显示
const updateCurrentLayerDisplay = () => {
  try {
    if (temporalLayers.value.length === 0) return
    
    const currentLayer = temporalLayers.value[currentLayerIndex.value]
    if (currentLayer) {
      selectedImageUrl.value = currentLayer.image
      selectedLayerIndex.value = currentLayerIndex.value
      
      // 设置选中的切片信息
      if (currentLayer.sliceData) {
        selectedSliceInfo.value = currentLayer.sliceData
        console.log('更新切片信息:', selectedSliceInfo.value)
      }
      
      // 更新立方体层的选中状态
      const layers = cube3DRef.value?.querySelectorAll('.temporal-layer')
      layers?.forEach((layer, i) => {
        layer.classList.toggle('selected', i === currentLayerIndex.value)
        layer.classList.toggle('current', i === currentLayerIndex.value)
      })
    }
  } catch (error) {
    console.warn('更新当前层显示失败:', error)
  }
}

// 组件卸载时移除监听器
onUnmounted(() => {
  try {
    // 移除窗口大小变化监听器
    window.removeEventListener('resize', handleResize)
    
    // 重置立方体状态
    currentCubeRotation.value = { x: 0, y: 0, z: 0 }
    selectedLayerIndex.value = 0
    
    // 清理立方体引用
    cubeContainerRef.value = null
    cube3DRef.value = null
    
    // 清理生命周期数据
    Object.assign(lifecycleData, {
      cube_id: '',
      grid_id: '',
      description: '',
      created: '',
      updated: '',
      imaging_time: '',
      storage_time: '',
      product_type: '',
      security_level: '',
      season: '',
      resolution: '',
      location: '',
      status: '',
      history: [],
      images: []
    })
    
    // 清理选中的影像URL
    selectedImageUrl.value = ''
    
  } catch (error) {
    console.warn('组件卸载清理失败:', error)
  }
})

// 保存任务到localStorage
const saveTaskToLocalStorage = (taskParams, taskId) => {
  try {
    // 获取现有的任务列表
    const existingTasks = JSON.parse(localStorage.getItem('cube_tasks') || '[]')
    
    // 根据分析类型生成不同的任务步骤
    const taskSteps = generateTaskStepsByAnalysisType(taskParams.analysisType)
    
    // 创建新任务对象
    const newTask = {
      id: taskId,
      name: taskParams.taskName,
      description: taskParams.description,
      processingCenter: getCenterName(taskParams.processingCenter),
      algorithm: getAlgorithmNameByAnalysisType(taskParams.analysisType),
      status: 'processing',
      level: taskParams.taskLevel,
      estimatedTime: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000).toISOString().split('T')[0], // 7天后
      totalSteps: taskSteps.length,
      currentStep: 1,
      steps: taskSteps, // 添加任务步骤
      creator: '当前用户',
      createTime: new Date().toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      }),
      initiatorCenter: '北京中心',
      dataIds: taskParams.selectedData.map(item => item.id),
      workflowId: `workflow_${taskId}`,
      resourceUsage: {
        cpu: '1.2',
        memory: '4.5',
        storage: '50.0',
        network: '2.1'
      },
      // 时序分析特有字段
      timeStart: taskParams.timeStart,
      timeEnd: taskParams.timeEnd,
      timeInterval: taskParams.timeInterval,
      analysisType: taskParams.analysisType,
      selectedDataCount: taskParams.selectedData.length,
      // 添加任务日志字段，兼容任务管理页面
      stepLogs: generateStepLogsForTask(taskParams.analysisType, new Date().toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      }))
    }
    
    // 添加到任务列表
    existingTasks.unshift(newTask) // 新任务添加到列表开头
    
    // 保存到localStorage
    localStorage.setItem('cube_tasks', JSON.stringify(existingTasks))
    
    console.log('任务已保存到localStorage:', newTask)
    ElMessage.success('任务已创建并保存')
    
  } catch (error) {
    console.error('保存任务到localStorage失败:', error)
    ElMessage.error('任务创建成功，但保存失败')
  }
}

// 获取处理中心名称
const getCenterName = (centerCode) => {
  const centerNames = {
    'beijing': '北京中心',
    'heilongjiang': '黑龙江中心',
    'xinjiang': '新疆中心',
    'hainan': '海南中心',
    'sichuan': '四川中心'
  }
  return centerNames[centerCode] || centerCode
}

// 根据分析类型生成任务日志
const generateStepLogsForTask = (analysisType, createTime) => {
  const stepLogs = []
  const baseDate = new Date(createTime)
  
  // 根据分析类型生成不同的步骤日志
  const stepTemplates = {
    '时序分析': [
      '数据准备：T0_J50E012016_20250701_20250725153045999_01_第二季度原始数据.tif',
      '任务拆分：黑龙江中心，北京中心',
      '算法初始化：时序分析任务流',
      '数据处理：数据校验',
      '结果输出：产品名称'
    ],
    '变化检测': [
      '数据准备：加载多时相遥感影像数据',
      '任务拆分：黑龙江中心',
      '算法初始化：变化检测算法',
      '数据处理：影像配准和变化检测计算',
      '结果输出：变化检测产品'
    ],
    '目标检测': [
      '数据准备：加载高分辨率遥感影像',
      '任务拆分：黑龙江中心',
      '算法初始化：目标检测算法',
      '数据处理：特征提取和目标识别',
      '结果输出：目标检测产品'
    ],
    '分类制图': [
      '数据准备：加载分类制图所需数据',
      '任务拆分：黑龙江中心',
      '算法初始化：分类制图算法',
      '数据处理：影像分类和制图',
      '结果输出：分类制图产品'
    ]
  }
  
  const steps = stepTemplates[analysisType] || stepTemplates['时序分析']
  
  steps.forEach((description, index) => {
    const stepTime = index === 0 ? createTime : new Date(baseDate.getTime() + (index * 10 * 60000)).toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    })
    
    stepLogs.push({
      step: index + 1,
      time: stepTime,
      description: description
    })
  })
  
  return stepLogs
}

// 根据分析类型生成任务步骤
const generateTaskStepsByAnalysisType = (analysisType) => {
  const stepTemplates = {
    '时序分析': [
      { step: 1, name: '数据预处理', description: '对输入数据进行格式转换和质量检查', status: 'pending' },
      { step: 2, name: '时间序列构建', description: '构建时间序列数据集', status: 'pending' },
      { step: 3, name: '时序分析计算', description: '执行时序分析算法', status: 'pending' },
      { step: 4, name: '结果生成', description: '生成分析结果和报告', status: 'pending' },
      { step: 5, name: '产品发布', description: '发布分析产品到应用产品库', status: 'pending' }
    ],
    '变化检测': [
      { step: 1, name: '数据预处理', description: '对多时相数据进行预处理', status: 'pending' },
      { step: 2, name: '影像配准', description: '多时相影像几何配准', status: 'pending' },
      { step: 3, name: '变化检测', description: '执行变化检测算法', status: 'pending' },
      { step: 4, name: '结果验证', description: '变化检测结果验证和精度评估', status: 'pending' },
      { step: 5, name: '产品发布', description: '发布变化检测产品', status: 'pending' }
    ],
    '目标检测': [
      { step: 1, name: '数据预处理', description: '影像预处理和增强', status: 'pending' },
      { step: 2, name: '特征提取', description: '提取目标特征信息', status: 'pending' },
      { step: 3, name: '目标识别', description: '执行目标检测算法', status: 'pending' },
      { step: 4, name: '结果后处理', description: '目标检测结果优化', status: 'pending' },
      { step: 5, name: '产品发布', description: '发布目标检测产品', status: 'pending' }
    ],
    '分类制图': [
      { step: 1, name: '数据预处理', description: '影像预处理和特征工程', status: 'pending' },
      { step: 2, name: '样本准备', description: '准备训练样本数据', status: 'pending' },
      { step: 3, name: '分类训练', description: '训练分类模型', status: 'pending' },
      { step: 4, name: '分类制图', description: '执行分类制图算法', status: 'pending' },
      { step: 5, name: '精度评估', description: '分类精度评估和验证', status: 'pending' },
      { step: 6, name: '产品发布', description: '发布分类制图产品', status: 'pending' }
    ]
  }
  
  return stepTemplates[analysisType] || stepTemplates['时序分析']
}

// 根据分析类型获取算法名称
const getAlgorithmNameByAnalysisType = (analysisType) => {
  const algorithmNames = {
    '时序分析': '时序分析算法',
    '变化检测': '变化检测算法',
    '目标检测': '目标检测算法',
    '分类制图': '分类制图算法'
  }
  
  return algorithmNames[analysisType] || '时序分析算法'
}

// 生成产品数据集
const generateProductDataset = (taskParams, taskId) => {
  try {
    // 获取现有的产品数据集列表
    const existingProducts = JSON.parse(localStorage.getItem('cube_products') || '[]')
    
    // 根据分析类型生成不同的产品数据集
    const productType = getProductTypeByAnalysis(taskParams.analysisType)
    const productName = taskParams.taskName // 产品名称就是任务名称
    
    // 创建产品数据集对象 - 使用真实任务参数
    const newProduct = {
      Id: `PROD_${taskId}`,
      Name: productName,
      分析类型: productType.analysisType,
      描述: taskParams.description || generateProductDescription(taskParams, productType),
      时间范围: `${taskParams.timeStart} ~ ${taskParams.timeEnd}`,
      imageurl: productType.imageUrl,
      // 产品特有字段 - 使用真实参数
      taskId: taskId,
      sourceData: taskParams.selectedData.map(item => item.id),
      processingCenter: getCenterName(taskParams.processingCenter),
      createTime: new Date().toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      }),
      status: 'pending',
      // 使用真实数据计算文件大小，而不是模拟
      fileSize: calculateRealFileSize(taskParams.selectedData),
      // 从源数据中获取真实分辨率，如果没有则为空
      resolution: getRealResolution(taskParams.selectedData) || '',
      bands: productType.bands,
      // 使用真实区域信息
      region: getRealRegionFromData(taskParams.selectedData),
      // 时序分析特有字段 - 使用真实参数
      timeInterval: taskParams.timeInterval,
      analysisType: taskParams.analysisType,
      dataCount: taskParams.selectedData.length,
      // 添加更多真实参数
      workflow: taskParams.workflow || '',
      taskLevel: taskParams.taskLevel || 'public',
      // 源数据详细信息
      sourceDataDetails: taskParams.selectedData.map(item => ({
        id: item.id,
        name: item.name,
        source: item.source,
        size: item.size,
        createTime: item.createTime
      }))
    }
    
    // 添加到产品列表
    existingProducts.unshift(newProduct) // 新产品添加到列表开头
    
    // 保存到localStorage
    localStorage.setItem('cube_products', JSON.stringify(existingProducts))
    
    console.log('产品数据集已生成并保存:', newProduct)
    ElMessage.success('产品数据集已生成，可在应用产品中查看')
    
  } catch (error) {
    console.error('生成产品数据集失败:', error)
    ElMessage.error('产品数据集生成失败')
  }
}

// 根据分析类型获取产品类型信息
const getProductTypeByAnalysis = (analysisType) => {
  const productTypes = {
    'vegetation_index': {
      name: '植被指数产品',
      analysisType: '植被指数',
      imageUrl: 'https://pic1.zhimg.com/v2-6c53ef6eebd2caf503a84503314ca784_b.jpg',
      bands: 1
    },
    'land_use': {
      name: '土地利用产品',
      analysisType: '土地利用/土地覆盖',
      imageUrl: 'https://pic1.zhimg.com/v2-6c53ef6eebd2caf503a84503314ca784_b.jpg',
      bands: 1
    },
    'water_monitoring': {
      name: '水体监测产品',
      analysisType: '水体监测',
      imageUrl: 'https://pic1.zhimg.com/v2-6c53ef6eebd2caf503a84503314ca784_b.jpg',
      bands: 1
    },
    'urban_development': {
      name: '城市发展产品',
      analysisType: '城市发展',
      imageUrl: 'https://pic1.zhimg.com/v2-6c53ef6eebd2caf503a84503314ca784_b.jpg',
      bands: 3
    },
    'agriculture': {
      name: '农业监测产品',
      analysisType: '农业监测',
      imageUrl: 'https://pic1.zhimg.com/v2-6c53ef6eebd2caf503a84503314ca784_b.jpg',
      bands: 1
    },
    'environmental': {
      name: '环境监测产品',
      analysisType: '环境监测',
      imageUrl: 'https://pic1.zhimg.com/v2-6c53ef6eebd2caf503a84503314ca784_b.jpg',
      bands: 1
    },
    'cloud_detection': {
      name: '云检测产品',
      analysisType: '云检测',
      imageUrl: 'https://pic1.zhimg.com/v2-6c53ef6eebd2caf503a84503314ca784_b.jpg',
      bands: 1
    },
    'global_land_cover': {
      name: '全球土地覆盖产品',
      analysisType: '全球土地覆盖',
      imageUrl: 'https://pic1.zhimg.com/v2-6c53ef6eebd2caf503a84503314ca784_b.jpg',
      bands: 1
    }
  }
  
  return productTypes[analysisType] || {
    name: '时序分析产品',
    analysisType: '时序分析',
    imageUrl: 'https://pic1.zhimg.com/v2-6c53ef6eebd2caf503a84503314ca784_b.jpg',
    bands: 1
  }
}

// 生成产品描述
const generateProductDescription = (taskParams, productType) => {
  const dataCount = taskParams.selectedData.length
  const timeRange = `${taskParams.timeStart} ~ ${taskParams.timeEnd}`
  const interval = taskParams.timeInterval
  const processingCenter = getCenterName(taskParams.processingCenter)
  
  // 构建基于真实参数的描述
  let description = `基于 ${dataCount} 条遥感数据生成的${productType.name}，时间范围为 ${timeRange}，时间间隔为 ${interval}。`
  
  // 添加处理中心信息
  if (processingCenter) {
    description += ` 由${processingCenter}处理生成。`
  }
  
  // 添加工作流信息
  if (taskParams.workflow) {
    description += ` 使用工作流：${taskParams.workflow}。`
  }
  
  // 添加任务级别信息
  if (taskParams.taskLevel && taskParams.taskLevel !== 'public') {
    description += ` 任务级别：${taskParams.taskLevel === 'confidential' ? '涉密' : taskParams.taskLevel}。`
  }
  
  description += ` 该产品数据集适用于${productType.analysisType}相关的研究和应用，提供高精度的时序分析结果。`
  
  return description
}

// 生成文件大小
const generateFileSize = (dataCount) => {
  const baseSize = 50 // MB
  const sizePerData = 20 // MB per data
  const totalSize = baseSize + (dataCount * sizePerData)
  
  if (totalSize < 1024) {
    return `${totalSize}MB`
  } else {
    return `${(totalSize / 1024).toFixed(1)}GB`
  }
}

// 从数据中获取区域信息
const getRegionFromData = (selectedData) => {
  if (selectedData.length === 0) return '未知区域'
  
  // 从数据中提取区域信息，这里简化处理
  const regions = selectedData.map(item => item.source || '未知区域')
  const uniqueRegions = [...new Set(regions)]
  
  if (uniqueRegions.length === 1) {
    return uniqueRegions[0]
  } else {
    return `${uniqueRegions[0]}等${uniqueRegions.length}个区域`
  }
}

// 计算真实文件大小
const calculateRealFileSize = (selectedData) => {
  if (selectedData.length === 0) return ''
  
  // 尝试从源数据中获取真实文件大小
  const sizes = selectedData.map(item => {
    if (item.size && item.size !== '未知大小') {
      return item.size
    }
    return null
  }).filter(size => size !== null)
  
  if (sizes.length > 0) {
    // 如果有真实大小信息，计算总和
    let totalMB = 0
    sizes.forEach(size => {
      if (size.includes('GB')) {
        totalMB += parseFloat(size.replace('GB', '')) * 1024
      } else if (size.includes('MB')) {
        totalMB += parseFloat(size.replace('MB', ''))
      } else if (size.includes('KB')) {
        totalMB += parseFloat(size.replace('KB', '')) / 1024
      }
    })
    
    if (totalMB > 1024) {
      return `${(totalMB / 1024).toFixed(1)}GB`
    } else {
      return `${totalMB.toFixed(0)}MB`
    }
  }
  
  // 如果没有真实大小信息，返回空字符串而不是模拟数据
  return ''
}

// 获取真实分辨率
const getRealResolution = (selectedData) => {
  if (selectedData.length === 0) return ''
  
  // 尝试从源数据中获取真实分辨率
  const resolutions = selectedData.map(item => {
    // 从数据名称或其他字段中提取分辨率信息
    if (item.name && item.name.includes('10m')) return '10m'
    if (item.name && item.name.includes('20m')) return '20m'
    if (item.name && item.name.includes('30m')) return '30m'
    if (item.name && item.name.includes('60m')) return '60m'
    if (item.resolution) return item.resolution
    return null
  }).filter(res => res !== null)
  
  if (resolutions.length > 0) {
    // 返回最常见的分辨率
    const resolutionCounts = {}
    resolutions.forEach(res => {
      resolutionCounts[res] = (resolutionCounts[res] || 0) + 1
    })
    
    const mostCommon = Object.keys(resolutionCounts).reduce((a, b) => 
      resolutionCounts[a] > resolutionCounts[b] ? a : b
    )
    return mostCommon
  }
  
  // 如果没有真实分辨率信息，返回空字符串
  return ''
}

// 获取真实区域信息
const getRealRegionFromData = (selectedData) => {
  if (selectedData.length === 0) return ''
  
  // 尝试从源数据中获取真实区域信息
  const regions = selectedData.map(item => {
    // 优先使用source字段，如果没有则尝试从name中提取
    if (item.source && item.source !== '未知来源') {
      return item.source
    }
    
    // 从数据名称中提取区域信息
    if (item.name) {
      if (item.name.includes('北京')) return '北京市'
      if (item.name.includes('上海')) return '上海市'
      if (item.name.includes('广东')) return '广东省'
      if (item.name.includes('江苏')) return '江苏省'
      if (item.name.includes('浙江')) return '浙江省'
      if (item.name.includes('山东')) return '山东省'
      if (item.name.includes('河南')) return '河南省'
      if (item.name.includes('四川')) return '四川省'
      if (item.name.includes('湖北')) return '湖北省'
      if (item.name.includes('湖南')) return '湖南省'
      if (item.name.includes('河北')) return '河北省'
      if (item.name.includes('福建')) return '福建省'
      if (item.name.includes('安徽')) return '安徽省'
      if (item.name.includes('辽宁')) return '辽宁省'
      if (item.name.includes('江西')) return '江西省'
      if (item.name.includes('黑龙江')) return '黑龙江省'
      if (item.name.includes('吉林')) return '吉林省'
      if (item.name.includes('山西')) return '山西省'
      if (item.name.includes('陕西')) return '陕西省'
      if (item.name.includes('甘肃')) return '甘肃省'
      if (item.name.includes('青海')) return '青海省'
      if (item.name.includes('新疆')) return '新疆维吾尔自治区'
      if (item.name.includes('西藏')) return '西藏自治区'
      if (item.name.includes('内蒙古')) return '内蒙古自治区'
      if (item.name.includes('广西')) return '广西壮族自治区'
      if (item.name.includes('宁夏')) return '宁夏回族自治区'
      if (item.name.includes('海南')) return '海南省'
      if (item.name.includes('台湾')) return '台湾省'
      if (item.name.includes('香港')) return '香港特别行政区'
      if (item.name.includes('澳门')) return '澳门特别行政区'
    }
    
    return null
  }).filter(region => region !== null)
  
  if (regions.length > 0) {
    const uniqueRegions = [...new Set(regions)]
    if (uniqueRegions.length === 1) {
      return uniqueRegions[0]
    } else {
      return `${uniqueRegions[0]}等${uniqueRegions.length}个区域`
    }
  }
  
  // 如果没有真实区域信息，返回空字符串
  return ''
}
</script>

<style scoped>
* {
  padding: 0;
  margin: 0;
 
}

.common-layout {
  height: 100vh;
  width: 100vw;
  margin: 0;
  padding: 0;
}

.full-container {
  height: 100%;
  width: 100%;
}

.el-header {
  padding: 0;
  background-color: #ffffff;
  border-bottom: 1px solid #e5e7eb;
}

.el-aside {
  background-color: #f5f7fa;
  border-right: 1px solid #e5e7eb;
  overflow: hidden;
}

.el-main {
  background-color: #ffffff;
  overflow: hidden;
  padding: 0;
}

.el-container {
  height: 100vh;
  overflow: hidden;
}

.el-container .el-container {
  height: 100%;
  overflow: hidden;
}

#map {
  width: 100%;
  height: 100%;
}

/* 侧边栏样式 */
.sidebar {
  height: 100%;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.sidebar::-webkit-scrollbar {
  display: none;
}

/* 上传弹窗样式 */
.el-upload__tip {
  color: #909399;
  font-size: 12px;
  margin-top: 8px;
}

.dialog-footer {
  text-align: right;
}

.el-upload__text {
  margin: 10px 0;
}

.el-upload__text em {
  color: #409eff;
  font-style: normal;
}

/* 地图工具栏样式 */
.map-toolbar {
  position: absolute;
  top: 10px;
  left: 10px;
  z-index: 1000;
  display: flex;
  align-items: center;
  gap: 10px;
}

.el-upload__tip {
  color: #909399;
  font-size: 12px;
  margin-top: 8px;
}

.dialog-footer {
  text-align: right;
}

.el-upload__text {
  margin: 10px 0;
}

.el-upload__text em {
  color: #409eff;
  font-style: normal;
}

/* 自定义范围状态样式 */
.custom-area-status {
  margin-bottom: 20px;
}

.area-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.custom-area-status .el-alert {
  margin-bottom: 10px;
}

.sidebar-tabs :deep(.el-tabs__header) {
  margin-bottom: 8px;
  display: flex;
  justify-content: center;
}

.sidebar-tabs :deep(.el-tabs__nav-wrap) {
  display: flex;
  justify-content: center;
}

.sidebar-tabs :deep(.el-tabs__nav) {
  display: flex;
  justify-content: center;
}

.condition-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.condition-card {
  margin-top: 0px;
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
}

.condition-card :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
  min-height: 0;
  padding: 12px;
  overflow: hidden;
}

.condition-card-content {
  flex: 1;
  overflow-y: auto;
  min-height: 0;
  margin-bottom: 16px;
}

.condition-card :deep(.action-row) {
  margin-top: auto;
  flex-shrink: 0;
}

.search-hint {
  margin-top: 8px;
  padding: 6px 12px;
  background-color: #f0f9ff;
  border-left: 3px solid #409eff;
  border-radius: 4px;
  font-size: 12px;
}

.search-hint .hint-text {
  color: #409eff;
  font-weight: 500;
}

.section-title {
  font-weight: 600;
  margin: 12px 0 8px;
  color: #303133;
  font-size: 14px;
}

.region-form :deep(.el-form-item__label) {
  font-weight: 500;
  font-size: 12px;
  color: #606266;
}

.region-form :deep(.el-form-item) {
  margin-bottom: 8px;
}

.region-form :deep(.el-select) {
  width: 100%;
}

/* 日期范围选择器 */
.date-range-container {
  margin-bottom: 16px;
}

.quick-buttons {
  display: flex;
  gap: 8px;
  margin-top: 8px;
  flex-wrap: wrap;
}

.quick-buttons .el-button {
  font-size: 12px;
  padding: 4px 8px;
}

.quick-buttons {
  display: flex;
  gap: 8px;
  margin-top: 8px;
  flex-wrap: wrap;
}

.quick-buttons .el-button {
  font-size: 12px;
  padding: 4px 8px;
}

/* 云量范围选择器 */
.range-selector {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
}

.range-inputs {
  display: flex;
  align-items: center;
  gap: 8px;
}

.range-separator {
  color: #606266;
  font-size: 12px;
}

/* 数据类型选择 */
.data-type-toolbar {
  display: flex;
  justify-content: flex-end;
  /* margin: 6px 0; */
  margin-top: 0px;
}

.visible-box .group {
  margin-bottom: 4px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: visible;
  display: block;
  position: relative;
}

.visible-box .group-header {
  height: 24px;
  padding: 0 10px;
  background-color: #f5f7fa;
  font-weight: 600;
  color: #303133;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  transition: background-color 0.2s;
}

.visible-box .group-header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  flex: 1;
}

.visible-box .group-header-right {
  display: flex;
  align-items: center;
}

.visible-box .group-header:hover {
  background-color: #ecf5ff;
}

.visible-box .expand-icon {
  transition: transform 0.2s;
  color: #909399;
}

.visible-box .expand-icon.expanded {
  transform: rotate(90deg);
  color: #409eff;
}

.visible-box .group-title {
  flex: 1;
}

.visible-box .group-content {
  background-color: #ffffff;
  display: block;
  position: relative;
  width: 100%;
  margin-left: 10px;
}

.visible-box .sat-info {
  min-width: 80px;
}

.visible-box .sat-label {
  font-weight: 500;
  color: #606266;
}

.visible-box .sensors {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

/* 数据标签页内容样式 */

.row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 6px 0;
  border-bottom: 1px solid #f0f0f0;
}

.row:last-child {
  border-bottom: none;
}

.sat {
  width: 70px;
  color: #606266;
  font-weight: 500;
}

.sensor-group :deep(.el-checkbox) {
  margin-right: 12px;
}

.group {
  border-top: 1px solid #f0f0f0;
  padding-top: 6px;
  margin-top: 6px;
}

.group-title {
  background: #f5f7fa;
  height: 20px;
  padding: 0 8px;
  border-radius: 4px;
  margin-bottom: 2px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
}

/* 操作按钮行 */
.action-row {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  justify-content: center;
  flex-shrink: 0;
}

.action-row .el-button {
  min-width: 80px;
}

/* 查询结果面板 */
.result-panel {
  padding: 0 8px;
  display: flex;
  flex-direction: column;
  flex: 1;
  overflow: hidden;
}

.result-toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  margin-right: 14px;
  padding: 8px 0;
  flex-wrap: wrap;
}

.result-toolbar .el-button {
  margin-left: 10px;
  width: 70px;
}

.result-summary {
  color: #606266;
  margin-left: auto;
  font-size: 12px;
  white-space: nowrap;
}

/* 表格包装器 */
.table-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  min-height: 0;
}

/* 表格容器样式 */
.table-container {
  width: 100%;
  overflow: visible;
}

/* 表格样式 */
.result-table {
  font-size: 10px;
  width: 100%;
  table-layout: fixed;
  min-width: 100%;
}

.result-table :deep(.el-table__body-wrapper) {
  overflow-x: hidden;
}

.result-table :deep(.el-table__header-wrapper) {
  overflow-x: hidden;
}

.result-table :deep(.el-table) {
  width: 100% !important;
}

.result-table :deep(.el-table__header) {
  background-color: #f5f7fa;
}

.result-table :deep(.el-table__header .cell) {
  font-weight: 600;
  color: #303133;
  font-size: 10px;
}

.result-table :deep(.el-table__row:hover) {
  background-color: #f0f9ff;
}

.result-table :deep(.el-table__cell) {
  padding: 4px 6px;
  border-bottom: 1px solid #ebeef5;
  font-size: 10px;
}

/* 操作列样式 */
.operation-column .cell {
  padding: 2px 4px;
}

.operation-buttons {
  display: flex;
  justify-content: center;
  gap: 0;
  align-items: center;
  flex-wrap: nowrap;
}

.operation-btn {
  padding: 2px;
  min-width: 20px;
  height: 20px;
  border-radius: 4px;
  transition: all 0.3s;
  flex-shrink: 0;
  margin: 0;
}

.operation-btn:hover {
  background-color: #f0f9ff;
  color: #409EFF;
}

.operation-btn .el-icon {
  font-size: 14px;
}

/* 分页器 */
.pager {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
  flex-shrink: 0;
}

.pager-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.pager-content .el-button {
  width: 32px;
  height: 28px;
  padding: 0;
}

.page-info {
  font-size: 13px;
  color: #606266;
  white-space: nowrap;
}

/* 粘性定位 */
.sticky-toolbar {
  position: relative;
  display: flex;
  z-index: 1;
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
  flex-shrink: 0;
}

.sidebar-sticky {
  position: sticky;
  top: 0;
  z-index: 2;
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
}

/* 地图容器 */
.map-container {
  width: 100%;
  height: 100%;
  margin: 0;
  padding: 0;
  background-color: #f0f0f0;
  position: relative;
}

/* 地图选择工具按钮 */
.map-toolbar {
  position: absolute; /* 相对于地图容器定位 */
  top: 10px; /* 距离地图顶部10px */
  left: 10px; /* 距离地图左侧10px */
  z-index: 2; /* 大于地图图层的z-index（通常为1），确保按钮在上方 */
  padding: 0; /* 移除默认内边距 */
  background: transparent; /* 背景完全透明 */
  border: none; /* 移除边框 */
  box-shadow: none; /* 移除阴影 */
}

.map-toolbar .el-button-group {
  display: flex;
  gap: 2px;
}

.map-toolbar .el-button-group .el-button {
  min-width: 70px;
  height: 32px;
  font-size: 12px;
}

.map-toolbar .el-button-group .el-button .el-icon {
  margin-right: 4px;
}


/* 响应式设计 */
@media (max-width: 1200px) {
  .el-aside {
    width: 40% !important;
  }

  .el-main {
    width: 60% !important;
  }
}

@media (max-width: 768px) {
  .el-aside {
    width: 100% !important;
  }

  .el-main {
    display: none;
  }

  .quick-buttons {
    justify-content: center;
  }
}

/* 时序分析弹窗样式 */
.time-series-modal :deep(.el-dialog) {
  min-height: 700px;
}

/* 任务类型设置样式 */
.task-type-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.task-type-section .el-radio {
  margin-right: 0;
}

/* 定时任务参数设置样式 */
.scheduled-params-section {
  margin-top: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e9ecef;
}

.scheduled-params-section .el-form-item {
  margin-bottom: 15px;
}

.scheduled-params-section .el-form-item:last-child {
  margin-bottom: 0;
}

.interval-unit {
  margin-left: 8px;
  color: #666;
  font-size: 14px;
}

.time-series-modal :deep(.el-dialog__body) {
  min-height: 600px;
  padding: 20px;
}

/* 任务创建容器样式 */
.task-creation-container {
  height: 100%;
}

.parameter-section {
  height: 100%;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  background-color: #fafafa;
}

.section-title {
  /* margin: 0 0 10px 0; */
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  /* border-bottom: 2px solid #409eff; */
  padding-bottom: 8px;
}

/* 数据选择区域样式 */
.data-selection-section {
  height: 100%;
  min-width: 0;
  overflow: visible;
}

.cube-selection {
  margin-bottom: 20px;
}

.cube-selection h4 {
  margin: 0 0 10px 0;
  font-size: 14px;
  font-weight: 600;
  color: #606266;
}

.selected-cubes {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.cube-tag {
  margin: 0;
}

.slice-selection {
  margin-bottom: 20px;
}

.slice-selection h4 {
  margin: 0 0 15px 0;
  font-size: 14px;
  font-weight: 600;
  color: #606266;
}

.slice-selection-container {
  max-height: 300px;
  overflow-y: auto;
  overflow-x: visible;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 10px;
  background-color: #fff;
  min-width: 0;
}

/* 立方体网格样式 */
.cube-grid-section {
  margin-bottom: 20px;
}

.cube-grid-header {
  margin-bottom: 15px;
}

.filter-panel {
  background: #f8f9fa;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 12px 16px;
}

.filter-title {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}

.filter-title .el-icon {
  margin-right: 6px;
  color: #409eff;
}

.filter-count {
  margin-left: 8px;
  font-size: 12px;
  color: #909399;
  font-weight: normal;
}

.loading-text {
  margin-left: 8px;
  font-size: 12px;
  color: #409eff;
  font-weight: normal;
}

.filter-form {
  margin: 0;
}

.filter-form .el-form-item {
  margin-bottom: 8px;
  margin-right: 16px;
}

.filter-form .el-form-item:last-child {
  margin-right: 0;
}

.filter-form .el-form-item__label {
  font-size: 12px;
  color: #606266;
  padding: 0 8px 0 0;
  font-weight: 500;
  min-width: 60px;
}

.filter-form .el-select {
  width: 100px;
}

.filter-form .el-date-editor {
  width: 240px;
}

.filter-form .el-input {
  width: 160px;
}

.filter-form .el-button {
  margin-left: 0;
  padding: 6px 12px;
  font-size: 12px;
}

.filter-form .el-button .el-icon {
  margin-right: 4px;
}

.cube-grid-container {
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 10px;
  background-color: #fafafa;
}

.cube-grid-item {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: #fff;
  overflow: hidden;
  transition: all 0.3s ease;
}

.cube-grid-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.cube-card {
  padding: 16px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.cube-card:hover {
  background-color: #f8f9fa;
}

.cube-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.cube-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.cube-name {
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}

.cube-id {
  font-size: 12px;
  color: #909399;
  font-family: monospace;
}

.cube-actions {
  display: flex;
  align-items: center;
}

.expand-icon {
  font-size: 16px;
  color: #909399;
  transition: transform 0.3s ease;
}

.expand-icon.expanded {
  transform: rotate(180deg);
}

.cube-stats {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #606266;
}

.slice-count {
  color: #409eff;
  font-weight: 500;
}

.cube-location {
  color: #909399;
}

.slice-list {
  border-top: 1px solid #f0f0f0;
  background-color: #fafafa;
}

.slice-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background-color: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
}

.slice-list-header span {
  font-size: 13px;
  font-weight: 500;
  color: #606266;
}

.slice-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.slice-items {
  padding: 8px 16px 16px;
}

.slice-item {
  margin-bottom: 8px;
}

.slice-item:last-child {
  margin-bottom: 0;
}


.slice-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  margin-left: 8px;
}

.slice-name {
  font-size: 13px;
  color: #303133;
  font-weight: 500;
}

.slice-time {
  font-size: 11px;
  color: #909399;
}

/* 切片加载状态样式 */
.slice-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  color: #409eff;
  font-size: 14px;
  gap: 8px;
}

.slice-loading .el-icon {
  font-size: 16px;
}

/* 切片错误状态样式 */
.slice-error {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  color: #F56C6C;
  font-size: 14px;
  gap: 8px;
  flex-direction: column;
}

.slice-error .el-icon {
  font-size: 16px;
}

.slice-error .el-button {
  margin-top: 8px;
}

/* 切片空数据状态样式 */
.slice-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  color: #909399;
  font-size: 14px;
  gap: 8px;
}

.slice-empty .el-icon {
  font-size: 16px;
}

/* 优化切片信息展示 */
.slice-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-left: 8px;
  flex: 1;
  min-width: 0;
}

.slice-name {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
  word-break: break-all;
  line-height: 1.4;
}

.slice-item {
  display: flex !important;
  align-items: center !important;
  justify-content: space-between !important;
  padding: 4px 8px !important;
  margin-bottom: 1px;
  background-color: #f8f9fa;
  border-radius: 4px;
  transition: background-color 0.2s ease;
  min-height: 20px !important;
}

.slice-item:hover {
  background-color: #e9ecef;
}

.slice-item:last-child {
  margin-bottom: 0;
}

.slice-checkbox {
  flex: 1 !important;
  margin-right: 8px !important;
  display: flex !important;
  align-items: center !important;
  min-height: 24px !important;
}

.slice-checkbox .el-checkbox {
  display: flex !important;
  align-items: center !important;
  width: 100% !important;
  height: 100% !important;
}

.slice-checkbox .el-checkbox__input {
  display: flex !important;
  align-items: center !important;
  height: 100% !important;
}

.slice-checkbox .el-checkbox__label {
  display: flex !important;
  align-items: center !important;
  width: 100% !important;
  margin-left: 8px !important;
  padding: 0 !important;
  height: 100% !important;
}

.slice-info {
  display: flex !important;
  align-items: center !important;
  justify-content: flex-start !important;
  flex: 1 !important;
  min-height: 24px !important;
  height: 100% !important;
  padding: 0 !important;
  margin: 0 !important;
}

.slice-name {
  font-size: 12px;
  color: #303133;
  word-break: break-all;
  line-height: 1.2;
  display: flex !important;
  align-items: center !important;
}

.slice-time {
  font-size: 12px;
  color: #606266;
  display: flex !important;
  align-items: center !important;
  justify-content: flex-start !important;
  line-height: 1 !important;
  height: 100% !important;
  min-height: 24px !important;
  padding: 0 !important;
  margin: 0 !important;
}

.preview-btn {
  flex-shrink: 0 !important;
  font-size: 12px;
  display: flex !important;
  align-items: center !important;
  height: 24px !important;
}


.filename-text {
  font-size: 12px;
  color: #303133;
  font-family: 'Courier New', monospace;
  word-break: break-all;
  line-height: 1.4;
  margin-left: 8px;
  flex: 1;
  white-space: normal;
  overflow: visible;
  text-overflow: unset;
  max-width: none;
  width: auto;
  min-width: 0;
  display: block;
}

.slice-thumb {
  width: 80px;
  height: 60px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
}

.thumb-fallback {
  width: 80px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #909399;
  background: #f5f7fa;
  border: 1px dashed #e4e7ed;
  border-radius: 4px;
}

/* 切片预览弹窗样式 */
.slice-preview-body {
  display: flex;
  gap: 20px;
  max-height: 70vh;
}

.slice-preview-img-wrapper {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 8px;
  overflow: hidden;
}

.slice-preview-img-wrapper img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.slice-preview-meta {
  flex: 1;
  min-width: 300px;
  max-height: 70vh;
  overflow-y: auto;
  padding: 16px;
  background-color: #fafafa;
  border-radius: 8px;
}

.meta-section {
  margin-bottom: 20px;
}

.meta-section:last-child {
  margin-bottom: 0;
}

.meta-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid #e4e7ed;
}

.meta-item {
  margin-bottom: 8px;
  font-size: 13px;
  line-height: 1.5;
}

.meta-item:last-child {
  margin-bottom: 0;
}

.meta-item strong {
  color: #606266;
  margin-right: 8px;
}

.description-text {
  background-color: #fff;
  padding: 12px;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
  word-break: break-word;
  line-height: 1.6;
}


.selection-summary {
  background-color: #f5f7fa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 12px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
  font-size: 13px;
}

.summary-item:last-child {
  margin-bottom: 0;
}

.summary-item .count {
  font-weight: 600;
  color: #409eff;
}

.time-series-form {
  padding: 0 10px;
}

.time-series-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.time-series-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
}

.time-series-form :deep(.el-input__wrapper) {
  border-radius: 6px;
}

.time-series-form :deep(.el-select .el-input__wrapper) {
  border-radius: 6px;
}

.time-series-form :deep(.el-date-editor) {
  border-radius: 6px;
}

.time-series-form :deep(.el-date-editor .el-input__wrapper) {
  border-radius: 6px;
}

/* 任务标签页样式 */
.task-tabs :deep(.el-tabs__header) {
  margin-bottom: 20px;
}

.task-tabs :deep(.el-tabs__content) {
  padding: 0 10px;
}

/* 任务表单样式 */
.task-form {
  padding: 0 10px;
}

.task-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.task-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
}

/* 任务数据列表样式 */
.task-data-list {
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 12px;
  background-color: #fafafa;
  min-height: 100px;
}

.no-data {
  text-align: center;
  color: #909399;
  padding: 20px 0;
}

.data-items {
  margin-bottom: 12px;
}

.data-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background-color: white;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 8px;
}

.data-item:last-child {
  margin-bottom: 0;
}

.data-name {
  font-size: 14px;
  color: #303133;
  flex: 1;
}

.add-data-btn {
  width: 100%;
  margin-top: 8px;
}

/* 处理中心选择样式 */
.center-selection {
  position: relative;
}

.auto-assign-indicator {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  z-index: 10;
}

/* 工作流选择样式 */
.workflow-selection {
  display: flex;
  gap: 8px;
  align-items: flex-start;
}

.workflow-selection .el-select {
  flex: 1;
}

.workflow-select {
  width: 100% !important;
  min-width: 400px;
}

.workflow-select :deep(.el-input__wrapper) {
  min-width: 400px;
}

.new-workflow-btn {
  flex-shrink: 0;
  height: 32px;
}

/* 宽选择框样式 */
.wide-select {
  width: 100% !important;
  min-width: 300px;
}

.wide-select :deep(.el-input__wrapper) {
  min-width: 300px;
}

.workflow-description {
  margin-top: 8px;
  padding: 8px 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  border-left: 3px solid #409eff;
}

/* 任务数据选择区域样式 */
.task-data-section {
  width: 100%;
}

.data-selection-tip {
  margin-bottom: 16px;
  padding: 12px 16px;
  background-color: #f8f9fa;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
}

.data-selection-tip p {
  margin: 0 0 12px 0;
  color: #606266;
  font-size: 14px;
}

.selection-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.selection-count {
  color: #409eff;
  font-weight: 600;
  font-size: 14px;
}

/* 任务数据表格容器 */
.task-data-table-container {
  margin-bottom: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  overflow: hidden;
}

.task-data-table {
  width: 100%;
}

/* 任务配置标签页样式 */
.task-tabs {
  height: 100%;
}

.task-tabs :deep(.el-tabs__content) {
  height: calc(100% - 40px);
  overflow-y: auto;
}

.task-form {
  padding: 0 10px;
}

.task-data-table .el-table__header {
  background-color: #f8f9fa;
}

.task-data-table .el-table__row:hover {
  background-color: #f5f7fa;
}

/* 已选择数据列表 */
.selected-data-list {
  margin-top: 16px;
  padding: 16px;
  background-color: #f0f9ff;
  border: 1px solid #b3d8ff;
  border-radius: 6px;
}

.selected-data-list h4 {
  margin: 0 0 12px 0;
  color: #409eff;
  font-size: 14px;
  font-weight: 600;
}

.selected-items {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.selected-data-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  background-color: white;
  border: 1px solid #d1ecf1;
  border-radius: 4px;
  font-size: 13px;
}

.selected-data-item .data-name {
  color: #333;
  font-weight: 500;
}

.available-data-list {
  max-height: 300px;
  overflow-y: auto;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 8px;
}

.data-selection-item {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  border: 1px solid #f0f0f0;
  border-radius: 4px;
  margin-bottom: 8px;
  transition: all 0.3s;
}

.data-selection-item:hover {
  background-color: #f5f7fa;
  border-color: #c0c4cc;
}

.data-selection-item:last-child {
  margin-bottom: 0;
}

.data-checkbox {
  flex: 1;
}

.data-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  font-size: 12px;
  color: #909399;
}

.data-id {
  margin-bottom: 2px;
}

.data-source {
  font-weight: 500;
}

/* 任务进度弹窗样式 */
.task-progress-content {
  text-align: center;
  padding: 20px 0;
}

.progress-description {
  margin: 16px 0;
  color: #606266;
  font-size: 14px;
  min-height: 20px;
}

.loading-spinner {
  margin-top: 16px;
}

.loading-spinner .el-icon {
  font-size: 24px;
  color: #409eff;
}

/* 任务成功弹窗样式 */
.task-success-content {
  text-align: center;
  padding: 20px 0;
}

.success-icon {
  margin-bottom: 16px;
}

.task-success-content h3 {
  margin: 0 0 12px 0;
  color: #303133;
  font-size: 18px;
}

.task-success-content p {
  margin: 8px 0;
  color: #606266;
  font-size: 14px;
}

.task-id {
  font-family: monospace;
  background-color: #f5f7fa;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

/* 边界状态指示器样式 */
.boundary-status-indicator {
  margin-right: 10px;
}

.boundary-status-indicator .el-tag {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 弹窗按钮样式 */
.dialog-footer {
  text-align: right;
  padding-top: 10px;
}

.dialog-footer .el-button {
  margin-left: 10px;
  min-width: 80px;
}

/* 弹窗标题样式 */
:deep(.el-dialog__header) {
  padding: 20px 20px 10px;
  border-bottom: 1px solid #ebeef5;
}

:deep(.el-dialog__title) {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

:deep(.el-dialog__body) {
  padding: 0; /* 移除默认内边距 */
}

:deep(.el-dialog__footer) {
  padding: 10px 20px 20px;
  border-top: 1px solid #ebeef5;
}

/* 生命周期弹窗样式 */
.lifecycle-modal :deep(.el-dialog__body) {
  padding: 0;
  max-height: 85vh;
  overflow-y: auto;
}

.lifecycle-modal :deep(.el-dialog__header) {
  /* padding: 8px 12px; */
  margin: 0;
}

.lifecycle-modal :deep(.el-dialog__title) {
  font-size: 12px;
  margin: 0;
}

.lifecycle-content {
  font-size: 10px;
  color: #333;
  margin: 0;
  padding: 0;
}

.modal-top-section {
  display: flex;
  gap: 8px;
  margin: 0;
  align-items: flex-start;
  /* padding: 8px; */
}

.parameters-section {
  flex: 1;
  margin: 0;
  padding: 4px;
  display: flex;
  flex-direction: column;
}

.history-section {
  flex: 1;
  margin: 0;
  padding: 4px;
  display: flex;
  flex-direction: column;
}

.parameters-section h4,
.history-section h4 {
  font-size: 14px;
  font-weight: 600;
  margin: 0 0 8px 0;
  border-bottom: 1px solid #eee;
  padding: 0 0 4px 0;
  color: #409eff;
  height: 24px; /* 固定标题高度 */
  display: flex;
  align-items: center;
}

/* 切片信息表格样式 */
.slice-details-table {
  max-height: 200px;
  overflow-y: auto;
}

.parameters-section .item {
  margin: 0 0 2px 0;
  display: flex;
  justify-content: space-between;
  padding: 1px 0;
  font-size: 13px;
  line-height: 1.4;
}

.parameters-section > div {
  flex: 1;
}

.parameters-section .item span:first-child {
  font-weight: 500;
  color: #666;
}

/* 位置列表样式 */
.location-list {
  display: flex;
  flex-direction: row;
  gap: 8px;
  flex-wrap: wrap;
}

.location-item {
  padding: 1px 4px;
  background-color: #f5f7fa;
  border-radius: 3px;
  font-size: 11px;
  color: #606266;
  border-left: 2px solid #409eff;
}

.process-history {
  margin: 0;
  max-height: 200px;
  overflow-y: auto;
  padding: 0 4px 0 0;
  flex: 1;
}

.history-list {
  max-height: 200px;
  overflow-y: auto;
  margin: 0;
  padding: 0;
}

.history-item {
  margin: 0 0 2px 0;
  display: flex;
  align-items: center;
  padding: 1px 0;
}

.history-item i {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  display: inline-block;
  margin-right: 4px;
}

/* 切片信息区域样式 */
.slice-info-section {
  margin: 4px 0 0 0;
  padding: 4px;
  border-top: 1px solid #eee;
  flex-shrink: 0;
}

.slice-info-section h4 {
  font-size: 14px;
  font-weight: 600;
  margin: 0 0 4px 0;
  border-bottom: 1px solid #eee;
  padding: 0 0 2px 0;
  color: #409eff;
}

.slice-details {
  max-height: 200px;
  overflow-y: auto;
}

/* 切片信息表格样式 */
.slice-details-table {
  max-height: 200px;
  overflow-y: auto;
}

.slice-info-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
  table-layout: fixed;
}

.slice-info-table td {
  padding: 6px 8px;
  border: none;
  vertical-align: top;
  word-wrap: break-word;
  overflow-wrap: break-word;
  line-height: 1.4;
  height: 32px; /* 固定行高 */
}

.slice-info-table .label {
  width: 80px;
  font-weight: 600;
  color: #666;
  background-color: #f8f9fa;
  border-right: 1px solid #e9ecef;
}

.slice-info-table .value {
  color: #333;
  background-color: #fff;
  padding-left: 8px;
}

.slice-item {
  margin: 0 0 2px 0;
  display: flex;
  justify-content: space-between;
  padding: 1px 0;
  font-size: 12px;
  line-height: 1.4;
}

.slice-item span:first-child {
  font-weight: 500;
  color: #666;
  min-width: 60px;
  flex-shrink: 0;
}

.slice-item span:last-child {
  color: #333;
  word-break: break-all;
  text-align: right;
}

.slice-info-placeholder {
  margin: 4px 0 0 0;
  padding: 12px 4px;
  text-align: center;
  color: #999;
  font-size: 12px;
  border-top: 1px solid #eee;
  flex-shrink: 0;
}

.slice-info-placeholder p {
  margin: 0;
}

/* 不同状态的标识颜色 */
.status-done {
  background-color: #4caf50;
}

.status-trans {
  background-color: #2196f3;
}

.status-security {
  background-color: #ffc107;
}

.status-storage {
  background-color: #9c27b0;
}

.status-request {
  background-color: #ff9800;
}

.status-execute {
  background-color: #009688;
}

/* 生命周期弹窗中的影像浏览区域样式 */
.lifecycle-modal .image-rotation-section {
  margin: 0;
  padding: 2px 4px;
  border-top: 1px solid #eee;
}

/* 模糊处理效果样式 */
.mosaic-overlay {
  position: relative;
}

.mosaic-overlay::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  z-index: 10;
  pointer-events: none;
}

/* 对内部内容应用模糊效果 */
.mosaic-overlay .temporal-cube,
.mosaic-overlay .selected-image-display {
  filter: blur(5px);
  -webkit-filter: blur(5px);
}

.lifecycle-modal .image-rotation-section h3 {
  font-size: 12px;
  font-weight: 600;
  margin: 2px 0 1px 0;
  border-bottom: 1px solid #eee;
  padding-bottom: 1px;
}

.lifecycle-modal .image-rotation-container {
  display: flex;
  gap: 8px;
}

.lifecycle-modal .rotation-area {
  flex: 1;
  height: 300px;
  position: relative;
}

/* 平铺模式下的生命周期弹窗旋转区域调整 */
.lifecycle-modal .rotation-area:has(.temporal-cube.tile-mode) {
  height: auto;
  min-height: 300px;
  max-height: 450px;
}

.lifecycle-modal .selected-image-area {
  flex: 1;
  height: 300px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 1px solid #eee;
  border-radius: 4px;
}

.lifecycle-modal .selected-image-area h4 {
  margin: 0 0 4px 0;
  font-size: 12px;
  color: #666;
}

.lifecycle-modal .selected-image-display {
  width: 100%;
  height: 280px;
  background-color: #f9f9f9;
  display: flex;
  align-items: center;
  justify-content: center;
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.lifecycle-modal .cube-container {
  width: 100%;
  height: 350px;
  position: relative;
  /* perspective: 1500px; */
  perspective-origin: center center;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}

.lifecycle-modal .controls {
  position: absolute;
  bottom: 2px;
  left: 0;
  right: 0;
  text-align: center;
  z-index: 100;
}

.lifecycle-modal .controls .el-button {
  margin: 0 2px;
  font-size: 10px;
  padding: 2px 6px;
  height: 18px;
}

/* 3D旋转照片墙样式 */
.image-rotation-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.image-rotation-section h3 {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 20px;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.image-rotation-container {
  display: flex;
  gap: 20px;
}

.rotation-area {
  flex: 1;
  height: 400px;
  position: relative;
}

.selected-image-area {
  flex: 1;
  height:100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 1px solid #eee;
  border-radius: 4px;
}

.selected-image-area h4 {
  margin-bottom: 15px;
  font-size: 14px;
  color: #666;
}

.selected-image-display {
  width: 100%;
  height: 400px;
  background-color: #f9f9f9;
  display: flex;
  align-items: center;
  justify-content: center;
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.no-image-selected {
  color: #999;
  text-align: center;
  padding: 20px;
}

.cube-container {
  width: 100%;
  height: 100%;
  position: relative;
  perspective: 1500px;
  perspective-origin: center center;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 8px;
}

.temporal-cube {
  position: relative;
  width: 200px;
  height: 200px;
  transform-style: preserve-3d;
  transition: transform 0.1s ease-out;
  cursor: grab;
}

.temporal-cube:active {
  cursor: grabbing;
}

.temporal-layer {
  position: absolute;
  width: 200px;
  height: 200px;
  transform-style: preserve-3d;
  transition: all 0.3s ease;
  cursor: pointer;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 3px 6px rgba(0, 0, 0, 0.1);
}

.temporal-layer:hover {
  transform: scale(1.05) !important;
  z-index: 10;
}

.temporal-layer.selected {
  border: 3px solid #0066CC;
  box-shadow: 0 0 30px rgba(0, 102, 204, 0.6);
  z-index: 15;
}

.temporal-layer.current {
  border: 3px solid #67c23a;
  box-shadow: 0 0 35px rgba(103, 194, 58, 0.7);
  z-index: 20;
}

.temporal-layer.current .layer-info {
  background: rgba(103, 194, 58, 0.9);
  color: white;
}

.layer-image {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  border-radius: 8px;
}

.layer-info {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  color: white;
  padding: 15px 10px 10px;
  font-size: 12px;
}

.layer-time {
  font-weight: bold;
  font-size: 14px;
  margin-bottom: 2px;
}

.layer-label {
  opacity: 0.9;
}

/* 平铺模式 */
.temporal-cube.tile-mode {
  display: flex;
  flex-wrap: wrap;
  gap: 0;
  justify-content: flex-start;
  align-items: flex-start;
  transform: none !important;
  perspective: none !important;
  min-height: 100px;
  padding: 5px;
  width: 100%;
  margin-bottom: 10px;
}

.cube-container:has(.temporal-cube.tile-mode) {
  min-height: 150px;
  max-height: 300px;
  overflow-y: auto;
}

.temporal-cube.tile-mode .temporal-layer {
  position: relative !important;
  transform: none !important;
  width: 80px;
  height: 60px;
  margin: 3px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.temporal-cube.tile-mode .temporal-layer:hover {
  transform: scale(1.1) !important;
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.4);
  z-index: 10;
}

.temporal-cube.tile-mode .temporal-layer.current {
  border-color: #67c23a;
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
}

.temporal-cube.tile-mode .temporal-layer.selected {
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

.temporal-cube.tile-mode .layer-info {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 2px 3px;
  font-size: 8px;
  border-radius: 0 0 3px 3px;
  line-height: 1.2;
}

.temporal-cube.tile-mode .layer-time {
  font-size: 7px;
  margin-bottom: 1px;
}

.temporal-cube.tile-mode .layer-label {
  font-size: 7px;
  font-weight: 500;
}

.controls {
  position: absolute;
  bottom: 10px;
  left: 0;
  right: 0;
  text-align: center;
  z-index: 100;
}

/* 平铺模式下的控制按钮位置调整 */
.controls.tile-controls {
  position: relative;
  margin-top: 15px;
  padding: 10px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  width: 100%;
  box-sizing: border-box;
}

/* 平铺模式下的旋转区域容器调整 */
.rotation-area:has(.temporal-cube.tile-mode) {
  display: flex;
  flex-direction: column;
  min-height: auto;
  overflow: visible;
  height: auto;
  max-height: 500px;
}

/* 平铺模式下的立方体容器调整 */
.cube-container:has(.temporal-cube.tile-mode) {
  flex: 1;
  overflow-y: auto;
  min-height: 200px;
  max-height: 400px;
}

.controls .el-button {
  margin: 0 5px;
  font-size: 12px;
}

.layer-indicator {
  display: inline-flex;
  align-items: center;
  margin: 0 10px;
  padding: 4px 8px;
  background: rgba(64, 158, 255, 0.1);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 4px;
  font-size: 12px;
  color: #409eff;
  font-weight: 500;
}

.current-layer {
  color: #409eff;
  font-weight: 600;
}

.layer-separator {
  margin: 0 4px;
  color: #909399;
}

.total-layers {
  color: #909399;
}

.debug-info {
  position: absolute;
  top: 10px;
  left: 10px;
  background: rgba(255, 0, 0, 0.8);
  color: white;
  padding: 5px 10px;
  border-radius: 4px;
  font-size: 12px;
  z-index: 1000;
}

/* 导出弹窗样式 */
.export-form {
  padding: 20px 0;
}

.export-form .el-form-item {
  margin-bottom: 20px;
}

.export-form .el-radio-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.export-form .el-radio {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-right: 0;
  padding: 8px 12px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  transition: all 0.3s;
}

.export-form .el-radio:hover {
  border-color: #409eff;
  background-color: #f0f9ff;
}

.export-form .el-radio.is-checked {
  border-color: #409eff;
  background-color: #e6f7ff;
}

.export-form .el-radio .el-radio__label {
  font-weight: 500;
  color: #303133;
}

.export-description {
  background-color: #f5f7fa;
  padding: 12px;
  border-radius: 6px;
  border-left: 4px solid #409eff;
}

.export-description p {
  margin: 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
}

/* 选中立方体行的样式 */
.result-table .selected-cube-row {
  background-color: #e6f7ff !important;
  border-left: 4px solid #1890ff !important;
}

.result-table .selected-cube-row:hover {
  background-color: #bae7ff !important;
}

.result-table .selected-cube-row td {
  background-color: #e6f7ff !important;
}

.result-table .selected-cube-row:hover td {
  background-color: #bae7ff !important;
}

/* 不能勾选行的样式（加深颜色） */
.result-table .disabled-selection-row {
  background-color: #f5f5f5 !important;
  color: #999 !important;
}

.result-table .disabled-selection-row:hover {
  background-color: #e8e8e8 !important;
}

.result-table .disabled-selection-row td {
  background-color: #f5f5f5 !important;
  color: #999 !important;
}

.result-table .disabled-selection-row:hover td {
  background-color: #e8e8e8 !important;
}

/* 切片相关样式 */
.loading-container {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  color: #666;
}

.loading-container .el-icon {
  margin-right: 8px;
}

.slice-list {
  max-height: 400px;
  overflow-y: auto;
}

.slice-item {
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 12px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fff;
}

.slice-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
  transform: translateY(-1px);
}

.slice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.slice-quarter {
  background: #409eff;
  color: white;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
}

.slice-location {
  color: #666;
  font-size: 12px;
}

.slice-info {
  margin-bottom: 8px;
}

.slice-file {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  word-break: break-all;
}

.slice-time {
  color: #909399;
  font-size: 12px;
}

.slice-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.no-slices {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

/* 切片详情弹窗样式 */
.slice-detail-content {
  padding: 20px 0;
}

.browse-image-section,
.create-info-section {
  margin-top: 20px;
}

.browse-image-section h4,
.create-info-section h4 {
  margin-bottom: 12px;
  color: #303133;
  font-size: 16px;
  font-weight: 500;
}

/* 新增的样式 */
.slice-info-section,
.result-slice-section {
  margin-bottom: 20px;
}

.result-slice-item {
  margin-bottom: 20px;
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background-color: #fafafa;
}

.result-slice-item h4 {
  margin-bottom: 16px;
  color: #409eff;
  font-size: 16px;
  font-weight: 600;
}

.result-slice-item h5 {
  margin-bottom: 12px;
  color: #606266;
  font-size: 14px;
  font-weight: 500;
}

.no-data {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

/* 标签页样式优化 */
:deep(.el-tabs__header) {
  margin-bottom: 20px;
}

:deep(.el-tabs__item) {
  font-weight: 500;
}

:deep(.el-tabs__item.is-active) {
  color: #409eff;
}

/* 描述列表样式优化 */
:deep(.el-descriptions__label) {
  font-weight: 500;
  color: #606266;
}

:deep(.el-descriptions__content) {
  color: #303133;
}
</style>