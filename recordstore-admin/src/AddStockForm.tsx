import { useEffect, useRef, useState, type FormEvent } from 'react'
import { Plus } from 'lucide-react'
import { ApiError, describeError, type Stock, type StockInput } from './api'
import { positiveId } from './ids'

type StockVariant = Omit<StockInput, 'quantity'>

export function restockVariant(row: Stock): StockVariant | null {
  const { mediaCondition, sleeveCondition, price } = row
  if (!mediaCondition || !sleeveCondition || !Number.isFinite(price) || price <= 0) return null

  if (mediaCondition === 'NEW' && sleeveCondition === 'NEW' && row.itemType !== 'SECOND_HAND') {
    return { itemType: 'NEW', mediaCondition, sleeveCondition, price }
  }
  if (mediaCondition === 'NEW' || sleeveCondition === 'NEW' || row.itemType === 'NEW') return null

  // Older releases stored MINT/MINT for new stock too. That pair needs an explicit itemType.
  if (!row.itemType && mediaCondition === 'MINT' && sleeveCondition === 'MINT') return null
  return { itemType: 'SECOND_HAND', mediaCondition, sleeveCondition, price }
}

export function AddStockForm({ row, variant, onAddStock }: {
  row: Stock
  variant: StockVariant
  onAddStock: (stock: StockInput) => Promise<string | undefined>
}) {
  const [amount, setAmount] = useState('')
  const [pending, setPending] = useState<number | null>(null)
  const [busy, setBusy] = useState(false)
  const [needsLookup, setNeedsLookup] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const dialog = useRef<HTMLDialogElement>(null)
  const inFlight = useRef(false)
  const max = 2147483647 - row.quantity

  useEffect(() => {
    if (pending !== null && !dialog.current?.open) dialog.current?.showModal()
  }, [pending])

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const quantity = positiveId(amount)
    if (!quantity || quantity > max || needsLookup) return
    setMessage('')
    setError('')
    setPending(quantity)
  }

  function cancel() {
    if (!inFlight.current) setPending(null)
  }

  async function confirm() {
    if (pending === null || inFlight.current) return
    inFlight.current = true
    setBusy(true)
    setError('')
    try {
      const warning = await onAddStock({ ...variant, quantity: pending })
      setAmount('')
      if (warning) {
        setNeedsLookup(true)
        setError(warning)
      } else setMessage(pending === 1 ? '1 exemplar lades till.' : pending + ' exemplar lades till.')
    } catch (failure) {
      setError(failure instanceof ApiError && failure.status === 400
        ? 'Påfyllningen avvisades. Kontrollera antal och pris.'
        : describeError(failure, 'stock'))
    } finally {
      inFlight.current = false
      setBusy(false)
      setPending(null)
    }
  }

  return (
    <>
      <form className="add-stock-form" onSubmit={submit}>
        <input
          type="number" inputMode="numeric" min="1" max={max} step="1" required
          aria-label={'Lägg till exemplar för lagerpost #' + row.stockItemId}
          value={amount} onChange={(event) => setAmount(event.target.value)} disabled={busy || needsLookup || max < 1}
        />
        <button type="submit" className="icon-button" disabled={busy || needsLookup || max < 1} aria-label={'Bekräfta påfyllning av lagerpost #' + row.stockItemId}>
          <Plus size={16} aria-hidden="true" />
        </button>
      </form>
      {message && <small className="add-stock-feedback" role="status">{message}</small>}
      {error && <small className="add-stock-feedback" role="alert">{error}</small>}
      {pending !== null && (
        <dialog ref={dialog} aria-labelledby={'add-stock-title-' + row.stockItemId} onCancel={(event) => {
          event.preventDefault()
          cancel()
        }}>
          <h2 id={'add-stock-title-' + row.stockItemId}>Är du säker på att du vill ändra lagersaldo?</h2>
          <p className="muted">Lägg till {pending} exemplar på lagerpost #{row.stockItemId}.</p>
          <div className="form-actions wizard-actions">
            <button type="button" className="session-button" disabled={busy} onClick={cancel} autoFocus>Nej</button>
            <button type="button" className="primary" disabled={busy} onClick={() => void confirm()}>{busy ? 'Sparar…' : 'Ja'}</button>
          </div>
        </dialog>
      )}
    </>
  )
}
