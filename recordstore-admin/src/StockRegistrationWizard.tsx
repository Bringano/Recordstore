import { useRef, useState, type FormEvent } from 'react'
import { ArrowDownToLine, ArrowRight, LockKeyhole } from 'lucide-react'
import {
  ApiError, createProduct, describeError, findProductByRelease, getRelease, registerMusicStock, searchReleases, updateAlbumInfo,
  type Product, type ProductInput, type Release, type ReleaseQuery, type ReleaseSearch, type StockInput,
} from './api'
import { discogsId } from './ids'
import { ReleasePreview, ReleaseResults } from './DiscogsReleaseDetails'
import { ProductDetails } from './ProductDetails'
import { StockRegistrationFields } from './StockRegistrationFields'
import { getPackagingChoices } from './stockOptions'

const stepNames = ['Hitta utgåva', 'Välj utgåva', 'Lägg till i lager']

export function StockRegistrationWizard({ token, onLogin, onExpire, onStock }: {
  token?: string
  onLogin: () => void
  onExpire: () => void
  onStock: (productId: number) => void
}) {
  const [step, setStep] = useState(0)
  const [mode, setMode] = useState<'id' | 'search'>('id')
  const [input, setInput] = useState('')
  const [query, setQuery] = useState<ReleaseQuery>({ artist: '', album: '', format: '', country: '', year: '' })
  const [matches, setMatches] = useState<ReleaseSearch | null>(null)
  const [selectedId, setSelectedId] = useState<number | null>(null)
  const [release, setRelease] = useState<Release | null>(null)
  const [product, setProduct] = useState<Product | null>(null)
  const [albumInfoDraft, setAlbumInfoDraft] = useState<string | null>(null)
  const [completed, setCompleted] = useState<{ product: Product; quantity: number } | null>(null)
  const [uncertainStock, setUncertainStock] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const inFlight = useRef(false)
  const packagingChoices = getPackagingChoices(release?.formats)

  async function run(action: (jwt: string) => Promise<void>, fallback: (error: unknown) => string) {
    if (!token) return onLogin()
    if (inFlight.current) return
    inFlight.current = true
    setBusy(true)
    setError('')
    try {
      await action(token)
    } catch (failure) {
      if (failure instanceof ApiError && failure.status === 401) onExpire()
      else if (failure instanceof ApiError && failure.status === 403) setError(describeError(failure, 'product'))
      else setError(fallback(failure))
    } finally {
      inFlight.current = false
      setBusy(false)
    }
  }

  async function inspectRelease(id: number, jwt: string) {
    const [details, existing] = await Promise.all([getRelease(id, jwt), findProductByRelease(id, jwt)])
    if (release?.id !== id) setAlbumInfoDraft(null)
    setRelease(details)
    setProduct(existing)
  }

  async function loadSearch(page: number) {
    await run(async jwt => {
      setMatches(await searchReleases(query, page, jwt))
      setSelectedId(null)
      setRelease(null)
      setProduct(null)
      setAlbumInfoDraft(null)
      setStep(1)
    }, () => 'Sökningen på Discogs misslyckades. Försök igen.')
  }

  async function find(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (mode === 'search') {
      if (!query.artist.trim() && !query.album.trim()) {
        setError('Ange artist eller album för att söka.')
        return
      }
      await loadSearch(1)
      return
    }

    const id = discogsId(input)
    if (!id) {
      setError('Ange ett giltigt Discogs Release ID eller en länk till en utgåva.')
      return
    }
    await run(async jwt => {
      await inspectRelease(id, jwt)
      setMatches(null)
      setStep(1)
    }, () => 'Utgåvan kunde inte hämtas. Kontrollera Discogs-ID:t och försök igen.')
  }

  async function choose(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!matches && release) {
      setStep(2)
      return
    }
    if (!selectedId) return
    await run(async jwt => {
      await inspectRelease(selectedId, jwt)
      setStep(2)
    }, () => 'Utgåvan kunde inte hämtas. Försök igen.')
  }

  async function register(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!release || uncertainStock) return

    const form = new FormData(event.currentTarget)
    const value = (name: string) => String(form.get(name) ?? '').trim()
    const packaging = value('packaging')
    const packagingProperty = value('packagingProperty')
    if ((packaging && !packagingChoices.packaging.some(([option]) => option === packaging))
      || (packagingProperty && !packagingChoices.packagingProperty.some(([option]) => option === packagingProperty))) {
      setError('Välj förpackning och egenskap som passar utgåvans format.')
      return
    }

    const albumInfo = value('albumInfo')
    const changedAlbumInfo = albumInfoDraft !== null && albumInfo !== (product?.albumInfo ?? '').trim()
    const itemType = value('itemType') === 'NEW' ? 'NEW' : 'SECOND_HAND'
    const productInput: ProductInput = {
      discogsReleaseId: release.id,
      albumId: value('albumId') ? Number(value('albumId')) : null,
      packaging: packaging || null,
      packagingProperty: packagingProperty || null,
      pressing: value('pressing') || null,
    }
    const stock: StockInput = {
      itemType,
      quantity: Number(value('quantity')),
      price: Number(value('price')),
      mediaCondition: itemType === 'NEW' ? null : value('mediaCondition'),
      sleeveCondition: itemType === 'NEW' ? null : value('sleeveCondition'),
    }

    let writing: 'product' | 'album' | 'stock' = 'product'
    await run(async jwt => {
      let selected = product ?? await findProductByRelease(release.id, jwt)
      if (!selected) {
        try {
          selected = await createProduct(productInput, jwt)
        } catch (failure) {
          // A concurrent import may succeed before this request reaches Product Service.
          if (!(failure instanceof ApiError) || ![0, 409].includes(failure.status) && failure.status < 500) throw failure
          selected = await findProductByRelease(release.id, jwt).catch(() => null)
          if (!selected) throw failure
        }
      }

      setProduct(selected)
      if (changedAlbumInfo && albumInfo !== (selected.albumInfo ?? '').trim()) {
        writing = 'album'
        await updateAlbumInfo(selected.albumId, albumInfo, jwt)
        selected = { ...selected, albumInfo }
        setProduct(selected)
        setAlbumInfoDraft(null)
      }

      writing = 'stock'
      await registerMusicStock(selected.id, stock, jwt)
      setCompleted({ product: selected, quantity: stock.quantity })
    }, failure => {
      if (writing === 'product') return describeError(failure, 'import')
      if (writing === 'album') return 'Albuminformationen kunde inte sparas. Inga exemplar lades till. Försök igen.'
      if (failure instanceof ApiError && [400, 404, 405, 409, 422].includes(failure.status)) {
        return 'Lagerposten kunde inte registreras. Kontrollera produkt, antal, skick och pris.'
      }

      setUncertainStock(true)
      return 'Lagerregistreringen kunde inte bekräftas. Kontrollera lagersaldot innan du registrerar exemplaren igen.'
    })
  }

  function startOver() {
    setCompleted(null)
    setUncertainStock(false)
    setProduct(null)
    setRelease(null)
    setMatches(null)
    setAlbumInfoDraft(null)
    setSelectedId(null)
    setInput('')
    setError('')
    setStep(0)
  }

  function back() {
    setError('')
    setStep(step - 1)
  }

  return (
    <section className="form-panel" aria-labelledby="registration-heading">
      <span className="section-icon"><ArrowDownToLine size={22} /></span>
      <h2 id="registration-heading">Registrera skivor</h2>
      {completed ? (
        <div className="results">
          <p role="status"><strong>{completed.quantity} exemplar</strong> lades till i lagret.</p>
          <ProductDetails product={completed.product} created={false} />
          <div className="form-actions wizard-actions">
            <button type="button" className="primary" onClick={() => onStock(completed.product.id)}>Slå upp lagersaldo <ArrowRight size={16} /></button>
            <button type="button" className="session-button" onClick={startOver}>Registrera fler skivor</button>
          </div>
        </div>
      ) : (
        <>
          <ol className="wizard-steps" aria-label="Steg i registreringen">
            {stepNames.map((name, index) => <li key={name} aria-current={index === step ? 'step' : undefined}><span>{index + 1}</span> {name}</li>)}
          </ol>
          {step === 0 && <form onSubmit={find}>
            <fieldset className="release-mode" disabled={busy}>
              <legend>Sökmetod</legend>
              <label><input type="radio" name="mode" checked={mode === 'id'} onChange={() => { setMode('id'); setError('') }} /> Release-ID eller länk</label>
              <label><input type="radio" name="mode" checked={mode === 'search'} onChange={() => { setMode('search'); setError('') }} /> Sök på Discogs</label>
            </fieldset>
            {mode === 'id' ? (
              <label>Discogs Release ID eller URL
                <input value={input} onChange={event => setInput(event.target.value)} placeholder="t.ex. 249504" disabled={busy} />
              </label>
            ) : (
              <fieldset className="registration-fields" disabled={busy}>
                <label>Artist<input value={query.artist} onChange={event => setQuery({ ...query, artist: event.target.value })} /></label>
                <label>Album<input value={query.album} onChange={event => setQuery({ ...query, album: event.target.value })} /></label>
                <label>Format
                  <select value={query.format} onChange={event => setQuery({ ...query, format: event.target.value })}>
                    <option value="">Alla format</option>
                    <option value="Vinyl">Vinyl</option><option value="CD">CD</option><option value="Cassette">Kassett</option>
                  </select>
                </label>
                <label>Region
                  <input value={query.country} onChange={event => setQuery({ ...query, country: event.target.value })} placeholder="t.ex. Sweden" />
                </label>
                <label>Utgivningsår
                  <input
                    value={query.year}
                    onChange={event => setQuery({ ...query, year: event.target.value })}
                    inputMode="numeric"
                    pattern="[0-9]{4}"
                    maxLength={4}
                    placeholder="t.ex. 1977"
                    title="Ange ett fyrsiffrigt år"
                  />
                </label>
              </fieldset>
            )}
            <div className="form-actions wizard-actions">
              <button className="primary" disabled={busy}>{busy ? 'Hämtar…' : mode === 'id' ? 'Hämta utgåva' : 'Sök utgåvor'} <ArrowRight size={17} /></button>
              <a className="session-button" href="/registrera/manuellt">Registrera manuellt</a>
            </div>
          </form>}
          {step === 1 && <form onSubmit={choose}>
            {matches ? (
              <>
                <ReleaseResults releases={matches.results ?? []} selectedId={selectedId} onSelect={setSelectedId} busy={busy} />
                {matches.pagination && matches.pagination.pages > 1 && (
                  <div className="pagination">
                    <button className="session-button" type="button" disabled={busy || matches.pagination.page <= 1} onClick={() => loadSearch(matches.pagination.page - 1)}>Föregående</button>
                    <span>Sida {matches.pagination.page} av {matches.pagination.pages}</span>
                    <button className="session-button" type="button" disabled={busy || matches.pagination.page >= matches.pagination.pages} onClick={() => loadSearch(matches.pagination.page + 1)}>Nästa</button>
                  </div>
                )}
              </>
            ) : release && <ReleasePreview release={release} />}
            <div className="form-actions wizard-actions">
              <button type="button" className="session-button" disabled={busy} onClick={back}>Tillbaka</button>
              <button className="primary" disabled={busy || Boolean(matches && !selectedId)}>{busy ? 'Hämtar…' : 'Fortsätt'} <ArrowRight size={17} /></button>
              <a className="session-button" href="/registrera/manuellt">Registrera manuellt</a>
            </div>
          </form>}
          {step === 2 && release && <form onSubmit={register}>
            <ReleasePreview release={release} />
            <p className="muted">{product ? 'Finns redan i katalogen som produkt #' + product.id + '.' : 'Utgåvan läggs till i katalogen vid registreringen.'}</p>
            <fieldset className="wizard-inputs" disabled={busy || uncertainStock}>
              <StockRegistrationFields
                existing={Boolean(product)}
                albumInfo={albumInfoDraft ?? product?.albumInfo ?? ''}
                onAlbumInfoChange={setAlbumInfoDraft}
                packagingChoices={packagingChoices}
              />
            </fieldset>
            <div className="form-actions wizard-actions">
              {uncertainStock && product ? <>
                <button type="button" className="primary" onClick={() => onStock(product.id)}>Kontrollera lagersaldo</button>
                <button type="button" className="session-button" onClick={startOver}>Avsluta registreringen</button>
              </> : <>
                <button type="button" className="session-button" disabled={busy} onClick={back}>Tillbaka</button>
                <button className="primary" disabled={busy}>{busy ? 'Registrerar…' : 'Lägg till i lager'} <ArrowRight size={17} /></button>
              </>}
            </div>
          </form>}
          {error && <p role="alert" className="error">{error}</p>}
          {!token && <p className="access"><LockKeyhole size={14} /> Administratörsinloggning krävs.</p>}
        </>
      )}
    </section>
  )
}
