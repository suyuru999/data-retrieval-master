<template>
  <div class="user-management">
    <div class="user-management-header">
      <h3 class="text-lg font-medium mb-4">用户管理</h3>
      <el-button type="primary" size="small" @click="showAddDialog">
        <i class="fas fa-plus mr-2"></i>添加用户
      </el-button>
    </div>
    
    <!-- 用户列表 -->
    <el-table :data="userList" style="width: 100%" size="small">
      <el-table-column prop="id" label="用户ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="role" label="角色" width="100">
        <template slot-scope="scope">
          <el-tag :type="getRoleType(scope.row.role)" size="mini">
            {{ getRoleText(scope.row.role) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)" size="mini">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="150" />
      <el-table-column label="操作" width="150">
        <template slot-scope="scope">
          <el-button size="mini" @click="editUser(scope.row)">编辑</el-button>
          <el-button size="mini" type="danger" @click="deleteUser(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 添加/编辑用户对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="50%"
      :before-close="handleClose"
    >
      <el-form :model="userForm" :rules="rules" ref="userForm" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" />
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        
        <el-form-item label="密码" prop="password" v-if="!userForm.id">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色">
            <el-option label="管理员" value="admin" />
            <el-option label="操作员" value="operator" />
            <el-option label="查看者" value="viewer" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status">
            <el-radio label="active">激活</el-radio>
            <el-radio label="inactive">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUser" :loading="saving">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'UserManagement',
  data() {
    return {
      dialogVisible: false,
      dialogTitle: '添加用户',
      saving: false,
      userForm: {
        username: '',
        email: '',
        password: '',
        role: '',
        status: 'active'
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
        ],
        role: [
          { required: true, message: '请选择角色', trigger: 'change' }
        ]
      },
      userList: [
        {
          id: 1,
          username: 'admin',
          email: 'admin@example.com',
          role: 'admin',
          status: 'active',
          createTime: '2025-07-26 10:00:00'
        },
        {
          id: 2,
          username: 'operator1',
          email: 'operator1@example.com',
          role: 'operator',
          status: 'active',
          createTime: '2025-07-26 11:00:00'
        },
        {
          id: 3,
          username: 'viewer1',
          email: 'viewer1@example.com',
          role: 'viewer',
          status: 'inactive',
          createTime: '2025-07-26 12:00:00'
        }
      ]
    }
  },
  methods: {
    getRoleType(role) {
      const roleMap = {
        'admin': 'danger',
        'operator': 'warning',
        'viewer': 'info'
      }
      return roleMap[role] || 'info'
    },
    getRoleText(role) {
      const roleMap = {
        'admin': '管理员',
        'operator': '操作员',
        'viewer': '查看者'
      }
      return roleMap[role] || role
    },
    getStatusType(status) {
      const statusMap = {
        'active': 'success',
        'inactive': 'danger'
      }
      return statusMap[status] || 'info'
    },
    getStatusText(status) {
      const statusMap = {
        'active': '激活',
        'inactive': '停用'
      }
      return statusMap[status] || status
    },
    showAddDialog() {
      this.dialogTitle = '添加用户'
      this.userForm = {
        username: '',
        email: '',
        password: '',
        role: '',
        status: 'active'
      }
      this.dialogVisible = true
    },
    editUser(user) {
      this.dialogTitle = '编辑用户'
      this.userForm = { ...user }
      this.dialogVisible = true
    },
    deleteUser(user) {
      this.$confirm('确定要删除此用户吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const index = this.userList.findIndex(u => u.id === user.id)
        if (index > -1) {
          this.userList.splice(index, 1)
          this.$message.success('删除成功')
        }
      })
    },
    saveUser() {
      this.$refs.userForm.validate((valid) => {
        if (valid) {
          this.saving = true
          // 模拟保存
          setTimeout(() => {
            this.saving = false
            this.dialogVisible = false
            this.$message.success('保存成功')
            
            // 如果是编辑模式，更新现有用户
            if (this.userForm.id) {
              const index = this.userList.findIndex(u => u.id === this.userForm.id)
              if (index > -1) {
                this.userList.splice(index, 1, { ...this.userForm })
              }
            } else {
              // 添加新用户
              const newUser = {
                ...this.userForm,
                id: Date.now(),
                createTime: new Date().toLocaleString()
              }
              this.userList.push(newUser)
            }
          }, 1000)
        }
      })
    },
    handleClose(done) {
      this.dialogVisible = false
      done()
    }
  }
}
</script>

<style scoped>
.user-management {
  padding: 20px;
}

.user-management-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
</style>
