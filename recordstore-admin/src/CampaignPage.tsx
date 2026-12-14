import { useRef, useState, type FormEvent } from 'react'
import { ArrowRight, LockKeyhole, Search, Tag } from 'lucide-react'
import { ApiError, createCampaign, type DiscountType, type Product } from './api'
import { CatalogSearchResults } from './CatalogSearchResults'

type DiscountChoice = DiscountType | 'none'

interface CampaignProduct {
  product: Product
  discountType: DiscountChoice
  value: string
}

const discountLabels = {
  PERCENTAGE: 'Rabatt (%)',
  FIXED_AMOUNT: 'Rabatt (kr)',
  FIXED_PRICE: 'Kampanjpris (kr)',
}

function campaignError(failure: unknown) {
  if (failure instanceof ApiError) {
    if (failure.status === 403) return 'Du behöver administratörsbehörighet för att skapa kampanjer.'
    if (failure.status === 400 || failure.status === 422) return 'Kampanjen avvisades. Kontrollera datum, skivor och rabattvärden.'
    if (failure.status === 404 || failure.status === 405) return 'Kampanjen kunde inte sparas. Kontrollera att Product Service har stöd för kampanjer och att skivorna finns kvar.'
    if (failure.status === 409) return 'Kampanjen kunde inte sparas på grund av en konflikt i Product Service.'
  }
  return 'Det gick inte att bekräfta att kampanjen sparades. Kontrollera om den skapades innan du försöker igen.'
}

export function CampaignPage({ token, onLogin, onExpire }: {
  token?: string
  onLogin: () => void
  onExpire: () => void
}) {
  const [searchText, setSearchText] = useState('')
  const [query, setQuery] = useState('')
  const [startDate, setStartDate] = useState('')
  const [products, setProducts] = useState<CampaignProduct[]>([])
  const [saving, setSaving] = useState(false)
  const [saved, setSaved] = useState<{ id: number; name: string } | null>(null)
  const [error, setError] = useState('')
  const inFlight = useRef(false)
  const selectedIds = new Set(products.map(row => row.product.id))

  function search(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!token) return onLogin()
    setQuery(searchText.trim())
  }

  function addProduct(product: Product) {
    setProducts(rows => rows.some(row => row.product.id === product.id)
      ? rows
      : [...rows, { product, discountType: 'none', value: '' }])
    setError('')
  }

  function changeDiscount(id: number, discount: Pick<CampaignProduct, 'discountType' | 'value'>) {
    setProducts(rows => rows.map(row => row.product.id === id ? { ...row, ...discount } : row))
  }

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!token) return onLogin()
    if (inFlight.current) return

    const form = event.currentTarget
    const fields = new FormData(form)
    const name = String(fields.get('name') ?? '').trim()
    const endDate = String(fields.get('endDate') ?? '')
    setError('')
    setSaved(null)
    if (!name) {
      setError('Ange ett kampanjnamn.')
      return
    }
    if (!products.length) {
      setError('Lägg till minst en skiva i kampanjen.')
      return
    }

    inFlight.current = true
    setSaving(true)
    try {
      const { id } = await createCampaign({
        name,
        startDate,
        endDate,
        products: products.map(({ product, discountType, value }) => ({
          productId: product.id,
          discountType: discountType === 'none' ? 'PERCENTAGE' : discountType,
          discountValue: discountType === 'none' ? 0 : Number(value),
        })),
      }, token)
      setSaved({ id, name })
      form.reset()
      setStartDate('')
      setProducts([])
      setSearchText('')
      setQuery('')
    } catch (failure) {
      if (failure instanceof ApiError && failure.status === 401) onExpire()
      else setError(campaignError(failure))
    } finally {
      inFlight.current = false
      setSaving(false)
    }
  }

  return (
    <div className="campaign-layout">
      <section className="form-panel" aria-labelledby="campaign-heading">
        <span className="section-icon"><Tag size={22} /></span>
        <h2 id="campaign-heading">Skapa kampanj</h2>
        <form onSubmit={search}>
          <label htmlFor="campaign-search">Hitta skivor till kampanjen</label>
          <div className="campaign-search">
            <input id="campaign-search" type="search" value={searchText} onChange={event => setSearchText(event.target.value)} placeholder="Artist, skivnamn eller produkt-ID" required disabled={saving} />
            <button type="submit" className="primary" disabled={saving}>Sök i katalogen <Search size={17} /></button>
          </div>
        </form>
        {!token && <p className="access"><LockKeyhole size={14} /> Administratörsinloggning krävs.</p>}
      </section>

      {token && query && <CatalogSearchResults token={token} query={query} onExpire={onExpire} lookingUp={saving} selectedIds={selectedIds} onSelect={addProduct} onClear={() => {
        setQuery('')
        setSearchText('')
      }} />}

      <section className="form-panel results" aria-labelledby="campaign-details-heading">
        <h2 id="campaign-details-heading">Kampanjuppgifter</h2>
        <form onSubmit={submit}>
          <fieldset disabled={saving} className="campaign-fields">
            <div className="campaign-dates">
              <label>Kampanjnamn<input name="name" required /></label>
              <label>Startdatum<input name="startDate" type="date" value={startDate} onChange={event => setStartDate(event.target.value)} max="9999-12-31" required /></label>
              <div>
                <label htmlFor="campaign-end-date">Slutdatum</label>
                <input id="campaign-end-date" name="endDate" type="date" min={startDate || undefined} max="9999-12-31" aria-describedby="campaign-end-date-hint" required />
                <p id="campaign-end-date-hint" className="campaign-date-hint">Slutdatumet ingår.</p>
              </div>
            </div>
            <h3>Valda skivor</h3>
            {products.length === 0 && <p className="muted">Sök i katalogen för att lägga till skivor.</p>}
            {products.length > 0 && <ul className="campaign-products">
              {products.map(({ product, discountType, value }) => (
                <li key={product.id}>
                  <fieldset className="campaign-fields">
                    <legend>{product.albumTitle}</legend>
                    <p className="muted">{[product.artists.join(', '), '#' + product.id].filter(Boolean).join(' · ')}</p>
                    <div className="campaign-discount">
                      <label>Rabatt
                        <select value={discountType} onChange={event => changeDiscount(product.id, { discountType: event.target.value as DiscountChoice, value: '' })}>
                          <option value="none">Ingen rabatt</option>
                          <option value="PERCENTAGE">Procent</option>
                          <option value="FIXED_AMOUNT">Kronor rabatt</option>
                          <option value="FIXED_PRICE">Fast kampanjpris</option>
                        </select>
                      </label>
                      {discountType !== 'none' && <label>{discountLabels[discountType]}
                        <input type="number" min="0" max={discountType === 'PERCENTAGE' ? 100 : 2147483647} step="1" value={value}
                          onChange={event => changeDiscount(product.id, { discountType, value: event.target.value })} required />
                      </label>}
                      <button type="button" className="session-button" aria-label={'Ta bort ' + product.albumTitle + ' (#' + product.id + ')'}
                        onClick={() => setProducts(rows => rows.filter(row => row.product.id !== product.id))}>Ta bort</button>
                    </div>
                  </fieldset>
                </li>
              ))}
            </ul>}
          </fieldset>
          <div className="form-actions"><button className="primary" disabled={saving}>{saving ? 'Sparar…' : 'Spara kampanj'} <ArrowRight size={17} /></button></div>
          {error && <p role="alert" className="error">{error}</p>}
          {saved && <p role="status" className="campaign-saved">Kampanjen <strong>{saved.name}</strong> skapades (ID #{saved.id}).</p>}
        </form>
      </section>
    </div>
  )
}
