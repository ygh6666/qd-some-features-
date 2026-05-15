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
          <h2>欢迎使用伦理审查工作台</h2>
          <p>您当前的角色是：<strong>{{ userStore.userRoleName }}</strong></p>
        </div>

        <el-row :gutter="20" class="function-cards">
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><Document /></el-icon>
                  <span>审查申请</span>
                </div>
              </template>
              <p>查看和处理伦理审查申请材料</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><Clock /></el-icon>
                  <span>待审申请</span>
                </div>
              </template>
              <p>查看待审申请并进行形式预审处理</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><UserFilled /></el-icon>
                  <span>任务分配</span>
                </div>
              </template>
              <p>分配审查任务给伦理委员会成员</p>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" class="function-cards">
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><Edit /></el-icon>
                  <span>伦理评审</span>
                </div>
              </template>
              <p>对涉及人或动物的研究项目进行伦理评审</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><Stamp /></el-icon>
                  <span>审查决议</span>
                </div>
              </template>
              <p>做出伦理审查决议并生成审查结论</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="function-card">
              <template #header>
                <div class="card-header">
                  <el-icon :size="24"><Folder /></el-icon>
                  <span>审查档案</span>
                </div>
              </template>
              <p>管理伦理审查历史档案与批件</p>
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
import { Document, Clock, UserFilled, Edit, Stamp, Folder } from '@element-plus/icons-vue'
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
