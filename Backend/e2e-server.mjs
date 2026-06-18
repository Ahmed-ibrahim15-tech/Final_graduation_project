// E2E backend: boots the real app on an in-memory Mongo at :3000 and seeds a
// CONFIRMED demo user (+ sample data) so the Android app can log in without the
// email-OTP step. Login: demo@openfin.dev / Demo1234
import { MongoMemoryServer } from "mongodb-memory-server"
import mongoose from "mongoose"

const mongo = await MongoMemoryServer.create()
process.env.DB_URL = mongo.getUri("FinanceTracker")
process.env.PORT = "3000"
process.env.MODE = "dev"

await import("./index.js")

for (let i = 0; i < 80 && mongoose.connection.readyState !== 1; i++) {
  await new Promise((r) => setTimeout(r, 150))
}

const { userModel } = await import("./src/DB/models/User.model.js")
const { categoryModel, defaultCategories } = await import("./src/DB/models/Category.model.js")
const { accountModel } = await import("./src/DB/models/Account.model.js")
const { transactionModel } = await import("./src/DB/models/Transaction.model.js")
const { budgetModel } = await import("./src/DB/models/Budget.model.js")
const { savingGoalModel } = await import("./src/DB/models/SavingGoals.model.js")
const { hashing } = await import("./src/utilis/security/hash.js")

const user = await userModel.create({
  userName: "Demo User",
  email: "demo@openfin.dev",
  password: hashing({ plainText: "Demo1234" }),
  phone: "01012345678",
  isConfirmed: true,
  isActive: true,
})

const cats = await categoryModel.insertMany(defaultCategories.map((c) => ({ ...c, userId: user._id })))
const food = cats.find((c) => c.categoryName === "Food")
const transport = cats.find((c) => c.categoryName === "Transport")
const salary = cats.find((c) => c.categoryName === "Salary")

const nbe = await accountModel.create({ userId: user._id, accountName: "NBE Current", accountType: "checking", balance: 41250, currency: "EGP" })
const cib = await accountModel.create({ userId: user._id, accountName: "CIB Credit Card", accountType: "credit", balance: 3240, currency: "EGP" })

await transactionModel.insertMany([
  { userId: user._id, accountId: nbe._id, categoryId: salary._id, amount: 18500, transactionType: "income", title: "Salary May", shopName: "Acme Corp", date: new Date(), status: "completed" },
  { userId: user._id, accountId: cib._id, categoryId: food._id, amount: 214, transactionType: "expense", title: "Food delivery", shopName: "Talabat", date: new Date(), status: "completed" },
  { userId: user._id, accountId: nbe._id, categoryId: food._id, amount: 742, transactionType: "expense", title: "Weekly shop", shopName: "Seoudi Market", date: new Date(), status: "completed" },
  { userId: user._id, accountId: cib._id, categoryId: transport._id, amount: 86, transactionType: "expense", title: "Uber trip", shopName: "Uber Maadi", date: new Date(), status: "completed" },
])

await budgetModel.create({ userId: user._id, categoryId: food._id, amount: 4000, spent: 956, interval: "monthly", startDate: new Date() })
await savingGoalModel.create({ userId: user._id, goalName: "Emergency fund", targetAmount: 50000, currentAmount: 32500, priority: "high" })

console.log("================ E2E SEED READY ================")
console.log("login: demo@openfin.dev / Demo1234  | backend on :3000")
console.log("===============================================")
