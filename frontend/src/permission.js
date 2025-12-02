import router from './router'
import store from './store'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'

NProgress.configure({ showSpinner: false })

// 白名单：不需要登录就可以访问的页面
const whiteList = ['/login', '/404', '/401', '/register']

// 数据预处理系统路由守卫
router.beforeEach((to, from, next) => {
  NProgress.start()
  
  // 临时禁用登录检查：允许所有路由访问
  // 警告：此配置会禁用前端登录验证，仅用于开发测试环境，生产环境请务必恢复登录验证
  next()
  
  // 原始登录检查逻辑（已禁用）
  // // 检查是否在白名单中
  // if (whiteList.indexOf(to.path) !== -1) {
  //   next()
  //   return
  // }
  // 
  // // 检查是否已登录（从 Cookie 中获取 token）
  // const token = getToken()
  // if (!token) {
  //   // 未登录，跳转到登录页，并保存重定向路径
  //   next(`/login?redirect=${to.path}`)
  //   NProgress.done()
  // } else {
  //   // 已登录，允许访问（用户信息会在需要时自动加载）
  //   next()
  // }
})

router.afterEach(() => {
  NProgress.done()
})
