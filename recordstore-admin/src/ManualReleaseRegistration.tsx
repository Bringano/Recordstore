import { useRef, useState, type FormEvent } from 'react'
import { ArrowDownToLine } from 'lucide-react'
import { ApiError, createManualProduct, registerMusicStock, type Product } from './api'
import { ProductDetails } from './ProductDetails'
import { readStockInput, ReleasePackagingFields, StockIntakeFields } from './StockRegistrationFields'
import { getPackagingChoices, type SelectOption } from './stockOptions'

const departments: SelectOption[] = [
  ['BLUES', 'Blues'], ['BRASS_AND_MILITARY', 'Blås och militärmusik'], ['CHILDRENS', 'Barnmusik'], ['CLASSICAL', 'Klassiskt'],
  ['ELECTRONIC', 'Elektroniskt'], ['FOLK_WORLD_AND_COUNTRY', 'Folk, världsmusik och country'], ['FUNK_AND_SOUL', 'Funk och soul'],
  ['HIP_HOP', 'Hiphop'], ['JAZZ', 'Jazz'], ['LATIN', 'Latin'], ['NON_MUSIC', 'Icke-musik'], ['POP', 'Pop'], ['REGGAE', 'Reggae'],
  ['ROCK', 'Rock'], ['STAGE_AND_SCREEN', 'Scen och film'],
]

function lines(text: string) {
  return text.split(/\r?\n/).map(line => line.trim()).filter(Boolean)
}

export function ManualReleaseRegistration({ token, onExpire, onStock }: {
  token: string
  onExpire: () => void
  onStock: (productId: number) => void
}) {
  const [media, setMedia] = useState('')
  const [albumId, setAlbumId] = useState('')
  const [tracks, setTracks] = useState<number[]>([])
  const [product, setProduct] = useState<Product | null>(null)
  const [completedQuantity, setCompletedQuantity] = useState<number | null>(null)
  const [busy, setBusy] = useState(false)
  const [uncertain, setUncertain] = useState<'product' | 'stock' | null>(null)
  const [error, setError] = useState('')
  const nextTrackId = useRef(1)
  const inFlight = useRef(false)
  const packagingChoices = getPackagingChoices(media ? [{ name: media, descriptions: null }] : undefined)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (inFlight.current || uncertain || completedQuantity !== null) return

    const fields = new FormData(event.currentTarget)
    const value = (name: string) => String(fields.get(name) ?? '').trim()
    const artists = lines(value('artists'))
    if (!product && !albumId && (!value('albumTitle') || !artists.length)) {
      setError('Ange albumtitel och minst en artist.')
      return
    }

    const stock = readStockInput(fields)
    inFlight.current = true
    setBusy(true)
    setError('')
    let writing: 'product' | 'stock' = 'product'
    try {
      const saved = product ?? await createManualProduct({
        albumId: albumId ? Number(albumId) : null,
        albumTitle: value('albumTitle') || null,
        albumInfo: value('albumInfo') || null,
        artists,
        departments: fields.getAll('departments').map(String),
        genres: lines(value('genres')),
        releaseYear: value('releaseYear') ? Number(value('releaseYear')) : null,
        media,
        packaging: value('packaging') || null,
        packagingProperty: value('packagingProperty') || null,
        pressing: value('pressing') || null,
        coverImageUrl: value('coverImageUrl') || null,
        recordLabels: lines(value('recordLabels')),
        tracklist: tracks.map(id => ({
          position: value(`track-${id}-position`) || null,
          title: value(`track-${id}-title`),
          duration: value(`track-${id}-duration`) || null,
          type: value(`track-${id}-type`),
        })),
      }, token)

      setProduct(saved)
      writing = 'stock'
      await registerMusicStock(saved.id, stock, token)
      setCompletedQuantity(stock.quantity)
    } catch (failure) {
      if (failure instanceof ApiError && failure.status === 401) onExpire()
      else if (failure instanceof ApiError && failure.status === 403) setError('Du behöver administratörsbehörighet för att registrera skivor.')
      else if (failure instanceof ApiError && [400, 404, 405, 409, 422].includes(failure.status)) {
        if (writing === 'stock') setError('Utgåvan sparades, men lagerposten avvisades. Kontrollera antal, skick och pris och försök igen.')
        else if (failure.status === 404 && /album not found/i.test(failure.message)) setError('Albumet med det angivna ID:t hittades inte.')
        else if (failure.status === 404 || failure.status === 405) setError('Den körda versionen av Product Service verkar sakna stöd för manuell registrering.')
        else setError('Utgåvan avvisades. Kontrollera uppgifterna och försök igen.')
      } else {
        setUncertain(writing)
        setError(writing === 'stock'
          ? 'Lagerregistreringen kunde inte bekräftas. Kontrollera lagersaldot innan du försöker igen.'
          : 'Det gick inte att bekräfta att utgåvan skapades. Sök i katalogen innan du försöker igen.')
      }
    } finally {
      inFlight.current = false
      setBusy(false)
    }
  }

  return (
    <section className="form-panel registration-layout" aria-labelledby="manual-release-title">
      <a className="session-button campaign-back" href="/registrera">Tillbaka till registreringen</a>
      <span className="section-icon"><ArrowDownToLine size={22} /></span>
      <h2 id="manual-release-title">Registrera utgåva manuellt</h2>
      {completedQuantity !== null && product ? <div className="results">
        <p role="status"><strong>{completedQuantity} exemplar</strong> lades till i lagret.</p>
        <ProductDetails product={product} created />
        <div className="form-actions wizard-actions">
          <button type="button" className="primary" onClick={() => onStock(product.id)}>Slå upp lagersaldo</button>
          <a className="session-button" href="/registrera">Registrera fler skivor</a>
        </div>
      </div> : <form onSubmit={submit}>
        <fieldset disabled={busy || Boolean(product) || Boolean(uncertain)}>
          <label>Befintligt album-ID <input name="albumId" type="number" min="1" max={Number.MAX_SAFE_INTEGER} step="1" placeholder="Valfritt"
            value={albumId} onChange={event => setAlbumId(event.target.value)} /></label>
          <fieldset className="registration-fields" hidden={Boolean(albumId)} disabled={Boolean(albumId)}>
            <legend>Album</legend>
            <label>Albumtitel<input name="albumTitle" maxLength={255} required /></label>
            <label>Artister, en per rad<textarea name="artists" rows={2} required /></label>
            <label>Avdelningar<select name="departments" multiple size={4}>
              {departments.map(([value, name]) => <option value={value} key={value}>{name}</option>)}
            </select></label>
            <label>Genrer, en per rad<textarea name="genres" rows={2} /></label>
            <label>Albuminformation<textarea name="albumInfo" rows={4} maxLength={255} /></label>
          </fieldset>
          <fieldset className="registration-fields">
            <legend>Utgåva</legend>
            <label>Format<select name="media" value={media} onChange={event => setMedia(event.target.value)} required>
              <option value="">Välj format</option>
              <option value="VINYL">Vinyl</option>
              <option value="CD">CD</option>
              <option value="CASSETTE">Kassett</option>
              <option value="OTHER">Övrigt</option>
            </select></label>
            <label>Utgivningsår<input name="releaseYear" type="number" min="1877" max="2100" step="1" /></label>
            <label>Omslagsbildens URL<input name="coverImageUrl" type="url" placeholder="https://…" maxLength={255} /></label>
            <label>Skivbolag, ett per rad<textarea name="recordLabels" rows={2} /></label>
          </fieldset>
          <ReleasePackagingFields packagingChoices={packagingChoices} />
          <fieldset>
            <legend>Låtlista</legend>
            {tracks.map((id, index) => <fieldset className="registration-fields" key={id}>
              <legend>Post {index + 1}</legend>
              <label>Position<input name={`track-${id}-position`} maxLength={255} placeholder="t.ex. A1" /></label>
              <label>Titel<input name={`track-${id}-title`} maxLength={255} required /></label>
              <label>Längd<input name={`track-${id}-duration`} maxLength={255} placeholder="t.ex. 3:42" /></label>
              <label>Typ<select name={`track-${id}-type`}>
                <option value="track">Låt</option>
                <option value="heading">Rubrik</option>
                <option value="index">Index</option>
              </select></label>
              <div className="form-actions wizard-actions"><button type="button" className="session-button" onClick={() => setTracks(rows => rows.filter(row => row !== id))}>Ta bort post {index + 1}</button></div>
            </fieldset>)}
            <div className="form-actions wizard-actions"><button type="button" className="session-button" onClick={() => {
              const id = nextTrackId.current++
              setTracks(rows => [...rows, id])
            }}>Lägg till låt</button></div>
          </fieldset>
        </fieldset>
        {product && <p className="muted">Utgåvan är sparad som produkt #{product.id}.</p>}
        <fieldset disabled={busy || Boolean(uncertain)}><StockIntakeFields /></fieldset>
        <div className="form-actions wizard-actions">
          {uncertain ? (product
            ? <button type="button" className="primary" onClick={() => onStock(product.id)}>Kontrollera lagersaldo</button>
            : <a className="primary" href="/#produkt-lager">Sök i produktkatalogen</a>)
            : <button type="submit" className="primary" disabled={busy}>
              {busy ? 'Registrerar…' : product ? 'Lägg till i lager' : 'Registrera utgåva och lager'}
            </button>}
        </div>
        {error && <p role="alert" className="error">{error}</p>}
      </form>}
    </section>
  )
}
