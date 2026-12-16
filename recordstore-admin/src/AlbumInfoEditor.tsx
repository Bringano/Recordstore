import { useId, useRef, useState, type FormEvent } from 'react'
import { ApiError, describeError } from './api'

export function AlbumInfoEditor({ info, onSave }: {
  info: string | null
  onSave: (info: string) => Promise<void>
}) {
  const fieldId = useId()
  const [draft, setDraft] = useState<string | null>(null)
  const [saving, setSaving] = useState(false)
  const [saved, setSaved] = useState(false)
  const [error, setError] = useState('')
  const inFlight = useRef(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (draft === null || inFlight.current) return

    const text = draft.trim()
    if (text === (info ?? '').trim()) {
      setDraft(null)
      return
    }

    inFlight.current = true
    setSaving(true)
    setError('')
    try {
      await onSave(text)
      setDraft(null)
      setSaved(true)
    } catch (failure) {
      if (failure instanceof ApiError && failure.status === 404) setError('Albumet finns inte längre.')
      else if (failure instanceof ApiError && [401, 403, 502, 503, 504, 0].includes(failure.status)) {
        setError(describeError(failure, 'product'))
      } else setError('Albuminformationen kunde inte sparas. Försök igen.')
    } finally {
      inFlight.current = false
      setSaving(false)
    }
  }

  return (
    <div className="album-info-editor">
      {draft === null ? <>
        <p className="muted album-info">{info?.trim() ? info : 'Ingen albuminformation angiven.'}</p>
        <button type="button" className="session-button" onClick={() => {
          setDraft(info ?? '')
          setSaved(false)
          setError('')
        }}>Redigera information</button>
        {saved && <p className="muted" role="status">Albuminformationen sparades.</p>}
      </> : (
        <form onSubmit={submit}>
          <label htmlFor={fieldId}>Albuminformation</label>
          <textarea id={fieldId} value={draft} onChange={event => setDraft(event.target.value)} rows={4}
            maxLength={255} aria-describedby={fieldId + '-hint'} disabled={saving} autoFocus
            onKeyDown={event => {
              if (event.key === 'Enter' && !event.shiftKey && !event.nativeEvent.isComposing) {
                event.preventDefault()
                event.currentTarget.form?.requestSubmit()
              }
            }} />
          <p className="muted" id={fieldId + '-hint'}>Texten delas av alla utgåvor av albumet. Shift+Enter infogar en radbrytning.</p>
          <div className="form-actions wizard-actions">
            <button type="submit" className="primary" disabled={saving}>{saving ? 'Sparar…' : 'Klart'}</button>
            <button type="button" className="session-button" disabled={saving} onClick={() => setDraft(null)}>Avbryt</button>
          </div>
          {error && <p role="alert" className="error">{error}</p>}
        </form>
      )}
    </div>
  )
}
