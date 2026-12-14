import { useState } from 'react'
import { Disc3, ExternalLink } from 'lucide-react'
import type { Release, ReleaseSummary } from './api'

function ReleaseCover({ url }: { url?: string | null }) {
  const [failedUrl, setFailedUrl] = useState<string | null>(null)
  return url?.startsWith('https://') && url !== failedUrl
    ? <img className="discogs-cover" src={url} alt="" onError={() => setFailedUrl(url)} referrerPolicy="no-referrer" />
    : <span className="discogs-cover discogs-cover-placeholder" aria-hidden="true"><Disc3 size={28} /></span>
}

export function ReleasePreview({ release }: { release: Release }) {
  const formats = release.formats?.map(format => [format.name, ...(format.descriptions ?? [])].join(' · '))
  return (
    <article className="discogs-preview">
      <ReleaseCover url={release.images?.find(image => image.type === 'primary')?.uri ?? release.images?.[0]?.uri} />
      <div>
        <h3>{release.title}</h3>
        <p>{release.artists?.map(artist => artist.name).join(', ')}</p>
        <p className="muted">{[release.year, formats?.join(', ')].filter(Boolean).join(' · ')}</p>
        <a className="result-link" href={'https://www.discogs.com/release/' + release.id} target="_blank" rel="noreferrer">
          Discogs #{release.id} <ExternalLink size={14} />
        </a>
      </div>
    </article>
  )
}

export function ReleaseResults({ releases, selectedId, onSelect, busy }: {
  releases: ReleaseSummary[]
  selectedId: number | null
  onSelect: (id: number) => void
  busy: boolean
}) {
  if (releases.length === 0) return <p role="status">Inga utgåvor hittades. Prova andra sökord eller ett annat format.</p>
  return (
    <fieldset disabled={busy}>
      <legend>Välj den utgåva som ska läggas till</legend>
      {releases.map(release => (
        <label key={release.id} className="discogs-result">
          <input type="radio" name="release" checked={selectedId === release.id} onChange={() => onSelect(release.id)} />
          <ReleaseCover url={release.thumb} />
          <span>
            <strong>{release.title}</strong>
            <small>{[release.year, release.country, release.format?.join(', '), release.label?.join(', '), release.catno, 'Discogs #' + release.id].filter(Boolean).join(' · ')}</small>
          </span>
        </label>
      ))}
    </fieldset>
  )
}
