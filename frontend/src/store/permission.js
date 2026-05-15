import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/utils/request'

export const usePermissionStore = defineStore('permission', () => {
  const flags = ref(null)
  const loaded = ref(false)
  const loading = ref(false)

  // ======================== Project ========================
  const projectRead = computed(() => flags.value?.projectRead ?? false)
  const projectCreate = computed(() => flags.value?.projectCreate ?? false)
  const projectUpdate = computed(() => flags.value?.projectUpdate ?? false)
  const projectDelete = computed(() => flags.value?.projectDelete ?? false)
  const projectSubmit = computed(() => flags.value?.projectSubmit ?? false)
  const projectReview = computed(() => flags.value?.projectReview ?? false)
  const projectArchive = computed(() => flags.value?.projectArchive ?? false)
  const projectTerminate = computed(() => flags.value?.projectTerminate ?? false)
  const projectReportSubmit = computed(() => flags.value?.projectReportSubmit ?? false)
  const projectReportReview = computed(() => flags.value?.projectReportReview ?? false)
  const projectLifecycleReview = computed(() => flags.value?.projectLifecycleReview ?? false)
  const projectDocumentUpload = computed(() => flags.value?.projectDocumentUpload ?? false)
  const projectMemberManage = computed(() => flags.value?.projectMemberManage ?? false)

  // ======================== Fund ========================
  const fundRead = computed(() => flags.value?.fundRead ?? false)
  const fundBudgetCreate = computed(() => flags.value?.fundBudgetCreate ?? false)
  const fundBudgetReview = computed(() => flags.value?.fundBudgetReview ?? false)
  const fundArrivalCreate = computed(() => flags.value?.fundArrivalCreate ?? false)
  const fundArrivalConfirm = computed(() => flags.value?.fundArrivalConfirm ?? false)
  const fundReimbursementCreate = computed(() => flags.value?.fundReimbursementCreate ?? false)
  const fundReimbursementReview = computed(() => flags.value?.fundReimbursementReview ?? false)
  const fundWarningAdvanced = computed(() => flags.value?.fundWarningAdvanced ?? false)
  const fundStatistics = computed(() => flags.value?.fundStatistics ?? false)

  // ======================== Achievement ========================
  const achievementRead = computed(() => flags.value?.achievementRead ?? false)
  const achievementCreate = computed(() => flags.value?.achievementCreate ?? false)
  const achievementUpdate = computed(() => flags.value?.achievementUpdate ?? false)
  const achievementDelete = computed(() => flags.value?.achievementDelete ?? false)
  const achievementSubmit = computed(() => flags.value?.achievementSubmit ?? false)
  const achievementReview = computed(() => flags.value?.achievementReview ?? false)
  const achievementArchive = computed(() => flags.value?.achievementArchive ?? false)
  const achievementBatch = computed(() => flags.value?.achievementBatch ?? false)

  // ======================== Ethics ========================
  const ethicsRead = computed(() => flags.value?.ethicsRead ?? false)
  const ethicsApplicationSubmit = computed(() => flags.value?.ethicsApplicationSubmit ?? false)
  const ethicsPrecheck = computed(() => flags.value?.ethicsPrecheck ?? false)
  const ethicsAssign = computed(() => flags.value?.ethicsAssign ?? false)
  const ethicsReview = computed(() => flags.value?.ethicsReview ?? false)
  const ethicsDecision = computed(() => flags.value?.ethicsDecision ?? false)
  const ethicsCertificate = computed(() => flags.value?.ethicsCertificate ?? false)
  const ethicsCommitteeManage = computed(() => flags.value?.ethicsCommitteeManage ?? false)
  const ethicsArchive = computed(() => flags.value?.ethicsArchive ?? false)
  const ethicsStats = computed(() => flags.value?.ethicsStats ?? false)

  // ======================== System ========================
  const systemAdmin = computed(() => flags.value?.systemAdmin ?? false)

  // ======================== Legacy compatibility aliases ========================
  const canCreateProject = projectCreate
  const canManageProject = projectUpdate
  const canReviewProject = projectReview
  const canArchiveProject = projectArchive
  const canSubmitProjectReport = projectReportSubmit
  const canSubmitProjectLifecycle = projectSubmit
  const canReviewProjectLifecycle = projectLifecycleReview
  const canReadFund = fundRead
  const canSubmitFund = fundBudgetCreate
  const canSubmitReimbursement = fundReimbursementCreate
  const canReviewFund = fundReimbursementReview
  const canReadAchievement = achievementRead
  const canCreateAchievement = achievementCreate
  const canManageAchievement = achievementUpdate
  const canReviewAchievement = achievementReview
  const canArchiveAchievement = achievementArchive
  const canReadEthics = ethicsRead

  // Legacy page-level checks used by views
  const canAccessFundPage = (role, page) => {
    switch (page) {
      case 'budget-review':
        return fundBudgetReview.value
      case 'reimbursement-approval':
        return fundReimbursementReview.value
      case 'reimbursement-apply':
        return fundReimbursementCreate.value
      case 'arrival':
      case 'warning':
      case 'statistics':
        return fundWarningAdvanced.value || fundStatistics.value
      case 'overview':
      case 'budget':
      case 'reimbursement':
      default:
        return fundRead.value
    }
  }

  const canAccessRoute = (path) => {
    if (!path || path === '/' || path === '/login' || path === '/profile' || path === '/password') {
      return true
    }
    if (loaded.value && flags.value?.routeAccess) {
      return flags.value.routeAccess[path] !== false
    }
    return true
  }

  const fetchPermissions = async () => {
    if (loading.value) return
    loading.value = true
    try {
      const res = await request.get('/auth/permissions', { silent: true })
      flags.value = res.data
      loaded.value = true
    } catch (error) {
      console.error('Failed to load permissions:', error)
      flags.value = null
      loaded.value = false
    } finally {
      loading.value = false
    }
  }

  const clear = () => {
    flags.value = null
    loaded.value = false
    loading.value = false
  }

  return {
    flags, loaded, loading,
    projectRead, projectCreate, projectUpdate, projectDelete,
    projectSubmit, projectReview, projectArchive, projectTerminate,
    projectReportSubmit, projectReportReview, projectLifecycleReview, projectDocumentUpload, projectMemberManage,
    fundRead, fundBudgetCreate, fundBudgetReview, fundArrivalCreate,
    fundArrivalConfirm, fundReimbursementCreate, fundReimbursementReview,
    fundWarningAdvanced, fundStatistics,
    achievementRead, achievementCreate, achievementUpdate, achievementDelete,
    achievementSubmit, achievementReview, achievementArchive, achievementBatch,
    ethicsRead, ethicsApplicationSubmit, ethicsPrecheck, ethicsAssign,
    ethicsReview, ethicsDecision, ethicsCertificate, ethicsCommitteeManage,
    ethicsArchive, ethicsStats,
    systemAdmin,
    canCreateProject, canManageProject, canReviewProject, canArchiveProject,
    canSubmitProjectReport, canSubmitProjectLifecycle, canReviewProjectLifecycle,
    canReadFund, canSubmitFund, canSubmitReimbursement, canReviewFund,
    canReadAchievement, canCreateAchievement, canManageAchievement,
    canReviewAchievement, canArchiveAchievement, canReadEthics,
    canAccessFundPage, canAccessRoute,
    fetchPermissions, clear
  }
})
