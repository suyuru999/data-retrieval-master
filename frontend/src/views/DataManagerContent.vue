<template>
  <div class="data-manager-content">


    <!-- 顶部操作按钮 -->
    <div class="top-actions">
      <div class="actions-left">

      </div>
      <div class="actions-right">
        <el-button type="primary" @click="showImportDialog" size="default">
          <i class="fa fa-upload mr=-2"></i>数据导入
        </el-button>
        <el-button type="warning" @click="showRegisterCenterDialog" size="default">
          <i class="fa fa-database mr-2"></i>中心注册
        </el-button>
        <el-button type="info" @click="showBackupDialog" size="default">
          <i class="fa fa-copy mr-2"></i>数据备份
        </el-button>
      </div>
    </div>

    <!-- 中心数据统计概览 -->
    <div class="stats-section">
      <div class="stats-header">
        <h3 class="stats-title">
          <i class="fa fa-bar-chart mr-2"></i>中心数据统计概览
        </h3>
        <div class="stats-controls">
          <el-select v-model="selectedCenter" placeholder="选择数据中心" style="width: 150px" @change="updateCenterStats">
            <el-option label="全部中心" value="all" />
            <el-option label="北京中心" value="beijing" />
            <el-option label="上海中心" value="shanghai" />
            <el-option label="广东中心" value="guangdong" />
            <el-option label="黑龙江中心" value="heilongjiang" />
          </el-select>
          <el-button @click="refreshStats" size="small">
            <i class="fa fa-refresh mr-1"></i>刷新
          </el-button>
        </div>
      </div>

      <!-- 数据统计卡片 -->
      <div class="stats-cards">
        <!-- 立方体数据统计 -->
        <div class="stats-card cube-stats">
          <div class="stats-card-header">
            <div class="stats-card-icon">
              <i class="fa fa-cube"></i>
            </div>
            <div class="stats-card-title">
              <h4>立方体数据</h4>
              <p class="stats-card-subtitle">遥感立方体总数</p>
            </div>
          </div>
          <div class="stats-card-content">
            <div class="stats-number">{{ centerStats.cubeData.total }}</div>
            <div class="stats-trend">
              <i class="fa fa-arrow-up"></i>
              <span>较上月增加 {{ centerStats.cubeData.monthlyIncrease }}</span>
            </div>
          </div>
          <div class="stats-card-details">
            <div class="stats-detail-item">
              <span class="stats-detail-label">ARD:</span>
              <span class="stats-detail-value">{{ centerStats.cubeData.ard }}</span>
            </div>
            <div class="stats-detail-item">
              <span class="stats-detail-label">HDF5:</span>
              <span class="stats-detail-value">{{ centerStats.cubeData.hdf5 }}</span>
            </div>
          </div>
        </div>

        <!-- 原始数据统计 -->
        <div class="stats-card raw-stats">
          <div class="stats-card-header">
            <div class="stats-card-icon">
              <i class="fa fa-database"></i>
            </div>
            <div class="stats-card-title">
              <h4>原始数据</h4>
              <p class="stats-card-subtitle">原始遥感数据总数</p>
            </div>
          </div>
          <div class="stats-card-content">
            <div class="stats-number">{{ centerStats.rawData.total }}</div>
            <div class="stats-trend">
              <i class="fa fa-arrow-up"></i>
              <span>存储容量 {{ centerStats.rawData.storageCapacity }}TB</span>
            </div>
          </div>
          <div class="stats-card-details">
            <div class="stats-detail-item">
              <span class="stats-detail-label">TIF:</span>
              <span class="stats-detail-value">{{ centerStats.rawData.tif }}</span>
            </div>
            <div class="stats-detail-item">
              <span class="stats-detail-label">NETCDF:</span>
              <span class="stats-detail-value">{{ centerStats.rawData.netcdf }}</span>
            </div>
          </div>
        </div>

        <!-- 植被指数分析结果 -->
        <div class="stats-card vegetation-stats">
          <div class="stats-card-header">
            <div class="stats-card-icon">
              <i class="fa fa-leaf"></i>
            </div>
            <div class="stats-card-title">
              <h4>植被指数分析</h4>
              <p class="stats-card-subtitle">植被指数计算结果</p>
            </div>
          </div>
          <div class="stats-card-content">
            <div class="stats-number">{{ centerStats.vegetationIndex.total }}</div>
            <div class="stats-trend">
              <i class="fa fa-arrow-up"></i>
              <span>本月新增 {{ centerStats.vegetationIndex.monthlyNew }}</span>
            </div>
          </div>
          <div class="stats-card-details">
            <div class="stats-detail-item">
              <span class="stats-detail-label">NDVI:</span>
              <span class="stats-detail-value">{{ centerStats.vegetationIndex.ndvi }}</span>
            </div>
            <div class="stats-detail-item">
              <span class="stats-detail-label">EVI:</span>
              <span class="stats-detail-value">{{ centerStats.vegetationIndex.evi }}</span>
            </div>
          </div>
        </div>

        <!-- 时序分析结果 -->
        <div class="stats-card timeseries-stats">
          <div class="stats-card-header">
            <div class="stats-card-icon">
              <i class="fa fa-line-chart"></i>
            </div>
            <div class="stats-card-title">
              <h4>时序分析结果</h4>
              <p class="stats-card-subtitle">时序分析计算结果</p>
            </div>
          </div>
          <div class="stats-card-content">
            <div class="stats-number">{{ centerStats.timeSeries.total }}</div>
            <div class="stats-trend">
              <i class="fa fa-arrow-up"></i>
              <span>覆盖时间跨度 {{ centerStats.timeSeries.timeSpan }}个月</span>
            </div>
          </div>
          <div class="stats-card-details">
            <div class="stats-detail-item">
              <span class="stats-detail-label">年度:</span>
              <span class="stats-detail-value">{{ centerStats.timeSeries.yearly }}</span>
            </div>
            <div class="stats-detail-item">
              <span class="stats-detail-label">季度:</span>
              <span class="stats-detail-value">{{ centerStats.timeSeries.quarterly }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 详细统计图表 -->
      <div class="stats-charts">
        <!-- 数据类型分布图 -->
        <div class="chart-container">
          <div class="chart-header">
            <h4>数据类型分布</h4>
          </div>
          <div class="chart-content">
            <canvas ref="dataTypeChartRef" width="400" height="300"></canvas>
          </div>
        </div>

        <!-- 月度增长趋势图 -->
        <div class="chart-container">
          <div class="chart-header">
            <h4>月度数据增长趋势</h4>
          </div>
          <div class="chart-content">
            <canvas ref="growthTrendChartRef" width="400" height="300"></canvas>
          </div>
        </div>
      </div>

    </div>

    <!-- 搜索和筛选区域 -->
    <div class="search-section">
      <div class="search-header">
        <h3 class="search-title">
          <i class="fa fa-filter mr-2"></i>筛选条件
        </h3>
      </div>
      <div class="search-content">
        <div class="search-grid">
          <!-- 立方体格网ID搜索 -->
          <div class="search-item">
            <label class="search-label">立方体ID</label>
            <el-input
              v-model="searchForm.cubeName"
              placeholder="请输入立方体格网ID"
              clearable
              size="default"
              class="search-input"
            />
          </div>
          <!-- 数据类型筛选 -->
          <!-- <div class="search-item">
            <label class="search-label">数据类型</label>
            <el-select v-model="searchForm.dataType" placeholder="请选择数据类型" clearable size="default" class="search-select">
              <el-option label="全部" value="" />
              <el-option label="ARD" value="ARD" />
              <el-option label="HDF5" value="HDF5" />
              <el-option label="TIF" value="TIF" />
              <el-option label="NETCDF" value="NETCDF" />
              <el-option label="ZARR" value="ZARR" />
            </el-select>
          </div> -->
          
          <!-- 压缩算法筛选 -->
          <!-- <div class="search-item">
            <label class="search-label">压缩算法</label>
            <el-select v-model="searchForm.compressionAlgorithm" placeholder="请选择压缩算法" clearable size="default" class="search-select">
              <el-option label="全部" value="" />
              <el-option label="LZW" value="LZW" />
              <el-option label="DEFLATE" value="DEFLATE" />
              <el-option label="JPEG2000" value="Packits" />
              <el-option label="ZSTD" value="JPEG" />
              <el-option label="LZ4" value="JPEG2000" />
              <el-option label="NONE" value="Lerc" />
            </el-select>
          </div> -->
          
          <!-- 时间范围 -->
          <div class="search-item">
            <label class="search-label">更新时间</label>
            <el-date-picker
              v-model="searchForm.timeRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY/MM/DD"
              value-format="YYYY/MM/DD"
              size="default"
              class="search-date"
            />
          </div>
          
          <!-- 搜索按钮 -->
          <div class="search-item search-actions">
            <label class="search-label">&nbsp;</label>
            <div class="search-buttons">
              <el-button @click="resetSearch" size="default">
                <i class="fa fa-refresh mr-2"></i>重置
              </el-button>
              <el-button type="primary" @click="doSearch" size="default">
                <i class="fa fa-search mr-2"></i>搜索
              </el-button>
            </div>
          </div>
        </div>
        
      </div>
    </div>

    <!-- 立方体数据列表 -->
    <div class="data-table-section">
      <div class="table-header">
        <div class="table-info">
          <h3 class="table-title">
            <i class="fa fa-table mr-2"></i>立方体数据列表
          </h3>
          <div class="table-stats">
            <span class="stats-text">共 {{ filteredCubeList.length }} 条记录</span>
            <span class="stats-divider">|</span>
            <span class="stats-text">已选择 {{ selectedCubes.length }} 条</span>
          </div>
        </div>
        <div class="table-actions">
          <el-button 
            type="success" 
            @click="showExportDialog" 
            :disabled="selectedCubes.length === 0" 
            size="default"
          >
            <i class="fa fa-download mr-2"></i>批量导出
          </el-button>
          <el-checkbox v-model="selectAll" @change="toggleSelectAll" size="default">全选</el-checkbox>
        </div>
      </div>
      
      <div class="table-content">
        <el-table
          ref="tableRef"
          :data="filteredCubeList"
          class="cube-data-table"
          @selection-change="handleSelectionChange"
          @expand-change="handleTableExpand"
          v-loading="loadingCubeList"
          border
          stripe
          size="default"
          :header-cell-style="{ background: '#f8f9fa', color: '#495057', fontWeight: '600' }"
        >
          <!-- 选择列 -->
          <el-table-column type="selection" width="50" align="center" />
          
          <!-- 展开列 -->
          <el-table-column type="expand">
            <template #default="{ row }">
              <div class="slice-expand-content">
                <div v-loading="loadingSlicesMap[row.cubeId || row.id || row.cube_id]">
                  <el-tabs 
                    :model-value="activeSliceTabMap[row.cubeId || row.id || row.cube_id] || 'original'"
                    @update:model-value="(val) => activeSliceTabMap[row.cubeId || row.id || row.cube_id] = val"
                    type="border-card"
                  >
                    <!-- 原始切片 -->
                    <el-tab-pane label="原始切片" name="original">
                      <el-table 
                        :data="(cubeSlicesMap[row.cubeId || row.id || row.cube_id] || []).filter(s => s.sliceType === 'original')" 
                        size="small" 
                        border
                        :empty-text="'暂无原始切片数据'"
                      >
                        <el-table-column prop="fileName" label="切片名称" min-width="200" show-overflow-tooltip>
                          <template #default="{ row: slice }">
                            {{ slice.fileName || slice.sliceName || '未知' }}
                          </template>
                        </el-table-column>
                  <el-table-column prop="dataType" label="数据类型" width="100" align="center">
                    <template #default="{ row: slice }">
                            <el-tag type="primary" size="small">原生数据</el-tag>
                    </template>
                  </el-table-column>
                        <el-table-column prop="imagingTime" label="成像时间" width="150" align="center">
                    <template #default="{ row: slice }">
                            <span class="text-xs">{{ slice.imagingTime ? formatDate(slice.imagingTime) : formatDate(slice.createTime) || '未知' }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="fileSize" label="文件大小" width="100" align="center">
                    <template #default="{ row: slice }">
                      <span class="text-xs">{{ slice.fileSize || '未知' }}</span>
                    </template>
                  </el-table-column>
                        <el-table-column label="操作" width="100" align="center">
                    <template #default="{ row: slice }">
                            <el-button size="small" link @click="downloadSlice(slice)">
                              <i class="fa fa-download text-primary"></i>
                            </el-button>
                          </template>
                        </el-table-column>
                      </el-table>
                    </el-tab-pane>
                    
                    <!-- 结果切片 -->
                    <el-tab-pane label="结果切片" name="result">
                      <el-table 
                        :data="(cubeSlicesMap[row.cubeId || row.id || row.cube_id] || []).filter(s => s.sliceType === 'result')" 
                        size="small" 
                        border
                        :empty-text="'暂无结果切片数据'"
                      >
                        <el-table-column prop="fileName" label="切片名称" min-width="200" show-overflow-tooltip>
                          <template #default="{ row: slice }">
                            {{ slice.fileName || slice.sliceName || '未知' }}
                          </template>
                        </el-table-column>
                        <el-table-column prop="dataType" label="数据类型" width="100" align="center">
                          <template #default="{ row: slice }">
                            <el-tag type="success" size="small">衍生数据</el-tag>
                          </template>
                        </el-table-column>
                        <el-table-column prop="analysisTime" label="分析时间" width="150" align="center">
                          <template #default="{ row: slice }">
                            <span class="text-xs">{{ slice.analysisTime ? formatDate(slice.analysisTime) : formatDate(slice.createTime) || '未知' }}</span>
                          </template>
                        </el-table-column>
                        <el-table-column prop="analysisType" label="分析类型" width="120" align="center">
                          <template #default="{ row: slice }">
                            <span class="text-xs">{{ slice.analysisType || '未知' }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="100" align="center">
                    <template #default="{ row: slice }">
                      <el-button size="small" link @click="downloadSlice(slice)">
                        <i class="fa fa-download text-primary"></i>
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
                    </el-tab-pane>
                  </el-tabs>
                </div>
              </div>
            </template>
          </el-table-column>
          
          <!-- 立方体名称 -->
          <el-table-column prop="cubeName" label="立方体名称" min-width="150" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="flex items-center">
                <i class="fa fa-cube mr-2 text-primary"></i>
                <span class="font-medium">{{ row.cubeName }}</span>
              </div>
            </template>
          </el-table-column>
          
          <!-- 数据类型 -->
          <!-- <el-table-column prop="dataType" label="数据类型" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getDataTypeTagType(row.dataType)" size="small">
                {{ row.dataType }}
              </el-tag>
            </template>
          </el-table-column> -->
          
          <!-- 压缩算法 -->
          <el-table-column prop="compressionAlgorithm" label="压缩算法" width="120" align="center">
            <template #default="{ row }">
              <span class="text-xs">{{ row.compressionAlgorithm || 'NONE' }}</span>
            </template>
          </el-table-column>
          
          <!-- 创建时间 -->
          <el-table-column prop="createTime" label="创建时间" width="150" align="center">
            <template #default="{ row }">
              <span class="text-xs">{{ formatDate(row.createTime) }}</span>
            </template>
          </el-table-column>
          
          <!-- 切片数量 -->
          <el-table-column prop="sliceCount" label="切片数量" width="100" align="center">
            <template #default="{ row }">
              <span class="text-xs">{{ row.sliceCount || 0 }}</span>
            </template>
          </el-table-column>
          
          <!-- 操作列 -->
          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="{ row }">
              <div class="flex items-center justify-center gap-2">
                <el-button
                  size="small"
                  link
                  @click="viewLifecycle(row)"
                  title="查看生命周期"
                >
                  <i class="fa fa-eye text-primary"></i>
                </el-button>
                <el-button
                  size="small"
                  link
                  @click="exportSingleCube(row)"
                  title="导出数据"
                >
                  <i class="fa fa-export text-warning"></i>
                </el-button>
              
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 导入数据对话框 -->
    <el-dialog
      v-model="importDialogVisible"
      title="导入立方体数据"
      width="800px"
      :close-on-click-modal="false"
      class="import-dialog"
    >
      <el-form :model="importForm" label-width="120px">
        <el-form-item label="数据源类型">
          <el-radio-group v-model="importForm.sourceType" @change="handleSourceTypeChange">
            <el-radio value="folder">文件夹</el-radio>
            <el-radio value="archive">压缩包</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="选择数据源">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            :file-list="importForm.fileList"
            :limit="importForm.sourceType === 'folder' ? 999999 : 1"
            :accept="importForm.sourceType === 'folder' ? '' : '.zip,.rar,.7z,.tar,.gz'"
            :webkitdirectory="importForm.sourceType === 'folder'"
            drag
            class="upload-container"
          >
            <el-icon class="el-icon--upload" style="font-size: 67px; color: #c0c4cc">
              <Upload />
            </el-icon>
            <div class="el-upload__text">
              {{ importForm.sourceType === 'folder' ? '选择文件夹，或点击浏览' : '将文件拖到此处，或点击上传' }}
          </div>
            <template #tip>
              <div class="el-upload__tip">
                {{ importForm.sourceType === 'folder' ? '支持选择文件夹，系统将扫描文件夹中的所有文件' : '支持 ZIP、RAR、7Z、TAR、GZ 格式的压缩包' }}
          </div>
            </template>
          </el-upload>
          
          <!-- 显示扫描结果 -->
          <div v-if="scanResult.length > 0" class="scan-result mt-2">
            <div class="scan-result-header">
              <i class="fa fa-folder-open mr-2"></i>文件列表
            </div>
            <div class="scan-result-list">
              <div 
                v-for="(item, index) in scanResult" 
                :key="index"
                class="scan-result-item"
              >
                <i :class="item.isDirectory ? 'fa fa-folder' : 'fa fa-file'" class="mr-2"></i>
                {{ item.name }}
              </div>
            </div>
          </div>
        </el-form-item>
        
        <!-- 压缩算法设置 -->
        <el-form-item label="压缩算法">
          <el-select v-model="importForm.compressionAlgorithm" placeholder="请选择压缩算法" style="width: 200px">
            <el-option label="LZW" value="LZW" />
            <el-option label="DEFLATE" value="DEFLATE" />
            <el-option label="JPEG2000" value="JPEG2000" />
            <el-option label="ZSTD" value="ZSTD" />
            <el-option label="LZ4" value="LZ4" />
            <el-option label="NONE" value="NONE" />
          </el-select>
          <div class="text-xs text-gray-500 mt-1">
            选择数据压缩算法，影响文件大小和处理速度
          </div>
        </el-form-item>
        
        <!-- 导入说明 -->
    
      </el-form>
      
      <template #footer>
        <el-button @click="closeImportDialog">取消</el-button>
        <el-button type="primary" @click="confirmImport" :loading="importLoading" :disabled="!importForm.fileList || importForm.fileList.length === 0">
          确认导入
        </el-button>
      </template>
    </el-dialog>

    <!-- 导出数据对话框 -->
    <el-dialog
      v-model="exportDialogVisible"
      title="导出立方体数据"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="exportForm" label-width="120px">
        <el-form-item label="导出格式">
          <el-radio-group v-model="exportForm.format" @change="handleFormatChange">
            <el-radio value="hdf5">
              <i class="fa fa-database mr-2"></i>HDF5
            </el-radio>
            <el-radio value="cub">
              <i class="fa fa-cube mr-2"></i>CUB
            </el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item v-if="exportForm.format === 'cub'" label="内部影像格式">
          <el-radio-group v-model="exportForm.imageFormat">
            <el-radio value="tif">TIF</el-radio>
            <el-radio value="cog">COG</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="压缩算法">
          <el-select v-model="exportForm.compressionAlgorithm" placeholder="请选择压缩算法" style="width: 200px">
            <el-option label="LZW" value="LZW" />
            <el-option label="DEFLATE" value="DEFLATE" />
            <el-option label="JPEG2000" value="JPEG2000" />
            <el-option label="ZSTD" value="ZSTD" />
            <el-option label="LZ4" value="LZ4" />
            <el-option label="NONE" value="NONE" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="导出文件">
          <div class="text-sm text-gray-600">
            已选择 {{ selectedCubes.length }} 个立方体数据
          </div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="closeExportDialog">取消</el-button>
        <el-button type="primary" @click="confirmExport" :loading="exportLoading">
          确认导出
        </el-button>
      </template>
    </el-dialog>

    <!-- 生命周期弹窗（与CubeRetrieval.vue相同） -->
    <el-dialog
      v-model="lifecycleDialogVisible"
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

    <!-- 中心注册对话框 -->
    <el-dialog v-model="registerCenterDialogVisible" title="中心注册" width="600px" :close-on-click-modal="false">
      <el-form :model="registerCenterForm" label-width="120px" :rules="registerCenterRules" ref="registerCenterFormRef">
        <el-form-item label="中心名称" prop="centerName" required>
          <el-input v-model="registerCenterForm.centerName" placeholder="请输入中心名称（如：成都中心）" />
        </el-form-item>
        <el-form-item label="中心编码" prop="centerCode" required>
          <el-input v-model="registerCenterForm.centerCode" placeholder="请输入中心编码（如：CHENGDU）" />
        </el-form-item>
        <el-form-item label="所在地区" prop="region" required>
          <el-input v-model="registerCenterForm.region" placeholder="请输入区域/城市（如：四川省成都市）" />
        </el-form-item>
        <el-form-item label="中心类型" prop="centerType" required>
          <el-select v-model="registerCenterForm.centerType" placeholder="请选择中心类型" style="width: 100%">
            <el-option label="主中心" value="main" />
            <el-option label="分中心" value="sub" />
            <el-option label="备份中心" value="backup" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务器地址" prop="serverAddress" required>
          <el-input v-model="registerCenterForm.serverAddress" placeholder="请输入服务器IP地址或域名" />
        </el-form-item>
        <el-form-item label="服务端口" prop="serverPort" required>
          <el-input-number v-model="registerCenterForm.serverPort" :min="1" :max="65535" placeholder="请输入服务端口" style="width: 100%" />
        </el-form-item>
        <el-form-item label="存储容量(TB)" prop="storageCapacity" required>
          <el-input-number v-model="registerCenterForm.storageCapacity" :min="0" :precision="2" placeholder="请输入存储容量" style="width: 100%" />
        </el-form-item>
        <el-form-item label="计算资源(核)" prop="computeCores" required>
          <el-input-number v-model="registerCenterForm.computeCores" :min="0" placeholder="请输入计算核心数" style="width: 100%" />
        </el-form-item>
        <el-form-item label="内存容量(GB)" prop="memoryCapacity" required>
          <el-input-number v-model="registerCenterForm.memoryCapacity" :min="0" :precision="2" placeholder="请输入内存容量" style="width: 100%" />
        </el-form-item>
        <el-form-item label="网络带宽(Gbps)" prop="networkBandwidth">
          <el-input-number v-model="registerCenterForm.networkBandwidth" :min="0" :precision="2" placeholder="请输入网络带宽" style="width: 100%" />
        </el-form-item>
        <el-form-item label="GPU数量" prop="gpuCount">
          <el-input-number v-model="registerCenterForm.gpuCount" :min="0" placeholder="请输入GPU数量" style="width: 100%" />
        </el-form-item>
        <el-form-item label="存储类型" prop="storageType">
          <el-select v-model="registerCenterForm.storageType" placeholder="请选择存储类型" style="width: 100%">
            <el-option label="SSD" value="ssd" />
            <el-option label="HDD" value="hdd" />
            <el-option label="混合" value="hybrid" />
          </el-select>
        </el-form-item>
        <el-form-item label="副本数" prop="replicationFactor">
          <el-input-number v-model="registerCenterForm.replicationFactor" :min="1" :max="5" placeholder="请输入副本数" style="width: 100%" />
        </el-form-item>
        <el-form-item label="启用备份" prop="backupEnabled">
          <el-switch v-model="registerCenterForm.backupEnabled" />
        </el-form-item>
        <el-form-item label="管理员" prop="admin" required>
          <el-select v-model="registerCenterForm.admin" placeholder="请选择管理员" filterable style="width: 100%">
            <el-option v-for="u in adminOptions" :key="u.value" :label="u.label" :value="u.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系方式" prop="contact" required>
          <el-input v-model="registerCenterForm.contact" placeholder="手机号或邮箱地址" />
        </el-form-item>
        <el-form-item label="中心描述">
          <el-input 
            v-model="registerCenterForm.description" 
            type="textarea" 
            :rows="3"
            placeholder="请输入中心描述信息（可选）" 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleCancelRegister">取消</el-button>
        <el-button type="primary" @click="submitRegisterCenter" :loading="registerCenterLoading">注册</el-button>
      </template>
    </el-dialog>

    <!-- 数据备份对话框 -->
    <el-dialog v-model="backupDialogVisible" title="数据备份" width="500px" :close-on-click-modal="false">
      <div class="backup-info mb-4">
        <el-alert :title="`当前中心：${currentCenterName}`" type="info" :closable="false" />
        <div class="mt-2 text-sm text-gray-600">请选择目标中心，系统将把当前中心的数据备份到所选中心。</div>
      </div>
      <el-form :model="backupForm" label-width="120px" :rules="backupRules" ref="backupFormRef">
        <el-form-item label="目标中心" prop="targetCenter" required>
          <el-select v-model="backupForm.targetCenter" placeholder="请选择目标备份中心" style="width: 100%" filterable>
            <el-option 
              v-for="center in availableBackupCenters" 
              :key="center.value" 
              :label="center.label" 
              :value="center.value"
              :disabled="center.disabled"
            >
              <span>{{ center.label }}</span>
              <span v-if="center.disabled" class="text-gray-400 ml-2">（当前中心）</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备份类型" prop="backupType" required>
          <el-radio-group v-model="backupForm.backupType">
            <el-radio value="full">全量备份（所有数据）</el-radio>
            <el-radio value="incremental">增量备份（仅新增/修改）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备份方式" prop="backupMode" required>
          <el-select v-model="backupForm.backupMode" placeholder="请选择备份方式" style="width: 100%">
            <el-option value="once" label="执行一次" />
            <el-option value="scheduled" label="定期备份" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="backupForm.backupMode === 'once'" label="执行时间" prop="executeAt" required>
          <el-date-picker
            v-model="backupForm.executeAt"
            type="datetime"
            placeholder="选择执行时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item v-if="backupForm.backupMode === 'scheduled'" label="备份时间" prop="backupTime" required>
          <el-time-picker
            v-model="backupForm.backupTime"
            placeholder="选择备份时间"
            format="HH:mm:ss"
            value-format="HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item v-if="backupForm.backupMode === 'scheduled'" label="备份频率" prop="backupFrequency" required>
          <el-select v-model="backupForm.backupFrequency" placeholder="请选择备份频率" style="width: 100%">
            <el-option value="daily" label="每天" />
            <el-option value="weekly" label="每周" />
            <el-option value="monthly" label="每月" />
          </el-select>
        </el-form-item>
        <el-form-item label="备份说明">
          <el-input 
            v-model="backupForm.description" 
            type="textarea" 
            :rows="2"
            placeholder="请输入备份说明（可选）" 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleCancelBackup">取消</el-button>
        <el-button type="primary" @click="startBackup" :loading="backupLoading">开始备份</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Chart, registerables } from 'chart.js'
import { Upload } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { queryCubeData, exportCubeData } from '@/api/cube/data'
import { getCubeDetail, getCubeSliceInfo, getUserResultSliceInfo, getCubeSlices } from '@/api/cubeDetail'
import { View as ViewIcon, Picture, ArrowUp, ArrowDown } from '@element-plus/icons-vue'

// 注册Chart.js组件
Chart.register(...registerables)

// 响应式数据
const searchForm = reactive({
  cubeName: '',
  dataType: '',
  compressionAlgorithm: '',
  timeRange: null
})

const cubeDataList = ref([])
const loadingCubeList = ref(false)
// 标记是否执行了后端搜索（如果执行了后端搜索，filteredCubeList 不再进行前端过滤）
const hasBackendSearch = ref(false)
// 存储每个立方体的切片数据，key 为 cubeId
const cubeSlicesMap = ref({})
// 存储每个立方体的tab状态，key 为 cubeId
const activeSliceTabMap = ref({})
// 存储每个立方体的切片加载状态，key 为 cubeId
const loadingSlicesMap = ref({})

// 原始示例数据（已废弃，改为从API获取）
/* const _cubeDataListExample = [
  {
    id: 1,
    cubeName: 'GRID_CUBE_T0_J50E012016',
    dataType: 'ARD',
    compressionAlgorithm: 'LZW',
    createTime: '2025-01-15 10:30:00',
    sliceCount: 5,
    slices: [
      {
        sliceName: 'T0_J50E012016_20250401_20250515143025888_01_第一季度原始数据.tif',
        createTime: '2025-01-15 10:30:00',
        fileSize: '2.5MB',
        status: '已完成',
        dataType: '原生数据'
      },
      {
        sliceName: 'T0_J50E012016_20250415_20250515143025889_02_第一季度植被指数.tif',
        createTime: '2025-01-15 10:35:00',
        fileSize: '2.3MB',
        status: '已完成',
        dataType: '衍生数据'
      },
      {
        sliceName: 'T0_J50E012016_20250501_20250615143025890_03_第二季度原始数据.tif',
        createTime: '2025-01-15 10:40:00',
        fileSize: '2.8MB',
        status: '已完成',
        dataType: '原生数据'
      },
      {
        sliceName: 'T0_J50E012016_20250515_20250615143025891_04_第二季度水体监测.tif',
        createTime: '2025-01-15 10:45:00',
        fileSize: '2.6MB',
        status: '已完成',
        dataType: '衍生数据'
      },
      {
        sliceName: 'T0_J50E012016_20250601_20250715143025892_05_第三季度原始数据.tif',
        createTime: '2025-01-15 10:50:00',
        fileSize: '2.4MB',
        status: '已完成',
        dataType: '原生数据'
      }
    ]
  },
  {
    id: 2,
    cubeName: 'GRID_CUBE_T0_J51E013017',
    dataType: 'HDF5',
    compressionAlgorithm: 'DEFLATE',
    createTime: '2025-01-16 14:20:00',
    sliceCount: 3,
    slices: [
      {
        sliceName: 'T0_J51E013017_20250401_20250515143025890_01_第二季度原始数据.tif',
        createTime: '2025-01-16 14:20:00',
        fileSize: '3.1MB',
        status: '已完成',
        dataType: '原生数据'
      },
      {
        sliceName: 'T0_J51E013017_20250415_20250515143025891_02_第二季度植被指数.tif',
        createTime: '2025-01-16 14:25:00',
        fileSize: '2.9MB',
        status: '已完成',
        dataType: '衍生数据'
      },
      {
        sliceName: 'T0_J51E013017_20250501_20250615143025892_03_第三季度土地覆盖.tif',
        createTime: '2025-01-16 14:30:00',
        fileSize: '3.0MB',
        status: '处理中',
        dataType: '衍生数据'
      }
    ]
  },
  {
    id: 3,
    cubeName: 'GRID_CUBE_T0_J52E014018',
    dataType: 'TIF',
    compressionAlgorithm: 'JPEG2000',
    createTime: '2025-01-17 09:15:00',
    sliceCount: 4,
    slices: [
      {
        sliceName: 'T0_J52E014018_20250401_20250515143025893_01_第三季度原始数据.tif',
        createTime: '2025-01-17 09:15:00',
        fileSize: '4.2MB',
        status: '已完成',
        dataType: '原生数据'
      },
      {
        sliceName: 'T0_J52E014018_20250415_20250515143025894_02_水体监测.tif',
        createTime: '2025-01-17 09:20:00',
        fileSize: '4.0MB',
        status: '已完成',
        dataType: '衍生数据'
      },
      {
        sliceName: 'T0_J52E014018_20250501_20250615143025895_03_城市热岛分析.tif',
        createTime: '2025-01-17 09:25:00',
        fileSize: '4.1MB',
        status: '已完成',
        dataType: '衍生数据'
      },
      {
        sliceName: 'T0_J52E014018_20250515_20250615143025896_04_第三季度原始数据.tif',
        createTime: '2025-01-17 09:30:00',
        fileSize: '3.9MB',
        status: '已完成',
        dataType: '原生数据'
      }
    ]
  }
]) */

const selectedCubes = ref([])
const selectAll = ref(false)
const tableRef = ref(null)

// 导入相关
const importDialogVisible = ref(false)
const importLoading = ref(false)
const uploadRef = ref(null)
const scanResult = ref([])
const scanLoading = ref(false)
const importForm = reactive({
  sourceType: 'folder',
  sourcePath: '',
  cubeName: '',
  dataType: 'ARD',
  compressionAlgorithm: 'LZW',
  pathCode: '',
  rowCode: '',
  timeRange: null,
  dataDescribe: '',
  fileList: []
})

// 导出相关
const exportDialogVisible = ref(false)
const exportLoading = ref(false)
const exportForm = reactive({
  format: 'hdf5',
  imageFormat: 'tif',
  compressionAlgorithm: 'LZW'
})

// 生命周期相关
const lifecycleDialogVisible = ref(false)
const lifecycleClickCount = ref(0)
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

// 切片相关数据（用于生命周期弹窗）
const cubeSlices = ref([]) // 当前立方体的所有切片（原始切片）
const userResultSlices = ref([]) // 当前用户的结果切片

// 时空立方体相关
const temporalLayers = ref([])
const selectedImageUrl = ref('')
const selectedSliceInfo = ref(null)
const cubeContainerRef = ref(null)
const cube3DRef = ref(null)
const currentLayerIndex = ref(0)
const selectedLayerIndex = ref(0)
const isTileMode = ref(false)
const currentCubeRotation = ref({ x: 0, y: 0, z: 0 })

// 中心数据统计相关
const selectedCenter = ref('all')
const centerStats = reactive({
  cubeData: {
    total: 1256,
    monthlyIncrease: 45,
    ard: 892,
    hdf5: 364
  },
  rawData: {
    total: 3456,
    storageCapacity: 1280,
    tif: 2156,
    netcdf: 1300
  },
  vegetationIndex: {
    total: 892,
    monthlyNew: 23,
    ndvi: 456,
    evi: 436
  },
  timeSeries: {
    total: 234,
    timeSpan: 24,
    yearly: 156,
    quarterly: 78
  }
})


// 图表引用
const dataTypeChartRef = ref(null)
const growthTrendChartRef = ref(null)
let dataTypeChart = null
let growthTrendChart = null

// 计算属性
const filteredCubeList = computed(() => {
  // 如果执行了后端搜索，直接返回后端结果，不再进行前端过滤
  // 因为后端已经根据搜索条件进行了筛选
  if (hasBackendSearch.value) {
    return cubeDataList.value
  }
  
  // 如果没有执行后端搜索（比如初始加载），则进行前端过滤
  let filtered = cubeDataList.value
  
  if (searchForm.cubeName) {
    filtered = filtered.filter(item => {
      const cubeName = item.cubeName || item.cube_name || item.fileName || item.file_name || item.cubeId || item.cube_id || ''
      return cubeName.toLowerCase().includes(searchForm.cubeName.toLowerCase())
    })
  }
  
  if (searchForm.dataType) {
    filtered = filtered.filter(item => item.dataType === searchForm.dataType)
  }
  
  if (searchForm.compressionAlgorithm) {
    filtered = filtered.filter(item => item.compressionAlgorithm === searchForm.compressionAlgorithm)
  }
  
  return filtered
})

// 加载立方体列表
const loadCubeList = async () => {
  loadingCubeList.value = true
  try {
    const params = {}
    
    // 检查是否有搜索条件
    const hasSearchParams = searchForm.cubeName || searchForm.dataType || searchForm.compressionAlgorithm || 
                           (searchForm.timeRange && searchForm.timeRange.length === 2)
    
    // 构建查询参数
    if (searchForm.cubeName) {
      params.cubeName = searchForm.cubeName
    }
    if (searchForm.dataType) {
      params.dataType = searchForm.dataType
    }
    if (searchForm.compressionAlgorithm) {
      params.compressionAlgorithm = searchForm.compressionAlgorithm
    }
    if (searchForm.timeRange && searchForm.timeRange.length === 2) {
      params.startTime = searchForm.timeRange[0]
      params.endTime = searchForm.timeRange[1]
    }
    
    // 标记是否执行了后端搜索
    hasBackendSearch.value = hasSearchParams
    
    const response = await queryCubeData(params)
    
    console.log('API响应数据:', response)
    
    let rawData = []
    // 处理分页响应（response.rows）或直接数组响应（response.data）
    if (response && response.rows) {
      // 分页响应格式
      rawData = response.rows || []
      const total = response.total || rawData.length
      ElMessage.success(`查询完成，找到 ${rawData.length} 条记录，总计 ${total} 条`)
    } else if (response && response.code === 200 && response.data) {
      // 标准响应格式
      rawData = Array.isArray(response.data) ? response.data : []
      ElMessage.success(`查询完成，找到 ${rawData.length} 条记录`)
    } else if (Array.isArray(response)) {
      // 直接数组响应
      rawData = response
      ElMessage.success(`查询完成，找到 ${rawData.length} 条记录`)
    } else {
      cubeDataList.value = []
      ElMessage.warning(response?.msg || '未找到数据')
      return
    }
    
    // 字段映射：将后端字段映射为前端使用的字段
    cubeDataList.value = rawData.map(item => ({
      ...item,
      // 映射字段名
      cubeId: item.cubeId || item.cube_id || item.id,
      id: item.id || item.cubeId || item.cube_id,
      cubeName: item.cubeName || item.cube_name || item.fileName || item.file_name || item.cubeId || item.cube_id,
      createTime: item.createTime || item.created || item.create_time,
      // 其他字段保持原样或使用默认值
      sliceCount: item.sliceCount || item.slice_count || 0,
      compressionAlgorithm: item.compressionAlgorithm || item.compression_algorithm || 'NONE'
    }))
    
    console.log('处理后的立方体列表:', cubeDataList.value)
    console.log('第一条数据示例:', cubeDataList.value[0])
  } catch (error) {
    console.error('加载立方体列表失败:', error)
    ElMessage.error('加载数据失败: ' + error.message)
    cubeDataList.value = []
  } finally {
    loadingCubeList.value = false
  }
}

// 方法
const doSearch = () => {
  loadCubeList()
}

const resetSearch = () => {
  Object.assign(searchForm, {
    cubeName: '',
    dataType: '',
    compressionAlgorithm: '',
    timeRange: null
  })
  // 重置后端搜索标记
  hasBackendSearch.value = false
  ElMessage.info('已重置搜索条件')
  loadCubeList()
}

// 加载立方体的切片数据（展开时调用）
const loadCubeSlices = async (cubeId) => {
  console.log('=== 开始加载立方体切片 ===')
  console.log('立方体ID:', cubeId)
  
  // 如果已经加载过，直接返回
  if (cubeSlicesMap.value[cubeId]) {
    console.log('切片数据已缓存，直接返回')
    return cubeSlicesMap.value[cubeId]
  }
  
  // 设置加载状态
  loadingSlicesMap.value[cubeId] = true
  
  try {
    console.log('开始请求API获取切片数据...')
    console.log('请求原始切片API:', `/ard/dataretrieval/cube/slice-info/${cubeId}`)
    console.log('请求结果切片API:', `/ard/dataretrieval/cube/result-slice-info/${cubeId}`)
    
    // 并行加载原始切片和结果切片
    const [originalSlicesResponse, resultSlicesResponse] = await Promise.all([
      getCubeSliceInfo(cubeId),
      getUserResultSliceInfo(cubeId)
    ])
    
    console.log('原始切片API响应:', originalSlicesResponse)
    console.log('原始切片API响应类型:', typeof originalSlicesResponse)
    console.log('原始切片API响应是否为数组:', Array.isArray(originalSlicesResponse))
    console.log('原始切片API响应.data:', originalSlicesResponse?.data)
    
    console.log('结果切片API响应:', resultSlicesResponse)
    console.log('结果切片API响应类型:', typeof resultSlicesResponse)
    console.log('结果切片API响应是否为数组:', Array.isArray(resultSlicesResponse))
    console.log('结果切片API响应.data:', resultSlicesResponse?.data)
    
    // 处理原始切片 - 支持多种响应格式
    // 注意：响应拦截器返回的是 res.data，所以如果后端返回 {code:200, data:[]}，我们收到的还是 {code:200, data:[]}
    let originalSlicesData = []
    if (Array.isArray(originalSlicesResponse)) {
      // 响应直接是数组
      originalSlicesData = originalSlicesResponse
      console.log('原始切片：响应直接是数组，长度:', originalSlicesData.length)
    } else if (originalSlicesResponse && originalSlicesResponse.data) {
      // 响应在 data 字段中（最常见的情况）
      originalSlicesData = Array.isArray(originalSlicesResponse.data) ? originalSlicesResponse.data : []
      console.log('原始切片：响应在data字段中，长度:', originalSlicesData.length)
    } else if (originalSlicesResponse && originalSlicesResponse.code === 200) {
      // 标准响应格式，但data可能不存在
      originalSlicesData = (originalSlicesResponse.data && Array.isArray(originalSlicesResponse.data)) ? originalSlicesResponse.data : []
      console.log('原始切片：标准响应格式(code=200)，长度:', originalSlicesData.length)
    } else if (originalSlicesResponse && originalSlicesResponse.rows) {
      // 可能是分页格式
      originalSlicesData = Array.isArray(originalSlicesResponse.rows) ? originalSlicesResponse.rows : []
      console.log('原始切片：分页格式(rows字段)，长度:', originalSlicesData.length)
    } else {
      console.warn('原始切片：无法识别的响应格式', originalSlicesResponse)
      console.warn('原始切片：尝试作为空数组处理')
      originalSlicesData = []
    }
    
    // 映射原始切片数据
    const originalSlices = originalSlicesData.map(slice => ({
      ...slice,
      dataType: '原生数据', // 标记为原生数据
      sliceType: 'original'
    }))
    
    // 处理结果切片 - 支持多种响应格式
    // 注意：响应拦截器返回的是 res.data，所以如果后端返回 {code:200, data:[]}，我们收到的还是 {code:200, data:[]}
    let resultSlicesData = []
    if (Array.isArray(resultSlicesResponse)) {
      // 响应直接是数组
      resultSlicesData = resultSlicesResponse
      console.log('结果切片：响应直接是数组，长度:', resultSlicesData.length)
    } else if (resultSlicesResponse && resultSlicesResponse.data) {
      // 响应在 data 字段中（最常见的情况）
      resultSlicesData = Array.isArray(resultSlicesResponse.data) ? resultSlicesResponse.data : []
      console.log('结果切片：响应在data字段中，长度:', resultSlicesData.length)
    } else if (resultSlicesResponse && resultSlicesResponse.code === 200) {
      // 标准响应格式，但data可能不存在
      resultSlicesData = (resultSlicesResponse.data && Array.isArray(resultSlicesResponse.data)) ? resultSlicesResponse.data : []
      console.log('结果切片：标准响应格式(code=200)，长度:', resultSlicesData.length)
    } else if (resultSlicesResponse && resultSlicesResponse.rows) {
      // 可能是分页格式
      resultSlicesData = Array.isArray(resultSlicesResponse.rows) ? resultSlicesResponse.rows : []
      console.log('结果切片：分页格式(rows字段)，长度:', resultSlicesData.length)
    } else {
      console.warn('结果切片：无法识别的响应格式', resultSlicesResponse)
      console.warn('结果切片：尝试作为空数组处理')
      resultSlicesData = []
    }
    
    // 映射结果切片数据
    const resultSlices = resultSlicesData.map(slice => ({
      ...slice,
      dataType: '衍生数据', // 标记为衍生数据
      sliceType: 'result'
    }))
    
    // 合并所有切片
    const allSlices = [...originalSlices, ...resultSlices]
    
    console.log('原始切片数量:', originalSlices.length)
    console.log('原始切片数据:', originalSlices)
    console.log('结果切片数量:', resultSlices.length)
    console.log('结果切片数据:', resultSlices)
    console.log('总切片数量:', allSlices.length)
    console.log('合并后的所有切片:', allSlices)
    
    // 缓存切片数据
    cubeSlicesMap.value[cubeId] = allSlices
    
    console.log('=== 切片数据已存储到 cubeSlicesMap ===')
    console.log('存储的 cubeId:', cubeId)
    console.log('cubeSlicesMap[' + cubeId + ']:', cubeSlicesMap.value[cubeId])
    console.log('cubeSlicesMap 完整内容:', cubeSlicesMap.value)
    console.log('原始切片数据:', cubeSlicesMap.value[cubeId]?.filter(s => s.sliceType === 'original'))
    console.log('结果切片数据:', cubeSlicesMap.value[cubeId]?.filter(s => s.sliceType === 'result'))
    
    // 使用 nextTick 确保 DOM 更新
    await nextTick()
    
    // 强制触发响应式更新
    cubeSlicesMap.value = { ...cubeSlicesMap.value }
    
    console.log('=== 切片数据加载完成，已触发响应式更新 ===')
    
    return allSlices
  } catch (error) {
    console.error('加载立方体切片失败:', error)
    console.error('错误详情:', error.message, error.stack)
    ElMessage.error('加载切片数据失败: ' + (error.message || '未知错误'))
    cubeSlicesMap.value[cubeId] = []
    return []
  } finally {
    loadingSlicesMap.value[cubeId] = false
    console.log('加载状态已重置')
  }
}

// 处理表格展开
const handleTableExpand = async (row, expandedRows) => {
  console.log('表格展开事件触发:', { row, expandedRows })
  
  const cubeId = row.cubeId || row.id || row.cube_id
  console.log('立方体ID:', cubeId)
  
  if (!cubeId) {
    console.warn('无法获取立方体ID，跳过加载切片')
    return
  }
  
  // expandedRows 包含当前行，说明是展开操作；不包含，说明是折叠操作
  const isExpanded = expandedRows && expandedRows.some(r => {
    const rId = r.cubeId || r.id || r.cube_id
    return rId === cubeId
  })
  
  console.log('是否展开:', isExpanded, '已加载:', !!cubeSlicesMap.value[cubeId])
  
  if (isExpanded) {
    // 展开时加载切片数据
    if (!cubeSlicesMap.value[cubeId]) {
      console.log('开始加载切片数据，立方体ID:', cubeId)
      await loadCubeSlices(cubeId)
    } else {
      console.log('切片数据已存在，使用缓存')
    }
  }
}

const handleSelectionChange = (selection) => {
  selectedCubes.value = selection
  selectAll.value = selection.length === cubeDataList.value.length
}

const toggleSelectAll = (checked) => {
  if (tableRef.value) {
    if (checked) {
      filteredCubeList.value.forEach(row => {
        tableRef.value.toggleRowSelection(row, true)
      })
    } else {
      tableRef.value.clearSelection()
    }
  }
}

const getDataTypeTagType = (dataType) => {
  const types = {
    'ARD': 'primary',
    'HDF5': 'success',
    'TIF': 'warning',
    'NETCDF': 'info',
    'ZARR': 'danger'
  }
  return types[dataType] || 'default'
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString('zh-CN')
}

// 导入相关方法
const showImportDialog = () => {
  importDialogVisible.value = true
  importForm.fileList = []
  scanResult.value = []
  Object.assign(importForm, {
    sourceType: 'folder',
    sourcePath: '',
    cubeName: '',
    dataType: 'ARD',
    compressionAlgorithm: 'LZW',
    pathCode: '',
    rowCode: '',
    timeRange: null,
    dataDescribe: '',
    fileList: []
  })
}

const closeImportDialog = () => {
  importDialogVisible.value = false
  importForm.fileList = []
  scanResult.value = []
}

const handleSourceTypeChange = () => {
  importForm.fileList = []
  scanResult.value = []
}

const handleFileChange = async (file, fileList) => {
  importForm.fileList = fileList
  
  // 文件夹模式：处理多个文件
  if (importForm.sourceType === 'folder') {
    if (fileList.length === 0) return
    
    scanLoading.value = true
    try {
      const files = fileList.map(f => f.raw).filter(f => f)
      
      // 统计文件大小
      const totalSize = files.reduce((sum, f) => sum + f.size, 0)
      const maxSize = 1073741824 // 1GB
      
      if (totalSize > maxSize) {
        ElMessage.warning('文件夹总大小超过 1G，请分批次上传或压缩后上传')
        importForm.fileList = []
        scanLoading.value = false
        return
      }
      
      // 提取文件夹名称
      const firstFile = files[0]
      const relativePath = firstFile.webkitRelativePath
      const folderName = relativePath ? relativePath.split('/')[0] : '文件夹'
      
      // 显示第一层文件/文件夹列表
      scanResult.value = []
      const firstLevelSet = new Set()
      
      files.forEach(f => {
        const path = f.webkitRelativePath || f.name
        const parts = path.split('/')
        if (parts.length > 1) {
          // 只显示第一层
          const firstLevel = parts[1]
          if (firstLevel) {
            firstLevelSet.add(firstLevel)
          }
        }
      })
      
      firstLevelSet.forEach(name => {
        scanResult.value.push({
          name: name,
          isDirectory: true
        })
      })
      
      ElMessage.success(`已选择文件夹: ${folderName}，包含 ${files.length} 个文件`)
    } catch (error) {
      console.error('文件夹扫描错误:', error)
      ElMessage.error('文件夹扫描失败: ' + error.message)
    } finally {
      scanLoading.value = false
    }
    return
  }
  
  // 单文件模式（压缩包）- 上传到后端扫描
  if (!file.raw) return
  
  // 检查文件大小（1G = 1073741824 bytes）
  const maxSize = 1073741824
  if (file.raw.size > maxSize) {
    ElMessage.warning('文件大小超过 1G，请压缩后上传')
    return
  }
  
  // 创建 FormData 并上传文件到后端扫描
  const formData = new FormData()
  formData.append('file', file.raw)
  formData.append('sourceType', importForm.sourceType)
  
  scanLoading.value = true
  try {
    // 上传文件并扫描
    const response = await request({
      url: '/system/data-import/scan',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    if (response.code === 200) {
      scanResult.value = response.data || []
      ElMessage.success('文件扫描成功')
    } else {
      ElMessage.error(response.msg || '文件扫描失败')
    }
  } catch (error) {
    console.error('文件扫描错误:', error)
    ElMessage.error('文件扫描失败: ' + error.message)
  } finally {
    scanLoading.value = false
  }
}

const handleFileRemove = () => {
  scanResult.value = []
}

const confirmImport = async () => {
  // 验证是否选择了文件
  if (!importForm.fileList || importForm.fileList.length === 0) {
    ElMessage.warning('请选择要导入的文件')
    return
  }
  
  importLoading.value = true
  try {
    const formData = new FormData()
    
    // 提取第一个文件的名称（用于任务名称）
    let firstFileName = null
    
    // 处理文件夹模式：前端打包成ZIP，后端统一解压处理
    if (importForm.sourceType === 'folder') {
      const files = importForm.fileList.map(f => f.raw).filter(f => f)
      
      // 提取第一个文件的名称（用于任务名称）
      if (files.length > 0) {
        const firstFile = files[0]
        // 获取相对路径中的文件名（去掉文件夹路径）
        const path = firstFile.webkitRelativePath || firstFile.name
        const pathParts = path.split('/')
        firstFileName = pathParts[pathParts.length - 1] // 取最后一部分作为文件名
        console.log('提取的第一个文件名:', firstFileName)
      }
      
      ElMessage.info('正在打包文件夹...')
      
      // 动态导入 JSZip
      const JSZip = (await import('jszip')).default
      const zip = new JSZip()
      
      // 添加所有文件到 ZIP，保持目录结构
      for (const file of files) {
        const path = file.webkitRelativePath || file.name
        zip.file(path, file)
      }
      
      // 生成 ZIP 文件
      const zipBlob = await zip.generateAsync({ 
        type: 'blob',
        compression: 'DEFLATE',
        compressionOptions: { level: 6 }
      })
      
      // 创建 File 对象
      const zipFile = new File([zipBlob], 'folder.zip', { type: 'application/zip' })
      
      formData.append('file', zipFile)
    } else {
      // 压缩包模式：直接上传，后端负责解压并提取文件名
      // 注意：压缩包模式下的文件名提取由后端处理，因为前端读取压缩包内容比较复杂
      formData.append('file', importForm.fileList[0].raw)
      // 后端会从解压后的文件中提取第一个文件名称
    }
    
    formData.append('sourceType', importForm.sourceType)
    formData.append('compressionAlgorithm', importForm.compressionAlgorithm)
    
    ElMessage.info('正在上传文件，请耐心等待...')
    
    const response = await request({
      url: '/system/data-import/import',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      // 设置较长的超时时间（大文件上传）
      timeout: 600000 // 10分钟
    })
    
    if (response.code === 200) {
      // 从响应中提取任务ID（如果存在）
      const taskId = response.data?.taskId || (typeof response.data === 'object' && response.data !== null ? response.data.taskId : null)
      if (taskId) {
        ElMessage.success(`导入成功，任务ID: ${taskId}`)
      } else {
        ElMessage.success(response.data?.message || response.msg || '导入成功')
      }
      closeImportDialog()
      // 刷新数据列表
      loadCubeList()
    } else {
      ElMessage.error(response.msg || '导入失败')
    }
  } catch (error) {
    console.error('导入错误:', error)
    ElMessage.error('导入失败: ' + error.message)
  } finally {
    importLoading.value = false
  }
}

// 导出相关方法
const showExportDialog = () => {
  if (selectedCubes.value.length === 0) {
    ElMessage.warning('请先选择要导出的立方体数据')
    return
  }
  exportDialogVisible.value = true
}

const closeExportDialog = () => {
  exportDialogVisible.value = false
}

const handleFormatChange = (value) => {
  if (value === 'cub') {
    exportForm.imageFormat = 'tif'
  }
}

const confirmExport = async () => {
  try {
    exportLoading.value = true
    
    // 构建导出参数
    const exportParams = {
      format: exportForm.format,
      imageFormat: exportForm.format === 'cub' ? exportForm.imageFormat : null,
      selectedResults: selectedCubes.value.map(item => item.id || item.cubeId || item.cube_id || item.gridId)
    }
    
    console.log('导出参数:', exportParams)
    console.log('选中的立方体:', selectedCubes.value)
    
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
    const zipFileName = `cube_export_${timestamp}.zip`
    link.download = zipFileName
    
    // 触发下载
    document.body.appendChild(link)
    link.click()
    
    // 清理
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success(`导出成功！格式：${exportForm.format.toUpperCase()}${exportForm.format === 'cub' ? `，内部影像格式：${exportForm.imageFormat.toUpperCase()}` : ''}，共导出 ${selectedCubes.value.length} 个文件`)
    
    closeExportDialog()
    
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败: ' + (error.message || '请重试'))
  } finally {
    exportLoading.value = false
  }
}

// 加载立方体的原始切片数据（用于生命周期弹窗）
const loadCubeSlicesForLifecycle = async (cubeId) => {
  try {
    const response = await getCubeSlices(cubeId)
    if (response && response.data) {
      cubeSlices.value = response.data
    } else if (Array.isArray(response)) {
      cubeSlices.value = response
    } else {
      cubeSlices.value = []
    }
  } catch (error) {
    console.error('加载立方体切片失败:', error)
    cubeSlices.value = []
  }
}

// 加载用户结果切片数据（用于生命周期弹窗）
const loadUserResultSlicesForLifecycle = async (cubeId) => {
  try {
    const response = await getUserResultSliceInfo(cubeId)
    let resultSlicesData = []
    if (Array.isArray(response)) {
      resultSlicesData = response
    } else if (response && response.data) {
      resultSlicesData = Array.isArray(response.data) ? response.data : []
    }
    userResultSlices.value = resultSlicesData
  } catch (error) {
    console.error('加载用户结果切片失败:', error)
    userResultSlices.value = []
  }
}

// 生命周期查看处理（与CubeRetrieval.vue一致）
const viewLifecycle = async (row) => {
  console.log('查看生命周期:', row)
  
  try {
    // 显示加载状态
    lifecycleDialogVisible.value = true
    
    const cubeId = row.cubeId || row.id || row.cube_id
    
    // 调用API获取立方体详情
    const response = await getCubeDetail(cubeId)
    console.log('立方体详情响应:', response)
    
    // 加载立方体的切片数据（原始数据切片）
    await loadCubeSlicesForLifecycle(cubeId)
    console.log('原始切片加载完成，开始加载用户结果切片...')
    
    // 加载用户结果切片数据
    await loadUserResultSlicesForLifecycle(cubeId)
    console.log('用户结果切片加载完成')
    
    if (response && response.data) {
      const cubeDetail = response.data
      
      // 根据传入的立方体数据映射生命周期参数
      const cubeInfo = {
        // 基本参数 - 使用API返回的真实数据
        cube_id: cubeDetail.cubeId || cubeId,
        grid_id: cubeDetail.gridId || (cubeId ? cubeId.replace('GRID_CUBE_', '') : '未知'),
        created: cubeDetail.created,
        updated: cubeDetail.updated,
        imaging_time: cubeDetail.created,
        storage_time: cubeDetail.created,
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
        history: [],
        
        // 影像数据
        images: [],
        
        // 切片数据 - 使用加载的切片数据
        slices: cubeSlices.value || []
      }
  
  // 填充生命周期数据
      Object.assign(lifecycleData, cubeInfo)
      
      // 确保切片数据被正确设置
      lifecycleData.slices = [...(cubeSlices.value || [])]
      console.log('直接设置lifecycleData.slices:', lifecycleData.slices)
      
      // 重新生成时空层数据
      temporalLayers.value = generateTemporalLayersFromRow(row)
      
      console.log('设置时空层数据:', temporalLayers.value)
      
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
        cube_id: cubeId || "未知",
        grid_id: cubeId ? cubeId.replace('GRID_CUBE_', '') : "未知",
        created: new Date().toISOString(),
        updated: new Date().toISOString(),
        security_level: "公开",
        location: "默认数据中心",
        slices: cubeSlices.value || []
      }
      Object.assign(lifecycleData, defaultCubeInfo)
      lifecycleData.slices = [...(cubeSlices.value || [])]
      
  // 生成时空层数据
      temporalLayers.value = generateTemporalLayersFromRow(row)
      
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
    
    const cubeId = row.cubeId || row.id || row.cube_id
    const errorCubeInfo = {
      cube_id: cubeId || "未知",
      grid_id: cubeId ? cubeId.replace('GRID_CUBE_', '') : "未知", 
      created: new Date().toISOString(),
      updated: new Date().toISOString(),
      security_level: "公开",
      location: "默认数据中心",
      slices: cubeSlices.value || []
    }
    Object.assign(lifecycleData, errorCubeInfo)
    lifecycleData.slices = [...(cubeSlices.value || [])]
    
    // 生成时空层数据
    temporalLayers.value = generateTemporalLayersFromRow(row)
    
    // 重置选中影像
    selectedImageUrl.value = ''
    selectedLayerIndex.value = 0
    currentLayerIndex.value = 0
    
    // 初始化时空立方体
    nextTick(() => {
      initTemporalCube()
    })
    
    ElMessage.error('获取立方体详情失败，但切片数据已加载')
  }
}

// 关闭生命周期弹窗
const closeLifecycleDialog = () => {
  try {
  lifecycleDialogVisible.value = false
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

// 获取所有切片的位置信息
const getAllSliceLocations = () => {
  return [
    '黑龙江数据中心',
    '北京数据中心', 
    '上海数据中心'
  ]
}

// 从详情页面查看生命周期
const handleLifecycleViewFromDetail = () => {
  lifecycleClickCount.value++
}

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

// 根据立方体数据生成时空层和切片数据（包含原始切片和用户结果切片）
const generateTemporalLayersFromRow = (row) => {
  console.log('=== generateTemporalLayersFromRow 开始 ===')
  console.log('lifecycleData.slices 长度:', lifecycleData.slices?.length || 0)
  console.log('cubeSlices.value 长度:', cubeSlices.value?.length || 0)
  console.log('userResultSlices.value 长度:', userResultSlices.value?.length || 0)
  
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
      
      const resultLayer = {
        time: slice.created ? new Date(slice.created).toLocaleDateString('zh-CN') : '未知时间',
        label: `[分析] ${slice.fileName || slice.resultDesc || `结果切片${index + 1}`}`,
        image: imageUrl,
      sliceData: {
          sliceId: slice.resultSliceId,
          cubeId: slice.cubeId,
          quarter: slice.created ? new Date(slice.created).getFullYear() + 'q' + Math.ceil((new Date(slice.created).getMonth() + 1) / 3) : '未知',
          slicePath: slice.resultSlicePath,
          fileName: slice.fileName,
          fileFormat: slice.fileFormat,
          browseImagePath: slice.browse_image_path || slice.browseImagePath,
          browseFileName: slice.browseFileName,
          browseFormat: slice.browseFormat,
          imagingTime: slice.created,
          location: slice.location,
          sliceDesc: slice.resultDesc,
          resolution: slice.resolution,
          created: slice.created,
          updated: slice.updated,
          createdBy: slice.createdBy,
          analysisType: slice.analysisType,
          analysisTime: slice.analysisTime,
          userId: slice.userId,
          rawSliceId: slice.rawSliceId,
          taskId: slice.taskId
        },
        sliceIndex: allLayers.length + index,
        sliceType: 'result'
      }
      
      return resultLayer
    })
    
    allLayers.push(...resultLayers)
  }
  
  // 按时间排序
  allLayers.sort((a, b) => {
    const timeA = new Date(a.time)
    const timeB = new Date(b.time)
    return timeA - timeB
  })
  
  console.log('生成的时空层数据:', allLayers)
  return allLayers
}

// 初始化时空立方体
const initTemporalCube = () => {
  try {
    console.log('初始化时空立方体，temporalLayers:', temporalLayers.value)
    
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
      selectedSliceInfo.value = selectedLayer.sliceData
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
  } catch (error) {
    console.warn('切换平铺模式失败:', error)
  }
}

// 切换到上一层
const goToPreviousLayer = () => {
  if (currentLayerIndex.value > 0) {
    currentLayerIndex.value--
    selectTemporalLayer(currentLayerIndex.value)
  }
}

// 切换到下一层
const goToNextLayer = () => {
  if (currentLayerIndex.value < temporalLayers.value.length - 1) {
    currentLayerIndex.value++
    selectTemporalLayer(currentLayerIndex.value)
  }
}


// 初始化立方体拖动功能（已废弃，使用addCubeInteraction代替）
const initCubeDrag = () => {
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

// 其他操作方法
const exportSingleCube = (row) => {
  // 设置选中的立方体为当前行
  selectedCubes.value = [row]
  // 显示导出对话框
  showExportDialog()
}

const downloadCube = (row) => {
  ElMessage.success(`开始下载立方体：${row.cubeName}`)
}

const downloadSlice = (slice) => {
  ElMessage.success(`开始下载切片：${slice.sliceName}`)
}

const deleteCube = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除立方体 "${row.cubeName}" 吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const index = cubeDataList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      cubeDataList.value.splice(index, 1)
      ElMessage.success('删除成功')
    }
  } catch (error) {
    // 用户取消删除
  }
}

// 统计相关方法
const updateCenterStats = (center) => {
  // 根据选择的数据中心更新统计数据
  const centerData = {
    'all': {
      cubeData: { total: 1256, monthlyIncrease: 45, ard: 892, hdf5: 364 },
      rawData: { total: 3456, storageCapacity: 1280, tif: 2156, netcdf: 1300 },
      vegetationIndex: { total: 892, monthlyNew: 23, ndvi: 456, evi: 436 },
      timeSeries: { total: 234, timeSpan: 24, yearly: 156, quarterly: 78 }
    },
    'beijing': {
      cubeData: { total: 456, monthlyIncrease: 12, ard: 324, hdf5: 132 },
      rawData: { total: 1234, storageCapacity: 450, tif: 789, netcdf: 445 },
      vegetationIndex: { total: 234, monthlyNew: 8, ndvi: 126, evi: 108 },
      timeSeries: { total: 89, timeSpan: 12, yearly: 56, quarterly: 33 }
    },
    'shanghai': {
      cubeData: { total: 389, monthlyIncrease: 15, ard: 278, hdf5: 111 },
      rawData: { total: 987, storageCapacity: 380, tif: 634, netcdf: 353 },
      vegetationIndex: { total: 198, monthlyNew: 6, ndvi: 98, evi: 100 },
      timeSeries: { total: 67, timeSpan: 8, yearly: 45, quarterly: 22 }
    },
    'guangdong': {
      cubeData: { total: 234, monthlyIncrease: 8, ard: 167, hdf5: 67 },
      rawData: { total: 654, storageCapacity: 280, tif: 421, netcdf: 233 },
      vegetationIndex: { total: 156, monthlyNew: 4, ndvi: 78, evi: 78 },
      timeSeries: { total: 45, timeSpan: 6, yearly: 28, quarterly: 17 }
    },
    'heilongjiang': {
      cubeData: { total: 177, monthlyIncrease: 10, ard: 123, hdf5: 54 },
      rawData: { total: 581, storageCapacity: 170, tif: 312, netcdf: 269 },
      vegetationIndex: { total: 134, monthlyNew: 5, ndvi: 67, evi: 67 },
      timeSeries: { total: 33, timeSpan: 4, yearly: 27, quarterly: 6 }
    }
  }

  Object.assign(centerStats, centerData[center] || centerData['all'])
  ElMessage.success(`已切换到${center === 'all' ? '全部中心' : center}的统计数据`)
}

const refreshStats = () => {
  // 模拟刷新统计数据
  centerStats.cubeData.monthlyIncrease += Math.floor(Math.random() * 10)
  centerStats.vegetationIndex.monthlyNew += Math.floor(Math.random() * 5)
  ElMessage.success('统计数据已刷新')
}

// 初始化图表
const initCharts = async () => {
  await nextTick()
  
  // 数据类型分布图
  if (dataTypeChartRef.value) {
    dataTypeChart = new Chart(dataTypeChartRef.value, {
      type: 'doughnut',
      data: {
        labels: ['ARD', 'HDF5', 'TIF', 'NETCDF', 'ZARR'],
        datasets: [{
          data: [892, 364, 2156, 1300, 234],
          backgroundColor: [
            '#165DFF',
            '#36D399',
            '#FF9F43',
            '#7C3AED',
            '#EF4444'
          ],
          borderWidth: 2,
          borderColor: '#ffffff'
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: {
            position: 'bottom',
            labels: {
              padding: 20,
              usePointStyle: true,
              font: {
                size: 12
              }
            }
          }
        }
      }
    })
  }

  // 月度增长趋势图
  if (growthTrendChartRef.value) {
    growthTrendChart = new Chart(growthTrendChartRef.value, {
      type: 'line',
      data: {
        labels: ['1月', '2月', '3月', '4月', '5月', '6月'],
        datasets: [{
          label: '立方体数据',
          data: [1200, 1180, 1220, 1256, 1234, 1256],
          borderColor: '#165DFF',
          backgroundColor: 'rgba(22, 93, 255, 0.1)',
          tension: 0.4,
          fill: true
        }, {
          label: '原始数据',
          data: [3200, 3150, 3280, 3400, 3380, 3456],
          borderColor: '#36D399',
          backgroundColor: 'rgba(54, 211, 153, 0.1)',
          tension: 0.4,
          fill: true
        }, {
          label: '植被指数',
          data: [800, 820, 850, 880, 870, 892],
          borderColor: '#7C3AED',
          backgroundColor: 'rgba(124, 58, 237, 0.1)',
          tension: 0.4,
          fill: true
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: {
            position: 'top',
            labels: {
              usePointStyle: true,
              padding: 20,
              font: {
                size: 12
              }
            }
          }
        },
        scales: {
          y: {
            beginAtZero: true,
            grid: {
              color: 'rgba(0, 0, 0, 0.1)'
            },
            ticks: {
              font: {
                size: 10
              }
            }
          },
          x: {
            grid: {
              display: false
            },
            ticks: {
              font: {
                size: 10
              }
            }
          }
        }
      }
    })
  }
}

// 组件挂载后初始化图表和数据
onMounted(() => {
  setTimeout(() => {
    initCharts()
  }, 500)
  
  // 加载初始立方体列表
  loadCubeList()
})

// 中心注册相关
const registerCenterDialogVisible = ref(false)
const registerCenterFormRef = ref(null)
const registerCenterLoading = ref(false)
const registerCenterForm = reactive({
  centerName: '',
  centerCode: '',
  region: '',
  centerType: '',
  serverAddress: '',
  serverPort: null,
  storageCapacity: null,
  computeCores: null,
  memoryCapacity: null,
  networkBandwidth: null,
  gpuCount: null,
  storageType: '',
  replicationFactor: 1,
  backupEnabled: false,
  admin: '',
  contact: '',
  description: ''
})

// 中心注册表单验证规则
const registerCenterRules = {
  centerName: [{ required: true, message: '请输入中心名称', trigger: 'blur' }],
  centerCode: [{ required: true, message: '请输入中心编码', trigger: 'blur' }],
  region: [{ required: true, message: '请输入所在地区', trigger: 'blur' }],
  centerType: [{ required: true, message: '请选择中心类型', trigger: 'change' }],
  serverAddress: [{ required: true, message: '请输入服务器地址', trigger: 'blur' }],
  serverPort: [{ required: true, message: '请输入服务端口', trigger: 'blur' }],
  storageCapacity: [{ required: true, message: '请输入存储容量', trigger: 'blur' }],
  computeCores: [{ required: true, message: '请输入计算核心数', trigger: 'blur' }],
  memoryCapacity: [{ required: true, message: '请输入内存容量', trigger: 'blur' }],
  admin: [{ required: true, message: '请选择管理员', trigger: 'change' }],
  contact: [{ required: true, message: '请输入联系方式', trigger: 'blur' }]
}

// 数据备份相关
const backupDialogVisible = ref(false)
const backupFormRef = ref(null)
const backupLoading = ref(false)
const backupForm = reactive({
  targetCenter: '',
  backupType: 'full',
  backupMode: 'once',
  executeAt: '',
  backupTime: '',
  backupFrequency: '',
  description: ''
})

// 数据备份表单验证规则
const backupRules = {
  targetCenter: [{ required: true, message: '请选择目标备份中心', trigger: 'change' }],
  backupType: [{ required: true, message: '请选择备份类型', trigger: 'change' }],
  backupMode: [{ required: true, message: '请选择备份方式', trigger: 'change' }],
  executeAt: [{ validator: (rule, value, callback) => {
    if (backupForm.backupMode === 'once' && !backupForm.executeAt) {
      callback(new Error('请选择执行时间'))
    } else {
      callback()
    }
  }, trigger: 'change' }],
  backupTime: [{ validator: (rule, value, callback) => {
    if (backupForm.backupMode === 'scheduled' && !backupForm.backupTime) {
      callback(new Error('请选择备份时间'))
    } else {
      callback()
    }
  }, trigger: 'change' }],
  backupFrequency: [{ validator: (rule, value, callback) => {
    if (backupForm.backupMode === 'scheduled' && !backupForm.backupFrequency) {
      callback(new Error('请选择备份频率'))
    } else {
      callback()
    }
  }, trigger: 'change' }]
}

// 当前中心名称（可以从selectedCenter或实际业务逻辑中获取）
const currentCenterName = computed(() => {
  const centerMap = {
    'all': '全部中心',
    'beijing': '北京中心',
    'shanghai': '上海中心',
    'guangdong': '广东中心',
    'heilongjiang': '黑龙江中心'
  }
  return centerMap[selectedCenter.value] || '北京中心' // 默认显示北京中心
})

// 可用的备份目标中心列表（排除当前中心）
const availableBackupCenters = computed(() => {
  const allCenters = [
    { label: '北京中心', value: 'beijing' },
    { label: '上海中心', value: 'shanghai' },
    { label: '广东中心', value: 'guangdong' },
    { label: '黑龙江中心', value: 'heilongjiang' },
    { label: '成都中心', value: 'chengdu' },
    { label: '西安中心', value: 'xian' }
  ]
  // 排除当前中心
  return allCenters.map(center => ({
    ...center,
    disabled: center.value === selectedCenter.value && selectedCenter.value !== 'all'
  }))
})

// 显示中心注册对话框
function showRegisterCenterDialog() {
  // 重置表单
  Object.assign(registerCenterForm, {
    centerName: '',
    centerCode: '',
    region: '',
    centerType: '',
    serverAddress: '',
    serverPort: null,
    storageCapacity: null,
    computeCores: null,
    memoryCapacity: null,
    networkBandwidth: null,
    gpuCount: null,
    storageType: '',
    replicationFactor: 1,
    backupEnabled: false,
    admin: '',
    contact: '',
    description: ''
  })
  registerCenterDialogVisible.value = true
  nextTick(() => {
    registerCenterFormRef.value?.clearValidate()
  })
}

// 取消中心注册
function handleCancelRegister() {
  registerCenterDialogVisible.value = false
  registerCenterFormRef.value?.resetFields()
}

// 提交中心注册
function submitRegisterCenter() {
  if (!registerCenterFormRef.value) return
  
  registerCenterFormRef.value.validate((valid) => {
    if (valid) {
      registerCenterLoading.value = true
      // TODO: 调用后端API注册中心
      console.log('注册中心数据：', registerCenterForm)
      
      // 模拟API调用
      setTimeout(() => {
        ElMessage.success(`中心"${registerCenterForm.centerName}"注册成功！`)
        registerCenterLoading.value = false
        registerCenterDialogVisible.value = false
        registerCenterFormRef.value?.resetFields()
      }, 1500)
    } else {
      ElMessage.warning('请完善必填项')
    }
  })
}

// 显示数据备份对话框
function showBackupDialog() {
  // 重置表单
  Object.assign(backupForm, {
    targetCenter: '',
    backupType: 'full',
    backupMode: 'once',
    executeAt: '',
    backupTime: '',
    backupFrequency: '',
    description: ''
  })
  backupDialogVisible.value = true
  nextTick(() => {
    backupFormRef.value?.clearValidate()
  })
}

// 取消数据备份
function handleCancelBackup() {
  backupDialogVisible.value = false
  backupFormRef.value?.resetFields()
}

// 开始数据备份
function startBackup() {
  if (!backupFormRef.value) return
  
  backupFormRef.value.validate((valid) => {
    if (valid) {
      backupLoading.value = true
      // TODO: 调用后端API执行备份
      const targetCenter = availableBackupCenters.value.find(c => c.value === backupForm.targetCenter)
      console.log('备份数据：', {
        sourceCenter: currentCenterName.value,
        targetCenter: targetCenter?.label,
        ...backupForm
      })
      
      // 模拟API调用
      setTimeout(() => {
        ElMessage.success(`数据备份任务已启动，目标中心：${targetCenter?.label}`)
        backupLoading.value = false
        backupDialogVisible.value = false
        backupFormRef.value?.resetFields()
      }, 1500)
    } else {
      ElMessage.warning('请完善必填项')
    }
  })
}

const adminOptions = ref([
  { label: '系统管理员A', value: 'admin_a' },
  { label: '系统管理员B', value: 'admin_b' },
  { label: '数据管理员C', value: 'data_admin_c' }
])
</script>

<style scoped>
@import url('https://cdn.jsdelivr.net/npm/font-awesome@4.7.0/css/font-awesome.min.css');
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap');

/* 基础样式 */
.data-manager-content {
  padding: 1.5rem;
  background-color: #f8fafc;
  height: 100%;
  overflow-y: auto;
  font-family: 'Inter', sans-serif;
}

/* 顶部操作区域 */
.top-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding: 1.5rem;
  background: white;
  border-radius: 0.75rem;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1);
  border: 1px solid #e5e7eb;
}

.actions-left {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #111827;
  margin: 0;
}

.page-subtitle {
  font-size: 0.875rem;
  color: #6b7280;
}

.actions-right {
  display: flex;
  gap: 0.75rem;
}

/* 统计区域 */
.stats-section {
  background: white;
  border-radius: 0.75rem;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1);
  border: 1px solid #e5e7eb;
  margin-bottom: 1.5rem;
  overflow: hidden;
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  background: #f8f9fa;
  border-bottom: 1px solid #e5e7eb;
}

.stats-title {
  font-size: 1rem;
  font-weight: 600;
  color: #374151;
  margin: 0;
  display: flex;
  align-items: center;
}

.stats-controls {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

/* 统计卡片 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1rem;
  padding: 1.5rem;
}

.stats-card {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 0.75rem;
  padding: 1.5rem;
  border: 1px solid #e5e7eb;
  transition: all 0.3s ease;
}

.stats-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stats-card-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1rem;
}

.stats-card-icon {
  width: 48px;
  height: 48px;
  border-radius: 0.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  color: white;
}

.cube-stats .stats-card-icon {
  background: linear-gradient(135deg, #165DFF, #4A90E2);
}

.raw-stats .stats-card-icon {
  background: linear-gradient(135deg, #36D399, #4ECDC4);
}

.vegetation-stats .stats-card-icon {
  background: linear-gradient(135deg, #7C3AED, #A855F7);
}

.timeseries-stats .stats-card-icon {
  background: linear-gradient(135deg, #FF9F43, #FFB74D);
}

.stats-card-title h4 {
  font-size: 1rem;
  font-weight: 600;
  color: #374151;
  margin: 0 0 0.25rem 0;
}

.stats-card-subtitle {
  font-size: 0.75rem;
  color: #6b7280;
  margin: 0;
}

.stats-card-content {
  margin-bottom: 1rem;
}

.stats-number {
  font-size: 2.5rem;
  font-weight: 700;
  color: #111827;
  line-height: 1;
  margin-bottom: 0.5rem;
}

.stats-trend {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  font-size: 0.75rem;
  color: #10b981;
  font-weight: 500;
}

.stats-trend i {
  font-size: 0.625rem;
}

.stats-card-details {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.stats-detail-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  padding: 0.5rem;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 0.375rem;
}

.stats-detail-label {
  font-size: 0.75rem;
  color: #6b7280;
  font-weight: 500;
  margin-bottom: 0.25rem;
}

.stats-detail-value {
  font-size: 1rem;
  font-weight: 600;
  color: #374151;
}

/* 图表区域 */
.stats-charts {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 1.5rem;
  padding: 1.5rem;
  border-top: 1px solid #e5e7eb;
}

.chart-container {
  background: #f8f9fa;
  border-radius: 0.5rem;
  padding: 1rem;
  border: 1px solid #e5e7eb;
}

.chart-header {
  margin-bottom: 1rem;
}

.chart-header h4 {
  font-size: 1rem;
  font-weight: 600;
  color: #374151;
  margin: 0;
}

.chart-content {
  position: relative;
  height: 300px;
}


/* 搜索区域 */
.search-section {
  background: white;
  border-radius: 0.75rem;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1);
  border: 1px solid #e5e7eb;
  margin-bottom: 1.5rem;
  overflow: hidden;
}

.search-header {
  padding: 1rem 1.5rem;
  background: #f8f9fa;
  border-bottom: 1px solid #e5e7eb;
}

.search-title {
  font-size: 1rem;
  font-weight: 600;
  color: #374151;
  margin: 0;
  display: flex;
  align-items: center;
}

.search-content {
  padding: 1.5rem;
}

.search-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.search-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.search-label {
  font-size: 0.875rem;
  font-weight: 500;
  color: #374151;
}

.search-input,
.search-select,
.search-date {
  width: 100%;
}

.search-actions {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.search-buttons {
  display: flex;
  gap: 0.75rem;
}

/* 数据表格区域 */
.data-table-section {
  background: white;
  border-radius: 0.75rem;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1);
  border: 1px solid #e5e7eb;
  overflow: hidden;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  background: #f8f9fa;
  border-bottom: 1px solid #e5e7eb;
}

.table-info {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.table-title {
  font-size: 1rem;
  font-weight: 600;
  color: #374151;
  margin: 0;
  display: flex;
  align-items: center;
}

.table-stats {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.875rem;
  color: #6b7280;
}

.stats-divider {
  color: #d1d5db;
}

.table-actions {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.table-content {
  padding: 1.5rem;
}

/* Tailwind 辅助类 */
.flex {
  display: flex;
}

.items-center {
  align-items: center;
}

.justify-between {
  justify-content: space-between;
}

.justify-end {
  justify-content: flex-end;
}

.gap-4 {
  gap: 1rem;
}

.gap-6 {
  gap: 1.5rem;
}

.mb-2 {
  margin-bottom: 0.5rem;
}

.mb-3 {
  margin-bottom: 0.75rem;
}

.mb-6 {
  margin-bottom: 1.5rem;
}

.mt-1 {
  margin-top: 0.25rem;
}

.mt-4 {
  margin-top: 1rem;
}

.mr-2 {
  margin-right: 0.5rem;
}

.mx-2 {
  margin-left: 0.5rem;
  margin-right: 0.5rem;
}

.p-4 {
  padding: 1rem;
}

.p-6 {
  padding: 1.5rem;
}

.text-sm {
  font-size: 0.875rem;
  line-height: 1.25rem;
}

.text-xs {
  font-size: 0.75rem;
  line-height: 1rem;
}

.text-lg {
  font-size: 1.125rem;
  line-height: 1.75rem;
}

.font-medium {
  font-weight: 500;
}

.font-semibold {
  font-weight: 600;
}

.text-gray-500 {
  color: #6b7280;
}

.text-gray-700 {
  color: #374151;
}

.text-gray-900 {
  color: #111827;
}

.text-primary {
  color: #165DFF;
}

.text-success {
  color: #10b981;
}

.text-danger {
  color: #ef4444;
}

.text-warning {
  color: #f59e0b;
}

.hover\:text-primary:hover {
  color: #165DFF;
}

.bg-white {
  background-color: #ffffff;
}

.bg-gray-50 {
  background-color: #f9fafb;
}

.rounded-xl {
  border-radius: 0.75rem;
}

.rounded-lg {
  border-radius: 0.5rem;
}

.shadow-sm {
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
}

.border {
  border-width: 1px;
}

.border-b {
  border-bottom-width: 1px;
}

.border-gray-100 {
  border-color: #f3f4f6;
}

.grid {
  display: grid;
}

.grid-cols-1 {
  grid-template-columns: repeat(1, minmax(0, 1fr));
}

.grid-cols-2 {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

@media (min-width: 768px) {
  .md\:grid-cols-2 {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (min-width: 1024px) {
  .lg\:grid-cols-4 {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

.block {
  display: block;
}

/* 立方体数据表格样式 */
.cube-data-table :deep(.el-table) {
  border-radius: 0.5rem;
  overflow: hidden;
}

.cube-data-table :deep(.el-table th) {
  font-size: 0.875rem !important;
  padding: 12px 8px !important;
  background: #f8f9fa !important;
  color: #495057 !important;
  font-weight: 600 !important;
  border-bottom: 2px solid #e5e7eb !important;
}

.cube-data-table :deep(.el-table td) {
  font-size: 0.875rem !important;
  padding: 10px 8px !important;
  border-bottom: 1px solid #f1f3f4 !important;
}

.cube-data-table :deep(.el-table tr:hover td) {
  background-color: #f8f9fa !important;
}

.cube-data-table :deep(.el-table__row--striped td) {
  background-color: #fafbfc !important;
}

.cube-data-table :deep(.el-table__row--striped:hover td) {
  background-color: #f1f3f4 !important;
}

/* 切片展开内容 */
.slice-expand-content {
  padding: 1rem 1.5rem;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 0.5rem;
  margin: 0.5rem;
}

.slice-expand-content h4 {
  font-size: 0.875rem;
  font-weight: 600;
  color: #495057;
  margin-bottom: 0.75rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid #dee2e6;
}

.slice-expand-content :deep(.el-table) {
  border-radius: 0.375rem;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1);
}

.slice-expand-content :deep(.el-table th) {
  background: #e9ecef !important;
  color: #495057 !important;
  font-weight: 600 !important;
  font-size: 0.75rem !important;
  padding: 8px 6px !important;
}

.slice-expand-content :deep(.el-table td) {
  font-size: 0.75rem !important;
  padding: 6px !important;
}

/* 导入对话框样式 */
.import-steps {
  margin-bottom: 20px;
}

.import-form {
  margin-top: 20px;
}

.import-tips {
  margin-top: 1rem;
}

.import-tips .el-alert {
  margin-bottom: 0;
}

.import-tips p {
  margin: 0.25rem 0;
  font-size: 0.875rem;
  line-height: 1.5;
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
  font-size: 12px;
  font-weight: 600;
  margin: 0 0 4px 0;
  border-bottom: 1px solid #eee;
  padding: 0 0 2px 0;
}

.parameters-section .item {
  margin: 0 0 2px 0;
  display: flex;
  justify-content: space-between;
  padding: 1px 0;
  font-size: 13px;
  line-height: 1.4;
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


/* 切片信息区域样式 */
.slice-info-section {
  margin: 0;
  padding: 4px;
  flex: 1;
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


/* 影像旋转区域样式 */
.image-rotation-section {
  margin: 0;
  padding: 2px 4px;
  border-top: 1px solid #eee;
}

.image-rotation-section h3 {
  font-size: 12px;
  font-weight: 600;
  margin: 2px 0 1px 0;
  border-bottom: 1px solid #eee;
  padding-bottom: 1px;
}

.image-rotation-container {
  display: flex;
  gap: 8px;
}

.rotation-area {
  flex: 1;
  height: 300px;
  position: relative;
}

.cube-container {
  width: 100%;
  height: 350px;
  position: relative;
  perspective-origin: center center;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}

.temporal-cube {
  width: 200px;
  height: 200px;
  position: relative;
  transform-style: preserve-3d;
  transition: transform 0.5s;
  cursor: grab;
}

.temporal-cube:active {
  cursor: grabbing;
}

.temporal-cube.tile-mode {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  width: 100%;
  height: auto;
}

.temporal-layer {
  position: absolute;
  width: 100%;
  height: 100%;
  border: 2px solid #409eff;
  background: white;
  cursor: pointer;
  transition: all 0.3s;
}

.temporal-cube.tile-mode .temporal-layer {
  position: relative;
  width: 80px;
  height: 80px;
  transform: none !important;
}

.layer-image {
  width: 100%;
  height: 80%;
  background-size: cover;
  background-position: center;
}

.layer-info {
  padding: 4px;
  font-size: 10px;
  text-align: center;
  background: rgba(255, 255, 255, 0.9);
}

.layer-time {
  font-weight: bold;
  color: #409eff;
}

.layer-label {
  color: #666;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.controls {
  position: absolute;
  bottom: 2px;
  left: 0;
  right: 0;
  text-align: center;
  z-index: 100;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
}

.controls .el-button {
  margin: 0 2px;
  font-size: 10px;
  padding: 2px 6px;
  height: 18px;
}

.layer-indicator {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  color: #333;
}

.selected-image-area {
  flex: 1;
  height: 300px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 1px solid #eee;
  border-radius: 4px;
}

.selected-image-area h4 {
  margin: 0 0 4px 0;
  font-size: 12px;
  color: #666;
}

.selected-image-display {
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

.no-image-selected {
  text-align: center;
  color: #999;
}

.debug-info {
  text-align: center;
  padding: 20px;
  color: #999;
}

/* 表单标签样式 */
label {
  display: block;
  font-size: 0.875rem;
  font-weight: 500;
  color: #374151;
  margin-bottom: 0.5rem;
}

/* 图标样式 */
.fa {
  display: inline-block;
  font: normal normal normal 14px/1 FontAwesome;
  font-size: inherit;
  text-rendering: auto;
  -webkit-font-smoothing: antialiased;
}

.fa-chevron-right:before {
  content: "\f054";
}

.fa-upload:before {
  content: "\f093";
}

.fa-download:before {
  content: "\f019";
}

.fa-search:before {
  content: "\f002";
}

.fa-cube:before {
  content: "\f1b2";
}

.fa-eye:before {
  content: "\f06e";
}

.fa-export:before {
  content: "\f1c0";
}

.fa-trash:before {
  content: "\f1f8";
}

.fa-folder-open:before {
  content: "\f07c";
}

.fa-database:before {
  content: "\f1c0";
}

.fa-refresh:before {
  content: "\f021";
}

.fa-table:before {
  content: "\f0ce";
}

.fa-filter:before {
  content: "\f0b0";
}

.fa-bar-chart:before {
  content: "\f080";
}

.fa-leaf:before {
  content: "\f06c";
}

.fa-line-chart:before {
  content: "\f201";
}

.fa-arrow-up:before {
  content: "\f062";
}

/* 响应式设计 */
@media (max-width: 768px) {
  .data-manager-content {
    padding: 1rem;
  }
  
  .top-actions {
    flex-direction: column;
    gap: 1rem;
    align-items: stretch;
  }
  
  .actions-left {
    text-align: center;
  }
  
  .actions-right {
    justify-content: center;
  }
  
  .search-grid {
    grid-template-columns: 1fr;
  }
  
  .modal-top-section {
    flex-direction: column;
    gap: 1rem;
  }
  
  .image-rotation-container {
    flex-direction: column;
    gap: 1rem;
  }
  
  .rotation-area,
  .selected-image-area {
    min-height: 300px;
  }
  
  .table-header {
    flex-direction: column;
    gap: 1rem;
    align-items: stretch;
  }
  
  .table-info {
    text-align: center;
  }
  
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .stats-charts {
    grid-template-columns: 1fr;
  }
  
  .stats-header {
    flex-direction: column;
    gap: 1rem;
    align-items: stretch;
  }
  
  .stats-controls {
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .search-buttons {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .search-buttons .el-button {
    width: 100%;
  }
  
  .actions-right {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .actions-right .el-button {
    width: 100%;
  }
}

/* 动画效果 */
.top-actions,
.search-section,
.data-table-section {
  animation: fadeInUp 0.6s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 悬停效果 */
.search-item:hover .search-label {
  color: #165DFF;
  transition: color 0.3s ease;
}

.table-actions .el-checkbox:hover {
  transform: scale(1.05);
  transition: transform 0.2s ease;
}

/* 加载状态 */
.loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  border-radius: 0.5rem;
}

/* 空状态样式 */
.empty-state {
  text-align: center;
  padding: 3rem 1rem;
  color: #6b7280;
}

.empty-state i {
  font-size: 3rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.empty-state h3 {
  font-size: 1.125rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  color: #374151;
}

.empty-state p {
  font-size: 0.875rem;
  margin: 0;
}

/* 上传组件样式 */
.upload-container {
  width: 100%;
}

.upload-container :deep(.el-upload) {
  width: 100%;
}

.upload-container :deep(.el-upload-dragger) {
  width: 100%;
}

/* 扫描结果样式 */
.scan-result {
  margin-top: 16px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  overflow: hidden;
}

.scan-result-header {
  padding: 12px 16px;
  background: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
  font-weight: 600;
  font-size: 14px;
  color: #374151;
}

.scan-result-list {
  max-height: 200px;
  overflow-y: auto;
}

.scan-result-item {
  padding: 8px 16px;
  display: flex;
  align-items: center;
  font-size: 13px;
  color: #6b7280;
  border-bottom: 1px solid #f3f4f6;
}

.scan-result-item:last-child {
  border-bottom: none;
}

.scan-result-item i {
  margin-right: 8px;
  color: #9ca3af;
}

.scan-result-item .fa-folder {
  color: #f59e0b;
}

.scan-result-item .fa-file {
  color: #6b7280;
}
</style>

