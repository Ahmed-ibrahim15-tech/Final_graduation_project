import { compareSync, hashSync } from "bcrypt"

export const hashing=({plainText=''}={})=>{
    const salt = Math.max(12, parseInt(process.env.SALT) || 12);
    const hash= hashSync(plainText,salt);
    return hash
}
export const comparing=({plainText='',hashValue=''}={})=>{
    const compare= compareSync(plainText,hashValue);
    return compare
}