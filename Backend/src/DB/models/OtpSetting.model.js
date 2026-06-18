import mongoose, { model, Schema, Types } from "mongoose";

export const otpTypes={
    emailConfirmation:'emailConfirmation',
    resetPassword:'resetPassword',
    reActivation:'reActivation',
    
}

const otpSchema=new Schema({
    userId:{type:Types.ObjectId,ref:'User',required:true},
    otp:{type:String,required:true},
    otpTime:{type:Date,default:Date.now},
    expiresAt:Date,
    attempts:{type:Number,default:0},
    otpType:{type:String,enum:Object.values(otpTypes),required:true}
},{timestamps:true})

otpSchema.index({ expiresAt: 1 }, { expireAfterSeconds: 0 })

export const otpModel=mongoose.models.OTP || model('OTP',otpSchema)