<template>
  <div class="module-management-container">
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
      <el-tabs v-model="activeTab" class="module-tabs">
        <!-- 注册新模块 -->
        <el-tab-pane label="注册新模块" name="register">
          <div class="register-panel">
            <el-form :model="moduleForm" :rules="moduleRules" ref="moduleForm" label-width="140px">
              <el-card class="form-card">
                <div slot="header" class="card-header">
                  <i class="fas fa-info-circle"></i>
                  <span>基本信息</span>
                </div>
                
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="模块名称" prop="moduleName">
                    <el-input v-model="moduleForm.moduleName" placeholder="请输入模块名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="模块ID" prop="moduleId">
                      <el-input 
                        v-model="moduleForm.moduleId" 
                        placeholder="最多6个字符，如：MOD001"
                        maxlength="6"
                        show-word-limit
                      >
                        <template slot="prepend">
                          <i class="el-icon-warning" style="color: #E6A23C;"></i>
                        </template>
                      </el-input>
                      <div style="color: #909399; font-size: 12px; margin-top: 5px;">
                        <i class="el-icon-info"></i> 
                        模块ID最多6个字符，建议使用字母数字组合，如：MOD001、GF01、CAL_01
                      </div>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="版本号" prop="version">
                      <el-input v-model="moduleForm.version" placeholder="如：1.0.0" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="模块类型" prop="moduleType">
                      <el-select v-model="moduleForm.moduleType" placeholder="请选择">
                        <el-option label="预处理模块" value="preprocessing" />
                        <el-option label="辐射定标模块" value="radiometric_calibration" />
                        <el-option label="几何校正模块" value="geometric_correction" />
                        <el-option label="大气校正模块" value="atmospheric_correction" />
                        <el-option label="图像融合模块" value="image_fusion" />
                        <el-option label="产品生成模块" value="product_generation" />
                        <el-option label="质量检查模块" value="quality_check" />
                        <el-option label="数据转换模块" value="data_conversion" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="处理级别" prop="processLevel">
                      <el-select v-model="moduleForm.processLevel" placeholder="请选择">
                        <el-option label="L0→L1A" value="L0-L1A" />
                        <el-option label="L1A→L1B" value="L1A-L1B" />
                        <el-option label="L1B→L2A" value="L1B-L2A" />
                        <el-option label="L2A→L2B" value="L2A-L2B" />
                        <el-option label="L2B→L3" value="L2B-L3" />
                        <el-option label="自定义" value="custom" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="执行模式" prop="executionMode">
                      <el-select v-model="moduleForm.executionMode" placeholder="请选择">
                        <el-option label="单线程" value="single" />
                        <el-option label="多线程" value="multi" />
                        <el-option label="分布式" value="distributed" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-form-item label="模块描述" prop="description">
                <el-input 
                  v-model="moduleForm.description" 
                  type="textarea" 
                  :rows="3" 
                    placeholder="请输入模块功能描述"
                />
              </el-form-item>
              </el-card>

              <el-card class="form-card">
                <div slot="header" class="card-header">
                  <i class="fas fa-cube"></i>
                  <span>JAR包配置</span>
                </div>

                <el-form-item label="JAR包上传" prop="jarFile">
                  <el-upload
                    class="jar-uploader"
                    :action="uploadUrl"
                    :on-success="handleJarUploadSuccess"
                    :on-error="handleJarUploadError"
                    :before-upload="beforeJarUpload"
                    :file-list="jarFileList"
                    accept=".jar"
                    :limit="1"
                  >
                    <el-button size="small" type="primary">
                      <i class="fas fa-upload"></i> 选择JAR文件
                    </el-button>
                    <div slot="tip" class="upload-tip">
                      只能上传JAR文件，且不超过100MB
                    </div>
                  </el-upload>
              </el-form-item>
              
                <el-form-item label="主类名" prop="mainClass">
                  <el-input 
                    v-model="moduleForm.mainClass" 
                    placeholder="如：com.satellite.processing.RadiometricCalibration"
                  />
              </el-form-item>
              
              <el-form-item label="配置文件路径" prop="configPath">
                <el-input 
                    v-model="moduleForm.configPath" 
                    placeholder="可选，如：/config/module_config.xml"
                />
              </el-form-item>
              
                <el-form-item label="依赖库" prop="dependencies">
                <el-input 
                    v-model="moduleForm.dependencies" 
                  type="textarea" 
                  :rows="2" 
                    placeholder="可选，多个依赖用逗号分隔，如：gdal-3.0.jar,opencv-4.5.jar"
                />
              </el-form-item>
              </el-card>

              <el-card class="form-card">
                <div slot="header" class="card-header">
                  <i class="fas fa-cogs"></i>
                  <span>参数配置</span>
                </div>

                <el-form-item label="输入参数">
                  <div class="param-list">
                    <div v-for="(param, index) in moduleForm.inputParams" :key="'input-'+index" class="param-item">
                      <el-input v-model="param.name" placeholder="参数名" style="width: 30%;" />
                      <el-select v-model="param.type" placeholder="类型" style="width: 20%; margin-left: 10px;">
                        <el-option label="String" value="string" />
                        <el-option label="Integer" value="int" />
                        <el-option label="Float" value="float" />
                        <el-option label="Boolean" value="boolean" />
                        <el-option label="File" value="file" />
                      </el-select>
                      <el-input v-model="param.defaultValue" placeholder="默认值" style="width: 30%; margin-left: 10px;" />
                      <el-button @click="removeInputParam(index)" type="danger" icon="el-icon-delete" circle size="mini" style="margin-left: 10px;" />
                    </div>
                    <el-button @click="addInputParam" type="primary" size="small" icon="el-icon-plus">添加输入参数</el-button>
                  </div>
                </el-form-item>

                <el-form-item label="输出参数">
                  <div class="param-list">
                    <div v-for="(param, index) in moduleForm.outputParams" :key="'output-'+index" class="param-item">
                      <el-input v-model="param.name" placeholder="参数名" style="width: 30%;" />
                      <el-select v-model="param.type" placeholder="类型" style="width: 20%; margin-left: 10px;">
                        <el-option label="String" value="string" />
                        <el-option label="File" value="file" />
                        <el-option label="Directory" value="directory" />
                      </el-select>
                      <el-input v-model="param.description" placeholder="描述" style="width: 35%; margin-left: 10px;" />
                      <el-button @click="removeOutputParam(index)" type="danger" icon="el-icon-delete" circle size="mini" style="margin-left: 10px;" />
                    </div>
                    <el-button @click="addOutputParam" type="primary" size="small" icon="el-icon-plus">添加输出参数</el-button>
                  </div>
                </el-form-item>
              </el-card>

              <el-card class="form-card">
                <div slot="header" class="card-header">
                  <i class="fas fa-satellite"></i>
                  <span>支持范围</span>
                </div>

                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item label="支持卫星" prop="supportedSatellites">
                      <el-select v-model="moduleForm.supportedSatellites" multiple placeholder="请选择">
                        <el-option label="GF-1" value="GF01" />
                        <el-option label="GF-2" value="GF02" />
                        <el-option label="GF-3" value="GF03" />
                        <el-option label="GF-4" value="GF04" />
                        <el-option label="GF-5" value="GF05" />
                        <el-option label="GF-6" value="GF06" />
                        <el-option label="GF-7" value="GF07" />
                      </el-select>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="支持传感器" prop="supportedSensors">
                      <el-select v-model="moduleForm.supportedSensors" multiple placeholder="请选择">
                        <el-option label="全色相机" value="PAN" />
                        <el-option label="多光谱相机" value="MS" />
                        <el-option label="高光谱相机" value="HS" />
                        <el-option label="红外相机" value="IR" />
                        <el-option label="SAR" value="SAR" />
                      </el-select>
                    </el-form-item>
                  </el-col>
                </el-row>
              </el-card>

              <div class="form-actions">
                <el-button type="primary" @click="submitModule" size="large">
                  <i class="fas fa-check"></i> {{ isEditMode ? '更新模块' : '注册模块' }}
                </el-button>
                <el-button @click="testModule" size="large">
                  <i class="fas fa-play"></i> 测试模块
                </el-button>
                <el-button @click="resetForm" size="large">
                  <i class="fas fa-undo"></i> 重置
                </el-button>
              </div>
            </el-form>
          </div>
        </el-tab-pane>

        <!-- 已注册模块 -->
        <el-tab-pane label="已注册模块" name="list">
          <div class="list-panel">
            <!-- 筛选条件 -->
            <el-card class="filter-card">
              <el-form :inline="true" :model="filterForm" class="filter-form">
                <el-form-item label="模块名称">
                  <el-input v-model="filterForm.name" placeholder="请输入" clearable />
                </el-form-item>
                <el-form-item label="模块类型">
                  <el-select v-model="filterForm.type" placeholder="请选择" clearable>
                    <el-option label="全部" value="" />
                    <el-option label="预处理" value="preprocessing" />
                    <el-option label="辐射定标" value="radiometric_calibration" />
                    <el-option label="几何校正" value="geometric_correction" />
                    <el-option label="产品生成" value="product_generation" />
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
                  <el-button type="primary" @click="loadModules">
                    <i class="fas fa-search"></i> 查询
                  </el-button>
                  <el-button @click="resetFilter">
                    <i class="fas fa-redo"></i> 重置
                  </el-button>
                </el-form-item>
              </el-form>
            </el-card>
            
            <!-- 模块列表 -->
            <el-card class="table-card">
              <el-table 
                :data="filteredModules" 
                v-loading="loading"
                stripe
                border
                style="width: 100%"
              >
                <el-table-column type="index" label="序号" width="60" align="center" />
                <el-table-column prop="moduleId" label="模块ID" min-width="120" />
                <el-table-column prop="moduleName" label="模块名称" min-width="150" />
                <el-table-column prop="version" label="版本" min-width="100" />
                <el-table-column prop="moduleType" label="类型" min-width="120">
                  <template slot-scope="scope">
                    <el-tag :type="getModuleTypeColor(scope.row.moduleType)" size="small">
                      {{ getModuleTypeText(scope.row.moduleType) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="processLevel" label="处理级别" min-width="120" />
                <el-table-column prop="supportedSatellites" label="支持卫星" min-width="150">
                  <template slot-scope="scope">
                    <el-tag 
                      v-for="sat in scope.row.supportedSatellites.slice(0, 2)" 
                      :key="sat"
                      size="mini" 
                      style="margin-right: 5px;"
                    >
                      {{ sat }}
                    </el-tag>
                    <span v-if="scope.row.supportedSatellites.length > 2">...</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" min-width="100" align="center">
                  <template slot-scope="scope">
                    <el-switch
                      v-model="scope.row.status"
                      active-value="active"
                      inactive-value="inactive"
                      active-color="#13ce66"
                      @change="handleStatusChange(scope.row)"
                    />
                  </template>
                </el-table-column>
                <el-table-column prop="registerDate" label="注册时间" min-width="160" />
                <el-table-column label="操作" min-width="280">
                  <template slot-scope="scope">
                    <el-button size="mini" type="primary" @click="viewModule(scope.row)">
                      详情
                    </el-button>
                    <el-button size="mini" type="success" @click="editModule(scope.row)">
                      编辑
                    </el-button>
                    <el-button size="mini" type="warning" @click="testModuleById(scope.row)">
                      测试
                    </el-button>
                    <el-button size="mini" type="danger" @click="deleteModule(scope.row)">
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
                  :total="totalModules"
                  layout="total, sizes, prev, pager, next, jumper"
                />
            </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
        </div>

    <!-- 模块详情对话框 -->
    <el-dialog
      title="模块详情"
      :visible.sync="detailDialogVisible"
      width="70%"
      :before-close="handleDetailClose"
    >
      <div v-if="selectedModule" class="module-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="模块ID">{{ selectedModule.moduleId }}</el-descriptions-item>
          <el-descriptions-item label="模块名称">{{ selectedModule.moduleName }}</el-descriptions-item>
          <el-descriptions-item label="版本">{{ selectedModule.version }}</el-descriptions-item>
          <el-descriptions-item label="模块类型">{{ getModuleTypeText(selectedModule.moduleType) }}</el-descriptions-item>
          <el-descriptions-item label="处理级别">{{ selectedModule.processLevel }}</el-descriptions-item>
          <el-descriptions-item label="执行模式">{{ selectedModule.executionMode }}</el-descriptions-item>
          <el-descriptions-item label="主类名" :span="2">{{ selectedModule.mainClass }}</el-descriptions-item>
          <el-descriptions-item label="JAR包路径" :span="2">{{ selectedModule.jarPath }}</el-descriptions-item>
          <el-descriptions-item label="配置文件路径" :span="2">{{ selectedModule.configPath }}</el-descriptions-item>
          <el-descriptions-item label="模块描述" :span="2">{{ selectedModule.description }}</el-descriptions-item>
        </el-descriptions>

        <h3 style="margin-top: 20px;">输入参数</h3>
        <el-table :data="selectedModule.inputParams" border size="small">
          <el-table-column prop="name" label="参数名" />
          <el-table-column prop="type" label="类型" />
          <el-table-column prop="defaultValue" label="默认值" />
        </el-table>

        <h3 style="margin-top: 20px;">输出参数</h3>
        <el-table :data="selectedModule.outputParams" border size="small">
          <el-table-column prop="name" label="参数名" />
          <el-table-column prop="type" label="类型" />
          <el-table-column prop="description" label="描述" />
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
  name: 'ModuleRegistration',
  data() {
    return {
      activeTab: 'register',
      loading: false,
      uploadUrl: '/dev-api/modules/upload-jar',
      
      moduleForm: {
        moduleName: '',
        moduleId: '',
        version: '',
        moduleType: '',
        processLevel: '',
        executionMode: 'single',
        description: '',
        jarFile: null,
        mainClass: '',
        configPath: '',
        dependencies: '',
        inputParams: [],
        outputParams: [],
        supportedSatellites: [],
        supportedSensors: []
      },
      
      moduleRules: {
        moduleName: [{ required: true, message: '请输入模块名称', trigger: 'blur' }],
        moduleId: [
          { required: true, message: '请输入模块ID', trigger: 'blur' },
          { 
            min: 1, 
            max: 6, 
            message: '模块ID长度不能超过6个字符', 
            trigger: 'blur' 
          },
          {
            pattern: /^[A-Za-z0-9_-]+$/,
            message: '模块ID只能包含字母、数字、下划线和横线',
            trigger: 'blur'
          }
        ],
        version: [{ required: true, message: '请输入版本号', trigger: 'blur' }],
        moduleType: [{ required: true, message: '请选择模块类型', trigger: 'change' }],
        mainClass: [{ required: true, message: '请输入主类名', trigger: 'blur' }]
      },
      
      jarFileList: [],
      uploadHeaders: {
        // 如果需要token，可以从store或localStorage获取
      },
      
      filterForm: {
        name: '',
        type: '',
        status: ''
      },
      
      modules: [],
      currentPage: 1,
      pageSize: 20,
      totalModules: 0,
      
      detailDialogVisible: false,
      selectedModule: null,
      isEditMode: false // 标记是否为编辑模式
    }
  },
  
  computed: {
    filteredModules() {
      return this.modules
    }
  },
  
  mounted() {
    this.loadModules()
  },
  
  methods: {
    
    // JAR包上传
    beforeJarUpload(file) {
      const isJar = file.name.endsWith('.jar')
      const isLt100M = file.size / 1024 / 1024 < 100
      
      if (!isJar) {
        this.$message.error('只能上传JAR文件!')
        return false
      }
      if (!isLt100M) {
        this.$message.error('JAR文件大小不能超过100MB!')
        return false
      }
      return true
    },
    
    handleJarUploadSuccess(response, file) {
      // 注意：el-upload组件的success回调中，response可能是嵌套的
      const res = response.data || response
      
      if (res.code === 200) {
        this.$message.success('JAR文件上传成功')
        // 处理不同的响应格式
        const jarPath = res.data?.path || res.data?.jarPath || res.path || res.jarPath
        if (jarPath) {
          this.moduleForm.jarPath = jarPath
          this.moduleForm.jarFile = jarPath
        } else {
          console.warn('JAR上传成功但未返回路径:', res)
        }
      } else {
        this.$message.error('JAR文件上传失败：' + (res.message || res.msg || '未知错误'))
      }
    },
    
    handleJarUploadError() {
      this.$message.error('JAR文件上传失败')
    },
    
    // 参数管理
    addInputParam() {
      this.moduleForm.inputParams.push({ name: '', type: 'string', defaultValue: '' })
    },
    
    removeInputParam(index) {
      this.moduleForm.inputParams.splice(index, 1)
    },
    
    addOutputParam() {
      this.moduleForm.outputParams.push({ name: '', type: 'file', description: '' })
    },
    
    removeOutputParam(index) {
      this.moduleForm.outputParams.splice(index, 1)
    },
    
    // 提交模块 - 连接真实API
    async submitModule() {
      this.$refs.moduleForm.validate(async (valid) => {
        if (valid) {
          try {
            // 如果没有上传JAR包但填写了jarPath，也可以提交
            const moduleData = {
              ...this.moduleForm,
              jarPath: this.moduleForm.jarPath || this.moduleForm.jarFile
            }

            let response
            if (this.isEditMode) {
              // 编辑模式：调用更新API
              response = await request.put(`/modules/${this.moduleForm.moduleId}`, moduleData)
              if (response.data.code === 200) {
                this.$message.success('模块更新成功!')
              }
            } else {
              // 新增模式：调用注册API
              response = await request.post('/modules/register', moduleData)
              if (response.data.code === 200) {
                this.$message.success('模块注册成功!')
              }
            }

            if (response.data.code === 200) {
              this.resetForm()
              this.activeTab = 'list'
              await this.loadModules()
            } else {
              // 友好化错误提示
              let errorMsg = response.data.message || response.data.msg || ''
              if (errorMsg.includes('值太长') || errorMsg.includes('too long')) {
                errorMsg = '模块ID超过长度限制！请使用不超过6个字符的ID，如：MOD001、GF01'
              } else if (errorMsg.includes('已存在') || errorMsg.includes('duplicate')) {
                errorMsg = '模块ID已存在，请使用其他ID'
              } else if (!errorMsg) {
                errorMsg = this.isEditMode ? '模块更新失败' : '模块注册失败'
              }
              this.$message.error(errorMsg)
            }
          } catch (error) {
            console.error('模块保存失败:', error)
            // 友好化网络错误提示
            let errorMsg = error.message || '网络错误'
            if (error.response?.data?.message) {
              const backendMsg = error.response.data.message
              if (backendMsg.includes('值太长') || backendMsg.includes('too long')) {
                errorMsg = '模块ID超过长度限制！请使用不超过6个字符的ID'
              } else if (backendMsg.includes('已存在') || backendMsg.includes('duplicate')) {
                errorMsg = '模块ID已存在，请使用其他ID'
              } else {
                errorMsg = backendMsg
              }
            }
            this.$message.error((this.isEditMode ? '模块更新' : '模块注册') + '失败：' + errorMsg)
          }
        }
      })
    },
    
    // 测试模块 - 连接真实API
    async testModule() {
      if (!this.moduleForm.moduleId) {
        this.$message.warning('请先填写模块ID')
        return
      }

      this.$message.info('开始测试模块...')
      try {
        const response = await request.post('/modules/test', { moduleId: this.moduleForm.moduleId })

        if (response.data.code === 200) {
          const result = response.data.data
          this.$message.success(result.message || '模块测试通过')
        } else {
          this.$message.error(response.data.message || '模块测试失败')
        }
      } catch (error) {
        console.error('模块测试失败:', error)
        this.$message.error('模块测试失败：' + (error.message || '网络错误'))
      }
    },
    
    // 重置表单
    resetForm() {
      this.$refs.moduleForm.resetFields()
      this.moduleForm = {
        moduleName: '',
        moduleId: '',
        version: '',
        moduleType: '',
        processLevel: '',
        executionMode: 'single',
        description: '',
        jarFile: null,
        jarPath: '',
        mainClass: '',
        configPath: '',
        dependencies: '',
        inputParams: [],
        outputParams: [],
        supportedSatellites: [],
        supportedSensors: []
      }
      this.jarFileList = []
      this.isEditMode = false
    },
    
    // 加载模块列表 - 连接真实API
    async loadModules() {
      this.loading = true
      try {
        const params = {
          name: this.filterForm.name || undefined,
          type: this.filterForm.type || undefined,
          status: this.filterForm.status || undefined,
          page: this.currentPage,
          pageSize: this.pageSize
        }

        // 增加类型转换，防止type为字符串导致后端SQL出错（如postgresql numeric与varchar不兼容）
        if (params.type !== undefined && params.type !== '') {
          params.type = Number(params.type)
        }

        // 移除undefined参数
        Object.keys(params).forEach(key => params[key] === undefined && delete params[key])

        console.log('请求模块列表，参数:', params)
        const response = await request.get('/modules/list', { params })
        console.log('模块列表响应:', response.data)

        if (response.data && response.data.code === 200) {
          const result = response.data.data || {}
          this.modules = result.data || []
          this.totalModules = result.total || 0
          if (this.modules.length === 0) {
            this.$message.info('暂无模块数据')
          }
        } else {
          const errorMsg = response.data?.message || response.data?.msg || '加载模块列表失败'
          this.$message.error(errorMsg)
          this.modules = []
          this.totalModules = 0
        }
      } catch (error) {
        console.error('加载模块列表失败:', error)
        console.error('错误详情:', {
          message: error.message,
          response: error.response?.data,
          status: error.response?.status,
          config: error.config
        })
        const errorMsg = error.response?.data?.message || error.message || '网络错误，请检查后端服务是否启动'
        this.$message.error('加载模块列表失败：' + errorMsg)
        this.modules = []
        this.totalModules = 0
      } finally {
        this.loading = false
      }
    },
    
    // 重置筛选
    resetFilter() {
      this.filterForm = { name: '', type: '', status: '' }
      this.loadModules()
    },
    
    // 状态切换 - 连接真实API
    async handleStatusChange(row) {
      try {
        const response = await request.post('/modules/status', {
          moduleId: row.moduleId,
          status: row.status
        })

        if (response.data.code === 200) {
          this.$message.success(`模块${row.status === 'active' ? '启用' : '停用'}成功`)
        } else {
          // 如果失败，恢复原状态
          row.status = row.status === 'active' ? 'inactive' : 'active'
          this.$message.error(response.data.message || '状态更新失败')
        }
      } catch (error) {
        // 如果失败，恢复原状态
        row.status = row.status === 'active' ? 'inactive' : 'active'
        console.error('更新模块状态失败:', error)
        this.$message.error('更新模块状态失败：' + (error.message || '网络错误'))
      }
    },
    
    // 查看详情 - 从后端获取完整详情
    async viewModule(row) {
      try {
        const response = await request.get(`/modules/${row.moduleId}`)

        if (response.data.code === 200) {
          this.selectedModule = response.data.data
          this.detailDialogVisible = true
        } else {
          // 如果获取失败，使用列表中的数据
          this.selectedModule = row
          this.detailDialogVisible = true
          this.$message.warning('获取完整详情失败，显示基本信息')
        }
      } catch (error) {
        console.error('获取模块详情失败:', error)
        // 如果获取失败，使用列表中的数据
        this.selectedModule = row
        this.detailDialogVisible = true
      }
    },
    
    // 编辑模块 - 从后端获取完整数据
    async editModule(row) {
      try {
        const response = await request.get(`/modules/${row.moduleId}`)

        if (response.data.code === 200) {
          const moduleData = response.data.data
          this.moduleForm = {
            moduleId: moduleData.moduleId,
            moduleName: moduleData.moduleName,
            version: moduleData.version || '',
            moduleType: moduleData.moduleType || '',
            processLevel: moduleData.processLevel || '',
            executionMode: moduleData.executionMode || 'single',
            description: moduleData.description || '',
            jarFile: moduleData.jarPath,
            jarPath: moduleData.jarPath || '',
            mainClass: moduleData.mainClass || '',
            configPath: moduleData.configPath || '',
            dependencies: moduleData.dependencies || '',
            inputParams: Array.isArray(moduleData.inputParams) ? moduleData.inputParams : [],
            outputParams: Array.isArray(moduleData.outputParams) ? moduleData.outputParams : [],
            supportedSatellites: Array.isArray(moduleData.supportedSatellites) ? moduleData.supportedSatellites : [],
            supportedSensors: Array.isArray(moduleData.supportedSensors) ? moduleData.supportedSensors : []
          }
          this.isEditMode = true
          this.activeTab = 'register'
        } else {
          this.$message.error('获取模块数据失败')
        }
      } catch (error) {
        console.error('获取模块数据失败:', error)
        this.$message.error('获取模块数据失败：' + (error.message || '网络错误'))
      }
    },
    
    // 测试模块 - 连接真实API
    async testModuleById(row) {
      this.$message.info(`开始测试模块: ${row.moduleName}`)
      try {
        const response = await request.post('/modules/test', { moduleId: row.moduleId })

        if (response.data.code === 200) {
          const result = response.data.data
          this.$message.success(result.message || '模块测试通过')
        } else {
          this.$message.error(response.data.message || '模块测试失败')
        }
      } catch (error) {
        console.error('模块测试失败:', error)
        this.$message.error('模块测试失败：' + (error.message || '网络错误'))
      }
    },
    
    // 删除模块 - 连接真实API
    deleteModule(row) {
      this.$confirm(`确定要删除模块"${row.moduleName}"吗？`, '确认删除', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await request.delete(`/modules/${row.moduleId}`)

          if (response.data.code === 200) {
            this.$message.success('删除成功!')
            await this.loadModules()
          } else {
            this.$message.error(response.data.message || '删除失败')
          }
        } catch (error) {
          console.error('删除模块失败:', error)
          this.$message.error('删除模块失败：' + (error.message || '网络错误'))
        }
      }).catch(() => {
        // 用户取消删除
      })
    },
    
    // 分页
    handleSizeChange(val) {
      this.pageSize = val
      this.loadModules()
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadModules()
    },
    
    // 关闭对话框
    handleDetailClose(done) {
      done()
    },
    
    // 工具方法
    getModuleTypeText(type) {
      const map = {
        'preprocessing': '预处理',
        'radiometric_calibration': '辐射定标',
        'geometric_correction': '几何校正',
        'atmospheric_correction': '大气校正',
        'image_fusion': '图像融合',
        'product_generation': '产品生成',
        'quality_check': '质量检查',
        'data_conversion': '数据转换'
      }
      return map[type] || type
    },
    
    getModuleTypeColor(type) {
      const map = {
        'preprocessing': 'primary',
        'radiometric_calibration': 'success',
        'geometric_correction': 'warning',
        'product_generation': 'danger'
      }
      return map[type] || 'info'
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
/* 整体容器 */
.module-management-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f3f4f6;
}

/* 顶部导航栏 - 复用样式 */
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
.module-tabs {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

/* 表单卡片 */
.form-card {
  margin-bottom: 20px;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.card-header i {
  margin-right: 8px;
  color: #2563eb;
}

/* 参数列表 */
.param-list {
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  padding: 16px;
  background: #f9fafb;
}

.param-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

/* JAR上传 */
.jar-uploader {
  width: 100%;
}

.upload-tip {
  color: #6b7280;
  font-size: 12px;
  margin-top: 8px;
}

/* 表单操作 */
.form-actions {
  text-align: center;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #e5e7eb;
}

/* 筛选卡片 */
.filter-card {
  margin-bottom: 20px;
}

.filter-form {
  margin: 0;
}

/* 表格卡片 */
.table-card {
  margin-top: 20px;
}

/* 分页 */
.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 模块详情 */
.module-detail h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 12px;
}
</style>
