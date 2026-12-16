import { useEffect, useState } from 'react'
import { ApiError, getActiveCampaigns, type Campaign } from './api'

export function ExistingCampaignSelect({ token, value, onChange, onExpire }: {
  token: string
  value: Campaign | null
  onChange: (campaign: Campaign | null) => void
  onExpire: () => void
}) {
  const [campaigns, setCampaigns] = useState<Campaign[] | null>(null)
  const [failed, setFailed] = useState(false)
  const [attempt, setAttempt] = useState(0)
  const loading = campaigns === null && !failed

  useEffect(() => {
    const request = new AbortController()
    getActiveCampaigns(token, request.signal).then(result => {
      if (request.signal.aborted) return
      setCampaigns(result.sort((a, b) => a.name.localeCompare(b.name, 'sv')))
    }).catch(failure => {
      if (request.signal.aborted) return
      if (failure instanceof ApiError && failure.status === 401) onExpire()
      else setFailed(true)
    })
    return () => request.abort()
  }, [token, onExpire, attempt])

  return (
    <div className="existing-campaign">
      <label htmlFor="existing-campaign">Lägg till i befintlig kampanj</label>
      <select id="existing-campaign" value={value?.id ?? ''} disabled={!campaigns?.length}
        onChange={event => onChange(campaigns?.find(campaign => campaign.id === Number(event.target.value)) ?? null)}>
        <option value="">Skapa ny kampanj</option>
        {campaigns?.map(campaign => (
          <option key={campaign.id} value={campaign.id}>
            {campaign.name} ({campaign.startDate} – {campaign.endDate})
          </option>
        ))}
      </select>
      {loading && <p className="campaign-date-hint" role="status">Hämtar pågående kampanjer…</p>}
      {campaigns?.length === 0 && <p className="campaign-date-hint" role="status">Det finns inga pågående kampanjer.</p>}
      {failed && <>
        <p className="error" role="alert">Kunde inte hämta pågående kampanjer.</p>
        <button type="button" className="session-button" onClick={() => {
          setFailed(false)
          setAttempt(previous => previous + 1)
        }}>Försök igen</button>
      </>}
    </div>
  )
}
