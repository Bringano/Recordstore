import { useEffect, useRef, useState, type FormEvent } from 'react'
import { ArrowRight, LockKeyhole, X } from 'lucide-react'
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

export function LoginDialog({ onClose, onLogin }: { onClose: () => void; onLogin: (session: Session) => void }) {
  const dialog = useRef<HTMLDialogElement>(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    dialog.current?.showModal()
  }, [])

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
    <dialog ref={dialog} aria-labelledby="login-title" onCancel={(event) => {
      event.preventDefault()
      if (!busy) onClose()
    }}>
      <button className="icon-button close" type="button" onClick={onClose} disabled={busy} aria-label="Stäng"><X size={21} /></button>
      <span className="section-icon"><LockKeyhole size={21} /></span>
      <h2 id="login-title">Logga in</h2>
      <p className="muted">Använd ditt administratörskonto för Recordstore.</p>
      <form className="login-form" onSubmit={submit}>
        <label>E-postadress<input name="email" type="email" autoComplete="username" required autoFocus /></label>
        <label>Lösenord<input name="password" type="password" autoComplete="current-password" required /></label>
        {error && <p className="error" role="alert">{error}</p>}
        <button className="primary" type="submit" disabled={busy}>{busy ? 'Loggar in…' : 'Logga in'}<ArrowRight size={18} /></button>
      </form>
    </dialog>
  )
}
