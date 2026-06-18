import joi from "joi"
import { globalFields } from "../../globalFields.js"

const frequency = joi.string().valid("daily", "weekly", "monthly", "yearly")

export const createRule = joi.object({
    body: joi.object({
        accountId: globalFields.id.required(),
        categoryId: globalFields.id.required(),
        transactionType: globalFields.transactionType.required(),
        amount: globalFields.amount.required(),
        note: globalFields.note,
        frequency: frequency.required(),
        interval: joi.number().integer().min(1).required(),
        startDate: joi.date(),
        endDate: joi.date(),
        currency: globalFields.currency,
    }).required(),
})

export const ruleId = joi.object({
    params: joi.object({
        ruleId: globalFields.id.required(),
    }).required(),
})

export const updateRule = joi.object({
    params: joi.object({
        ruleId: globalFields.id.required(),
    }).required(),
    body: joi.object({
        amount: globalFields.amount,
        note: globalFields.note,
        frequency,
        interval: joi.number().integer().min(1),
        endDate: joi.date(),
        isActive: joi.boolean(),
    }).min(1).required(),
})
