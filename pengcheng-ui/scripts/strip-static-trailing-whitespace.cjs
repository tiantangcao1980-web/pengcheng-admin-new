const fs = require('fs')
const path = require('path')

const staticRoot = path.resolve(__dirname, '..', '..', 'pengcheng-starter', 'src', 'main', 'resources', 'static')
const textExtensions = new Set(['.css', '.html', '.js', '.json', '.map', '.svg'])

let changed = 0

const stripFile = filePath => {
  if (!textExtensions.has(path.extname(filePath))) {
    return
  }

  const before = fs.readFileSync(filePath, 'utf8')
  const after = before.replace(/[ \t]+(\r?\n)/g, '$1')
  if (after !== before) {
    fs.writeFileSync(filePath, after)
    changed += 1
  }
}

const walk = dir => {
  if (!fs.existsSync(dir)) {
    return
  }

  fs.readdirSync(dir, { withFileTypes: true }).forEach(entry => {
    const entryPath = path.join(dir, entry.name)
    if (entry.isDirectory()) {
      walk(entryPath)
      return
    }
    if (entry.isFile()) {
      stripFile(entryPath)
    }
  })
}

walk(staticRoot)

if (changed > 0) {
  console.log(`[strip-static-trailing-whitespace] cleaned ${changed} file(s)`)
}
