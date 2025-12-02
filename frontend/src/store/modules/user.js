import { login, logout, getInfo, getCodeImg } from '@/api/login'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { Message, MessageBox } from 'element-ui'
import router from '@/router'

const state = {
  token: getToken(),
  name: '',
  avatar: '',
  roles: [],
  permissions: []
}

const mutations = {
  SET_TOKEN: (state, token) => {
    state.token = token
  },
  SET_NAME: (state, name) => {
    state.name = name
  },
  SET_AVATAR: (state, avatar) => {
    state.avatar = avatar
  },
  SET_ROLES: (state, roles) => {
    state.roles = roles
  },
  SET_PERMISSIONS: (state, permissions) => {
    state.permissions = permissions
  }
}

const actions = {
  // 登录
  login({ commit }, userInfo) {
    const username = userInfo.username.trim()
    const password = userInfo.password
    const code = userInfo.code
    const uuid = userInfo.uuid
    return new Promise((resolve, reject) => {
      login(username, password, code, uuid).then(res => {
        // 处理响应数据，兼容不同的响应结构
        let responseData = res
        if (res && res.data) {
          responseData = res.data
        }
        
        // 检查响应状态码
        if (responseData && responseData.code === 200) {
          const token = responseData.token
          setToken(token)
          commit('SET_TOKEN', token)
          resolve()
        } else {
          reject(new Error(responseData.msg || responseData.message || '登录失败'))
        }
      }).catch(error => {
        reject(error)
      })
    })
  },

  // 获取用户信息
  getInfo({ commit, state }) {
    return new Promise((resolve, reject) => {
      getInfo().then(res => {
        // 处理响应数据，兼容不同的响应结构
        let responseData = res
        if (res && res.data) {
          responseData = res.data
        }
        
        if (responseData && responseData.code === 200) {
          const user = responseData.user
          let avatar = ''
          if (user.avatar && user.avatar !== '' && user.avatar !== null) {
            avatar = user.avatar.startsWith('http') ? user.avatar : (process.env.VUE_APP_BASE_API + user.avatar)
          }
          // 如果没有头像，使用空字符串，前端可以根据需要显示默认头像

          if (responseData.roles && responseData.roles.length > 0) {
            commit('SET_ROLES', responseData.roles)
            commit('SET_PERMISSIONS', responseData.permissions || [])
          } else {
            commit('SET_ROLES', ['ROLE_DEFAULT'])
            commit('SET_PERMISSIONS', [])
          }
          commit('SET_NAME', user.userName || user.user_name || '')
          commit('SET_AVATAR', avatar)
          
          // 初始密码提示（暂时注释，因为可能没有 Profile 路由）
          // if (responseData.isDefaultModifyPwd) {
          //   MessageBox.confirm('您的密码还是初始密码，请修改密码！', '安全提示', {
          //     confirmButtonText: '确定',
          //     cancelButtonText: '取消',
          //     type: 'warning'
          //   }).then(() => {
          //     router.push({ name: 'Profile', params: { activeTab: 'resetPwd' } })
          //   }).catch(() => {})
          // }
          // 过期密码提示（暂时注释，因为可能没有 Profile 路由）
          // if (!responseData.isDefaultModifyPwd && responseData.isPasswordExpired) {
          //   MessageBox.confirm('您的密码已过期，请尽快修改密码！', '安全提示', {
          //     confirmButtonText: '确定',
          //     cancelButtonText: '取消',
          //     type: 'warning'
          //   }).then(() => {
          //     router.push({ name: 'Profile', params: { activeTab: 'resetPwd' } })
          //   }).catch(() => {})
          // }
          
          resolve(responseData)
        } else {
          reject(new Error(responseData.msg || responseData.message || '获取用户信息失败'))
        }
      }).catch(error => {
        reject(error)
      })
    })
  },

  // 退出系统
  logOut({ commit, state }) {
    return new Promise((resolve, reject) => {
      logout().then(res => {
        commit('SET_TOKEN', '')
        commit('SET_ROLES', [])
        commit('SET_PERMISSIONS', [])
        commit('SET_NAME', '')
        commit('SET_AVATAR', '')
        removeToken()
        resolve()
      }).catch(error => {
        // 即使退出接口失败，也要清除本地数据
        commit('SET_TOKEN', '')
        commit('SET_ROLES', [])
        commit('SET_PERMISSIONS', [])
        commit('SET_NAME', '')
        commit('SET_AVATAR', '')
        removeToken()
        resolve()
      })
    })
  },

  // 获取验证码
  GetCodeImg({ commit }) {
    return new Promise((resolve, reject) => {
      getCodeImg().then(res => {
        // 处理后端返回的数据结构
        if (res && res.data && res.data.code === 200) {
          resolve(res.data)
        } else if (res && res.data) {
          // 可能直接返回了数据
          resolve(res.data)
        } else {
          resolve(res)
        }
      }).catch(error => {
        reject(error)
      })
    })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}

