import { useCallback, useEffect, useState } from "react"
import { getShopStock } from "./shopApi"
import { hasDiscount, stockPrice } from "./stockPrice"

type Result<T> = {
    attempt: number
    data: T | null
    error: unknown
}

export function useRecordPrice(id: number, campaignId?: number) {
    const load = useCallback(() => getShopStock(id), [id])
    const { data } = useShopData(load)

    if (!data) return undefined

    const available = data.filter(row => row.availableQuantity > 0)
    if (!available.length) return null

    const offers = campaignId === undefined
        ? []
        : available.filter(row => row.campaignId === campaignId && hasDiscount(row))
    const choices = offers.length ? offers : available
    return choices.reduce((best, row) => stockPrice(row) < stockPrice(best) ? row : best)
}

export function useShopData<T>(load: (signal: AbortSignal) => Promise<T>) {
    const [attempt, setAttempt] = useState(0)
    const [result, setResult] = useState<Result<T> | null>(null)

    useEffect(() => {
        const controller = new AbortController()

        load(controller.signal).then(data => {
            if (!controller.signal.aborted) setResult({ attempt, data, error: null })
        }, error => {
            if (!controller.signal.aborted) setResult({ attempt, data: null, error })
        })

        return () => controller.abort()
    }, [attempt, load])

    const current = result?.attempt === attempt ? result : null
    return {
        data: current?.data ?? null,
        error: current?.error ?? null,
        loading: current === null,
        retry: () => setAttempt(value => value + 1),
    }
}
