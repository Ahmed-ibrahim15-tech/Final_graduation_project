import { useState, useEffect, useRef, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { Icon } from '../ui/Icon'
import { useOF } from '../../hooks/useOF'

interface GlobalSearchProps {
  open: boolean
  onClose: () => void
}

export function GlobalSearch({ open, onClose }: GlobalSearchProps) {
  const { tx, accounts, setOpenTx } = useOF()
  const navigate = useNavigate()
  const [query, setQuery] = useState('')
  const inputRef = useRef<HTMLInputElement>(null)

  useEffect(() => {
    if (open) {
      setQuery('')
      setTimeout(() => inputRef.current?.focus(), 50)
    }
  }, [open])

  useEffect(() => {
    if (!open) return
    const handler = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose()
    }
    window.addEventListener('keydown', handler)
    return () => window.removeEventListener('keydown', handler)
  }, [open, onClose])

  const q = query.trim().toLowerCase()

  const matchedTx = q
    ? tx.filter(
        (t) =>
          t.merchant.toLowerCase().includes(q) ||
          t.note.toLowerCase().includes(q)
      ).slice(0, 5)
    : []

  const matchedAccounts = q
    ? accounts.filter(
        (a) =>
          a.bank.toLowerCase().includes(q) ||
          a.label.toLowerCase().includes(q)
      ).slice(0, 3)
    : []

  const hasResults = matchedTx.length > 0 || matchedAccounts.length > 0

  const handleSelectTx = useCallback(
    (t: (typeof tx)[number]) => {
      setOpenTx(t)
      onClose()
    },
    [setOpenTx, onClose]
  )

  const handleSelectAccount = useCallback(() => {
    navigate('/accounts')
    onClose()
  }, [navigate, onClose])

  if (!open) return null

  return (
    <div
      className="fixed inset-0 z-50 flex items-start justify-center pt-[10vh] px-4"
      role="dialog"
      aria-modal="true"
      aria-label="Search"
    >
      {/* Backdrop */}
      <div
        className="absolute inset-0 bg-black/40"
        onClick={onClose}
        aria-hidden="true"
      />

      {/* Search panel */}
      <div
        className="relative w-full max-w-xl bg-surface rounded-[24px] overflow-hidden"
        style={{ boxShadow: 'var(--shadow-lg)', animation: 'modalPop .2s var(--ease) both' }}
      >
        {/* Input row */}
        <div className="flex items-center gap-3 px-4 h-14 border-b border-hairline">
          <Icon name="search" size={20} className="text-on-surface-faint shrink-0" />
          <input
            ref={inputRef}
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search transactions, accounts…"
            className="flex-1 bg-transparent t-body text-on-surface placeholder:text-on-surface-faint outline-none"
            aria-label="Search transactions and accounts"
            onKeyDown={(e) => e.key === 'Escape' && onClose()}
          />
          {query && (
            <button
              onClick={() => setQuery('')}
              className="text-on-surface-faint hover:text-on-surface"
              aria-label="Clear search"
            >
              <Icon name="close" size={18} />
            </button>
          )}
          <kbd className="hidden sm:inline t-micro bg-surface-high px-1.5 py-0.5 rounded text-on-surface-faint">
            Esc
          </kbd>
        </div>

        {/* Results */}
        {q && (
          <div className="max-h-80 overflow-y-auto py-2">
            {!hasResults && (
              <p className="px-4 py-6 text-center t-body text-on-surface-faint">
                No results for "{query}"
              </p>
            )}

            {matchedTx.length > 0 && (
              <div>
                <p className="px-4 py-1.5 t-micro text-on-surface-faint uppercase tracking-widest">
                  Transactions
                </p>
                {matchedTx.map((t) => (
                  <button
                    key={t.id}
                    onClick={() => handleSelectTx(t)}
                    className="w-full flex items-center gap-3 px-4 py-2.5 hover:bg-surface-high text-left transition-colors"
                  >
                    <span className="w-8 h-8 rounded-full bg-primary-soft flex items-center justify-center shrink-0">
                      <Icon name="receipt_long" size={16} className="text-primary" />
                    </span>
                    <div className="flex-1 min-w-0">
                      <p className="t-body text-on-surface truncate">{t.merchant}</p>
                      {t.note && (
                        <p className="t-micro text-on-surface-faint truncate">{t.note}</p>
                      )}
                    </div>
                    <span className="t-label text-on-surface-variant shrink-0">
                      {t.amount < 0 ? `−E£${Math.abs(t.amount).toFixed(0)}` : `+E£${t.amount.toFixed(0)}`}
                    </span>
                  </button>
                ))}
              </div>
            )}

            {matchedAccounts.length > 0 && (
              <div>
                <p className="px-4 py-1.5 t-micro text-on-surface-faint uppercase tracking-widest">
                  Accounts
                </p>
                {matchedAccounts.map((a) => (
                  <button
                    key={a.id}
                    onClick={handleSelectAccount}
                    className="w-full flex items-center gap-3 px-4 py-2.5 hover:bg-surface-high text-left transition-colors"
                  >
                    <span className="w-8 h-8 rounded-full bg-primary-soft flex items-center justify-center shrink-0">
                      <Icon name="account_balance" size={16} className="text-primary" />
                    </span>
                    <div className="flex-1 min-w-0">
                      <p className="t-body text-on-surface truncate">{a.bank}</p>
                      <p className="t-micro text-on-surface-faint truncate">{a.label} · {a.type}</p>
                    </div>
                    <Icon name="chevron_right" size={18} className="text-on-surface-faint shrink-0" />
                  </button>
                ))}
              </div>
            )}
          </div>
        )}

        {!q && (
          <div className="px-4 py-6 text-center t-body text-on-surface-faint">
            Type to search transactions and accounts
          </div>
        )}
      </div>
    </div>
  )
}
