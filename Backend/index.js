// Load committed config into process.env BEFORE anything else reads it.
import "./src/config/env.defaults.js"
import express from "express"
import { Bootstrap } from "./src/app.controller.js"
import "./src/DB/models/User.model.js"

const app = express()

Bootstrap(app, express)

// On Vercel the app itself is the entrypoint (it's imported and invoked per request),
// so we must NOT bind a port there. Locally / on a normal host we start a listener.
if (!process.env.VERCEL) {
    const port = process.env.PORT || 5000
    app.listen(port, () => console.log(`app listening success in port == ${port}`))
}

export default app
