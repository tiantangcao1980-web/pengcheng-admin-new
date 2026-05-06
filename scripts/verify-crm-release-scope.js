#!/usr/bin/env node

const fs = require('fs')
const path = require('path')

const repoRoot = path.resolve(__dirname, '..')
const scopePath = path.join(repoRoot, 'openspec', 'changes', 'commercial-delivery', 'crm-first-release-scope.json')

const errors = []

const readText = (filePath) => fs.readFileSync(filePath, 'utf8')

const parseJson = (filePath, label) => {
  try {
    return JSON.parse(readText(filePath))
  } catch (err) {
    errors.push(`${label} 解析失败: ${err.message}`)
    return null
  }
}

const walk = (target, extensions) => {
  if (!fs.existsSync(target)) return []
  const stat = fs.statSync(target)
  if (stat.isFile()) {
    return extensions.includes(path.extname(target)) ? [target] : []
  }

  const files = []
  for (const item of fs.readdirSync(target, { withFileTypes: true })) {
    const fullPath = path.join(target, item.name)
    if (item.isDirectory()) {
      if (['target', 'dist', 'node_modules', 'static'].includes(item.name)) continue
      files.push(...walk(fullPath, extensions))
      continue
    }
    if (extensions.includes(path.extname(item.name))) {
      files.push(fullPath)
    }
  }
  return files
}

const getPath = (value, dottedPath) => {
  return dottedPath.split('.').reduce((current, key) => current?.[key], value)
}

const requireValue = (scope, dottedPath, expected) => {
  const actual = getPath(scope, dottedPath)
  if (actual !== expected) {
    errors.push(`${dottedPath} 应为 ${expected}，实际为 ${actual}`)
  }
}

const requireNonEmptyArray = (scope, dottedPath) => {
  const actual = getPath(scope, dottedPath)
  if (!Array.isArray(actual) || actual.length === 0) {
    errors.push(`${dottedPath} 必须是非空数组`)
  }
}

const scanPatterns = (files, checks) => {
  for (const filePath of files) {
    const content = readText(filePath)
    const lines = content.split(/\r?\n/)
    for (const check of checks) {
      lines.forEach((line, index) => {
        if (check.pattern.test(line)) {
          errors.push(`${check.label}: ${path.relative(repoRoot, filePath)}:${index + 1}`)
        }
      })
    }
  }
}

const codeFiles = [
  ...walk(path.join(repoRoot, 'pengcheng-core', 'pengcheng-realty', 'src', 'main', 'java'), ['.java']),
  ...walk(path.join(repoRoot, 'pengcheng-api', 'pengcheng-admin-api', 'src', 'main', 'java', 'com', 'pengcheng', 'admin', 'controller', 'realty'), ['.java']),
  ...walk(path.join(repoRoot, 'pengcheng-api', 'pengcheng-app-api', 'src', 'main', 'java', 'com', 'pengcheng', 'app', 'controller'), ['.java']),
  ...walk(path.join(repoRoot, 'pengcheng-ui', 'src', 'views', 'realty'), ['.vue', '.ts']),
  ...walk(path.join(repoRoot, 'pengcheng-ui', 'src', 'api', 'realty.ts'), ['.ts']),
  ...walk(path.join(repoRoot, 'pengcheng-uniapp', 'pages', 'customer'), ['.vue', '.js']),
  ...walk(path.join(repoRoot, 'pengcheng-uniapp', 'utils', 'api.js'), ['.js']),
  ...walk(path.join(repoRoot, 'pengcheng-starter', 'src', 'main', 'resources', 'db', 'migration'), ['.sql'])
]

const scope = parseJson(scopePath, 'crm-first-release-scope.json')

if (scope) {
  requireValue(scope, 'firstRelease.leadEntity.status', 'deferred')
  requireValue(scope, 'firstRelease.customFields.status', 'fixed-field-scope')
  requireValue(scope, 'firstRelease.bulkCustomerImport.status', 'deferred-until-preflight-and-merge-rules')
  requireNonEmptyArray(scope, 'firstRelease.leadEntity.requiredBeforeEnablement')
  requireNonEmptyArray(scope, 'firstRelease.customFields.fixedCustomerFields')
  requireNonEmptyArray(scope, 'firstRelease.customFields.requiredBeforeEnablement')
  requireNonEmptyArray(scope, 'firstRelease.bulkCustomerImport.preEnableDesign.staging')
  requireNonEmptyArray(scope, 'firstRelease.bulkCustomerImport.preEnableDesign.duplicateResolution')
  requireNonEmptyArray(scope, 'firstRelease.bulkCustomerImport.preEnableDesign.conflictHandling')
  requireNonEmptyArray(scope, 'firstRelease.bulkCustomerImport.preEnableDesign.ownershipMergeWorkflow')
  requireNonEmptyArray(scope, 'firstRelease.bulkCustomerImport.preEnableDesign.testRequirements')

  const enabledWriteEndpoints = getPath(scope, 'firstRelease.bulkCustomerImport.enabledWriteEndpoints')
  if (!Array.isArray(enabledWriteEndpoints) || enabledWriteEndpoints.length !== 0) {
    errors.push('firstRelease.bulkCustomerImport.enabledWriteEndpoints 必须为空，直到导入预检和合并规则实现')
  }
}

scanPatterns(codeFiles, [
  {
    label: '独立线索模块首发已延期，生产代码不得新增 Lead/Clue 模块',
    pattern: /\b(?:Lead|Clue)(?:Controller|Service|Mapper|Entity|DTO|VO|Module)\b|@TableName\([^)]*(?:lead|clue)|CREATE\s+TABLE\s+[^;]*(?:lead|clue)|\/(?:admin|api\/app)\/(?:lead|clue)/i
  },
  {
    label: '自定义字段首发为固定字段范围，生产代码不得新增动态字段模块',
    pattern: /\b(?:CustomField|FieldSchema|DynamicField|ExtraField)(?:Controller|Service|Mapper|Entity|DTO|VO|Module)?\b|@TableName\([^)]*(?:custom_field|field_schema|dynamic_field|extra_field)|CREATE\s+TABLE\s+[^;]*(?:custom_field|field_schema|dynamic_field|extra_field)|自定义字段/
  },
  {
    label: '客户写侧批量导入已延期，生产代码不得启用客户导入入口',
    pattern: /@PostMapping\([^)]*["'][^"']*(?:customer\/import|customer\/bulk|import)[^"']*["'][^)]*\)|\/admin\/customer\/(?:import|bulk-import|batch-import)|\b(?:CustomerImport|importCustomers|customerImportApi|handleCustomerImport|submitCustomerImport)\b|客户导入/
  }
])

console.log('[verify-crm-release-scope] 扫描完成')
console.log(`错误: ${errors.length}`)

if (errors.length) {
  console.error('\n错误明细:')
  errors.forEach(error => console.error(`- ${error}`))
  process.exit(1)
}
