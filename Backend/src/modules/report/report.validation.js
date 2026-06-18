import joi from "joi"

export const reportRange = joi.object({
    query: joi.object({
        startDate: joi.date(),
        endDate: joi.date(),
    }),
})

export const monthlyTrend = joi.object({
    query: joi.object({
        months: joi.number().integer().min(1).max(24),
    }),
})
