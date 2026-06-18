import { useState } from 'react'
import { Link, Navigate } from 'react-router-dom'
import { Icon } from '../components/ui/Icon'
import { Field } from '../components/ui/Field'
import { Button } from '../components/ui/Button'
import { useOF } from '../hooks/useOF'

export function Login() {
  const { login, authed, booting } = useOF()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  if (!booting && authed) return <Navigate to="/overview" replace />

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    if (busy) return
    setError('')
    setBusy(true)
    try {
      await login(email, password)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Sign in failed. Please try again.')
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
          <h1 className="t-h2 text-on-surface mb-1">Welcome back</h1>
          <p className="t-body text-on-surface-variant mb-6">Sign in to your account</p>

          <form onSubmit={handleSubmit} className="flex flex-col gap-4">
            <Field
              label="Email"
              type="email"
              placeholder="you@example.com"
              autoComplete="email"
              required
              value={email}
              onChange={e => setEmail(e.target.value)}
            />
            <Field
              label="Password"
              type="password"
              placeholder="••••••••"
              autoComplete="current-password"
              required
              value={password}
              onChange={e => setPassword(e.target.value)}
            />
            {error && (
              <p className="t-bodysm text-negative flex items-center gap-1.5" role="alert">
                <Icon name="error" size={16} />{error}
              </p>
            )}
            <Button type="submit" disabled={busy} className="w-full justify-center mt-2">
              {busy ? 'Signing in…' : 'Sign in'}
            </Button>
          </form>

          <p className="t-body text-on-surface-variant text-center mt-6">
            New to OpenFin?{' '}
            <Link to="/signup" className="text-primary font-semibold hover:underline">
              Create account
            </Link>
          </p>
        </div>

        <p className="t-bodysm text-on-surface-faint text-center mt-5">
          Demo login — <span className="text-on-surface-variant">demo@openfin.dev</span> / <span className="text-on-surface-variant">Demo1234</span>
        </p>
      </div>
    </div>
  )
}
