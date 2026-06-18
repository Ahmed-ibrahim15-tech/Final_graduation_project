// Throwaway smoke test: boots the backend against an in-memory MongoDB
// (NOT the committed Atlas), then probes a few read-only / validation paths.
import { MongoMemoryServer } from 'mongodb-memory-server'

const mongo = await MongoMemoryServer.create()
process.env.DB_URL = mongo.getUri('FinanceTracker')
process.env.PORT = '4999'
process.env.MODE = 'dev'

await import('./index.js') // boots Express + connects Mongoose to the in-memory DB

const BASE = 'http://localhost:4999'
const wait = (ms) => new Promise((r) => setTimeout(r, ms))

// poll until the server answers
let up = false
for (let i = 0; i < 40 && !up; i++) {
  try { const r = await fetch(BASE + '/'); if (r.ok) up = true } catch { await wait(250) }
}
console.log('\n================ SMOKE RESULTS ================')
console.log('server reachable:', up)

async function probe(label, method, path, body) {
  try {
    const res = await fetch(BASE + path, {
      method,
      headers: body ? { 'content-type': 'application/json' } : undefined,
      body: body ? JSON.stringify(body) : undefined,
    })
    const text = await res.text()
    console.log(`\n[${label}] ${method} ${path} -> ${res.status}`)
    console.log('  ', text.slice(0, 240).replace(/\n/g, ' '))
  } catch (e) {
    console.log(`\n[${label}] ${method} ${path} -> ERROR ${e.message}`)
  }
}

await probe('root', 'GET', '/')
await probe('notfound', 'GET', '/does-not-exist')
await probe('login-validation', 'POST', '/auth/login', { email: 'bad' })        // expect 400 validation, no email sent
await probe('auth-required', 'GET', '/account')                                  // expect 401 (no token)
await probe('category-noauth', 'GET', '/category')                              // probe auth on category
await probe('dashboard-noauth', 'GET', '/dashboard')                            // probe auth on dashboard

console.log('\n================ END SMOKE ================')
await mongo.stop()
process.exit(0)
