import axios from 'axios'
import type { AxiosError, AxiosInstance, AxiosRequestConfig, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { useUserStore } from '@/stores/user'
import { isRetryableErrorCode, isRetryableHttpStatus } from '@/api/errorCode'
import { isSuccessCode, isUnauthorizedError, resolveApiErrorMessage } from './errorCodes'

// API响应结构
interface ApiResponse<T = any> {
  code?: number
  message?: string
  msg?: string
  data: T
}

export interface ApiError extends Error {
  code?: number
  statusCode?: number
  data?: unknown
}

/** 扩展配置，支持静默模式（不弹出错误提示） */
export interface RequestConfig extends AxiosRequestConfig {
  url?: string
  _silent?: boolean
}

// 加密配置
interface CryptoConfig {
  enabled: boolean
  publicKey: string
  aesKey: string // AES密钥的Base64编码
}

// 加密配置缓存
let cryptoConfigCache: CryptoConfig | null = null

// 获取加密配置
export async function fetchCryptoConfig(): Promise<CryptoConfig> {
  if (cryptoConfigCache) {
    return cryptoConfigCache
  }
  try {
    const response = await axios.get('/api/crypto/config')
    if (response.data?.code === 200) {
      cryptoConfigCache = response.data.data
      return cryptoConfigCache!
    }
  } catch (error) {
    console.error('获取加密配置失败', error)
  }
  return { enabled: false, publicKey: '', aesKey: '' }
}

// 清除加密配置缓存
export function clearCryptoConfigCache() {
  cryptoConfigCache = null
}

// 判断是否是AES加密的响应数据（格式：iv.encryptedData）
function isAesEncryptedData(data: any): boolean {
  if (typeof data !== 'string') {
    return false
  }
  const parts = data.split('.')
  if (parts.length !== 2) {
    return false
  }
  // 检查两部分是否都是有效的Base64，且IV长度正确
  try {
    atob(parts[0])
    atob(parts[1])
    // IV是12字节，Base64后是16字符
    return parts[0].length === 16 && parts[1].length > 10
  } catch {
    return false
  }
}

// AES-GCM解密
async function aesDecrypt(encryptedData: string, aesKeyBase64: string): Promise<string> {
  const parts = encryptedData.split('.')
  if (parts.length !== 2) {
    throw new Error('加密数据格式错误')
  }

  const iv = Uint8Array.from(atob(parts[0]), c => c.charCodeAt(0))
  const data = Uint8Array.from(atob(parts[1]), c => c.charCodeAt(0))
  const keyBytes = Uint8Array.from(atob(aesKeyBase64), c => c.charCodeAt(0))

  // 导入AES密钥
  const aesKey = await crypto.subtle.importKey(
    'raw',
    keyBytes,
    { name: 'AES-GCM' },
    false,
    ['decrypt']
  )

  // 解密
  const decrypted = await crypto.subtle.decrypt(
    { name: 'AES-GCM', iv },
    aesKey,
    data
  )

  return new TextDecoder().decode(decrypted)
}

// 解密响应数据
async function decryptResponseData(data: string): Promise<any> {
  const config = await fetchCryptoConfig()

  if (!config.aesKey) {
    return data
  }

  try {
    const decryptedStr = await aesDecrypt(data, config.aesKey)
    return JSON.parse(decryptedStr)
  } catch (error) {
    console.error('响应解密失败', error)
    // 解密失败可能是密钥过期，清除缓存
    cryptoConfigCache = null
    return data
  }
}

// 创建axios实例
// 后端 API 统一使用 /api 前缀
const service: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 401 单飞 logout（in-flight Promise pattern）
let logoutPromise: Promise<void> | null = null

function performLogoutOnce(showToast: boolean): Promise<void> {
  if (logoutPromise) return logoutPromise

  logoutPromise = (async () => {
    try {
      if (showToast) {
        window.$message?.error('当前用户登录已过期，请重新登录')
      }
      const userStore = useUserStore()
      await userStore.logout()
    } catch (error) {
      console.error('logout 链路异常', error)
    }
  })().finally(() => {
    logoutPromise = null
  })

  return logoutPromise
}

// 指数退避重试（仅 5xx / 网络错误，不重试 4xx 与 401）
const RETRY_DELAYS = [1000, 2000, 4000]
const MAX_RETRIES = 3

interface RetryableInternalConfig extends InternalAxiosRequestConfig {
  __retryCount?: number
  _silent?: boolean
}

function sleep(ms: number) {
  return new Promise<void>((resolve) => setTimeout(resolve, ms))
}

function isLogoutRequest(config?: AxiosRequestConfig): boolean {
  return Boolean(config?.url?.includes('/auth/logout'))
}

function isSilentRequest(config?: AxiosRequestConfig): boolean {
  return Boolean((config as RequestConfig | undefined)?._silent)
}

function createApiError(message: string, payload: Omit<ApiError, 'name' | 'message'> = {}): ApiError {
  const error = new Error(message) as ApiError
  Object.assign(error, payload)
  return error
}

async function handleUnauthorized(config?: AxiosRequestConfig): Promise<ApiError> {
  const error = createApiError('登录已过期', { code: 401 })
  if (!isLogoutRequest(config)) {
    await performLogoutOnce(true)
  }
  return error
}

function shouldRetry(error: AxiosError<ApiResponse>, cfg: RetryableInternalConfig): boolean {
  const method = (cfg.method || 'get').toLowerCase()
  // 仅对幂等方法重试，避免 POST/DELETE 重复提交
  if (!['get', 'head', 'options'].includes(method)) return false

  const count = cfg.__retryCount ?? 0
  if (count >= MAX_RETRIES) return false

  // 网络错误（无 response）与超时
  if (!error.response) {
    return error.code === 'ECONNABORTED' || error.code === 'ERR_NETWORK' || Boolean(error.message?.includes('timeout'))
  }

  const status = error.response.status
  const bizCode = error.response.data?.code
  return isRetryableHttpStatus(status) || isRetryableErrorCode(bizCode)
}

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers['Authorization'] = userStore.token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  async (response: AxiosResponse<ApiResponse>) => {
    // blob 响应（预览/下载）：成功时返回 Blob，失败时解析错误信息并 reject
    if (response.config.responseType === 'blob') {
      if (response.status >= 200 && response.status < 300) return response.data
      const blob = response.data as unknown as Blob
      return new Promise((_, reject) => {
        const reader = new FileReader()
        reader.onload = () => {
          try {
            const payload = JSON.parse(reader.result as string)
            reject(createApiError(resolveApiErrorMessage(payload, response.status), {
              code: payload?.code,
              statusCode: response.status,
              data: payload
            }))
          } catch {
            reject(createApiError('请求失败', { statusCode: response.status }))
          }
        }
        reader.readAsText(blob)
      })
    }

    const res = response.data

    if (!isSuccessCode(res.code)) {
      if (isUnauthorizedError(res.code, response.status)) {
        return Promise.reject(await handleUnauthorized(response.config))
      }

      const message = resolveApiErrorMessage(res, response.status)
      if (!isLogoutRequest(response.config) && !isSilentRequest(response.config)) {
        window.$message?.error(message)
      }

      return Promise.reject(createApiError(message, {
        code: res.code,
        statusCode: response.status,
        data: res
      }))
    }

    // 检查响应数据是否是AES加密的，自动解密
    if (isAesEncryptedData(res.data)) {
      try {
        return await decryptResponseData(res.data)
      } catch (error) {
        console.error('解密响应失败', error)
        return res.data
      }
    }

    return res.data
  },
  async (error: AxiosError<ApiResponse>) => {
    const cfg = error.config as RetryableInternalConfig | undefined
    const statusCode = error.response?.status
    const payload = error.response?.data
    const code = payload?.code

    if (isUnauthorizedError(code, statusCode)) {
      return Promise.reject(await handleUnauthorized(error.config))
    }

    if (cfg && shouldRetry(error, cfg)) {
      cfg.__retryCount = (cfg.__retryCount ?? 0) + 1
      const delay = RETRY_DELAYS[cfg.__retryCount - 1] ?? RETRY_DELAYS[RETRY_DELAYS.length - 1]
      await sleep(delay)
      return service(cfg)
    }

    const retrySuffix = (isRetryableHttpStatus(statusCode) || isRetryableErrorCode(code))
      ? `（已重试 ${cfg?.__retryCount ?? 0} 次）`
      : ''
    const message = resolveApiErrorMessage(payload, statusCode, error.message || '网络错误') + retrySuffix
    if (!isSilentRequest(error.config)) {
      window.$message?.error(message)
    }
    return Promise.reject(createApiError(message, {
      code,
      statusCode,
      data: payload
    }))
  }
)

export function request<T = any>(config: RequestConfig): Promise<T> {
  return service(config) as Promise<T>
}

/**
 * 带认证拉取文件流并生成 Blob URL（用于预览，用完后需 URL.revokeObjectURL）
 */
export async function fetchBlobUrl(path: string): Promise<string> {
  const blob = await service.get<Blob>(path, { responseType: 'blob' }) as unknown as Blob
  return URL.createObjectURL(blob)
}

/**
 * 带认证下载文件（触发浏览器下载）
 */
export async function downloadBlob(path: string, filename: string): Promise<void> {
  const blob = await service.get<Blob>(path, { responseType: 'blob' }) as unknown as Blob
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename || 'download'
  link.click()
  URL.revokeObjectURL(url)
}

/** 测试用：重置 logout 单飞状态（仅在单测中使用） */
export function __resetLogoutPromiseForTest() {
  logoutPromise = null
}

export default service
