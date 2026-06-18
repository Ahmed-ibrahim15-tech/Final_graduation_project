import { useState } from 'react'
import { Link, Navigate } from 'react-router-dom'
import { Icon } from '../components/ui/Icon'
import { Field } from '../components/ui/Field'
import { Button } from '../components/ui/Button'
import { useOF } from '../hooks/useOF'
import { authApi } from '../lib/api'

export function Signup() {
  const { login, authed, booting } = useOF()
  const [step, setStep] = useState<'form' | 'confirm'>('form')

  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [phone, setPhone] = useState('')
  const [password, setPassword] = useState('')
  const [code, setCode] = useState('')

  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  if (!booting && authed) return <Navigate to="/overview" replace />

  const handleSignup = async (e: React.FormEvent) => {
    e.preventDefault()
    if (busy) return
    setError('')
    setBusy(true)
    try {
      await authApi.signup({
        userName: name.trim(),
        email: email.trim(),
        password,
        phone: phone.trim(),
        currency: 'EGP',
      })
      setStep('confirm')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not create account.')
    } finally {
      setBusy(false)
    }
  }

  const handleConfirm = async (e: React.FormEvent) => {
    e.preventDefault()
    if (busy) return
    setError('')
    setBusy(true)
    try {
      await authApi.confirmEmail(email.trim(), code.trim())
      await login(email, password) // auto sign-in + navigate to /overview
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Confirmation failed.')
      setBusy(false)
    }
  }

  return (
    <div className="min-h-dvh flex items-center justify-center bg-background p-4">
      <div className="w-full max-w-[400px]">
        {/* Brand */}
        <div className="flex items-center gap-3 mb-8 justify-center">
          <div
            className="w-10 h-10 rounded-[13px] flex items-center justify-center"
            style={{ background: 'var(--primary)' }}
          >
            <Icon name="account_balance_wallet" size={22} color="var(--on-primary)" fill={1} />
          </div>
          <span className="t-h2 text-on-surface">OpenFin</span>
        </div>

        <div className="bg-surface rounded-[28px] p-6" style={{ boxShadow: 'var(--shadow-md)' }}>
          {step === 'form' ? (
            <>
              <h1 className="t-h2 text-on-surface mb-1">Create account</h1>
              <p className="t-body text-on-surface-variant mb-6">Start tracking your finances</p>

              <form onSubmit={handleSignup} className="flex flex-col gap-4">
                <Field
                  label="Full name" type="text" placeholder="Yara Hassan" autoComplete="name"
                  required minLength={4} value={name} onChange={e => setName(e.target.value)}
                />
                <Field
                  label="Email" type="email" placeholder="you@example.com" autoComplete="email"
                  required value={email} onChange={e => setEmail(e.target.value)}
                />
                <Field
                  label="Phone" type="tel" placeholder="01012345678" autoComplete="tel"
                  required value={phone} onChange={e => setPhone(e.target.value)}
                />
                <Field
                  label="Password" type="password" placeholder="Create a password" autoComplete="new-password"
                  required value={password} onChange={e => setPassword(e.target.value)}
                />
                <p className="t-bodysm text-on-surface-faint -mt-1">
                  8+ characters with an uppercase letter, a lowercase letter, and a number.
                </p>
                {error && (
                  <p className="t-bodysm text-negative flex items-center gap-1.5" role="alert">
                    <Icon name="error" size={16} />{error}
                  </p>
                )}
                <Button type="submit" disabled={busy} className="w-full justify-center mt-1">
                  {busy ? 'Creating…' : 'Create account'}
                </Button>
              </form>

              <p className="t-body text-on-surface-variant text-center mt-6">
                Already have an account?{' '}
                <Link to="/login" className="text-primary font-semibold hover:underline">
                  Sign in
                </Link>
              </p>
            </>
          ) : (
            <>
              <h1 className="t-h2 text-on-surface mb-1">Confirm your email</h1>
              <p className="t-body text-on-surface-variant mb-6">
                We sent a 5-digit code to <span className="text-on-surface font-medium">{email}</span>.
              </p>

              <form onSubmit={handleConfirm} className="flex flex-col gap-4">
                <Field
                  label="Verification code" type="text" inputMode="numeric" placeholder="12345"
                  autoComplete="one-time-code" required maxLength={5}
                  value={code} onChange={e => setCode(e.target.value.replace(/\D/g, ''))}
                />
                {error && (
                  <p className="t-bodysm text-negative flex items-center gap-1.5" role="alert">
                    <Icon name="error" size={16} />{error}
                  </p>
                )}
                <Button type="submit" disabled={busy || code.length !== 5} className="w-full justify-center mt-1">
                  {busy ? 'Verifying…' : 'Confirm & sign in'}
                </Button>
              </form>

              <button
                onClick={() => { setStep('form'); setError('') }}
                className="t-bodysm text-on-surface-variant hover:text-on-surface transition-colors mt-5 mx-auto block"
              >
                ← Back
              </button>
            </>
          )}
        </div>
      </div>
    </div>
  )
}
