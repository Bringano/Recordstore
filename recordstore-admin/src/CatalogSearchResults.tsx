import { useEffect, useId, useState } from 'react'
import { ArrowRight } from 'lucide-react'
import { ApiError, describeError, getProducts, type Product } from './api'

const pageSize = 20
const titleOrder = new Intl.Collator('sv-SE', { sensitivity: 'base', numeric: true })

function normalizeSearch(text: string) {
  return text.normalize('NFC').toLocaleLowerCase('sv-SE')
}

export function CatalogSearchResults({ token, query, onExpire, onSelect, onClear, lookingUp, selectedIds, embedded = false }: {
  token: string
  query: string
  onExpire: () => void
  onSelect: (product: Product) => void
  onClear: () => void
  lookingUp: boolean
  selectedIds?: ReadonlySet<number>
  embedded?: boolean
}) {
  const headingId = useId()
  const [products, setProducts] = useState<Product[] | null>(null)
  const [requested, setRequested] = useState({ query: '', page: 1 })
  const [error, setError] = useState('')
  const [retry, setRetry] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    setError('')

    getProducts(token, controller.signal)
      .then(items => {
        if (controller.signal.aborted) return
        setProducts(items.sort((a, b) => titleOrder.compare(a.albumTitle, b.albumTitle) || a.id - b.id))
      })
      .catch(failure => {
        if (controller.signal.aborted) return
        if (failure instanceof ApiError && failure.status === 401) onExpire()
        else setError(describeError(failure, 'product'))
      })

    return () => controller.abort()
  }, [token, onExpire, retry])

  const terms = normalizeSearch(query).split(/\s+/)
  const matches = products?.filter(product => {
    const searchable = normalizeSearch([product.albumTitle, ...product.artists].join(' '))
    return terms.every(term => searchable.includes(term) || (
      selectedIds && (term === String(product.id) || term === '#' + product.id)
    ))
  })
  const page = requested.query === query ? requested.page : 1
  const pageCount = Math.ceil((matches?.length ?? 0) / pageSize)
  const visible = matches?.slice((page - 1) * pageSize, page * pageSize)

  return (
    <section className={embedded ? 'campaign-search-results' : 'form-panel results'} aria-labelledby={headingId}>
      <div className="stock-heading">
        {embedded ? <h3 id={headingId}>Sökresultat</h3> : <h2 id={headingId}>Sökresultat</h2>}
        <button type="button" className="session-button" onClick={onClear}>Rensa sökning</button>
      </div>
      {products === null && !error && <p className="muted" role="status">Söker i katalogen…</p>}
      {error && <>
        <p className="error" role="alert">{error}</p>
        <div className="form-actions"><button type="button" className="session-button" onClick={() => setRetry(value => value + 1)}>Försök igen</button></div>
      </>}
      {matches?.length === 0 && <p className="muted" role="status">Inga skivor matchar ”{query}”.</p>}
      {visible && visible.length > 0 && <>
        <ul className="in-stock-list">
          {visible.map(product => (
            <li key={product.id}>
              <button type="button" className="in-stock-row" disabled={lookingUp || selectedIds?.has(product.id)} onClick={() => onSelect(product)}>
                <span>
                  <strong>{product.albumTitle}</strong>
                  <small>{[product.artists.join(', '), '#' + product.id].filter(Boolean).join(' · ')}</small>
                </span>
                {selectedIds ? (selectedIds.has(product.id) ? 'Tillagd' : 'Lägg till') : <ArrowRight size={16} aria-hidden="true" />}
              </button>
            </li>
          ))}
        </ul>
        {pageCount > 1 && <nav className="pagination" aria-label="Sidor med sökresultat">
          <button type="button" className="session-button" disabled={page <= 1} onClick={() => setRequested({ query, page: page - 1 })}>Föregående</button>
          <span aria-live="polite">Sida {page} av {pageCount}</span>
          <button type="button" className="session-button" disabled={page >= pageCount} onClick={() => setRequested({ query, page: page + 1 })}>Nästa</button>
        </nav>}
      </>}
    </section>
  )
}
