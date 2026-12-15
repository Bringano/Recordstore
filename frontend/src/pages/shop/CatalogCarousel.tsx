import { useEffect, useState, type ReactNode } from "react"
import useEmblaCarousel from "embla-carousel-react"
import { outlineButton, primaryButton } from "@/pages/cart/shared"
import { shopWidth } from "./shopPresentation"

export function CatalogCarousel({ label, slides, featuredColors }: {
    label: string
    slides: ReactNode[]
    featuredColors?: string[]
}) {
    const featured = Boolean(featuredColors)
    const [viewport, api] = useEmblaCarousel({ align: "start" })
    const [current, setCurrent] = useState(0)
    const [snapCount, setSnapCount] = useState(0)

    useEffect(() => {
        if (!api) return
        const update = () => {
            setCurrent(api.selectedScrollSnap())
            setSnapCount(api.scrollSnapList().length)
        }
        api.on("select", update).on("reInit", update)
        update()
        return () => { api.off("select", update).off("reInit", update) }
    }, [api])

    return (
        <section aria-label={label} aria-roledescription="bildspel" className={featured ? `${featuredColors?.[current]} transition-colors duration-500` : undefined}>
            <div ref={viewport} className="overflow-hidden">
                <div className={featured ? "flex touch-pan-y" : "-ml-4 flex touch-pan-y sm:-ml-6"}>
                    {slides.map((slide, index) => (
                        <div
                            key={index}
                            className={featured ? "min-w-0 flex-[0_0_100%]" : "min-w-0 flex-[0_0_50%] pl-4 sm:flex-[0_0_33.333%] sm:pl-6 lg:flex-[0_0_25%]"}
                        >
                            {slide}
                        </div>
                    ))}
                </div>
            </div>
            {snapCount > 1 && (
                <div className={`flex flex-wrap items-center justify-between gap-3 ${featured ? `${shopWidth} pb-6` : "mt-5"}`}>
                    {featured && (
                        <div className="flex items-center" aria-label="Välj bild">
                            {Array.from({ length: snapCount }, (_, index) => (
                                <button
                                    key={index}
                                    type="button"
                                    className="grid size-11 place-items-center"
                                    aria-label={`Visa bild ${index + 1}`}
                                    aria-pressed={index === current}
                                    onClick={() => api?.scrollTo(index)}
                                >
                                    <span className={`size-2.5 rounded-full border border-ink ${index === current ? "bg-ink" : ""}`} />
                                </button>
                            ))}
                        </div>
                    )}
                    <div className="ml-auto flex gap-2">
                        <button type="button" className={outlineButton} onClick={() => api?.scrollPrev()} disabled={current === 0} aria-label="Föregående skivor">←</button>
                        <button
                            type="button"
                            className={primaryButton}
                            onClick={() => api?.scrollNext()}
                            disabled={current >= snapCount - 1}
                            aria-label="Nästa skivor"
                        >
                            {featured ? "Bläddra →" : "→"}
                        </button>
                    </div>
                </div>
            )}
        </section>
    )
}
