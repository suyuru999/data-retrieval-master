<template>
  <div class="satellite-management-container">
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
      <!-- 字典管理选项卡 -->
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <!-- 卫星管理（合并卫星、载荷、数据级别） -->
        <el-tab-pane label="卫星管理" name="satellite">
          <div class="dict-panel">
            <!-- 卫星类型 -->
            <div class="section-header">
              <h3><i class="el-icon-s-platform"></i> 卫星类型</h3>
              <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd('satellite')">新增卫星</el-button>
            </div>
            <el-table :data="satelliteList" border stripe v-loading="loading" class="section-table">
              <el-table-column prop="dictSort" label="排序" width="80" align="center" />
              <el-table-column prop="dictLabel" label="卫星名称" />
              <el-table-column prop="dictValue" label="卫星代码" />
              <el-table-column prop="remark" label="备注" />
              <el-table-column label="状态" width="100" align="center">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">
                    {{ scope.row.status === '0' ? '启用' : '停用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" align="center">
                <template slot-scope="scope">
                  <el-button size="mini" @click="handleEdit(scope.row, 'satellite')">编辑</el-button>
                  <el-button size="mini" type="danger" @click="handleDelete(scope.row, 'satellite')">删除</el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 载荷类型 -->
            <div class="section-header">
              <h3><i class="el-icon-s-cooperation"></i> 载荷类型</h3>
              <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd('payload')">新增载荷</el-button>
            </div>
            <el-table :data="payloadList" border stripe v-loading="loading" class="section-table">
              <el-table-column prop="dictSort" label="排序" width="80" align="center" />
              <el-table-column prop="dictLabel" label="载荷名称" />
              <el-table-column prop="dictValue" label="载荷代码" />
              <el-table-column prop="remark" label="备注" />
              <el-table-column label="状态" width="100" align="center">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">
                    {{ scope.row.status === '0' ? '启用' : '停用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" align="center">
                <template slot-scope="scope">
                  <el-button size="mini" @click="handleEdit(scope.row, 'payload')">编辑</el-button>
                  <el-button size="mini" type="danger" @click="handleDelete(scope.row, 'payload')">删除</el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 数据级别 -->
            <div class="section-header">
              <h3><i class="el-icon-s-data"></i> 数据级别</h3>
              <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd('level')">新增级别</el-button>
            </div>
            <el-table :data="levelList" border stripe v-loading="loading" class="section-table">
              <el-table-column prop="dictSort" label="排序" width="80" align="center" />
              <el-table-column prop="dictLabel" label="级别名称" />
              <el-table-column prop="dictValue" label="级别代码" />
              <el-table-column prop="remark" label="备注" />
              <el-table-column label="状态" width="100" align="center">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">
                    {{ scope.row.status === '0' ? '启用' : '停用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" align="center">
                <template slot-scope="scope">
                  <el-button size="mini" @click="handleEdit(scope.row, 'level')">编辑</el-button>
                  <el-button size="mini" type="danger" @click="handleDelete(scope.row, 'level')">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 接收站字典 -->
        <el-tab-pane label="接收站管理" name="station">
          <div class="dict-panel">
            <div class="panel-header">
              <h3>接收站类型字典</h3>
              <el-button type="primary" icon="el-icon-plus" @click="handleAdd('station')">新增</el-button>
            </div>
            <el-table :data="stationList" border stripe v-loading="loading">
              <el-table-column prop="dictSort" label="排序" width="80" align="center" />
              <el-table-column prop="dictLabel" label="接收站名称" />
              <el-table-column prop="dictValue" label="接收站代码" />
              <el-table-column prop="remark" label="备注" />
              <el-table-column label="状态" width="100" align="center">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">
                    {{ scope.row.status === '0' ? '启用' : '停用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" align="center">
                <template slot-scope="scope">
                  <el-button size="mini" @click="handleEdit(scope.row, 'station')">编辑</el-button>
                  <el-button size="mini" type="danger" @click="handleDelete(scope.row, 'station')">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>

      <!-- 编辑对话框 -->
      <el-dialog 
        :title="dialogTitle" 
        :visible.sync="dialogVisible" 
        width="500px"
        @close="resetForm"
      >
        <el-form :model="dictForm" :rules="formRules" ref="dictForm" label-width="100px">
          <el-form-item label="字典标签" prop="dictLabel">
            <el-input v-model="dictForm.dictLabel" placeholder="请输入字典标签" />
          </el-form-item>
          <el-form-item label="字典键值" prop="dictValue">
            <el-input v-model="dictForm.dictValue" placeholder="请输入字典键值" />
          </el-form-item>
          <el-form-item label="排序" prop="dictSort">
            <el-input-number v-model="dictForm.dictSort" :min="1" :max="999" />
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="dictForm.status">
              <el-radio label="0">启用</el-radio>
              <el-radio label="1">停用</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="dictForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
          </el-form-item>
        </el-form>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'SatelliteManagement',
  data() {
    return {
      activeTab: 'satellite',
      loading: false,
      satelliteList: [],
      payloadList: [],
      levelList: [],
      stationList: [],
      dialogVisible: false,
      dialogTitle: '新增字典',
      dictForm: {
        dictCode: null,
        dictLabel: '',
        dictValue: '',
        dictSort: 1,
        status: '0',
        remark: ''
      },
      currentDictType: 'satellite',
      formRules: {
        dictLabel: [
          { required: true, message: '请输入字典标签', trigger: 'blur' }
        ],
        dictValue: [
          { required: true, message: '请输入字典键值', trigger: 'blur' }
        ]
      }
    }
  },
  mounted() {
    this.loadAllDicts()
  },
  methods: {
    // 加载所有字典数据
    async loadAllDicts() {
      this.loading = true
      try {
        console.log('卫星管理：开始加载字典数据...')
        const response = await request.get('/dps/dict/all')
        console.log('卫星管理：字典数据响应:', response)
        console.log('卫星管理：响应数据内容:', response.data)
        
        if (response && response.data && response.data.code === 200) {
          const data = response.data.data || {}
          console.log('卫星管理：字典数据对象:', data)
          
          // 安全地获取字典数据，确保是数组
          this.satelliteList = Array.isArray(data.satellite) ? data.satellite : []
          this.payloadList = Array.isArray(data.payload) ? data.payload : []
          this.levelList = Array.isArray(data.level) ? data.level : []
          this.stationList = Array.isArray(data.station) ? data.station : []
          
          console.log('卫星管理：卫星列表数量:', this.satelliteList.length)
          console.log('卫星管理：载荷列表数量:', this.payloadList.length)
          console.log('卫星管理：级别列表数量:', this.levelList.length)
          console.log('卫星管理：接收站列表数量:', this.stationList.length)
          
          if (this.satelliteList.length === 0 && this.payloadList.length === 0 && this.levelList.length === 0 && this.stationList.length === 0) {
            this.$message.warning('字典数据为空，请先执行SQL脚本初始化字典数据')
          }
        } else {
          console.error('卫星管理：加载字典数据失败:', response.data?.message || '未知错误')
          this.$message.error(response.data?.message || '加载字典数据失败')
        }
      } catch (error) {
        console.error('卫星管理：加载字典数据失败:', error)
        console.error('卫星管理：错误详情:', error.response?.data || error.message)
        this.$message.error('加载字典数据失败：' + (error.message || '网络错误'))
      } finally {
        this.loading = false
      }
    },

    // 选项卡切换
    handleTabClick(tab) {
      this.activeTab = tab.name
    },

    // 新增
    handleAdd(type) {
      this.currentDictType = type
      this.dialogTitle = `新增${this.getDictTypeName(type)}`
      this.dictForm = {
        dictCode: null,
        dictLabel: '',
        dictValue: '',
        dictSort: 1,
        status: '0',
        remark: ''
      }
      this.dialogVisible = true
    },

    // 编辑
    handleEdit(row, type) {
      this.currentDictType = type
      this.dialogTitle = `编辑${this.getDictTypeName(type)}`
      this.dictForm = {
        dictCode: row.dictCode,
        dictLabel: row.dictLabel,
        dictValue: row.dictValue,
        dictSort: row.dictSort,
        status: row.status,
        remark: row.remark || ''
      }
      this.dialogVisible = true
    },

    // 删除
    handleDelete(row, type) {
      this.$confirm(`确定要删除"${row.dictLabel}"吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          // 调用系统字典删除接口
          const response = await request.delete(`/system/dict/data/${row.dictCode}`)
          if (response.data.code === 200) {
            this.$message.success('删除成功')
            this.loadAllDicts()
          } else {
            this.$message.error(response.data.message || '删除失败')
          }
        } catch (error) {
          console.error('删除失败:', error)
          this.$message.error('删除失败：' + (error.message || '网络错误'))
        }
      }).catch(() => {})
    },

    // 提交表单
    handleSubmit() {
      this.$refs.dictForm.validate(async (valid) => {
        if (valid) {
          try {
            const dictType = this.getDictTypeCode(this.currentDictType)
            const formData = {
              ...this.dictForm,
              dictType: dictType
            }

            let response
            if (this.dictForm.dictCode) {
              // 更新
              response = await request.put(`/system/dict/data`, formData)
            } else {
              // 新增
              response = await request.post('/system/dict/data', formData)
            }

            if (response.data.code === 200) {
              this.$message.success(this.dictForm.dictCode ? '更新成功' : '新增成功')
              this.dialogVisible = false
              this.loadAllDicts()
            } else {
              this.$message.error(response.data.message || '操作失败')
            }
          } catch (error) {
            console.error('操作失败:', error)
            this.$message.error('操作失败：' + (error.message || '网络错误'))
          }
        }
      })
    },

    // 重置表单
    resetForm() {
      this.$refs.dictForm && this.$refs.dictForm.resetFields()
    },

    // 获取字典类型名称
    getDictTypeName(type) {
      const names = {
        satellite: '卫星类型',
        payload: '载荷类型',
        level: '数据级别',
        station: '接收站类型'
      }
      return names[type] || ''
    },

    // 获取字典类型代码
    getDictTypeCode(type) {
      const codes = {
        satellite: 'dps_satellite',
        payload: 'dps_payload',
        level: 'dps_level',
        station: 'dps_station'
      }
      return codes[type] || ''
    },

    // 用户操作
    handleUserCommand(command) {
      if (command === 'home') {
        this.$router.push('/')
      }
    }
  }
}
</script>

<style scoped>
/* 整体容器 */
.satellite-management-container {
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
  flex: 1;
  overflow-y: auto;
  padding: 24px 32px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}


/* 字典面板 */
.dict-panel {
  background: white;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e5e7eb;
}

.panel-header h3 {
  margin: 0;
  color: #1f2937;
  font-size: 16px;
  font-weight: 600;
}

/* 分段标题样式 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 32px;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-left: 4px solid #2563eb;
  border-radius: 6px;
}

.section-header:first-child {
  margin-top: 0;
}

.section-header h3 {
  margin: 0;
  color: #1e40af;
  font-size: 15px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-header h3 i {
  font-size: 18px;
}

.section-table {
  margin-bottom: 24px;
}

/* Element UI 标签页样式覆盖 */
/deep/ .el-tabs {
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  padding: 0 20px;
}

/deep/ .el-tabs__header {
  margin: 0;
  border-bottom: 1px solid #e5e7eb;
}

/deep/ .el-tabs__item {
  padding: 0 24px;
  height: 50px;
  line-height: 50px;
  font-size: 14px;
  font-weight: 500;
  color: #6b7280;
}

/deep/ .el-tabs__item:hover {
  color: #2563eb;
}

/deep/ .el-tabs__item.is-active {
  color: #2563eb;
  font-weight: 600;
}

/deep/ .el-tabs__active-bar {
  background-color: #2563eb;
  height: 3px;
}

/deep/ .el-tabs__content {
  padding: 20px 0;
}

/* 表格样式 */
/deep/ .el-table {
  border-radius: 6px;
  overflow: hidden;
}

/deep/ .el-table th {
  background-color: #f9fafb;
  color: #374151;
  font-weight: 600;
  font-size: 13px;
}

/deep/ .el-table td {
  font-size: 13px;
  color: #6b7280;
}

/deep/ .el-table--border {
  border: 1px solid #e5e7eb;
}

/deep/ .el-table--border th,
/deep/ .el-table--border td {
  border-right: 1px solid #e5e7eb;
}

/* 按钮样式 */
/deep/ .el-button--primary {
  background-color: #2563eb;
  border-color: #2563eb;
}

/deep/ .el-button--primary:hover {
  background-color: #1d4ed8;
  border-color: #1d4ed8;
}

/deep/ .el-button--danger {
  background-color: #ef4444;
  border-color: #ef4444;
}

/deep/ .el-button--danger:hover {
  background-color: #dc2626;
  border-color: #dc2626;
}

/deep/ .el-button--mini {
  padding: 7px 15px;
  font-size: 12px;
}

/* 对话框样式 */
/deep/ .el-dialog {
  border-radius: 8px;
}

/deep/ .el-dialog__header {
  padding: 20px 24px;
  border-bottom: 1px solid #e5e7eb;
}

/deep/ .el-dialog__title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

/deep/ .el-dialog__body {
  padding: 24px;
}

.dialog-footer {
  text-align: right;
  padding-top: 16px;
  border-top: 1px solid #e5e7eb;
}

/* 标签样式 */
/deep/ .el-tag--success {
  background-color: #f0fdf4;
  border-color: #86efac;
  color: #166534;
}

/deep/ .el-tag--danger {
  background-color: #fef2f2;
  border-color: #fca5a5;
  color: #991b1b;
}
</style>

