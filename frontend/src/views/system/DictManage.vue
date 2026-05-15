<template>
  <div class="dict-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">数据字典管理</h2>
      <p class="page-desc">维护系统基础数据字典配置</p>
    </div>

    <el-row :gutter="20">
      <!-- 左侧字典类型 -->
      <el-col :span="8">
        <el-card class="type-card">
          <template #header>
            <div class="card-header">
              <span>字典类型</span>
              <el-button type="primary" size="small" :icon="Plus" @click="handleAddType">
                新增类型
              </el-button>
            </div>
          </template>
          <div class="type-search">
            <el-input v-model="typeSearch" placeholder="搜索字典类型" :prefix-icon="Search" clearable />
          </div>
          <div class="type-list">
            <div
              v-for="item in filteredTypeList"
              :key="item.id"
              class="type-item"
              :class="{ active: currentType?.id === item.id }"
              @click="handleSelectType(item)"
            >
              <div class="type-info">
                <span class="type-name">{{ item.name }}</span>
                <span class="type-code">{{ item.code }}</span>
              </div>
              <div class="type-actions">
                <el-button type="primary" link size="small" :icon="Edit" @click.stop="handleEditType(item)" />
                <el-button type="danger" link size="small" :icon="Delete" @click.stop="handleDeleteType(item)" />
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧字典数据 -->
      <el-col :span="16">
        <el-card class="data-card">
          <template #header>
            <div class="card-header">
              <span v-if="currentType">
                <el-tag type="primary" effect="plain" style="margin-right: 8px">{{ currentType.name }}</el-tag>
                字典数据
              </span>
              <span v-else>字典数据</span>
              <el-button type="primary" size="small" :icon="Plus" @click="handleAddData" :disabled="!currentType">
                新增数据
              </el-button>
            </div>
          </template>

          <el-table v-if="currentType" :data="dictDataList" stripe style="width: 100%">
            <el-table-column prop="label" label="字典标签" min-width="150" />
            <el-table-column prop="value" label="字典值" width="120" />
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '启用' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleEditData(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDeleteData(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-empty v-else description="请在左侧选择一个字典类型" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 字典类型对话框 -->
    <el-dialog v-model="typeDialogVisible" :title="typeDialogTitle" width="500px">
      <el-form :model="typeForm" :rules="typeRules" ref="typeFormRef" label-width="100px">
        <el-form-item label="类型名称" prop="name">
          <el-input v-model="typeForm.name" placeholder="请输入类型名称" />
        </el-form-item>
        <el-form-item label="类型编码" prop="code">
          <el-input v-model="typeForm.code" placeholder="请输入类型编码" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="typeForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="typeForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveType">确定</el-button>
      </template>
    </el-dialog>

    <!-- 字典数据对话框 -->
    <el-dialog v-model="dataDialogVisible" :title="dataDialogTitle" width="500px">
      <el-form :model="dataForm" :rules="dataRules" ref="dataFormRef" label-width="100px">
        <el-form-item label="字典标签" prop="label">
          <el-input v-model="dataForm.label" placeholder="请输入字典标签" />
        </el-form-item>
        <el-form-item label="字典值" prop="value">
          <el-input v-model="dataForm.value" placeholder="请输入字典值" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="dataForm.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="dataForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="dataForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveData">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Search } from '@element-plus/icons-vue'
import { listDictTypes, createDictType, updateDictType, deleteDictType, listDictData, createDictData, updateDictData, deleteDictData } from '@/api/system'
import { useDictStore } from '@/store/dict'

const dictStore = useDictStore()
const typeFormRef = ref(null)
const dataFormRef = ref(null)
const typeSearch = ref('')
const currentType = ref(null)
const typeDialogVisible = ref(false)
const dataDialogVisible = ref(false)
const isEditType = ref(false)
const isEditData = ref(false)

const typeDialogTitle = computed(() => isEditType.value ? '编辑字典类型' : '新增字典类型')
const dataDialogTitle = computed(() => isEditData.value ? '编辑字典数据' : '新增字典数据')

const typeList = ref([])
const dictDataList = ref([])

const filteredTypeList = computed(() => {
  if (!typeSearch.value) return typeList.value
  return typeList.value.filter(item => item.name.includes(typeSearch.value) || item.code.includes(typeSearch.value))
})

const typeForm = reactive({ id: null, name: '', code: '', status: 1, remark: '' })
const typeRules = {
  name: [{ required: true, message: '请输入类型名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入类型编码', trigger: 'blur' }]
}

const dataForm = reactive({ id: null, dictTypeId: null, label: '', value: '', sort: 0, status: 1, remark: '' })
const dataRules = {
  label: [{ required: true, message: '请输入字典标签', trigger: 'blur' }],
  value: [{ required: true, message: '请输入字典值', trigger: 'blur' }]
}

const loadTypeList = async () => {
  try { const res = await listDictTypes(); typeList.value = res.data || [] } catch (e) { console.error(e) }
}

const loadDictDataList = async (typeId) => {
  try { const res = await listDictData(typeId); dictDataList.value = res.data || [] } catch (e) { console.error(e) }
}

const handleSelectType = (item) => {
  currentType.value = item
  loadDictDataList(item.id)
}

const handleAddType = () => {
  isEditType.value = false
  Object.assign(typeForm, { id: null, name: '', code: '', status: 1, remark: '' })
  typeDialogVisible.value = true
}

const handleEditType = (item) => {
  isEditType.value = true
  Object.assign(typeForm, item)
  typeDialogVisible.value = true
}

const handleDeleteType = (item) => {
  ElMessageBox.confirm(`确定要删除字典类型"${item.name}"吗？`, '警告', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try {
        await deleteDictType(item.id)
        ElMessage.success('删除成功')
        if (currentType.value?.id === item.id) { currentType.value = null; dictDataList.value = [] }
        loadTypeList()
        dictStore.refreshAll()
      } catch (e) { console.error(e) }
    }).catch(() => {})
}

const handleSaveType = async () => {
  if (!typeFormRef.value) return
  await typeFormRef.value.validate()
  try {
    if (isEditType.value) {
      await updateDictType({ ...typeForm })
      ElMessage.success('编辑成功')
    } else {
      await createDictType({ ...typeForm })
      ElMessage.success('新增成功')
    }
    typeDialogVisible.value = false
    loadTypeList()
    dictStore.refreshAll()
  } catch (e) { console.error(e) }
}

const handleAddData = () => {
  isEditData.value = false
  Object.assign(dataForm, { id: null, dictTypeId: currentType.value.id, label: '', value: '', sort: 0, status: 1, remark: '' })
  dataDialogVisible.value = true
}

const handleEditData = (row) => {
  isEditData.value = true
  Object.assign(dataForm, { ...row, dictTypeId: currentType.value.id })
  dataDialogVisible.value = true
}

const handleDeleteData = (row) => {
  ElMessageBox.confirm(`确定要删除字典数据"${row.label}"吗？`, '警告', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await deleteDictData(row.id); ElMessage.success('删除成功'); loadDictDataList(currentType.value.id); dictStore.refreshAll() } catch (e) { console.error(e) }
    }).catch(() => {})
}

const handleSaveData = async () => {
  if (!dataFormRef.value) return
  await dataFormRef.value.validate()
  try {
    if (isEditData.value) {
      await updateDictData({ ...dataForm })
      ElMessage.success('编辑成功')
    } else {
      await createDictData({ ...dataForm })
      ElMessage.success('新增成功')
    }
    dataDialogVisible.value = false
    loadDictDataList(currentType.value.id)
    dictStore.refreshAll()
  } catch (e) { console.error(e) }
}

onMounted(() => { loadTypeList() })
</script>

<style scoped>
.dict-container { padding: 0; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 20px; font-weight: 600; color: #1a3a5f; margin: 0 0 8px 0; }
.page-desc { font-size: 14px; color: #909399; margin: 0; }

.type-card, .data-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  min-height: 500px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #1a3a5f;
}

.type-search { margin-bottom: 16px; }

.type-list { display: flex; flex-direction: column; gap: 8px; }

.type-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  background: #f8fafc;
}

.type-item:hover { background: #f0f7ff; }
.type-item.active { background: #e6f0ff; border: 1px solid #2c80ff; }

.type-info { display: flex; flex-direction: column; gap: 4px; }
.type-name { font-size: 14px; font-weight: 500; color: #303133; }
.type-code { font-size: 12px; color: #909399; }
.type-actions { display: flex; gap: 4px; }
</style>

