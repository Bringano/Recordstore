import { useEffect, useState, type FormEvent } from 'react'
import { createRoot } from 'react-dom/client'
import { ArrowDownToLine, ArrowUpRight, Disc3, LockKeyhole, LogIn, LogOut, PackageSearch, Search } from 'lucide-react'
import { ApiError, describeError, getProduct, getStock, type Product, type Stock } from './api'
import { positiveId } from './ids'
import { LoginDialog, type Session } from './LoginDialog'
import { ProductDetails, StockTable } from './ProductDetails'
import { StockRegistrationWizard } from './StockRegistrationWizard'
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
    if (!expired) setWorkspaceKey((key) => key + 1)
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
          <a href="#registrera" aria-current={view === 'import' ? 'page' : undefined}><ArrowDownToLine size={17} />Registrera skivor</a>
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
  const [productId, setProductId] = useState('')
  const [product, setProduct] = useState<Product | null>(null)
  const [stock, setStock] = useState<Stock[] | null>(null)
  const [lookupError, setLookupError] = useState('')
  const [lookingUp, setLookingUp] = useState(false)

  function showError(error: unknown, action: 'product' | 'stock') {
    if (error instanceof ApiError && error.status === 401) {
      onExpire()
      return
    }
    setLookupError(describeError(error, action))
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
      <div className="workspace registration-layout" hidden={view !== 'import'}>
        <StockRegistrationWizard token={token} onLogin={onLogin} onExpire={onExpire} onStock={(id) => {
          setProductId(String(id))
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
      {view === 'stock' && <>
        <div className="workspace">
          <section className="form-panel" aria-labelledby="stock-form-heading">
            <span className="section-icon"><PackageSearch size={22} /></span>
            <h2 id="stock-form-heading">Produkt &amp; lager</h2>
            <p className="muted">Slå upp en produkt och se butikens aktuella lagersaldo.</p>
            <form onSubmit={lookup}>
              <label htmlFor="product">Produkt-ID</label>
              <input id="product" inputMode="numeric" autoComplete="off" placeholder="t.ex. 42" value={productId} onChange={(event) => setProductId(event.target.value)} />
              <div className="form-actions"><button className="primary" disabled={lookingUp}>{lookingUp ? 'Hämtar…' : 'Hämta produkt & lager'}<Search size={18} /></button></div>
              {lookupError && <p role="alert" className="error">{lookupError}</p>}
            </form>
            {!token && <p className="access"><LockKeyhole size={14} /> Administratörsinloggning krävs.</p>}
          </section>
          <aside className="help-panel">
            <h2>Hitta produkt-ID:t</h2>
            <p className="muted">Produkt-ID visas när du har lagt till skivor i lagret.</p>
          </aside>
        </div>
        <div aria-live="polite">
          {product && <section className="results"><ProductDetails product={product} created={false} />{stock && <StockTable rows={stock} />}</section>}
        </div>
      </>}
    </>
  )
}

createRoot(document.getElementById('root')!).render(<App />)
