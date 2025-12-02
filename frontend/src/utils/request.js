import axios from 'axios'
import { Message } from 'element-ui'
import { getToken } from '@/utils/auth'

// 创建axios实例
const service = axios.create({
  baseURL: '/dev-api',
  timeout: 120000, // 由30000改为120000，提升为120秒超时以防任务查询中断
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 打印请求信息，便于调试
    console.log('[请求]', config.method?.toUpperCase(), config.url, '完整URL:', config.baseURL + config.url)
    
    // 添加token等认证信息
    // 从 Cookie 中获取 token（RuoYi 框架使用 Cookie 存储 token）
    const token = getToken()
    if (token) {
      // RuoYi 框架使用 Authorization header，格式为 "Bearer {token}"
      config.headers['Authorization'] = 'Bearer ' + token
    }
    // 如果接口需要跳过token验证（如登录接口），可以在请求配置中设置 isToken: false
    if (config.headers.isToken === false) {
      delete config.headers['Authorization']
      delete config.headers.isToken
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 如果返回的状态码不是200，则判断为错误
    if (res.code && res.code !== 200) {
      const errorMsg = res.message || res.msg || '请求失败'
      // 对于验证码接口，不要显示错误提示，让前端自己处理
      if (!response.config.url || !response.config.url.includes('captchaImage')) {
        Message({
          message: errorMsg,
          type: 'error',
          duration: 5 * 1000
        })
      }
      return Promise.reject(new Error(errorMsg))
    }
    
    // 返回整个 response 对象，保持与 axios 标准响应格式一致
    // 这样在 API 调用中可以通过 response.data 获取数据
    return response
  },
  error => {
    console.error('响应错误:', error)
    console.error('错误详情:', {
      message: error.message,
      config: error.config,
      response: error.response,
      request: error.request
    })
    
    let message = '网络错误'
    if (error.response) {
      const status = error.response.status
      const requestUrl = error.config?.url || '未知'
      const fullUrl = (error.config?.baseURL || '') + requestUrl
      console.error(`HTTP ${status} 错误 - 请求URL: ${fullUrl}`)
      
      switch (status) {
        case 400:
          message = '请求参数错误'
          break
        case 401:
          message = '未授权，请重新登录'
          // 401错误时，清除token并跳转到登录页
          import('@/utils/auth').then(({ removeToken }) => {
            removeToken()
          })
          // 避免在登录页面重复跳转
          if (window.location.pathname !== '/login') {
            window.location.href = '/login'
          }
          break
        case 403:
          message = '拒绝访问'
          break
        case 404:
          message = `请求地址不存在: ${fullUrl}`
          console.error('404错误排查：')
          console.error('1. 检查后端服务是否在 http://localhost:8080 运行')
          console.error('2. 检查前端代理配置是否正确（需要重启前端服务器）')
          console.error('3. 检查浏览器Network面板中的实际请求URL')
          console.error('4. 如果请求URL是 /api/captchaImage，说明代理配置未生效')
          break
        case 500:
          message = '服务器内部错误'
          break
        case 502:
          message = '网关错误'
          break
        case 503:
          message = '服务不可用'
          break
        case 504:
          message = '网关超时'
          break
        default:
          message = error.response.data.message || '请求失败'
      }
    } else if (error.message) {
      if (error.message.includes('timeout')) {
        message = '请求超时'
      } else if (error.message.includes('Network Error')) {
        message = '网络连接失败，请检查后端服务是否启动'
      } else if (error.message.includes('Failed to fetch')) {
        message = '无法连接到服务器，请检查后端服务是否运行在 http://localhost:8080'
      }
    }
    
    // 记录详细错误信息到控制台，便于调试
    console.error('API请求失败详情:', {
      url: error.config?.url,
      method: error.config?.method,
      status: error.response?.status,
      message: message,
      error: error.message
    })
    
    Message({
      message: message,
      type: 'error',
      duration: 5 * 1000
    })
    
    return Promise.reject(error)
  }
)

export default service
