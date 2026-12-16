import { useCallback, useEffect, useRef, useState, type FormEvent } from 'react'
import { createRoot } from 'react-dom/client'
import { ArrowDownToLine, ArrowUpRight, Disc3, LockKeyhole, LogIn, LogOut, PackageSearch, Search, Tag } from 'lucide-react'
import { ApiError, describeError, getProduct, getStock, registerMusicStock, updateAlbumInfo, type Product, type Stock, type StockInput } from './api'
import { positiveId } from './ids'
import { CatalogSearchResults } from './CatalogSearchResults'
import { CampaignPage } from './CampaignPage'
import { InStockProducts } from './InStockProducts'
import { LoginDialog, type Session } from './LoginDialog'
import { ProductDetails, StockTable } from './ProductDetails'
import { StockRegistrationWizard } from './StockRegistrationWizard'
import './styles.css'

type View = 'import' | 'stock' | 'campaign'
function getView(): View {
  const { hash, pathname } = window.location
  if (hash === '#kampanjer' || (!hash && /^\/kampanjer\/?$/.test(pathname))) return 'campaign'
  return (hash ? hash === '#produkt-lager' : /^\/produkt-lager\/?$/.test(pathname)) ? 'stock' : 'import'
}

function App() {
  const [view, setView] = useState<View>(getView)
  const [session, setSession] = useState<Session | null>(null)
  const [loginOpen, setLoginOpen] = useState(false)
  const [workspaceKey, setWorkspaceKey] = useState(0)
  const [notice, setNotice] = useState('')

  useEffect(() => {
    const updateView = () => setView(getView())
    window.addEventListener('hashchange', updateView)
    return () => window.removeEventListener('hashchange', updateView)
  }, [])

  const endSession = useCallback((expired = false) => {
    setSession(null)
    if (!expired) setWorkspaceKey((key) => key + 1)
    setNotice(expired ? 'Sessionen har gått ut. Logga in igen.' : '')
  }, [])
  const expireSession = useCallback(() => endSession(true), [endSession])

  return (
    <>
      <header className="top">
        <div className="top-inner">
          <a className="brand" href="#registrera" aria-label="Recordstore, registrera utgåva">
            <Disc3 size={27} strokeWidth={2.2} /><span>recordstore<span className="registered">®</span></span>
          </a>
          <span className="header-label">BUTIKSADMIN</span>
          <button className="session-button" onClick={() => session ? endSession() : setLoginOpen(true)} title={session?.email}>
            {session ? <LogOut size={16} /> : <LogIn size={16} />} {session ? 'Logga ut' : 'Logga in'}
          </button>
        </div>
      </header>
      <main className="shell">
        <section className="hero">
          <div className="hero-art" />
          <div className="hero-copy">
            <p className="eyebrow"><span /> KATALOG &amp; LAGER</p>
            <h1>Skivkatalog</h1>
            <p>Registrera utgåvor från Discogs och håll koll<br className="wide-only" /> på butikens produkter och lagersaldo.</p>
          </div>
        </section>

        <nav className="navigation" aria-label="Katalog och lager">
          <a href="#registrera" aria-current={view === 'import' ? 'page' : undefined}><ArrowDownToLine size={17} />Registrera skivor</a>
          <a href="#produkt-lager" aria-current={view === 'stock' ? 'page' : undefined}><PackageSearch size={18} />Produkt &amp; lager</a>
          <a href="#kampanjer" aria-current={view === 'campaign' ? 'page' : undefined}><Tag size={17} />Kampanjer</a>
        </nav>

        {notice && <p className="error session-notice" role="alert">{notice}</p>}
        <Workspace key={workspaceKey} view={view} token={session?.token} onLogin={() => setLoginOpen(true)} onExpire={expireSession} />
      </main>
      <footer className="footer shell">
        <span><Disc3 size={15} /> <strong>recordstore®</strong></span>
        <a href="https://www.discogs.com/" target="_blank" rel="noreferrer">Discogs <ArrowUpRight size={14} /></a>
      </footer>

      {loginOpen && <LoginDialog onClose={() => setLoginOpen(false)} onLogin={(next) => {
        setSession(next)
        setNotice('')
        setLoginOpen(false)
      }} />}
    </>
  )
}

function Workspace({ view, token, onLogin, onExpire }: { view: View; token?: string; onLogin: () => void; onExpire: () => void }) {
  const [searchMode, setSearchMode] = useState<'id' | 'name'>('id')
  const [productId, setProductId] = useState('')
  const [searchText, setSearchText] = useState('')
  const [query, setQuery] = useState('')
  const [product, setProduct] = useState<Product | null>(null)
  const [stock, setStock] = useState<Stock[] | null>(null)
  const [lookupError, setLookupError] = useState('')
  const [lookingUp, setLookingUp] = useState(false)
  const [inventoryRevision, setInventoryRevision] = useState(0)
  const currentProduct = useRef<number | null>(null)
  const stockResult = useRef<HTMLDivElement>(null)

  function showError(error: unknown, action: 'product' | 'stock') {
    if (error instanceof ApiError && error.status === 401) {
      onExpire()
      return
    }
    setLookupError(describeError(error, action))
  }

  async function lookupProduct(id: number) {
    if (!token) return onLogin()
    if (lookingUp) return
    setLookupError('')
    setLookingUp(true)
    currentProduct.current = id
    setProduct(null)
    setStock(null)
    try {
      setProduct(await getProduct(id, token))
      try {
        setStock(await getStock(id, token))
      } catch (error) {
        showError(error, 'stock')
      }
    } catch (error) {
      showError(error, 'product')
    } finally {
      setLookingUp(false)
    }
  }

  async function addStock(id: number, input: StockInput, jwt: string) {
    let warning: string | undefined
    try {
      await registerMusicStock(id, input, jwt)
    } catch (failure) {
      if (failure instanceof ApiError && failure.status === 401) onExpire()
      if (failure instanceof ApiError && failure.status >= 400 && failure.status < 500) throw failure
      warning = 'Påfyllningen kunde inte bekräftas. Kontrollera saldot och slå upp produkten på nytt innan du lägger till fler.'
    }

    setInventoryRevision(value => value + 1)
    try {
      const rows = await getStock(id, jwt)
      if (currentProduct.current === id) setStock(rows)
    } catch (failure) {
      if (failure instanceof ApiError && failure.status === 401) onExpire()
      return warning ?? 'Exemplaren lades till, men saldot kunde inte hämtas. Hämta saldot på nytt innan du lägger till fler.'
    }
    return warning
  }

  async function saveAlbumInfo(albumId: number, info: string, jwt: string) {
    try {
      await updateAlbumInfo(albumId, info, jwt)
    } catch (failure) {
      if (failure instanceof ApiError && failure.status === 401) onExpire()
      throw failure
    }
    setProduct(current => current?.albumId === albumId ? { ...current, albumInfo: info } : current)
  }

  function lookup(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!token) return onLogin()
    if (searchMode === 'name') {
      const term = searchText.trim()
      if (!term) {
        setLookupError('Ange artist eller skivnamn.')
        return
      }
      setLookupError('')
      setProduct(null)
      setStock(null)
      setQuery(term)
      return
    }

    const id = positiveId(productId.trim())
    if (id) void lookupProduct(id)
    else setLookupError('Ange ett giltigt produkt-ID.')
  }

  function openProduct(id: number) {
    setProductId(String(id))
    void lookupProduct(id)
    stockResult.current?.scrollIntoView({ block: 'start' })
  }

  return (
    <>
      <div className="workspace registration-layout" hidden={view !== 'import'}>
        <StockRegistrationWizard token={token} onLogin={onLogin} onExpire={onExpire} onStock={(id) => {
          setSearchMode('id')
          setQuery('')
          setProductId(String(id))
          currentProduct.current = null
          setProduct(null)
          setStock(null)
          setLookupError('')
          window.location.hash = 'produkt-lager'
        }} />
        <aside className="help-panel">
          <h2>Välj rätt version</h2>
          <p className="muted">Kontrollera format, utgivningsår och utgåvans Discogs-ID innan du registrerar exemplaren. Om utgåvan redan finns används butikens befintliga produkt.</p>
        </aside>
      </div>
      <div hidden={view !== 'campaign'}>
        <CampaignPage token={token} onLogin={onLogin} onExpire={onExpire} />
      </div>
      {view === 'stock' && <>
        <div className="workspace">
          <section className="form-panel" aria-labelledby="stock-form-heading">
            <span className="section-icon"><PackageSearch size={22} /></span>
            <h2 id="stock-form-heading">Produkt &amp; lager</h2>
            <p className="muted">Slå upp en produkt och se butikens aktuella lagersaldo.</p>
            <form onSubmit={lookup}>
              <fieldset className="stock-search-mode" disabled={lookingUp}>
                <legend>Sök på</legend>
                <label><input type="radio" name="stock-search-mode" checked={searchMode === 'id'} onChange={() => { setSearchMode('id'); setQuery(''); setLookupError('') }} /> Produkt-ID</label>
                <label><input type="radio" name="stock-search-mode" checked={searchMode === 'name'} onChange={() => { setSearchMode('name'); setLookupError('') }} /> Artist eller skivnamn</label>
              </fieldset>
              {searchMode === 'id' ? <>
                <label htmlFor="product">Produkt-ID</label>
                <input id="product" inputMode="numeric" autoComplete="off" placeholder="t.ex. 42" value={productId} onChange={(event) => setProductId(event.target.value)} />
              </> : <>
                <label htmlFor="product-name">Artist eller skivnamn</label>
                <input id="product-name" type="search" autoComplete="off" value={searchText} onChange={(event) => setSearchText(event.target.value)} />
              </>}
              <div className="form-actions"><button className="primary" disabled={lookingUp}>{lookingUp ? 'Hämtar…' : searchMode === 'id' ? 'Hämta produkt & lager' : 'Sök i katalogen'}<Search size={18} /></button></div>
              {lookupError && <p role="alert" className="error">{lookupError}</p>}
            </form>
            {!token && <p className="access"><LockKeyhole size={14} /> Administratörsinloggning krävs.</p>}
          </section>
          <aside className="help-panel">
            <h2>Hitta produkt-ID:t</h2>
            <p className="muted">Produkt-ID visas när du har lagt till skivor i lagret.</p>
          </aside>
        </div>
        <div aria-live="polite" ref={stockResult}>
          {product && <section className="results">
            <ProductDetails product={product} created={false}
              onSaveAlbumInfo={token ? info => saveAlbumInfo(product.albumId, info, token) : undefined} />
            {stock && <StockTable key={product.id} rows={stock} onAddStock={token ? (input) => addStock(product.id, input, token) : undefined} />}
          </section>}
        </div>
        {token && (query
          ? <CatalogSearchResults token={token} query={query} onExpire={onExpire} lookingUp={lookingUp} onSelect={product => openProduct(product.id)} onClear={() => {
              setQuery('')
              setSearchText('')
              setLookupError('')
            }} />
          : <InStockProducts key={inventoryRevision} token={token} onExpire={onExpire} lookingUp={lookingUp} onSelect={openProduct} />
        )}
      </>}
    </>
  )
}

createRoot(document.getElementById('root')!).render(<App />)
