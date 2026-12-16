import { useState, type FormEvent } from 'react'
import { ArrowRight, Disc3 } from 'lucide-react'
import { describeError, login } from './api'

export interface Session {
  token: string
  email: string
}

function hasAdminRole(token: string) {
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')
    return JSON.parse(atob(payload)).role === 'ADMIN'
  } catch {
    return false
  }
}

export function LoginPage({ expired, onLogin }: { expired: boolean; onLogin: (session: Session) => void }) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (busy) return
    const form = new FormData(event.currentTarget)
    const email = String(form.get('email')).trim()
    setBusy(true)
    setError('')
    try {
      const { token } = await login(email, String(form.get('password')))
      if (!hasAdminRole(token)) {
        setError('Kontot saknar administratörsbehörighet.')
        return
      }
      onLogin({ token, email })
    } catch (failure) {
      setError(describeError(failure, 'login'))
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="login-page">
      <section className="form-panel login-panel" aria-labelledby="login-title">
        <p className="brand"><Disc3 size={27} strokeWidth={2.2} aria-hidden="true" /><span>recordstore<span className="registered">®</span></span></p>
        <h1 id="login-title">Logga in</h1>
        <p className="muted">Använd ditt administratörskonto för Recordstore.</p>
        {expired && <p className="error" role="alert">Sessionen har gått ut. Logga in igen.</p>}
        <form className="login-form" onSubmit={submit}>
          <label>E-postadress<input name="email" type="email" autoComplete="username" required autoFocus /></label>
          <label>Lösenord<input name="password" type="password" autoComplete="current-password" required /></label>
          {error && <p className="error" role="alert">{error}</p>}
          <button className="primary" type="submit" disabled={busy}>{busy ? 'Loggar in…' : 'Logga in'}<ArrowRight size={18} aria-hidden="true" /></button>
        </form>
      </section>
    </main>
  )
}
