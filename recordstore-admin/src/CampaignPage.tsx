import { useRef, useState, type FormEvent } from 'react'
import { ArrowRight, Search, Tag } from 'lucide-react'
import { addCampaignProducts, ApiError, createCampaign, getActiveCampaigns, type CampaignInput, type DefaultDiscountType, type DiscountType, type Product } from './api'
import { CatalogSearchResults } from './CatalogSearchResults'
import { ExistingCampaignSelect } from './ExistingCampaignSelect'
import { useCampaignData } from './useCampaignData'

type DiscountChoice = DiscountType | 'none'

interface DiscountDraft {
  discountType: DiscountChoice
  value: string
}

type BatchDiscountDraft = { discountType: DefaultDiscountType | 'none'; value: string }

interface CampaignProduct {
  product: Product
  discount?: DiscountDraft
}

const noDiscount: BatchDiscountDraft = { discountType: 'none', value: '' }

type SavedCampaign =
  | { id: number; name: string }
  | { name: string; addedCount: number; alreadyIncluded: Pick<Product, 'id' | 'albumTitle'>[] }

const discountLabels = {
  PERCENTAGE: 'Rabatt (%)',
  FIXED_AMOUNT: 'Rabatt (kr)',
  FIXED_PRICE: 'Kampanjpris (kr)',
}

function campaignError(failure: unknown, addingProducts: boolean) {
  if (failure instanceof ApiError) {
    if (failure.status === 403) return 'Du behöver administratörsbehörighet för att spara kampanjer.'
    if (addingProducts) {
      if (failure.status === 400 || failure.status === 422) return 'Tillägget avvisades. Kontrollera skivorna och rabattvärdena.'
      if (failure.status === 404) {
        if (/campaign not found/i.test(failure.message)) return 'Product Service hittar inte den valda kampanjen. Ladda om sidan och välj kampanj igen.'
        const missingProduct = failure.message.match(/product not found(?::\s*(\d+))?/i)
        if (missingProduct) {
          return missingProduct[1]
            ? `Product Service hittar inte skivan med produkt-ID ${missingProduct[1]}. Sök upp skivan igen.`
            : 'Product Service hittar inte en av skivorna i tillägget. Sök upp skivorna igen.'
        }
      }
      if (failure.status === 404 || failure.status === 405) {
        return `Product Service kunde inte ta emot kampanjtillägget (HTTP ${failure.status}). Kontrollera att den körda versionen stöder POST /api/campaigns/{id}/products.`
      }
      if (failure.status === 409) {
        return 'Kampanjen är inte längre aktiv eller så ingår en av skivorna redan. Ladda om sidan för att hämta aktuella kampanjuppgifter.'
      }
    }
    if (failure.status === 400 || failure.status === 422) return 'Kampanjen avvisades. Kontrollera datum, skivor och rabattvärden.'
    if (failure.status === 404 || failure.status === 405) return 'Kampanjen kunde inte sparas. Kontrollera att Product Service har stöd för kampanjer och att skivorna finns kvar.'
    if (failure.status === 409) return 'Kampanjen kunde inte sparas på grund av en konflikt i Product Service.'
  }
  if (addingProducts) return 'Det gick inte att bekräfta tillägget. Kontrollera kampanjen innan du försöker igen.'
  return 'Det gick inte att bekräfta att kampanjen sparades. Kontrollera om den skapades innan du försöker igen.'
}

export function CampaignPage({ token, onExpire, initialCampaignId, visible }: {
  token: string
  onExpire: () => void
  initialCampaignId: number | null
  visible: boolean
}) {
  const [searchText, setSearchText] = useState('')
  const [query, setQuery] = useState('')
  const [startDate, setStartDate] = useState('')
  const [products, setProducts] = useState<CampaignProduct[]>([])
  const [batchDiscount, setBatchDiscount] = useState<BatchDiscountDraft | null>(null)
  const [campaignId, setCampaignId] = useState(initialCampaignId)
  const [saving, setSaving] = useState(false)
  const [saved, setSaved] = useState<SavedCampaign | null>(null)
  const [error, setError] = useState('')
  const inFlight = useRef(false)
  const campaignListToken = visible ? token : undefined
  const { data: activeCampaigns, setData: setActiveCampaigns, error: campaignListError, retry } = useCampaignData(getActiveCampaigns, campaignListToken, onExpire)
  const campaigns = activeCampaigns?.slice().sort((a, b) => a.name.localeCompare(b.name, 'sv')) ?? null
  const existingCampaign = campaigns?.find(campaign => campaign.id === campaignId)
  const addingToExisting = campaignId !== null
  const savedDefault: BatchDiscountDraft = existingCampaign?.defaultDiscountType && existingCampaign.defaultDiscountValue != null
    ? { discountType: existingCampaign.defaultDiscountType, value: String(existingCampaign.defaultDiscountValue) }
    : noDiscount
  const nextDiscount = batchDiscount ?? savedDefault
  const selectedIds = new Set(products.map(row => row.product.id))
  const existingProducts = new Map(existingCampaign?.products.map(product => [product.productId, product]))
  const productsToSave = products.filter(row => !existingProducts.has(row.product.id))
  const alreadyIncluded = products.filter(row => existingProducts.has(row.product.id))
  const alreadyIncludedCount = alreadyIncluded.length

  function search() {
    setQuery(searchText.trim())
  }

  function addProduct(product: Product) {
    if (nextDiscount.discountType !== 'none') {
      const value = Number(nextDiscount.value)
      const max = nextDiscount.discountType === 'PERCENTAGE' ? 100 : 2147483647
      if (!nextDiscount.value || !Number.isInteger(value) || value < 0 || value > max) {
        setError('Ange ett giltigt värde för standardrabatten innan du lägger till skivan.')
        return
      }
    }
    setProducts(rows => rows.some(row => row.product.id === product.id)
      ? rows
      : [...rows, { product, discount: batchDiscount ?? (existingCampaign ? savedDefault : undefined) }])
    setError('')
  }

  function changeDiscount(id: number, discount: DiscountDraft) {
    setProducts(rows => rows.map(row => row.product.id === id ? { ...row, discount } : row))
  }

  function removeProduct(id: number) {
    setProducts(rows => rows.filter(row => row.product.id !== id))
    if (products.length === 1 && initialCampaignId === null) setCampaignId(null)
  }

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (inFlight.current || (addingToExisting && !existingCampaign)) return

    const form = event.currentTarget
    const fields = new FormData(form)
    const name = String(fields.get('name') ?? '').trim()
    const endDate = String(fields.get('endDate') ?? '')
    setError('')
    setSaved(null)
    if (!existingCampaign && !name) {
      setError('Ange ett kampanjnamn.')
      return
    }
    if (!productsToSave.length) {
      setError('Lägg till minst en skiva i kampanjen.')
      return
    }

    inFlight.current = true
    setSaving(true)
    try {
      const campaignProducts: CampaignInput['products'] = productsToSave.map(({ product, discount }) => {
        const { discountType, value } = discount ?? savedDefault
        return {
          productId: product.id,
          discountType: discountType === 'none' ? 'PERCENTAGE' : discountType,
          discountValue: discountType === 'none' ? 0 : Number(value),
        }
      })

      if (existingCampaign) {
        const updated = await addCampaignProducts(existingCampaign.id, campaignProducts, token)
        setSaved({
          name: updated.name,
          addedCount: campaignProducts.length,
          alreadyIncluded: alreadyIncluded.map(({ product }) => ({ id: product.id, albumTitle: product.albumTitle })),
        })
        setActiveCampaigns(current => current?.map(campaign => campaign.id === updated.id ? updated : campaign) ?? null)
        setCampaignId(initialCampaignId)
      } else {
        const { id } = await createCampaign({ name, startDate, endDate, products: campaignProducts }, token)
        setSaved({ id, name })
        form.reset()
        setStartDate('')
        retry()
      }
      setProducts([])
      setBatchDiscount(null)
      setSearchText('')
      setQuery('')
    } catch (failure) {
      if (failure instanceof ApiError && failure.status === 401) onExpire()
      else setError(campaignError(failure, Boolean(existingCampaign)))
    } finally {
      inFlight.current = false
      setSaving(false)
    }
  }

  return (
    <div className="campaign-layout">
      <section className="form-panel" aria-labelledby="campaign-details-heading">
        <span className="section-icon"><Tag size={22} /></span>
        <h2 id="campaign-details-heading">Kampanjuppgifter</h2>
        <form onSubmit={submit}>
          <fieldset disabled={saving} className="campaign-fields">
            <ExistingCampaignSelect campaigns={campaigns} failed={Boolean(campaignListError)} campaignId={campaignId} onRetry={retry} onChange={id => {
              setCampaignId(id)
              setBatchDiscount(null)
              setSaved(null)
              setError('')
            }} />
            <fieldset className="campaign-fields" hidden={addingToExisting} disabled={addingToExisting}>
              <label>Kampanjnamn<input name="name" required /></label>
            </fieldset>
            <fieldset className="campaign-fields campaign-default-discount">
              <legend>Standardrabatt</legend>
              <div className="campaign-discount">
                <label>Rabattform<select value={nextDiscount.discountType} onChange={event => {
                  const discountType = event.target.value as DefaultDiscountType | 'none'
                  setBatchDiscount({ discountType, value: discountType === 'none' ? '' : nextDiscount.value })
                  setError('')
                }}>
                  <option value="none">Ingen rabatt</option>
                  <option value="PERCENTAGE">Procent</option>
                  <option value="FIXED_AMOUNT">Kronor rabatt</option>
                </select></label>
                {nextDiscount.discountType !== 'none' && <label>Standardvärde {nextDiscount.discountType === 'PERCENTAGE' ? '(%)' : '(kr)'}
                  <input type="number" min="0" max={nextDiscount.discountType === 'PERCENTAGE' ? 100 : 2147483647} step="1" value={nextDiscount.value}
                    onChange={event => {
                      if (nextDiscount.discountType !== 'none') setBatchDiscount({ discountType: nextDiscount.discountType, value: event.target.value })
                    }} />
                </label>}
              </div>
              <p className="muted">Förvalet används för skivorna du väljer härnäst.</p>
            </fieldset>
            <fieldset className="campaign-fields campaign-default-discount" hidden={addingToExisting} disabled={addingToExisting}>
              <div className="campaign-dates">
                <label>Startdatum<input name="startDate" type="date" value={startDate} onChange={event => setStartDate(event.target.value)} max="9999-12-31" required /></label>
                <div>
                  <label htmlFor="campaign-end-date">Slutdatum</label>
                  <input id="campaign-end-date" name="endDate" type="date" min={startDate || undefined} max="9999-12-31" aria-describedby="campaign-end-date-hint" required />
                  <p id="campaign-end-date-hint" className="campaign-date-hint">Slutdatumet ingår.</p>
                </div>
              </div>
            </fieldset>
            <div className="campaign-catalog">
              <label htmlFor="campaign-search">Hitta skivor till kampanjen</label>
              <div className="campaign-search">
                <input id="campaign-search" type="search" value={searchText} onChange={event => setSearchText(event.target.value)}
                  onKeyDown={event => {
                    if (event.key === 'Enter' && !event.nativeEvent.isComposing) {
                      event.preventDefault()
                      search()
                    }
                  }} placeholder="Artist, skivnamn eller produkt-ID" />
                <button type="button" className="primary" onClick={search}>Sök i katalogen <Search size={17} /></button>
              </div>
              {query && <CatalogSearchResults embedded token={token} query={query} onExpire={onExpire} lookingUp={saving} selectedIds={selectedIds} onSelect={addProduct} onClear={() => {
                setQuery('')
                setSearchText('')
              }} />}
            </div>
            <h3>Valda skivor</h3>
            {products.length === 0 && <p className="muted">Sök i katalogen för att lägga till skivor.</p>}
            {products.length > 0 && <ul className="campaign-products">
              {products.map(({ product, discount }) => {
                const existing = existingProducts.get(product.id)
                const { discountType, value } = existing
                  ? { discountType: existing.discountType, value: String(existing.discountValue) }
                  : discount ?? savedDefault
                return (
                  <li key={product.id}>
                    <fieldset className="campaign-fields">
                      <legend>{product.albumTitle}</legend>
                      <p className="muted">{[product.artists.join(', '), '#' + product.id].filter(Boolean).join(' · ')}</p>
                      {existing && <p className="muted">Skivan ingår redan i den valda kampanjen.</p>}
                      <div className="campaign-discount">
                        <label>Rabatt
                          <select value={discountType} disabled={Boolean(existing)} onChange={event => changeDiscount(product.id, { discountType: event.target.value as DiscountChoice, value: '' })}>
                            <option value="none">Ingen rabatt</option>
                            <option value="PERCENTAGE">Procent</option>
                            <option value="FIXED_AMOUNT">Kronor rabatt</option>
                            <option value="FIXED_PRICE">Fast kampanjpris</option>
                          </select>
                        </label>
                        {discountType !== 'none' && <label>{discountLabels[discountType]}
                          <input type="number" min="0" max={discountType === 'PERCENTAGE' ? 100 : 2147483647} step="1" value={value}
                            disabled={Boolean(existing)} onChange={event => changeDiscount(product.id, { discountType, value: event.target.value })} required />
                        </label>}
                        <button type="button" className="session-button" aria-label={'Ta bort ' + product.albumTitle + ' (#' + product.id + ')'}
                          onClick={() => removeProduct(product.id)}>Ta bort</button>
                      </div>
                    </fieldset>
                  </li>
                )
              })}
            </ul>}
          </fieldset>
          <div className="form-actions">
            {alreadyIncludedCount > 0 && <p className="campaign-duplicate-note" id="campaign-duplicate-note" role="status">
              {alreadyIncludedCount === 1 ? 'Skivan finns redan i kampanjen.' : `${alreadyIncludedCount} valda skivor finns redan i kampanjen.`}
            </p>}
            <button className="primary" disabled={saving || (addingToExisting && (!existingCampaign || productsToSave.length === 0))}
              aria-describedby={alreadyIncludedCount > 0 ? 'campaign-duplicate-note' : undefined}>
              {saving ? 'Sparar…' : addingToExisting ? 'Lägg till i kampanj' : 'Spara kampanj'} <ArrowRight size={17} />
            </button>
          </div>
          {error && <p role="alert" className="error">{error}</p>}
          {saved && <div role="status" className="campaign-saved">
            {'addedCount' in saved ? <>
              <p>{saved.addedCount} {saved.addedCount === 1 ? 'skiva' : 'skivor'} lades till i <strong>{saved.name}</strong>.</p>
              {saved.alreadyIncluded.map(product => <p key={product.id}>{product.albumTitle} finns redan i kampanjen.</p>)}
            </> : <p>Kampanjen <strong>{saved.name}</strong> skapades (ID #{saved.id}).</p>}
          </div>}
        </form>
      </section>
    </div>
  )
}
