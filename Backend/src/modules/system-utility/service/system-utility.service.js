import mongoose from "mongoose"
import { asyncHandler } from "../../../utilis/response/error.response.js"
import { successResponse } from "../../../utilis/response/success.response.js"
import { currencyTypes, languageType, themeType } from "../../../DB/models/User.model.js"
import { categoryTypes, defaultCategories } from "../../../DB/models/Category.model.js"
import { transactionTypes } from "../../../DB/models/Transaction.model.js"
import { accountType } from "../../../DB/models/Account.model.js"

const DB_STATES = ["disconnected", "connected", "connecting", "disconnecting"]

// GET /system-utility/health — liveness + DB connection state.
export const health = asyncHandler(async (req, res, next) => {
    return successResponse({
        res,
        message: "ok",
        data: { status: "ok", db: DB_STATES[mongoose.connection.readyState] || "unknown" },
    })
})

// GET /system-utility/enums — every enum + default categories the client needs.
export const getEnums = asyncHandler(async (req, res, next) => {
    return successResponse({
        res,
        message: "enums",
        data: {
            currencies: Object.values(currencyTypes),
            languages: Object.values(languageType),
            themes: Object.values(themeType),
            categoryTypes: Object.values(categoryTypes),
            transactionTypes: Object.values(transactionTypes),
            accountTypes: Object.values(accountType),
            defaultCategories,
        },
    })
})
