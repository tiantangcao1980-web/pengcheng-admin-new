#!/usr/bin/env node

const fs = require('fs')
const path = require('path')

const projectRoot = path.resolve(__dirname, '..')
const repoRoot = path.resolve(projectRoot, '..')
const pagesJsonPath = path.join(projectRoot, 'pages.json')
const manifestJsonPath = path.join(projectRoot, 'manifest.json')
const nativeCapabilitiesPath = path.join(projectRoot, 'native-capabilities.json')
const appWorkbenchControllerPath = path.join(
  repoRoot,
  'pengcheng-api',
  'pengcheng-app-api',
  'src',
  'main',
  'java',
  'com',
  'pengcheng',
  'app',
  'controller',
  'AppWorkbenchController.java'
)
const allowLocalhostFiles = new Set([
  path.join(projectRoot, 'utils', 'config.js')
])

const errors = []
const warnings = []

const readText = (filePath) => fs.readFileSync(filePath, 'utf8')
const stripJsonBlockComments = (content) => content.replace(/\/\*[\s\S]*?\*\//g, '')

const parseJsonFile = (filePath, label, options = {}) => {
  try {
    const raw = readText(filePath)
    const content = options.allowBlockComments ? stripJsonBlockComments(raw) : raw
    return JSON.parse(content)
  } catch (err) {
    errors.push(`${label} 解析失败: ${err.message}`)
    return null
  }
}

const sortedUnique = (values) => [...new Set(values || [])].sort()

const pushSetDiffErrors = (actualValues, expectedValues, label) => {
  const actual = sortedUnique(actualValues)
  const expected = sortedUnique(expectedValues)
  const actualSet = new Set(actual)
  const expectedSet = new Set(expected)
  const extra = actual.filter(item => !expectedSet.has(item))
  const missing = expected.filter(item => !actualSet.has(item))

  if (extra.length) {
    errors.push(`${label} 存在未声明项: ${extra.join(', ')}`)
  }
  if (missing.length) {
    errors.push(`${label} 缺少声明项: ${missing.join(', ')}`)
  }
}

const walkFiles = (dir, filterExt = ['.vue', '.js']) => {
  const items = fs.readdirSync(dir, { withFileTypes: true })
  const files = []
  for (const item of items) {
    const fullPath = path.join(dir, item.name)
    if (item.isDirectory()) {
      files.push(...walkFiles(fullPath, filterExt))
      continue
    }
    if (filterExt.includes(path.extname(item.name))) {
      files.push(fullPath)
    }
  }
  return files
}

const parsePagesJson = () => {
  return parseJsonFile(pagesJsonPath, 'pages.json')
}

const checkPagesDefinition = (pagesJson) => {
  const pagePathSet = new Set()
  if (!pagesJson) return pagePathSet
  const pages = Array.isArray(pagesJson.pages) ? pagesJson.pages : []

  for (const page of pages) {
    if (!page || !page.path) {
      warnings.push('发现无效页面定义（缺少 path）')
      continue
    }
    pagePathSet.add(page.path)
    const pageFile = path.join(projectRoot, `${page.path}.vue`)
    if (!fs.existsSync(pageFile)) {
      errors.push(`页面未找到: ${path.relative(projectRoot, pageFile)}`)
    }
  }

  const tabList = pagesJson.tabBar?.list || []
  for (const item of tabList) {
    if (!item?.pagePath) continue
    if (!pagePathSet.has(item.pagePath)) {
      errors.push(`tabBar pagePath 未在 pages 中注册: ${item.pagePath}`)
    }
  }

  return pagePathSet
}

const normalizePageUrl = (value) => {
  return String(value || '')
    .replace(/[?#].*$/, '')
    .replace(/^\/+/, '')
    .replace(/\/+$/, '')
}

const validatePageUrl = (pagePathSet, value, source) => {
  const pagePath = normalizePageUrl(value)
  if (!pagePath.startsWith('pages/')) return
  if (!pagePathSet.has(pagePath)) {
    errors.push(`${source} 指向未注册页面: /${pagePath}`)
  }
}

const checkLocalNavigationTargets = (pagePathSet, filePath, content) => {
  const regex = /['"`](\/pages\/[^'"`\s)]*)['"`]/g
  let match
  while ((match = regex.exec(content)) !== null) {
    validatePageUrl(
      pagePathSet,
      match[1],
      `本地导航 ${path.relative(projectRoot, filePath)}:${content.slice(0, match.index).split('\n').length}`
    )
  }
}

const checkBackendWorkbenchEntries = (pagePathSet) => {
  if (!fs.existsSync(appWorkbenchControllerPath)) return
  const content = readText(appWorkbenchControllerPath)
  const regex = /entry\("([^"]+)",\s*"[^"]+",\s*"([^"]+)"\)/g
  let match
  while ((match = regex.exec(content)) !== null) {
    validatePageUrl(pagePathSet, match[2], `后端工作台快捷入口「${match[1]}」`)
  }
}

const extractAndroidManifestNames = (entries, tagName) => {
  const regex = new RegExp(`<${tagName}\\s+android:name="([^"]+)"`)
  return (entries || [])
    .map(entry => String(entry).match(regex)?.[1])
    .filter(Boolean)
}

const checkUniApiScope = (capabilities, scanTargets) => {
  const allowedUniApis = capabilities.allowedUniApis || {}
  const allowedApiSet = new Set(Object.keys(allowedUniApis))
  const deviceApiPattern = /uni\.(getLocation|scanCode|chooseImage|uploadFile|downloadFile|setClipboardData|chooseLocation|openLocation|makePhoneCall|authorize|openSetting|getSetting|saveImageToPhotosAlbum|requestSubscribeMessage)\s*\(/g
  const usedApis = new Map()

  for (const filePath of scanTargets) {
    const content = readText(filePath)
    let match
    while ((match = deviceApiPattern.exec(content)) !== null) {
      const apiName = match[1]
      const line = content.slice(0, match.index).split('\n').length
      if (!usedApis.has(apiName)) {
        usedApis.set(apiName, [])
      }
      usedApis.get(apiName).push(`${path.relative(projectRoot, filePath)}:${line}`)
    }
  }

  for (const [apiName, locations] of usedApis.entries()) {
    if (!allowedApiSet.has(apiName)) {
      errors.push(`原生能力未在 native-capabilities.json 声明: uni.${apiName} (${locations.join(', ')})`)
    }
  }

  for (const apiName of allowedApiSet) {
    if (!usedApis.has(apiName)) {
      errors.push(`native-capabilities.json 声明了未使用的 Uni API: uni.${apiName}`)
    }
  }
}

const checkOpenTypeScope = (capabilities, scanTargets) => {
  const allowedOpenTypeSet = new Set(capabilities.allowedOpenTypes || [])
  const openTypePattern = /open-type=["']([^"']+)["']/g
  const usedOpenTypes = new Set()

  for (const filePath of scanTargets) {
    const content = readText(filePath)
    let match
    while ((match = openTypePattern.exec(content)) !== null) {
      const openType = match[1]
      usedOpenTypes.add(openType)
      if (!allowedOpenTypeSet.has(openType)) {
        const line = content.slice(0, match.index).split('\n').length
        errors.push(`小程序 open-type 未在 native-capabilities.json 声明: ${openType} (${path.relative(projectRoot, filePath)}:${line})`)
      }
    }
  }

  for (const openType of allowedOpenTypeSet) {
    if (!usedOpenTypes.has(openType)) {
      errors.push(`native-capabilities.json 声明了未使用的 open-type: ${openType}`)
    }
  }
}

const checkManifestCapabilityScope = (capabilities, manifestJson) => {
  const weixinConfig = manifestJson?.['mp-weixin'] || {}
  pushSetDiffErrors(
    weixinConfig.requiredPrivateInfos || [],
    capabilities.weixinRequiredPrivateInfos || [],
    '微信 requiredPrivateInfos'
  )

  const locationDesc = weixinConfig.permission?.['scope.userLocation']?.desc || ''
  for (const keyword of capabilities.requiredLocationDescriptionKeywords || []) {
    if (!locationDesc.includes(keyword)) {
      errors.push(`微信 scope.userLocation.desc 缺少关键说明: ${keyword}`)
    }
  }

  const androidEntries = manifestJson?.['app-plus']?.distribute?.android?.permissions || []
  pushSetDiffErrors(
    extractAndroidManifestNames(androidEntries, 'uses-permission'),
    capabilities.allowedAndroidPermissions || [],
    'Android 权限'
  )
  pushSetDiffErrors(
    extractAndroidManifestNames(androidEntries, 'uses-feature'),
    capabilities.allowedAndroidFeatures || [],
    'Android 硬件特性'
  )
}

const checkNativeCapabilityScope = (scanTargets) => {
  const capabilities = parseJsonFile(nativeCapabilitiesPath, 'native-capabilities.json')
  const manifestJson = parseJsonFile(manifestJsonPath, 'manifest.json', { allowBlockComments: true })
  if (!capabilities || !manifestJson) return

  checkUniApiScope(capabilities, scanTargets)
  checkOpenTypeScope(capabilities, scanTargets)
  checkManifestCapabilityScope(capabilities, manifestJson)
}

const checkHardcodedBaseUrl = (filePath, content) => {
  const lines = content.split(/\r?\n/)
  const pattern = /https?:\/\/(?:localhost|127\.0\.0\.1):\d+/
  lines.forEach((line, index) => {
    if (pattern.test(line) && !allowLocalhostFiles.has(filePath)) {
      errors.push(`硬编码本地地址: ${path.relative(projectRoot, filePath)}:${index + 1}`)
    }
  })
}

const checkViewportRisks = (filePath, content) => {
  const hasVh = /(?:min-height|height):\s*100vh/.test(content)
  const hasDvh = /100dvh/.test(content)
  if (hasVh && !hasDvh) {
    warnings.push(`页面仅使用 100vh，建议补充 100dvh: ${path.relative(projectRoot, filePath)}`)
  }

  const fixedBottomBlocks = content.match(/[^{]+\{[^{}]*position:\s*fixed[^{}]*bottom:\s*0[^{}]*\}/gs) || []
  for (const block of fixedBottomBlocks) {
    // 全屏遮罩（top:0 + bottom:0）不需要额外安全区
    if (/top:\s*0/.test(block)) {
      continue
    }
    const hasSafeArea = /safe-area|env\(safe-area-inset-bottom\)|constant\(safe-area-inset-bottom\)/.test(block)
    if (!hasSafeArea) {
      warnings.push(`固定底部区域缺少安全区适配: ${path.relative(projectRoot, filePath)}`)
      break
    }
  }
}

const run = () => {
  const pagesJson = parsePagesJson()
  const pagePathSet = checkPagesDefinition(pagesJson)

  const scanTargets = [
    path.join(projectRoot, 'App.vue'),
    ...walkFiles(path.join(projectRoot, 'pages')),
    ...walkFiles(path.join(projectRoot, 'utils'))
  ]

  for (const filePath of scanTargets) {
    const content = readText(filePath)
    checkHardcodedBaseUrl(filePath, content)
    checkViewportRisks(filePath, content)
    checkLocalNavigationTargets(pagePathSet, filePath, content)
  }

  checkBackendWorkbenchEntries(pagePathSet)
  checkNativeCapabilityScope(scanTargets)

  console.log('[verify-mobile-miniapp] 扫描完成')
  console.log(`错误: ${errors.length}，警告: ${warnings.length}`)

  if (warnings.length) {
    console.log('\n警告明细:')
    warnings.forEach(item => console.log(`- ${item}`))
  }

  if (errors.length) {
    console.error('\n错误明细:')
    errors.forEach(item => console.error(`- ${item}`))
    process.exit(1)
  }
}

run()
