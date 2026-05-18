<template>
  <div class="ethics-archive-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">审查档案管理</h2>
      <p class="page-desc">管理伦理审查项目的完整档案，包含批件管理、归档、查询和导出（仅审查决议或伦理评审完成后的项目）</p>
    </div>

    <!-- 搜索筛选 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline class="filter-form">
        <el-form-item label="档案编号">
          <el-input v-model="filterForm.archiveNo" placeholder="请输入档案编号" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="filterForm.projectName" placeholder="请输入项目名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="filterForm.leader" placeholder="请输入负责人" clearable style="width: 120px" />
        </el-form-item>
        <el-form-item label="档案状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="进行中" value="ongoing" />
            <el-option label="已归档" value="archived" />
            <el-option label="已结题" value="completed" />
          </el-select>
        </el-form-item>
        <el-form-item label="批件状态">
          <el-select v-model="filterForm.certStatus" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="有效" value="valid" />
            <el-option label="即将过期" value="expiring" />
            <el-option label="已过期" value="expired" />
            <el-option label="已撤销" value="revoked" />
            <el-option label="未生成" value="none" />
          </el-select>
        </el-form-item>
        <el-form-item label="归档年份">
          <el-select v-model="filterForm.year" placeholder="全部年份" clearable style="width: 120px">
            <el-option label="2024年" value="2024" />
            <el-option label="2023年" value="2023" />
            <el-option label="2022年" value="2022" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="4">
        <div class="stat-item total">
          <div class="stat-icon"><el-icon><Folder /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.total }}</div>
            <div class="stat-label">档案总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item ongoing">
          <div class="stat-icon"><el-icon><Loading /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.ongoing }}</div>
            <div class="stat-label">进行中</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item archived">
          <div class="stat-icon"><el-icon><FolderChecked /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.archived }}</div>
            <div class="stat-label">已归档</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item completed">
          <div class="stat-icon"><el-icon><CircleCheck /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.completed }}</div>
            <div class="stat-label">已结题</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item cert-valid">
          <div class="stat-icon"><el-icon><Document /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.certValid }}</div>
            <div class="stat-label">有效批件</div>
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item cert-expiring">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.certExpiring }}</div>
            <div class="stat-label">即将过期</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 档案列表 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>档案列表</span>
          <div class="header-actions">
            <el-button type="success" size="small" :icon="Download" @click="handleBatchExport">批量导出</el-button>
          </div>
        </div>
      </template>

      <el-table :data="filteredArchiveList" stripe style="width: 100%" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="archive-detail">
              <h4>档案材料清单</h4>
              <el-table :data="row.documents" size="small" border>
                <el-table-column prop="name" label="文件名称" min-width="200" />
                <el-table-column prop="type" label="文件类型" width="120" />
                <el-table-column prop="uploadTime" label="上传时间" width="160" />
                <el-table-column prop="uploader" label="上传人" width="100" />
                <el-table-column label="操作" width="120">
                  <template #default>
                    <el-button type="primary" link size="small">预览</el-button>
                    <el-button type="success" link size="small">下载</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="archiveNo" label="档案编号" width="150" />
        <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="leader" label="负责人" width="90" />
        <el-table-column prop="department" label="所属科室" width="100" />
        <el-table-column prop="decisionResult" label="审查结果" width="100">
          <template #default="{ row }">
            <el-tag :type="getDecisionTag(row.decisionResult)" size="small">
              {{ getDecisionText(row.decisionResult) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="certNo" label="批件编号" width="150">
          <template #default="{ row }">
            <span v-if="row.certNo">{{ row.certNo }}</span>
            <el-tag v-else type="info" size="small">未生成</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="certStatus" label="批件状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.certStatus" :type="getCertStatusTag(row.certStatus)" size="small" effect="dark">
              {{ getCertStatusText(row.certStatus) }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="档案状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)" size="small" effect="dark">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
            <el-button type="success" link size="small" @click="handleDownloadAll(row)">下载</el-button>
            <el-button
              type="warning"
              link
              size="small"
              @click="handleGenerateCert(row)"
              v-if="canGenerateCertificate(row)"
            >
              生成批件
            </el-button>
            <el-button type="info" link size="small" @click="handleViewCert(row)" v-if="row.certNo">查看批件</el-button>
            <el-button type="danger" link size="small" @click="handleRevokeCert(row)" v-if="row.certStatus === 'valid'">撤销批件</el-button>
            <el-button type="warning" link size="small" @click="handleArchive(row)" v-if="row.status === 'ongoing'">归档</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <!-- 查看档案对话框 -->
    <el-dialog v-model="viewDialogVisible" title="档案详情" width="900px" top="5vh">
      <div v-if="currentArchive">
        <div class="section">
          <h4 class="section-title">基本信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="档案编号">{{ currentArchive.archiveNo }}</el-descriptions-item>
            <el-descriptions-item label="申请编号">{{ currentArchive.applicationNo }}</el-descriptions-item>
            <el-descriptions-item label="项目名称" :span="2">{{ currentArchive.projectName }}</el-descriptions-item>
            <el-descriptions-item label="项目负责人">{{ currentArchive.leader }}</el-descriptions-item>
            <el-descriptions-item label="所属科室">{{ currentArchive.department }}</el-descriptions-item>
            <el-descriptions-item label="研究类型">{{ currentArchive.researchType }}</el-descriptions-item>
            <el-descriptions-item label="审查结果">
              <el-tag :type="getDecisionTag(currentArchive.decisionResult)" size="small">{{ getDecisionText(currentArchive.decisionResult) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="批件编号">{{ currentArchive.certNo || '未生成' }}</el-descriptions-item>
            <el-descriptions-item label="批件状态">
              <el-tag v-if="currentArchive.certStatus" :type="getCertStatusTag(currentArchive.certStatus)" size="small">{{ getCertStatusText(currentArchive.certStatus) }}</el-tag>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="有效期至">{{ currentArchive.validUntil || '-' }}</el-descriptions-item>
            <el-descriptions-item label="档案状态">
              <el-tag :type="getStatusTag(currentArchive.status)" size="small">{{ getStatusText(currentArchive.status) }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="section">
          <h4 class="section-title">审查历程</h4>
          <el-timeline>
            <el-timeline-item v-for="(item, index) in currentArchive.timeline" :key="index" :timestamp="item.time" :type="item.type" placement="top">
              <el-card shadow="never" class="timeline-card">
                <h4>{{ item.title }}</h4>
                <p>{{ item.content }}</p>
                <p class="timeline-operator">操作人：{{ item.operator }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>
        <div class="section">
          <h4 class="section-title">档案材料</h4>
          <el-table :data="currentArchive.documents" size="small" border>
            <el-table-column prop="name" label="文件名称" min-width="200" />
            <el-table-column prop="type" label="文件类型" width="120" />
            <el-table-column prop="category" label="材料分类" width="120" />
            <el-table-column prop="uploadTime" label="上传时间" width="160" />
            <el-table-column prop="uploader" label="上传人" width="100" />
            <el-table-column label="操作" width="120">
              <template #default>
                <el-button type="primary" link size="small">预览</el-button>
                <el-button type="success" link size="small">下载</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button type="success" @click="handleDownloadAll(currentArchive)">下载全部材料</el-button>
      </template>
    </el-dialog>

    <!-- 查看批件对话框 -->
    <el-dialog v-model="certDialogVisible" title="伦理批件详情" width="800px" top="5vh">
      <div class="certificate-preview" v-if="currentCertificate && currentCertificate.certificateNo">
        <div class="cert-header">
          <h2>伦理审查批件</h2>
          <p class="cert-no">批件编号：{{ currentCertificate.certificateNo }}</p>
        </div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="项目名称" :span="2">{{ currentCertificate.projectName }}</el-descriptions-item>
          <el-descriptions-item label="申请编号">{{ currentCertificate.applicationNo }}</el-descriptions-item>
          <el-descriptions-item label="研究类型">{{ currentCertificate.researchType }}</el-descriptions-item>
          <el-descriptions-item label="项目负责人">{{ currentCertificate.leader }}</el-descriptions-item>
          <el-descriptions-item label="所属科室">{{ currentCertificate.department }}</el-descriptions-item>
          <el-descriptions-item label="审查日期">{{ currentCertificate.approvalDate }}</el-descriptions-item>
          <el-descriptions-item label="有效期至">{{ currentCertificate.validUntil }}</el-descriptions-item>
        </el-descriptions>
        <div class="cert-decision">
          <h4>审查决议</h4>
          <p>{{ currentCertificate.decisionComment || '经伦理委员会审查，该研究符合伦理要求，同意开展。' }}</p>
        </div>
        <div class="cert-footer">
          <div class="cert-seal">
            <p>伦理委员会（盖章）</p>
            <div class="seal-placeholder">[电子印章]</div>
          </div>
          <div class="cert-sign">
            <p>主任委员签字：{{ currentCertificate.chairman || '王建国' }}</p>
            <p>日期：{{ currentCertificate.approvalDate }}</p>
          </div>
        </div>
        <div class="cert-notes">
          <h4>注意事项</h4>
          <ol>
            <li>本批件仅对上述研究项目有效</li>
            <li>研究过程中如有重大变更，须重新申请伦理审查</li>
            <li>批件有效期届满前30天，如需继续研究，应申请延期审查</li>
            <li>研究结束后应及时提交结题报告</li>
          </ol>
        </div>
      </div>
      <template #footer>
        <el-button @click="certDialogVisible = false">关闭</el-button>
        <el-button type="success" @click="handleDownloadCert">下载批件</el-button>
        <el-button type="primary" @click="handlePrintCert">打印批件</el-button>
      </template>
    </el-dialog>

    <!-- 生成批件对话框 -->
    <el-dialog v-model="generateCertDialogVisible" title="生成伦理批件" width="500px">
      <el-form :model="certForm" label-width="100px">
        <el-form-item label="档案编号"><el-input :value="currentArchive?.archiveNo" disabled /></el-form-item>
        <el-form-item label="项目名称"><el-input :value="currentArchive?.projectName" disabled /></el-form-item>
        <el-form-item label="有效期">
          <el-date-picker v-model="certForm.validUntil" type="date" placeholder="选择有效期至" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="certForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="generateCertDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmGenerateCert">确认生成</el-button>
      </template>
    </el-dialog>

    <!-- 撤销批件对话框 -->
    <el-dialog v-model="revokeDialogVisible" title="撤销批件" width="500px">
      <el-form :model="revokeForm" label-width="100px">
        <el-alert title="撤销批件后，该项目将无法继续开展研究，请谨慎操作！" type="warning" :closable="false" show-icon style="margin-bottom: 20px" />
        <el-form-item label="批件编号"><el-input :value="currentArchive?.certNo" disabled /></el-form-item>
        <el-form-item label="撤销原因">
          <el-select v-model="revokeForm.reason" placeholder="请选择撤销原因" style="width: 100%">
            <el-option label="违反伦理规范" value="violation" />
            <el-option label="研究方案重大变更" value="change" />
            <el-option label="安全性问题" value="safety" />
            <el-option label="申请人主动撤销" value="voluntary" />
            <el-option label="其他原因" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="详细说明">
          <el-input v-model="revokeForm.description" type="textarea" :rows="3" placeholder="请详细说明撤销原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="revokeDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleConfirmRevoke">确认撤销</el-button>
      </template>
    </el-dialog>

    <!-- 归档对话框 -->
    <el-dialog v-model="archiveDialogVisible" title="档案归档" width="500px">
      <el-form :model="archiveForm" label-width="100px">
        <el-alert title="归档后档案将被锁定，无法再添加或修改材料" type="warning" :closable="false" show-icon style="margin-bottom: 20px" />
        <el-form-item label="档案编号"><el-input :value="currentArchive?.archiveNo" disabled /></el-form-item>
        <el-form-item label="项目名称"><el-input :value="currentArchive?.projectName" disabled /></el-form-item>
        <el-form-item label="归档类型">
          <el-select v-model="archiveForm.archiveType" placeholder="请选择归档类型" style="width: 100%">
            <el-option label="正常结题归档" value="normal" />
            <el-option label="提前终止归档" value="terminated" />
            <el-option label="撤销归档" value="revoked" />
          </el-select>
        </el-form-item>
        <el-form-item label="归档说明">
          <el-input v-model="archiveForm.description" type="textarea" :rows="3" placeholder="请输入归档说明" />
        </el-form-item>
        <el-form-item label="材料完整性">
          <el-checkbox-group v-model="archiveForm.checklist">
            <el-checkbox label="申请材料">申请材料</el-checkbox>
            <el-checkbox label="审查意见">审查意见</el-checkbox>
            <el-checkbox label="伦理批件">伦理批件</el-checkbox>
            <el-checkbox label="知情同意书">知情同意书</el-checkbox>
            <el-checkbox label="结题报告">结题报告</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="archiveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmArchive">确认归档</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Download, Folder, Loading, FolderChecked, CircleCheck, Document, Warning } from '@element-plus/icons-vue'
import {
  getArchiveList,
  getArchiveDetail,
  getCertificateDetail,
  archiveProject,
  downloadArchive,
  batchExportArchives,
  generateCertificate,
  downloadCertificate,
  printCertificate,
  revokeCertificate
} from '@/api/ethics'

const viewDialogVisible = ref(false)
const certDialogVisible = ref(false)
const generateCertDialogVisible = ref(false)
const revokeDialogVisible = ref(false)
const archiveDialogVisible = ref(false)
const currentArchive = ref(null)
const currentCertificate = ref(null)
const selectedRows = ref([])
const loading = ref(false)

const filterForm = reactive({
  archiveNo: '', projectName: '', leader: '', status: '', certStatus: '', year: ''
})
const pagination = reactive({ page: 1, pageSize: 10, total: 0 })
const stats = reactive({ total: 0, ongoing: 0, archived: 0, completed: 0, certValid: 0, certExpiring: 0 })
const certForm = reactive({ validUntil: '', remark: '' })
const revokeForm = reactive({ reason: '', description: '' })
const archiveForm = reactive({ archiveType: '', description: '', checklist: [] })

// 档案列表 - 从后端API获取
const archiveList = ref([])

// 从后端加载档案列表
const loadArchiveList = async () => {
  loading.value = true
  try {
    const params = {
      status: filterForm.status,
      keyword: filterForm.projectName || filterForm.archiveNo || filterForm.leader,
      year: filterForm.year,
      page: pagination.page,
      pageSize: pagination.pageSize
    }
    const res = await getArchiveList(params)
    const data = res.data || res
    archiveList.value = data.list || []
    pagination.total = data.total || 0
    updateStats()
  } catch (error) {
    console.error('加载档案列表失败:', error)
    archiveList.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

const filteredArchiveList = computed(() => {
  return archiveList.value.filter(item => {
    const matchNo = !filterForm.archiveNo || (item.archiveNo && item.archiveNo.includes(filterForm.archiveNo))
    const matchName = !filterForm.projectName || (item.projectName && item.projectName.includes(filterForm.projectName))
    const matchLeader = !filterForm.leader || (item.leader && item.leader.includes(filterForm.leader))
    const matchCert = !filterForm.certStatus || (filterForm.certStatus === 'none' ? !item.certStatus : item.certStatus === filterForm.certStatus)
    return matchNo && matchName && matchLeader && matchCert
  })
})

const updateStats = () => {
  const list = archiveList.value
  stats.total = list.length
  stats.ongoing = list.filter(a => a.status === 'ongoing').length
  stats.archived = list.filter(a => a.status === 'archived').length
  stats.completed = list.filter(a => a.status === 'completed').length
  stats.certValid = list.filter(a => a.certStatus === 'valid').length
  stats.certExpiring = list.filter(a => a.certStatus === 'expiring').length
}

const getStatusTag = (s) => ({ ongoing: 'primary', archived: 'warning', completed: 'success' })[s] || 'info'
const getStatusText = (s) => ({ ongoing: '进行中', archived: '已归档', completed: '已结题' })[s] || s
const getDecisionTag = (r) => ({ approved: 'success', conditional: 'warning', resubmit: 'info', rejected: 'danger' })[r] || 'info'
const getDecisionText = (r) => ({ approved: '已通过', conditional: '有条件通过', resubmit: '需修改', rejected: '未通过' })[r] || r || '-'
const getCertStatusTag = (s) => ({ valid: 'success', expiring: 'warning', expired: 'info', revoked: 'danger' })[s] || 'info'
const getCertStatusText = (s) => ({ valid: '有效', expiring: '即将过期', expired: '已过期', revoked: '已撤销' })[s] || s
const canGenerateCertificate = (row) => {
  if (!row || row.certNo) {
    return false
  }

  const decisionResult = String(row.decisionResult || '').toLowerCase()
  const applicationStatus = String(row.applicationStatus || '').toLowerCase()
  const needDecision = row.needDecision

  if (decisionResult === 'approved' || decisionResult === 'conditional') {
    return true
  }

  return needDecision === false && applicationStatus === 'approved'
}

const handleSearch = () => {
  pagination.page = 1
  loadArchiveList()
}
const handleReset = () => {
  Object.assign(filterForm, { archiveNo: '', projectName: '', leader: '', status: '', certStatus: '', year: '' })
  pagination.page = 1
  loadArchiveList()
}
const handleSelectionChange = (rows) => { selectedRows.value = rows }

const handleView = async (row) => {
  try {
    const res = await getArchiveDetail(row.id)
    currentArchive.value = res.data || row
    viewDialogVisible.value = true
  } catch (error) {
    currentArchive.value = row
    viewDialogVisible.value = true
  }
}

const handleDownloadAll = async (row) => {
  try {
    const res = await downloadArchive(row?.id)
    const blob = new Blob([res], { type: 'application/octet-stream' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `档案_${row?.archiveNo}.zip`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success(`正在下载档案：${row?.archiveNo}`)
  } catch (error) {
    ElMessage.error('下载失败：' + (error.message || '未知错误'))
  }
}

const downloadBlobFile = (blob, filename) => {
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}

const openBlobForPrint = (blob) => {
  const url = window.URL.createObjectURL(blob)
  const win = window.open(url, '_blank')
  if (!win) {
    window.URL.revokeObjectURL(url)
    throw new Error('print window blocked')
  }

  const revoke = () => window.URL.revokeObjectURL(url)
  win.addEventListener('load', () => {
    win.print()
    setTimeout(revoke, 1000)
  }, { once: true })
}

const loadCertificateDetail = async (row) => {
  const certId = row?.certId || row?.certificateId || row?.id
  if (!certId) {
    throw new Error('未找到批件信息')
  }
  const res = await getCertificateDetail(certId)
  return res.data || row
}

const handleViewCert = async (row) => {
  currentArchive.value = row
  currentCertificate.value = null
  try {
    currentCertificate.value = await loadCertificateDetail(row)
  } catch (error) {
    currentCertificate.value = {
      ...row,
      certificateNo: row?.certNo,
      decisionComment: row?.decisionComment,
      chairman: row?.chairman,
      approvalDate: row?.approvalDate,
      validUntil: row?.validUntil
    }
  }
  certDialogVisible.value = true
}
const handleDownloadCert = async () => {
  const certificateId = currentCertificate.value?.id || currentArchive.value?.certId || currentArchive.value?.id
  if (!certificateId) {
    ElMessage.warning('未找到批件信息')
    return
  }

  try {
    const res = await downloadCertificate(certificateId)
    const filename = `${currentCertificate.value?.certificateNo || currentArchive.value?.certNo || currentArchive.value?.archiveNo || 'ethics-certificate'}.pdf`
    downloadBlobFile(new Blob([res], { type: 'application/pdf' }), filename)
    ElMessage.success('批件下载成功')
  } catch (error) {
    ElMessage.error('批件下载失败：' + (error.message || '未知错误'))
  }
}

const handlePrintCert = async () => {
  const certificateId = currentCertificate.value?.id || currentArchive.value?.certId || currentArchive.value?.id
  if (!certificateId) {
    ElMessage.warning('未找到批件信息')
    return
  }

  try {
    const res = await printCertificate(certificateId)
    openBlobForPrint(new Blob([res], { type: 'application/pdf' }))
    ElMessage.success('已打开打印预览')
  } catch (error) {
    ElMessage.error('批件打印失败：' + (error.message || '未知错误'))
  }
}
const handleGenerateCert = (row) => {
  currentArchive.value = row
  Object.assign(certForm, { validUntil: '', remark: '' })
  generateCertDialogVisible.value = true
}

const handleConfirmGenerateCert = async () => {
  if (!certForm.validUntil) { ElMessage.warning('请选择有效期'); return }
  try {
    const validUntilStr = typeof certForm.validUntil === 'string'
      ? certForm.validUntil
      : certForm.validUntil.toISOString().split('T')[0]
    await generateCertificate(currentArchive.value.id, {
      validUntil: validUntilStr,
      remark: certForm.remark
    })
    ElMessage.success('伦理批件已生成')
    generateCertDialogVisible.value = false
    loadArchiveList()
  } catch (error) {
    ElMessage.error('生成批件失败：' + (error.message || '未知错误'))
  }
}

const handleRevokeCert = (row) => {
  currentArchive.value = row
  Object.assign(revokeForm, { reason: '', description: '' })
  revokeDialogVisible.value = true
}

const handleConfirmRevoke = async () => {
  if (!revokeForm.reason) { ElMessage.warning('请选择撤销原因'); return }
  ElMessageBox.confirm('确认撤销该批件？此操作不可恢复！', '撤销确认', {
    confirmButtonText: '确认撤销', cancelButtonText: '取消', type: 'error'
  }).then(async () => {
    try {
      await revokeCertificate(currentArchive.value.id, {
        reason: revokeForm.reason,
        description: revokeForm.description
      })
      ElMessage.success('批件已撤销')
      revokeDialogVisible.value = false
      currentCertificate.value = null
      loadArchiveList()
    } catch (error) {
      ElMessage.error('撤销失败：' + (error.message || '未知错误'))
    }
  }).catch(() => {})
}

const handleArchive = (row) => {
  currentArchive.value = row
  Object.assign(archiveForm, { archiveType: '', description: '', checklist: [] })
  archiveDialogVisible.value = true
}

const handleConfirmArchive = async () => {
  if (!archiveForm.archiveType) { ElMessage.warning('请选择归档类型'); return }
  ElMessageBox.confirm('确认归档该项目？归档后将无法修改！', '归档确认', {
    confirmButtonText: '确认归档', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    try {
      await archiveProject(currentArchive.value.id, {
        remark: `归档类型：${archiveForm.archiveType}，说明：${archiveForm.description}`
      })
      ElMessage.success('档案已归档')
      archiveDialogVisible.value = false
      loadArchiveList()
    } catch (error) {
      ElMessage.error('归档失败：' + (error.message || '未知错误'))
    }
  }).catch(() => {})
}

const handleBatchExport = async () => {
  if (selectedRows.value.length === 0) { ElMessage.warning('请先选择要导出的档案'); return }
  try {
    const ids = selectedRows.value.map(r => r.id)
    const res = await batchExportArchives(ids)
    const blob = new Blob([res], { type: 'application/octet-stream' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `档案批量导出.zip`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success(`正在导出 ${selectedRows.value.length} 个档案`)
  } catch (error) {
    ElMessage.error('导出失败：' + (error.message || '未知错误'))
  }
}

onMounted(() => { loadArchiveList() })
</script>

<style scoped>
.ethics-archive-container { padding: 0; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 20px; font-weight: 600; color: #1a3a5f; margin: 0 0 8px 0; }
.page-desc { font-size: 14px; color: #909399; margin: 0; }
.filter-card { margin-bottom: 16px; border-radius: 12px; border: none; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.filter-form { display: flex; flex-wrap: wrap; gap: 8px; }
.filter-form .el-form-item { margin-bottom: 0; margin-right: 16px; }
.stat-row { margin-bottom: 16px; }
.stat-item { display: flex; align-items: center; gap: 12px; padding: 16px; border-radius: 12px; background: #fff; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.stat-icon { width: 44px; height: 44px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 22px; color: #fff; }
.stat-item.total .stat-icon { background: linear-gradient(135deg, #409eff 0%, #2c80ff 100%); }
.stat-item.ongoing .stat-icon { background: linear-gradient(135deg, #909399 0%, #606266 100%); }
.stat-item.archived .stat-icon { background: linear-gradient(135deg, #e6a23c 0%, #cf9236 100%); }
.stat-item.completed .stat-icon { background: linear-gradient(135deg, #67c23a 0%, #529b2e 100%); }
.stat-item.cert-valid .stat-icon { background: linear-gradient(135deg, #67c23a 0%, #409eff 100%); }
.stat-item.cert-expiring .stat-icon { background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%); }
.stat-value { font-size: 24px; font-weight: 600; color: #1a3a5f; }
.stat-label { font-size: 13px; color: #909399; }
.table-card { border-radius: 12px; border: none; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.pagination-container { display: flex; justify-content: flex-end; padding: 16px 0 0 0; }
.archive-detail { padding: 16px 24px; }
.archive-detail h4 { font-size: 14px; font-weight: 600; color: #1a3a5f; margin: 0 0 12px 0; }
.section { margin-bottom: 24px; }
.section:last-child { margin-bottom: 0; }
.section-title { font-size: 15px; font-weight: 600; color: #1a3a5f; margin: 0 0 12px 0; padding-left: 10px; border-left: 3px solid #2c80ff; }
.timeline-card { padding: 12px; }
.timeline-card h4 { font-size: 14px; font-weight: 600; color: #303133; margin: 0 0 8px 0; }
.timeline-card p { font-size: 13px; color: #606266; margin: 0; }
.timeline-operator { font-size: 12px; color: #909399; margin-top: 8px !important; }
/* 批件预览样式 */
.certificate-preview { padding: 20px; border: 2px solid #1a3a5f; border-radius: 8px; background: #fafafa; }
.cert-header { text-align: center; margin-bottom: 24px; padding-bottom: 16px; border-bottom: 2px solid #1a3a5f; }
.cert-header h2 { font-size: 24px; color: #1a3a5f; margin: 0 0 8px 0; }
.cert-no { font-size: 14px; color: #606266; margin: 0; }
.cert-decision { margin: 20px 0; padding: 16px; background: #fff; border-radius: 8px; border: 1px solid #ebeef5; }
.cert-decision h4 { font-size: 14px; font-weight: 600; color: #1a3a5f; margin: 0 0 12px 0; }
.cert-decision p { font-size: 14px; color: #303133; line-height: 1.8; margin: 0; }
.cert-footer { display: flex; justify-content: space-between; margin-top: 30px; padding-top: 20px; border-top: 1px dashed #dcdfe6; }
.cert-seal, .cert-sign { text-align: center; }
.cert-seal p, .cert-sign p { font-size: 14px; color: #303133; margin: 0 0 8px 0; }
.seal-placeholder { width: 100px; height: 100px; border: 2px dashed #c0c4cc; border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #909399; font-size: 12px; margin: 0 auto; }
.cert-notes { margin-top: 24px; padding: 16px; background: #fff9e6; border-radius: 8px; border: 1px solid #faecd8; }
.cert-notes h4 { font-size: 14px; font-weight: 600; color: #e6a23c; margin: 0 0 12px 0; }
.cert-notes ol { margin: 0; padding-left: 20px; }
.cert-notes li { font-size: 13px; color: #606266; line-height: 1.8; }
</style>
