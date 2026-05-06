export const API_SUCCESS_CODE = 200
export const LEGACY_SUCCESS_CODE = 0

export const API_ERROR_CODES = {
  BAD_REQUEST: 400,
  UNAUTHORIZED: 401,
  FORBIDDEN: 403,
  CONFLICT: 409,
  BUSINESS_ERROR: 500,
  INTERNAL_ERROR: 500
}

export const API_ERROR_MESSAGES = {
  [API_ERROR_CODES.BAD_REQUEST]: '请求参数错误',
  [API_ERROR_CODES.UNAUTHORIZED]: '请先登录',
  [API_ERROR_CODES.FORBIDDEN]: '没有权限访问',
  [API_ERROR_CODES.CONFLICT]: '资源状态冲突',
  [API_ERROR_CODES.BUSINESS_ERROR]: '系统繁忙，请稍后再试'
}

export const isSuccessCode = (code) => code === API_SUCCESS_CODE || code === LEGACY_SUCCESS_CODE

export const isUnauthorizedError = (code, statusCode) =>
  code === API_ERROR_CODES.UNAUTHORIZED || statusCode === API_ERROR_CODES.UNAUTHORIZED

export const resolveApiErrorMessage = (payload = {}, statusCode, fallback = '请求失败') => {
  const message = payload?.message || payload?.msg
  if (typeof message === 'string' && message.trim()) {
    return message
  }
  const code = payload?.code || statusCode
  return code ? API_ERROR_MESSAGES[code] || `${fallback}(${code})` : fallback
}
