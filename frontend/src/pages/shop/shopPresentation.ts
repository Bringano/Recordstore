import type { Condition } from "@/types/product"

export const shopWidth = "mx-auto w-full max-w-[1280px] px-5 sm:px-10"
export const shopHeading = "font-display text-outline text-5xl leading-none font-extrabold uppercase sm:text-7xl"
export const eyebrow = "font-display text-sm font-bold uppercase tracking-wider"
export const recordGrid = "grid grid-cols-2 gap-x-4 gap-y-8 sm:gap-x-6 md:grid-cols-3 lg:grid-cols-4"

export const conditionLabels: Record<Condition, string> = {
    NEW: "New",
    MINT: "Mint",
    NEAR_MINT: "Near mint",
    VERY_GOOD_PLUS: "VG+",
    VERY_GOOD: "VG",
    GOOD_PLUS: "G+",
    GOOD: "G",
    FAIR: "Fair",
    POOR: "Poor",
}

export function catalogLabel(value: string) {
    const text = value.replaceAll("_", " ").toLocaleLowerCase("sv-SE")
    return text.charAt(0).toLocaleUpperCase("sv-SE") + text.slice(1)
}

export function mediaLabel(media: string) {
    if (media === "CD") return "CD"
    if (media === "CASSETTE") return "Kassett"
    if (media === "OTHER") return "Övrigt"
    return catalogLabel(media)
}

export function normalizeSearch(value: string) {
    return value.normalize("NFC").toLocaleLowerCase("sv-SE").trim()
}
