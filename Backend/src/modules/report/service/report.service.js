import { asyncHandler } from "../../../utilis/response/error.response.js"
import { successResponse } from "../../../utilis/response/success.response.js"
import { transactionModel } from "../../../DB/models/Transaction.model.js"

// Build a `date` range sub-filter from optional ISO query params.
const buildDateMatch = (startDate, endDate) => {
    const range = {}
    if (startDate) range.$gte = new Date(startDate)
    if (endDate) range.$lte = new Date(endDate)
    return Object.keys(range).length ? { date: range } : {}
}

// GET /report/summary — period income / expense / net + counts.
export const getSummary = asyncHandler(async (req, res, next) => {
    const userId = req.user._id
    const { startDate, endDate } = req.query
    const match = { userId, deletedAt: null, ...buildDateMatch(startDate, endDate) }

    const rows = await transactionModel.aggregate([
        { $match: match },
        { $group: { _id: "$transactionType", total: { $sum: "$amount" }, count: { $sum: 1 } } },
    ])

    const totals = { income: 0, expense: 0, transfer: 0, transactionCount: 0 }
    for (const r of rows) {
        if (r._id in totals) totals[r._id] = r.total
        totals.transactionCount += r.count
    }
    const netSavings = totals.income - totals.expense
    return successResponse({ res, message: "report summary", data: { ...totals, netSavings } })
})

// GET /report/spending-by-category — expense totals grouped by category.
export const getSpendingByCategory = asyncHandler(async (req, res, next) => {
    const userId = req.user._id
    const { startDate, endDate } = req.query
    const match = { userId, deletedAt: null, transactionType: "expense", ...buildDateMatch(startDate, endDate) }

    const breakdown = await transactionModel.aggregate([
        { $match: match },
        { $group: { _id: "$categoryId", total: { $sum: "$amount" }, count: { $sum: 1 } } },
        { $lookup: { from: "categories", localField: "_id", foreignField: "_id", as: "category" } },
        { $unwind: { path: "$category", preserveNullAndEmptyArrays: true } },
        { $project: { _id: 0, categoryId: "$_id", categoryName: "$category.categoryName", total: 1, count: 1 } },
        { $sort: { total: -1 } },
    ])
    return successResponse({ res, message: "spending by category", data: { breakdown } })
})

// GET /report/monthly-trend — income vs expense per month for the last N months.
export const getMonthlyTrend = asyncHandler(async (req, res, next) => {
    const userId = req.user._id
    const months = Math.min(Math.max(parseInt(req.query.months) || 6, 1), 24)
    const since = new Date()
    since.setMonth(since.getMonth() - (months - 1))
    since.setDate(1)
    since.setHours(0, 0, 0, 0)

    const rows = await transactionModel.aggregate([
        { $match: { userId, deletedAt: null, date: { $gte: since } } },
        {
            $group: {
                _id: { y: { $year: "$date" }, m: { $month: "$date" }, t: "$transactionType" },
                total: { $sum: "$amount" },
            },
        },
        { $sort: { "_id.y": 1, "_id.m": 1 } },
    ])

    const byMonth = {}
    for (const r of rows) {
        const key = `${r._id.y}-${String(r._id.m).padStart(2, "0")}`
        if (!byMonth[key]) byMonth[key] = { month: key, income: 0, expense: 0 }
        if (r._id.t === "income") byMonth[key].income = r.total
        if (r._id.t === "expense") byMonth[key].expense = r.total
    }
    return successResponse({ res, message: "monthly trend", data: { trend: Object.values(byMonth) } })
})
