import type { Condition } from "@/types/product"

const CONDITION_LABELS: Record<Condition, string> = {
  NEW: "Ny",
  MINT: "Nyskick",
  NEAR_MINT: "Nära nyskick",
  VERY_GOOD_PLUS: "Mycket bra+",
  VERY_GOOD: "Mycket bra",
  GOOD_PLUS: "Bra+",
  GOOD: "Bra",
  FAIR: "Okej",
  POOR: "Dålig",
}

export const SHIPPING_COST = 49

export function conditionLabel(condition: Condition | null) {
  return condition ? CONDITION_LABELS[condition] : "–"
}

export function formatPrice(amount: number) {
  return `${amount.toLocaleString("sv-SE")} kr`
}

export function stripDiscogsNumber(text: string) {
  return text.replace(/\s\(\d+\)(?=$|,| - )/g, "")
}

export function artistNames(artists: string[]) {
  return artists.map(stripDiscogsNumber).join(", ")
}

const focusRing = "focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ink"

export const primaryButton = `flex h-12 items-center justify-center bg-ink px-6 font-display text-lg font-bold uppercase tracking-wider text-sand hover:bg-orange disabled:opacity-60 ${focusRing}`

export const outlineButton = `flex h-12 items-center justify-center border-[1.5px] border-ink px-6 font-display text-lg font-bold uppercase tracking-wider hover:bg-ink hover:text-sand disabled:opacity-60 ${focusRing}`

export const textLink = `inline-block py-1 text-sm underline underline-offset-4 hover:text-orange ${focusRing}`

export const tag = "inline-block border-[1.5px] border-ink px-2 py-0.5 font-display text-sm font-bold uppercase"

export const outlineHeading = "font-display text-outline text-7xl leading-none font-extrabold uppercase"
