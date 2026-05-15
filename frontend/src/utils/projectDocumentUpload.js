import { uploadProjectDocument } from '@/api/project'

const resolveProjectId = (getProjectId) => {
  const value = typeof getProjectId === 'function' ? getProjectId() : getProjectId
  return Number(value || 0)
}

const resolveResponseData = (response) => response?.data || response || {}

export const createProjectDocumentUploadRequest = ({ getProjectId, type }) => {
  return async ({ file, onSuccess, onError }) => {
    const projectId = resolveProjectId(getProjectId)
    if (!projectId) {
      onError?.(new Error('Invalid project id'))
      return
    }

    const formData = new FormData()
    formData.append('file', file)
    formData.append('projectId', String(projectId))
    if (type) {
      formData.append('type', type)
    }

    try {
      const response = await uploadProjectDocument(formData)
      onSuccess?.(resolveResponseData(response), file)
    } catch (error) {
      onError?.(error)
    }
  }
}

export const normalizeProjectDocumentFiles = (files = []) => {
  if (!Array.isArray(files)) {
    return []
  }

  return files
    .map((file) => {
      const responseData = resolveResponseData(file?.response)
      return {
        id: responseData?.id || file?.id || null,
        projectId: responseData?.projectId || file?.projectId || null,
        name: file?.name || responseData?.name || '',
        type: responseData?.type || file?.type || '',
        size: responseData?.size || file?.size || '',
        fileSize: responseData?.fileSize || file?.fileSize || null,
        uploader: responseData?.uploader || file?.uploader || '',
        uploadDate: responseData?.uploadDate || file?.uploadDate || '',
        url: file?.url || responseData?.url || '',
        uid: file?.uid || responseData?.id || file?.id || null
      }
    })
    .filter(item => item.id || item.name)
}
