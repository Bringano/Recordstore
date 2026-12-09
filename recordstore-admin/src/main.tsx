import { useEffect, useState, type FormEvent } from 'react'
import { createRoot } from 'react-dom/client'
import { ArrowDownToLine, ArrowRight, ArrowUpRight, Disc3, ExternalLink, LockKeyhole, LogIn, LogOut, PackageSearch, Search } from 'lucide-react'
import { ApiError, createProduct, describeError, getProduct, getStock, type Product, type Stock } from './api'
import { discogsId, positiveId } from './ids'
import { LoginDialog, type Session } from './LoginDialog'
import { ProductDetails, StockTable } from './ProductDetails'
import './styles.css'

type View = 'import' | 'stock'
const getView = (): View => window.location.hash === '#produkt-lager' ? 'stock' : 'import'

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

  function endSession(expired = false) {
    setSession(null)
    setWorkspaceKey((key) => key + 1)
    setNotice(expired ? 'Sessionen har gått ut. Logga in igen.' : '')
  }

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
          <a href="#registrera" aria-current={view === 'import' ? 'page' : undefined}><ArrowDownToLine size={17} />Registrera utgåva</a>
          <a href="#produkt-lager" aria-current={view === 'stock' ? 'page' : undefined}><PackageSearch size={18} />Produkt &amp; lager</a>
        </nav>

        {notice && <p className="error session-notice" role="alert">{notice}</p>}
        <Workspace key={workspaceKey} view={view} token={session?.token} onLogin={() => setLoginOpen(true)} onExpire={() => endSession(true)} />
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
  const [release, setRelease] = useState('')
  const [productId, setProductId] = useState('')
  const [created, setCreated] = useState<Product | null>(null)
  const [product, setProduct] = useState<Product | null>(null)
  const [stock, setStock] = useState<Stock[] | null>(null)
  const [importError, setImportError] = useState('')
  const [lookupError, setLookupError] = useState('')
  const [importing, setImporting] = useState(false)
  const [lookingUp, setLookingUp] = useState(false)
  const importingView = view === 'import'

  function showError(error: unknown, action: 'import' | 'product' | 'stock') {
    if (error instanceof ApiError && error.status === 401) {
      onExpire()
      return
    }
    const setError = action === 'import' ? setImportError : setLookupError
    setError(describeError(error, action))
  }

  async function register(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!token) return onLogin()
    if (importing) return
    setImportError('')
    const id = discogsId(release)
    if (!id) {
      setImportError('Ange ett giltigt Discogs Release ID eller en länk till en Discogs-utgåva.')
      return
    }
    setImporting(true)
    setCreated(null)
    try {
      const result = await createProduct(id, token)
      setCreated(result)
      setRelease('')
    } catch (error) {
      showError(error, 'import')
    } finally {
      setImporting(false)
    }
  }

  async function lookup(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!token) return onLogin()
    if (lookingUp) return
    setLookupError('')
    const id = positiveId(productId.trim())
    if (!id) {
      setLookupError('Ange ett giltigt produkt-ID.')
      return
    }
    setLookingUp(true)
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

  return (
    <>
      <div className="workspace">
        <section className="form-panel" aria-labelledby="form-heading">
          <span className="section-icon">{importingView ? <ArrowDownToLine size={22} /> : <PackageSearch size={22} />}</span>
          <h2 id="form-heading">{importingView ? 'Registrera utgåva' : 'Produkt & lager'}</h2>
          <p className="muted">{importingView ? 'Hämta en utgåva från Discogs och lägg till den i butikens katalog.' : 'Slå upp en produkt och se butikens aktuella lagersaldo.'}</p>
          {importingView ? (
            <form key="import" onSubmit={register}>
              <label htmlFor="release">Discogs Release ID eller URL</label>
              <input id="release" autoComplete="off" placeholder="t.ex. 249504 eller https://www.discogs.com/release/249504" value={release} onChange={(event) => setRelease(event.target.value)} aria-invalid={Boolean(importError)} />
              <div className="form-actions"><button className="primary" disabled={importing}>{importing ? 'Registrerar…' : 'Registrera utgåva'}<ArrowRight size={19} /></button></div>
              {importError && <p role="alert" className="error">{importError}</p>}
            </form>
          ) : (
            <form key="stock" onSubmit={lookup}>
              <label htmlFor="product">Produkt-ID</label>
              <input id="product" inputMode="numeric" autoComplete="off" placeholder="t.ex. 42" value={productId} onChange={(event) => setProductId(event.target.value)} />
              <div className="form-actions"><button className="primary" disabled={lookingUp}>{lookingUp ? 'Hämtar…' : 'Hämta produkt & lager'}<Search size={18} /></button></div>
              {lookupError && <p role="alert" className="error">{lookupError}</p>}
            </form>
          )}
          {!token && <p className="access"><LockKeyhole size={14} /> Administratörsinloggning krävs.</p>}
        </section>

        <aside className="help-panel">
          <h2>{importingView ? 'Hitta rätt utgåva' : 'Hitta produkt-ID:t'}</h2>
          {importingView ? (
            <>
              <ol>
                <li><span>1</span><p>Öppna den specifika utgåvan på Discogs.</p></li>
                <li><span>2</span><p>Kopiera länken eller siffrorna efter <code>/release/</code>.</p></li>
              </ol>
              <a href="https://www.discogs.com/" target="_blank" rel="noreferrer">Öppna Discogs <ExternalLink size={15} /></a>
            </>
          ) : <p className="muted">Produkt-ID visas när du har registrerat en utgåva i katalogen.</p>}
        </aside>
      </div>
      <div aria-live="polite">
        {importingView && created && (
          <section className="results">
            <ProductDetails product={created} created />
            <button className="result-link" type="button" disabled={lookingUp} onClick={() => {
              setProductId(String(created.id))
              setProduct(null)
              setStock(null)
              setLookupError('')
              window.location.hash = 'produkt-lager'
            }}>Slå upp lagersaldo <ArrowRight size={16} /></button>
          </section>
        )}
        {!importingView && product && <section className="results"><ProductDetails product={product} created={false} />{stock && <StockTable rows={stock} />}</section>}
      </div>
    </>
  )
}

createRoot(document.getElementById('root')!).render(<App />)
