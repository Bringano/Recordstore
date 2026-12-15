import { useId, type ReactNode } from "react"
import { Link } from "react-router"
import { artistNames, formatPrice, primaryButton, tag } from "@/pages/cart/shared"
import { offerLabel, recordsInCampaign } from "./campaignPresentation"
import { CatalogCarousel } from "./CatalogCarousel"
import { RecordCard, RecordSleeve } from "./RecordCard"
import { ShopFeedback } from "./ShopFeedback"
import { getCampaigns, getCatalog, type ShopRecord } from "./shopApi"
import { catalogLabel, eyebrow, mediaLabel, shopHeading, shopWidth } from "./shopPresentation"
import { stockPrice } from "./stockPrice"
import { useRecordPrice, useShopData } from "./useShopData"

const heroColors = ["bg-peach", "bg-mustard", "bg-olive", "bg-terracotta"]

function shuffled<T>(items: readonly T[]): T[] {
    const result = [...items]
    for (let index = result.length - 1; index > 0; index--) {
        const other = Math.floor(Math.random() * (index + 1))
        const item = result[index]
        result[index] = result[other]
        result[other] = item
    }
    return result
}

async function getHomeCatalog(signal: AbortSignal) {
    return shuffled(await getCatalog(signal))
}

async function getHomeCampaigns(signal: AbortSignal) {
    const campaigns = shuffled(await getCampaigns(signal))
    return campaigns.map(campaign => ({ ...campaign, products: shuffled(campaign.products) }))
}

function CatalogPreview({ title, label, to, slides }: {
    title: string
    label: string
    to: string
    slides: ReactNode[]
}) {
    const headingId = useId()

    return (
        <section className={`${shopWidth} py-12 sm:py-16`} aria-labelledby={headingId}>
            <div className="mb-8 text-center">
                <h2 id={headingId} className={`${shopHeading} break-words`}>{title}</h2>
                <Link to={to} className={`${primaryButton} mx-auto mt-5 w-fit`}>Se alla</Link>
            </div>
            {slides.length > 0
                ? <CatalogCarousel label={label} slides={slides} />
                : <ShopFeedback>Inga skivor visas för den här kampanjen just nu.</ShopFeedback>}
        </section>
    )
}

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
    const { data: records, loading, error, retry } = useShopData(getHomeCatalog)
    const campaigns = useShopData(getHomeCampaigns)
    const featured = records?.slice(0, 4) ?? []
    const highlights = [...(records?.slice(4, 12) ?? []), ...featured].slice(0, 8)
    const byId = new Map(records?.map(record => [record.id, record]))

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
                <CatalogPreview
                    title="Ur katalogen"
                    label="Skivor i katalogen"
                    to="/skivor"
                    slides={highlights.map(record => <RecordCard key={record.id} record={record} />)}
                />
            )}
            {records && campaigns.data?.map(campaign => (
                <CatalogPreview
                    key={campaign.id}
                    title={campaign.name}
                    label={`Skivor i ${campaign.name}`}
                    to={`/kampanjer?${new URLSearchParams({ kampanj: String(campaign.id) })}`}
                    slides={recordsInCampaign(campaign, byId).map(({ record, offer }) => (
                        <RecordCard key={record.id} record={record} campaignId={campaign.id} offer={offerLabel(offer)} />
                    ))}
                />
            ))}
            {campaigns.error && (
                <div className={`${shopWidth} pb-12`}>
                    <ShopFeedback retry={campaigns.retry}>Kampanjerna kunde inte hämtas.</ShopFeedback>
                </div>
            )}
        </>
    )
}
