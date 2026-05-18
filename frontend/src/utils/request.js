import axios from 'axios'
import { ElMessage } from 'element-plus'

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api'
const AUTH_WHITE_LIST = ['/auth/login', '/auth/captcha']
const TOKEN_REFRESH_SKIP_PATHS = ['/auth/logout', '/auth/password']
let isRedirectingToLogin = false

const DEFAULT_ERROR_MESSAGE = '请求失败'

const MESSAGE_TRANSLATIONS = {
  'Login expired, please sign in again': '登录已过期，请重新登录',
  'Request failed': '请求失败',
  'Authentication failed': '认证失败',
  'Access denied': '无访问权限',
  'Requested resource not found': '请求资源不存在',
  'Server internal error': '服务器内部错误',
  'Network error, please check backend service': '网络异常，请检查后端服务',
  'Request config error': '请求配置错误'
}

const PERMISSION_TARGET_TRANSLATIONS = {
  'review project process engine': '查看项目流程引擎',
  'precheck list': '查看伦理预审列表',
  'precheck': '执行伦理预审',
  'decision list': '查看伦理决策列表',
  'assign list': '查看伦理任务分配列表',
  'reviewer workload': '查看委员工作量',
  'review task': '查看伦理审查任务',
  'assign operation': '执行伦理任务分配',
  'project review': '执行项目审核',
  'submit precheck': '提交伦理预审结果',
  'submit review': '提交伦理审查意见',
  'make decision': '提交伦理决议',
  'batch assign review tasks': '批量分配伦理审查任务',
  'assign review tasks': '分配伦理审查任务',
  'save review draft': '保存伦理审查草稿'
}

const toTranslatedPermissionMessage = (message) => {
  const prefix = 'Current role has no permission to '
  if (!message.startsWith(prefix)) return ''
  const target = message.slice(prefix.length).trim()
  const translatedTarget = PERMISSION_TARGET_TRANSLATIONS[target] || ''
  if (translatedTarget) {
    return `当前角色无权限${translatedTarget}`
  }
  return '当前角色无权限执行该操作'
}

const toTranslatedEthicsSecretaryMessage = (message) => {
  const prefix = 'Only ethics committee secretary can '
  if (!message.startsWith(prefix)) return ''
  const action = message.slice(prefix.length).trim()
  const translatedAction = PERMISSION_TARGET_TRANSLATIONS[action] || ''
  if (translatedAction) {
    return `当前操作仅允许伦理秘书${translatedAction}`
  }
  return '当前操作仅允许伦理秘书执行'
}

const toTranslatedEthicsDecisionMessage = (message) => {
  const prefix = 'Only ethics committee chairman / vice-chairman can '
  if (!message.startsWith(prefix)) return ''
  const action = message.slice(prefix.length).trim()
  const translatedAction = PERMISSION_TARGET_TRANSLATIONS[action] || ''
  if (translatedAction) {
    return `当前操作仅允许伦理主任委员/副主任委员${translatedAction}`
  }
  return '当前操作仅允许伦理主任委员/副主任委员执行'
}

const toTranslatedEthicsReviewerMessage = (message) => {
  const prefix = 'Only ethics committee reviewer (member) can '
  if (!message.startsWith(prefix)) return ''
  const action = message.slice(prefix.length).trim()
  const translatedAction = PERMISSION_TARGET_TRANSLATIONS[action] || ''
  if (translatedAction) {
    return `当前操作仅允许伦理委员${translatedAction}`
  }
  return '当前操作仅允许伦理委员执行'
}

const normalizeErrorMessage = (rawMessage, fallback = DEFAULT_ERROR_MESSAGE) => {
  const text = String(rawMessage || '').trim()
  if (!text) return fallback
  if (/[\u4e00-\u9fa5]/.test(text)) return text
  if (MESSAGE_TRANSLATIONS[text]) return MESSAGE_TRANSLATIONS[text]

  const permissionMessage = toTranslatedPermissionMessage(text)
  if (permissionMessage) return permissionMessage

  const secretaryMessage = toTranslatedEthicsSecretaryMessage(text)
  if (secretaryMessage) return secretaryMessage

  const decisionMessage = toTranslatedEthicsDecisionMessage(text)
  if (decisionMessage) return decisionMessage

  const reviewerMessage = toTranslatedEthicsReviewerMessage(text)
  if (reviewerMessage) return reviewerMessage

  if (/^Invalid username or password$/i.test(text)) return '用户名或密码错误'
  if (/^Invalid captcha$/i.test(text)) return '验证码错误'
  if (/^Captcha (expired|not found)$/i.test(text)) return '验证码已失效，请刷新后重试'
  if (/^Token is missing$/i.test(text)) return '未登录或登录已失效'

  if (/^[\x00-\x7F]+$/.test(text)) {
    return fallback
  }
  return text
}

const request = axios.create({
  baseURL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

const isAuthWhiteListRequest = (config) => {
  const url = config?.url || ''
  return AUTH_WHITE_LIST.some((path) => url.includes(path))
}

const clearAuthStorage = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  localStorage.removeItem('menuTree')
  localStorage.removeItem('perms')
}

const shouldSkipTokenRefresh = (config) => {
  const url = config?.url || ''
  return config?.skipTokenRefresh || TOKEN_REFRESH_SKIP_PATHS.some((path) => url.includes(path))
}

const extractTokenFromHeaders = (headers) => {
  const authorization = headers?.authorization || headers?.Authorization
  if (!authorization) return ''
  const value = String(authorization).trim()
  if (!value) return ''
  return value.startsWith('Bearer ') ? value.slice(7).trim() : value
}

const syncRefreshedToken = (response) => {
  if (shouldSkipTokenRefresh(response?.config)) return
  const refreshedToken = extractTokenFromHeaders(response?.headers)
  if (refreshedToken) {
    localStorage.setItem('token', refreshedToken)
  }
}

const handleUnauthorized = (silent) => {
  if (isRedirectingToLogin) return
  isRedirectingToLogin = true

  if (!silent) ElMessage.error('登录已过期，请重新登录')
  clearAuthStorage()

  if (window.location.pathname !== '/login') {
    window.location.href = '/login'
  }

  setTimeout(() => {
    isRedirectingToLogin = false
  }, 500)
}

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token && !isAuthWhiteListRequest(config)) {
      config.headers = config.headers || {}
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response) => {
    syncRefreshedToken(response)
    const res = response.data
    if (res.code !== 200 && res.code !== 0 && res.code !== undefined) {
      const errorMessage = normalizeErrorMessage(res.message)
      if (!response.config?.silent) {
        ElMessage.error(errorMessage)
      }
      if (res.code === 401 && !isAuthWhiteListRequest(response.config)) {
        handleUnauthorized(response.config?.silent)
      }
      const error = new Error(errorMessage)
      error.code = res.code
      error.rawMessage = res.message
      return Promise.reject(error)
    }
    return res
  },
  (error) => {
    syncRefreshedToken(error.response)
    const silent = error.config?.silent
    const isAuthRequest = isAuthWhiteListRequest(error.config)
    let normalizedMessage = ''

    if (error.response) {
      const { status, data } = error.response
      normalizedMessage = normalizeErrorMessage(data?.message, DEFAULT_ERROR_MESSAGE)
      switch (status) {
        case 401:
          if (!isAuthRequest) {
            handleUnauthorized(silent)
          } else if (!silent) {
            ElMessage.error(normalizedMessage || '认证失败')
          }
          break
        case 403:
          if (!silent) ElMessage.error(normalizedMessage || '无访问权限')
          break
        case 404:
          if (!silent) ElMessage.error(normalizedMessage || '请求资源不存在')
          break
        case 500:
          if (!silent) ElMessage.error(normalizedMessage || '服务器内部错误')
          break
        default:
          if (!silent) ElMessage.error(normalizedMessage || '请求失败')
      }
    } else if (error.request) {
      normalizedMessage = '网络异常，请检查后端服务'
      if (!silent) ElMessage.error(normalizedMessage)
    } else if (!silent) {
      normalizedMessage = normalizeErrorMessage(error.message, '请求配置错误')
      ElMessage.error(normalizedMessage)
    }

    if (normalizedMessage) {
      const normalizedError = new Error(normalizedMessage)
      normalizedError.code = error.response?.status
      normalizedError.rawMessage = error.response?.data?.message || error.message
      normalizedError.cause = error
      return Promise.reject(normalizedError)
    }
    return Promise.reject(error)
  }
)

export default request

export function silentRequest(config) {
  return request({ ...config, silent: true })
}
