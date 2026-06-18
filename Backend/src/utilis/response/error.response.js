
export const asyncHandler = (fun) => {
    return (req, res, next) => {
        fun(req, res, next).catch(error => {
            error.status = 500
            return next(error)
        })
    }
}

export const globalErrorHandeling = (error, req, res, next) => {
    const status = error.cause || 500
    // Only log stack traces for real server faults; expected 4xx (auth, validation,
    // not-found) just log a one-liner so dev output stays readable.
    if (status >= 500) console.error(error.stack)
    else console.warn(`${status} ${req.method} ${req.originalUrl} - ${error.message}`)
    return res.status(status).json({ success: false, message: error.message })
}