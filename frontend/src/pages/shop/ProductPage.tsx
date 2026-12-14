import { useCallback } from "react"
import { Link, useParams } from "react-router"
import { ApiError } from "@/api/client"
import { artistNames, primaryButton, tag } from "@/pages/cart/shared"
import { RecordSleeve } from "./RecordCard"
import { RecordStock } from "./RecordStock"
import { ShopFeedback } from "./ShopFeedback"
import { TrackList } from "./TrackList"
import { getShopRecord, getShopStock } from "./shopApi"
import { catalogLabel, eyebrow, mediaLabel, shopHeading, shopWidth } from "./shopPresentation"
import { useShopData } from "./useShopData"

function ProductNotFound() {
    return (
        <div className={`${shopWidth} py-12`}>
            <h1 className={`${shopHeading} mb-5`}>Skivan hittades inte</h1>
            <Link to="/skivor" className={`${primaryButton} w-fit`}>Till skivorna</Link>
        </div>
    )
}

function Product({ id }: { id: number }) {
    const loadRecord = useCallback(() => getShopRecord(id), [id])
    const loadStock = useCallback(() => getShopStock(id), [id])
    const result = useShopData(loadRecord)
    const stock = useShopData(loadStock)
    const record = result.data

    if (result.error instanceof ApiError && result.error.status === 404) return <ProductNotFound />
    if (!record) {
        return (
            <div className={`${shopWidth} py-12`}>
                {result.error ? <ShopFeedback retry={result.retry}>Skivan kunde inte hämtas.</ShopFeedback> : <ShopFeedback>Hämtar skivan…</ShopFeedback>}
            </div>
        )
    }

    const names = artistNames(record.artists)
    const total = stock.data?.reduce((sum, row) => sum + Math.max(0, row.availableQuantity), 0)
    const facts = [
        ["Artister", names],
        ["Utgiven", record.releaseYear],
        ["Skivbolag", record.recordLabels.join(", ")],
        ["Format", record.media && mediaLabel(record.media)],
        ["Förpackning", record.packaging && catalogLabel(record.packaging)],
        ["Special", record.packagingProperty && catalogLabel(record.packagingProperty)],
        ["Pressning", record.pressing],
    ] as const
    const genres = [...new Set([...record.departments.map(catalogLabel), ...record.genres])]
    const hasTracks = record.tracklist.some(track => !track.type || track.type === "track")

    return (
        <>
            <section className="border-b-[1.5px] border-ink bg-peach">
                <div className={`${shopWidth} py-8 sm:py-12`}>
                    <nav aria-label="Brödsmulor" className={eyebrow}>
                        <Link to="/" className="hover:underline">Skivhugget</Link> / <Link to="/skivor" className="hover:underline">Skivor</Link>
                        {record.media && <> / <Link to={`/skivor?${new URLSearchParams({ format: record.media })}`} className="hover:underline">{mediaLabel(record.media)}</Link></>}
                        {" / "}{record.articleNumber}
                    </nav>
                    <div className="mt-6 grid items-start gap-8 md:grid-cols-[1.1fr_1fr] md:gap-10">
                        <RecordSleeve record={record} />
                        <div className="min-w-0">
                            <div className="flex flex-wrap items-center gap-2">
                                <span className={tag}>{record.articleNumber}</span>
                                {total !== undefined && (
                                    <span className={`${tag} ${total > 0 ? "bg-ink text-sand" : "border-orange! bg-sand text-orange"}`}>
                                        {total > 0 ? `I lager · ${total} exemplar` : "Slutsåld"}
                                    </span>
                                )}
                            </div>
                            <h1 className="mt-4 text-balance break-words font-display text-4xl leading-[.9] font-extrabold uppercase sm:text-6xl lg:text-7xl">{names || record.albumTitle}</h1>
                            {names && <p className="mt-2 text-xl sm:text-2xl">{record.albumTitle}</p>}
                            <dl className="mt-5 border-t border-ink">
                                {facts.map(([label, value]) => value && (
                                    <div key={label} className="grid grid-cols-[7rem_1fr] gap-3 border-b border-ink/25 py-1.5 sm:grid-cols-[8rem_1fr]">
                                        <dt className={eyebrow}>{label}</dt><dd className="break-words">{value}</dd>
                                    </div>
                                ))}
                            </dl>
                            {genres.length > 0 && <ul aria-label="Genrer" className="mt-4 flex flex-wrap gap-2">
                                {genres.map(genre => <li key={genre} className="border border-ink/30 px-2 py-0.5 text-sm">{genre}</li>)}
                            </ul>}
                        </div>
                    </div>
                </div>
            </section>
            <div className={`${shopWidth} space-y-11 py-10 sm:py-14`}>
                {stock.loading && <ShopFeedback>Hämtar lagersaldo…</ShopFeedback>}
                {stock.error && <ShopFeedback retry={stock.retry}>Lagersaldot kunde inte hämtas.</ShopFeedback>}
                {stock.data && <RecordStock record={record} stock={stock.data} />}
                {(record.albumInfo || hasTracks) && <div className={record.albumInfo && hasTracks ? "grid gap-8 lg:grid-cols-[1fr_1.7fr]" : ""}>
                    {record.albumInfo && (
                        <section aria-labelledby="album-info-heading">
                            <h2 id="album-info-heading" className={`${shopHeading} mb-4`}>Om skivan</h2>
                            <p className="leading-relaxed whitespace-pre-wrap break-words">{record.albumInfo}</p>
                        </section>
                    )}
                    <TrackList record={record} />
                </div>}
            </div>
        </>
    )
}

export default function ProductPage() {
    const { id = "" } = useParams()
    const productId = Number(id)
    if (!/^\d+$/.test(id) || !Number.isSafeInteger(productId) || productId <= 0) return <ProductNotFound />
    return <Product key={productId} id={productId} />
}
