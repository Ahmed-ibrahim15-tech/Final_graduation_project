import { Router } from "express"
import * as recurringService from "./service/recurring-rules.service.js"
import * as validator from "./recurring-rules.validation.js"
import { authentication } from "../../middleware/authentication.middleware.js"
import { validation } from "../../middleware/validation.middleware.js"

const router = Router()

router.post("/create", authentication(), validation(validator.createRule), recurringService.createRule)
router.get("/all", authentication(), recurringService.getRules)
router.get("/:ruleId", authentication(), validation(validator.ruleId), recurringService.getRuleById)
router.patch("/update/:ruleId", authentication(), validation(validator.updateRule), recurringService.updateRule)
router.delete("/delete/:ruleId", authentication(), validation(validator.ruleId), recurringService.deleteRule)

export default router
