#!/usr/bin/env node

const fs = require('fs')
const path = require('path')

const repoRoot = path.resolve(__dirname, '..')
const matrixPath = path.join(repoRoot, 'openspec', 'changes', 'commercial-delivery', 'oa-journey-matrix.json')
const errors = []

const readText = (filePath) => fs.readFileSync(filePath, 'utf8')

const parseMatrix = () => {
  try {
    return JSON.parse(readText(matrixPath))
  } catch (err) {
    errors.push(`oa-journey-matrix.json 解析失败: ${err.message}`)
    return null
  }
}

const assertFile = (journeyId, category, relativePath) => {
  const absolutePath = path.join(repoRoot, relativePath)
  if (!fs.existsSync(absolutePath)) {
    errors.push(`${journeyId} 缺少 ${category}: ${relativePath}`)
    return ''
  }
  return readText(absolutePath)
}

const assertApiHelper = (journeyId, helperName, content) => {
  const regex = new RegExp(`export\\s+const\\s+${helperName}\\s*=`)
  if (!regex.test(content)) {
    errors.push(`${journeyId} 缺少 UniApp API helper: ${helperName}`)
  }
}

const verifyJourney = (journey) => {
  for (const category of ['backend', 'frontend', 'tests']) {
    const entries = journey[category]
    if (!Array.isArray(entries) || entries.length === 0) {
      errors.push(`${journey.id} 的 ${category} 必须是非空数组`)
      continue
    }
    entries.forEach(filePath => assertFile(journey.id, category, filePath))
  }

  const apiHelpers = journey.apiHelpers || []
  if (apiHelpers.length) {
    const apiContent = assertFile(journey.id, 'frontend', 'pengcheng-uniapp/utils/api.js')
    apiHelpers.forEach(helper => assertApiHelper(journey.id, helper, apiContent))
  }
}

const matrix = parseMatrix()
if (matrix) {
  const expectedJourneys = ['attendance', 'leave-compensate', 'todo', 'meeting', 'notification', 'approval']
  const journeys = Array.isArray(matrix.journeys) ? matrix.journeys : []
  const journeyIds = journeys.map(journey => journey.id)

  expectedJourneys.forEach(id => {
    if (!journeyIds.includes(id)) {
      errors.push(`OA 旅程矩阵缺少: ${id}`)
    }
  })

  journeys.forEach(verifyJourney)
}

console.log('[verify-oa-journeys] 扫描完成')
console.log(`错误: ${errors.length}`)

if (errors.length) {
  console.error('\n错误明细:')
  errors.forEach(error => console.error(`- ${error}`))
  process.exit(1)
}
