import { useEffect, useRef, useState } from 'react'
import { ChevronDown, Tag } from 'lucide-react'

export const campaignLinks = [
  { href: '/kampanjer/redigera', label: 'Skapa/redigera kampanjer' },
  { href: '/kampanjer/skivor', label: 'Lägg till skivor till kampanj' },
]

export function CampaignNavigation({ pathname }: { pathname: string }) {
  const [hovered, setHovered] = useState(false)
  const [expanded, setExpanded] = useState(false)
  const menu = useRef<HTMLDivElement>(null)
  const toggle = useRef<HTMLButtonElement>(null)
  const open = hovered || expanded
  const selected = pathname === '/kampanjer' || pathname.startsWith('/kampanjer/')

  useEffect(() => {
    function dismiss(event: PointerEvent) {
      if (!menu.current?.contains(event.target as Node)) setExpanded(false)
    }
    document.addEventListener('pointerdown', dismiss)
    return () => document.removeEventListener('pointerdown', dismiss)
  }, [])

  function close() {
    setHovered(false)
    setExpanded(false)
  }

  return (
    <div className="campaign-nav" data-selected={selected} ref={menu}
      onPointerEnter={event => { if (event.pointerType === 'mouse') setHovered(true) }}
      onPointerLeave={() => setHovered(false)}
      onBlur={event => { if (!event.currentTarget.contains(event.relatedTarget)) close() }}
      onKeyDown={event => {
        if (event.key === 'Escape' && open) {
          event.preventDefault()
          close()
          toggle.current?.focus()
        }
      }}>
      <a href="/kampanjer" onClick={close} aria-current={pathname === '/kampanjer' ? 'page' : undefined}><Tag size={17} />Kampanjer</a>
      <button ref={toggle} type="button" className="campaign-nav-toggle" aria-label="Undermeny för Kampanjer"
        aria-expanded={open} aria-controls="campaign-navigation-links" onClick={() => {
          setHovered(false)
          setExpanded(value => !value)
        }}><ChevronDown size={16} aria-hidden="true" /></button>
      <div className="campaign-nav-menu" id="campaign-navigation-links" hidden={!open}>
        {campaignLinks.map(({ href, label }) => <a key={href} href={href} onClick={close}
          aria-current={pathname === href ? 'page' : undefined}>{label}</a>)}
      </div>
    </div>
  )
}
