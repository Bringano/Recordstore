import { Link } from "react-router"
import { artistNames, formatPrice, primaryButton, tag } from "@/pages/cart/shared"
import { CatalogCarousel } from "./CatalogCarousel"
import { RecordCard, RecordSleeve } from "./RecordCard"
import { ShopFeedback } from "./ShopFeedback"
import { getCatalog, type ShopRecord } from "./shopApi"
import { catalogLabel, eyebrow, mediaLabel, shopHeading, shopWidth } from "./shopPresentation"
import { stockPrice } from "./stockPrice"
import { useRecordPrice, useShopData } from "./useShopData"

const heroColors = ["bg-peach", "bg-mustard", "bg-olive", "bg-terracotta"]

function FeaturedRecord({ record }: { record: ShopRecord }) {
    const price = useRecordPrice(record.id)
    const details = [record.media && mediaLabel(record.media), record.packaging && catalogLabel(record.packaging)].filter(Boolean)

    return (
        <div className="grid items-center gap-8 md:grid-cols-[1.05fr_1fr] md:gap-10">
            <RecordSleeve record={record} />
            <div className="min-w-0">
                <p className={tag}>Ur katalogen</p>
                <h2 className="mt-4 text-balance break-words font-display text-4xl leading-[.9] font-extrabold uppercase sm:text-6xl lg:text-7xl">
                    {artistNames(record.artists) || record.albumTitle}
                </h2>
                {record.artists.length > 0 && <p className="mt-2 text-xl sm:text-2xl">{record.albumTitle}</p>}
                <p className={`${tag} mt-4`}>{record.articleNumber}</p>
                {details.length > 0 && <p className={`${eyebrow} mt-3`}>{details.join(" · ")}</p>}
                <Link to={`/skivor/${record.id}`} className={`${primaryButton} mt-6 w-fit`}>
                    Till skivan{price && ` · från ${formatPrice(stockPrice(price))}`}
                </Link>
            </div>
        </div>
    )
}

export default function HomePage() {
    const { data: records, loading, error, retry } = useShopData(getCatalog)
    const featured = records?.slice(0, 4) ?? []
    const highlights = records?.slice(4, 12) ?? []

    return (
        <>
            <h1 className="sr-only">Skivhugget</h1>
            {featured.length > 0 ? (
                <div className="border-b-[1.5px] border-ink">
                    <CatalogCarousel
                        label="Utvalda skivor ur katalogen"
                        featuredColors={heroColors}
                        slides={featured.map((record, index) => (
                            <div key={record.id} className={`${heroColors[index]} h-full`}>
                                <div className={`${shopWidth} py-8 sm:py-12`}>
                                    <FeaturedRecord record={record} />
                                </div>
                            </div>
                        ))}
                    />
                </div>
            ) : (
                <section className="border-b-[1.5px] border-ink bg-peach">
                    <div className={`${shopWidth} py-12 sm:py-18`}>
                        <p className="font-display text-6xl font-extrabold uppercase sm:text-8xl">Skivhugget</p>
                        {loading && <p className="mt-4" role="status">Hämtar katalogen…</p>}
                        {error && <div className="mt-5 max-w-xl"><ShopFeedback retry={retry}>Katalogen kunde inte hämtas.</ShopFeedback></div>}
                        {!loading && !error && <p className="mt-4">Katalogen är tom just nu.</p>}
                        <Link to="/skivor" className={`${primaryButton} mt-6 w-fit`}>Till skivorna</Link>
                    </div>
                </section>
            )}

            {records && records.length > 0 && (
                <section className={`${shopWidth} py-12 sm:py-16`} aria-labelledby="home-catalog-heading">
                    <div className="mb-8 text-center">
                        <h2 id="home-catalog-heading" className={shopHeading}>Ur katalogen</h2>
                        <Link to="/skivor" className={`${primaryButton} mx-auto mt-5 w-fit`}>Se alla</Link>
                    </div>
                    <CatalogCarousel
                        label="Skivor i katalogen"
                        slides={(highlights.length ? highlights : featured).map(record => <RecordCard key={record.id} record={record} />)}
                    />
                </section>
            )}
        </>
    )
}
