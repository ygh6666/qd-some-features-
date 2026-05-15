<template>
  <div class="org-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">组织机构管理</h2>
      <p class="page-desc">管理医院各科室、部门的组织架构信息</p>
    </div>

    <el-row :gutter="20">
      <!-- 左侧组织树 -->
      <el-col :span="8">
        <el-card class="tree-card">
          <template #header>
            <div class="card-header">
              <span>组织架构</span>
              <el-button type="primary" size="small" :icon="Plus" @click="handleAddRoot">
                新增根节点
              </el-button>
            </div>
          </template>
          <div class="tree-search">
            <el-input
              v-model="searchText"
              placeholder="搜索科室/部门"
              :prefix-icon="Search"
              clearable
            />
          </div>
          <el-tree
            ref="treeRef"
            :data="orgTree"
            :props="treeProps"
            node-key="id"
            default-expand-all
            highlight-current
            :filter-node-method="filterNode"
            @node-click="handleNodeClick"
          >
            <template #default="{ node, data }">
              <div class="tree-node">
                <el-icon class="node-icon">
                  <OfficeBuilding v-if="data.type === 'hospital'" />
                  <Folder v-else-if="data.type === 'department'" />
                  <User v-else />
                </el-icon>
                <span class="node-label">{{ node.label }}</span>
                <span class="node-count" v-if="data.memberCount">({{ data.memberCount }}人)</span>
              </div>
            </template>
          </el-tree>
        </el-card>
      </el-col>

      <!-- 右侧详情/编辑 -->
      <el-col :span="16">
        <el-card class="detail-card">
          <template #header>
            <div class="card-header">
              <span>{{ currentOrg ? '编辑机构' : '机构详情' }}</span>
              <div class="header-actions" v-if="currentOrg">
                <el-button type="primary" size="small" :icon="Plus" @click="handleAddChild">
                  添加下级
                </el-button>
                <el-button type="danger" size="small" :icon="Delete" @click="handleDelete">
                  删除
                </el-button>
              </div>
            </div>
          </template>

          <div v-if="currentOrg" class="org-form">
            <el-form :model="orgForm" :rules="orgRules" ref="formRef" label-width="100px">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="机构名称" prop="name">
                    <el-input v-model="orgForm.name" placeholder="请输入机构名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="机构编码" prop="code">
                    <el-input v-model="orgForm.code" placeholder="请输入机构编码" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="机构类型" prop="type">
                    <el-select v-model="orgForm.type" placeholder="请选择机构类型" style="width: 100%">
                      <el-option label="医院" value="hospital" />
                      <el-option label="科室" value="department" />
                      <el-option label="部门" value="office" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="上级机构" prop="parentId">
                    <el-tree-select
                      v-model="orgForm.parentId"
                      :data="orgTree"
                      :props="{ label: 'name', value: 'id', children: 'children' }"
                      placeholder="请选择上级机构"
                      check-strictly
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="负责人" prop="leader">
                    <el-input v-model="orgForm.leader" placeholder="请输入负责人" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="联系电话" prop="phone">
                    <el-input v-model="orgForm.phone" placeholder="请输入联系电话" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="排序号" prop="sort">
                    <el-input-number v-model="orgForm.sort" :min="0" :max="999" style="width: 100%" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="状态" prop="status">
                    <el-radio-group v-model="orgForm.status">
                      <el-radio :value="1">启用</el-radio>
                      <el-radio :value="0">停用</el-radio>
                    </el-radio-group>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="备注" prop="remark">
                <el-input v-model="orgForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSave">保存</el-button>
                <el-button @click="handleReset">重置</el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-empty v-else description="请在左侧选择一个机构节点" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, Search, OfficeBuilding, Folder, User } from '@element-plus/icons-vue'
import { getDeptTree, getDept, createDept, updateDept, deleteDept } from '@/api/system'

const treeRef = ref(null)
const formRef = ref(null)
const searchText = ref('')
const currentOrg = ref(null)

const treeProps = { label: 'name', children: 'children' }

const orgTree = ref([])

const orgForm = reactive({
  id: null, name: '', code: '', type: 'department', parentId: null,
  leader: '', phone: '', sort: 0, status: 1, remark: ''
})

const orgRules = {
  name: [{ required: true, message: '请输入机构名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入机构编码', trigger: 'blur' }],
  type: [{ required: true, message: '请选择机构类型', trigger: 'change' }]
}

const loadDeptTree = async () => {
  try {
    const res = await getDeptTree()
    orgTree.value = res.data || []
  } catch (e) { console.error('加载组织树失败:', e) }
}

watch(searchText, (val) => { treeRef.value?.filter(val) })
const filterNode = (value, data) => { if (!value) return true; return data.name.includes(value) }

const handleNodeClick = (data) => {
  currentOrg.value = data
  Object.assign(orgForm, {
    id: data.id, name: data.name, code: data.code, type: data.type,
    parentId: data.parentId, leader: data.leader || '', phone: data.phone || '',
    sort: data.sort || 0, status: data.status ?? 1, remark: data.remark || ''
  })
}

const handleAddRoot = () => {
  currentOrg.value = { isNew: true }
  Object.assign(orgForm, { id: null, name: '', code: '', type: 'hospital', parentId: null, leader: '', phone: '', sort: 0, status: 1, remark: '' })
}

const handleAddChild = () => {
  const parentId = orgForm.id
  currentOrg.value = { isNew: true }
  Object.assign(orgForm, { id: null, name: '', code: '', type: 'department', parentId: parentId, leader: '', phone: '', sort: 0, status: 1, remark: '' })
}

const handleDelete = () => {
  ElMessageBox.confirm('确定要删除该机构吗？删除后不可恢复！', '警告', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    try {
      await deleteDept(orgForm.id)
      ElMessage.success('删除成功')
      currentOrg.value = null
      loadDeptTree()
    } catch (e) { console.error('删除失败:', e) }
  }).catch(() => {})
}

const handleSave = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  try {
    if (orgForm.id) {
      await updateDept({ ...orgForm })
      ElMessage.success('保存成功')
    } else {
      const res = await createDept({ ...orgForm })
      // 新增成功后更新表单id，防止再次保存时重复创建
      if (res.data?.id) {
        orgForm.id = res.data.id
      }
      ElMessage.success('新增成功')
    }
    await loadDeptTree()
    // 保存后更新currentOrg引用，使重置功能指向最新数据
    if (orgForm.id) {
      const findNode = (nodes, id) => {
        for (const node of nodes) {
          if (node.id === id) return node
          if (node.children?.length) {
            const found = findNode(node.children, id)
            if (found) return found
          }
        }
        return null
      }
      const updated = findNode(orgTree.value, orgForm.id)
      if (updated) {
        currentOrg.value = updated
      }
    }
  } catch (e) { console.error('保存失败:', e) }
}

const handleReset = () => {
  if (currentOrg.value && !currentOrg.value.isNew) { handleNodeClick(currentOrg.value) } else { formRef.value?.resetFields() }
}

onMounted(() => { loadDeptTree() })
</script>

<style scoped>
.org-container {
  padding: 0;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #1a3a5f;
  margin: 0 0 8px 0;
}

.page-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.tree-card,
.detail-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #1a3a5f;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.tree-search {
  margin-bottom: 16px;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.node-icon {
  color: #2c80ff;
}

.node-label {
  color: #303133;
}

.node-count {
  color: #909399;
  font-size: 12px;
}

.org-form {
  padding: 10px 0;
}

:deep(.el-tree-node__content) {
  height: 36px;
}

:deep(.el-tree-node__content:hover) {
  background-color: #f0f7ff;
}

:deep(.el-tree-node.is-current > .el-tree-node__content) {
  background-color: #e6f0ff;
  color: #2c80ff;
}
</style>

