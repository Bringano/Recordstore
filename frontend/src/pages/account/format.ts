export function formatDate(iso: string) {
    return new Date(iso)
        .toLocaleDateString("sv-SE", { day: "numeric", month: "short", year: "numeric" })
        .replace(".", "")
}

export function formatPrice(amount: number) {
    return `${amount.toLocaleString("sv-SE")} kr`
}