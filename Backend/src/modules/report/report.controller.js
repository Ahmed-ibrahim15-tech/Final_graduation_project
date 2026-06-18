import { Router } from "express"
import * as reportService from "./service/report.service.js"
import * as validator from "./report.validation.js"
import { authentication } from "../../middleware/authentication.middleware.js"
import { validation } from "../../middleware/validation.middleware.js"

const router = Router()

router.get("/summary", authentication(), validation(validator.reportRange), reportService.getSummary)
router.get("/spending-by-category", authentication(), validation(validator.reportRange), reportService.getSpendingByCategory)
router.get("/monthly-trend", authentication(), validation(validator.monthlyTrend), reportService.getMonthlyTrend)

export default router
