<template>
  <div class="profile-page">
    <el-card class="profile-header" shadow="never" v-loading="loading">
      <div class="header-main">
        <div class="header-user">
          <el-avatar :size="72" class="avatar">
            {{ (profileForm.name || userStore.userName || '?').charAt(0) }}
          </el-avatar>
          <div class="user-text">
            <h2 class="user-name">{{ profileForm.name || userStore.userName || '-' }}</h2>
            <p class="user-meta">
              <span>{{ roleText }}</span>
              <span class="dot">·</span>
              <span>{{ departmentText }}</span>
            </p>
          </div>
        </div>
        <el-button :icon="Refresh" @click="loadProfile">刷新信息</el-button>
      </div>
    </el-card>

    <el-card class="profile-content" shadow="never">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="profile">
          <el-form label-width="100px" class="profile-form">
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12">
                <el-form-item label="用户名">
                  <el-input v-model="profileForm.username" disabled />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="姓名">
                  <el-input v-model="profileForm.name" disabled />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :xs="24" :sm="12">
                <el-form-item label="角色">
                  <el-input :model-value="roleText" disabled />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="所属科室">
                  <el-input :model-value="departmentText" disabled />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20" v-if="showEthicsSubRole">
              <el-col :xs="24" :sm="12">
                <el-form-item label="伦理职务">
                  <el-input :model-value="ethicsSubRoleText" disabled />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="账号状态">
                  <el-tag :type="profileForm.status === 1 ? 'success' : 'info'">
                    {{ profileForm.status === 1 ? '启用' : '停用' }}
                  </el-tag>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :xs="24" :sm="12">
                <el-form-item label="联系电话">
                  <el-input v-model="profileForm.phone" maxlength="20" placeholder="请输入联系电话" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="电子邮箱">
                  <el-input v-model="profileForm.email" maxlength="100" placeholder="请输入电子邮箱" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="备注">
              <el-input v-model="profileForm.remark" type="textarea" :rows="3" maxlength="200" show-word-limit />
            </el-form-item>

            <div class="form-actions">
              <el-button @click="handleResetEdit">重置</el-button>
              <el-button type="primary" :loading="saving" @click="handleSaveProfile">保存信息</el-button>
            </div>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="安全设置" name="password">
          <el-alert title="修改密码后将自动退出登录，请使用新密码重新登录。" type="info" :closable="false" show-icon />
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="100px"
            class="password-form"
          >
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                show-password
                maxlength="128"
                autocomplete="current-password"
                placeholder="请输入当前密码"
              />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                show-password
                maxlength="128"
                autocomplete="new-password"
                placeholder="请输入新密码（至少6位）"
              />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                show-password
                maxlength="128"
                autocomplete="new-password"
                placeholder="请再次输入新密码"
              />
            </el-form-item>
            <div class="form-actions">
              <el-button @click="handleResetPasswordForm">重置</el-button>
              <el-button type="primary" :loading="changingPassword" @click="handleChangePassword">确认修改</el-button>
            </div>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { changeSelfPassword, updateUser } from '@/api/system'
import { silentRequest } from '@/utils/request'
import { useUserStore, ROLES, ETHICS_SUB_ROLE_NAMES } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const changingPassword = ref(false)
const activeTab = ref('profile')
const passwordFormRef = ref(null)

const profileForm = reactive({
  id: null,
  username: '',
  name: '',
  department: '',
  ethicsSubRole: '',
  phone: '',
  email: '',
  remark: '',
  status: 1,
  lastLogin: ''
})

const editSnapshot = ref({
  phone: '',
  email: '',
  remark: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
    return
  }
  callback()
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' },
    { min: 6, max: 128, message: '密码长度必须在6-128之间', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 128, message: '密码长度必须在6-128之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const roleText = computed(() => userStore.userRoleName || '-')
const departmentText = computed(() => profileForm.department || userStore.userInfo?.department || '-')
const showEthicsSubRole = computed(() => userStore.userRole === ROLES.ETHICS_COMMITTEE)
const ethicsSubRoleText = computed(() => {
  const roleCode = profileForm.ethicsSubRole || userStore.ethicsSubRole || ''
  return ETHICS_SUB_ROLE_NAMES[roleCode] || roleCode || '-'
})

const switchTabByRoute = () => {
  if (route.path === '/password' || route.query.tab === 'password') {
    activeTab.value = 'password'
    return
  }
  activeTab.value = 'profile'
}

const syncBaseUserInfo = () => {
  const userInfo = userStore.userInfo || {}
  profileForm.id = userInfo.id ?? profileForm.id
  profileForm.username = userInfo.username || profileForm.username
  profileForm.name = userInfo.name || profileForm.name
  profileForm.department = userInfo.department || profileForm.department
  profileForm.ethicsSubRole = userInfo.ethicsSubRole || profileForm.ethicsSubRole
}

const setEditSnapshot = () => {
  editSnapshot.value = {
    phone: profileForm.phone || '',
    email: profileForm.email || '',
    remark: profileForm.remark || ''
  }
}

const loadProfile = async () => {
  loading.value = true
  try {
    await userStore.fetchUserInfo().catch(() => {})
    syncBaseUserInfo()

    const userId = profileForm.id || userStore.userInfo?.id
    if (userId) {
      const detailRes = await silentRequest({
        url: `/system/user/${userId}`,
        method: 'get'
      }).catch(() => null)

      const detail = detailRes?.data || {}
      profileForm.id = detail.id ?? profileForm.id
      profileForm.username = detail.username || profileForm.username
      profileForm.name = detail.name || profileForm.name
      profileForm.department = detail.department || profileForm.department
      profileForm.ethicsSubRole = detail.ethicsSubRole || profileForm.ethicsSubRole
      profileForm.phone = detail.phone || ''
      profileForm.email = detail.email || ''
      profileForm.remark = detail.remark || ''
      profileForm.status = typeof detail.status === 'number' ? detail.status : profileForm.status
      profileForm.lastLogin = detail.lastLogin || ''
    }
  } finally {
    setEditSnapshot()
    loading.value = false
  }
}

const handleResetEdit = () => {
  profileForm.phone = editSnapshot.value.phone
  profileForm.email = editSnapshot.value.email
  profileForm.remark = editSnapshot.value.remark
}

const isValidEmail = (value) => {
  const text = String(value || '').trim()
  if (!text) return true
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(text)
}

const handleSaveProfile = async () => {
  if (!profileForm.id) {
    ElMessage.warning('未获取到用户信息，暂无法保存')
    return
  }
  if (!isValidEmail(profileForm.email)) {
    ElMessage.warning('邮箱格式不正确')
    return
  }

  saving.value = true
  try {
    await updateUser({
      id: profileForm.id,
      phone: profileForm.phone || '',
      email: profileForm.email || '',
      remark: profileForm.remark || ''
    })
    ElMessage.success('个人信息已保存')
    setEditSnapshot()
    await loadProfile()
  } finally {
    saving.value = false
  }
}

const handleResetPasswordForm = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordFormRef.value?.clearValidate?.()
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  try {
    await passwordFormRef.value.validate()
  } catch (error) {
    return
  }
  if (passwordForm.oldPassword === passwordForm.newPassword) {
    ElMessage.warning('新密码不能与当前密码相同')
    return
  }

  changingPassword.value = true
  try {
    await changeSelfPassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    handleResetPasswordForm()
    ElMessage.success('密码修改成功，请重新登录')
    userStore.logout()
    await router.push('/login')
  } catch (error) {
    ElMessage.error(error?.message || '修改密码失败')
  } finally {
    changingPassword.value = false
  }
}

watch(
  () => [route.path, route.query.tab],
  () => {
    switchTabByRoute()
  },
  { immediate: true }
)

onMounted(async () => {
  await loadProfile()
})
</script>

<style scoped>
.profile-page {
  padding: 0;
}

.profile-header {
  margin-bottom: 16px;
}

.header-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.header-user {
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar {
  background: linear-gradient(135deg, #2c80ff 0%, #667eea 100%);
  color: #fff;
  font-size: 24px;
}

.user-text {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.user-name {
  margin: 0;
  font-size: 24px;
  color: #1f2d3d;
}

.user-meta {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.dot {
  margin: 0 8px;
  color: #c0c4cc;
}

.profile-content {
  min-height: 420px;
}

.profile-form {
  margin-top: 8px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 10px;
}

.password-form {
  margin-top: 16px;
  max-width: 520px;
}

@media (max-width: 960px) {
  .header-main {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
