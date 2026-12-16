import { useCallback, useRef, useState, type FormEvent } from 'react'
import { ArrowRight, Tag } from 'lucide-react'
import { ApiError, getAllCampaigns, getCampaign, getProducts, updateCampaign, type Campaign, type CampaignUpdate, type DefaultDiscountType, type DiscountType } from './api'
import { campaignLinks } from './CampaignNavigation'
import { useCampaignData } from './useCampaignData'

type CampaignAccess = { token?: string; onLogin: () => void; onExpire: () => void }

const campaignDate = new Intl.DateTimeFormat('sv-SE', { timeZone: 'Europe/Stockholm', year: 'numeric', month: '2-digit', day: '2-digit' })

function campaignStatus(campaign: Campaign, today: string) {
  if (campaign.startDate > today) return 'Kommande'
  if (campaign.endDate < today) return 'Avslutad'
  return 'Aktiv'
}

function campaignDiscount(type: DiscountType, value: number) {
  if (type === 'PERCENTAGE') return value === 0 ? 'Ingen rabatt' : `${value} % rabatt`
  if (type === 'FIXED_AMOUNT') return `${value} kr rabatt`
  return `Kampanjpris ${value} kr`
}

export function CampaignOverview() {
  return (
    <section className="form-panel" aria-labelledby="campaign-overview-title">
      <span className="section-icon"><Tag size={22} /></span>
      <h2 id="campaign-overview-title">Kampanjer</h2>
      <div className="form-actions wizard-actions">
        {campaignLinks.map(({ href, label }) => <a key={href} className="primary" href={href}>{label} <ArrowRight size={17} /></a>)}
      </div>
    </section>
  )
}

export function CampaignListPage({ token, onLogin, onExpire }: CampaignAccess) {
  const { data: campaigns, error, retry } = useCampaignData(getAllCampaigns, token, onExpire)
  const today = campaignDate.format(new Date())
  const sorted = campaigns?.slice().sort((a, b) => a.name.localeCompare(b.name, 'sv'))

  return (
    <section className="form-panel" aria-labelledby="campaign-list-title">
      <span className="section-icon"><Tag size={22} /></span>
      <h2 id="campaign-list-title">Skapa/redigera kampanjer</h2>
      <div className="form-actions"><a className="primary" href="/kampanjer/skivor">Skapa ny kampanj <ArrowRight size={17} /></a></div>
      {!token ? <div className="form-actions"><button className="session-button" type="button" onClick={onLogin}>Logga in för att visa kampanjer</button></div>
        : error ? <>
          <p role="alert" className="error">{error.status === 403 ? 'Du behöver administratörsbehörighet för att visa alla kampanjer.' : 'Kunde inte hämta kampanjer.'}</p>
          <div className="form-actions"><button type="button" className="session-button" onClick={retry}>Försök igen</button></div>
        </> : !sorted ? <p className="muted" role="status">Hämtar kampanjer…</p>
          : sorted.length === 0 ? <p className="muted">Det finns inga kampanjer ännu.</p>
            : <ul className="in-stock-list">
              {sorted.map(campaign => <li key={campaign.id}>
                <a className="campaign-list-link" href={`/kampanjer/redigera/${campaign.id}`}>
                  <strong>{campaign.name}</strong>
                  <span>{campaign.startDate} – {campaign.endDate}</span>
                  <span className="campaign-status">{campaignStatus(campaign, today)}</span>
                  <ArrowRight size={16} aria-hidden="true" />
                </a>
              </li>)}
            </ul>}
    </section>
  )
}

export function CampaignEditPage({ campaignId, token, onLogin, onExpire }: CampaignAccess & { campaignId: number }) {
  const load = useCallback((jwt: string, signal: AbortSignal) => getCampaign(campaignId, jwt, signal), [campaignId])
  const { data: campaign, setData: setCampaign, error, retry } = useCampaignData(load, token, onExpire)
  const { data: catalog, error: catalogError, retry: retryCatalog } = useCampaignData(getProducts, campaign?.products.length ? token : undefined, onExpire)
  const productsById = new Map(catalog?.map(product => [product.id, product]))

  return (
    <>
      <section className="form-panel" aria-labelledby="campaign-edit-title">
        <a className="session-button campaign-back" href="/kampanjer/redigera">Tillbaka till kampanjer</a>
        <h2 id="campaign-edit-title">{campaign?.name ?? 'Redigera kampanj'}</h2>
        {!token ? <div className="form-actions"><button className="session-button" type="button" onClick={onLogin}>Logga in för att redigera kampanj</button></div>
          : error ? <>
            <p role="alert" className="error">{error.status === 404 ? 'Kampanjen hittades inte.' : error.status === 403 ? 'Du behöver administratörsbehörighet för att visa kampanjen.' : 'Kunde inte hämta kampanjen.'}</p>
            <div className="form-actions"><button type="button" className="session-button" onClick={retry}>Försök igen</button></div>
          </> : !campaign ? <p className="muted" role="status">Hämtar kampanjen…</p>
            : <CampaignDetailsForm campaign={campaign} onExpire={onExpire} onSave={async changes => {
              const saved = await updateCampaign(campaignId, changes, token)
              setCampaign(saved)
              return saved
            }} />}
      </section>
      {campaign && token && <section className="form-panel results" aria-labelledby="campaign-records-title">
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
                  <strong title={title}>{title}</strong>
                  {artist && <span title={artist}>{artist}</span>}
                  <span>{campaignDiscount(row.discountType, row.discountValue)}</span>
                </li>
              })}
            </ul>
          </div>
        </>}
        <div className="form-actions"><a className="primary" href={`/kampanjer/skivor?campaignId=${campaign.id}`}>Lägg till skivor <ArrowRight size={17} /></a></div>
      </section>}
    </>
  )
}

function saveCampaignError(failure: unknown) {
  if (failure instanceof ApiError) {
    if (failure.status === 403) return 'Du behöver administratörsbehörighet för att spara kampanjuppgifter.'
    if (failure.status === 400 || failure.status === 422) return 'Uppgifterna avvisades. Kontrollera namn, datum och standardrabatt.'
    if (failure.status === 404 || failure.status === 405) return 'Product Service kunde inte hitta kampanjen eller anropet för att spara kampanjuppgifter.'
  }
  return 'Det gick inte att bekräfta att kampanjuppgifterna sparades. Försök igen.'
}

function CampaignDetailsForm({ campaign, onSave, onExpire }: {
  campaign: Campaign
  onSave: (changes: CampaignUpdate) => Promise<Campaign>
  onExpire: () => void
}) {
  const [name, setName] = useState(campaign.name)
  const [startDate, setStartDate] = useState(campaign.startDate)
  const [endDate, setEndDate] = useState(campaign.endDate)
  const [discountType, setDiscountType] = useState<DefaultDiscountType | ''>(campaign.defaultDiscountType ?? '')
  const [discountValue, setDiscountValue] = useState(String(campaign.defaultDiscountValue ?? ''))
  const [saving, setSaving] = useState(false)
  const [saved, setSaved] = useState(false)
  const [error, setError] = useState('')
  const inFlight = useRef(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (inFlight.current) return
    setSaved(false)
    setError('')
    if (!name.trim()) {
      setError('Ange ett kampanjnamn.')
      return
    }

    inFlight.current = true
    setSaving(true)
    try {
      const updated = await onSave({
        name: name.trim(), startDate, endDate,
        defaultDiscountType: discountType || null,
        defaultDiscountValue: discountType ? Number(discountValue) : null,
      })
      setName(updated.name)
      setStartDate(updated.startDate)
      setEndDate(updated.endDate)
      setDiscountType(updated.defaultDiscountType ?? '')
      setDiscountValue(String(updated.defaultDiscountValue ?? ''))
      setSaved(true)
    } catch (failure) {
      if (failure instanceof ApiError && failure.status === 401) onExpire()
      else setError(saveCampaignError(failure))
    } finally {
      inFlight.current = false
      setSaving(false)
    }
  }

  return (
    <form onSubmit={submit} onChange={() => { setSaved(false); setError('') }}>
      <fieldset className="campaign-fields" disabled={saving}>
        <div className="campaign-dates">
          <label>Kampanjnamn<input name="name" value={name} onChange={event => setName(event.target.value)} required /></label>
          <label>Startdatum<input name="startDate" type="date" value={startDate} onChange={event => setStartDate(event.target.value)} max="9999-12-31" required /></label>
          <label>Slutdatum<input name="endDate" type="date" value={endDate} onChange={event => setEndDate(event.target.value)} min={startDate || undefined} max="9999-12-31" required /></label>
        </div>
        <fieldset className="campaign-fields campaign-default-discount">
          <legend>Standardrabatt</legend>
          <div className="campaign-discount">
            <label>Rabattform<select name="defaultDiscountType" value={discountType} onChange={event => setDiscountType(event.target.value as DefaultDiscountType | '')}>
              <option value="">Ingen standardrabatt</option>
              <option value="PERCENTAGE">Procent</option>
              <option value="FIXED_AMOUNT">Fast belopp (kr)</option>
            </select></label>
            <label>Rabattvärde<input name="defaultDiscountValue" type="number" value={discountType ? discountValue : ''} onChange={event => setDiscountValue(event.target.value)}
              min="0" max={discountType === 'PERCENTAGE' ? 100 : 2147483647} step="1" disabled={!discountType} required={Boolean(discountType)} /></label>
          </div>
          <p className="muted">Standardrabatten är ett förval för skivor som läggs till senare.</p>
        </fieldset>
      </fieldset>
      <div className="form-actions">
        <button type="submit" className="primary" disabled={saving}>{saving ? 'Sparar…' : 'Spara ändringar'}</button>
      </div>
      {saved && <p className="campaign-saved" role="status">Kampanjuppgifterna sparades.</p>}
      {error && <p className="error" role="alert">{error}</p>}
    </form>
  )
}
