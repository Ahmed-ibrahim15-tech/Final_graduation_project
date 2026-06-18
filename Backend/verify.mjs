// Post-fix verification: boots the backend on an in-memory Mongo, checks the
// auth contract + new modules, seeds data and asserts the dashboard/report
// aggregations now return non-zero numbers (the transactionType fix).
import { MongoMemoryServer } from "mongodb-memory-server"
import mongoose from "mongoose"

const mongo = await MongoMemoryServer.create()
process.env.DB_URL = mongo.getUri("FinanceTracker")
process.env.PORT = "4998"
process.env.MODE = "dev"

await import("./index.js")

const BASE = "http://localhost:4998"
const wait = (ms) => new Promise((r) => setTimeout(r, ms))

// wait for HTTP up + mongoose connected
let up = false
for (let i = 0; i < 60 && !up; i++) {
  try { const r = await fetch(BASE + "/"); if (r.ok) up = true } catch { await wait(250) }
}
for (let i = 0; i < 40 && mongoose.connection.readyState !== 1; i++) await wait(150)

let pass = 0, fail = 0
const check = (name, cond, extra = "") => {
  console.log(`${cond ? "  PASS" : "  FAIL"}  ${name}${extra ? "  -> " + extra : ""}`)
  cond ? pass++ : fail++
}
async function req(method, path, { token, body } = {}) {
  const headers = {}
  if (body) headers["content-type"] = "application/json"
  if (token) headers["authorization"] = `bearer ${token}`
  const res = await fetch(BASE + path, { method, headers, body: body ? JSON.stringify(body) : undefined })
  let json = null
  try { json = await res.json() } catch {}
  return { status: res.status, json }
}

console.log("\n================ A. UNAUTH CONTRACT ================")
console.log("server up:", up, "| db connected:", mongoose.connection.readyState === 1)
check("GET / -> 200", (await req("GET", "/")).status === 200)
check("GET /dashboard (no token) -> 401 (was 500)", (await req("GET", "/dashboard")).status === 401)
check("GET /transaction/get-transactions (no token) -> 401", (await req("GET", "/transaction/get-transactions")).status === 401)
check("GET /account/total-balance (no token) -> 401 (route exists, was 404)", (await req("GET", "/account/total-balance")).status === 401)
check("GET /goal/statistics (no token) -> 401 (reachable, not shadowed)", (await req("GET", "/goal/statistics")).status === 401)
check("GET /budget/statistics (no token) -> 401 (reachable)", (await req("GET", "/budget/statistics")).status === 401)
const health = await req("GET", "/system-utility/health")
check("GET /system-utility/health -> 200", health.status === 200, JSON.stringify(health.json?.data))
check("GET /system-utility/enums -> 200 + currencies", (await req("GET", "/system-utility/enums")).json?.data?.currencies?.length > 0)
const valErr = await req("POST", "/auth/login", { body: { email: "bad" } })
check("POST /auth/login bad body -> 400 {success:false, errors}", valErr.status === 400 && valErr.json?.success === false && Array.isArray(valErr.json?.errors))

console.log("\n================ B. SEED + AUTH AGGREGATIONS ================")
const { userModel } = await import("./src/DB/models/User.model.js")
const { categoryModel } = await import("./src/DB/models/Category.model.js")
const { accountModel } = await import("./src/DB/models/Account.model.js")
const { transactionModel } = await import("./src/DB/models/Transaction.model.js")
const { generateToken } = await import("./src/utilis/security/token.js")

const user = await userModel.create({ userName: "Test User", email: "tester@example.com", password: "Hashed_Placeholder1", isActive: true })
const token = generateToken({ payload: { id: user._id }, signature: process.env.ACCESS_SIGNATURE, expiresIn: process.env.ACCESS_EXPIRESIN })

const profile = await req("GET", "/user/profile", { token })
check("GET /user/profile with bearer token -> 200", profile.status === 200, "user=" + (profile.json?.data?.user?.email || profile.json?.data?.email || "?"))

const food = await categoryModel.create({ userId: user._id, categoryName: "Food", categoryType: "expense" })
const salary = await categoryModel.create({ userId: user._id, categoryName: "Salary", categoryType: "income" })
const acct = await accountModel.create({ userId: user._id, accountName: "Main Wallet", accountType: "wallet", balance: 5000 })
const now = new Date()
await transactionModel.create([
  { userId: user._id, accountId: acct._id, categoryId: salary._id, amount: 10000, transactionType: "income", title: "Salary May", date: now, status: "completed" },
  { userId: user._id, accountId: acct._id, categoryId: food._id, amount: 250, transactionType: "expense", title: "Groceries", date: now, status: "completed" },
  { userId: user._id, accountId: acct._id, categoryId: food._id, amount: 150, transactionType: "expense", title: "Lunch", date: now, status: "completed" },
])

const dash = await req("GET", "/dashboard", { token })
const ov = dash.json?.data?.overview || {}
check("GET /dashboard -> 200", dash.status === 200)
check("dashboard income > 0 (transactionType fix)", Number(ov.totalIncome) === 10000, "totalIncome=" + ov.totalIncome)
check("dashboard expense > 0 (transactionType fix)", Number(ov.totalExpense) === 400, "totalExpense=" + ov.totalExpense)

const summary = await req("GET", "/report/summary", { token })
check("GET /report/summary income/expense correct", summary.json?.data?.income === 10000 && summary.json?.data?.expense === 400, JSON.stringify(summary.json?.data))
const sbc = await req("GET", "/report/spending-by-category", { token })
check("GET /report/spending-by-category -> non-empty", (sbc.json?.data?.breakdown?.length || 0) >= 1, "rows=" + (sbc.json?.data?.breakdown?.length))
const trend = await req("GET", "/report/monthly-trend", { token })
check("GET /report/monthly-trend -> non-empty", (trend.json?.data?.trend?.length || 0) >= 1)

console.log("\n================ C. NEW MODULES + AUTOTRANSACTION MODEL ================")
const rules0 = await req("GET", "/recurring-rules/all", { token })
check("GET /recurring-rules/all -> 200 (AutoTransaction model loads)", rules0.status === 200)
const ruleCreate = await req("POST", "/recurring-rules/create", { token, body: {
  accountId: acct._id.toString(), categoryId: food._id.toString(), transactionType: "expense",
  amount: 99, frequency: "monthly", interval: 1,
} })
check("POST /recurring-rules/create -> 201 (AutoTransaction create works)", ruleCreate.status === 201, ruleCreate.json?.message)

console.log(`\n================ RESULT: ${pass} passed, ${fail} failed ================`)
await mongoose.disconnect()
await mongo.stop()
process.exit(fail === 0 ? 0 : 1)
