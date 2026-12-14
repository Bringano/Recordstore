import { Link, useSearchParams } from "react-router"
import type { FormEvent } from "react"
import { outlineButton, primaryButton, textLink } from "@/pages/cart/shared"
import { RecordCard } from "./RecordCard"
import { ShopFeedback } from "./ShopFeedback"
import { getCatalog } from "./shopApi"
import { catalogLabel, eyebrow, mediaLabel, normalizeSearch, recordGrid, shopHeading, shopWidth } from "./shopPresentation"
import { useShopData } from "./useShopData"

const pageSize = 12
const titleOrder = new Intl.Collator("sv-SE", { sensitivity: "base", numeric: true })

export default function ProductsPage() {
    const [params, setParams] = useSearchParams()
    const { data: records, loading, error, retry } = useShopData(getCatalog)
    const department = params.get("department") ?? ""
    const format = params.get("format") ?? ""
    const query = params.get("q")?.trim() ?? ""
    const departments = [...new Set(records?.flatMap(record => record.departments) ?? [])]
        .sort((a, b) => titleOrder.compare(catalogLabel(a), catalogLabel(b)))
    const formats = [...new Set(records?.flatMap(record => record.media ? [record.media] : []) ?? [])]
    const terms = normalizeSearch(query).split(/\s+/).filter(Boolean)
    const results = records?.filter(record => {
        if (department && !record.departments.includes(department)) return false
        if (format && record.media !== format) return false
        const searchable = normalizeSearch([record.albumTitle, record.articleNumber, ...record.artists].join(" "))
        return terms.every(term => searchable.includes(term))
    }).sort((a, b) => titleOrder.compare(a.albumTitle, b.albumTitle)) ?? []
    const pageCount = Math.max(1, Math.ceil(results.length / pageSize))
    const pageNumber = Number(params.get("page"))
    const page = Number.isSafeInteger(pageNumber) && pageNumber > 0 ? Math.min(pageNumber, pageCount) : 1
    const visible = results.slice((page - 1) * pageSize, page * pageSize)

    function locationFor(filters: { department?: string; format?: string; q?: string; page?: number }) {
        const next = new URLSearchParams()
        const nextDepartment = filters.department ?? department
        const nextFormat = filters.format ?? format
        const nextQuery = filters.q ?? query
        if (nextDepartment) next.set("department", nextDepartment)
        if (nextFormat) next.set("format", nextFormat)
        if (nextQuery) next.set("q", nextQuery)
        if (filters.page && filters.page > 1) next.set("page", String(filters.page))
        return next
    }

    function search(event: FormEvent<HTMLFormElement>) {
        event.preventDefault()
        const fields = new FormData(event.currentTarget)
        setParams(locationFor({ q: String(fields.get("q") ?? "").trim() }))
    }

    return (
        <div className={`${shopWidth} py-9 sm:py-12`}>
            <nav aria-label="Brödsmulor" className={eyebrow}>
                <Link to="/" className="hover:text-orange">Skivhugget</Link> / <Link to="/skivor" className="hover:text-orange">Skivor</Link>
                {department && ` / ${catalogLabel(department)}`}
                {format && ` / ${mediaLabel(format)}`}
            </nav>
            <h1 className={`${shopHeading} mt-5 break-words`}>{query ? "Sökresultat" : "Skivhuggets lager"}</h1>
            {departments.length > 0 && (
                <nav aria-label="Avdelningar" className="mt-6 flex flex-wrap items-baseline gap-x-5 gap-y-2 font-display text-xl font-bold uppercase sm:text-2xl">
                    {["", ...departments].map(value => (
                        <Link
                            key={value}
                            to={{ search: locationFor({ department: value }).toString() }}
                            aria-current={department === value ? "page" : undefined}
                            className={department === value ? "text-orange" : "hover:text-orange"}
                        >
                            {value ? catalogLabel(value) : "Alla avdelningar"}
                        </Link>
                    ))}
                </nav>
            )}
            {formats.length > 0 && (
                <nav aria-label="Format" className="mt-6 flex flex-wrap items-baseline gap-x-6 gap-y-3 border-y-[1.5px] border-ink py-4 font-display text-4xl font-extrabold uppercase sm:text-6xl lg:text-8xl">
                    {["", ...formats].map(value => (
                        <Link
                            key={value}
                            to={{ search: locationFor({ format: value }).toString() }}
                            aria-current={format === value ? "page" : undefined}
                            className={format === value ? "text-orange" : "text-outline hover:text-orange"}
                        >
                            {value ? mediaLabel(value) : "Alla format"}
                        </Link>
                    ))}
                </nav>
            )}

            <div className="my-7 flex flex-wrap items-end justify-between gap-4">
                <form onSubmit={search} className="w-full max-w-xl">
                    <label htmlFor="catalog-search" className={eyebrow}>Sök</label>
                    <div className="mt-1 flex">
                        <input
                            key={query}
                            id="catalog-search"
                            name="q"
                            type="search"
                            defaultValue={query}
                            placeholder="Artist, album eller artikelnummer"
                            className="h-12 min-w-0 flex-1 border-[1.5px] border-ink bg-paper px-3 outline-offset-2 focus-visible:outline-2 focus-visible:outline-ink"
                        />
                        <button className={primaryButton}>Sök</button>
                    </div>
                </form>
                {records && <p className={eyebrow} role="status">{results.length} {results.length === 1 ? "skiva" : "skivor"}{query && ` · ”${query}”`}</p>}
            </div>

            {loading && <ShopFeedback>Hämtar katalogen…</ShopFeedback>}
            {error && <ShopFeedback retry={retry}>Katalogen kunde inte hämtas.</ShopFeedback>}
            {records && results.length === 0 && (
                <div className="border-[1.5px] border-ink bg-paper p-6 sm:p-8">
                    <h2 className="font-display text-3xl font-extrabold uppercase">Inget i lagret</h2>
                    <p className="mt-2">{query ? `Inget matchar ”${query}”. Prova ett annat sökord eller artikelnummer.` : "Det finns inga skivor här just nu."}</p>
                    {(query || department || format) && <Link to="/skivor" className={`${textLink} mt-3`}>Visa hela katalogen</Link>}
                </div>
            )}
            {visible.length > 0 && <ul className={recordGrid}>{visible.map(record => <li key={record.id}><RecordCard record={record} /></li>)}</ul>}
            {pageCount > 1 && (
                <nav aria-label="Sidor med skivor" className="mt-8 flex flex-wrap items-center gap-3">
                    {page > 1 && <Link to={{ search: locationFor({ page: page - 1 }).toString() }} className={outlineButton}>Föregående</Link>}
                    <span className={eyebrow}>Sida {page} av {pageCount}</span>
                    {page < pageCount && <Link to={{ search: locationFor({ page: page + 1 }).toString() }} className={outlineButton}>Nästa</Link>}
                </nav>
            )}
        </div>
    )
}
