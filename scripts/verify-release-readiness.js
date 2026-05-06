#!/usr/bin/env node

const fs = require('fs')
const path = require('path')

const repoRoot = path.resolve(__dirname, '..')
const readinessPath = path.join(repoRoot, 'openspec', 'changes', 'commercial-delivery', 'release-readiness.json')
const acceptanceDocPath = path.join(repoRoot, 'doc', 'COMMERCIAL-RELEASE-ACCEPTANCE.md')
const completionAuditPath = path.join(repoRoot, 'doc', 'COMMERCIAL-GOAL-COMPLETION-AUDIT.md')
const errors = []

const readText = filePath => fs.readFileSync(filePath, 'utf8')

const parseJson = (filePath, label) => {
  try {
    return JSON.parse(readText(filePath))
  } catch (err) {
    errors.push(`${label} 解析失败: ${err.message}`)
    return null
  }
}

const assertFile = (label, relativePath) => {
  const absolutePath = path.join(repoRoot, relativePath)
  if (!fs.existsSync(absolutePath)) {
    errors.push(`${label} 缺少文件: ${relativePath}`)
    return ''
  }
  return readText(absolutePath)
}

const assertArrayIncludes = (label, actual, expected) => {
  if (!Array.isArray(actual)) {
    errors.push(`${label} 必须是数组`)
    return
  }
  expected.forEach(item => {
    if (!actual.includes(item)) {
      errors.push(`${label} 缺少: ${item}`)
    }
  })
}

const assertDocContains = (doc, terms) => {
  terms.forEach(term => {
    if (!doc.includes(term)) {
      errors.push(`COMMERCIAL-RELEASE-ACCEPTANCE.md 缺少关键内容: ${term}`)
    }
  })
}

const readiness = parseJson(readinessPath, 'release-readiness.json')
const acceptanceDoc = assertFile('商业验收说明', 'doc/COMMERCIAL-RELEASE-ACCEPTANCE.md')
const completionAudit = assertFile('目标完成度审计', 'doc/COMMERCIAL-GOAL-COMPLETION-AUDIT.md')

if (readiness) {
  const gates = Array.isArray(readiness.releaseGates) ? readiness.releaseGates : []
  const gateIds = gates.map(gate => gate.id)
  assertArrayIncludes('releaseGates', gateIds, [
    'local-full-verification',
    'release-check',
    'openspec-strict',
    'gitnexus-refresh',
    'gitnexus-change-impact'
  ])

  const commands = gates.map(gate => gate.command)
  assertArrayIncludes('releaseGates.command', commands, [
    'bash scripts/verify-local.sh --full',
    'bash scripts/release-check.sh',
    'openspec validate --all --strict --json',
    'node /Users/pengchengkeji/GitNexus/gitnexus/dist/cli/index.js analyze --force --skip-agents-md /Users/pengchengkeji/Documents/GitHub/pengcheng-admin',
    'mcp__gitnexus__.detect_changes(repo="pengcheng-admin", scope="all")'
  ])

  const journeys = Array.isArray(readiness.acceptanceJourneys) ? readiness.acceptanceJourneys : []
  const journeyIds = journeys.map(journey => journey.id)
  assertArrayIncludes('acceptanceJourneys', journeyIds, [
    'login',
    'oa',
    'crm',
    'ai',
    'mobile',
    'admin'
  ])

  journeys.forEach(journey => {
    if (!Array.isArray(journey.entryPoints) || journey.entryPoints.length === 0) {
      errors.push(`${journey.id} 缺少 entryPoints`)
    } else {
      journey.entryPoints.forEach(filePath => assertFile(`${journey.id} entryPoint`, filePath))
    }

    if (!Array.isArray(journey.acceptance) || journey.acceptance.length === 0) {
      errors.push(`${journey.id} 缺少 acceptance`)
    }
  })

  const risks = Array.isArray(readiness.remainingRisks) ? readiness.remainingRisks : []
  const riskIds = risks.map(risk => risk.id)
  assertArrayIncludes('remainingRisks', riskIds, [
    'pr6-merge',
    'live-environment-smoke',
    'deferred-crm-capabilities',
    'full-saas-tenant-isolation'
  ])
}

assertDocContains(acceptanceDoc, [
  '发布结论',
  '交付门禁',
  '运维验收',
  '客户验收旅程',
  '首发延期项',
  'GitNexus',
  'OpenSpec',
  'bash scripts/release-check.sh'
])

assertDocContains(completionAudit, [
  'Prompt-To-Artifact Checklist',
  'Verification Evidence',
  'Completion Decision',
  'The overall goal is not yet complete',
  'PR #6',
  'GitNexus',
  'bash scripts/release-check.sh'
])

console.log('[verify-release-readiness] 扫描完成')
console.log(`错误: ${errors.length}`)

if (errors.length) {
  console.error('\n错误明细:')
  errors.forEach(error => console.error(`- ${error}`))
  process.exit(1)
}
