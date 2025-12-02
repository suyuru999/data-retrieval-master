<template>
  <div class="home-container">
    <div class="hero-section">
      <div class="hero-content">
        <div class="hero-icon">
          <i class="fas fa-satellite"></i>
        </div>
        <h1 class="hero-title">数据预处理系统</h1>
      </div>
      <div class="hero-actions">
        <el-button type="primary" size="large" @click="goToMain" class="enter-system-button">
          <i class="fas fa-rocket mr-2"></i>
          进入系统
        </el-button>
      </div>
    </div>
    
    <div class="features-section">
      <div class="container">
        <h2 class="section-title">系统功能</h2>
        <div class="features-grid">
          <div class="feature-card" @click="navigateTo('/data-search')" style="cursor: pointer;">
            <div class="feature-icon search-icon">
              <i class="fas fa-search"></i>
            </div>
            <h3 class="feature-title">数据检索</h3>
            <p class="feature-description">
              支持多条件检索卫星数据，包括空间范围、时间范围、卫星类型等
            </p>
          </div>
          
          <div class="feature-card" @click="navigateTo('/task-management')" style="cursor: pointer;">
            <div class="feature-icon task-icon">
              <i class="fas fa-tasks"></i>
            </div>
            <h3 class="feature-title">任务管理</h3>
            <p class="feature-description">
              传统任务浏览和分级任务浏览，实时监控任务执行状态
            </p>
          </div>
          
          <div class="feature-card" @click="navigateTo('/module-registration')" style="cursor: pointer;">
            <div class="feature-icon module-icon">
              <i class="fas fa-puzzle-piece"></i>
            </div>
            <h3 class="feature-title">模块注册</h3>
            <p class="feature-description">
              注册和管理数据处理算法模块，支持JAR包上传、参数配置和模块测试
            </p>
          </div>
          
          <div class="feature-card" @click="navigateTo('/workflow-management')" style="cursor: pointer;">
            <div class="feature-icon workflow-icon">
              <i class="fas fa-project-diagram"></i>
            </div>
            <h3 class="feature-title">工作流管理</h3>
            <p class="feature-description">
              可视化编排工作流，组合多个模块形成完整的数据处理流程
            </p>
          </div>
          
          <div class="feature-card" @click="navigateTo('/statistics')" style="cursor: pointer;">
            <div class="feature-icon statistics-icon">
              <i class="fas fa-chart-bar"></i>
            </div>
            <h3 class="feature-title">数据统计</h3>
            <p class="feature-description">
              实时监控任务状态、数据量统计、传感器分类和趋势分析
            </p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Home',
  methods: {
    goToMain() {
      this.$router.push('/data-search')
    },
    navigateTo(path) {
      console.log('Navigating to:', path)
      this.$router.push(path).catch(err => {
        console.error('Navigation error:', err)
        this.$message.error('页面跳转失败，请检查路由配置')
      })
    }
  }
}
</script>

<style scoped>
.home-container {
  height: 100vh;
  background: #1e3a8a; /* 深蓝色 */
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.hero-section {
  flex: 2; /* 占2/3 */
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  align-items: center; /* 确保整个英雄区域内容居中 */
  text-align: center;
  color: white;
  padding: 40px 20px;
  position: relative;
  z-index: 1;
  background: #1e3a8a; /* 深蓝色 */
}

.hero-content {
  max-width: 800px;
  padding: 0 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center; /* 确保内容水平居中 */
  text-align: center;
  margin: 0 auto; /* 确保容器本身居中 */
  width: 100%;
}

.hero-icon {
  font-size: 3.5rem;
  margin-bottom: 1.5rem;
  opacity: 0.9;
  animation: float 3s ease-in-out infinite;
  color: #60a5fa; /* 浅蓝色 */
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-8px); }
}

.hero-title {
  font-size: 4rem;
  font-weight: 700;
  margin-bottom: 1.5rem;
  color: white;
  line-height: 1.2;
  letter-spacing: 0.1em; /* 增加字间距 */
  text-align: center; /* 确保标题文字居中 */
  width: 100%; /* 确保标题占满宽度 */
}

.hero-actions {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: auto; /* 让按钮区域自动推到底部 */
  padding-top: 2rem;
  width: 100%;
}

.enter-system-button {
  padding: 1rem 3rem; /* 增加按钮内边距 */
  font-size: 1.3rem; /* 增大字体 */
  font-weight: 600;
  border-radius: 8px;
  background: #3b82f6; /* 中蓝色 */
  border: none;
  color: white;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3);
  transition: all 0.3s ease;
}

.enter-system-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
  background: #2563eb; /* 深一点的蓝色 */
}

.features-section {
  flex: 1; /* 占1/3 */
  background: #f8fafc; /* 浅灰色 */
  padding: 2rem 0;
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  width: 100%;
}

.section-title {
  text-align: center;
  font-size: 1.8rem;
  font-weight: 600;
  color: #1e3a8a; /* 深蓝色 */
  margin-bottom: 1.5rem;
  position: relative;
  
  &::after {
    content: '';
    position: absolute;
    bottom: -8px;
    left: 50%;
    transform: translateX(-50%);
    width: 50px;
    height: 3px;
    background: #3b82f6; /* 中蓝色 */
    border-radius: 2px;
  }
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 1rem;
  margin-top: 1rem;
}

.feature-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  text-align: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 2px solid transparent;
  position: relative;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
    border-color: #3b82f6;
  }
}

.feature-icon {
  width: 70px;
  height: 70px;
  background: #3b82f6; /* 中蓝色 */
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 1rem;
  color: white;
  font-size: 1.8rem;
  transition: all 0.3s ease;
  
  &:hover {
    background: #2563eb;
    transform: scale(1.05);
  }
}

/* 数据检索图标 - 深蓝色 */
.search-icon {
  background: linear-gradient(135deg, #2563eb, #1d4ed8);
}

.search-icon:hover {
  background: linear-gradient(135deg, #1d4ed8, #1e40af);
}

/* 任务管理图标 - 绿色 */
.task-icon {
  background: linear-gradient(135deg, #10b981, #059669);
}

.task-icon:hover {
  background: linear-gradient(135deg, #059669, #047857);
}

/* 模块注册图标 - 紫色 */
.module-icon {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
}

.module-icon:hover {
  background: linear-gradient(135deg, #7c3aed, #6d28d9);
}

/* 工作流管理图标 - 青色 */
.workflow-icon {
  background: linear-gradient(135deg, #06b6d4, #0891b2);
}

.workflow-icon:hover {
  background: linear-gradient(135deg, #0891b2, #0e7490);
}

/* 数据统计图标 - 橙色 */
.statistics-icon {
  background: linear-gradient(135deg, #f59e0b, #d97706);
}

.statistics-icon:hover {
  background: linear-gradient(135deg, #d97706, #b45309);
}

.feature-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #1e3a8a; /* 深蓝色 */
  margin-bottom: 0.6rem;
  line-height: 1.3;
}

.feature-description {
  font-size: 0.85rem;
  color: #64748b; /* 灰色 */
  line-height: 1.5;
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 1400px) {
  .features-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 0.8rem;
  }
}

@media (max-width: 1024px) {
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 0.8rem;
  }
  
  .hero-title {
    font-size: 3rem;
  }
  
  .hero-icon {
    font-size: 3rem;
  }
}

@media (max-width: 768px) {
  .hero-section {
    padding: 30px 20px;
  }
  
  .features-section {
    padding: 1.5rem 0;
  }
  
  .hero-title {
    font-size: 2.5rem;
  }
  
  .hero-icon {
    font-size: 2.5rem;
  }
  
  .features-grid {
    grid-template-columns: 1fr;
    gap: 0.8rem;
  }
  
  .feature-card {
    padding: 1rem;
  }
  
  .feature-icon {
    width: 50px;
    height: 50px;
    font-size: 1.2rem;
  }
  
  .section-title {
    font-size: 1.5rem;
  }
}

@media (max-width: 480px) {
  .hero-title {
    font-size: 2rem;
  }
  
  .hero-icon {
    font-size: 2rem;
  }
  
  .enter-system-button {
    padding: 0.8rem 2.5rem;
    font-size: 1.1rem;
  }
  
  .feature-card {
    padding: 0.8rem;
  }
  
  .feature-icon {
    width: 45px;
    height: 45px;
    font-size: 1rem;
  }
  
  .feature-title {
    font-size: 0.9rem;
  }
  
  .feature-description {
    font-size: 0.75rem;
  }
  
  .section-title {
    font-size: 1.3rem;
  }
}
</style>
