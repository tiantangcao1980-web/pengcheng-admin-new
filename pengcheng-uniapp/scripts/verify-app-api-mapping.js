#!/usr/bin/env node

const fs = require('fs')
const path = require('path')

const uniappRoot = path.resolve(__dirname, '..')
const projectRoot = path.resolve(uniappRoot, '..')
const apiFile = path.join(uniappRoot, 'utils', 'api.js')
const controllerRoot = path.join(projectRoot, 'pengcheng-api', 'pengcheng-app-api', 'src', 'main', 'java', 'com', 'pengcheng', 'app', 'controller')
const sourceRoots = [
  path.join(uniappRoot, 'pages'),
  path.join(uniappRoot, 'utils')
]
const appApiDomains = new Set([
  'ai',
  'approval',
  'attendance',
  'customer',
  'leave',
  'pay',
  'payment',
  'workbench'
])

const normalizePath = (value) => {
  return String(value || '')
    .replace(/\?.*$/, '')
    .replace(/\$\{[^}]+\}/g, '{param}')
    .replace(/\{[^}]+\}/g, '{param}')
    .replace(/\/+/g, '/')
    .replace(/\/$/, '')
}

const parseFrontendAppApis = () => {
  const content = fs.readFileSync(apiFile, 'utf8')
  const matches = content.match(/\/api\/app\/[A-Za-z0-9_/$?{}.-]*/g) || []
  return new Set(matches.map(normalizePath))
}

const parseControllerMappings = () => {
  const routes = new Set()
  const files = fs.readdirSync(controllerRoot).filter(file => file.endsWith('.java'))

  files.forEach(file => {
    const content = fs.readFileSync(path.join(controllerRoot, file), 'utf8')
    const classMatch = content.match(/@RequestMapping\("([^"]+)"\)/)
    const classPath = classMatch ? classMatch[1] : ''

    const methodRegex = /@(GetMapping|PostMapping|PutMapping|DeleteMapping)(?:\("([^"]*)"\))?/g
    let match
    while ((match = methodRegex.exec(content)) !== null) {
      const methodPath = match[2] || ''
      const joined = `/api${classPath}${methodPath ? (methodPath.startsWith('/') ? methodPath : `/${methodPath}`) : ''}`
      routes.add(normalizePath(joined))
    }
  })

  return routes
}

const walkFiles = (dir, files = []) => {
  if (!fs.existsSync(dir)) return files
  fs.readdirSync(dir, { withFileTypes: true }).forEach(entry => {
    const fullPath = path.join(dir, entry.name)
    if (entry.isDirectory()) {
      walkFiles(fullPath, files)
    } else if (/\.(js|vue)$/.test(entry.name)) {
      files.push(fullPath)
    }
  })
  return files
}

const parseLegacyAppApiLiterals = () => {
  const violations = []
  const files = sourceRoots.flatMap(root => walkFiles(root))

  files.forEach(file => {
    const content = fs.readFileSync(file, 'utf8')
    const regex = /['"`](\/api\/[^'"`\s)]+)['"`]/g
    let match
    while ((match = regex.exec(content)) !== null) {
      const route = normalizePath(match[1])
      const [, domain] = route.match(/^\/api\/([^/]+)/) || []
      if (appApiDomains.has(domain) && !route.startsWith('/api/app/')) {
        const line = content.slice(0, match.index).split('\n').length
        violations.push({
          file: path.relative(uniappRoot, file),
          line,
          route
        })
      }
    }
  })

  return violations
}

const frontendApis = parseFrontendAppApis()
const backendApis = parseControllerMappings()
const legacyAppApiLiterals = parseLegacyAppApiLiterals()

const missingInBackend = [...frontendApis].filter(route => !backendApis.has(route))
const missingInFrontend = [...backendApis].filter(route => !frontendApis.has(route))

console.log('[verify-app-api-mapping] 扫描完成')
console.log(`前端接口: ${frontendApis.size}，后端接口: ${backendApis.size}`)

if (missingInBackend.length) {
  console.error('\n前端存在但后端未发现:')
  missingInBackend.forEach(route => console.error(`- ${route}`))
}

if (missingInFrontend.length) {
  console.warn('\n后端存在但前端未使用:')
  missingInFrontend.forEach(route => console.warn(`- ${route}`))
}

if (legacyAppApiLiterals.length) {
  console.error('\n移动端存在缺少 /api/app 前缀的 App 业务接口:')
  legacyAppApiLiterals.forEach(item => console.error(`- ${item.file}:${item.line} ${item.route}`))
}

if (missingInBackend.length || legacyAppApiLiterals.length) {
  process.exit(1)
}
