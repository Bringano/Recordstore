import { useEffect, useRef, useState } from 'react'
import { ArrowRight } from 'lucide-react'
import { ApiError, describeError, getProducts, getStock, type Product } from './api'

const pageSize = 20
const batchSize = 8
const titleOrder = new Intl.Collator('sv-SE', { sensitivity: 'base', numeric: true })

interface InStockProduct {
  product: Product
  available: number
}

interface Inventory {
  products: Product[]
  checked: number
  inStock: InStockProduct[]
}

interface InventoryPage {
  number: number
  products: InStockProduct[]
  hasNext: boolean
  pageCount: number | null
}

async function checkStock(inventory: Inventory, limit: number, token: string, signal: AbortSignal) {
  while (inventory.inStock.length < limit && inventory.checked < inventory.products.length) {
    // The bulk stock response has no product ID. Check each group via the product stock endpoint.
    const batch = inventory.products.slice(inventory.checked, inventory.checked + batchSize)
    const stock = await Promise.all(batch.map(async product => {
      const rows = await getStock(product.id, token, signal)
      const available = rows.reduce((quantity, row) => quantity + Math.max(0, row.availableQuantity), 0)
      return { product, available }
    }))
    signal.throwIfAborted()
    inventory.inStock.push(...stock.filter(row => row.available > 0))
    inventory.checked += batch.length
  }
}

export function InStockProducts({ token, onExpire, onSelect, lookingUp }: {
  token: string
  onExpire: () => void
  onSelect: (id: number) => void
  lookingUp: boolean
}) {
  const inventory = useRef<Inventory | null>(null)
  const [page, setPage] = useState<InventoryPage | null>(null)
  const [requested, setRequested] = useState({ page: 1 })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    setLoading(true)
    setError('')

    async function load() {
      try {
        if (!inventory.current) {
          const products = await getProducts(token, signal)
          signal.throwIfAborted()
          products.sort((a, b) => titleOrder.compare(a.albumTitle, b.albumTitle) || a.id - b.id)
          inventory.current = { products, checked: 0, inStock: [] }
        }
        const current = inventory.current
        const end = requested.page * pageSize

        // Look one result ahead so Nästa only appears when more in-stock products exist.
        await checkStock(current, end + 1, token, signal)
        if (signal.aborted) return
        setPage({
          number: requested.page,
          products: current.inStock.slice(end - pageSize, end),
          hasNext: current.inStock.length > end,
          pageCount: current.checked === current.products.length ? Math.ceil(current.inStock.length / pageSize) : null,
        })
      } catch (failure) {
        if (signal.aborted) return
        if (failure instanceof ApiError && failure.status === 401) onExpire()
        else setError(describeError(failure, 'stock'))
        controller.abort()
        setLoading(false)
      } finally {
        if (!signal.aborted) setLoading(false)
      }
    }

    void load()
    return () => controller.abort()
  }, [token, onExpire, requested])

  return (
    <section className="form-panel results" aria-labelledby="in-stock-heading" aria-busy={loading}>
      <h2 id="in-stock-heading">Skivor i lager</h2>
      {loading && <p className="muted" role="status">Hämtar skivor i lager…</p>}
      {error && <>
        <p className="error" role="alert">{error}</p>
        <div className="form-actions"><button type="button" className="session-button" onClick={() => setRequested({ page: requested.page })}>Försök igen</button></div>
      </>}
      {page?.products.length === 0 && <p className="muted">Inga skivor finns tillgängliga i lager.</p>}
      {page && page.products.length > 0 && <>
        <ul className="in-stock-list">
          {page.products.map(({ product, available }) => (
            <li key={product.id}>
              <button type="button" className="in-stock-row" disabled={lookingUp} onClick={() => onSelect(product.id)}>
                <span>
                  <strong>{product.albumTitle}</strong>
                  <small>{[product.artists.join(', '), '#' + product.id].filter(Boolean).join(' · ')}</small>
                </span>
                <span className="in-stock-quantity">{available} i lager <ArrowRight size={16} aria-hidden="true" /></span>
              </button>
            </li>
          ))}
        </ul>
        {(page.number > 1 || page.hasNext) && (
          <nav className="pagination" aria-label="Sidor med skivor i lager">
            <button type="button" className="session-button" disabled={loading || page.number <= 1} onClick={() => setRequested({ page: page.number - 1 })}>Föregående</button>
            <span aria-live="polite">Sida {page.number}{page.pageCount !== null ? ' av ' + page.pageCount : ''}</span>
            <button type="button" className="session-button" disabled={loading || !page.hasNext} onClick={() => setRequested({ page: page.number + 1 })}>Nästa</button>
          </nav>
        )}
      </>}
    </section>
  )
}
