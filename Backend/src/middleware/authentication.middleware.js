import { userModel } from "../DB/models/User.model.js";
import { verifyToken } from "../utilis/security/token.js";

export const authentication=()=>{
    return async (req,res,next)=>{
        const header = req.headers.authorization;
        const parts = header?.split(' ');
        if (!parts || parts.length !== 2) {
            return next(new Error('authorization header required',{cause:401}))
        }
        const [scheme,token]=parts;
        let signature;
        switch (scheme.toLowerCase()) {
            case 'bearer':
                signature=process.env.ACCESS_SIGNATURE;
                break;
            case 'system':
                signature=process.env.ADMIN_ACCESS_SIGNATURE;
                break;

            default:
                return next(new Error('invalid authorization scheme',{cause:401}))
        }
        let decoded;
        try {
            decoded=verifyToken({token,signature});
        } catch (error) {
            return next(new Error('invalid or expired token',{cause:401}))
        }
        const user = await userModel.findOne({_id:decoded.id,isActive:true});
        if (!user) {
            return next(new Error('user not found',{cause:401}))
        }
        req.user=user;
        next();
    }
}
