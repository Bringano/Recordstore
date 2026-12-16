import type { Campaign } from './api'

export function ExistingCampaignSelect({ campaigns, failed, campaignId, onChange, onRetry }: {
  campaigns: Campaign[] | null
  failed: boolean
  campaignId: number | null
  onChange: (id: number | null) => void
  onRetry: () => void
}) {
  const unavailable = campaignId !== null && !campaigns?.some(campaign => campaign.id === campaignId)

  return (
    <div className="existing-campaign">
      <label htmlFor="existing-campaign">Lägg till i befintlig kampanj</label>
      <select id="existing-campaign" value={campaignId ?? ''} disabled={campaignId === null && !campaigns?.length}
        onChange={event => onChange(event.target.value ? Number(event.target.value) : null)}>
        <option value="">Skapa ny kampanj</option>
        {unavailable && <option value={campaignId}>Kampanj #{campaignId}</option>}
        {campaigns?.map(campaign => (
          <option key={campaign.id} value={campaign.id}>{campaign.name} ({campaign.startDate} – {campaign.endDate})</option>
        ))}
      </select>
      {campaigns === null && !failed && <p className="campaign-date-hint" role="status">Hämtar pågående kampanjer…</p>}
      {campaigns && unavailable && <p className="campaign-date-hint" role="status">Den förvalda kampanjen är inte pågående. Välj en annan kampanj.</p>}
      {campaigns?.length === 0 && !unavailable && <p className="campaign-date-hint" role="status">Det finns inga pågående kampanjer.</p>}
      {failed && <>
        <p className="error" role="alert">Kunde inte hämta pågående kampanjer.</p>
        <button type="button" className="session-button" onClick={onRetry}>Försök igen</button>
      </>}
    </div>
  )
}
