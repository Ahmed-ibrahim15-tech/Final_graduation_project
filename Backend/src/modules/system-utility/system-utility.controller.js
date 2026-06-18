import { Router } from "express"
import * as systemService from "./service/system-utility.service.js"

const router = Router()

router.get("/health", systemService.health)
router.get("/enums", systemService.getEnums)

export default router
