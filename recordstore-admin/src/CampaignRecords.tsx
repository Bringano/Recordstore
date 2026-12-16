import { useEffect, useRef, useState } from 'react'
import { ArrowRight } from 'lucide-react'
import { ApiError, getProducts, removeCampaignProduct, updateCampaignProduct, type Campaign, type CampaignProduct, type DiscountType } from './api'
import { CampaignDiscountDialog } from './CampaignDiscountDialog'
import { useCampaignData } from './useCampaignData'

export type CampaignRemovalConfirmation = { skip: boolean; skipForSession: () => void }

type RecordToRemove = { id: number; title: string }

function campaignDiscount(type: DiscountType, value: number) {
  if (type === 'PERCENTAGE') return value === 0 ? 'Ingen rabatt' : `${value} % rabatt`
  if (type === 'FIXED_AMOUNT') return `${value} kr rabatt`
  return `Kampanjpris ${value} kr`
}

function removalError(failure: unknown) {
  if (failure instanceof ApiError) {
    if (failure.status === 403) return 'Du behöver administratörsbehörighet för att ta bort skivor från kampanjen.'
    if (failure.status === 404 && /campaign not found/i.test(failure.message)) return 'Kampanjen hittades inte.'
    if (failure.status === 404 || failure.status === 405) return 'Product Service kunde inte hitta anropet för borttagning. Kontrollera vilken version som körs.'
  }
  return 'Det gick inte att bekräfta att skivan togs bort. Försök igen.'
}

export function CampaignRecords({ campaign, token, confirmation, onRemoved, onDiscountUpdated, onExpire }: {
  campaign: Campaign
  token: string
  confirmation: CampaignRemovalConfirmation
  onRemoved: (productId: number) => void
  onDiscountUpdated: (product: CampaignProduct) => void
  onExpire: () => void
}) {
  const { data: catalog, error: catalogError, retry: retryCatalog } = useCampaignData(getProducts, campaign.products.length ? token : undefined, onExpire)
  const productsById = new Map(catalog?.map(product => [product.id, product]))
  const [target, setTarget] = useState<RecordToRemove | null>(null)
  const [discountTarget, setDiscountTarget] = useState<{ record: CampaignProduct; title: string } | null>(null)
  const [remember, setRemember] = useState(false)
  const [removingId, setRemovingId] = useState<number | null>(null)
  const [feedback, setFeedback] = useState<{ title: string; message: string } | null>(null)
  const [error, setError] = useState('')
  const dialog = useRef<HTMLDialogElement>(null)
  const inFlight = useRef(false)

  useEffect(() => {
    if (target && !dialog.current?.open) dialog.current?.showModal()
  }, [target])

  async function remove(record: RecordToRemove) {
    if (inFlight.current) return
    inFlight.current = true
    setRemovingId(record.id)
    setFeedback(null)
    setError('')
    try {
      await removeCampaignProduct(campaign.id, record.id, token)
      onRemoved(record.id)
      setFeedback({ title: record.title, message: 'togs bort från kampanjen.' })
    } catch (failure) {
      if (failure instanceof ApiError && failure.status === 401) onExpire()
      else setError(removalError(failure))
    } finally {
      inFlight.current = false
      setRemovingId(null)
    }
  }

  return (
    <section className="form-panel results" aria-labelledby="campaign-records-title">
      <h2 id="campaign-records-title">Skivor i kampanjen</h2>
      {campaign.products.length === 0 ? <p className="muted">Kampanjen innehåller inga skivor.</p> : <>
        {catalogError && <>
          <p className="error" role="alert">Kunde inte hämta titlar och artister från produktkatalogen.</p>
          <div className="form-actions"><button type="button" className="session-button" onClick={retryCatalog}>Försök igen</button></div>
        </>}
        {!catalog && !catalogError && <p className="muted" role="status">Hämtar titlar och artister…</p>}
        <div className="campaign-record-scroll" role="region" aria-labelledby="campaign-records-title" tabIndex={0}>
          <ul className="campaign-records">
            {campaign.products.map(row => {
              const product = productsById.get(row.productId)
              const title = product?.albumTitle || `Produkt #${row.productId}`
              const artist = product?.artists.join(', ')
              return <li key={row.productId}>
                <div className="campaign-record-info">
                  <strong title={title}>{title}</strong>
                  {artist && <span title={artist}>{artist}</span>}
                  <span>{campaignDiscount(row.discountType, row.discountValue)}</span>
                </div>
                <div className="campaign-record-actions">
                  <button type="button" className="session-button" disabled={removingId !== null}
                    aria-label={`Uppdatera rabatt för ${title}`} onClick={() => setDiscountTarget({ record: row, title })}>Uppdatera rabatt</button>
                  <button type="button" className="campaign-remove-button" disabled={removingId !== null}
                    aria-label={`Ta bort ${title} från kampanjen`} onClick={() => {
                      const record = { id: row.productId, title }
                      if (confirmation.skip) void remove(record)
                      else {
                        setRemember(false)
                        setTarget(record)
                      }
                    }}>{removingId === row.productId ? 'Tar bort…' : 'Ta bort'}</button>
                </div>
              </li>
            })}
          </ul>
        </div>
      </>}
      {error && <p className="error" role="alert">{error}</p>}
      {feedback && <p className="campaign-saved" role="status"><strong>{feedback.title}</strong> {feedback.message}</p>}
      <div className="form-actions"><a className="primary" href={`/kampanjer/skivor?campaignId=${campaign.id}`}>Lägg till skivor <ArrowRight size={17} /></a></div>
      {discountTarget && <CampaignDiscountDialog record={discountTarget.record} title={discountTarget.title}
        onCancel={() => setDiscountTarget(null)} onUpdate={async discount => {
          try {
            const updated = await updateCampaignProduct(campaign.id, discountTarget.record.productId, discount, token)
            onDiscountUpdated(updated)
            setFeedback({ title: discountTarget.title, message: 'fick uppdaterad rabatt.' })
            setError('')
            setDiscountTarget(null)
          } catch (failure) {
            if (failure instanceof ApiError && failure.status === 401) onExpire()
            throw failure
          }
        }} />}
      {target && <dialog ref={dialog} aria-labelledby="campaign-remove-title" aria-describedby="campaign-remove-record"
        onCancel={event => { event.preventDefault(); setTarget(null) }}>
        <h2 id="campaign-remove-title">Är du säker på att du vill ta bort skivan från kampanjen?</h2>
        <p id="campaign-remove-record" className="muted">{target.title}</p>
        <label className="campaign-remove-checkbox">
          <input type="checkbox" checked={remember} onChange={event => setRemember(event.target.checked)} />
          Visa inte detta meddelande igen
        </label>
        <div className="form-actions wizard-actions">
          <button type="button" className="session-button" autoFocus onClick={() => setTarget(null)}>Nej</button>
          <button type="button" className="campaign-remove-button" onClick={() => {
            if (remember) confirmation.skipForSession()
            setTarget(null)
            void remove(target)
          }}>Ja</button>
        </div>
      </dialog>}
    </section>
  )
}
