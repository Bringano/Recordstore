import { useRef, useState } from 'react'
import { ArrowDownToLine } from 'lucide-react'
import { StockRegistrationFields } from './StockRegistrationFields'
import { getPackagingChoices, type SelectOption } from './stockOptions'

const departments: SelectOption[] = [
  ['BLUES', 'Blues'], ['BRASS_AND_MILITARY', 'Blås och militärmusik'], ['CHILDRENS', 'Barnmusik'], ['CLASSICAL', 'Klassiskt'],
  ['ELECTRONIC', 'Elektroniskt'], ['FOLK_WORLD_AND_COUNTRY', 'Folk, världsmusik och country'], ['FUNK_AND_SOUL', 'Funk och soul'],
  ['HIP_HOP', 'Hiphop'], ['JAZZ', 'Jazz'], ['LATIN', 'Latin'], ['NON_MUSIC', 'Icke-musik'], ['POP', 'Pop'], ['REGGAE', 'Reggae'],
  ['ROCK', 'Rock'], ['STAGE_AND_SCREEN', 'Scen och film'],
]

export function ManualReleaseRegistration() {
  const [media, setMedia] = useState('')
  const [albumInfo, setAlbumInfo] = useState('')
  const [tracks, setTracks] = useState<number[]>([])
  const nextTrackId = useRef(1)
  const packagingChoices = getPackagingChoices(media ? [{ name: media, descriptions: null }] : undefined)

  return (
    <section className="form-panel registration-layout" aria-labelledby="manual-release-title">
      <a className="session-button campaign-back" href="/#registrera">Tillbaka till registreringen</a>
      <span className="section-icon"><ArrowDownToLine size={22} /></span>
      <h2 id="manual-release-title">Registrera utgåva manuellt</h2>
      <form onSubmit={event => event.preventDefault()}>
        <fieldset className="registration-fields">
          <legend>Album</legend>
          <label>Albumtitel<input name="albumTitle" maxLength={255} required /></label>
          <label>Artister, en per rad<textarea name="artists" rows={2} required /></label>
          <label>Avdelningar<select name="departments" multiple size={4}>
            {departments.map(([value, name]) => <option value={value} key={value}>{name}</option>)}
          </select></label>
          <label>Genrer, en per rad<textarea name="genres" rows={2} /></label>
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
          <label>Utgivningsår<input name="releaseYear" type="number" min="1" max="9999" step="1" /></label>
          <label>Artikelnummer<input name="articleNumber" placeholder="Valfritt" maxLength={255} /></label>
          <label>Omslagsbildens URL<input name="coverImageUrl" type="url" placeholder="https://…" maxLength={255} /></label>
          <label>Skivbolag, ett per rad<textarea name="recordLabels" rows={2} /></label>
          <label>Discogs Release ID<input name="discogsReleaseId" type="number" min="1" max={Number.MAX_SAFE_INTEGER} step="1" placeholder="Valfritt" /></label>
          <label>Discogs Master ID<input name="discogsMasterId" type="number" min="1" max={Number.MAX_SAFE_INTEGER} step="1" placeholder="Valfritt" /></label>
        </fieldset>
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
        <StockRegistrationFields existing={false} albumInfo={albumInfo} onAlbumInfoChange={setAlbumInfo}
          packagingChoices={packagingChoices} allowAlbumSelection={false} />
        <div className="form-actions">
          <button type="submit" className="primary" disabled aria-describedby="manual-release-unavailable">Registrera utgåva</button>
          <p className="muted" id="manual-release-unavailable">Sparning av manuellt registrerade utgåvor kräver stöd i Product Service.</p>
        </div>
      </form>
    </section>
  )
}
