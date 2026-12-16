import { useEffect, useState } from 'react'
import { ApiError } from './api'

export function useCampaignData<T>(load: (token: string, signal: AbortSignal) => Promise<T>, token: string | undefined, onExpire: () => void) {
  const [data, setData] = useState<T | null>(null)
  const [error, setError] = useState<ApiError | null>(null)
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    setData(null)
    setError(null)
    if (!token) return

    const request = new AbortController()
    load(token, request.signal).then(result => {
      if (!request.signal.aborted) setData(result)
    }).catch(failure => {
      if (request.signal.aborted) return
      if (failure instanceof ApiError && failure.status === 401) onExpire()
      else setError(failure instanceof ApiError ? failure : new ApiError(0, ''))
    })
    return () => request.abort()
  }, [load, token, onExpire, attempt])

  return { data, setData, error, retry: () => setAttempt(value => value + 1) }
}
