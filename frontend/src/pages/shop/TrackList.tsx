import { eyebrow } from "./shopPresentation"
import type { ShopRecord, Track } from "./shopApi"

function seconds(duration: string | null) {
    if (!duration || !/^\d+:[0-5]\d(?::[0-5]\d)?$/.test(duration)) return null
    return duration.split(":").reduce((total, part) => total * 60 + Number(part), 0)
}

function playTime(tracks: Track[]) {
    const durations = tracks.map(track => seconds(track.duration))
    if (durations.some(duration => duration === null)) return null
    const total = durations.reduce<number>((sum, duration) => sum + (duration ?? 0), 0)
    return `${Math.floor(total / 60)}:${String(total % 60).padStart(2, "0")}`
}

function groupTracks(tracks: Track[]) {
    const groups = new Map<string, Track[]>()
    for (const track of tracks) {
        const side = track.position?.match(/^([A-Z]+)(?:\d|$)/i)?.[1]?.toUpperCase()
        const disc = track.position?.match(/^(\d+)-\d+$/)?.[1]
        const group = side ? `Sida ${side}` : disc ? `Skiva ${disc}` : ""
        const existing = groups.get(group)
        if (existing) existing.push(track)
        else groups.set(group, [track])
    }
    return groups
}

export function TrackList({ record }: { record: ShopRecord }) {
    const tracks = record.tracklist.filter(track => !track.type || track.type === "track")
    if (!tracks.length) return null
    const groups = groupTracks(tracks)
    const details = [record.articleNumber, record.releaseYear, `${tracks.length} spår`, playTime(tracks)].filter(Boolean)

    return (
        <section className="self-start border-[1.5px] border-ink bg-paper" aria-labelledby="tracklist-heading">
            <div className="flex flex-wrap items-baseline justify-between gap-2 border-b-[1.5px] border-ink px-4 py-3">
                <h2 id="tracklist-heading" className="font-display text-2xl font-extrabold uppercase">Låtlista</h2>
                <span className={eyebrow}>{details.join(" · ")}</span>
            </div>
            <div className={groups.size > 1 ? "grid md:grid-cols-2" : ""}>
                {[...groups].map(([group, items]) => {
                    const duration = playTime(items)
                    return (
                        <section key={group} className="min-w-0 border-b border-line p-4 last:border-b-0 md:odd:border-r">
                            {group && <div className="mb-3 flex items-center gap-3">
                                {group.startsWith("Sida ") && <span aria-hidden="true" className="font-display text-outline text-5xl leading-none font-extrabold">{group.slice(5)}</span>}
                                <div><h3 className="font-display text-xl font-extrabold uppercase">{group}</h3>{duration && <p className="text-sm">Speltid {duration}</p>}</div>
                            </div>}
                            <ol>
                                {items.map((track, index) => (
                                    <li key={index} className="grid grid-cols-[2rem_1fr_auto] gap-2 border-t border-line py-2 text-sm">
                                        <span className="font-display font-bold">{track.position}</span>
                                        <span className="break-words">{track.title}</span>
                                        <span>{track.duration}</span>
                                    </li>
                                ))}
                            </ol>
                        </section>
                    )
                })}
            </div>
        </section>
    )
}
