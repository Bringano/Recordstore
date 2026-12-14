export function positiveId(value: string) {
  if (!/^\d+$/.test(value)) return null
  const id = Number(value)
  return Number.isSafeInteger(id) && id > 0 ? id : null
}

export function discogsId(value: string) {
  const input = value.trim()
  const id = positiveId(input)
  if (id) return id

  try {
    const url = new URL(input)
    if (!['http:', 'https:'].includes(url.protocol)) return null
    if (['www.discogs.com', 'discogs.com'].includes(url.hostname)) {
      return positiveId(url.pathname.match(/^\/(?:[a-z]{2}(?:-[a-z]{2})?\/)?release\/(\d+)(?:-[^/]+)?\/?$/i)?.[1] ?? '')
    }
    if (url.hostname === 'api.discogs.com') {
      return positiveId(url.pathname.match(/^\/releases\/(\d+)\/?$/)?.[1] ?? '')
    }
  } catch {
    return null
  }
  return null
}
