<template>
  <div class="home-container">
    <el-container class="layout-container">
      <el-header class="header">
        <div class="header-left">
          <h1 class="system-title">医院科研项目管理系统</h1>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" class="avatar">
                {{ userStore.userName.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ userStore.userName }}</span>
              <span class="user-role">({{ userStore.userRoleName }})</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <div class="welcome-section">
          <h2>欢迎使用科研管理工作台</h2>
          <p>您当前的角色是：<strong>{{ userStore.userRoleName }}</strong></p>
        </div>

        <el-row :gutter="20" class="function-cards">
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><Folder /></el-icon>
                  <span>项目管理</span>
                </div>
              </template>
              <p>管理项目立项、中检、变更、结题全流程</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><Money /></el-icon>
                  <span>经费管理</span>
                </div>
              </template>
              <p>预算编制、经费到账、报销管理（申请/审批/支付/冲销）</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><Trophy /></el-icon>
                  <span>成果管理</span>
                </div>
              </template>
              <p>论文、专利、著作、获奖等成果登记审核</p>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" class="function-cards">
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><User /></el-icon>
                  <span>科研队伍</span>
                </div>
              </template>
              <p>科研人员信息管理与人才梯队建设</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><DataAnalysis /></el-icon>
                  <span>数据统计</span>
                </div>
              </template>
              <p>多维度数据查询统计与报表生成</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><Bell /></el-icon>
                  <span>信息发布</span>
                </div>
              </template>
              <p>科研动态、申报通知、规章制度发布</p>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Folder, Money, Trophy, User, DataAnalysis, Bell } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.home-container {
  width: 100%;
  height: 100vh;
  background-color: #f5f7fa;
}

.layout-container {
  height: 100%;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.system-title {
  color: #fff;
  font-size: 20px;
  font-weight: 600;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #fff;
}

.avatar {
  background-color: rgba(255, 255, 255, 0.3);
  color: #fff;
}

.user-name {
  margin-left: 10px;
  font-size: 14px;
}

.user-role {
  margin-left: 5px;
  font-size: 12px;
  opacity: 0.8;
}

.main-content {
  padding: 20px;
}

.welcome-section {
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.welcome-section h2 {
  color: #303133;
  margin-bottom: 10px;
}

.welcome-section p {
  color: #606266;
}

.function-cards {
  margin-bottom: 20px;
}

.function-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.function-card:hover {
  transform: translateY(-5px);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
}

.function-card p {
  color: #909399;
  font-size: 14px;
}
</style>
