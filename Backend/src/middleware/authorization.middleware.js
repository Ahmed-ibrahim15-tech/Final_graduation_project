export const authorization = (...allowedRoles) => {
    return (req, res, next) => {
        if (!req.user || !allowedRoles.includes(req.user.role)) {
            return next(new Error('not authorized', { cause: 403 }))
        }
        return next()
    }
}
