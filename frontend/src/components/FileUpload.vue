<template>
  <div class="file-upload-component">
    <el-upload
      ref="uploadRef"
      :class="['upload-area', { 'is-drag': drag }]"
      :drag="drag"
      :action="action"
      :auto-upload="autoUpload"
      :accept="accept"
      :multiple="multiple"
      :limit="limit"
      :file-list="fileList"
      :before-upload="handleBeforeUpload"
      :on-change="handleChange"
      :on-remove="handleRemove"
      :on-exceed="handleExceed"
      :on-success="handleSuccess"
      :on-error="handleError"
      :disabled="disabled"
    >
      <template v-if="drag">
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
      </template>
      <template v-else>
        <el-button :icon="Upload" :disabled="disabled">选择文件</el-button>
      </template>

      <template #tip>
        <div class="el-upload__tip">
          <slot name="tip">
            {{ tipText }}
          </slot>
        </div>
      </template>
    </el-upload>

    <!-- 文件列表预览 -->
    <div v-if="showFileList && fileList.length > 0" class="file-list-preview">
      <div class="file-list-header">
        <span>已上传文件 ({{ fileList.length }}{{ limit ? `/${limit}` : '' }})</span>
        <el-button v-if="!disabled" type="danger" link size="small" @click="handleClearAll">
          清空全部
        </el-button>
      </div>
      <el-table :data="fileList" size="small" stripe>
        <el-table-column prop="name" label="文件名" min-width="200" show-overflow-tooltip />
        <el-table-column label="大小" width="100">
          <template #default="{ row }">
            {{ formatFileSize(row.size) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'success'" type="success" size="small">已上传</el-tag>
            <el-tag v-else-if="row.status === 'uploading'" type="warning" size="small">上传中</el-tag>
            <el-tag v-else type="info" size="small">待上传</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handlePreview(row)">
              预览
            </el-button>
            <el-button type="success" link size="small" @click="handleDownload(row)">
              下载
            </el-button>
            <el-button v-if="!disabled" type="danger" link size="small" @click="handleRemoveFile(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, UploadFilled } from '@element-plus/icons-vue'

const props = defineProps({
  // 文件列表
  modelValue: {
    type: Array,
    default: () => []
  },
  // 上传地址
  action: {
    type: String,
    default: '#'
  },
  // 是否自动上传
  autoUpload: {
    type: Boolean,
    default: false
  },
  // 接受的文件类型
  accept: {
    type: String,
    default: '.pdf,.doc,.docx,.xls,.xlsx'
  },
  // 是否支持多选
  multiple: {
    type: Boolean,
    default: true
  },
  // 最大上传数量
  limit: {
    type: Number,
    default: 0
  },
  // 单个文件大小限制（MB）
  maxSize: {
    type: Number,
    default: 20
  },
  // 是否拖拽上传
  drag: {
    type: Boolean,
    default: true
  },
  // 是否禁用
  disabled: {
    type: Boolean,
    default: false
  },
  // 是否显示文件列表
  showFileList: {
    type: Boolean,
    default: true
  },
  // 提示文本
  tipText: {
    type: String,
    default: '支持PDF、Word、Excel格式，单个文件不超过20MB'
  }
})

const emit = defineEmits(['update:modelValue', 'change', 'remove', 'success', 'error'])

const uploadRef = ref(null)
const fileList = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

// 上传前验证
const handleBeforeUpload = (file) => {
  // 验证文件大小
  const maxSize = props.maxSize * 1024 * 1024
  if (file.size > maxSize) {
    ElMessage.error(`文件大小不能超过${props.maxSize}MB`)
    return false
  }

  // 验证文件类型
  const acceptTypes = props.accept.split(',').map(t => t.trim())
  const fileExt = '.' + file.name.split('.').pop().toLowerCase()
  if (!acceptTypes.includes(fileExt)) {
    ElMessage.error(`不支持的文件格式，请上传${props.accept}格式的文件`)
    return false
  }

  return true
}

// 文件改变
const handleChange = (file, files) => {
  emit('update:modelValue', files)
  emit('change', file, files)
}

// 移除文件
const handleRemove = (file, files) => {
  emit('update:modelValue', files)
  emit('remove', file, files)
}

// 超出限制
const handleExceed = (files) => {
  ElMessage.warning(`最多只能上传${props.limit}个文件`)
}

// 上传成功
const handleSuccess = (response, file, files) => {
  emit('success', response, file, files)
}

// 上传失败
const handleError = (error, file, files) => {
  ElMessage.error('文件上传失败')
  emit('error', error, file, files)
}

// 预览文件
const handlePreview = (file) => {
  if (file.url) {
    window.open(file.url, '_blank')
  } else {
    ElMessage.info('文件预览功能开发中')
  }
}

// 下载文件
const handleDownload = (file) => {
  if (file.url) {
    const link = document.createElement('a')
    link.href = file.url
    link.download = file.name
    link.click()
  } else {
    ElMessage.warning('文件尚未上传')
  }
}

// 删除文件
const handleRemoveFile = (file) => {
  uploadRef.value.handleRemove(file)
}

// 清空全部
const handleClearAll = () => {
  uploadRef.value.clearFiles()
  emit('update:modelValue', [])
}

// 格式化文件大小
const formatFileSize = (size) => {
  if (!size) return '-'
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  return (size / 1024 / 1024).toFixed(2) + ' MB'
}

// 暴露方法
defineExpose({
  clearFiles: () => uploadRef.value?.clearFiles(),
  submit: () => uploadRef.value?.submit(),
  abort: () => uploadRef.value?.abort()
})
</script>

<style scoped>
.file-upload-component {
  width: 100%;
}

.upload-area {
  width: 100%;
}

.upload-area.is-drag :deep(.el-upload-dragger) {
  width: 100%;
  height: 180px;
}

.el-icon--upload {
  font-size: 48px;
  color: #409eff;
  margin-bottom: 16px;
}

.el-upload__text {
  font-size: 14px;
  color: #606266;
}

.el-upload__text em {
  color: #409eff;
  font-style: normal;
}

.el-upload__tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.file-list-preview {
  margin-top: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.file-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}
</style>
