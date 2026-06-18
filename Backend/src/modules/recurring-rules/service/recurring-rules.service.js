import { asyncHandler } from "../../../utilis/response/error.response.js"
import { successResponse } from "../../../utilis/response/success.response.js"
import { autoTransactionModel } from "../../../DB/models/AutoTransaction.model.js"

// POST /recurring-rules/create
export const createRule = asyncHandler(async (req, res, next) => {
    const { accountId, categoryId, transactionType, amount, note, frequency, interval, startDate, endDate, currency } = req.body
    const start = startDate ? new Date(startDate) : new Date()
    const rule = await autoTransactionModel.create({
        userId: req.user._id,
        accountId,
        categoryId,
        transactionType,
        amount,
        note,
        frequency,
        interval,
        startDate: start,
        endDate: endDate ? new Date(endDate) : undefined,
        nextExecutionDate: start,
        currency,
    })
    return successResponse({ res, status: 201, message: "recurring rule created", data: { rule } })
})

// GET /recurring-rules/all
export const getRules = asyncHandler(async (req, res, next) => {
    const rules = await autoTransactionModel.find({ userId: req.user._id }).sort({ createdAt: -1 })
    return successResponse({ res, message: "recurring rules", data: { rules } })
})

// GET /recurring-rules/:ruleId
export const getRuleById = asyncHandler(async (req, res, next) => {
    const rule = await autoTransactionModel.findOne({ _id: req.params.ruleId, userId: req.user._id })
    if (!rule) return next(new Error("rule not found", { cause: 404 }))
    return successResponse({ res, message: "recurring rule", data: { rule } })
})

// PATCH /recurring-rules/update/:ruleId
export const updateRule = asyncHandler(async (req, res, next) => {
    const rule = await autoTransactionModel.findOneAndUpdate(
        { _id: req.params.ruleId, userId: req.user._id },
        req.body,
        { new: true },
    )
    if (!rule) return next(new Error("rule not found", { cause: 404 }))
    return successResponse({ res, message: "recurring rule updated", data: { rule } })
})

// DELETE /recurring-rules/delete/:ruleId  (deactivate)
export const deleteRule = asyncHandler(async (req, res, next) => {
    const rule = await autoTransactionModel.findOneAndUpdate(
        { _id: req.params.ruleId, userId: req.user._id },
        { isActive: false },
        { new: true },
    )
    if (!rule) return next(new Error("rule not found", { cause: 404 }))
    return successResponse({ res, message: "recurring rule deactivated", data: { rule } })
})
