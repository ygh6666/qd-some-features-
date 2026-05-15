import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore, ROLES } from '@/store/user'
import { usePermissionStore } from '@/store/permission'

const MainLayout = () => import('@/components/layout/MainLayout.vue')
const DashboardWrapper = () => import('@/views/dashboard/DashboardWrapper.vue')

const ProjectList = () => import('@/views/project/ProjectList.vue')
const ProjectReviewList = () => import('@/views/project/ProjectReviewList.vue')
const ProjectArchive = () => import('@/views/project/ProjectArchive.vue')
const ProjectApply = () => import('@/views/project/ProjectApply.vue')
const ProjectDetail = () => import('@/views/project/ProjectDetail.vue')
const ProjectChange = () => import('@/views/project/ProjectChange.vue')
const ProjectMidterm = () => import('@/views/project/ProjectMidterm.vue')
const ProjectFinish = () => import('@/views/project/ProjectFinish.vue')
const ProjectReview = () => import('@/views/project/ProjectReview.vue')
const MidtermList = () => import('@/views/project/MidtermList.vue')
const ChangeApproval = () => import('@/views/project/ChangeApproval.vue')
const FinishAcceptance = () => import('@/views/project/FinishAcceptance.vue')
const ProgressMonitor = () => import('@/views/project/ProgressMonitor.vue')
const ReportReview = () => import('@/views/project/ReportReview.vue')
const ReportSubmit = () => import('@/views/project/ReportSubmit.vue')
const ProjectProcessEngine = () => import('@/views/project/ProjectProcessEngine.vue')
const ProjectStatistics = () => import('@/views/dashboard/DashboardStatistics.vue')

const FundOverview = () => import('@/views/fund/FundOverview.vue')
const BudgetManage = () => import('@/views/fund/BudgetManage.vue')
const BudgetReview = () => import('@/views/fund/BudgetReview.vue')
const FundArrival = () => import('@/views/fund/FundArrival.vue')
const Reimbursement = () => import('@/views/fund/Reimbursement.vue')
const ReimbursementApply = () => import('@/views/fund/ReimbursementApply.vue')
const ReimbursementApproval = () => import('@/views/fund/ReimbursementApproval.vue')
const FundWarning = () => import('@/views/fund/FundWarning.vue')
const FundStatistics = () => import('@/views/fund/FundStatistics.vue')

const AchievementList = () => import('@/views/achievement/AchievementList.vue')
const AchievementRegister = () => import('@/views/achievement/AchievementRegister.vue')
const AchievementDetail = () => import('@/views/achievement/AchievementDetail.vue')
const AchievementArchive = () => import('@/views/achievement/AchievementArchive.vue')
const AchievementStatistics = () => import('@/views/achievement/AchievementStatistics.vue')

const EthicsHome = () => import('@/views/ethics/EthicsHome.vue')
const EthicsList = () => import('@/views/ethics/EthicsList.vue')
const EthicsPending = () => import('@/views/ethics/EthicsPending.vue')
const EthicsStats = () => import('@/views/ethics/EthicsStats.vue')
const EthicsAssign = () => import('@/views/ethics/EthicsAssign.vue')
const EthicsReview = () => import('@/views/ethics/EthicsReview.vue')
const EthicsDecision = () => import('@/views/ethics/EthicsDecision.vue')
const EthicsArchive = () => import('@/views/ethics/EthicsArchive.vue')
const EthicsCommittee = () => import('@/views/ethics/EthicsCommittee.vue')

const OrgManage = () => import('@/views/system/OrgManage.vue')
const UserManage = () => import('@/views/system/UserManage.vue')
const RoleManage = () => import('@/views/system/RoleManage.vue')
const DictManage = () => import('@/views/system/DictManage.vue')
const LogManage = () => import('@/views/system/LogManage.vue')
const MonitorManage = () => import('@/views/system/MonitorManage.vue')

const Login = () => import('@/views/Login.vue')
const NotFound = () => import('@/views/NotFound.vue')
const UserProfile = () => import('@/views/profile/UserProfile.vue')

const departmentHeadBlockedProjectRoutes = new Set([
  '/department/project/report-review',
  '/department/project/midterm-list',
  '/department/project/change-approval',
  '/department/project/finish-acceptance',
  '/department/project/midterm',
  '/department/project/change',
  '/department/project/finish'
])

const adminChildren = [
  { path: 'dashboard/:page', name: 'AdminDashboardPage', component: DashboardWrapper, meta: { title: '工作台' } },

  { path: 'project/list', name: 'AdminProjectList', component: ProjectList, meta: { title: '项目列表' } },
  { path: 'project/statistics', name: 'AdminProjectStatistics', component: ProjectStatistics, meta: { title: '统计分析' } },
  { path: 'project/review', name: 'AdminProjectReviewList', component: ProjectReviewList, meta: { title: '项目审核' } },
  { path: 'project/archive', name: 'AdminProjectArchive', component: ProjectArchive, meta: { title: '项目归档' } },
  { path: 'project/apply', name: 'AdminProjectApply', component: ProjectApply, meta: { title: '项目申报' } },
  { path: 'project/process-engine', name: 'AdminProjectProcessEngine', component: ProjectProcessEngine, meta: { title: '项目流程引擎' } },
  { path: 'project/detail/:id', name: 'AdminProjectDetail', component: ProjectDetail, meta: { title: '项目详情' } },
  { path: 'project/change/:id', name: 'AdminProjectChange', component: ProjectChange, meta: { title: '项目变更' } },
  { path: 'project/midterm/:id', name: 'AdminProjectMidterm', component: ProjectMidterm, meta: { title: '中期检查' } },
  { path: 'project/finish/:id', name: 'AdminProjectFinish', component: ProjectFinish, meta: { title: '结题申请' } },
  { path: 'project/review/:id', name: 'AdminProjectReview', component: ProjectReview, meta: { title: '项目审核' } },
  { path: 'project/midterm-list', name: 'AdminMidtermList', component: MidtermList, meta: { title: '中期检查' } },
  { path: 'project/change-approval', name: 'AdminChangeApproval', component: ChangeApproval, meta: { title: '变更审批' } },
  { path: 'project/finish-acceptance', name: 'AdminFinishAcceptance', component: FinishAcceptance, meta: { title: '结题验收' } },
  { path: 'project/progress-monitor', name: 'AdminProgressMonitor', component: ProgressMonitor, meta: { title: '进度监控' } },
  { path: 'project/report-review', name: 'AdminReportReview', component: ReportReview, meta: { title: '进展报告审核' } },
  { path: 'project/midterm', name: 'AdminMidtermListAlias', component: MidtermList, meta: { title: '中期检查' } },
  { path: 'project/change', name: 'AdminChangeApprovalAlias', component: ChangeApproval, meta: { title: '变更审批' } },
  { path: 'project/finish', name: 'AdminFinishAcceptanceAlias', component: FinishAcceptance, meta: { title: '结题验收' } },
  { path: 'project/monitor', name: 'AdminProgressMonitorAlias', component: ProgressMonitor, meta: { title: '进度监控' } },
  { path: 'project/:page', name: 'AdminProject', component: ProjectList, meta: { title: '项目管理' } },

  { path: 'fund/overview', name: 'AdminFundOverview', component: FundOverview, meta: { title: '经费概览' } },
  { path: 'fund/budget', name: 'AdminFundBudget', component: BudgetManage, meta: { title: '预算管理' } },
  { path: 'fund/arrival', name: 'AdminFundArrival', component: FundArrival, meta: { title: '到账登记' } },
  { path: 'fund/reimbursement', name: 'AdminFundReimbursement', component: Reimbursement, meta: { title: '报销管理' } },
  { path: 'fund/reimbursement-apply', name: 'AdminFundReimbursementApply', component: ReimbursementApply, meta: { title: '报销管理入口' } },
  { path: 'fund/reimbursement-approval', name: 'AdminFundReimbursementApproval', component: ReimbursementApproval, meta: { title: '报销审批' } },
  { path: 'fund/warning', name: 'AdminFundWarning', component: FundWarning, meta: { title: '预算预警' } },
  { path: 'fund/statistics', name: 'AdminFundStatistics', component: FundStatistics, meta: { title: '经费统计' } },
  { path: 'fund/:page', name: 'AdminFund', component: FundOverview, meta: { title: '经费管理' } },

  { path: 'achievement/list', name: 'AdminAchievementList', component: AchievementList, meta: { title: '成果列表' } },
  { path: 'achievement/register', name: 'AdminAchievementRegister', component: AchievementRegister, meta: { title: '成果登记' } },
  { path: 'achievement/edit/:id', name: 'AdminAchievementEdit', component: AchievementRegister, meta: { title: '编辑成果' } },
  { path: 'achievement/detail/:id', name: 'AdminAchievementDetail', component: AchievementDetail, meta: { title: '成果详情' } },
  { path: 'achievement/review/:id', name: 'AdminAchievementReview', component: AchievementDetail, meta: { title: '成果审核' } },
  { path: 'achievement/archive', name: 'AdminAchievementArchive', component: AchievementArchive, meta: { title: '成果归档' } },
  { path: 'achievement/stats', name: 'AdminAchievementStats', component: AchievementStatistics, meta: { title: '成果统计' } },
  { path: 'achievement/:page', name: 'AdminAchievement', component: AchievementList, meta: { title: '成果管理' } },

  { path: 'ethics/list', name: 'AdminEthicsList', component: EthicsList, meta: { title: '审查申请' } },
  { path: 'ethics/pending', name: 'AdminEthicsPending', component: EthicsList, meta: { title: '审查申请（待审筛选）' } },
  { path: 'ethics/stats', name: 'AdminEthicsStats', component: EthicsStats, meta: { title: '审查统计' } },
  { path: 'ethics/assign', name: 'AdminEthicsAssign', component: EthicsAssign, meta: { title: '任务分配' } },
  { path: 'ethics/review', name: 'AdminEthicsReview', component: EthicsReview, meta: { title: '伦理评审' } },
  { path: 'ethics/decision', name: 'AdminEthicsDecision', component: EthicsDecision, meta: { title: '审查决议' } },
  { path: 'ethics/archive', name: 'AdminEthicsArchive', component: EthicsArchive, meta: { title: '审查档案' } },
  { path: 'ethics/committee', name: 'AdminEthicsCommittee', component: EthicsCommittee, meta: { title: '委员管理' } },
  { path: 'ethics/:page', name: 'AdminEthics', component: EthicsHome, meta: { title: '伦理审查' } },

  { path: 'system/org', name: 'AdminSystemOrg', component: OrgManage, meta: { title: '组织机构' } },
  { path: 'system/user', name: 'AdminSystemUser', component: UserManage, meta: { title: '用户管理' } },
  { path: 'system/role', name: 'AdminSystemRole', component: RoleManage, meta: { title: '角色权限' } },
  { path: 'system/dict', name: 'AdminSystemDict', component: DictManage, meta: { title: '数据字典' } },
  { path: 'system/log', name: 'AdminSystemLog', component: LogManage, meta: { title: '系统日志' } },
  { path: 'system/monitor', name: 'AdminSystemMonitor', component: MonitorManage, meta: { title: '系统监控' } },
  { path: 'system/:page', name: 'AdminSystem', component: DashboardWrapper, meta: { title: '系统管理' } }
]

const managerChildren = [
  { path: 'dashboard/:page', name: 'ManagerDashboardPage', component: DashboardWrapper, meta: { title: '工作台' } },

  { path: 'project/list', name: 'ManagerProjectList', component: ProjectList, meta: { title: '项目列表' } },
  { path: 'project/statistics', name: 'ManagerProjectStatistics', component: ProjectStatistics, meta: { title: '统计分析' } },
  { path: 'project/archive', name: 'ManagerProjectArchive', component: ProjectArchive, meta: { title: '项目归档' } },

  { path: 'project/apply', name: 'ManagerProjectApply', component: ProjectApply, meta: { title: '项目申报' } },
  { path: 'project/process-engine', name: 'ManagerProjectProcessEngine', component: ProjectProcessEngine, meta: { title: '项目流程引擎' } },
  { path: 'project/detail/:id', name: 'ManagerProjectDetail', component: ProjectDetail, meta: { title: '项目详情' } },
  { path: 'project/change/:id', name: 'ManagerProjectChange', component: ProjectChange, meta: { title: '项目变更' } },
  { path: 'project/midterm/:id', name: 'ManagerProjectMidterm', component: ProjectMidterm, meta: { title: '中期检查' } },
  { path: 'project/finish/:id', name: 'ManagerProjectFinish', component: ProjectFinish, meta: { title: '结题申请' } },
  { path: 'project/review/:id', name: 'ManagerProjectReview', component: ProjectReview, meta: { title: '项目审核' } },
  { path: 'project/midterm-list', name: 'ManagerMidtermList', component: MidtermList, meta: { title: '中期检查' } },
  { path: 'project/change-approval', name: 'ManagerChangeApproval', component: ChangeApproval, meta: { title: '变更审批' } },
  { path: 'project/finish-acceptance', name: 'ManagerFinishAcceptance', component: FinishAcceptance, meta: { title: '结题验收' } },
  { path: 'project/progress-monitor', name: 'ManagerProgressMonitor', component: ProgressMonitor, meta: { title: '进度监控' } },
  { path: 'project/report-review', name: 'ManagerReportReview', component: ReportReview, meta: { title: '进展报告审核' } },
  { path: 'project/midterm', name: 'ManagerMidtermListAlias', component: MidtermList, meta: { title: '中期检查' } },
  { path: 'project/change', name: 'ManagerChangeApprovalAlias', component: ChangeApproval, meta: { title: '变更审批' } },
  { path: 'project/finish', name: 'ManagerFinishAcceptanceAlias', component: FinishAcceptance, meta: { title: '结题验收' } },
  { path: 'project/monitor', name: 'ManagerProgressMonitorAlias', component: ProgressMonitor, meta: { title: '进度监控' } },
  { path: 'project/:page', name: 'ManagerProject', component: ProjectList, meta: { title: '项目管理' } },

  { path: 'fund/overview', name: 'ManagerFundOverview', component: FundOverview, meta: { title: '经费概览' } },
  { path: 'fund/budget', name: 'ManagerFundBudget', component: BudgetManage, meta: { title: '预算管理' } },
  { path: 'fund/arrival', name: 'ManagerFundArrival', component: FundArrival, meta: { title: '到账登记' } },
  { path: 'fund/reimbursement', name: 'ManagerFundReimbursement', component: Reimbursement, meta: { title: '报销管理' } },
  { path: 'fund/reimbursement-apply', name: 'ManagerFundReimbursementApply', component: ReimbursementApply, meta: { title: '报销管理入口' } },
  { path: 'fund/reimbursement-approval', name: 'ManagerFundReimbursementApproval', component: ReimbursementApproval, meta: { title: '报销审批' } },
  { path: 'fund/warning', name: 'ManagerFundWarning', component: FundWarning, meta: { title: '预算预警' } },
  { path: 'fund/statistics', name: 'ManagerFundStatistics', component: FundStatistics, meta: { title: '经费统计' } },
  { path: 'fund/:page', name: 'ManagerFund', component: FundOverview, meta: { title: '经费管理' } },

  { path: 'achievement/list', name: 'ManagerAchievementList', component: AchievementList, meta: { title: '成果列表' } },
  { path: 'achievement/register', name: 'ManagerAchievementRegister', component: AchievementRegister, meta: { title: '成果登记' } },
  { path: 'achievement/edit/:id', name: 'ManagerAchievementEdit', component: AchievementRegister, meta: { title: '编辑成果' } },
  { path: 'achievement/detail/:id', name: 'ManagerAchievementDetail', component: AchievementDetail, meta: { title: '成果详情' } },
  { path: 'achievement/review/:id', name: 'ManagerAchievementReview', component: AchievementDetail, meta: { title: '成果审核' } },
  { path: 'achievement/archive', name: 'ManagerAchievementArchive', component: AchievementArchive, meta: { title: '成果归档' } },
  { path: 'achievement/stats', name: 'ManagerAchievementStats', component: AchievementStatistics, meta: { title: '成果统计' } },
  { path: 'achievement/:page', name: 'ManagerAchievement', component: AchievementList, meta: { title: '成果管理' } },

  { path: 'ethics/list', name: 'ManagerEthicsList', component: EthicsList, meta: { title: '审查申请' } },
  { path: 'ethics/pending', name: 'ManagerEthicsPending', component: EthicsList, meta: { title: '审查申请（待审筛选）' } },
  { path: 'ethics/stats', name: 'ManagerEthicsStats', component: EthicsStats, meta: { title: '审查统计' } },
  { path: 'ethics/assign', name: 'ManagerEthicsAssign', component: EthicsAssign, meta: { title: '任务分配' } },
  { path: 'ethics/review', name: 'ManagerEthicsReview', component: EthicsReview, meta: { title: '伦理评审' } },
  { path: 'ethics/decision', name: 'ManagerEthicsDecision', component: EthicsDecision, meta: { title: '审查决议' } },
  { path: 'ethics/archive', name: 'ManagerEthicsArchive', component: EthicsArchive, meta: { title: '审查档案' } },
  { path: 'ethics/:page', name: 'ManagerEthics', component: EthicsHome, meta: { title: '伦理审查' } }
]

const financeChildren = [
  { path: 'dashboard/:page', name: 'FinanceDashboardPage', component: DashboardWrapper, meta: { title: '工作台' } },
  { path: 'fund/overview', name: 'FinanceFundOverview', component: FundOverview, meta: { title: '经费概览' } },
  { path: 'fund/budget', name: 'FinanceFundBudget', component: BudgetManage, meta: { title: '预算管理' } },
  { path: 'fund/arrival', name: 'FinanceFundArrival', component: FundArrival, meta: { title: '到账登记' } },
  { path: 'fund/reimbursement', name: 'FinanceFundReimbursement', component: Reimbursement, meta: { title: '报销管理' } },
  { path: 'fund/reimbursement-apply', name: 'FinanceFundReimbursementApply', component: ReimbursementApply, meta: { title: '报销管理入口' } },
  { path: 'fund/reimbursement-approval', name: 'FinanceFundReimbursementApproval', component: ReimbursementApproval, meta: { title: '报销审批' } },
  { path: 'fund/warning', name: 'FinanceFundWarning', component: FundWarning, meta: { title: '预算预警' } },
  { path: 'fund/statistics', name: 'FinanceFundStatistics', component: FundStatistics, meta: { title: '经费统计' } },
  { path: 'fund/budget-review', name: 'FinanceFundBudgetReview', component: BudgetReview, meta: { title: '预算审核' } },
  { path: 'fund/:page', name: 'FinanceFund', component: FundOverview, meta: { title: '经费管理' } }
]

const departmentChildren = [
  { path: 'dashboard/:page', name: 'DeptDashboardPage', component: DashboardWrapper, meta: { title: '工作台' } },

  { path: 'project/list', name: 'DeptProjectList', component: ProjectList, meta: { title: '项目列表' } },
  { path: 'project/statistics', name: 'DeptProjectStatistics', component: ProjectStatistics, meta: { title: '统计分析' } },
  { path: 'project/review', name: 'DeptProjectReviewList', component: ProjectReviewList, meta: { title: '项目审核' } },
  { path: 'project/process-engine', name: 'DeptProjectProcessEngine', component: ProjectProcessEngine, meta: { title: '项目流程引擎' } },
  { path: 'project/detail/:id', name: 'DeptProjectDetail', component: ProjectDetail, meta: { title: '项目详情' } },
  { path: 'project/review/:id', name: 'DeptProjectReview', component: ProjectReview, meta: { title: '项目审核' } },
  { path: 'project/midterm-list', name: 'DeptMidtermList', component: MidtermList, meta: { title: '中期检查' } },
  { path: 'project/change-approval', name: 'DeptChangeApproval', component: ChangeApproval, meta: { title: '变更审批' } },
  { path: 'project/finish-acceptance', name: 'DeptFinishAcceptance', component: FinishAcceptance, meta: { title: '结题验收' } },
  { path: 'project/progress-monitor', name: 'DeptProgressMonitor', component: ProgressMonitor, meta: { title: '进度监控' } },
  { path: 'project/report-review', name: 'DeptReportReview', component: ReportReview, meta: { title: '进展报告审核' } },
  { path: 'project/midterm', name: 'DeptMidtermListAlias', component: MidtermList, meta: { title: '中期检查' } },
  { path: 'project/change', name: 'DeptChangeApprovalAlias', component: ChangeApproval, meta: { title: '变更审批' } },
  { path: 'project/finish', name: 'DeptFinishAcceptanceAlias', component: FinishAcceptance, meta: { title: '结题验收' } },
  { path: 'project/monitor', name: 'DeptProgressMonitorAlias', component: ProgressMonitor, meta: { title: '进度监控' } },
  { path: 'project/:page', name: 'DeptProject', component: ProjectList, meta: { title: '项目管理' } },

  { path: 'fund/overview', name: 'DeptFundOverview', component: FundOverview, meta: { title: '经费概览' } },
  { path: 'fund/budget', name: 'DeptFundBudget', component: BudgetManage, meta: { title: '预算管理' } },
  { path: 'fund/arrival', name: 'DeptFundArrival', component: FundArrival, meta: { title: '到账登记' } },
  { path: 'fund/reimbursement', name: 'DeptFundReimbursement', component: Reimbursement, meta: { title: '报销管理' } },
  { path: 'fund/reimbursement-apply', name: 'DeptFundReimbursementApply', component: ReimbursementApply, meta: { title: '报销管理入口' } },
  { path: 'fund/reimbursement-approval', name: 'DeptFundReimbursementApproval', component: ReimbursementApproval, meta: { title: '报销审批' } },
  { path: 'fund/statistics', name: 'DeptFundStatistics', component: FundStatistics, meta: { title: '经费统计' } },
  { path: 'fund/:page', name: 'DeptFund', component: FundOverview, meta: { title: '经费管理' } },

  { path: 'achievement/list', name: 'DeptAchievementList', component: AchievementList, meta: { title: '成果列表' } },
  { path: 'achievement/detail/:id', name: 'DeptAchievementDetail', component: AchievementDetail, meta: { title: '成果详情' } },
  { path: 'achievement/stats', name: 'DeptAchievementStats', component: AchievementStatistics, meta: { title: '成果统计' } },
  { path: 'achievement/:page', name: 'DeptAchievement', component: AchievementList, meta: { title: '成果管理' } }
]

const researcherChildren = [
  { path: 'dashboard/:page', name: 'ResearcherDashboardPage', component: DashboardWrapper, meta: { title: '工作台' } },

  { path: 'project/list', name: 'ResearcherProjectList', component: ProjectList, meta: { title: '我的项目' } },
  { path: 'project/archive', name: 'ResearcherProjectArchive', component: ProjectArchive, meta: { title: '项目归档' } },
  { path: 'project/statistics', name: 'ResearcherProjectStatistics', component: ProjectStatistics, meta: { title: '统计分析' } },
  { path: 'project/apply', name: 'ResearcherProjectApply', component: ProjectApply, meta: { title: '项目申报' } },
  { path: 'project/detail/:id', name: 'ResearcherProjectDetail', component: ProjectDetail, meta: { title: '项目详情' } },
  { path: 'project/change/:id', name: 'ResearcherProjectChange', component: ProjectChange, meta: { title: '项目变更' } },
  { path: 'project/midterm/:id', name: 'ResearcherProjectMidterm', component: ProjectMidterm, meta: { title: '中期检查' } },
  { path: 'project/finish/:id', name: 'ResearcherProjectFinish', component: ProjectFinish, meta: { title: '结题申请' } },
  { path: 'project/midterm-list', name: 'ResearcherMidtermList', component: MidtermList, meta: { title: '中期检查' } },
  { path: 'project/progress-monitor', name: 'ResearcherProgressMonitor', component: ProgressMonitor, meta: { title: '进度监控' } },
  { path: 'project/report-review', name: 'ResearcherReportReview', component: ReportSubmit, meta: { title: '提交进展报告' } },
  { path: 'project/midterm', name: 'ResearcherMidtermListAlias', component: MidtermList, meta: { title: '中期检查' } },
  { path: 'project/change', name: 'ResearcherChangeApprovalAlias', component: ChangeApproval, meta: { title: '变更审批' } },
  { path: 'project/finish', name: 'ResearcherFinishAcceptanceAlias', component: FinishAcceptance, meta: { title: '结题验收' } },
  { path: 'project/monitor', name: 'ResearcherProgressMonitorAlias', component: ProgressMonitor, meta: { title: '进度监控' } },
  { path: 'project/:page', name: 'ResearcherProject', component: ProjectList, meta: { title: '项目管理' } },

  { path: 'fund/overview', name: 'ResearcherFundOverview', component: FundOverview, meta: { title: '经费概览' } },
  { path: 'fund/budget', name: 'ResearcherFundBudget', component: BudgetManage, meta: { title: '预算管理' } },
  { path: 'fund/reimbursement', name: 'ResearcherFundReimbursement', component: Reimbursement, meta: { title: '报销管理' } },
  { path: 'fund/reimbursement-apply', name: 'ResearcherFundReimbursementApply', component: ReimbursementApply, meta: { title: '报销管理入口' } },
  { path: 'fund/statistics', name: 'ResearcherFundStatistics', component: FundStatistics, meta: { title: '经费统计' } },
  { path: 'fund/:page', name: 'ResearcherFund', component: FundOverview, meta: { title: '经费管理' } },

  { path: 'achievement/list', name: 'ResearcherAchievementList', component: AchievementList, meta: { title: '我的成果' } },
  { path: 'achievement/register', name: 'ResearcherAchievementRegister', component: AchievementRegister, meta: { title: '成果登记' } },
  { path: 'achievement/edit/:id', name: 'ResearcherAchievementEdit', component: AchievementRegister, meta: { title: '编辑成果' } },
  { path: 'achievement/detail/:id', name: 'ResearcherAchievementDetail', component: AchievementDetail, meta: { title: '成果详情' } },
  { path: 'achievement/:page', name: 'ResearcherAchievement', component: AchievementList, meta: { title: '成果管理' } }
]

const ethicsChildren = [
  { path: 'dashboard/:page', name: 'EthicsDashboardPage', component: DashboardWrapper, meta: { title: '工作台' } },
  { path: 'review/list', name: 'EthicsList', component: EthicsList, meta: { title: '审查申请' } },
  { path: 'review/pending', name: 'EthicsPending', component: EthicsPending, meta: { title: '审查申请（待审筛选）' } },
  { path: 'review/assign', name: 'EthicsAssign', component: EthicsAssign, meta: { title: '任务分配' } },
  { path: 'review/review', name: 'EthicsReview', component: EthicsReview, meta: { title: '伦理评审' } },
  { path: 'review/decision', name: 'EthicsDecision', component: EthicsDecision, meta: { title: '审查决议' } },
  { path: 'review/archive', name: 'EthicsArchive', component: EthicsArchive, meta: { title: '审查档案' } },
  { path: 'review/stats', name: 'EthicsStats', component: EthicsStats, meta: { title: '审查统计' } },
  { path: 'manage/committee', name: 'EthicsCommittee', component: EthicsCommittee, meta: { title: '委员管理' } },
  { path: 'ethics/:page', name: 'EthicsOther', component: EthicsReview, meta: { title: '伦理评审' } }
]

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/admin',
    name: 'Admin',
    component: MainLayout,
    meta: { title: '系统管理', requiresAuth: true, roles: ['admin'] },
    redirect: '/admin/system/user',
    children: adminChildren
  },
  {
    path: '/research-manager',
    name: 'ResearchManager',
    component: MainLayout,
    meta: { title: '科研管理', requiresAuth: true, roles: ['research_manager'] },
    redirect: '/research-manager/dashboard/overview',
    children: managerChildren
  },
  {
    path: '/finance',
    name: 'Finance',
    component: MainLayout,
    meta: { title: '财务管理', requiresAuth: true, roles: ['finance_staff'] },
    redirect: '/finance/dashboard/overview',
    children: financeChildren
  },
  {
    path: '/department',
    name: 'Department',
    component: MainLayout,
    meta: { title: '科室管理', requiresAuth: true, roles: ['department_head'] },
    redirect: '/department/dashboard/overview',
    children: departmentChildren
  },
  {
    path: '/researcher',
    name: 'Researcher',
    component: MainLayout,
    meta: { title: '科研工作台', requiresAuth: true, roles: ['researcher'] },
    redirect: '/researcher/dashboard/overview',
    children: researcherChildren
  },
  {
    path: '/ethics',
    name: 'Ethics',
    component: MainLayout,
    meta: { title: '伦理审查', requiresAuth: true, roles: ['ethics_committee'] },
    redirect: '/ethics/dashboard/overview',
    children: ethicsChildren
  },
  {
    path: '/profile',
    component: MainLayout,
    meta: { title: '个人中心', requiresAuth: true },
    children: [
      { path: '', name: 'UserProfile', component: UserProfile, meta: { title: '个人中心', requiresAuth: true } }
    ]
  },
  {
    path: '/password',
    component: MainLayout,
    meta: { title: '修改密码', requiresAuth: true },
    children: [
      { path: '', name: 'UserPassword', component: UserProfile, meta: { title: '修改密码', requiresAuth: true } }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: NotFound,
    meta: { title: '页面未找到', requiresAuth: false }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 医院科研项目管理系统` : '医院科研项目管理系统'

  const userStore = useUserStore()

  if (!to.meta.requiresAuth) {
    if (to.path === '/login' && userStore.isLoggedIn) {
      next(userStore.homeRoute)
      return
    }
    next()
    return
  }

  if (!userStore.isLoggedIn) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  if (!userStore.menusLoaded) {
    try {
      await userStore.fetchMenus()
    } catch (error) {
      console.error('加载菜单失败:', error)
      if (!userStore.isLoggedIn) {
        next({ path: '/login' })
        return
      }
      next()
      return
    }
  }

  const permStore = usePermissionStore()
  if (!permStore.loaded && !permStore.loading) {
    try {
      await permStore.fetchPermissions()
    } catch (error) {
      console.error('加载权限失败:', error)
    }
  }

  if (to.meta.roles && to.meta.roles.length > 0 && !userStore.hasAnyRole(to.meta.roles)) {
    next(userStore.homeRoute)
    return
  }

  if (userStore.userRole === ROLES.DEPARTMENT_HEAD && departmentHeadBlockedProjectRoutes.has(to.path)) {
    next(userStore.homeRoute)
    return
  }

  if (!permStore.canAccessRoute(to.path)) {
    next(userStore.homeRoute)
    return
  }

  if (to.path.startsWith('/finance/fund/budget-review') && !permStore.fundBudgetReview) {
    next(userStore.homeRoute)
    return
  }

  if (to.path.startsWith('/finance/fund/reimbursement-approval') && !permStore.fundReimbursementReview) {
    next(userStore.homeRoute)
    return
  }

  if (userStore.userRole === ROLES.ADMIN && to.path === '/admin/dashboard/overview') {
    next('/admin/system/user')
    return
  }

  next()
})

export default router
