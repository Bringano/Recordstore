import { useEffect, useRef, useState, type FormEvent } from 'react'
import { ApiError, type CampaignProduct, type DiscountType } from './api'

const discountOptions: { value: DiscountType; label: string; valueLabel: string; max: number }[] = [
  { value: 'PERCENTAGE', label: 'Procent', valueLabel: 'Rabatt (%)', max: 100 },
  { value: 'FIXED_AMOUNT', label: 'Kronor rabatt', valueLabel: 'Rabatt (kr)', max: 2147483647 },
  { value: 'FIXED_PRICE', label: 'Fast kampanjpris', valueLabel: 'Kampanjpris (kr)', max: 2147483647 },
]

function discountError(failure: unknown) {
  if (failure instanceof ApiError) {
    if (failure.status === 400) return 'Rabatten avvisades. Kontrollera rabattypen och värdet.'
    if (failure.status === 403) return 'Du behöver administratörsbehörighet för att uppdatera rabatten.'
    if (failure.status === 404 && /not part of this campaign/i.test(failure.message)) return 'Skivan ingår inte längre i kampanjen.'
    if (failure.status === 404 && /campaign not found/i.test(failure.message)) return 'Kampanjen hittades inte.'
    if (failure.status === 404 || failure.status === 405) return 'Product Service kunde inte hitta anropet för att uppdatera rabatten. Kontrollera vilken version som körs.'
  }
  return 'Det gick inte att bekräfta att rabatten sparades. Försök igen.'
}

export function CampaignDiscountDialog({ record, title, onUpdate, onCancel }: {
  record: CampaignProduct
  title: string
  onUpdate: (discount: Omit<CampaignProduct, 'productId'>) => Promise<void>
  onCancel: () => void
}) {
  const [type, setType] = useState(record.discountType)
  const [value, setValue] = useState(String(record.discountValue))
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const dialog = useRef<HTMLDialogElement>(null)
  const inFlight = useRef(false)
  const choice = discountOptions.find(option => option.value === type) ?? discountOptions[0]

  useEffect(() => {
    if (!dialog.current?.open) dialog.current?.showModal()
  }, [])

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (inFlight.current) return
    inFlight.current = true
    setSaving(true)
    setError('')
    try {
      await onUpdate({ discountType: type, discountValue: Number(value) })
    } catch (failure) {
      setError(discountError(failure))
    } finally {
      inFlight.current = false
      setSaving(false)
    }
  }

  return (
    <dialog ref={dialog} aria-labelledby="campaign-discount-title" aria-describedby="campaign-discount-record"
      onCancel={event => { event.preventDefault(); if (!inFlight.current) onCancel() }}>
      <h2 id="campaign-discount-title">Uppdatera rabatt</h2>
      <p className="muted" id="campaign-discount-record">{title}</p>
      <form className="campaign-discount-form" onSubmit={submit}>
        <fieldset className="campaign-fields campaign-discount" disabled={saving}>
          <label>Rabattyp<select value={type} onChange={event => setType(event.target.value as DiscountType)} autoFocus>
            {discountOptions.map(option => <option key={option.value} value={option.value}>{option.label}</option>)}
          </select></label>
          <label>{choice.valueLabel}<input type="number" value={value} onChange={event => setValue(event.target.value)} min="0" max={choice.max} step="1" required /></label>
        </fieldset>
        {error && <p className="error" role="alert">{error}</p>}
        <div className="form-actions wizard-actions">
          <button type="button" className="session-button" onClick={onCancel} disabled={saving}>Ångra</button>
          <button type="submit" className="primary" disabled={saving}>{saving ? 'Uppdaterar…' : 'Uppdatera'}</button>
        </div>
      </form>
    </dialog>
  )
}
