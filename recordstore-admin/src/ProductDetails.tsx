import { useState } from 'react'
import { Disc3, ExternalLink } from 'lucide-react'
import type { Product, Stock, StockInput } from './api'
import { AddStockForm, restockVariant } from './AddStockForm'
import { AlbumInfoEditor } from './AlbumInfoEditor'

export function ProductDetails({ product, created, onSaveAlbumInfo }: {
  product: Product
  created: boolean
  onSaveAlbumInfo?: (info: string) => Promise<void>
}) {
  const [failedCover, setFailedCover] = useState<string | null>(null)
  const cover = product.coverImageUrl
  const metadata = [
    ['Artikelnummer', product.articleNumber],
    ['Album-ID', product.albumId],
    ['Discogs Master ID', product.discogsMasterId],
    ['Utgivningsår', product.releaseYear],
    ['Avdelningar', product.departments?.join(', ')],
    ['Genrer', product.genres?.join(', ')],
    ['Skivbolag', product.recordLabels?.join(', ')],
    ['Pressning', product.pressing],
    ['Förpackningsegenskap', product.packagingProperty?.toLowerCase().replaceAll('_', ' ')],
  ]

  return (
    <article className="product-card">
      <div className="product-art" aria-hidden="true">
        {cover?.startsWith('https://') && cover !== failedCover
          ? <img src={cover} alt="" onError={() => setFailedCover(cover)} referrerPolicy="no-referrer" />
          : <Disc3 size={62} strokeWidth={1} />}
      </div>
      <div className="product-details">
        <p className="eyebrow">{created ? 'Registrerad utgåva' : 'Produktinformation'}</p>
        <h3>{product.albumTitle}</h3>
        <p>{product.artists.join(', ') || 'Artistuppgift saknas'}</p>
        <dl>
          <div><dt>Produkt-ID</dt><dd>{product.id}</dd></div>
          {product.discogsReleaseId && <div><dt>Discogs Release ID</dt><dd><a href={'https://www.discogs.com/release/' + product.discogsReleaseId} target="_blank" rel="noreferrer">{product.discogsReleaseId} <ExternalLink size={13} /></a></dd></div>}
          <div><dt>Förpackning</dt><dd>{product.packaging?.toLowerCase().replaceAll('_', ' ') ?? 'Ej angiven'}</dd></div>
          {metadata.map(([label, value]) => value ? <div key={label}><dt>{label}</dt><dd>{value}</dd></div> : null)}
        </dl>
        {onSaveAlbumInfo
          ? <AlbumInfoEditor key={product.id} info={product.albumInfo} onSave={onSaveAlbumInfo} />
          : product.albumInfo && <p className="muted album-info">{product.albumInfo}</p>}
        {product.tracklist?.length > 0 && <details className="product-tracklist">
          <summary>Låtlista</summary>
          <ul>{product.tracklist.map((track, index) => <li key={index}>{[track.position, track.title, track.duration].filter(Boolean).join(' · ')}</li>)}</ul>
        </details>}
      </div>
    </article>
  )
}

const formatPrice = new Intl.NumberFormat('sv-SE', { minimumFractionDigits: 2, maximumFractionDigits: 2 })

export function StockTable({ rows, onAddStock }: {
  rows: Stock[]
  onAddStock?: (input: StockInput) => Promise<string | undefined>
}) {
  const available = rows.reduce((total, row) => total + row.availableQuantity, 0)
  return (
    <section className="stock-result" aria-labelledby="stock-heading">
      <div className="stock-heading"><h3 id="stock-heading">Lagersaldo</h3><span>{available} tillgängliga</span></div>
      {rows.length === 0 ? <p className="muted">Produkten har inga lagerposter.</p> :
        <div className="table-scroll" tabIndex={0} role="region" aria-label="Lagerposter">
          <table>
            <thead><tr><th>Lagerpost</th><th>Media</th><th>Omslag</th><th>Pris</th><th>Antal</th><th>Reserverade</th><th>Tillgängliga</th>{onAddStock && <th>Lägg till exemplar</th>}</tr></thead>
            <tbody>{rows.map((row) => {
              const variant = restockVariant(row)
              return (
                <tr key={row.stockItemId}>
                  <th scope="row">#{row.stockItemId}</th>
                  <td>{row.mediaCondition ?? '—'}</td><td>{row.sleeveCondition ?? '—'}</td>
                  <td>{formatPrice.format(row.price)}</td><td>{row.quantity}</td>
                  <td>{row.reservedQuantity}</td><td>{row.availableQuantity}</td>
                  {onAddStock && <td>
                    {variant
                      ? <AddStockForm row={row} variant={variant} onAddStock={onAddStock} />
                      : <small className="add-stock-feedback">Lagerpostens typ, skick eller pris kan inte återanvändas för påfyllning.</small>}
                  </td>}
                </tr>
              )
            })}</tbody>
          </table>
        </div>}
    </section>
  )
}
