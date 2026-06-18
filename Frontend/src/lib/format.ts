import type { FormatEGP } from '../types'

export const formatEGP: FormatEGP = (n, { sign = false, dec = false } = {}) => {
  const abs = Math.abs(n)
  const formatted = dec
    ? abs.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
    : Math.round(abs).toLocaleString('en-US')
  const prefix = n < 0 ? '−' : sign && n > 0 ? '+' : ''
  return `${prefix}E£${formatted}`
}
